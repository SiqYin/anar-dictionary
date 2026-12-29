package com.siqyin.anardictionary.core.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface SpeechUiState {
    data object Idle : SpeechUiState
    data class Synthesizing(val itemKey: String) : SpeechUiState
    data class Playing(val itemKey: String) : SpeechUiState
}

/**
 * Unified speech playback controller for Anar Dictionary:
 *  - Uyghur (UEY or ULY) -> offline Meta MMS-TTS VITS model via [UyghurOnnxTtsEngine] + [AudioTrack].
 *  - Chinese (SC/TC), English, Japanese -> Android built-in [TextToSpeech].
 */
class AnarSpeechController(
    private val context: Context,
    val modelManager: UyghurTtsModelManager,
    private val engine: UyghurOnnxTtsEngine,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var activeJob: Job? = null
    private var activeTrack: AudioTrack? = null
    private var systemTts: TextToSpeech? = null
    private var systemTtsReady = false
    private var pendingSystemSpeech: Triple<String, Locale, String>? = null

    private val _speechState = MutableStateFlow<SpeechUiState>(SpeechUiState.Idle)
    val speechState: StateFlow<SpeechUiState> = _speechState.asStateFlow()

    val voicePackState: StateFlow<VoicePackState> = modelManager.state

    /**
     * Pronounces Uyghur text offline. Returns `false` if the optional voice pack is not yet
     * installed so the caller can prompt the user to download it.
     */
    fun speakUyghur(text: String, itemKey: String): Boolean {
        val current = _speechState.value
        if ((current is SpeechUiState.Synthesizing && current.itemKey == itemKey) ||
            (current is SpeechUiState.Playing && current.itemKey == itemKey)
        ) {
            stop()
            return true
        }
        if (text.isBlank()) return true
        if (!modelManager.isModelInstalled()) return false

        stop()
        _speechState.value = SpeechUiState.Synthesizing(itemKey)
        val modelFile = modelManager.modelFile()
        activeJob = scope.launch {
            try {
                val pcm = engine.synthesizeToPcm16(text, modelFile)
                if (!isActive || pcm == null || pcm.isEmpty()) {
                    if (_speechState.value == SpeechUiState.Synthesizing(itemKey)) {
                        _speechState.value = SpeechUiState.Idle
                    }
                    return@launch
                }
                playPcm16(pcm, itemKey)
            } catch (_: Throwable) {
                if (_speechState.value == SpeechUiState.Synthesizing(itemKey) ||
                    _speechState.value == SpeechUiState.Playing(itemKey)
                ) {
                    _speechState.value = SpeechUiState.Idle
                }
            }
        }
        return true
    }

    /** Pronounces Chinese, English, or Japanese text using Android's built-in TTS engine. */
    fun speakSystemText(text: String, locale: Locale, itemKey: String) {
        val current = _speechState.value
        if ((current is SpeechUiState.Synthesizing && current.itemKey == itemKey) ||
            (current is SpeechUiState.Playing && current.itemKey == itemKey)
        ) {
            stop()
            return
        }
        if (text.isBlank()) return

        stop()
        _speechState.value = SpeechUiState.Synthesizing(itemKey)
        if (systemTts == null) {
            pendingSystemSpeech = Triple(text, locale, itemKey)
            systemTts = TextToSpeech(context.applicationContext) { status ->
                systemTtsReady = (status == TextToSpeech.SUCCESS)
                val pending = pendingSystemSpeech
                pendingSystemSpeech = null
                if (systemTtsReady && pending != null) {
                    enqueueSystemTts(pending.first, pending.second, pending.third)
                } else {
                    _speechState.value = SpeechUiState.Idle
                }
            }.apply {
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (utteranceId != null) {
                            _speechState.value = SpeechUiState.Playing(utteranceId)
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        val st = _speechState.value
                        if ((st is SpeechUiState.Playing && st.itemKey == utteranceId) ||
                            (st is SpeechUiState.Synthesizing && st.itemKey == utteranceId)
                        ) {
                            _speechState.value = SpeechUiState.Idle
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        onDone(utteranceId)
                    }
                })
            }
        } else if (systemTtsReady) {
            enqueueSystemTts(text, locale, itemKey)
        } else {
            pendingSystemSpeech = Triple(text, locale, itemKey)
        }
    }

    private fun enqueueSystemTts(text: String, locale: Locale, itemKey: String) {
        val tts = systemTts ?: return
        runCatching {
            tts.language = locale
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, itemKey)
        }.onFailure {
            _speechState.value = SpeechUiState.Idle
        }
    }

    private fun playPcm16(pcm: ByteArray, itemKey: String) {
        val sr = UyghurTtsNormalizer.SAMPLE_RATE
        val minBuf = AudioTrack.getMinBufferSize(
            sr,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(4096)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sr)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setBufferSizeInBytes(minBuf.coerceAtMost(pcm.size.coerceAtLeast(minBuf)))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        activeTrack = track
        _speechState.value = SpeechUiState.Playing(itemKey)
        try {
            track.play()
            var offset = 0
            val chunkSize = 4096
            while (offset < pcm.size && activeTrack === track) {
                val len = minOf(chunkSize, pcm.size - offset)
                val written = track.write(pcm, offset, len)
                if (written <= 0) break
                offset += written
            }
            if (activeTrack === track) {
                // Allow the final buffered frame to play out cleanly
                Thread.sleep(120L)
            }
        } catch (_: Throwable) {
            // Stopped or interrupted
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
            if (activeTrack === track) activeTrack = null
            val st = _speechState.value
            if ((st is SpeechUiState.Playing && st.itemKey == itemKey) ||
                (st is SpeechUiState.Synthesizing && st.itemKey == itemKey)
            ) {
                _speechState.value = SpeechUiState.Idle
            }
        }
    }

    fun stop() {
        activeJob?.cancel()
        activeJob = null
        val t = activeTrack
        activeTrack = null
        if (t != null) {
            runCatching { t.pause() }
            runCatching { t.flush() }
            runCatching { t.stop() }
            runCatching { t.release() }
        }
        pendingSystemSpeech = null
        runCatching { systemTts?.stop() }
        _speechState.value = SpeechUiState.Idle
    }

    companion object {
        const val TEST_SAMPLE_TEXT = "ئەسسالامۇ ئەلەيكۇم، ئانار لۇغىتىگە خۇش كەپسىز."
    }
}
