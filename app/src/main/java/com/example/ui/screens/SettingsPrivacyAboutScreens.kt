package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.HeadsetOff
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AppSettings
import com.example.domain.model.AppLocale
import com.example.domain.model.stringsFor
import com.example.ui.MainDashboardState
import com.example.ui.components.ObscuredTouchProtectionEffect
import com.example.ui.components.OriginalSignSetuLogoCard
import com.example.ui.theme.SignIndigo
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignTeal
import com.example.ui.theme.SignWarmRed
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilitySettingsScreen(
    state: MainDashboardState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onToggleBatterySaverSim: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    val s = state.settings
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accessibility & Display") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Interface Language", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AppLocale.entries.forEach { loc ->
                            FilterChip(
                                selected = s.locale == loc,
                                onClick = { onUpdateSettings { it.copy(locale = loc) } },
                                label = { Text(loc.label) },
                                modifier = Modifier.testTag("locale_chip_${loc.code}")
                            )
                        }
                    }

                    Text("Text Size Scale (${(s.textScale * 100).roundToInt()}%)", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = s.textScale,
                        onValueChange = { scale -> onUpdateSettings { it.copy(textScale = scale) } },
                        valueRange = 0.9f..1.35f
                    )

                    Text("AI Confidence Threshold (${(s.confidenceThreshold * 100).roundToInt()}%)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Evaluations below this threshold honestly show 'Not sure, try again'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = s.confidenceThreshold.toFloat(),
                        onValueChange = { th -> onUpdateSettings { it.copy(confidenceThreshold = th.toDouble()) } },
                        valueRange = 0.50f..0.85f
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Deaf-First & Visual Display", style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    SettingToggleRow("Dark Theme", s.darkTheme) { v -> onUpdateSettings { it.copy(darkTheme = v) } }
                    SettingToggleRow("High Contrast Mode", s.highContrast) { v -> onUpdateSettings { it.copy(highContrast = v) } }
                    SettingToggleRow("Reduce Motion", s.reduceMotion) { v -> onUpdateSettings { it.copy(reduceMotion = v) } }
                    SettingToggleRow("Captions Always On", s.captionsAlwaysOn) { v -> onUpdateSettings { it.copy(captionsAlwaysOn = v) } }
                    SettingToggleRow("Visual + Haptic Vibration Feedback", s.vibrationFeedback) { v -> onUpdateSettings { it.copy(vibrationFeedback = v) } }
                    SettingToggleRow("Optional Spoken Audio (Voice Extra)", s.voiceOptionalEnabled) { v -> onUpdateSettings { it.copy(voiceOptionalEnabled = v) } }
                    SettingToggleRow("Daily Practice Reminders (19:00)", s.remindersEnabled) { v -> onUpdateSettings { it.copy(remindersEnabled = v) } }
                    SettingToggleRow("Optional Biometric Lock (Family / Teacher)", s.biometricLockForSensitiveRoles) { v ->
                        onUpdateSettings { it.copy(biometricLockForSensitiveRoles = v) }
                    }
                    SettingToggleRow("Simulate Battery Saver Mode (Test)", state.systemHealth.isPowerSaveMode) { v ->
                        onToggleBatterySaverSim(v)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyDashboardScreen(
    state: MainDashboardState,
    onSimulateNoisyAudio: () -> Unit,
    onSimulateBatterySaver: (Boolean) -> Unit,
    onCreateRecoveryBackup: () -> Unit = {},
    onRestoreRecoveryBackup: () -> Unit = {},
    onDeleteAllData: () -> Unit,
    onBack: () -> Unit
) {
    ObscuredTouchProtectionEffect()
    val context = LocalContext.current
    val cameraGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    var showConfirm by remember { mutableStateOf(false) }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Delete All Personal Data?") },
            text = { Text("This deletes your profile, progress, streaks, attempts, drafts, and settings from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onDeleteAllData()
                }) { Text("Erase Now", color = SignWarmRed) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Privacy & Interruption Safety") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = SignTeal.copy(alpha = 0.14f)),
                border = BorderStroke(1.5.dp, SignTeal)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = SignTeal)
                        Text("Zero-Video-Storage Privacy Promise", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        "Videos are processed in memory and never stored. Any temporary capture buffer exists only in RAM during evaluation and is discarded on completion, error, timeout, or screen exit.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        "• Camera Permission: ${if (cameraGranted) "Granted (only used during active practice)" else "Not granted yet"}\n" +
                            "• Capture Buffer Status: ${state.lastPurgeSummary}\n" +
                            "• Microphone Permission: NEVER requested or declared\n" +
                            "• Storage Permissions: NEVER requested\n" +
                            "• Flagged Results: Stores sign ID + score only (no video, no PII)",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("What Is Collected, Why & Retention", style = MaterialTheme.typography.titleMedium)
                    SafeguardRow(
                        "Camera Key Frames (6–8 JPEGs)",
                        "Why: Check handshape/framing in practice. Retention: 0s on disk — held in RAM only and zeroed on exit/retry/error."
                    )
                    SafeguardRow(
                        "Masked Phone & Account ID (SHA-256)",
                        "Why: Isolate your ISL/ASL/BSL progress & prevent OTP abuse. Retention: Local Room DB until you tap Delete All."
                    )
                    SafeguardRow(
                        "Scores, Streaks, Bookmarks & Mistake Queue",
                        "Why: Track XP, SM-2 spaced repetition, and offline sync. Retention: Retained per user until account deletion."
                    )
                    SafeguardRow(
                        "Flagged Result Reports",
                        "Why: Improve prompt accuracy. Retention: Stores sign ID, language & score only (zero video, zero phone/name)."
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("India DPDP Act 2023 & Minor Consent Safeguards", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "• Explicit parental consent is enforced at sign-up & profile edits for under-18 learners, with zero ads or behavioral tracking.\n" +
                            "• One-tap deletion below removes your local records, drafts, and preferences.\n" +
                            "• Legal Notice: Confirm final DPDP Act privacy notices, verifiable parental consent mechanisms, and cloud data-processing terms with a qualified legal professional prior to public launch.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("13 Real-Life Interruption Safeguards", style = MaterialTheme.typography.titleMedium)
                    SafeguardRow("1. Idempotent Actions", "UUID idempotency keys & disabled submit buttons block duplicate commits.")
                    SafeguardRow("2. Banner / Overlay Protection", "52dp+ bottom bars + filterTouchesWhenObscured prevent mis-taps.")
                    SafeguardRow("3. Biometric 3-Attempt Fallback", "Parent view falls back to Device Passcode / PIN / OTP cleanly.")
                    SafeguardRow("4–5. Form Drafts & OTP Expiry", "Signup drafts autosave (never OTP); OTP timer syncs with expiry timestamp & clipboard.")
                    SafeguardRow("6–8. WAL Autosave & Screen Time", "Room Write-Ahead Log saves after each sign; respects Digital Wellbeing.")
                    SafeguardRow("9–10. Audio Noisy & Alarm Camera Guard", "Pauses TTS if earbuds disconnect; discards partial camera captures on pause/alarm.")
                    SafeguardRow("11–13. Battery Saver, 1% Protection & 3-Day Gap", "Pauses uploads <=5% battery, applies 3-day streak grace, expires stale OTPs.")

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onSimulateNoisyAudio,
                            modifier = Modifier.weight(1f).testTag("test_noisy_audio_btn")
                        ) {
                            Icon(Icons.Default.HeadsetOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Test Earbud Cut")
                        }
                        OutlinedButton(
                            onClick = { onSimulateBatterySaver(!state.systemHealth.isPowerSaveMode) },
                            modifier = Modifier.weight(1f).testTag("test_battery_saver_btn")
                        ) {
                            Icon(Icons.Default.BatterySaver, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.systemHealth.isPowerSaveMode) "Exit Low Power" else "Test Low Power")
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Verified Local Snapshot & Disaster Recovery",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(
                        "Exports sanitized progress, XP, streaks, and mastery into an atomic SHA-256 verified snapshot (retains latest 5; excludes OTPs, tokens, biometrics, and video frames). Restore merges monotonically so newer progress is never overwritten.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onCreateRecoveryBackup,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("create_recovery_backup_btn")
                        ) {
                            Text("Create Safe Backup")
                        }
                        OutlinedButton(
                            onClick = onRestoreRecoveryBackup,
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("restore_recovery_backup_btn")
                        ) {
                            Text("Restore Latest")
                        }
                    }
                }
            }

            Button(
                onClick = { showConfirm = true },
                colors = ButtonDefaults.buttonColors(containerColor = SignWarmRed),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("privacy_delete_all_btn")
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("One-Tap Delete All My Data")
            }
        }
    }
}

@Composable
private fun SafeguardRow(title: String, detail: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SignTeal, modifier = Modifier.padding(top = 2.dp))
        Column {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutCreditsScreen(
    state: MainDashboardState,
    onBack: () -> Unit
) {
    val strings = stringsFor(state.settings.locale)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About SignSetu & Credits") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OriginalSignSetuLogoCard(imageHeight = 200.dp)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SignSetu — ${strings.tagline}", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "ISL · ASL · BSL Training Platform",
                        style = MaterialTheme.typography.titleMedium,
                        color = SignSaffron,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        strings.developerCredit,
                        style = MaterialTheme.typography.titleMedium,
                        color = SignIndigo
                    )
                    Text(
                        "SignSetu ('setu' means bridge in Hindi) is a Deaf-first, privacy-first sign language learning platform combining Indian Sign Language, American Sign Language, and British Sign Language.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = SignTeal)
                        Text("Trusted Source Credits & Disclaimer", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("• ISL: Attributed to the ISLRTC Indian Sign Language Dictionary.", style = MaterialTheme.typography.bodyMedium)
                    Text("• ASL: Standard North American ASL 5-parameter teaching structure.", style = MaterialTheme.typography.bodyMedium)
                    Text("• BSL: Standard UK BSL two-handed fingerspelling and core glossary.", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "• Learning Aid Disclaimer: ${strings.interpreterDisclaimer}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SignWarmRed
                    )
                    Text(
                        "• Content Policy: SignSetu never uses AI-generated images of hands as sign instruction.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Security & Responsible Disclosure", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "• Videos are processed strictly in memory; zero frame or video files are written to storage.\n" +
                            "• No hardcoded API keys or embedded secrets in the APK.\n" +
                            "• AI features are abstracted behind AiRepository (Firebase AI Logic required for live Gemini calls).\n" +
                            "• Security contact: security@signsetu.example",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
