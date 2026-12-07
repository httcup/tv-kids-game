package com.example.tvgame.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp

/**
 * 3D 绘本风绘制原语：统一左上（10:30 方向）暖光、柔和贴地阴影、黏土立体几何体与自然纹理。
 * 所有笔触粗细均按图元尺寸自适应缩放，兼顾 30dp 微缩图标与 220dp 舞台大图清晰度。
 */

fun DrawScope.drawPictureBookGroundShadow(
    centerX: Float,
    baseY: Float,
    width: Float,
    height: Float,
    alpha: Float = 0.2f
) {
    if (width <= 0f || height <= 0f) return
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF2A3A32).copy(alpha = alpha),
                Color.Transparent
            ),
            center = Offset(centerX, baseY),
            radius = (width * 0.55f).coerceAtLeast(1f)
        ),
        topLeft = Offset(centerX - width * 0.5f, baseY - height * 0.4f),
        size = Size(width, height)
    )
}

/** 绘本风果梗 + 叶片（左上暖光一致，线宽按尺寸比例自适应） */
fun DrawScope.drawFruitStemAndLeaf(
    stemTop: Offset,
    stemBottom: Offset,
    leafTopLeft: Offset,
    leafSize: Size,
    stemColor: Color = Color(0xFF9C6B4E),
    leafColor: Color = Color(0xFF57C478)
) {
    val strokeW = (size.minDimension * 0.055f).coerceIn(2f, 8f)
    drawLine(
        color = lerp(stemColor, Color(0xFF3E2A1C), 0.22f),
        start = stemBottom,
        end = stemTop,
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    drawOval(
        brush = Brush.linearGradient(
            colors = listOf(
                lerp(leafColor, Color.White, 0.38f),
                leafColor,
                lerp(leafColor, Color(0xFF23683B), 0.30f)
            ),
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
    if (radius <= 0f) return
    val lit = lerp(baseColor, Color.White, 0.38f)
    val shade = lerp(baseColor, Color(0xFF1E1410), 0.32f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(lit, baseColor, shade),
            center = center + lightOffset,
            radius = (radius * 1.55f).coerceAtLeast(1f)
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.52f),
        radius = radius * 0.19f,
        center = center + Offset(-radius * 0.40f, -radius * 0.43f)
    )
}

/** 3D 黏土椭球体（适用于动物身体、耳朵、水果、枕头、叶片等非正圆立体结构） */
fun DrawScope.drawClayOval(
    topLeft: Offset,
    ovalSize: Size,
    baseColor: Color,
    highlightAlpha: Float = 0.42f
) {
    if (ovalSize.width <= 0f || ovalSize.height <= 0f) return
    val lit = lerp(baseColor, Color.White, 0.36f)
    val shade = lerp(baseColor, Color(0xFF1E1410), 0.30f)
    val focal = Offset(
        topLeft.x + ovalSize.width * 0.32f,
        topLeft.y + ovalSize.height * 0.30f
    )
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(lit, baseColor, shade),
            center = focal,
            radius = (maxOf(ovalSize.width, ovalSize.height) * 0.85f).coerceAtLeast(1f)
        ),
        topLeft = topLeft,
        size = ovalSize
    )
    if (highlightAlpha > 0f) {
        drawOval(
            color = Color.White.copy(alpha = highlightAlpha),
            topLeft = Offset(
                topLeft.x + ovalSize.width * 0.18f,
                topLeft.y + ovalSize.height * 0.16f
            ),
            size = Size(ovalSize.width * 0.22f, ovalSize.height * 0.16f)
        )
    }
}

/** 3D 倒角圆角积木块（自带底部厚度暗部、顶面左上受光渐变与顶部高光条） */
fun DrawScope.drawClayRoundBlock(
    topLeft: Offset,
    blockSize: Size,
    baseColor: Color,
    cornerRadius: Float,
    depthRatio: Float = 0.08f
) {
    if (blockSize.width <= 0f || blockSize.height <= 0f) return
    val lit = lerp(baseColor, Color.White, 0.30f)
    val deep = lerp(baseColor, Color(0xFF1E1410), 0.34f)
    val depthOffset = (blockSize.height * depthRatio).coerceAtLeast(1.5f)
    val cr = CornerRadius(cornerRadius, cornerRadius)

    drawRoundRect(
        color = deep,
        topLeft = Offset(topLeft.x, topLeft.y + depthOffset),
        size = Size(blockSize.width, blockSize.height - depthOffset * 0.35f),
        cornerRadius = cr
    )
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(lit, baseColor, lerp(baseColor, Color(0xFF1E1410), 0.16f)),
            start = topLeft,
            end = Offset(topLeft.x + blockSize.width, topLeft.y + blockSize.height)
        ),
        topLeft = topLeft,
        size = Size(blockSize.width, blockSize.height - depthOffset * 0.55f),
        cornerRadius = cr
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.34f),
        topLeft = Offset(topLeft.x + blockSize.width * 0.10f, topLeft.y + blockSize.height * 0.08f),
        size = Size(blockSize.width * 0.72f, (blockSize.height * 0.13f).coerceAtLeast(1.5f)),
        cornerRadius = CornerRadius(cornerRadius * 0.5f, cornerRadius * 0.5f)
    )
}

/** 立体鳞片小松果（在 28dp 图标与 240dp 舞台上均清晰可辨认松果鳞片轮廓） */
fun DrawScope.draw3DPinecone(
    center: Offset,
    radius: Float,
    baseColor: Color = Color(0xFFB56E3B)
) {
    if (radius <= 0f) return
    val darkWood = lerp(baseColor, Color(0xFF2E1A0E), 0.42f)
    val midWood = baseColor
    val litWood = lerp(baseColor, Color(0xFFFFD8A8), 0.36f)

    drawPictureBookGroundShadow(
        centerX = center.x,
        baseY = center.y + radius * 0.96f,
        width = radius * 1.45f,
        height = radius * 0.34f,
        alpha = 0.18f
    )
    // 顶部小果蒂
    drawLine(
        color = darkWood,
        start = Offset(center.x, center.y - radius * 0.78f),
        end = Offset(center.x, center.y - radius * 1.02f),
        strokeWidth = (radius * 0.18f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round
    )
    // 底层卵形暗影核
    drawOval(
        color = darkWood,
        topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.84f),
        size = Size(radius * 1.56f, radius * 1.76f)
    )
    // 三层交错立体松鳞（自上而下叠压）
    val rows = listOf(
        Triple(-0.46f, 0.30f, listOf(-0.26f, 0.26f)),
        Triple(-0.04f, 0.34f, listOf(-0.42f, 0f, 0.42f)),
        Triple(0.40f, 0.32f, listOf(-0.26f, 0.26f))
    )
    rows.forEach { (ry, scaleR, xs) ->
        xs.forEach { rx ->
            val sc = Offset(center.x + radius * rx, center.y + radius * ry)
            val sr = radius * scaleR
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(litWood, midWood, darkWood),
                    center = sc + Offset(-sr * 0.28f, -sr * 0.30f),
                    radius = (sr * 1.5f).coerceAtLeast(1f)
                ),
                radius = sr,
                center = sc
            )
        }
    }
    // 底部尖端收尾鳞片
    val tipCenter = Offset(center.x, center.y + radius * 0.68f)
    val tipR = radius * 0.26f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(litWood, midWood, darkWood),
            center = tipCenter + Offset(-tipR * 0.25f, -tipR * 0.25f),
            radius = (tipR * 1.4f).coerceAtLeast(1f)
        ),
        radius = tipR,
        center = tipCenter
    )
}

/** 比例自适应的绘本灵动双眼（带左上高光点）+ 腮红 + 微笑弧线 */
fun DrawScope.drawProportionalCuteFace(
    center: Offset,
    radius: Float,
    eyeColor: Color = Color(0xFF4A3B32),
    showSmile: Boolean = true,
    showBlush: Boolean = true
) {
    if (radius <= 0f) return
    val eyeOffsetX = radius * 0.74f
    val eyeY = center.y - radius * 0.14f
    val eyeR = radius * 0.22f
    drawCircle(eyeColor, radius = eyeR, center = Offset(center.x - eyeOffsetX, eyeY))
    drawCircle(eyeColor, radius = eyeR, center = Offset(center.x + eyeOffsetX, eyeY))

    val catchR = (eyeR * 0.40f).coerceAtLeast(0.8f)
    val catchOff = eyeR * 0.28f
    drawCircle(Color.White, radius = catchR, center = Offset(center.x - eyeOffsetX - catchOff, eyeY - catchOff))
    drawCircle(Color.White, radius = catchR, center = Offset(center.x + eyeOffsetX - catchOff, eyeY - catchOff))

    if (showBlush) {
        drawCircle(
            color = Color(0xFFFF9EBB).copy(alpha = 0.74f),
            radius = radius * 0.24f,
            center = Offset(center.x - radius * 1.10f, center.y + radius * 0.24f)
        )
        drawCircle(
            color = Color(0xFFFF9EBB).copy(alpha = 0.74f),
            radius = radius * 0.24f,
            center = Offset(center.x + radius * 1.10f, center.y + radius * 0.24f)
        )
    }

    if (showSmile) {
        drawArc(
            color = eyeColor,
            startAngle = 16f,
            sweepAngle = 148f,
            useCenter = false,
            topLeft = Offset(center.x - radius * 0.40f, center.y + radius * 0.02f),
            size = Size(radius * 0.80f, radius * 0.50f),
            style = Stroke(width = (radius * 0.18f).coerceIn(1.4f, 5f), cap = StrokeCap.Round)
        )
    }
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
