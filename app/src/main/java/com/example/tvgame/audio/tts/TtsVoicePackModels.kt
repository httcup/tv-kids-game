package com.example.tvgame.audio.tts

/**
 * Optional Piper/Sherpa voice pack hosted outside the main APK (Wi‑Fi download).
 */
data class TtsVoicePackManifest(
    val schemaVersion: Int,
    val packs: List<TtsVoicePackEntry>
)

data class TtsVoicePackEntry(
    val languageCode: String,
    val packId: String,
    val version: Int,
    val sizeBytes: Long,
    val sha256: String?,
    val downloadUrl: String,
    /** Extra mirrors after [downloadUrl] (China CDN first in catalog, GitHub last). */
    val downloadUrls: List<String> = emptyList(),
    val entryFiles: List<String>,
    /** Sherpa model kind: vits (Piper) or kokoro. */
    val modelType: String = "vits",
    val modelFile: String = "model.onnx",
    val tokensFile: String = "tokens.txt",
    val lexiconFile: String = "",
    val dataDir: String = "",
    val voicesFile: String = "",
    val lengthScale: Float = 1.05f
) {
    fun publishedUrls(): List<String> =
        (listOf(downloadUrl) + downloadUrls)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()

    fun hasPublishedUrl(): Boolean = publishedUrls().isNotEmpty()
}

sealed interface TtsPackDownloadState {
    data object Idle : TtsPackDownloadState
    data class Downloading(val languageCode: String, val percent: Int) : TtsPackDownloadState
    data class Ready(val languageCode: String) : TtsPackDownloadState
    data class Failed(val languageCode: String, val message: String) : TtsPackDownloadState
}
