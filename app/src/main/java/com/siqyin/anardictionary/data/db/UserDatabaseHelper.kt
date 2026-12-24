package com.siqyin.anardictionary.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Small writable user DB stored separately from the read-only dictionary DB
 * so dictionary updates never wipe favorites or search history.
 */
class UserDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "anar_user.db", null, 4) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE favorites (
                entry_id INTEGER PRIMARY KEY,
                dir INTEGER NOT NULL,
                ug TEXT NOT NULL,
                uly TEXT NOT NULL,
                zh_sc TEXT NOT NULL,
                pinyin TEXT NOT NULL,
                body TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE history (
                query TEXT PRIMARY KEY,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS ai_explanations (
                entry_key TEXT PRIMARY KEY,
                locale_tag TEXT NOT NULL,
                explanation TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS viewed_history (
                entry_id INTEGER PRIMARY KEY,
                dir INTEGER NOT NULL,
                ug TEXT NOT NULL,
                uly TEXT NOT NULL,
                zh_sc TEXT NOT NULL,
                pinyin TEXT NOT NULL,
                body TEXT NOT NULL,
                pos TEXT NOT NULL DEFAULT '',
                tags TEXT NOT NULL DEFAULT '',
                rank_score INTEGER NOT NULL DEFAULT 50,
                note_key TEXT NOT NULL DEFAULT '',
                en TEXT NOT NULL DEFAULT '',
                viewed_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS ai_explanations (
                    entry_key TEXT PRIMARY KEY,
                    locale_tag TEXT NOT NULL,
                    explanation TEXT NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }
        if (oldVersion < 3) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS viewed_history (
                    entry_id INTEGER PRIMARY KEY,
                    dir INTEGER NOT NULL,
                    ug TEXT NOT NULL,
                    uly TEXT NOT NULL,
                    zh_sc TEXT NOT NULL,
                    pinyin TEXT NOT NULL,
                    body TEXT NOT NULL,
                    pos TEXT NOT NULL DEFAULT '',
                    tags TEXT NOT NULL DEFAULT '',
                    rank_score INTEGER NOT NULL DEFAULT 50,
                    note_key TEXT NOT NULL DEFAULT '',
                    en TEXT NOT NULL DEFAULT '',
                    viewed_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
        } else if (oldVersion < 4) {
            try {
                db.execSQL("ALTER TABLE viewed_history ADD COLUMN en TEXT NOT NULL DEFAULT ''")
            } catch (_: Exception) {
                // Column already exists
            }
        }
    }

    fun isFavorite(entryId: Long): Boolean {
        return readableDatabase.rawQuery(
            "SELECT 1 FROM favorites WHERE entry_id = ? LIMIT 1",
            arrayOf(entryId.toString()),
        ).use { it.moveToFirst() }
    }

    fun getFavoriteIds(): Set<Long> {
        val ids = HashSet<Long>()
        readableDatabase.rawQuery("SELECT entry_id FROM favorites", null).use { c ->
            while (c.moveToNext()) ids.add(c.getLong(0))
        }
        return ids
    }

    fun toggleFavorite(
        entryId: Long,
        dir: Int,
        ug: String,
        uly: String,
        zhSc: String,
        pinyin: String,
        body: String,
    ): Boolean {
        val db = writableDatabase
        return if (isFavorite(entryId)) {
            db.delete("favorites", "entry_id = ?", arrayOf(entryId.toString()))
            false
        } else {
            val cv = ContentValues().apply {
                put("entry_id", entryId)
                put("dir", dir)
                put("ug", ug)
                put("uly", uly)
                put("zh_sc", zhSc)
                put("pinyin", pinyin)
                put("body", body)
                put("created_at", System.currentTimeMillis())
            }
            db.insertWithOnConflict("favorites", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            true
        }
    }

    fun getFavorites(limit: Int = 200): List<RawFavorite> {
        val list = mutableListOf<RawFavorite>()
        readableDatabase.rawQuery(
            "SELECT entry_id, dir, ug, uly, zh_sc, pinyin, body FROM favorites ORDER BY created_at DESC LIMIT ?",
            arrayOf(limit.toString()),
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    RawFavorite(
                        id = c.getLong(0),
                        dir = c.getInt(1),
                        ug = c.getString(2),
                        uly = c.getString(3),
                        zhSc = c.getString(4),
                        pinyin = c.getString(5),
                        body = c.getString(6),
                    )
                )
            }
        }
        return list
    }

    fun addHistory(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val cv = ContentValues().apply {
            put("query", trimmed)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("history", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        writableDatabase.execSQL(
            """
            DELETE FROM history WHERE query NOT IN (
                SELECT query FROM history ORDER BY updated_at DESC LIMIT 30
            )
            """.trimIndent()
        )
    }

    fun getHistory(limit: Int = 15): List<String> {
        val list = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT query FROM history ORDER BY updated_at DESC LIMIT ?",
            arrayOf(limit.toString()),
        ).use { c ->
            while (c.moveToNext()) list.add(c.getString(0))
        }
        return list
    }

    fun clearHistory() {
        writableDatabase.delete("history", null, null)
    }

    fun getCachedExplanation(entryKey: String, localeTag: String): String? {
        return readableDatabase.rawQuery(
            "SELECT explanation FROM ai_explanations WHERE entry_key = ? AND locale_tag = ? LIMIT 1",
            arrayOf(entryKey, localeTag),
        ).use { c -> if (c.moveToFirst()) c.getString(0) else null }
    }

    fun saveExplanation(entryKey: String, localeTag: String, explanation: String) {
        val cv = ContentValues().apply {
            put("entry_key", entryKey)
            put("locale_tag", localeTag)
            put("explanation", explanation)
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("ai_explanations", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun recordViewedEntry(
        entryId: Long,
        dir: Int,
        ug: String,
        uly: String,
        zhSc: String,
        pinyin: String,
        body: String,
        pos: String,
        tagsCsv: String,
        rankScore: Int,
        noteKey: String,
        en: String,
    ) {
        val cv = ContentValues().apply {
            put("entry_id", entryId)
            put("dir", dir)
            put("ug", ug)
            put("uly", uly)
            put("zh_sc", zhSc)
            put("pinyin", pinyin)
            put("body", body)
            put("pos", pos)
            put("tags", tagsCsv)
            put("rank_score", rankScore)
            put("note_key", noteKey)
            put("en", en)
            put("viewed_at", System.currentTimeMillis())
        }
        val db = writableDatabase
        db.insertWithOnConflict("viewed_history", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        db.execSQL(
            """
            DELETE FROM viewed_history WHERE entry_id NOT IN (
                SELECT entry_id FROM viewed_history ORDER BY viewed_at DESC LIMIT 200
            )
            """.trimIndent()
        )
    }

    fun getViewedHistory(limit: Int = 200): List<RawViewedEntry> {
        val list = mutableListOf<RawViewedEntry>()
        readableDatabase.rawQuery(
            """
            SELECT entry_id, dir, ug, uly, zh_sc, pinyin, body, pos, tags, rank_score, note_key, en
            FROM viewed_history ORDER BY viewed_at DESC LIMIT ?
            """.trimIndent(),
            arrayOf(limit.toString()),
        ).use { c ->
            while (c.moveToNext()) {
                list.add(
                    RawViewedEntry(
                        id = c.getLong(0),
                        dir = c.getInt(1),
                        ug = c.getString(2),
                        uly = c.getString(3),
                        zhSc = c.getString(4),
                        pinyin = c.getString(5),
                        body = c.getString(6),
                        pos = c.getString(7).orEmpty(),
                        tagsCsv = c.getString(8).orEmpty(),
                        rankScore = c.getInt(9),
                        noteKey = c.getString(10).orEmpty(),
                        en = c.getString(11).orEmpty(),
                    )
                )
            }
        }
        return list
    }

    fun clearViewedHistory() {
        writableDatabase.delete("viewed_history", null, null)
    }

    data class RawViewedEntry(
        val id: Long,
        val dir: Int,
        val ug: String,
        val uly: String,
        val zhSc: String,
        val pinyin: String,
        val body: String,
        val pos: String,
        val tagsCsv: String,
        val rankScore: Int,
        val noteKey: String,
        val en: String,
    )

    data class RawFavorite(
        val id: Long,
        val dir: Int,
        val ug: String,
        val uly: String,
        val zhSc: String,
        val pinyin: String,
        val body: String,
    )
}
