package com.siqyin.anardictionary.core.uyghur

/**
 * Generates pronunciation indicators for Uyghur words:
 * 1. Broad phonemic IPA transcription (`/yɑχʃimusiz/`)
 * 2. Hyphenated ULY syllable breakdown (`yax-shi-mu-siz`)
 */
object UyghurPhonetics {

    private val AR_TO_IPA: Map<Char, String> = mapOf(
        '\u0626' to "",    // hemze (silent glottal onset)
        '\u0627' to "ɑ",   // a
        '\u06D5' to "ɛ",   // e
        '\u06D0' to "e",   // é
        '\u0649' to "i",   // i
        '\u0648' to "o",   // o
        '\u06C6' to "ø",   // ö
        '\u06C7' to "u",   // u
        '\u06C8' to "y",   // ü
        '\u0628' to "b",   // b
        '\u067E' to "p",   // p
        '\u062A' to "t",   // t
        '\u062C' to "dʒ",  // j
        '\u0686' to "tʃ",  // ch
        '\u062E' to "χ",   // x
        '\u062F' to "d",   // d
        '\u0631' to "r",   // r
        '\u0632' to "z",   // z
        '\u0698' to "ʒ",   // zh
        '\u0633' to "s",   // s
        '\u0634' to "ʃ",   // sh
        '\u063A' to "ʁ",   // gh
        '\u0641' to "f",   // f
        '\u0642' to "q",   // q
        '\u0643' to "k",   // k
        '\u06AF' to "ɡ",   // g
        '\u06AD' to "ŋ",   // ng
        '\u0644' to "l",   // l
        '\u0645' to "m",   // m
        '\u0646' to "n",   // n
        '\u06BE' to "h",   // h
        '\u06CB' to "w",   // w
        '\u064A' to "j",   // y
    )

    private val VOWEL_CHARS = setOf('a', 'e', 'é', 'i', 'o', 'ö', 'u', 'ü')
    private val DIGRAPHS = setOf("ch", "sh", "gh", "zh", "ng")

    /**
     * Converts Traditional Uyghur (Arabic script) into broad IPA enclosed in `/.../`.
     */
    fun toIpa(uyghurArabic: String): String {
        val norm = UyghurScriptConverter.normalizeArabic(uyghurArabic).trim()
        if (norm.isEmpty()) return ""
        val sb = StringBuilder()
        for (ch in norm) {
            val ipa = AR_TO_IPA[ch]
            if (ipa != null) {
                sb.append(ipa)
            } else if (ch.isWhitespace() || ch == '-') {
                if (sb.isNotEmpty() && sb.last() != ' ') sb.append(' ')
            }
        }
        val body = sb.toString().trim()
        return if (body.isEmpty()) "" else "/$body/"
    }

    /**
     * Produces a hyphenated syllable guide from ULY text (e.g., `yaxshimusiz` -> `yax-shi-mu-siz`).
     */
    fun toSyllables(uly: String): String {
        val clean = uly.trim()
        if (clean.isEmpty()) return ""
        return clean.split(Regex("\\s+")).joinToString(" ") { word ->
            syllabifyWord(word)
        }
    }

    private fun syllabifyWord(word: String): String {
        if (word.length <= 2) return word
        // Tokenize preserving Uyghur digraphs (ch, sh, gh, zh, ng) and apostrophe separators
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < word.length) {
            val ch = word[i]
            if (ch == '’' || ch == '\'' || ch == 'ʼ') {
                tokens.add("’")
                i++
                continue
            }
            if (i + 1 < word.length) {
                val pair = word.substring(i, i + 2).lowercase()
                if (pair in DIGRAPHS) {
                    tokens.add(word.substring(i, i + 2))
                    i += 2
                    continue
                }
            }
            tokens.add(ch.toString())
            i++
        }

        val isVowel = { tok: String -> tok.length == 1 && tok[0].lowercaseChar() in VOWEL_CHARS }
        val vowelIndices = tokens.indices.filter { isVowel(tokens[it]) }
        if (vowelIndices.size <= 1) return word.replace("’", "-").replace("'", "-")

        val breakAfter = mutableSetOf<Int>()
        for (idx in 0 until vowelIndices.size - 1) {
            val v1 = vowelIndices[idx]
            val v2 = vowelIndices[idx + 1]
            // Count consonants strictly between v1 and v2 (ignore explicit apostrophes)
            val between = ((v1 + 1) until v2).filter { tokens[it] != "’" }
            when (between.size) {
                0 -> breakAfter.add(v1)                // V-V
                1 -> breakAfter.add(v1)                // V-CV
                else -> breakAfter.add(between.last() - 1) // VC-CV / VCC-CV
            }
        }

        val sb = StringBuilder()
        for (tIdx in tokens.indices) {
            val tok = tokens[tIdx]
            if (tok == "’") {
                if (sb.isNotEmpty() && sb.last() != '-') sb.append('-')
                continue
            }
            sb.append(tok)
            if (tIdx in breakAfter && tIdx < tokens.lastIndex && sb.isNotEmpty() && sb.last() != '-') {
                sb.append('-')
            }
        }
        return sb.toString().replace(Regex("-+"), "-").trim('-')
    }
}
