package com.siqyin.anardictionary.core.uyghur

enum class DetectedScript {
    UYGHUR_ARABIC,
    UYGHUR_LATIN,
    CHINESE,
    MIXED_OR_OTHER,
}

/**
 * Bidirectional Uyghur script converter between Traditional Uyghur (Arabic script)
 * and ULY (Uyghur Latin Yéziqi).
 *
 * Arabic -> Latin rules and presentation-form normalizations are ported from
 * gheyret/uls (uls_js/js/uls.js).
 */
object UyghurScriptConverter {

    private val PRES_TO_BASE: Map<Char, String> = mapOf(
        '\uFE8B' to "\u0626", '\uFE8C' to "\u0626",
        '\uFE8D' to "\u0627", '\uFE8E' to "\u0627",
        '\uFEE9' to "\u06D5", '\uFEEA' to "\u06D5",
        '\uFE8F' to "\u0628", '\uFE90' to "\u0628", '\uFE91' to "\u0628", '\uFE92' to "\u0628",
        '\uFB56' to "\u067E", '\uFB57' to "\u067E", '\uFB58' to "\u067E", '\uFB59' to "\u067E",
        '\uFE95' to "\u062A", '\uFE96' to "\u062A", '\uFE97' to "\u062A", '\uFE98' to "\u062A",
        '\uFE9D' to "\u062C", '\uFE9E' to "\u062C", '\uFE9F' to "\u062C", '\uFEA0' to "\u062C",
        '\uFB7A' to "\u0686", '\uFB7B' to "\u0686", '\uFB7C' to "\u0686", '\uFB7D' to "\u0686",
        '\uFEA5' to "\u062E", '\uFEA6' to "\u062E", '\uFEA7' to "\u062E", '\uFEA8' to "\u062E",
        '\uFEA9' to "\u062F", '\uFEAA' to "\u062F",
        '\uFEAD' to "\u0631", '\uFEAE' to "\u0631",
        '\uFEAF' to "\u0632", '\uFEB0' to "\u0632",
        '\uFB8A' to "\u0698", '\uFB8B' to "\u0698",
        '\uFEB1' to "\u0633", '\uFEB2' to "\u0633", '\uFEB3' to "\u0633", '\uFEB4' to "\u0633",
        '\uFEB5' to "\u0634", '\uFEB6' to "\u0634", '\uFEB7' to "\u0634", '\uFEB8' to "\u0634",
        '\uFECD' to "\u063A", '\uFECE' to "\u063A", '\uFECF' to "\u063A", '\uFED0' to "\u063A",
        '\uFED1' to "\u0641", '\uFED2' to "\u0641", '\uFED3' to "\u0641", '\uFED4' to "\u0641",
        '\uFED5' to "\u0642", '\uFED6' to "\u0642", '\uFED7' to "\u0642", '\uFED8' to "\u0642",
        '\uFED9' to "\u0643", '\uFEDA' to "\u0643", '\uFEDB' to "\u0643", '\uFEDC' to "\u0643",
        '\uFB92' to "\u06AF", '\uFB93' to "\u06AF", '\uFB94' to "\u06AF", '\uFB95' to "\u06AF",
        '\uFBD3' to "\u06AD", '\uFBD4' to "\u06AD", '\uFBD5' to "\u06AD", '\uFBD6' to "\u06AD",
        '\uFEDD' to "\u0644", '\uFEDE' to "\u0644", '\uFEDF' to "\u0644", '\uFEE0' to "\u0644",
        '\uFEE1' to "\u0645", '\uFEE2' to "\u0645", '\uFEE3' to "\u0645", '\uFEE4' to "\u0645",
        '\uFEE5' to "\u0646", '\uFEE6' to "\u0646", '\uFEE7' to "\u0646", '\uFEE8' to "\u0646",
        '\uFBAA' to "\u06BE", '\uFBAB' to "\u06BE", '\uFBAC' to "\u06BE", '\uFBAD' to "\u06BE",
        '\uFEEB' to "\u06BE", '\uFEEC' to "\u06BE",
        '\uFEED' to "\u0648", '\uFEEE' to "\u0648",
        '\uFBD7' to "\u06C7", '\uFBD8' to "\u06C7",
        '\uFBD9' to "\u06C6", '\uFBDA' to "\u06C6",
        '\uFBDB' to "\u06C8", '\uFBDC' to "\u06C8",
        '\uFBDE' to "\u06CB", '\uFBDF' to "\u06CB",
        '\uFBE4' to "\u06D0", '\uFBE5' to "\u06D0", '\uFBE6' to "\u06D0", '\uFBE7' to "\u06D0",
        '\uFEEF' to "\u0649", '\uFEF0' to "\u0649", '\uFBE8' to "\u0649", '\uFBE9' to "\u0649",
        '\uFEF1' to "\u064A", '\uFEF2' to "\u064A", '\uFEF3' to "\u064A", '\uFEF4' to "\u064A",
        '\uFEFB' to "\u0644\u0627", '\uFEFC' to "\u0644\u0627",
        '\uFBEA' to "\u0626\u0627", '\uFBEB' to "\u0626\u0627",
        '\uFBEC' to "\u0626\u06D5", '\uFBED' to "\u0626\u06D5",
        '\uFBEE' to "\u0626\u0648", '\uFBEF' to "\u0626\u0648",
        '\uFBF0' to "\u0626\u06C7", '\uFBF1' to "\u0626\u06C7",
        '\uFBF2' to "\u0626\u06C6", '\uFBF3' to "\u0626\u06C6",
        '\uFBF4' to "\u0626\u06C8", '\uFBF5' to "\u0626\u06C8",
        '\uFBF6' to "\u0626\u06D0", '\uFBF7' to "\u0626\u06D0", '\uFBF8' to "\u0626\u06D0",
        '\uFBF9' to "\u0626\u0649", '\uFBFA' to "\u0626\u0649", '\uFBFB' to "\u0626\u0649",
        // Common Arabic variants -> standard Uyghur codepoints
        '\u0647' to "\u06D5",
        '\u06A9' to "\u0643",
        '\u06CC' to "\u064A",
    )

    private val AR_TO_UL: Map<Char, String> = mapOf(
        '\u0626' to "'",
        '\u0627' to "a",
        '\u06D5' to "e",
        '\u0628' to "b",
        '\u067E' to "p",
        '\u062A' to "t",
        '\u062C' to "j",
        '\u0686' to "ch",
        '\u062E' to "x",
        '\u062F' to "d",
        '\u0631' to "r",
        '\u0632' to "z",
        '\u0698' to "zh",
        '\u0633' to "s",
        '\u0634' to "sh",
        '\u063A' to "gh",
        '\u0641' to "f",
        '\u0642' to "q",
        '\u0643' to "k",
        '\u06AF' to "g",
        '\u06AD' to "ng",
        '\u0644' to "l",
        '\u0645' to "m",
        '\u0646' to "n",
        '\u06BE' to "h",
        '\u0648' to "o",
        '\u06C7' to "u",
        '\u06C6' to "ö",
        '\u06C8' to "ü",
        '\u06CB' to "w",
        '\u06D0' to "é",
        '\u0649' to "i",
        '\u064A' to "y",
    )

    private val AR_PUNCT_TO_UL: Map<Char, Char> = mapOf(
        '؟' to '?',
        '،' to ',',
        '؛' to ';',
        '٭' to '*',
        '“' to '«',
        '„' to '«',
        '”' to '»',
        '‟' to '»',
    )

    private val UL_VOWELS: Map<Char, Char> = mapOf(
        'a' to '\u0627',
        'e' to '\u06D5',
        'é' to '\u06D0',
        'ë' to '\u06D0',
        'i' to '\u0649',
        'o' to '\u0648',
        'ö' to '\u06C6',
        'u' to '\u06C7',
        'ü' to '\u06C8',
    )

    private val UL_CONSONANTS: Map<Char, Char> = mapOf(
        'b' to '\u0628',
        'p' to '\u067E',
        't' to '\u062A',
        'j' to '\u062C',
        'x' to '\u062E',
        'd' to '\u062F',
        'r' to '\u0631',
        'z' to '\u0632',
        's' to '\u0633',
        'f' to '\u0641',
        'q' to '\u0642',
        'k' to '\u0643',
        'g' to '\u06AF',
        'l' to '\u0644',
        'm' to '\u0645',
        'n' to '\u0646',
        'h' to '\u06BE',
        'w' to '\u06CB',
        'v' to '\u06CB',
        'y' to '\u064A',
    )

    private fun isApostrophe(ch: Char): Boolean = ch == '\'' || ch == '’' || ch == 'ʼ' || ch == '`'

    fun normalizeArabic(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        for (ch in text) {
            val mapped = PRES_TO_BASE[ch]
            if (mapped != null) sb.append(mapped) else sb.append(ch)
        }
        return sb.toString()
    }

    /**
     * Converts Traditional Uyghur (Arabic script) into ULY (Latin script).
     * Exact port of `Uls.convertU2L` from `gheyret/uls`.
     */
    fun arabicToLatin(text: String): String {
        if (text.isEmpty()) return ""
        val norm = normalizeArabic(text)
        val out = StringBuilder(norm.length * 2)
        var aldiN = false
        var aldiZ = false
        var skip = true

        for (ch in norm) {
            when (ch) {
                '\u0626' -> {
                    aldiN = false
                    aldiZ = false
                    if (!skip) out.append('’')
                }
                '\u0632' -> {
                    aldiN = false
                    aldiZ = true
                    skip = false
                    out.append('z')
                }
                '\u06BE' -> {
                    out.append(if (aldiZ) "’h" else "h")
                    aldiN = false
                    aldiZ = false
                    skip = false
                }
                '\u063A' -> {
                    out.append(if (aldiN) "’gh" else "gh")
                    aldiN = false
                    aldiZ = false
                    skip = false
                }
                '\u06AF' -> {
                    out.append(if (aldiN) "’g" else "g")
                    aldiN = false
                    aldiZ = false
                    skip = false
                }
                '\u0646' -> {
                    out.append('n')
                    aldiN = true
                    aldiZ = false
                    skip = false
                }
                else -> {
                    aldiN = false
                    aldiZ = false
                    val mapped = AR_TO_UL[ch]
                    if (mapped != null) {
                        out.append(mapped)
                        skip = false
                    } else {
                        out.append(AR_PUNCT_TO_UL[ch] ?: ch)
                        skip = true
                    }
                }
            }
        }
        return out.toString()
    }

    /**
     * Converts ULY (Uyghur Latin Yéziqi) into Traditional Uyghur (Arabic script).
     * Handles digraphs (ch, sh, gh, zh, ng), apostrophe disambiguation (n’g, n’gh, z’h),
     * automatic hemze (\u0626) insertion before word-initial or adjacent vowels, and punctuation.
     */
    fun latinToArabic(text: String): String {
        if (text.isEmpty()) return ""
        val out = StringBuilder(text.length * 2)
        val n = text.length
        var i = 0
        var atWordStart = true
        var afterVowel = false

        while (i < n) {
            val raw = text[i]
            val c = raw.lowercaseChar()

            // Apostrophe disambiguation: n'g, n'gh, z'h, or hemze before vowel
            if (isApostrophe(raw)) {
                val next = if (i + 1 < n) text[i + 1].lowercaseChar() else '\u0000'
                val next2 = if (i + 2 < n) text[i + 2].lowercaseChar() else '\u0000'
                val prev = if (i > 0) text[i - 1].lowercaseChar() else '\u0000'

                if (prev == 'n' && next == 'g' && next2 == 'h') {
                    out.append('\u063A') // غ (so ن + غ, not نگ+ه)
                    i += 3
                    atWordStart = false
                    afterVowel = false
                    continue
                } else if (prev == 'n' && next == 'g') {
                    out.append('\u06AF') // گ (so ن + گ, not ڭ)
                    i += 2
                    atWordStart = false
                    afterVowel = false
                    continue
                } else if (prev == 'z' && next == 'h') {
                    out.append('\u06BE') // ھ (so ز + ھ, not ژ)
                    i += 2
                    atWordStart = false
                    afterVowel = false
                    continue
                } else if (UL_VOWELS.containsKey(next)) {
                    // Explicit syllable break before vowel -> hemze + vowel
                    out.append('\u0626')
                    out.append(UL_VOWELS[next]!!)
                    i += 2
                    atWordStart = false
                    afterVowel = true
                    continue
                } else {
                    // Standalone hemze separator
                    i += 1
                    continue
                }
            }

            // Greedy digraphs
            if (i + 1 < n) {
                val c2 = text[i + 1].lowercaseChar()
                val digraph: Char? = when {
                    c == 'c' && c2 == 'h' -> '\u0686' // چ
                    c == 's' && c2 == 'h' -> '\u0634' // ش
                    c == 'g' && c2 == 'h' -> '\u063A' // غ
                    c == 'z' && c2 == 'h' -> '\u0698' // ژ
                    c == 'n' && c2 == 'g' -> '\u06AD' // ڭ
                    else -> null
                }
                if (digraph != null) {
                    out.append(digraph)
                    i += 2
                    atWordStart = false
                    afterVowel = false
                    continue
                }
            }

            // Vowels (auto-prefix hemze at word start or after another vowel)
            val vowel = UL_VOWELS[c]
            if (vowel != null) {
                if (atWordStart || afterVowel) {
                    out.append('\u0626')
                }
                out.append(vowel)
                i += 1
                atWordStart = false
                afterVowel = true
                continue
            }

            // Single consonants
            val consonant = UL_CONSONANTS[c]
            if (consonant != null) {
                out.append(consonant)
                i += 1
                atWordStart = false
                afterVowel = false
                continue
            }

            // Punctuation & non-letter characters
            val mappedPunct: Char = when (raw) {
                '?' -> '؟'
                ',' -> '،'
                ';' -> '؛'
                else -> raw
            }
            out.append(mappedPunct)
            atWordStart = raw != '-' // hyphenated tokens keep internal context unless space/punct
            if (raw.isWhitespace() || raw == '-' || raw == '«' || raw == '»' || raw == '(' || raw == '"') {
                atWordStart = true
            }
            afterVowel = false
            i += 1
        }
        return out.toString()
    }

    /**
     * Converts Latin ULY to lowercase ASCII-folded form for forgiving search.
     */
    fun foldLatinToAscii(uly: String): String {
        if (uly.isEmpty()) return ""
        val sb = StringBuilder(uly.length)
        for (ch in uly.lowercase()) {
            when (ch) {
                'é', 'è', 'ë' -> sb.append('e')
                'ö' -> sb.append('o')
                'ü' -> sb.append('u')
                '\'', '’', 'ʼ', '`' -> Unit
                else -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }

    fun detectScript(text: String): DetectedScript {
        var arabicCount = 0
        var cjkCount = 0
        var latinCount = 0
        for (ch in text) {
            val code = ch.code
            when {
                code in 0x0600..0x06FF || code in 0xFB50..0xFEFF -> arabicCount++
                code in 0x4E00..0x9FFF || code in 0x3400..0x4DBF || code in 0xF900..0xFAFF -> cjkCount++
                ch in 'a'..'z' || ch in 'A'..'Z' || ch in "éöüÉÖÜëË" -> latinCount++
            }
        }
        return when {
            cjkCount > 0 && cjkCount >= arabicCount && cjkCount >= latinCount -> DetectedScript.CHINESE
            arabicCount > 0 && arabicCount >= latinCount -> DetectedScript.UYGHUR_ARABIC
            latinCount > 0 -> DetectedScript.UYGHUR_LATIN
            else -> DetectedScript.MIXED_OR_OTHER
        }
    }

    fun isArabicDominant(text: String): Boolean = detectScript(text) == DetectedScript.UYGHUR_ARABIC
}
