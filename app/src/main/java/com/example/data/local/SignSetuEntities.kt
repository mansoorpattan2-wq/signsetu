package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val uid: String = "guest_local",
    val displayName: String = "Guest Learner",
    val phoneNumberMasked: String = "",
    val ageGroup: String = "18+",
    val avatarId: String = "bridge_1",
    val learningGoal: String = "Family",
    val experienceLevel: String = "Beginner",
    val role: String = "LEARNER",
    val parentalConsentVerified: Boolean = false,
    val isGuest: Boolean = true,
    val activeLanguage: String = "ISL",
    val lastActiveEpochMs: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "language_progress",
    indices = [Index(value = ["userId"], name = "idx_lang_prog_user")]
)
data class LanguageProgressEntity(
    @PrimaryKey val key: String, // "${userId}_${language}" for strict per-user isolation
    val userId: String = "guest_local",
    val language: String,
    val xp: Int = 0,
    val coins: Int = 0,
    val level: Int = 1,
    val streakDays: Int = 1,
    val dailyGoalTarget: Int = 5,
    val dailySignsDone: Int = 0,
    val lastPracticeDayEpoch: Long = 0L,
    val streakGraceUsedAtEpochMs: Long = 0L
) {
    constructor(language: String, userId: String = "guest_local") : this(
        key = "${userId}_${language}",
        userId = userId,
        language = language
    )
}

@Entity(
    tableName = "sign_mastery",
    indices = [
        Index(value = ["userId"], name = "idx_mastery_user"),
        Index(value = ["userId", "nextReviewEpochMs"], name = "idx_mastery_user_review")
    ]
)
data class SignMasteryEntity(
    @PrimaryKey val key: String, // "${userId}_${language}_${signId}"
    val userId: String = "guest_local",
    val language: String,
    val signId: String,
    val practicedCount: Int = 0,
    val mastered: Boolean = false,
    val bestScore: Int = 0,
    val lastScore: Int = 0,
    val repetitions: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Float = 2.5f,
    val nextReviewEpochMs: Long = 0L,
    val isBookmarked: Boolean = false,
    val lastViewedEpochMs: Long = 0L
)

@Entity(
    tableName = "attempts",
    indices = [Index(value = ["userId", "timestampEpochMs"], name = "idx_attempts_user_ts")]
)
data class AttemptEntity(
    @PrimaryKey val idempotencyKey: String,
    val userId: String = "guest_local",
    val language: String,
    val signId: String,
    val score: Int,
    val confidence: Double,
    val isCorrect: Boolean,
    val isSelfCompared: Boolean,
    val isFlagged: Boolean,
    val timestampEpochMs: Long,
    val synced: Boolean
)

@Entity(tableName = "draft_state")
data class DraftStateEntity(
    @PrimaryKey val draftKey: String,
    val payloadJson: String,
    val updatedAtEpochMs: Long,
    val expiresAtEpochMs: Long
)

@Entity(
    tableName = "pending_sync_jobs",
    indices = [Index(value = ["userId", "status", "createdAtEpochMs"], name = "idx_sync_user_status_created")]
)
data class PendingSyncJobEntity(
    @PrimaryKey val jobId: String,
    val userId: String = "guest_local",
    val idempotencyKey: String,
    val jobType: String,
    val payloadJson: String,
    val status: String, // PENDING, RETRY_SCHEDULED, COMPLETED, FAILED
    val retryCount: Int = 0,
    val createdAtEpochMs: Long,
    val nextRetryAfterEpochMs: Long = 0L,
    val lastError: String = ""
)

@Entity(
    tableName = "feedback_reports",
    indices = [Index(value = ["reporterUid", "timestampEpochMs"], name = "idx_feedback_user_ts")]
)
data class FeedbackReportEntity(
    @PrimaryKey val reportId: String,
    val reporterUid: String = "guest_local",
    val language: String,
    val signId: String,
    val score: Int,
    val confidence: Double,
    val reason: String,
    val timestampEpochMs: Long
)

@Entity(
    tableName = "teacher_classes",
    indices = [Index(value = ["teacherUid"], name = "idx_teacher_uid")]
)
data class TeacherClassEntity(
    @PrimaryKey val classId: String,
    val teacherUid: String = "guest_local",
    val className: String,
    val language: String,
    val assignedCategories: String,
    val studentCount: Int,
    val avgAccuracy: Int
)

@Entity(
    tableName = "parent_links",
    indices = [Index(value = ["parentUid"], name = "idx_parent_uid")]
)
data class ParentLinkEntity(
    @PrimaryKey val linkId: String,
    val parentUid: String = "guest_local",
    val childName: String,
    val childAgeGroup: String,
    val linkCode: String,
    val consentApproved: Boolean,
    val dailyTimeLimitMinutes: Int
)

@Entity(
    tableName = "audit_logs",
    indices = [Index(value = ["actorUid", "timestampEpochMs"], name = "idx_audit_user_ts")]
)
data class AuditLogEntity(
    @PrimaryKey val logId: String,
    val actorUid: String = "guest_local",
    val eventType: String,
    val summary: String,
    val timestampEpochMs: Long
)
