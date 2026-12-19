package com.siqyin.anardictionary.core.chinese

import android.content.Context
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

/**
 * Pure Kotlin offline Simplified <-> Traditional Chinese converter powered by
 * OpenCC dictionary tables (`TSCharacters.txt`, `TSPhrases.txt`, `STCharacters.txt`, `STPhrases.txt`).
 *
 * Uses greedy longest-match phrase substitution followed by single-character fallback.
 */
class ChineseConverter(
    private val t2sPhrases: Map<String, String>,
    private val t2sChars: Map<Char, String>,
    private val s2tPhrases: Map<String, String>,
    private val s2tChars: Map<Char, String>,
) {
    private val t2sMaxLen: Int = t2sPhrases.keys.maxOfOrNull { it.length } ?: 1
    private val s2tMaxLen: Int = s2tPhrases.keys.maxOfOrNull { it.length } ?: 1

    fun toSimplified(text: String): String = convert(text, t2sPhrases, t2sChars, t2sMaxLen)

    fun toTraditional(text: String): String = convert(text, s2tPhrases, s2tChars, s2tMaxLen)

    private fun convert(
        text: String,
        phrases: Map<String, String>,
        chars: Map<Char, String>,
        maxLen: Int,
    ): String {
        if (text.isEmpty()) return ""
        val n = text.length
        val sb = StringBuilder(n)
        var i = 0
        while (i < n) {
            val endMax = minOf(n, i + maxLen)
            var matched = false
            for (len in (endMax - i) downTo 2) {
                val sub = text.substring(i, i + len)
                val repl = phrases[sub]
                if (repl != null) {
                    sb.append(repl)
                    i += len
                    matched = true
                    break
                }
            }
            if (!matched) {
                val ch = text[i]
                sb.append(chars[ch] ?: ch.toString())
                i++
            }
        }
        return sb.toString()
    }

    companion object {
        fun fromStreams(
            tsChars: InputStream,
            tsPhrases: InputStream,
            stChars: InputStream,
            stPhrases: InputStream,
        ): ChineseConverter {
            return ChineseConverter(
                t2sPhrases = parsePhraseMap(tsPhrases),
                t2sChars = parseCharMap(tsChars),
                s2tPhrases = parsePhraseMap(stPhrases),
                s2tChars = parseCharMap(stChars),
            )
        }

        fun fromAssets(context: Context): ChineseConverter {
            val am = context.assets
            return am.open("opencc/TSCharacters.txt").use { tsc ->
                am.open("opencc/TSPhrases.txt").use { tsp ->
                    am.open("opencc/STCharacters.txt").use { stc ->
                        am.open("opencc/STPhrases.txt").use { stp ->
                            fromStreams(tsc, tsp, stc, stp)
                        }
                    }
                }
            }
        }

        private fun parsePhraseMap(stream: InputStream): Map<String, String> {
            val map = HashMap<String, String>(4096)
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).useLines { lines ->
                for (line in lines) {
                    if (line.isBlank()) continue
                    val tab = line.indexOf('\t')
                    if (tab <= 0 || tab >= line.length - 1) continue
                    val key = line.substring(0, tab)
                    val valueField = line.substring(tab + 1)
                    val first = valueField.split(' ').firstOrNull() ?: continue
                    if (first.isNotEmpty() && key.length >= 2) {
                        map[key] = first
                    }
                }
            }
            return map
        }

        private fun parseCharMap(stream: InputStream): Map<Char, String> {
            val map = HashMap<Char, String>(4096)
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).useLines { lines ->
                for (line in lines) {
                    if (line.isBlank()) continue
                    val tab = line.indexOf('\t')
                    if (tab != 1 || tab >= line.length - 1) continue
                    val key = line[0]
                    val valueField = line.substring(tab + 1)
                    val first = valueField.split(' ').firstOrNull() ?: continue
                    if (first.isNotEmpty()) {
                        map[key] = first
                    }
                }
            }
            return map
        }
    }
}
