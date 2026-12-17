package com.example.data.ai

import android.util.Log
import com.example.data.model.ContentPillar
import com.example.data.model.PlatformCategory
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

private const val TAG = "ViralIdeaAiService"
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
    "deadline exceeded"
)

data class GeneratedViralIdea(
    val id: String,
    val title: String,
    val platform: PlatformCategory,
    val format: String,
    val pillar: ContentPillar,
    val viralAngle: String,
    val hook: String,
    val body: String,
    val cta: String,
    val hashtags: String,
    val visualNotes: String
)

data class ViralIdeaPack(
    val trendSummary: String,
    val ideas: List<GeneratedViralIdea>
)

class ViralIdeaAiService {

    private val viralPackSchema = Schema.obj(
        properties = mapOf(
            "trendSummary" to Schema.string(
                description = "Ringkasan singkat kenapa sudut pandang dan format ini sedang ramai diminati audiens Indonesia saat ini."
            ),
            "ideas" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string(description = "Judul ide konten yang singkat, jelas, dan memancing klik."),
                        "platform" to Schema.enumeration(
                            values = listOf("INSTAGRAM", "WHATSAPP", "THREADS"),
                            description = "Platform target konten."
                        ),
                        "format" to Schema.string(
                            description = "Format konten seperti Reels, Carousel, Story, Status WA, Saluran (Channel), Broadcast / Chat, Utas Tunggal, Utas Bersambung, atau Tanya Jawab."
                        ),
                        "pillar" to Schema.enumeration(
                            values = listOf("EDUKASI", "CERITA", "HIBURAN", "DISKUSI", "PROMOSI"),
                            description = "Pilar utama konten."
                        ),
                        "viralAngle" to Schema.string(
                            description = "Alasan singkat kenapa ide ini berpotensi tinggi disimpan, dibagikan, atau dibalas."
                        ),
                        "hook" to Schema.string(
                            description = "Kalimat pembuka 3 detik pertama dalam bahasa manusia yang alami."
                        ),
                        "body" to Schema.string(
                            description = "Draf isi naskah, poin slide carousel, atau rangkaian utas yang siap pakai."
                        ),
                        "cta" to Schema.string(
                            description = "Kalimat ajakan bertindak yang halus dan sesuai platform."
                        ),
                        "hashtags" to Schema.string(
                            description = "Tagar relevan untuk Instagram/Threads, atau string kosong untuk WhatsApp."
                        ),
                        "visualNotes" to Schema.string(
                            description = "Saran singkat pengambilan gambar, desain slide, atau audio."
                        )
                    )
                ),
                description = "Daftar 3 rekomendasi ide konten."
            )
        )
    )

    private val systemPrompt = content {
        text(
            "Kamu adalah ahli strategi konten media sosial Indonesia untuk kreator Instagram, WhatsApp, dan Threads. " +
                "Tugasmu merekomendasikan ide konten bergaya viral yang terasa manusiawi, hangat, segar, dan tidak kaku atau klise. " +
                "Sesuaikan format dengan karakter tiap platform: Instagram kuat di Reels cepat dan Carousel yang layak disimpan; " +
                "WhatsApp (Status WA, Saluran, Broadcast) kuat di cerita personal yang akrab dan promo tanpa memaksa; " +
                "Threads kuat di opini singkat, cerita jujur, dan pertanyaan pemancing diskusi di bawah 500 karakter per utas. " +
                "Selalu tulis seluruh output dalam Bahasa Indonesia yang natural."
        )
    }

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = viralPackSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = buildGenerationConfig(level),
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateViralIdeas(
        niche: String,
        targetPlatform: PlatformCategory?,
        viralStyle: String,
        onStreamChunkChars: (Int) -> Unit
    ): ViralIdeaPack {
        val platformDirective = if (targetPlatform == null) {
            "Buat tepat 3 ide konten: 1 untuk INSTAGRAM, 1 untuk WHATSAPP, dan 1 untuk THREADS."
        } else {
            "Buat tepat 3 ide konten yang semuanya khusus untuk platform ${targetPlatform.name} dengan variasi format yang berbeda."
        }

        val prompt = buildString {
            appendLine("Buatkan rekomendasi ide konten yang sedang relevan, menarik perhatian, dan berpotensi viral untuk kreator.")
            appendLine("Niche / Topik utama: ${niche.trim()}")
            appendLine("Gaya / Sudut pandang yang diinginkan: $viralStyle")
            appendLine(platformDirective)
            appendLine("Pastikan hook langsung menahan perhatian di 3 detik pertama, isi naskah konkret (bukan cuma teori), dan gunakan bahasa sehari-hari yang akrab.")
        }

        val jsonString = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamChunkChars(buffer.length)
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI tidak mengembalikan respons. Silakan coba lagi.")
        }

        return parseViralPackJson(jsonString)
    }

    internal fun parseViralPackJson(jsonString: String): ViralIdeaPack {
        val root = JSONObject(jsonString)
        val summary = root.optString("trendSummary", "").trim()
        val array = root.getJSONArray("ideas")
        val parsedIdeas = buildList {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val platform = runCatching {
                    PlatformCategory.valueOf(obj.optString("platform", "INSTAGRAM").uppercase())
                }.getOrDefault(PlatformCategory.INSTAGRAM)

                val rawFormat = obj.optString("format", "").trim()
                val format = rawFormat.ifBlank { platform.formats.first() }

                val pillar = runCatching {
                    ContentPillar.valueOf(obj.optString("pillar", "EDUKASI").uppercase())
                }.getOrDefault(ContentPillar.EDUKASI)

                add(
                    GeneratedViralIdea(
                        id = "ai_${System.currentTimeMillis()}_$i",
                        title = obj.optString("title", "Ide Konten ${platform.label}").trim(),
                        platform = platform,
                        format = format,
                        pillar = pillar,
                        viralAngle = obj.optString("viralAngle", "").trim(),
                        hook = obj.optString("hook", "").trim(),
                        body = obj.optString("body", "").trim(),
                        cta = obj.optString("cta", "").trim(),
                        hashtags = obj.optString("hashtags", "").trim(),
                        visualNotes = obj.optString("visualNotes", "").trim()
                    )
                )
            }
        }
        if (parsedIdeas.isEmpty()) {
            throw IllegalStateException("Belum ada ide yang berhasil dirangkai. Coba ubah topikmu.")
        }
        return ViralIdeaPack(trendSummary = summary, ideas = parsedIdeas)
    }
}
