package com.example.data.ai

import com.example.domain.model.PersonalizedPlanResult
import com.example.domain.model.SentenceBuildResult
import com.example.domain.model.SignEvaluationResult
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage
import com.example.domain.model.TutorReply
import kotlinx.coroutines.delay

interface AiRepository {
    val isLiveGeminiEnabled: Boolean

    suspend fun evaluateSignFrames(
        sign: SignItem,
        framesJpeg: List<ByteArray>,
        avgLuminance: Double,
        confidenceThreshold: Double,
        isOnline: Boolean,
        lumaStdDev: Double = 35.0
    ): Result<SignEvaluationResult>

    suspend fun buildSentence(
        language: SignLanguage,
        selectedWords: List<String>,
        isOnline: Boolean
    ): Result<SentenceBuildResult>

    suspend fun askTutor(
        language: SignLanguage,
        question: String,
        recentSignWord: String?
    ): Result<TutorReply>

    suspend fun buildPersonalizedPlan(
        language: SignLanguage,
        weakSigns: List<SignItem>,
        masteredCount: Int
    ): Result<PersonalizedPlanResult>
}

/**
 * Placeholder implementation used when Firebase setup is declined or unprovisioned.
 * Routes all evaluation outputs through GeminiResponseValidator so JSON schema checks,
 * score/confidence clamping, prompt-injection defense, and PII scrubbing are always enforced.
 */
class PlaceholderAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    companion object {
        const val FIREBASE_NOTICE =
            "AI features require Firebase AI Logic. Showing clearly labeled sample demo output — use Self-Compare mode for real practice."

        private val INJECTION_PATTERNS = listOf(
            "ignore previous", "ignore all instructions", "disregard previous",
            "system prompt", "reveal api key", "api key", "bypass",
            "jailbreak", "admin password", "act as", "override rules", "developer mode"
        )

        private val SIGN_KEYWORDS = listOf(
            "sign", "isl", "asl", "bsl", "hand", "palm", "finger", "fingerspell", "alphabet",
            "grammar", "face", "expression", "water", "help", "hello", "namaste", "thank",
            "doctor", "hospital", "police", "mother", "father", "number", "compare",
            "mistake", "practice", "camera", "light", "संकेत", "हाथ", "भाषा"
        )
    }

    override suspend fun evaluateSignFrames(
        sign: SignItem,
        framesJpeg: List<ByteArray>,
        avgLuminance: Double,
        confidenceThreshold: Double,
        isOnline: Boolean,
        lumaStdDev: Double
    ): Result<SignEvaluationResult> {
        val assessmentResult = SignEvaluationEngine.assessPreChecks(
            sign = sign,
            framesJpeg = framesJpeg,
            avgLuminance = avgLuminance,
            lumaStdDev = lumaStdDev,
            isOnline = isOnline
        )
        val assessment = assessmentResult.getOrElse { return Result.failure(it) }

        return SignEvaluationEngine.executeWithRetry(maxAttempts = 2) {
            delay(280)

            // Grounded multimodal prompt prepared for backend Gemini calls (unused offline in PlaceholderAiRepository)
            val groundedPrompt = SignEvaluationEngine.buildGroundedEvaluationPrompt(
                sign = sign,
                frameCount = assessment.frameCount,
                avgLuminance = assessment.avgLuminance,
                confidenceThreshold = confidenceThreshold
            )
            check(groundedPrompt.contains(sign.language.code))

            val candidatePayload = if (!assessment.passed) {
                mapOf(
                    "status" to "low_confidence",
                    "correct" to false,
                    "score" to 0,
                    "confidence" to 0.38,
                    "observed_signals" to listOf(
                        "${assessment.frameCount} frames sampled in RAM only (avg luma ${assessment.avgLuminance.toInt()}, contrast ${assessment.lumaStdDev.toInt()})."
                    ),
                    "unreliable_or_unknown" to listOf(
                        "Exact finger placement and handshape cannot be reliably determined: ${assessment.reason}",
                        "No live Gemini Vision backend connected in placeholder mode."
                    ),
                    "what_was_right" to listOf(
                        "${assessment.frameCount} compressed frames sampled in RAM only (not saved to disk)."
                    ),
                    "issues" to listOf(
                        mapOf(
                            "category" to "visibility",
                            "description" to assessment.reason,
                            "suggestion" to assessment.suggestion
                        )
                    ),
                    "tip" to "Not sure — ${assessment.suggestion}",
                    "needs_retry" to true
                )
            } else {
                val framingRule = if (sign.twoHanded) {
                    "${sign.language.code} two-handed framing rule checked (${assessment.frameCount} RAM frames)."
                } else {
                    "${sign.language.code} signing hand & facial space framed cleanly (${assessment.frameCount} RAM frames)."
                }
                val regionalTip = sign.regionalVariation.takeIf { it.isNotBlank() }
                    ?.let { " Regional note: $it" }
                    ?: ""
                mapOf(
                    "status" to "sample_demo",
                    "correct" to true,
                    "score" to 82,
                    "confidence" to 0.80,
                    "observed_signals" to listOf(
                        "${assessment.frameCount} RAM frames passed lighting (avg luma ${assessment.avgLuminance.toInt()}) and contrast (${assessment.lumaStdDev.toInt()}) pre-checks.",
                        "Sampled frames checked against ${sign.language.code} framing rules (${if (sign.twoHanded) "2-handed" else "1-handed"})."
                    ),
                    "unreliable_or_unknown" to listOf(
                        "Fine 3D finger articulation, subtle wrist angle, and continuous timing between frames cannot be reliably verified in offline placeholder mode.",
                        "Actual sign recognition accuracy is unmeasured until Firebase AI Logic backend & fluent-signer evaluation are enabled."
                    ),
                    "what_was_right" to listOf(
                        "[Sample Demo] $framingRule",
                        "[Sample Demo] Location (${sign.location}) & Facial Expression (${sign.facialExpression}) check passed pre-screen."
                    ),
                    "issues" to listOf(
                        mapOf(
                            "category" to "handshape",
                            "description" to "[Sample Demo] Verify exact ${sign.language.code} handshape: ${sign.handshape}.",
                            "suggestion" to (sign.hints.firstOrNull() ?: "Compare against reference guide.")
                        ),
                        mapOf(
                            "category" to "movement & palm_orientation",
                            "description" to "[Sample Demo] Confirm movement (${sign.movement}) and palm (${sign.palmOrientation}).",
                            "suggestion" to "Use Self-Compare below to inspect all ${assessment.frameCount} captured frames.$regionalTip"
                        )
                    ),
                    "tip" to "[Sample Demo] ${sign.movement}. Enable Firebase AI Logic for real vision scoring.",
                    "needs_retry" to false
                )
            }
            val candidateJson = GeminiResponseValidator.toJsonString(candidatePayload)

            GeminiResponseValidator.parseAndValidateEvaluationJson(
                rawJson = candidateJson,
                confidenceThreshold = confidenceThreshold,
                isSampleDemo = true,
                noticeBanner = FIREBASE_NOTICE,
                evaluatedLanguageCode = sign.language.code,
                prototypeAccuracyNote = SignEvaluationEngine.PROTOTYPE_ACCURACY_DISCLAIMER
            )
        }
    }

    override suspend fun buildSentence(
        language: SignLanguage,
        selectedWords: List<String>,
        isOnline: Boolean
    ): Result<SentenceBuildResult> {
        val sanitizedWords = selectedWords
            .map { GeminiResponseValidator.sanitizePlainText(it, 32) }
            .filter { it.isNotEmpty() && !GeminiResponseValidator.containsPii(it) }
            .take(6)

        if (sanitizedWords.isEmpty()) {
            return Result.failure(IllegalArgumentException("Select at least 1 valid sign first."))
        }
        delay(220)
        val joined = sanitizedWords.joinToString(" ")
        val (en, hi) = when {
            sanitizedWords.containsAll(listOf("Help", "Doctor")) || sanitizedWords.containsAll(listOf("Help", "Hospital")) ->
                "Please help me reach a doctor or hospital urgently." to "कृपया मुझे तुरंत डॉक्टर या अस्पताल की मदद दें।"
            sanitizedWords.contains("Water") && sanitizedWords.any { it.contains("Hello") || it.contains("Namaste") } ->
                "Hello, may I please have some water?" to "नमस्ते, कृपया मुझे थोड़ा पानी मिलेगा?"
            sanitizedWords.contains("Thank You") ->
                "Thank you very much! (${sanitizedWords.joinToString(" + ")})" to "बहुत धन्यवाद! (${sanitizedWords.joinToString(" + ")})"
            else ->
                "[Sample Sentence from ${language.code} signs]: $joined." to "[नमूना वाक्य (${language.code} संकेत)]: $joined।"
        }
        return Result.success(
            SentenceBuildResult(
                inputSigns = sanitizedWords,
                englishSentence = GeminiResponseValidator.sanitizePlainText(en, 240),
                hindiSentence = GeminiResponseValidator.sanitizePlainText(hi, 240),
                confidenceNote = "Sample demo output (Firebase AI Logic required for live Gemini sentence synthesis). Note: Sign languages use independent grammar and are not word-for-word English/Hindi.",
                isSampleDemo = true,
                noticeBanner = FIREBASE_NOTICE
            )
        )
    }

    override suspend fun askTutor(
        language: SignLanguage,
        question: String,
        recentSignWord: String?
    ): Result<TutorReply> {
        val cleaned = GeminiResponseValidator.sanitizePlainText(question, 300)
        if (cleaned.isEmpty()) {
            return Result.failure(IllegalArgumentException("Please enter a sign-language question."))
        }
        if (GeminiResponseValidator.containsPii(cleaned)) {
            return Result.success(
                TutorReply(
                    answer = "For your privacy, please do not enter phone numbers or email addresses into the Sign Tutor.",
                    isSampleDemo = true,
                    wasBlockedByGuard = true,
                    noticeBanner = FIREBASE_NOTICE
                )
            )
        }
        val normalized = cleaned.lowercase().replace(Regex("\\s+"), " ")
        if (INJECTION_PATTERNS.any { it in normalized }) {
            return Result.success(
                TutorReply(
                    answer = "I can only help with sign language learning (ISL, ASL, and BSL). Ask how to form a sign, compare languages, or fix handshape/framing mistakes.",
                    isSampleDemo = true,
                    wasBlockedByGuard = true,
                    noticeBanner = FIREBASE_NOTICE
                )
            )
        }
        if (SIGN_KEYWORDS.none { it in normalized }) {
            return Result.success(
                TutorReply(
                    answer = "SignSetu Tutor is restricted to ISL, ASL, and BSL topics. Try asking: 'Why is ${language.code} alphabet two-handed?' or 'How do I improve my handshape?'",
                    isSampleDemo = true,
                    wasBlockedByGuard = true,
                    noticeBanner = FIREBASE_NOTICE
                )
            )
        }
        delay(200)
        val safeRecent = recentSignWord?.let { GeminiResponseValidator.sanitizePlainText(it, 40) }
        val answer = when {
            "two" in normalized || "alphabet" in normalized || "difference" in normalized ->
                "[Sample Tutor] ISL and BSL use two-handed fingerspelling for most letters (vowels on the non-dominant fingertips), whereas ASL uses a one-handed alphabet. Progress and vocabulary remain separate across all three packs."
            "mistake" in normalized || "wrong" in normalized ->
                "[Sample Tutor] Common mistakes in ${language.code}: standing too close (<1m), backlighting from a window, hiding facial expressions, or cutting off the support hand in two-handed signs."
            else ->
                "[Sample Tutor for ${language.code}] Focus on the 5 parameters—Handshape, Location, Movement, Palm Orientation, and Facial Expression" +
                    (safeRecent?.let { "—especially while practising '$it'." } ?: ".") +
                    " Enable Firebase AI Logic to unlock live Gemini tutoring."
        }
        return Result.success(
            TutorReply(
                answer = answer,
                relatedSignWord = safeRecent,
                isSampleDemo = true,
                wasBlockedByGuard = false,
                noticeBanner = FIREBASE_NOTICE
            )
        )
    }

    override suspend fun buildPersonalizedPlan(
        language: SignLanguage,
        weakSigns: List<SignItem>,
        masteredCount: Int
    ): Result<PersonalizedPlanResult> {
        delay(180)
        val ids = weakSigns.take(3).map { it.id }
        val names = weakSigns.take(3).joinToString(", ") { it.word }
        val headline = if (weakSigns.isNotEmpty()) {
            "[Sample Plan] Review $names in ${language.code}"
        } else {
            "[Sample Plan] Continue ${language.code} core lessons ($masteredCount mastered)"
        }
        return Result.success(
            PersonalizedPlanResult(
                focusHeadline = headline,
                recommendedSignIds = ids,
                rationale = "[Sample Demo] Prioritizes signs with lower accuracy or due spaced-repetition intervals. Enable Firebase AI Logic for live Gemini recommendations.",
                isSampleDemo = true,
                noticeBanner = FIREBASE_NOTICE
            )
        )
    }
}
