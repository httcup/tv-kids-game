package com.example.tvgame.audio.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import com.example.tvgame.i18n.AppLanguage
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsKokoroModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

/**
 * Offline Piper (and Kokoro) via [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx).
 * Models are not in the APK; they must already be downloaded into [TtsVoicePackStorage].
 */
class PiperSherpaSpeaker(
    context: Context,
    private val catalog: TtsVoicePackCatalog = TtsVoicePackCatalog.load(context),
    private val storage: TtsVoicePackStorage = TtsVoicePackStorage(context),
    private val voiceAttributes: AudioAttributes
) : EmbeddedPiperSpeaker {

    private val executor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "piper-tts").apply { isDaemon = true }
    }

    private val requestSeq = AtomicLong(0L)
    private var loadedLanguage: AppLanguage? = null
    private var engine: OfflineTts? = null
    private var activeTrack: AudioTrack? = null

    override fun isReady(language: AppLanguage): Boolean =
        storage.modelDirectory(language, catalog) != null

    override fun speak(text: String, language: AppLanguage): Boolean {
        if (text.isBlank() || !isReady(language)) return false
        val seq = requestSeq.incrementAndGet()
        stopActiveTrack()
        executor.execute {
            if (seq != requestSeq.get()) return@execute
            runCatching {
                val tts = engineFor(language) ?: return@runCatching
                if (seq != requestSeq.get()) return@runCatching
                val speed = if (language == AppLanguage.EN) 0.90f else 0.92f
                val audio = tts.generate(text, 0, speed)
                if (seq != requestSeq.get()) return@runCatching
                playPcm(audio.samples, audio.sampleRate, seq)
            }
        }
        return true
    }

    override fun stop() {
        requestSeq.incrementAndGet()
        stopActiveTrack()
    }

    private fun stopActiveTrack() {
        runCatching {
            val track = activeTrack
            activeTrack = null
            if (track != null && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.pause()
                track.flush()
            }
            track?.release()
        }
    }

    override fun release() {
        stop()
        executor.execute {
            runCatching { engine?.release() }
            engine = null
            loadedLanguage = null
        }
        executor.shutdown()
    }

    private fun engineFor(language: AppLanguage): OfflineTts? {
        if (loadedLanguage == language && engine != null) return engine
        val entry = catalog.entryFor(language) ?: return null
        val dir = storage.modelDirectory(language, catalog) ?: return null
        runCatching { engine?.release() }
        engine = null
        loadedLanguage = null
        val created = runCatching { createEngine(entry, dir) }.getOrNull() ?: return null
        engine = created
        loadedLanguage = language
        return created
    }

    private fun createEngine(entry: TtsVoicePackEntry, dir: File): OfflineTts {
        val model = OfflineTtsModelConfig().apply {
            numThreads = 2
            debug = false
            provider = "cpu"
            when (entry.modelType.lowercase()) {
                "kokoro" -> kokoro = OfflineTtsKokoroModelConfig().apply {
                    this.model = File(dir, entry.modelFile).absolutePath
                    tokens = File(dir, entry.tokensFile).absolutePath
                    if (entry.voicesFile.isNotBlank()) {
                        voices = File(dir, entry.voicesFile).absolutePath
                    }
                    if (entry.lexiconFile.isNotBlank()) {
                        lexicon = File(dir, entry.lexiconFile).absolutePath
                    }
                    if (entry.dataDir.isNotBlank()) {
                        dataDir = File(dir, entry.dataDir).absolutePath
                    }
                    lengthScale = entry.lengthScale
                }
                else -> vits = OfflineTtsVitsModelConfig().apply {
                    this.model = File(dir, entry.modelFile).absolutePath
                    tokens = File(dir, entry.tokensFile).absolutePath
                    if (entry.lexiconFile.isNotBlank()) {
                        lexicon = File(dir, entry.lexiconFile).absolutePath
                    }
                    if (entry.dataDir.isNotBlank()) {
                        dataDir = File(dir, entry.dataDir).absolutePath
                    }
                    lengthScale = entry.lengthScale
                }
            }
        }
        val config = OfflineTtsConfig().apply {
            this.model = model
            maxNumSentences = 1
        }
        return OfflineTts(null, config)
    }

    private fun playPcm(samples: FloatArray, sampleRate: Int, seq: Long) {
        if (samples.isEmpty() || sampleRate <= 0 || seq != requestSeq.get()) return
        stopActiveTrack()
        val shorts = ShortArray(samples.size) { i ->
            (samples[i].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(shorts.size * 2)
        val format = AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioTrack.Builder()
                .setAudioAttributes(voiceAttributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } else {
            @Suppress("DEPRECATION")
            AudioTrack(
                voiceAttributes,
                format,
                minBuf,
                AudioTrack.MODE_STATIC,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            )
        }
        if (track.state != AudioTrack.STATE_INITIALIZED) {
            track.release()
            return
        }
        if (seq != requestSeq.get()) {
            track.release()
            return
        }
        activeTrack = track
        track.write(shorts, 0, shorts.size)
        track.play()
        val durationMs = (shorts.size * 1000L) / sampleRate + 120L
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (activeTrack === track) {
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
                activeTrack = null
            }
        }, durationMs)
    }
}
