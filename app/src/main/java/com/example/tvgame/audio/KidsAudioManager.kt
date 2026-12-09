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
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.runtime.compositionLocalOf
import com.example.tvgame.audio.tts.EmbeddedPiperSpeaker
import com.example.tvgame.audio.tts.PiperSherpaSpeaker
import com.example.tvgame.game.ExternalContentStorage
import com.example.tvgame.i18n.AppLanguage
import java.io.File
import java.io.FileInputStream
import java.util.EnumMap
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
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
    ISLAND_ANIMAL("island_animal"),
    ISLAND_VEHICLE("island_vehicle"),
    ISLAND_DINO("island_dino"),
    ISLAND_GARDEN("island_garden"),
    ISLAND_WEATHER("island_weather"),
    ISLAND_HOME("island_home"),
    COLOR_HUB_WELCOME("color_hub_welcome"),
    NUMBER_HUB_WELCOME("number_hub_welcome"),
    LOGIC_HUB_WELCOME("logic_hub_welcome"),
    MUSIC_HUB_WELCOME("music_hub_welcome"),
    ANIMAL_HUB_WELCOME("animal_hub_welcome"),
    VEHICLE_HUB_WELCOME("vehicle_hub_welcome"),
    DINO_HUB_WELCOME("dino_hub_welcome"),
    GARDEN_HUB_WELCOME("garden_hub_welcome"),
    WEATHER_HUB_WELCOME("weather_hub_welcome"),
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
 * 1. 单实例复用 MediaPlayer 直读外置 `content/audio` 与内置 `res/raw` 预生成语音，无 SoundPool 1MB/5.5秒截断限制与缓存池溢出问题，自动打断上一条语音（防打架）。
 * 2. 预缓存温暖木琴/钢片琴绘本交互音效（移焦木积木轻叩音、答对三和弦星光钟琴音、答错柔和双木琴提示音），彻底告别刺耳的单频电话蜂鸣音。
 * 3. 缺失预置音频时，若该语言已下载离线语音包，用 sherpa-onnx 合成；再回退系统 TTS（QUEUE_FLUSH）。
 * 4. 统一追踪三路语音（MediaPlayer / Piper / 系统 TTS）真实播完状态，并提供 [awaitVoiceAndToddlerBuffer]，确保每次答对表扬语音 100% 播完后再给低龄幼儿留足消化缓冲时间。
 */
class KidsAudioManager(
    context: Context,
    piperSpeaker: EmbeddedPiperSpeaker? = null
) {
    private enum class ActiveVoiceSource {
        NONE,
        MEDIA_PLAYER,
        PIPER,
        SYSTEM_TTS
    }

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

    private enum class SfxKind(val samplesProvider: () -> ShortArray) {
        FOCUS_TICK({ WarmUiSfx.focusTickPcm }),
        SUCCESS_CHIME({ WarmUiSfx.successChimePcm }),
        GENTLE_RETRY({ WarmUiSfx.gentleRetryPcm })
    }

    private val playerLock = Any()
    private var voicePlayer: MediaPlayer? = null
    private val voicePlaybackGen = AtomicLong(0L)

    @Volatile
    private var currentMediaTag: String = ""

    private val sfxLock = Any()
    private val sfxTracks = EnumMap<SfxKind, AudioTrack>(SfxKind::class.java)
    @Volatile
    private var isReleased: Boolean = false

    @Volatile
    private var lastRawDurationMs: Long = 0L

    @Volatile
    private var activeVoiceSource: ActiveVoiceSource = ActiveVoiceSource.NONE

    @Volatile
    private var voiceStartMonoMs: Long = 0L

    @Volatile
    private var voiceExpectedEndMonoMs: Long = 0L

    @Volatile
    private var activeTtsUtteranceId: String? = null

    @Volatile
    private var lastReplayableText: String = ""

    @Volatile
    private var lastReplayableRawKey: String? = null

    fun currentVoiceDurationMs(): Long = lastRawDurationMs

    /** 单调递增毫秒时钟（兼容 Android API 21+ 与纯 JVM 单元测试）。 */
    fun nowMonoMs(): Long = System.nanoTime() / 1_000_000L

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
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                if (utteranceId != null && utteranceId == activeTtsUtteranceId) {
                    activeTtsUtteranceId = null
                    voiceExpectedEndMonoMs = 0L
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (utteranceId != null && utteranceId == activeTtsUtteranceId) {
                    activeTtsUtteranceId = null
                    voiceExpectedEndMonoMs = 0L
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                if (utteranceId != null && utteranceId == activeTtsUtteranceId) {
                    activeTtsUtteranceId = null
                    voiceExpectedEndMonoMs = 0L
                }
            }
        })
        applyTtsLanguage(currentLanguage)
        pendingTtsText?.let {
            pendingTtsText = null
            speakTtsOnly(it)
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
     * 动态 Key 语音播放（供 JSON 题库中的 audioKey / promptAudioKey 及外置岛屿直接调用）：
     * 1. 优先直读外置目录 `content/audio/**/<lang>_<rawKey>.mp3`（支持免重装 APK 的外置苏瑶语音热更新）；
     * 2. 其次通过 MediaPlayer 播放内置 `res/raw/<lang>_<rawKey>.mp3`；
     * 3. 均未命中时使用已下载的离线语音包或回退系统 TTS。
     */
    fun speakByKey(fallbackText: String, rawKey: String?) {
        pendingReplayJob?.cancel()
        pendingReplayJob = null
        stopCurrentVoice()
        voiceStartMonoMs = nowMonoMs()
        if (shouldRecordAsReplayable(rawKey, fallbackText)) {
            lastReplayableText = fallbackText
            lastReplayableRawKey = rawKey
        }
        val effectiveKey = rawKey?.takeIf { it.isNotBlank() }
            ?: VoiceRawResources.rawKeyForText(currentLanguage.code, fallbackText)
        if (!effectiveKey.isNullOrBlank()) {
            val resName = "${currentLanguage.code}_${effectiveKey.lowercase()}"
            val extFile = ExternalContentStorage.resolveExternalAudioFile(appContext, resName)
            if (extFile != null && playExternalAudioFile(extFile, resName)) {
                return
            }
            val resId = rawResId(resName)
            if (resId != 0 && playRawResource(resId, resName)) {
                return
            }
        }
        speakDynamicFallback(fallbackText)
    }

    private fun getOrCreateVoicePlayerLocked(): MediaPlayer {
        return voicePlayer ?: MediaPlayer().also { created ->
            created.setOnCompletionListener {
                // 仅当未切换到更新一次播报时，才清空预计结束时间，避免旧音频尾回调误清当前语音状态
                if (activeVoiceSource == ActiveVoiceSource.MEDIA_PLAYER &&
                    voicePlaybackGen.get() == lastMediaPlayerGen
                ) {
                    voiceExpectedEndMonoMs = 0L
                }
            }
            created.setOnErrorListener { player, what, extra ->
                Log.w(TAG, "MediaPlayer error src=$currentMediaTag what=$what extra=$extra")
                if (activeVoiceSource == ActiveVoiceSource.MEDIA_PLAYER &&
                    voicePlaybackGen.get() == lastMediaPlayerGen
                ) {
                    voiceExpectedEndMonoMs = 0L
                }
                runCatching { player.reset() }
                true
            }
            voicePlayer = created
        }
    }

    @Volatile
    private var lastMediaPlayerGen: Long = 0L

    private fun playExternalAudioFile(audioFile: File, resName: String): Boolean {
        requestVoiceFocus()
        val gen = voicePlaybackGen.incrementAndGet()
        synchronized(playerLock) {
            repeat(2) { attempt ->
                val succeeded = runCatching {
                    FileInputStream(audioFile).use { fis ->
                        currentMediaTag = "ext:$resName"
                        lastMediaPlayerGen = gen
                        val mp = getOrCreateVoicePlayerLocked()
                        mp.reset()
                        mp.setAudioAttributes(voiceAttributes)
                        mp.setDataSource(fis.fd)
                        mp.setVolume(1f, 1f)
                        mp.prepare()
                        val durMs = runCatching { mp.duration.toLong() }
                            .getOrDefault(0L)
                            .coerceAtLeast(0L)
                        lastRawDurationMs = durMs
                        val started = nowMonoMs()
                        voiceStartMonoMs = started
                        voiceExpectedEndMonoMs = started + (if (durMs > 0L) durMs else 2000L)
                        activeVoiceSource = ActiveVoiceSource.MEDIA_PLAYER
                        mp.start()
                    }
                    true
                }.getOrElse { err ->
                    Log.w(TAG, "playExternalAudioFile attempt=${attempt + 1} failed for ${audioFile.absolutePath}", err)
                    lastRawDurationMs = 0L
                    voiceExpectedEndMonoMs = 0L
                    activeVoiceSource = ActiveVoiceSource.NONE
                    runCatching { voicePlayer?.release() }
                    voicePlayer = null
                    false
                }
                if (succeeded) return true
            }
        }
        return false
    }

    private fun playRawResource(resId: Int, resName: String): Boolean {
        requestVoiceFocus()
        val gen = voicePlaybackGen.incrementAndGet()
        synchronized(playerLock) {
            repeat(2) { attempt ->
                val succeeded = runCatching {
                    val afd = appContext.resources.openRawResourceFd(resId) ?: return false
                    afd.use { descriptor ->
                        currentMediaTag = "raw:$resName"
                        lastMediaPlayerGen = gen
                        val mp = getOrCreateVoicePlayerLocked()
                        mp.reset()
                        mp.setAudioAttributes(voiceAttributes)
                        mp.setDataSource(
                            descriptor.fileDescriptor,
                            descriptor.startOffset,
                            descriptor.length
                        )
                        mp.setVolume(1f, 1f)
                        mp.prepare()
                        val durMs = runCatching { mp.duration.toLong() }
                            .getOrDefault(0L)
                            .coerceAtLeast(0L)
                        lastRawDurationMs = durMs
                        val started = nowMonoMs()
                        voiceStartMonoMs = started
                        voiceExpectedEndMonoMs = started + (if (durMs > 0L) durMs else 2000L)
                        activeVoiceSource = ActiveVoiceSource.MEDIA_PLAYER
                        mp.start()
                    }
                    true
                }.getOrElse { err ->
                    Log.w(TAG, "playRawResource attempt=${attempt + 1} failed for $resName", err)
                    lastRawDurationMs = 0L
                    voiceExpectedEndMonoMs = 0L
                    activeVoiceSource = ActiveVoiceSource.NONE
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
            SpeechRoute.RAW, SpeechRoute.SILENT -> {
                activeVoiceSource = ActiveVoiceSource.NONE
                voiceExpectedEndMonoMs = 0L
                return
            }
            SpeechRoute.PIPER -> {
                requestVoiceFocus()
                val started = nowMonoMs()
                voiceStartMonoMs = started
                voiceExpectedEndMonoMs = started + estimateSpeechDurationMs(fallbackText)
                activeVoiceSource = ActiveVoiceSource.PIPER
                val queued = piper.speak(fallbackText, currentLanguage) {
                    if (
                        SpeechRouteSelector.afterPiperAttempt(
                            producedAudio = false,
                            fallbackTextBlank = fallbackText.isBlank()
                        ) == SpeechRoute.SYSTEM_TTS
                    ) {
                        Log.w(TAG, "Piper produced no audio; falling back to system TTS")
                        speakTtsOnly(fallbackText)
                    } else if (activeVoiceSource == ActiveVoiceSource.PIPER) {
                        activeVoiceSource = ActiveVoiceSource.NONE
                        voiceExpectedEndMonoMs = 0L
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
        if (text.isBlank()) {
            activeVoiceSource = ActiveVoiceSource.NONE
            voiceExpectedEndMonoMs = 0L
            return
        }
        if (!isTtsReady) {
            pendingTtsText = text
            // 仅在引擎正在初始化时短暂预留窗口，若电视盒子无可用 TTS 不会无限阻塞关卡切换
            if (tts != null) {
                val started = nowMonoMs()
                voiceStartMonoMs = started
                voiceExpectedEndMonoMs = started + 900L
                activeVoiceSource = ActiveVoiceSource.SYSTEM_TTS
            } else {
                activeVoiceSource = ActiveVoiceSource.NONE
                voiceExpectedEndMonoMs = 0L
            }
            return
        }
        requestVoiceFocus()
        val started = nowMonoMs()
        val utteranceId = "tv_kids_$started"
        voiceStartMonoMs = started
        voiceExpectedEndMonoMs = started + estimateSpeechDurationMs(text)
        activeTtsUtteranceId = utteranceId
        activeVoiceSource = ActiveVoiceSource.SYSTEM_TTS
        val speakResult = runCatching {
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
                utteranceId
            ) ?: TextToSpeech.ERROR
        }.getOrDefault(TextToSpeech.ERROR)
        if (speakResult == TextToSpeech.ERROR) {
            activeTtsUtteranceId = null
            voiceExpectedEndMonoMs = 0L
            activeVoiceSource = ActiveVoiceSource.NONE
        }
    }

    /** 当前是否有语音仍在合成或播放中。 */
    fun isVoiceCurrentlyActive(): Boolean {
        val now = nowMonoMs()
        return when (activeVoiceSource) {
            ActiveVoiceSource.NONE -> false
            ActiveVoiceSource.MEDIA_PLAYER -> {
                val mpPlaying = synchronized(playerLock) {
                    runCatching { voicePlayer?.isPlaying == true }.getOrDefault(false)
                }
                mpPlaying || now < voiceExpectedEndMonoMs
            }
            ActiveVoiceSource.PIPER -> {
                if (piper.tracksPlaybackState()) {
                    piper.isSpeaking()
                } else {
                    now < voiceExpectedEndMonoMs
                }
            }
            ActiveVoiceSource.SYSTEM_TTS -> {
                val ttsSpeaking = runCatching { tts?.isSpeaking == true }.getOrDefault(false)
                ttsSpeaking || now < voiceExpectedEndMonoMs
            }
        }
    }

    /**
     * 答对题目后的统一「完整播音 + 低龄幼儿认知与情绪消化缓冲」等待：
     * 1. 等待当前表扬/讲解语音（外置苏瑶 MP3 / 内置 raw MP3 / 离线 Piper / 系统 TTS）**100% 播完**，绝不半句切题；
     * 2. 语音播完后再安静停留 [postVoiceBufferMs]（默认 1150ms），给 2–6 岁幼儿充足的视觉庆祝与心理缓冲时间；
     * 3. 即使静音或语音极短，也保证从答对时刻 [startedAtMonoMs] 起算总停留不少于 [minTotalCelebrationMs]（默认 2750ms）。
     */
    suspend fun awaitVoiceAndToddlerBuffer(
        startedAtMonoMs: Long = voiceStartMonoMs,
        postVoiceBufferMs: Long = DEFAULT_TODDLER_POST_VOICE_BUFFER_MS,
        minTotalCelebrationMs: Long = DEFAULT_MIN_CELEBRATION_HOLD_MS
    ) {
        val callEntryMs = nowMonoMs()
        val effectiveStartMs = if (
            startedAtMonoMs > 0L &&
            callEntryMs - startedAtMonoMs <= MAX_VOICE_COMPLETION_WAIT_MS
        ) {
            minOf(startedAtMonoMs, callEntryMs)
        } else {
            callEntryMs
        }
        val voiceDeadlineMs = callEntryMs + MAX_VOICE_COMPLETION_WAIT_MS
        while (nowMonoMs() < voiceDeadlineMs && isVoiceCurrentlyActive()) {
            delay(VOICE_POLL_INTERVAL_MS)
        }
        if (postVoiceBufferMs > 0L) {
            delay(postVoiceBufferMs)
        }
        val remainingHoldMs = (effectiveStartMs + minTotalCelebrationMs) - nowMonoMs()
        if (remainingHoldMs > 0L) {
            delay(remainingHoldMs)
        }
    }

    private fun stopCurrentVoice() {
        voicePlaybackGen.incrementAndGet()
        lastRawDurationMs = 0L
        activeVoiceSource = ActiveVoiceSource.NONE
        voiceExpectedEndMonoMs = 0L
        activeTtsUtteranceId = null
        pendingTtsText = null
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
        playReusableStaticSfx(SfxKind.FOCUS_TICK)
    }

    /** 绘本风三和弦上升星光钟琴鼓励音效（C5 → E5 → G5+C6） */
    fun playSuccessChime() {
        playReusableStaticSfx(SfxKind.SUCCESS_CHIME)
    }

    /** 温柔圆润的双木琴提示音（E4 → C4，零挫败感） */
    fun playGentleRetry() {
        playReusableStaticSfx(SfxKind.GENTLE_RETRY)
    }

    /**
     * 复用 3 条常驻 `MODE_STATIC` AudioTrack 播放交互短音效，避免高频遥控器移焦反复创建/销毁 AudioTrack
     * 导致低配 Android TV AudioFlinger 通道耗尽或卡顿。
     */
    private fun playReusableStaticSfx(kind: SfxKind) {
        if (isReleased) return
        synchronized(sfxLock) {
            if (isReleased) return
            runCatching {
                val track = getOrCreateStaticSfxTrackLocked(kind) ?: return@runCatching
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                val reloadResult = track.reloadStaticData()
                if (reloadResult != AudioTrack.SUCCESS) {
                    runCatching { track.release() }
                    sfxTracks.remove(kind)
                    val recreated = getOrCreateStaticSfxTrackLocked(kind) ?: return@runCatching
                    recreated.play()
                } else {
                    track.play()
                }
            }.onFailure {
                runCatching { sfxTracks.remove(kind)?.release() }
            }
        }
    }

    private fun getOrCreateStaticSfxTrackLocked(kind: SfxKind): AudioTrack? {
        val existing = sfxTracks[kind]
        if (existing != null && existing.state == AudioTrack.STATE_INITIALIZED) {
            return existing
        }
        existing?.let { runCatching { it.release() } }
        val samples = kind.samplesProvider()
        if (samples.isEmpty()) return null
        val sampleRate = WarmUiSfx.SAMPLE_RATE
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
            return null
        }
        track.write(samples, 0, samples.size)
        sfxTracks[kind] = track
        return track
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
     * 答错：简短安抚 + 完整播完并留出从容缓冲后自动重读题目（绝不半句截断）。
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
        val hintStartMs = nowMonoMs()
        val matchedCustomKey = extraGentleHintRawKey?.takeIf { it.isNotBlank() }
            ?: extraGentleHint?.takeIf { it.isNotBlank() }?.let {
                VoiceRawResources.rawKeyForText(currentLanguage.code, it)
            }
        if (matchedCustomKey != null && !extraGentleHint.isNullOrBlank()) {
            speakByKey(extraGentleHint, matchedCustomKey)
        } else {
            val defaultGentle = KidsVoicePhrases.gentleWrongHint(language)
            speak(defaultGentle, VoiceCue.FEEDBACK_RETRY)
        }
        if (questionFallback.isNotBlank() || !questionRawKey.isNullOrBlank()) {
            lastReplayableText = questionFallback
            lastReplayableRawKey = questionRawKey
        }
        pendingReplayJob?.cancel()
        pendingReplayJob = scope.launch {
            awaitVoiceAndToddlerBuffer(
                startedAtMonoMs = hintStartMs,
                postVoiceBufferMs = 650L,
                minTotalCelebrationMs = 1950L
            )
            if (replayAction != null) {
                replayAction()
            } else if (questionFallback.isNotBlank() || !questionRawKey.isNullOrBlank()) {
                speakByKey(fallbackText = questionFallback, rawKey = questionRawKey)
            }
        }
    }

    private fun shouldRecordAsReplayable(rawKey: String?, fallbackText: String): Boolean {
        if (fallbackText.isBlank() && rawKey.isNullOrBlank()) return false
        val key = rawKey?.lowercase(Locale.ROOT).orEmpty()
        return key != VoiceCue.FEEDBACK_GREAT.rawKey &&
            key != VoiceCue.FEEDBACK_RETRY.rawKey &&
            key != "back_to_home" &&
            key != VoiceCue.EXIT_CONFIRM.rawKey
    }

    /** 触屏点击小熊提示气泡或重听键时，重播最近一条题目/引导语音。 */
    fun replayLastSpoken(): Boolean {
        val text = lastReplayableText
        val key = lastReplayableRawKey
        if (text.isBlank() && key.isNullOrBlank()) return false
        playFocusTick()
        speakByKey(fallbackText = text, rawKey = key)
        return true
    }

    private fun estimateSpeechDurationMs(text: String): Long {
        val cjkHeavy = text.any {
            it.code in 0x4E00..0x9FFF || it.code in 0x3040..0x30FF || it.code in 0xAC00..0xD7AF
        }
        val perUnit = if (cjkHeavy) 215L else 100L
        return (text.length * perUnit + 260L).coerceIn(1850L, 5800L)
    }

    fun release() {
        isReleased = true
        mainHandler.removeCallbacksAndMessages(null)
        pauseAudio()
        synchronized(playerLock) {
            runCatching { voicePlayer?.release() }
            voicePlayer = null
        }
        synchronized(sfxLock) {
            sfxTracks.values.forEach { track ->
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
            }
            sfxTracks.clear()
        }
        piper.release()
        runCatching { tts?.shutdown() }
        tts = null
    }

    companion object {
        private const val TAG = "KidsAudio"
        private const val VOICE_POLL_INTERVAL_MS = 70L
        private const val MAX_VOICE_COMPLETION_WAIT_MS = 7800L
        const val DEFAULT_TODDLER_POST_VOICE_BUFFER_MS = 1150L
        const val DEFAULT_MIN_CELEBRATION_HOLD_MS = 2750L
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

val LocalKidsAudioManager = compositionLocalOf<KidsAudioManager?> { null }

/** 可由具备独立音效线索的关卡（如听音之窗、音乐岛）覆盖，供触屏点击小熊提示气泡或重听键时完整重放音效+语音。 */
val LocalPromptReplayAction = compositionLocalOf<(() -> Unit)?> { null }
