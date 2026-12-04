package com.example.tvgame.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import com.example.tvgame.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 标准真人配音音频 Key：
 * 将录制好的配音放入 app/src/main/res/raw/ 并命名为 `<lang>_<rawKey>.mp3`（或 .ogg），
 * 例如 `zh_home_welcome.mp3`、`en_home_welcome.mp3`。
 * 若对应音频文件尚未放入，系统会自动平滑回退到对应语言的 TTS 播报。
 */
enum class VoiceCue(val rawKey: String) {
    HOME_WELCOME("home_welcome"),
    ISLAND_COLOR("island_color"),
    ISLAND_NUMBER("island_number"),
    ISLAND_LOGIC("island_logic"),
    ISLAND_HOME("island_home"),
    COLOR_HUB_WELCOME("color_hub_welcome"),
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
 * 1. SoundPool 预加载/按需加载 res/raw 真人配音，播放零延迟且自动打断上一条语音（防打架）。
 * 2. 缺失真人音频时自动回退至多语言 TTS（QUEUE_FLUSH）。
 * 3. 对低版本 Android TV 残缺 TTS 引擎与音频 HAL 做全面异常兜底，支持后台即时静音。
 */
class KidsAudioManager(context: Context) {
    private val appContext = context.applicationContext
    private var currentLanguage: AppLanguage = AppLanguage.ZH

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var pendingTtsText: String? = null
    private var pendingReplayJob: Job? = null

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        .build()

    // key: "${langCode}_${rawKey}" -> soundId
    private val loadedSoundIds = mutableMapOf<String, Int>()
    private val readySoundIds = mutableSetOf<Int>()
    private var activeVoiceStreamId: Int = 0

    private val toneGenerator = runCatching {
        ToneGenerator(AudioManager.STREAM_MUSIC, 62)
    }.getOrNull()

    init {
        soundPool.setOnLoadCompleteListener { pool, sampleId, status ->
            if (status == 0) {
                readySoundIds.add(sampleId)
                if (pendingSoundId == sampleId) {
                    pendingSoundId = null
                    playLoadedStream(pool, sampleId)
                }
            }
        }

        tts = runCatching {
            TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    applyTtsLanguage(currentLanguage)
                    pendingTtsText?.let {
                        speakTtsOnly(it)
                        pendingTtsText = null
                    }
                }
            }
        }.getOrNull()
    }

    private var pendingSoundId: Int? = null

    fun setLanguage(language: AppLanguage) {
        if (currentLanguage == language && isTtsReady) return
        currentLanguage = language
        applyTtsLanguage(language)
        preloadAvailableCues(language)
    }

    private fun applyTtsLanguage(language: AppLanguage) {
        val result = runCatching { tts?.setLanguage(language.ttsLocale) }.getOrNull()
        isTtsReady = result != null &&
            result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        val isCjk = language == AppLanguage.ZH ||
            language == AppLanguage.ZH_TW ||
            language == AppLanguage.JA ||
            language == AppLanguage.KO
        runCatching {
            tts?.setSpeechRate(if (isCjk) 0.86f else 0.82f)
            tts?.setPitch(if (isCjk) 1.04f else 1.0f)
        }
    }

    private fun preloadAvailableCues(language: AppLanguage) {
        VoiceCue.entries.forEach { cue ->
            val resName = "${language.code}_${cue.rawKey}"
            if (resName in loadedSoundIds) return@forEach
            val resId = appContext.resources.getIdentifier(resName, "raw", appContext.packageName)
            if (resId != 0) {
                loadedSoundIds[resName] = soundPool.load(appContext, resId, 1)
            }
        }
    }

    /**
     * 双轨语音播放：优先播放 res/raw/<lang>_<cue>.mp3 真人配音，不存在则自动回退 TTS
     */
    fun speak(fallbackText: String, cue: VoiceCue? = null) {
        speakByKey(fallbackText = fallbackText, rawKey = cue?.rawKey)
    }

    /**
     * 动态 Key 语音播放（供 JSON 题库中的 audioKey / promptAudioKey 直接调用，无需改代码加枚举）：
     * 优先查找 res/raw/<lang>_<rawKey>.mp3（或 .ogg），不存在时自动回退 TTS。
     */
    fun speakByKey(fallbackText: String, rawKey: String?) {
        pendingReplayJob?.cancel()
        pendingReplayJob = null
        stopCurrentVoice()
        if (!rawKey.isNullOrBlank()) {
            val resName = "${currentLanguage.code}_${rawKey.lowercase()}"
            val existingId = loadedSoundIds[resName]
            if (existingId != null && existingId in readySoundIds) {
                playLoadedStream(soundPool, existingId)
                return
            }
            val resId = appContext.resources.getIdentifier(resName, "raw", appContext.packageName)
            if (resId != 0) {
                val id = existingId ?: soundPool.load(appContext, resId, 1).also {
                    loadedSoundIds[resName] = it
                }
                if (id in readySoundIds) {
                    playLoadedStream(soundPool, id)
                } else {
                    pendingSoundId = id
                }
                return
            }
        }
        speakTtsOnly(fallbackText)
    }

    private fun playLoadedStream(pool: SoundPool, soundId: Int) {
        if (activeVoiceStreamId != 0) {
            runCatching { pool.stop(activeVoiceStreamId) }
        }
        activeVoiceStreamId = runCatching { pool.play(soundId, 1f, 1f, 1, 0, 1f) }.getOrDefault(0)
    }

    private fun speakTtsOnly(text: String) {
        if (text.isBlank()) return
        if (!isTtsReady) {
            pendingTtsText = text
            return
        }
        runCatching {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tv_kids_${System.currentTimeMillis()}")
        }
    }

    private fun stopCurrentVoice() {
        if (activeVoiceStreamId != 0) {
            runCatching { soundPool.stop(activeVoiceStreamId) }
            activeVoiceStreamId = 0
        }
        runCatching { tts?.stop() }
    }

    /** 应用退到后台（按电视主页键）时立即静音并取消待重读任务 */
    fun pauseAudio() {
        pendingReplayJob?.cancel()
        pendingReplayJob = null
        pendingSoundId = null
        stopCurrentVoice()
    }

    fun playFocusTick() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40) }
    }

    fun playSuccessChime() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 180) }
    }

    fun playGentleRetry() {
        runCatching { toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 120) }
    }

    /** 答对：随机温柔鼓励（优先真人 feedback_great，否则 TTS）。 */
    fun speakEncouragement(language: AppLanguage) {
        speak(KidsVoicePhrases.randomEncouragement(language), VoiceCue.FEEDBACK_GREAT)
    }

    /**
     * 答错：简短安抚 + 间隔后自动重读题目（真人配音或 TTS），连续答错会自动取消上次未执行的重读。
     */
    fun speakWrongThenReplayQuestion(
        scope: CoroutineScope,
        language: AppLanguage,
        questionFallback: String,
        questionRawKey: String? = null,
        extraGentleHint: String? = null,
        replayAction: (() -> Unit)? = null
    ) {
        playGentleRetry()
        val gentle = extraGentleHint ?: KidsVoicePhrases.gentleWrongHint(language)
        speak(gentle, VoiceCue.FEEDBACK_RETRY)
        pendingReplayJob?.cancel()
        pendingReplayJob = scope.launch {
            delay(estimatePauseAfterSpeech(gentle))
            if (replayAction != null) {
                replayAction()
            } else {
                speakByKey(fallbackText = questionFallback, rawKey = questionRawKey)
            }
        }
    }

    private fun estimatePauseAfterSpeech(text: String): Long {
        val cjkHeavy = text.any { it.code in 0x4E00..0x9FFF || it.code in 0x3040..0x30FF || it.code in 0xAC00..0xD7AF }
        val perUnit = if (cjkHeavy) 165L else 95L
        return (text.length * perUnit).coerceIn(1400L, 3800L)
    }

    fun release() {
        pauseAudio()
        runCatching { tts?.shutdown() }
        tts = null
        runCatching { soundPool.release() }
        runCatching { toneGenerator?.release() }
    }
}
