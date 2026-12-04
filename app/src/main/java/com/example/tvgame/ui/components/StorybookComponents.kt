package com.example.tvgame.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingBright
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.HillBack
import com.example.tvgame.ui.theme.HillFar
import com.example.tvgame.ui.theme.HillFront
import com.example.tvgame.ui.theme.OutlineWarm
import com.example.tvgame.ui.theme.SkyBottom
import com.example.tvgame.ui.theme.SkyMid
import com.example.tvgame.ui.theme.SkyTop
import com.example.tvgame.ui.theme.StarEmpty
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.SunGlow
import com.example.tvgame.ui.theme.SunYellow
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DPAD_THROTTLE_MS = 200L

@Composable
fun StorybookTvScaffold(
    skyTopColor: Color = SkyTop,
    skyBottomColor: Color = SkyBottom,
    content: @Composable BoxScope.() -> Unit
) {
    var lastDpadTime by remember { mutableLongStateOf(0L) }
    val infinite = rememberInfiniteTransition(label = "living_storybook")

    val cloudDriftSlow by infinite.animateFloat(
        initialValue = -26f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(tween(7200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cloud_slow"
    )
    val cloudDriftFast by infinite.animateFloat(
        initialValue = 20f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(tween(5400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cloud_fast"
    )
    val sunSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart),
        label = "sun_spin"
    )
    val sparklePulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sparkle_pulse"
    )
    val treeSway by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tree_sway"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to skyTopColor,
                        0.45f to SkyMid,
                        1.0f to skyBottomColor
                    )
                )
            )
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown &&
                    (keyEvent.key == Key.DirectionLeft ||
                        keyEvent.key == Key.DirectionRight ||
                        keyEvent.key == Key.DirectionUp ||
                        keyEvent.key == Key.DirectionDown)
                ) {
                    val now = System.currentTimeMillis()
                    if (now - lastDpadTime < DPAD_THROTTLE_MS) return@onPreviewKeyEvent true
                    lastDpadTime = now
                }
                false
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val sunCenter = Offset(w * 0.90f, h * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SunGlow, Color.Transparent),
                    center = sunCenter,
                    radius = 128f
                ),
                radius = 128f,
                center = sunCenter
            )
            rotate(degrees = sunSpin, pivot = sunCenter) {
                for (i in 0 until 12) {
                    val angle = (i * 30.0) * PI / 180.0
                    val start = Offset(
                        sunCenter.x + (54f * cos(angle)).toFloat(),
                        sunCenter.y + (54f * sin(angle)).toFloat()
                    )
                    val end = Offset(
                        sunCenter.x + (72f * cos(angle)).toFloat(),
                        sunCenter.y + (72f * sin(angle)).toFloat()
                    )
                    drawLine(
                        color = SunYellow.copy(alpha = 0.78f),
                        start = start,
                        end = end,
                        strokeWidth = 7f,
                        cap = StrokeCap.Round
                    )
                }
            }
            drawClaySphere(sunCenter, 44f, SunYellow, lightOffset = Offset(-14f, -16f))

            drawStoryCloud(Offset(w * 0.15f + cloudDriftSlow, h * 0.14f), 1.15f)
            drawStoryCloud(Offset(w * 0.56f + cloudDriftFast, h * 0.10f), 0.85f)
            drawStoryCloud(Offset(w * 0.76f + cloudDriftSlow * 0.6f, h * 0.22f), 0.65f)

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xFF4A6B55).copy(alpha = 0.06f)),
                    startY = h * 0.55f,
                    endY = h
                ),
                topLeft = Offset.Zero,
                size = Size(w, h)
            )

            listOf(
                Offset(w * 0.28f, h * 0.25f + cloudDriftFast * 0.3f),
                Offset(w * 0.44f, h * 0.19f - cloudDriftSlow * 0.2f),
                Offset(w * 0.68f, h * 0.30f + cloudDriftSlow * 0.25f),
                Offset(w * 0.12f, h * 0.36f - cloudDriftFast * 0.2f)
            ).forEach { pos ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.65f * sparklePulse),
                    radius = 5.5f * sparklePulse,
                    center = pos
                )
            }

            val farHill = Path().apply {
                moveTo(0f, h * 0.78f)
                quadraticTo(w * 0.22f, h * 0.66f, w * 0.48f, h * 0.76f)
                quadraticTo(w * 0.76f, h * 0.86f, w, h * 0.70f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawHillWithPaperDepth(farHill, HillFar, Color(0xFF9EC9A8))

            val midHill = Path().apply {
                moveTo(0f, h * 0.84f)
                quadraticTo(w * 0.30f, h * 0.73f, w * 0.60f, h * 0.83f)
                quadraticTo(w * 0.84f, h * 0.90f, w, h * 0.79f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawHillWithPaperDepth(midHill, HillBack, Color(0xFF7FB893))

            drawLollipopTree(Offset(w * 0.055f, h * 0.80f), 1.0f, treeSway, Color(0xFF76C296))
            drawLollipopTree(Offset(w * 0.945f, h * 0.78f), 1.08f, -treeSway, Color(0xFF6BB78C))

            val frontHill = Path().apply {
                moveTo(0f, h * 0.90f)
                quadraticTo(w * 0.34f, h * 0.81f, w * 0.68f, h * 0.90f)
                quadraticTo(w * 0.88f, h * 0.95f, w, h * 0.87f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawHillWithPaperDepth(
                frontHill,
                HillFront,
                Color(0xFF5FA878)
            )

            listOf(
                Triple(w * 0.09f, h * 0.93f, Color(0xFFFFB3C6)),
                Triple(w * 0.22f, h * 0.90f, Color(0xFFFFE066)),
                Triple(w * 0.38f, h * 0.94f, Color(0xFFFFFFFF)),
                Triple(w * 0.78f, h * 0.92f, Color(0xFFFFB3C6)),
                Triple(w * 0.90f, h * 0.90f, Color(0xFFFFE066))
            ).forEach { (fx, fy, petal) ->
                drawCircle(color = petal, radius = 8f, center = Offset(fx, fy))
                drawCircle(color = SunYellow, radius = 3.5f, center = Offset(fx, fy))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 48.dp, vertical = 26.dp),
            content = content
        )
    }
}

private fun DrawScope.drawStoryCloud(center: Offset, scale: Float) {
    drawPictureBookGroundShadow(center.x, center.y + 28f * scale, 72f * scale, 16f * scale, alpha = 0.1f)
    drawPictureBookCloudPuff(center, scale)
}

private fun DrawScope.drawLollipopTree(base: Offset, scale: Float, sway: Float, foliage: Color) {
    val trunkDark = Color(0xFF8B6342)
    val trunkLight = Color(0xFFC89A6A)
    val trunkTop = Offset(base.x + sway * 0.4f, base.y - 46f * scale)
    drawRoundRect(
        brush = Brush.linearGradient(
            listOf(trunkLight, trunkDark),
            start = Offset(base.x - 4f, base.y),
            end = Offset(base.x + 4f, base.y)
        ),
        topLeft = Offset(base.x - 5f * scale, base.y - 48f * scale),
        size = Size(10f * scale, 50f * scale),
        cornerRadius = CornerRadius(5f * scale, 5f * scale)
    )
    val crownCenter = Offset(base.x + sway, base.y - 58f * scale)
    drawClaySphere(crownCenter + Offset(-10f * scale, 4f), 22f * scale, foliage)
    drawClaySphere(crownCenter + Offset(12f * scale, 6f), 20f * scale, lerp(foliage, Color(0xFF4A9A72), 0.15f))
    drawClaySphere(crownCenter + Offset(0f, -10f * scale), 24f * scale, lerp(foliage, Color.White, 0.12f))
}

/**
 * 立体绘本积木质感卡片（无错位光晕、无遮挡顶条，聚焦时柔和上浮与金色呼吸边框）
 */
@Composable
fun ToyFocusCard(
    modifier: Modifier = Modifier,
    baseColor: Color = CreamCard,
    depthColor: Color = CreamBorder,
    cornerRadius: Dp = 32.dp,
    focusedScale: Float = 1.09f,
    selectedRingColor: Color? = null,
    onFocused: () -> Unit = {},
    onSelected: () -> Unit,
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "toy_card_scale"
    )
    val liftY by animateDpAsState(
        targetValue = if (isFocused) (-5).dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "toy_card_lift"
    )

    val pulseTransition = rememberInfiniteTransition(label = "focus_halo_pulse")
    val haloAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "halo_alpha"
    )

    Box(
        modifier = modifier
            .offset(y = liftY)
            .scale(scale)
            .onFocusChanged { state ->
                val newlyFocused = state.isFocused && !isFocused
                isFocused = state.isFocused
                if (newlyFocused) onFocused()
            }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyUp &&
                    (keyEvent.key == Key.DirectionCenter ||
                        keyEvent.key == Key.Enter ||
                        keyEvent.key == Key.NumPadEnter)
                ) {
                    onSelected()
                    true
                } else {
                    false
                }
            }
            .focusable()
            .clickable { onSelected() }
    ) {
        // 积木 3D 底部厚度与对称柔和光影
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 7.dp)
                .shadow(
                    elevation = if (isFocused) 20.dp else 6.dp,
                    shape = RoundedCornerShape(cornerRadius),
                    ambientColor = if (isFocused) FocusRingGold else Color.Black,
                    spotColor = if (isFocused) FocusRingGold else Color.Black
                )
                .clip(RoundedCornerShape(cornerRadius))
                .background(depthColor)
        )

        // 卡片本体
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = 7.dp)
                .clip(RoundedCornerShape(cornerRadius))
                .background(baseColor)
                .border(
                    width = if (isFocused || selectedRingColor != null) 4.5.dp else 1.5.dp,
                    color = when {
                        selectedRingColor != null -> selectedRingColor
                        isFocused -> FocusRingGold.copy(alpha = 0.65f + 0.35f * haloAlpha)
                        else -> depthColor.copy(alpha = 0.45f)
                    },
                    shape = RoundedCornerShape(cornerRadius)
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawPaperSheenStrip(cornerRadius = cornerRadius.toPx())
            }
            content(isFocused)
        }
    }
}

@Composable
fun FloatingJoyBox(
    active: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "joy_bob")
    val bobY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob_y"
    )
    Box(
        modifier = modifier.offset(y = if (active) bobY.dp else 0.dp),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
fun RotatingSunburst(
    color: Color = FocusRingBright,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "sunburst")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "burst_angle"
    )
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension / 2f
        rotate(angle, pivot = c) {
            for (i in 0 until 10) {
                val a1 = (i * 36.0) * PI / 180.0
                val a2 = (i * 36.0 + 16.0) * PI / 180.0
                val path = Path().apply {
                    moveTo(c.x, c.y)
                    lineTo(c.x + (r * cos(a1)).toFloat(), c.y + (r * sin(a1)).toFloat())
                    lineTo(c.x + (r * cos(a2)).toFloat(), c.y + (r * sin(a2)).toFloat())
                    close()
                }
                drawPath(path, color = color.copy(alpha = 0.38f))
            }
        }
    }
}

@Composable
fun KidsLevelTopBar(
    islandTitle: String,
    accentColor: Color,
    earnedStars: Int,
    totalStars: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 5.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .border(3.dp, accentColor.copy(alpha = 0.65f), RoundedCornerShape(28.dp))
                    .padding(horizontal = 22.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = islandTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWarmDark
                )
            }
        }

        Surface(
            color = CreamCard.copy(alpha = 0.94f),
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 4.dp
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .border(2.dp, CreamBorder, RoundedCornerShape(28.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                repeat(totalStars) { idx ->
                    val filled = idx < earnedStars
                    val starScale by animateFloatAsState(
                        targetValue = if (filled) 1.18f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                        label = "star_pop"
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .scale(starScale)
                            .clip(CircleShape)
                            .background(if (filled) StarGold else StarEmpty),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "★",
                            fontSize = 23.sp,
                            color = if (filled) Color.White else Color(0xFFB5AA98)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MascotPromptBubble(
    title: String,
    subtitle: String,
    accentColor: Color,
    leadingContent: (@Composable () -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(36.dp),
        color = CreamCard,
        shadowElevation = 8.dp
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .border(4.dp, accentColor.copy(alpha = 0.85f), RoundedCornerShape(36.dp))
                .padding(horizontal = 28.dp, vertical = 14.dp)
        ) {
            if (leadingContent != null) {
                leadingContent()
            } else {
                LittleBearAvatar(modifier = Modifier.size(64.dp))
            }

            Column {
                Text(
                    text = title,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWarmDark
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWarmMuted
                )
            }
        }
    }
}

@Composable
fun LittleBearAvatar(modifier: Modifier = Modifier, cheer: Boolean = false) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val furLight = Color(0xFFE5AE75)
        val furDark = Color(0xFFB87642)
        val earInner = Color(0xFFFFD8BE)
        val muzzle = Color(0xFFFFF2E2)
        val cheek = Color(0xFFFF9EBB)
        val scarf = Color(0xFF6AB04C)

        drawOval(
            color = Color(0xFF5A3D2A).copy(alpha = 0.12f),
            topLeft = Offset(w * 0.22f, h * 0.88f),
            size = Size(w * 0.56f, h * 0.08f)
        )

        drawCircle(furDark, radius = w * 0.17f, center = Offset(w * 0.24f, h * 0.24f))
        drawCircle(earInner, radius = w * 0.09f, center = Offset(w * 0.24f, h * 0.24f))
        drawCircle(furDark, radius = w * 0.17f, center = Offset(w * 0.76f, h * 0.24f))
        drawCircle(earInner, radius = w * 0.09f, center = Offset(w * 0.76f, h * 0.24f))

        drawClaySphere(Offset(w * 0.5f, h * 0.55f), w * 0.38f, furLight)
        drawArc(
            color = scarf,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.28f, h * 0.52f),
            size = Size(w * 0.44f, h * 0.16f),
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
        )
        drawCircle(scarf.copy(alpha = 0.85f), radius = w * 0.055f, center = Offset(w * 0.62f, h * 0.58f))

        drawCircle(muzzle, radius = w * 0.165f, center = Offset(w * 0.5f, h * 0.64f))

        val eyeY = if (cheer) h * 0.47f else h * 0.49f
        val eyeOpen = if (cheer) w * 0.038f else w * 0.048f
        drawCircle(OutlineWarm, radius = eyeOpen, center = Offset(w * 0.37f, eyeY))
        drawCircle(OutlineWarm, radius = eyeOpen, center = Offset(w * 0.63f, eyeY))
        drawCircle(Color.White, radius = w * 0.018f, center = Offset(w * 0.355f, eyeY - h * 0.015f))
        drawCircle(Color.White, radius = w * 0.018f, center = Offset(w * 0.615f, eyeY - h * 0.015f))

        drawCircle(cheek.copy(alpha = 0.72f), radius = w * 0.065f, center = Offset(w * 0.27f, h * 0.59f))
        drawCircle(cheek.copy(alpha = 0.72f), radius = w * 0.065f, center = Offset(w * 0.73f, h * 0.59f))

        drawOval(OutlineWarm, topLeft = Offset(w * 0.44f, h * 0.55f), size = Size(w * 0.12f, h * 0.08f))
        if (cheer) {
            drawCircle(
                color = OutlineWarm,
                radius = w * 0.05f,
                center = Offset(w * 0.5f, h * 0.66f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
        } else {
            drawArc(
                color = OutlineWarm,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(w * 0.41f, h * 0.62f),
                size = Size(w * 0.18f, h * 0.11f),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun RemoteGuideBar(hints: List<String>) {
    Surface(
        color = CreamCard.copy(alpha = 0.88f),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 2.dp
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .border(1.5.dp, CreamBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 24.dp, vertical = 8.dp)
        ) {
            hints.forEach { hint ->
                Text(
                    text = hint,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWarmMuted
                )
            }
        }
    }
}
