package com.example.tvgame.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal enum class RemoteKeyGlyph {
    UP,
    DOWN,
    LEFT,
    RIGHT,
    CHEVRON_RIGHT,
    DOT,
    RETURN,
    REPLAY,
    SWAP,
    BOLT,
    GEAR
}

private val InlineSupportedCodePoints: IntArray = intArrayOf(
    0x25B2, // ▲
    0x25BC, // ▼
    0x25C0, // ◀
    0x25B6, // ▶
    0x25B8, // ▸
    0x25CF, // ●
    0x21A9, // ↩
    0x21BB, // ↻
    0x21C4, // ⇄
    0x26A1, // ⚡
    0x2699, // ⚙
    0x1F50A, // 🔊（补充平面码点 U+1F50A，不可写成单引号 Char 字面量）
    0x2605, // ★
    0x2713, // ✓
    0x266A, // ♪
    0x266B  // ♫
)

private fun isInlineSupportedCodePoint(cp: Int): Boolean {
    for (target in InlineSupportedCodePoints) {
        if (target == cp) return true
    }
    return false
}

private fun String.containsAnyInlineSymbol(): Boolean {
    var i = 0
    while (i < length) {
        val cp = Character.codePointAt(this, i)
        if (isInlineSupportedCodePoint(cp)) return true
        i += Character.charCount(cp)
    }
    return false
}

internal val TvCenteredSingleLineStyle = TextStyle(
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

/**
 * 几何中心严格对齐的五角星矢量图标（修正五角星顶角与底脚视觉重心偏移，确保在圆章与胶囊内绝对居中）。
 */
@Composable
fun StorybookStarGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawCenteredFivePointStar(tint = tint)
    }
}

/**
 * 几何中心严格对齐的圆润对勾矢量图标。
 */
@Composable
fun StorybookCheckGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawCenteredCheckmark(tint = tint)
    }
}

/**
 * 几何中心严格对齐的圆润爱心矢量图标。
 */
@Composable
fun StorybookHeartGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val heart = Path().apply {
            moveTo(w * 0.50f, h * 0.84f)
            cubicTo(w * 0.14f, h * 0.60f, w * 0.08f, h * 0.26f, w * 0.31f, h * 0.20f)
            cubicTo(w * 0.42f, h * 0.17f, w * 0.48f, h * 0.25f, w * 0.50f, h * 0.31f)
            cubicTo(w * 0.52f, h * 0.25f, w * 0.58f, h * 0.17f, w * 0.69f, h * 0.20f)
            cubicTo(w * 0.92f, h * 0.26f, w * 0.86f, h * 0.60f, w * 0.50f, h * 0.84f)
            close()
        }
        drawPath(path = heart, color = tint)
    }
}

/**
 * 几何中心严格对齐的绘本小圆锁矢量图标（用于未解锁贴纸徽章与家长中心入口）。
 */
@Composable
fun StorybookLockGlyph(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = (size.minDimension * 0.14f).coerceAtLeast(1.3f)
        drawArc(
            color = tint,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.29f, h * 0.16f),
            size = Size(w * 0.42f, h * 0.40f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.21f, h * 0.43f),
            size = Size(w * 0.58f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
        )
    }
}

/**
 * 几何中心严格对齐的圆润八分/十六分连音符矢量图标（替代基线下沉的 Unicode `♪` / `♫`）。
 */
@Composable
fun StorybookMusicNoteGlyph(
    tint: Color,
    beamed: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawCenteredMusicNote(tint = tint, beamed = beamed)
    }
}

/**
 * 遥控器键帽专用圆润几何矢量符号（彻底规避不同 Android TV 固件符号字体基线偏下及 `↩` 底部截断问题）。
 */
@Composable
internal fun RemoteKeyGlyphIcon(
    glyph: RemoteKeyGlyph,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        drawRemoteKeyGlyph(glyph = glyph, tint = tint)
    }
}

/**
 * 支持行内符号与文字严格垂直中线对齐的富文本组件：
 * - 当文本不含特殊控制符号时，零额外开销直通 `Text`；
 * - 当文本含 `▲ ▼ ◀ ▶ ▸ ● ↩ ↻ ⇄ ⚡ ⚙ 🔊 ★ ✓ ♪ ♫` 时，使用 [PlaceholderVerticalAlign.Center]
 *   将对应圆润 Canvas 矢量图标精确锚定在行高几何中线上。
 */
@Composable
fun StorybookSymbolText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight? = null,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    textAlign: TextAlign? = null,
    speakerTint: Color? = null
) {
    val resolvedFontSize = if (fontSize != TextUnit.Unspecified) fontSize else 16.sp
    val effectiveLineHeight = (resolvedFontSize.value * 1.18f).sp
    val mergedStyle = LocalTextStyle.current.merge(
        TvCenteredSingleLineStyle.copy(
            fontSize = resolvedFontSize,
            lineHeight = effectiveLineHeight,
            fontWeight = fontWeight
        )
    )

    val hasSpecialSymbol = remember(text) {
        text.containsAnyInlineSymbol()
    }
    if (!hasSpecialSymbol) {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            style = mergedStyle,
            maxLines = maxLines,
            overflow = overflow,
            textAlign = textAlign
        )
        return
    }

    val effectiveColor = if (color != Color.Unspecified) color else LocalTextStyle.current.color
    val resolvedSpeakerTint = speakerTint ?: if (
        (effectiveColor.red + effectiveColor.green + effectiveColor.blue) > 2.4f
    ) {
        effectiveColor
    } else {
        Color(0xFFE07A3C)
    }

    val (annotated, presentSymbols) = remember(text) {
        val used = linkedSetOf<String>()
        val built = buildAnnotatedString {
            var i = 0
            while (i < text.length) {
                val cp = Character.codePointAt(text, i)
                var step = Character.charCount(cp)
                if (isInlineSupportedCodePoint(cp)) {
                    val sym = text.substring(i, i + step)
                    // 吸收紧随其后的变体选择符（U+FE0E / U+FE0F），避免残留空白符
                    if (i + step < text.length) {
                        val nextCh = text[i + step]
                        if (nextCh == '\uFE0F' || nextCh == '\uFE0E') {
                            step += 1
                        }
                    }
                    used.add(sym)
                    appendInlineContent("sym_$cp", sym)
                } else {
                    if (step == 1) {
                        append(text[i])
                    } else {
                        append(text.substring(i, i + step))
                    }
                }
                i += step
            }
        }
        built to used
    }

    val inlineMap = remember(presentSymbols, effectiveColor, resolvedSpeakerTint) {
        presentSymbols.associate { sym ->
            val cp = Character.codePointAt(sym, 0)
            val id = "sym_$cp"
            val widthEm = when (sym) {
                "●", "▸" -> 0.66.em
                "▲", "▼", "◀", "▶" -> 0.80.em
                "🔊", "↩", "⇄", "♫" -> 1.02.em
                else -> 0.92.em
            }
            val heightEm = when (sym) {
                "●", "▸" -> 0.66.em
                "▲", "▼", "◀", "▶" -> 0.80.em
                else -> 0.96.em
            }
            id to InlineTextContent(
                placeholder = Placeholder(
                    width = widthEm,
                    height = heightEm,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                )
            ) {
                when (sym) {
                    "▲" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.UP, effectiveColor, Modifier.fillMaxSize())
                    "▼" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.DOWN, effectiveColor, Modifier.fillMaxSize())
                    "◀" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.LEFT, effectiveColor, Modifier.fillMaxSize())
                    "▶" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.RIGHT, effectiveColor, Modifier.fillMaxSize())
                    "▸" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.CHEVRON_RIGHT, effectiveColor, Modifier.fillMaxSize())
                    "●" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.DOT, effectiveColor, Modifier.fillMaxSize())
                    "↩" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.RETURN, effectiveColor, Modifier.fillMaxSize())
                    "↻" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.REPLAY, effectiveColor, Modifier.fillMaxSize())
                    "⇄" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.SWAP, effectiveColor, Modifier.fillMaxSize())
                    "⚡" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.BOLT, effectiveColor, Modifier.fillMaxSize())
                    "⚙" -> RemoteKeyGlyphIcon(RemoteKeyGlyph.GEAR, effectiveColor, Modifier.fillMaxSize())
                    "🔊" -> StorybookSpeakerWaveIcon(tint = resolvedSpeakerTint, modifier = Modifier.fillMaxSize())
                    "★" -> StorybookStarGlyph(tint = effectiveColor, modifier = Modifier.fillMaxSize())
                    "✓" -> StorybookCheckGlyph(tint = effectiveColor, modifier = Modifier.fillMaxSize())
                    "♪" -> StorybookMusicNoteGlyph(tint = effectiveColor, beamed = false, modifier = Modifier.fillMaxSize())
                    "♫" -> StorybookMusicNoteGlyph(tint = effectiveColor, beamed = true, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }

    Text(
        text = annotated,
        inlineContent = inlineMap,
        modifier = modifier,
        color = color,
        style = mergedStyle,
        maxLines = maxLines,
        overflow = overflow,
        textAlign = textAlign
    )
}

internal fun DrawScope.drawCenteredFivePointStar(tint: Color) {
    val cx = size.width * 0.50f
    // 五角星顶角高于底脚（cos(36°) ≈ 0.809），将圆心微下移至 0.525f 使上下视觉边界完全对称居中
    val cy = size.height * 0.525f
    val outer = size.minDimension * 0.43f
    val inner = outer * 0.46f
    val star = Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outer else inner
            val a = (-90.0 + i * 36.0) * PI / 180.0
            val x = cx + (r * cos(a)).toFloat()
            val y = cy + (r * sin(a)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
    drawPath(path = star, color = tint)
    drawPath(
        path = star,
        color = tint,
        style = Stroke(
            width = (size.minDimension * 0.06f).coerceAtLeast(0.8f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

internal fun DrawScope.drawCenteredCheckmark(tint: Color) {
    val w = size.width
    val h = size.height
    val strokeW = (size.minDimension * 0.17f).coerceAtLeast(1.5f)
    val check = Path().apply {
        moveTo(w * 0.21f, h * 0.52f)
        lineTo(w * 0.43f, h * 0.74f)
        lineTo(w * 0.80f, h * 0.28f)
    }
    drawPath(
        path = check,
        color = tint,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawCenteredMusicNote(tint: Color, beamed: Boolean) {
    val w = size.width
    val h = size.height
    val strokeW = (size.minDimension * 0.12f).coerceAtLeast(1.4f)
    if (!beamed) {
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.58f),
            size = Size(w * 0.34f, h * 0.26f)
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.50f, h * 0.70f),
            end = Offset(w * 0.50f, h * 0.18f),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        val flag = Path().apply {
            moveTo(w * 0.50f, h * 0.18f)
            quadraticTo(w * 0.82f, h * 0.24f, w * 0.76f, h * 0.46f)
        }
        drawPath(flag, color = tint, style = Stroke(width = strokeW, cap = StrokeCap.Round))
    } else {
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.10f, h * 0.62f),
            size = Size(w * 0.28f, h * 0.22f)
        )
        drawOval(
            color = tint,
            topLeft = Offset(w * 0.56f, h * 0.56f),
            size = Size(w * 0.28f, h * 0.22f)
        )
        drawLine(tint, Offset(w * 0.35f, h * 0.72f), Offset(w * 0.35f, h * 0.24f), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.81f, h * 0.66f), Offset(w * 0.81f, h * 0.18f), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(tint, Offset(w * 0.35f, h * 0.24f), Offset(w * 0.81f, h * 0.18f), strokeWidth = strokeW * 1.25f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawRemoteKeyGlyph(
    glyph: RemoteKeyGlyph,
    tint: Color
) {
    val w = size.width
    val h = size.height
    val minDim = size.minDimension
    val roundJoin = Stroke(
        width = (minDim * 0.12f).coerceAtLeast(1.2f),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )

    when (glyph) {
        RemoteKeyGlyph.UP -> {
            val tri = Path().apply {
                moveTo(w * 0.50f, h * 0.20f)
                lineTo(w * 0.17f, h * 0.76f)
                lineTo(w * 0.83f, h * 0.76f)
                close()
            }
            drawPath(tri, tint)
            drawPath(tri, tint, style = roundJoin)
        }
        RemoteKeyGlyph.DOWN -> {
            val tri = Path().apply {
                moveTo(w * 0.50f, h * 0.80f)
                lineTo(w * 0.17f, h * 0.24f)
                lineTo(w * 0.83f, h * 0.24f)
                close()
            }
            drawPath(tri, tint)
            drawPath(tri, tint, style = roundJoin)
        }
        RemoteKeyGlyph.LEFT -> {
            val tri = Path().apply {
                moveTo(w * 0.20f, h * 0.50f)
                lineTo(w * 0.76f, h * 0.17f)
                lineTo(w * 0.76f, h * 0.83f)
                close()
            }
            drawPath(tri, tint)
            drawPath(tri, tint, style = roundJoin)
        }
        RemoteKeyGlyph.RIGHT -> {
            val tri = Path().apply {
                moveTo(w * 0.80f, h * 0.50f)
                lineTo(w * 0.24f, h * 0.17f)
                lineTo(w * 0.24f, h * 0.83f)
                close()
            }
            drawPath(tri, tint)
            drawPath(tri, tint, style = roundJoin)
        }
        RemoteKeyGlyph.CHEVRON_RIGHT -> {
            val strokeW = (minDim * 0.17f).coerceAtLeast(1.4f)
            val chev = Path().apply {
                moveTo(w * 0.32f, h * 0.22f)
                lineTo(w * 0.68f, h * 0.50f)
                lineTo(w * 0.32f, h * 0.78f)
            }
            drawPath(chev, tint, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        RemoteKeyGlyph.DOT -> {
            drawCircle(
                color = tint,
                radius = minDim * 0.33f,
                center = Offset(w * 0.50f, h * 0.50f)
            )
        }
        RemoteKeyGlyph.RETURN -> {
            val strokeW = (minDim * 0.155f).coerceAtLeast(1.6f)
            val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            // 上方左指横杆 + 右侧圆弧掉头钩（整体上下范围 0.18..0.80，严格处于几何中线）
            val hook = Path().apply {
                moveTo(w * 0.22f, h * 0.38f)
                lineTo(w * 0.60f, h * 0.38f)
                cubicTo(w * 0.86f, h * 0.38f, w * 0.86f, h * 0.78f, w * 0.60f, h * 0.78f)
                lineTo(w * 0.34f, h * 0.78f)
            }
            val head = Path().apply {
                moveTo(w * 0.39f, h * 0.19f)
                lineTo(w * 0.19f, h * 0.38f)
                lineTo(w * 0.39f, h * 0.57f)
            }
            drawPath(hook, tint, style = stroke)
            drawPath(head, tint, style = stroke)
        }
        RemoteKeyGlyph.REPLAY -> {
            val strokeW = (minDim * 0.145f).coerceAtLeast(1.5f)
            drawArc(
                color = tint,
                startAngle = -55f,
                sweepAngle = 285f,
                useCenter = false,
                topLeft = Offset(w * 0.17f, h * 0.19f),
                size = Size(w * 0.66f, h * 0.66f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
            val head = Path().apply {
                moveTo(w * 0.57f, h * 0.13f)
                lineTo(w * 0.82f, h * 0.25f)
                lineTo(w * 0.63f, h * 0.42f)
            }
            drawPath(head, tint, style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        RemoteKeyGlyph.SWAP -> {
            val strokeW = (minDim * 0.135f).coerceAtLeast(1.4f)
            val stroke = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawLine(tint, Offset(w * 0.18f, h * 0.35f), Offset(w * 0.80f, h * 0.35f), strokeWidth = strokeW, cap = StrokeCap.Round)
            val rightHead = Path().apply {
                moveTo(w * 0.64f, h * 0.20f)
                lineTo(w * 0.82f, h * 0.35f)
                lineTo(w * 0.64f, h * 0.50f)
            }
            drawPath(rightHead, tint, style = stroke)

            drawLine(tint, Offset(w * 0.82f, h * 0.65f), Offset(w * 0.20f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
            val leftHead = Path().apply {
                moveTo(w * 0.36f, h * 0.50f)
                lineTo(w * 0.18f, h * 0.65f)
                lineTo(w * 0.36f, h * 0.80f)
            }
            drawPath(leftHead, tint, style = stroke)
        }
        RemoteKeyGlyph.BOLT -> {
            val bolt = Path().apply {
                moveTo(w * 0.57f, h * 0.12f)
                lineTo(w * 0.24f, h * 0.54f)
                lineTo(w * 0.49f, h * 0.54f)
                lineTo(w * 0.41f, h * 0.88f)
                lineTo(w * 0.76f, h * 0.44f)
                lineTo(w * 0.51f, h * 0.44f)
                close()
            }
            drawPath(bolt, tint)
        }
        RemoteKeyGlyph.GEAR -> {
            val c = Offset(w * 0.50f, h * 0.50f)
            val strokeW = (minDim * 0.14f).coerceAtLeast(1.4f)
            for (i in 0 until 8) {
                val a = (i * 45.0) * PI / 180.0
                val p1 = Offset(c.x + (minDim * 0.26f * cos(a)).toFloat(), c.y + (minDim * 0.26f * sin(a)).toFloat())
                val p2 = Offset(c.x + (minDim * 0.41f * cos(a)).toFloat(), c.y + (minDim * 0.41f * sin(a)).toFloat())
                drawLine(tint, p1, p2, strokeWidth = strokeW, cap = StrokeCap.Round)
            }
            drawCircle(tint, radius = minDim * 0.25f, center = c, style = Stroke(width = strokeW))
        }
    }
}
