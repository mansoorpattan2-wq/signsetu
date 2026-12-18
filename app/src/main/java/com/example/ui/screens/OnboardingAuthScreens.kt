package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.SignLanguage
import com.example.ui.OtpSessionState
import com.example.ui.SignUpDraftState
import com.example.ui.components.AnimatedSplashLogo
import com.example.ui.components.ObscuredTouchProtectionEffect
import com.example.ui.components.OriginalSignSetuLogoCard
import com.example.ui.theme.SignLogoNight
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignTeal
import com.example.ui.theme.SignTealAccessible
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    reduceMotion: Boolean,
    onFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(if (reduceMotion) 800L else 2000L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SignLogoNight)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            AnimatedSplashLogo(reduceMotion = reduceMotion)
            Text(
                text = "ISL · ASL · BSL Training Platform",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "Your hands have a voice.",
                style = MaterialTheme.typography.titleLarge,
                color = SignSaffron,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Built and developed by Perumalla Teja Satyanarayana",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            TextButton(
                onClick = onFinished,
                modifier = Modifier.testTag("splash_continue_btn")
            ) {
                Text("Continue", color = SignTeal)
            }
        }
    }
}

private data class IntroSlideData(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
fun IntroSlidesScreen(
    onContinueToAuth: () -> Unit,
    onStartGuest: () -> Unit
) {
    val slides = listOf(
        IntroSlideData(
            title = "Three Separate Sign Languages",
            description = "Learn Indian Sign Language (ISL), American Sign Language (ASL), and British Sign Language (BSL) with independent lessons, alphabets, and progress.",
            icon = Icons.Default.Translate,
            accent = SignSaffron
        ),
        IntroSlideData(
            title = "Private Camera Practice",
            description = "Follow the on-screen framing guide. Frames are processed strictly in memory—never saved as videos—and Self-Compare works anytime.",
            icon = Icons.Default.CameraAlt,
            accent = SignTeal
        ),
        IntroSlideData(
            title = "Deaf-First & Offline-Ready",
            description = "Every cue is visual with captions and optional haptics. Core lessons, Dictionary, and Emergency Pack stay available offline.",
            icon = Icons.Default.TrendingUp,
            accent = Color(0xFF3B3FA0)
        )
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OriginalSignSetuLogoCard(imageHeight = 110.dp, compactMarkOnly = true)
        Spacer(Modifier.height(16.dp))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
        ) { page ->
            val slide = slides[page]
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = slide.accent.copy(alpha = 0.16f),
                        modifier = Modifier.size(84.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = slide.icon,
                                contentDescription = slide.title,
                                tint = slide.accent,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(vertical = 12.dp)
                .semantics {
                    contentDescription = "Slide ${pagerState.currentPage + 1} of ${slides.size}"
                }
        ) {
            repeat(slides.size) { index ->
                val active = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(if (active) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onStartGuest,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("intro_guest_button")
            ) {
                Text("Guest Mode")
            }
            Button(
                onClick = {
                    if (pagerState.currentPage < slides.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onContinueToAuth()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("intro_next_button")
            ) {
                Text(if (pagerState.currentPage < slides.lastIndex) "Next" else "Sign In / OTP")
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun AuthScreen(
    draft: SignUpDraftState,
    otpState: OtpSessionState,
    otpRemainingSec: Long,
    resendCooldownSec: Long,
    clipboardOtpCandidate: String?,
    onDraftChange: ((SignUpDraftState) -> SignUpDraftState) -> Unit,
    onRequestOtp: (String) -> Unit,
    onEnterOtp: (String) -> Unit,
    onChangePhone: () -> Unit,
    onVerifyOtp: () -> Unit,
    onPasteClipboardOtp: (String) -> Unit,
    onContinueGuest: () -> Unit,
    onNavigateBackConfirmed: () -> Unit
) {
    ObscuredTouchProtectionEffect()
    var showLeaveDialog by remember { mutableStateOf(false) }

    // Scenario 4: Intercept back navigation when form has unsaved edits & confirm draft is saved
    BackHandler(enabled = draft.isDirty && !otpState.codeSent) {
        showLeaveDialog = true
    }

    if (showLeaveDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Leave? Your details are saved") },
            text = { Text("Your name, phone number, and age group draft are safely stored locally (OTPs are never saved).") },
            confirmButton = {
                TextButton(onClick = {
                    showLeaveDialog = false
                    onNavigateBackConfirmed()
                }) { Text("Leave") }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveDialog = false }) { Text("Stay") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OriginalSignSetuLogoCard(imageHeight = 140.dp, modifier = Modifier.widthIn(max = 600.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Info, contentDescription = null)
                Text(
                    "Demo Authentication Mode: Firebase Auth/Google Sign-In was declined during setup. You can start immediately in Guest Mode or test the full 6-digit Phone OTP flow using Demo Test Number +91 99999 00000.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Phone OTP Sign-In (Demo Mode)",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() }
                )

                if (!otpState.codeSent) {
                    OutlinedTextField(
                        value = draft.displayName,
                        onValueChange = { name -> onDraftChange { it.copy(displayName = name) } },
                        label = { Text("Your Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                    )
                    OutlinedTextField(
                        value = if (draft.isDirty) draft.phone else otpState.phone,
                        onValueChange = { ph -> onDraftChange { it.copy(phone = ph) } },
                        label = { Text("Phone Number (Demo: +91 99999 00000)") },
                        leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_phone_input")
                    )

                    Text("Age Group", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Under 13", "13–17", "18+").forEach { group ->
                            FilterChip(
                                selected = draft.ageGroup == group,
                                onClick = { onDraftChange { it.copy(ageGroup = group) } },
                                label = { Text(group) }
                            )
                        }
                    }

                    if (draft.ageGroup == "Under 13" || draft.ageGroup == "13–17") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .semantics(mergeDescendants = true) {}
                                .clickable {
                                    onDraftChange { it.copy(parentalConsentChecked = !it.parentalConsentChecked) }
                                }
                        ) {
                            Checkbox(
                                checked = draft.parentalConsentChecked,
                                onCheckedChange = { c -> onDraftChange { it.copy(parentalConsentChecked = c) } }
                            )
                            Text(
                                "Parent/Guardian consent verified (no tracking or ads for minors).",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    if (otpState.errorMessage != null) {
                        Text(otpState.errorMessage, color = MaterialTheme.colorScheme.error)
                    }

                    Button(
                        onClick = {
                            val phoneToUse = draft.phone.ifBlank { otpState.phone }
                            onRequestOtp(phoneToUse)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("request_otp_button")
                    ) {
                        Text("Send 6-Digit Demo OTP")
                    }
                } else {
                    Text(
                        "Enter 6-digit code sent to ${otpState.phone}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Expires in ${otpRemainingSec / 60}:${(otpRemainingSec % 60).toString().padStart(2, '0')} • Attempts left: ${otpState.attemptsLeft}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (otpState.demoCodeHint != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "Explicit Demo Code: ${otpState.demoCodeHint} (RAM-only display; salted hash in draft store)",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    if (clipboardOtpCandidate != null) {
                        OutlinedButton(
                            onClick = { onPasteClipboardOtp(clipboardOtpCandidate) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Paste $clipboardOtpCandidate from clipboard")
                        }
                    }
                    OutlinedTextField(
                        value = otpState.enteredOtp,
                        onValueChange = onEnterOtp,
                        label = { Text("6-Digit OTP") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("otp_code_input")
                    )
                    if (otpState.errorMessage != null) {
                        Text(otpState.errorMessage, color = MaterialTheme.colorScheme.error)
                    }
                    Button(
                        onClick = onVerifyOtp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("verify_otp_button")
                    ) {
                        Text("Verify & Continue")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = onChangePhone,
                            modifier = Modifier.testTag("change_phone_button")
                        ) {
                            Text("Change Number")
                        }
                        TextButton(
                            onClick = { onRequestOtp(otpState.phone) },
                            enabled = resendCooldownSec == 0L
                        ) {
                            Text(if (resendCooldownSec > 0) "Resend in ${resendCooldownSec}s" else "Resend Code")
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onContinueGuest,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .height(54.dp)
                .testTag("guest_mode_button")
        ) {
            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Continue in Guest Mode (Instant Local Access)")
        }
    }
}

@Composable
fun LanguageSelectorScreen(
    activeLanguage: SignLanguage,
    progressXpByLang: Map<SignLanguage, Int>,
    onSelectLanguage: (SignLanguage) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Choose Your Sign Language",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .semantics { heading() }
        )
        Text(
            text = "ISL, ASL, and BSL are three independent languages with separate alphabets, grammar, and saved progress. Switch anytime.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
        )

        val isLightBg = MaterialTheme.colorScheme.surface.luminance() > 0.5f
        SignLanguage.entries.forEach { lang ->
            val selected = lang == activeLanguage
            val xp = progressXpByLang[lang] ?: 0
            val badgeTextColor = if (lang == SignLanguage.ISL && !isLightBg) Color.White else if (lang == SignLanguage.ISL) Color(0xFF1B1B2F) else Color.White
            val labelAccentColor = if (isLightBg && lang == SignLanguage.BSL) SignTealAccessible else if (isLightBg && lang == SignLanguage.ISL) Color(0xFFB45309) else lang.accentColor
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .clickable { onSelectLanguage(lang) }
                    .testTag("select_lang_${lang.code.lowercase()}"),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) lang.accentColor else MaterialTheme.colorScheme.outline
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) lang.accentColor.copy(alpha = 0.10f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = lang.accentColor
                            ) {
                                Text(
                                    text = lang.code,
                                    color = badgeTextColor,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Column {
                                Text(lang.fullName, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    lang.hindiName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (selected) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Active language",
                                tint = labelAccentColor
                            )
                        }
                    }
                    Text(lang.shortSummary, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            lang.alphabetStyle,
                            style = MaterialTheme.typography.labelMedium,
                            color = labelAccentColor,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "$xp XP saved",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
