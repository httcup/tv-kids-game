package com.example.tvgame.audio.tts

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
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
    private val mainHandler = Handler(Looper.getMainLooper())
    private val trackLock = Any()
    private var loadedLanguage: AppLanguage? = null
    private var engine: OfflineTts? = null
    @Volatile
    private var activeTrack: AudioTrack? = null

    @Volatile
    private var activeSynthesisSeq: Long = 0L

    @Volatile
    private var trackPlaybackEndMonoMs: Long = 0L

    override fun isReady(language: AppLanguage): Boolean =
        storage.modelDirectory(language, catalog) != null

    override fun tracksPlaybackState(): Boolean = true

    override fun remainingPlaybackMs(): Long {
        val rem = trackPlaybackEndMonoMs - nowMonoMs()
        return if (rem > 0L) rem else 0L
    }

    override fun isSpeaking(): Boolean {
        val curSeq = requestSeq.get()
        if (curSeq != 0L && activeSynthesisSeq == curSeq) return true
        return remainingPlaybackMs() > 0L
    }

    override fun speak(
        text: String,
        language: AppLanguage,
        onFailure: (() -> Unit)?
    ): Boolean {
        if (text.isBlank() || !isReady(language)) return false
        val seq = requestSeq.incrementAndGet()
        stopActiveTrack()
        activeSynthesisSeq = seq
        executor.execute {
            if (seq != requestSeq.get()) {
                if (activeSynthesisSeq == seq) activeSynthesisSeq = 0L
                return@execute
            }
            val produced = runCatching {
                val tts = engineFor(language) ?: return@runCatching false
                if (seq != requestSeq.get()) return@runCatching true
                val speed = if (language == AppLanguage.EN) 0.90f else 0.92f
                val audio = tts.generate(text, 0, speed)
                if (seq != requestSeq.get()) return@runCatching true
                if (audio.samples.isEmpty()) {
                    Log.w(
                        TAG,
                        "Piper returned empty audio language=$language " +
                            "(sherpa-onnx 2.x ignores vits dataDir; needs phoneme_codepoints)"
                    )
                    false
                } else {
                    playPcm(audio.samples, audio.sampleRate, seq)
                }
            }.getOrElse {
                Log.e(TAG, "Piper synthesis failed language=$language", it)
                false
            }
            if (!produced && seq == requestSeq.get() && onFailure != null) {
                mainHandler.post {
                    try {
                        if (seq == requestSeq.get()) {
                            onFailure()
                        }
                    } finally {
                        if (activeSynthesisSeq == seq) {
                            activeSynthesisSeq = 0L
                        }
                    }
                }
            } else if (activeSynthesisSeq == seq) {
                activeSynthesisSeq = 0L
            }
        }
        return true
    }

    override fun stop() {
        requestSeq.incrementAndGet()
        activeSynthesisSeq = 0L
        stopActiveTrack()
    }

    private fun stopActiveTrack() {
        trackPlaybackEndMonoMs = 0L
        synchronized(trackLock) {
            val track = activeTrack
            activeTrack = null
            if (track != null) {
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                        track.pause()
                        track.flush()
                    }
                    track.release()
                }
            }
        }
    }

    private fun releaseTrackIfMatches(track: AudioTrack) {
        synchronized(trackLock) {
            if (activeTrack === track) {
                trackPlaybackEndMonoMs = 0L
                activeTrack = null
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
            }
        }
    }

    override fun release() {
        stop()
        mainHandler.removeCallbacksAndMessages(null)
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

    /** Returns true if playback started, or this request was cancelled. False = no audio. */
    private fun playPcm(samples: FloatArray, sampleRate: Int, seq: Long): Boolean {
        if (seq != requestSeq.get()) return true
        if (samples.isEmpty() || sampleRate <= 0) return false
        stopActiveTrack()
        val shorts = ShortArray(samples.size) { i ->
            (samples[i].coerceIn(-1f, 1f) * Short.MAX_VALUE).toInt().toShort()
        }
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            Log.w(TAG, "AudioTrack.getMinBufferSize failed rate=$sampleRate")
            return false
        }
        val streamBuf = (minBuf * 2).coerceAtLeast(minBuf)
        val format = AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioTrack.Builder()
                .setAudioAttributes(voiceAttributes)
                .setAudioFormat(format)
                .setBufferSizeInBytes(streamBuf)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        } else {
            @Suppress("DEPRECATION")
            AudioTrack(
                voiceAttributes,
                format,
                streamBuf,
                AudioTrack.MODE_STREAM,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            )
        }
        if (track.state != AudioTrack.STATE_INITIALIZED) {
            Log.w(
                TAG,
                "AudioTrack init failed state=${track.state} samples=${shorts.size} rate=$sampleRate"
            )
            track.release()
            return false
        }
        if (seq != requestSeq.get()) {
            track.release()
            return true
        }
        val playStartMonoMs = nowMonoMs()
        synchronized(trackLock) {
            if (seq != requestSeq.get()) {
                track.release()
                return true
            }
            trackPlaybackEndMonoMs = playStartMonoMs + (shorts.size * 1000L) / sampleRate + 200L
            activeTrack = track
            track.play()
        }
        var offset = 0
        while (offset < shorts.size && seq == requestSeq.get()) {
            val chunkLen = minOf(shorts.size - offset, 2048)
            val wrote = synchronized(trackLock) {
                if (activeTrack !== track || seq != requestSeq.get()) {
                    -1000
                } else {
                    track.write(shorts, offset, chunkLen)
                }
            }
            if (wrote == -1000) {
                return true
            }
            if (wrote < 0) {
                Log.w(TAG, "AudioTrack.write failed at offset=$offset wrote=$wrote")
                releaseTrackIfMatches(track)
                return offset > 0
            }
            if (wrote == 0) {
                Log.w(TAG, "AudioTrack.write stalled at offset=$offset")
                break
            }
            offset += wrote
        }
        if (seq != requestSeq.get()) {
            releaseTrackIfMatches(track)
            return true
        }
        if (offset == 0) {
            releaseTrackIfMatches(track)
            return false
        }
        val exactEndMonoMs = playStartMonoMs + (offset * 1000L) / sampleRate + 180L
        trackPlaybackEndMonoMs = exactEndMonoMs
        val cleanupDelayMs = (exactEndMonoMs - nowMonoMs()).coerceAtLeast(120L)
        mainHandler.postDelayed({
            releaseTrackIfMatches(track)
        }, cleanupDelayMs)
        return true
    }

    private fun nowMonoMs(): Long = System.nanoTime() / 1_000_000L

    companion object {
        private const val TAG = "PiperSherpa"
    }
}
