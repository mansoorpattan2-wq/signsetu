package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SignSetuDao {
    // User Profile (strictly scoped by uid)
    @Query("SELECT * FROM user_profile WHERE uid = :uid LIMIT 1")
    fun observeProfile(uid: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE uid = :uid LIMIT 1")
    suspend fun getProfileOnce(uid: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Language Progress (isolated per userId AND per language ISL / ASL / BSL)
    @Query("SELECT * FROM language_progress WHERE userId = :uid")
    fun observeAllLanguageProgress(uid: String): Flow<List<LanguageProgressEntity>>

    @Query("SELECT * FROM language_progress WHERE userId = :uid AND language = :language LIMIT 1")
    suspend fun getLanguageProgressOnce(uid: String, language: String): LanguageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLanguageProgress(progress: LanguageProgressEntity)

    // Sign Mastery & Dictionary Bookmarks / Recents / Spaced Repetition (isolated per userId)
    @Query("SELECT * FROM sign_mastery WHERE userId = :uid")
    fun observeAllMastery(uid: String): Flow<List<SignMasteryEntity>>

    @Query("SELECT * FROM sign_mastery WHERE `key` = :key LIMIT 1")
    suspend fun getMasteryOnce(key: String): SignMasteryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMastery(mastery: SignMasteryEntity)

    // Attempts (Idempotency-keyed + userId isolated + bounded/paginated)
    @Query("SELECT * FROM attempts WHERE userId = :uid ORDER BY timestampEpochMs DESC LIMIT 50")
    fun observeRecentAttempts(uid: String): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts WHERE userId = :uid ORDER BY timestampEpochMs DESC LIMIT :limit OFFSET :offset")
    suspend fun getAttemptsPage(uid: String, limit: Int, offset: Int): List<AttemptEntity>

    @Query("SELECT * FROM attempts WHERE idempotencyKey = :key AND userId = :uid LIMIT 1")
    suspend fun getAttemptByIdempotencyKey(uid: String, key: String): AttemptEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttemptIfNew(attempt: AttemptEntity): Long

    @Query("UPDATE attempts SET isFlagged = 1 WHERE idempotencyKey = :key AND userId = :uid")
    suspend fun markAttemptFlagged(uid: String, key: String)

    // Atomic Reward & Progress Commit (Scenario 1 & 12: WAL + Transaction + Idempotency)
    @Transaction
    suspend fun recordAttemptAndProgressAtomically(
        attempt: AttemptEntity,
        xpDelta: Int,
        coinsDelta: Int,
        todayEpochDay: Long,
        nextReviewEpochMs: Long
    ): Boolean {
        val insertedId = insertAttemptIfNew(attempt)
        if (insertedId == -1L) {
            return false
        }

        val uid = attempt.userId
        val masteryKey = "${uid}_${attempt.language}_${attempt.signId}"
        val existingMastery = getMasteryOnce(masteryKey)
        val newPracticed = (existingMastery?.practicedCount ?: 0) + 1
        val newBest = maxOf(existingMastery?.bestScore ?: 0, attempt.score)
        val newReps = if (attempt.isCorrect) (existingMastery?.repetitions ?: 0) + 1 else 0
        val newInterval = when {
            !attempt.isCorrect -> 1
            newReps == 1 -> 1
            newReps == 2 -> 3
            else -> ((existingMastery?.intervalDays ?: 1) * 2).coerceAtMost(30)
        }
        val masteredNow = (existingMastery?.mastered == true) || (attempt.isCorrect && attempt.score >= 75)

        upsertMastery(
            SignMasteryEntity(
                key = masteryKey,
                userId = uid,
                language = attempt.language,
                signId = attempt.signId,
                practicedCount = newPracticed,
                mastered = masteredNow,
                bestScore = newBest,
                lastScore = attempt.score,
                repetitions = newReps,
                intervalDays = newInterval,
                easeFactor = existingMastery?.easeFactor ?: 2.5f,
                nextReviewEpochMs = nextReviewEpochMs,
                isBookmarked = existingMastery?.isBookmarked ?: false,
                lastViewedEpochMs = attempt.timestampEpochMs
            )
        )

        val currentProg = getLanguageProgressOnce(uid, attempt.language)
            ?: LanguageProgressEntity(language = attempt.language, userId = uid)
        val newXp = currentProg.xp + xpDelta
        val newCoins = currentProg.coins + coinsDelta
        val newLevel = (newXp / 100) + 1
        val isNewDay = currentProg.lastPracticeDayEpoch != todayEpochDay
        val newDailyDone = if (isNewDay) 1 else currentProg.dailySignsDone + 1
        val newStreak = when {
            currentProg.lastPracticeDayEpoch == 0L -> 1
            currentProg.lastPracticeDayEpoch == todayEpochDay -> currentProg.streakDays
            todayEpochDay - currentProg.lastPracticeDayEpoch <= 1L -> currentProg.streakDays + 1
            else -> 1
        }

        upsertLanguageProgress(
            currentProg.copy(
                xp = newXp,
                coins = newCoins,
                level = newLevel,
                streakDays = newStreak,
                dailySignsDone = newDailyDone,
                lastPracticeDayEpoch = todayEpochDay
            )
        )
        return true
    }

    // Draft State (Scenarios 4, 5, 7, 13)
    @Query("SELECT * FROM draft_state WHERE draftKey = :key LIMIT 1")
    suspend fun getDraft(key: String): DraftStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: DraftStateEntity)

    @Query("DELETE FROM draft_state WHERE draftKey = :key")
    suspend fun deleteDraft(key: String)

    @Query("DELETE FROM draft_state WHERE expiresAtEpochMs < :nowMs")
    suspend fun deleteExpiredDrafts(nowMs: Long)

    // Pending Sync Queue (userId isolated)
    @Query("SELECT * FROM pending_sync_jobs WHERE userId = :uid AND status != 'COMPLETED' ORDER BY createdAtEpochMs ASC")
    fun observePendingSyncJobs(uid: String): Flow<List<PendingSyncJobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSyncJob(job: PendingSyncJobEntity)

    @Query("UPDATE pending_sync_jobs SET status = 'COMPLETED', lastError = '' WHERE jobId = :jobId AND userId = :uid")
    suspend fun markSyncJobCompleted(uid: String, jobId: String)

    @Query("UPDATE pending_sync_jobs SET status = 'RETRY_SCHEDULED', retryCount = :retryCount, nextRetryAfterEpochMs = :nextRetryAfterEpochMs, lastError = :lastError WHERE jobId = :jobId AND userId = :uid")
    suspend fun scheduleSyncJobRetry(
        uid: String,
        jobId: String,
        retryCount: Int,
        nextRetryAfterEpochMs: Long,
        lastError: String
    )

    // Feedback Reports (Zero video/frames/PII, scoped per user + bounded)
    @Query("SELECT * FROM feedback_reports WHERE reporterUid = :uid ORDER BY timestampEpochMs DESC LIMIT 50")
    fun observeFeedbackReports(uid: String): Flow<List<FeedbackReportEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedbackReport(report: FeedbackReportEntity)

    // Teacher Classes & Parent Links (owner isolated!)
    @Query("SELECT * FROM teacher_classes WHERE teacherUid = :uid")
    fun observeTeacherClasses(uid: String): Flow<List<TeacherClassEntity>>

    @Query("SELECT * FROM teacher_classes WHERE teacherUid = :uid")
    suspend fun getTeacherClassesOnce(uid: String): List<TeacherClassEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTeacherClass(teacherClass: TeacherClassEntity)

    @Query("SELECT * FROM parent_links WHERE parentUid = :uid")
    fun observeParentLinks(uid: String): Flow<List<ParentLinkEntity>>

    @Query("SELECT * FROM parent_links WHERE parentUid = :uid")
    suspend fun getParentLinksOnce(uid: String): List<ParentLinkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertParentLink(link: ParentLinkEntity)

    // Audit Logs (Zero PII stored, scoped per actorUid + bounded/paginated)
    @Query("SELECT * FROM audit_logs WHERE actorUid = :uid ORDER BY timestampEpochMs DESC LIMIT 40")
    fun observeAuditLogs(uid: String): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs WHERE actorUid = :uid ORDER BY timestampEpochMs DESC LIMIT :limit OFFSET :offset")
    suspend fun getAuditLogsPage(uid: String, limit: Int, offset: Int): List<AuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLogEntity)

    // Snapshot Export & Atomic Restore Helpers
    @Query("SELECT * FROM language_progress WHERE userId = :uid")
    suspend fun getAllLanguageProgressOnce(uid: String): List<LanguageProgressEntity>

    @Query("SELECT * FROM sign_mastery WHERE userId = :uid")
    suspend fun getAllMasteryOnce(uid: String): List<SignMasteryEntity>

    @Transaction
    suspend fun restoreSnapshotAtomically(
        profile: UserProfileEntity,
        progressList: List<LanguageProgressEntity>,
        masteryList: List<SignMasteryEntity>,
        parentLinks: List<ParentLinkEntity>,
        teacherClasses: List<TeacherClassEntity>
    ) {
        upsertProfile(profile)
        progressList.forEach { upsertLanguageProgress(it) }
        masteryList.forEach { upsertMastery(it) }
        parentLinks.forEach { upsertParentLink(it) }
        teacherClasses.forEach { upsertTeacherClass(it) }
    }

    // Full Privacy Data Deletion for active user (strictly isolated — never deletes another account's data!)
    @Transaction
    suspend fun deleteUserAccountData(uid: String) {
        deleteProfileForUser(uid)
        deleteProgressForUser(uid)
        deleteMasteryForUser(uid)
        deleteAttemptsForUser(uid)
        deleteSyncJobsForUser(uid)
        deleteParentLinksForUser(uid)
        deleteTeacherClassesForUser(uid)
        deleteFeedbackReportsForUser(uid)
        deleteAuditLogsForUser(uid)
        deleteDraft("lesson_progress_$uid")
        deleteDraft("signup_$uid")
        deleteDraft("otp_$uid")
    }

    @Transaction
    suspend fun deleteAllUserData() {
        clearProfile()
        clearLanguageProgress()
        clearSignMastery()
        clearAttempts()
        clearDrafts()
        clearSyncJobs()
        clearFeedbackReports()
        clearParentLinks()
        clearTeacherClasses()
        clearAuditLogs()
    }

    @Query("DELETE FROM user_profile WHERE uid = :uid")
    suspend fun deleteProfileForUser(uid: String)

    @Query("DELETE FROM language_progress WHERE userId = :uid")
    suspend fun deleteProgressForUser(uid: String)

    @Query("DELETE FROM sign_mastery WHERE userId = :uid")
    suspend fun deleteMasteryForUser(uid: String)

    @Query("DELETE FROM attempts WHERE userId = :uid")
    suspend fun deleteAttemptsForUser(uid: String)

    @Query("DELETE FROM pending_sync_jobs WHERE userId = :uid")
    suspend fun deleteSyncJobsForUser(uid: String)

    @Query("DELETE FROM parent_links WHERE parentUid = :uid")
    suspend fun deleteParentLinksForUser(uid: String)

    @Query("DELETE FROM teacher_classes WHERE teacherUid = :uid")
    suspend fun deleteTeacherClassesForUser(uid: String)

    @Query("DELETE FROM feedback_reports WHERE reporterUid = :uid")
    suspend fun deleteFeedbackReportsForUser(uid: String)

    @Query("DELETE FROM audit_logs WHERE actorUid = :uid")
    suspend fun deleteAuditLogsForUser(uid: String)

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()

    @Query("DELETE FROM language_progress")
    suspend fun clearLanguageProgress()

    @Query("DELETE FROM sign_mastery")
    suspend fun clearSignMastery()

    @Query("DELETE FROM attempts")
    suspend fun clearAttempts()

    @Query("DELETE FROM draft_state")
    suspend fun clearDrafts()

    @Query("DELETE FROM pending_sync_jobs")
    suspend fun clearSyncJobs()

    @Query("DELETE FROM feedback_reports")
    suspend fun clearFeedbackReports()

    @Query("DELETE FROM parent_links")
    suspend fun clearParentLinks()

    @Query("DELETE FROM teacher_classes")
    suspend fun clearTeacherClasses()

    @Query("DELETE FROM audit_logs")
    suspend fun clearAuditLogs()
}
