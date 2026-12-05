package com.example.tvgame.audio.tts

import android.content.Context
import com.example.tvgame.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads optional Piper voice packs when [TtsVoicePackEntry.downloadUrl] is set.
 * Main release APK stays small; models ship as separate Release assets.
 */
class TtsVoicePackDownloader(
    context: Context,
    private val catalog: TtsVoicePackCatalog = TtsVoicePackCatalog.load(context),
    private val storage: TtsVoicePackStorage = TtsVoicePackStorage(context)
) {
    private val appContext = context.applicationContext

    fun needsDownload(language: AppLanguage): Boolean {
        val entry = catalog.entryFor(language) ?: return false
        if (!entry.hasPublishedUrl()) return false
        return !storage.isInstalled(entry)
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
        val urls = entry.publishedUrls()
        if (urls.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Pack URL not published yet"))
        }
        if (storage.isInstalled(entry)) return@withContext Result.success(Unit)

        val targetDir = storage.packDir(entry)
        targetDir.mkdirs()
        val zipTemp = File(appContext.cacheDir, "tts_${entry.languageCode}_v${entry.version}.zip")
        var lastError: Exception? = null

        try {
            for (url in urls) {
                try {
                    zipTemp.delete()
                    downloadUrl(url, zipTemp, entry.sizeBytes, onProgress)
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
                    storage.clearPack(entry)
                }
            }
            Result.failure(lastError ?: IllegalStateException("Download failed"))
        } finally {
            zipTemp.delete()
        }
    }

    private fun downloadUrl(
        urlString: String,
        dest: File,
        knownSize: Long,
        onProgress: (Int) -> Unit
    ) {
        val conn = openHttps(urlString)
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            error("HTTP $code for $urlString")
        }
        val total = when {
            knownSize > 0 -> knownSize
            else -> conn.contentLengthLong.coerceAtLeast(0L)
        }
        var downloaded = 0L
        BufferedInputStream(conn.inputStream).use { input ->
            FileOutputStream(dest).use { output ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n <= 0) break
                    output.write(buf, 0, n)
                    downloaded += n
                    if (total > 0) {
                        onProgress(((downloaded * 100) / total).toInt().coerceIn(0, 99))
                    }
                }
            }
        }
        conn.disconnect()
        onProgress(100)
    }

    /** Follow https→https redirects; Android often skips cross-host Location. */
    private fun openHttps(startUrl: String): HttpURLConnection {
        var current = startUrl
        repeat(MAX_REDIRECTS) {
            require(current.startsWith("https://", ignoreCase = true)) {
                "Only https download URLs are allowed"
            }
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 30_000
                readTimeout = 120_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", USER_AGENT)
            }
            conn.connect()
            val code = conn.responseCode
            if (code in REDIRECT_CODES) {
                val next = conn.getHeaderField("Location").orEmpty().trim()
                conn.disconnect()
                require(next.isNotBlank()) { "Redirect without Location from $current" }
                current = if (next.startsWith("https://", ignoreCase = true)) {
                    next
                } else {
                    URL(URL(current), next).toString()
                }
                require(current.startsWith("https://", ignoreCase = true)) {
                    "Refusing non-https redirect to $current"
                }
            } else {
                return conn
            }
        }
        error("Too many redirects for $startUrl")
    }

    private companion object {
        const val USER_AGENT = "tv-kids-game-tts/1.2"
        const val MAX_REDIRECTS = 5
        val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)
    }
}
