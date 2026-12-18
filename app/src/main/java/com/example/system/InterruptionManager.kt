package com.example.system

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.CancellationSignal
import android.os.PowerManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SystemHealthState(
    val isOnline: Boolean = true,
    val isPowerSaveMode: Boolean = false,
    val batteryPercent: Int = 100,
    val isLowBatteryAutoSave: Boolean = false,
    val isCriticalBatteryUploadBlocked: Boolean = false,
    val audioInterruptedByNoisy: Boolean = false,
    val clipboardOtpCandidate: String? = null
)

/**
 * Monitors Android system events required by the 13 Real-Life Interruption Scenarios:
 * - Scenario 3: Biometric / device-passcode / OTP 3-attempt fallback
 * - Scenario 5: Clipboard 6-digit OTP detection on resume (never logged)
 * - Scenario 9: AudioManager.ACTION_AUDIO_BECOMING_NOISY pause without blasting speaker
 * - Scenario 11: PowerManager.isPowerSaveMode detection
 * - Scenario 12: Battery <= 10% auto-save & <= 5% upload pause
 */
class InterruptionManager(private val context: Context) {
    private val _state = MutableStateFlow(SystemHealthState())
    val state: StateFlow<SystemHealthState> = _state.asStateFlow()

    private val connectivityManager by lazy(LazyThreadSafetyMode.NONE) {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }
    private var monitorScope: CoroutineScope? = null

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _state.value = _state.value.copy(isOnline = true)
        }

        override fun onLost(network: Network) {
            _state.value = _state.value.copy(isOnline = checkOnlineNow())
        }
    }

    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                AudioManager.ACTION_AUDIO_BECOMING_NOISY -> {
                    // Scenario 9: Earbuds disconnected -> pause audio immediately, never blast speaker
                    _state.value = _state.value.copy(audioInterruptedByNoisy = true)
                }
                PowerManager.ACTION_POWER_SAVE_MODE_CHANGED -> {
                    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                    _state.value = _state.value.copy(isPowerSaveMode = pm?.isPowerSaveMode == true)
                }
                Intent.ACTION_BATTERY_CHANGED -> {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    val pct = (level * 100) / scale
                    _state.value = _state.value.copy(
                        batteryPercent = pct,
                        isLowBatteryAutoSave = pct <= 10,
                        isCriticalBatteryUploadBlocked = pct <= 5
                    )
                }
            }
        }
    }

    @Volatile
    private var registered = false

    fun startMonitoring() {
        if (registered) return
        registered = true
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        monitorScope = scope
        scope.launch {
            _state.value = readInitialState()
            val filter = IntentFilter().apply {
                addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
                addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
                addAction(Intent.ACTION_BATTERY_CHANGED)
            }
            runCatching {
                ContextCompat.registerReceiver(
                    context,
                    systemReceiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
            }
            runCatching {
                connectivityManager?.registerDefaultNetworkCallback(networkCallback)
            }
        }
    }

    fun stopMonitoring() {
        if (!registered) return
        registered = false
        monitorScope?.cancel()
        monitorScope = null
        try {
            context.unregisterReceiver(systemReceiver)
        } catch (_: Exception) {
        }
        try {
            connectivityManager?.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
    }

    fun acknowledgeNoisyAudioHandled() {
        _state.value = _state.value.copy(audioInterruptedByNoisy = false)
    }

    fun simulateNoisyAudioForTest() {
        _state.value = _state.value.copy(audioInterruptedByNoisy = true)
    }

    fun checkClipboardForSixDigitOtp() {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val text = cm.primaryClip?.getItemAt(0)?.text?.toString()?.trim() ?: return
        val match = Regex("\\b(\\d{6})\\b").find(text)?.groupValues?.getOrNull(1)
        _state.value = _state.value.copy(clipboardOtpCandidate = match)
    }

    fun clearClipboardOtpCandidate() {
        _state.value = _state.value.copy(clipboardOtpCandidate = null)
    }

    fun setPowerSaveOverride(enabled: Boolean) {
        _state.value = _state.value.copy(isPowerSaveMode = enabled)
    }

    fun authenticateParentOrTeacher(
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFallbackToPasscodeOrOtp: (String) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bm = context.getSystemService(BiometricManager::class.java)
            val canAuth = bm?.canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            if (canAuth == BiometricManager.BIOMETRIC_SUCCESS) {
                val prompt = BiometricPrompt.Builder(context)
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                            BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                    .build()
                prompt.authenticate(
                    CancellationSignal(),
                    ContextCompat.getMainExecutor(context),
                    object : BiometricPrompt.AuthenticationCallback() {
                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                            onSuccess()
                        }

                        override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                            onFallbackToPasscodeOrOtp(
                                errString?.toString() ?: "Biometrics unavailable — use PIN or OTP fallback."
                            )
                        }
                    }
                )
                return
            }
        }
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (km?.isDeviceSecure == true) {
            onFallbackToPasscodeOrOtp("Use your device PIN or 6-digit OTP verification.")
        } else {
            onFallbackToPasscodeOrOtp("Biometric hardware unavailable — use 4-digit Parent PIN or OTP.")
        }
    }

    private fun readInitialState(): SystemHealthState {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 1..100 } ?: 100
        return SystemHealthState(
            isOnline = checkOnlineNow(),
            isPowerSaveMode = pm?.isPowerSaveMode == true,
            batteryPercent = pct,
            isLowBatteryAutoSave = pct <= 10,
            isCriticalBatteryUploadBlocked = pct <= 5
        )
    }

    private fun checkOnlineNow(): Boolean {
        val cm = connectivityManager ?: return true
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
