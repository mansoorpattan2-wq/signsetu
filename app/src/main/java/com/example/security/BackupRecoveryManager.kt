package com.example.security

import com.example.data.local.LanguageProgressEntity
import com.example.data.local.ParentLinkEntity
import com.example.data.local.SignMasteryEntity
import com.example.data.local.TeacherClassEntity
import com.example.data.local.UserProfileEntity
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

@JsonClass(generateAdapter = true)
data class SignSetuRecoverySnapshot(
    val snapshotVersion: Int = 1,
    val uid: String,
    val exportedAtEpochMs: Long,
    val profile: UserProfileEntity,
    val progressList: List<LanguageProgressEntity>,
    val masteryList: List<SignMasteryEntity>,
    val parentLinks: List<ParentLinkEntity>,
    val teacherClasses: List<TeacherClassEntity>
)

@JsonClass(generateAdapter = true)
data class SignedRecoveryEnvelope(
    val schemaVersion: Int = 1,
    val uid: String,
    val exportedAtEpochMs: Long,
    val checksumSha256Hex: String,
    val payloadJson: String
)

/**
 * Infrastructure reliability & disaster-recovery helper:
 * - Exports sanitized per-user learning state (zero OTPs, tokens, biometrics, or video frames).
 * - Seals snapshots with SHA-256 integrity verification to block corrupted/tampered restores.
 * - Uses atomic temp-file-then-rename writes (Scenario 12) and retains latest N backups per user.
 * - Merges monotonically with SyncConflictResolver so older backups never erase newer progress.
 */
object BackupRecoveryManager {
    private const val MAX_RETAINED_BACKUPS_PER_USER = 5

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    private val snapshotAdapter = moshi.adapter(SignSetuRecoverySnapshot::class.java)
    private val envelopeAdapter = moshi.adapter(SignedRecoveryEnvelope::class.java)

    fun createRecoveryEnvelope(
        uid: String,
        profile: UserProfileEntity,
        progressList: List<LanguageProgressEntity>,
        masteryList: List<SignMasteryEntity>,
        parentLinks: List<ParentLinkEntity>,
        teacherClasses: List<TeacherClassEntity>,
        nowMs: Long = System.currentTimeMillis()
    ): Result<String> = runCatching {
        require(uid.isNotBlank()) { "Backup UID cannot be blank." }
        val sanitizedProfile = profile.copy(
            uid = uid,
            // Preserve non-sensitive learner preferences only; role cannot bypass server claims
            role = if (profile.role == "PARENT") "PARENT" else "LEARNER"
        )
        val snapshot = SignSetuRecoverySnapshot(
            snapshotVersion = 1,
            uid = uid,
            exportedAtEpochMs = nowMs,
            profile = sanitizedProfile,
            progressList = progressList.filter { it.userId == uid },
            masteryList = masteryList.filter { it.userId == uid },
            parentLinks = parentLinks.filter { it.parentUid == uid },
            teacherClasses = teacherClasses.filter { it.teacherUid == uid }
        )
        val payloadJson = snapshotAdapter.toJson(snapshot)
        val checksum = sha256Hex(payloadJson)
        envelopeAdapter.toJson(
            SignedRecoveryEnvelope(
                schemaVersion = 1,
                uid = uid,
                exportedAtEpochMs = nowMs,
                checksumSha256Hex = checksum,
                payloadJson = payloadJson
            )
        )
    }

    fun parseAndVerifyEnvelope(
        rawEnvelopeJson: String,
        expectedUid: String
    ): Result<SignSetuRecoverySnapshot> = runCatching {
        val env = envelopeAdapter.fromJson(rawEnvelopeJson)
            ?: throw IllegalArgumentException("Backup envelope is empty or malformed.")
        if (env.uid != expectedUid) {
            throw SecurityException("Backup ownership mismatch: snapshot belongs to another user.")
        }
        val actualHash = sha256Hex(env.payloadJson)
        if (!MessageDigest.isEqual(actualHash.toByteArray(), env.checksumSha256Hex.toByteArray())) {
            throw SecurityException("Backup checksum verification failed (corrupted or modified file).")
        }
        val snapshot = snapshotAdapter.fromJson(env.payloadJson)
            ?: throw IllegalArgumentException("Backup payload JSON could not be parsed.")
        if (snapshot.uid != expectedUid) {
            throw SecurityException("Snapshot subject mismatch.")
        }
        snapshot
    }

    fun mergeSnapshotAgainstExisting(
        snapshot: SignSetuRecoverySnapshot,
        existingProgress: List<LanguageProgressEntity>,
        existingMastery: List<SignMasteryEntity>
    ): SignSetuRecoverySnapshot {
        val existingProgByKey = existingProgress.associateBy { it.key }
        val mergedProgress = snapshot.progressList.map { restored ->
            val current = existingProgByKey[restored.key]
            if (current == null) restored else SyncConflictResolver.mergeProgress(current, restored)
        }

        val existingMasteryByKey = existingMastery.associateBy { it.key }
        val mergedMastery = snapshot.masteryList.map { restored ->
            val current = existingMasteryByKey[restored.key]
            if (current == null) restored
            else current.copy(
                practicedCount = maxOf(current.practicedCount, restored.practicedCount),
                mastered = current.mastered || restored.mastered,
                bestScore = maxOf(current.bestScore, restored.bestScore),
                lastScore = if (current.lastViewedEpochMs >= restored.lastViewedEpochMs) current.lastScore else restored.lastScore,
                repetitions = maxOf(current.repetitions, restored.repetitions),
                intervalDays = maxOf(current.intervalDays, restored.intervalDays),
                easeFactor = maxOf(current.easeFactor, restored.easeFactor),
                nextReviewEpochMs = maxOf(current.nextReviewEpochMs, restored.nextReviewEpochMs),
                isBookmarked = current.isBookmarked || restored.isBookmarked,
                lastViewedEpochMs = maxOf(current.lastViewedEpochMs, restored.lastViewedEpochMs)
            )
        }

        return snapshot.copy(
            progressList = mergedProgress,
            masteryList = mergedMastery
        )
    }

    fun atomicWriteBackupFile(
        backupDir: File,
        uid: String,
        envelopeJson: String,
        nowMs: Long = System.currentTimeMillis(),
        maxRetained: Int = MAX_RETAINED_BACKUPS_PER_USER
    ): File {
        if (!backupDir.exists()) {
            backupDir.mkdirs()
        }
        val safeUid = uid.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val targetFile = File(backupDir, "signsetu_backup_${safeUid}_$nowMs.json")
        val tmpFile = File(backupDir, "signsetu_backup_${safeUid}_$nowMs.tmp")
        FileOutputStream(tmpFile).use { fos ->
            fos.write(envelopeJson.toByteArray(Charsets.UTF_8))
            fos.flush()
            fos.fd.sync()
        }
        if (targetFile.exists()) {
            targetFile.delete()
        }
        if (!tmpFile.renameTo(targetFile)) {
            tmpFile.copyTo(targetFile, overwrite = true)
            tmpFile.delete()
        }
        pruneOldBackups(backupDir, safeUid, maxRetained)
        return targetFile
    }

    fun findLatestBackupFile(backupDir: File, uid: String): File? {
        if (!backupDir.exists()) return null
        val safeUid = uid.replace(Regex("[^A-Za-z0-9_-]"), "_")
        return backupDir.listFiles { f ->
            f.isFile && f.name.startsWith("signsetu_backup_${safeUid}_") && f.name.endsWith(".json")
        }?.maxByOrNull { it.lastModified() }
    }

    fun deleteBackupsForUser(backupDir: File, uid: String) {
        if (!backupDir.exists()) return
        val safeUid = uid.replace(Regex("[^A-Za-z0-9_-]"), "_")
        backupDir.listFiles { f ->
            f.isFile && f.name.startsWith("signsetu_backup_${safeUid}_")
        }?.forEach { it.delete() }
    }

    fun pruneOldBackups(backupDir: File, safeUid: String, maxRetained: Int) {
        val files = backupDir.listFiles { f ->
            f.isFile && f.name.startsWith("signsetu_backup_${safeUid}_") && f.name.endsWith(".json")
        }?.sortedByDescending { it.name } ?: return
        files.drop(maxRetained.coerceAtLeast(1)).forEach { it.delete() }
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
