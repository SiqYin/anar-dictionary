package com.siqyin.anardictionary.core.uyghur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UyghurMorphologyTest {

    @Test
    fun inflectedAnalysisResolvesBaseLemmas() {
        val anasir = UyghurMorphology.analyze("ئاناسىرنىڭ")
        assertTrue(anasir.any { "ئاناسىر" in it.candidateLemmas })
        assertTrue(anasir.any { it.parts.any { p -> p.tagId == "case_gen" } })

        val mektep = UyghurMorphology.analyze("مەكتەپلىرىمىزدە")
        assertTrue(mektep.any { "مەكتەپ" in it.candidateLemmas })

        val almilar = UyghurMorphology.analyze("ئالمىلار")
        assertTrue(almilar.any { "ئالما" in it.candidateLemmas })

        val berimen = UyghurMorphology.analyze("بېرىمەن")
        assertTrue(berimen.any { "بەرمەك" in it.candidateLemmas })

        val beriwatimen = UyghurMorphology.analyze("بېرىۋاتىمەن")
        assertTrue(beriwatimen.any { "بەرمەك" in it.candidateLemmas })

        val manga = UyghurMorphology.analyze("ماڭا")
        assertTrue(manga.any { "مەن" in it.candidateLemmas })

        val suyi = UyghurMorphology.analyze("سۈيى")
        assertTrue(suyi.any { "سۇ" in it.candidateLemmas })

        val biri = UyghurMorphology.analyze("بىرى")
        assertTrue(biri.any { "بىر" in it.candidateLemmas })
    }

    @Test
    fun nominalParadigmHandlesHarmonyDativeAndRaising() {
        val tagh = UyghurMorphology.generateParadigm("تاغ", "noun")!!
        val taghDat = tagh.sections.first { it.titleKey == "cases" }.forms.first { it.labelKey == "dat" }
        assertEquals("تاغقا", taghDat.arabic)

        val beg = UyghurMorphology.generateParadigm("بەگ", "noun")!!
        val begDat = beg.sections.first { it.titleKey == "cases" }.forms.first { it.labelKey == "dat" }
        assertEquals("بەگكە", begDat.arabic)

        val alma = UyghurMorphology.generateParadigm("ئالما", "noun")!!
        val almaPl = alma.sections.first { it.titleKey == "plural" }.forms.first { it.labelKey == "plural" }
        assertEquals("ئالمىلار", almaPl.arabic)

        val bala = UyghurMorphology.generateParadigm("بالا", "noun")!!
        val balaPl = bala.sections.first { it.titleKey == "plural" }.forms.first { it.labelKey == "plural" }
        assertEquals("بالىلار", balaPl.arabic)

        val su = UyghurMorphology.generateParadigm("سۇ", "noun")!!
        assertTrue(su.isIrregular)
        val su3 = su.sections.first { it.titleKey == "possessive" }.forms.first { it.labelKey == "poss_3" }
        assertEquals("سۈيى", su3.arabic)

        val bash = UyghurMorphology.generateParadigm("باش", "noun")!!
        val bash3 = bash.sections.first { it.titleKey == "possessive" }.forms.first { it.labelKey == "poss_3" }
        assertEquals("بېشى", bash3.arabic)

        val men = UyghurMorphology.generateParadigm("مەن", "pronoun")!!
        assertTrue(men.isIrregular)
        val menDat = men.sections.first().forms.first { it.labelKey == "dat" }
        assertEquals("ماڭا", menDat.arabic)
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
    }

    @Test
    fun morphemeGlossaryCoversAllSixLocales() {
        val locales = listOf("zh-Hans", "zh-Hant", "en", "ja", "ug", "ug-Latn")
        val tags = listOf("stem", "plural", "case_gen", "case_dat", "poss_3", "tense_pres", "tense_past", "tense_cont", "pers_1sg")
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
