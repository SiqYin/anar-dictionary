package com.siqyin.anardictionary

import com.siqyin.anardictionary.core.uyghur.LiteralGlossFormatter
import com.siqyin.anardictionary.core.uyghur.MorphAnalysis
import com.siqyin.anardictionary.core.uyghur.MorphemePart
import com.siqyin.anardictionary.core.uyghur.MorphemeRole
import com.siqyin.anardictionary.ui.LocaleHelper
import com.siqyin.anardictionary.ui.ResolvedLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class LocaleAndLiteralBreakdownTest {

    private val cjkRegex = Regex("[\\u4E00-\\u9FFF]")

    @Test
    fun classifySystemLocale_handlesAllSupportedLocales() {
        assertEquals(ResolvedLocale.ZH_HANS, LocaleHelper.classifySystemLocale(Locale.forLanguageTag("zh-CN")))
        assertEquals(ResolvedLocale.ZH_HANT, LocaleHelper.classifySystemLocale(Locale.forLanguageTag("zh-TW")))
        assertEquals(ResolvedLocale.ZH_HANT, LocaleHelper.classifySystemLocale(Locale.forLanguageTag("zh-HK")))
        assertEquals(ResolvedLocale.ZH_HANT, LocaleHelper.classifySystemLocale(Locale.forLanguageTag("zh-Hant")))
        assertEquals(ResolvedLocale.EN, LocaleHelper.classifySystemLocale(Locale.ENGLISH))
        assertEquals(ResolvedLocale.JA, LocaleHelper.classifySystemLocale(Locale.JAPANESE))
        assertEquals(ResolvedLocale.UG, LocaleHelper.classifySystemLocale(Locale.forLanguageTag("ug")))
        assertEquals(ResolvedLocale.UG_LATN, LocaleHelper.classifySystemLocale(Locale.forLanguageTag("ug-Latn")))
        assertEquals(ResolvedLocale.EN, LocaleHelper.classifySystemLocale(Locale.FRENCH))
        assertEquals(ResolvedLocale.EN, LocaleHelper.classifySystemLocale(null))
    }

    @Test
    fun literalGlossFormatter_adaptsToAllSixLocales() {
        val genitiveAnalysis = MorphAnalysis(
            original = "ئاناسىرنىڭ",
            stemArabic = "ئاناسىر",
            stemLatin = "anasir",
            parts = listOf(
                MorphemePart("ئاناسىر", "anasir", MorphemeRole.STEM, "stem"),
                MorphemePart("نىڭ", "ning", MorphemeRole.CASE, "case_gen"),
            ),
            candidateLemmas = listOf("ئاناسىر"),
        )

        val zhHans = LiteralGlossFormatter.format(
            localeTag = "zh-Hans",
            tokenArabic = "ئاناسىرنىڭ",
            tokenLatin = "anasirning",
            lemmaArabic = "ئاناسىر",
            zhSc = "要素；元素",
            zhTc = "要素；元素",
            en = "element; classical factor",
            pos = "noun",
            analysis = genitiveAnalysis,
        )
        assertEquals("要素；元素", zhHans.gloss)

        val zhHant = LiteralGlossFormatter.format(
            localeTag = "zh-Hant",
            tokenArabic = "بەش",
            tokenLatin = "besh",
            lemmaArabic = "بەش",
            zhSc = "五个",
            zhTc = "五個",
            en = "five",
            pos = "num",
            analysis = null,
        )
        assertEquals("五個", zhHant.gloss)

        val en = LiteralGlossFormatter.format(
            localeTag = "en",
            tokenArabic = "ئاناسىرنىڭ",
            tokenLatin = "anasirning",
            lemmaArabic = "ئاناسىر",
            zhSc = "要素；元素",
            zhTc = "要素；元素",
            en = "element; classical factor",
            pos = "noun",
            analysis = genitiveAnalysis,
        )
        assertEquals("element; classical factor", en.gloss)
        assertFalse("English gloss must not contain CJK", cjkRegex.containsMatchIn(en.gloss))

        val jaCore = LiteralGlossFormatter.format(
            localeTag = "ja",
            tokenArabic = "ئاناسىرنىڭ",
            tokenLatin = "anasirning",
            lemmaArabic = "ئاناسىر",
            zhSc = "要素；元素",
            zhTc = "要素；元素",
            en = "element; classical factor",
            pos = "noun",
            analysis = genitiveAnalysis,
        )
        assertEquals("要素・元素（五行）", jaCore.gloss)
        assertFalse(jaCore.needsOnlineJa)

        val jaUncached = LiteralGlossFormatter.format(
            localeTag = "ja",
            tokenArabic = "قارلۇق",
            tokenLatin = "qarluq",
            lemmaArabic = "قارلۇق",
            zhSc = "葛逻禄",
            zhTc = "葛邏祿",
            en = "Qarluq (historical tribe)",
            pos = "propn",
            analysis = null,
        )
        assertEquals("Qarluq (historical tribe)", jaUncached.gloss)
        assertTrue(jaUncached.needsOnlineJa)

        val jaCached = LiteralGlossFormatter.format(
            localeTag = "ja",
            tokenArabic = "قارلۇق",
            tokenLatin = "qarluq",
            lemmaArabic = "قارلۇق",
            zhSc = "葛逻禄",
            zhTc = "葛邏祿",
            en = "Qarluq (historical tribe)",
            pos = "propn",
            analysis = null,
            cachedJaGloss = "カルルク（歴史上の部族）",
        )
        assertEquals("カルルク（歴史上の部族）", jaCached.gloss)
        assertFalse(jaCached.needsOnlineJa)

        val ug = LiteralGlossFormatter.format(
            localeTag = "ug",
            tokenArabic = "ئاناسىرنىڭ",
            tokenLatin = "anasirning",
            lemmaArabic = "ئاناسىر",
            zhSc = "要素；元素",
            zhTc = "要素；元素",
            en = "element",
            pos = "noun",
            analysis = genitiveAnalysis,
        )
        assertTrue(ug.gloss.contains("تۈپ سۆز"))
        assertTrue(ug.gloss.contains("ئىگىلىك كېلىش"))
        assertFalse("Uyghur gloss must not contain CJK", cjkRegex.containsMatchIn(ug.gloss))

        val ugLatn = LiteralGlossFormatter.format(
            localeTag = "ug-Latn",
            tokenArabic = "ئاناسىرنىڭ",
            tokenLatin = "anasirning",
            lemmaArabic = "ئاناسىر",
            zhSc = "要素；元素",
            zhTc = "要素；元素",
            en = "element",
            pos = "noun",
            analysis = genitiveAnalysis,
        )
        assertTrue(ugLatn.gloss.contains("Tüp söz"))
        assertTrue(ugLatn.gloss.contains("Igilik kélish"))
        assertFalse("Uyghur Latin gloss must not contain CJK", cjkRegex.containsMatchIn(ugLatn.gloss))
    }

    @Test
    fun parseNumberedBatchTranslations_handlesCommonFormatsAndNormalizesAnar() {
        val raw = """
            1. 水
            2、ザクロ（アナル）
            3: 五つの要素

        """.trimIndent()
        val parsed = LiteralGlossFormatter.parseNumberedBatchTranslations(
            rawOutput = raw,
            expectedKeys = listOf("su", "anar", "besh"),
        )
        assertEquals("水", parsed["su"])
        assertEquals("ザクロ（アナール）", parsed["anar"])
        assertEquals("五つの要素", parsed["besh"])

        val unnumbered = LiteralGlossFormatter.parseNumberedBatchTranslations(
            rawOutput = "火\n土",
            expectedKeys = listOf("ot", "tupraq"),
        )
        assertEquals("火", unnumbered["ot"])
        assertEquals("土", unnumbered["tupraq"])
    }
}
