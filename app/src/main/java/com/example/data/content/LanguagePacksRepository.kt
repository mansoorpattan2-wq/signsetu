package com.example.data.content

import com.example.domain.model.BadgeItem
import com.example.domain.model.EmergencyPhrase
import com.example.domain.model.LearnGuideSection
import com.example.domain.model.LessonCategory
import com.example.domain.model.LessonModule
import com.example.domain.model.RealLifeScenario
import com.example.domain.model.ScenarioStep
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage

data class CompareEntry(
    val compareKey: String,
    val titleEn: String,
    val titleHi: String,
    val islSign: SignItem?,
    val aslSign: SignItem?,
    val bslSign: SignItem?
)

class LanguagePacksRepository {
    val contentVersion = "1.0.0"

    private val cachedAllSigns: List<SignItem> by lazy {
        IslContentPack.signs + AslContentPack.signs + BslContentPack.signs
    }

    private val cachedSignsById: Map<String, SignItem> by lazy {
        cachedAllSigns.associateBy { it.id }
    }

    private val cachedCompareEntries: List<CompareEntry> by lazy {
        val islByCompareKey = IslContentPack.signs.associateBy { it.compareKey }
        val aslByCompareKey = AslContentPack.signs.associateBy { it.compareKey }
        val bslByCompareKey = BslContentPack.signs.associateBy { it.compareKey }
        val keys = listOf(
            "hello" to ("Hello / Namaste" to "नमस्ते / हेलो"),
            "thank_you" to ("Thank You" to "धन्यवाद"),
            "water" to ("Water" to "पानी"),
            "mother" to ("Mother" to "माँ"),
            "father" to ("Father" to "पिता"),
            "help" to ("Help" to "मदद"),
            "doctor" to ("Doctor" to "डॉक्टर"),
            "hospital" to ("Hospital" to "अस्पताल"),
            "police" to ("Police" to "पुलिस"),
            "letter_a" to ("Letter A" to "अक्षर A"),
            "letter_b" to ("Letter B" to "अक्षर B"),
            "letter_c" to ("Letter C" to "अक्षर C"),
            "number_1" to ("Number 1" to "संख्या 1")
        )
        keys.map { (key, titles) ->
            CompareEntry(
                compareKey = key,
                titleEn = titles.first,
                titleHi = titles.second,
                islSign = islByCompareKey[key],
                aslSign = aslByCompareKey[key],
                bslSign = bslByCompareKey[key]
            )
        }
    }

    fun getSigns(language: SignLanguage): List<SignItem> = when (language) {
        SignLanguage.ISL -> IslContentPack.signs
        SignLanguage.ASL -> AslContentPack.signs
        SignLanguage.BSL -> BslContentPack.signs
    }

    fun getAllSigns(): List<SignItem> = cachedAllSigns

    fun getSignById(signId: String): SignItem? = cachedSignsById[signId]

    fun getLessons(language: SignLanguage): List<LessonModule> = when (language) {
        SignLanguage.ISL -> IslContentPack.lessons
        SignLanguage.ASL -> AslContentPack.lessons
        SignLanguage.BSL -> BslContentPack.lessons
    }

    fun getOrderedLessons(language: SignLanguage, goal: String): List<LessonModule> {
        val base = getLessons(language)
        return when (goal.lowercase()) {
            "emergency" -> base.sortedBy { if (it.category == LessonCategory.EMERGENCY) 0 else it.order }
            "family" -> base.sortedBy { if (it.category == LessonCategory.FAMILY || it.category == LessonCategory.GREETINGS) 0 else it.order }
            "school", "work" -> base.sortedBy { if (it.category == LessonCategory.ALPHABET || it.category == LessonCategory.DAILY_LIFE) 0 else it.order }
            else -> base
        }
    }

    fun getLearnGuides(language: SignLanguage): List<LearnGuideSection> = when (language) {
        SignLanguage.ISL -> IslContentPack.learnGuideSections
        SignLanguage.ASL -> AslContentPack.learnGuideSections
        SignLanguage.BSL -> BslContentPack.learnGuideSections
    }

    fun getEmergencyPhrases(language: SignLanguage): List<EmergencyPhrase> = when (language) {
        SignLanguage.ISL -> IslContentPack.emergencyPhrases
        SignLanguage.ASL -> AslContentPack.emergencyPhrases
        SignLanguage.BSL -> BslContentPack.emergencyPhrases
    }

    fun getCompareEntries(): List<CompareEntry> = cachedCompareEntries

    fun getSignOfTheDay(language: SignLanguage, epochDay: Long): SignItem {
        val list = getSigns(language)
        val idx = ((epochDay % list.size) + list.size).toInt() % list.size
        return list[idx]
    }

    fun getRealLifeScenarios(): List<RealLifeScenario> = listOf(
        RealLifeScenario(
            id = "scenario_doctor",
            titleEn = "At the Doctor's Clinic",
            titleHi = "डॉक्टर के क्लिनिक में",
            setting = "Clinic Reception & Consultation",
            steps = listOf(
                ScenarioStep("s1", "Receptionist", "Greet the receptionist politely.", "रिसेप्शन पर विनम्र अभिवादन करें।", "Hello / Namaste", "hello"),
                ScenarioStep("s2", "You", "Ask to see the Doctor.", "डॉक्टर से मिलने का संकेत करें।", "Doctor", "doctor"),
                ScenarioStep("s3", "Doctor", "Express gratitude after the check-up.", "जाँच के बाद धन्यवाद कहें।", "Thank You", "thank_you")
            )
        ),
        RealLifeScenario(
            id = "scenario_shop",
            titleEn = "At the Neighbourhood Shop",
            titleHi = "दुकान पर खरीदारी",
            setting = "Local Grocery / Pharmacy",
            steps = listOf(
                ScenarioStep("sh1", "Shopkeeper", "Greet the shopkeeper.", "दुकानदार का अभिवादन करें।", "Hello / Namaste", "hello"),
                ScenarioStep("sh2", "You", "Ask for Water politely.", "विनम्रता से पानी माँगें।", "Water", "water"),
                ScenarioStep("sh3", "Shopkeeper", "Say Thank You before leaving.", "जाने से पहले धन्यवाद कहें।", "Thank You", "thank_you")
            )
        )
    )

    fun computeBadges(xp: Int, streakDays: Int, masteredCount: Int, emergencyPracticed: Boolean): List<BadgeItem> = listOf(
        BadgeItem("b_first_sign", "First Bridge", "Practised your first sign", xp >= 10),
        BadgeItem("b_streak_3", "Steady Hands", "Reached a 3-day streak", streakDays >= 3),
        BadgeItem("b_master_5", "Bridge Builder", "Mastered 5 signs", masteredCount >= 5),
        BadgeItem("b_emergency", "Ready to Help", "Practised an Emergency Pack sign", emergencyPracticed),
        BadgeItem("b_xp_250", "Sign Explorer", "Earned 250 XP", xp >= 250)
    )
}
