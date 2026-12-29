package com.siqyin.anardictionary.core.tts

import android.content.Context
import android.net.Uri
import android.os.StatFs
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicBoolean

enum class VoicePackError { NO_SPACE, NETWORK, VERIFY_FAILED, INVALID_FILE }

sealed interface VoicePackState {
    data class NotInstalled(val resumableBytes: Long = 0L) : VoicePackState
    data class Installed(val sizeBytes: Long, val loaded: Boolean) : VoicePackState
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long,
        val speedBytesPerSec: Long,
        val sourceName: String,
    ) : VoicePackState
    data object Verifying : VoicePackState
    data object Importing : VoicePackState
    data class Error(
        val reason: VoicePackError,
        val detail: String = "",
        val resumableBytes: Long = 0L,
    ) : VoicePackState
}

/**
 * Manages the optional offline Uyghur VITS ONNX voice pack (`mms_tts_uig.onnx`).
 * Supports resumable multi-source download, HTTP 301/302/303/307/308 redirects,
 * free-space check, SHA-256 verification, atomic install, SAF local import,
 * hot-loading into [UyghurOnnxTtsEngine], and thread-safe deletion.
 */
class UyghurTtsModelManager(
    private val context: Context,
    private val engine: UyghurOnnxTtsEngine,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val busy = AtomicBoolean(false)
    private val cancelRequested = AtomicBoolean(false)

    private val _state = MutableStateFlow<VoicePackState>(VoicePackState.NotInstalled())
    val state: StateFlow<VoicePackState> = _state.asStateFlow()

    init {
        refreshState()
    }

    fun modelDir(): File = File(context.filesDir, "tts")
    fun modelFile(): File = File(modelDir(), MODEL_FILENAME)
    fun partFile(): File = File(modelDir(), MODEL_PART_FILENAME)

    fun isModelInstalled(): Boolean {
        val f = modelFile()
        return f.exists() && f.length() >= MIN_VALID_MODEL_SIZE
    }

    fun refreshState() {
        if (busy.get()) return
        val f = modelFile()
        if (f.exists() && f.length() >= MIN_VALID_MODEL_SIZE) {
            _state.value = VoicePackState.Installed(sizeBytes = f.length(), loaded = engine.isLoaded())
        } else {
            val part = partFile()
            val resumable = if (part.exists()) part.length().coerceAtLeast(0L) else 0L
            _state.value = VoicePackState.NotInstalled(resumableBytes = resumable)
        }
    }

    fun startDownload() {
        if (!busy.compareAndSet(false, true)) return
        cancelRequested.set(false)

        scope.launch {
            try {
                if (isModelInstalled()) {
                    val f = modelFile()
                    val loaded = engine.ensureLoaded(f)
                    _state.value = VoicePackState.Installed(f.length(), loaded)
                    return@launch
                }

                val dir = modelDir()
                if (!dir.exists()) dir.mkdirs()
                val part = partFile()
                val dst = modelFile()

                if (EXPECTED_MODEL_SIZE > 0L && part.exists() && part.length() > EXPECTED_MODEL_SIZE) {
                    runCatching { part.delete() }
                }

                val existingBytes = if (part.exists()) part.length() else 0L
                val remaining = (EXPECTED_MODEL_SIZE - existingBytes).coerceAtLeast(0L)
                val available = runCatching { StatFs(context.filesDir.absolutePath).availableBytes }
                    .getOrDefault(Long.MAX_VALUE)
                if (available < remaining + FREE_SPACE_HEADROOM_BYTES) {
                    _state.value = VoicePackState.Error(VoicePackError.NO_SPACE, resumableBytes = existingBytes)
                    return@launch
                }

                if (EXPECTED_MODEL_SIZE <= 0L || existingBytes != EXPECTED_MODEL_SIZE) {
                    val ok = downloadFromSources(part)
                    if (cancelRequested.get()) {
                        _state.value = VoicePackState.NotInstalled(if (part.exists()) part.length() else 0L)
                        return@launch
                    }
                    if (!ok) {
                        _state.value = VoicePackState.Error(
                            reason = VoicePackError.NETWORK,
                            resumableBytes = if (part.exists()) part.length() else 0L,
                        )
                        return@launch
                    }
                }

                _state.value = VoicePackState.Verifying
                if (EXPECTED_MODEL_SHA256.isNotEmpty()) {
                    val sha = computeSha256(part)
                    if (!sha.equals(EXPECTED_MODEL_SHA256, ignoreCase = true)) {
                        runCatching { part.delete() }
                        _state.value = VoicePackState.Error(VoicePackError.VERIFY_FAILED)
                        return@launch
                    }
                }

                engine.release()
                if (dst.exists()) runCatching { dst.delete() }
                if (!part.renameTo(dst)) {
                    part.copyTo(dst, overwrite = true)
                    part.delete()
                }
                val loaded = engine.ensureLoaded(dst)
                _state.value = VoicePackState.Installed(dst.length(), loaded)
            } catch (t: Throwable) {
                val part = partFile()
                _state.value = VoicePackState.Error(
                    reason = VoicePackError.NETWORK,
                    detail = t.message.orEmpty(),
                    resumableBytes = if (part.exists()) part.length() else 0L,
                )
            } finally {
                busy.set(false)
            }
        }
    }

    fun cancelDownload() {
        cancelRequested.set(true)
    }

    fun importLocalModel(uri: Uri) {
        if (!busy.compareAndSet(false, true)) return
        cancelRequested.set(false)
        _state.value = VoicePackState.Importing

        scope.launch {
            try {
                val dir = modelDir()
                if (!dir.exists()) dir.mkdirs()
                val part = partFile()
                val dst = modelFile()

                val input = context.contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("Unable to open selected file")
                input.use { src ->
                    FileOutputStream(part, false).use { out ->
                        src.copyTo(out, 64 * 1024)
                    }
                }

                if (!part.exists() || part.length() < MIN_VALID_MODEL_SIZE) {
                    runCatching { part.delete() }
                    _state.value = VoicePackState.Error(VoicePackError.INVALID_FILE)
                    return@launch
                }

                engine.release()
                if (dst.exists()) runCatching { dst.delete() }
                if (!part.renameTo(dst)) {
                    part.copyTo(dst, overwrite = true)
                    part.delete()
                }

                val loaded = engine.ensureLoaded(dst)
                if (!loaded) {
                    runCatching { dst.delete() }
                    _state.value = VoicePackState.Error(VoicePackError.INVALID_FILE)
                    return@launch
                }
                engine.clearCache()
                _state.value = VoicePackState.Installed(dst.length(), true)
            } catch (t: Throwable) {
                runCatching { partFile().delete() }
                _state.value = VoicePackState.Error(
                    reason = VoicePackError.INVALID_FILE,
                    detail = t.message.orEmpty(),
                )
            } finally {
                busy.set(false)
            }
        }
    }

    fun deleteModel() {
        cancelRequested.set(true)
        scope.launch {
            engine.release()
            engine.clearCache()
            runCatching { partFile().delete() }
            runCatching { modelFile().delete() }
            _state.value = VoicePackState.NotInstalled(0L)
        }
    }

    private fun downloadFromSources(part: File): Boolean {
        for (source in SOURCES) {
            if (cancelRequested.get()) return false
            if (tryDownloadSingleSource(source, part)) return true
            if (cancelRequested.get()) return false
        }
        return false
    }

    private fun tryDownloadSingleSource(source: Source, part: File): Boolean {
        var rangeStart = if (part.exists()) part.length() else 0L
        var conn: HttpURLConnection? = null
        try {
            conn = openWithRedirects(source.url, rangeStart)
            val code = conn.responseCode
            val append: Boolean
            val totalBytes: Long
            when {
                code == HttpURLConnection.HTTP_PARTIAL && rangeStart > 0L -> {
                    append = true
                    val len = parseContentLength(conn)
                    totalBytes = if (len > 0L) rangeStart + len else EXPECTED_MODEL_SIZE
                }
                code == HttpURLConnection.HTTP_OK -> {
                    append = false
                    rangeStart = 0L
                    val len = parseContentLength(conn)
                    totalBytes = if (len > 0L) len else EXPECTED_MODEL_SIZE
                }
                code == 416 && EXPECTED_MODEL_SIZE > 0L && part.exists() && part.length() == EXPECTED_MODEL_SIZE -> {
                    return true
                }
                else -> return false
            }

            var downloaded = rangeStart
            val buf = ByteArray(64 * 1024)
            var lastEmitAt = 0L
            var speedWindowStart = SystemClock.elapsedRealtime()
            var speedWindowBytes = 0L
            var currentSpeed = 0L

            _state.value = VoicePackState.Downloading(downloaded, totalBytes, 0L, source.name)

            conn.inputStream.use { input ->
                FileOutputStream(part, append).use { out ->
                    while (!cancelRequested.get()) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        downloaded += n
                        speedWindowBytes += n

                        val now = SystemClock.elapsedRealtime()
                        val elapsed = now - speedWindowStart
                        if (elapsed >= 600L) {
                            val instant = (speedWindowBytes * 1000L) / elapsed
                            currentSpeed = if (currentSpeed == 0L) instant else (currentSpeed * 6 + instant * 4) / 10
                            speedWindowStart = now
                            speedWindowBytes = 0L
                        }
                        if (now - lastEmitAt >= 150L) {
                            lastEmitAt = now
                            _state.value = VoicePackState.Downloading(downloaded, totalBytes, currentSpeed, source.name)
                        }
                    }
                    out.flush()
                }
            }

            if (cancelRequested.get()) return false
            return (EXPECTED_MODEL_SIZE > 0L && downloaded >= EXPECTED_MODEL_SIZE) ||
                (totalBytes > 0L && downloaded >= totalBytes)
        } catch (_: Throwable) {
            return false
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseContentLength(conn: HttpURLConnection): Long =
        runCatching { conn.getHeaderField("Content-Length")?.trim()?.toLong() ?: -1L }.getOrDefault(-1L)

    private fun openWithRedirects(initialUrl: String, rangeStart: Long): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(10) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 20_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "AnarDictionary/1.3.0")
                setRequestProperty("Accept-Encoding", "identity")
                if (rangeStart > 0L) {
                    setRequestProperty("Range", "bytes=$rangeStart-")
                }
            }
            val code = conn.responseCode
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (loc.isNullOrBlank()) throw IllegalStateException("Redirect missing Location ($code)")
                currentUrl = URL(URL(currentUrl), loc).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading voice pack")
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(64 * 1024)
        file.inputStream().use { input ->
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                digest.update(buf, 0, n)
            }
        }
        val bytes = digest.digest()
        val sb = StringBuilder(bytes.size * 2)
        val hex = "0123456789abcdef"
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            sb.append(hex[v ushr 4])
            sb.append(hex[v and 0x0F])
        }
        return sb.toString()
    }

    private data class Source(val name: String, val url: String)

    companion object {
        const val MODEL_FILENAME = "mms_tts_uig.onnx"
        const val MODEL_PART_FILENAME = "mms_tts_uig.onnx.part"
        const val MIN_VALID_MODEL_SIZE = 10_000_000L
        const val FREE_SPACE_HEADROOM_BYTES = 64L * 1024L * 1024L

        const val EXPECTED_MODEL_SIZE = 114_306_719L
        const val EXPECTED_MODEL_SHA256 = "31bde98084e7f67dd864410add5a1c0032613425990376469a5796dccd38b730"

        private val SOURCES = listOf(
            Source(
                name = "GitHub Releases",
                url = "https://github.com/SiqYin/anar-dictionary/releases/download/tts-models-v1/$MODEL_FILENAME",
            ),
        )
    }
}
