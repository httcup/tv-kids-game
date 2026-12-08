package com.example.tvgame.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.tvgame.game.ExternalContentStorage
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 面向 Android TV 低内存设备安全优化的外置插画加载器（零第三方网络图片库依赖）：
 * - 原生支持透明通道 `.png`、`.webp`（API 21+ 全量有损/无损透明支持）与 `.jpg`
 * - 先通过 `inJustDecodeBounds` 读取原始宽高，自动按 2 的幂下采样至 <= [DEFAULT_MAX_DIMENSION_PX]，杜绝 4K 大图导致电视盒 OOM
 * - 16 MB 容量上限内存 [LruCache]，缓存键绑定文件 `lastModified` 与 `length`，ADB 覆盖推送新图后可立即热刷新
 */
object ExternalImageLoader {
    const val DEFAULT_MAX_DIMENSION_PX = 512
    private const val MAX_CACHE_KB = 16 * 1024

    private data class CachedEntry(
        val bitmap: Bitmap,
        val imageBitmap: ImageBitmap
    )

    private val memoryCache = object : LruCache<String, CachedEntry>(MAX_CACHE_KB) {
        override fun sizeOf(key: String, value: CachedEntry): Int {
            return (value.bitmap.allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    /** Token -> 最近一次成功解码的 LruCache key，供主线程零磁盘 I/O 快路径直接命中缓存。 */
    private val tokenToCacheKey = ConcurrentHashMap<String, String>()

    fun peekCachedImageBitmap(
        tokenOrPath: String?,
        maxDimensionPx: Int = DEFAULT_MAX_DIMENSION_PX
    ): ImageBitmap? {
        val norm = tokenOrPath?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val cacheKey = tokenToCacheKey["$norm@$maxDimensionPx"] ?: return null
        return synchronized(memoryCache) {
            memoryCache.get(cacheKey)?.imageBitmap
        }
    }

    fun decodeSampledBitmap(
        file: File,
        maxDimensionPx: Int = DEFAULT_MAX_DIMENSION_PX
    ): Bitmap? {
        if (!file.isFile || file.length() <= 32L) return null
        val safeCap = maxDimensionPx.coerceIn(64, 1024)
        return runCatching {
            val bounds = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (bounds.outWidth / sampleSize > safeCap || bounds.outHeight / sampleSize > safeCap) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
        }.getOrNull()
    }

    fun loadImageBitmap(
        context: Context,
        tokenOrPath: String?,
        maxDimensionPx: Int = DEFAULT_MAX_DIMENSION_PX
    ): ImageBitmap? {
        val norm = tokenOrPath?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val file = ExternalContentStorage.resolveExternalImageFile(context, norm) ?: return null
        val cacheKey = "${file.absolutePath}@${file.lastModified()}:${file.length()}@$maxDimensionPx"
        synchronized(memoryCache) {
            memoryCache.get(cacheKey)?.let {
                tokenToCacheKey["$norm@$maxDimensionPx"] = cacheKey
                return it.imageBitmap
            }
        }
        val decoded = decodeSampledBitmap(file, maxDimensionPx) ?: return null
        val composeBitmap = decoded.asImageBitmap()
        synchronized(memoryCache) {
            memoryCache.put(cacheKey, CachedEntry(decoded, composeBitmap))
        }
        tokenToCacheKey["$norm@$maxDimensionPx"] = cacheKey
        return composeBitmap
    }

    fun clearCache() {
        tokenToCacheKey.clear()
        synchronized(memoryCache) {
            memoryCache.evictAll()
        }
    }
}

@Composable
fun rememberExternalImageBitmap(
    tokenOrPath: String?,
    maxDimensionPx: Int = ExternalImageLoader.DEFAULT_MAX_DIMENSION_PX
): ImageBitmap? {
    val context = LocalContext.current
    val initialCached = remember(tokenOrPath, maxDimensionPx) {
        ExternalImageLoader.peekCachedImageBitmap(tokenOrPath, maxDimensionPx)
    }
    if (tokenOrPath.isNullOrBlank()) return null
    val loaded by produceState<ImageBitmap?>(
        initialValue = initialCached,
        key1 = context,
        key2 = tokenOrPath,
        key3 = maxDimensionPx
    ) {
        val refreshed = withContext(Dispatchers.IO) {
            ExternalImageLoader.loadImageBitmap(context, tokenOrPath, maxDimensionPx)
        }
        if (refreshed != null || value != null) {
            value = refreshed
        }
    }
    return loaded
}

/**
 * 优先渲染 `content/images/` 下的外置 `.png` / `.webp` / `.jpg` 插画；
 * 若外置文件不存在或解码失败，则无感回退至 [fallback] 内置 3D 黏土绘本矢量插画。
 */
@Composable
fun ExternalBitmapArtwork(
    tokenOrPath: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    maxDimensionPx: Int = ExternalImageLoader.DEFAULT_MAX_DIMENSION_PX,
    fallback: (@Composable () -> Unit)? = null
) {
    val bitmap = rememberExternalImageBitmap(tokenOrPath, maxDimensionPx)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = contentScale,
            filterQuality = FilterQuality.Medium,
            modifier = modifier
        )
    } else {
        fallback?.invoke()
    }
}
