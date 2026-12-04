package com.example.tvgame.plugin.music

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import com.example.tvgame.ui.components.drawClaySphere
import com.example.tvgame.ui.components.drawPictureBookGroundShadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.tvgame.ui.theme.TextWarmDark

enum class InstrumentType {
    DRUM,
    PIANO,
    BELL
}

/**
 * 首页 / 关卡用小鼓：正面圆柱鼓身 + 鼓面，鼓槌收在画面内。
 */
@Composable
fun CuteDrumIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyRed = Color(0xFFE85D5D)
        val bodyDark = Color(0xFFB83838)
        val drumTop = Color(0xFFFFF6E8)
        val trimGold = Color(0xFFF0B429)
        val stick = Color(0xFF8D6E63)

        drawPictureBookGroundShadow(w * 0.5f, h * 0.92f, w * 0.72f, h * 0.10f, alpha = 0.15f)

        val rimY = h * 0.38f
        val drumW = w * 0.70f
        val drumLeft = w * 0.15f
        val drumTopY = h * 0.30f
        val drumH = h * 0.52f

        drawRoundRect(
            color = bodyDark,
            topLeft = Offset(drumLeft + 8f, drumTopY + 10f),
            size = Size(drumW, drumH),
            cornerRadius = CornerRadius(22f, 22f)
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(bodyDark, bodyRed, lerp(bodyRed, Color.White, 0.25f)),
                startX = drumLeft,
                endX = drumLeft + drumW
            ),
            topLeft = Offset(drumLeft, drumTopY + 6f),
            size = Size(drumW, drumH),
            cornerRadius = CornerRadius(24f, 24f)
        )
        drawRoundRect(
            color = trimGold,
            topLeft = Offset(drumLeft, drumTopY + drumH * 0.22f),
            size = Size(drumW, drumH * 0.09f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = trimGold.copy(alpha = 0.85f),
            topLeft = Offset(drumLeft, drumTopY + drumH * 0.78f),
            size = Size(drumW, drumH * 0.08f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color.White, drumTop, lerp(drumTop, trimGold, 0.35f)),
                center = Offset(w * 0.5f, rimY),
                radius = drumW * 0.52f
            ),
            topLeft = Offset(drumLeft, drumTopY - 2f),
            size = Size(drumW, h * 0.22f)
        )
        drawOval(
            color = trimGold,
            topLeft = Offset(drumLeft, drumTopY - 2f),
            size = Size(drumW, h * 0.22f),
            style = Stroke(width = w * 0.035f)
        )

        // 鼓槌画在鼓面之上：木柄向外上方伸出，金色圆鼓锤头落在鼓面上敲击
        val leftTip = Offset(w * 0.40f, h * 0.39f)
        val rightTip = Offset(w * 0.60f, h * 0.39f)
        val leftGrip = Offset(w * 0.14f, h * 0.14f)
        val rightGrip = Offset(w * 0.86f, h * 0.14f)
        drawLine(stick, leftGrip, leftTip, strokeWidth = w * 0.042f, cap = StrokeCap.Round)
        drawClaySphere(leftTip, w * 0.056f, trimGold)
        drawLine(stick, rightGrip, rightTip, strokeWidth = w * 0.042f, cap = StrokeCap.Round)
        drawClaySphere(rightTip, w * 0.056f, trimGold)

        drawMiniCuteFace(Offset(w * 0.50f, h * 0.64f), w * 0.12f, Color.White)
    }
}

/**
 * 可爱彩虹小钢琴插画
 */
@Composable
fun CutePianoIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyBlue = Color(0xFF3CAED8)
        val keyWhite = Color(0xFFFFFDF7)

        drawRoundRect(
            color = bodyBlue,
            topLeft = Offset(w * 0.12f, h * 0.24f),
            size = Size(w * 0.76f, h * 0.60f),
            cornerRadius = CornerRadius(24f, 24f)
        )
        // 白键
        val keyWidth = (w * 0.62f) / 4f
        repeat(4) { idx ->
            drawRoundRect(
                color = keyWhite,
                topLeft = Offset(w * 0.19f + idx * keyWidth, h * 0.52f),
                size = Size(keyWidth - 5f, h * 0.26f),
                cornerRadius = CornerRadius(8f, 8f)
            )
        }
        // 黑键
        listOf(0, 1, 2).forEach { idx ->
            drawRoundRect(
                color = TextWarmDark,
                topLeft = Offset(w * 0.19f + (idx + 0.68f) * keyWidth, h * 0.52f),
                size = Size(keyWidth * 0.52f, h * 0.15f),
                cornerRadius = CornerRadius(6f, 6f)
            )
        }
        drawMiniCuteFace(Offset(w * 0.50f, h * 0.39f), w * 0.10f, Color.White)
    }
}

/**
 * 可爱金色摇铃插画
 */
@Composable
fun CuteBellIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bellGold = Color(0xFFF6C65B)
        val bellRim = Color(0xFFE09F3E)

        // 顶部小环
        drawCircle(bellRim, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.18f), style = Stroke(width = 7f))
        // 铃铛主体
        drawCircle(bellGold, radius = w * 0.28f, center = Offset(w * 0.50f, h * 0.48f))
        drawRoundRect(
            color = bellGold,
            topLeft = Offset(w * 0.20f, h * 0.54f),
            size = Size(w * 0.60f, h * 0.22f),
            cornerRadius = CornerRadius(18f, 18f)
        )
        // 底部铃舌
        drawCircle(bellRim, radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.80f))
        drawMiniCuteFace(Offset(w * 0.50f, h * 0.54f), w * 0.12f, TextWarmDark)
    }
}

private fun DrawScope.drawMiniCuteFace(center: Offset, radius: Float, eyeColor: Color) {
    val eyeOffsetX = radius * 0.75f
    drawCircle(eyeColor, radius = radius * 0.22f, center = Offset(center.x - eyeOffsetX, center.y - radius * 0.12f))
    drawCircle(eyeColor, radius = radius * 0.22f, center = Offset(center.x + eyeOffsetX, center.y - radius * 0.12f))
    drawCircle(
        color = Color(0xFFFF9EBB).copy(alpha = 0.72f),
        radius = radius * 0.23f,
        center = Offset(center.x - radius * 1.15f, center.y + radius * 0.22f)
    )
    drawCircle(
        color = Color(0xFFFF9EBB).copy(alpha = 0.72f),
        radius = radius * 0.23f,
        center = Offset(center.x + radius * 1.15f, center.y + radius * 0.22f)
    )
    drawArc(
        color = eyeColor,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.42f, center.y + radius * 0.02f),
        size = Size(radius * 0.84f, radius * 0.54f),
        style = Stroke(width = 3f)
    )
}
