package com.example.tvgame.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.clipPath

/**
 * 3D 绘本风绘制原语：统一左上暖光、柔和贴地阴影、粘土圆体与「浮岛」底座。
 */

fun DrawScope.drawPictureBookGroundShadow(
    centerX: Float,
    baseY: Float,
    width: Float,
    height: Float,
    alpha: Float = 0.2f
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF2A3A32).copy(alpha = alpha),
                Color.Transparent
            ),
            center = Offset(centerX, baseY),
            radius = width * 0.55f
        ),
        topLeft = Offset(centerX - width * 0.5f, baseY - height * 0.4f),
        size = Size(width, height)
    )
}

/** 绘本风果梗 + 叶片（左上暖光一致） */
fun DrawScope.drawFruitStemAndLeaf(
    stemTop: Offset,
    stemBottom: Offset,
    leafTopLeft: Offset,
    leafSize: Size,
    stemColor: Color = Color(0xFF9C6B4E),
    leafColor: Color = Color(0xFF57C478)
) {
    drawLine(
        color = lerp(stemColor, Color(0xFF3E2A1C), 0.2f),
        start = stemBottom,
        end = stemTop,
        strokeWidth = 6f,
        cap = StrokeCap.Round
    )
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(lerp(leafColor, Color.White, 0.35f), leafColor, lerp(leafColor, Color(0xFF2E7A48), 0.25f)),
            start = leafTopLeft,
            end = Offset(leafTopLeft.x + leafSize.width, leafTopLeft.y + leafSize.height)
        ),
        topLeft = leafTopLeft,
        size = leafSize
    )
}

fun DrawScope.drawClaySphere(
    center: Offset,
    radius: Float,
    baseColor: Color,
    lightOffset: Offset = Offset(-radius * 0.32f, -radius * 0.36f)
) {
    val lit = lerp(baseColor, Color.White, 0.36f)
    val shade = lerp(baseColor, Color(0xFF1E1410), 0.32f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(lit, baseColor, shade),
            center = center + lightOffset,
            radius = radius * 1.55f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.5f),
        radius = radius * 0.18f,
        center = center + Offset(-radius * 0.42f, -radius * 0.45f)
    )
}

fun DrawScope.drawFloatingIslandPedestal(
    centerX: Float,
    topY: Float,
    width: Float,
    accent: Color
) {
    val crust = lerp(accent, Color(0xFF5A4235), 0.22f)
    val grass = lerp(accent, Color(0xFF6AB04C), 0.35f).copy(alpha = 0.92f)

    drawPictureBookGroundShadow(centerX, topY + width * 0.38f, width * 1.1f, width * 0.22f, alpha = 0.14f)

    val diskH = width * 0.14f
    listOf(
        width * 1.05f to crust.copy(alpha = 0.55f),
        width * 0.92f to crust,
        width * 0.78f to grass
    ).forEachIndexed { i, (w, color) ->
        val y = topY + i * diskH * 0.42f
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(lerp(color, Color.White, 0.28f), color, lerp(color, Color.Black, 0.12f)),
                startY = y - diskH * 0.45f,
                endY = y + diskH * 0.55f
            ),
            topLeft = Offset(centerX - w * 0.5f, y - diskH * 0.5f),
            size = Size(w, diskH)
        )
    }
}

fun DrawScope.drawPictureBookCloudPuff(center: Offset, scale: Float) {
    val depth = Color(0xFFB8D4E8).copy(alpha = 0.5f)
    drawCircle(depth, radius = 24f * scale, center = Offset(center.x + 4f * scale, center.y + 10f * scale))
    drawCircle(depth, radius = 20f * scale, center = Offset(center.x - 20f * scale, center.y + 14f * scale))
    drawCircle(depth, radius = 22f * scale, center = Offset(center.x + 22f * scale, center.y + 13f * scale))

    val white = Color.White.copy(alpha = 0.95f)
    drawCircle(white, radius = 26f * scale, center = center)
    drawCircle(white, radius = 20f * scale, center = Offset(center.x - 24f * scale, center.y + 4f * scale))
    drawCircle(white, radius = 22f * scale, center = Offset(center.x + 24f * scale, center.y + 3f * scale))
    drawCircle(Color.White.copy(alpha = 0.65f), radius = 9f * scale, center = Offset(center.x - 10f * scale, center.y - 12f * scale))
}

fun DrawScope.drawHillWithPaperDepth(path: Path, topColor: Color, bottomColor: Color) {
    drawPath(
        path,
        brush = Brush.verticalGradient(
            colors = listOf(lerp(topColor, Color.White, 0.12f), topColor, bottomColor),
            startY = 0f,
            endY = size.height
        )
    )
    drawPath(
        path,
        brush = Brush.horizontalGradient(
            colors = listOf(Color.Transparent, Color(0xFF3A5A45).copy(alpha = 0.08f)),
            startX = size.width * 0.55f,
            endX = size.width
        )
    )
}

fun DrawScope.drawPaperSheenStrip(
    cornerRadius: Float,
    alpha: Float = 0.28f
) {
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.White.copy(alpha = alpha), Color.Transparent, Color.Transparent),
            start = Offset(size.width * 0.05f, size.height * 0.02f),
            end = Offset(size.width * 0.7f, size.height * 0.45f)
        ),
        topLeft = Offset.Zero,
        size = size,
        cornerRadius = CornerRadius(cornerRadius, cornerRadius)
    )
}

