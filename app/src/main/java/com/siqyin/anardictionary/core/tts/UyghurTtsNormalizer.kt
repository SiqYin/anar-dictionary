package com.siqyin.anardictionary.core.tts

import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter

data class SpeechChunk(
    val text: String,
    val pauseAfterMs: Int,
)

/**
 * Text normalizer, chunker, and tokenizer for Meta `facebook/mms-tts-uig-script_arabic` (VITS).
 *
 * The upstream vocab contains 41 tokens covering all standard Uyghur Arabic letters
 * (except rare loanword `ژ`), space, hyphen, and a subset of digits (`0,1,2,4,5,6`).
 * Numbers are therefore expanded into spoken Uyghur words and punctuation is converted
 * into natural inter-chunk pauses.
 */
object UyghurTtsNormalizer {

    const val SAMPLE_RATE = 16_000

    /** Exact token mapping from `facebook/mms-tts-uig-script_arabic/vocab.json`. */
    val VOCAB: Map<Char, Long> = mapOf(
        'ى' to 0L,
        '|' to 1L,
        'ا' to 2L,
        'ە' to 3L,
        'ل' to 4L,
        'ن' to 5L,
        'ر' to 6L,
        'ۇ' to 7L,
        'د' to 8L,
        'ئ' to 9L,
        'ت' to 10L,
        'ق' to 11L,
        'م' to 12L,
        'ي' to 13L,
        'ب' to 14L,
        'س' to 15L,
        'ك' to 16L,
        'ش' to 17L,
        'ڭ' to 18L,
        'غ' to 19L,
        'پ' to 20L,
        'ې' to 21L,
        'ز' to 22L,
        'ۈ' to 23L,
        'و' to 24L,
        'ھ' to 25L,
        'چ' to 26L,
        'گ' to 27L,
        'خ' to 28L,
        'ۋ' to 29L,
        'ۆ' to 30L,
        '-' to 31L,
        'ج' to 32L,
        'ف' to 33L,
        '0' to 34L,
        '1' to 35L,
        '2' to 36L,
        '6' to 37L,
        '5' to 38L,
        '4' to 39L,
        ' ' to 40L,
    )

    private const val BLANK_TOKEN_ID = 0L

    private val ONES = arrayOf(
        "", "بىر", "ئىككى", "ئۈچ", "تۆت", "بەش", "ئالتە", "يەتتە", "سەككىز", "توققۇز",
    )
    private val TENS = arrayOf(
        "", "ئون", "يىگىرمە", "ئوتتۇز", "قىرىق", "ئەللىك", "ئاتمىش", "يەتمىش", "سەكسەن", "توقسان",
    )

    private val SENTENCE_ENDS = setOf('۔', '.', '؟', '?', '!', '！', '。', '\n', '\r')
    private val CLAUSE_SEPS = setOf('،', ',', '؛', ';', ':', '：', '—', '–', '…')
    private val NUMBER_REGEX = Regex("\\d+")
    private val SPACE_REGEX = Regex("\\s+")

    /**
     * Converts raw Uyghur text (UEY or ULY) into clean normalized Uyghur Arabic text with
     * integers expanded into Uyghur cardinal words while preserving pause punctuation.
     */
    fun normalizeToUyghurArabic(raw: String): String {
        if (raw.isBlank()) return ""
        val converted = if (!UyghurScriptConverter.isArabicDominant(raw) && hasLatinLetter(raw)) {
            UyghurScriptConverter.latinToArabic(raw)
        } else {
            raw
        }
        val base = UyghurScriptConverter.normalizeArabic(converted)

        val cleaned = StringBuilder(base.length)
        for (ch in base) {
            when {
                // Strip tatweel, zero-width controls, directional marks, and Arabic harakat
                ch == '\u0640' || ch in '\u200B'..'\u200F' || ch in '\u202A'..'\u202E' ||
                    ch in '\u2066'..'\u2069' || ch == '\uFEFF' || ch in '\u064B'..'\u065F' -> Unit
                // Map rare loanword 'ژ' (absent from MMS vocab) to closest palatal-alveolar 'ج'
                ch == 'ژ' -> cleaned.append('ج')
                // Normalize Eastern Arabic digits to ASCII before number expansion
                ch in '\u0660'..'\u0669' -> cleaned.append(('0'.code + (ch.code - 0x0660)).toChar())
                ch in '\u06F0'..'\u06F9' -> cleaned.append(('0'.code + (ch.code - 0x06F0)).toChar())
                // Replace curly quotes / brackets with spaces
                ch in "«»‹›“”\"'()（）[]{}【】" -> cleaned.append(' ')
                else -> cleaned.append(ch)
            }
        }

        return NUMBER_REGEX.replace(cleaned.toString()) { m ->
            val value = m.value.toLongOrNull()
            if (value != null && value in 0L..999_999_999L) {
                " ${numberToUyghur(value)} "
            } else {
                m.value.map { numberToUyghur((it - '0').toLong()) }.joinToString(" ", " ", " ")
            }
        }.trim()
    }

    /** Splits normalized Uyghur text into short synthesis chunks with natural pause durations. */
    fun splitIntoChunks(normalized: String, maxChars: Int = 140): List<SpeechChunk> {
        if (normalized.isBlank()) return emptyList()
        val rawChunks = mutableListOf<SpeechChunk>()
        val buf = StringBuilder()

        fun flush(pauseMs: Int) {
            val cleaned = cleanChunkText(buf.toString())
            buf.setLength(0)
            if (cleaned.isNotEmpty()) {
                wrapLongChunk(cleaned, maxChars, pauseMs, rawChunks)
            }
        }

        for (ch in normalized) {
            when {
                ch in SENTENCE_ENDS -> flush(260)
                ch in CLAUSE_SEPS -> flush(140)
                else -> buf.append(ch)
            }
        }
        flush(0)

        // Ensure trailing chunk never carries an unnecessary extra silence tail
        return if (rawChunks.isEmpty()) {
            emptyList()
        } else {
            rawChunks.mapIndexed { idx, chunk ->
                if (idx == rawChunks.lastIndex) chunk.copy(pauseAfterMs = 0) else chunk
            }
        }
    }

    /** Encodes a clean chunk into HuggingFace `VitsTokenizer` token IDs (blank-interleaved). */
    fun encodeToTokenIds(chunkText: String, addBlank: Boolean = true): LongArray {
        val cleaned = cleanChunkText(chunkText)
        if (cleaned.isEmpty()) return LongArray(0)
        val rawIds = ArrayList<Long>(cleaned.length)
        for (ch in cleaned) {
            val id = VOCAB[ch] ?: continue
            rawIds.add(id)
        }
        if (rawIds.isEmpty()) return LongArray(0)
        if (!addBlank) return rawIds.toLongArray()
        val out = LongArray(rawIds.size * 2 + 1)
        out[0] = BLANK_TOKEN_ID
        for (i in rawIds.indices) {
            out[i * 2 + 1] = rawIds[i]
            out[i * 2 + 2] = BLANK_TOKEN_ID
        }
        return out
    }

    /** Converts non-negative integer `0..999_999_999` into standard spoken Uyghur words. */
    fun numberToUyghur(n: Long): String {
        if (n == 0L) return "نۆل"
        val parts = mutableListOf<String>()
        var rem = n

        val millions = rem / 1_000_000L
        if (millions > 0L) {
            parts.add(underThousand(millions.toInt()))
            parts.add("مىليون")
            rem %= 1_000_000L
        }

        val thousands = rem / 1_000L
        if (thousands > 0L) {
            if (thousands == 1L && parts.isEmpty()) {
                parts.add("مىڭ")
            } else {
                parts.add(underThousand(thousands.toInt()))
                parts.add("مىڭ")
            }
            rem %= 1_000L
        }

        if (rem > 0L) {
            parts.add(underThousand(rem.toInt()))
        }
        return parts.joinToString(" ")
    }

    private fun underThousand(n: Int): String {
        if (n <= 0) return ""
        val parts = mutableListOf<String>()
        val h = n / 100
        val rem = n % 100
        if (h > 0) {
            if (h == 1) parts.add("يۈز") else {
                parts.add(ONES[h])
                parts.add("يۈز")
            }
        }
        val t = rem / 10
        val o = rem % 10
        if (t > 0) parts.add(TENS[t])
        if (o > 0) parts.add(ONES[o])
        return parts.joinToString(" ")
    }

    private fun cleanChunkText(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (VOCAB.containsKey(ch)) {
                sb.append(ch)
            } else if (ch.isWhitespace()) {
                sb.append(' ')
            }
        }
        return SPACE_REGEX.replace(sb.toString().trim(), " ")
    }

    private fun wrapLongChunk(
        text: String,
        maxChars: Int,
        finalPauseMs: Int,
        out: MutableList<SpeechChunk>,
    ) {
        if (text.length <= maxChars) {
            out.add(SpeechChunk(text, finalPauseMs))
            return
        }
        val words = text.split(' ').filter { it.isNotEmpty() }
        val cur = StringBuilder()
        for (w in words) {
            if (cur.isNotEmpty() && cur.length + 1 + w.length > maxChars) {
                out.add(SpeechChunk(cur.toString(), 90))
                cur.setLength(0)
            }
            if (cur.isNotEmpty()) cur.append(' ')
            cur.append(w)
        }
        if (cur.isNotEmpty()) {
            out.add(SpeechChunk(cur.toString(), finalPauseMs))
        }
    }

    private fun hasLatinLetter(text: String): Boolean =
        text.any { it in 'a'..'z' || it in 'A'..'Z' || it in "éöüÉÖÜëË" }
}
