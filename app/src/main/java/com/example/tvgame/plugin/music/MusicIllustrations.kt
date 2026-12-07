package com.example.tvgame.plugin.music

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
import androidx.compose.ui.graphics.lerp
import com.example.tvgame.ui.components.drawClayRoundBlock
import com.example.tvgame.ui.components.drawClaySphere
import com.example.tvgame.ui.components.drawPictureBookGroundShadow
import com.example.tvgame.ui.components.drawProportionalCuteFace
import com.example.tvgame.ui.theme.TextWarmDark
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class InstrumentType {
    DRUM,
    PIANO,
    BELL
}

/**
 * 音乐岛首页 / 贴纸 / 关卡小花鼓：
 * 统一左上 10:30 暖光圆柱鼓身 + 经典军鼓金色 V 字绷绳 + 立体羊皮鼓面与双金头木鼓槌。
 */
@Composable
fun CuteDrumIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyLit = Color(0xFFF67E7D)
        val bodyRed = Color(0xFFE65353)
        val bodyDark = Color(0xFFA82C2C)
        val drumTop = Color(0xFFFFF8EC)
        val trimGold = Color(0xFFF4B942)
        val trimGoldDark = Color(0xFFC88719)
        val stickWood = Color(0xFF9C6B4E)

        drawPictureBookGroundShadow(w * 0.50f, h * 0.92f, w * 0.72f, h * 0.10f, alpha = 0.18f)

        val drumW = w * 0.70f
        val drumLeft = w * 0.15f
        val drumTopY = h * 0.30f
        val drumH = h * 0.52f
        val bodyCr = CornerRadius(w * 0.14f, w * 0.14f)

        // 底部厚度暗影
        drawRoundRect(
            color = bodyDark,
            topLeft = Offset(drumLeft + w * 0.02f, drumTopY + h * 0.05f),
            size = Size(drumW, drumH),
            cornerRadius = bodyCr
        )
        // 鼓身主体（左上高光 → 中间正红 → 右侧背光深红）
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(bodyLit, bodyRed, bodyDark),
                startX = drumLeft,
                endX = drumLeft + drumW
            ),
            topLeft = Offset(drumLeft, drumTopY + h * 0.03f),
            size = Size(drumW, drumH),
            cornerRadius = bodyCr
        )

        // 两侧金色 V 字形拉绳装饰（避开正中可爱笑脸）
        val cordStroke = (w * 0.022f).coerceAtLeast(1.1f)
        val cordTop = drumTopY + drumH * 0.25f
        val cordBot = drumTopY + drumH * 0.80f
        val zigPoints = listOf(0.18f, 0.26f, 0.33f, 0.67f, 0.74f, 0.82f)
        drawLine(trimGold.copy(alpha = 0.82f), Offset(w * zigPoints[0], cordTop), Offset(w * zigPoints[1], cordBot), cordStroke, StrokeCap.Round)
        drawLine(trimGold.copy(alpha = 0.82f), Offset(w * zigPoints[1], cordBot), Offset(w * zigPoints[2], cordTop), cordStroke, StrokeCap.Round)
        drawLine(trimGold.copy(alpha = 0.82f), Offset(w * zigPoints[3], cordTop), Offset(w * zigPoints[4], cordBot), cordStroke, StrokeCap.Round)
        drawLine(trimGold.copy(alpha = 0.82f), Offset(w * zigPoints[4], cordBot), Offset(w * zigPoints[5], cordTop), cordStroke, StrokeCap.Round)

        // 上下立体金箍环
        val bandCr = CornerRadius(w * 0.04f, w * 0.04f)
        val goldBandBrush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFFFDF85), trimGold, trimGoldDark),
            startX = drumLeft,
            endX = drumLeft + drumW
        )
        drawRoundRect(
            brush = goldBandBrush,
            topLeft = Offset(drumLeft - w * 0.01f, drumTopY + drumH * 0.80f),
            size = Size(drumW + w * 0.02f, drumH * 0.10f),
            cornerRadius = bandCr
        )

        // 顶部立体羊皮鼓面与金色鼓圈
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, drumTop, lerp(drumTop, trimGold, 0.32f)),
                center = Offset(w * 0.44f, drumTopY + h * 0.08f),
                radius = (drumW * 0.54f).coerceAtLeast(1f)
            ),
            topLeft = Offset(drumLeft, drumTopY - h * 0.01f),
            size = Size(drumW, h * 0.22f)
        )
        drawOval(
            brush = goldBandBrush,
            topLeft = Offset(drumLeft, drumTopY - h * 0.01f),
            size = Size(drumW, h * 0.22f),
            style = Stroke(width = (w * 0.040f).coerceAtLeast(1.5f))
        )

        // 鼓面之上的双木柄金头鼓槌（带落点投影）
        val leftTip = Offset(w * 0.39f, h * 0.39f)
        val rightTip = Offset(w * 0.61f, h * 0.39f)
        val leftGrip = Offset(w * 0.14f, h * 0.13f)
        val rightGrip = Offset(w * 0.86f, h * 0.13f)
        drawOval(Color(0xFF8A623E).copy(alpha = 0.20f), Offset(leftTip.x - w * 0.05f, leftTip.y + h * 0.02f), Size(w * 0.10f, h * 0.04f))
        drawOval(Color(0xFF8A623E).copy(alpha = 0.20f), Offset(rightTip.x - w * 0.05f, rightTip.y + h * 0.02f), Size(w * 0.10f, h * 0.04f))

        val stickStroke = (w * 0.044f).coerceAtLeast(1.6f)
        drawLine(stickWood, leftGrip, leftTip, strokeWidth = stickStroke, cap = StrokeCap.Round)
        drawClaySphere(leftTip, w * 0.060f, trimGold)
        drawLine(stickWood, rightGrip, rightTip, strokeWidth = stickStroke, cap = StrokeCap.Round)
        drawClaySphere(rightTip, w * 0.060f, trimGold)

        drawMiniCuteFace(Offset(w * 0.50f, h * 0.63f), w * 0.115f, Color.White)
    }
}

/**
 * 3D 绘本立式玩具小钢琴：
 * 湖蓝立体琴箱 + 顶部金边弧形琴楣与小金星 + 内嵌键盘槽 + 立体象牙白键与乌木黑键。
 */
@Composable
fun CutePianoIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bodyBlue = Color(0xFF3CAED8)
        val bodyDark = Color(0xFF1F789C)
        val goldTrim = Color(0xFFF6C445)
        val keyWhite = Color(0xFFFFFDF8)
        val keyShadow = Color(0xFFD9D0C1)

        drawPictureBookGroundShadow(w * 0.50f, h * 0.92f, w * 0.76f, h * 0.10f, alpha = 0.18f)

        // 琴箱主体（3D 倒角积木质感）
        drawClayRoundBlock(
            topLeft = Offset(w * 0.11f, h * 0.22f),
            blockSize = Size(w * 0.78f, h * 0.64f),
            baseColor = bodyBlue,
            cornerRadius = w * 0.14f,
            depthRatio = 0.09f
        )

        // 顶部金饰线 + 两侧小金星点缀
        drawRoundRect(
            color = goldTrim,
            topLeft = Offset(w * 0.18f, h * 0.26f),
            size = Size(w * 0.64f, h * 0.032f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )
        drawMiniStar(Offset(w * 0.23f, h * 0.37f), w * 0.042f, goldTrim)
        drawMiniStar(Offset(w * 0.77f, h * 0.37f), w * 0.042f, goldTrim)

        // 键盘凹槽暗底衬托立体琴键
        val bedLeft = w * 0.16f
        val bedTop = h * 0.49f
        val bedW = w * 0.68f
        val bedH = h * 0.31f
        drawRoundRect(
            color = bodyDark,
            topLeft = Offset(bedLeft, bedTop),
            size = Size(bedW, bedH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )

        // 5 枚立体象牙白键（带底部厚度边）
        val keyCount = 5
        val gap = w * 0.014f
        val keyPad = w * 0.022f
        val usableW = bedW - keyPad * 2f
        val singleW = (usableW - gap * (keyCount - 1)) / keyCount
        val keyCr = CornerRadius(w * 0.032f, w * 0.032f)
        repeat(keyCount) { idx ->
            val kx = bedLeft + keyPad + idx * (singleW + gap)
            val ky = bedTop + h * 0.022f
            val kh = bedH - h * 0.044f
            drawRoundRect(
                color = keyShadow,
                topLeft = Offset(kx, ky + kh * 0.14f),
                size = Size(singleW, kh * 0.86f),
                cornerRadius = keyCr
            )
            drawRoundRect(
                color = keyWhite,
                topLeft = Offset(kx, ky),
                size = Size(singleW, kh * 0.90f),
                cornerRadius = keyCr
            )
        }

        // 3 枚立体乌木黑键（带顶部光泽）
        val blackW = singleW * 0.62f
        val blackH = bedH * 0.52f
        val blackCr = CornerRadius(w * 0.024f, w * 0.024f)
        listOf(0, 1, 3).forEach { idx ->
            val bx = bedLeft + keyPad + (idx + 1) * singleW + idx * gap + gap * 0.5f - blackW * 0.5f
            val by = bedTop + h * 0.018f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF5C4B42), TextWarmDark, Color(0xFF231A15)),
                    startY = by,
                    endY = by + blackH
                ),
                topLeft = Offset(bx, by),
                size = Size(blackW, blackH),
                cornerRadius = blackCr
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.28f),
                topLeft = Offset(bx + blackW * 0.18f, by + blackH * 0.10f),
                size = Size(blackW * 0.28f, blackH * 0.55f),
                cornerRadius = blackCr
            )
        }

        drawMiniCuteFace(Offset(w * 0.50f, h * 0.38f), w * 0.096f, Color.White)
    }
}

/**
 * 3D 绘本金色手摇铃：
 * 暖棕车削木手柄 + 立体金属铜金钟罩（外撇裙摆罩口 + 左上弧形高光）+ 底部立体圆铃舌。
 */
@Composable
fun CuteBellIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val bellLit = Color(0xFFFFEA9F)
        val bellGold = Color(0xFFF6C445)
        val bellDeep = Color(0xFFC9881E)
        val handleWoodLit = Color(0xFFD99B66)
        val handleWood = Color(0xFFA66A38)

        drawPictureBookGroundShadow(w * 0.50f, h * 0.92f, w * 0.62f, h * 0.09f, alpha = 0.18f)

        // 顶部圆润木质握柄与顶球
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(handleWoodLit, handleWood, Color(0xFF7D4B22)),
                startX = w * 0.42f,
                endX = w * 0.58f
            ),
            topLeft = Offset(w * 0.43f, h * 0.13f),
            size = Size(w * 0.14f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawClaySphere(Offset(w * 0.50f, h * 0.13f), w * 0.088f, handleWoodLit)

        // 底部立体圆铃舌（先画在钟口下方半露）
        drawClaySphere(Offset(w * 0.50f, h * 0.79f), w * 0.105f, bellDeep)

        // 经典外撇曲线金属钟罩
        val bellDome = Path().apply {
            moveTo(w * 0.50f, h * 0.27f)
            cubicTo(w * 0.68f, h * 0.27f, w * 0.74f, h * 0.46f, w * 0.77f, h * 0.63f)
            quadraticTo(w * 0.84f, h * 0.72f, w * 0.82f, h * 0.75f)
            lineTo(w * 0.18f, h * 0.75f)
            quadraticTo(w * 0.16f, h * 0.72f, w * 0.23f, h * 0.63f)
            cubicTo(w * 0.26f, h * 0.46f, w * 0.32f, h * 0.27f, w * 0.50f, h * 0.27f)
            close()
        }
        drawPath(
            path = bellDome,
            brush = Brush.radialGradient(
                colors = listOf(bellLit, bellGold, bellDeep),
                center = Offset(w * 0.38f, h * 0.44f),
                radius = (w * 0.52f).coerceAtLeast(1f)
            )
        )
        drawPath(
            path = bellDome,
            color = bellDeep,
            style = Stroke(width = (w * 0.020f).coerceAtLeast(1.2f), join = StrokeJoin.Round)
        )

        // 钟颈金环与底部卷边厚唇
        val rimCr = CornerRadius(w * 0.06f, w * 0.06f)
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(bellLit, bellGold, bellDeep)),
            topLeft = Offset(w * 0.39f, h * 0.25f),
            size = Size(w * 0.22f, h * 0.065f),
            cornerRadius = rimCr
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(bellLit, bellGold, bellDeep),
                startX = w * 0.16f,
                endX = w * 0.84f
            ),
            topLeft = Offset(w * 0.16f, h * 0.69f),
            size = Size(w * 0.68f, h * 0.095f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )

        // 钟罩左侧柔白高光弧
        val highlightArc = Path().apply {
            moveTo(w * 0.32f, h * 0.36f)
            quadraticTo(w * 0.28f, h * 0.50f, w * 0.26f, h * 0.62f)
        }
        drawPath(
            path = highlightArc,
            color = Color.White.copy(alpha = 0.58f),
            style = Stroke(width = (w * 0.042f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
        )

        drawMiniCuteFace(Offset(w * 0.50f, h * 0.54f), w * 0.115f, TextWarmDark)
    }
}

private fun DrawScope.drawMiniStar(center: Offset, outerR: Float, color: Color) {
    val innerR = outerR * 0.45f
    val star = Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val a = (-90.0 + i * 36.0) * PI / 180.0
            val x = center.x + (r * cos(a)).toFloat()
            val y = center.y + (r * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(star, color = color)
}

private fun DrawScope.drawMiniCuteFace(center: Offset, radius: Float, eyeColor: Color) {
    drawProportionalCuteFace(
        center = center,
        radius = radius,
        eyeColor = eyeColor
    )
}
