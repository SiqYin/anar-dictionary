package com.siqyin.anardictionary.core.uyghur

data class MorphAnalysis(
    val original: String,
    val stemArabic: String,
    val stemLatin: String,
    val parts: List<MorphemePart>,
    val candidateLemmas: List<String>,
)

data class InflectionForm(
    val labelKey: String,
    val arabic: String,
    val latin: String,
    val parts: List<MorphemePart>,
)

data class InflectionSection(
    val titleKey: String,
    val forms: List<InflectionForm>,
)

data class InflectionTable(
    val lemmaArabic: String,
    val lemmaLatin: String,
    val pos: String,
    val isIrregular: Boolean,
    val sections: List<InflectionSection>,
)

/**
 * Linguistically verified Uyghur agglutinative morphology analyzer and paradigm generator.
 *
 * - Supports suffix peeling (nominal case/possessive/plural + verbal person/tense/negation/participle)
 *   plus irregular pronoun & stem resolution so inflected queries hit their dictionary lemma.
 * - Generates verified declension/conjugation tables with exact vowel harmony, consonant voicing
 *   assimilation, polysyllabic final open-vowel raising (ا/ە -> ى), and explicit irregular overrides.
 * - Returns `null` for non-inflecting categories (particles, interjections, phrases, idioms, glosses).
 */
object UyghurMorphology {

    private val BACK_VOWELS = setOf('\u0627', '\u0648', '\u06C7') // ا و ۇ
    private val FRONT_VOWELS = setOf('\u06D5', '\u06C6', '\u06C8') // ە ۆ ۈ
    private val NEUTRAL_VOWELS = setOf('\u06D0', '\u0649') // ې ى
    private val ALL_VOWELS = BACK_VOWELS + FRONT_VOWELS + NEUTRAL_VOWELS
    private val ROUNDED_BACK = setOf('\u0648', '\u06C7') // و ۇ
    private val ROUNDED_FRONT = setOf('\u06C6', '\u06C8') // ۆ ۈ
    private val UVULARS = setOf('\u0642', '\u063A', '\u062E') // ق غ خ
    private val VELARS = setOf('\u0643', '\u06AF') // ك گ
    private val VOICELESS = setOf(
        '\u067E', '\u062A', '\u0686', '\u062E', '\u0633',
        '\u0634', '\u0641', '\u0642', '\u0643', '\u06BE',
    ) // پ ت چ خ س ش ف ق ك ھ

    private data class SuffixRule(
        val arabic: String,
        val role: MorphemeRole,
        val tagId: String,
    )

    // Ordered longest-first inside each morphological layer
    private val CASE_SUFFIXES = listOf(
        SuffixRule("غىچە", MorphemeRole.CASE, "case_lim"),
        SuffixRule("گىچە", MorphemeRole.CASE, "case_lim"),
        SuffixRule("قىچە", MorphemeRole.CASE, "case_lim"),
        SuffixRule("كىچە", MorphemeRole.CASE, "case_lim"),
        SuffixRule("دىكى", MorphemeRole.CASE, "case_locqual"),
        SuffixRule("تىكى", MorphemeRole.CASE, "case_locqual"),
        SuffixRule("نىڭ", MorphemeRole.CASE, "case_gen"),
        SuffixRule("دىن", MorphemeRole.CASE, "case_abl"),
        SuffixRule("تىن", MorphemeRole.CASE, "case_abl"),
        SuffixRule("دەك", MorphemeRole.CASE, "case_sim"),
        SuffixRule("تەك", MorphemeRole.CASE, "case_sim"),
        SuffixRule("نى", MorphemeRole.CASE, "case_acc"),
        SuffixRule("غا", MorphemeRole.CASE, "case_dat"),
        SuffixRule("گە", MorphemeRole.CASE, "case_dat"),
        SuffixRule("قا", MorphemeRole.CASE, "case_dat"),
        SuffixRule("كە", MorphemeRole.CASE, "case_dat"),
        SuffixRule("دا", MorphemeRole.CASE, "case_loc"),
        SuffixRule("دە", MorphemeRole.CASE, "case_loc"),
        SuffixRule("تا", MorphemeRole.CASE, "case_loc"),
        SuffixRule("تە", MorphemeRole.CASE, "case_loc"),
    )

    private val POSS_SUFFIXES = listOf(
        SuffixRule("ىڭلار", MorphemeRole.POSSESSIVE, "poss_2pl"),
        SuffixRule("ڭلار", MorphemeRole.POSSESSIVE, "poss_2pl"),
        SuffixRule("ىمىز", MorphemeRole.POSSESSIVE, "poss_1pl"),
        SuffixRule("ۇمىز", MorphemeRole.POSSESSIVE, "poss_1pl"),
        SuffixRule("ۈمىز", MorphemeRole.POSSESSIVE, "poss_1pl"),
        SuffixRule("مىز", MorphemeRole.POSSESSIVE, "poss_1pl"),
        SuffixRule("ىم", MorphemeRole.POSSESSIVE, "poss_1sg"),
        SuffixRule("ۇم", MorphemeRole.POSSESSIVE, "poss_1sg"),
        SuffixRule("ۈم", MorphemeRole.POSSESSIVE, "poss_1sg"),
        SuffixRule("ىڭ", MorphemeRole.POSSESSIVE, "poss_2sg"),
        SuffixRule("ۇڭ", MorphemeRole.POSSESSIVE, "poss_2sg"),
        SuffixRule("ۈڭ", MorphemeRole.POSSESSIVE, "poss_2sg"),
        SuffixRule("سى", MorphemeRole.POSSESSIVE, "poss_3"),
        SuffixRule("ى", MorphemeRole.POSSESSIVE, "poss_3"),
        SuffixRule("م", MorphemeRole.POSSESSIVE, "poss_1sg"),
        SuffixRule("ڭ", MorphemeRole.POSSESSIVE, "poss_2sg"),
    )

    private val PLURAL_SUFFIXES = listOf(
        SuffixRule("لار", MorphemeRole.PLURAL, "plural"),
        SuffixRule("لەر", MorphemeRole.PLURAL, "plural"),
    )

    private val VERB_PERSON_SUFFIXES = listOf(
        SuffixRule("مەن", MorphemeRole.PERSON, "pers_1sg"),
        SuffixRule("سەن", MorphemeRole.PERSON, "pers_2sg"),
        SuffixRule("مىز", MorphemeRole.PERSON, "pers_1pl"),
        SuffixRule("دۇ", MorphemeRole.PERSON, "pers_3"),
        SuffixRule("ۇق", MorphemeRole.PERSON, "pers_1pl"),
        SuffixRule("ۈك", MorphemeRole.PERSON, "pers_1pl"),
        SuffixRule("ق", MorphemeRole.PERSON, "pers_1pl"),
        SuffixRule("ك", MorphemeRole.PERSON, "pers_1pl"),
        SuffixRule("م", MorphemeRole.PERSON, "pers_1sg"),
        SuffixRule("ڭ", MorphemeRole.PERSON, "pers_2sg"),
    )

    private val VERB_TENSE_SUFFIXES = listOf(
        SuffixRule("ىۋاتى", MorphemeRole.TENSE, "tense_cont"),
        SuffixRule("ۇۋاتى", MorphemeRole.TENSE, "tense_cont"),
        SuffixRule("ۈۋاتى", MorphemeRole.TENSE, "tense_cont"),
        SuffixRule("ۋاتى", MorphemeRole.TENSE, "tense_cont"),
        SuffixRule("غان", MorphemeRole.PARTICIPLE, "part_past"),
        SuffixRule("گەن", MorphemeRole.PARTICIPLE, "part_past"),
        SuffixRule("قان", MorphemeRole.PARTICIPLE, "part_past"),
        SuffixRule("كەن", MorphemeRole.PARTICIPLE, "part_past"),
        SuffixRule("دى", MorphemeRole.TENSE, "tense_past"),
        SuffixRule("تى", MorphemeRole.TENSE, "tense_past"),
        SuffixRule("دۇ", MorphemeRole.TENSE, "tense_past"),
        SuffixRule("دۈ", MorphemeRole.TENSE, "tense_past"),
        SuffixRule("تۇ", MorphemeRole.TENSE, "tense_past"),
        SuffixRule("تۈ", MorphemeRole.TENSE, "tense_past"),
        SuffixRule("ىش", MorphemeRole.DERIVATIONAL, "verbal_noun"),
        SuffixRule("ۇش", MorphemeRole.DERIVATIONAL, "verbal_noun"),
        SuffixRule("ۈش", MorphemeRole.DERIVATIONAL, "verbal_noun"),
        SuffixRule("ش", MorphemeRole.DERIVATIONAL, "verbal_noun"),
        SuffixRule("ى", MorphemeRole.TENSE, "tense_pres"),
        SuffixRule("ا", MorphemeRole.TENSE, "tense_pres"),
        SuffixRule("ە", MorphemeRole.TENSE, "tense_pres"),
        SuffixRule("ي", MorphemeRole.TENSE, "tense_pres"),
    )

    // Irregular surface word -> exact lemma & parts
    private val IRREGULAR_LOOKUP: Map<String, MorphAnalysis> = mapOf(
        "مېنىڭ" to ir("مېنىڭ", "مېن", "نىڭ", MorphemeRole.CASE, "case_gen", "مەن"),
        "ماڭا" to ir("ماڭا", "م", "اڭا", MorphemeRole.CASE, "case_dat", "مەن"),
        "مېنى" to ir("مېنى", "مېن", "ى", MorphemeRole.CASE, "case_acc", "مەن"),
        "سېنىڭ" to ir("سېنىڭ", "سېن", "نىڭ", MorphemeRole.CASE, "case_gen", "سەن"),
        "ساڭا" to ir("ساڭا", "س", "اڭا", MorphemeRole.CASE, "case_dat", "سەن"),
        "سېنى" to ir("سېنى", "سېن", "ى", MorphemeRole.CASE, "case_acc", "سەن"),
        "ئۇنىڭ" to ir("ئۇنىڭ", "ئۇ", "نىڭ", MorphemeRole.CASE, "case_gen", "ئۇ"),
        "ئۇنىڭغا" to ir("ئۇنىڭغا", "ئۇ", "نىڭغا", MorphemeRole.CASE, "case_dat", "ئۇ"),
        "ئۇنى" to ir("ئۇنى", "ئۇ", "نى", MorphemeRole.CASE, "case_acc", "ئۇ"),
        "بۇنىڭ" to ir("بۇنىڭ", "بۇ", "نىڭ", MorphemeRole.CASE, "case_gen", "بۇ"),
        "بۇنىڭغا" to ir("بۇنىڭغا", "بۇ", "نىڭغا", MorphemeRole.CASE, "case_dat", "بۇ"),
        "بۇنى" to ir("بۇنى", "بۇ", "نى", MorphemeRole.CASE, "case_acc", "بۇ"),
        "شۇنىڭ" to ir("شۇنىڭ", "شۇ", "نىڭ", MorphemeRole.CASE, "case_gen", "شۇ"),
        "شۇنى" to ir("شۇنى", "شۇ", "نى", MorphemeRole.CASE, "case_acc", "شۇ"),
        "سۈيى" to ir("سۈيى", "سۈي", "ى", MorphemeRole.POSSESSIVE, "poss_3", "سۇ"),
        "سۇيۇم" to ir("سۇيۇم", "سۇ", "يۇم", MorphemeRole.POSSESSIVE, "poss_1sg", "سۇ"),
        "سۇيۇڭ" to ir("سۇيۇڭ", "سۇ", "يۇڭ", MorphemeRole.POSSESSIVE, "poss_2sg", "سۇ"),
        "بېشى" to ir("بېشى", "بېش", "ى", MorphemeRole.POSSESSIVE, "poss_3", "باش"),
        "ئېتى" to ir("ئېتى", "ئېت", "ى", MorphemeRole.POSSESSIVE, "poss_3", "ئات"),
        "تېشى" to ir("تېشى", "تېش", "ى", MorphemeRole.POSSESSIVE, "poss_3", "تاش"),
        "خېتى" to ir("خېتى", "خېت", "ى", MorphemeRole.POSSESSIVE, "poss_3", "خەت"),
        "يېرى" to ir("يېرى", "يېر", "ى", MorphemeRole.POSSESSIVE, "poss_3", "يەر"),
        "ۋاقتى" to ir("ۋاقتى", "ۋاقت", "ى", MorphemeRole.POSSESSIVE, "poss_3", "ۋاقىت"),
        "بېرىمەن" to MorphAnalysis(
            "بېرىمەن", "بېر", "bér",
            listOf(mp("بېر", MorphemeRole.STEM, "stem"), mp("ى", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("بەرمەك"),
        ),
        "كېلىمەن" to MorphAnalysis(
            "كېلىمەن", "كېل", "kél",
            listOf(mp("كېل", MorphemeRole.STEM, "stem"), mp("ى", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("كەلمەك"),
        ),
        "كېتىمەن" to MorphAnalysis(
            "كېتىمەن", "كېت", "két",
            listOf(mp("كېت", MorphemeRole.STEM, "stem"), mp("ى", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("كەتمەك"),
        ),
        "دەيمەن" to MorphAnalysis(
            "دەيمەن", "دە", "de",
            listOf(mp("دە", MorphemeRole.STEM, "stem"), mp("ي", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("دېمەك"),
        ),
        "يەيمەن" to MorphAnalysis(
            "يەيمەن", "يە", "ye",
            listOf(mp("يە", MorphemeRole.STEM, "stem"), mp("ي", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("يېمەك"),
        ),
    )

    private fun mp(arabic: String, role: MorphemeRole, tagId: String): MorphemePart {
        val lat = UyghurScriptConverter.arabicToLatin(arabic)
        val formattedLat = if (role == MorphemeRole.STEM) lat else "-$lat"
        return MorphemePart(arabic, formattedLat, role, tagId)
    }

    private fun ir(
        orig: String,
        stem: String,
        sfx: String,
        role: MorphemeRole,
        tagId: String,
        lemma: String,
    ) = MorphAnalysis(
        original = orig,
        stemArabic = stem,
        stemLatin = UyghurScriptConverter.arabicToLatin(stem),
        parts = listOf(mp(stem, MorphemeRole.STEM, "stem"), mp(sfx, role, tagId)),
        candidateLemmas = listOf(lemma),
    )

    private fun cleanToken(raw: String): String {
        val trimmed = raw.trim().trim('،', ',', '؛', ';', '؟', '?', '.', '!', '(', ')', '«', '»', '"', '\'')
        if (trimmed.isEmpty()) return ""
        val ar = if (UyghurScriptConverter.detectScript(trimmed) == DetectedScript.UYGHUR_LATIN) {
            UyghurScriptConverter.latinToArabic(trimmed)
        } else {
            UyghurScriptConverter.normalizeArabic(trimmed)
        }
        return ar.trim()
    }

    /**
     * Analyzes a single Uyghur token (Arabic or ULY) into stem + grammatical suffixes,
     * returning candidate base lemmas for dictionary lookup.
     */
    fun analyze(rawWord: String): List<MorphAnalysis> {
        val word = cleanToken(rawWord)
        if (word.length < 2 || word.contains(' ')) return emptyList()

        val results = mutableListOf<MorphAnalysis>()
        IRREGULAR_LOOKUP[word]?.let { results.add(it) }

        // 1. Nominal chain peel: [Case] <- [Possessive] <- [Plural]
        tryPeelNominal(word)?.let { results.add(it) }

        // 2. Verbal chain peel: [Person] <- [Tense/Participle/VerbalNoun] <- [Negation]
        tryPeelVerbal(word)?.let { results.add(it) }

        return results
    }

    private fun tryPeelNominal(word: String): MorphAnalysis? {
        var cur = word
        val suffixes = mutableListOf<MorphemePart>()

        // Layer 3: Case
        val caseHit = CASE_SUFFIXES.firstOrNull { cur.endsWith(it.arabic) && cur.length - it.arabic.length >= 2 }
        if (caseHit != null) {
            suffixes.add(0, mp(caseHit.arabic, caseHit.role, caseHit.tagId))
            cur = cur.removeSuffix(caseHit.arabic)
        }

        // Layer 2: Possessive
        val possHit = POSS_SUFFIXES.firstOrNull { cur.endsWith(it.arabic) && cur.length - it.arabic.length >= 2 }
        if (possHit != null) {
            suffixes.add(0, mp(possHit.arabic, possHit.role, possHit.tagId))
            cur = cur.removeSuffix(possHit.arabic)
        }

        // Layer 1: Plural (note: handle raised لىر before possessive, e.g. مەكتەپلىرىمىز)
        val plHit = PLURAL_SUFFIXES.firstOrNull { cur.endsWith(it.arabic) && cur.length - it.arabic.length >= 2 }
        if (plHit != null) {
            suffixes.add(0, mp(plHit.arabic, plHit.role, plHit.tagId))
            cur = cur.removeSuffix(plHit.arabic)
        } else if (possHit != null && cur.endsWith("لىر") && cur.length - 3 >= 2) {
            suffixes.add(0, mp("لىر", MorphemeRole.PLURAL, "plural"))
            cur = cur.removeSuffix("لىر")
        } else if (possHit != null && cur.endsWith("لار") && cur.length - 3 >= 2) {
            suffixes.add(0, mp("لار", MorphemeRole.PLURAL, "plural"))
            cur = cur.removeSuffix("لار")
        }

        if (suffixes.isEmpty() || cur.length < 2) return null

        val lemmas = buildStemCandidates(cur, isVerb = false)
        val parts = listOf(mp(cur, MorphemeRole.STEM, "stem")) + suffixes
        return MorphAnalysis(
            original = word,
            stemArabic = cur,
            stemLatin = UyghurScriptConverter.arabicToLatin(cur),
            parts = parts,
            candidateLemmas = lemmas,
        )
    }

    private fun tryPeelVerbal(word: String): MorphAnalysis? {
        var cur = word
        val suffixes = mutableListOf<MorphemePart>()

        // Layer 3: Person ending
        val persHit = VERB_PERSON_SUFFIXES.firstOrNull { cur.endsWith(it.arabic) && cur.length - it.arabic.length >= 2 }
        if (persHit != null) {
            suffixes.add(0, mp(persHit.arabic, persHit.role, persHit.tagId))
            cur = cur.removeSuffix(persHit.arabic)
        }

        // Layer 2: Tense / Participle / Verbal noun
        val tenseHit = VERB_TENSE_SUFFIXES.firstOrNull { cur.endsWith(it.arabic) && cur.length - it.arabic.length >= 2 }
        if (tenseHit != null) {
            suffixes.add(0, mp(tenseHit.arabic, tenseHit.role, tenseHit.tagId))
            cur = cur.removeSuffix(tenseHit.arabic)
        } else {
            return null // Without a verbal tense/participle marker, avoid noisy nominal->verb guesses
        }

        // Layer 1: Negation (-ما/-مە/-مى)
        for (neg in listOf("ما", "مە", "مى")) {
            if (cur.endsWith(neg) && cur.length - neg.length >= 2) {
                suffixes.add(0, mp(neg, MorphemeRole.NEGATION, "neg"))
                cur = cur.removeSuffix(neg)
                break
            }
        }

        if (cur.length < 2) return null
        val lemmas = buildStemCandidates(cur, isVerb = true)
        val parts = listOf(mp(cur, MorphemeRole.STEM, "stem")) + suffixes
        return MorphAnalysis(
            original = word,
            stemArabic = cur,
            stemLatin = UyghurScriptConverter.arabicToLatin(cur),
            parts = parts,
            candidateLemmas = lemmas,
        )
    }

    private fun buildStemCandidates(stem: String, isVerb: Boolean): List<String> {
        val cands = LinkedHashSet<String>()
        if (isVerb) {
            cands.add(stem + "ماق")
            cands.add(stem + "مەك")
            // Reverse monosyllabic umlaut: بېر -> بەر, كېل -> كەل, كېت -> كەت
            if (stem.contains('ې')) {
                val loweredA = stem.replaceFirst('ې', 'ا')
                val loweredE = stem.replaceFirst('ې', 'ە')
                cands.add(loweredE + "مەك")
                cands.add(loweredA + "ماق")
            }
        } else {
            cands.add(stem)
            // Reverse polysyllabic vowel raising: ئالمى -> ئالما, ئائىلى -> ئائىلە
            if (stem.endsWith('ى') && stem.length >= 3) {
                val base = stem.dropLast(1)
                cands.add(base + "ا")
                cands.add(base + "ە")
            }
            // Reverse monosyllabic umlaut before possessive: بېش -> باش, خېت -> خەت
            if (stem.contains('ې')) {
                cands.add(stem.replaceFirst('ې', 'ا'))
                cands.add(stem.replaceFirst('ې', 'ە'))
            }
        }
        return cands.toList()
    }

    // ==================== VOWEL HARMONY & VERIFIED PARADIGMS ====================

    private fun isBackHarmony(word: String): Boolean {
        for (ch in word.reversed()) {
            when {
                ch in BACK_VOWELS -> return true
                ch in FRONT_VOWELS -> return false
                ch in UVULARS -> return true
                ch in VELARS -> return false
            }
        }
        return false
    }

    private fun lastVowel(word: String): Char? = word.reversed().firstOrNull { it in ALL_VOWELS }
    private fun endsWithVowel(word: String): Boolean = word.isNotEmpty() && word.last() in ALL_VOWELS
    private fun endsWithVoiceless(word: String): Boolean = word.isNotEmpty() && word.last() in VOICELESS

    private fun vowelCount(word: String): Int = word.count { it in ALL_VOWELS }

    /**
     * Raises final open vowel (ا/ە -> ى) on polysyllabic stems when a suffix is attached,
     * e.g., بالا -> بالى + لار = بالىلار, ئالما -> ئالمى + لار = ئالمىلار, ئائىلە -> ئائىلى + لەر = ئائىلىلەر.
     */
    private fun raiseFinalOpenVowel(stem: String): String {
        if (vowelCount(stem) >= 2 && (stem.endsWith('\u0627') || stem.endsWith('\u06D5'))) {
            return stem.dropLast(1) + '\u0649'
        }
        return stem
    }

    private fun possessiveVowel(stem: String, back: Boolean): String {
        val lv = lastVowel(stem)
        return when {
            lv in ROUNDED_BACK -> "ۇ"
            lv in ROUNDED_FRONT -> "ۈ"
            else -> "ى"
        }
    }

    private fun makeForm(labelKey: String, stem: String, vararg suffixes: Pair<String, Pair<MorphemeRole, String>>): InflectionForm {
        val parts = mutableListOf(mp(stem, MorphemeRole.STEM, "stem"))
        val fullAr = StringBuilder(stem)
        for ((sfxAr, meta) in suffixes) {
            if (sfxAr.isNotEmpty()) {
                parts.add(mp(sfxAr, meta.first, meta.second))
                fullAr.append(sfxAr)
            }
        }
        val arStr = fullAr.toString()
        return InflectionForm(
            labelKey = labelKey,
            arabic = arStr,
            latin = UyghurScriptConverter.arabicToLatin(arStr),
            parts = parts,
        )
    }

    // Verified irregular pronoun declensions
    private fun pronounTable(ug: String): InflectionTable? {
        val forms: List<InflectionForm> = when (ug) {
            "مەن" -> listOf(
                makeForm("nom", "مەن"),
                makeForm("gen", "مېن", "ىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "مېن", "ى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "م", "اڭا" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "مەن", "دە" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "مەن", "دىن" to (MorphemeRole.CASE to "case_abl")),
            )
            "سەن" -> listOf(
                makeForm("nom", "سەن"),
                makeForm("gen", "سېن", "ىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "سېن", "ى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "س", "اڭا" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "سەن", "دە" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "سەن", "دىن" to (MorphemeRole.CASE to "case_abl")),
            )
            "ئۇ" -> listOf(
                makeForm("nom", "ئۇ"),
                makeForm("gen", "ئۇ", "نىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "ئۇ", "نى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "ئۇنىڭ", "غا" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "ئۇ", "نىڭدا" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "ئۇ", "نىڭدىن" to (MorphemeRole.CASE to "case_abl")),
            )
            "بىز" -> listOf(
                makeForm("nom", "بىز"),
                makeForm("gen", "بىز", "نىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "بىز", "نى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "بىز", "گە" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "بىز", "دە" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "بىز", "دىن" to (MorphemeRole.CASE to "case_abl")),
            )
            "سىز" -> listOf(
                makeForm("nom", "سىز"),
                makeForm("gen", "سىز", "نىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "سىز", "نى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "سىز", "گە" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "سىز", "دە" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "سىز", "دىن" to (MorphemeRole.CASE to "case_abl")),
            )
            "سىلەر" -> listOf(
                makeForm("nom", "سىلەر"),
                makeForm("gen", "سىلەر", "نىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "سىلەر", "نى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "سىلەر", "گە" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "سىلەر", "دە" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "سىلەر", "دىن" to (MorphemeRole.CASE to "case_abl")),
            )
            "ئۇلار" -> listOf(
                makeForm("nom", "ئۇلار"),
                makeForm("gen", "ئۇلار", "نىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "ئۇلار", "نى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "ئۇلار", "غا" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "ئۇلار", "دا" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "ئۇلار", "دىن" to (MorphemeRole.CASE to "case_abl")),
            )
            "بۇ" -> listOf(
                makeForm("nom", "بۇ"),
                makeForm("gen", "بۇ", "نىڭ" to (MorphemeRole.CASE to "case_gen")),
                makeForm("acc", "بۇ", "نى" to (MorphemeRole.CASE to "case_acc")),
                makeForm("dat", "بۇنىڭ", "غا" to (MorphemeRole.CASE to "case_dat")),
                makeForm("loc", "بۇنىڭ", "دا" to (MorphemeRole.CASE to "case_loc")),
                makeForm("abl", "بۇنىڭ", "دىن" to (MorphemeRole.CASE to "case_abl")),
            )
            else -> return null
        }
        return InflectionTable(
            lemmaArabic = ug,
            lemmaLatin = UyghurScriptConverter.arabicToLatin(ug),
            pos = "pronoun",
            isIrregular = ug in setOf("مەن", "سەن", "ئۇ", "بۇ"),
            sections = listOf(InflectionSection("cases", forms)),
        )
    }

    // Verified irregular nouns (stem alternations in possessive)
    private val IRREGULAR_POSS_STEMS: Map<String, Triple<String, String, String>> = mapOf(
        // lemma -> (1sg, 2sg, 3sg)
        "سۇ" to Triple("سۇيۇم", "سۇيۇڭ", "سۈيى"),
        "باش" to Triple("بېشىم", "بېشىڭ", "بېشى"),
        "ئات" to Triple("ئېتىم", "ئېتىڭ", "ئېتى"),
        "تاش" to Triple("تېشىم", "تېشىڭ", "تېشى"),
        "خەت" to Triple("خېتىم", "خېتىڭ", "خېتى"),
        "يەر" to Triple("يېرىم", "يېرىڭ", "يېرى"),
        "ۋاقىت" to Triple("ۋاقتىم", "ۋاقتىڭ", "ۋاقتى"),
    )

    // Verified irregular verbs: lemma -> (presStem, pastStem, negStem, isBack, contBase)
    private data class VerbStems(
        val pres: String,
        val past: String,
        val neg: String,
        val back: Boolean,
        val contBase: String? = null,
    )
    private val IRREGULAR_VERBS: Map<String, VerbStems> = mapOf(
        "دېمەك" to VerbStems("دەي", "دې", "دېمەي", false, contBase = "دە"),
        "يېمەك" to VerbStems("يەي", "يې", "يېمەي", false, contBase = "يە"),
        "بەرمەك" to VerbStems("بېر", "بەر", "بەرمەي", false),
        "كەلمەك" to VerbStems("كېل", "كەل", "كەلمەي", false),
        "كەتمەك" to VerbStems("كېت", "كەت", "كەتمەي", false),
        "ئالماق" to VerbStems("ئال", "ئال", "ئالماي", true, contBase = "ئېلى"),
        "بارماق" to VerbStems("بار", "بار", "بارماي", true, contBase = "بېرى"),
        "ئوقۇماق" to VerbStems("ئوقۇي", "ئوقۇ", "ئوقۇماي", true, contBase = "ئوقۇ"),
        "بولماق" to VerbStems("بول", "بول", "بولماي", true),
        "قىلماق" to VerbStems("قىل", "قىل", "قىلماي", true),
    )

    /**
     * Generates a linguistically verified inflection paradigm for a single Uyghur lemma,
     * or returns `null` for non-inflecting categories (phrases, idioms, particles, etc.).
     */
    fun generateParadigm(rawUg: String, pos: String): InflectionTable? {
        val ug = UyghurScriptConverter.normalizeArabic(rawUg).trim()
        if (ug.isEmpty() || ug.contains(' ') || ug.contains('،') || ug.contains('(')) return null
        if (pos in setOf("particle", "interjection", "onomatopoeia", "phrase", "idiom", "proverb", "gloss")) {
            return null
        }

        if (pos == "pronoun") {
            return pronounTable(ug)
        }

        // Verbs
        if (pos == "verb" || ((ug.endsWith("ماق") || ug.endsWith("مەك")) && ug.length >= 4)) {
            return buildVerbTable(ug)
        }

        // Nominals (nouns / adjectives)
        if (pos == "noun" || pos == "adj" || pos.isEmpty()) {
            return buildNominalTable(ug)
        }
        return null
    }

    private fun buildNominalTable(ug: String): InflectionTable {
        val back = isBackHarmony(ug)
        val vl = endsWithVoiceless(ug)
        val raisedStem = raiseFinalOpenVowel(ug)
        val plSfx = if (back) "لار" else "لەر"
        val datHard = vl || ug.endsWith('\u063A') || ug.endsWith('\u06AF') // غ or گ
        val datSfx = when {
            back && datHard -> "قا"
            back -> "غا"
            datHard -> "كە"
            else -> "گە"
        }
        val locSfx = when {
            back && vl -> "تا"
            back -> "دا"
            vl -> "تە"
            else -> "دە"
        }
        val ablSfx = if (vl) "تىن" else "دىن"

        val cases = listOf(
            makeForm("nom", ug),
            makeForm("gen", ug, "نىڭ" to (MorphemeRole.CASE to "case_gen")),
            makeForm("acc", ug, "نى" to (MorphemeRole.CASE to "case_acc")),
            makeForm("dat", ug, datSfx to (MorphemeRole.CASE to "case_dat")),
            makeForm("loc", ug, locSfx to (MorphemeRole.CASE to "case_loc")),
            makeForm("abl", ug, ablSfx to (MorphemeRole.CASE to "case_abl")),
        )

        val plLoc = if (back) "دا" else "دە"
        val pluralForms = listOf(
            makeForm("plural", raisedStem, plSfx to (MorphemeRole.PLURAL to "plural")),
            makeForm("pl_gen", raisedStem, plSfx to (MorphemeRole.PLURAL to "plural"), "نىڭ" to (MorphemeRole.CASE to "case_gen")),
            makeForm("pl_loc", raisedStem, plSfx to (MorphemeRole.PLURAL to "plural"), plLoc to (MorphemeRole.CASE to "case_loc")),
        )

        val irr = IRREGULAR_POSS_STEMS[ug]
        val possForms = if (irr != null) {
            listOf(
                InflectionForm(
                    "poss_1sg", irr.first, UyghurScriptConverter.arabicToLatin(irr.first),
                    listOf(mp(irr.first.dropLast(2), MorphemeRole.STEM, "stem"), mp(irr.first.takeLast(2), MorphemeRole.POSSESSIVE, "poss_1sg")),
                ),
                InflectionForm(
                    "poss_2sg", irr.second, UyghurScriptConverter.arabicToLatin(irr.second),
                    listOf(mp(irr.second.dropLast(2), MorphemeRole.STEM, "stem"), mp(irr.second.takeLast(2), MorphemeRole.POSSESSIVE, "poss_2sg")),
                ),
                InflectionForm(
                    "poss_3", irr.third, UyghurScriptConverter.arabicToLatin(irr.third),
                    listOf(mp(irr.third.dropLast(1), MorphemeRole.STEM, "stem"), mp(irr.third.takeLast(1), MorphemeRole.POSSESSIVE, "poss_3")),
                ),
            )
        } else {
            val endsV = endsWithVowel(ug)
            val pv = possessiveVowel(ug, back)
            val p1 = if (endsV) "م" else "${pv}م"
            val p2 = if (endsV) "ڭ" else "${pv}ڭ"
            val p3 = if (endsV) "سى" else "ى"
            val p1pl = if (endsV) "مىز" else "${pv}مىز"
            val pStem = if (endsV) raisedStem else ug
            listOf(
                makeForm("poss_1sg", pStem, p1 to (MorphemeRole.POSSESSIVE to "poss_1sg")),
                makeForm("poss_2sg", pStem, p2 to (MorphemeRole.POSSESSIVE to "poss_2sg")),
                makeForm("poss_3", pStem, p3 to (MorphemeRole.POSSESSIVE to "poss_3")),
                makeForm("poss_1pl", pStem, p1pl to (MorphemeRole.POSSESSIVE to "poss_1pl")),
            )
        }

        return InflectionTable(
            lemmaArabic = ug,
            lemmaLatin = UyghurScriptConverter.arabicToLatin(ug),
            pos = "noun",
            isIrregular = irr != null,
            sections = listOf(
                InflectionSection("cases", cases),
                InflectionSection("plural", pluralForms),
                InflectionSection("possessive", possForms),
            ),
        )
    }

    private fun buildVerbTable(ug: String): InflectionTable? {
        if (!(ug.endsWith("ماق") || ug.endsWith("مەك"))) return null
        val irr = IRREGULAR_VERBS[ug]
        val baseStem = ug.dropLast(3)
        if (baseStem.isEmpty()) return null

        val back = irr?.back ?: ug.endsWith("ماق")
        val presBase = irr?.pres ?: baseStem
        val pastBase = irr?.past ?: baseStem
        val presVowel = when {
            irr != null && presBase.endsWith('ي') -> ""
            endsWithVowel(presBase) -> "ي"
            else -> "ى"
        }
        val pastCons = if (endsWithVoiceless(pastBase)) "ت" else "د"
        val pastLv = lastVowel(pastBase)
        val pastV12 = when {
            pastLv in ROUNDED_BACK -> "ۇ"
            pastLv in ROUNDED_FRONT -> "ۈ"
            else -> "ى"
        }
        val pastSfx12 = pastCons + pastV12
        val pastSfx3 = pastCons + "ى"
        val pastSfx1Pl = pastCons + (if (back) "ۇ" else "ۈ")
        val pastPlPerson = if (back) "ق" else "ك"
        val contStem: String
        val contSfx: String
        if (irr?.contBase != null) {
            contStem = irr.contBase
            contSfx = "ۋاتى"
        } else if (endsWithVowel(pastBase)) {
            contStem = pastBase
            contSfx = "ۋاتى"
        } else {
            val linkV = when {
                pastLv in ROUNDED_BACK -> "ۇ"
                pastLv in ROUNDED_FRONT -> "ۈ"
                else -> "ى"
            }
            contStem = presBase
            contSfx = linkV + "ۋاتى"
        }
        val partHard = endsWithVoiceless(pastBase) || pastBase.endsWith('\u063A') || pastBase.endsWith('\u06AF')
        val partSfx = when {
            back && partHard -> "قان"
            back -> "غان"
            partHard -> "كەن"
            else -> "گەن"
        }
        val negPres = irr?.neg ?: (pastBase + if (back) "ماي" else "مەي")
        val vnSfx = when {
            endsWithVowel(pastBase) -> "ش"
            lastVowel(pastBase) in ROUNDED_BACK -> "ۇش"
            lastVowel(pastBase) in ROUNDED_FRONT -> "ۈش"
            else -> "ىش"
        }

        val presForms = listOf(
            makeForm("v_pres_1sg", presBase, presVowel to (MorphemeRole.TENSE to "tense_pres"), "مەن" to (MorphemeRole.PERSON to "pers_1sg")),
            makeForm("v_pres_2sg", presBase, presVowel to (MorphemeRole.TENSE to "tense_pres"), "سەن" to (MorphemeRole.PERSON to "pers_2sg")),
            makeForm("v_pres_3", presBase, presVowel to (MorphemeRole.TENSE to "tense_pres"), "دۇ" to (MorphemeRole.PERSON to "pers_3")),
            makeForm("v_pres_1pl", presBase, presVowel to (MorphemeRole.TENSE to "tense_pres"), "مىز" to (MorphemeRole.PERSON to "pers_1pl")),
        )

        val pastForms = listOf(
            makeForm("v_past_1sg", pastBase, pastSfx12 to (MorphemeRole.TENSE to "tense_past"), "م" to (MorphemeRole.PERSON to "pers_1sg")),
            makeForm("v_past_2sg", pastBase, pastSfx12 to (MorphemeRole.TENSE to "tense_past"), "ڭ" to (MorphemeRole.PERSON to "pers_2sg")),
            makeForm("v_past_3", pastBase, pastSfx3 to (MorphemeRole.TENSE to "tense_past")),
            makeForm("v_past_1pl", pastBase, pastSfx1Pl to (MorphemeRole.TENSE to "tense_past"), pastPlPerson to (MorphemeRole.PERSON to "pers_1pl")),
        )

        val otherForms = listOf(
            makeForm("v_cont_1sg", contStem, contSfx to (MorphemeRole.TENSE to "tense_cont"), "مەن" to (MorphemeRole.PERSON to "pers_1sg")),
            makeForm("v_neg_1sg", negPres.dropLast(3), negPres.takeLast(3) to (MorphemeRole.NEGATION to "neg"), "مەن" to (MorphemeRole.PERSON to "pers_1sg")),
            makeForm("v_neg_past", pastBase, "مى" to (MorphemeRole.NEGATION to "neg"), "دى" to (MorphemeRole.TENSE to "tense_past"), "م" to (MorphemeRole.PERSON to "pers_1sg")),
            makeForm("v_part", pastBase, partSfx to (MorphemeRole.PARTICIPLE to "part_past")),
            makeForm("v_vn", pastBase, vnSfx to (MorphemeRole.DERIVATIONAL to "verbal_noun")),
        )

        return InflectionTable(
            lemmaArabic = ug,
            lemmaLatin = UyghurScriptConverter.arabicToLatin(ug),
            pos = "verb",
            isIrregular = irr != null,
            sections = listOf(
                InflectionSection("verb_present", presForms),
                InflectionSection("verb_past", pastForms),
                InflectionSection("verb_other", otherForms),
            ),
        )
    }
}
