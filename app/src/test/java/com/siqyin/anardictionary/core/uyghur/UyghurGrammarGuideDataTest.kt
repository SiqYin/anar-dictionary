package com.siqyin.anardictionary.core.uyghur

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UyghurGrammarGuideDataTest {

    private val allLocales = listOf("zh-Hans", "zh-Hant", "en", "ja", "ug", "ug-Latn")

    @Test
    fun allSectionsContainCompleteSixLanguageContent() {
        for (loc in allLocales) {
            assertTrue("Missing intro title[$loc]", UyghurGrammarGuideData.VOWEL_I_INTRO.titleFor(loc).isNotBlank())
            assertTrue("Missing intro body[$loc]", UyghurGrammarGuideData.VOWEL_I_INTRO.bodyFor(loc).isNotBlank())
        }

        assertEquals(7, UyghurGrammarGuideData.VOWEL_I_RULES.size)
        for (rule in UyghurGrammarGuideData.VOWEL_I_RULES) {
            assertTrue("Empty examples for ${rule.id}", rule.examples.isNotEmpty())
            for (loc in allLocales) {
                assertTrue("Missing rule title[${rule.id}/$loc]", rule.titleFor(loc).isNotBlank())
                assertTrue("Missing rule explanation[${rule.id}/$loc]", rule.explanationFor(loc).isNotBlank())
                for (ex in rule.examples) {
                    assertTrue("Missing ex gloss[${rule.id}/$loc]", ex.glossFor(loc).isNotBlank())
                }
            }
        }

        assertEquals(3, UyghurGrammarGuideData.VOWEL_MATRIX.size)
        assertEquals(5, UyghurGrammarGuideData.HARMONY_RULES.size)
        assertEquals(6, UyghurGrammarGuideData.NOMINAL_SLOTS.size)
        assertEquals(6, UyghurGrammarGuideData.VERBAL_SLOTS.size)
        assertEquals(4, UyghurGrammarGuideData.ORDER_GOLDEN_RULES.size)

        for (loc in allLocales) {
            for (row in UyghurGrammarGuideData.VOWEL_MATRIX) {
                assertTrue(row.labelFor(loc).isNotBlank())
                assertTrue(row.detailFor(loc).isNotBlank())
            }
            for (hr in UyghurGrammarGuideData.HARMONY_RULES) {
                assertTrue(hr.titleFor(loc).isNotBlank())
                assertTrue(hr.explanationFor(loc).isNotBlank())
            }
            for (slot in UyghurGrammarGuideData.NOMINAL_SLOTS + UyghurGrammarGuideData.VERBAL_SLOTS) {
                assertTrue(slot.labelFor(loc).isNotBlank())
            }
            for (gRule in UyghurGrammarGuideData.ORDER_GOLDEN_RULES) {
                assertTrue(!gRule[loc].isNullOrBlank())
            }
            for (grp in UyghurGrammarGuideData.CATALOG_GROUPS) {
                assertTrue(grp.titleFor(loc).isNotBlank())
            }
        }
    }

    @Test
    fun interactiveOrderExamplesResolveInAffixCatalog() {
        val allEx = UyghurGrammarGuideData.NOMINAL_EXAMPLES + UyghurGrammarGuideData.VERBAL_EXAMPLES
        assertTrue(allEx.size >= 4)
        for (ex in allEx) {
            for (part in ex.parts) {
                if (part.role != MorphemeRole.STEM) {
                    assertNotNull(
                        "TagId '${part.tagId}' in '${ex.wordArabic}' must exist in UyghurAffixCatalog",
                        UyghurAffixCatalog.findById(part.tagId),
                    )
                }
            }
        }
    }

    @Test
    fun catalogGroupsPartitionAll34AffixesExactlyOnce() {
        val expected = UyghurAffixCatalog.ALL_GUIDES.map { it.id }.toSet()
        val grouped = UyghurGrammarGuideData.CATALOG_GROUPS.flatMap { it.affixIds }
        assertEquals("Duplicate IDs found in CATALOG_GROUPS", grouped.size, grouped.toSet().size)
        assertEquals("CATALOG_GROUPS must cover all 34 affixes exactly", expected, grouped.toSet())
    }
}
