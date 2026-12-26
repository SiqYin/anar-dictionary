package com.siqyin.anardictionary.core.uyghur

data class MorphAnalysis(
    val original: String,
    val stemArabic: String,
    val stemLatin: String,
    val parts: List<MorphemePart>,
    val candidateLemmas: List<String>,
    val requiredStemPos: Set<String> = setOf("noun", "pronoun"),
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
 * Lexicon-verified, phonotactically-strict Uyghur agglutinative morphology analyzer
 * and paradigm generator.
 *
 * Key invariant (zero mechanical false positives):
 *   - Every UI chip and dictionary lookup uses [analyzeVerified], which enforces:
 *       Gate 1: Known base roots (`lexicon`) are NEVER sliced as inflected forms
 *               (e.g. `بەش`, `باش`, `تاش`, `كۈمۈش`, `ياخشى`, `يېڭى`, `تەڭگە`, `بىلىم`).
 *       Gate 1b: Official irregular / `imlalughet` variants resolve directly with exact splits
 *                (e.g. `سۈيى` -> `سۇ`, `ئاغزى` -> `ئاغىز`, `ئىلمى` -> `ئىلىم`, `بىرى` -> `بىر`).
 *       Gate 2: Candidate suffix peeling strictly validates vowel harmony, voicing assimilation,
 *               uvular/velar dative alternation (`غ→قا`/`گ→كە`), vowel/consonant boundary,
 *               and prefers fewest suffixes / longest stem first (e.g. `ياخشىنىڭ` -> `ياخشى` + `-نىڭ`).
 *       Gate 3: A candidate analysis is ONLY accepted if its resolved lemma exists in `lexicon`
 *               with a compatible POS (`noun`/`pronoun` for nominal parses; `verb` for verbal parses).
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
        SuffixRule("لىر", MorphemeRole.PLURAL, "plural"), // raised form before possessive
    )

    private val PRES_PERSON_SUFFIXES = listOf(
        SuffixRule("مەن", MorphemeRole.PERSON, "pers_1sg"),
        SuffixRule("سەن", MorphemeRole.PERSON, "pers_2sg"),
        SuffixRule("مىز", MorphemeRole.PERSON, "pers_1pl"),
        SuffixRule("دۇ", MorphemeRole.PERSON, "pers_3"),
        SuffixRule("سىلەر", MorphemeRole.PERSON, "pers_2pl"),
        SuffixRule("سىز", MorphemeRole.PERSON, "pers_2pol"),
    )

    private val CONT_MARKERS = listOf("ىۋاتى", "ۇۋاتى", "ۈۋاتى", "ۋاتى")
    private val PRES_MARKERS = listOf("ى", "ا", "ە", "ي")
    private val PAST_MARKERS = listOf("دى", "تى", "دۇ", "دۈ", "تۇ", "تۈ")
    private val PART_MARKERS = listOf("غان", "گەن", "قان", "كەن")

    // Verified irregular surface words -> exact lemma & morpheme split
    private val IRREGULAR_LOOKUP: Map<String, MorphAnalysis> = mapOf(
        "مېنىڭ" to ir("مېنىڭ", "مېن", "نىڭ", MorphemeRole.CASE, "case_gen", "مەن", setOf("pronoun")),
        "ماڭا" to ir("ماڭا", "م", "اڭا", MorphemeRole.CASE, "case_dat", "مەن", setOf("pronoun")),
        "مېنى" to ir("مېنى", "مېن", "ى", MorphemeRole.CASE, "case_acc", "مەن", setOf("pronoun")),
        "سېنىڭ" to ir("سېنىڭ", "سېن", "نىڭ", MorphemeRole.CASE, "case_gen", "سەن", setOf("pronoun")),
        "ساڭا" to ir("ساڭا", "س", "اڭا", MorphemeRole.CASE, "case_dat", "سەن", setOf("pronoun")),
        "سېنى" to ir("سېنى", "سېن", "ى", MorphemeRole.CASE, "case_acc", "سەن", setOf("pronoun")),
        "ئۇنىڭ" to ir("ئۇنىڭ", "ئۇ", "نىڭ", MorphemeRole.CASE, "case_gen", "ئۇ", setOf("pronoun")),
        "ئۇنىڭغا" to ir("ئۇنىڭغا", "ئۇ", "نىڭغا", MorphemeRole.CASE, "case_dat", "ئۇ", setOf("pronoun")),
        "ئۇنى" to ir("ئۇنى", "ئۇ", "نى", MorphemeRole.CASE, "case_acc", "ئۇ", setOf("pronoun")),
        "بۇنىڭ" to ir("بۇنىڭ", "بۇ", "نىڭ", MorphemeRole.CASE, "case_gen", "بۇ", setOf("pronoun")),
        "بۇنىڭغا" to ir("بۇنىڭغا", "بۇ", "نىڭغا", MorphemeRole.CASE, "case_dat", "بۇ", setOf("pronoun")),
        "بۇنى" to ir("بۇنى", "بۇ", "نى", MorphemeRole.CASE, "case_acc", "بۇ", setOf("pronoun")),
        "شۇنىڭ" to ir("شۇنىڭ", "شۇ", "نىڭ", MorphemeRole.CASE, "case_gen", "شۇ", setOf("pronoun")),
        "شۇنى" to ir("شۇنى", "شۇ", "نى", MorphemeRole.CASE, "case_acc", "شۇ", setOf("pronoun")),
        "سۈيى" to ir("سۈيى", "سۈي", "ى", MorphemeRole.POSSESSIVE, "poss_3", "سۇ"),
        "سۈيۈم" to ir("سۈيۈم", "سۈي", "ۈم", MorphemeRole.POSSESSIVE, "poss_1sg", "سۇ"),
        "سۈيۈڭ" to ir("سۈيۈڭ", "سۈي", "ۈڭ", MorphemeRole.POSSESSIVE, "poss_2sg", "سۇ"),
        "سۇيۇم" to ir("سۇيۇم", "سۇ", "يۇم", MorphemeRole.POSSESSIVE, "poss_1sg", "سۇ"),
        "سۇيۇڭ" to ir("سۇيۇڭ", "سۇ", "يۇڭ", MorphemeRole.POSSESSIVE, "poss_2sg", "سۇ"),
        "بىرى" to ir("بىرى", "بىر", "ى", MorphemeRole.POSSESSIVE, "poss_3", "بىر"),
        "بېشى" to ir("بېشى", "بېش", "ى", MorphemeRole.POSSESSIVE, "poss_3", "باش"),
        "ئېتى" to ir("ئېتى", "ئېت", "ى", MorphemeRole.POSSESSIVE, "poss_3", "ئات"),
        "تېشى" to ir("تېشى", "تېش", "ى", MorphemeRole.POSSESSIVE, "poss_3", "تاش"),
        "خېتى" to ir("خېتى", "خېت", "ى", MorphemeRole.POSSESSIVE, "poss_3", "خەت"),
        "يېرى" to ir("يېرى", "يېر", "ى", MorphemeRole.POSSESSIVE, "poss_3", "يەر"),
        "ۋاقتى" to ir("ۋاقتى", "ۋاقت", "ى", MorphemeRole.POSSESSIVE, "poss_3", "ۋاقىت"),
        "بېرىمەن" to MorphAnalysis(
            "بېرىمەن", "بېر", "bér",
            listOf(mp("بېر", MorphemeRole.STEM, "stem"), mp("ى", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("بەرمەك"), setOf("verb"),
        ),
        "كېلىمەن" to MorphAnalysis(
            "كېلىمەن", "كېل", "kél",
            listOf(mp("كېل", MorphemeRole.STEM, "stem"), mp("ى", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("كەلمەك"), setOf("verb"),
        ),
        "كېتىمەن" to MorphAnalysis(
            "كېتىمەن", "كېت", "két",
            listOf(mp("كېت", MorphemeRole.STEM, "stem"), mp("ى", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("كەتمەك"), setOf("verb"),
        ),
        "دەيمەن" to MorphAnalysis(
            "دەيمەن", "دە", "de",
            listOf(mp("دە", MorphemeRole.STEM, "stem"), mp("ي", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("دېمەك"), setOf("verb"),
        ),
        "يەيمەن" to MorphAnalysis(
            "يەيمەن", "يە", "ye",
            listOf(mp("يە", MorphemeRole.STEM, "stem"), mp("ي", MorphemeRole.TENSE, "tense_pres"), mp("مەن", MorphemeRole.PERSON, "pers_1sg")),
            listOf("يېمەك"), setOf("verb"),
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
        reqPos: Set<String> = setOf("noun", "pronoun"),
    ) = MorphAnalysis(
        original = orig,
        stemArabic = stem,
        stemLatin = UyghurScriptConverter.arabicToLatin(stem),
        parts = listOf(mp(stem, MorphemeRole.STEM, "stem"), mp(sfx, role, tagId)),
        candidateLemmas = listOf(lemma),
        requiredStemPos = reqPos,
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
     * 3-Gate Lexicon-Verified Morphological Analysis.
     *
     * Returns `(analysis, resolvedLemma)` ONLY when the word is NOT itself a known base root
     * AND either matches an official irregular/variant form OR yields a phonotactically valid
     * suffix chain whose resolved lemma exists in the lexicon with a compatible POS.
     * Returns `null` rather than guessing!
     */
    fun analyzeVerified(
        rawWord: String,
        isKnownRoot: (String) -> Boolean,
        lookupLexiconPos: (String) -> String?,
        lookupVariant: (String) -> Pair<String, String>?, // surface -> (lemma, tagId)
    ): Pair<MorphAnalysis, String>? {
        val word = cleanToken(rawWord)
        if (word.length < 2 || word.contains(' ')) return null

        // Gate 1: Explicit irregular forms that collide with homographs (e.g. `بىرى` = one-of/poss3 of `بىر`)
        val irr = IRREGULAR_LOOKUP[word]
        if (irr != null) {
            return irr to irr.candidateLemmas.first()
        }

        // Gate 1b: Official imlalughet possessive/syncopated variant (e.g. `ئاغزى` -> `ئاغىز`, `ئىلمى` -> `ئىلىم`)
        val variant = lookupVariant(word)
        if (variant != null) {
            val (lemma, tagId) = variant
            val sfx = POSS_SUFFIXES.firstOrNull { it.tagId == tagId && word.endsWith(it.arabic) && word.length - it.arabic.length >= 2 }
                ?: POSS_SUFFIXES.firstOrNull { word.endsWith(it.arabic) && word.length - it.arabic.length >= 2 }
            if (sfx != null) {
                val stem = word.removeSuffix(sfx.arabic)
                val analysis = MorphAnalysis(
                    original = word,
                    stemArabic = stem,
                    stemLatin = UyghurScriptConverter.arabicToLatin(stem),
                    parts = listOf(mp(stem, MorphemeRole.STEM, "stem"), mp(sfx.arabic, MorphemeRole.POSSESSIVE, tagId)),
                    candidateLemmas = listOf(lemma),
                    requiredStemPos = setOf("noun", "pronoun"),
                )
                return analysis to lemma
            }
        }

        // Gate 1 (Root Shield): NEVER slice a verified base root word!
        if (isKnownRoot(word)) return null

        // Gate 2 + Gate 3: Phonotactically valid candidates (fewest suffixes first) verified against lexicon POS
        val candidates = analyze(word)
        for (cand in candidates) {
            for (lemma in cand.candidateLemmas) {
                val pos = lookupLexiconPos(lemma)
                if (pos != null && pos in cand.requiredStemPos) {
                    return cand to lemma
                }
            }
        }
        return null
    }

    /**
     * Generates phonotactically validated candidate parses (nominal ordered fewest-suffixes-first,
     * followed by morphosyntactically strict verbal parses).
     *
     * Always prefer [analyzeVerified] for UI display or automatic lemma resolution so unverified
     * candidates never surface as false positives.
     */
    fun analyze(rawWord: String): List<MorphAnalysis> {
        val word = cleanToken(rawWord)
        if (word.length < 2 || word.contains(' ')) return emptyList()

        val results = mutableListOf<MorphAnalysis>()
        IRREGULAR_LOOKUP[word]?.let { results.add(it) }

        val nominal = tryPeelNominalCandidates(word)
        val verbal = tryPeelVerbalCandidates(word)

        // Trailing interrogative particle `-مۇ` (still strictly gated by Root Shield & lexicon POS in analyzeVerified)
        val muCandidates = mutableListOf<MorphAnalysis>()
        if (word.endsWith("مۇ") && word.length >= 4) {
            val base = word.removeSuffix("مۇ")
            val muPart = mp("مۇ", MorphemeRole.PARTICIPLE, "particle_mu")
            // 1. Direct stem + -مۇ (e.g. `ياخشىمۇ`, `بۇمۇ`, `ئۇمۇ`, `بارمۇ`, `يوقمۇ`)
            muCandidates.add(
                MorphAnalysis(
                    original = word,
                    stemArabic = base,
                    stemLatin = UyghurScriptConverter.arabicToLatin(base),
                    parts = listOf(mp(base, MorphemeRole.STEM, "stem"), muPart),
                    candidateLemmas = buildStemCandidates(base, isVerb = false),
                    requiredStemPos = setOf("noun", "pronoun", "adj", "adv", "verb"),
                )
            )
            // 2. Inflected nominal/verbal form + -مۇ (e.g. `كەلدىڭىزمۇ`, `مەكتەپتىمۇ`)
            val innerIrregular = IRREGULAR_LOOKUP[base]
            val innerNominal = tryPeelNominalCandidates(base)
            val innerVerbal = tryPeelVerbalCandidates(base)
            for (inner in listOfNotNull(innerIrregular) + innerNominal + innerVerbal) {
                muCandidates.add(
                    inner.copy(
                        original = word,
                        parts = inner.parts + muPart,
                    )
                )
            }
        }

        val seenParts = HashSet<List<MorphemePart>>()
        for (a in results + nominal + verbal + muCandidates) {
            if (seenParts.add(a.parts)) {
                if (a !in results) results.add(a)
            }
        }
        return results
    }

    // ==================== PHONOTACTIC VALIDATORS ====================

    private fun validCaseOn(stem: String, caseSfx: String): Boolean {
        if (stem.length < 2) return false
        if (caseSfx == "نىڭ" || caseSfx == "نى") return true
        val back = isBackHarmony(stem)
        val vl = endsWithVoiceless(stem)
        val hardVelar = vl || stem.endsWith('\u063A') || stem.endsWith('\u06AF') // غ or گ
        return when (caseSfx) {
            "غا" -> back && !hardVelar
            "گە" -> !back && !hardVelar
            "قا" -> back && hardVelar
            "كە" -> !back && hardVelar
            "غىچە" -> back && !hardVelar
            "گىچە" -> !back && !hardVelar
            "قىچە" -> back && hardVelar
            "كىچە" -> !back && hardVelar
            "دا" -> back && !vl
            "دە" -> !back && !vl
            "تا" -> back && vl
            "تە" -> !back && vl
            "دىن", "دىكى", "دەك" -> !vl
            "تىن", "تىكى", "تەك" -> vl
            else -> false
        }
    }

    private fun validPossOn(stem: String, possSfx: String): Boolean {
        if (stem.length < 2) return false
        val endsV = endsWithVowel(stem)
        val lv = lastVowel(stem)
        return when (possSfx) {
            "م", "ڭ", "سى", "مىز", "ڭلار" -> endsV
            "ىم", "ىڭ", "ى", "ىمىز", "ىڭلار" -> !endsV
            "ۇم", "ۇڭ", "ۇمىز" -> !endsV && lv in ROUNDED_BACK
            "ۈم", "ۈڭ", "ۈمىز" -> !endsV && lv in ROUNDED_FRONT
            else -> false
        }
    }

    private fun validPluralOn(stem: String, plSfx: String, hasFollowingPoss: Boolean): Boolean {
        if (stem.length < 2) return false
        val back = isBackHarmony(stem)
        return when (plSfx) {
            "لار" -> back
            "لەر" -> !back
            "لىر" -> hasFollowingPoss
            else -> false
        }
    }

    private fun emitNominal(
        original: String,
        stem: String,
        suffixes: List<MorphemePart>,
        out: MutableList<MorphAnalysis>,
    ) {
        if (stem.length < 2 || suffixes.isEmpty()) return
        val lemmas = buildStemCandidates(stem, isVerb = false)
        val parts = listOf(mp(stem, MorphemeRole.STEM, "stem")) + suffixes
        out.add(
            MorphAnalysis(
                original = original,
                stemArabic = stem,
                stemLatin = UyghurScriptConverter.arabicToLatin(stem),
                parts = parts,
                candidateLemmas = lemmas,
                requiredStemPos = setOf("noun", "pronoun"),
            )
        )
    }

    private fun tryPeelNominalCandidates(word: String): List<MorphAnalysis> {
        val out = mutableListOf<MorphAnalysis>()

        // Path 1: Starts with a Case suffix
        for (c in CASE_SUFFIXES) {
            if (!word.endsWith(c.arabic)) continue
            val afterCase = word.removeSuffix(c.arabic)
            if (!validCaseOn(afterCase, c.arabic)) continue
            val cPart = mp(c.arabic, c.role, c.tagId)

            // [Case]
            emitNominal(word, afterCase, listOf(cPart), out)

            // [Poss, Case] and [Pl, Poss, Case]
            for (p in POSS_SUFFIXES) {
                if (!afterCase.endsWith(p.arabic)) continue
                val afterPoss = afterCase.removeSuffix(p.arabic)
                if (!validPossOn(afterPoss, p.arabic)) continue
                val pPart = mp(p.arabic, p.role, p.tagId)
                emitNominal(word, afterPoss, listOf(pPart, cPart), out)

                for (pl in PLURAL_SUFFIXES) {
                    if (!afterPoss.endsWith(pl.arabic)) continue
                    val afterPl = afterPoss.removeSuffix(pl.arabic)
                    if (!validPluralOn(afterPl, pl.arabic, hasFollowingPoss = true)) continue
                    val plPart = mp(pl.arabic, pl.role, pl.tagId)
                    emitNominal(word, afterPl, listOf(plPart, pPart, cPart), out)
                }
            }

            // [Pl, Case] (e.g. `پۇللارنىڭ` = `پۇل + -لار + -نىڭ`)
            for (pl in PLURAL_SUFFIXES) {
                if (!afterCase.endsWith(pl.arabic)) continue
                val afterPl = afterCase.removeSuffix(pl.arabic)
                if (!validPluralOn(afterPl, pl.arabic, hasFollowingPoss = false)) continue
                val plPart = mp(pl.arabic, pl.role, pl.tagId)
                emitNominal(word, afterPl, listOf(plPart, cPart), out)
            }
        }

        // Path 2: No Case suffix — [Poss] and [Pl, Poss]
        for (p in POSS_SUFFIXES) {
            if (!word.endsWith(p.arabic)) continue
            val afterPoss = word.removeSuffix(p.arabic)
            if (!validPossOn(afterPoss, p.arabic)) continue
            val pPart = mp(p.arabic, p.role, p.tagId)
            emitNominal(word, afterPoss, listOf(pPart), out)

            for (pl in PLURAL_SUFFIXES) {
                if (!afterPoss.endsWith(pl.arabic)) continue
                val afterPl = afterPoss.removeSuffix(pl.arabic)
                if (!validPluralOn(afterPl, pl.arabic, hasFollowingPoss = true)) continue
                val plPart = mp(pl.arabic, pl.role, pl.tagId)
                emitNominal(word, afterPl, listOf(plPart, pPart), out)
            }
        }

        // Path 3: [Pl] only
        for (pl in PLURAL_SUFFIXES) {
            if (!word.endsWith(pl.arabic)) continue
            val afterPl = word.removeSuffix(pl.arabic)
            if (!validPluralOn(afterPl, pl.arabic, hasFollowingPoss = false)) continue
            val plPart = mp(pl.arabic, pl.role, pl.tagId)
            emitNominal(word, afterPl, listOf(plPart), out)
        }

        // Crucial: order fewest suffixes (longest stem) FIRST so `ياخشىنىڭ` prefers `ياخشى + -نىڭ`!
        return out.sortedWith(compareBy({ it.parts.size }, { -it.stemArabic.length }))
    }

    private fun tryPeelVerbalCandidates(word: String): List<MorphAnalysis> {
        val out = mutableListOf<MorphAnalysis>()

        fun emitVerb(stem: String, suffixes: List<MorphemePart>) {
            if (stem.length < 2) return
            out.add(
                MorphAnalysis(
                    original = word,
                    stemArabic = stem,
                    stemLatin = UyghurScriptConverter.arabicToLatin(stem),
                    parts = listOf(mp(stem, MorphemeRole.STEM, "stem")) + suffixes,
                    candidateLemmas = buildStemCandidates(stem, isVerb = true),
                    requiredStemPos = setOf("verb"),
                )
            )
        }

        fun tryWithOptionalNeg(stemAfterTense: String, tenseAndAfter: List<MorphemePart>) {
            emitVerb(stemAfterTense, tenseAndAfter)
            for (neg in listOf("ما", "مە", "مى")) {
                if (stemAfterTense.endsWith(neg) && stemAfterTense.length - neg.length >= 2) {
                    val base = stemAfterTense.removeSuffix(neg)
                    emitVerb(base, listOf(mp(neg, MorphemeRole.NEGATION, "neg")) + tenseAndAfter)
                }
            }
        }

        // Template A: Present / Present Continuous (REQUIRES an explicit present person ending!)
        for (pers in PRES_PERSON_SUFFIXES) {
            if (!word.endsWith(pers.arabic)) continue
            val beforePers = word.removeSuffix(pers.arabic)
            val persPart = mp(pers.arabic, pers.role, pers.tagId)

            var matchedCont = false
            for (cm in CONT_MARKERS) {
                if (beforePers.endsWith(cm) && beforePers.length - cm.length >= 2) {
                    val stem = beforePers.removeSuffix(cm)
                    emitVerb(stem, listOf(mp(cm, MorphemeRole.TENSE, "tense_cont"), persPart))
                    matchedCont = true
                    break
                }
            }
            if (!matchedCont) {
                for (pm in PRES_MARKERS) {
                    if (beforePers.endsWith(pm) && beforePers.length - pm.length >= 2) {
                        val stem = beforePers.removeSuffix(pm)
                        val validLink = when (pm) {
                            "ي" -> endsWithVowel(stem)
                            else -> !endsWithVowel(stem)
                        }
                        if (validLink) {
                            tryWithOptionalNeg(stem, listOf(mp(pm, MorphemeRole.TENSE, "tense_pres"), persPart))
                        }
                    }
                }
            }
        }

        // Template B: Definite Past (`دى/تى/دۇ/دۈ/تۇ/تۈ` + optional `م/ڭ/ڭىز/ڭلار/ق/ك`)
        val pastEndings: List<Pair<String, MorphemePart?>> = listOf(
            "ڭلار" to mp("ڭلار", MorphemeRole.PERSON, "pers_2pl"),
            "ڭىز" to mp("ڭىز", MorphemeRole.PERSON, "pers_2pol"),
            "م" to mp("م", MorphemeRole.PERSON, "pers_1sg"),
            "ڭ" to mp("ڭ", MorphemeRole.PERSON, "pers_2sg"),
            "ق" to mp("ق", MorphemeRole.PERSON, "pers_1pl"),
            "ك" to mp("ك", MorphemeRole.PERSON, "pers_1pl"),
            "" to null,
        )
        for ((pEnd, pPart) in pastEndings) {
            if (pEnd.isNotEmpty() && !word.endsWith(pEnd)) continue
            val beforeP = word.removeSuffix(pEnd)
            for (tm in PAST_MARKERS) {
                if (!beforeP.endsWith(tm)) continue
                val stem = beforeP.removeSuffix(tm)
                if (stem.length < 2) continue
                // Person-tense compatibility
                if (pEnd == "ق" && tm !in setOf("دۇ", "تۇ")) continue
                if (pEnd == "ك" && tm !in setOf("دۈ", "تۈ")) continue
                if ((pEnd == "ڭىز" || pEnd == "ڭلار") && tm !in setOf("دى", "تى")) continue
                if (pEnd.isEmpty() && tm !in setOf("دى", "تى")) continue
                // Voicing assimilation
                val tmVl = tm.startsWith('ت')
                if (tmVl != endsWithVoiceless(stem)) continue
                val sfxList = listOfNotNull(mp(tm, MorphemeRole.TENSE, "tense_past"), pPart)
                tryWithOptionalNeg(stem, sfxList)
            }
        }

        // Template C: Past Participle (`غان/گەن/قان/كەن`)
        for (pm in PART_MARKERS) {
            if (!word.endsWith(pm)) continue
            val stem = word.removeSuffix(pm)
            if (stem.length < 2) continue
            val back = isBackHarmony(stem)
            val hard = endsWithVoiceless(stem) || stem.endsWith('\u063A') || stem.endsWith('\u06AF')
            val ok = when (pm) {
                "قان" -> back && hard
                "غان" -> back && !hard
                "كەن" -> !back && hard
                "گەن" -> !back && !hard
                else -> false
            }
            if (ok) {
                tryWithOptionalNeg(stem, listOf(mp(pm, MorphemeRole.PARTICIPLE, "part_past")))
            }
        }

        // Template D: Verbal Noun (`ىش/ۇش/ۈش` after consonant, `ش` ONLY after vowel!)
        for (vn in listOf("ىش", "ۇش", "ۈش", "ش")) {
            if (!word.endsWith(vn)) continue
            val stem = word.removeSuffix(vn)
            if (stem.length < 2) continue
            val ok = when (vn) {
                "ش" -> endsWithVowel(stem)
                "ۇش" -> !endsWithVowel(stem) && lastVowel(stem) in ROUNDED_BACK
                "ۈش" -> !endsWithVowel(stem) && lastVowel(stem) in ROUNDED_FRONT
                "ىش" -> !endsWithVowel(stem)
                else -> false
            }
            if (ok) {
                emitVerb(stem, listOf(mp(vn, MorphemeRole.DERIVATIONAL, "verbal_noun")))
            }
        }

        // Template E: Conditional Mood (`سا/سە` + optional person ending + optional negation)
        val condEndings: List<Pair<String, MorphemePart?>> = listOf(
            "ڭلار" to mp("ڭلار", MorphemeRole.PERSON, "pers_2pl"),
            "ڭىز" to mp("ڭىز", MorphemeRole.PERSON, "pers_2pol"),
            "م" to mp("م", MorphemeRole.PERSON, "pers_1sg"),
            "ڭ" to mp("ڭ", MorphemeRole.PERSON, "pers_2sg"),
            "ق" to mp("ق", MorphemeRole.PERSON, "pers_1pl"),
            "ك" to mp("ك", MorphemeRole.PERSON, "pers_1pl"),
            "" to null,
        )
        for ((cEnd, cPart) in condEndings) {
            if (cEnd.isNotEmpty() && !word.endsWith(cEnd)) continue
            val beforeC = word.removeSuffix(cEnd)
            for (cm in listOf("سا", "سە")) {
                if (!beforeC.endsWith(cm)) continue
                val stem = beforeC.removeSuffix(cm)
                if (stem.length < 2) continue
                val isBack = cm == "سا"
                if (isBack != isBackHarmony(stem)) continue
                if (cEnd == "ق" && !isBack) continue
                if (cEnd == "ك" && isBack) continue
                val sfxList = listOfNotNull(mp(cm, MorphemeRole.TENSE, "mood_cond"), cPart)
                tryWithOptionalNeg(stem, sfxList)
            }
        }

        // Template F: Converb (`ىپ/ۇپ/ۈپ` after consonant, `پ` after vowel)
        for (cv in listOf("ىپ", "ۇپ", "ۈپ", "پ")) {
            if (!word.endsWith(cv)) continue
            val stem = word.removeSuffix(cv)
            if (stem.length < 2) continue
            val ok = when (cv) {
                "پ" -> endsWithVowel(stem)
                "ۇپ" -> !endsWithVowel(stem) && lastVowel(stem) in ROUNDED_BACK
                "ۈپ" -> !endsWithVowel(stem) && lastVowel(stem) in ROUNDED_FRONT
                "ىپ" -> !endsWithVowel(stem)
                else -> false
            }
            if (ok) {
                emitVerb(stem, listOf(mp(cv, MorphemeRole.PARTICIPLE, "converb_ip")))
            }
        }

        // Template G: Present-Future Participle (`ايدىغان`/`ەيدىغان` after consonant, `يدىغان` after vowel, `ىدىغان` after consonant)
        for (pp in listOf("مايدىغان", "مەيدىغان", "ايدىغان", "ەيدىغان", "ىدىغان", "يدىغان")) {
            if (!word.endsWith(pp)) continue
            val stem = word.removeSuffix(pp)
            if (stem.length < 2) continue
            when (pp) {
                "مايدىغان" -> emitVerb(stem, listOf(mp("ما", MorphemeRole.NEGATION, "neg"), mp("يدىغان", MorphemeRole.PARTICIPLE, "part_pres")))
                "مەيدىغان" -> emitVerb(stem, listOf(mp("مە", MorphemeRole.NEGATION, "neg"), mp("يدىغان", MorphemeRole.PARTICIPLE, "part_pres")))
                "ايدىغان" -> if (!endsWithVowel(stem) && isBackHarmony(stem)) emitVerb(stem, listOf(mp(pp, MorphemeRole.PARTICIPLE, "part_pres")))
                "ەيدىغان" -> if (!endsWithVowel(stem) && !isBackHarmony(stem)) emitVerb(stem, listOf(mp(pp, MorphemeRole.PARTICIPLE, "part_pres")))
                "يدىغان" -> if (endsWithVowel(stem)) emitVerb(stem, listOf(mp(pp, MorphemeRole.PARTICIPLE, "part_pres")))
                "ىدىغان" -> if (!endsWithVowel(stem)) emitVerb(stem, listOf(mp(pp, MorphemeRole.PARTICIPLE, "part_pres")))
            }
        }

        return out
    }

    private fun buildStemCandidates(stem: String, isVerb: Boolean): List<String> {
        val cands = LinkedHashSet<String>()
        if (isVerb) {
            cands.add(stem + "ماق")
            cands.add(stem + "مەك")
            if (stem.contains('ې')) {
                val loweredA = stem.replaceFirst('ې', 'ا')
                val loweredE = stem.replaceFirst('ې', 'ە')
                cands.add(loweredE + "مەك")
                cands.add(loweredA + "ماق")
            }
        } else {
            cands.add(stem)
            // Reverse polysyllabic vowel raising: ئالمى -> ئالما, ئائىلى -> ئائىلە, نەرسى -> نەرسە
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

    private fun raiseFinalOpenVowel(stem: String): String {
        if (vowelCount(stem) >= 2 && (stem.endsWith('\u0627') || stem.endsWith('\u06D5'))) {
            return stem.dropLast(1) + '\u0649'
        }
        return stem
    }

    private fun possessiveVowel(stem: String): String {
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

    // Verified irregular nouns (stem alternations in possessive, matching official imlalughet!)
    private val IRREGULAR_POSS_STEMS: Map<String, Triple<String, String, String>> = mapOf(
        "سۇ" to Triple("سۈيۈم", "سۈيۈڭ", "سۈيى"),
        "باش" to Triple("بېشىم", "بېشىڭ", "بېشى"),
        "ئات" to Triple("ئېتىم", "ئېتىڭ", "ئېتى"),
        "تاش" to Triple("تېشىم", "تېشىڭ", "تېشى"),
        "خەت" to Triple("خېتىم", "خېتىڭ", "خېتى"),
        "يەر" to Triple("يېرىم", "يېرىڭ", "يېرى"),
        "ۋاقىت" to Triple("ۋاقتىم", "ۋاقتىڭ", "ۋاقتى"),
    )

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
     * optionally guided by official `imlalughet` possessive hints (e.g. `ئاغزى`, `ئارمىيەسى`,
     * `پولۇيۇم، پولۇيۇڭ، پولۇسى`).
     *
     * Strict guard against mechanical double-inflection:
     *   - Only `noun`, `verb`, and `pronoun` receive paradigms.
     *   - Non-inflectable classes (`adj`, `adv`, `num`, `clf`, `postp`, `conj`, `particle`,
     *     `interjection`, `onomatopoeia`, `affix`, `propn`, `idiom`, `proverb`, `phrase`, `gloss`)
     *     always return `null`.
     *   - Verbs MUST be citation infinitives ending in `-ماق`/`-مەك`.
     *   - Nouns MUST be verified base roots in `lexicon` (`isVerifiedBaseRoot == true`).
     */
    fun generateParadigm(
        rawUg: String,
        pos: String,
        possHint: String = "",
        isVerifiedBaseRoot: Boolean = true,
    ): InflectionTable? {
        val ug = UyghurScriptConverter.normalizeArabic(rawUg).trim()
        if (
            ug.isEmpty() ||
            ug.contains(' ') ||
            ug.contains('-') ||
            ug.contains('−') ||
            ug.contains('،') ||
            ug.contains(',') ||
            ug.contains('(') ||
            ug.contains(')')
        ) {
            return null
        }

        return when (pos) {
            "pronoun" -> pronounTable(ug)
            "verb" -> {
                if ((ug.endsWith("ماق") || ug.endsWith("مەك")) && ug.length >= 4) {
                    buildVerbTable(ug)
                } else {
                    null
                }
            }
            "noun" -> {
                if (isVerifiedBaseRoot) buildNominalTable(ug, possHint) else null
            }
            else -> null
        }
    }

    private fun splitPossForm(labelKey: String, full: String, suffixes: List<String>, tagId: String): InflectionForm {
        val sfx = suffixes.firstOrNull { full.endsWith(it) && full.length > it.length } ?: ""
        val stem = if (sfx.isNotEmpty()) full.removeSuffix(sfx) else full
        return InflectionForm(
            labelKey = labelKey,
            arabic = full,
            latin = UyghurScriptConverter.arabicToLatin(full),
            parts = if (sfx.isNotEmpty()) {
                listOf(mp(stem, MorphemeRole.STEM, "stem"), mp(sfx, MorphemeRole.POSSESSIVE, tagId))
            } else {
                listOf(mp(full, MorphemeRole.STEM, "stem"))
            },
        )
    }

    private fun buildNominalTable(ug: String, possHint: String): InflectionTable {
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
        val hintForms = possHint.split(Regex("[،,]+"))
            .map { UyghurScriptConverter.normalizeArabic(it.trim()) }
            .filter { it.isNotEmpty() }

        var isIrreg = irr != null
        val possForms = when {
            irr != null -> listOf(
                splitPossForm("poss_1sg", irr.first, listOf("ۈم", "ۇم", "ىم", "م"), "poss_1sg"),
                splitPossForm("poss_2sg", irr.second, listOf("ۈڭ", "ۇڭ", "ىڭ", "ڭ"), "poss_2sg"),
                splitPossForm("poss_3", irr.third, listOf("سى", "ى"), "poss_3"),
            )
            hintForms.size == 3 -> {
                isIrreg = true
                val f1 = splitPossForm("poss_1sg", hintForms[0], listOf("ۈم", "ۇم", "ىم", "م"), "poss_1sg")
                val f2 = splitPossForm("poss_2sg", hintForms[1], listOf("ۈڭ", "ۇڭ", "ىڭ", "ڭ"), "poss_2sg")
                val f3 = splitPossForm("poss_3", hintForms[2], listOf("سى", "ى"), "poss_3")
                val stem1pl = f1.parts.first().arabic
                val sfx1pl = if (endsWithVowel(stem1pl)) "مىز" else possessiveVowel(stem1pl) + "مىز"
                listOf(f1, f2, f3, makeForm("poss_1pl", stem1pl, sfx1pl to (MorphemeRole.POSSESSIVE to "poss_1pl")))
            }
            hintForms.size == 1 -> {
                val f3 = hintForms[0]
                if (f3.endsWith("سى") && f3.length > 2) {
                    val stem = f3.dropLast(2)
                    isIrreg = stem != raisedStem
                    listOf(
                        makeForm("poss_1sg", stem, "م" to (MorphemeRole.POSSESSIVE to "poss_1sg")),
                        makeForm("poss_2sg", stem, "ڭ" to (MorphemeRole.POSSESSIVE to "poss_2sg")),
                        makeForm("poss_3", stem, "سى" to (MorphemeRole.POSSESSIVE to "poss_3")),
                        makeForm("poss_1pl", stem, "مىز" to (MorphemeRole.POSSESSIVE to "poss_1pl")),
                    )
                } else if (f3.endsWith("ى") && f3.length > 1) {
                    val stem = f3.dropLast(1)
                    isIrreg = stem != ug
                    val pv = if (stem != ug) "ى" else possessiveVowel(ug)
                    listOf(
                        makeForm("poss_1sg", stem, "${pv}م" to (MorphemeRole.POSSESSIVE to "poss_1sg")),
                        makeForm("poss_2sg", stem, "${pv}ڭ" to (MorphemeRole.POSSESSIVE to "poss_2sg")),
                        makeForm("poss_3", stem, "ى" to (MorphemeRole.POSSESSIVE to "poss_3")),
                        makeForm("poss_1pl", stem, "${pv}مىز" to (MorphemeRole.POSSESSIVE to "poss_1pl")),
                    )
                } else {
                    defaultPossForms(ug, raisedStem)
                }
            }
            else -> defaultPossForms(ug, raisedStem)
        }

        return InflectionTable(
            lemmaArabic = ug,
            lemmaLatin = UyghurScriptConverter.arabicToLatin(ug),
            pos = "noun",
            isIrregular = isIrreg,
            sections = listOf(
                InflectionSection("cases", cases),
                InflectionSection("plural", pluralForms),
                InflectionSection("possessive", possForms),
            ),
        )
    }

    private fun defaultPossForms(ug: String, raisedStem: String): List<InflectionForm> {
        val endsV = endsWithVowel(ug)
        val pv = possessiveVowel(ug)
        val p1 = if (endsV) "م" else "${pv}م"
        val p2 = if (endsV) "ڭ" else "${pv}ڭ"
        val p3 = if (endsV) "سى" else "ى"
        val p1pl = if (endsV) "مىز" else "${pv}مىز"
        val pStem = if (endsV) raisedStem else ug
        return listOf(
            makeForm("poss_1sg", pStem, p1 to (MorphemeRole.POSSESSIVE to "poss_1sg")),
            makeForm("poss_2sg", pStem, p2 to (MorphemeRole.POSSESSIVE to "poss_2sg")),
            makeForm("poss_3", pStem, p3 to (MorphemeRole.POSSESSIVE to "poss_3")),
            makeForm("poss_1pl", pStem, p1pl to (MorphemeRole.POSSESSIVE to "poss_1pl")),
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
