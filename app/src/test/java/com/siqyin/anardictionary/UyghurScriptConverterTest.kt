package com.siqyin.anardictionary

import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter
import org.junit.Assert.assertEquals
import org.junit.Test

class UyghurScriptConverterTest {

    @Test
    fun arabicToLatin_commonWords() {
        assertEquals("salam", UyghurScriptConverter.arabicToLatin("سالام"))
        assertEquals("yaxshimusiz", UyghurScriptConverter.arabicToLatin("ياخشىمۇسىز"))
        assertEquals("kitap", UyghurScriptConverter.arabicToLatin("كىتاپ"))
        assertEquals("uyghur", UyghurScriptConverter.arabicToLatin("ئۇيغۇر"))
        assertEquals("aile", UyghurScriptConverter.arabicToLatin("ئائىلە").replace("’", ""))
        assertEquals("éghir", UyghurScriptConverter.arabicToLatin("ئېغىر"))
        assertEquals("özbek", UyghurScriptConverter.arabicToLatin("ئۆزبەك"))
        assertEquals("ün", UyghurScriptConverter.arabicToLatin("ئۈن"))
        assertEquals("chish", UyghurScriptConverter.arabicToLatin("چىش"))
        assertEquals("jurnal", UyghurScriptConverter.arabicToLatin("جۇرنال"))
        assertEquals("zhurnal", UyghurScriptConverter.arabicToLatin("ژۇرنال"))
        assertEquals("köngül", UyghurScriptConverter.arabicToLatin("كۆڭۈل"))
    }

    @Test
    fun arabicToLatin_disambiguationAndPunctuation() {
        assertEquals("n’gh", UyghurScriptConverter.arabicToLatin("نغ"))
        assertEquals("n’g", UyghurScriptConverter.arabicToLatin("نگ"))
        assertEquals("z’h", UyghurScriptConverter.arabicToLatin("زھ"))
        assertEquals("yaxshimusiz?", UyghurScriptConverter.arabicToLatin("ياخشىمۇسىز؟"))
        assertEquals("a, b; c", UyghurScriptConverter.arabicToLatin("ئا، ب؛ س"))
    }

    @Test
    fun latinToArabic_commonWords() {
        assertEquals("سالام", UyghurScriptConverter.latinToArabic("salam"))
        assertEquals("ياخشىمۇسىز", UyghurScriptConverter.latinToArabic("yaxshimusiz"))
        assertEquals("ئۇيغۇر", UyghurScriptConverter.latinToArabic("uyghur"))
        assertEquals("چىش", UyghurScriptConverter.latinToArabic("chish"))
        assertEquals("ئېغىر", UyghurScriptConverter.latinToArabic("éghir"))
        assertEquals("كۆڭۈل", UyghurScriptConverter.latinToArabic("köngül"))
        assertEquals("ژۇرنال", UyghurScriptConverter.latinToArabic("zhurnal"))
        assertEquals("ئانار", UyghurScriptConverter.latinToArabic("anar"))
    }

    @Test
    fun latinToArabic_hemzeAndDisambiguation() {
        assertEquals("ئائىلە", UyghurScriptConverter.latinToArabic("aile"))
        assertEquals("ئائىلە", UyghurScriptConverter.latinToArabic("a’ile"))
        assertEquals("نگ", UyghurScriptConverter.latinToArabic("n’g"))
        assertEquals("نغ", UyghurScriptConverter.latinToArabic("n’gh"))
        assertEquals("زھ", UyghurScriptConverter.latinToArabic("z’h"))
        assertEquals("ياخشىمۇسىز؟", UyghurScriptConverter.latinToArabic("yaxshimusiz?"))
    }

    @Test
    fun roundTrip_commonSentences() {
        val samples = listOf("سالام", "ئۇيغۇر", "ياخشىمۇسىز", "مەكتەپ", "رەھمەت", "ئانار")
        for (ar in samples) {
            val uly = UyghurScriptConverter.arabicToLatin(ar)
            val back = UyghurScriptConverter.latinToArabic(uly)
            assertEquals("Round-trip failed for $ar ($uly)", ar, back)
        }
    }

    @Test
    fun foldLatinToAscii_works() {
        assertEquals("yemek", UyghurScriptConverter.foldLatinToAscii("Yémek"))
        assertEquals("kongul", UyghurScriptConverter.foldLatinToAscii("Köngül"))
        assertEquals("aile", UyghurScriptConverter.foldLatinToAscii("a’ile"))
    }

    @Test
    fun detectScript_classifiesAllInputs() {
        assertEquals(DetectedScript.UYGHUR_ARABIC, UyghurScriptConverter.detectScript("سالام"))
        assertEquals(DetectedScript.UYGHUR_LATIN, UyghurScriptConverter.detectScript("salam"))
        assertEquals(DetectedScript.CHINESE, UyghurScriptConverter.detectScript("你好"))
        assertEquals(DetectedScript.CHINESE, UyghurScriptConverter.detectScript("電腦"))
    }
}
