package com.siqyin.anardictionary.data.repository

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import com.siqyin.anardictionary.core.chinese.ChineseConverter
import com.siqyin.anardictionary.core.uyghur.DetectedScript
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
)

data class SearchResponse(
    val query: String,
    val detectedScript: DetectedScript,
    val normalizedQuery: String,
    val entries: List<DictEntry>,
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

            val normalized: String
            when (script) {
                DetectedScript.CHINESE -> {
                    // Auto-normalize Traditional OR Simplified Chinese input to Simplified for lookup
                    normalized = cc.toSimplified(q)
                    // 1. Exact headword match
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE zh_sc = ? ORDER BY dir DESC, length(body) ASC LIMIT ?",
                        arrayOf(normalized, limit.toString()),
                    )
                    // 2. Prefix match
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE zh_sc LIKE ? AND zh_sc != ? ORDER BY dir DESC, length(zh_sc) ASC LIMIT ?",
                            arrayOf("$normalized%", normalized, rem.toString()),
                        )
                    }
                    // 3. Substring match on zh_sc or body (uy->zh definitions)
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE zh_sc LIKE ? OR (dir = 0 AND body LIKE ?) ORDER BY dir DESC, length(zh_sc) ASC LIMIT ?",
                            arrayOf("%$normalized%", "%$normalized%", rem.toString()),
                        )
                    }
                }

                DetectedScript.UYGHUR_ARABIC -> {
                    normalized = UyghurScriptConverter.normalizeArabic(q)
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE ug = ? ORDER BY dir ASC, length(body) ASC LIMIT ?",
                        arrayOf(normalized, limit.toString()),
                    )
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE ug LIKE ? AND ug != ? ORDER BY dir ASC, length(ug) ASC LIMIT ?",
                            arrayOf("$normalized%", normalized, rem.toString()),
                        )
                    }
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE ug LIKE ? ORDER BY dir ASC, length(ug) ASC LIMIT ?",
                            arrayOf("%$normalized%", rem.toString()),
                        )
                    }
                }

                DetectedScript.UYGHUR_LATIN -> {
                    normalized = UyghurScriptConverter.foldLatinToAscii(q)
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE uly_ascii = ? ORDER BY dir ASC, length(body) ASC LIMIT ?",
                        arrayOf(normalized, limit.toString()),
                    )
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE uly_ascii LIKE ? AND uly_ascii != ? ORDER BY dir ASC, length(uly_ascii) ASC LIMIT ?",
                            arrayOf("$normalized%", normalized, rem.toString()),
                        )
                    }
                    if (results.size < limit) {
                        val rem = limit - results.size
                        collect(
                            db, seen, results, limit, cc,
                            "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE uly_ascii LIKE ? ORDER BY dir ASC, length(uly_ascii) ASC LIMIT ?",
                            arrayOf("%$normalized%", rem.toString()),
                        )
                    }
                }

                DetectedScript.MIXED_OR_OTHER -> {
                    normalized = q
                    collect(
                        db, seen, results, limit, cc,
                        "SELECT id, dir, ug, zh_sc, pinyin, body FROM entries WHERE zh_sc LIKE ? OR ug LIKE ? OR uly_ascii LIKE ? LIMIT ?",
                        arrayOf("$q%", "$q%", "${q.lowercase()}%", limit.toString()),
                    )
                }
            }

            SearchResponse(
                query = q,
                detectedScript = script,
                normalizedQuery = normalized,
                entries = results,
            )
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
        )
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
}
