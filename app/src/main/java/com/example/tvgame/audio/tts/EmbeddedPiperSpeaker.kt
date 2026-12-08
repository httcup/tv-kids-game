package com.example.tvgame.audio.tts

import com.example.tvgame.i18n.AppLanguage

/**
 * Offline neural TTS (Piper / Kokoro via sherpa-onnx).
 * [PiperSherpaSpeaker] is the implementation used by [com.example.tvgame.audio.KidsAudioManager].
 */
interface EmbeddedPiperSpeaker {
    fun isReady(language: AppLanguage): Boolean

    /**
     * Queue synthesis. Returns true if a model is present and work was scheduled.
     * Playback is async. [onFailure] runs on the main thread when PCM is empty or
     * synthesis throws — callers must then fall through to the next speech layer.
     */
    fun speak(
        text: String,
        language: AppLanguage,
        onFailure: (() -> Unit)? = null
    ): Boolean

    /** Whether this implementation accurately tracks synthesis and PCM playback state. */
    fun tracksPlaybackState(): Boolean = false

    /** True while neural synthesis is queued/running or synthesized PCM is still playing. */
    fun isSpeaking(): Boolean = false

    /** Remaining PCM playback time in milliseconds if known, or 0L when idle. */
    fun remainingPlaybackMs(): Long = 0L

    fun stop() {}
    fun release() {}
}
