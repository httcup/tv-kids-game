package com.example.tvgame.ui.theme

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceKind {
    TV,
    PHONE,
    TABLET
}

/**
 * 统一识别当前运行设备形态（Android TV / Android 手机 / Android 平板及折叠屏），
 * 并在保持客厅电视遥控器体验零退化的前提下，为触屏手机与平板提供自适应视口密度与触控交互策略。
 */
@Immutable
data class DeviceFormFactor(
    val kind: DeviceKind
) {
    val isTv: Boolean get() = kind == DeviceKind.TV
    val isPhone: Boolean get() = kind == DeviceKind.PHONE
    val isTablet: Boolean get() = kind == DeviceKind.TABLET
    val isTouchDevice: Boolean get() = kind != DeviceKind.TV

    companion object {
        val DefaultTv = DeviceFormFactor(DeviceKind.TV)

        fun classify(
            uiModeType: Int,
            hasLeanback: Boolean,
            hasTouchscreen: Boolean,
            smallestScreenWidthDp: Int
        ): DeviceFormFactor {
            val isTelevision = uiModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
                hasLeanback ||
                !hasTouchscreen
            if (isTelevision) {
                return DeviceFormFactor(DeviceKind.TV)
            }
            val kind = if (smallestScreenWidthDp >= 600) {
                DeviceKind.TABLET
            } else {
                DeviceKind.PHONE
            }
            return DeviceFormFactor(kind)
        }

        fun detect(context: Context, configuration: Configuration): DeviceFormFactor {
            val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
            val uiModeType = uiModeManager?.currentModeType
                ?: (configuration.uiMode and Configuration.UI_MODE_TYPE_MASK)
            val pm = context.packageManager
            val hasLeanback = runCatching {
                pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
            }.getOrDefault(false)
            val hasTouchscreen = runCatching {
                pm.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN) ||
                    pm.hasSystemFeature(PackageManager.FEATURE_FAKETOUCH)
            }.getOrDefault(false)
            val sw = configuration.smallestScreenWidthDp
            return classify(
                uiModeType = uiModeType,
                hasLeanback = hasLeanback,
                hasTouchscreen = hasTouchscreen,
                smallestScreenWidthDp = sw
            )
        }

        /**
         * 计算将任意分辨率物理安全区（扣除手机挖孔/刘海后）等比映射到绘本基准舞台（内胆 ≥ 864×488dp）的虚拟密度：
         * - TV 基准外框 960×540dp（含 48×26dp 过扫描安全边 → 864×488dp 舞台）；
         * - 手机/平板基准外框 912×516dp（含 24×14dp 触屏呼吸边 → 同样保证 864×488dp 舞台，无过扫描浪费，卡片触控面积更大）。
         */
        fun computeViewportDensity(
            safeWidthPx: Float,
            safeHeightPx: Float,
            fallbackDensity: Float,
            isTouchDevice: Boolean
        ): Float {
            if (safeWidthPx <= 0f || safeHeightPx <= 0f) {
                return fallbackDensity.coerceAtLeast(0.75f)
            }
            val baseWidthDp = if (isTouchDevice) TOUCH_BASE_WIDTH_DP else TV_BASE_WIDTH_DP
            val baseHeightDp = if (isTouchDevice) TOUCH_BASE_HEIGHT_DP else TV_BASE_HEIGHT_DP
            val scaleX = safeWidthPx / baseWidthDp
            val scaleY = safeHeightPx / baseHeightDp
            return minOf(scaleX, scaleY).coerceIn(0.5f, 8.0f)
        }

        const val TV_BASE_WIDTH_DP = 960f
        const val TV_BASE_HEIGHT_DP = 540f
        const val TOUCH_BASE_WIDTH_DP = 912f
        const val TOUCH_BASE_HEIGHT_DP = 516f
    }
}

val LocalDeviceFormFactor = staticCompositionLocalOf { DeviceFormFactor.DefaultTv }

@Composable
fun rememberDeviceFormFactor(): DeviceFormFactor {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(
        context,
        configuration.uiMode,
        configuration.smallestScreenWidthDp
    ) {
        DeviceFormFactor.detect(context, configuration)
    }
}

/**
 * 当前是否处于遥控器/键盘焦点导航模式：
 * - Android TV 恒为 true；
 * - Android 手机与平板在触屏点击时为 false（不显示常驻金色焦点框，避免误导低幼儿童以为第一张卡是答案提示），
 *   一旦外接蓝牙手柄/键盘/遥控器按下方向键切换到 InputMode.Keyboard，立即自动恢复焦点框与移焦播音。
 */
@Composable
fun rememberIsDpadNavigationActive(): Boolean {
    val formFactor = LocalDeviceFormFactor.current
    if (formFactor.isTv) return true
    val inputModeManager = LocalInputModeManager.current
    return inputModeManager.inputMode == InputMode.Keyboard
}

/**
 * 全屏绘本自适应视口容器：
 * 1. [backdrop] 始终以原生像素铺满整块物理屏幕（包括 20:9 超宽手机边缘与挖孔摄像头背后，杜绝单侧黑边）；
 * 2. 交互内容区在触屏设备上自动避开 `displayCutout`（刘海/挖孔）与可见系统栏安全区，
 *    并通过 [LocalDensity] 将安全区等比缩放到 ≥ 864×488dp 的虚拟绘本画布，锁定 `fontScale = 1f` 防止系统超大字体撑爆卡片；
 * 3. 在 4:3 平板、折叠屏展开态或 21:9 带鱼屏手机上限制内容区最大宽高并居中，保持顶栏、中央剧场与底栏紧凑协调。
 */
@Composable
fun AdaptiveStorybookViewport(
    modifier: Modifier = Modifier,
    backdrop: @Composable BoxScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    val formFactor = LocalDeviceFormFactor.current
    val baseDensity = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val cutoutInsets = WindowInsets.displayCutout
    val barsInsets = WindowInsets.systemBars
    // 手机/平板横屏主要需避开左右挖孔屏与曲面瀑布边；沉浸式隐藏状态栏/导航栏时 barsInsets 为 0，弹出时自动退让
    val safeInsets = if (formFactor.isTouchDevice) cutoutInsets.union(barsInsets) else WindowInsets(0, 0, 0, 0)

    val leftInsetPx = if (formFactor.isTouchDevice) safeInsets.getLeft(baseDensity, layoutDirection) else 0
    val rightInsetPx = if (formFactor.isTouchDevice) safeInsets.getRight(baseDensity, layoutDirection) else 0
    val topInsetPx = if (formFactor.isTouchDevice) safeInsets.getTop(baseDensity) else 0
    val bottomInsetPx = if (formFactor.isTouchDevice) safeInsets.getBottom(baseDensity) else 0

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        backdrop()

        val totalWidthPx = constraints.maxWidth.toFloat()
        val totalHeightPx = constraints.maxHeight.toFloat()
        val safeWidthPx = (totalWidthPx - leftInsetPx - rightInsetPx).coerceAtLeast(320f)
        val safeHeightPx = (totalHeightPx - topInsetPx - bottomInsetPx).coerceAtLeast(240f)

        val viewportDensityValue = DeviceFormFactor.computeViewportDensity(
            safeWidthPx = safeWidthPx,
            safeHeightPx = safeHeightPx,
            fallbackDensity = baseDensity.density,
            isTouchDevice = formFactor.isTouchDevice
        )
        val scaledDensity = remember(viewportDensityValue) {
            Density(density = viewportDensityValue, fontScale = 1f)
        }

        val leftSafeDp: Dp
        val rightSafeDp: Dp
        val topSafeDp: Dp
        val bottomSafeDp: Dp
        with(baseDensity) {
            leftSafeDp = leftInsetPx.toDp()
            rightSafeDp = rightInsetPx.toDp()
            topSafeDp = topInsetPx.toDp()
            bottomSafeDp = bottomInsetPx.toDp()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = leftSafeDp,
                    end = rightSafeDp,
                    top = topSafeDp,
                    bottom = bottomSafeDp
                ),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                val outerHorizontalPad = if (formFactor.isTouchDevice) 24.dp else 48.dp
                val outerVerticalPad = if (formFactor.isTouchDevice) 14.dp else 26.dp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = outerHorizontalPad, vertical = outerVerticalPad),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = if (formFactor.isTouchDevice) {
                            Modifier
                                .widthIn(max = 1040.dp)
                                .heightIn(max = 548.dp)
                                .fillMaxSize()
                        } else {
                            Modifier.fillMaxSize()
                        },
                        content = content
                    )
                }
            }
        }
    }
}
