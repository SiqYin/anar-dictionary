package com.siqyin.anardictionary

import com.siqyin.anardictionary.core.chinese.ChineseConverter
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class ChineseConverterTest {

    private fun loadConverterFromAssets(): ChineseConverter {
        val candidates = listOf(
            File("src/main/assets/opencc"),
            File("app/src/main/assets/opencc"),
        )
        val dir = candidates.firstOrNull { it.isDirectory }
            ?: error("OpenCC assets directory not found; run scripts/build_dict_db.py first.")
        return ChineseConverter.fromStreams(
            File(dir, "TSCharacters.txt").inputStream(),
            File(dir, "TSPhrases.txt").inputStream(),
            File(dir, "STCharacters.txt").inputStream(),
            File(dir, "STPhrases.txt").inputStream(),
        )
    }

    @Test
    fun simplifiedAndTraditional_roundTripAndPhrases() {
        val cc = loadConverterFromAssets()
        assertEquals("电脑", cc.toSimplified("電腦"))
        assertEquals("维吾尔语", cc.toSimplified("維吾爾語"))
        assertEquals("图书馆", cc.toSimplified("圖書館"))
        assertEquals("阿那礼维汉词典", cc.toSimplified("阿那禮維漢詞典"))
        assertEquals("電腦", cc.toTraditional("电脑"))
        assertEquals("維吾爾語", cc.toTraditional("维吾尔语"))
        assertEquals("阿那禮維漢詞典", cc.toTraditional("阿那礼维汉词典"))
    }
}
