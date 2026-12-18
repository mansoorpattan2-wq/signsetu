package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLocale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "signsetu_settings")

data class AppSettings(
    val activeUid: String = "guest_local",
    val hasCompletedOnboarding: Boolean = false,
    val darkTheme: Boolean = false,
    val highContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    val textScale: Float = 1.0f,
    val captionsAlwaysOn: Boolean = true,
    val vibrationFeedback: Boolean = true,
    val voiceOptionalEnabled: Boolean = false,
    val remindersEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val locale: AppLocale = AppLocale.EN,
    val biometricLockForSensitiveRoles: Boolean = false,
    val parentPinHash: String = "",
    val aiCallsThisMinute: Int = 0,
    val aiMinuteWindowStartMs: Long = 0L,
    val aiDailyCallCount: Int = 0,
    val aiDailyEpochDay: Long = 0L,
    val aiMonthlyCallCount: Int = 0,
    val aiMonthlyEpochMonth: Long = 0L,
    val otpDailySendCount: Int = 0,
    val otpDailyEpochDay: Long = 0L,
    val confidenceThreshold: Double = 0.65,
    val activeContentVersion: String = "1.0.0"
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val ACTIVE_UID = stringPreferencesKey("active_uid")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val CAPTIONS_ON = booleanPreferencesKey("captions_on")
        val VIBRATION = booleanPreferencesKey("vibration")
        val VOICE_OPTIONAL = booleanPreferencesKey("voice_optional")
        val REMINDERS = booleanPreferencesKey("reminders")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val LOCALE = stringPreferencesKey("locale")
        val BIOMETRIC_LOCK = booleanPreferencesKey("biometric_lock")
        val PARENT_PIN_HASH = stringPreferencesKey("parent_pin_hash")
        val AI_CALLS_MIN = intPreferencesKey("ai_calls_min")
        val AI_MIN_WINDOW = longPreferencesKey("ai_min_window")
        val AI_DAILY_CALLS = intPreferencesKey("ai_daily_calls")
        val AI_DAILY_DAY = longPreferencesKey("ai_daily_day")
        val AI_MONTHLY_CALLS = intPreferencesKey("ai_monthly_calls")
        val AI_MONTHLY_EPOCH = longPreferencesKey("ai_monthly_epoch")
        val OTP_DAILY_COUNT = intPreferencesKey("otp_daily_count")
        val OTP_DAILY_DAY = longPreferencesKey("otp_daily_day")
        val CONFIDENCE_THRESHOLD = floatPreferencesKey("confidence_threshold")
    }

    private fun Preferences.toAppSettings(): AppSettings = AppSettings(
        activeUid = this[Keys.ACTIVE_UID] ?: "guest_local",
        hasCompletedOnboarding = this[Keys.ONBOARDING_DONE] ?: false,
        darkTheme = this[Keys.DARK_THEME] ?: false,
        highContrast = this[Keys.HIGH_CONTRAST] ?: false,
        reduceMotion = this[Keys.REDUCE_MOTION] ?: false,
        textScale = this[Keys.TEXT_SCALE] ?: 1.0f,
        captionsAlwaysOn = this[Keys.CAPTIONS_ON] ?: true,
        vibrationFeedback = this[Keys.VIBRATION] ?: true,
        voiceOptionalEnabled = this[Keys.VOICE_OPTIONAL] ?: false,
        remindersEnabled = this[Keys.REMINDERS] ?: false,
        reminderHour = this[Keys.REMINDER_HOUR] ?: 19,
        locale = if (this[Keys.LOCALE] == "hi") AppLocale.HI else AppLocale.EN,
        biometricLockForSensitiveRoles = this[Keys.BIOMETRIC_LOCK] ?: false,
        parentPinHash = this[Keys.PARENT_PIN_HASH] ?: "",
        aiCallsThisMinute = this[Keys.AI_CALLS_MIN] ?: 0,
        aiMinuteWindowStartMs = this[Keys.AI_MIN_WINDOW] ?: 0L,
        aiDailyCallCount = this[Keys.AI_DAILY_CALLS] ?: 0,
        aiDailyEpochDay = this[Keys.AI_DAILY_DAY] ?: 0L,
        aiMonthlyCallCount = this[Keys.AI_MONTHLY_CALLS] ?: 0,
        aiMonthlyEpochMonth = this[Keys.AI_MONTHLY_EPOCH] ?: 0L,
        otpDailySendCount = this[Keys.OTP_DAILY_COUNT] ?: 0,
        otpDailyEpochDay = this[Keys.OTP_DAILY_DAY] ?: 0L,
        confidenceThreshold = (this[Keys.CONFIDENCE_THRESHOLD] ?: 0.65f).toDouble()
    )

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        prefs.toAppSettings()
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { prefs ->
            val current = prefs.toAppSettings()
            val updated = transform(current)
            prefs[Keys.ACTIVE_UID] = updated.activeUid
            prefs[Keys.ONBOARDING_DONE] = updated.hasCompletedOnboarding
            prefs[Keys.DARK_THEME] = updated.darkTheme
            prefs[Keys.HIGH_CONTRAST] = updated.highContrast
            prefs[Keys.REDUCE_MOTION] = updated.reduceMotion
            prefs[Keys.TEXT_SCALE] = updated.textScale
            prefs[Keys.CAPTIONS_ON] = updated.captionsAlwaysOn
            prefs[Keys.VIBRATION] = updated.vibrationFeedback
            prefs[Keys.VOICE_OPTIONAL] = updated.voiceOptionalEnabled
            prefs[Keys.REMINDERS] = updated.remindersEnabled
            prefs[Keys.REMINDER_HOUR] = updated.reminderHour
            prefs[Keys.LOCALE] = updated.locale.code
            prefs[Keys.BIOMETRIC_LOCK] = updated.biometricLockForSensitiveRoles
            prefs[Keys.PARENT_PIN_HASH] = updated.parentPinHash
            prefs[Keys.AI_CALLS_MIN] = updated.aiCallsThisMinute
            prefs[Keys.AI_MIN_WINDOW] = updated.aiMinuteWindowStartMs
            prefs[Keys.AI_DAILY_CALLS] = updated.aiDailyCallCount
            prefs[Keys.AI_DAILY_DAY] = updated.aiDailyEpochDay
            prefs[Keys.AI_MONTHLY_CALLS] = updated.aiMonthlyCallCount
            prefs[Keys.AI_MONTHLY_EPOCH] = updated.aiMonthlyEpochMonth
            prefs[Keys.OTP_DAILY_COUNT] = updated.otpDailySendCount
            prefs[Keys.OTP_DAILY_DAY] = updated.otpDailyEpochDay
            prefs[Keys.CONFIDENCE_THRESHOLD] = updated.confidenceThreshold.toFloat()
        }
    }

    suspend fun clearAllPreferences() {
        context.dataStore.edit { it.clear() }
    }
}
