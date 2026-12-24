package com.siqyin.anardictionary.core.uyghur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UyghurAffixCatalogTest {

    private val allLocales = listOf("zh-Hans", "zh-Hant", "en", "ja", "ug", "ug-Latn")

    @Test
    fun matchesArabicSuffixQueries() {
        assertEquals("case_gen", UyghurAffixCatalog.matchQuery("نىڭ").firstOrNull()?.id)
        assertEquals("case_gen", UyghurAffixCatalog.matchQuery("-نىڭ").firstOrNull()?.id)
        assertEquals("case_dat", UyghurAffixCatalog.matchQuery("غا").firstOrNull()?.id)
        assertEquals("case_dat", UyghurAffixCatalog.matchQuery("قا").firstOrNull()?.id)
        assertEquals("plural", UyghurAffixCatalog.matchQuery("لار").firstOrNull()?.id)
        assertEquals("case_abl", UyghurAffixCatalog.matchQuery("دىن").firstOrNull()?.id)
        assertEquals("tense_cont", UyghurAffixCatalog.matchQuery("ۋاتى").firstOrNull()?.id)
        assertEquals("infinitive", UyghurAffixCatalog.matchQuery("ماق").firstOrNull()?.id)
        assertEquals("deriv_siz", UyghurAffixCatalog.matchQuery("سىز").firstOrNull()?.id)
        assertEquals("poss_3", UyghurAffixCatalog.matchQuery("-ى").firstOrNull()?.id)
        assertEquals("poss_1sg", UyghurAffixCatalog.matchQuery("-م").firstOrNull()?.id)
    }

    @Test
    fun matchesLatinUlySuffixQueries() {
        assertEquals("case_gen", UyghurAffixCatalog.matchQuery("ning").firstOrNull()?.id)
        assertEquals("case_gen", UyghurAffixCatalog.matchQuery("-ning").firstOrNull()?.id)
        assertEquals("case_dat", UyghurAffixCatalog.matchQuery("gha").firstOrNull()?.id)
        assertEquals("case_dat", UyghurAffixCatalog.matchQuery("ke").firstOrNull()?.id)
        assertEquals("plural", UyghurAffixCatalog.matchQuery("lar").firstOrNull()?.id)
        assertEquals("case_abl", UyghurAffixCatalog.matchQuery("din").firstOrNull()?.id)
        assertEquals("tense_cont", UyghurAffixCatalog.matchQuery("wati").firstOrNull()?.id)
        assertEquals("infinitive", UyghurAffixCatalog.matchQuery("maq").firstOrNull()?.id)
        assertEquals("deriv_siz", UyghurAffixCatalog.matchQuery("siz").firstOrNull()?.id)
        assertEquals("poss_3", UyghurAffixCatalog.matchQuery("-i").firstOrNull()?.id)
        assertEquals("poss_1sg", UyghurAffixCatalog.matchQuery("-m").firstOrNull()?.id)
    }

    @Test
    fun matchesMultilingualGrammarKeywords() {
        assertEquals("case_gen", UyghurAffixCatalog.matchQuery("属格", "属格").firstOrNull()?.id)
        assertEquals("case_dat", UyghurAffixCatalog.matchQuery("与格", "与格").firstOrNull()?.id)
        assertEquals("case_dat", UyghurAffixCatalog.matchQuery("與格", "与格").firstOrNull()?.id)
        assertEquals("case_dat", UyghurAffixCatalog.matchQuery("dative").firstOrNull()?.id)
        assertEquals("plural", UyghurAffixCatalog.matchQuery("plural").firstOrNull()?.id)
        assertEquals("plural", UyghurAffixCatalog.matchQuery("复数", "复数").firstOrNull()?.id)
        assertEquals("case_abl", UyghurAffixCatalog.matchQuery("奪格", "夺格").firstOrNull()?.id)
        assertEquals("case_gen", UyghurAffixCatalog.matchQuery("ئىگىلىك كېلىش").firstOrNull()?.id)
        assertEquals("part_past", UyghurAffixCatalog.matchQuery("过去分词", "过去分词").firstOrNull()?.id)
    }

    @Test
    fun avoidsFalseTriggersOnOrdinaryWordsAndBareSingleLetters() {
        for (q in listOf("ئانار", "anar", "سۇ", "su", "apple", "水", "苹果", "a", "i", "m", "ى")) {
            val hits = UyghurAffixCatalog.matchQuery(q, q)
            assertTrue("Expected no affix bubble for '$q', got ${hits.map { it.id }}", hits.isEmpty())
        }
    }

    @Test
    fun allEntriesHaveCompleteSixLanguageMetadataAndVariants() {
        assertEquals(34, UyghurAffixCatalog.ALL_GUIDES.size)
        for (guide in UyghurAffixCatalog.ALL_GUIDES) {
            assertTrue("No variants for ${guide.id}", guide.variants.isNotEmpty())
            for (loc in allLocales) {
                assertTrue("Missing shortName[$loc] for ${guide.id}", guide.shortNameFor(loc).isNotBlank())
                assertTrue("Missing summary[$loc] for ${guide.id}", guide.summaryFor(loc).isNotBlank())
                assertTrue("Missing harmonyNote[$loc] for ${guide.id}", guide.harmonyNoteFor(loc).isNotBlank())
                assertTrue("Missing usageScenarios[$loc] for ${guide.id}", guide.usageScenariosFor(loc).isNotEmpty())
                for (v in guide.variants) {
                    assertTrue("Missing variant cond[$loc] for ${guide.id}", v.conditionFor(loc).isNotBlank())
                    assertTrue("Missing variant gloss[$loc] for ${guide.id}", v.exampleGlossFor(loc).isNotBlank())
                    assertTrue("Missing exampleArabic for ${guide.id}", v.exampleArabic.isNotBlank())
                    assertTrue("Missing exampleLatin for ${guide.id}", v.exampleLatin.isNotBlank())
                }
            }
        }
    }

    @Test
    fun findById_coversAllMorphemeGlossaryTagIds() {
        val glossaryTags = listOf(
            "plural", "case_gen", "case_acc", "case_dat", "case_loc", "case_abl",
            "case_locqual", "case_lim", "case_sim", "poss_1sg", "poss_2sg", "poss_3",
            "poss_1pl", "poss_2pl", "neg", "tense_pres", "tense_past", "tense_cont",
            "part_past", "verbal_noun", "infinitive", "pers_1sg", "pers_2sg", "pers_3", "pers_1pl",
        )
        for (tag in glossaryTags) {
            assertNotNull("Expected AffixGuide for glossary tagId '$tag'", UyghurAffixCatalog.findById(tag))
        }
    }
}
