package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import java.util.Locale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.content.LanguagePacksRepository
import com.example.domain.model.AppLocale
import com.example.domain.model.PersonalizedPlanResult
import com.example.domain.model.SentenceBuildResult
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage
import com.example.ui.MainDashboardState
import com.example.ui.TutorChatMessage
import com.example.ui.components.FirebaseAiNoticeCard
import com.example.ui.components.SignMotionVisualizer
import com.example.ui.components.SignSetuEmptyStateCard
import com.example.ui.components.SignSetuErrorCard
import com.example.ui.theme.SignIndigo
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignTeal
import com.example.ui.theme.SignWarmRed
import java.util.UUID
import kotlinx.coroutines.delay

@Composable
fun PracticeHubScreen(
    state: MainDashboardState,
    packsRepo: LanguagePacksRepository,
    onQuizAttempt: (SignItem, Boolean, String) -> Unit,
    onOpenShowTheSignCamera: (SignItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.activeLanguage
    val signs = remember(lang) { packsRepo.getSigns(lang) }
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Match") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Show Sign") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Mistakes") })
            Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Timed") })
        }

        when (selectedTab) {
            0 -> MatchTheSignTab(
                signs = signs,
                captionsOn = state.settings.captionsAlwaysOn,
                reduceMotion = state.settings.reduceMotion,
                powerSaveMode = state.systemHealth.isPowerSaveMode,
                vibrationEnabled = state.settings.vibrationFeedback,
                onSubmitAnswer = onQuizAttempt
            )
            1 -> ShowTheSignTab(signs = signs, onLaunchCamera = onOpenShowTheSignCamera)
            2 -> MistakeReviewTab(
                state = state,
                signs = signs,
                onPracticeSign = onOpenShowTheSignCamera
            )
            3 -> TimedChallengeTab(
                signs = signs,
                onAnswer = onQuizAttempt
            )
        }
    }
}

@Composable
private fun MatchTheSignTab(
    signs: List<SignItem>,
    captionsOn: Boolean,
    reduceMotion: Boolean,
    powerSaveMode: Boolean,
    vibrationEnabled: Boolean,
    onSubmitAnswer: (SignItem, Boolean, String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var index by remember(signs) { mutableIntStateOf(0) }
    var selectedWord by remember(index, signs) { mutableStateOf<String?>(null) }
    var attemptId by remember(index, signs) { mutableStateOf(UUID.randomUUID().toString()) }

    val target = signs.getOrElse(index % signs.size) { signs.first() }
    val choices = remember(target.id, signs) {
        (listOf(target) + signs.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Match the Sign to Its Word", style = MaterialTheme.typography.titleLarge)
        SignMotionVisualizer(
            sign = target,
            speedMultiplier = 1.0f,
            mirrored = false,
            captionsOn = captionsOn,
            reduceMotion = reduceMotion,
            powerSaveMode = powerSaveMode
        )
        Text("Clue: ${target.handshape}", style = MaterialTheme.typography.bodyMedium)

        choices.forEach { option ->
            val chosen = selectedWord == option.word
            val isCorrectOption = option.id == target.id
            val borderColor = when {
                selectedWord == null -> MaterialTheme.colorScheme.outline
                isCorrectOption -> SignTeal
                chosen -> SignWarmRed
                else -> MaterialTheme.colorScheme.outline
            }
            OutlinedButton(
                onClick = {
                    if (selectedWord == null) {
                        selectedWord = option.word
                        if (vibrationEnabled) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        onSubmitAnswer(target, isCorrectOption, attemptId)
                    }
                },
                border = BorderStroke(if (selectedWord != null && (chosen || isCorrectOption)) 2.dp else 1.dp, borderColor),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("${option.word} (${option.wordHindi})")
            }
        }

        if (selectedWord != null) {
            val wasRight = selectedWord == target.word
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (wasRight) SignTeal.copy(alpha = 0.16f) else SignWarmRed.copy(alpha = 0.16f)
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (wasRight) "Correct! +15 XP • +5 Coins" else "Not quite — Answer: ${target.word}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(onClick = {
                        index++
                        selectedWord = null
                        attemptId = UUID.randomUUID().toString()
                    }) {
                        Text("Next")
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowTheSignTab(
    signs: List<SignItem>,
    onLaunchCamera: (SignItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Show the Sign on Camera", style = MaterialTheme.typography.titleLarge)
            Text("Pick any prompt and sign it using the Camera Guide & Sign Check.", style = MaterialTheme.typography.bodyMedium)
        }
        items(signs, key = { it.id }) { sign ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${sign.word} (${sign.wordHindi})", style = MaterialTheme.typography.titleMedium)
                        Text(sign.category.titleEn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { onLaunchCamera(sign) }) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign")
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeReviewTab(
    state: MainDashboardState,
    signs: List<SignItem>,
    onPracticeSign: (SignItem) -> Unit
) {
    val now = System.currentTimeMillis()
    val dueSigns = remember(state.masteryByKey, signs) {
        signs.filter { s ->
            val m = state.masteryByKey["${s.language.code}_${s.id}"]
            m != null && (!m.mastered || m.nextReviewEpochMs <= now)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Spaced Repetition & Mistake Review", style = MaterialTheme.typography.titleLarge)
        if (dueSigns.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SignTeal)
                    Text("No weak signs due right now! Practice any lesson or Match game to build your spaced-repetition queue.")
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(dueSigns, key = { it.id }) { sign ->
                    val m = state.masteryByKey["${sign.language.code}_${sign.id}"]
                    val isDueNow = (m?.nextReviewEpochMs ?: 0L) <= now
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = if (isDueNow) BorderStroke(1.dp, SignSaffron.copy(alpha = 0.7f)) else null
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(sign.word, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        if (isDueNow) "DUE NOW" else "WEAK SIGN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDueNow) SignWarmRed else SignSaffron,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    "Last score: ${m?.lastScore ?: 0}% • Interval: ${m?.intervalDays ?: 1}d • Reps: ${m?.repetitions ?: 0} • Ease ${String.format(Locale.US, "%.1f", m?.easeFactor ?: 2.5f)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = { onPracticeSign(sign) }) {
                                Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Review")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimedChallengeTab(
    signs: List<SignItem>,
    onAnswer: (SignItem, Boolean, String) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(45) }
    var score by remember { mutableIntStateOf(0) }
    var qIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        if (running) {
            while (secondsLeft > 0 && running) {
                delay(1000L)
                secondsLeft -= 1
            }
            running = false
        }
    }

    val current = signs.getOrElse(qIndex % signs.size) { signs.first() }
    val options = remember(current.id, signs) {
        (listOf(current) + signs.filter { it.id != current.id }.shuffled().take(2)).shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Timed XP Sprint", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Default.Timer, contentDescription = null, tint = SignSaffron)
                Text("${secondsLeft}s • Score $score", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (!running) {
            Button(
                onClick = {
                    secondsLeft = 45
                    score = 0
                    qIndex = 0
                    running = true
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (secondsLeft == 0) "Play Again (Last: $score)" else "Start 45s Timed Challenge")
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Which sign matches this description?", style = MaterialTheme.typography.labelLarge)
                    Text(current.explanation, style = MaterialTheme.typography.bodyLarge)
                }
            }
            options.forEach { opt ->
                OutlinedButton(
                    onClick = {
                        val correct = opt.id == current.id
                        if (correct) score += 15
                        onAnswer(current, correct, UUID.randomUUID().toString())
                        qIndex++
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(opt.word)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareModeScreen(
    packsRepo: LanguagePacksRepository,
    onPracticeSign: (SignItem) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val entries = remember { packsRepo.getCompareEntries() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val current = entries[selectedIdx]

    Column(modifier = modifier.fillMaxSize()) {
        if (onBack != null) {
            TopAppBar(
                title = { Text("Compare ISL · ASL · BSL") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Compare One Word Across 3 Independent Sign Languages", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                entries.forEachIndexed { idx, item ->
                    FilterChip(
                        selected = idx == selectedIdx,
                        onClick = { selectedIdx = idx },
                        label = { Text(item.titleEn) }
                    )
                }
            }

            listOf(current.islSign, current.aslSign, current.bslSign).filterNotNull().forEach { sign ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.5.dp, sign.language.accentColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${sign.language.code} — ${sign.language.fullName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = sign.language.accentColor
                            )
                            Text(
                                if (sign.twoHanded) "2-Handed" else "1-Handed",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Text("Handshape: ${sign.handshape}", style = MaterialTheme.typography.bodyMedium)
                        Text("Movement: ${sign.movement}", style = MaterialTheme.typography.bodyMedium)
                        Text("Explanation: ${sign.explanation}", style = MaterialTheme.typography.bodyMedium)
                        if (sign.regionalVariation.isNotBlank()) {
                            Text("Regional note: ${sign.regionalVariation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Status: ${sign.verificationStatus.label}", style = MaterialTheme.typography.labelMedium, color = SignSaffron)
                        Text("Credit: ${sign.sourceAttribution}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedButton(onClick = { onPracticeSign(sign) }) {
                            Text("Practice ${sign.language.code} Sign")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentenceBuilderScreen(
    language: SignLanguage,
    locale: AppLocale,
    packsRepo: LanguagePacksRepository,
    result: SentenceBuildResult?,
    error: String?,
    isLoading: Boolean = false,
    isAudioPlaying: Boolean,
    onBuildSentence: (SignLanguage, List<String>) -> Unit,
    onSpeak: (String, AppLocale) -> Unit,
    onPauseAudio: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val signs = remember(language) { packsRepo.getSigns(language) }
    val selectedWords = remember { mutableStateListOf<String>() }

    Column(modifier = Modifier.fillMaxSize()) {
        if (onBack != null) {
            TopAppBar(
                title = { Text("${language.code} Sentence Builder") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FirebaseAiNoticeCard(notice = PlaceholderAiRepository.FIREBASE_NOTICE)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Sign Language Grammar & Builder Limitations", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${language.code} has its own spatial grammar, topic-comment word order, and facial non-manual markers (not English or Hindi with hand glosses). " +
                            "Sentence Builder converts a few standalone signs into readable text for study practice only — it does not replace fluent signers or qualified interpreters.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text("Tap supported ${language.code} signs to build a sentence (${selectedWords.size}/6):", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                signs.forEach { sign ->
                    FilterChip(
                        selected = sign.word in selectedWords,
                        onClick = {
                            if (!isLoading && selectedWords.size < 6) selectedWords.add(sign.word)
                        },
                        label = { Text(sign.word) }
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        if (selectedWords.isEmpty()) "Selected sequence: (none yet)"
                        else "Sequence: ${selectedWords.joinToString(" → ")}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onBuildSentence(language, selectedWords.toList()) },
                            enabled = selectedWords.isNotEmpty() && !isLoading,
                            modifier = Modifier.testTag("build_sentence_btn")
                        ) {
                            Text(if (isLoading) "Building..." else "Build Sentence")
                        }
                        OutlinedButton(
                            onClick = { selectedWords.clear() },
                            enabled = !isLoading
                        ) {
                            Text("Clear")
                        }
                    }
                    if (isLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            if (error != null) {
                SignSetuErrorCard(
                    title = "Sentence Builder Unavailable",
                    message = error,
                    retryLabel = if (selectedWords.isNotEmpty() && !isLoading) "Retry" else null,
                    onRetry = { onBuildSentence(language, selectedWords.toList()) }
                )
            }

            result?.let { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.5.dp, SignTeal)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("English: ${res.englishSentence}", style = MaterialTheme.typography.titleLarge)
                        Text("हिन्दी: ${res.hindiSentence}", style = MaterialTheme.typography.titleMedium)
                        Text(res.confidenceNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val spoken = if (locale == AppLocale.HI) res.hindiSentence else res.englishSentence
                                    onSpeak(spoken, locale)
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Speak (Optional)")
                            }
                            if (isAudioPlaying) {
                                OutlinedButton(onClick = onPauseAudio) {
                                    Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Stop")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyPackScreen(
    language: SignLanguage,
    locale: AppLocale,
    packsRepo: LanguagePacksRepository,
    onPracticeSign: (SignItem) -> Unit,
    onBack: () -> Unit
) {
    val phrases = remember(language) { packsRepo.getEmergencyPhrases(language) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${language.code} Offline Emergency Pack") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SignWarmRed.copy(alpha = 0.14f)),
                    border = BorderStroke(1.5.dp, SignWarmRed)
                ) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = SignWarmRed)
                        Text(
                            "100% Offline Ready: Hospital, Police, Doctor, and Help signs remain accessible without internet.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            items(phrases, key = { it.id }) { phrase ->
                val sign = packsRepo.getSignById(phrase.signId)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = SignWarmRed, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                phrase.group.uppercase(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            if (locale == AppLocale.HI) phrase.phraseHi else phrase.phraseEn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text("How to sign (${language.code}): ${phrase.quickCue}", style = MaterialTheme.typography.bodyLarge)
                        if (sign != null) {
                            Button(
                                onClick = { onPracticeSign(sign) },
                                colors = ButtonDefaults.buttonColors(containerColor = SignWarmRed)
                            ) {
                                Text("Open Visual & Practice")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorAndPlanScreen(
    language: SignLanguage,
    messages: List<TutorChatMessage>,
    plan: PersonalizedPlanResult?,
    isTutorLoading: Boolean = false,
    isPlanLoading: Boolean = false,
    planError: String? = null,
    packsRepo: LanguagePacksRepository,
    onAskTutor: (String) -> Unit,
    onRefreshPlan: (Boolean) -> Unit,
    onOpenSign: (SignItem) -> Unit,
    onBack: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    val scenarios = remember { packsRepo.getRealLifeScenarios() }

    LaunchedEffect(language) { onRefreshPlan(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Tutor, Plan & Scenarios") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("AI Tutor") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Plan") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Scenarios") })
            }

            when (tab) {
                0 -> Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FirebaseAiNoticeCard(notice = PlaceholderAiRepository.FIREBASE_NOTICE)
                    if (isTutorLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (msg.isUser) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        if (msg.isUser) "You" else "SignSetu Tutor (Sample)",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                    Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            label = { Text("Ask about ISL, ASL, or BSL signs") },
                            modifier = Modifier.weight(1f),
                            enabled = !isTutorLoading,
                            singleLine = true
                        )
                        IconButton(
                            onClick = {
                                onAskTutor(input)
                                input = ""
                            },
                            enabled = !isTutorLoading && input.isNotBlank()
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send question")
                        }
                    }
                }

                1 -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FirebaseAiNoticeCard(notice = PlaceholderAiRepository.FIREBASE_NOTICE)
                    if (isPlanLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    if (planError != null) {
                        SignSetuErrorCard(
                            title = "Could not load study plan",
                            message = planError,
                            retryLabel = "Retry",
                            onRetry = { onRefreshPlan(true) }
                        )
                    } else if (plan != null) {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, tint = SignIndigo)
                                    Text(plan.focusHeadline, style = MaterialTheme.typography.titleLarge)
                                }
                                Text(plan.rationale, style = MaterialTheme.typography.bodyMedium)
                                plan.recommendedSignIds.mapNotNull { packsRepo.getSignById(it) }.forEach { sign ->
                                    OutlinedButton(
                                        onClick = { onOpenSign(sign) },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Practice ${sign.word}")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onRefreshPlan(true) },
                                    enabled = !isPlanLoading
                                ) {
                                    Text("Refresh Recommendations")
                                }
                            }
                        }
                    } else if (!isPlanLoading) {
                        SignSetuEmptyStateCard(
                            title = "No personalized plan yet",
                            body = "Complete a practice sign or refresh to generate tailored recommendations.",
                            actionLabel = "Generate Plan",
                            onAction = { onRefreshPlan(true) }
                        )
                    }
                }

                2 -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(scenarios, key = { it.id }) { sc ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(sc.titleEn, style = MaterialTheme.typography.titleLarge)
                                Text(sc.setting, style = MaterialTheme.typography.labelMedium, color = SignTeal)
                                sc.steps.forEach { st ->
                                    val matchingSign = packsRepo.getSigns(language).firstOrNull { it.compareKey == st.targetCompareKey }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${st.speaker}: ${st.promptEn}", style = MaterialTheme.typography.bodyMedium)
                                            Text("Target sign: ${st.targetSignWord}", style = MaterialTheme.typography.labelMedium)
                                        }
                                        if (matchingSign != null) {
                                            OutlinedButton(onClick = { onOpenSign(matchingSign) }) {
                                                Text("Sign")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
