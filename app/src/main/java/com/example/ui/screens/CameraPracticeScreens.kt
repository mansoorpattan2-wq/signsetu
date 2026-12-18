package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.camera.InMemorySignCameraController
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage
import com.example.ui.PracticeEvaluationUiState
import com.example.ui.SignCheckProgressStage
import com.example.ui.components.FirebaseAiNoticeCard
import com.example.ui.components.ObscuredTouchProtectionEffect
import com.example.ui.components.SignMotionVisualizer
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignSaffronAccessible
import com.example.ui.theme.SignTeal
import com.example.ui.theme.SignTealAccessible
import com.example.ui.theme.SignWarmRed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraGuideScreen(
    language: SignLanguage,
    onOpenPractice: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Camera Positioning Guide") },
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
                colors = CardDefaults.cardColors(containerColor = language.accentColor.copy(alpha = 0.14f)),
                border = BorderStroke(1.5.dp, language.accentColor)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${language.code} Camera Tip", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (language == SignLanguage.ASL) {
                            "ASL fingerspelling uses ONE clear signing hand at shoulder height. Keep your face and chin visible."
                        } else {
                            "${language.code} uses TWO-HANDED signs & fingerspelling. Step back 1–2 metres so BOTH hands and your head stay inside the frame."
                        },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "4-Step Setup Checklist",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() }
                    )
                    GuideStep("1. Distance (1–2 metres)", "Place phone on a steady surface at eye-to-chest height.")
                    GuideStep("2. Lighting", "Face a soft light source or window. Avoid bright light behind you.")
                    GuideStep("3. Plain Background", "Stand in front of a calm wall so fingers stay sharp.")
                    GuideStep("4. Head + Both Hands", "Keep your face visible (facial expressions carry grammar!) and keep hands inside the guide box.")
                }
            }

            // Right vs Wrong demos
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SignTeal.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, SignTeal)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SignTeal)
                        Text("Good Framing", style = MaterialTheme.typography.labelLarge)
                        Text("Face + both hands visible, soft front light, 1.5m distance.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = SignWarmRed.copy(alpha = 0.14f)),
                    border = BorderStroke(1.dp, SignWarmRed)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = SignWarmRed)
                        Text("Avoid This", style = MaterialTheme.typography.labelLarge)
                        Text("Too close, dark room, window behind you, or hand cropped off-screen.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Privacy & Permission Promise", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "• Camera permission is requested ONLY when you practise.\n• Microphone permission is NEVER requested.\n• Frames are sampled in RAM only and never saved to storage.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                onClick = onOpenPractice,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("guide_open_camera_btn")
            ) {
                Icon(Icons.Default.Videocam, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open Live Camera Practice")
            }
        }
    }
}

@Composable
private fun GuideStep(title: String, detail: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(detail, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraPracticeScreen(
    sign: SignItem,
    evaluationState: PracticeEvaluationUiState,
    lowPowerMode: Boolean,
    captionsOn: Boolean,
    reduceMotion: Boolean,
    vibrationEnabled: Boolean = true,
    aiSignCheckEnabled: Boolean = true,
    onSubmitFrames: (SignItem, List<ByteArray>, Double, Double) -> Unit,
    onSelfCompareVerdict: (SignItem, Boolean) -> Unit,
    onFlagWrongResult: (SignItem, Int, Double, String) -> Unit,
    onRetry: () -> Unit,
    onWipeCapturedFrames: () -> Unit = {},
    onOpenGuide: () -> Unit,
    onBack: () -> Unit
) {
    ObscuredTouchProtectionEffect()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var useFrontCamera by remember { mutableStateOf(true) }
    var countdown by remember { mutableIntStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var cameraBindError by remember { mutableStateOf<String?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    val controller = remember(context) { InMemorySignCameraController(context) }
    val framing by controller.framingStatus.collectAsStateWithLifecycle()
    val capturedCount by controller.capturedCount.collectAsStateWithLifecycle()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    // Scenario 10 & Privacy: Abort incomplete recording on pause/stop & wipe RAM frames on stop/leave
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                if (isRecording || countdown > 0) {
                    countdown = 0
                    isRecording = false
                    controller.abortCaptureOnInterruption()
                }
            }
            if (event == Lifecycle.Event.ON_STOP) {
                controller.clearBuffers()
                onWipeCapturedFrames()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.release()
            onWipeCapturedFrames()
        }
    }

    LaunchedEffect(evaluationState.result) {
        if (evaluationState.result != null && vibrationEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000L)
            countdown -= 1
            if (countdown == 0) {
                isRecording = true
                controller.startInMemoryCapture(lowPowerMode = lowPowerMode) { frames, luma, stdDev ->
                    isRecording = false
                    onSubmitFrames(sign, frames, luma, stdDev)
                }
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Camera Framing Help") },
            text = {
                Text(
                    "• Stand 1–2m back with soft light in front of you.\n" +
                        (if (sign.twoHanded) "• This ${sign.language.code} sign uses BOTH hands — keep both visible."
                        else "• Keep your signing hand and face clearly inside the outline.") +
                        "\n• No microphone permission is used; frames stay in RAM only."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Got it") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showHelpDialog = false
                    onOpenGuide()
                }) { Text("Full Guide") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Practice: ${sign.word} (${sign.language.code})") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { useFrontCamera = !useFrontCamera }) {
                        Icon(Icons.Default.Cameraswitch, contentDescription = "Switch camera")
                    }
                    IconButton(onClick = { showHelpDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Camera help")
                    }
                }
            )
        },
        bottomBar = {
            // Scenario 2: Main action in large 54dp bottom bar respecting navigationBarsPadding + obscured touch filtering
            Surface(tonalElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (evaluationState.result != null || evaluationState.errorMessage != null) {
                        OutlinedButton(
                            onClick = {
                                controller.clearBuffers()
                                onRetry()
                            },
                            modifier = Modifier.weight(1f).height(52.dp).testTag("practice_retry_btn")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Retry")
                        }
                    }
                    if (evaluationState.errorMessage != null && evaluationState.capturedFrames.isNotEmpty() && aiSignCheckEnabled) {
                        OutlinedButton(
                            onClick = {
                                onSubmitFrames(sign, evaluationState.capturedFrames, framing.avgLuminance, framing.lumaStdDev)
                            },
                            enabled = !evaluationState.isSubmitting,
                            modifier = Modifier.weight(1f).height(52.dp).testTag("retry_upload_btn")
                        ) {
                            Text("Retry Check")
                        }
                    }
                    Button(
                        onClick = {
                            onRetry()
                            countdown = 3
                        },
                        enabled = hasCameraPermission &&
                            aiSignCheckEnabled &&
                            !isRecording &&
                            countdown == 0 &&
                            !evaluationState.isSubmitting,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(52.dp)
                            .testTag("start_sign_check_btn")
                    ) {
                        Text(
                            when {
                                !aiSignCheckEnabled -> "AI Check Paused (Use Self-Compare)"
                                countdown > 0 -> "Starting in $countdown..."
                                isRecording -> "Recording ($capturedCount/7 frames)..."
                                evaluationState.isSubmitting -> "Evaluating..."
                                else -> "Record 2.5s Check"
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Camera Preview or Permission Explanation
            if (!hasCameraPermission) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Camera Permission Needed",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.semantics { heading() }
                        )
                        Text(
                            "SignSetu uses your camera only during practice to sample 6–8 frames in memory. Videos are never saved, and microphone permission is never requested.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("grant_camera_perm_btn")
                        ) {
                            Text("Allow Camera Access")
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(270.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                ) {
                    LaunchedEffect(previewViewRef, lifecycleOwner, useFrontCamera, lowPowerMode, hasCameraPermission) {
                        val pv = previewViewRef ?: return@LaunchedEffect
                        if (hasCameraPermission) {
                            controller.bindCamera(
                                lifecycleOwner = lifecycleOwner,
                                previewView = pv,
                                useFrontCamera = useFrontCamera,
                                lowPowerMode = lowPowerMode,
                                onError = { cameraBindError = it }
                            )
                        }
                    }

                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                // Scenario 2: Filter touches when obscured by overlay banners
                                filterTouchesWhenObscured = true
                                previewViewRef = this
                            }
                        },
                        update = { pv ->
                            if (previewViewRef !== pv) {
                                previewViewRef = pv
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Framing Guide Outline Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val outlineColor = when {
                            framing.isLowContrast || framing.isOverexposed -> SignWarmRed
                            framing.isLowLight -> SignSaffron
                            else -> SignTeal
                        }
                        drawRoundRect(
                            color = outlineColor.copy(alpha = 0.85f),
                            topLeft = Offset(w * 0.14f, h * 0.08f),
                            size = Size(w * 0.72f, h * 0.84f),
                            cornerRadius = CornerRadius(24f, 24f),
                            style = Stroke(width = 4f)
                        )
                    }

                    // Live Framing / Lighting Pill (liveRegion = Polite for TalkBack)
                    Surface(
                        color = Color.Black.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(10.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = if (framing.isLowLight || framing.isLowContrast || framing.isOverexposed) SignSaffron else SignTeal,
                                modifier = Modifier.size(16.dp)
                            )
                            val liveCheckTip = when {
                                framing.cameraInterrupted -> framing.tipText
                                framing.isLowContrast -> "Lens blocked or too uniform — keep head & hands visible."
                                framing.isLowLight -> "More light needed — face a light source."
                                framing.isOverexposed -> "Move back 1–2m & reduce bright glare."
                                sign.twoHanded -> "Show both hands clearly inside the frame (${sign.language.code})."
                                else -> "Lighting looks good. Keep head & hands in outline."
                            }
                            Text(
                                text = liveCheckTip,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }

                    if (countdown > 0) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = "$countdown",
                                style = MaterialTheme.typography.displaySmall,
                                color = SignSaffron,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            if (cameraBindError != null) {
                Text(
                    "Camera preview note: $cameraBindError. You can still review the reference & Self-Compare below.",
                    color = SignWarmRed,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Progress States (Spec Page 12)
            if (evaluationState.stage != SignCheckProgressStage.IDLE) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(evaluationState.stage.label, style = MaterialTheme.typography.titleMedium)
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            // Evaluation Result Card
            val isLightSurface = MaterialTheme.colorScheme.surface.luminance() > 0.5f
            val tealText = if (isLightSurface) SignTealAccessible else SignTeal
            val saffronText = if (isLightSurface) SignSaffronAccessible else SignSaffron
            evaluationState.result?.let { res ->
                if (res.noticeBanner != null) {
                    FirebaseAiNoticeCard(notice = res.noticeBanner)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(
                        1.5.dp,
                        when {
                            res.isLowConfidence -> SignSaffron
                            res.correct -> SignTeal
                            else -> SignWarmRed
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = when {
                                        res.isLowConfidence -> Icons.Default.Refresh
                                        res.correct -> Icons.Default.CheckCircle
                                        else -> Icons.Default.Warning
                                    },
                                    contentDescription = when {
                                        res.isLowConfidence -> "Try again"
                                        res.correct -> "Passed"
                                        else -> "Needs adjustment"
                                    },
                                    tint = when {
                                        res.isLowConfidence -> saffronText
                                        res.correct -> tealText
                                        else -> SignWarmRed
                                    }
                                )
                                Text(
                                    text = when {
                                        res.isLowConfidence -> "Not sure, try again"
                                        res.isSampleDemo -> "Sample Demo Score: ${res.score}/100"
                                        else -> "Score: ${res.score}/100"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.semantics { heading() }
                                )
                            }
                            Text(
                                text = "Confidence ${(res.confidence * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        if (res.observedSignals.isNotEmpty()) {
                            Text("1. Observed Signals", style = MaterialTheme.typography.labelLarge, color = tealText)
                            res.observedSignals.forEach { obs ->
                                Text("• $obs", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (res.unreliableOrUnknown.isNotEmpty()) {
                            Text("2. Cannot Reliably Determine", style = MaterialTheme.typography.labelLarge, color = saffronText)
                            res.unreliableOrUnknown.forEach { unk ->
                                Text("? $unk", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (res.whatWasRight.isNotEmpty()) {
                            Text("What Was Right", style = MaterialTheme.typography.labelLarge, color = tealText)
                            res.whatWasRight.forEach { ok ->
                                Text("✓ $ok", style = MaterialTheme.typography.bodyMedium, color = tealText)
                            }
                        }
                        if (res.issues.isNotEmpty()) {
                            Text("3. What to Check / Fix", style = MaterialTheme.typography.labelLarge, color = SignWarmRed)
                            res.issues.forEach { issue ->
                                Text("• [${issue.category}] ${issue.description}", style = MaterialTheme.typography.bodyMedium)
                                Text("  Suggestion: ${issue.suggestion}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text("4. Actionable Tip: ${res.tip}", style = MaterialTheme.typography.labelLarge)
                        if (res.prototypeAccuracyNote.isNotBlank()) {
                            Text(
                                res.prototypeAccuracyNote,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (!evaluationState.flaggedSuccess) {
                            TextButton(
                                onClick = {
                                    onFlagWrongResult(sign, res.score, res.confidence, "User flagged evaluation for prompt review")
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Report Wrong Result (No Video Stored)")
                            }
                        } else {
                            Text("Flag recorded (metadata only).", style = MaterialTheme.typography.labelMedium, color = tealText)
                        }
                    }
                }
            }

            if (evaluationState.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        evaluationState.errorMessage,
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // RAM Buffer Deletion Status Confirmation
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RAM Status: ${evaluationState.framesPurgeStatus.label}",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (evaluationState.capturedFrames.isNotEmpty()) {
                        TextButton(onClick = {
                            controller.clearBuffers()
                            onWipeCapturedFrames()
                        }) {
                            Text("Purge RAM")
                        }
                    }
                }
            }

            // Side-by-Side Captured In-Memory Frames Replay (bitmaps recycled on dispose)
            if (evaluationState.capturedFrames.isNotEmpty()) {
                Text("Captured Key Frames (RAM Only — Side-by-Side Replay)", style = MaterialTheme.typography.titleMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    evaluationState.capturedFrames.forEachIndexed { idx, bytes ->
                        val bmp by produceState<Bitmap?>(initialValue = null, key1 = bytes) {
                            value = withContext(Dispatchers.Default) {
                                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            }
                        }
                        val decodedBmp = bmp
                        if (decodedBmp != null) {
                            DisposableEffect(decodedBmp) {
                                onDispose {
                                    if (!decodedBmp.isRecycled) decodedBmp.recycle()
                                }
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(
                                    bitmap = decodedBmp.asImageBitmap(),
                                    contentDescription = "Captured frame ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 86.dp, height = 110.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Text("#${idx + 1}", style = MaterialTheme.typography.labelMedium)
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 86.dp, height = 110.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                )
                                Text("#${idx + 1}", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Reference Guide & Self-Compare Fallback (Always available offline / without Gemini)
            SignMotionVisualizer(
                sign = sign,
                speedMultiplier = 0.75f,
                mirrored = false,
                captionsOn = captionsOn,
                reduceMotion = reduceMotion,
                powerSaveMode = lowPowerMode
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Self-Compare Fallback (Honest Offline Practice)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Compare your hands against the 5-part reference: ${sign.handshape} • ${sign.movement}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!evaluationState.selfCompareSaved) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSelfCompareVerdict(sign, true) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("self_compare_good_btn")
                            ) {
                                Text("Matched Well")
                            }
                            OutlinedButton(
                                onClick = { onSelfCompareVerdict(sign, false) },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("self_compare_retry_btn")
                            ) {
                                Text("Needs Review")
                            }
                        }
                    } else {
                        Text("Self-assessment saved!", color = tealText, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
