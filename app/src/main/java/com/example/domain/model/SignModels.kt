package com.example.domain.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.SignIndigo
import com.example.ui.theme.SignSaffron
import com.example.ui.theme.SignTeal

enum class SignLanguage(
    val code: String,
    val fullName: String,
    val hindiName: String,
    val alphabetStyle: String,
    val accentColor: Color,
    val shortSummary: String
) {
    ISL(
        code = "ISL",
        fullName = "Indian Sign Language",
        hindiName = "भारतीय सांकेतिक भाषा",
        alphabetStyle = "Mostly two-handed alphabet",
        accentColor = SignSaffron,
        shortSummary = "Standardized across India (ISLRTC); uses two-handed fingerspelling and distinct grammar."
    ),
    ASL(
        code = "ASL",
        fullName = "American Sign Language",
        hindiName = "अमेरिकी सांकेतिक भाषा",
        alphabetStyle = "One-handed alphabet",
        accentColor = SignIndigo,
        shortSummary = "Widely used in North America; uses one-handed fingerspelling and topic-comment structure."
    ),
    BSL(
        code = "BSL",
        fullName = "British Sign Language",
        hindiName = "ब्रिटिश सांकेतिक भाषा",
        alphabetStyle = "Two-handed alphabet",
        accentColor = SignTeal,
        shortSummary = "Official sign language of the UK; uses two-handed fingerspelling and distinct regional signs."
    )
}

enum class LessonCategory(val titleEn: String, val titleHi: String) {
    ALPHABET("Alphabet", "वर्णमाला"),
    GREETINGS("Greetings", "अभिवादन"),
    FAMILY("Family", "परिवार"),
    NUMBERS("Numbers", "संख्याएँ"),
    DAILY_LIFE("Daily Life", "दैनिक जीवन"),
    EMERGENCY("Emergency", "आपातकाल")
}

enum class UserRole(val label: String) {
    LEARNER("Learner"),
    PARENT("Parent"),
    TEACHER("Teacher"),
    ADMIN("Admin")
}

enum class VerificationStatus(val label: String) {
    SOURCE_ATTRIBUTED("Source Attributed · Unverified (Needs Fluent Signer Review)"),
    COMMUNITY_VERIFIED("Verified by Fluent Signer"),
    NEEDS_REVIEW("Pending Deaf Community Review")
}

enum class AppLocale(val code: String, val label: String) {
    EN("en", "English"),
    HI("hi", "हिन्दी")
}

data class SignItem(
    val id: String,
    val language: SignLanguage,
    val word: String,
    val wordHindi: String,
    val category: LessonCategory,
    val letter: String,
    val handshape: String,
    val location: String,
    val movement: String,
    val palmOrientation: String,
    val facialExpression: String,
    val difficulty: String,
    val explanation: String,
    val explanationHindi: String,
    val hints: List<String>,
    val sourceAttribution: String,
    val verificationStatus: VerificationStatus,
    val twoHanded: Boolean,
    val compareKey: String,
    val regionalVariation: String = "",
    val expertReviewed: Boolean = false,
    val referenceVideoUrl: String? = null,
    val motionSteps: List<String> = emptyList()
)

data class LessonModule(
    val id: String,
    val language: SignLanguage,
    val category: LessonCategory,
    val order: Int,
    val descriptionEn: String,
    val descriptionHi: String,
    val signIds: List<String>,
    val unlockedByDefault: Boolean = true
)

data class LearnGuideSection(
    val sectionIndex: Int,
    val titleEn: String,
    val titleHi: String,
    val summary: String,
    val keyPoints: List<String>,
    val languageDifferenceNote: String,
    val matchingCategory: LessonCategory,
    val sourceCredit: String
)

data class SignEvaluationIssue(
    val category: String,
    val description: String,
    val suggestion: String
)

enum class FramesPurgeStatus(val label: String) {
    IDLE("No camera frames captured yet."),
    IN_RAM("Frames held in RAM only (never written to storage)."),
    PURGED_ON_SUCCESS("RAM frame buffers zeroed & purged after evaluation."),
    PURGED_ON_ERROR("RAM frame buffers zeroed & purged after error/timeout."),
    PURGED_ON_INTERRUPTION("Partial capture aborted & RAM buffers purged."),
    PURGED_ON_EXIT("RAM frame buffers zeroed & purged on screen exit.")
}

data class SignEvaluationResult(
    val status: String,
    val correct: Boolean,
    val score: Int,
    val confidence: Double,
    val issues: List<SignEvaluationIssue>,
    val whatWasRight: List<String>,
    val tip: String,
    val needsRetry: Boolean,
    val isLowConfidence: Boolean,
    val isSampleDemo: Boolean,
    val noticeBanner: String? = null,
    val evaluatedLanguageCode: String = "",
    val prototypeAccuracyNote: String = "",
    val observedSignals: List<String> = emptyList(),
    val unreliableOrUnknown: List<String> = emptyList()
)

data class SentenceBuildResult(
    val inputSigns: List<String>,
    val englishSentence: String,
    val hindiSentence: String,
    val confidenceNote: String,
    val isSampleDemo: Boolean,
    val noticeBanner: String? = null
)

data class TutorReply(
    val answer: String,
    val relatedSignWord: String? = null,
    val isSampleDemo: Boolean,
    val wasBlockedByGuard: Boolean = false,
    val noticeBanner: String? = null
)

data class PersonalizedPlanResult(
    val focusHeadline: String,
    val recommendedSignIds: List<String>,
    val rationale: String,
    val isSampleDemo: Boolean,
    val noticeBanner: String? = null
)

data class EmergencyPhrase(
    val id: String,
    val group: String,
    val phraseEn: String,
    val phraseHi: String,
    val signId: String,
    val quickCue: String
)

data class BadgeItem(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

data class ScenarioStep(
    val id: String,
    val speaker: String,
    val promptEn: String,
    val promptHi: String,
    val targetSignWord: String,
    val targetCompareKey: String
)

data class RealLifeScenario(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val setting: String,
    val steps: List<ScenarioStep>
)

data class FeatureFlagsState(
    val aiSignCheckEnabled: Boolean = true,
    val sentenceBuilderEnabled: Boolean = true,
    val aiTutorEnabled: Boolean = true,
    val compareModeEnabled: Boolean = true,
    val scenariosEnabled: Boolean = true,
    val familyTeacherEnabled: Boolean = true
)
