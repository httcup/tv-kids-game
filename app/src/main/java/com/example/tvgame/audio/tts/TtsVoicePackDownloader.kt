package com.example.tvgame.audio.tts

import android.content.Context
import com.example.tvgame.audio.net.RacingHttpsDownloader
import com.example.tvgame.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Downloads optional Piper voice packs when [TtsVoicePackEntry.downloadUrl] is set.
 * Main release APK stays small; models ship as separate Release assets.
 */
class TtsVoicePackDownloader(
    context: Context,
    private val catalog: TtsVoicePackCatalog = TtsVoicePackCatalog.load(context),
    private val storage: TtsVoicePackStorage = TtsVoicePackStorage(context),
    private val routes: TtsRouteSelector = TtsRouteSelector(context)
) {
    private val appContext = context.applicationContext

    fun needsDownload(language: AppLanguage): Boolean {
        val entry = catalog.entryFor(language) ?: return false
        if (!entry.hasPublishedUrl()) return false
        return !storage.isInstalled(entry)
    }

    /**
     * ZH and EN are fully covered by Serena pre-generated MP3 packs (Tier-0 starter + auto Wi-Fi packs
     * in Lite, or 100% bundled in Full APK), so avoid interrupting onboarding or language switches
     * with a 67 MB Piper ONNX download modal for those languages.
     */
    fun shouldOfferInteractivePrompt(language: AppLanguage): Boolean {
        if (language == AppLanguage.ZH || language == AppLanguage.EN) return false
        return needsDownload(language)
    }

    fun canOfferDownload(language: AppLanguage): Boolean {
        val entry = catalog.entryFor(language) ?: return false
        return entry.hasPublishedUrl()
    }

    fun formatPackSize(language: AppLanguage): String? {
        val bytes = catalog.entryFor(language)?.sizeBytes ?: return null
        if (bytes <= 0L) return null
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 10.0) "${mb.toInt()} MB" else String.format("%.1f MB", mb)
    }

    suspend fun download(
        language: AppLanguage,
        onProgress: (percent: Int) -> Unit = {}
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val entry = catalog.entryFor(language)
            ?: return@withContext Result.failure(IllegalArgumentException("No pack for ${language.code}"))
        val urls = routes.order(entry.publishedUrls())
        if (urls.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Pack URL not published yet"))
        }
        if (storage.isInstalled(entry)) return@withContext Result.success(Unit)

        val winner = RacingHttpsDownloader.probeFastest(
            urls = routes.probeCandidates(urls),
            userAgent = USER_AGENT
        )
        val ordered = if (winner != null) listOf(winner) + urls.filterNot { it == winner } else urls

        val targetDir = storage.packDir(entry)
        targetDir.mkdirs()
        val zipTemp = File(appContext.cacheDir, "tts_${entry.languageCode}_v${entry.version}.zip")
        var lastError: Exception? = null

        try {
            for (url in ordered) {
                try {
                    zipTemp.delete()
                    RacingHttpsDownloader.downloadToFile(
                        urlString = url,
                        dest = zipTemp,
                        knownSize = entry.sizeBytes,
                        userAgent = USER_AGENT,
                        connectTimeoutMs = 30_000,
                        readTimeoutMs = READ_STALL_TIMEOUT_MS,
                        finalProgressPercent = 100,
                        onProgress = onProgress
                    )
                    routes.remember(url)
                    val expected = entry.sha256?.lowercase()
                    if (!expected.isNullOrBlank()) {
                        val actual = TtsVoicePackStorage.sha256Hex(zipTemp).lowercase()
                        if (actual != expected) {
                            error("SHA-256 mismatch for ${entry.languageCode}")
                        }
                    }
                    TtsVoicePackStorage.unzipTo(zipTemp, targetDir)
                    val missingFiles = entry.entryFiles.filter { !File(targetDir, it).isFile }
                    if (missingFiles.isNotEmpty()) {
                        error("Zip missing: ${missingFiles.joinToString()}")
                    }
                    if (entry.dataDir.isNotBlank() && !File(targetDir, entry.dataDir).isDirectory) {
                        error("Zip missing directory: ${entry.dataDir}")
                    }
                    storage.markInstalled(entry)
                    return@withContext Result.success(Unit)
                } catch (e: Exception) {
                    lastError = e
                    routes.forget()
                    storage.clearPack(entry)
                }
            }
            Result.failure(lastError ?: IllegalStateException("Download failed"))
        } finally {
            zipTemp.delete()
        }
    }

    private companion object {
        const val USER_AGENT = "tv-kids-game-tts/1.2"
        const val READ_STALL_TIMEOUT_MS = 20_000
    }
}
