package com.example.tvgame.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.tvgame.audio.tts.EmbeddedPiperSpeaker
import com.example.tvgame.audio.tts.PiperSherpaSpeaker
import com.example.tvgame.i18n.AppLanguage
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 标准真人/预生成配音音频 Key：
 * 将配音放入 app/src/main/res/raw/ 并命名为 `<lang>_<rawKey>.mp3`（或 .ogg），
 * 例如 `zh_home_welcome.mp3`、`en_home_welcome.mp3`。
 * 若对应音频文件尚未放入，系统会自动平滑回退到对应语言的 TTS 播报。
 */
enum class VoiceCue(val rawKey: String) {
    HOME_WELCOME("home_welcome"),
    ISLAND_COLOR("island_color"),
    ISLAND_NUMBER("island_number"),
    ISLAND_LOGIC("island_logic"),
    ISLAND_MUSIC("island_music"),
    ISLAND_HOME("island_home"),
    COLOR_HUB_WELCOME("color_hub_welcome"),
    NUMBER_HUB_WELCOME("number_hub_welcome"),
    LOGIC_HUB_WELCOME("logic_hub_welcome"),
    MUSIC_HUB_WELCOME("music_hub_welcome"),
    MIX_RED_YELLOW("mix_red_yellow"),
    MIX_BLUE_YELLOW("mix_blue_yellow"),
    MIX_RED_BLUE("mix_red_blue"),
    FEEDBACK_GREAT("feedback_great"),
    FEEDBACK_RETRY("feedback_retry"),
    EYE_CARE_SLEEP("eye_care_sleep"),
    EXIT_CONFIRM("exit_confirm")
}

/**
 * 双轨音频管理器：
 * 1. 单实例复用 MediaPlayer 直读 res/raw 预生成语音（openRawResourceFd），无 SoundPool 1MB/5.5秒截断限制与缓存池溢出问题，自动打断上一条语音（防打架）。
 * 2. 预缓存温暖木琴/钢片琴绘本交互音效（移焦木积木轻叩音、答对三和弦星光钟琴音、答错柔和双木琴提示音），彻底告别刺耳的单频电话蜂鸣音。
 * 3. 缺失预置音频时，若该语言已下载离线语音包，用 sherpa-onnx 合成；再回退系统 TTS（QUEUE_FLUSH）。
 */
class KidsAudioManager(
    context: Context,
    piperSpeaker: EmbeddedPiperSpeaker? = null
) {
    private val appContext = context.applicationContext
    private val audioManager =
        appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var currentLanguage: AppLanguage = AppLanguage.ZH

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var pendingTtsText: String? = null
    private var pendingReplayJob: Job? = null

    private val voiceAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val sfxAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val mainHandler = Handler(Looper.getMainLooper())

    private val focusRequest: AudioFocusRequest? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(voiceAttributes)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener { /* ignore; TV rarely ducks kids apps */ }
                .build()
        } else {
            null
        }

    private val playerLock = Any()
    private var voicePlayer: MediaPlayer? = null
    @Volatile
    private var lastRawDurationMs: Long = 0L

    fun currentVoiceDurationMs(): Long = lastRawDurationMs

    private val piper: EmbeddedPiperSpeaker = piperSpeaker ?: PiperSherpaSpeaker(
        context = appContext,
        voiceAttributes = voiceAttributes
    )

    init {
        tts = runCatching { createTextToSpeech() }.getOrNull()
    }

    private fun createTextToSpeech(): TextToSpeech {
        val engine = preferredTtsEngine()
        return if (engine != null) {
            TextToSpeech(appContext, { onTtsInit(it) }, engine)
        } else {
            TextToSpeech(appContext, { onTtsInit(it) })
        }
    }

    private fun onTtsInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        applyTtsLanguage(currentLanguage)
        pendingTtsText?.let {
            speakTtsOnly(it)
            pendingTtsText = null
        }
    }

    /**
     * Many TV boxes ship without a default TTS engine; prefer Google / iFlytek when installed.
     */
    private fun preferredTtsEngine(): String? {
        val installed = runCatching {
            val intent = Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE)
            appContext.packageManager
                .queryIntentServices(intent, 0)
                .mapNotNull { it.serviceInfo?.packageName }
                .distinct()
        }.getOrDefault(emptyList())
        val preference = listOf(
            "com.google.android.tts",
            "com.iflytek.speechcloud",
            "com.iflytek.speechsuite"
        )
        return preference.firstOrNull { installed.contains(it) } ?: installed.firstOrNull()
    }

    fun setLanguage(language: AppLanguage) {
        if (currentLanguage == language && isTtsReady) return
        currentLanguage = language
        applyTtsLanguage(language)
    }

    private fun applyTtsLanguage(language: AppLanguage) {
        val engine = tts ?: return
        var result = TextToSpeech.LANG_NOT_SUPPORTED
        for (locale in ttsLocaleCandidates(language)) {
            result = runCatching { engine.setLanguage(locale) }.getOrDefault(
                TextToSpeech.LANG_NOT_SUPPORTED
            )
            if (result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                break
            }
        }
        isTtsReady = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        if (isTtsReady) {
            val isCjk = language == AppLanguage.ZH ||
                language == AppLanguage.ZH_TW ||
                language == AppLanguage.JA ||
                language == AppLanguage.KO
            runCatching {
                engine.setSpeechRate(if (isCjk) 0.86f else 0.82f)
                engine.setPitch(if (isCjk) 1.04f else 1.0f)
            }
        }
    }

    private fun ttsLocaleCandidates(language: AppLanguage): List<Locale> {
        val primary = language.ttsLocale
        val extras = when (language) {
            AppLanguage.ZH -> listOf(Locale.CHINESE, Locale.SIMPLIFIED_CHINESE)
            AppLanguage.ZH_TW -> listOf(Locale.TRADITIONAL_CHINESE, Locale.CHINESE)
            else -> emptyList()
        }
        return (listOf(primary) + extras).distinctBy {
            "${it.language}_${it.country}"
        }
    }

    /**
     * 双轨语音播放：优先播放 res/raw/<lang>_<cue>.mp3 预生成配音，不存在则自动回退 TTS
     */
    fun speak(fallbackText: String, cue: VoiceCue? = null) {
        speakByKey(fallbackText = fallbackText, rawKey = cue?.rawKey)
    }

    /**
     * 动态 Key 语音播放（供 JSON 题库中的 audioKey / promptAudioKey 及全界面直接调用）：
     * 优先通过 MediaPlayer 播放 res/raw/<lang>_<rawKey>.mp3（完整播放长句不截断、不溢出）；
     * 没有则用已下载的离线语音包；再回退系统 TTS。
     */
    fun speakByKey(fallbackText: String, rawKey: String?) {
        pendingReplayJob?.cancel()
        pendingReplayJob = null
        stopCurrentVoice()
        val effectiveKey = rawKey?.takeIf { it.isNotBlank() }
            ?: VoiceRawResources.rawKeyForText(currentLanguage.code, fallbackText)
        if (!effectiveKey.isNullOrBlank()) {
            val resName = "${currentLanguage.code}_${effectiveKey.lowercase()}"
            val resId = rawResId(resName)
            if (resId != 0 && playRawResource(resId, resName)) {
                return
            }
        }
        speakDynamicFallback(fallbackText)
    }

    private fun playRawResource(resId: Int, resName: String): Boolean {
        requestVoiceFocus()
        synchronized(playerLock) {
            repeat(2) { attempt ->
                val succeeded = runCatching {
                    val afd = appContext.resources.openRawResourceFd(resId) ?: return false
                    afd.use { descriptor ->
                        val mp = voicePlayer ?: MediaPlayer().also { created ->
                            created.setOnErrorListener { player, what, extra ->
                                Log.w(TAG, "MediaPlayer error res=$resName what=$what extra=$extra")
                                runCatching { player.reset() }
                                true
                            }
                            voicePlayer = created
                        }
                        mp.reset()
                        mp.setAudioAttributes(voiceAttributes)
                        mp.setDataSource(
                            descriptor.fileDescriptor,
                            descriptor.startOffset,
                            descriptor.length
                        )
                        mp.setVolume(1f, 1f)
                        mp.prepare()
                        lastRawDurationMs = runCatching { mp.duration.toLong() }
                            .getOrDefault(0L)
                            .coerceAtLeast(0L)
                        mp.start()
                    }
                    true
                }.getOrElse { err ->
                    Log.w(TAG, "playRawResource attempt=${attempt + 1} failed for $resName", err)
                    lastRawDurationMs = 0L
                    runCatching { voicePlayer?.release() }
                    voicePlayer = null
                    false
                }
                if (succeeded) return true
            }
        }
        return false
    }

    private fun speakDynamicFallback(fallbackText: String) {
        lastRawDurationMs = 0L
        when (
            SpeechRouteSelector.afterRawAttempt(
                rawPlayed = false,
                piperReady = piper.isReady(currentLanguage),
                fallbackTextBlank = fallbackText.isBlank()
            )
        ) {
            SpeechRoute.RAW, SpeechRoute.SILENT -> return
            SpeechRoute.PIPER -> {
                requestVoiceFocus()
                val queued = piper.speak(fallbackText, currentLanguage) {
                    if (
                        SpeechRouteSelector.afterPiperAttempt(
                            producedAudio = false,
                            fallbackTextBlank = fallbackText.isBlank()
                        ) == SpeechRoute.SYSTEM_TTS
                    ) {
                        Log.w(TAG, "Piper produced no audio; falling back to system TTS")
                        speakTtsOnly(fallbackText)
                    }
                }
                if (!queued) speakTtsOnly(fallbackText)
            }
            SpeechRoute.SYSTEM_TTS -> speakTtsOnly(fallbackText)
        }
    }

    private fun rawResId(resourceName: String): Int {
        val mapped = VoiceRawResources.id(resourceName)
        if (mapped != 0) return mapped
        return appContext.resources.getIdentifier(resourceName, "raw", appContext.packageName)
    }

    private fun requestVoiceFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
            audioManager.requestAudioFocus(focusRequest)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                null,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            )
        }
    }

    private fun speakTtsOnly(text: String) {
        if (text.isBlank()) return
        if (!isTtsReady) {
            pendingTtsText = text
            return
        }
        requestVoiceFocus()
        runCatching {
            val params = android.os.Bundle().apply {
                putInt(
                    TextToSpeech.Engine.KEY_PARAM_STREAM,
                    AudioManager.STREAM_MUSIC
                )
            }
            tts?.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                params,
                "tv_kids_${System.currentTimeMillis()}"
            )
        }
    }

    private fun stopCurrentVoice() {
        lastRawDurationMs = 0L
        synchronized(playerLock) {
            voicePlayer?.let { mp ->
                runCatching {
                    if (mp.isPlaying) {
                        mp.stop()
                    }
                    mp.reset()
                }
            }
        }
        piper.stop()
        runCatching { tts?.stop() }
    }

    /** 应用退到后台（按电视主页键）时立即静音并取消待重读任务 */
    fun pauseAudio() {
        pendingReplayJob?.cancel()
        pendingReplayJob = null
        stopCurrentVoice()
    }

    /** 温暖木积木轻叩移焦音（柔和圆润不刺耳） */
    fun playFocusTick() {
        playCachedPcmSfx(WarmUiSfx.focusTickPcm)
    }

    /** 绘本风三和弦上升星光钟琴鼓励音效（C5 → E5 → G5+C6） */
    fun playSuccessChime() {
        playCachedPcmSfx(WarmUiSfx.successChimePcm)
    }

    /** 温柔圆润的双木琴提示音（E4 → C4，零挫败感） */
    fun playGentleRetry() {
        playCachedPcmSfx(WarmUiSfx.gentleRetryPcm)
    }

    private fun playCachedPcmSfx(samples: ShortArray) {
        if (samples.isEmpty()) return
        runCatching {
            val sampleRate = WarmUiSfx.SAMPLE_RATE
            val durationMsLong = (samples.size * 1000L) / sampleRate + 70L
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(samples.size * 2)
            val format = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val track = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                AudioTrack.Builder()
                    .setAudioAttributes(sfxAttributes)
                    .setAudioFormat(format)
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            } else {
                @Suppress("DEPRECATION")
                AudioTrack(
                    sfxAttributes,
                    format,
                    minBuf,
                    AudioTrack.MODE_STATIC,
                    AudioManager.AUDIO_SESSION_ID_GENERATE
                )
            }
            if (track.state != AudioTrack.STATE_INITIALIZED) {
                track.release()
                return@runCatching
            }
            track.write(samples, 0, samples.size)
            track.play()
            mainHandler.postDelayed({
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
            }, durationMsLong)
        }
    }

    /** True when neither Piper pack nor system TTS can speak dynamic lines. */
    fun isSpeechUnavailable(): Boolean =
        !piper.isReady(currentLanguage) && (tts == null || !isTtsReady)

    fun openTextToSpeechSettings() {
        runCatching {
            val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (installIntent.resolveActivity(appContext.packageManager) != null) {
                appContext.startActivity(installIntent)
            } else {
                val settings = Intent(android.provider.Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                appContext.startActivity(settings)
            }
        }
    }

    /** 答对：随机温柔鼓励（优先预置 feedback_great，否则 TTS）。 */
    fun speakEncouragement(language: AppLanguage) {
        speak(KidsVoicePhrases.randomEncouragement(language), VoiceCue.FEEDBACK_GREAT)
    }

    /**
     * 答错：简短安抚 + 完整播完后自动重读题目（预置配音按 MediaPlayer 真实时长等待，绝不半句截断）。
     */
    fun speakWrongThenReplayQuestion(
        scope: CoroutineScope,
        language: AppLanguage,
        questionFallback: String,
        questionRawKey: String? = null,
        extraGentleHint: String? = null,
        extraGentleHintRawKey: String? = null,
        replayAction: (() -> Unit)? = null
    ) {
        playGentleRetry()
        val matchedCustomKey = extraGentleHintRawKey?.takeIf { it.isNotBlank() }
            ?: extraGentleHint?.takeIf { it.isNotBlank() }?.let {
                VoiceRawResources.rawKeyForText(currentLanguage.code, it)
            }
        val spokenHintText = if (matchedCustomKey != null && !extraGentleHint.isNullOrBlank()) {
            speakByKey(extraGentleHint, matchedCustomKey)
            extraGentleHint
        } else {
            val defaultGentle = KidsVoicePhrases.gentleWrongHint(language)
            speak(defaultGentle, VoiceCue.FEEDBACK_RETRY)
            defaultGentle
        }
        val pauseMs = if (lastRawDurationMs > 0L) {
            (lastRawDurationMs + 280L).coerceIn(1500L, 6500L)
        } else {
            estimatePauseAfterSpeech(spokenHintText)
        }
        pendingReplayJob?.cancel()
        pendingReplayJob = scope.launch {
            delay(pauseMs)
            if (replayAction != null) {
                replayAction()
            } else if (questionFallback.isNotBlank() || !questionRawKey.isNullOrBlank()) {
                speakByKey(fallbackText = questionFallback, rawKey = questionRawKey)
            }
        }
    }

    private fun estimatePauseAfterSpeech(text: String): Long {
        val cjkHeavy = text.any { it.code in 0x4E00..0x9FFF || it.code in 0x3040..0x30FF || it.code in 0xAC00..0xD7AF }
        val perUnit = if (cjkHeavy) 185L else 100L
        return (text.length * perUnit).coerceIn(1800L, 4600L)
    }

    fun release() {
        pauseAudio()
        synchronized(playerLock) {
            runCatching { voicePlayer?.release() }
            voicePlayer = null
        }
        piper.release()
        runCatching { tts?.shutdown() }
        tts = null
    }

    companion object {
        private const val TAG = "KidsAudio"
    }
}

private object WarmUiSfx {
    const val SAMPLE_RATE = 22050

    /** 28ms 温暖木积木轻叩音（马林巴木条基频 + 偶次柔泛音，无高频毛刺） */
    val focusTickPcm: ShortArray by lazy {
        val len = (SAMPLE_RATE * 0.028).toInt()
        val buf = DoubleArray(len)
        for (i in 0 until len) {
            val t = i.toDouble() / SAMPLE_RATE
            val att = (t / 0.0022).coerceAtMost(1.0)
            val env = att * exp(-95.0 * t)
            val wood = sin(2.0 * PI * 640.0 * t) * 0.78 +
                sin(2.0 * PI * 1280.0 * t) * 0.22 * exp(-140.0 * t)
            buf[i] = wood * env
        }
        toPcm(buf, peakTarget = 0.24)
    }

    /** 290ms 星光钟琴上升三和弦（C5 → E5 → G5+C6 晶莹欢快音效） */
    val successChimePcm: ShortArray by lazy {
        val len = (SAMPLE_RATE * 0.29).toInt()
        val buf = DoubleArray(len)
        val notes = listOf(
            Triple(0.00, 523.25, 0.75),
            Triple(0.06, 659.25, 0.82),
            Triple(0.12, 783.99, 0.90),
            Triple(0.12, 1046.50, 0.62)
        )
        for ((onset, freq, vel) in notes) {
            val start = (onset * SAMPLE_RATE).toInt()
            for (i in start until len) {
                val t = (i - start).toDouble() / SAMPLE_RATE
                val att = (t / 0.003).coerceAtMost(1.0)
                val rel = (((len - i).toDouble() / SAMPLE_RATE) / 0.035).coerceAtMost(1.0)
                val env = att * rel * exp(-8.5 * t)
                val bell = sin(2.0 * PI * freq * t) * 0.76 +
                    sin(2.0 * PI * freq * 2.0 * t) * 0.20 * exp(-14.0 * t) +
                    sin(2.0 * PI * freq * 3.0 * t) * 0.06 * exp(-22.0 * t)
                buf[i] += vel * bell * env
            }
        }
        toPcm(buf, peakTarget = 0.42)
    }

    /** 220ms 柔和圆润双木琴下行提示音（E4 → C4，温暖不吓到低龄幼儿） */
    val gentleRetryPcm: ShortArray by lazy {
        val len = (SAMPLE_RATE * 0.22).toInt()
        val buf = DoubleArray(len)
        val notes = listOf(
            Triple(0.00, 329.63, 0.85),
            Triple(0.085, 261.63, 0.90)
        )
        for ((onset, freq, vel) in notes) {
            val start = (onset * SAMPLE_RATE).toInt()
            for (i in start until len) {
                val t = (i - start).toDouble() / SAMPLE_RATE
                val att = (t / 0.004).coerceAtMost(1.0)
                val rel = (((len - i).toDouble() / SAMPLE_RATE) / 0.03).coerceAtMost(1.0)
                val env = att * rel * exp(-13.0 * t)
                val marimba = sin(2.0 * PI * freq * t) * 0.84 +
                    sin(2.0 * PI * freq * 2.0 * t) * 0.16 * exp(-24.0 * t)
                buf[i] += vel * marimba * env
            }
        }
        toPcm(buf, peakTarget = 0.32)
    }

    private fun toPcm(buf: DoubleArray, peakTarget: Double): ShortArray {
        var maxAbs = 0.0
        for (v in buf) {
            val a = abs(v)
            if (a > maxAbs) maxAbs = a
        }
        val gain = if (maxAbs > 1e-6) peakTarget / maxAbs else 1.0
        return ShortArray(buf.size) { i ->
            (buf[i] * gain * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
        }
    }
}
