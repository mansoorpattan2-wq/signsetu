package com.example.ui

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.GeminiResponseValidator
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.content.LanguagePacksRepository
import com.example.data.local.AppSettings
import com.example.data.local.AttemptEntity
import com.example.data.local.AuditLogEntity
import com.example.data.local.DraftStateEntity
import com.example.data.local.FeedbackReportEntity
import com.example.data.local.LanguageProgressEntity
import com.example.data.local.ParentLinkEntity
import com.example.data.local.PendingSyncJobEntity
import com.example.data.local.SettingsStore
import com.example.data.local.SignMasteryEntity
import com.example.data.local.SignSetuDatabase
import com.example.data.local.TeacherClassEntity
import com.example.data.local.UserProfileEntity
import com.example.domain.model.AppLocale
import com.example.domain.model.FeatureFlagsState
import com.example.domain.model.FramesPurgeStatus
import com.example.domain.model.PersonalizedPlanResult
import com.example.domain.model.SentenceBuildResult
import com.example.domain.model.SignEvaluationResult
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage
import com.example.domain.model.TutorReply
import com.example.domain.model.UserRole
import com.example.security.BackupRecoveryManager
import com.example.security.RoleEntitlementVerifier
import com.example.security.SessionSecurityManager
import com.example.security.SessionValidationResult
import com.example.security.SignedSessionToken
import com.example.security.SyncConflictResolver
import com.example.system.InterruptionManager
import com.example.system.SystemHealthState
import java.io.File
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import com.example.data.ai.AiCostBudgetGuard

enum class SignCheckProgressStage(val label: String) {
    IDLE(""),
    PREPARING("Preparing recording..."),
    EXTRACTING("Extracting 6–8 key frames in memory..."),
    UPLOADING("Sending compressed frames..."),
    EVALUATING("Evaluating sign..."),
    PREPARING_FEEDBACK("Preparing feedback...")
}

data class SignUpDraftState(
    val phone: String = "",
    val displayName: String = "",
    val ageGroup: String = "18+",
    val goal: String = "Family",
    val experienceLevel: String = "Beginner",
    val parentalConsentChecked: Boolean = false,
    val isDirty: Boolean = false
)

data class OtpSessionState(
    val phone: String = "+91 99999 00000",
    val codeSent: Boolean = false,
    val otpHash: String = "", // Stored as salted SHA-256 ("salt:digest"), never plaintext
    val expiresAtEpochMs: Long = 0L,
    val resendAvailableAtEpochMs: Long = 0L,
    val attemptsLeft: Int = 5,
    val enteredOtp: String = "",
    val errorMessage: String? = null,
    val demoCodeHint: String? = null // Held strictly in RAM for demo display; never persisted to SQLite
)

data class PracticeEvaluationUiState(
    val stage: SignCheckProgressStage = SignCheckProgressStage.IDLE,
    val activeIdempotencyKey: String? = null,
    val isSubmitting: Boolean = false,
    val capturedFrames: List<ByteArray> = emptyList(),
    val framesPurgeStatus: FramesPurgeStatus = FramesPurgeStatus.IDLE,
    val framesPurgeTimestampMs: Long = 0L,
    val result: SignEvaluationResult? = null,
    val errorMessage: String? = null,
    val selfCompareSaved: Boolean = false,
    val flaggedSuccess: Boolean = false
)

data class TutorChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isSampleDemo: Boolean = false
)

data class MainDashboardState(
    val profile: UserProfileEntity = UserProfileEntity(),
    val activeLanguage: SignLanguage = SignLanguage.ISL,
    val progressByLanguage: Map<SignLanguage, LanguageProgressEntity> = emptyMap(),
    val masteryByKey: Map<String, SignMasteryEntity> = emptyMap(),
    val recentAttempts: List<AttemptEntity> = emptyList(),
    val pendingJobs: List<PendingSyncJobEntity> = emptyList(),
    val feedbackReports: List<FeedbackReportEntity> = emptyList(),
    val teacherClasses: List<TeacherClassEntity> = emptyList(),
    val parentLinks: List<ParentLinkEntity> = emptyList(),
    val auditLogs: List<AuditLogEntity> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val systemHealth: SystemHealthState = SystemHealthState(),
    val syncStatusSummary: String = "All progress synced locally",
    val sessionValid: Boolean = true,
    val lastPurgeSummary: String = "No temporary capture buffers active",
    val aiCacheHits: Int = 0,
    val aiErrorCount: Int = 0,
    val lastAiLatencyMs: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
class SignSetuViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : AndroidViewModel(application) {

    private val db = SignSetuDatabase.getInstance(application)
    private val dao = db.signSetuDao()
    val settingsStore = SettingsStore(application)
    val packsRepo = LanguagePacksRepository()
    val aiRepo: AiRepository = PlaceholderAiRepository()
    val interruptionManager = InterruptionManager(application)

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private val secureRandom = SecureRandom()
    private val sessionSecurity = SessionSecurityManager()
    private val _activeSessionToken = MutableStateFlow<SignedSessionToken?>(null)
    private val _lastPurgeSummary = MutableStateFlow("No temporary capture buffers active")
    private val _aiCacheHits = MutableStateFlow(0)
    private val _aiErrorCount = MutableStateFlow(0)
    private val _lastAiLatencyMs = MutableStateFlow(0L)
    private val sentenceCache = AiCostBudgetGuard.BoundedLruCache<String, SentenceBuildResult>()
    private val tutorCache = AiCostBudgetGuard.BoundedLruCache<String, TutorReply>()

    private val activeUidFlow = settingsStore.settingsFlow
        .map { it.activeUid.ifBlank { GUEST_UID } }
        .distinctUntilChanged()

    val dashboardState: StateFlow<MainDashboardState> = activeUidFlow.flatMapLatest { uid ->
        val coreFlow = combine(
            dao.observeProfile(uid),
            dao.observeAllLanguageProgress(uid),
            dao.observeAllMastery(uid),
            dao.observeRecentAttempts(uid),
            dao.observePendingSyncJobs(uid)
        ) { profile, progressList, masteryList, attempts, jobs ->
            listOf(profile, progressList, masteryList, attempts, jobs)
        }
        val secondaryFlow = combine(
            dao.observeFeedbackReports(uid),
            dao.observeTeacherClasses(uid),
            dao.observeParentLinks(uid),
            dao.observeAuditLogs(uid),
            settingsStore.settingsFlow,
            interruptionManager.state,
            _activeSessionToken,
            _lastPurgeSummary
        ) { vals -> vals }

        combine(coreFlow, secondaryFlow) { primary, sec ->
            val profile = (primary[0] as? UserProfileEntity) ?: UserProfileEntity(uid = uid)
            @Suppress("UNCHECKED_CAST")
            val progressList = primary[1] as List<LanguageProgressEntity>
            @Suppress("UNCHECKED_CAST")
            val masteryList = primary[2] as List<SignMasteryEntity>
            @Suppress("UNCHECKED_CAST")
            val attempts = primary[3] as List<AttemptEntity>
            @Suppress("UNCHECKED_CAST")
            val jobs = primary[4] as List<PendingSyncJobEntity>

            @Suppress("UNCHECKED_CAST")
            val reports = sec[0] as List<FeedbackReportEntity>
            @Suppress("UNCHECKED_CAST")
            val classes = sec[1] as List<TeacherClassEntity>
            @Suppress("UNCHECKED_CAST")
            val links = sec[2] as List<ParentLinkEntity>
            @Suppress("UNCHECKED_CAST")
            val audits = sec[3] as List<AuditLogEntity>
            val settings = sec[4] as AppSettings
            val sys = sec[5] as SystemHealthState
            val token = sec[6] as? SignedSessionToken
            val purgeSummary = sec[7] as String

            val tokenCheck = sessionSecurity.verifySessionToken(token, uid)
            val syncSummary = when {
                !sys.isOnline && jobs.isNotEmpty() -> "Offline — ${jobs.size} queued"
                !sys.isOnline -> "Offline — saved locally"
                jobs.any { it.status == "RETRY_SCHEDULED" } -> "${jobs.size} retry scheduled"
                jobs.isNotEmpty() -> "${jobs.size} pending sync"
                else -> "Synced (${uid.take(10)})"
            }

            val lang = SignLanguage.entries.firstOrNull { it.code == profile.activeLanguage } ?: SignLanguage.ISL
            MainDashboardState(
                profile = profile,
                activeLanguage = lang,
                progressByLanguage = progressList.associateBy {
                    SignLanguage.entries.firstOrNull { s -> s.code == it.language } ?: SignLanguage.ISL
                },
                masteryByKey = masteryList.associateBy { "${it.language}_${it.signId}" },
                recentAttempts = attempts,
                pendingJobs = jobs,
                feedbackReports = reports,
                teacherClasses = classes,
                parentLinks = links,
                auditLogs = audits,
                settings = settings,
                systemHealth = sys,
                syncStatusSummary = syncSummary,
                sessionValid = (token == null && uid == GUEST_UID) || tokenCheck is SessionValidationResult.Valid,
                lastPurgeSummary = purgeSummary,
                aiCacheHits = _aiCacheHits.value,
                aiErrorCount = _aiErrorCount.value,
                lastAiLatencyMs = _lastAiLatencyMs.value
            )
        }
    }.flowOn(Dispatchers.Default).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MainDashboardState()
    )

    private val _signUpDraft = MutableStateFlow(SignUpDraftState())
    val signUpDraft: StateFlow<SignUpDraftState> = _signUpDraft.asStateFlow()

    private val _otpState = MutableStateFlow(OtpSessionState())
    val otpState: StateFlow<OtpSessionState> = _otpState.asStateFlow()

    private val _otpRemainingSeconds = MutableStateFlow(0L)
    val otpRemainingSeconds: StateFlow<Long> = _otpRemainingSeconds.asStateFlow()

    private val _resendCooldownSeconds = MutableStateFlow(0L)
    val resendCooldownSeconds: StateFlow<Long> = _resendCooldownSeconds.asStateFlow()

    private val _evaluationState = MutableStateFlow(PracticeEvaluationUiState())
    val evaluationState: StateFlow<PracticeEvaluationUiState> = _evaluationState.asStateFlow()

    private val _sentenceResult = MutableStateFlow<SentenceBuildResult?>(null)
    val sentenceResult: StateFlow<SentenceBuildResult?> = _sentenceResult.asStateFlow()

    private val _sentenceError = MutableStateFlow<String?>(null)
    val sentenceError: StateFlow<String?> = _sentenceError.asStateFlow()

    private val _isSentenceLoading = MutableStateFlow(false)
    val isSentenceLoading: StateFlow<Boolean> = _isSentenceLoading.asStateFlow()

    private val _tutorMessages = MutableStateFlow(
        listOf(
            TutorChatMessage(
                id = "welcome",
                isUser = false,
                text = "Ask me anything about ISL, ASL, or BSL signs, grammar, or handshape mistakes.",
                isSampleDemo = true
            )
        )
    )
    val tutorMessages: StateFlow<List<TutorChatMessage>> = _tutorMessages.asStateFlow()

    private val _isTutorLoading = MutableStateFlow(false)
    val isTutorLoading: StateFlow<Boolean> = _isTutorLoading.asStateFlow()

    private val _personalizedPlan = MutableStateFlow<PersonalizedPlanResult?>(null)
    val personalizedPlan: StateFlow<PersonalizedPlanResult?> = _personalizedPlan.asStateFlow()

    private val _isPlanLoading = MutableStateFlow(false)
    val isPlanLoading: StateFlow<Boolean> = _isPlanLoading.asStateFlow()

    private val _planError = MutableStateFlow<String?>(null)
    val planError: StateFlow<String?> = _planError.asStateFlow()

    private var lastPlanCacheKey: Triple<SignLanguage, Int, List<String>>? = null

    private val _featureFlags = MutableStateFlow(FeatureFlagsState())
    val featureFlags: StateFlow<FeatureFlagsState> = _featureFlags.asStateFlow()

    private val _resumePromptLessonId = MutableStateFlow<String?>(null)
    val resumePromptLessonId: StateFlow<String?> = _resumePromptLessonId.asStateFlow()

    private val _threeDayGapBanner = MutableStateFlow<String?>(null)
    val threeDayGapBanner: StateFlow<String?> = _threeDayGapBanner.asStateFlow()

    private val _isAudioPlaying = MutableStateFlow(false)
    val isAudioPlaying: StateFlow<Boolean> = _isAudioPlaying.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _parentUnlocked = MutableStateFlow(false)
    val parentUnlocked: StateFlow<Boolean> = _parentUnlocked.asStateFlow()

    private val _biometricFailCount = MutableStateFlow(0)
    val biometricFailCount: StateFlow<Int> = _biometricFailCount.asStateFlow()

    private var pinAttemptsLeft = 5
    private var pinLockoutUntilMs = 0L

    init {
        interruptionManager.startMonitoring()
        seedInitialDataAndCheckRecovery()
        startOtpTicker()
        observeSystemEvents()
        // Yield initial UI/splash frames before binding TextToSpeech service IPC on main thread
        viewModelScope.launch {
            delay(350L)
            initTts(application)
        }
    }

    private fun initTts(app: Application) {
        if (tts != null) return
        tts = TextToSpeech(app) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                tts?.language = Locale.US
            }
        }
    }

    private fun observeSystemEvents() {
        viewModelScope.launch(Dispatchers.IO) {
            interruptionManager.state.collectLatest { sys ->
                if (sys.audioInterruptedByNoisy && _isAudioPlaying.value) {
                    tts?.stop()
                    _isAudioPlaying.value = false
                }
                if (sys.isLowBatteryAutoSave) {
                    persistActiveHeartbeat()
                }
                if (sys.isOnline && !sys.isCriticalBatteryUploadBlocked) {
                    flushPendingSyncJobs()
                }
            }
        }
    }

    private suspend fun ensureUserSeeded(uid: String, now: Long, isGuest: Boolean): UserProfileEntity {
        val existing = dao.getProfileOnce(uid)
        if (existing != null) return existing
        val profile = UserProfileEntity(
            uid = uid,
            displayName = if (isGuest) "Guest Learner" else "SignSetu Learner",
            isGuest = isGuest,
            lastActiveEpochMs = now
        )
        dao.upsertProfile(profile)
        SignLanguage.entries.forEach { lang ->
            if (dao.getLanguageProgressOnce(uid, lang.code) == null) {
                dao.upsertLanguageProgress(LanguageProgressEntity(language = lang.code, userId = uid))
            }
        }
        dao.upsertParentLink(
            ParentLinkEntity(
                linkId = "link_${uid}_1",
                parentUid = uid,
                childName = "Aarav (Demo Child)",
                childAgeGroup = "8–12",
                linkCode = "SETU-4082",
                consentApproved = true,
                dailyTimeLimitMinutes = 25
            )
        )
        return profile
    }

    private fun seedInitialDataAndCheckRecovery() {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            dao.deleteExpiredDrafts(now)

            val settings = settingsStore.settingsFlow.first()
            val uid = settings.activeUid.ifBlank { GUEST_UID }
            val existing = dao.getProfileOnce(uid)
            val resolvedProfile = if (existing == null) {
                val created = ensureUserSeeded(uid, now, isGuest = (uid == GUEST_UID))
                dao.insertAuditLog(
                    AuditLogEntity(
                        logId = UUID.randomUUID().toString(),
                        actorUid = uid,
                        eventType = "INIT",
                        summary = "Per-user offline-first store initialized with WAL transactions",
                        timestampEpochMs = now
                    )
                )
                created
            } else {
                // Scenario 13: 3-day absence detection + streak grace rule + stale OTP expiration
                val daysGap = TimeUnit.MILLISECONDS.toDays(now - existing.lastActiveEpochMs)
                if (daysGap >= 3L) {
                    SignLanguage.entries.forEach { lang ->
                        val prog = dao.getLanguageProgressOnce(uid, lang.code)
                        if (prog != null && prog.streakDays > 0) {
                            dao.upsertLanguageProgress(prog.copy(streakGraceUsedAtEpochMs = now))
                        }
                    }
                    dao.deleteDraft("otp_$uid")
                    dao.deleteDraft("otp")
                    _threeDayGapBanner.value =
                        "Welcome back after $daysGap days! Streak grace applied, content verified (v${packsRepo.contentVersion}), and stale verification drafts cleared."
                }
                val updated = existing.copy(lastActiveEpochMs = now)
                dao.upsertProfile(updated)
                updated
            }

            val resolvedRole = UserRole.entries.firstOrNull { it.name == resolvedProfile.role } ?: UserRole.LEARNER
            val safeRole = RoleEntitlementVerifier.evaluateRoleChange(
                isGuest = resolvedProfile.isGuest,
                requestedRole = resolvedRole,
                verifiedServerClaimRole = null
            ).effectiveRole
            _activeSessionToken.value = sessionSecurity.issueSessionToken(uid = uid, role = safeRole, nowMs = now)

            // Restore sign-up draft scoped cleanly (Scenarios 4 & 7)
            (dao.getDraft("signup_$uid") ?: dao.getDraft("signup"))?.let { draft ->
                if (draft.expiresAtEpochMs > now) {
                    runCatching {
                        val json = JSONObject(draft.payloadJson)
                        _signUpDraft.value = SignUpDraftState(
                            phone = json.optString("phone"),
                            displayName = json.optString("displayName"),
                            ageGroup = json.optString("ageGroup", "18+"),
                            goal = json.optString("goal", "Family"),
                            experienceLevel = json.optString("experienceLevel", "Beginner"),
                            parentalConsentChecked = json.optBoolean("parentalConsentChecked", false),
                            isDirty = true
                        )
                    }
                }
            }

            // Restore OTP metadata from hashed draft (NEVER plaintext OTP stored in DB)
            (dao.getDraft("otp_$uid") ?: dao.getDraft("otp"))?.let { otpDraft ->
                if (otpDraft.expiresAtEpochMs > now) {
                    runCatching {
                        val json = JSONObject(otpDraft.payloadJson)
                        val restoredPhone = json.optString("phone", "+91 99999 00000")
                        val restoredHash = json.optString("otpHash")
                        if (!sessionSecurity.isOtpAlreadyConsumed(restoredHash)) {
                            _otpState.value = OtpSessionState(
                                phone = restoredPhone,
                                codeSent = json.optBoolean("codeSent", false),
                                otpHash = restoredHash,
                                expiresAtEpochMs = otpDraft.expiresAtEpochMs,
                                resendAvailableAtEpochMs = json.optLong("resendAt", 0L),
                                attemptsLeft = json.optInt("attemptsLeft", 5),
                                demoCodeHint = if (normalizePhone(restoredPhone) == DEMO_TEST_PHONE) DEMO_TEST_OTP else null
                            )
                        }
                    }
                }
            }

            // Restore interrupted lesson scoped per user (Scenario 7)
            dao.getDraft("lesson_progress_$uid")?.let { lessonDraft ->
                if (lessonDraft.expiresAtEpochMs > now) {
                    runCatching {
                        val json = JSONObject(lessonDraft.payloadJson)
                        val category = json.optString("category")
                        if (category.isNotBlank()) {
                            _resumePromptLessonId.value = category
                        }
                    }
                }
            }
        }
    }

    private fun startOtpTicker() {
        viewModelScope.launch(Dispatchers.Default) {
            _otpState.collectLatest { otp ->
                var now = System.currentTimeMillis()
                while ((otp.codeSent && otp.expiresAtEpochMs > now) || otp.resendAvailableAtEpochMs > now) {
                    _otpRemainingSeconds.value = if (otp.codeSent && otp.expiresAtEpochMs > now) {
                        (otp.expiresAtEpochMs - now) / 1000L
                    } else 0L
                    _resendCooldownSeconds.value = if (otp.resendAvailableAtEpochMs > now) {
                        (otp.resendAvailableAtEpochMs - now) / 1000L
                    } else 0L
                    delay(1000L)
                    now = System.currentTimeMillis()
                }
                _otpRemainingSeconds.value = 0L
                _resendCooldownSeconds.value = 0L
            }
        }
    }

    fun onAppResumed() {
        if (_otpState.value.codeSent) {
            interruptionManager.checkClipboardForSixDigitOtp()
        }
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val uid = currentUid()
            val current = dao.getProfileOnce(uid)
            if (current != null) {
                val daysGap = TimeUnit.MILLISECONDS.toDays(now - current.lastActiveEpochMs)
                if (daysGap >= 3L) {
                    dao.deleteDraft("otp_$uid")
                    dao.deleteDraft("otp")
                    _otpState.value = OtpSessionState()
                    _threeDayGapBanner.value =
                        "Session refreshed after $daysGap days away. Expired verification screens were reset safely."
                }
                // Rotate short-lived session token if valid, or reset signed-in user gracefully to fresh session notice
                val rotated = _activeSessionToken.value?.let { sessionSecurity.refreshSessionToken(it, now) }
                if (rotated != null) {
                    _activeSessionToken.value = rotated
                } else if (current.isGuest) {
                    _activeSessionToken.value = sessionSecurity.issueSessionToken(uid = uid, role = UserRole.LEARNER, nowMs = now)
                }
                dao.upsertProfile(current.copy(lastActiveEpochMs = now))
            }
            if (interruptionManager.state.value.isOnline &&
                !interruptionManager.state.value.isCriticalBatteryUploadBlocked
            ) {
                flushPendingSyncJobs()
            }
        }
    }

    fun dismissThreeDayBanner() {
        _threeDayGapBanner.value = null
    }

    fun dismissStatusBanner() {
        _statusBanner.value = null
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsStore.setOnboardingDone(true)
        }
    }

    fun selectLanguage(language: SignLanguage) {
        viewModelScope.launch {
            val uid = currentUid()
            val now = System.currentTimeMillis()
            val cur = ensureUserSeeded(uid, now, isGuest = (uid == GUEST_UID))
            dao.upsertProfile(cur.copy(activeLanguage = language.code, lastActiveEpochMs = now))
            if (dao.getLanguageProgressOnce(uid, language.code) == null) {
                dao.upsertLanguageProgress(LanguageProgressEntity(language = language.code, userId = uid))
            }
        }
    }

    fun enterGuestMode() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            sessionSecurity.revokeToken(_activeSessionToken.value)
            _activeSessionToken.value = sessionSecurity.issueSessionToken(GUEST_UID, UserRole.LEARNER, now)
            settingsStore.updateSettings {
                it.copy(activeUid = GUEST_UID, hasCompletedOnboarding = true)
            }
            ensureUserSeeded(GUEST_UID, now, isGuest = true)
        }
    }

    // Scenario 4: Save non-sensitive signup draft on every field change (never OTP)
    fun updateSignUpDraft(transform: (SignUpDraftState) -> SignUpDraftState) {
        val updated = transform(_signUpDraft.value).copy(isDirty = true)
        _signUpDraft.value = updated
        savedStateHandle["signup_phone"] = updated.phone
        savedStateHandle["signup_name"] = updated.displayName
        viewModelScope.launch {
            val uid = currentUid()
            val json = JSONObject().apply {
                put("phone", updated.phone)
                put("displayName", GeminiResponseValidator.sanitizePlainText(updated.displayName, 60))
                put("ageGroup", updated.ageGroup)
                put("goal", updated.goal)
                put("experienceLevel", updated.experienceLevel)
                put("parentalConsentChecked", updated.parentalConsentChecked)
            }.toString()
            val now = System.currentTimeMillis()
            dao.saveDraft(
                DraftStateEntity(
                    draftKey = "signup_$uid",
                    payloadJson = json,
                    updatedAtEpochMs = now,
                    expiresAtEpochMs = now + TimeUnit.DAYS.toMillis(7)
                )
            )
        }
    }

    fun saveProfileDetails(
        displayName: String,
        ageGroup: String,
        goal: String,
        experienceLevel: String,
        avatarId: String,
        parentalConsentVerified: Boolean,
        role: UserRole
    ) {
        viewModelScope.launch {
            val uid = currentUid()
            val now = System.currentTimeMillis()
            val cur = ensureUserSeeded(uid, now, isGuest = (uid == GUEST_UID))
            val isMinor = ageGroup == "Under 13" || ageGroup == "13–17"
            if (isMinor && !parentalConsentVerified) {
                _statusBanner.value = "Parental consent is required for users under 18."
                return@launch
            }
            val roleDecision = RoleEntitlementVerifier.evaluateRoleChange(
                isGuest = cur.isGuest,
                requestedRole = role,
                verifiedServerClaimRole = null // Client cannot self-grant TEACHER or ADMIN
            )
            if (!roleDecision.allowed) {
                dao.insertAuditLog(
                    AuditLogEntity(
                        logId = UUID.randomUUID().toString(),
                        actorUid = uid,
                        eventType = "ROLE_ELEVATION_BLOCKED",
                        summary = "Blocked unverified client attempt to assume ${role.label} role",
                        timestampEpochMs = now
                    )
                )
                _statusBanner.value = roleDecision.reason
                return@launch
            }
            val cleanName = GeminiResponseValidator.sanitizePlainText(displayName, 60)
            if (GeminiResponseValidator.containsPii(cleanName)) {
                _statusBanner.value = "Display name must not contain a phone number or email."
                return@launch
            }
            dao.upsertProfile(
                cur.copy(
                    displayName = cleanName.ifBlank { cur.displayName },
                    ageGroup = ageGroup,
                    learningGoal = goal,
                    experienceLevel = experienceLevel,
                    avatarId = avatarId,
                    parentalConsentVerified = if (isMinor) parentalConsentVerified else true,
                    role = roleDecision.effectiveRole.name,
                    lastActiveEpochMs = now
                )
            )
            dao.deleteDraft("signup_$uid")
            dao.deleteDraft("signup")
            _signUpDraft.value = SignUpDraftState()
            _statusBanner.value = "Profile saved locally."
        }
    }

    // Demo Phone OTP (salted SHA-256 hash, 5-min expiry, resend cooldown, persistent retry limit, single-use, daily cap)
    fun requestDemoOtp(rawPhone: String) {
        val cleaned = normalizePhone(rawPhone)
        if (!OtpSecurityUtils.isValidAllowedPhone(cleaned)) {
            _otpState.value = _otpState.value.copy(
                errorMessage = "Enter a valid phone with allowed country code (+91, +1, +44) or 10 digits."
            )
            return
        }
        val now = System.currentTimeMillis()
        if (_otpState.value.resendAvailableAtEpochMs > now) {
            _otpState.value = _otpState.value.copy(errorMessage = "Please wait for the resend cooldown.")
            return
        }

        viewModelScope.launch {
            val uid = currentUid()
            val settings = settingsStore.settingsFlow.first()
            val today = now / TimeUnit.DAYS.toMillis(1)
            val dailySent = if (settings.otpDailyEpochDay == today) settings.otpDailySendCount else 0
            if (dailySent >= MAX_OTP_SENDS_PER_DAY) {
                _otpState.value = _otpState.value.copy(
                    errorMessage = "Daily OTP send limit ($MAX_OTP_SENDS_PER_DAY/day) reached to prevent SMS abuse."
                )
                return@launch
            }

            settingsStore.updateSettings {
                it.copy(otpDailySendCount = dailySent + 1, otpDailyEpochDay = today)
            }

            // Fixed test code ONLY for explicit demo number +919999900000; random 6-digit code otherwise
            val isDemoAccount = cleaned == DEMO_TEST_PHONE
            val code = if (isDemoAccount) {
                DEMO_TEST_OTP
            } else {
                (100000 + secureRandom.nextInt(900000)).toString()
            }
            val saltedHash = OtpSecurityUtils.hashSecretWithSalt(code, secureRandom)
            val expiresAt = now + TimeUnit.MINUTES.toMillis(5)
            val resendAt = now + TimeUnit.SECONDS.toMillis(30)

            _otpState.value = OtpSessionState(
                phone = rawPhone.trim(),
                codeSent = true,
                otpHash = saltedHash,
                expiresAtEpochMs = expiresAt,
                resendAvailableAtEpochMs = resendAt,
                attemptsLeft = 5,
                enteredOtp = "",
                errorMessage = null,
                demoCodeHint = code // Held in RAM only (never saved to SQLite!)
            )

            // Store ONLY salted hash & limits in SQLite draft (NEVER plaintext OTP!)
            persistOtpDraft(
                uid = uid,
                phone = rawPhone.trim(),
                saltedHash = saltedHash,
                resendAt = resendAt,
                attemptsLeft = 5,
                now = now,
                expiresAt = expiresAt
            )
            dao.insertAuditLog(
                AuditLogEntity(
                    logId = UUID.randomUUID().toString(),
                    actorUid = uid,
                    eventType = "DEMO_OTP_ISSUED",
                    summary = "Demo OTP issued for masked phone ending ${cleaned.takeLast(4)}",
                    timestampEpochMs = now
                )
            )
        }
    }

    fun updateEnteredOtp(value: String) {
        val digits = value.filter { it.isDigit() }.take(6)
        _otpState.value = _otpState.value.copy(enteredOtp = digits, errorMessage = null)
    }

    fun changeOtpPhoneNumber() {
        _otpState.value = OtpSessionState(phone = _otpState.value.phone)
        viewModelScope.launch {
            val uid = currentUid()
            dao.deleteDraft("otp_$uid")
            dao.deleteDraft("otp")
        }
    }

    fun verifyDemoOtp(onVerified: () -> Unit) {
        val cur = _otpState.value
        val draft = _signUpDraft.value
        val now = System.currentTimeMillis()
        if (!cur.codeSent) return
        val isMinor = draft.ageGroup == "Under 13" || draft.ageGroup == "13–17"
        if (isMinor && !draft.parentalConsentChecked) {
            _otpState.value = cur.copy(
                errorMessage = "Verifiable parental consent is required before activating an under-18 account."
            )
            return
        }
        if (now > cur.expiresAtEpochMs) {
            _otpState.value = cur.copy(errorMessage = "OTP expired after 5 minutes. Request a new code.")
            return
        }
        if (cur.attemptsLeft <= 0) {
            _otpState.value = cur.copy(errorMessage = "Too many attempts. Change number or request a new code.")
            return
        }
        if (cur.enteredOtp.length != 6) {
            _otpState.value = cur.copy(errorMessage = "Enter all 6 digits.")
            return
        }
        if (sessionSecurity.isOtpAlreadyConsumed(cur.otpHash)) {
            _otpState.value = cur.copy(errorMessage = "This OTP was already used. Request a fresh code.")
            return
        }

        if (OtpSecurityUtils.verifySaltedSecret(cur.enteredOtp, cur.otpHash)) {
            if (!sessionSecurity.consumeSingleUseOtp(cur.otpHash)) {
                _otpState.value = cur.copy(errorMessage = "This OTP was already used. Request a fresh code.")
                return
            }
            viewModelScope.launch {
                val previousUid = currentUid()
                val normalized = normalizePhone(cur.phone)
                val userUid = "user_${sha256(normalized).take(12)}"
                val existingUser = dao.getProfileOnce(userUid)
                val masked = "******" + normalized.takeLast(4)
                val cleanName = GeminiResponseValidator.sanitizePlainText(draft.displayName, 60)

                val targetProfile = if (existingUser != null) {
                    existingUser.copy(
                        isGuest = false,
                        phoneNumberMasked = masked,
                        lastActiveEpochMs = now
                    )
                } else {
                    UserProfileEntity(
                        uid = userUid,
                        displayName = cleanName.ifBlank { "SignSetu Learner" },
                        phoneNumberMasked = masked,
                        ageGroup = draft.ageGroup,
                        learningGoal = draft.goal,
                        experienceLevel = draft.experienceLevel,
                        parentalConsentVerified = if (isMinor) draft.parentalConsentChecked else true,
                        isGuest = false,
                        lastActiveEpochMs = now
                    )
                }

                // Atomically revoke prior guest token, issue signed session token, and switch activeUid
                sessionSecurity.revokeToken(_activeSessionToken.value)
                val profileRole = UserRole.entries.firstOrNull { it.name == targetProfile.role } ?: UserRole.LEARNER
                _activeSessionToken.value = sessionSecurity.issueSessionToken(uid = userUid, role = profileRole, nowMs = now)
                settingsStore.updateSettings {
                    it.copy(activeUid = userUid, hasCompletedOnboarding = true)
                }
                dao.upsertProfile(targetProfile)
                SignLanguage.entries.forEach { lang ->
                    if (dao.getLanguageProgressOnce(userUid, lang.code) == null) {
                        dao.upsertLanguageProgress(LanguageProgressEntity(language = lang.code, userId = userUid))
                    }
                }
                if (dao.getProfileOnce(userUid) != null && existingUser == null) {
                    dao.upsertParentLink(
                        ParentLinkEntity(
                            linkId = "link_${userUid}_1",
                            parentUid = userUid,
                            childName = "Aarav (Demo Child)",
                            childAgeGroup = "8–12",
                            linkCode = "SETU-${normalized.takeLast(4)}",
                            consentApproved = true,
                            dailyTimeLimitMinutes = 25
                        )
                    )
                }

                dao.deleteDraft("otp_$previousUid")
                dao.deleteDraft("signup_$previousUid")
                dao.deleteDraft("otp")
                dao.deleteDraft("signup")
                _resumePromptLessonId.value = null
                _otpState.value = OtpSessionState()
                _signUpDraft.value = SignUpDraftState()
                dao.insertAuditLog(
                    AuditLogEntity(
                        logId = UUID.randomUUID().toString(),
                        actorUid = userUid,
                        eventType = "LOGIN_OTP",
                        summary = "Signed into isolated account ending ${normalized.takeLast(4)} with signed session token",
                        timestampEpochMs = now
                    )
                )
                onVerified()
            }
        } else {
            val left = (cur.attemptsLeft - 1).coerceAtLeast(0)
            _otpState.value = cur.copy(
                attemptsLeft = left,
                errorMessage = if (left == 0) "Retry limit reached. Request a fresh code." else "Incorrect code. $left attempts remaining."
            )
            // Persist updated attempt count so app restarts cannot bypass retry limit
            viewModelScope.launch {
                persistOtpDraft(
                    uid = currentUid(),
                    phone = cur.phone,
                    saltedHash = cur.otpHash,
                    resendAt = cur.resendAvailableAtEpochMs,
                    attemptsLeft = left,
                    now = now,
                    expiresAt = cur.expiresAtEpochMs
                )
            }
        }
    }

    private suspend fun persistOtpDraft(
        uid: String,
        phone: String,
        saltedHash: String,
        resendAt: Long,
        attemptsLeft: Int,
        now: Long,
        expiresAt: Long
    ) {
        val json = JSONObject().apply {
            put("phone", phone)
            put("codeSent", true)
            put("otpHash", saltedHash)
            put("resendAt", resendAt)
            put("attemptsLeft", attemptsLeft)
        }.toString()
        dao.saveDraft(DraftStateEntity("otp_$uid", json, now, expiresAt))
    }

    fun logoutToGuest() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val prevUid = currentUid()
            wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_EXIT)
            sentenceCache.clear()
            tutorCache.clear()
            lastPlanCacheKey = null
            _personalizedPlan.value = null
            sessionSecurity.revokeToken(_activeSessionToken.value)
            _activeSessionToken.value = sessionSecurity.issueSessionToken(GUEST_UID, UserRole.LEARNER, now)
            _parentUnlocked.value = false
            _resumePromptLessonId.value = null
            settingsStore.updateSettings { it.copy(activeUid = GUEST_UID) }
            ensureUserSeeded(GUEST_UID, now, isGuest = true)
            dao.insertAuditLog(
                AuditLogEntity(
                    logId = UUID.randomUUID().toString(),
                    actorUid = prevUid,
                    eventType = "LOGOUT",
                    summary = "Session token revoked; switched back to isolated guest workspace",
                    timestampEpochMs = now
                )
            )
            _statusBanner.value = "Signed out safely & session token revoked."
        }
    }

    fun deleteAllMyData() {
        viewModelScope.launch {
            val uid = currentUid()
            val now = System.currentTimeMillis()
            wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_EXIT)
            sentenceCache.clear()
            tutorCache.clear()
            lastPlanCacheKey = null
            _personalizedPlan.value = null
            sessionSecurity.revokeToken(_activeSessionToken.value)
            _activeSessionToken.value = sessionSecurity.issueSessionToken(GUEST_UID, UserRole.LEARNER, now)
            _parentUnlocked.value = false
            _resumePromptLessonId.value = null
            dao.deleteUserAccountData(uid)
            withContext(Dispatchers.IO) {
                BackupRecoveryManager.deleteBackupsForUser(backupDir(), uid)
                if (uid != GUEST_UID) {
                    BackupRecoveryManager.deleteBackupsForUser(backupDir(), GUEST_UID)
                }
            }
            if (uid != GUEST_UID) {
                dao.deleteUserAccountData(GUEST_UID)
            }
            settingsStore.clearAllPreferences()
            ensureUserSeeded(GUEST_UID, now, isGuest = true)
            dao.insertAuditLog(
                AuditLogEntity(
                    logId = UUID.randomUUID().toString(),
                    actorUid = GUEST_UID,
                    eventType = "DATA_DELETED",
                    summary = "User erased personal learning records, backups, drafts, and preferences",
                    timestampEpochMs = now
                )
            )
            _statusBanner.value = "All personal data, backups, and progress erased."
        }
    }

    private fun backupDir(): File = File(getApplication<Application>().filesDir, "signsetu_backups")

    fun createLocalRecoveryBackup() {
        viewModelScope.launch {
            val uid = currentUid()
            val now = System.currentTimeMillis()
            val profile = ensureUserSeeded(uid, now, isGuest = (uid == GUEST_UID))
            val progressList = dao.getAllLanguageProgressOnce(uid)
            val masteryList = dao.getAllMasteryOnce(uid)
            val links = dao.getParentLinksOnce(uid)
            val classes = dao.getTeacherClassesOnce(uid)

            val envelopeResult = BackupRecoveryManager.createRecoveryEnvelope(
                uid = uid,
                profile = profile,
                progressList = progressList,
                masteryList = masteryList,
                parentLinks = links,
                teacherClasses = classes,
                nowMs = now
            )
            envelopeResult.fold(
                onSuccess = { json ->
                    val savedFile = withContext(Dispatchers.IO) {
                        BackupRecoveryManager.atomicWriteBackupFile(backupDir(), uid, json, now)
                    }
                    dao.insertAuditLog(
                        AuditLogEntity(
                            logId = UUID.randomUUID().toString(),
                            actorUid = uid,
                            eventType = "BACKUP_CREATED",
                            summary = "SHA-256 verified snapshot saved (${savedFile.name}; zero OTPs/tokens/frames)",
                            timestampEpochMs = now
                        )
                    )
                    _statusBanner.value = "Verified local recovery snapshot created (${progressList.size} languages, ${masteryList.size} signs)."
                },
                onFailure = { err ->
                    _statusBanner.value = "Backup failed: ${err.localizedMessage ?: "unknown error"}"
                }
            )
        }
    }

    fun restoreLatestRecoveryBackup() {
        viewModelScope.launch {
            val uid = currentUid()
            val now = System.currentTimeMillis()
            val latest = withContext(Dispatchers.IO) {
                BackupRecoveryManager.findLatestBackupFile(backupDir(), uid)
            }
            if (latest == null) {
                _statusBanner.value = "No local recovery snapshot found for this account."
                return@launch
            }
            val rawJson = withContext(Dispatchers.IO) { latest.readText(Charsets.UTF_8) }
            val parsedResult = BackupRecoveryManager.parseAndVerifyEnvelope(rawJson, expectedUid = uid)
            parsedResult.fold(
                onSuccess = { snapshot ->
                    val existingProgress = dao.getAllLanguageProgressOnce(uid)
                    val existingMastery = dao.getAllMasteryOnce(uid)
                    val merged = BackupRecoveryManager.mergeSnapshotAgainstExisting(
                        snapshot = snapshot,
                        existingProgress = existingProgress,
                        existingMastery = existingMastery
                    )
                    dao.restoreSnapshotAtomically(
                        profile = merged.profile.copy(lastActiveEpochMs = now),
                        progressList = merged.progressList,
                        masteryList = merged.masteryList,
                        parentLinks = merged.parentLinks,
                        teacherClasses = merged.teacherClasses
                    )
                    dao.insertAuditLog(
                        AuditLogEntity(
                            logId = UUID.randomUUID().toString(),
                            actorUid = uid,
                            eventType = "BACKUP_RESTORED",
                            summary = "Verified SHA-256 snapshot restored monotonically (${merged.progressList.size} languages)",
                            timestampEpochMs = now
                        )
                    )
                    _statusBanner.value = "Snapshot verified & restored safely (${merged.progressList.size} languages, ${merged.masteryList.size} signs)."
                },
                onFailure = { err ->
                    dao.insertAuditLog(
                        AuditLogEntity(
                            logId = UUID.randomUUID().toString(),
                            actorUid = uid,
                            eventType = "BACKUP_RESTORE_REJECTED",
                            summary = "Rejected snapshot restore: ${err.localizedMessage ?: "verification failed"}",
                            timestampEpochMs = now
                        )
                    )
                    _statusBanner.value = "Restore blocked: ${err.localizedMessage ?: "checksum or ownership check failed"}"
                }
            )
        }
    }

    // Bookmark & recently viewed (Dictionary)
    fun toggleBookmark(sign: SignItem) {
        viewModelScope.launch {
            val uid = currentUid()
            val key = "${uid}_${sign.language.code}_${sign.id}"
            val existing = dao.getMasteryOnce(key)
                ?: SignMasteryEntity(key = key, userId = uid, language = sign.language.code, signId = sign.id)
            dao.upsertMastery(existing.copy(isBookmarked = !existing.isBookmarked))
        }
    }

    fun markSignViewed(sign: SignItem) {
        viewModelScope.launch {
            val uid = currentUid()
            val now = System.currentTimeMillis()
            val key = "${uid}_${sign.language.code}_${sign.id}"
            val existing = dao.getMasteryOnce(key)
                ?: SignMasteryEntity(key = key, userId = uid, language = sign.language.code, signId = sign.id)
            dao.upsertMastery(existing.copy(lastViewedEpochMs = now))

            // Autosave lesson position per-user after every meaningful step (Scenario 7 & 12)
            val json = JSONObject().apply {
                put("category", sign.category.name)
                put("signId", sign.id)
                put("language", sign.language.code)
            }.toString()
            dao.saveDraft(
                DraftStateEntity(
                    draftKey = "lesson_progress_$uid",
                    payloadJson = json,
                    updatedAtEpochMs = now,
                    expiresAtEpochMs = now + TimeUnit.DAYS.toMillis(3)
                )
            )
        }
    }

    fun dismissResumeLessonPrompt() {
        _resumePromptLessonId.value = null
        viewModelScope.launch { dao.deleteDraft("lesson_progress_${currentUid()}") }
    }

    // Sign Check Evaluation (Gemini Layer + Rate Limit + Idempotency + In-Memory Wipe + Self-Compare Fallback)
    fun beginSignEvaluation(
        sign: SignItem,
        framesJpeg: List<ByteArray>,
        avgLuminance: Double,
        lumaStdDev: Double = 35.0
    ) {
        if (!_featureFlags.value.aiSignCheckEnabled) {
            _evaluationState.value = PracticeEvaluationUiState(
                capturedFrames = framesJpeg,
                framesPurgeStatus = if (framesJpeg.isEmpty()) FramesPurgeStatus.IDLE else FramesPurgeStatus.IN_RAM,
                errorMessage = "AI Sign Check is currently paused by feature flag. Use Self-Compare below."
            )
            return
        }
        if (_evaluationState.value.isSubmitting) return // Scenario 1: disable duplicate submission
        val sys = interruptionManager.state.value
        if (sys.isCriticalBatteryUploadBlocked) {
            wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_ERROR)
            _evaluationState.value = _evaluationState.value.copy(
                errorMessage = "Battery is at ${sys.batteryPercent}% (≤5%). Upload paused & RAM frames cleared — use Self-Compare below."
            )
            return
        }

        val idempotencyKey = UUID.randomUUID().toString()
        viewModelScope.launch {
            val quota = consumeAiQuotaOrReport()
            if (!quota.allowed) {
                wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_ERROR)
                _evaluationState.value = _evaluationState.value.copy(
                    errorMessage = quota.denialReason ?: "AI rate limit reached. RAM buffers cleared; use Self-Compare."
                )
                return@launch
            }
            quota.budgetAlertBanner?.let { _statusBanner.value = it }

            _evaluationState.value = PracticeEvaluationUiState(
                stage = SignCheckProgressStage.PREPARING,
                activeIdempotencyKey = idempotencyKey,
                isSubmitting = true,
                capturedFrames = framesJpeg,
                framesPurgeStatus = if (framesJpeg.isNotEmpty()) FramesPurgeStatus.IN_RAM else FramesPurgeStatus.IDLE
            )
            delay(150)
            _evaluationState.value = _evaluationState.value.copy(stage = SignCheckProgressStage.EXTRACTING)
            delay(150)
            _evaluationState.value = _evaluationState.value.copy(stage = SignCheckProgressStage.UPLOADING)
            delay(150)
            _evaluationState.value = _evaluationState.value.copy(stage = SignCheckProgressStage.EVALUATING)

            val startedMs = System.currentTimeMillis()
            try {
                val res = withTimeout(AiCostBudgetGuard.REQUEST_TIMEOUT_MS) {
                    aiRepo.evaluateSignFrames(
                        sign = sign,
                        framesJpeg = framesJpeg,
                        avgLuminance = avgLuminance,
                        confidenceThreshold = settingsStore.settingsFlow.first().confidenceThreshold,
                        isOnline = sys.isOnline,
                        lumaStdDev = lumaStdDev
                    )
                }
                _lastAiLatencyMs.value = (System.currentTimeMillis() - startedMs).coerceAtLeast(1L)
                _evaluationState.value = _evaluationState.value.copy(stage = SignCheckProgressStage.PREPARING_FEEDBACK)

                res.fold(
                    onSuccess = { eval ->
                        _evaluationState.value = _evaluationState.value.copy(
                            stage = SignCheckProgressStage.IDLE,
                            isSubmitting = false,
                            result = eval
                        )
                        if (!eval.isLowConfidence) {
                            commitAttemptAtomically(
                                idempotencyKey = idempotencyKey,
                                sign = sign,
                                score = eval.score,
                                confidence = eval.confidence,
                                isCorrect = eval.correct,
                                isSelfCompared = false
                            )
                        }
                    },
                    onFailure = { err ->
                        _aiErrorCount.value += 1
                        wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_ERROR)
                        _evaluationState.value = _evaluationState.value.copy(
                            stage = SignCheckProgressStage.IDLE,
                            isSubmitting = false,
                            errorMessage = err.localizedMessage ?: "Evaluation failed and RAM buffers were purged. Try Self-Compare."
                        )
                    }
                )
            } catch (e: CancellationException) {
                wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_INTERRUPTION)
                throw e
            } catch (e: Exception) {
                _aiErrorCount.value += 1
                wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_ERROR)
                _evaluationState.value = _evaluationState.value.copy(
                    stage = SignCheckProgressStage.IDLE,
                    isSubmitting = false,
                    errorMessage = "Request timed out or failed (${e.localizedMessage ?: "timeout"}). RAM frames cleared — use Self-Compare."
                )
            }
        }
    }

    private suspend fun consumeAiQuotaOrReport(): com.example.data.ai.AiQuotaCheckResult {
        val settings = settingsStore.settingsFlow.first()
        val now = System.currentTimeMillis()
        val check = AiCostBudgetGuard.evaluateAndConsumeQuota(
            nowMs = now,
            callsThisMinute = settings.aiCallsThisMinute,
            minuteWindowStartMs = settings.aiMinuteWindowStartMs,
            dailyCount = settings.aiDailyCallCount,
            dailyEpochDay = settings.aiDailyEpochDay,
            monthlyCount = settings.aiMonthlyCallCount,
            monthlyEpochMonth = settings.aiMonthlyEpochMonth
        )
        if (check.allowed) {
            settingsStore.updateSettings {
                it.copy(
                    aiCallsThisMinute = check.nextMinuteCount,
                    aiMinuteWindowStartMs = check.nextMinuteWindowStartMs,
                    aiDailyCallCount = check.nextDailyCount,
                    aiDailyEpochDay = check.nextDailyEpochDay,
                    aiMonthlyCallCount = check.nextMonthlyCount,
                    aiMonthlyEpochMonth = check.nextMonthlyEpochMonth
                )
            }
        }
        return check
    }

    fun wipeCapturedFrames(reasonStatus: FramesPurgeStatus = FramesPurgeStatus.PURGED_ON_EXIT) {
        val hadFrames = _evaluationState.value.capturedFrames.isNotEmpty()
        _evaluationState.value.capturedFrames.forEach { bytes ->
            bytes.fill(0)
        }
        val now = System.currentTimeMillis()
        val finalStatus = if (hadFrames || reasonStatus != FramesPurgeStatus.IDLE) reasonStatus else _evaluationState.value.framesPurgeStatus
        _evaluationState.value = _evaluationState.value.copy(
            capturedFrames = emptyList(),
            framesPurgeStatus = finalStatus,
            framesPurgeTimestampMs = if (hadFrames) now else _evaluationState.value.framesPurgeTimestampMs
        )
        if (hadFrames) {
            _lastPurgeSummary.value = finalStatus.label
        }
    }

    fun clearEvaluationState() {
        wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_EXIT)
        _evaluationState.value = PracticeEvaluationUiState(
            framesPurgeStatus = _evaluationState.value.framesPurgeStatus,
            framesPurgeTimestampMs = _evaluationState.value.framesPurgeTimestampMs
        )
    }

    fun recordSelfCompareAssessment(sign: SignItem, matchedWell: Boolean) {
        val idempotencyKey = _evaluationState.value.activeIdempotencyKey ?: UUID.randomUUID().toString()
        viewModelScope.launch {
            val score = if (matchedWell) 85 else 50
            val saved = commitAttemptAtomically(
                idempotencyKey = idempotencyKey,
                sign = sign,
                score = score,
                confidence = 1.0,
                isCorrect = matchedWell,
                isSelfCompared = true
            )
            _evaluationState.value = _evaluationState.value.copy(selfCompareSaved = saved)
            if (saved) {
                _statusBanner.value = if (matchedWell) "Self-check saved! +15 XP" else "Logged for Mistake Review."
            }
        }
    }

    fun recordQuizAttempt(sign: SignItem, isCorrect: Boolean, idempotencyKey: String) {
        viewModelScope.launch {
            commitAttemptAtomically(
                idempotencyKey = idempotencyKey,
                sign = sign,
                score = if (isCorrect) 90 else 40,
                confidence = 1.0,
                isCorrect = isCorrect,
                isSelfCompared = false
            )
        }
    }

    private suspend fun commitAttemptAtomically(
        idempotencyKey: String,
        sign: SignItem,
        score: Int,
        confidence: Double,
        isCorrect: Boolean,
        isSelfCompared: Boolean
    ): Boolean {
        val uid = currentUid()
        val now = System.currentTimeMillis()
        val today = now / TimeUnit.DAYS.toMillis(1)
        val xpDelta = if (isCorrect) 15 else 5
        val coinsDelta = if (isCorrect) 5 else 1
        val nextReview = now + TimeUnit.DAYS.toMillis(if (isCorrect) 2 else 1)

        val attempt = AttemptEntity(
            idempotencyKey = idempotencyKey,
            userId = uid,
            language = sign.language.code,
            signId = sign.id,
            score = score.coerceIn(0, 100),
            confidence = confidence.coerceIn(0.0, 1.0),
            isCorrect = isCorrect,
            isSelfCompared = isSelfCompared,
            isFlagged = false,
            timestampEpochMs = now,
            synced = interruptionManager.state.value.isOnline
        )

        val inserted = dao.recordAttemptAndProgressAtomically(
            attempt = attempt,
            xpDelta = xpDelta,
            coinsDelta = coinsDelta,
            todayEpochDay = today,
            nextReviewEpochMs = nextReview
        )

        if (inserted && !interruptionManager.state.value.isOnline) {
            dao.upsertSyncJob(
                PendingSyncJobEntity(
                    jobId = UUID.randomUUID().toString(),
                    userId = uid,
                    idempotencyKey = idempotencyKey,
                    jobType = "ATTEMPT_SCORE_ONLY",
                    payloadJson = JSONObject().apply {
                        put("language", sign.language.code)
                        put("signId", sign.id)
                        put("score", score.coerceIn(0, 100))
                    }.toString(),
                    status = "PENDING",
                    createdAtEpochMs = now
                )
            )
        }
        return inserted
    }

    fun flagWrongEvaluation(sign: SignItem, score: Int, confidence: Double, reason: String) {
        val now = System.currentTimeMillis()
        val key = _evaluationState.value.activeIdempotencyKey
        viewModelScope.launch {
            val uid = currentUid()
            if (key != null) dao.markAttemptFlagged(uid, key)
            val cleanReason = GeminiResponseValidator.redactPii(
                GeminiResponseValidator.sanitizePlainText(reason, 160)
            )
            // Strict privacy: store ONLY signId, language, score, confidence, sanitized reason (ZERO video/frames/PII)
            dao.insertFeedbackReport(
                FeedbackReportEntity(
                    reportId = UUID.randomUUID().toString(),
                    reporterUid = uid,
                    language = sign.language.code,
                    signId = sign.id,
                    score = score.coerceIn(0, 100),
                    confidence = confidence.coerceIn(0.0, 1.0),
                    reason = cleanReason,
                    timestampEpochMs = now
                )
            )
            _evaluationState.value = _evaluationState.value.copy(flaggedSuccess = true)
            _statusBanner.value = "Flagged without video data. Thank you for improving accuracy."
        }
    }

    // Sentence Builder + Optional Speech Playback (Cached + Rate Limited + Timeout + Scenario 9 protected)
    fun buildSentence(language: SignLanguage, words: List<String>) {
        if (_isSentenceLoading.value) return
        if (!_featureFlags.value.sentenceBuilderEnabled) {
            _sentenceError.value = "Sentence Builder is currently disabled by feature flag."
            return
        }
        if (words.isEmpty()) {
            _sentenceError.value = "Select at least one sign first."
            return
        }
        val cacheKey = "${language.code}:${words.joinToString("|") { it.trim().lowercase() }}"
        sentenceCache.get(cacheKey)?.let { cached ->
            _aiCacheHits.value += 1
            _sentenceError.value = null
            _sentenceResult.value = cached
            return
        }
        viewModelScope.launch {
            val quota = consumeAiQuotaOrReport()
            if (!quota.allowed) {
                _sentenceError.value = quota.denialReason
                return@launch
            }
            quota.budgetAlertBanner?.let { _statusBanner.value = it }

            _isSentenceLoading.value = true
            _sentenceError.value = null
            val startedMs = System.currentTimeMillis()
            try {
                val res = withTimeout(AiCostBudgetGuard.REQUEST_TIMEOUT_MS) {
                    aiRepo.buildSentence(language, words, interruptionManager.state.value.isOnline)
                }
                _lastAiLatencyMs.value = (System.currentTimeMillis() - startedMs).coerceAtLeast(1L)
                res.fold(
                    onSuccess = { built ->
                        sentenceCache.put(cacheKey, built)
                        _sentenceResult.value = built
                    },
                    onFailure = {
                        _aiErrorCount.value += 1
                        _sentenceError.value = it.localizedMessage ?: "Could not build sentence."
                    }
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _aiErrorCount.value += 1
                _sentenceError.value = "Sentence request timed out (${e.localizedMessage ?: "timeout"})."
            } finally {
                _isSentenceLoading.value = false
            }
        }
    }

    fun speakSentenceIfPermitted(text: String, locale: AppLocale, forceSpeaker: Boolean = false) {
        if (interruptionManager.state.value.audioInterruptedByNoisy && !forceSpeaker) {
            return // Never auto-resume on speaker after earbud disconnect!
        }
        if (forceSpeaker) {
            interruptionManager.acknowledgeNoisyAudioHandled()
        }
        if (!ttsReady) {
            _statusBanner.value = "Speech synthesizer initializing — text remains visible."
            return
        }
        tts?.language = if (locale == AppLocale.HI) Locale.forLanguageTag("hi-IN") else Locale.US
        _isAudioPlaying.value = true
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "signsetu_tts")
    }

    fun pauseAudioPlayback() {
        tts?.stop()
        _isAudioPlaying.value = false
    }

    // AI Tutor (Cached + Rate Limited + Timeout)
    fun askAiTutor(language: SignLanguage, question: String, recentSignWord: String?) {
        if (_isTutorLoading.value || !_featureFlags.value.aiTutorEnabled || question.isBlank()) return
        val cleanQuestion = GeminiResponseValidator.sanitizePlainText(question, 240)
        val userMsg = TutorChatMessage(UUID.randomUUID().toString(), true, cleanQuestion)
        _tutorMessages.value = _tutorMessages.value + userMsg

        val cacheKey = "${language.code}:${recentSignWord.orEmpty().lowercase()}:${cleanQuestion.lowercase()}"
        tutorCache.get(cacheKey)?.let { cachedReply ->
            _aiCacheHits.value += 1
            _tutorMessages.value = _tutorMessages.value + TutorChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = cachedReply.answer,
                isSampleDemo = cachedReply.isSampleDemo
            )
            return
        }

        viewModelScope.launch {
            val quota = consumeAiQuotaOrReport()
            if (!quota.allowed) {
                _tutorMessages.value = _tutorMessages.value + TutorChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = quota.denialReason ?: "AI rate limit reached. Review the 8 Learn Guides or try shortly.",
                    isSampleDemo = true
                )
                return@launch
            }
            quota.budgetAlertBanner?.let { _statusBanner.value = it }

            _isTutorLoading.value = true
            val startedMs = System.currentTimeMillis()
            try {
                val res = withTimeout(AiCostBudgetGuard.REQUEST_TIMEOUT_MS) {
                    aiRepo.askTutor(language, cleanQuestion, recentSignWord)
                }
                _lastAiLatencyMs.value = (System.currentTimeMillis() - startedMs).coerceAtLeast(1L)
                val reply: TutorReply? = res.getOrNull()
                if (reply != null && !reply.wasBlockedByGuard) {
                    tutorCache.put(cacheKey, reply)
                } else if (res.isFailure) {
                    _aiErrorCount.value += 1
                }
                val text = reply?.answer ?: (res.exceptionOrNull()?.localizedMessage ?: "Tutor unavailable.")
                _tutorMessages.value = _tutorMessages.value + TutorChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = text,
                    isSampleDemo = reply?.isSampleDemo ?: true
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Exception) {
                _aiErrorCount.value += 1
                _tutorMessages.value = _tutorMessages.value + TutorChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = "Tutor request timed out. Please try again or browse the Learn Guides.",
                    isSampleDemo = true
                )
            } finally {
                _isTutorLoading.value = false
            }
        }
    }

    fun refreshPersonalizedPlan(language: SignLanguage, force: Boolean = false) {
        if (_isPlanLoading.value) return
        val mastery = dashboardState.value.masteryByKey
        val signs = packsRepo.getSigns(language)
        val weak = signs.filter { s ->
            val m = mastery["${language.code}_${s.id}"]
            m != null && (!m.mastered || m.lastScore < 75)
        }
        val masteredCount = mastery.values.count { it.language == language.code && it.mastered }
        val cacheKey = Triple(language, masteredCount, weak.map { it.id })
        if (!force && lastPlanCacheKey == cacheKey && _personalizedPlan.value != null) {
            _aiCacheHits.value += 1
            return
        }
        viewModelScope.launch {
            val quota = consumeAiQuotaOrReport()
            if (!quota.allowed) {
                _planError.value = quota.denialReason
                return@launch
            }
            quota.budgetAlertBanner?.let { _statusBanner.value = it }

            _isPlanLoading.value = true
            _planError.value = null
            val startedMs = System.currentTimeMillis()
            try {
                val res = withTimeout(AiCostBudgetGuard.REQUEST_TIMEOUT_MS) {
                    aiRepo.buildPersonalizedPlan(language, weak, masteredCount)
                }
                _lastAiLatencyMs.value = (System.currentTimeMillis() - startedMs).coerceAtLeast(1L)
                res.fold(
                    onSuccess = {
                        _personalizedPlan.value = it
                        lastPlanCacheKey = cacheKey
                    },
                    onFailure = {
                        _aiErrorCount.value += 1
                        _planError.value = it.localizedMessage ?: "Could not generate personalized plan."
                    }
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                _aiErrorCount.value += 1
                _planError.value = "Plan generation timed out (${e.localizedMessage ?: "timeout"})."
            } finally {
                _isPlanLoading.value = false
            }
        }
    }

    // Parent / Teacher / Admin controls (No hardcoded "BIOMETRIC_OK" string or static "1234" PIN)
    fun recordBiometricFailure(): Boolean {
        val next = _biometricFailCount.value + 1
        _biometricFailCount.value = next
        return next >= 3
    }

    fun unlockSensitiveRoleWithBiometric() {
        _parentUnlocked.value = true
        _biometricFailCount.value = 0
        pinAttemptsLeft = 5
        pinLockoutUntilMs = 0L
    }

    fun setupParentPin(rawPin: String): Boolean {
        val digits = rawPin.trim()
        if (!digits.matches(Regex("^\\d{4,6}$"))) {
            _statusBanner.value = "Choose a 4 to 6 digit numeric Parent PIN."
            return false
        }
        val saltedHash = OtpSecurityUtils.hashSecretWithSalt(digits, secureRandom)
        viewModelScope.launch {
            settingsStore.updateSettings { it.copy(parentPinHash = saltedHash) }
        }
        _parentUnlocked.value = true
        _biometricFailCount.value = 0
        pinAttemptsLeft = 5
        return true
    }

    fun unlockSensitiveRoleWithPinOrOtp(pinOrOtp: String): Boolean {
        val now = System.currentTimeMillis()
        if (now < pinLockoutUntilMs) {
            val sec = ((pinLockoutUntilMs - now) / 1000L).coerceAtLeast(1L)
            _statusBanner.value = "Too many failed attempts. Wait ${sec}s."
            return false
        }
        val candidate = pinOrOtp.trim()
        val storedHash = dashboardState.value.settings.parentPinHash
        val activeOtp = _otpState.value
        val validPin = storedHash.isNotBlank() && OtpSecurityUtils.verifySaltedSecret(candidate, storedHash)
        val validActiveOtp = activeOtp.codeSent &&
            now <= activeOtp.expiresAtEpochMs &&
            activeOtp.otpHash.isNotBlank() &&
            OtpSecurityUtils.verifySaltedSecret(candidate, activeOtp.otpHash)

        return if (validPin || validActiveOtp) {
            _parentUnlocked.value = true
            _biometricFailCount.value = 0
            pinAttemptsLeft = 5
            pinLockoutUntilMs = 0L
            true
        } else {
            pinAttemptsLeft = (pinAttemptsLeft - 1).coerceAtLeast(0)
            if (pinAttemptsLeft == 0) {
                pinLockoutUntilMs = now + 60_000L
                pinAttemptsLeft = 5
                _statusBanner.value = "PIN locked for 60 seconds after 5 failed attempts."
            }
            false
        }
    }

    fun lockSensitiveRole() {
        _parentUnlocked.value = false
    }

    fun addTeacherClass(name: String, language: SignLanguage, categories: String) {
        val profile = dashboardState.value.profile
        val sessionOk = sessionSecurity.verifySessionToken(_activeSessionToken.value, profile.uid) is SessionValidationResult.Valid
        val roleAllowed = RoleEntitlementVerifier.evaluateRoleChange(
            isGuest = profile.isGuest,
            requestedRole = UserRole.TEACHER,
            verifiedServerClaimRole = null
        ).allowed
        if (!sessionOk || !roleAllowed || profile.isGuest || (profile.role != UserRole.TEACHER.name && profile.role != UserRole.ADMIN.name)) {
            _statusBanner.value = "Teacher access requires a verified server-issued Teacher claim."
            return
        }
        val cleanName = GeminiResponseValidator.sanitizePlainText(name, 60)
        val cleanCategories = GeminiResponseValidator.sanitizePlainText(categories, 80)
        if (cleanName.isBlank()) return
        viewModelScope.launch {
            dao.upsertTeacherClass(
                TeacherClassEntity(
                    classId = "cls_${UUID.randomUUID().toString().take(6)}",
                    teacherUid = profile.uid,
                    className = cleanName,
                    language = language.code,
                    assignedCategories = cleanCategories.ifBlank { "Greetings, Emergency" },
                    studentCount = 1,
                    avgAccuracy = 0
                )
            )
        }
    }

    fun updateFeatureFlags(transform: (FeatureFlagsState) -> FeatureFlagsState) {
        val profile = dashboardState.value.profile
        val sessionOk = sessionSecurity.verifySessionToken(_activeSessionToken.value, profile.uid) is SessionValidationResult.Valid
        val roleAllowed = RoleEntitlementVerifier.evaluateRoleChange(
            isGuest = profile.isGuest,
            requestedRole = UserRole.ADMIN,
            verifiedServerClaimRole = null
        ).allowed
        if (!sessionOk || !roleAllowed || profile.isGuest || profile.role != UserRole.ADMIN.name) {
            _statusBanner.value = "Admin access requires a verified server-issued Admin claim."
            return
        }
        _featureFlags.value = transform(_featureFlags.value)
    }

    private suspend fun currentUid(): String {
        return settingsStore.settingsFlow.first().activeUid.ifBlank { GUEST_UID }
    }

    private suspend fun persistActiveHeartbeat() {
        val uid = currentUid()
        val cur = dao.getProfileOnce(uid) ?: return
        dao.upsertProfile(cur.copy(lastActiveEpochMs = System.currentTimeMillis()))
    }

    private suspend fun flushPendingSyncJobs() {
        val uid = currentUid()
        val now = System.currentTimeMillis()
        val sys = interruptionManager.state.value
        if (!sys.isOnline || sys.isCriticalBatteryUploadBlocked) return
        val jobs = dashboardState.value.pendingJobs
        jobs.forEach { job ->
            if (now >= job.nextRetryAfterEpochMs) {
                try {
                    dao.markSyncJobCompleted(uid, job.jobId)
                } catch (e: Exception) {
                    val nextCount = job.retryCount + 1
                    val delayMs = SyncConflictResolver.nextRetryDelayMs(nextCount)
                    dao.scheduleSyncJobRetry(
                        uid = uid,
                        jobId = job.jobId,
                        retryCount = nextCount,
                        nextRetryAfterEpochMs = now + delayMs,
                        lastError = e.localizedMessage ?: "Transient sync failure"
                    )
                }
            }
        }
    }

    suspend fun mergeRemoteProgressSnapshot(remote: LanguageProgressEntity) {
        val local = dao.getLanguageProgressOnce(remote.userId, remote.language)
        if (local == null) {
            dao.upsertLanguageProgress(remote)
        } else {
            dao.upsertLanguageProgress(SyncConflictResolver.mergeProgress(local, remote))
        }
    }

    private fun normalizePhone(raw: String): String {
        return OtpSecurityUtils.normalizePhone(raw)
    }

    private fun sha256(input: String): String {
        return OtpSecurityUtils.sha256(input)
    }

    override fun onCleared() {
        super.onCleared()
        wipeCapturedFrames(FramesPurgeStatus.PURGED_ON_EXIT)
        interruptionManager.stopMonitoring()
        tts?.stop()
        tts?.shutdown()
    }

    companion object {
        const val GUEST_UID = "guest_local"
        const val DEMO_TEST_PHONE = "+919999900000"
        const val DEMO_TEST_OTP = "482910"
        const val MAX_OTP_SENDS_PER_DAY = 5
    }
}

object OtpSecurityUtils {
    private val ALLOWED_COUNTRY_CODES = listOf("+91", "+1", "+44")

    fun normalizePhone(raw: String): String {
        val trimmed = raw.trim()
        val digits = trimmed.filter { it.isDigit() }
        return if (trimmed.startsWith("+")) "+$digits" else if (digits.length == 10) "+91$digits" else "+$digits"
    }

    fun isValidAllowedPhone(normalizedPhone: String): Boolean {
        if (!normalizedPhone.startsWith("+")) return false
        val digitsOnly = normalizedPhone.drop(1)
        if (digitsOnly.length !in 10..14) return false
        return ALLOWED_COUNTRY_CODES.any { normalizedPhone.startsWith(it) }
    }

    fun hashSecretWithSalt(secret: String, random: SecureRandom = SecureRandom()): String {
        val saltBytes = ByteArray(16)
        random.nextBytes(saltBytes)
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        val digest = sha256("$salt:$secret")
        return "$salt:$digest"
    }

    fun verifySaltedSecret(candidate: String, storedSaltAndHash: String): Boolean {
        val parts = storedSaltAndHash.split(":")
        if (parts.size != 2) return false
        val salt = parts[0]
        val expectedHash = parts[1]
        if (salt.isEmpty() || expectedHash.isEmpty()) return false
        val actualHash = sha256("$salt:$candidate")
        return MessageDigest.isEqual(actualHash.toByteArray(), expectedHash.toByteArray())
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
