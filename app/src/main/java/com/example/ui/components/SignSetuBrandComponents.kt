package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.HeadsetOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage
import com.example.system.SystemHealthState
import com.example.ui.theme.SignLogoNight
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignSunYellowContainer
import com.example.ui.theme.SignTeal
import com.example.ui.theme.SignWarmRed

/**
 * Scenario 2 & OWASP Mobile hardening: rejects obscured taps on sensitive screens to block overlay/tapjacking attacks.
 */
@Composable
fun ObscuredTouchProtectionEffect() {
    val view = LocalView.current
    DisposableEffect(view) {
        val previous = view.filterTouchesWhenObscured
        view.filterTouchesWhenObscured = true
        onDispose {
            view.filterTouchesWhenObscured = previous
        }
    }
}

/**
 * Displays the exact original Claude-designed SignSetu logo untouched inside a clean presentation card.
 */
@Composable
fun OriginalSignSetuLogoCard(
    modifier: Modifier = Modifier,
    imageHeight: Dp = 190.dp,
    compactMarkOnly: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = SignLogoNight,
        tonalElevation = 4.dp
    ) {
        Image(
            painter = painterResource(
                id = if (compactMarkOnly) R.drawable.signsetu_mark else R.drawable.signsetu_logo
            ),
            contentDescription = "SignSetu official logo — Your hands have a voice. Built and developed by Perumalla Teja Satyanarayana.",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
                .padding(8.dp)
        )
    }
}

/**
 * Two-second splash presentation preserving the original supplied logo artwork,
 * with non-destructive staggered arch-accent shimmer & dot pulse around the untouched logo.
 */
@Composable
fun AnimatedSplashLogo(
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val archProgress = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) {
            archProgress.animateTo(1f, animationSpec = tween(durationMillis = 1600))
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SignLogoNight,
            border = BorderStroke(
                width = 2.dp,
                color = SignSaffron.copy(alpha = 0.45f * archProgress.value)
            )
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Non-destructive sequential indicator dots matching the 3 arches (Saffron, Cream, Teal) + Dot
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    val step1 = archProgress.value > 0.15f
                    val step2 = archProgress.value > 0.40f
                    val step3 = archProgress.value > 0.65f
                    val step4 = archProgress.value > 0.85f
                    Box(Modifier.size(10.dp).clip(CircleShape).background(if (step1) SignSaffron else Color.Transparent))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(if (step2) Color.White else Color.Transparent))
                    Box(Modifier.size(10.dp).clip(CircleShape).background(if (step3) SignTeal else Color.Transparent))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (step4) Color(0xFFF59E0B) else Color.Transparent))
                }

                Image(
                    painter = painterResource(id = R.drawable.signsetu_logo),
                    contentDescription = "SignSetu logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .alpha(0.35f + 0.65f * archProgress.value)
                )
            }
        }
    }
}

/**
 * Language badge that pairs colour with icon and text (never relies on colour alone).
 */
@Composable
fun LanguageBadgeChip(
    language: SignLanguage,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.semantics {
            contentDescription = "${language.code} — ${language.fullName}"
        },
        shape = RoundedCornerShape(50),
        color = language.accentColor.copy(alpha = 0.16f),
        border = BorderStroke(1.5.dp, language.accentColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Translate,
                contentDescription = null,
                tint = language.accentColor,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "${language.code} · ${if (language == SignLanguage.ASL) "1-Hand" else "2-Hand"}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SyncStatusBadge(
    summary: String,
    isOnline: Boolean,
    pendingCount: Int,
    modifier: Modifier = Modifier
) {
    val badgeColor = when {
        !isOnline -> SignWarmRed
        pendingCount > 0 -> SignSaffron
        else -> SignTeal
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = badgeColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isOnline) Icons.Default.CheckCircle else Icons.Default.CloudOff,
                contentDescription = summary,
                tint = badgeColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = summary,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun FirebaseAiNoticeCard(
    notice: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SignSunYellowContainer),
        border = BorderStroke(1.dp, SignSaffron)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "Firebase AI status notice",
                tint = Color(0xFF92400E)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sample Demo Mode (Firebase AI Logic Required)",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF78350F)
                )
                Text(
                    text = notice,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF78350F)
                )
            }
        }
    }
}

@Composable
fun SystemBannersStrip(
    health: SystemHealthState,
    threeDayBanner: String?,
    resumeCategory: String?,
    pendingJobsCount: Int,
    onDismissThreeDay: () -> Unit,
    onResumeLesson: (String) -> Unit,
    onDismissResume: () -> Unit,
    onResumeSpeaker: () -> Unit,
    onKeepSilent: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!health.isOnline) {
            BannerCard(
                icon = { Icon(Icons.Default.CloudOff, contentDescription = null, tint = SignWarmRed) },
                title = "Offline Mode Active",
                body = "Cached lessons, Dictionary, and Emergency Pack work offline. $pendingJobsCount item(s) queued to sync when back online.",
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        }
        if (health.isPowerSaveMode) {
            BannerCard(
                icon = { Icon(Icons.Default.BatterySaver, contentDescription = null, tint = SignSaffron) },
                title = "Battery Saver Is On",
                body = "Animations & camera frame resolution reduced. Progress saves locally and syncs when you open the app.",
                containerColor = SignSunYellowContainer
            )
        }
        if (health.isLowBatteryAutoSave) {
            BannerCard(
                icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = SignWarmRed) },
                title = "Low Battery (${health.batteryPercent}%)",
                body = if (health.isCriticalBatteryUploadBlocked) {
                    "Progress auto-saved atomically. Uploads paused below 5% battery."
                } else {
                    "Progress auto-saved safely to protect against power loss."
                },
                containerColor = MaterialTheme.colorScheme.errorContainer
            )
        }
        AnimatedVisibility(visible = health.audioInterruptedByNoisy) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.HeadsetOff, contentDescription = null)
                        Text(
                            "Audio paused (earbuds disconnected). Captions remain visible.",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onKeepSilent) {
                            Text("Keep Silent")
                        }
                        Button(onClick = onResumeSpeaker) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play on Speaker?")
                        }
                    }
                }
            }
        }
        if (threeDayBanner != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SignTeal)
                    Spacer(Modifier.width(8.dp))
                    Text(threeDayBanner, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismissThreeDay) { Text("OK") }
                }
            }
        }
        if (resumeCategory != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Continue where you left off? ($resumeCategory)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onResumeLesson(resumeCategory) }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Resume")
                        }
                        TextButton(onClick = onDismissResume) {
                            Text("Start Fresh")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerCard(
    icon: @Composable () -> Unit,
    title: String,
    body: String,
    containerColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            icon()
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/**
 * Animated Deaf-first visual motion timeline & caption guide for each sign.
 * Uses geometric motion trajectory + step cues (NEVER AI-generated hand images).
 */
@Composable
fun SignMotionVisualizer(
    sign: SignItem,
    speedMultiplier: Float,
    mirrored: Boolean,
    captionsOn: Boolean,
    reduceMotion: Boolean,
    powerSaveMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val freezeMotion = reduceMotion || powerSaveMode
    var manualStepIdx by remember(sign.id) { mutableIntStateOf(0) }
    val stepCount = sign.motionSteps.size.coerceAtLeast(1)

    val phase = if (freezeMotion) {
        if (stepCount <= 1) 0.5f else (manualStepIdx.toFloat() / (stepCount - 1).coerceAtLeast(1)).coerceIn(0f, 1f)
    } else {
        val durationMs = ((2200f / speedMultiplier).toInt()).coerceIn(900, 4800)
        val transition = rememberInfiniteTransition(label = "sign_motion")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs),
                repeatMode = RepeatMode.Reverse
            ),
            label = "phase"
        )
        animated
    }
    val activeStepIdx = if (sign.motionSteps.isEmpty()) 0 else if (freezeMotion) {
        manualStepIdx.coerceIn(0, sign.motionSteps.lastIndex)
    } else {
        (phase * sign.motionSteps.size).toInt().coerceIn(0, sign.motionSteps.lastIndex)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SignLogoNight),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (freezeMotion) "${sign.language.code} Reference (Motion Paused)"
                    else "${sign.language.code} Reference Guide • ${speedMultiplier}x",
                    style = MaterialTheme.typography.labelMedium,
                    color = SignTeal
                )
                Text(
                    text = if (mirrored) "MIRRORED" else "STANDARD",
                    style = MaterialTheme.typography.labelMedium,
                    color = SignSaffron
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .graphicsLayer { scaleX = if (mirrored) -1f else 1f }
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1E1B4B)),
                contentAlignment = Alignment.Center
            ) {
                val accent = sign.language.accentColor
                Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f),
                        radius = h * 0.17f,
                        center = Offset(w * 0.5f, h * 0.28f)
                    )
                    val travelX = w * (0.38f + 0.24f * phase)
                    val travelY = h * (0.68f - 0.16f * phase)
                    drawLine(
                        color = accent.copy(alpha = 0.45f),
                        start = Offset(w * 0.38f, h * 0.68f),
                        end = Offset(w * 0.62f, h * 0.52f),
                        strokeWidth = 6f
                    )
                    drawCircle(
                        color = accent,
                        radius = 22f,
                        center = Offset(travelX, travelY)
                    )
                    if (sign.twoHanded) {
                        drawCircle(
                            color = SignTeal,
                            radius = 20f,
                            center = Offset(w * 0.36f, h * 0.68f)
                        )
                    }
                }
                Text(
                    text = sign.word,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                        .graphicsLayer { scaleX = if (mirrored) -1f else 1f }
                )
            }

            if (freezeMotion && stepCount > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { manualStepIdx = (manualStepIdx - 1 + stepCount) % stepCount }) {
                        Text("Prev Step", color = SignTeal)
                    }
                    Text(
                        "Step ${activeStepIdx + 1}/$stepCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                    TextButton(onClick = { manualStepIdx = (manualStepIdx + 1) % stepCount }) {
                        Text("Next Step", color = SignSaffron)
                    }
                }
            }

            if (captionsOn) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val stepText = sign.motionSteps.getOrNull(activeStepIdx) ?: sign.movement
                    Text(
                        text = "Caption (${activeStepIdx + 1}/$stepCount): $stepText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SignSetuEmptyStateCard(
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.SearchOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                OutlinedButton(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun SignSetuErrorCard(
    title: String,
    message: String,
    retryLabel: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        border = BorderStroke(1.dp, SignWarmRed)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = SignWarmRed)
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            if (retryLabel != null && onRetry != null) {
                OutlinedButton(onClick = onRetry) {
                    Text(retryLabel)
                }
            }
        }
    }
}

@Composable
fun ResponsiveContentBox(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 760.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(modifier = Modifier.fillMaxWidth().widthIn(max = maxWidth)) {
            content()
        }
    }
}

