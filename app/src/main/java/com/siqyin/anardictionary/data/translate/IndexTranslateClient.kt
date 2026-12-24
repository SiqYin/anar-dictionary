package com.siqyin.anardictionary.data.translate

import com.siqyin.anardictionary.core.chinese.ChineseConverter
import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

data class TranslationResult(
    val displayText: String,
    val uyghurArabic: String? = null,
    val uyghurLatin: String? = null,
    val model: String,
)

@Serializable
private data class ChatMessage(
    val role: String,
    val content: String,
)

@Serializable
private data class ChatTemplateKwargs(
    @SerialName("enable_thinking") val enableThinking: Boolean = false,
)

@Serializable
private data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.0,
    @SerialName("chat_template_kwargs") val chatTemplateKwargs: ChatTemplateKwargs = ChatTemplateKwargs(),
)

@Serializable
private data class ChatCompletionResponse(
    val choices: List<Choice> = emptyList(),
) {
    @Serializable
    data class Choice(
        val message: Message? = null,
    )

    @Serializable
    data class Message(
        val content: String? = null,
    )
}

/**
 * OpenAI-compatible client for Bilibili's open-source Index-Translate API
 * (`https://index-translate.bilibili.com/v1/chat/completions`), supporting custom
 * self-hosted endpoints as well.
 */
class IndexTranslateClient(
    private val chineseConverter: () -> ChineseConverter?,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun translate(
        rawText: String,
        state: TranslateLanguageState,
        apiBaseUrl: String,
        model: String,
        apiKey: String = "",
    ): Result<TranslationResult> = withContext(Dispatchers.IO) {
        val text = rawText.trim()
        if (text.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("Empty text"))
        }

        // Normalize Latin Uyghur input to Traditional Uyghur Arabic before sending to Index-Translate
        val preparedInput = if (state.inputLang == InputLang.UG) {
            val detected = UyghurScriptConverter.detectScript(text)
            if (state.inputUyghurScript == UyghurScript.LATIN || detected == DetectedScript.UYGHUR_LATIN) {
                UyghurScriptConverter.latinToArabic(text)
            } else {
                UyghurScriptConverter.normalizeArabic(text)
            }
        } else {
            text
        }

        val targetName = when (state.outputLang) {
            OutputLang.EN -> "英语"
            OutputLang.UG -> "维吾尔语"
            OutputLang.ZH -> when (state.outputChineseVariant) {
                ChineseVariant.SIMPLIFIED -> "简体中文"
                ChineseVariant.TRADITIONAL -> "繁体中文"
            }
        }

        val prompt = "请将以下文本翻译为${targetName}，直接输出翻译结果，不要进行任何解释。\n\n$preparedInput"
        val reqBody = ChatCompletionRequest(
            model = model,
            messages = listOf(ChatMessage(role = "user", content = prompt)),
            temperature = 0.0,
            chatTemplateKwargs = ChatTemplateKwargs(enableThinking = false),
        )

        val endpoint = apiBaseUrl.trimEnd('/') + "/chat/completions"
        val jsonMediaType = "application/json; charset=utf-8".toMediaType()
        val requestBuilder = Request.Builder()
            .url(endpoint)
            .header("Content-Type", "application/json")
            .header("User-Agent", "Index-Translate-Client/1.0")
            .post(json.encodeToString(ChatCompletionRequest.serializer(), reqBody).toRequestBody(jsonMediaType))

        if (apiKey.isNotBlank()) {
            requestBuilder.header("Authorization", "Bearer $apiKey")
        }

        try {
            client.newCall(requestBuilder.build()).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("HTTP ${resp.code}: ${bodyStr.take(240)}")
                    )
                }
                val parsed = json.decodeFromString(ChatCompletionResponse.serializer(), bodyStr)
                val rawOut = parsed.choices.firstOrNull()?.message?.content.orEmpty()
                val cleaned = stripThinkTags(rawOut).trim()
                if (cleaned.isEmpty()) {
                    return@withContext Result.failure(IOException("Empty translation response"))
                }

                when (state.outputLang) {
                    OutputLang.UG -> {
                        val arabic = if (UyghurScriptConverter.isArabicDominant(cleaned)) {
                            UyghurScriptConverter.normalizeArabic(cleaned)
                        } else {
                            UyghurScriptConverter.latinToArabic(cleaned)
                        }
                        val latin = UyghurScriptConverter.arabicToLatin(arabic)
                        val display = if (state.outputUyghurScript == UyghurScript.ARABIC) arabic else latin
                        Result.success(
                            TranslationResult(
                                displayText = display,
                                uyghurArabic = arabic,
                                uyghurLatin = latin,
                                model = model,
                            )
                        )
                    }
                    OutputLang.ZH -> {
                        val conv = chineseConverter()
                        val display = if (conv != null) {
                            when (state.outputChineseVariant) {
                                ChineseVariant.SIMPLIFIED -> conv.toSimplified(cleaned)
                                ChineseVariant.TRADITIONAL -> conv.toTraditional(cleaned)
                            }
                        } else {
                            cleaned
                        }
                        Result.success(TranslationResult(displayText = display, model = model))
                    }
                    OutputLang.EN -> {
                        Result.success(TranslationResult(displayText = cleaned, model = model))
                    }
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun stripThinkTags(text: String): String {
        val noThink = text.replace(Regex("<think>[\\s\\S]*?</think>"), "")
        return if (noThink.contains("</think>")) noThink.substringAfterLast("</think>") else noThink
    }

    suspend fun explainCulturalEntry(
        ug: String,
        uly: String,
        zh: String,
        body: String,
        literalBreakdown: String,
        uiLocaleTag: String,
        apiBaseUrl: String,
        model: String,
        apiKey: String = "",
    ): Result<String> = withContext(Dispatchers.IO) {
        val langName = when (uiLocaleTag) {
            "zh-Hant" -> "繁體中文"
            "en" -> "English"
            "ja" -> "日本語"
            "ug" -> "ئۇيغۇرچە (ئەنئەنىۋى يېزىق)"
            "ug-Latn" -> "Uyghurche (Latin / ULY)"
            else -> "简体中文"
        }
        val prompt = buildString {
            appendLine("请用${langName}简洁、准确地解释以下维汉词典词条「为什么可以这样理解」（包含词根与黏着尾缀语法、字面构成、以及比喻/典故/文化/历史背景）。不超过200字。")
            appendLine("维吾尔语：$ug ($uly)")
            appendLine("中文词头：$zh")
            if (body.isNotBlank()) appendLine("释义：${body.take(240)}")
            if (literalBreakdown.isNotBlank()) appendLine("逐词构成：$literalBreakdown")
        }

        val reqBody = ChatCompletionRequest(
            model = model,
            messages = listOf(ChatMessage(role = "user", content = prompt)),
            temperature = 0.2,
            chatTemplateKwargs = ChatTemplateKwargs(enableThinking = false),
        )
        val endpoint = apiBaseUrl.trimEnd('/') + "/chat/completions"
        val jsonMediaType = "application/json; charset=utf-8".toMediaType()
        val requestBuilder = Request.Builder()
            .url(endpoint)
            .header("Content-Type", "application/json")
            .header("User-Agent", "Index-Translate-Client/1.0")
            .post(json.encodeToString(ChatCompletionRequest.serializer(), reqBody).toRequestBody(jsonMediaType))
        if (apiKey.isNotBlank()) {
            requestBuilder.header("Authorization", "Bearer $apiKey")
        }

        try {
            client.newCall(requestBuilder.build()).execute().use { resp ->
                val bodyStr = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(
                        IOException("HTTP ${resp.code}: ${bodyStr.take(240)}")
                    )
                }
                val parsed = json.decodeFromString(ChatCompletionResponse.serializer(), bodyStr)
                val rawOut = parsed.choices.firstOrNull()?.message?.content.orEmpty()
                val cleaned = stripThinkTags(rawOut).trim()
                if (cleaned.isEmpty()) {
                    return@withContext Result.failure(IOException("Empty explanation response"))
                }
                Result.success(cleaned)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
