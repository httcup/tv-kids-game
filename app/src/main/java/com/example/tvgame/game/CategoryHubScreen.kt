package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.plugin.GameCategory
import com.example.tvgame.plugin.MiniGamePlugin
import com.example.tvgame.ui.components.FloatingJoyBox
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.RotatingSunburst
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

/**
 * 通用类别选关页：绘本主题渐变卡片 + 聚焦光环与角色弹跳动效
 */
@Composable
fun CategoryHubScreen(
    category: GameCategory,
    plugins: List<MiniGamePlugin>,
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onSelectPlugin: (MiniGamePlugin) -> Unit,
    onBackToHome: () -> Unit
) {
    val lang = progress.language
    val strings = AppStringsProvider.get(lang)
    val firstFocus = remember(category.id) { FocusRequester() }

    BackHandler {
        audioManager.speak(strings.backToHomeVoice)
        onBackToHome()
    }

    LaunchedEffect(category.id, lang) {
        audioManager.speak(strings.categoryPickPrompt(category.title.get(lang)), category.voiceCue)
        delay(120L)
        runCatching { firstFocus.requestFocus() }
    }

    val unlockedCount = plugins.count { it.rewardSticker in progress.unlockedStickers }

    StorybookTvScaffold {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            KidsLevelTopBar(
                islandTitle = category.title.get(lang),
                accentColor = category.accentColor,
                earnedStars = unlockedCount,
                totalStars = plugins.size.coerceAtLeast(1)
            )

            MascotPromptBubble(
                title = strings.categoryPickPrompt(category.title.get(lang)),
                subtitle = strings.categoryPickSub,
                accentColor = category.accentColor
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(plugins, key = { _, p -> p.id }) { idx, plugin ->
                    val completed = plugin.rewardSticker in progress.unlockedStickers
                    ToyFocusCard(
                        modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                            .width(304.dp)
                            .height(266.dp),
                        baseColor = CreamCard,
                        depthColor = category.depthColor.copy(alpha = 0.55f),
                        cornerRadius = 36.dp,
                        focusedScale = 1.10f,
                        onFocused = {
                            audioManager.playFocusTick()
                            audioManager.speak(plugin.title.get(lang))
                        },
                        onSelected = { onSelectPlugin(plugin) }
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            category.accentColor.copy(alpha = if (isFocused) 0.25f else 0.14f),
                                            CreamCard
                                        )
                                    )
                                )
                        ) {
                            if (isFocused) {
                                RotatingSunburst(
                                    color = category.accentColor.copy(alpha = 0.4f),
                                    modifier = Modifier
                                        .size(168.dp)
                                        .align(Alignment.TopCenter)
                                        .padding(top = 18.dp)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = plugin.ageBadge(lang),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CreamCard.copy(alpha = 0.92f))
                                        .border(1.5.dp, category.accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                                Text(
                                    text = plugin.languageBadge(),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextWarmMuted,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CreamCard.copy(alpha = 0.85f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            if (completed) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(14.dp)
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(StarGold)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "★", fontSize = 18.sp, color = Color.White)
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 38.dp, bottom = 14.dp, start = 14.dp, end = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                FloatingJoyBox(
                                    active = isFocused,
                                    modifier = Modifier.size(116.dp)
                                ) {
                                    plugin.Icon(modifier = Modifier.size(110.dp))
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(22.dp))
                                        .background(if (isFocused) category.accentColor else category.accentColor.copy(alpha = 0.14f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = plugin.title.get(lang),
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isFocused) Color.White else TextWarmDark
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = plugin.subtitle.get(lang),
                                        fontSize = 14.sp,
                                        color = if (isFocused) Color.White.copy(alpha = 0.92f) else TextWarmMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            RemoteGuideBar(hints = listOf("◀ ▶ ${strings.categoryPickSub}", "↩ ${strings.btnBackHome}"))
        }
    }
}
