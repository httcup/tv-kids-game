package com.example.tvgame.ui.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.R
import com.example.tvgame.ui.components.StorybookSymbolText
import com.example.tvgame.ui.theme.AdaptiveStorybookViewport
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.TextWarmDark

@Composable
fun AppLaunchSplash(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "splashFade"
    )
    val zoom by animateFloatAsState(
        targetValue = if (visible) 1.0f else 1.04f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "splashZoom"
    )
    if (!visible && alpha <= 0.01f) return

    val splashFocus = remember { FocusRequester() }
    LaunchedEffect(visible) {
        if (visible) {
            runCatching { splashFocus.requestFocus() }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .alpha(alpha)
            .background(Color(0xFFD8EDE4))
            .focusRequester(splashFocus)
            .focusable(enabled = visible)
            .onPreviewKeyEvent { visible }
    ) {
        Image(
            painter = painterResource(R.drawable.splash_magic_forest),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = zoom
                    scaleY = zoom
                }
        )

        // 底部柔和暖雾衬托绘本标题铭牌
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1.0f to Color(0xFF1F3B2C).copy(alpha = 0.28f)
                        )
                    )
                )
        )

        AdaptiveStorybookViewport {
            Surface(
                color = CreamCard.copy(alpha = 0.94f),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
                    .border(3.dp, FocusRingGold, RoundedCornerShape(28.dp))
            ) {
                StorybookSymbolText(
                    text = "★  魔法森林 · Magic Forest  ★",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWarmDark,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 9.dp)
                )
            }
        }
    }
}
