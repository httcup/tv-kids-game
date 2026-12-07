package com.example.tvgame.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.tvgame.game.FruitType
import com.example.tvgame.ui.theme.OutlineWarm

/**
 * 柔和同色系描边 + 3D 黏土立体渐变的绘本风插画组件库（统一 10:30 左上暖光与贴地阴影，全比例笔触自适应）
 */
@Composable
fun CuteFruitIllustration(
    fruitType: FruitType,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val leafColor = Color(0xFF57C478)
        val stemColor = Color(0xFF9C6B4E)
        val softOutline = lerp(color, Color(0xFF4A2E25), 0.32f)

        drawPictureBookGroundShadow(w * 0.5f, h * 0.90f, w * 0.54f, h * 0.10f, alpha = 0.18f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.55f), Color(0xFFFFF6E8).copy(alpha = 0.35f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.58f),
                radius = (w * 0.46f).coerceAtLeast(1f)
            ),
            topLeft = Offset(w * 0.08f, h * 0.22f),
            size = Size(w * 0.84f, h * 0.68f)
        )
        when (fruitType) {
            FruitType.APPLE -> drawApple(w, h, color, leafColor, stemColor, softOutline)
            FruitType.ORANGE -> drawOrange(w, h, color, leafColor, stemColor, softOutline)
            FruitType.BANANA -> drawBanana(w, h, color, stemColor, softOutline)
            FruitType.BLUEBERRY -> drawBlueberry(w, h, color, softOutline)
            FruitType.PEAR -> drawPear(w, h, color, leafColor, stemColor, softOutline)
            FruitType.GRAPE -> drawGrape(w, h, color, leafColor, stemColor)
            FruitType.STRAWBERRY -> drawStrawberry(w, h, color, leafColor, softOutline)
        }
    }
}

private fun DrawScope.drawApple(
    w: Float,
    h: Float,
    color: Color,
    leafColor: Color,
    stemColor: Color,
    softOutline: Color
) {
    val center = Offset(w * 0.50f, h * 0.58f)
    val radius = w * 0.33f
    val outlineW = (w * 0.018f).coerceAtLeast(1.2f)
    drawClaySphere(center, radius, color)
    drawCircle(softOutline, radius = radius, center = center, style = Stroke(outlineW))
    drawOval(
        color = lerp(color, Color(0xFF4A2E25), 0.22f).copy(alpha = 0.38f),
        topLeft = Offset(w * 0.42f, h * 0.24f),
        size = Size(w * 0.16f, h * 0.07f)
    )
    drawOval(Color.White.copy(alpha = 0.48f), Offset(w * 0.30f, h * 0.36f), Size(w * 0.13f, h * 0.07f))
    drawLine(
        color = stemColor,
        start = Offset(w * 0.50f, h * 0.26f),
        end = Offset(w * 0.50f, h * 0.10f),
        strokeWidth = (w * 0.052f).coerceAtLeast(2f),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(w * 0.52f, h * 0.08f), Size(w * 0.24f, h * 0.13f), leafColor, tiltDeg = -18f)
    drawCuteFace(Offset(w * 0.50f, h * 0.60f), w * 0.155f)
}

private fun DrawScope.drawOrange(
    w: Float,
    h: Float,
    color: Color,
    leafColor: Color,
    stemColor: Color,
    softOutline: Color
) {
    val center = Offset(w * 0.50f, h * 0.58f)
    val radius = w * 0.33f
    val outlineW = (w * 0.018f).coerceAtLeast(1.2f)
    drawClaySphere(center, radius, color)
    drawCircle(softOutline, radius = radius, center = center, style = Stroke(outlineW))
    drawCircle(lerp(color, Color(0xFF8A4A18), 0.35f), radius = w * 0.035f, center = Offset(w * 0.50f, h * 0.27f))
    drawCircle(lerp(color, Color.White, 0.25f), radius = w * 0.016f, center = Offset(w * 0.50f, h * 0.27f))
    listOf(-28f, 0f, 28f).forEach { deg ->
        rotate(degrees = deg, pivot = center) {
            drawOval(
                color = Color.White.copy(alpha = 0.11f),
                topLeft = Offset(center.x - w * 0.04f, center.y - radius * 0.88f),
                size = Size(w * 0.08f, radius * 1.72f)
            )
        }
    }
    drawOval(Color.White.copy(alpha = 0.42f), Offset(w * 0.30f, h * 0.38f), Size(w * 0.12f, h * 0.06f))
    drawLine(
        color = stemColor,
        start = Offset(w * 0.50f, h * 0.24f),
        end = Offset(w * 0.50f, h * 0.12f),
        strokeWidth = (w * 0.046f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(w * 0.53f, h * 0.07f), Size(w * 0.22f, h * 0.12f), leafColor, tiltDeg = 22f)
    drawCuteFace(Offset(w * 0.50f, h * 0.61f), w * 0.15f)
}

private fun DrawScope.drawBanana(
    w: Float,
    h: Float,
    color: Color,
    stemColor: Color,
    softOutline: Color
) {
    val outer = Path().apply {
        moveTo(w * 0.18f, h * 0.68f)
        cubicTo(w * 0.10f, h * 0.88f, w * 0.48f, h * 0.98f, w * 0.78f, h * 0.72f)
        cubicTo(w * 0.96f, h * 0.52f, w * 0.96f, h * 0.28f, w * 0.78f, h * 0.22f)
        cubicTo(w * 0.66f, h * 0.18f, w * 0.58f, h * 0.32f, w * 0.46f, h * 0.46f)
        cubicTo(w * 0.32f, h * 0.62f, w * 0.22f, h * 0.58f, w * 0.18f, h * 0.68f)
        close()
    }
    val peelLit = lerp(color, Color.White, 0.32f)
    val peelShade = lerp(color, Color(0xFFC48A2A), 0.32f)
    drawPath(
        outer,
        brush = Brush.linearGradient(
            colors = listOf(peelLit, color, peelShade),
            start = Offset(w * 0.28f, h * 0.18f),
            end = Offset(w * 0.62f, h * 0.88f)
        )
    )
    drawPath(outer, color = softOutline, style = Stroke((w * 0.020f).coerceAtLeast(1.2f)))
    val rib = Path().apply {
        moveTo(w * 0.30f, h * 0.70f)
        cubicTo(w * 0.46f, h * 0.78f, w * 0.68f, h * 0.58f, w * 0.78f, h * 0.38f)
    }
    drawPath(rib, color = Color.White.copy(alpha = 0.38f), style = Stroke(width = (w * 0.042f).coerceAtLeast(1.6f), cap = StrokeCap.Round))
    val rib2 = Path().apply {
        moveTo(w * 0.34f, h * 0.76f)
        cubicTo(w * 0.50f, h * 0.84f, w * 0.72f, h * 0.64f, w * 0.80f, h * 0.46f)
    }
    drawPath(rib2, color = Color(0xFFC48A2A).copy(alpha = 0.24f), style = Stroke(width = (w * 0.022f).coerceAtLeast(1.2f), cap = StrokeCap.Round))
    drawLine(
        color = stemColor,
        start = Offset(w * 0.80f, h * 0.24f),
        end = Offset(w * 0.88f, h * 0.12f),
        strokeWidth = (w * 0.075f).coerceAtLeast(2.4f),
        cap = StrokeCap.Round
    )
    drawCircle(lerp(stemColor, Color(0xFF3E2A1C), 0.28f), radius = w * 0.03f, center = Offset(w * 0.88f, h * 0.12f))
    drawCircle(lerp(stemColor, Color(0xFF3E2A1C), 0.30f), radius = w * 0.022f, center = Offset(w * 0.17f, h * 0.70f))
    drawCuteFace(Offset(w * 0.50f, h * 0.62f), w * 0.11f)
}

private fun DrawScope.drawBlueberry(
    w: Float,
    h: Float,
    color: Color,
    softOutline: Color
) {
    val outlineW = (w * 0.016f).coerceAtLeast(1.1f)
    val berries = listOf(
        Offset(w * 0.34f, h * 0.60f) to w * 0.22f,
        Offset(w * 0.66f, h * 0.60f) to w * 0.22f,
        Offset(w * 0.50f, h * 0.40f) to w * 0.24f
    )
    berries.forEach { (c, r) ->
        drawClaySphere(c, r, color)
        drawCircle(softOutline, radius = r, center = c, style = Stroke(outlineW))
        drawCircle(lerp(color, Color(0xFF1A3A58), 0.38f), radius = r * 0.22f, center = c + Offset(0f, -r * 0.55f))
        drawCircle(lerp(color, Color.White, 0.18f), radius = r * 0.08f, center = c + Offset(0f, -r * 0.55f))
    }
    drawCuteFace(Offset(w * 0.50f, h * 0.42f), w * 0.105f)
}

private fun DrawScope.drawPear(
    w: Float,
    h: Float,
    color: Color,
    leafColor: Color,
    stemColor: Color,
    softOutline: Color
) {
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.62f, h * 0.22f, w * 0.70f, h * 0.36f, w * 0.68f, h * 0.48f)
        cubicTo(w * 0.86f, h * 0.58f, w * 0.86f, h * 0.82f, w * 0.50f, h * 0.86f)
        cubicTo(w * 0.14f, h * 0.82f, w * 0.14f, h * 0.58f, w * 0.32f, h * 0.48f)
        cubicTo(w * 0.30f, h * 0.36f, w * 0.38f, h * 0.22f, w * 0.50f, h * 0.22f)
        close()
    }
    val lit = lerp(color, Color.White, 0.32f)
    val shade = lerp(color, Color(0xFF3A5A22), 0.28f)
    drawPath(
        body,
        brush = Brush.radialGradient(
            colors = listOf(lit, color, shade),
            center = Offset(w * 0.38f, h * 0.48f),
            radius = (w * 0.55f).coerceAtLeast(1f)
        )
    )
    drawPath(body, color = softOutline, style = Stroke((w * 0.018f).coerceAtLeast(1.2f)))
    drawOval(Color.White.copy(alpha = 0.44f), Offset(w * 0.34f, h * 0.32f), Size(w * 0.12f, h * 0.07f))
    drawLine(
        color = stemColor,
        start = Offset(w * 0.50f, h * 0.22f),
        end = Offset(w * 0.50f, h * 0.08f),
        strokeWidth = (w * 0.050f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(w * 0.52f, h * 0.05f), Size(w * 0.22f, h * 0.12f), leafColor, tiltDeg = -22f)
    drawCuteFace(Offset(w * 0.50f, h * 0.64f), w * 0.135f)
}

private fun DrawScope.drawGrape(
    w: Float,
    h: Float,
    color: Color,
    leafColor: Color,
    stemColor: Color
) {
    val berryR = w * 0.115f
    val centers = listOf(
        Offset(w * 0.32f, h * 0.38f),
        Offset(w * 0.50f, h * 0.34f),
        Offset(w * 0.68f, h * 0.38f),
        Offset(w * 0.38f, h * 0.52f),
        Offset(w * 0.62f, h * 0.52f),
        Offset(w * 0.44f, h * 0.66f),
        Offset(w * 0.56f, h * 0.66f),
        Offset(w * 0.50f, h * 0.80f)
    )
    centers.forEach { c ->
        drawClaySphere(c, berryR, color, lightOffset = Offset(-berryR * 0.28f, -berryR * 0.32f))
    }
    drawLine(
        color = stemColor,
        start = Offset(w * 0.50f, h * 0.24f),
        end = Offset(w * 0.50f, h * 0.08f),
        strokeWidth = (w * 0.048f).coerceAtLeast(1.8f),
        cap = StrokeCap.Round
    )
    drawLeaf(Offset(w * 0.28f, h * 0.06f), Size(w * 0.22f, h * 0.16f), leafColor, tiltDeg = -32f)
    drawLeaf(Offset(w * 0.52f, h * 0.04f), Size(w * 0.22f, h * 0.16f), leafColor, tiltDeg = 28f)
    drawCuteFace(Offset(w * 0.50f, h * 0.38f), w * 0.09f)
}

private fun DrawScope.drawStrawberry(
    w: Float,
    h: Float,
    color: Color,
    leafColor: Color,
    softOutline: Color
) {
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        cubicTo(w * 0.30f, h * 0.16f, w * 0.08f, h * 0.32f, w * 0.18f, h * 0.52f)
        cubicTo(w * 0.26f, h * 0.70f, w * 0.42f, h * 0.82f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.58f, h * 0.82f, w * 0.74f, h * 0.70f, w * 0.82f, h * 0.52f)
        cubicTo(w * 0.92f, h * 0.32f, w * 0.70f, h * 0.16f, w * 0.50f, h * 0.28f)
        close()
    }
    val berryLit = lerp(color, Color.White, 0.30f)
    val berryShade = lerp(color, Color(0xFF8A3D6A), 0.28f)
    drawPath(
        body,
        brush = Brush.radialGradient(
            colors = listOf(berryLit, color, berryShade),
            center = Offset(w * 0.38f, h * 0.42f),
            radius = (w * 0.58f).coerceAtLeast(1f)
        )
    )
    drawPath(body, color = softOutline, style = Stroke((w * 0.020f).coerceAtLeast(1.2f)))
    val calyxGreen = leafColor
    val calyxShade = lerp(leafColor, Color(0xFF2E7A48), 0.28f)
    listOf(-52f, -26f, 0f, 26f, 52f).forEach { deg ->
        rotate(degrees = deg, pivot = Offset(w * 0.50f, h * 0.30f)) {
            val leaf = Path().apply {
                moveTo(w * 0.50f, h * 0.30f)
                quadraticTo(w * 0.42f, h * 0.16f, w * 0.50f, h * 0.05f)
                quadraticTo(w * 0.58f, h * 0.16f, w * 0.50f, h * 0.30f)
                close()
            }
            drawPath(
                leaf,
                brush = Brush.verticalGradient(
                    colors = listOf(lerp(calyxGreen, Color.White, 0.30f), calyxGreen, calyxShade),
                    startY = h * 0.05f,
                    endY = h * 0.30f
                )
            )
        }
    }
    drawCircle(calyxShade, radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.28f))
    val seeds = listOf(
        Offset(w * 0.36f, h * 0.46f),
        Offset(w * 0.50f, h * 0.42f),
        Offset(w * 0.64f, h * 0.46f),
        Offset(w * 0.42f, h * 0.58f),
        Offset(w * 0.58f, h * 0.58f),
        Offset(w * 0.48f, h * 0.70f),
        Offset(w * 0.38f, h * 0.66f),
        Offset(w * 0.62f, h * 0.66f)
    )
    val seedColor = Color(0xFFF5E08A)
    seeds.forEach { p ->
        drawOval(seedColor, topLeft = Offset(p.x - w * 0.018f, p.y - h * 0.012f), size = Size(w * 0.036f, h * 0.024f))
    }
    drawOval(Color.White.copy(alpha = 0.46f), Offset(w * 0.30f, h * 0.38f), Size(w * 0.14f, h * 0.07f))
    drawCuteFace(Offset(w * 0.50f, h * 0.54f), w * 0.12f)
}

private fun DrawScope.drawLeaf(
    topLeft: Offset,
    size: Size,
    leafColor: Color,
    tiltDeg: Float = 0f
) {
    rotate(degrees = tiltDeg, pivot = Offset(topLeft.x, topLeft.y + size.height * 0.5f)) {
        val leaf = Path().apply {
            moveTo(topLeft.x, topLeft.y + size.height * 0.5f)
            quadraticTo(
                topLeft.x + size.width * 0.5f,
                topLeft.y - size.height * 0.15f,
                topLeft.x + size.width,
                topLeft.y + size.height * 0.5f
            )
            quadraticTo(
                topLeft.x + size.width * 0.5f,
                topLeft.y + size.height * 1.15f,
                topLeft.x,
                topLeft.y + size.height * 0.5f
            )
            close()
        }
        drawPath(
            leaf,
            brush = Brush.linearGradient(
                colors = listOf(lerp(leafColor, Color.White, 0.34f), leafColor, lerp(leafColor, Color(0xFF2E7A48), 0.28f)),
                start = topLeft,
                end = Offset(topLeft.x + size.width, topLeft.y + size.height)
            )
        )
    }
}

/**
 * 3D 黏土蓬松绵羊插画（立体绵羊绒球、粉嫩内耳、深色小羊蹄与立体甜美脸庞）
 */
@Composable
fun CuteSheepIllustration(
    modifier: Modifier = Modifier,
    woolColor: Color = Color(0xFFFFFDF9)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val legColor = Color(0xFF7B6988)
        val hoofColor = Color(0xFF4A3B56)
        val faceColor = Color(0xFFFFE5D2)
        val woolShade = lerp(woolColor, Color(0xFFC8BCA8), 0.32f)
        val earOuter = Color(0xFFE8B4A0)
        val earInner = Color(0xFFFF9EBB)

        drawPictureBookGroundShadow(w * 0.50f, h * 0.91f, w * 0.58f, h * 0.10f, alpha = 0.18f)

        // 四条立体小短腿 + 深色小蹄子
        val legW = w * 0.082f
        val legCr = CornerRadius(legW * 0.45f, legW * 0.45f)
        listOf(w * 0.28f, w * 0.39f, w * 0.54f, w * 0.65f).forEach { x ->
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(lerp(legColor, Color.White, 0.18f), legColor, hoofColor),
                    startX = x,
                    endX = x + legW
                ),
                topLeft = Offset(x, h * 0.69f),
                size = Size(legW, h * 0.19f),
                cornerRadius = legCr
            )
            drawRoundRect(
                color = hoofColor,
                topLeft = Offset(x, h * 0.82f),
                size = Size(legW, h * 0.06f),
                cornerRadius = CornerRadius(legW * 0.35f, legW * 0.35f)
            )
        }

        // 立体绵羊蓬松云朵绒团（先画柔和外缘体积底色，再逐颗渲染 3D 黏土绒球）
        val puffs = listOf(
            Offset(w * 0.27f, h * 0.53f) to w * 0.185f,
            Offset(w * 0.73f, h * 0.53f) to w * 0.185f,
            Offset(w * 0.36f, h * 0.37f) to w * 0.175f,
            Offset(w * 0.64f, h * 0.37f) to w * 0.175f,
            Offset(w * 0.37f, h * 0.62f) to w * 0.175f,
            Offset(w * 0.63f, h * 0.62f) to w * 0.175f,
            Offset(w * 0.50f, h * 0.58f) to w * 0.225f,
            Offset(w * 0.50f, h * 0.35f) to w * 0.170f
        )
        val borderPad = (w * 0.016f).coerceAtLeast(1.1f)
        puffs.forEach { (c, r) ->
            drawCircle(color = woolShade, radius = r + borderPad, center = c + Offset(0f, borderPad * 0.4f))
        }
        puffs.forEach { (c, r) ->
            val lit = lerp(woolColor, Color.White, 0.55f)
            val mid = woolColor
            val sh = lerp(woolColor, Color(0xFFD8CEBC), 0.40f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lit, mid, sh),
                    center = c + Offset(-r * 0.30f, -r * 0.32f),
                    radius = (r * 1.55f).coerceAtLeast(1f)
                ),
                radius = r,
                center = c
            )
        }

        // 左右垂耳（带粉嫩内耳窝）
        rotate(-26f, pivot = Offset(w * 0.31f, h * 0.40f)) {
            drawClayOval(Offset(w * 0.21f, h * 0.35f), Size(w * 0.13f, h * 0.18f), earOuter, highlightAlpha = 0.25f)
            drawOval(earInner.copy(alpha = 0.72f), Offset(w * 0.24f, h * 0.38f), Size(w * 0.07f, h * 0.11f))
        }
        rotate(26f, pivot = Offset(w * 0.69f, h * 0.40f)) {
            drawClayOval(Offset(w * 0.66f, h * 0.35f), Size(w * 0.13f, h * 0.18f), earOuter, highlightAlpha = 0.25f)
            drawOval(earInner.copy(alpha = 0.72f), Offset(w * 0.69f, h * 0.38f), Size(w * 0.07f, h * 0.11f))
        }

        // 立体暖肤色小羊脸 + 额头三簇蓬松刘海绒球
        drawClaySphere(Offset(w * 0.50f, h * 0.47f), w * 0.182f, faceColor)
        listOf(
            Offset(w * 0.41f, h * 0.30f) to w * 0.076f,
            Offset(w * 0.59f, h * 0.30f) to w * 0.076f,
            Offset(w * 0.50f, h * 0.28f) to w * 0.088f
        ).forEach { (fc, fr) ->
            drawCircle(woolShade.copy(alpha = 0.65f), radius = fr + borderPad * 0.6f, center = fc + Offset(0f, borderPad * 0.4f))
            drawClaySphere(fc, fr, woolColor)
        }

        drawCuteFace(Offset(w * 0.50f, h * 0.49f), w * 0.106f)
        // 小巧粉棕鼻头
        drawOval(
            color = Color(0xFFD68C78),
            topLeft = Offset(w * 0.476f, h * 0.475f),
            size = Size(w * 0.048f, h * 0.032f)
        )
    }
}

@Composable
fun CuteBearIslandIcon(
    furColor: Color = Color(0xFFC68B59),
    bellyColor: Color = Color(0xFFFFF1E0),
    accentColor: Color = Color(0xFF9370DB),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val furDark = lerp(furColor, Color(0xFF4A2E1B), 0.30f)
        val earInner = Color(0xFFFFD8BE)

        drawPictureBookGroundShadow(w * 0.5f, h * 0.91f, w * 0.52f, h * 0.09f, alpha = 0.16f)

        val headCenter = Offset(w * 0.5f, h * 0.52f)
        val headR = w * 0.33f
        val earR = w * 0.165f
        val leftEar = Offset(headCenter.x - w * 0.29f, headCenter.y - h * 0.24f)
        val rightEar = Offset(headCenter.x + w * 0.29f, headCenter.y - h * 0.24f)
        drawClaySphere(leftEar, earR, furDark)
        drawClaySphere(leftEar + Offset(w * 0.01f, h * 0.01f), earR * 0.54f, earInner)
        drawClaySphere(rightEar, earR, furDark)
        drawClaySphere(rightEar + Offset(-w * 0.01f, h * 0.01f), earR * 0.54f, earInner)

        drawClaySphere(headCenter, headR, furColor)

        // 立体奶油色嘴鼻吻部 + 光泽小圆鼻
        drawClayOval(Offset(w * 0.35f, h * 0.52f), Size(w * 0.30f, h * 0.20f), bellyColor, highlightAlpha = 0.35f)
        drawCuteFace(headCenter + Offset(0f, h * 0.02f), w * 0.125f)
        drawClayOval(Offset(w * 0.452f, h * 0.535f), Size(w * 0.096f, h * 0.064f), OutlineWarm, highlightAlpha = 0.45f)

        // 立体丝带小领结
        val bowY = h * 0.84f
        val accentDark = lerp(accentColor, Color(0xFF1E1428), 0.30f)
        val accentLit = lerp(accentColor, Color.White, 0.34f)
        val leftWing = Path().apply {
            moveTo(w * 0.50f, bowY)
            lineTo(w * 0.34f, bowY - h * 0.068f)
            quadraticTo(w * 0.31f, bowY, w * 0.34f, bowY + h * 0.068f)
            close()
        }
        val rightWing = Path().apply {
            moveTo(w * 0.50f, bowY)
            lineTo(w * 0.66f, bowY - h * 0.068f)
            quadraticTo(w * 0.69f, bowY, w * 0.66f, bowY + h * 0.068f)
            close()
        }
        val bowBrush = Brush.verticalGradient(listOf(accentLit, accentColor, accentDark))
        drawPath(leftWing, brush = bowBrush)
        drawPath(rightWing, brush = bowBrush)
        drawClaySphere(Offset(w * 0.50f, bowY), w * 0.044f, accentLit)
    }
}

/**
 * 3D 黏土毛绒玩偶小熊（拥有立体圆耳、抱抱双臂、坐姿脚掌肉垫、奶白肚皮、立体吻部与金色小铃铛徽章）
 */
@Composable
fun CuteBearDollIllustration(
    bodyColor: Color,
    bellyColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val earDark = lerp(bodyColor, Color(0xFF281A38), 0.26f)
        val limbColor = lerp(bodyColor, Color(0xFF281A38), 0.12f)

        drawPictureBookGroundShadow(w * 0.50f, h * 0.91f, w * 0.62f, h * 0.09f, alpha = 0.18f)

        // 左右立体圆耳朵
        val leftEar = Offset(w * 0.28f, h * 0.18f)
        val rightEar = Offset(w * 0.72f, h * 0.18f)
        drawClaySphere(leftEar, w * 0.132f, earDark)
        drawCircle(bellyColor, radius = w * 0.068f, center = leftEar)
        drawClaySphere(rightEar, w * 0.132f, earDark)
        drawCircle(bellyColor, radius = w * 0.068f, center = rightEar)

        // 左右张开的小熊手臂
        rotate(-26f, pivot = Offset(w * 0.23f, h * 0.56f)) {
            drawClayOval(Offset(w * 0.10f, h * 0.48f), Size(w * 0.19f, h * 0.14f), limbColor, highlightAlpha = 0.25f)
        }
        rotate(26f, pivot = Offset(w * 0.77f, h * 0.56f)) {
            drawClayOval(Offset(w * 0.71f, h * 0.48f), Size(w * 0.19f, h * 0.14f), limbColor, highlightAlpha = 0.25f)
        }

        // 圆滚滚立体躯干 + 奶油肚皮 + 金色星辉铃铛挂坠
        drawClayOval(Offset(w * 0.22f, h * 0.43f), Size(w * 0.56f, h * 0.45f), bodyColor)
        drawClayOval(Offset(w * 0.31f, h * 0.52f), Size(w * 0.38f, h * 0.28f), bellyColor, highlightAlpha = 0.32f)
        drawClaySphere(Offset(w * 0.50f, h * 0.52f), w * 0.056f, Color(0xFFFFCA3A))

        // 坐姿双脚与可爱小肉垫
        val leftFoot = Offset(w * 0.31f, h * 0.81f)
        val rightFoot = Offset(w * 0.69f, h * 0.81f)
        drawClaySphere(leftFoot, w * 0.115f, limbColor)
        drawCircle(bellyColor, radius = w * 0.058f, center = leftFoot + Offset(0f, h * 0.01f))
        drawClaySphere(rightFoot, w * 0.115f, limbColor)
        drawCircle(bellyColor, radius = w * 0.058f, center = rightFoot + Offset(0f, h * 0.01f))

        // 立体圆脑袋 + 奶油吻部 + 小鼻头 + 灵动表情
        val headCenter = Offset(w * 0.50f, h * 0.34f)
        drawClaySphere(headCenter, w * 0.26f, bodyColor)
        drawClayOval(Offset(w * 0.39f, h * 0.35f), Size(w * 0.22f, h * 0.14f), bellyColor, highlightAlpha = 0.30f)
        drawCuteFace(Offset(w * 0.50f, h * 0.36f), w * 0.128f)
        drawOval(OutlineWarm, Offset(w * 0.465f, h * 0.362f), Size(w * 0.070f, h * 0.046f))
    }
}

/**
 * 3D 绘本彩虹果篮（颜色岛首页主图标 & 彩虹花篮贴纸）：
 * 柔光四色立体彩虹拱桥 + 饱满黏土苹果/绿梨/甜橙（带果叶）+ 编织藤纹立体果篮与卷边篮沿
 */
@Composable
fun RainbowBasketIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawPictureBookGroundShadow(w * 0.50f, h * 0.91f, w * 0.70f, h * 0.10f, alpha = 0.19f)

        // 四色饱满彩虹拱桥（比例自适应粗细 + 顶部柔白高光）
        val rainbowBands = listOf(
            Color(0xFFFF6B6B),
            Color(0xFFFFB703),
            Color(0xFF52B788),
            Color(0xFF4CC9F0)
        )
        val bandStroke = (w * 0.068f).coerceAtLeast(2.2f)
        rainbowBands.forEachIndexed { i, c ->
            val inset = w * (0.09f + i * 0.062f)
            drawArc(
                color = c,
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(inset, h * 0.07f + inset * 0.72f),
                size = Size(w - inset * 2f, (h * 0.86f - inset * 1.15f).coerceAtLeast(2f)),
                style = Stroke(width = bandStroke, cap = StrokeCap.Round)
            )
        }

        // 果篮中探出的三颗 3D 黏土鲜果（左红苹果、中翠绿小梨、右金黄甜橙 + 绿叶片）
        val leftFruit = Offset(w * 0.32f, h * 0.48f)
        val midFruit = Offset(w * 0.50f, h * 0.43f)
        val rightFruit = Offset(w * 0.68f, h * 0.48f)
        drawClaySphere(leftFruit, w * 0.125f, Color(0xFFEF5B5B))
        drawLeaf(Offset(leftFruit.x - w * 0.01f, leftFruit.y - h * 0.17f), Size(w * 0.11f, h * 0.065f), Color(0xFF57C478), tiltDeg = -22f)

        drawClaySphere(midFruit, w * 0.135f, Color(0xFF67C26F))
        drawLeaf(Offset(midFruit.x + w * 0.01f, midFruit.y - h * 0.18f), Size(w * 0.12f, h * 0.07f), Color(0xFF40916C), tiltDeg = 18f)

        drawClaySphere(rightFruit, w * 0.125f, Color(0xFFFF9F1C))
        drawLeaf(Offset(rightFruit.x + w * 0.01f, rightFruit.y - h * 0.17f), Size(w * 0.11f, h * 0.065f), Color(0xFF57C478), tiltDeg = 26f)

        // 梯形立体编织藤篮主体
        val basketLight = Color(0xFFF3B85B)
        val basketMid = Color(0xFFE09A38)
        val basketDark = Color(0xFFAD6D1B)
        val basketBody = Path().apply {
            moveTo(w * 0.15f, h * 0.53f)
            lineTo(w * 0.85f, h * 0.53f)
            lineTo(w * 0.77f, h * 0.84f)
            quadraticTo(w * 0.50f, h * 0.90f, w * 0.23f, h * 0.84f)
            close()
        }
        drawPath(
            path = basketBody,
            brush = Brush.horizontalGradient(
                colors = listOf(basketLight, basketMid, basketDark),
                startX = w * 0.15f,
                endX = w * 0.85f
            )
        )
        // 藤篮斜向纵横编织浅纹理（留出中间笑脸净空）
        val weaveStroke = (w * 0.016f).coerceAtLeast(1f)
        listOf(0.24f, 0.33f, 0.67f, 0.76f).forEach { xRatio ->
            drawLine(
                color = basketDark.copy(alpha = 0.35f),
                start = Offset(w * xRatio, h * 0.56f),
                end = Offset(w * (0.50f + (xRatio - 0.50f) * 0.82f), h * 0.84f),
                strokeWidth = weaveStroke,
                cap = StrokeCap.Round
            )
        }
        drawPath(
            path = basketBody,
            color = basketDark,
            style = Stroke(width = (w * 0.020f).coerceAtLeast(1.2f), join = StrokeJoin.Round)
        )

        // 顶部立体编织卷边篮沿（突出体积阴影与左上高光）
        val rimH = h * 0.095f
        val rimCr = CornerRadius(rimH * 0.5f, rimH * 0.5f)
        drawRoundRect(
            color = basketDark.copy(alpha = 0.38f),
            topLeft = Offset(w * 0.13f, h * 0.505f),
            size = Size(w * 0.74f, rimH),
            cornerRadius = rimCr
        )
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFD485), basketLight, basketMid),
                startY = h * 0.485f,
                endY = h * 0.485f + rimH
            ),
            topLeft = Offset(w * 0.125f, h * 0.485f),
            size = Size(w * 0.75f, rimH),
            cornerRadius = rimCr
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.42f),
            topLeft = Offset(w * 0.18f, h * 0.50f),
            size = Size(w * 0.52f, rimH * 0.28f),
            cornerRadius = rimCr
        )

        drawCuteFace(Offset(w * 0.50f, h * 0.71f), w * 0.115f)
    }
}

/**
 * 3D 魔法调色坩埚（铸铁立体球锅、黄铜双耳吊环、可爱三足底脚、发光旋涡药水与立体晶莹泡泡）
 */
@Composable
fun MagicCauldronIllustration(
    liquidColor: Color,
    bubbleLift: Float = 0f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val potLit = Color(0xFF757CA3)
        val potMid = Color(0xFF4C5173)
        val potDeep = Color(0xFF2B2E46)
        val brassGold = Color(0xFFF4B942)
        val brassDark = Color(0xFFB87D18)

        drawPictureBookGroundShadow(w * 0.50f, h * 0.92f, w * 0.66f, h * 0.10f, alpha = 0.22f)

        // 药水上方升腾的暖彩辉光与 3D 晶莹气泡 + 闪烁魔法星点
        val liftPx = bubbleLift * (h / 110f).coerceIn(0.35f, 1.5f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(liquidColor.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(w * 0.50f, h * 0.34f),
                radius = (w * 0.36f).coerceAtLeast(1f)
            ),
            radius = w * 0.36f,
            center = Offset(w * 0.50f, h * 0.34f)
        )
        val bubbles = listOf(
            Offset(w * 0.35f, h * 0.23f - liftPx) to w * 0.082f,
            Offset(w * 0.64f, h * 0.18f - liftPx * 1.15f) to w * 0.066f,
            Offset(w * 0.50f, h * 0.13f - liftPx * 0.75f) to w * 0.052f
        )
        bubbles.forEach { (bc, br) ->
            drawClaySphere(bc, br, lerp(liquidColor, Color.White, 0.22f))
        }

        // 左右黄铜圆环提耳
        val ringStroke = (w * 0.045f).coerceAtLeast(1.6f)
        drawCircle(
            brush = Brush.verticalGradient(listOf(brassGold, brassDark)),
            radius = w * 0.085f,
            center = Offset(w * 0.16f, h * 0.58f),
            style = Stroke(width = ringStroke)
        )
        drawCircle(
            brush = Brush.verticalGradient(listOf(brassGold, brassDark)),
            radius = w * 0.085f,
            center = Offset(w * 0.84f, h * 0.58f),
            style = Stroke(width = ringStroke)
        )

        // 坩埚底部两只敦实铸铁小脚
        drawClaySphere(Offset(w * 0.31f, h * 0.85f), w * 0.075f, potDeep)
        drawClaySphere(Offset(w * 0.69f, h * 0.85f), w * 0.075f, potDeep)

        // 3D 球形铸铁锅肚（左上金属高光 + 右下深邃暗部）
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(potLit, potMid, potDeep),
                center = Offset(w * 0.36f, h * 0.52f),
                radius = (w * 0.56f).coerceAtLeast(1f)
            ),
            topLeft = Offset(w * 0.15f, h * 0.36f),
            size = Size(w * 0.70f, h * 0.52f)
        )
        // 锅身左侧弧形反光带
        drawArc(
            color = Color.White.copy(alpha = 0.22f),
            startAngle = 145f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(w * 0.21f, h * 0.43f),
            size = Size(w * 0.58f, h * 0.40f),
            style = Stroke(width = (w * 0.036f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
        )

        // 厚重外翻立体锅口外沿 + 锅口内壁暗环
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(potLit, potMid, potDeep),
                startY = h * 0.30f,
                endY = h * 0.50f
            ),
            topLeft = Offset(w * 0.16f, h * 0.30f),
            size = Size(w * 0.68f, h * 0.20f)
        )
        drawOval(
            color = potDeep,
            topLeft = Offset(w * 0.21f, h * 0.33f),
            size = Size(w * 0.58f, h * 0.14f)
        )

        // 发光立体魔法药水液面 + 亮白旋涡高光
        val liqLit = lerp(liquidColor, Color.White, 0.45f)
        val liqDeep = lerp(liquidColor, Color(0xFF1E1428), 0.22f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(liqLit, liquidColor, liqDeep),
                center = Offset(w * 0.44f, h * 0.39f),
                radius = (w * 0.32f).coerceAtLeast(1f)
            ),
            topLeft = Offset(w * 0.23f, h * 0.345f),
            size = Size(w * 0.54f, h * 0.12f)
        )
        drawOval(
            color = Color.White.copy(alpha = 0.48f),
            topLeft = Offset(w * 0.33f, h * 0.375f),
            size = Size(w * 0.24f, h * 0.045f)
        )

        drawCuteFace(Offset(w * 0.50f, h * 0.68f), w * 0.125f, eyeColor = Color.White)
    }
}

/**
 * 3D 晶莹玻璃颜料瓶（立体软木塞、通透玻璃瓶颈环、饱满立体颜料液与高光条）
 */
@Composable
fun PaintBottleIllustration(
    paintColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val softOutline = lerp(paintColor, Color(0xFF3A2820), 0.30f)

        drawPictureBookGroundShadow(w * 0.50f, h * 0.92f, w * 0.56f, h * 0.09f, alpha = 0.18f)

        // 3D 软木瓶塞（梯形微收，左上暖光）
        val corkCr = CornerRadius(w * 0.06f, w * 0.06f)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFFC8966C), Color(0xFF9C6B4E), Color(0xFF784E35)),
                startX = w * 0.36f,
                endX = w * 0.64f
            ),
            topLeft = Offset(w * 0.36f, h * 0.09f),
            size = Size(w * 0.28f, h * 0.16f),
            cornerRadius = corkCr
        )

        // 玻璃瓶口凸环与颈部
        val collarCr = CornerRadius(w * 0.05f, w * 0.05f)
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.White, Color(0xFFE3ECF2), Color(0xFFC5D5E0)),
                startX = w * 0.31f,
                endX = w * 0.69f
            ),
            topLeft = Offset(w * 0.31f, h * 0.22f),
            size = Size(w * 0.38f, h * 0.08f),
            cornerRadius = collarCr
        )
        drawRoundRect(
            color = Color(0xFFDCE7EE),
            topLeft = Offset(w * 0.35f, h * 0.28f),
            size = Size(w * 0.30f, h * 0.08f),
            cornerRadius = collarCr
        )

        // 玻璃外瓶壁 + 内部 3D 饱满颜料层
        val bodyCr = CornerRadius(w * 0.18f, w * 0.18f)
        val litPaint = lerp(paintColor, Color.White, 0.34f)
        val deepPaint = lerp(paintColor, Color(0xFF201410), 0.28f)
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(litPaint, paintColor, deepPaint),
                center = Offset(w * 0.38f, h * 0.52f),
                radius = (w * 0.48f).coerceAtLeast(1f)
            ),
            topLeft = Offset(w * 0.22f, h * 0.34f),
            size = Size(w * 0.56f, h * 0.55f),
            cornerRadius = bodyCr
        )
        // 顶部液面微椭圆高光
        drawOval(
            color = litPaint.copy(alpha = 0.72f),
            topLeft = Offset(w * 0.27f, h * 0.36f),
            size = Size(w * 0.46f, h * 0.08f)
        )
        drawRoundRect(
            color = softOutline,
            topLeft = Offset(w * 0.22f, h * 0.34f),
            size = Size(w * 0.56f, h * 0.55f),
            cornerRadius = bodyCr,
            style = Stroke((w * 0.020f).coerceAtLeast(1.2f))
        )
        // 左侧玻璃通透竖向高光带
        val sheenCr = CornerRadius(w * 0.04f, w * 0.04f)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.52f),
            topLeft = Offset(w * 0.28f, h * 0.42f),
            size = Size(w * 0.075f, h * 0.34f),
            cornerRadius = sheenCr
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.55f),
            radius = w * 0.036f,
            center = Offset(w * 0.318f, h * 0.81f)
        )

        drawCuteFace(Offset(w * 0.52f, h * 0.64f), w * 0.125f)
    }
}

private fun DrawScope.drawCuteFace(
    center: Offset,
    radius: Float,
    eyeColor: Color = OutlineWarm
) {
    drawProportionalCuteFace(
        center = center,
        radius = radius,
        eyeColor = eyeColor
    )
}
