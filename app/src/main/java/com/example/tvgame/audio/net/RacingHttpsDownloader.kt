package com.example.tvgame.audio.net

import android.os.Build
import com.example.tvgame.audio.tts.TtsRouteSelector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.atomic.AtomicReference

/**
 * Shared HTTPS-only mirror racing (32 KB Range probe) and streaming file downloader
 * used by both [com.example.tvgame.audio.serena.SerenaAudioPackManager] and
 * [com.example.tvgame.audio.tts.TtsVoicePackDownloader].
 *
 * - Enforces HTTPS across all cross-host redirects (`301/302/303/307/308`);
 * - Uses API-21-safe `Content-Length` resolution (avoids API-24 `contentLengthLong` crashes on Android 5/6 TV boxes);
 * - Respects coroutine cancellation during streaming and guarantees `HttpURLConnection.disconnect()` in `finally`.
 */
internal object RacingHttpsDownloader {
    private const val MAX_REDIRECTS = 5
    private const val PROBE_CONNECT_TIMEOUT_MS = 3_000
    private const val PROBE_READ_TIMEOUT_MS = 5_000
    private val REDIRECT_CODES = setOf(301, 302, 303, 307, 308)

    suspend fun probeFastest(
        urls: List<String>,
        userAgent: String,
        probeBytes: Int = TtsRouteSelector.PROBE_BYTES
    ): String? {
        if (urls.size < 2) return urls.firstOrNull()
        return coroutineScope {
            val winner = AtomicReference<String?>(null)
            val races = urls.map { url ->
                async(Dispatchers.IO) {
                    runCatching { probeRange(url, userAgent, probeBytes) }.onSuccess {
                        winner.compareAndSet(null, url)
                    }
                }
            }
            while (winner.get() == null && races.any { !it.isCompleted }) {
                delay(50L)
            }
            races.forEach { it.cancel() }
            winner.get()
        }
    }

    suspend fun downloadToFile(
        urlString: String,
        dest: File,
        knownSize: Long,
        userAgent: String,
        connectTimeoutMs: Int = 25_000,
        readTimeoutMs: Int = 20_000,
        finalProgressPercent: Int = 99,
        onProgress: (Int) -> Unit
    ) {
        val conn = openHttps(
            startUrl = urlString,
            userAgent = userAgent,
            connectTimeoutMs = connectTimeoutMs,
            readTimeoutMs = readTimeoutMs
        )
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                error("HTTP $code")
            }
            val total = if (knownSize > 0L) knownSize else resolveContentLength(conn).coerceAtLeast(0L)
            var downloaded = 0L
            var lastReportedPct = -1
            BufferedInputStream(conn.inputStream).use { input ->
                FileOutputStream(dest).use { output ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = input.read(buf)
                        if (n <= 0) break
                        output.write(buf, 0, n)
                        downloaded += n
                        if (total > 0L) {
                            val pct = ((downloaded * 100L) / total).toInt().coerceIn(0, 99)
                            if (pct != lastReportedPct) {
                                lastReportedPct = pct
                                onProgress(pct)
                            }
                        }
                    }
                }
            }
            onProgress(finalProgressPercent)
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun probeRange(
        urlString: String,
        userAgent: String,
        probeBytes: Int
    ) {
        val conn = openHttps(
            startUrl = urlString,
            userAgent = userAgent,
            connectTimeoutMs = PROBE_CONNECT_TIMEOUT_MS,
            readTimeoutMs = PROBE_READ_TIMEOUT_MS,
            range = "bytes=0-${probeBytes - 1}"
        )
        try {
            val code = conn.responseCode
            if (code != 206 && code !in 200..299) error("HTTP $code")
            var read = 0
            BufferedInputStream(conn.inputStream).use { input ->
                val buf = ByteArray(8 * 1024)
                while (read < probeBytes) {
                    currentCoroutineContext().ensureActive()
                    val n = input.read(buf, 0, minOf(buf.size, probeBytes - read))
                    if (n <= 0) break
                    read += n
                }
            }
            if (read <= 0) error("Empty probe")
        } finally {
            conn.disconnect()
        }
    }

    private fun openHttps(
        startUrl: String,
        userAgent: String,
        connectTimeoutMs: Int,
        readTimeoutMs: Int,
        range: String? = null
    ): HttpURLConnection {
        var current = startUrl
        repeat(MAX_REDIRECTS) {
            require(current.startsWith("https://", ignoreCase = true)) {
                "Only HTTPS download URLs are permitted"
            }
            val conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", userAgent)
                if (range != null) setRequestProperty("Range", range)
            }
            conn.connect()
            val code = conn.responseCode
            if (code in REDIRECT_CODES) {
                val next = conn.getHeaderField("Location").orEmpty().trim()
                conn.disconnect()
                require(next.isNotBlank()) { "Redirect missing Location" }
                current = if (next.startsWith("https://", ignoreCase = true)) {
                    next
                } else {
                    URL(URL(current), next).toString()
                }
                require(current.startsWith("https://", ignoreCase = true)) {
                    "Refusing non-HTTPS redirect to $current"
                }
            } else {
                return conn
            }
        }
        error("Too many redirects for $startUrl")
    }

    private fun resolveContentLength(conn: HttpURLConnection): Long {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val len = conn.contentLengthLong
            if (len >= 0L) return len
        }
        return conn.getHeaderField("Content-Length")?.trim()?.toLongOrNull()
            ?: conn.contentLength.toLong()
    }
}
