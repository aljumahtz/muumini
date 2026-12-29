package com.example.ai

import android.util.Log
import com.example.data.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GreetingAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedGreetingResult(
    val title: String,
    val arabicPhrase: String,
    val message: String,
    val sourceNote: String
)

class GreetingAiService {
    private val greetingSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short warm greeting headline"),
            "arabicPhrase" to Schema.string(
                description = "A standard traditional Islamic greeting phrase in Arabic (e.g., عيد مبارك, جمعة مباركة, رمضان كريم, بارك الله فيكم). Never invent Quran verses or Hadith."
            ),
            "message" to Schema.string(
                description = "Heartfelt, respectful, culturally appropriate personalized greeting message in the requested language."
            ),
            "sourceNote" to Schema.string(
                description = "Brief note reminding the user this is an AI-crafted inspirational wish and not a Quranic verse or Hadith."
            )
        )
    )

    private val systemPrompt = content {
        text(
            "You are a respectful Islamic greeting writer for 'Muumini' serving Tanzanian and East African Muslim families. " +
                "STRICT RELIGIOUS ACCURACY RULES: " +
                "1. NEVER invent, paraphrase, or fabricate Quranic verses or Hadith. " +
                "2. NEVER add fake citations or scholarly rulings. " +
                "3. Use only universally known traditional greeting phrases in Arabic (like عيد مبارك، رمضان مبارك، جمعة مباركة، تقبل الله منا ومنكم، بارك الله فيكم، جزاكم الله خيرا). " +
                "4. When Kiswahili is requested, write natural, warm, respectful Tanzanian Kiswahili (e.g., idioms and respectful salutations fitting Dar es Salaam, Zanzibar, Arusha, and East African families)."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = greetingSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient failure; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateGreeting(
        occasion: String,
        recipient: String,
        recipientName: String,
        senderName: String,
        language: AppLanguage,
        tone: String,
        length: String,
        extraDetails: String
    ): GeneratedGreetingResult {
        val langLabel = when (language) {
            AppLanguage.ENGLISH -> "English"
            AppLanguage.KISWAHILI -> "Kiswahili fasaha cha Tanzania (natural respectful Tanzanian Swahili)"
            AppLanguage.ARABIC -> "Arabic (clear Modern Standard Arabic)"
        }
        val prompt = buildString {
            appendLine("Write a personalized Islamic greeting for a user in Tanzania.")
            appendLine("Occasion: $occasion")
            appendLine("Recipient relationship: $recipient")
            if (recipientName.isNotBlank()) appendLine("Recipient name: $recipientName")
            if (senderName.isNotBlank()) appendLine("Sender name: $senderName")
            appendLine("Language for title, message, and sourceNote: $langLabel")
            appendLine("Tone: $tone")
            appendLine("Length: $length")
            if (extraDetails.isNotBlank()) appendLine("Extra request: $extraDetails")
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI haikurudisha ujumbe. Tafadhali jaribu tena.")
        }

        val defaultNote = when (language) {
            AppLanguage.KISWAHILI -> "Ujumbe ulioundwa kwa msaada wa AI — si Aya ya Qur'ani wala Hadithi."
            AppLanguage.ARABIC -> "تهنئة مُصاغة بمساعدة الذكاء الاصطناعي — وليست آية قرآنية أو حديثاً."
            AppLanguage.ENGLISH -> "AI-assisted inspirational wish — not a Quranic verse or Hadith."
        }
        val obj = JSONObject(jsonText)
        return GeneratedGreetingResult(
            title = obj.optString("title", occasion),
            arabicPhrase = obj.optString("arabicPhrase", "بَارَكَ اللَّهُ فِيكُمْ"),
            message = obj.optString("message", "").trim(),
            sourceNote = obj.optString("sourceNote", defaultNote)
        )
    }
}
