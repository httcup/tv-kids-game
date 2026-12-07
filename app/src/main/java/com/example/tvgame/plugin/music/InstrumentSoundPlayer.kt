package com.example.tvgame.plugin.music

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.SoundPool
import android.os.Build
import com.example.tvgame.audio.VoiceRawResources
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 音乐岛乐器试听播放器：
 * - 优先播放 `res/raw/instrument_<drum|piano|bell>.mp3`（物理建模合成 ~1.3s 高辨识度乐句）；
 * - 支持 `stop()` 即时打断正在回响的乐器采样，避免切换选项卡片时乐器尾音与语音叠音；
 * - 无文件时自动回退到同音色特征的预缓存 PCM 合成（兼容 Android 5.0 API 21+）。
 */
class InstrumentSoundPlayer(context: Context) {
    private val appContext = context.applicationContext

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        .build()

    private val loaded = mutableMapOf<InstrumentType, Int>()
    private val ready = mutableSetOf<Int>()
    private var pendingType: InstrumentType? = null
    private var activeStreamId: Int = 0
    private var activeSynthJob: Job? = null

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                ready.add(sampleId)
                if (pendingType != null) {
                    val type = pendingType
                    pendingType = null
                    val id = type?.let { loaded[it] }
                    if (id == sampleId) {
                        activeStreamId = soundPool.play(id, 1f, 1f, 1, 0, 1f)
                    }
                }
            }
        }
        InstrumentType.entries.forEach { type ->
            val resName = type.rawAssetName
            val mapped = VoiceRawResources.id(resName)
            val resId = if (mapped != 0) {
                mapped
            } else {
                appContext.resources.getIdentifier(resName, "raw", appContext.packageName)
            }
            if (resId != 0) {
                loaded[type] = soundPool.load(appContext, resId, 1)
            }
        }
    }

    fun sampleDurationMs(type: InstrumentType): Long = when (type) {
        InstrumentType.DRUM -> 1300L
        InstrumentType.PIANO -> 1400L
        InstrumentType.BELL -> 1360L
    }

    fun play(scope: CoroutineScope, type: InstrumentType) {
        stop()
        val soundId = loaded[type]
        if (soundId != null) {
            if (soundId in ready) {
                activeStreamId = soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
                return
            }
            pendingType = type
            return
        }
        activeSynthJob = InstrumentSynth.play(scope, type)
    }

    fun stop() {
        pendingType = null
        if (activeStreamId != 0) {
            runCatching { soundPool.stop(activeStreamId) }
            activeStreamId = 0
        }
        activeSynthJob?.cancel()
        activeSynthJob = null
    }

    fun release() {
        stop()
        runCatching { soundPool.release() }
    }
}

private val InstrumentType.rawAssetName: String
    get() = when (this) {
        InstrumentType.DRUM -> "instrument_drum"
        InstrumentType.PIANO -> "instrument_piano"
        InstrumentType.BELL -> "instrument_bell"
    }

private object InstrumentSynth {
    private const val SAMPLE_RATE = 22050

    private val drumSamples: ShortArray by lazy { buildDrumPattern() }
    private val pianoSamples: ShortArray by lazy { buildPianoArpeggio() }
    private val bellSamples: ShortArray by lazy { buildBellRing() }

    fun play(scope: CoroutineScope, type: InstrumentType): Job = scope.launch(Dispatchers.Default) {
        val samples = when (type) {
            InstrumentType.DRUM -> drumSamples
            InstrumentType.PIANO -> pianoSamples
            InstrumentType.BELL -> bellSamples
        }
        playPcmBlocking(samples)
    }

    private fun buildDrumPattern(): ShortArray {
        val total = (SAMPLE_RATE * 1.24).toInt()
        val buf = DoubleArray(total)
        val rng = Random(20261207)
        val hits = listOf(
            Triple(0.02, 1.00, 112.0),
            Triple(0.34, 0.86, 108.0),
            Triple(0.66, 0.78, 116.0),
            Triple(0.86, 1.05, 106.0)
        )
        val hitLen = (SAMPLE_RATE * 0.34).toInt()
        for ((onset, vel, f0) in hits) {
            val start = (onset * SAMPLE_RATE).toInt()
            var p1 = 0.0
            var p2 = 0.0
            var lp = 0.0
            for (i in 0 until hitLen) {
                val idx = start + i
                if (idx >= total) break
                val t = i.toDouble() / SAMPLE_RATE
                val fInst = f0 + 92.0 * exp(-38.0 * t)
                p1 += 2.0 * PI * fInst / SAMPLE_RATE
                p2 += 2.0 * PI * (fInst * 1.59) / SAMPLE_RATE
                val att = (t / 0.0025).coerceAtMost(1.0)
                val white = rng.nextDouble(-1.0, 1.0)
                lp = 0.70 * lp + 0.30 * white
                val snare = (white - lp) * 0.35 * att * exp(-22.0 * t)
                val body = sin(p1) * 0.78 * att * exp(-11.5 * t) + sin(p2) * 0.25 * att * exp(-21.0 * t)
                buf[idx] += vel * (body + snare)
            }
        }
        return normalizeToPcm(buf, 0.84)
    }

    private fun buildPianoArpeggio(): ShortArray {
        val total = (SAMPLE_RATE * 1.34).toInt()
        val buf = DoubleArray(total)
        val notes = listOf(
            Triple(0.02, 523.25, 1.22),
            Triple(0.24, 659.25, 1.02),
            Triple(0.46, 783.99, 0.82),
            Triple(0.68, 1046.50, 0.64)
        )
        val partials = doubleArrayOf(1.0, 0.52, 0.28, 0.15, 0.08)
        for ((onset, f0, hold) in notes) {
            val start = (onset * SAMPLE_RATE).toInt()
            val len = ((hold * SAMPLE_RATE).toInt()).coerceAtMost(total - start)
            for (i in 0 until len) {
                val t = i.toDouble() / SAMPLE_RATE
                val att = (t / 0.004).coerceAtMost(1.0)
                val rel = (((len - i).toDouble() / SAMPLE_RATE) / 0.07).coerceAtMost(1.0)
                val env = att * rel * (0.68 * exp(-2.9 * t) + 0.32 * exp(-0.95 * t))
                var v = 0.0
                for (k in partials.indices) {
                    val n = k + 1
                    val fk = f0 * n * sqrt(1.0 + 0.00038 * n * n)
                    if (fk >= SAMPLE_RATE * 0.45) break
                    v += partials[k] * exp(-1.3 * k * t) * sin(2.0 * PI * fk * t)
                }
                buf[start + i] += v * env
            }
        }
        return normalizeToPcm(buf, 0.82)
    }

    private fun buildBellRing(): ShortArray {
        val total = (SAMPLE_RATE * 1.30).toInt()
        val buf = DoubleArray(total)
        val strikes = listOf(
            Triple(0.02, 1.00, 1174.66),
            Triple(0.15, 0.72, 1178.00),
            Triple(0.28, 0.55, 1174.66),
            Triple(0.60, 0.95, 1318.51),
            Triple(0.74, 0.72, 1322.00)
        )
        val modes = listOf(
            Triple(1.000, 1.00, 3.2),
            Triple(2.000, 0.56, 4.4),
            Triple(2.416, 0.38, 5.8),
            Triple(2.996, 0.28, 7.2)
        )
        for ((onset, vel, f0) in strikes) {
            val start = (onset * SAMPLE_RATE).toInt()
            val len = total - start
            for (i in 0 until len) {
                val t = i.toDouble() / SAMPLE_RATE
                val att = (t / 0.0018).coerceAtMost(1.0)
                val rel = (((len - i).toDouble() / SAMPLE_RATE) / 0.06).coerceAtMost(1.0)
                var v = 0.0
                for ((ratio, amp, dec) in modes) {
                    val fm = f0 * ratio
                    if (fm >= SAMPLE_RATE * 0.45) break
                    v += amp * exp(-dec * t) * sin(2.0 * PI * fm * t)
                }
                buf[start + i] += vel * att * rel * v
            }
        }
        return normalizeToPcm(buf, 0.80)
    }

    private fun normalizeToPcm(buf: DoubleArray, targetPeak: Double): ShortArray {
        var peak = 0.0
        for (v in buf) {
            val a = kotlin.math.abs(v)
            if (a > peak) peak = a
        }
        val gain = if (peak > 1e-6) targetPeak / peak else 1.0
        return ShortArray(buf.size) { i ->
            (buf[i] * gain * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private suspend fun playPcmBlocking(samples: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        val audioFormat = AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        val track = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                AudioTrack.Builder()
                    .setAudioAttributes(audioAttributes)
                    .setAudioFormat(audioFormat)
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                AudioTrack(
                    audioAttributes,
                    audioFormat,
                    minBuf,
                    AudioTrack.MODE_STATIC,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
            }
        }.getOrNull() ?: return

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track.release() }
            return
        }

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / SAMPLE_RATE + 80L
            delay(durationMs)
        } finally {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
            }
            runCatching { track.release() }
        }
    }
}
