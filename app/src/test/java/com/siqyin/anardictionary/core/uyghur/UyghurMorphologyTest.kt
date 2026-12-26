package com.siqyin.anardictionary.core.uyghur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UyghurMorphologyTest {

    // Test fixture mimicking the real `lexicon` and `lexicon_variants` tables from DB v3
    private val testLexicon: Map<String, String> = mapOf(
        // Tricky -sh roots
        "بەش" to "noun",
        "باش" to "noun",
        "تاش" to "noun",
        "قۇش" to "noun",
        "ياش" to "noun",
        "قىش" to "noun",
        "ئىش" to "noun",
        "كۈمۈش" to "noun",
        "تۇرمۇش" to "noun",
        "ئېقىش" to "noun",
        // Tricky -i roots
        "ياخشى" to "noun",
        "يېڭى" to "noun",
        "ئىككى" to "noun",
        // Tricky -m / -ng roots
        "بىلىم" to "noun",
        "ئىلىم" to "noun",
        "ئادەم" to "noun",
        "مۇھىم" to "noun",
        "كەڭ" to "noun",
        "چوڭ" to "noun",
        "تەڭ" to "noun",
        // Tricky -ge / -da / -de / -te / -q roots
        "تەڭگە" to "noun",
        "دادا" to "noun",
        "ھەدە" to "noun",
        "ئانا" to "noun",
        "ئالما" to "noun",
        "بالا" to "noun",
        "سېرىق" to "noun",
        "ئالتە" to "noun",
        "يەتتە" to "noun",
        // Genuine roots for positive inflection checks
        "پۇل" to "noun",
        "تەركىب" to "noun",
        "نەرسە" to "noun",
        "مەكتەپ" to "noun",
        "سۇ" to "noun",
        "بىر" to "noun",
        "ئاناسىر" to "noun",
        "ئاغىز" to "noun",
        "ئارمىيە" to "noun",
        "سۇيۇق" to "noun",
        // Verbs & Pronouns
        "بەرمەك" to "verb",
        "ئوقۇماق" to "verb",
        "دېمەك" to "verb",
        "كەلمەك" to "verb",
        "مەن" to "pronoun",
        "سەن" to "pronoun",
    )

    private val testVariants: Map<String, Pair<String, String>> = mapOf(
        "ئاغزى" to ("ئاغىز" to "poss_3"),
        "ئىلمى" to ("ئىلىم" to "poss_3"),
        "سۈيى" to ("سۇ" to "poss_3"),
        "سۈيۈم" to ("سۇ" to "poss_1sg"),
        "سۈيۈڭ" to ("سۇ" to "poss_2sg"),
        "بەشى" to ("بەش" to "poss_3"),
        "ئارمىيەسى" to ("ئارمىيە" to "poss_3"),
    )

    private fun verified(word: String): Pair<MorphAnalysis, String>? {
        return UyghurMorphology.analyzeVerified(
            rawWord = word,
            isKnownRoot = { it in testLexicon },
            lookupLexiconPos = { testLexicon[it] },
            lookupVariant = { testVariants[it] },
        )
    }

    @Test
    fun baseRootsNeverGetMechanicallySliced() {
        val trickyRoots = listOf(
            // -sh endings
            "بەش", "باش", "تاش", "قۇش", "ياش", "قىش", "ئىش", "كۈمۈش", "تۇرمۇش", "ئېقىش",
            // -i endings
            "ياخشى", "يېڭى", "ئىككى",
            // -m / -ng endings
            "بىلىم", "ئىلىم", "ئادەم", "مۇھىم", "كەڭ", "چوڭ", "تەڭ",
            // -ge / -da / -de / -te / -q endings
            "تەڭگە", "دادا", "ھەدە", "ئانا", "ئالما", "بالا", "سېرىق", "ئالتە", "يەتتە",
            // other clean roots
            "پۇل", "تەركىب", "نەرسە", "سۇيۇق", "سۇ", "بىر", "ئاناسىر",
        )
        for (root in trickyRoots) {
            val res = verified(root)
            assertNull("FALSE POSITIVE on base root '$root': got ${res?.first?.parts}", res)
        }
    }

    @Test
    fun unverifiedFakeWordsReturnNull() {
        // Fake words ending in -ى / -ش / -دا / -نىڭ whose stems are NOT in lexicon
        for (fake in listOf("قالىمى", "بازىرى", "دالداش", "قۇرۇش", "زاماقنىڭ")) {
            assertNull("Unverified fake word '$fake' should return null", verified(fake))
        }
    }

    @Test
    fun prefersFewestSuffixesAndNeverOverPeels() {
        val res = verified("ياخشىنىڭ")
        assertNotNull(res)
        assertEquals("ياخشى", res!!.second)
        assertEquals(2, res.first.parts.size)
        assertEquals("ياخشى", res.first.parts[0].arabic)
        assertEquals("نىڭ", res.first.parts[1].arabic)
        assertEquals("case_gen", res.first.parts[1].tagId)
    }

    @Test
    fun verifiedPositiveInflectionsResolveAccurately() {
        val cases = listOf(
            "ئاناسىرنىڭ" to "ئاناسىر",
            "بىرى" to "بىر",
            "پۇللارنىڭ" to "پۇل",
            "تەركىبى" to "تەركىب",
            "ئېقىشى" to "ئېقىش",
            "نەرسىلەر" to "نەرسە",
            "مەكتەپلىرىمىزدە" to "مەكتەپ",
            "ئالمىلار" to "ئالما",
            "بېرىمەن" to "بەرمەك",
            "بېرىۋاتىمەن" to "بەرمەك",
            "ئوقۇدۇم" to "ئوقۇماق",
            "ماڭا" to "مەن",
            "سۈيى" to "سۇ",
            "سۈيۈم" to "سۇ",
            "ئاغزى" to "ئاغىز",
            "ئىلمى" to "ئىلىم",
            "بەشى" to "بەش",
            "ئارمىيەسى" to "ئارمىيە",
        )
        for ((surface, expectedLemma) in cases) {
            val res = verified(surface)
            assertNotNull("Expected '$surface' to resolve to '$expectedLemma'", res)
            assertEquals("Wrong lemma for '$surface'", expectedLemma, res!!.second)
        }
    }

    @Test
    fun nominalParadigmHandlesHarmonyDativeRaisingAndPossHint() {
        val tagh = UyghurMorphology.generateParadigm("تاغ", "noun")!!
        assertEquals("تاغقا", formAr(tagh, "dat"))

        val beg = UyghurMorphology.generateParadigm("بەگ", "noun")!!
        assertEquals("بەگكە", formAr(beg, "dat"))

        val alma = UyghurMorphology.generateParadigm("ئالما", "noun")!!
        assertEquals("ئالمىلار", formAr(alma, "plural"))

        val bala = UyghurMorphology.generateParadigm("بالا", "noun")!!
        assertEquals("بالىلار", formAr(bala, "plural"))

        // Official imlalughet orthography for سۇ
        val su = UyghurMorphology.generateParadigm("سۇ", "noun")!!
        assertTrue(su.isIrregular)
        assertEquals("سۈيۈم", formAr(su, "poss_1sg"))
        assertEquals("سۈيۈڭ", formAr(su, "poss_2sg"))
        assertEquals("سۈيى", formAr(su, "poss_3"))

        // Official possHint-driven paradigms
        val aghiz = UyghurMorphology.generateParadigm("ئاغىز", "noun", possHint = "ئاغزى")!!
        assertTrue(aghiz.isIrregular)
        assertEquals("ئاغزى", formAr(aghiz, "poss_3"))

        val besh = UyghurMorphology.generateParadigm("بەش", "noun", possHint = "بەشى")!!
        assertEquals("بەشى", formAr(besh, "poss_3"))

        val armiye = UyghurMorphology.generateParadigm("ئارمىيە", "noun", possHint = "ئارمىيەسى")!!
        assertEquals("ئارمىيەسى", formAr(armiye, "poss_3"))

        val bash = UyghurMorphology.generateParadigm("باش", "noun")!!
        assertEquals("بېشى", formAr(bash, "poss_3"))

        val men = UyghurMorphology.generateParadigm("مەن", "pronoun")!!
        assertTrue(men.isIrregular)
        assertEquals("ماڭا", formAr(men, "dat"))
    }

    @Test
    fun verbParadigmHandlesIrregularsContinuousAndRoundedPast() {
        val demak = UyghurMorphology.generateParadigm("دېمەك", "verb")!!
        assertEquals("دەيمەن", formAr(demak, "v_pres_1sg"))
        assertEquals("دېدىم", formAr(demak, "v_past_1sg"))
        assertEquals("دەۋاتىمەن", formAr(demak, "v_cont_1sg"))

        val oqumaq = UyghurMorphology.generateParadigm("ئوقۇماق", "verb")!!
        assertEquals("ئوقۇدۇم", formAr(oqumaq, "v_past_1sg"))
        assertEquals("ئوقۇۋاتىمەن", formAr(oqumaq, "v_cont_1sg"))

        val bermek = UyghurMorphology.generateParadigm("بەرمەك", "verb")!!
        assertEquals("بېرىمەن", formAr(bermek, "v_pres_1sg"))
        assertEquals("بېرىۋاتىمەن", formAr(bermek, "v_cont_1sg"))
    }

    @Test
    fun nonInflectingEntriesReturnNull() {
        assertNull(UyghurMorphology.generateParadigm("بەش ئاناسىرنىڭ بىرى", "phrase"))
        assertNull(UyghurMorphology.generateParadigm("ۋە", "particle"))
        assertNull(UyghurMorphology.generateParadigm("ياخشىمۇسىز", "interjection"))
        assertNull(UyghurMorphology.generateParadigm("ئانار", "idiom"))
        // Non-inflectable POS categories must never receive paradigms
        for (pos in listOf("adj", "adv", "num", "clf", "postp", "conj", "propn", "affix", "")) {
            assertNull("Expected null paradigm for pos='$pos'", UyghurMorphology.generateParadigm("ياخشى", pos))
        }
        // Unverified / already-inflected surface nouns must never be double-inflected
        assertNull(UyghurMorphology.generateParadigm("ئادەملەر", "noun", isVerifiedBaseRoot = false))
        assertNull(UyghurMorphology.generateParadigm("ئاسماندا", "noun", isVerifiedBaseRoot = false))
        assertNull(UyghurMorphology.generateParadigm("سىستېمىسى", "noun", isVerifiedBaseRoot = false))
        // Conjugated verb forms must never be treated as verb citation lemmas
        assertNull(UyghurMorphology.generateParadigm("كەلگەن", "verb"))
        assertNull(UyghurMorphology.generateParadigm("ئېلىپ", "verb"))
        assertNull(UyghurMorphology.generateParadigm("بارىدۇ", "verb"))
    }

    @Test
    fun sentenceLevelVerbalAndParticleInflectionsResolveCleanly() {
        val politePast = verified("كەلدىڭىز")
        assertNotNull(politePast)
        assertEquals("كەلمەك", politePast!!.second)
        assertEquals(listOf("stem", "tense_past", "pers_2pol"), politePast.first.parts.map { it.tagId })

        val cond = verified("كەلسەم")
        assertNotNull(cond)
        assertEquals("كەلمەك", cond!!.second)
        assertEquals(listOf("stem", "mood_cond", "pers_1sg"), cond.first.parts.map { it.tagId })

        val convCons = verified("كېلىپ")
        assertNotNull(convCons)
        assertEquals("كەلمەك", convCons!!.second)
        assertEquals(listOf("stem", "converb_ip"), convCons.first.parts.map { it.tagId })

        val convVowel = verified("ئوقۇپ")
        assertNotNull(convVowel)
        assertEquals("ئوقۇماق", convVowel!!.second)
        assertEquals(listOf("stem", "converb_ip"), convVowel.first.parts.map { it.tagId })

        val presPart = verified("ئوقۇيدىغان")
        assertNotNull(presPart)
        assertEquals("ئوقۇماق", presPart!!.second)
        assertEquals(listOf("stem", "part_pres"), presPart.first.parts.map { it.tagId })

        val verbMu = verified("كەلدىڭىزمۇ")
        assertNotNull(verbMu)
        assertEquals("كەلمەك", verbMu!!.second)
        assertEquals(listOf("stem", "tense_past", "pers_2pol", "particle_mu"), verbMu.first.parts.map { it.tagId })

        val adjMu = verified("ياخشىمۇ")
        assertNotNull(adjMu)
        assertEquals("ياخشى", adjMu!!.second)
        assertEquals(listOf("stem", "particle_mu"), adjMu.first.parts.map { it.tagId })
    }

    @Test
    fun morphemeGlossaryCoversAllSixLocales() {
        val locales = listOf("zh-Hans", "zh-Hant", "en", "ja", "ug", "ug-Latn")
        val tags = listOf(
            "stem", "plural", "case_gen", "case_dat", "poss_3",
            "tense_pres", "tense_past", "tense_cont", "pers_1sg",
            "pers_2pl", "pers_2pol", "mood_cond", "converb_ip", "part_pres", "particle_mu",
        )
        for (tag in tags) {
            assertNotNull(MorphemeGlossary.get(tag))
            for (loc in locales) {
                assertTrue("Missing title for $tag/$loc", MorphemeGlossary.titleFor(tag, loc).isNotBlank())
                assertTrue("Missing detail for $tag/$loc", MorphemeGlossary.detailFor(tag, loc).isNotBlank())
            }
        }
    }

    private fun formAr(table: InflectionTable, key: String): String {
        return table.sections.flatMap { it.forms }.first { it.labelKey == key }.arabic
    }
}
