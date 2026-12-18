package com.example.security

import com.example.data.local.LanguageProgressEntity
import com.example.domain.model.UserRole
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Cryptographic session verification, single-use OTP tracking, role entitlement guard,
 * and offline-to-cloud sync conflict resolution.
 *
 * Pure Kotlin + Java crypto so all security invariants run in fast JVM unit tests
 * as well as on Android devices. On Android builds, session keys are initialized from
 * Keystore-backed or ephemeral high-entropy bytes rather than hardcoded constants.
 */
data class SignedSessionToken(
    val tokenId: String,
    val uid: String,
    val role: UserRole,
    val issuedAtEpochMs: Long,
    val expiresAtEpochMs: Long,
    val refreshId: String,
    val signatureHex: String
)

sealed class SessionValidationResult {
    data class Valid(val token: SignedSessionToken) : SessionValidationResult()
    data class Rejected(val reason: String) : SessionValidationResult()
}

data class RoleEntitlementDecision(
    val allowed: Boolean,
    val effectiveRole: UserRole,
    val reason: String
)

class SessionSecurityManager(
    secretKeyBytes: ByteArray = ByteArray(32).also { SecureRandom().nextBytes(it) },
    private val defaultTtlMs: Long = 15 * 60 * 1000L // 15 minutes short-lived session token
) {
    private val hmacKeySpec = SecretKeySpec(secretKeyBytes.copyOf(), "HmacSHA256")
    private val revokedTokenIds = ConcurrentHashMap.newKeySet<String>()
    private val consumedOtpDigests = ConcurrentHashMap.newKeySet<String>()

    fun issueSessionToken(
        uid: String,
        role: UserRole = UserRole.LEARNER,
        nowMs: Long = System.currentTimeMillis(),
        ttlMs: Long = defaultTtlMs
    ): SignedSessionToken {
        val tokenId = UUID.randomUUID().toString()
        val refreshId = UUID.randomUUID().toString()
        val expiresAt = nowMs + ttlMs.coerceAtLeast(1_000L)
        val payload = canonicalPayload(tokenId, uid, role.name, nowMs, expiresAt, refreshId)
        val sig = signHmac(payload)
        return SignedSessionToken(
            tokenId = tokenId,
            uid = uid,
            role = role,
            issuedAtEpochMs = nowMs,
            expiresAtEpochMs = expiresAt,
            refreshId = refreshId,
            signatureHex = sig
        )
    }

    fun verifySessionToken(
        token: SignedSessionToken?,
        expectedUid: String,
        nowMs: Long = System.currentTimeMillis()
    ): SessionValidationResult {
        if (token == null) {
            return SessionValidationResult.Rejected("Missing active session token.")
        }
        if (token.uid.isBlank() || token.uid != expectedUid) {
            return SessionValidationResult.Rejected("Session token subject mismatch.")
        }
        if (revokedTokenIds.contains(token.tokenId)) {
            return SessionValidationResult.Rejected("Session token was revoked on sign-out.")
        }
        if (nowMs > token.expiresAtEpochMs) {
            return SessionValidationResult.Rejected("Session token expired; please refresh or sign in.")
        }
        val expectedSig = signHmac(
            canonicalPayload(
                token.tokenId,
                token.uid,
                token.role.name,
                token.issuedAtEpochMs,
                token.expiresAtEpochMs,
                token.refreshId
            )
        )
        if (!MessageDigest.isEqual(expectedSig.toByteArray(), token.signatureHex.toByteArray())) {
            return SessionValidationResult.Rejected("Session token signature tampered or invalid.")
        }
        return SessionValidationResult.Valid(token)
    }

    fun refreshSessionToken(
        current: SignedSessionToken,
        nowMs: Long = System.currentTimeMillis()
    ): SignedSessionToken? {
        val verified = verifySessionToken(current, current.uid, nowMs)
        if (verified is SessionValidationResult.Rejected) {
            return null
        }
        // Rotate refresh & token IDs and revoke the superseded token ID
        revokedTokenIds.add(current.tokenId)
        return issueSessionToken(
            uid = current.uid,
            role = current.role,
            nowMs = nowMs
        )
    }

    fun revokeToken(token: SignedSessionToken?) {
        if (token != null) {
            revokedTokenIds.add(token.tokenId)
        }
    }

    /**
     * Marks an OTP hash as consumed on first successful verification so replay attempts
     * with the same OTP hash or intercepted draft are deterministically rejected.
     */
    fun consumeSingleUseOtp(otpHash: String): Boolean {
        if (otpHash.isBlank()) return false
        return consumedOtpDigests.add(otpHash)
    }

    fun isOtpAlreadyConsumed(otpHash: String): Boolean {
        return otpHash.isBlank() || consumedOtpDigests.contains(otpHash)
    }

    private fun canonicalPayload(
        tokenId: String,
        uid: String,
        role: String,
        issuedAt: Long,
        expiresAt: Long,
        refreshId: String
    ): String = "$tokenId|$uid|$role|$issuedAt|$expiresAt|$refreshId"

    private fun signHmac(payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(hmacKeySpec)
        return mac.doFinal(payload.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
}

/**
 * Enforces least-privilege role rules on the client:
 * - Guest accounts are strictly pinned to LEARNER.
 * - Signed-in accounts may toggle between LEARNER and PARENT locally.
 * - TEACHER and ADMIN CANNOT be self-assigned in client UI without a verified server-issued
 *   claim (e.g., Firebase Auth Custom Claims + Firestore rules).
 */
object RoleEntitlementVerifier {
    fun evaluateRoleChange(
        isGuest: Boolean,
        requestedRole: UserRole,
        verifiedServerClaimRole: UserRole? = null
    ): RoleEntitlementDecision {
        if (isGuest && requestedRole != UserRole.LEARNER) {
            return RoleEntitlementDecision(
                allowed = false,
                effectiveRole = UserRole.LEARNER,
                reason = "Guest mode is restricted to Learner access. Sign in with Phone OTP for Parent access."
            )
        }
        return when (requestedRole) {
            UserRole.LEARNER, UserRole.PARENT -> RoleEntitlementDecision(
                allowed = true,
                effectiveRole = requestedRole,
                reason = "${requestedRole.label} role enabled."
            )
            UserRole.TEACHER, UserRole.ADMIN -> {
                if (verifiedServerClaimRole == requestedRole || verifiedServerClaimRole == UserRole.ADMIN) {
                    RoleEntitlementDecision(
                        allowed = true,
                        effectiveRole = requestedRole,
                        reason = "Server-verified ${requestedRole.label} claim confirmed."
                    )
                } else {
                    RoleEntitlementDecision(
                        allowed = false,
                        effectiveRole = UserRole.LEARNER,
                        reason = "${requestedRole.label} elevation cannot be self-assigned on-device. Requires Firebase Auth Custom Claims + backend provisioning."
                    )
                }
            }
        }
    }
}

object SyncConflictResolver {
    /**
     * Deterministic monotone merge when local offline progress collides with remote state.
     * Prevents XP, coins, streak, or daily sign counts from regressing across multi-device sync.
     */
    fun mergeProgress(
        local: LanguageProgressEntity,
        remote: LanguageProgressEntity
    ): LanguageProgressEntity {
        require(local.userId == remote.userId && local.language == remote.language) {
            "Cannot merge progress across mismatched userId or language."
        }
        val mergedXp = maxOf(local.xp, remote.xp)
        val mergedLevel = (mergedXp / 100) + 1
        val sameDay = local.lastPracticeDayEpoch == remote.lastPracticeDayEpoch
        val mergedDailyDone = if (sameDay) {
            maxOf(local.dailySignsDone, remote.dailySignsDone)
        } else if (local.lastPracticeDayEpoch > remote.lastPracticeDayEpoch) {
            local.dailySignsDone
        } else {
            remote.dailySignsDone
        }
        return local.copy(
            xp = mergedXp,
            coins = maxOf(local.coins, remote.coins),
            level = maxOf(mergedLevel, maxOf(local.level, remote.level)),
            streakDays = maxOf(local.streakDays, remote.streakDays),
            dailyGoalTarget = maxOf(local.dailyGoalTarget, remote.dailyGoalTarget),
            dailySignsDone = mergedDailyDone,
            lastPracticeDayEpoch = maxOf(local.lastPracticeDayEpoch, remote.lastPracticeDayEpoch),
            streakGraceUsedAtEpochMs = maxOf(local.streakGraceUsedAtEpochMs, remote.streakGraceUsedAtEpochMs)
        )
    }

    fun nextRetryDelayMs(retryCount: Int): Long {
        val clamped = retryCount.coerceIn(0, 8)
        return (2_000L shl clamped).coerceAtMost(300_000L) // 2s -> 4s -> 8s ... max 5m
    }
}
