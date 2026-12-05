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
            FruitType.APPLE, FruitType.ORANGE -> {
                val center = Offset(w * 0.5f, h * 0.57f)
                val radius = w * 0.34f
                drawClaySphere(center, radius, color)
                drawCircle(softOutline, radius = radius, center = center, style = Stroke(2f))
                drawOval(Color.White.copy(alpha = 0.5f), Offset(w * 0.30f, h * 0.34f), Size(w * 0.13f, h * 0.07f))
                drawLine(stemColor, Offset(w * 0.5f, h * 0.24f), Offset(w * 0.5f, h * 0.11f), strokeWidth = 6.5f, cap = StrokeCap.Round)
                drawOval(leafColor, Offset(w * 0.52f, h * 0.12f), Size(w * 0.22f, h * 0.12f))
                drawCuteFace(Offset(w * 0.5f, h * 0.59f), w * 0.16f)
            }

            FruitType.BANANA -> {
                val path = Path().apply {
                    moveTo(w * 0.18f, h * 0.62f)
                    quadraticTo(w * 0.52f, h * 0.92f, w * 0.84f, h * 0.30f)
                    quadraticTo(w * 0.58f, h * 0.56f, w * 0.18f, h * 0.62f)
                    close()
                }
                val peelLit = lerp(color, Color.White, 0.32f)
                val peelShade = lerp(color, Color(0xFFC48A2A), 0.28f)
                drawPath(
                    path,
                    brush = Brush.linearGradient(
                        colors = listOf(peelLit, color, peelShade),
                        start = Offset(w * 0.22f, h * 0.35f),
                        end = Offset(w * 0.78f, h * 0.88f)
                    )
                )
                val rib = Path().apply {
                    moveTo(w * 0.38f, h * 0.68f)
                    quadraticTo(w * 0.56f, h * 0.52f, w * 0.72f, h * 0.38f)
                }
                drawPath(rib, color = Color.White.copy(alpha = 0.22f), style = Stroke(width = 3.5f, cap = StrokeCap.Round))
                drawPath(path, color = softOutline, style = Stroke(2.2f))
                drawLine(stemColor, Offset(w * 0.82f, h * 0.28f), Offset(w * 0.88f, h * 0.14f), strokeWidth = 5f, cap = StrokeCap.Round)
                drawOval(leafColor, Offset(w * 0.78f, h * 0.10f), Size(w * 0.18f, h * 0.10f))
                drawCuteFace(Offset(w * 0.54f, h * 0.62f), w * 0.12f)
            }

            FruitType.BLUEBERRY -> {
                listOf(
                    Offset(w * 0.37f, h * 0.58f) to w * 0.23f,
                    Offset(w * 0.63f, h * 0.58f) to w * 0.23f,
                    Offset(w * 0.50f, h * 0.39f) to w * 0.24f
                ).forEach { (c, r) ->
                    drawClaySphere(c, r, color)
                    drawCircle(softOutline, radius = r, center = c, style = Stroke(1.8f))
                }
                drawCuteFace(Offset(w * 0.50f, h * 0.42f), w * 0.11f)
            }

            FruitType.PEAR -> {
                val bottom = Offset(w * 0.50f, h * 0.66f)
                val mid = Offset(w * 0.50f, h * 0.47f)
                val top = Offset(w * 0.50f, h * 0.34f)
                drawClaySphere(bottom, w * 0.29f, color)
                drawClaySphere(mid, w * 0.22f, lerp(color, Color.White, 0.08f))
                drawClaySphere(top, w * 0.17f, lerp(color, Color.White, 0.14f))
                drawOval(Color.White.copy(alpha = 0.42f), Offset(w * 0.36f, h * 0.32f), Size(w * 0.10f, h * 0.07f))
                drawLine(stemColor, Offset(w * 0.50f, h * 0.19f), Offset(w * 0.50f, h * 0.10f), strokeWidth = 6f, cap = StrokeCap.Round)
                drawOval(leafColor, Offset(w * 0.52f, h * 0.08f), Size(w * 0.18f, h * 0.11f))
                drawCuteFace(Offset(w * 0.50f, h * 0.64f), w * 0.14f)
            }

            FruitType.GRAPE -> {
                val berryR = w * 0.125f
                val centers = listOf(
                    Offset(w * 0.34f, h * 0.36f),
                    Offset(w * 0.50f, h * 0.34f),
                    Offset(w * 0.66f, h * 0.36f),
                    Offset(w * 0.40f, h * 0.52f),
                    Offset(w * 0.60f, h * 0.52f),
                    Offset(w * 0.46f, h * 0.66f),
                    Offset(w * 0.54f, h * 0.66f),
                    Offset(w * 0.50f, h * 0.78f)
                )
                centers.forEach { c -> drawClaySphere(c, berryR, color, lightOffset = Offset(-berryR * 0.28f, -berryR * 0.32f)) }
                drawLine(
                    color = stemColor,
                    start = Offset(w * 0.50f, h * 0.22f),
                    end = Offset(w * 0.50f, h * 0.05f),
                    strokeWidth = 5.5f,
                    cap = StrokeCap.Round
                )
                listOf(
                    Offset(w * 0.34f, h * 0.10f) to Size(w * 0.14f, h * 0.10f),
                    Offset(w * 0.48f, h * 0.06f) to Size(w * 0.16f, h * 0.11f),
                    Offset(w * 0.62f, h * 0.10f) to Size(w * 0.14f, h * 0.10f)
                ).forEach { (leafPos, leafSz) ->
                    drawOval(
                        brush = Brush.linearGradient(
                            listOf(lerp(leafColor, Color.White, 0.3f), leafColor),
                            start = leafPos,
                            end = Offset(leafPos.x + leafSz.width, leafPos.y + leafSz.height)
                        ),
                        topLeft = leafPos,
                        size = leafSz
                    )
                }
                drawCuteFace(Offset(w * 0.50f, h * 0.40f), w * 0.095f)
            }

            FruitType.STRAWBERRY -> {
                // 上宽下尖 + 叶冠在顶，避免「上尖椭圆」被认成红薯
                val body = Path().apply {
                    moveTo(w * 0.32f, h * 0.26f)
                    quadraticTo(w * 0.50f, h * 0.20f, w * 0.68f, h * 0.26f)
                    quadraticTo(w * 0.84f, h * 0.50f, w * 0.50f, h * 0.86f)
                    quadraticTo(w * 0.16f, h * 0.50f, w * 0.32f, h * 0.26f)
                    close()
                }
                val berryLit = lerp(color, Color.White, 0.30f)
                val berryShade = lerp(color, Color(0xFF8A3D6A), 0.24f)
                drawPath(
                    body,
                    brush = Brush.verticalGradient(
                        colors = listOf(berryLit, color, berryShade),
                        startY = h * 0.20f,
                        endY = h * 0.86f
                    )
                )
                drawPath(body, color = softOutline, style = Stroke(2.2f))
                val crown = Path().apply {
                    moveTo(w * 0.50f, h * 0.24f)
                    lineTo(w * 0.38f, h * 0.10f)
                    lineTo(w * 0.44f, h * 0.20f)
                    lineTo(w * 0.50f, h * 0.06f)
                    lineTo(w * 0.56f, h * 0.20f)
                    lineTo(w * 0.62f, h * 0.10f)
                    close()
                }
                drawPath(crown, color = leafColor)
                drawPath(crown, color = lerp(leafColor, Color(0xFF2E7A48), 0.2f), style = Stroke(1.8f))
                repeat(7) { si ->
                    val t = si / 6f
                    val fy = h * (0.34f + t * 0.46f)
                    val inset = t * 0.06f
                    val seedR = w * 0.024f
                    listOf(w * (0.38f + inset), w * (0.50f), w * (0.62f - inset)).forEach { sx ->
                        drawCircle(Color(0xFFF5D76E), radius = seedR, center = Offset(sx, fy))
                        drawCircle(Color(0xFFD4A832).copy(alpha = 0.65f), radius = seedR * 0.45f, center = Offset(sx, fy + seedR * 0.35f))
                    }
                }
                drawOval(Color.White.copy(alpha = 0.50f), Offset(w * 0.34f, h * 0.34f), Size(w * 0.14f, h * 0.07f))
                drawCuteFace(Offset(w * 0.5f, h * 0.54f), w * 0.12f)
            }
        }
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
        val legColor = Color(0xFF7B6B8D)
        val faceColor = Color(0xFFFFE6D6)
        val woolBorder = Color(0xFFD5CCB8)

        drawOval(woolBorder.copy(alpha = 0.35f), Offset(w * 0.24f, h * 0.85f), Size(w * 0.52f, h * 0.09f))
        drawRoundRect(legColor, Offset(w * 0.31f, h * 0.67f), Size(w * 0.09f, h * 0.20f), CornerRadius(8f, 8f))
        drawRoundRect(legColor, Offset(w * 0.60f, h * 0.67f), Size(w * 0.09f, h * 0.20f), CornerRadius(8f, 8f))

        val puffs = listOf(
            Offset(w * 0.33f, h * 0.52f) to w * 0.19f,
            Offset(w * 0.67f, h * 0.52f) to w * 0.19f,
            Offset(w * 0.50f, h * 0.39f) to w * 0.22f,
            Offset(w * 0.50f, h * 0.57f) to w * 0.21f
        )
        puffs.forEach { (center, r) -> drawCircle(color = woolBorder, radius = r + 2.2f, center = center) }
        puffs.forEach { (center, r) -> drawCircle(color = woolColor, radius = r, center = center) }

        drawOval(faceColor, Offset(w * 0.16f, h * 0.43f), Size(w * 0.16f, h * 0.10f))
        drawOval(faceColor, Offset(w * 0.68f, h * 0.43f), Size(w * 0.16f, h * 0.10f))

        drawCircle(faceColor, radius = w * 0.20f, center = Offset(w * 0.50f, h * 0.52f))
        drawCircle(woolColor, radius = w * 0.095f, center = Offset(w * 0.45f, h * 0.34f))
        drawCircle(woolColor, radius = w * 0.095f, center = Offset(w * 0.56f, h * 0.34f))
        drawCuteFace(Offset(w * 0.50f, h * 0.54f), w * 0.115f)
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

        val headCenter = Offset(w * 0.5f, h * 0.52f)
        val headR = w * 0.34f
        drawCircle(furDark, radius = w * 0.15f, center = Offset(headCenter.x - w * 0.28f, headCenter.y - h * 0.20f))
        drawCircle(earInner, radius = w * 0.075f, center = Offset(headCenter.x - w * 0.28f, headCenter.y - h * 0.20f))
        drawCircle(furDark, radius = w * 0.15f, center = Offset(headCenter.x + w * 0.28f, headCenter.y - h * 0.20f))
        drawCircle(earInner, radius = w * 0.075f, center = Offset(headCenter.x + w * 0.28f, headCenter.y - h * 0.20f))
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
