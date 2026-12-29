package com.siqyin.anardictionary.core.tts

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.LongBuffer
import java.security.MessageDigest
import kotlin.math.abs

/**
 * Offline Uyghur VITS neural TTS engine powered by ONNX Runtime (`com.microsoft.onnxruntime`).
 * Produces 16 kHz, mono, 16-bit signed little-endian PCM suitable for direct [android.media.AudioTrack] playback.
 */
class UyghurOnnxTtsEngine(private val context: Context) {

    private val mutex = Mutex()
    private var env: OrtEnvironment? = null
    private var session: OrtSession? = null
    private var loadedPath: String? = null

    private val cacheDir: File
        get() = File(context.cacheDir, "tts_cache")

    fun isLoaded(): Boolean = session != null

    suspend fun ensureLoaded(modelFile: File): Boolean = mutex.withLock {
        if (!modelFile.exists() || modelFile.length() < UyghurTtsModelManager.MIN_VALID_MODEL_SIZE) {
            return@withLock false
        }
        if (session != null && loadedPath == modelFile.absolutePath) {
            return@withLock true
        }
        closeSessionLocked()
        return@withLock try {
            val ortEnv = env ?: OrtEnvironment.getEnvironment().also { env = it }
            val opts = OrtSession.SessionOptions().apply {
                setIntraOpNumThreads(2)
                setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
            }
            val newSession = ortEnv.createSession(modelFile.absolutePath, opts)
            opts.close()
            session = newSession
            loadedPath = modelFile.absolutePath
            true
        } catch (_: Throwable) {
            closeSessionLocked()
            false
        }
    }

    suspend fun synthesizeToPcm16(rawText: String, modelFile: File): ByteArray? {
        val normalized = UyghurTtsNormalizer.normalizeToUyghurArabic(rawText)
        val chunks = UyghurTtsNormalizer.splitIntoChunks(normalized)
        if (chunks.isEmpty()) return null

        val cacheKey = sha256Hex(normalized)
        val cachedFile = File(cacheDir, "$cacheKey.pcm")
        if (cachedFile.exists() && cachedFile.length() > 0L) {
            runCatching {
                cachedFile.setLastModified(System.currentTimeMillis())
                return cachedFile.readBytes()
            }
        }

        val pcmBytes = mutex.withLock {
            if (session == null || loadedPath != modelFile.absolutePath) {
                val ok = try {
                    if (!modelFile.exists() || modelFile.length() < UyghurTtsModelManager.MIN_VALID_MODEL_SIZE) {
                        false
                    } else {
                        closeSessionLocked()
                        val ortEnv = env ?: OrtEnvironment.getEnvironment().also { env = it }
                        val opts = OrtSession.SessionOptions().apply {
                            setIntraOpNumThreads(2)
                            setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
                        }
                        val newSession = ortEnv.createSession(modelFile.absolutePath, opts)
                        opts.close()
                        session = newSession
                        loadedPath = modelFile.absolutePath
                        true
                    }
                } catch (_: Throwable) {
                    closeSessionLocked()
                    false
                }
                if (!ok) return@withLock null
            }

            val ortEnv = env ?: return@withLock null
            val ortSession = session ?: return@withLock null
            val out = ByteArrayOutputStream(chunks.size * UyghurTtsNormalizer.SAMPLE_RATE * 2)

            for (chunk in chunks) {
                val ids = UyghurTtsNormalizer.encodeToTokenIds(chunk.text, addBlank = ADD_BLANK)
                if (ids.isEmpty()) continue
                val shape = longArrayOf(1L, ids.size.toLong())
                val mask = LongArray(ids.size) { 1L }

                OnnxTensor.createTensor(ortEnv, LongBuffer.wrap(ids), shape).use { idsTensor ->
                    OnnxTensor.createTensor(ortEnv, LongBuffer.wrap(mask), shape).use { maskTensor ->
                        val inputs = mapOf(
                            "input_ids" to idsTensor,
                            "attention_mask" to maskTensor,
                        )
                        ortSession.run(inputs).use { results ->
                            val raw = results[0].value
                            val floats = extractFloatWaveform(raw) ?: return@use
                            appendPcm16(out, floats)
                        }
                    }
                }
                if (chunk.pauseAfterMs > 0) {
                    val silenceBytes = (UyghurTtsNormalizer.SAMPLE_RATE * 2 * chunk.pauseAfterMs) / 1000
                    out.write(ByteArray(silenceBytes))
                }
            }
            if (out.size() == 0) null else out.toByteArray()
        } ?: return null

        // Persist into bounded LRU disk cache
        runCatching {
            if (!cacheDir.exists()) cacheDir.mkdirs()
            cachedFile.writeBytes(pcmBytes)
            trimCacheIfNeeded()
        }
        return pcmBytes
    }

    suspend fun release() = mutex.withLock {
        closeSessionLocked()
    }

    fun clearCache() {
        runCatching {
            val dir = cacheDir
            if (dir.exists()) {
                dir.listFiles()?.forEach { f ->
                    if (f.isFile && f.name.endsWith(".pcm")) f.delete()
                }
            }
        }
    }

    private fun closeSessionLocked() {
        runCatching { session?.close() }
        session = null
        loadedPath = null
    }

    private fun extractFloatWaveform(value: Any?): FloatArray? = when (value) {
        is Array<*> -> (value.firstOrNull() as? FloatArray)
        is FloatArray -> value
        else -> null
    }

    private fun appendPcm16(out: ByteArrayOutputStream, floats: FloatArray) {
        var peak = 0f
        for (s in floats) {
            val a = abs(s)
            if (a > peak) peak = a
        }
        // MMS-TTS raw waveforms are typically quiet (peak ~0.15-0.37); boost gently up to 3x without clipping.
        val gain = when {
            peak > 0.90f -> 0.90f / peak
            peak > 0.05f -> (0.85f / peak).coerceAtMost(3.0f)
            else -> 1.0f
        }
        val buf = ByteArray(floats.size * 2)
        for (i in floats.indices) {
            val scaled = (floats[i] * gain).coerceIn(-1.0f, 1.0f)
            val pcm = (scaled * 32767.0f).toInt().toShort()
            buf[i * 2] = (pcm.toInt() and 0xFF).toByte()
            buf[i * 2 + 1] = ((pcm.toInt() ushr 8) and 0xFF).toByte()
        }
        out.write(buf)
    }

    private fun trimCacheIfNeeded() {
        val dir = cacheDir
        if (!dir.exists()) return
        val files = dir.listFiles()?.filter { it.isFile && it.name.endsWith(".pcm") } ?: return
        var total = files.sumOf { it.length() }
        if (total <= MAX_CACHE_BYTES) return
        val sorted = files.sortedBy { it.lastModified() }
        for (f in sorted) {
            if (total <= MAX_CACHE_TARGET_BYTES) break
            val len = f.length()
            if (f.delete()) total -= len
        }
    }

    private fun sha256Hex(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(text.toByteArray(Charsets.UTF_8))
        val hex = "0123456789abcdef"
        val sb = StringBuilder(bytes.size * 2)
        for (b in bytes) {
            val v = b.toInt() and 0xFF
            sb.append(hex[v ushr 4])
            sb.append(hex[v and 0x0F])
        }
        return sb.toString()
    }

    companion object {
        var ADD_BLANK = true
        private const val MAX_CACHE_BYTES = 25L * 1024L * 1024L
        private const val MAX_CACHE_TARGET_BYTES = 18L * 1024L * 1024L
    }
}
