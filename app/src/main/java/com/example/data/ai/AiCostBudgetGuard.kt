package com.example.data.ai

import java.util.concurrent.TimeUnit

data class AiQuotaCheckResult(
    val allowed: Boolean,
    val nextMinuteCount: Int,
    val nextMinuteWindowStartMs: Long,
    val nextDailyCount: Int,
    val nextDailyEpochDay: Long,
    val nextMonthlyCount: Int,
    val nextMonthlyEpochMonth: Long,
    val budgetAlertBanner: String? = null,
    val denialReason: String? = null
)

/**
 * Pure Kotlin API cost, quota, budget alert, and bounded response cache controller.
 * Keeps per-user minute, daily, and monthly budgets consistent across Sign Check,
 * Sentence Builder, AI Tutor, and Personalized Plan.
 */
object AiCostBudgetGuard {
    const val MAX_PER_MINUTE = 8
    const val MAX_PER_DAY = 60
    const val MAX_PER_MONTH = 600
    const val REQUEST_TIMEOUT_MS = 12_000L
    const val CACHE_MAX_ENTRIES = 25

    fun evaluateAndConsumeQuota(
        nowMs: Long,
        callsThisMinute: Int,
        minuteWindowStartMs: Long,
        dailyCount: Int,
        dailyEpochDay: Long,
        monthlyCount: Int,
        monthlyEpochMonth: Long
    ): AiQuotaCheckResult {
        val today = nowMs / TimeUnit.DAYS.toMillis(1)
        val currentMonthWindow = today / 30L
        val sameMinute = (nowMs - minuteWindowStartMs) < 60_000L
        val curMin = if (sameMinute) callsThisMinute else 0
        val curDay = if (dailyEpochDay == today) dailyCount else 0
        val curMonth = if (monthlyEpochMonth == currentMonthWindow) monthlyCount else 0

        if (curMin >= MAX_PER_MINUTE) {
            return AiQuotaCheckResult(
                allowed = false,
                nextMinuteCount = curMin,
                nextMinuteWindowStartMs = if (sameMinute) minuteWindowStartMs else nowMs,
                nextDailyCount = curDay,
                nextDailyEpochDay = today,
                nextMonthlyCount = curMonth,
                nextMonthlyEpochMonth = currentMonthWindow,
                denialReason = "Per-minute AI limit reached ($curMin/$MAX_PER_MINUTE). Wait a minute or use Self-Compare."
            )
        }
        if (curDay >= MAX_PER_DAY) {
            return AiQuotaCheckResult(
                allowed = false,
                nextMinuteCount = curMin,
                nextMinuteWindowStartMs = if (sameMinute) minuteWindowStartMs else nowMs,
                nextDailyCount = curDay,
                nextDailyEpochDay = today,
                nextMonthlyCount = curMonth,
                nextMonthlyEpochMonth = currentMonthWindow,
                denialReason = "Daily AI quota reached ($curDay/$MAX_PER_DAY). Cached lessons & Self-Compare remain available."
            )
        }
        if (curMonth >= MAX_PER_MONTH) {
            return AiQuotaCheckResult(
                allowed = false,
                nextMinuteCount = curMin,
                nextMinuteWindowStartMs = if (sameMinute) minuteWindowStartMs else nowMs,
                nextDailyCount = curDay,
                nextDailyEpochDay = today,
                nextMonthlyCount = curMonth,
                nextMonthlyEpochMonth = currentMonthWindow,
                denialReason = "Monthly AI budget cap reached ($curMonth/$MAX_PER_MONTH). Offline features stay unlocked."
            )
        }

        val nextMin = curMin + 1
        val nextDay = curDay + 1
        val nextMonth = curMonth + 1
        val alert = when {
            nextDay == (MAX_PER_DAY * 80) / 100 ->
                "AI Budget Alert: 80% of daily quota used ($nextDay/$MAX_PER_DAY calls)."
            nextMonth == (MAX_PER_MONTH * 80) / 100 ->
                "AI Budget Alert: 80% of monthly budget used ($nextMonth/$MAX_PER_MONTH calls)."
            else -> null
        }

        return AiQuotaCheckResult(
            allowed = true,
            nextMinuteCount = nextMin,
            nextMinuteWindowStartMs = if (sameMinute) minuteWindowStartMs else nowMs,
            nextDailyCount = nextDay,
            nextDailyEpochDay = today,
            nextMonthlyCount = nextMonth,
            nextMonthlyEpochMonth = currentMonthWindow,
            budgetAlertBanner = alert
        )
    }

    class BoundedLruCache<K, V>(private val maxEntries: Int = CACHE_MAX_ENTRIES) {
        private val map = object : LinkedHashMap<K, V>(maxEntries + 1, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, V>?): Boolean {
                return size > maxEntries
            }
        }

        @Synchronized
        fun get(key: K): V? = map[key]

        @Synchronized
        fun put(key: K, value: V) {
            map[key] = value
        }

        @Synchronized
        fun size(): Int = map.size

        @Synchronized
        fun clear() {
            map.clear()
        }
    }
}
