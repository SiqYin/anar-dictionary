package com.siqyin.anardictionary.data.translate

import com.siqyin.anardictionary.core.chinese.ChineseConverter
import com.siqyin.anardictionary.core.uyghur.LiteralGlossFormatter
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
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

private data class ChatResult(
    val content: String,
    val model: String,
)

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
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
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

        // Auto-detect Traditional vs Latin Uyghur input and normalize to Traditional Uyghur Arabic
        val preparedInput = if (state.inputLang == InputLang.UG) {
            prepareUyghurInput(text)
        } else {
            text
        }

        val targetName = when (state.outputLang) {
            OutputLang.EN -> "英语"
            OutputLang.JA -> "日语"
            OutputLang.UG -> "维吾尔语"
            OutputLang.ZH -> when (state.outputChineseVariant) {
                ChineseVariant.SIMPLIFIED -> "简体中文"
                ChineseVariant.TRADITIONAL -> "繁体中文"
            }
        }

        val prompt = "请将以下文本翻译为${targetName}，直接输出翻译结果，不要进行任何解释。\n\n$preparedInput"
        val chatResult = executeChatCompletion(
            prompt = prompt,
            temperature = 0.0,
            apiBaseUrl = apiBaseUrl,
            requestedModel = model,
            apiKey = apiKey,
            emptyErrorMessage = "Empty translation response",
        ).getOrElse { return@withContext Result.failure(it) }

        val cleaned = chatResult.content
        val servingModel = chatResult.model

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
                        model = servingModel,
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
                Result.success(TranslationResult(displayText = display, model = servingModel))
            }
            OutputLang.EN, OutputLang.JA -> {
                Result.success(TranslationResult(displayText = cleaned, model = servingModel))
            }
        }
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

        executeChatCompletion(
            prompt = prompt,
            temperature = 0.2,
            apiBaseUrl = apiBaseUrl,
            requestedModel = model,
            apiKey = apiKey,
            emptyErrorMessage = "Empty explanation response",
        ).map { it.content }
    }

    /**
     * Batch-translates dictionary token glosses into concise Japanese using Index-Translate-2B.
     * Input triples: `(cacheKey, zhSc, en)`.
     */
    suspend fun translateLiteralTokensToJapanese(
        tokens: List<Triple<String, String, String>>,
        apiBaseUrl: String,
        model: String,
        apiKey: String = "",
    ): Result<Map<String, String>> = withContext(Dispatchers.IO) {
        val valid = tokens.filter { it.second.isNotBlank() || it.third.isNotBlank() }
        if (valid.isEmpty()) return@withContext Result.success(emptyMap())

        val keys = valid.map { it.first }
        val lines = valid.mapIndexed { idx, (_, zhSc, en) ->
            val src = when {
                zhSc.isNotBlank() && en.isNotBlank() -> "$zhSc ($en)"
                zhSc.isNotBlank() -> zhSc
                else -> en
            }.take(60)
            "${idx + 1}. $src"
        }.joinToString("\n")

        val prompt = buildString {
            appendLine("请将以下编号的词典词义简洁地翻译为日语单词或短语（每行只保留对应编号和简短日语释义，不要任何解释）。")
            appendLine(lines)
        }

        val preferredModel = if (isPublicBilibiliEndpoint(apiBaseUrl)) MODEL_2B else model
        executeChatCompletion(
            prompt = prompt,
            temperature = 0.0,
            apiBaseUrl = apiBaseUrl,
            requestedModel = preferredModel,
            apiKey = apiKey,
            emptyErrorMessage = "Empty Japanese token gloss response",
        ).map { result ->
            LiteralGlossFormatter.parseNumberedBatchTranslations(result.content, keys)
        }
    }

    /**
     * Generates a concise whole-sentence Uyghur grammar & SOV word-order explanation
     * in the active UI language using Index-Translate.
     */
    suspend fun explainUyghurSentence(
        sourceText: String,
        uyghurArabic: String,
        uyghurLatin: String,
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
            appendLine("请用${langName}简洁、准确地分析以下维吾尔语译文的句子结构（主宾谓 SOV 语序、核心词根与黏着尾缀的格/领属/时态/人称/语气作用，以及为什么这样翻译）。不超过260字。")
            if (sourceText.isNotBlank()) appendLine("原文：${sourceText.take(200)}")
            appendLine("维吾尔语（传统维文）：$uyghurArabic")
            appendLine("维吾尔语（拉丁维文）：$uyghurLatin")
        }

        executeChatCompletion(
            prompt = prompt,
            temperature = 0.2,
            apiBaseUrl = apiBaseUrl,
            requestedModel = model,
            apiKey = apiKey,
            emptyErrorMessage = "Empty sentence analysis response",
        ).map { it.content.replace("アナル", "アナール") }
    }

    private fun executeChatCompletion(
        prompt: String,
        temperature: Double,
        apiBaseUrl: String,
        requestedModel: String,
        apiKey: String,
        emptyErrorMessage: String,
    ): Result<ChatResult> {
        val candidates = buildModelCandidates(requestedModel, apiBaseUrl)
        val isPublic = isPublicBilibiliEndpoint(apiBaseUrl)
        val endpoint = apiBaseUrl.trimEnd('/') + "/chat/completions"
        val jsonMediaType = "application/json; charset=utf-8".toMediaType()
        var lastError: Exception? = null

        for ((index, candidateModel) in candidates.withIndex()) {
            val hasMore = index < candidates.lastIndex
            val readTimeoutSec = when {
                hasMore && candidateModel == MODEL_35B -> 8L
                hasMore -> 12L
                isPublic -> 25L
                else -> 35L
            }
            val attemptClient = client.newBuilder()
                .readTimeout(readTimeoutSec, TimeUnit.SECONDS)
                .callTimeout(readTimeoutSec + 10L, TimeUnit.SECONDS)
                .build()

            val reqBody = ChatCompletionRequest(
                model = candidateModel,
                messages = listOf(ChatMessage(role = "user", content = prompt)),
                temperature = temperature,
                chatTemplateKwargs = ChatTemplateKwargs(enableThinking = false),
            )
            val requestBuilder = Request.Builder()
                .url(endpoint)
                .header("Content-Type", "application/json")
                .header("User-Agent", "Index-Translate-Client/1.0")
                .post(json.encodeToString(ChatCompletionRequest.serializer(), reqBody).toRequestBody(jsonMediaType))
            if (apiKey.isNotBlank()) {
                requestBuilder.header("Authorization", "Bearer $apiKey")
            }

            try {
                attemptClient.newCall(requestBuilder.build()).execute().use { resp ->
                    val bodyStr = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        val err = IOException(formatHttpError(resp.code, bodyStr))
                        if (hasMore && shouldRetryWithFallback(resp.code)) {
                            lastError = err
                        } else {
                            return Result.failure(err)
                        }
                    } else {
                        val parsed = json.decodeFromString(ChatCompletionResponse.serializer(), bodyStr)
                        val rawOut = parsed.choices.firstOrNull()?.message?.content.orEmpty()
                        val cleaned = stripThinkTags(rawOut).trim()
                        if (cleaned.isNotEmpty()) {
                            return Result.success(ChatResult(content = cleaned, model = candidateModel))
                        }
                        val err = IOException(emptyErrorMessage)
                        if (hasMore) {
                            lastError = err
                        } else {
                            return Result.failure(err)
                        }
                    }
                }
            } catch (e: IOException) {
                lastError = e
                if (!hasMore) {
                    return Result.failure(e)
                }
            } catch (e: Exception) {
                return Result.failure(e)
            }
        }

        return Result.failure(lastError ?: IOException(emptyErrorMessage))
    }

    companion object {
        const val MODEL_2B = "Index-Translate-2B"
        const val MODEL_9B = "Index-Translate-9B"
        const val MODEL_35B = "Index-Translate-35B-A3B"

        private val TITLE_REGEX = Regex("<title[^>]*>(.*?)</title>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        private val H1_REGEX = Regex("<h1[^>]*>(.*?)</h1>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        private val HTML_TAG_REGEX = Regex("<[^>]+>")
        private val WHITESPACE_REGEX = Regex("\\s+")
        private val THINK_BLOCK_REGEX = Regex("<think>[\\s\\S]*?</think>")

        internal fun isPublicBilibiliEndpoint(apiBaseUrl: String): Boolean {
            return apiBaseUrl.lowercase().contains("index-translate.bilibili.com")
        }

        internal fun buildModelCandidates(requestedModel: String, apiBaseUrl: String): List<String> {
            val primary = requestedModel.trim().ifEmpty { MODEL_2B }
            if (!isPublicBilibiliEndpoint(apiBaseUrl)) {
                return listOf(primary)
            }
            return when (primary) {
                MODEL_2B -> listOf(MODEL_2B, MODEL_9B)
                MODEL_9B -> listOf(MODEL_9B, MODEL_2B)
                MODEL_35B -> listOf(MODEL_35B, MODEL_2B)
                else -> listOf(primary, MODEL_2B)
            }
        }

        internal fun shouldRetryWithFallback(httpCode: Int): Boolean {
            return httpCode in setOf(404, 408, 429, 500, 502, 503, 504)
        }

        internal fun formatHttpError(code: Int, rawBody: String): String {
            val trimmed = rawBody.trim()
            if (trimmed.isEmpty()) {
                return "HTTP $code"
            }

            val lower = trimmed.lowercase()
            val looksLikeHtml = lower.contains("<html") ||
                lower.contains("<!doctype") ||
                lower.contains("<title") ||
                lower.contains("<body") ||
                lower.contains("<h1")

            if (looksLikeHtml) {
                val extracted = TITLE_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
                    ?: H1_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
                    ?: trimmed.replace(HTML_TAG_REGEX, " ")
                val clean = extracted.replace(WHITESPACE_REGEX, " ").trim().take(160)
                return if (clean.isEmpty()) "HTTP $code" else "HTTP $code: $clean"
            }

            val jsonMessage = tryParseJsonErrorMessage(trimmed)
            val clean = (jsonMessage ?: trimmed)
                .replace(WHITESPACE_REGEX, " ")
                .trim()
                .take(200)
            return if (clean.isEmpty()) "HTTP $code" else "HTTP $code: $clean"
        }

        private fun tryParseJsonErrorMessage(raw: String): String? {
            if (!raw.startsWith("{")) return null
            return runCatching {
                val obj = Json.parseToJsonElement(raw) as? JsonObject ?: return null
                val errorElem = obj["error"]
                when (errorElem) {
                    is JsonObject -> (errorElem["message"] as? JsonPrimitive)?.contentOrNull
                    is JsonPrimitive -> errorElem.contentOrNull
                    else -> (obj["message"] as? JsonPrimitive)?.contentOrNull
                }?.takeIf { it.isNotBlank() }
            }.getOrNull()
        }

        internal fun stripThinkTags(text: String): String {
            val noThink = text.replace(THINK_BLOCK_REGEX, "")
            return if (noThink.contains("</think>")) noThink.substringAfterLast("</think>") else noThink
        }

        internal fun prepareUyghurInput(text: String): String {
            return if (UyghurScriptConverter.isArabicDominant(text)) {
                UyghurScriptConverter.normalizeArabic(text)
            } else {
                UyghurScriptConverter.latinToArabic(text)
            }
        }
    }
}
