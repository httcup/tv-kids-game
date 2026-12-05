package com.example.tvgame.audio.tts

import com.example.tvgame.i18n.AppLanguage

/**
 * Offline neural TTS (Piper / Kokoro via sherpa-onnx).
 * [PiperSherpaSpeaker] is the implementation used by [com.example.tvgame.audio.KidsAudioManager].
 */
interface EmbeddedPiperSpeaker {
    fun isReady(language: AppLanguage): Boolean
    /** Returns true if synthesis was started (model present). Playback is async. */
    fun speak(text: String, language: AppLanguage): Boolean
    fun stop() {}
    fun release() {}
}
