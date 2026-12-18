package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.LanguagePacksRepository
import com.example.data.local.LanguageProgressEntity
import com.example.domain.model.AppLocale
import com.example.domain.model.LessonCategory
import com.example.domain.model.LessonModule
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage
import com.example.domain.model.VerificationStatus
import com.example.domain.model.stringsFor
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.MainDashboardState
import com.example.ui.components.LanguageBadgeChip
import com.example.ui.components.OriginalSignSetuLogoCard
import com.example.ui.components.SignMotionVisualizer
import com.example.ui.components.SignSetuEmptyStateCard
import com.example.ui.components.SyncStatusBadge
import com.example.ui.components.SystemBannersStrip
import com.example.ui.theme.SignIndigo
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignSunYellow
import com.example.ui.theme.SignTeal
import com.example.ui.theme.SignWarmRed
import java.util.concurrent.TimeUnit

@Composable
fun HomeDashboardScreen(
    state: MainDashboardState,
    packsRepo: LanguagePacksRepository,
    threeDayBanner: String?,
    resumeCategory: String?,
    onDismissThreeDay: () -> Unit,
    onDismissResume: () -> Unit,
    onResumeSpeaker: () -> Unit,
    onKeepSilent: () -> Unit,
    onOpenLanguageSelector: () -> Unit,
    onOpenLesson: (LessonCategory) -> Unit,
    onOpenSignDetail: (String) -> Unit,
    onOpenCameraGuide: () -> Unit,
    onOpenDictionary: () -> Unit,
    onOpenLearnGuides: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenSentenceBuilder: () -> Unit,
    onOpenEmergencyPack: () -> Unit,
    onOpenTutor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.activeLanguage
    val strings = stringsFor(state.settings.locale)
    val prog = state.progressByLanguage[lang] ?: LanguageProgressEntity(language = lang.code)
    val epochDay = System.currentTimeMillis() / TimeUnit.DAYS.toMillis(1)
    val signOfTheDay = remember(lang, epochDay) { packsRepo.getSignOfTheDay(lang, epochDay) }
    val orderedLessons = remember(lang, state.profile.learningGoal) {
        packsRepo.getOrderedLessons(lang, state.profile.learningGoal)
    }
    val weakSigns = remember(lang, state.masteryByKey) {
        packsRepo.getSigns(lang).filter { sign ->
            val m = state.masteryByKey["${lang.code}_${sign.id}"]
            m != null && !m.mastered
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            OriginalSignSetuLogoCard(imageHeight = 100.dp, compactMarkOnly = true)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${strings.welcomeBack}, ${state.profile.displayName}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = strings.tagline,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onOpenLanguageSelector() }
                        .testTag("home_switch_language_chip"),
                    contentAlignment = Alignment.Center
                ) {
                    LanguageBadgeChip(language = lang)
                }
            }
        }

        item {
            SyncStatusBadge(
                summary = state.syncStatusSummary,
                isOnline = state.systemHealth.isOnline,
                pendingCount = state.pendingJobs.size,
                modifier = Modifier.testTag("home_sync_status_badge")
            )
        }

        item {
            SystemBannersStrip(
                health = state.systemHealth,
                threeDayBanner = threeDayBanner,
                resumeCategory = resumeCategory,
                pendingJobsCount = state.pendingJobs.size,
                onDismissThreeDay = onDismissThreeDay,
                onResumeLesson = { catName ->
                    val cat = LessonCategory.entries.firstOrNull { it.name == catName } ?: LessonCategory.GREETINGS
                    onOpenLesson(cat)
                },
                onDismissResume = onDismissResume,
                onResumeSpeaker = onResumeSpeaker,
                onKeepSilent = onKeepSilent
            )
        }

        // Streak, Coins, XP, Level
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatPillCard(
                    label = strings.streakLabel,
                    value = "${prog.streakDays}d",
                    icon = Icons.Default.LocalFireDepartment,
                    tint = SignSaffron,
                    modifier = Modifier.weight(1f)
                )
                StatPillCard(
                    label = strings.xpLabel,
                    value = "${prog.xp}",
                    icon = Icons.Default.Star,
                    tint = SignSunYellow,
                    modifier = Modifier.weight(1f)
                )
                StatPillCard(
                    label = strings.coinsLabel,
                    value = "${prog.coins}",
                    icon = Icons.Default.MonetizationOn,
                    tint = SignTeal,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Daily Goal Progress
        item {
            val goalRatio = (prog.dailySignsDone.toFloat() / prog.dailyGoalTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Level ${prog.level} • ${strings.dailyGoalLabel}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "${prog.dailySignsDone}/${prog.dailyGoalTarget} signs",
                            style = MaterialTheme.typography.labelLarge,
                            color = SignTeal
                        )
                    }
                    LinearProgressIndicator(
                        progress = { goalRatio },
                        modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = lang.accentColor
                    )
                }
            }
        }

        // Continue Learning Card
        item {
            val nextLesson = orderedLessons.firstOrNull()
            if (nextLesson != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = lang.accentColor.copy(alpha = 0.14f)),
                    border = BorderStroke(1.5.dp, lang.accentColor)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(strings.continueLearning, style = MaterialTheme.typography.labelLarge, color = lang.accentColor)
                        Text(
                            if (state.settings.locale == AppLocale.HI) nextLesson.category.titleHi else nextLesson.category.titleEn,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            if (state.settings.locale == AppLocale.HI) nextLesson.descriptionHi else nextLesson.descriptionEn,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenLesson(nextLesson.category) },
                                modifier = Modifier.testTag("home_continue_lesson_btn")
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Start Lesson")
                            }
                            OutlinedButton(
                                onClick = onOpenCameraGuide,
                                modifier = Modifier.testTag("home_camera_guide_btn")
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.cameraGuide)
                            }
                        }
                    }
                }
            }
        }

        // Sign of the Day
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSignDetail(signOfTheDay.id) }
                    .testTag("home_sign_of_day_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.signOfTheDay, style = MaterialTheme.typography.labelLarge, color = SignIndigo)
                        Text(signOfTheDay.category.titleEn, style = MaterialTheme.typography.labelMedium)
                    }
                    Text(
                        "${signOfTheDay.word} (${signOfTheDay.wordHindi})",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(signOfTheDay.explanation, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Weak signs if any
        if (weakSigns.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${strings.weakSigns} (${weakSigns.size})", style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            weakSigns.forEach { sign ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onOpenSignDetail(sign.id) },
                                    label = { Text(sign.word) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Action Grid
        item {
            Text(strings.quickPractice, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(strings.learnGuides, Icons.AutoMirrored.Filled.MenuBook, SignSaffron, onOpenLearnGuides, Modifier.weight(1f), "quick_learn_guides")
                    QuickActionTile(strings.dictionary, Icons.Default.Search, SignIndigo, onOpenDictionary, Modifier.weight(1f), "quick_dictionary")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(strings.compareMode, Icons.AutoMirrored.Filled.CompareArrows, SignTeal, onOpenCompare, Modifier.weight(1f), "quick_compare")
                    QuickActionTile(strings.sentenceBuilder, Icons.Default.TextFields, SignIndigo, onOpenSentenceBuilder, Modifier.weight(1f), "quick_sentence")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionTile(strings.emergencyPack, Icons.Default.MedicalServices, Color(0xFFD9383A), onOpenEmergencyPack, Modifier.weight(1f), "quick_emergency")
                    QuickActionTile(strings.aiTutor, Icons.Default.Psychology, SignSaffron, onOpenTutor, Modifier.weight(1f), "quick_tutor")
                }
            }
        }
    }
}

@Composable
private fun StatPillCard(
    label: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 2)
        }
    }
}

@Composable
fun LessonsRoadmapScreen(
    state: MainDashboardState,
    packsRepo: LanguagePacksRepository,
    onOpenLessonCategory: (LessonCategory) -> Unit,
    onOpenLearnGuides: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.activeLanguage
    val lessons = remember(lang, state.profile.learningGoal) {
        packsRepo.getOrderedLessons(lang, state.profile.learningGoal)
    }
    val signsById = remember(lang) { packsRepo.getSigns(lang).associateBy { it.id } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("${lang.code} Learning Roadmap", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "6 structured MVP themes • Goal priority: ${state.profile.learningGoal}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onOpenLearnGuides) {
                    Text("8 Guides")
                }
            }
        }

        items(lessons, key = { it.id }) { module ->
            val masteredInModule = module.signIds.count { id ->
                state.masteryByKey["${lang.code}_$id"]?.mastered == true
            }
            val ratio = (masteredInModule.toFloat() / module.signIds.size.coerceAtLeast(1)).coerceIn(0f, 1f)
            val moduleTiers = module.signIds.mapNotNull { signsById[it]?.difficulty }.distinct()
            val tierLabel = when {
                moduleTiers.isEmpty() -> "Beginner"
                moduleTiers.size == 1 -> moduleTiers.first()
                else -> "${moduleTiers.first()} – ${moduleTiers.last()}"
            }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLessonCategory(module.category) }
                    .testTag("lesson_card_${module.category.name.lowercase()}"),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val unlocked = module.unlockedByDefault || module.order <= 1
                            Icon(
                                imageVector = if (unlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                contentDescription = if (unlocked) "Lesson unlocked" else "Lesson locked",
                                tint = if (unlocked) SignTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                if (state.settings.locale == AppLocale.HI) module.category.titleHi else module.category.titleEn,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Text(
                            "$masteredInModule / ${module.signIds.size} mastered",
                            style = MaterialTheme.typography.labelMedium,
                            color = SignTeal
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = lang.accentColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "Level: $tierLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = lang.accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        if (state.settings.locale == AppLocale.HI) module.descriptionHi else module.descriptionEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = lang.accentColor
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    sign: SignItem,
    categorySigns: List<SignItem>,
    isBookmarked: Boolean,
    captionsOn: Boolean,
    reduceMotion: Boolean,
    powerSaveMode: Boolean = false,
    onSelectSign: (SignItem) -> Unit,
    onMarkViewed: (SignItem) -> Unit,
    onToggleBookmark: (SignItem) -> Unit,
    onOpenCameraPractice: (SignItem) -> Unit,
    onBack: () -> Unit
) {
    var speed by remember { mutableFloatStateOf(1.0f) }
    var mirrored by remember { mutableStateOf(false) }

    LaunchedEffect(sign.id) {
        onMarkViewed(sign)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${sign.language.code} • ${sign.word}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleBookmark(sign) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark sign"
                        )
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
            // Switch signs inside this lesson
            if (categorySigns.size > 1) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categorySigns.forEach { item ->
                        FilterChip(
                            selected = item.id == sign.id,
                            onClick = { onSelectSign(item) },
                            label = { Text(item.word) }
                        )
                    }
                }
            }

            SignMotionVisualizer(
                sign = sign,
                speedMultiplier = speed,
                mirrored = mirrored,
                captionsOn = captionsOn,
                reduceMotion = reduceMotion,
                powerSaveMode = powerSaveMode
            )

            // Playback controls: Slow-motion & Mirror mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(0.5f, 0.75f, 1.0f).forEach { s ->
                    FilterChip(
                        selected = speed == s,
                        onClick = { speed = s },
                        leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("${s}x") }
                    )
                }
                FilterChip(
                    selected = mirrored,
                    onClick = { mirrored = !mirrored },
                    leadingIcon = { Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("Mirror") }
                )
            }

            // Text Explanation
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${sign.word} / ${sign.wordHindi}", style = MaterialTheme.typography.titleLarge)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = sign.language.accentColor.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${sign.difficulty} Level",
                                style = MaterialTheme.typography.labelMedium,
                                color = sign.language.accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(sign.explanation, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        sign.explanationHindi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 5-Part Breakdown + Regional Variation
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Five Parts of This Sign", style = MaterialTheme.typography.titleMedium)
                    ParameterRow("1. Handshape", sign.handshape)
                    ParameterRow("2. Location", sign.location)
                    ParameterRow("3. Movement", sign.movement)
                    ParameterRow("4. Palm Orientation", sign.palmOrientation)
                    ParameterRow("5. Facial Expression", sign.facialExpression)
                    if (sign.regionalVariation.isNotBlank()) {
                        ParameterRow("Regional Variation Note", sign.regionalVariation)
                    }
                }
            }

            // Source attribution & honest verification status
            val isVerifiedBySigner = sign.expertReviewed && sign.verificationStatus == VerificationStatus.COMMUNITY_VERIFIED
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = if (!isVerifiedBySigner) BorderStroke(1.dp, SignSaffron.copy(alpha = 0.7f)) else null
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = if (isVerifiedBySigner) Icons.Default.Verified else Icons.Default.Warning,
                            contentDescription = if (isVerifiedBySigner) "Verified by fluent signer" else "Unverified prototype content",
                            tint = if (isVerifiedBySigner) SignTeal else SignSaffron,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(sign.verificationStatus.label, style = MaterialTheme.typography.labelLarge)
                    }
                    Text("Source: ${sign.sourceAttribution}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Honest Media Notice: Reference clip playback uses an offline geometric motion guide (zero AI-generated hand images). Attach self-recorded or licensed MP4 sign videos before public launch.",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = { onOpenCameraPractice(sign) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("your_turn_camera_button")
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Your Turn (Practice on Camera)")
            }
        }
    }
}

@Composable
private fun ParameterRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = SignIndigo)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnGuidesScreen(
    language: SignLanguage,
    locale: AppLocale,
    packsRepo: LanguagePacksRepository,
    onPracticeCategory: (LessonCategory) -> Unit,
    onBack: () -> Unit
) {
    val sections = remember(language) { packsRepo.getLearnGuides(language) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${language.code} Learn Guide (8 Sections)") },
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
            items(sections, key = { it.sectionIndex }) { sec ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Section ${sec.sectionIndex}: ${if (locale == AppLocale.HI) sec.titleHi else sec.titleEn}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(sec.summary, style = MaterialTheme.typography.bodyLarge)
                        sec.keyPoints.forEach { pt ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SignTeal, modifier = Modifier.size(16.dp))
                                Text(pt, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Surface(
                            color = language.accentColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "Language Difference: ${sec.languageDifferenceNote}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Text("Credit: ${sec.sourceCredit}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = { onPracticeCategory(sec.matchingCategory) },
                            modifier = Modifier.fillMaxWidth().testTag("guide_practice_${sec.sectionIndex}")
                        ) {
                            Text("Practice This (${sec.matchingCategory.titleEn})")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DictionaryScreen(
    state: MainDashboardState,
    packsRepo: LanguagePacksRepository,
    onSelectSign: (SignItem) -> Unit,
    onToggleBookmark: (SignItem) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.activeLanguage
    val allSigns = remember(lang) { packsRepo.getSigns(lang) }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<LessonCategory?>(null) }
    var selectedDifficulty by remember { mutableStateOf<String?>(null) }
    var selectedLetter by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableIntStateOf(0) }

    val letters = remember(allSigns) { allSigns.map { it.letter }.distinct().sorted() }
    val difficulties = remember { listOf("Beginner", "Intermediate", "Advanced") }

    val filtered = remember(allSigns, query, selectedCategory, selectedDifficulty, selectedLetter, tab, state.masteryByKey) {
        allSigns.filter { sign ->
            val m = state.masteryByKey["${lang.code}_${sign.id}"]
            val tabMatch = when (tab) {
                1 -> m?.isBookmarked == true
                2 -> (m?.lastViewedEpochMs ?: 0L) > 0L
                else -> true
            }
            val queryMatch = query.isBlank() ||
                sign.word.contains(query, ignoreCase = true) ||
                sign.wordHindi.contains(query, ignoreCase = true)
            val catMatch = selectedCategory == null || sign.category == selectedCategory
            val diffMatch = selectedDifficulty == null || sign.difficulty.equals(selectedDifficulty, ignoreCase = true)
            val letterMatch = selectedLetter == null || sign.letter.equals(selectedLetter, ignoreCase = true)
            tabMatch && queryMatch && catMatch && diffMatch && letterMatch
        }.let { list ->
            if (tab == 2) list.sortedByDescending { state.masteryByKey["${lang.code}_${it.id}"]?.lastViewedEpochMs ?: 0L }
            else list
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${lang.code} Dictionary") },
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
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Search sign in English or Hindi") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("dictionary_search_input")
            )

            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("All (${allSigns.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Bookmarks") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Recent") })
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All Themes") }
                )
                LessonCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(cat.titleEn) }
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedDifficulty == null,
                    onClick = { selectedDifficulty = null },
                    label = { Text("All Levels") }
                )
                difficulties.forEach { level ->
                    FilterChip(
                        selected = selectedDifficulty == level,
                        onClick = { selectedDifficulty = if (selectedDifficulty == level) null else level },
                        label = { Text(level) }
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedLetter == null,
                    onClick = { selectedLetter = null },
                    label = { Text("All Letters") }
                )
                letters.forEach { l ->
                    FilterChip(
                        selected = selectedLetter == l,
                        onClick = { selectedLetter = if (selectedLetter == l) null else l },
                        label = { Text(l) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                val (emptyTitle, emptyBody) = when (tab) {
                    1 -> "No bookmarked signs yet" to "Tap the bookmark icon on any sign to save it for quick offline review."
                    2 -> "No recently viewed signs" to "Open any sign lesson to see it in your recent history."
                    else -> "No matching signs found" to "No ${lang.code} signs match your current search or filter."
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    SignSetuEmptyStateCard(
                        title = emptyTitle,
                        body = emptyBody,
                        actionLabel = "Reset Filters",
                        onAction = {
                            query = ""
                            selectedCategory = null
                            selectedDifficulty = null
                            selectedLetter = null
                            tab = 0
                        },
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filtered, key = { it.id }) { sign ->
                        val bookmarked = state.masteryByKey["${lang.code}_${sign.id}"]?.isBookmarked == true
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSign(sign) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${sign.word} (${sign.wordHindi})", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${sign.category.titleEn} • ${sign.difficulty} • ${if (sign.twoHanded) "Two-handed" else "One-handed"}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onToggleBookmark(sign) }) {
                                    Icon(
                                        if (bookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Toggle bookmark"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
