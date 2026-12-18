package com.example.data.ai

import com.example.data.content.LanguagePacksRepository
import com.example.domain.model.SignItem
import com.example.domain.model.SignLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

enum class CameraPreCheckIssueType {
    NONE,
    LOW_LIGHT,
    OVEREXPOSED_GLARE,
    OCCLUDED_OR_BLANK
}

data class CameraQualityAssessment(
    val passed: Boolean,
    val issueType: CameraPreCheckIssueType = CameraPreCheckIssueType.NONE,
    val reason: String = "",
    val suggestion: String = "",
    val frameCount: Int = 0,
    val avgLuminance: Double = 0.0,
    val lumaStdDev: Double = 0.0
)

/**
 * Pure Kotlin evaluation engine containing:
 * 1. Language-specific Gemini instruction builder (ISL vs ASL vs BSL)
 * 2. Camera quality & hand-visibility pre-checks (6-8 frames, dark/glare/occluded lens)
 * 3. Unsupported recognition protection & honest prototype accuracy notices
 * 4. Transient retry with exponential backoff
 */
object SignEvaluationEngine {
    const val MIN_FRAME_COUNT = 6
    const val MAX_FRAME_COUNT = 8
    const val MIN_LUMA = 45.0
    const val MAX_LUMA = 235.0
    const val MIN_LUMA_STD_DEV = 8.0
    const val MIN_FRAME_BYTES = 1200
    const val MAX_FRAME_BYTES = 512 * 1024

    const val PROTOTYPE_ACCURACY_DISCLAIMER =
        "Learning aid prototype only (not a certified interpreter or validated open-vocabulary recognizer). " +
            "Results check target sign framing only; live Gemini vision requires backend provisioning and fluent-signer benchmarking."

    private val verifiedPackRepo = LanguagePacksRepository()

    fun isValidJpegHeader(bytes: ByteArray): Boolean {
        return bytes.size >= 4 &&
            bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte()
    }

    fun stripPiiForAiPrompt(raw: String, maxLen: Int = 240): String {
        return GeminiResponseValidator.redactPii(
            GeminiResponseValidator.sanitizePlainText(raw, maxLen)
        )
    }

    fun languageEvaluationInstructions(language: SignLanguage, twoHanded: Boolean): String {
        val baseRule = when (language) {
            SignLanguage.ISL ->
                "ISL Rules (ISLRTC): Evaluate Indian Sign Language exclusively. " +
                    (if (twoHanded) "Both hands MUST be visible inside the frame for two-handed ISL signs/vowels. "
                    else "Keep the dominant signing hand and face unobstructed. ") +
                    "Check traditional gender markers when applicable (nose-side female marker vs upper-lip masculine marker). " +
                    "Do NOT treat one-handed ASL fingerspelling as valid ISL."
            SignLanguage.ASL ->
                "ASL Rules: Evaluate American Sign Language exclusively. " +
                    (if (twoHanded) "Ensure both support palm and dominant hand stay visible. "
                    else "Check one-handed clarity at shoulder height without fingerspelling bounce. ") +
                    "Verify upper-face (forehead = male) vs lower-face (chin = female) placement and palm-inward convention for numbers 1–5."
            SignLanguage.BSL ->
                "BSL Rules: Evaluate British Sign Language exclusively. " +
                    (if (twoHanded) "Both hands MUST remain centered for UK two-handed alphabet vowels and M-M/F-F family taps. "
                    else "Keep signing hand and lip/brow non-manual features clear. ") +
                    "Allow documented UK regional dialect variations where noted."
        }
        return "$baseRule Evaluate all 5 parameters: Handshape, Location, Movement, Palm Orientation, and Facial Expression."
    }

    /**
     * Builds the grounded prompt intended for backend Firebase AI Logic / Gemini multimodal calls.
     * Enforces language rules, 5-part rubric, strict JSON schema, and anti-hallucination constraints.
     */
    fun buildGroundedEvaluationPrompt(
        sign: SignItem,
        frameCount: Int,
        avgLuminance: Double,
        confidenceThreshold: Double
    ): String {
        val langRules = languageEvaluationInstructions(sign.language, sign.twoHanded)
        val regionalNote = stripPiiForAiPrompt(
            sign.regionalVariation.ifBlank { "No major regional variant documented." },
            180
        )
        return """
            |SYSTEM ROLE: SignSetu Sign-Practice Coach (${sign.language.code} - ${sign.language.fullName}).
            |SCOPE & SAFETY GUARD (UNSUPPORTED RECOGNITION PROTECTION):
            |- You are an educational practice aid, NOT a certified interpreter or open-vocabulary recognizer.
            |- Evaluate ONLY whether the $frameCount sampled key frames demonstrate the target sign "${stripPiiForAiPrompt(sign.word, 48)}" (${sign.language.code}).
            |- NEVER invent recognition or assign a passing score if hands are missing, blurry, heavily backlit (avgLuma=${avgLuminance.toInt()}), occluded, or if you are unsure.
            |- Explicitly separate what was directly observed ("observed_signals") from what cannot be reliably determined ("unreliable_or_unknown").
            |- If uncertain, set "status":"low_confidence", "correct":false, "score":0, "confidence" < $confidenceThreshold, and "needs_retry":true.
            |
            |LANGUAGE RULES:
            |$langRules
            |
            |TARGET SIGN REFERENCE (${sign.id}):
            |- Word: ${stripPiiForAiPrompt(sign.word, 48)} (${stripPiiForAiPrompt(sign.wordHindi, 48)})
            |- Two-handed required: ${sign.twoHanded}
            |- 1. Handshape: ${stripPiiForAiPrompt(sign.handshape, 140)}
            |- 2. Location: ${stripPiiForAiPrompt(sign.location, 140)}
            |- 3. Movement: ${stripPiiForAiPrompt(sign.movement, 140)}
            |- 4. Palm Orientation: ${stripPiiForAiPrompt(sign.palmOrientation, 140)}
            |- 5. Facial Expression: ${stripPiiForAiPrompt(sign.facialExpression, 140)}
            |- Regional Variations to tolerate: $regionalNote
            |
            |OUTPUT FORMAT (STRICT JSON ONLY, NO MARKDOWN):
            |{
            |  "status": "evaluated" | "low_confidence",
            |  "correct": boolean,
            |  "score": integer (0..100),
            |  "confidence": number (0.0..1.0),
            |  "observed_signals": [string],
            |  "unreliable_or_unknown": [string],
            |  "what_was_right": [string],
            |  "issues": [{"category": "handshape|location|movement|palm_orientation|facial_expression|visibility", "description": string, "suggestion": string}],
            |  "tip": string,
            |  "needs_retry": boolean
            |}
        """.trimMargin()
    }

    /**
     * Validates that the sign belongs to SignSetu's verified reference packs (blocks unsupported claims),
     * checks frame count (6..8), frame byte bounds, optional JPEG header, connectivity, lighting, and contrast.
     */
    fun assessPreChecks(
        sign: SignItem,
        framesJpeg: List<ByteArray>,
        avgLuminance: Double,
        lumaStdDev: Double,
        isOnline: Boolean,
        requireJpegHeader: Boolean = false
    ): Result<CameraQualityAssessment> {
        val registered = verifiedPackRepo.getSignById(sign.id)
        if (registered == null || registered.language != sign.language) {
            return Result.failure(
                IllegalArgumentException(
                    "Unsupported sign target (${sign.language.code}:${sign.id}). SignSetu only evaluates signs defined in its language packs."
                )
            )
        }
        if (!isOnline) {
            return Result.failure(
                IllegalStateException("Device is offline. Use Self-Compare mode below.")
            )
        }
        if (framesJpeg.size < MIN_FRAME_COUNT) {
            return Result.failure(
                IllegalStateException(
                    "Incomplete capture (${framesJpeg.size}/$MIN_FRAME_COUNT min frames). Hold steady for 2.5s and try again."
                )
            )
        }
        val boundedFrames = framesJpeg.take(MAX_FRAME_COUNT)
        if (boundedFrames.any { it.size > MAX_FRAME_BYTES }) {
            return Result.failure(
                IllegalArgumentException(
                    "One or more frames exceed the 512 KB compressed upload limit."
                )
            )
        }
        if (requireJpegHeader && boundedFrames.any { !isValidJpegHeader(it) }) {
            return Result.failure(
                IllegalArgumentException(
                    "Invalid or corrupted JPEG frame header detected. Partial capture discarded."
                )
            )
        }
        val hasBlankOrCorruptFrame = boundedFrames.any { it.size < MIN_FRAME_BYTES }
        if (hasBlankOrCorruptFrame || lumaStdDev < MIN_LUMA_STD_DEV) {
            return Result.success(
                CameraQualityAssessment(
                    passed = false,
                    issueType = CameraPreCheckIssueType.OCCLUDED_OR_BLANK,
                    reason = "Camera view looks blocked, blank, or lacking hand/face contrast.",
                    suggestion = "Uncover the camera lens, stand 1–2m back in front of a calm wall, and keep head & hands clearly visible.",
                    frameCount = boundedFrames.size,
                    avgLuminance = avgLuminance,
                    lumaStdDev = lumaStdDev
                )
            )
        }
        if (avgLuminance < MIN_LUMA) {
            return Result.success(
                CameraQualityAssessment(
                    passed = false,
                    issueType = CameraPreCheckIssueType.LOW_LIGHT,
                    reason = "Lighting is too dim (${avgLuminance.toInt()} luma; minimum ${MIN_LUMA.toInt()}).",
                    suggestion = "Move to a brighter spot facing a lamp or window and try again.",
                    frameCount = boundedFrames.size,
                    avgLuminance = avgLuminance,
                    lumaStdDev = lumaStdDev
                )
            )
        }
        if (avgLuminance > MAX_LUMA) {
            return Result.success(
                CameraQualityAssessment(
                    passed = false,
                    issueType = CameraPreCheckIssueType.OVEREXPOSED_GLARE,
                    reason = "Scene is washed out by bright glare (${avgLuminance.toInt()} luma).",
                    suggestion = "Avoid standing in front of a bright window; face soft indirect light.",
                    frameCount = boundedFrames.size,
                    avgLuminance = avgLuminance,
                    lumaStdDev = lumaStdDev
                )
            )
        }
        return Result.success(
            CameraQualityAssessment(
                passed = true,
                issueType = CameraPreCheckIssueType.NONE,
                frameCount = boundedFrames.size,
                avgLuminance = avgLuminance,
                lumaStdDev = lumaStdDev
            )
        )
    }

    /**
     * Exponential backoff retry helper for transient evaluation failures (timeouts / temporary network blips).
     * Never retries non-transient validation or offline errors.
     */
    suspend fun <T> executeWithRetry(
        maxAttempts: Int = 3,
        initialDelayMs: Long = 250L,
        block: suspend (attempt: Int) -> Result<T>
    ): Result<T> {
        var currentDelay = initialDelayMs
        var lastResult: Result<T>? = null
        for (attempt in 1..maxAttempts.coerceAtLeast(1)) {
            try {
                val res = block(attempt)
                if (res.isSuccess) return res
                lastResult = res
                val err = res.exceptionOrNull()
                if (err is IllegalArgumentException || err is IllegalStateException) {
                    return res // Non-transient validation or offline state
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                lastResult = Result.failure(e)
            }
            if (attempt < maxAttempts) {
                delay(currentDelay)
                currentDelay *= 2
            }
        }
        return lastResult ?: Result.failure(IllegalStateException("Evaluation failed after $maxAttempts attempts."))
    }
}
