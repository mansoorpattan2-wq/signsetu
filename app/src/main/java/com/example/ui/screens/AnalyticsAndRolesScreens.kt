package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.data.content.LanguagePacksRepository
import com.example.data.local.LanguageProgressEntity
import com.example.domain.model.FeatureFlagsState
import com.example.domain.model.LessonCategory
import com.example.domain.model.SignLanguage
import com.example.domain.model.UserRole
import com.example.ui.MainDashboardState
import com.example.ui.components.ObscuredTouchProtectionEffect
import com.example.ui.theme.SignIndigo
import com.example.ui.theme.SignLogoNight
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignSunYellow
import com.example.ui.theme.SignTeal
import com.example.ui.theme.SignTealAccessible
import com.example.ui.theme.SignWarmRed
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressAnalyticsScreen(
    state: MainDashboardState,
    packsRepo: LanguagePacksRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.activeLanguage
    val prog = state.progressByLanguage[lang] ?: LanguageProgressEntity(language = lang.code)
    val signs = remember(lang) { packsRepo.getSigns(lang) }
    val masteredCount = remember(state.masteryByKey, signs) {
        signs.count { state.masteryByKey["${lang.code}_${it.id}"]?.mastered == true }
    }
    val practicedCount = remember(state.masteryByKey, signs) {
        signs.count { (state.masteryByKey["${lang.code}_${it.id}"]?.practicedCount ?: 0) > 0 }
    }
    val emergencyPracticed = remember(state.masteryByKey, signs) {
        signs.any { it.category == LessonCategory.EMERGENCY && (state.masteryByKey["${lang.code}_${it.id}"]?.practicedCount ?: 0) > 0 }
    }
    val badges = remember(prog, masteredCount, emergencyPracticed) {
        packsRepo.computeBadges(prog.xp, prog.streakDays, masteredCount, emergencyPracticed)
    }

    val categoryStats = remember(signs, state.masteryByKey) {
        LessonCategory.entries.map { cat ->
            val inCat = signs.filter { it.category == cat }
            val avg = inCat.mapNotNull { s ->
                state.masteryByKey["${lang.code}_${s.id}"]?.bestScore?.takeIf { it > 0 }
            }.let { scores -> if (scores.isEmpty()) 0 else scores.average().toInt() }
            cat.titleEn to avg
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${lang.code} Progress & Certificate") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AnalyticsMetric("Mastered", "$masteredCount/${signs.size}")
                        AnalyticsMetric("Practised", "$practicedCount")
                        AnalyticsMetric("Level", "${prog.level}")
                        AnalyticsMetric("Streak", "${prog.streakDays}d")
                    }
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Category Best Accuracy (${lang.code})", style = MaterialTheme.typography.titleMedium)
                        categoryStats.forEach { (label, pct) ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(label, style = MaterialTheme.typography.bodyMedium)
                                    Text("$pct%", style = MaterialTheme.typography.labelLarge)
                                }
                                LinearProgressIndicator(
                                    progress = { (pct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp),
                                    color = lang.accentColor
                                )
                            }
                        }
                    }
                }
            }

            item {
                val recentScores = state.recentAttempts
                    .filter { it.language == lang.code }
                    .take(7)
                    .reversed()
                    .map { it.score }
                val barValues = if (recentScores.isEmpty()) listOf(0, 0, 0, 0, 0, 0, 0) else recentScores
                val chartSummary = if (recentScores.isEmpty()) {
                    "No attempt scores recorded yet for ${lang.code}."
                } else {
                    "Recent ${recentScores.size} attempt scores for ${lang.code}: ${recentScores.joinToString(", ")} percent."
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Recent Attempt Scores",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() }
                        )
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .semantics { contentDescription = chartSummary }
                        ) {
                            val count = barValues.size.coerceAtLeast(1)
                            val slotW = size.width / count
                            val barW = slotW * 0.56f
                            barValues.forEachIndexed { idx, score ->
                                val ratio = (score / 100f).coerceIn(0.06f, 1f)
                                val barH = size.height * ratio
                                val x = idx * slotW + (slotW - barW) / 2f
                                drawRoundRect(
                                    color = if (score >= 75) SignTeal else if (score > 0) SignSaffron else Color.Gray.copy(alpha = 0.25f),
                                    topLeft = Offset(x, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            barValues.forEach { score ->
                                Text(
                                    text = if (score > 0) "$score%" else "—",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            if (recentScores.isEmpty()) "Complete a Sign Check or Match quiz to chart your scores."
                            else "Showing last ${recentScores.size} scored attempts (no video stored).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Text(
                    "Achievements & Badges",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() }
                )
            }
            items(badges, key = { it.id }) { badge ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = if (badge.unlocked) BorderStroke(1.5.dp, SignSunYellow) else null,
                    colors = CardDefaults.cardColors(
                        containerColor = if (badge.unlocked) SignSunYellow.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (badge.unlocked) SignSaffron else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(badge.title, style = MaterialTheme.typography.titleMedium)
                            Text(badge.description, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            if (badge.unlocked) "Unlocked" else "Locked",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (badge.unlocked) SignTeal else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SignLogoNight),
                    border = BorderStroke(1.5.dp, SignSaffron)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Verified, contentDescription = null, tint = SignTeal)
                            Text(
                                "SignSetu Learning Certificate (${lang.code})",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        Text(
                            "Awarded to: ${state.profile.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SignSaffron
                        )
                        Text(
                            "$masteredCount of ${signs.size} ${lang.fullName} signs mastered • ${prog.xp} XP • ${prog.streakDays}-day streak",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            "Learning Aid Notice: SignSetu helps learners practice core signs and does not replace certified interpreter training.",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Button(
                            onClick = {
                                val summary = "SignSetu Progress (${lang.fullName}): ${state.profile.displayName} mastered $masteredCount/${signs.size} signs, earned ${prog.xp} XP, and built a ${prog.streakDays}-day streak! Your hands have a voice."
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share SignSetu Progress"))
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("share_progress_btn")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Share Progress Summary")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProfileAndRolesHubScreen(
    state: MainDashboardState,
    onSaveProfile: (String, String, String, String, String, Boolean, UserRole) -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenFamily: () -> Unit,
    onOpenTeacher: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenLanguageSelector: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(state.profile.displayName) { mutableStateOf(state.profile.displayName) }
    var ageGroup by remember(state.profile.ageGroup) { mutableStateOf(state.profile.ageGroup) }
    var goal by remember(state.profile.learningGoal) { mutableStateOf(state.profile.learningGoal) }
    var level by remember(state.profile.experienceLevel) { mutableStateOf(state.profile.experienceLevel) }
    var avatar by remember(state.profile.avatarId) { mutableStateOf(state.profile.avatarId) }
    var consent by remember(state.profile.parentalConsentVerified) { mutableStateOf(state.profile.parentalConsentVerified) }
    var role by remember(state.profile.role) {
        mutableStateOf(UserRole.entries.firstOrNull { it.name == state.profile.role } ?: UserRole.LEARNER)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete All Account & Progress Data?") },
            text = { Text("This immediately erases your local profile, streaks, attempts, drafts, and settings in line with privacy-first rules.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDeleteAllData()
                }) { Text("Delete Everything", color = SignWarmRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "Profile, Roles & Settings",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )

        val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
        val tealText = if (isLightSurface) SignTealAccessible else SignTeal
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (state.profile.isGuest) "Guest Account (Local)" else "Signed In: ${state.profile.phoneNumberMasked}",
                    style = MaterialTheme.typography.labelLarge,
                    color = tealText
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )

                Text("Avatar Badge", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("bridge_1" to "Bridge", "hand_sun" to "Sun Hand", "teal_wave" to "Teal Wave", "star_signer" to "Signer").forEach { (id, label) ->
                        FilterChip(selected = avatar == id, onClick = { avatar = id }, label = { Text(label) })
                    }
                }

                Text("Age Group", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Under 13", "13–17", "18+").forEach { grp ->
                        FilterChip(selected = ageGroup == grp, onClick = { ageGroup = grp }, label = { Text(grp) })
                    }
                }

                if (ageGroup == "Under 13" || ageGroup == "13–17") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .semantics(mergeDescendants = true) {}
                            .clickable { consent = !consent }
                    ) {
                        Checkbox(checked = consent, onCheckedChange = { consent = it })
                        Text("Verifiable parental consent approved (zero ads or tracking).", style = MaterialTheme.typography.bodyMedium)
                    }
                }

                Text("Learning Goal (Reorders Lessons)", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Family", "School", "Work", "Emergency").forEach { g ->
                        FilterChip(selected = goal == g, onClick = { goal = g }, label = { Text(g) })
                    }
                }

                Text("Experience Level", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Beginner", "Some Knowledge").forEach { lv ->
                        FilterChip(selected = level == lv, onClick = { level = lv }, label = { Text(lv) })
                    }
                }

                Text("Active Role View", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UserRole.entries.forEach { r ->
                        val isPrivileged = r == UserRole.TEACHER || r == UserRole.ADMIN
                        FilterChip(
                            selected = role == r,
                            onClick = { role = r },
                            label = { Text(if (isPrivileged) "${r.label} (Claim)" else r.label) }
                        )
                    }
                }
                Text(
                    "Security rule: Learner and Parent roles work locally after OTP sign-in. Teacher and Admin roles cannot be self-granted on-device and require server-verified custom claims.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = { onSaveProfile(name, ageGroup, goal, level, avatar, consent, role) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_profile_button")
                ) {
                    Text("Save Profile")
                }
            }
        }

        Text("Dashboards & Tools", style = MaterialTheme.typography.titleLarge)
        HubNavRow("Switch Sign Language (${state.activeLanguage.code})", Icons.Default.Verified, onOpenLanguageSelector, "hub_lang_btn")
        HubNavRow("Progress, Badges & Certificate", Icons.Default.Analytics, onOpenAnalytics, "hub_analytics_btn")
        HubNavRow("Family / Parent Dashboard (Lock Protected)", Icons.Default.FamilyRestroom, onOpenFamily, "hub_family_btn")
        HubNavRow("Teacher Classroom Dashboard", Icons.Default.School, onOpenTeacher, "hub_teacher_btn")
        HubNavRow("Admin Flags & Feedback Audit", Icons.Default.AdminPanelSettings, onOpenAdmin, "hub_admin_btn")
        HubNavRow("Accessibility, Hindi & Display", Icons.Default.AccessibilityNew, onOpenAccessibility, "hub_accessibility_btn")
        HubNavRow("Privacy Dashboard & Interruptions", Icons.Default.PrivacyTip, onOpenPrivacy, "hub_privacy_btn")
        HubNavRow("About SignSetu & Source Credits", Icons.Default.Info, onOpenAbout, "hub_about_btn")

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.weight(1f).height(48.dp).testTag("logout_btn")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Sign Out")
            }
            Button(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.buttonColors(containerColor = SignWarmRed),
                modifier = Modifier.weight(1f).height(48.dp).testTag("hub_delete_data_btn")
            ) {
                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Delete Data")
            }
        }
    }
}

@Composable
private fun HubNavRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = SignIndigo)
            Spacer(Modifier.width(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FamilyDashboardScreen(
    state: MainDashboardState,
    packsRepo: LanguagePacksRepository,
    unlocked: Boolean,
    biometricFailCount: Int,
    onAttemptBiometric: ((String) -> Unit) -> Unit,
    onRecordBiometricFail: () -> Unit,
    onSetupParentPin: (String) -> Boolean,
    onVerifyPinOrOtp: (String) -> Boolean,
    onLock: () -> Unit,
    onBack: () -> Unit
) {
    ObscuredTouchProtectionEffect()
    var pinInput by remember { mutableStateOf("") }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    val hasSavedPin = state.settings.parentPinHash.isNotBlank()
    val prog = state.progressByLanguage[state.activeLanguage] ?: LanguageProgressEntity(language = state.activeLanguage.code)
    val signOfDay = remember(state.activeLanguage) {
        packsRepo.getSignOfTheDay(state.activeLanguage, System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family Mode (Parent View)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (unlocked) {
                        IconButton(onClick = onLock) {
                            Icon(Icons.Default.Lock, contentDescription = "Lock parent view")
                        }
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
            // Scenario 3: Optional Biometric lock with 3-attempt fallback to salted Parent PIN or active OTP
            if (!unlocked && state.settings.biometricLockForSensitiveRoles) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = SignIndigo)
                            Text("Parent Screen Verification", style = MaterialTheme.typography.titleLarge)
                        }
                        Text(
                            "Biometric lock is optional (learners are never blocked from lessons). After 3 failed biometric attempts, enter your Parent PIN or active 6-digit OTP.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (biometricFailCount < 3) {
                            Button(
                                onClick = {
                                    onAttemptBiometric { fallbackMsg ->
                                        onRecordBiometricFail()
                                        statusMsg = fallbackMsg
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("parent_biometric_btn")
                            ) {
                                Text("Unlock with Biometrics / Device Credential")
                            }
                            OutlinedButton(
                                onClick = {
                                    onRecordBiometricFail()
                                    statusMsg = "Biometric attempt ${biometricFailCount + 1}/3 failed (test fallback)."
                                },
                                modifier = Modifier.fillMaxWidth().testTag("simulate_biometric_fail_btn")
                            ) {
                                Text("Simulate Biometric Failure (${biometricFailCount}/3)")
                            }
                        }

                        if (biometricFailCount >= 3 || statusMsg != null) {
                            Text(
                                statusMsg ?: if (hasSavedPin) {
                                    "Biometrics locked/unavailable after 3 attempts — enter your Parent PIN or active 6-digit OTP."
                                } else {
                                    "No Parent PIN set yet. Create a 4–6 digit Parent PIN below (stored as a salted hash)."
                                },
                                color = SignSaffron,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { ch -> pinInput = ch.filter { it.isDigit() }.take(6) },
                            label = {
                                Text(
                                    if (hasSavedPin) "Parent PIN or Active 6-Digit OTP"
                                    else "Create 4–6 Digit Parent PIN"
                                )
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("parent_pin_input")
                        )
                        Button(
                            onClick = {
                                if (hasSavedPin) {
                                    if (!onVerifyPinOrOtp(pinInput.trim())) {
                                        statusMsg = "Incorrect PIN or OTP."
                                    }
                                } else {
                                    if (!onSetupParentPin(pinInput.trim())) {
                                        statusMsg = "Enter a 4–6 digit numeric PIN."
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("parent_pin_unlock_btn")
                        ) {
                            Text(if (hasSavedPin) "Unlock with PIN / OTP" else "Save Parent PIN & Unlock")
                        }
                    }
                }
            } else {
                state.parentLinks.forEach { link ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Linked Learner: ${link.childName}", style = MaterialTheme.typography.titleLarge)
                            Text("Age Group: ${link.childAgeGroup} • Link Code: ${link.linkCode}", style = MaterialTheme.typography.bodyMedium)
                            Text("Parental Consent: ${if (link.consentApproved) "Verified (No Tracking / No Ads)" else "Pending"}", color = SignTeal)
                            Text("Daily Healthy Cap: ${link.dailyTimeLimitMinutes} min/day (respects Digital Wellbeing)", style = MaterialTheme.typography.bodyMedium)
                            Text("Current Progress (${state.activeLanguage.code}): ${prog.xp} XP • ${prog.streakDays}-day streak • ${prog.dailySignsDone}/${prog.dailyGoalTarget} today")
                        }
                    }
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Family Sign of the Day (${state.activeLanguage.code})", style = MaterialTheme.typography.titleMedium)
                        Text("${signOfDay.word} (${signOfDay.wordHindi})", style = MaterialTheme.typography.titleLarge)
                        Text(signOfDay.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    state: MainDashboardState,
    onCreateClass: (String, SignLanguage, String) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenProfile: () -> Unit,
    onBack: () -> Unit
) {
    ObscuredTouchProtectionEffect()
    var className by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf(state.activeLanguage) }
    var themes by remember { mutableStateOf("Greetings, Emergency") }
    val isAuthenticated = !state.profile.isGuest
    val hasTeacherAccess = isAuthenticated && (state.profile.role == UserRole.TEACHER.name || state.profile.role == UserRole.ADMIN.name)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Teacher Classroom Mode") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!hasTeacherAccess) {
            RbacGateCard(
                isAuthenticated = isAuthenticated,
                requiredRole = "Teacher",
                onOpenAuth = onOpenAuth,
                onOpenProfile = onOpenProfile,
                modifier = Modifier.padding(innerPadding).padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Create a Class & Assign Themes", style = MaterialTheme.typography.titleLarge)
                            OutlinedTextField(
                                value = className,
                                onValueChange = { className = it },
                                label = { Text("Classroom Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("teacher_class_name_input")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SignLanguage.entries.forEach { l ->
                                    FilterChip(
                                        selected = selectedLang == l,
                                        onClick = { selectedLang = l },
                                        label = { Text(l.code) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = themes,
                                onValueChange = { themes = it },
                                label = { Text("Assigned Lesson Themes") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onCreateClass(className, selectedLang, themes)
                                    className = ""
                                },
                                enabled = className.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().testTag("teacher_create_class_btn")
                            ) {
                                Text("Create Class")
                            }
                        }
                    }
                }

                items(state.teacherClasses, key = { it.classId }) { cls ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${cls.className} (${cls.language})", style = MaterialTheme.typography.titleMedium)
                            Text("Themes: ${cls.assignedCategories}", style = MaterialTheme.typography.bodyMedium)
                            Text("Students: ${cls.studentCount} • Class Avg Accuracy: ${cls.avgAccuracy}%", style = MaterialTheme.typography.labelLarge, color = SignTeal)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    state: MainDashboardState,
    flags: FeatureFlagsState,
    contentVersion: String,
    onUpdateFlags: ((FeatureFlagsState) -> FeatureFlagsState) -> Unit,
    onOpenAuth: () -> Unit,
    onOpenProfile: () -> Unit,
    onBack: () -> Unit
) {
    ObscuredTouchProtectionEffect()
    val isAuthenticated = !state.profile.isGuest
    val isAdmin = isAuthenticated && state.profile.role == UserRole.ADMIN.name

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin & Demo Feature Flags") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!isAdmin) {
            RbacGateCard(
                isAuthenticated = isAuthenticated,
                requiredRole = "Admin",
                onOpenAuth = onOpenAuth,
                onOpenProfile = onOpenProfile,
                modifier = Modifier.padding(innerPadding).padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Pack Version: $contentVersion (Offline-First)", style = MaterialTheme.typography.titleMedium)
                            FlagSwitch("AI Sign Check", flags.aiSignCheckEnabled) { v -> onUpdateFlags { it.copy(aiSignCheckEnabled = v) } }
                            FlagSwitch("Sentence Builder", flags.sentenceBuilderEnabled) { v -> onUpdateFlags { it.copy(sentenceBuilderEnabled = v) } }
                            FlagSwitch("AI Tutor Chat", flags.aiTutorEnabled) { v -> onUpdateFlags { it.copy(aiTutorEnabled = v) } }
                            FlagSwitch("Compare Mode (ISL/ASL/BSL)", flags.compareModeEnabled) { v -> onUpdateFlags { it.copy(compareModeEnabled = v) } }
                            FlagSwitch("Real-Life Scenarios", flags.scenariosEnabled) { v -> onUpdateFlags { it.copy(scenariosEnabled = v) } }
                        }
                    }
                }

                item {
                    Text("Flagged AI Results (Sign & Score Only — Zero Video/PII)", style = MaterialTheme.typography.titleMedium)
                }
                if (state.feedbackReports.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text("No flagged evaluations yet.", modifier = Modifier.padding(14.dp))
                        }
                    }
                } else {
                    items(state.feedbackReports, key = { it.reportId }) { rep ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("${rep.language} • ${rep.signId} • Score ${rep.score} (${(rep.confidence * 100).toInt()}%)", style = MaterialTheme.typography.labelLarge)
                                Text(rep.reason, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }

                item {
                    Text("Security Audit Trail (Zero PII)", style = MaterialTheme.typography.titleMedium)
                }
                items(state.auditLogs, key = { it.logId }) { log ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(log.eventType, style = MaterialTheme.typography.labelLarge)
                            Text(log.summary, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RbacGateCard(
    isAuthenticated: Boolean,
    requiredRole: String,
    onOpenAuth: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = SignIndigo)
                Text(
                    if (!isAuthenticated) "Sign In Required ($requiredRole Access)"
                    else "$requiredRole Role Required",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Text(
                if (!isAuthenticated) {
                    "Guest Mode isolates learner access only. Sign in with Phone OTP; $requiredRole access also requires a verified server claim."
                } else {
                    "Least-privilege safeguard: $requiredRole access requires a verified server-issued custom claim (Firebase Auth / Firestore rules) and cannot be self-assigned on-device."
                },
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = if (!isAuthenticated) onOpenAuth else onOpenProfile,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag(if (!isAuthenticated) "rbac_sign_in_btn" else "rbac_profile_btn")
            ) {
                Text(if (!isAuthenticated) "Sign In with Phone OTP" else "Back to Profile")
            }
        }
    }
}

@Composable
private fun FlagSwitch(label: String, checked: Boolean, onChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Switch(checked = checked, onCheckedChange = onChanged)
    }
}
