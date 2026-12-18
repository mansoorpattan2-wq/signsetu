package com.example.data.ai

import com.example.domain.model.SignEvaluationIssue
import com.example.domain.model.SignEvaluationResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

/**
 * Validates and sanitizes structured JSON output from Gemini / AI providers.
 * Uses Moshi (pure JVM + Android compatible) and treats all model output as untrusted:
 * - Enforces schema fields and types
 * - Clamps numeric score (0..100) and confidence (0.0..1.0)
 * - Enforces low-confidence honesty rule ("Not sure, try again")
 * - Strips markup/control characters and bounds list lengths
 */
object GeminiResponseValidator {

    private val HTML_TAG_REGEX = Regex("<[^>]*>")
    private val CONTROL_CHAR_REGEX = Regex("[\\p{Cntrl}&&[^\n\t]]")
    private val PII_PHONE_REGEX = Regex("(\\+?\\d[\\d\\s-]{7,}\\d)")
    private val PII_EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

    private val moshi: Moshi = Moshi.Builder().build()
    private val mapType = Types.newParameterizedType(
        Map::class.java,
        String::class.java,
        Any::class.java
    )
    private val mapAdapter = moshi.adapter<Map<String, Any?>>(mapType)

    fun toJsonString(payload: Map<String, Any?>): String {
        return mapAdapter.toJson(payload)
    }

    fun sanitizePlainText(raw: String, maxLen: Int = 240): String {
        return raw
            .replace(HTML_TAG_REGEX, "")
            .replace(CONTROL_CHAR_REGEX, "")
            .trim()
            .take(maxLen)
    }

    fun containsPii(raw: String): Boolean {
        return PII_PHONE_REGEX.containsMatchIn(raw) || PII_EMAIL_REGEX.containsMatchIn(raw)
    }

    fun redactPii(raw: String): String {
        return raw
            .replace(PII_PHONE_REGEX, "[REDACTED_PHONE]")
            .replace(PII_EMAIL_REGEX, "[REDACTED_EMAIL]")
    }

    fun parseAndValidateEvaluationJson(
        rawJson: String,
        confidenceThreshold: Double,
        isSampleDemo: Boolean,
        noticeBanner: String?,
        evaluatedLanguageCode: String = "",
        prototypeAccuracyNote: String = ""
    ): Result<SignEvaluationResult> {
        return runCatching {
            val root = mapAdapter.fromJson(rawJson)
                ?: throw IllegalArgumentException("AI response JSON was empty or malformed.")

            val rawScore = (root["score"] as? Number)?.toDouble()
                ?: throw IllegalArgumentException("AI JSON missing numeric 'score'.")
            val rawConf = (root["confidence"] as? Number)?.toDouble()
                ?: throw IllegalArgumentException("AI JSON missing numeric 'confidence'.")
            val rawCorrect = (root["correct"] as? Boolean)
                ?: throw IllegalArgumentException("AI JSON missing boolean 'correct'.")

            if (rawScore.isNaN() || rawConf.isNaN() || rawScore.isInfinite() || rawConf.isInfinite()) {
                throw IllegalArgumentException("Invalid numeric values in AI response.")
            }

            val clampedConf = rawConf.coerceIn(0.0, 1.0)
            val isLowConf = clampedConf < confidenceThreshold
            val clampedScore = if (isLowConf) 0 else rawScore.toInt().coerceIn(0, 100)
            val correctFlag = !isLowConf && rawCorrect

            val status = if (isLowConf) {
                "low_confidence"
            } else {
                sanitizePlainText((root["status"] as? String) ?: if (isSampleDemo) "sample_demo" else "evaluated", 32)
            }

            val issuesRaw = (root["issues"] as? List<*>) ?: emptyList<Any?>()
            val issues = buildList {
                issuesRaw.take(5).forEach { entry ->
                    val obj = entry as? Map<*, *> ?: return@forEach
                    add(
                        SignEvaluationIssue(
                            category = sanitizePlainText((obj["category"] as? String) ?: "technique", 40),
                            description = sanitizePlainText((obj["description"] as? String) ?: "", 180),
                            suggestion = sanitizePlainText((obj["suggestion"] as? String) ?: "", 180)
                        )
                    )
                }
            }

            val rightRaw = (root["what_was_right"] as? List<*>) ?: emptyList<Any?>()
            val whatWasRight = buildList {
                rightRaw.take(5).forEach { entry ->
                    val text = sanitizePlainText((entry as? String) ?: "", 140)
                    if (text.isNotEmpty()) add(text)
                }
            }

            val observedRaw = (root["observed_signals"] as? List<*>) ?: emptyList<Any?>()
            val observedSignals = buildList {
                observedRaw.take(5).forEach { entry ->
                    val text = sanitizePlainText((entry as? String) ?: "", 160)
                    if (text.isNotEmpty()) add(text)
                }
            }.ifEmpty { whatWasRight }

            val unreliableRaw = (root["unreliable_or_unknown"] as? List<*>) ?: emptyList<Any?>()
            val unreliableOrUnknown = buildList {
                unreliableRaw.take(5).forEach { entry ->
                    val text = sanitizePlainText((entry as? String) ?: "", 160)
                    if (text.isNotEmpty()) add(text)
                }
            }.let { list ->
                if (list.isNotEmpty()) list
                else if (isLowConf) listOf("Handshape/pose clarity below confidence threshold; cannot reliably score sign accuracy.")
                else emptyList()
            }

            val tip = if (isLowConf) {
                "Not sure, try again in clearer lighting or compare your frames manually."
            } else {
                sanitizePlainText((root["tip"] as? String) ?: "Compare with the 5-part reference.", 200)
            }

            val needsRetry = isLowConf || ((root["needs_retry"] as? Boolean) ?: false)

            SignEvaluationResult(
                status = status,
                correct = correctFlag,
                score = clampedScore,
                confidence = clampedConf,
                issues = issues,
                whatWasRight = whatWasRight,
                tip = tip,
                needsRetry = needsRetry,
                isLowConfidence = isLowConf,
                isSampleDemo = isSampleDemo,
                noticeBanner = noticeBanner,
                evaluatedLanguageCode = sanitizePlainText(evaluatedLanguageCode, 16),
                prototypeAccuracyNote = sanitizePlainText(prototypeAccuracyNote, 260),
                observedSignals = observedSignals,
                unreliableOrUnknown = unreliableOrUnknown
            )
        }
    }
}
