package com.siqyin.anardictionary.core.tts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UyghurTtsNormalizerTest {

    @Test
    fun expandsNumbersToUyghurWords() {
        assertEquals("نۆل", UyghurTtsNormalizer.numberToUyghur(0))
        assertEquals("ئون بەش", UyghurTtsNormalizer.numberToUyghur(15))
        assertEquals("ئەللىك ئالتە", UyghurTtsNormalizer.numberToUyghur(56))
        assertEquals("يۈز", UyghurTtsNormalizer.numberToUyghur(100))
        assertEquals("مىڭ", UyghurTtsNormalizer.numberToUyghur(1000))
        assertEquals("ئىككى مىڭ يىگىرمە ئالتە", UyghurTtsNormalizer.numberToUyghur(2026))
    }

    @Test
    fun convertsLatinUyghurToArabicBeforeSynthesis() {
        val norm = UyghurTtsNormalizer.normalizeToUyghurArabic("yaxshimusiz, rehmet!")
        assertTrue(norm.contains("ياخشىمۇسىز"))
        assertTrue(norm.contains("رەھمەت"))
    }

    @Test
    fun expandsEmbeddedDigitsInSentence() {
        val norm = UyghurTtsNormalizer.normalizeToUyghurArabic("جۇڭگودىكى 56 مىللەت")
        assertTrue(norm.contains("ئەللىك ئالتە"))
    }

    @Test
    fun splitsSentencesAndClausesWithPauses() {
        val norm = UyghurTtsNormalizer.normalizeToUyghurArabic("ئەسسالامۇ ئەلەيكۇم، ياخشىمۇسىز؟ رەھمەت!")
        val chunks = UyghurTtsNormalizer.splitIntoChunks(norm)
        assertEquals(3, chunks.size)
        assertEquals(140, chunks[0].pauseAfterMs)
        assertEquals(260, chunks[1].pauseAfterMs)
        assertEquals(0, chunks[2].pauseAfterMs)
    }

    @Test
    fun encodesWithBlankInterleaving() {
        val ids = UyghurTtsNormalizer.encodeToTokenIds("ئانار", addBlank = true)
        assertEquals(11, ids.size)
        assertEquals(0L, ids[0])
        assertEquals(9L, ids[1])  // ئ
        assertEquals(0L, ids[2])
        assertEquals(2L, ids[3])  // ا
        assertEquals(0L, ids[4])
        assertEquals(5L, ids[5])  // ن
        assertEquals(0L, ids[6])
        assertEquals(2L, ids[7])  // ا
        assertEquals(0L, ids[8])
        assertEquals(6L, ids[9])  // ر
        assertEquals(0L, ids[10])
    }

    @Test
    fun stripsUnsupportedPunctuationAndMapsZh() {
        val norm = UyghurTtsNormalizer.normalizeToUyghurArabic("«ژۇرنال»")
        assertEquals("جۇرنال", norm)
    }
}
