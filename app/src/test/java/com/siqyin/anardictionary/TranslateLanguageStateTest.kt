package com.siqyin.anardictionary

import com.siqyin.anardictionary.data.translate.ChineseVariant
import com.siqyin.anardictionary.data.translate.InputLang
import com.siqyin.anardictionary.data.translate.OutputLang
import com.siqyin.anardictionary.data.translate.TranslateLanguageState
import com.siqyin.anardictionary.data.translate.UyghurScript
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslateLanguageStateTest {

    @Test
    fun invariant_alwaysHasExactlyOneUyghurSide() {
        var state = TranslateLanguageState()
        for (input in InputLang.entries) {
            state = state.selectInput(input)
            assertTrue("Must have UG side after selectInput($input)", state.inputLang == InputLang.UG || state.outputLang == OutputLang.UG)
            assertFalse("Cannot both be UG", state.inputLang == InputLang.UG && state.outputLang == OutputLang.UG)
            for (output in OutputLang.entries) {
                val next = state.selectOutput(output)
                assertTrue("Must have UG side after selectOutput($output)", next.inputLang == InputLang.UG || next.outputLang == OutputLang.UG)
                assertFalse("Cannot both be UG", next.inputLang == InputLang.UG && next.outputLang == OutputLang.UG)
                val swapped = next.swap()
                assertTrue("Must have UG side after swap", swapped.inputLang == InputLang.UG || swapped.outputLang == OutputLang.UG)
                assertFalse("Cannot both be UG after swap", swapped.inputLang == InputLang.UG && swapped.outputLang == OutputLang.UG)
            }
        }
    }

    @Test
    fun nonUyghurSelection_forcesOtherSideToUyghur_includingJapanese() {
        val start = TranslateLanguageState(inputLang = InputLang.UG, outputLang = OutputLang.ZH)
        val afterInputEn = start.selectInput(InputLang.EN)
        assertEquals(InputLang.EN, afterInputEn.inputLang)
        assertEquals(OutputLang.UG, afterInputEn.outputLang)

        val afterOutputEn = afterInputEn.selectOutput(OutputLang.EN)
        assertEquals(InputLang.UG, afterOutputEn.inputLang)
        assertEquals(OutputLang.EN, afterOutputEn.outputLang)

        val afterInputJa = afterOutputEn.selectInput(InputLang.JA)
        assertEquals(InputLang.JA, afterInputJa.inputLang)
        assertEquals(OutputLang.UG, afterInputJa.outputLang)

        // Switching input to UG keeps JA remembered as non-UG target
        val afterSwap = afterInputJa.swap()
        assertEquals(InputLang.UG, afterSwap.inputLang)
        assertEquals(OutputLang.JA, afterSwap.outputLang)

        val afterOutputJa = start.selectOutput(OutputLang.JA)
        assertEquals(InputLang.UG, afterOutputJa.inputLang)
        assertEquals(OutputLang.JA, afterOutputJa.outputLang)

        // Selecting output UG when input is UG restores last non-UG language (JA)
        val backToJaIn = afterOutputJa.selectOutput(OutputLang.UG)
        assertEquals(InputLang.JA, backToJaIn.inputLang)
        assertEquals(OutputLang.UG, backToJaIn.outputLang)
    }

    @Test
    fun variantAndScriptToggles_matchSpec() {
        // Input ZH -> Output UG: no output ZH variant toggle; output UG script toggle visible
        val zhToUg = TranslateLanguageState(inputLang = InputLang.ZH, outputLang = OutputLang.UG)
        assertFalse(zhToUg.showOutputChineseVariant)
        assertTrue(zhToUg.showOutputUyghurScript)

        // Input UG -> Output ZH: output ZH variant toggle visible; output UG script toggle hidden
        val ugToZh = zhToUg.swap()
            .setOutputUyghurScript(UyghurScript.LATIN)
            .setOutputChineseVariant(ChineseVariant.TRADITIONAL)
        assertEquals(InputLang.UG, ugToZh.inputLang)
        assertEquals(OutputLang.ZH, ugToZh.outputLang)
        assertTrue(ugToZh.showOutputChineseVariant)
        assertFalse(ugToZh.showOutputUyghurScript)
        assertEquals(UyghurScript.LATIN, ugToZh.outputUyghurScript)
        assertEquals(ChineseVariant.TRADITIONAL, ugToZh.outputChineseVariant)

        // Input UG -> Output JA: neither toggle visible
        val ugToJa = ugToZh.selectOutput(OutputLang.JA)
        assertFalse(ugToJa.showOutputChineseVariant)
        assertFalse(ugToJa.showOutputUyghurScript)
    }

    @Test
    fun restore_preservesSelectionsAndRepairsInvalidCombinations() {
        val valid = TranslateLanguageState.restore(
            inputLangName = "JA",
            outputLangName = "UG",
            outputUyghurScriptName = "LATIN",
            outputChineseVariantName = "TRADITIONAL",
            lastNonUgLang = "JA",
        )
        assertEquals(InputLang.JA, valid.inputLang)
        assertEquals(OutputLang.UG, valid.outputLang)
        assertEquals(UyghurScript.LATIN, valid.outputUyghurScript)
        assertEquals(ChineseVariant.TRADITIONAL, valid.outputChineseVariant)
        assertEquals("JA", valid.lastNonUgLang)

        val bothUg = TranslateLanguageState.restore(
            inputLangName = "UG",
            outputLangName = "UG",
            outputUyghurScriptName = "ARABIC",
            outputChineseVariantName = "SIMPLIFIED",
            lastNonUgLang = "EN",
        )
        assertEquals(InputLang.UG, bothUg.inputLang)
        assertEquals(OutputLang.EN, bothUg.outputLang)
        assertEquals("EN", bothUg.lastNonUgLang)

        val neitherUg = TranslateLanguageState.restore(
            inputLangName = "EN",
            outputLangName = "ZH",
            outputUyghurScriptName = "LATIN",
            outputChineseVariantName = "TRADITIONAL",
            lastNonUgLang = "ZH",
        )
        assertEquals(InputLang.EN, neitherUg.inputLang)
        assertEquals(OutputLang.UG, neitherUg.outputLang)
        assertEquals("EN", neitherUg.lastNonUgLang)

        val fallback = TranslateLanguageState.restore(
            inputLangName = null,
            outputLangName = "UNKNOWN",
            outputUyghurScriptName = null,
            outputChineseVariantName = "BAD",
            lastNonUgLang = null,
        )
        assertEquals(InputLang.ZH, fallback.inputLang)
        assertEquals(OutputLang.UG, fallback.outputLang)
        assertEquals(UyghurScript.ARABIC, fallback.outputUyghurScript)
        assertEquals(ChineseVariant.SIMPLIFIED, fallback.outputChineseVariant)
        assertEquals("ZH", fallback.lastNonUgLang)
    }
}
