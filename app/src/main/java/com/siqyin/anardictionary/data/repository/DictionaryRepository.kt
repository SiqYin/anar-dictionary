package com.siqyin.anardictionary.data.repository

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.siqyin.anardictionary.core.chinese.ChineseConverter
import com.siqyin.anardictionary.core.uyghur.AffixGuide
import com.siqyin.anardictionary.core.uyghur.DetectedScript
import com.siqyin.anardictionary.core.uyghur.LiteralGlossFormatter
import com.siqyin.anardictionary.core.uyghur.MorphAnalysis
import com.siqyin.anardictionary.core.uyghur.MorphemeGlossary
import com.siqyin.anardictionary.core.uyghur.MorphemePart
import com.siqyin.anardictionary.core.uyghur.MorphemeRole
import com.siqyin.anardictionary.core.uyghur.UyghurAffixCatalog
import com.siqyin.anardictionary.core.uyghur.UyghurMorphology
import com.siqyin.anardictionary.core.uyghur.UyghurPhonetics
import com.siqyin.anardictionary.core.uyghur.UyghurScriptConverter
import com.siqyin.anardictionary.data.db.DbInitState
import com.siqyin.anardictionary.data.db.DictionaryDatabaseHelper
import com.siqyin.anardictionary.data.db.UserDatabaseHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

data class DictEntry(
    val id: Long,
    val dir: Int, // 0 = Uyghur -> Chinese, 1 = Chinese -> Uyghur
    val ug: String,
    val uly: String,
    val ipa: String,
    val syllables: String,
    val zhSc: String,
    val zhTc: String,
    val pinyin: String,
    val bodySc: String,
    val bodyTc: String,
    val pos: String = "",
    val tags: List<String> = emptyList(),
    val rankScore: Int = 50,
    val noteKey: String = "",
    val en: String = "",
    val zhPos: String = "",
    val baseLemma: String = "",
)

data class EntryMorphologyState(
    val isInflectedSurface: Boolean,
    val analysis: MorphAnalysis?,
    val resolvedLemma: String?,
    val resolvedLemmaPos: String,
    val resolvedPossHint: String,
    val isVerifiedBaseRoot: Boolean,
)

data class MorphSearchMatch(
    val surfaceArabic: String,
    val surfaceLatin: String,
    val lemmaArabic: String,
    val lemmaLatin: String,
    val parts: List<MorphemePart>,
)

data class WordTokenLookup(
    val rawToken: String,
    val cleanArabic: String,
    val cleanLatin: String,
    val analysis: MorphAnalysis?,
    val entries: List<DictEntry>,
)

data class LiteralTokenGloss(
    val tokenArabic: String,
    val tokenLatin: String,
    val gloss: String,
    val analysis: MorphAnalysis?,
    val lemmaArabic: String = tokenArabic,
    val sourceZhSc: String = "",
    val sourceEn: String = "",
    val needsOnlineJa: Boolean = false,
)

data class AnalyzedAffixDetail(
    val part: MorphemePart,
    val title: String,
    val detail: String,
)

data class TranslationWordAnalysis(
    val index: Int,
    val rawToken: String,
    val cleanArabic: String,
    val cleanLatin: String,
    val lemmaArabic: String,
    val lemmaLatin: String,
    val pos: String,
    val ipa: String,
    val gloss: String,
    val secondaryGloss: String,
    val parts: List<MorphemePart>,
    val affixDetails: List<AnalyzedAffixDetail>,
    val sourceZhSc: String = "",
    val sourceEn: String = "",
    val needsOnlineJa: Boolean = false,
)

data class TranslationAnalysisResult(
    val sourceArabic: String,
    val sourceLatin: String,
    val words: List<TranslationWordAnalysis>,
)

data class SearchResponse(
    val query: String,
    val detectedScript: DetectedScript,
    val normalizedQuery: String,
    val entries: List<DictEntry>,
    val morphMatch: MorphSearchMatch? = null,
    val affixSuggestions: List<AffixGuide> = emptyList(),
)

class DictionaryRepository(context: Context) {

    private val dictDbHelper = DictionaryDatabaseHelper(context)
    private val userDbHelper = UserDatabaseHelper(context)

    @Volatile
    private var converter: ChineseConverter? = null
    private val appContext = context.applicationContext

    val dbInitState: StateFlow<DbInitState> = dictDbHelper.initState

    fun getChineseConverter(): ChineseConverter {
        converter?.let { return it }
        synchronized(this) {
            converter?.let { return it }
            val loaded = ChineseConverter.fromAssets(appContext)
            converter = loaded
            return loaded
        }
    }

    suspend fun initialize(): Int = withContext(Dispatchers.IO) {
        getChineseConverter()
        val db = dictDbHelper.ensureReady()
        db.rawQuery("SELECT COUNT(*) FROM entries", null).use { c ->
            if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    suspend fun search(rawQuery: String, limit: Int = 80): SearchResponse =
        withContext(Dispatchers.IO) {
            val q = rawQuery.trim()
            if (q.isEmpty()) {
                return@withContext SearchResponse("", DetectedScript.MIXED_OR_OTHER, "", emptyList())
            }
            val db = dictDbHelper.ensureReady()
            val cc = getChineseConverter()
            val script = UyghurScriptConverter.detectScript(q)
            val seen = HashSet<Long>()
            val results = mutableListOf<DictEntry>()
            var morphMatch: MorphSearchMatch? = null

            val normalized: String
            when (script) {
                DetectedScript.CHINESE -> {
                    // Auto-normalize Traditional OR Simplified Chinese input to Simplified for lookup
                    normalized = cc.toSimplified(q)
                    // 1. Exact headword match ranked by core score first
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT $ENTRY_COLS FROM entries WHERE zh_sc = ? ORDER BY rank_score ASC, dir DESC, length(ug) ASC LIMIT ?",
                        arrayOf(normalized, limit.toString()),
                    )
                    // 2. Prefix match
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE zh_sc LIKE ? AND zh_sc != ? ORDER BY rank_score ASC, dir DESC, length(zh_sc) ASC LIMIT ?",
                            arrayOf("$normalized%", normalized, rem.toString()),
                        )
                    }
                    // 3. Substring match on zh_sc or body (uy->zh definitions)
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE zh_sc LIKE ? OR (dir = 0 AND body LIKE ?) ORDER BY rank_score ASC, dir DESC, length(zh_sc) ASC LIMIT ?",
                            arrayOf("%$normalized%", "%$normalized%", rem.toString()),
                        )
                    }
                }

                DetectedScript.UYGHUR_ARABIC -> {
                    normalized = UyghurScriptConverter.normalizeArabic(q)
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC, length(body) ASC LIMIT ?",
                        arrayOf(normalized, limit.toString()),
                    )
                    // Inflected query fallback/boost on single token when few exact matches
                    if (results.size < 5 && !normalized.contains(' ')) {
                        morphMatch = collectMorphMatches(db, seen, results, limit, cc, normalized)
                    }
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE ug LIKE ? AND ug != ? ORDER BY rank_score ASC, dir ASC, length(ug) ASC LIMIT ?",
                            arrayOf("$normalized%", normalized, rem.toString()),
                        )
                    }
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE ug LIKE ? ORDER BY rank_score ASC, dir ASC, length(ug) ASC LIMIT ?",
                            arrayOf("%$normalized%", rem.toString()),
                        )
                    }
                }

                DetectedScript.UYGHUR_LATIN -> {
                    normalized = UyghurScriptConverter.foldLatinToAscii(q)
                    val enQuery = q.trim().lowercase()
                    val ftsTokens = enQuery.split(Regex("[^a-z0-9]+")).filter { it.length >= 2 }
                    val ftsQuery = if (ftsTokens.isNotEmpty()) ftsTokens.joinToString(" ") { "$it*" } else ""

                    // 1. Exact ULY headword match
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT $ENTRY_COLS FROM entries WHERE uly_ascii = ? ORDER BY rank_score ASC, dir ASC, length(body) ASC LIMIT ?",
                        arrayOf(normalized, limit.toString()),
                    )
                    val exactUlyCount = results.size

                    // 2. Exact English gloss match (case-insensitive)
                    if (results.size < limit && enQuery.length >= 2) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE en = ? COLLATE NOCASE ORDER BY rank_score ASC, dir DESC, length(ug) ASC LIMIT ?",
                            arrayOf(enQuery, rem.toString()),
                        )
                    }
                    val hasExactEn = results.size > exactUlyCount

                    // 3. FTS4 word-level English match (handles multi-word phrases & semicolon-separated glosses)
                    if (results.size < limit && ftsQuery.isNotEmpty()) {
                        val rem = limit - results.size
                        try {
                            collect(
                                db, seen, results, limit, cc,
                                "SELECT e.id, e.dir, e.ug, e.zh_sc, e.pinyin, e.body, e.pos, e.tags, e.rank_score, e.note_key, e.en, e.zh_pos, e.base_lemma FROM entries e JOIN entries_en_fts f ON e.id = f.docid WHERE f.en MATCH ? ORDER BY e.rank_score ASC, length(e.en) ASC LIMIT ?",
                                arrayOf(ftsQuery, rem.toString()),
                            )
                        } catch (_: Exception) {
                            // Ignore malformed FTS queries safely
                        }
                    }

                    // 4. Inflected Uyghur morphology lookup (only when no exact English match and few ULY hits)
                    if (!hasExactEn && exactUlyCount < 5 && !normalized.contains(' ')) {
                        morphMatch = collectMorphMatches(db, seen, results, limit, cc, q)
                    }

                    // 5. Prefix ULY match
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE uly_ascii LIKE ? AND uly_ascii != ? ORDER BY rank_score ASC, dir ASC, length(uly_ascii) ASC LIMIT ?",
                            arrayOf("$normalized%", normalized, rem.toString()),
                        )
                    }

                    // 6. Prefix English match fallback
                    if (results.size < limit && enQuery.length >= 2) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE en LIKE ? COLLATE NOCASE ORDER BY rank_score ASC, length(en) ASC LIMIT ?",
                            arrayOf("$enQuery%", rem.toString()),
                        )
                    }

                    // 7. Substring ULY fallback
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT $ENTRY_COLS FROM entries WHERE uly_ascii LIKE ? ORDER BY rank_score ASC, dir ASC, length(uly_ascii) ASC LIMIT ?",
                            arrayOf("%$normalized%", rem.toString()),
                        )
                    }
                }

                DetectedScript.MIXED_OR_OTHER -> {
                    normalized = q
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT $ENTRY_COLS FROM entries WHERE zh_sc LIKE ? OR ug LIKE ? OR uly_ascii LIKE ? ORDER BY rank_score ASC LIMIT ?",
                        arrayOf("$q%", "$q%", "${q.lowercase()}%", limit.toString()),
                    )
                }
            }

            val chineseNorm = if (script == DetectedScript.CHINESE) cc.toSimplified(q) else ""
            val affixSuggestions = UyghurAffixCatalog.matchQuery(q, chineseNorm)

            SearchResponse(
                query = q,
                detectedScript = script,
                normalizedQuery = normalized,
                entries = results,
                morphMatch = morphMatch,
                affixSuggestions = affixSuggestions,
            )
        }

    private fun isKnownRoot(db: SQLiteDatabase, word: String): Boolean {
        return try {
            db.rawQuery("SELECT 1 FROM lexicon WHERE word = ? LIMIT 1", arrayOf(word))
                .use { it.moveToFirst() }
        } catch (_: Exception) {
            false
        }
    }

    private fun lookupLexiconPos(db: SQLiteDatabase, word: String): String? {
        try {
            db.rawQuery("SELECT pos FROM lexicon WHERE word = ? LIMIT 1", arrayOf(word)).use { c ->
                if (c.moveToFirst()) return c.getString(0)?.takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            // Fall through to entries table
        }
        // Secondary check for single-word lexical entries absent from imlalughet
        if (word.contains(' ') || word.length < 2) return null
        return try {
            db.rawQuery(
                "SELECT pos FROM entries WHERE ug = ? AND pos IN ('noun','verb','pronoun') ORDER BY rank_score ASC LIMIT 1",
                arrayOf(word),
            ).use { c ->
                if (c.moveToFirst()) c.getString(0)?.takeIf { it.isNotBlank() } else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun lookupLexiconVariant(db: SQLiteDatabase, surface: String): Pair<String, String>? {
        return try {
            db.rawQuery(
                "SELECT lemma, tag_id FROM lexicon_variants WHERE surface = ? LIMIT 1",
                arrayOf(surface),
            ).use { c ->
                if (c.moveToFirst()) c.getString(0) to c.getString(1) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun analyzeTokenVerified(db: SQLiteDatabase, rawToken: String): Pair<MorphAnalysis, String>? {
        return UyghurMorphology.analyzeVerified(
            rawWord = rawToken,
            isKnownRoot = { isKnownRoot(db, it) },
            lookupLexiconPos = { lookupLexiconPos(db, it) },
            lookupVariant = { lookupLexiconVariant(db, it) },
        )
    }

    private fun collectMorphMatches(
        db: SQLiteDatabase,
        seen: MutableSet<Long>,
        out: MutableList<DictEntry>,
        limit: Int,
        cc: ChineseConverter,
        queryToken: String,
    ): MorphSearchMatch? {
        val verified = analyzeTokenVerified(db, queryToken) ?: return null
        val (analysis, lemma) = verified
        val before = out.size
        collect(
            db, seen, out, minOf(limit, before + 12), cc,
            "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC LIMIT 12",
            arrayOf(lemma),
        )
        return MorphSearchMatch(
            surfaceArabic = analysis.original,
            surfaceLatin = UyghurScriptConverter.arabicToLatin(analysis.original),
            lemmaArabic = lemma,
            lemmaLatin = UyghurScriptConverter.arabicToLatin(lemma),
            parts = analysis.parts,
        )
    }

    suspend fun analyzePhraseTokens(ugPhrase: String): Map<String, MorphAnalysis?> =
        withContext(Dispatchers.IO) {
            val db = dictDbHelper.ensureReady()
            val out = LinkedHashMap<String, MorphAnalysis?>()
            for (raw in ugPhrase.split(Regex("\\s+"))) {
                val cleaned = cleanWordToken(raw)
                if (cleaned.isEmpty() || cleaned in out) continue
                out[cleaned] = analyzeTokenVerified(db, cleaned)?.first
            }
            out
        }

    suspend fun getLexiconPossHint(ug: String): String = withContext(Dispatchers.IO) {
        val db = dictDbHelper.ensureReady()
        val norm = UyghurScriptConverter.normalizeArabic(ug).trim()
        try {
            db.rawQuery("SELECT poss_hint FROM lexicon WHERE word = ? LIMIT 1", arrayOf(norm)).use { c ->
                if (c.moveToFirst()) c.getString(0).orEmpty() else ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    suspend fun getCulturalNote(noteKey: String, localeTag: String): String? =
        withContext(Dispatchers.IO) {
            if (noteKey.isBlank()) return@withContext null
            val col = when (localeTag) {
                "zh-Hant" -> "zh_hant"
                "en" -> "en"
                "ja" -> "ja"
                "ug" -> "ug"
                "ug-Latn" -> "ug_latn"
                else -> "zh_hans"
            }
            val db = dictDbHelper.ensureReady()
            try {
                db.rawQuery(
                    "SELECT $col FROM cultural_notes WHERE key = ? LIMIT 1",
                    arrayOf(noteKey),
                ).use { c ->
                    if (c.moveToFirst()) c.getString(0)?.takeIf { it.isNotBlank() } else null
                }
            } catch (_: Exception) {
                null
            }
        }

    suspend fun lookupWordToken(token: String): WordTokenLookup = withContext(Dispatchers.IO) {
        val cleaned = cleanWordToken(token)
        val arabic = if (UyghurScriptConverter.detectScript(cleaned) == DetectedScript.UYGHUR_LATIN) {
            UyghurScriptConverter.latinToArabic(cleaned)
        } else {
            UyghurScriptConverter.normalizeArabic(cleaned)
        }
        val latin = UyghurScriptConverter.arabicToLatin(arabic)
        val db = dictDbHelper.ensureReady()
        val cc = getChineseConverter()
        val seen = HashSet<Long>()
        val results = mutableListOf<DictEntry>()
        val verified = analyzeTokenVerified(db, arabic)

        // 1. Exact lookup first
        if (arabic.isNotEmpty()) {
            collect(
                db, seen, results, 8, cc,
                "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC LIMIT 8",
                arrayOf(arabic),
            )
        }

        // 2. Also surface verified base lemma entries (NEVER unverified mechanical guesses!)
        if (verified != null && results.size < 8) {
            val lemma = verified.second
            if (lemma != arabic) {
                collect(
                    db, seen, results, 8, cc,
                    "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC LIMIT 6",
                    arrayOf(lemma),
                )
            }
        }

        WordTokenLookup(
            rawToken = token,
            cleanArabic = arabic,
            cleanLatin = latin,
            analysis = verified?.first,
            entries = results,
        )
    }

    suspend fun buildLiteralBreakdown(
        ugPhrase: String,
        localeTag: String,
    ): List<LiteralTokenGloss> = withContext(Dispatchers.IO) {
        val tokens = ugPhrase.split(Regex("\\s+"))
            .map { cleanWordToken(it) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(12)
        if (tokens.size < 2) return@withContext emptyList()

        val db = dictDbHelper.ensureReady()
        val cc = getChineseConverter()
        val out = mutableListOf<LiteralTokenGloss>()

        for (tok in tokens) {
            val ar = UyghurScriptConverter.normalizeArabic(tok)
            val lat = UyghurScriptConverter.arabicToLatin(ar)
            val verified = analyzeTokenVerified(db, ar)
            var matchedEntry: DictEntry? = null

            // Prefer exact entry gloss first
            val temp = mutableListOf<DictEntry>()
            val seen = HashSet<Long>()
            collect(
                db, seen, temp, 3, cc,
                "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC LIMIT 3",
                arrayOf(ar),
            )
            matchedEntry = temp.firstOrNull()

            // If no exact entry (or only verified inflected form), look up verified lemma gloss
            if (matchedEntry == null && verified != null) {
                val lTemp = mutableListOf<DictEntry>()
                val lSeen = HashSet<Long>()
                collect(
                    db, lSeen, lTemp, 3, cc,
                    "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC LIMIT 3",
                    arrayOf(verified.second),
                )
                matchedEntry = lTemp.firstOrNull()
            }

            val lemmaAr = verified?.second ?: ar
            val cachedJa = if (localeTag == "ja") {
                userDbHelper.getCachedExplanation("tok_ja:$ar", "ja")
                    ?: if (lemmaAr != ar) userDbHelper.getCachedExplanation("tok_ja:$lemmaAr", "ja") else null
            } else {
                null
            }
            val formatted = LiteralGlossFormatter.format(
                localeTag = localeTag,
                tokenArabic = ar,
                tokenLatin = lat,
                lemmaArabic = lemmaAr,
                zhSc = matchedEntry?.zhSc.orEmpty(),
                zhTc = matchedEntry?.zhTc.orEmpty(),
                en = matchedEntry?.en.orEmpty(),
                pos = matchedEntry?.pos.orEmpty(),
                analysis = verified?.first,
                cachedJaGloss = cachedJa,
            )
            out.add(
                LiteralTokenGloss(
                    tokenArabic = ar,
                    tokenLatin = lat,
                    gloss = formatted.gloss,
                    analysis = verified?.first,
                    lemmaArabic = lemmaAr,
                    sourceZhSc = matchedEntry?.zhSc.orEmpty(),
                    sourceEn = matchedEntry?.en.orEmpty(),
                    needsOnlineJa = formatted.needsOnlineJa,
                )
            )
        }
        out
    }

    suspend fun saveCachedJaTokenGlosses(translations: Map<String, String>) =
        withContext(Dispatchers.IO) {
            translations.forEach { (key, value) ->
                if (key.isNotBlank() && value.isNotBlank()) {
                    userDbHelper.saveExplanation("tok_ja:$key", "ja", value.trim())
                }
            }
        }

    /**
     * Sentence-order morphological and lexical analyzer for Uyghur translation outputs.
     * Strictly uses 3-Gate lexicon-verified analysis (`analyzeTokenVerified`) so base roots
     * are never mechanically sliced.
     */
    suspend fun analyzeUyghurTranslation(
        uyghurArabic: String,
        localeTag: String,
    ): TranslationAnalysisResult = withContext(Dispatchers.IO) {
        val normSentence = UyghurScriptConverter.normalizeArabic(uyghurArabic.trim())
        val latSentence = UyghurScriptConverter.arabicToLatin(normSentence)
        val rawTokens = normSentence.split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(60)
        if (rawTokens.isEmpty()) {
            return@withContext TranslationAnalysisResult(normSentence, latSentence, emptyList())
        }

        val db = dictDbHelper.ensureReady()
        val cc = getChineseConverter()
        val words = mutableListOf<TranslationWordAnalysis>()
        var wordIdx = 0

        for (rawTok in rawTokens) {
            val cleaned = cleanWordToken(rawTok)
            if (cleaned.isEmpty()) continue
            // Skip purely numeric or punctuation tokens
            if (cleaned.all { it.isDigit() || !it.isLetterOrDigit() }) continue

            val ar = UyghurScriptConverter.normalizeArabic(cleaned)
            val lat = UyghurScriptConverter.arabicToLatin(ar)
            val verified = analyzeTokenVerified(db, ar)

            // Look up exact surface entry
            val exactList = mutableListOf<DictEntry>()
            collect(
                db, HashSet(), exactList, 3, cc,
                "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC LIMIT 3",
                arrayOf(ar),
            )
            val exactEntry = exactList.firstOrNull()

            // When inflected, also look up the verified lemma so we always show the root's meaning & POS
            val lemmaAr = verified?.second ?: ar
            val lemmaEntry = if (verified != null && lemmaAr != ar) {
                val lList = mutableListOf<DictEntry>()
                collect(
                    db, HashSet(), lList, 3, cc,
                    "SELECT $ENTRY_COLS FROM entries WHERE ug = ? ORDER BY rank_score ASC, dir ASC LIMIT 3",
                    arrayOf(lemmaAr),
                )
                lList.firstOrNull()
            } else {
                null
            }

            // Prefer lemma entry for base-word meaning/POS when the surface form is inflected
            val primaryEntry = if (verified != null && lemmaEntry != null) lemmaEntry else (exactEntry ?: lemmaEntry)
            val pos = primaryEntry?.pos.orEmpty().ifBlank { lookupLexiconPos(db, lemmaAr).orEmpty() }
            val zhSc = primaryEntry?.zhSc.orEmpty()
            val zhTc = primaryEntry?.zhTc.orEmpty()
            val en = primaryEntry?.en.orEmpty()

            val cachedJa = if (localeTag == "ja") {
                userDbHelper.getCachedExplanation("tok_ja:$lemmaAr", "ja")
                    ?: if (lemmaAr != ar) userDbHelper.getCachedExplanation("tok_ja:$ar", "ja") else null
            } else {
                null
            }

            val formatted = LiteralGlossFormatter.format(
                localeTag = localeTag,
                tokenArabic = ar,
                tokenLatin = lat,
                lemmaArabic = lemmaAr,
                zhSc = zhSc,
                zhTc = zhTc,
                en = en,
                pos = pos,
                analysis = verified?.first,
                cachedJaGloss = cachedJa,
            )

            val secondaryGloss = when (localeTag) {
                "zh-Hans", "zh-Hant" -> LiteralGlossFormatter.trimClean(en, 40)
                "en" -> LiteralGlossFormatter.trimClean(zhSc, 28)
                "ug", "ug-Latn" -> LiteralGlossFormatter.trimClean(en, 36)
                else -> ""
            }

            val parts = if (verified != null && verified.first.parts.size > 1) {
                verified.first.parts
            } else {
                listOf(MorphemePart(ar, lat, MorphemeRole.STEM, "stem"))
            }
            val affixDetails = parts.filter { it.role != MorphemeRole.STEM }.map { p ->
                AnalyzedAffixDetail(
                    part = p,
                    title = MorphemeGlossary.titleFor(p.tagId, localeTag),
                    detail = MorphemeGlossary.detailFor(p.tagId, localeTag),
                )
            }

            words.add(
                TranslationWordAnalysis(
                    index = wordIdx++,
                    rawToken = rawTok,
                    cleanArabic = ar,
                    cleanLatin = lat,
                    lemmaArabic = lemmaAr,
                    lemmaLatin = UyghurScriptConverter.arabicToLatin(lemmaAr),
                    pos = pos,
                    ipa = UyghurPhonetics.toIpa(ar),
                    gloss = formatted.gloss,
                    secondaryGloss = secondaryGloss,
                    parts = parts,
                    affixDetails = affixDetails,
                    sourceZhSc = zhSc,
                    sourceEn = en,
                    needsOnlineJa = formatted.needsOnlineJa,
                )
            )
        }

        TranslationAnalysisResult(normSentence, latSentence, words)
    }

    private fun hasExactUg(db: SQLiteDatabase, ug: String): Boolean {
        return db.rawQuery("SELECT 1 FROM entries WHERE ug = ? LIMIT 1", arrayOf(ug))
            .use { it.moveToFirst() }
    }

    private fun cleanWordToken(raw: String): String {
        return raw.trim()
            .trim('،', ',', '؛', ';', '؟', '?', '.', '!', '(', ')', '（', '）', '«', '»', '"', '\'', '—', '-', '：', ':')
            .trim()
    }

    private fun collect(
        db: SQLiteDatabase,
        seen: MutableSet<Long>,
        out: MutableList<DictEntry>,
        limit: Int,
        cc: ChineseConverter,
        sql: String,
        args: Array<String>,
    ) {
        if (out.size >= limit) return
        db.rawQuery(sql, args).use { c ->
            while (c.moveToNext() && out.size < limit) {
                val id = c.getLong(0)
                if (seen.add(id)) {
                    out.add(cursorToEntry(c, cc))
                }
            }
        }
    }

    private fun cursorToEntry(c: Cursor, cc: ChineseConverter): DictEntry {
        val id = c.getLong(0)
        val dir = c.getInt(1)
        val ug = c.getString(2)
        val uly = UyghurScriptConverter.arabicToLatin(ug)
        val zhSc = c.getString(3)
        val pinyin = c.getString(4)
        val bodySc = c.getString(5)
        val pos = c.getString(6).orEmpty()
        val tagsRaw = c.getString(7).orEmpty()
        val rankScore = c.getInt(8)
        val noteKey = c.getString(9).orEmpty()
        val en = if (c.columnCount > 10) c.getString(10).orEmpty() else ""
        val zhPos = if (c.columnCount > 11) c.getString(11).orEmpty() else ""
        val baseLemma = if (c.columnCount > 12) c.getString(12).orEmpty() else ""
        return DictEntry(
            id = id,
            dir = dir,
            ug = ug,
            uly = uly,
            ipa = UyghurPhonetics.toIpa(ug),
            syllables = UyghurPhonetics.toSyllables(uly),
            zhSc = zhSc,
            zhTc = cc.toTraditional(zhSc),
            pinyin = pinyin,
            bodySc = bodySc,
            bodyTc = if (dir == 0) cc.toTraditional(bodySc) else bodySc,
            pos = pos,
            tags = if (tagsRaw.isBlank()) emptyList() else tagsRaw.split(',').filter { it.isNotBlank() },
            rankScore = rankScore,
            noteKey = noteKey,
            en = en,
            zhPos = zhPos,
            baseLemma = baseLemma,
        )
    }

    suspend fun inspectEntryMorphology(entry: DictEntry): EntryMorphologyState =
        withContext(Dispatchers.IO) {
            val ug = UyghurScriptConverter.normalizeArabic(entry.ug).trim()
            if (ug.isEmpty() || ug.contains(' ') || ug.startsWith('-') || ug.startsWith('−')) {
                return@withContext EntryMorphologyState(
                    isInflectedSurface = false,
                    analysis = null,
                    resolvedLemma = null,
                    resolvedLemmaPos = entry.pos,
                    resolvedPossHint = "",
                    isVerifiedBaseRoot = false,
                )
            }
            val db = dictDbHelper.ensureReady()
            val verified = analyzeTokenVerified(db, ug)
            val flaggedLemma = entry.baseLemma.takeIf { it.isNotBlank() }
            if (verified != null || flaggedLemma != null) {
                val lemma = verified?.second ?: flaggedLemma!!
                val lemmaPos = lookupLexiconPos(db, lemma) ?: ""
                val possHint = queryPossHint(db, lemma)
                return@withContext EntryMorphologyState(
                    isInflectedSurface = true,
                    analysis = verified?.first,
                    resolvedLemma = lemma,
                    resolvedLemmaPos = lemmaPos,
                    resolvedPossHint = possHint,
                    isVerifiedBaseRoot = isKnownRoot(db, lemma),
                )
            }
            EntryMorphologyState(
                isInflectedSurface = false,
                analysis = null,
                resolvedLemma = null,
                resolvedLemmaPos = entry.pos,
                resolvedPossHint = queryPossHint(db, ug),
                isVerifiedBaseRoot = isKnownRoot(db, ug),
            )
        }

    private fun queryPossHint(db: SQLiteDatabase, word: String): String {
        return try {
            db.rawQuery("SELECT poss_hint FROM lexicon WHERE word = ? LIMIT 1", arrayOf(word))
                .use { c -> if (c.moveToFirst()) c.getString(0).orEmpty() else "" }
        } catch (_: Exception) {
            ""
        }
    }

    suspend fun getCachedAiExplanation(entryId: Long, localeTag: String): String? =
        withContext(Dispatchers.IO) {
            userDbHelper.getCachedExplanation(entryId.toString(), localeTag)
        }

    suspend fun saveAiExplanation(entryId: Long, localeTag: String, text: String) =
        withContext(Dispatchers.IO) {
            userDbHelper.saveExplanation(entryId.toString(), localeTag, text)
        }

    suspend fun getFavoriteIds(): Set<Long> = withContext(Dispatchers.IO) {
        userDbHelper.getFavoriteIds()
    }

    suspend fun toggleFavorite(entry: DictEntry): Boolean = withContext(Dispatchers.IO) {
        userDbHelper.toggleFavorite(
            entryId = entry.id,
            dir = entry.dir,
            ug = entry.ug,
            uly = entry.uly,
            zhSc = entry.zhSc,
            pinyin = entry.pinyin,
            body = entry.bodySc,
        )
    }

    suspend fun getFavorites(): List<DictEntry> = withContext(Dispatchers.IO) {
        val cc = getChineseConverter()
        userDbHelper.getFavorites().map { fav ->
            DictEntry(
                id = fav.id,
                dir = fav.dir,
                ug = fav.ug,
                uly = fav.uly,
                ipa = UyghurPhonetics.toIpa(fav.ug),
                syllables = UyghurPhonetics.toSyllables(fav.uly),
                zhSc = fav.zhSc,
                zhTc = cc.toTraditional(fav.zhSc),
                pinyin = fav.pinyin,
                bodySc = fav.body,
                bodyTc = if (fav.dir == 0) cc.toTraditional(fav.body) else fav.body,
            )
        }
    }

    suspend fun addHistory(query: String) = withContext(Dispatchers.IO) {
        userDbHelper.addHistory(query)
    }

    suspend fun getHistory(): List<String> = withContext(Dispatchers.IO) {
        userDbHelper.getHistory()
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        userDbHelper.clearHistory()
    }

    suspend fun recordViewedEntry(entry: DictEntry) = withContext(Dispatchers.IO) {
        userDbHelper.recordViewedEntry(
            entryId = entry.id,
            dir = entry.dir,
            ug = entry.ug,
            uly = entry.uly,
            zhSc = entry.zhSc,
            pinyin = entry.pinyin,
            body = entry.bodySc,
            pos = entry.pos,
            tagsCsv = entry.tags.joinToString(","),
            rankScore = entry.rankScore,
            noteKey = entry.noteKey,
            en = entry.en,
        )
    }

    suspend fun getViewedHistory(): List<DictEntry> = withContext(Dispatchers.IO) {
        val cc = getChineseConverter()
        userDbHelper.getViewedHistory().map { row ->
            DictEntry(
                id = row.id,
                dir = row.dir,
                ug = row.ug,
                uly = row.uly,
                ipa = UyghurPhonetics.toIpa(row.ug),
                syllables = UyghurPhonetics.toSyllables(row.uly),
                zhSc = row.zhSc,
                zhTc = cc.toTraditional(row.zhSc),
                pinyin = row.pinyin,
                bodySc = row.body,
                bodyTc = if (row.dir == 0) cc.toTraditional(row.body) else row.body,
                pos = row.pos,
                tags = if (row.tagsCsv.isBlank()) emptyList() else row.tagsCsv.split(',').filter { it.isNotBlank() },
                rankScore = row.rankScore,
                noteKey = row.noteKey,
                en = row.en,
            )
        }
    }

    suspend fun clearViewedHistory() = withContext(Dispatchers.IO) {
        userDbHelper.clearViewedHistory()
    }

    companion object {
        private const val ENTRY_COLS =
            "id, dir, ug, zh_sc, pinyin, body, pos, tags, rank_score, note_key, en, zh_pos, base_lemma"
    }
}
