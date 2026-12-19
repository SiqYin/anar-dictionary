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
    fun nonUyghurSelection_forcesOtherSideToUyghur() {
        val start = TranslateLanguageState(inputLang = InputLang.UG, outputLang = OutputLang.ZH)
        val afterInputEn = start.selectInput(InputLang.EN)
        assertEquals(InputLang.EN, afterInputEn.inputLang)
        assertEquals(OutputLang.UG, afterInputEn.outputLang)

        val afterOutputEn = afterInputEn.selectOutput(OutputLang.EN)
        assertEquals(InputLang.UG, afterOutputEn.inputLang)
        assertEquals(OutputLang.EN, afterOutputEn.outputLang)
    }

    @Test
    fun variantAndScriptToggles_matchSpec() {
        // Input ZH -> Output UG: no output ZH variant toggle; output UG script toggle visible
        val zhToUg = TranslateLanguageState(inputLang = InputLang.ZH, outputLang = OutputLang.UG)
        assertFalse(zhToUg.showOutputChineseVariant)
        assertFalse(zhToUg.showInputUyghurScript)
        assertTrue(zhToUg.showOutputUyghurScript)

        // Input UG -> Output ZH: output ZH variant toggle visible; input UG script toggle visible
        val ugToZh = zhToUg.swap()
            .setInputUyghurScript(UyghurScript.LATIN)
            .setOutputChineseVariant(ChineseVariant.TRADITIONAL)
        assertEquals(InputLang.UG, ugToZh.inputLang)
        assertEquals(OutputLang.ZH, ugToZh.outputLang)
        assertTrue(ugToZh.showOutputChineseVariant)
        assertTrue(ugToZh.showInputUyghurScript)
        assertFalse(ugToZh.showOutputUyghurScript)
        assertEquals(UyghurScript.LATIN, ugToZh.inputUyghurScript)
        assertEquals(ChineseVariant.TRADITIONAL, ugToZh.outputChineseVariant)
    }
}
