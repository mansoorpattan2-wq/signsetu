package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        LanguageProgressEntity::class,
        SignMasteryEntity::class,
        AttemptEntity::class,
        DraftStateEntity::class,
        PendingSyncJobEntity::class,
        FeedbackReportEntity::class,
        TeacherClassEntity::class,
        ParentLinkEntity::class,
        AuditLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class SignSetuDatabase : RoomDatabase() {
    abstract fun signSetuDao(): SignSetuDao

    companion object {
        @Volatile
        private var INSTANCE: SignSetuDatabase? = null

        val MIGRATION_2_3_STATEMENTS = listOf(
            "ALTER TABLE pending_sync_jobs ADD COLUMN nextRetryAfterEpochMs INTEGER NOT NULL DEFAULT 0",
            "ALTER TABLE pending_sync_jobs ADD COLUMN lastError TEXT NOT NULL DEFAULT ''",
            "ALTER TABLE feedback_reports ADD COLUMN reporterUid TEXT NOT NULL DEFAULT 'guest_local'",
            "ALTER TABLE audit_logs ADD COLUMN actorUid TEXT NOT NULL DEFAULT 'guest_local'"
        )

        val MIGRATION_3_4_STATEMENTS = listOf(
            "CREATE INDEX IF NOT EXISTS `idx_lang_prog_user` ON `language_progress` (`userId`)",
            "CREATE INDEX IF NOT EXISTS `idx_mastery_user` ON `sign_mastery` (`userId`)",
            "CREATE INDEX IF NOT EXISTS `idx_mastery_user_review` ON `sign_mastery` (`userId`, `nextReviewEpochMs`)",
            "CREATE INDEX IF NOT EXISTS `idx_attempts_user_ts` ON `attempts` (`userId`, `timestampEpochMs`)",
            "CREATE INDEX IF NOT EXISTS `idx_sync_user_status_created` ON `pending_sync_jobs` (`userId`, `status`, `createdAtEpochMs`)",
            "CREATE INDEX IF NOT EXISTS `idx_feedback_user_ts` ON `feedback_reports` (`reporterUid`, `timestampEpochMs`)",
            "CREATE INDEX IF NOT EXISTS `idx_teacher_uid` ON `teacher_classes` (`teacherUid`)",
            "CREATE INDEX IF NOT EXISTS `idx_parent_uid` ON `parent_links` (`parentUid`)",
            "CREATE INDEX IF NOT EXISTS `idx_audit_user_ts` ON `audit_logs` (`actorUid`, `timestampEpochMs`)"
        )

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_2_3_STATEMENTS.forEach { sql ->
                    db.execSQL(sql)
                }
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                MIGRATION_3_4_STATEMENTS.forEach { sql ->
                    db.execSQL(sql)
                }
            }
        }

        fun getInstance(context: Context): SignSetuDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SignSetuDatabase::class.java,
                    "signsetu_offline.db"
                )
                    .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
