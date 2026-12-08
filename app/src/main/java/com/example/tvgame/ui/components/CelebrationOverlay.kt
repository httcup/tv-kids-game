package com.example.tvgame.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class ParticleShape { STAR, RIBBON, DOT }

private data class ConfettiParticle(
    val angleRad: Float,
    val speed: Float,
    val spinSpeed: Float,
    val sizePx: Float,
    val color: Color,
    val shape: ParticleShape,
    val startOffsetX: Float,
    val startOffsetY: Float = 0f
)

private val celebrationPalette = listOf(
    Color(0xFFFFC300), // 星星金
    Color(0xFFFF6B6B), // 珊瑚红
    Color(0xFF38B6E8), // 天空蓝
    Color(0xFF52B788), // 薄荷绿
    Color(0xFF9370DB), // 梦幻紫
    Color(0xFFFF9EBB)  // 樱花粉
)

/**
 * 全屏低幼风星星与彩带庆祝粒子动效层：
 * - 普通答题小庆祝：中央单簇轻快礼花（1200ms）
 * - 通关贴纸盛大庆祝（[grandCelebration] = true）：左右双礼炮 + 中央大星芒喷泉（1650ms）
 * - 自动根据设备性能分级调整粒子密度，复用单个 Path 对象避免每帧 GC 抖动，不抢夺遥控器焦点
 */
@Composable
fun CelebrationConfettiOverlay(
    burstKey: Int,
    modifier: Modifier = Modifier,
    grandCelebration: Boolean = false
) {
    val perf = LocalTvPerformanceProfile.current
    val baseCount = perf.confettiParticleCount
    val particleCount = if (grandCelebration) (baseCount * 1.6f).toInt() else baseCount
    val progress = remember { Animatable(1f) }
    val reusableStarPath = remember { Path() }

    val particles = remember(burstKey, particleCount, grandCelebration) {
        List(particleCount) { i ->
            val fraction = i / particleCount.toFloat()
            val emitterOffset = when {
                !grandCelebration -> ((i % 7) - 3) * 28f
                i % 3 == 0 -> -210f + ((i % 5) - 2) * 18f
                i % 3 == 1 -> 210f + ((i % 5) - 2) * 18f
                else -> ((i % 7) - 3) * 24f
            }
            val angleDeg = -162f + fraction * 144f + ((i * 37) % 21 - 10)
            val speedBase = if (grandCelebration) 340f else 260f
            val sizeBase = if (grandCelebration) 18f else 14f
            ConfettiParticle(
                angleRad = (angleDeg * PI / 180.0).toFloat(),
                speed = speedBase + ((i * 73) % 260),
                spinSpeed = if (i % 2 == 0) 280f else -280f,
                sizePx = sizeBase + ((i * 17) % 16),
                color = celebrationPalette[i % celebrationPalette.size],
                shape = ParticleShape.entries[i % ParticleShape.entries.size],
                startOffsetX = emitterOffset,
                startOffsetY = if (grandCelebration && i % 3 != 2) 48f else 0f
            )
        }
    }

    LaunchedEffect(burstKey) {
        if (burstKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (grandCelebration) 1850 else 1500,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    if (burstKey <= 0 || progress.value >= 0.99f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        if (t >= 0.99f) return@Canvas
        val alpha = if (t < 0.74f) 1f else ((1f - t) / 0.26f).coerceIn(0f, 1f)
        val originX = size.width * 0.5f
        val originY = size.height * 0.40f
        val gravity = if (grandCelebration) 420f else 460f

        particles.forEach { p ->
            val x = originX + p.startOffsetX + cos(p.angleRad) * p.speed * t
            val y = originY + p.startOffsetY + sin(p.angleRad) * p.speed * t + 0.5f * gravity * t * t
            val rotation = p.spinSpeed * t
            val c = p.color.copy(alpha = alpha)

            rotate(degrees = rotation, pivot = Offset(x, y)) {
                when (p.shape) {
                    ParticleShape.STAR -> drawFivePointStar(
                        path = reusableStarPath,
                        center = Offset(x, y),
                        outerRadius = p.sizePx * 0.75f,
                        color = c
                    )
                    ParticleShape.RIBBON -> drawRoundRect(
                        color = c,
                        topLeft = Offset(x - p.sizePx * 0.52f, y - p.sizePx * 0.25f),
                        size = Size(p.sizePx * 1.04f, p.sizePx * 0.50f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    ParticleShape.DOT -> drawCircle(
                        color = c,
                        radius = p.sizePx * 0.38f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawFivePointStar(
    path: Path,
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.46f
    path.reset()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val px = center.x + (r * cos(angle)).toFloat()
        val py = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(px, py) else lineToStar(path, px, py)
    }
    path.close()
    drawPath(path, color = color)
}

private fun lineToStar(path: Path, x: Float, y: Float) {
    path.lineTo(x, y)
}
