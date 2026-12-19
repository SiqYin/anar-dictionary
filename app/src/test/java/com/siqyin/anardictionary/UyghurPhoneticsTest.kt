package com.siqyin.anardictionary

import com.siqyin.anardictionary.core.uyghur.UyghurPhonetics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UyghurPhoneticsTest {

    @Test
    fun toIpa_commonWords() {
        assertEquals("/sɑlɑm/", UyghurPhonetics.toIpa("سالام"))
        assertEquals("/tʃiʃ/", UyghurPhonetics.toIpa("چىش"))
        assertEquals("/ujʁur/", UyghurPhonetics.toIpa("ئۇيغۇر"))
        assertEquals("/køŋyl/", UyghurPhonetics.toIpa("كۆڭۈل"))
    }

    @Test
    fun toSyllables_commonWords() {
        assertEquals("sa-lam", UyghurPhonetics.toSyllables("salam"))
        assertEquals("uy-ghur", UyghurPhonetics.toSyllables("uyghur"))
        assertEquals("yax-shi-mu-siz", UyghurPhonetics.toSyllables("yaxshimusiz"))
        assertTrue(UyghurPhonetics.toSyllables("a’ile").contains("-"))
    }
}
