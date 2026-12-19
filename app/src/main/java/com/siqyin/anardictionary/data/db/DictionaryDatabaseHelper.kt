package com.siqyin.anardictionary.data.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.GZIPInputStream

sealed class DbInitState {
    data object Idle : DbInitState()
    data class Extracting(val progress: Float) : DbInitState()
    data class Ready(val totalEntries: Int) : DbInitState()
    data class Error(val message: String) : DbInitState()
}

/**
 * Manages the bundled offline dictionary SQLite database (`assets/anar_dict.db.gz`),
 * extracting it cleanly on first launch or schema version upgrade.
 */
class DictionaryDatabaseHelper(private val context: Context) {

    private val dbFile: File = context.getDatabasePath(DB_NAME)
    private val versionFile: File = File(dbFile.parentFile, "$DB_NAME.version")

    @Volatile
    private var database: SQLiteDatabase? = null

    private val _initState = MutableStateFlow<DbInitState>(DbInitState.Idle)
    val initState: StateFlow<DbInitState> = _initState.asStateFlow()

    suspend fun ensureReady(): SQLiteDatabase = withContext(Dispatchers.IO) {
        database?.let { if (it.isOpen) return@withContext it }

        synchronized(this@DictionaryDatabaseHelper) {
            database?.let { if (it.isOpen) return@withContext it }

            val currentVer = if (versionFile.exists()) versionFile.readText().trim() else ""
            if (!dbFile.exists() || dbFile.length() == 0L || currentVer != DB_VERSION) {
                extractAssetDb()
            }
            val db = SQLiteDatabase.openDatabase(
                dbFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY,
            )
            val total = try {
                db.rawQuery("SELECT COUNT(*) FROM entries", null).use { c ->
                    if (c.moveToFirst()) c.getInt(0) else 0
                }
            } catch (_: Exception) {
                0
            }
            database = db
            _initState.value = DbInitState.Ready(total)
            return@withContext db
        }
    }

    private fun extractAssetDb() {
        dbFile.parentFile?.mkdirs()
        val tmpFile = File(dbFile.parentFile, "$DB_NAME.tmp")
        if (tmpFile.exists()) tmpFile.delete()

        val assetSize = try {
            context.assets.openFd(ASSET_NAME).use { it.length }
        } catch (_: Exception) {
            -1L
        }
        // Estimate decompressed size (~3.2x gzip) purely for smooth UI progress bar
        val estimatedTotal = if (assetSize > 0) assetSize * 3.2f else 60f * 1024f * 1024f
        var written = 0L

        _initState.value = DbInitState.Extracting(0f)
        context.assets.open(ASSET_NAME).use { raw ->
            GZIPInputStream(BufferedInputStream(raw, 64 * 1024)).use { gz ->
                BufferedOutputStream(FileOutputStream(tmpFile), 64 * 1024).use { out ->
                    val buf = ByteArray(64 * 1024)
                    var lastEmit = 0L
                    while (true) {
                        val read = gz.read(buf)
                        if (read <= 0) break
                        out.write(buf, 0, read)
                        written += read
                        if (written - lastEmit >= 512 * 1024) {
                            lastEmit = written
                            val p = (written.toFloat() / estimatedTotal).coerceIn(0.02f, 0.98f)
                            _initState.value = DbInitState.Extracting(p)
                        }
                    }
                    out.flush()
                }
            }
        }
        if (dbFile.exists()) dbFile.delete()
        if (!tmpFile.renameTo(dbFile)) {
            tmpFile.copyTo(dbFile, overwrite = true)
            tmpFile.delete()
        }
        versionFile.writeText(DB_VERSION)
        _initState.value = DbInitState.Extracting(1f)
    }

    companion object {
        private const val DB_NAME = "anar_dict.db"
        private const val ASSET_NAME = "anar_dict.db.gz"
        private const val DB_VERSION = "1"
    }
}
