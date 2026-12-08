package com.example.tvgame.audio.serena

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import com.example.tvgame.audio.VoiceRawResources
import com.example.tvgame.audio.net.RacingHttpsDownloader
import com.example.tvgame.audio.tts.TtsRouteSelector
import com.example.tvgame.audio.tts.TtsVoicePackStorage
import com.example.tvgame.game.ExternalContentStorage
import com.example.tvgame.i18n.AppLanguage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

sealed interface SerenaPackStatus {
    data object BundledInFullApk : SerenaPackStatus
    data object NotInstalled : SerenaPackStatus
    data class Downloading(val percent: Int) : SerenaPackStatus
    data class Installed(val installedFiles: Int, val bytesOnDisk: Long) : SerenaPackStatus
    data class Failed(val message: String) : SerenaPackStatus
}

/**
 * 苏瑶（Serena）高清离线 MP3 分包下载与生命周期管理器：
 * 1. `full` 全量变体自动识别 `VoiceRawResources.isFullBundle() == true`，直接标记为 [SerenaPackStatus.BundledInFullApk]，零重复下载；
 * 2. `lite` 轻量变体复用 [TtsRouteSelector] 的「阿里云 OSS + GitHub Release 前 32KB 竞速 + 代理兜底」管线；
 * 3. 优先支持 `files/content/downloads/<zipFileName>` 本地/U盘离线 ZIP 校验秒装，再走 HTTPS 下载 + SHA-256 校验 + `.tmp_<packId>` 原子目录切换；
 * 4. 每次安装或清理完成后自动调用 [ExternalContentStorage.rebuildAudioIndex] 刷新 `O(1)` 内存哈希索引。
 */
class SerenaAudioPackManager(
    context: Context,
    val catalog: SerenaAudioPackCatalog = SerenaAudioPackCatalog.load(context),
    private val routes: TtsRouteSelector = TtsRouteSelector(context),
    private val isFullBundleProvider: () -> Boolean = { VoiceRawResources.isFullBundle() }
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val packLocks = ConcurrentHashMap<String, Mutex>()

    private val _statuses = MutableStateFlow<Map<String, SerenaPackStatus>>(computeFastInitialStatuses())
    val statuses: StateFlow<Map<String, SerenaPackStatus>> = _statuses.asStateFlow()

    init {
        if (!isFullBundleProvider()) {
            refreshStatusesAsync()
        }
    }

    private fun lockFor(packId: String): Mutex =
        packLocks.getOrPut(packId) { Mutex() }

    fun packDir(entry: SerenaAudioPackEntry): File =
        File(ExternalContentStorage.audioPacksRoot(appContext), entry.packId)

    /** 同步刷新各语音包磁盘状态（请在后台 IO 线程调用，避免主线程遍历上千个 MP3）。 */
    fun refreshStatuses() {
        _statuses.value = computeDiskStatuses()
    }

    /** 在 IO 协程池异步刷新各语音包状态，不阻塞 Android TV 主线程。 */
    fun refreshStatusesAsync() {
        scope.launch {
            val scanned = computeDiskStatuses()
            _statuses.update { prev ->
                scanned.mapValues { (packId, diskStatus) ->
                    val cur = prev[packId]
                    if (cur is SerenaPackStatus.Downloading) cur else diskStatus
                }
            }
        }
    }

    private fun computeFastInitialStatuses(): Map<String, SerenaPackStatus> {
        val fullBundled = isFullBundleProvider()
        val initial: SerenaPackStatus = if (fullBundled) {
            SerenaPackStatus.BundledInFullApk
        } else {
            SerenaPackStatus.NotInstalled
        }
        return catalog.packs.associate { it.packId to initial }
    }

    private fun computeDiskStatuses(): Map<String, SerenaPackStatus> {
        val fullBundled = isFullBundleProvider()
        return catalog.packs.associate { entry ->
            val status = if (fullBundled) {
                SerenaPackStatus.BundledInFullApk
            } else {
                inspectDiskStatus(entry)
            }
            entry.packId to status
        }
    }

    fun inspectDiskStatus(entry: SerenaAudioPackEntry): SerenaPackStatus {
        if (isFullBundleProvider()) return SerenaPackStatus.BundledInFullApk
        val dir = packDir(entry)
        if (!dir.isDirectory) return SerenaPackStatus.NotInstalled
        val marker = File(dir, INSTALLED_MARKER)
        if (!marker.isFile) return SerenaPackStatus.NotInstalled
        val parts = runCatching { marker.readText().trim().split("|") }.getOrDefault(emptyList())
        val installedVer = parts.getOrNull(0)?.toIntOrNull() ?: -1
        if (installedVer != entry.version) return SerenaPackStatus.NotInstalled
        if (entry.sampleFiles.any { !File(dir, it).isFile }) return SerenaPackStatus.NotInstalled

        val mp3Files = dir.listFiles { f -> f.isFile && f.name.endsWith(".mp3", ignoreCase = true) }.orEmpty()
        if (entry.fileCount > 0 && mp3Files.size < entry.fileCount) {
            return SerenaPackStatus.NotInstalled
        }
        val totalBytes = mp3Files.sumOf { it.length() }
        return SerenaPackStatus.Installed(installedFiles = mp3Files.size, bytesOnDisk = totalBytes)
    }

    /**
     * 检测电视当前是否连接非计费高速网络（Wi-Fi 或有线以太网）。
     */
    fun isUnmeteredNetworkConnected(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val unmetered = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ||
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            hasInternet && unmetered
        } else {
            @Suppress("DEPRECATION")
            val info = cm.activeNetworkInfo
            @Suppress("DEPRECATION")
            info != null && info.isConnected && (
                info.type == ConnectivityManager.TYPE_WIFI ||
                    info.type == ConnectivityManager.TYPE_ETHERNET
                )
        }
    }

    /**
     * 在 Wi-Fi / 有线网络下按优先级后台静默补齐当前语言的苏瑶语音包（例如英文先装 8MB 核心包，再装 22MB 关卡包）。
     * 若 `content/downloads/` 下存在已预置的同名离线 ZIP，即使断网也会自动完成本地校验安装。
     */
    fun ensureLanguagePacksSilently(language: AppLanguage) {
        if (isFullBundleProvider()) return
        val candidates = catalog.packsForLanguage(language)
        if (candidates.isEmpty()) return
        scope.launch {
            val hasNetwork = isUnmeteredNetworkConnected()
            for (entry in candidates) {
                val diskStatus = inspectDiskStatus(entry)
                if (diskStatus is SerenaPackStatus.Installed || diskStatus is SerenaPackStatus.BundledInFullApk) {
                    updatePackStatus(entry.packId, diskStatus)
                    continue
                }
                val cur = _statuses.value[entry.packId]
                if (cur is SerenaPackStatus.Downloading) {
                    continue
                }
                val stagedZip = File(ExternalContentStorage.stagedDownloadsRoot(appContext), entry.zipFileName)
                if (!stagedZip.isFile && !hasNetwork) {
                    continue
                }
                installOrDownloadPack(entry.packId)
            }
        }
    }

    /**
     * 家长专区触发：后台异步下载单个指定语音包（使用管理器常驻作用域，离开家长面板不会中断下载）。
     */
    fun downloadPackAsync(packId: String) {
        if (isFullBundleProvider()) return
        scope.launch {
            installOrDownloadPack(packId)
        }
    }

    /**
     * 家长专区触发：后台异步清理指定语音包。
     */
    fun removeInstalledPackAsync(packId: String) {
        if (isFullBundleProvider()) return
        scope.launch {
            removeInstalledPack(packId)
        }
    }

    /**
     * 家长专区触发：一键后台下载全部未安装的中英双语包。
     */
    fun downloadAllMissingAsync() {
        if (isFullBundleProvider()) return
        scope.launch {
            for (entry in catalog.packs.sortedBy { it.priority }) {
                val diskStatus = inspectDiskStatus(entry)
                if (diskStatus is SerenaPackStatus.Installed || diskStatus is SerenaPackStatus.BundledInFullApk) {
                    updatePackStatus(entry.packId, diskStatus)
                    continue
                }
                val cur = _statuses.value[entry.packId]
                if (cur !is SerenaPackStatus.Downloading) {
                    installOrDownloadPack(entry.packId)
                }
            }
        }
    }

    /**
     * 安装或下载指定 [packId]：
     * 1. 若 `content/downloads/<zipFileName>` 已存在且 SHA-256 匹配，直接离线解压；
     * 2. 否则通过 OSS + GitHub 32KB 竞速下载至缓存区、校验 SHA-256 并原子切换落盘。
     */
    suspend fun installOrDownloadPack(
        packId: String,
        customZipFile: File? = null
    ): Result<SerenaPackStatus.Installed> = withContext(Dispatchers.IO) {
        val entry = catalog.entryById(packId)
            ?: return@withContext Result.failure(IllegalArgumentException("Unknown packId: $packId"))

        lockFor(packId).withLock {
            val existing = inspectDiskStatus(entry)
            if (existing is SerenaPackStatus.Installed) {
                updatePackStatus(packId, existing)
                return@withContext Result.success(existing)
            }

            updatePackStatus(packId, SerenaPackStatus.Downloading(0))

            // 1. 优先探测显式传入或预置在 content/downloads/ 下的离线 ZIP
            val stagedZip = customZipFile
                ?: File(ExternalContentStorage.stagedDownloadsRoot(appContext), entry.zipFileName)
                    .takeIf { it.isFile }
            if (stagedZip != null && stagedZip.isFile) {
                val localInstall = runCatching { verifyAndAtomicExtract(entry, stagedZip) }
                if (localInstall.isSuccess) {
                    val installed = localInstall.getOrThrow()
                    updatePackStatus(packId, installed)
                    return@withContext Result.success(installed)
                } else {
                    Log.w(TAG, "Staged zip check failed for ${stagedZip.absolutePath}, falling back to network", localInstall.exceptionOrNull())
                    if (customZipFile != null) {
                        val msg = localInstall.exceptionOrNull()?.message ?: "离线 ZIP 校验失败"
                        updatePackStatus(packId, SerenaPackStatus.Failed(msg))
                        return@withContext Result.failure(localInstall.exceptionOrNull()!!)
                    }
                }
            }

            // 2. 双源 32KB 竞速 HTTPS 下载
            val urls = routes.order(entry.publishedUrls())
            if (urls.isEmpty()) {
                val err = IllegalStateException("未配置可用下载地址")
                updatePackStatus(packId, SerenaPackStatus.Failed(err.message!!))
                return@withContext Result.failure(err)
            }

            val winner = RacingHttpsDownloader.probeFastest(
                urls = routes.probeCandidates(urls),
                userAgent = USER_AGENT
            )
            val orderedUrls = if (winner != null) listOf(winner) + urls.filterNot { it == winner } else urls
            val zipTemp = File(appContext.cacheDir, "${entry.packId}_v${entry.version}.zip.part")
            var lastError: Exception? = null

            try {
                for (url in orderedUrls) {
                    try {
                        zipTemp.delete()
                        RacingHttpsDownloader.downloadToFile(
                            urlString = url,
                            dest = zipTemp,
                            knownSize = entry.sizeBytes,
                            userAgent = USER_AGENT,
                            finalProgressPercent = 99
                        ) { pct ->
                            updatePackStatus(packId, SerenaPackStatus.Downloading(pct))
                        }
                        val installed = verifyAndAtomicExtract(entry, zipTemp)
                        routes.remember(url)
                        updatePackStatus(packId, installed)
                        return@withContext Result.success(installed)
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed downloading $packId from $url", e)
                        lastError = e
                        routes.forget()
                    }
                }
                val finalErr = lastError ?: IllegalStateException("语音包下载失败")
                updatePackStatus(packId, SerenaPackStatus.Failed(finalErr.message ?: "网络或校验失败"))
                Result.failure(finalErr)
            } finally {
                zipTemp.delete()
            }
        }
    }

    /**
     * 清理指定按需语音包以释放电视存储空间，并同步刷新 `O(1)` 内存音频索引。
     */
    suspend fun removeInstalledPack(packId: String): Boolean = withContext(Dispatchers.IO) {
        val entry = catalog.entryById(packId) ?: return@withContext false
        if (isFullBundleProvider()) return@withContext false
        lockFor(packId).withLock {
            val dir = packDir(entry)
            val deleted = if (dir.exists()) dir.deleteRecursively() else true
            ExternalContentStorage.rebuildAudioIndex(appContext)
            updatePackStatus(packId, inspectDiskStatus(entry))
            deleted
        }
    }

    private fun verifyAndAtomicExtract(
        entry: SerenaAudioPackEntry,
        zipFile: File
    ): SerenaPackStatus.Installed {
        val expectedSha = entry.sha256.trim().lowercase()
        if (expectedSha.isNotEmpty()) {
            val actualSha = TtsVoicePackStorage.sha256Hex(zipFile).lowercase()
            if (actualSha != expectedSha) {
                error("SHA-256 校验不一致 (${entry.packId})")
            }
        }

        val packsRoot = ExternalContentStorage.audioPacksRoot(appContext)
        val tempExtractDir = File(packsRoot, ".tmp_${entry.packId}_${System.currentTimeMillis()}")
        val finalDir = packDir(entry)
        try {
            if (tempExtractDir.exists()) tempExtractDir.deleteRecursively()
            tempExtractDir.mkdirs()
            TtsVoicePackStorage.unzipTo(zipFile, tempExtractDir)

            val missingSamples = entry.sampleFiles.filter { !File(tempExtractDir, it).isFile }
            if (missingSamples.isNotEmpty()) {
                error("压缩包缺少音频样本: ${missingSamples.joinToString()}")
            }
            val mp3Files = tempExtractDir.listFiles { f ->
                f.isFile && f.name.endsWith(".mp3", ignoreCase = true)
            }.orEmpty()
            if (entry.fileCount > 0 && mp3Files.size < entry.fileCount) {
                error("解压音频数不足 (${mp3Files.size}/${entry.fileCount})")
            }

            File(tempExtractDir, INSTALLED_MARKER).writeText(
                "${entry.version}|${entry.sha256}|${mp3Files.size}"
            )

            if (finalDir.exists() && !finalDir.deleteRecursively()) {
                error("无法清理旧版语音目录 ${finalDir.name}")
            }
            if (!tempExtractDir.renameTo(finalDir)) {
                tempExtractDir.copyRecursively(finalDir, overwrite = true)
                tempExtractDir.deleteRecursively()
            }

            ExternalContentStorage.rebuildAudioIndex(appContext)
            val totalBytes = finalDir.listFiles { f ->
                f.isFile && f.name.endsWith(".mp3", ignoreCase = true)
            }?.sumOf { it.length() } ?: 0L
            return SerenaPackStatus.Installed(installedFiles = mp3Files.size, bytesOnDisk = totalBytes)
        } finally {
            if (tempExtractDir.exists()) {
                tempExtractDir.deleteRecursively()
            }
        }
    }

    private fun updatePackStatus(packId: String, status: SerenaPackStatus) {
        _statuses.update { prev -> prev + (packId to status) }
    }

    companion object {
        private const val TAG = "SerenaAudioPacks"
        const val INSTALLED_MARKER = ".installed"
        private const val USER_AGENT = "tv-kids-game-serena/1.3"

        @Volatile
        private var instance: SerenaAudioPackManager? = null

        fun getInstance(context: Context): SerenaAudioPackManager {
            return instance ?: synchronized(this) {
                instance ?: SerenaAudioPackManager(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
}
