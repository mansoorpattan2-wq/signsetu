package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.LessonCategory
import com.example.domain.model.SignLanguage
import com.example.domain.model.stringsFor
import com.example.ui.components.ResponsiveContentBox
import com.example.ui.screens.AboutCreditsScreen
import com.example.ui.screens.AccessibilitySettingsScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AiTutorAndPlanScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CameraGuideScreen
import com.example.ui.screens.CameraPracticeScreen
import com.example.ui.screens.CompareModeScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.EmergencyPackScreen
import com.example.ui.screens.FamilyDashboardScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.IntroSlidesScreen
import com.example.ui.screens.LanguageSelectorScreen
import com.example.ui.screens.LearnGuidesScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.LessonsRoadmapScreen
import com.example.ui.screens.PrivacyDashboardScreen
import com.example.ui.screens.ProfileAndRolesHubScreen
import com.example.ui.screens.ProgressAnalyticsScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.SentenceBuilderScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TeacherDashboardScreen
import kotlinx.coroutines.launch

object SignSetuRoutes {
    const val ROUTE_SPLASH = "splash"
    const val ROUTE_INTRO = "intro"
    const val ROUTE_AUTH = "auth"
    const val ROUTE_LANGUAGE_SELECTOR = "language_selector"
    const val ROUTE_HOME = "home"
    const val ROUTE_LESSONS = "lessons"
    const val ROUTE_LESSON_DETAIL = "lesson_detail/{signId}"
    const val ROUTE_CAMERA_GUIDE = "camera_guide"
    const val ROUTE_CAMERA_PRACTICE = "camera_practice/{signId}"
    const val ROUTE_PRACTICE = "practice"
    const val ROUTE_COMPARE = "compare"
    const val ROUTE_LEARN_GUIDES = "learn_guides"
    const val ROUTE_DICTIONARY = "dictionary"
    const val ROUTE_SENTENCE_BUILDER = "sentence_builder"
    const val ROUTE_EMERGENCY_PACK = "emergency_pack"
    const val ROUTE_AI_TUTOR = "ai_tutor"
    const val ROUTE_PROFILE_HUB = "profile_hub"
    const val ROUTE_ANALYTICS = "analytics"
    const val ROUTE_FAMILY = "family"
    const val ROUTE_TEACHER = "teacher"
    const val ROUTE_ADMIN = "admin"
    const val ROUTE_ACCESSIBILITY = "accessibility"
    const val ROUTE_PRIVACY = "privacy"
    const val ROUTE_ABOUT = "about"

    fun lessonDetail(signId: String) = "lesson_detail/$signId"
    fun cameraPractice(signId: String) = "camera_practice/$signId"
}

private data class TopLevelNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun SignSetuApp(
    viewModel: SignSetuViewModel
) {
    val navController = rememberNavController()
    val state by viewModel.dashboardState.collectAsStateWithLifecycle()
    val signUpDraft by viewModel.signUpDraft.collectAsStateWithLifecycle()
    val otpState by viewModel.otpState.collectAsStateWithLifecycle()
    val otpRemaining by viewModel.otpRemainingSeconds.collectAsStateWithLifecycle()
    val resendCooldown by viewModel.resendCooldownSeconds.collectAsStateWithLifecycle()
    val evalState by viewModel.evaluationState.collectAsStateWithLifecycle()
    val sentenceResult by viewModel.sentenceResult.collectAsStateWithLifecycle()
    val sentenceError by viewModel.sentenceError.collectAsStateWithLifecycle()
    val isSentenceLoading by viewModel.isSentenceLoading.collectAsStateWithLifecycle()
    val tutorMessages by viewModel.tutorMessages.collectAsStateWithLifecycle()
    val isTutorLoading by viewModel.isTutorLoading.collectAsStateWithLifecycle()
    val personalizedPlan by viewModel.personalizedPlan.collectAsStateWithLifecycle()
    val isPlanLoading by viewModel.isPlanLoading.collectAsStateWithLifecycle()
    val planError by viewModel.planError.collectAsStateWithLifecycle()
    val featureFlags by viewModel.featureFlags.collectAsStateWithLifecycle()
    val resumeCategory by viewModel.resumePromptLessonId.collectAsStateWithLifecycle()
    val threeDayBanner by viewModel.threeDayGapBanner.collectAsStateWithLifecycle()
    val isAudioPlaying by viewModel.isAudioPlaying.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val parentUnlocked by viewModel.parentUnlocked.collectAsStateWithLifecycle()
    val biometricFailCount by viewModel.biometricFailCount.collectAsStateWithLifecycle()

    val strings = stringsFor(state.settings.locale)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissStatusBanner()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val topTabs = listOf(
        TopLevelNavTab(SignSetuRoutes.ROUTE_HOME, strings.home, Icons.Default.Home, "nav_home"),
        TopLevelNavTab(SignSetuRoutes.ROUTE_LESSONS, strings.lessons, Icons.AutoMirrored.Filled.MenuBook, "nav_lessons"),
        TopLevelNavTab(SignSetuRoutes.ROUTE_PRACTICE, strings.practice, Icons.Default.FitnessCenter, "nav_practice"),
        TopLevelNavTab(SignSetuRoutes.ROUTE_COMPARE, strings.tools, Icons.AutoMirrored.Filled.CompareArrows, "nav_tools"),
        TopLevelNavTab(SignSetuRoutes.ROUTE_PROFILE_HUB, strings.profile, Icons.Default.Person, "nav_profile")
    )
    val showTopLevelNav = currentRoute in topTabs.map { it.route }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(SignSetuRoutes.ROUTE_HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openLessonCategory(category: LessonCategory) {
        val firstSign = viewModel.packsRepo
            .getSigns(state.activeLanguage)
            .firstOrNull { it.category == category }
            ?: viewModel.packsRepo.getSigns(state.activeLanguage).first()
        navController.navigate(SignSetuRoutes.lessonDetail(firstSign.id))
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar {
                        topTabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateTopTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail {
                        topTabs.forEach { tab ->
                            NavigationRailItem(
                                selected = currentRoute == tab.route,
                                onClick = { navigateTopTab(tab.route) },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                ResponsiveContentBox(
                    modifier = Modifier.weight(1f),
                    maxWidth = 840.dp
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = SignSetuRoutes.ROUTE_SPLASH
                    ) {
                        composable(SignSetuRoutes.ROUTE_SPLASH) {
                            SplashScreen(
                                reduceMotion = state.settings.reduceMotion,
                                onFinished = {
                                    val next = if (state.settings.hasCompletedOnboarding) {
                                        SignSetuRoutes.ROUTE_HOME
                                    } else {
                                        SignSetuRoutes.ROUTE_INTRO
                                    }
                                    navController.navigate(next) {
                                        popUpTo(SignSetuRoutes.ROUTE_SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_INTRO) {
                            IntroSlidesScreen(
                                onContinueToAuth = {
                                    navController.navigate(SignSetuRoutes.ROUTE_AUTH)
                                },
                                onStartGuest = {
                                    viewModel.enterGuestMode()
                                    navController.navigate(SignSetuRoutes.ROUTE_LANGUAGE_SELECTOR) {
                                        popUpTo(SignSetuRoutes.ROUTE_INTRO) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_AUTH) {
                            AuthScreen(
                                draft = signUpDraft,
                                otpState = otpState,
                                otpRemainingSec = otpRemaining,
                                resendCooldownSec = resendCooldown,
                                clipboardOtpCandidate = state.systemHealth.clipboardOtpCandidate,
                                onDraftChange = viewModel::updateSignUpDraft,
                                onRequestOtp = viewModel::requestDemoOtp,
                                onEnterOtp = viewModel::updateEnteredOtp,
                                onChangePhone = viewModel::changeOtpPhoneNumber,
                                onVerifyOtp = {
                                    viewModel.verifyDemoOtp {
                                        navController.navigate(SignSetuRoutes.ROUTE_LANGUAGE_SELECTOR) {
                                            popUpTo(SignSetuRoutes.ROUTE_AUTH) { inclusive = true }
                                        }
                                    }
                                },
                                onPasteClipboardOtp = { code ->
                                    viewModel.updateEnteredOtp(code)
                                    viewModel.interruptionManager.clearClipboardOtpCandidate()
                                },
                                onContinueGuest = {
                                    viewModel.enterGuestMode()
                                    navController.navigate(SignSetuRoutes.ROUTE_LANGUAGE_SELECTOR) {
                                        popUpTo(SignSetuRoutes.ROUTE_AUTH) { inclusive = true }
                                    }
                                },
                                onNavigateBackConfirmed = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_LANGUAGE_SELECTOR) {
                            LanguageSelectorScreen(
                                activeLanguage = state.activeLanguage,
                                progressXpByLang = SignLanguage.entries.associateWith {
                                    state.progressByLanguage[it]?.xp ?: 0
                                },
                                onSelectLanguage = { lang ->
                                    viewModel.selectLanguage(lang)
                                    viewModel.completeOnboarding()
                                    navController.navigate(SignSetuRoutes.ROUTE_HOME) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_HOME) {
                            HomeDashboardScreen(
                                state = state,
                                packsRepo = viewModel.packsRepo,
                                threeDayBanner = threeDayBanner,
                                resumeCategory = resumeCategory,
                                onDismissThreeDay = viewModel::dismissThreeDayBanner,
                                onDismissResume = viewModel::dismissResumeLessonPrompt,
                                onResumeSpeaker = {
                                    val txt = sentenceResult?.englishSentence ?: "Audio resumed safely on speaker."
                                    viewModel.speakSentenceIfPermitted(txt, state.settings.locale, forceSpeaker = true)
                                },
                                onKeepSilent = {
                                    viewModel.pauseAudioPlayback()
                                    viewModel.interruptionManager.acknowledgeNoisyAudioHandled()
                                },
                                onOpenLanguageSelector = { navController.navigate(SignSetuRoutes.ROUTE_LANGUAGE_SELECTOR) },
                                onOpenLesson = { cat -> openLessonCategory(cat) },
                                onOpenSignDetail = { signId -> navController.navigate(SignSetuRoutes.lessonDetail(signId)) },
                                onOpenCameraGuide = { navController.navigate(SignSetuRoutes.ROUTE_CAMERA_GUIDE) },
                                onOpenDictionary = { navController.navigate(SignSetuRoutes.ROUTE_DICTIONARY) },
                                onOpenLearnGuides = { navController.navigate(SignSetuRoutes.ROUTE_LEARN_GUIDES) },
                                onOpenCompare = { navigateTopTab(SignSetuRoutes.ROUTE_COMPARE) },
                                onOpenSentenceBuilder = { navController.navigate(SignSetuRoutes.ROUTE_SENTENCE_BUILDER) },
                                onOpenEmergencyPack = { navController.navigate(SignSetuRoutes.ROUTE_EMERGENCY_PACK) },
                                onOpenTutor = { navController.navigate(SignSetuRoutes.ROUTE_AI_TUTOR) }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_LESSONS) {
                            LessonsRoadmapScreen(
                                state = state,
                                packsRepo = viewModel.packsRepo,
                                onOpenLessonCategory = { cat -> openLessonCategory(cat) },
                                onOpenLearnGuides = { navController.navigate(SignSetuRoutes.ROUTE_LEARN_GUIDES) }
                            )
                        }

                        composable(
                            route = SignSetuRoutes.ROUTE_LESSON_DETAIL,
                            arguments = listOf(navArgument("signId") { type = NavType.StringType })
                        ) { entry ->
                            val signId = entry.arguments?.getString("signId").orEmpty()
                            val sign = viewModel.packsRepo.getSignById(signId)
                                ?: viewModel.packsRepo.getSigns(state.activeLanguage).first()
                            val catSigns = viewModel.packsRepo
                                .getSigns(sign.language)
                                .filter { it.category == sign.category }
                            val isBookmarked = state.masteryByKey["${sign.language.code}_${sign.id}"]?.isBookmarked == true

                            LessonDetailScreen(
                                sign = sign,
                                categorySigns = catSigns,
                                isBookmarked = isBookmarked,
                                captionsOn = state.settings.captionsAlwaysOn,
                                reduceMotion = state.settings.reduceMotion,
                                powerSaveMode = state.systemHealth.isPowerSaveMode,
                                onSelectSign = { nextSign ->
                                    navController.navigate(SignSetuRoutes.lessonDetail(nextSign.id)) {
                                        launchSingleTop = true
                                    }
                                },
                                onMarkViewed = viewModel::markSignViewed,
                                onToggleBookmark = viewModel::toggleBookmark,
                                onOpenCameraPractice = { target ->
                                    viewModel.clearEvaluationState()
                                    navController.navigate(SignSetuRoutes.cameraPractice(target.id))
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_CAMERA_GUIDE) {
                            CameraGuideScreen(
                                language = state.activeLanguage,
                                onOpenPractice = {
                                    val firstSign = viewModel.packsRepo.getSigns(state.activeLanguage).first()
                                    viewModel.clearEvaluationState()
                                    navController.navigate(SignSetuRoutes.cameraPractice(firstSign.id))
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = SignSetuRoutes.ROUTE_CAMERA_PRACTICE,
                            arguments = listOf(navArgument("signId") { type = NavType.StringType })
                        ) { entry ->
                            val signId = entry.arguments?.getString("signId").orEmpty()
                            val sign = viewModel.packsRepo.getSignById(signId)
                                ?: viewModel.packsRepo.getSigns(state.activeLanguage).first()

                            CameraPracticeScreen(
                                sign = sign,
                                evaluationState = evalState,
                                lowPowerMode = state.systemHealth.isPowerSaveMode,
                                captionsOn = state.settings.captionsAlwaysOn,
                                reduceMotion = state.settings.reduceMotion,
                                vibrationEnabled = state.settings.vibrationFeedback,
                                aiSignCheckEnabled = featureFlags.aiSignCheckEnabled,
                                onSubmitFrames = viewModel::beginSignEvaluation,
                                onSelfCompareVerdict = viewModel::recordSelfCompareAssessment,
                                onFlagWrongResult = viewModel::flagWrongEvaluation,
                                onRetry = viewModel::clearEvaluationState,
                                onWipeCapturedFrames = { viewModel.wipeCapturedFrames() },
                                onOpenGuide = { navController.navigate(SignSetuRoutes.ROUTE_CAMERA_GUIDE) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_PRACTICE) {
                            PracticeHubScreen(
                                state = state,
                                packsRepo = viewModel.packsRepo,
                                onQuizAttempt = viewModel::recordQuizAttempt,
                                onOpenShowTheSignCamera = { sign ->
                                    viewModel.clearEvaluationState()
                                    navController.navigate(SignSetuRoutes.cameraPractice(sign.id))
                                }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_COMPARE) {
                            if (featureFlags.compareModeEnabled) {
                                CompareModeScreen(
                                    packsRepo = viewModel.packsRepo,
                                    onPracticeSign = { sign ->
                                        navController.navigate(SignSetuRoutes.lessonDetail(sign.id))
                                    }
                                )
                            } else {
                                FeaturePausedCard("Compare Mode", onBack = { navController.popBackStack() })
                            }
                        }

                        composable(SignSetuRoutes.ROUTE_LEARN_GUIDES) {
                            LearnGuidesScreen(
                                language = state.activeLanguage,
                                locale = state.settings.locale,
                                packsRepo = viewModel.packsRepo,
                                onPracticeCategory = { cat -> openLessonCategory(cat) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_DICTIONARY) {
                            DictionaryScreen(
                                state = state,
                                packsRepo = viewModel.packsRepo,
                                onSelectSign = { sign -> navController.navigate(SignSetuRoutes.lessonDetail(sign.id)) },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_SENTENCE_BUILDER) {
                            if (featureFlags.sentenceBuilderEnabled) {
                                SentenceBuilderScreen(
                                    language = state.activeLanguage,
                                    locale = state.settings.locale,
                                    packsRepo = viewModel.packsRepo,
                                    result = sentenceResult,
                                    error = sentenceError,
                                    isLoading = isSentenceLoading,
                                    isAudioPlaying = isAudioPlaying,
                                    onBuildSentence = viewModel::buildSentence,
                                    onSpeak = { txt, loc -> viewModel.speakSentenceIfPermitted(txt, loc) },
                                    onPauseAudio = viewModel::pauseAudioPlayback,
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                FeaturePausedCard("Sentence Builder", onBack = { navController.popBackStack() })
                            }
                        }

                        composable(SignSetuRoutes.ROUTE_EMERGENCY_PACK) {
                            EmergencyPackScreen(
                                language = state.activeLanguage,
                                locale = state.settings.locale,
                                packsRepo = viewModel.packsRepo,
                                onPracticeSign = { sign -> navController.navigate(SignSetuRoutes.lessonDetail(sign.id)) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_AI_TUTOR) {
                            if (featureFlags.aiTutorEnabled) {
                                AiTutorAndPlanScreen(
                                    language = state.activeLanguage,
                                    messages = tutorMessages,
                                    plan = personalizedPlan,
                                    isTutorLoading = isTutorLoading,
                                    isPlanLoading = isPlanLoading,
                                    planError = planError,
                                    packsRepo = viewModel.packsRepo,
                                    onAskTutor = { q ->
                                        viewModel.askAiTutor(state.activeLanguage, q, null)
                                    },
                                    onRefreshPlan = { force -> viewModel.refreshPersonalizedPlan(state.activeLanguage, force) },
                                    onOpenSign = { sign -> navController.navigate(SignSetuRoutes.lessonDetail(sign.id)) },
                                    onBack = { navController.popBackStack() }
                                )
                            } else {
                                FeaturePausedCard("AI Tutor", onBack = { navController.popBackStack() })
                            }
                        }

                        composable(SignSetuRoutes.ROUTE_PROFILE_HUB) {
                            ProfileAndRolesHubScreen(
                                state = state,
                                onSaveProfile = viewModel::saveProfileDetails,
                                onOpenAnalytics = { navController.navigate(SignSetuRoutes.ROUTE_ANALYTICS) },
                                onOpenFamily = { navController.navigate(SignSetuRoutes.ROUTE_FAMILY) },
                                onOpenTeacher = { navController.navigate(SignSetuRoutes.ROUTE_TEACHER) },
                                onOpenAdmin = { navController.navigate(SignSetuRoutes.ROUTE_ADMIN) },
                                onOpenAccessibility = { navController.navigate(SignSetuRoutes.ROUTE_ACCESSIBILITY) },
                                onOpenPrivacy = { navController.navigate(SignSetuRoutes.ROUTE_PRIVACY) },
                                onOpenAbout = { navController.navigate(SignSetuRoutes.ROUTE_ABOUT) },
                                onOpenLanguageSelector = { navController.navigate(SignSetuRoutes.ROUTE_LANGUAGE_SELECTOR) },
                                onLogout = {
                                    viewModel.logoutToGuest()
                                    navController.navigate(SignSetuRoutes.ROUTE_AUTH)
                                },
                                onDeleteAllData = {
                                    viewModel.deleteAllMyData()
                                }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_ANALYTICS) {
                            ProgressAnalyticsScreen(
                                state = state,
                                packsRepo = viewModel.packsRepo,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_FAMILY) {
                            FamilyDashboardScreen(
                                state = state,
                                packsRepo = viewModel.packsRepo,
                                unlocked = parentUnlocked,
                                biometricFailCount = biometricFailCount,
                                onAttemptBiometric = { onFallback ->
                                    viewModel.interruptionManager.authenticateParentOrTeacher(
                                        title = "Parent / Family Unlock",
                                        subtitle = "Verify device owner to view linked child progress",
                                        onSuccess = { viewModel.unlockSensitiveRoleWithBiometric() },
                                        onFallbackToPasscodeOrOtp = onFallback
                                    )
                                },
                                onRecordBiometricFail = { viewModel.recordBiometricFailure() },
                                onSetupParentPin = viewModel::setupParentPin,
                                onVerifyPinOrOtp = viewModel::unlockSensitiveRoleWithPinOrOtp,
                                onLock = viewModel::lockSensitiveRole,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_TEACHER) {
                            TeacherDashboardScreen(
                                state = state,
                                onCreateClass = viewModel::addTeacherClass,
                                onOpenAuth = { navController.navigate(SignSetuRoutes.ROUTE_AUTH) },
                                onOpenProfile = { navigateTopTab(SignSetuRoutes.ROUTE_PROFILE_HUB) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_ADMIN) {
                            AdminDashboardScreen(
                                state = state,
                                flags = featureFlags,
                                contentVersion = viewModel.packsRepo.contentVersion,
                                onUpdateFlags = viewModel::updateFeatureFlags,
                                onOpenAuth = { navController.navigate(SignSetuRoutes.ROUTE_AUTH) },
                                onOpenProfile = { navigateTopTab(SignSetuRoutes.ROUTE_PROFILE_HUB) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_ACCESSIBILITY) {
                            val scope = androidx.compose.runtime.rememberCoroutineScope()
                            AccessibilitySettingsScreen(
                                state = state,
                                onUpdateSettings = { transform ->
                                    scope.launch {
                                        viewModel.settingsStore.updateSettings(transform)
                                    }
                                },
                                onToggleBatterySaverSim = viewModel.interruptionManager::setPowerSaveOverride,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_PRIVACY) {
                            PrivacyDashboardScreen(
                                state = state,
                                onSimulateNoisyAudio = viewModel.interruptionManager::simulateNoisyAudioForTest,
                                onSimulateBatterySaver = viewModel.interruptionManager::setPowerSaveOverride,
                                onCreateRecoveryBackup = viewModel::createLocalRecoveryBackup,
                                onRestoreRecoveryBackup = viewModel::restoreLatestRecoveryBackup,
                                onDeleteAllData = viewModel::deleteAllMyData,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(SignSetuRoutes.ROUTE_ABOUT) {
                            AboutCreditsScreen(
                                state = state,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturePausedCard(featureName: String, onBack: () -> Unit) {
    androidx.compose.material3.Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Text(
                "$featureName Paused",
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
            )
            Text(
                "This module was turned off in Admin feature flags. Re-enable it in Admin Dashboard to use it.",
                style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            androidx.compose.material3.Button(onClick = onBack) {
                Text("Go Back")
            }
        }
    }
}

