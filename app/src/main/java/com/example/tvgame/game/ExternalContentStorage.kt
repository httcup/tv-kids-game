package com.example.tvgame.game

import android.content.Context
import android.os.SystemClock
import java.io.File

/**
 * 外置内容根目录：[externalFilesDir]/content/
 * - `content/islands/`：外置新增主题岛定义（`.json` 文件）
 * - `content/packs/`：外置新增选关课包（`*_manifest.json` 文件）
 * - `content/audio/`：外置离线配音直读目录（根目录单文件覆盖优先 + `content/audio/packs/<packId>/` 分片语音包 + `O(1)` 内存索引）
 * - `content/images/`：外置自定义插画图元目录（`.png` / `.webp` / `.jpg` 文件）
 * - `content/downloads/`：可选离线侧载/U盘预置 `.zip` 暂存目录
 * 与 assets 使用相同相对路径；外置文件优先，缺失时回退内置 assets / res/raw / 矢量插画。
 */
object ExternalContentStorage {
    const val CONTENT_DIR_NAME = "content"
    const val PACKS_SUBDIR = "packs"
    const val ISLANDS_SUBDIR = "islands"
    const val AUDIO_SUBDIR = "audio"
    const val AUDIO_PACKS_SUBDIR = "packs"
    const val IMAGES_SUBDIR = "images"
    const val DOWNLOADS_SUBDIR = "downloads"

    val SUPPORTED_IMAGE_EXTENSIONS = listOf("png", "webp", "jpg", "jpeg")
    val SUPPORTED_AUDIO_EXTENSIONS = listOf("mp3", "ogg", "wav", "m4a")

    /** 内置 manifest 仅覆盖题库，不新增选关卡片。 */
    val BUILTIN_MANIFEST_FILES = GameContentIds.ALL_BUILTIN_MANIFESTS

    private const val MIN_VALID_AUDIO_BYTES = 100L
    private const val STAT_THROTTLE_MS = 2_000L

    private data class AudioIndexSnapshot(
        val audioRootPath: String,
        val rootLastModified: Long,
        val packsLastModified: Long,
        @Volatile var lastStatElapsedMs: Long,
        val filesByStem: Map<String, File>
    )

    private val audioIndexLock = Any()
    @Volatile
    private var audioIndexSnapshot: AudioIndexSnapshot? = null

    fun contentRoot(context: Context): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, CONTENT_DIR_NAME).also { it.mkdirs() }
    }

    fun packsRoot(context: Context): File =
        File(contentRoot(context), PACKS_SUBDIR).also { it.mkdirs() }

    fun islandsRoot(context: Context): File =
        File(contentRoot(context), ISLANDS_SUBDIR).also { it.mkdirs() }

    fun audioRoot(context: Context): File =
        File(contentRoot(context), AUDIO_SUBDIR).also { it.mkdirs() }

    fun audioPacksRoot(context: Context): File =
        File(audioRoot(context), AUDIO_PACKS_SUBDIR).also { it.mkdirs() }

    fun imagesRoot(context: Context): File =
        File(contentRoot(context), IMAGES_SUBDIR).also { it.mkdirs() }

    fun stagedDownloadsRoot(context: Context): File =
        File(contentRoot(context), DOWNLOADS_SUBDIR).also { it.mkdirs() }

    fun externalFile(context: Context, relativePath: String): File =
        File(contentRoot(context), relativePath)

    fun hasExternal(context: Context, relativePath: String): Boolean =
        externalFile(context, relativePath).isFile

    /**
     * 判断配置令牌是否显式指向外置图片（如 `"saturn.webp"`、`"images/rover.png"`、`"IMG:ufo"`）。
     */
    fun isExplicitImageToken(raw: String?): Boolean {
        val clean = raw?.trim().orEmpty()
        if (clean.isEmpty()) return false
        val lower = clean.lowercase()
        return lower.startsWith("img:") ||
            lower.startsWith("image:") ||
            lower.startsWith("$IMAGES_SUBDIR/") ||
            SUPPORTED_IMAGE_EXTENSIONS.any { lower.endsWith(".$it") }
    }

    /**
     * 提取外置图片令牌的不带目录与扩展名的干净词干（用于默认选项 ID / 标签兜底）。
     */
    fun imageTokenStem(raw: String): String {
        var clean = raw.trim()
        if (clean.lowercase().startsWith("img:")) clean = clean.substring(4).trim()
        if (clean.lowercase().startsWith("image:")) clean = clean.substring(6).trim()
        clean = clean.substringAfterLast('/')
        val dotIdx = clean.lastIndexOf('.')
        if (dotIdx > 0) {
            val ext = clean.substring(dotIdx + 1).lowercase()
            if (ext in SUPPORTED_IMAGE_EXTENSIONS) {
                clean = clean.substring(0, dotIdx)
            }
        }
        return clean.trim()
    }

    /**
     * 查找外置自定义图片文件（支持 `content/images/` 下的 `.png`、`.webp`、`.jpg`）：
     * - 支持文件名直写：`"space_saturn_rings.webp"` -> `content/images/space_saturn_rings.webp`
     * - 支持相对路径：`"images/space_astronaut_bear.png"`
     * - 支持前缀或词干自动补全后缀：`"IMG:space_moon_rover"` / `"space_moon_rover"`
     */
    fun resolveExternalImageFile(context: Context, tokenOrPath: String?): File? {
        var clean = tokenOrPath?.trim().orEmpty()
        if (clean.isEmpty()) return null
        when {
            clean.lowercase().startsWith("img:") -> clean = clean.substring(4).trim()
            clean.lowercase().startsWith("image:") -> clean = clean.substring(6).trim()
        }
        clean = clean.trimStart('/', '\\').replace('\\', '/')
        if (clean.isEmpty() || clean.contains("..")) return null

        val cRoot = contentRoot(context)
        val iRoot = imagesRoot(context)
        val lower = clean.lowercase()
        val hasSupportedExt = SUPPORTED_IMAGE_EXTENSIONS.any { lower.endsWith(".$it") }

        val candidates = buildList {
            if (hasSupportedExt) {
                if ('/' in clean) {
                    add(File(cRoot, clean))
                    add(File(cRoot, lower))
                } else {
                    add(File(iRoot, clean))
                    add(File(iRoot, lower))
                    add(File(cRoot, clean))
                }
            } else {
                val baseDir = if ('/' in clean) cRoot else iRoot
                for (ext in SUPPORTED_IMAGE_EXTENSIONS) {
                    add(File(baseDir, "$clean.$ext"))
                    if (clean != lower) {
                        add(File(baseDir, "$lower.$ext"))
                    }
                }
            }
        }
        return candidates.firstOrNull { it.isFile && it.length() > 32L }
    }

    /**
     * 清空内存音频索引缓存（供测试环境切换目录或清理外置资源后立即生效）。
     */
    fun invalidateAudioIndex() {
        synchronized(audioIndexLock) {
            audioIndexSnapshot = null
        }
    }

    /**
     * 扫描 `content/audio/packs/<packId>/` 与 `content/audio/` 根目录，原子更新 `O(1)` 内存哈希索引。
     * 优先级：`content/audio/` 根目录同名文件 > `content/audio/packs/<packId>/` 分片语音包文件。
     * @return 当前已索引的有效外置音频词条总数。
     */
    fun rebuildAudioIndex(context: Context): Int {
        val aRoot = audioRoot(context)
        val pRoot = File(aRoot, AUDIO_PACKS_SUBDIR)
        val snapshot = buildAudioSnapshot(aRoot, pRoot)
        synchronized(audioIndexLock) {
            audioIndexSnapshot = snapshot
        }
        return snapshot.filesByStem.size
    }

    /**
     * 返回当前内存索引中已就绪的外置音频词条总数。
     */
    fun indexedExternalAudioCount(context: Context): Int =
        ensureAudioSnapshot(context).filesByStem.size

    /**
     * `O(1)` 查找外置离线语音文件（如 `zh_ext_island_space` 或按需下载的 `en_animal_opt_panda`）：
     * - 2 秒节流窗口内完全零磁盘 `stat()` 系统调用，遥控器高速移焦零卡顿；
     * - 根目录 `content/audio/` 下的 `.mp3` 优先级高于分片包 `content/audio/packs/<packId>/` 下的 `.mp3`。
     */
    fun resolveExternalAudioFile(context: Context, resourceName: String): File? {
        val clean = resourceName.trim().lowercase()
        if (clean.isEmpty()) return null
        val snapshot = ensureAudioSnapshot(context)
        return snapshot.filesByStem[clean]
    }

    private fun ensureAudioSnapshot(context: Context): AudioIndexSnapshot {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        val aRoot = File(File(base, CONTENT_DIR_NAME), AUDIO_SUBDIR)
        val expectedPath = aRoot.absolutePath
        val now = runCatching { SystemClock.elapsedRealtime() }.getOrDefault(System.currentTimeMillis())

        val current = audioIndexSnapshot
        if (current != null && current.audioRootPath == expectedPath) {
            if (now - current.lastStatElapsedMs in 0 until STAT_THROTTLE_MS) {
                return current
            }
            val pRoot = File(aRoot, AUDIO_PACKS_SUBDIR)
            val rootMod = if (aRoot.exists()) aRoot.lastModified() else 0L
            val packsMod = computePacksSignature(pRoot)
            if (rootMod == current.rootLastModified && packsMod == current.packsLastModified) {
                current.lastStatElapsedMs = now
                return current
            }
        }

        synchronized(audioIndexLock) {
            val recheck = audioIndexSnapshot
            if (recheck != null && recheck.audioRootPath == expectedPath) {
                val pRoot = File(aRoot, AUDIO_PACKS_SUBDIR)
                val rootMod = if (aRoot.exists()) aRoot.lastModified() else 0L
                val packsMod = computePacksSignature(pRoot)
                if (rootMod == recheck.rootLastModified && packsMod == recheck.packsLastModified) {
                    recheck.lastStatElapsedMs = now
                    return recheck
                }
            }
            aRoot.mkdirs()
            val pRoot = File(aRoot, AUDIO_PACKS_SUBDIR)
            val built = buildAudioSnapshot(aRoot, pRoot, now)
            audioIndexSnapshot = built
            return built
        }
    }

    private fun computePacksSignature(packsDir: File): Long {
        if (!packsDir.isDirectory) return 0L
        var sig = packsDir.lastModified()
        packsDir.listFiles()?.forEach { child ->
            if (child.isDirectory && !child.name.startsWith(".tmp_")) {
                sig = sig * 31L + child.name.hashCode() + child.lastModified()
            }
        }
        return sig
    }

    private fun buildAudioSnapshot(
        aRoot: File,
        pRoot: File,
        nowElapsedMs: Long = runCatching { SystemClock.elapsedRealtime() }.getOrDefault(System.currentTimeMillis())
    ): AudioIndexSnapshot {
        val map = HashMap<String, File>(2048)

        // 1. 先扫描分片包目录 content/audio/packs/<packId>/（按目录名升序，忽略临时解压目录 .tmp_ 前缀）
        if (pRoot.isDirectory) {
            pRoot.listFiles()
                ?.filter { it.isDirectory && !it.name.startsWith(".tmp_") }
                ?.sortedBy { it.name }
                ?.forEach { packDir ->
                    indexAudioFilesInDirectory(packDir, map, allowOverwrite = true)
                }
        }

        // 2. 再扫描根目录 content/audio/（最高优先级，允许 ADB 单文件热覆盖分片包内同名音频）
        if (aRoot.isDirectory) {
            indexAudioFilesInDirectory(aRoot, map, allowOverwrite = true)
        }

        val rootMod = if (aRoot.exists()) aRoot.lastModified() else 0L
        val packsMod = computePacksSignature(pRoot)
        return AudioIndexSnapshot(
            audioRootPath = aRoot.absolutePath,
            rootLastModified = rootMod,
            packsLastModified = packsMod,
            lastStatElapsedMs = nowElapsedMs,
            filesByStem = map
        )
    }

    private fun indexAudioFilesInDirectory(
        dir: File,
        into: MutableMap<String, File>,
        allowOverwrite: Boolean
    ) {
        val files = dir.listFiles() ?: return
        // 按扩展名优先级匹配，确保同名既有 .wav 又有 .mp3 时优先命中 .mp3
        for (file in files) {
            if (!file.isFile || file.length() <= MIN_VALID_AUDIO_BYTES) continue
            val dot = file.name.lastIndexOf('.')
            if (dot <= 0) continue
            val ext = file.name.substring(dot + 1).lowercase()
            val extRank = SUPPORTED_AUDIO_EXTENSIONS.indexOf(ext)
            if (extRank < 0) continue
            val stem = file.name.substring(0, dot).lowercase()
            val existing = into[stem]
            if (existing == null) {
                into[stem] = file
            } else if (allowOverwrite) {
                val existingSameDir = existing.parentFile == dir
                if (!existingSameDir) {
                    into[stem] = file
                } else {
                    val existingExt = existing.extension.lowercase()
                    val existingRank = SUPPORTED_AUDIO_EXTENSIONS.indexOf(existingExt)
                    if (existingRank < 0 || extRank < existingRank) {
                        into[stem] = file
                    }
                }
            }
        }
    }

    /**
     * 读取包内文本：外置优先，否则 assets。
     */
    fun readText(context: Context, relativePath: String): String {
        val ext = externalFile(context, relativePath)
        if (ext.isFile) return ext.readText()
        return context.assets.open(relativePath).bufferedReader().use { it.readText() }
    }

    /**
     * 列举 `content/islands/` 下用于动态注册新主题岛的 JSON 定义文件。
     */
    fun listDiscoverableIslands(context: Context): List<File> {
        return islandsRoot(context)
            .listFiles { f -> f.isFile && f.name.endsWith(".json") }
            ?.sortedBy { it.name }
            .orEmpty()
    }

    /**
     * 列举可用于注册新选关的外置 manifest（含 plugin 元数据）。
     */
    fun listDiscoverableManifests(context: Context): List<File> {
        val root = contentRoot(context)
        val found = linkedSetOf<File>()
        root.listFiles { f -> f.isFile && f.name.endsWith("_manifest.json") }
            ?.sortedBy { it.name }
            ?.forEach { f ->
                if (f.name !in BUILTIN_MANIFEST_FILES) found.add(f)
            }
        packsRoot(context).listFiles { f -> f.isFile && f.name.endsWith("_manifest.json") }
            ?.sortedBy { it.name }
            ?.forEach { found.add(it) }
        return found.toList()
    }

    fun absolutePathForDisplay(context: Context): String = contentRoot(context).absolutePath
}
