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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.tvgame.game.FruitType
import com.example.tvgame.ui.theme.OutlineWarm

/**
 * 柔和同色系描边 + 立体渐变的绘本风水果插画（统一粘土光感与贴地阴影）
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
        val lightTint = lerp(color, Color.White, 0.34f)

        // 柔和落地投影 + 浅色展台（与选关卡片粉/红底区分开，图标更像「摆在盘上」）
        drawPictureBookGroundShadow(w * 0.5f, h * 0.90f, w * 0.52f, h * 0.10f, alpha = 0.18f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.55f), Color(0xFFFFF6E8).copy(alpha = 0.35f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.58f),
                radius = w * 0.46f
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
    // 顶部浅凹，避免和橙子完全一个球
    drawClaySphere(center, radius, color)
    drawCircle(softOutline, radius = radius, center = center, style = Stroke(2f))
    drawOval(
        color = lerp(color, Color(0xFF4A2E25), 0.18f).copy(alpha = 0.35f),
        topLeft = Offset(w * 0.42f, h * 0.24f),
        size = Size(w * 0.16f, h * 0.07f)
    )
    drawOval(Color.White.copy(alpha = 0.48f), Offset(w * 0.30f, h * 0.36f), Size(w * 0.13f, h * 0.07f))
    drawLine(stemColor, Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.10f), strokeWidth = 6.5f, cap = StrokeCap.Round)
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
    drawClaySphere(center, radius, color)
    drawCircle(softOutline, radius = radius, center = center, style = Stroke(2f))
    // 顶部小脐 + 极淡的子午纹，橙子才有
    drawCircle(lerp(color, Color(0xFF8A4A18), 0.35f), radius = w * 0.035f, center = Offset(w * 0.50f, h * 0.27f))
    drawCircle(lerp(color, Color.White, 0.25f), radius = w * 0.016f, center = Offset(w * 0.50f, h * 0.27f))
    listOf(-28f, 0f, 28f).forEach { deg ->
        rotate(degrees = deg, pivot = center) {
            drawOval(
                color = Color.White.copy(alpha = 0.10f),
                topLeft = Offset(center.x - w * 0.04f, center.y - radius * 0.88f),
                size = Size(w * 0.08f, radius * 1.72f)
            )
        }
    }
    drawOval(Color.White.copy(alpha = 0.42f), Offset(w * 0.30f, h * 0.38f), Size(w * 0.12f, h * 0.06f))
    drawLine(stemColor, Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.12f), strokeWidth = 5.5f, cap = StrokeCap.Round)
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
    // 经典绘本香蕉：左下钝头 → 右上带蒂，外弧深、内弧浅，中间厚
    val outer = Path().apply {
        moveTo(w * 0.18f, h * 0.68f)
        cubicTo(w * 0.10f, h * 0.88f, w * 0.48f, h * 0.98f, w * 0.78f, h * 0.72f)
        cubicTo(w * 0.96f, h * 0.52f, w * 0.96f, h * 0.28f, w * 0.78f, h * 0.22f)
        cubicTo(w * 0.66f, h * 0.18f, w * 0.58f, h * 0.32f, w * 0.46f, h * 0.46f)
        cubicTo(w * 0.32f, h * 0.62f, w * 0.22f, h * 0.58f, w * 0.18f, h * 0.68f)
        close()
    }
    val peelLit = lerp(color, Color.White, 0.30f)
    val peelShade = lerp(color, Color(0xFFC48A2A), 0.30f)
    drawPath(
        outer,
        brush = Brush.linearGradient(
            colors = listOf(peelLit, color, peelShade),
            start = Offset(w * 0.28f, h * 0.18f),
            end = Offset(w * 0.62f, h * 0.88f)
        )
    )
    drawPath(outer, color = softOutline, style = Stroke(2.4f))
    val rib = Path().apply {
        moveTo(w * 0.30f, h * 0.70f)
        cubicTo(w * 0.46f, h * 0.78f, w * 0.68f, h * 0.58f, w * 0.78f, h * 0.38f)
    }
    drawPath(rib, color = Color.White.copy(alpha = 0.34f), style = Stroke(width = 5f, cap = StrokeCap.Round))
    val rib2 = Path().apply {
        moveTo(w * 0.34f, h * 0.76f)
        cubicTo(w * 0.50f, h * 0.84f, w * 0.72f, h * 0.64f, w * 0.80f, h * 0.46f)
    }
    drawPath(rib2, color = Color(0xFFC48A2A).copy(alpha = 0.22f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
    drawLine(
        color = stemColor,
        start = Offset(w * 0.80f, h * 0.24f),
        end = Offset(w * 0.88f, h * 0.12f),
        strokeWidth = 10f,
        cap = StrokeCap.Round
    )
    drawCircle(lerp(stemColor, Color(0xFF3E2A1C), 0.25f), radius = w * 0.03f, center = Offset(w * 0.88f, h * 0.12f))
    drawCuteFace(Offset(w * 0.50f, h * 0.62f), w * 0.11f)
}

private fun DrawScope.drawBlueberry(
    w: Float,
    h: Float,
    color: Color,
    softOutline: Color
) {
    val berries = listOf(
        Offset(w * 0.34f, h * 0.60f) to w * 0.22f,
        Offset(w * 0.66f, h * 0.60f) to w * 0.22f,
        Offset(w * 0.50f, h * 0.40f) to w * 0.24f
    )
    berries.forEach { (c, r) ->
        drawClaySphere(c, r, color)
        drawCircle(softOutline, radius = r, center = c, style = Stroke(1.8f))
        // 顶部五裂萼，蓝莓才有
        drawCircle(lerp(color, Color(0xFF1A3A58), 0.35f), radius = r * 0.22f, center = c + Offset(0f, -r * 0.55f))
        drawCircle(lerp(color, Color.White, 0.15f), radius = r * 0.08f, center = c + Offset(0f, -r * 0.55f))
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
    val lit = lerp(color, Color.White, 0.30f)
    val shade = lerp(color, Color(0xFF3A5A22), 0.28f)
    drawPath(
        body,
        brush = Brush.radialGradient(
            colors = listOf(lit, color, shade),
            center = Offset(w * 0.38f, h * 0.48f),
            radius = w * 0.55f
        )
    )
    drawPath(body, color = softOutline, style = Stroke(2.2f))
    drawOval(Color.White.copy(alpha = 0.42f), Offset(w * 0.34f, h * 0.32f), Size(w * 0.12f, h * 0.07f))
    drawLine(stemColor, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.50f, h * 0.08f), strokeWidth = 6f, cap = StrokeCap.Round)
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
    // 倒三角串：上宽下尖，读成一串而不是一堆球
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
        strokeWidth = 5.5f,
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
    // 心形果身：肩宽、腰收、底尖圆，远看就是草莓
    val body = Path().apply {
        moveTo(w * 0.50f, h * 0.28f)
        cubicTo(w * 0.30f, h * 0.16f, w * 0.08f, h * 0.32f, w * 0.18f, h * 0.52f)
        cubicTo(w * 0.26f, h * 0.70f, w * 0.42f, h * 0.82f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.58f, h * 0.82f, w * 0.74f, h * 0.70f, w * 0.82f, h * 0.52f)
        cubicTo(w * 0.92f, h * 0.32f, w * 0.70f, h * 0.16f, w * 0.50f, h * 0.28f)
        close()
    }
    val berryLit = lerp(color, Color.White, 0.28f)
    val berryShade = lerp(color, Color(0xFF8A3D6A), 0.28f)
    drawPath(
        body,
        brush = Brush.radialGradient(
            colors = listOf(berryLit, color, berryShade),
            center = Offset(w * 0.38f, h * 0.42f),
            radius = w * 0.58f
        )
    )
    drawPath(body, color = softOutline, style = Stroke(2.4f))
    // 五片宽叶冠盖住肩，不是三根小刺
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
                    colors = listOf(lerp(calyxGreen, Color.White, 0.28f), calyxGreen, calyxShade),
                    startY = h * 0.05f,
                    endY = h * 0.30f
                )
            )
        }
    }
    drawCircle(calyxShade, radius = w * 0.04f, center = Offset(w * 0.50f, h * 0.28f))
    // 少而散的浅黄籽，不排成网格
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
                colors = listOf(lerp(leafColor, Color.White, 0.32f), leafColor, lerp(leafColor, Color(0xFF2E7A48), 0.28f)),
                start = topLeft,
                end = Offset(topLeft.x + size.width, topLeft.y + size.height)
            )
        )
    }
}

@Composable
fun CuteSheepIllustration(
    modifier: Modifier = Modifier,
    woolColor: Color = Color(0xFFFFFDF9)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val legColor = Color(0xFF6B5A78)
        val faceColor = Color(0xFFFFE6D6)
        val woolBorder = Color(0xFFD5CCB8)
        val earColor = Color(0xFFE8B4A0)

        drawPictureBookGroundShadow(w * 0.5f, h * 0.92f, w * 0.52f, h * 0.09f, alpha = 0.16f)

        // 四条短腿，侧看才是羊而不是云朵
        listOf(w * 0.30f, w * 0.40f, w * 0.56f, w * 0.66f).forEach { x ->
            drawRoundRect(
                color = legColor,
                topLeft = Offset(x, h * 0.70f),
                size = Size(w * 0.075f, h * 0.18f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }

        val puffs = listOf(
            Offset(w * 0.28f, h * 0.54f) to w * 0.18f,
            Offset(w * 0.72f, h * 0.54f) to w * 0.18f,
            Offset(w * 0.38f, h * 0.40f) to w * 0.17f,
            Offset(w * 0.62f, h * 0.40f) to w * 0.17f,
            Offset(w * 0.50f, h * 0.58f) to w * 0.22f,
            Offset(w * 0.50f, h * 0.38f) to w * 0.16f
        )
        puffs.forEach { (center, r) -> drawCircle(color = woolBorder, radius = r + 2.4f, center = center) }
        puffs.forEach { (center, r) -> drawCircle(color = woolColor, radius = r, center = center) }
        drawCircle(Color.White.copy(alpha = 0.45f), radius = w * 0.06f, center = Offset(w * 0.38f, h * 0.36f))

        // 头伸出绒球：耳朵 + 脸，剪影才是羊
        drawOval(earColor, Offset(w * 0.26f, h * 0.28f), Size(w * 0.12f, h * 0.16f))
        drawOval(earColor, Offset(w * 0.62f, h * 0.28f), Size(w * 0.12f, h * 0.16f))
        drawCircle(faceColor, radius = w * 0.175f, center = Offset(w * 0.50f, h * 0.46f))
        drawCircle(woolColor, radius = w * 0.08f, center = Offset(w * 0.42f, h * 0.30f))
        drawCircle(woolColor, radius = w * 0.08f, center = Offset(w * 0.58f, h * 0.30f))
        drawCuteFace(Offset(w * 0.50f, h * 0.48f), w * 0.105f)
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
        val furDark = lerp(furColor, Color(0xFF5A3D28), 0.28f)
        val earInner = Color(0xFFFFD8BE)
        val muzzle = bellyColor

        drawPictureBookGroundShadow(w * 0.5f, h * 0.90f, w * 0.48f, h * 0.09f, alpha = 0.14f)

        val headCenter = Offset(w * 0.5f, h * 0.54f)
        val headR = w * 0.33f
        val earR = w * 0.17f
        val leftEar = Offset(headCenter.x - w * 0.30f, headCenter.y - h * 0.24f)
        val rightEar = Offset(headCenter.x + w * 0.30f, headCenter.y - h * 0.24f)
        drawCircle(furDark, radius = earR, center = leftEar)
        drawCircle(earInner, radius = earR * 0.52f, center = leftEar)
        drawCircle(furDark, radius = earR, center = rightEar)
        drawCircle(earInner, radius = earR * 0.52f, center = rightEar)
        drawClaySphere(headCenter, headR, furColor)
        // 奶油色嘴巴区域 + 棕色小圆鼻
        drawOval(muzzle, Offset(w * 0.36f, h * 0.53f), Size(w * 0.28f, h * 0.19f))
        drawCuteFace(headCenter + Offset(0f, h * 0.02f), w * 0.125f)
        drawOval(OutlineWarm, Offset(w * 0.455f, h * 0.545f), Size(w * 0.09f, h * 0.062f))
        // 下巴下方点缀一枚可爱的主题色小领结（不再遮挡鼻子）
        val bowY = h * 0.85f
        val leftWing = Path().apply {
            moveTo(w * 0.50f, bowY)
            lineTo(w * 0.37f, bowY - h * 0.055f)
            lineTo(w * 0.37f, bowY + h * 0.055f)
            close()
        }
        val rightWing = Path().apply {
            moveTo(w * 0.50f, bowY)
            lineTo(w * 0.63f, bowY - h * 0.055f)
            lineTo(w * 0.63f, bowY + h * 0.055f)
            close()
        }
        drawPath(leftWing, accentColor)
        drawPath(rightWing, accentColor)
        drawCircle(lerp(accentColor, Color.White, 0.25f), radius = w * 0.036f, center = Offset(w * 0.50f, bowY))
    }
}

@Composable
fun CuteBearDollIllustration(
    bodyColor: Color,
    bellyColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val softOutline = lerp(bodyColor, Color(0xFF3A284A), 0.30f)

        drawOval(softOutline.copy(alpha = 0.16f), Offset(w * 0.24f, h * 0.87f), Size(w * 0.52f, h * 0.08f))

        drawCircle(bodyColor, radius = w * 0.135f, center = Offset(w * 0.28f, h * 0.19f))
        drawCircle(bellyColor, radius = w * 0.07f, center = Offset(w * 0.28f, h * 0.19f))
        drawCircle(bodyColor, radius = w * 0.135f, center = Offset(w * 0.72f, h * 0.19f))
        drawCircle(bellyColor, radius = w * 0.07f, center = Offset(w * 0.72f, h * 0.19f))

        drawOval(bodyColor, Offset(w * 0.18f, h * 0.41f), Size(w * 0.64f, h * 0.51f))
        drawOval(softOutline, Offset(w * 0.18f, h * 0.41f), Size(w * 0.64f, h * 0.51f), style = Stroke(2f))
        drawOval(bellyColor, Offset(w * 0.29f, h * 0.54f), Size(w * 0.42f, h * 0.30f))
        drawCircle(Color(0xFFFFD166), radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.53f))

        drawCircle(bodyColor, radius = w * 0.27f, center = Offset(w * 0.50f, h * 0.35f))
        drawCircle(softOutline, radius = w * 0.27f, center = Offset(w * 0.50f, h * 0.35f), style = Stroke(2f))
        drawCuteFace(Offset(w * 0.50f, h * 0.37f), w * 0.135f)
    }
}

@Composable
fun RainbowBasketIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val rainbowColors = listOf(Color(0xFFFF7575), Color(0xFFFFD166), Color(0xFF4CC9F0))
        rainbowColors.forEachIndexed { i, c ->
            val inset = 10f + i * 10f
            drawArc(
                color = c,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h * 0.88f - inset),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
        }
        drawCircle(Color(0xFFFF6B6B), radius = w * 0.115f, center = Offset(w * 0.34f, h * 0.49f))
        drawCircle(Color(0xFF6AB04C), radius = w * 0.115f, center = Offset(w * 0.50f, h * 0.46f))
        drawCircle(Color(0xFFFFD166), radius = w * 0.115f, center = Offset(w * 0.66f, h * 0.49f))

        drawRoundRect(Color(0xFFE5A443), Offset(w * 0.17f, h * 0.52f), Size(w * 0.66f, h * 0.36f), CornerRadius(22f, 22f))
        drawRoundRect(Color(0xFFBA7C25), Offset(w * 0.17f, h * 0.52f), Size(w * 0.66f, h * 0.36f), CornerRadius(22f, 22f), style = Stroke(2.2f))
        drawCuteFace(Offset(w * 0.50f, h * 0.71f), w * 0.12f)
    }
}

@Composable
fun MagicCauldronIllustration(
    liquidColor: Color,
    bubbleLift: Float = 0f,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val potColor = Color(0xFF53587A)
        val potRim = Color(0xFF3E4260)

        drawCircle(liquidColor.copy(alpha = 0.88f), radius = w * 0.085f, center = Offset(w * 0.35f, h * 0.24f - bubbleLift))
        drawCircle(Color.White.copy(alpha = 0.6f), radius = w * 0.03f, center = Offset(w * 0.33f, h * 0.22f - bubbleLift))
        drawCircle(liquidColor.copy(alpha = 0.75f), radius = w * 0.065f, center = Offset(w * 0.63f, h * 0.18f - bubbleLift * 1.2f))
        drawCircle(Color.White.copy(alpha = 0.80f), radius = w * 0.045f, center = Offset(w * 0.50f, h * 0.14f - bubbleLift * 0.7f))

        drawOval(potColor, Offset(w * 0.15f, h * 0.38f), Size(w * 0.70f, h * 0.52f))
        drawOval(potRim, Offset(w * 0.17f, h * 0.32f), Size(w * 0.66f, h * 0.19f))
        drawOval(liquidColor, Offset(w * 0.23f, h * 0.35f), Size(w * 0.54f, h * 0.13f))
        drawCuteFace(Offset(w * 0.50f, h * 0.69f), w * 0.13f, eyeColor = Color.White)
    }
}

@Composable
fun PaintBottleIllustration(
    paintColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val softOutline = lerp(paintColor, Color(0xFF3A2820), 0.28f)
        drawRoundRect(Color(0xFF9C6B4E), Offset(w * 0.36f, h * 0.10f), Size(w * 0.28f, h * 0.16f), CornerRadius(10f, 10f))
        drawRoundRect(Color(0xFFE9ECEF), Offset(w * 0.33f, h * 0.24f), Size(w * 0.34f, h * 0.14f), CornerRadius(8f, 8f))
        drawRoundRect(paintColor, Offset(w * 0.22f, h * 0.34f), Size(w * 0.56f, h * 0.56f), CornerRadius(24f, 24f))
        drawRoundRect(softOutline, Offset(w * 0.22f, h * 0.34f), Size(w * 0.56f, h * 0.56f), CornerRadius(24f, 24f), style = Stroke(2.2f))
        drawRoundRect(Color.White.copy(alpha = 0.42f), Offset(w * 0.30f, h * 0.42f), Size(w * 0.08f, h * 0.36f), CornerRadius(8f, 8f))
        drawCuteFace(Offset(w * 0.52f, h * 0.64f), w * 0.13f)
    }
}

private fun DrawScope.drawCuteFace(
    center: Offset,
    radius: Float,
    eyeColor: Color = OutlineWarm
) {
    val eyeOffsetX = radius * 0.74f
    val eyeY = center.y - radius * 0.14f
    drawCircle(eyeColor, radius = radius * 0.22f, center = Offset(center.x - eyeOffsetX, eyeY))
    drawCircle(eyeColor, radius = radius * 0.22f, center = Offset(center.x + eyeOffsetX, eyeY))
    drawCircle(Color.White, radius = radius * 0.085f, center = Offset(center.x - eyeOffsetX - 1.5f, eyeY - 1.5f))
    drawCircle(Color.White, radius = radius * 0.085f, center = Offset(center.x + eyeOffsetX - 1.5f, eyeY - 1.5f))
    drawCircle(Color(0xFFFF9EBB).copy(alpha = 0.75f), radius = radius * 0.24f, center = Offset(center.x - radius * 1.12f, center.y + radius * 0.24f))
    drawCircle(Color(0xFFFF9EBB).copy(alpha = 0.75f), radius = radius * 0.24f, center = Offset(center.x + radius * 1.12f, center.y + radius * 0.24f))
    drawArc(
        color = eyeColor,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.40f, center.y + radius * 0.02f),
        size = Size(radius * 0.80f, radius * 0.52f),
        style = Stroke(width = 2.8f, cap = StrokeCap.Round)
    )
}
