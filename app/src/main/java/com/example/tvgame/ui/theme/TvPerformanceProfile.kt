package com.example.tvgame.ui.theme

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Android TV 设备性能与版本分级配置：
 * 仅在真正低版本 Android TV（API 21–27 / Android 5.0–8.1）或 1GB 级低内存老旧盒子上
 * 自动降级后台持续循环动画与粒子密度，避免误伤 Android 9+ 主流电视及 1.5GB/2GB 模拟器。
 */
@Immutable
data class TvPerformanceProfile(
    val isLowPowerDevice: Boolean,
    val enableAmbientAnimations: Boolean,
    val enableFocusPulse: Boolean,
    val enableRichShadows: Boolean,
    val confettiParticleCount: Int
) {
    companion object {
        val High = TvPerformanceProfile(
            isLowPowerDevice = false,
            enableAmbientAnimations = true,
            enableFocusPulse = true,
            enableRichShadows = true,
            confettiParticleCount = 28
        )

        val LowPower = TvPerformanceProfile(
            isLowPowerDevice = true,
            enableAmbientAnimations = false,
            enableFocusPulse = false,
            enableRichShadows = false,
            confettiParticleCount = 14
        )

        fun detect(context: Context): TvPerformanceProfile {
            val isLegacyAndroid = Build.VERSION.SDK_INT <= Build.VERSION_CODES.O_MR1
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            val isLowRam = am?.isLowRamDevice == true
            val totalMemMb = runCatching {
                val memInfo = ActivityManager.MemoryInfo()
                am?.getMemoryInfo(memInfo)
                memInfo.totalMem / (1024L * 1024L)
            }.getOrDefault(4096L)
            val cpuCores = Runtime.getRuntime().availableProcessors()

            val isVeryLowMem = totalMemMb in 1L..1152L
            val isLegacyLowCpu = cpuCores <= 2 && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
            val lowPower = isLegacyAndroid || isLowRam || isVeryLowMem || isLegacyLowCpu
            return if (lowPower) LowPower else High
        }
    }
}

val LocalTvPerformanceProfile = staticCompositionLocalOf { TvPerformanceProfile.High }

@Composable
fun rememberTvPerformanceProfile(): TvPerformanceProfile {
    val context = LocalContext.current
    return remember(context) { TvPerformanceProfile.detect(context) }
}
