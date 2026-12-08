package com.example.tvgame.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.tts.TtsVoicePackDownloader
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.ui.components.LittleBearAvatar
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

sealed interface VoicePackOverlayState {
    data object Hidden : VoicePackOverlayState
    data class OfferDownload(val language: AppLanguage) : VoicePackOverlayState
    data class Downloading(val language: AppLanguage, val percent: Int) : VoicePackOverlayState
    data class Failed(val language: AppLanguage, val message: String) : VoicePackOverlayState
}

@Composable
fun VoicePackDownloadOverlay(
    state: VoicePackOverlayState,
    downloader: TtsVoicePackDownloader,
    audioManager: KidsAudioManager,
    uiLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onLanguageApplied: (AppLanguage) -> Unit,
    onStateChange: (VoicePackOverlayState) -> Unit,
    /** When set (e.g. first-launch onboarding), skip/download success completes here without re-applying language. */
    onPackFlowComplete: (() -> Unit)? = null
) {
    fun completePackFlow(language: AppLanguage) {
        if (onPackFlowComplete != null) {
            onPackFlowComplete()
        } else {
            onLanguageApplied(language)
        }
        onDismiss()
    }

    if (state is VoicePackOverlayState.Hidden) return

    val strings = remember(uiLanguage) { voicePackUiStrings(uiLanguage) }
    val scope = rememberCoroutineScope()
    val primaryFocus = remember { FocusRequester() }

    LaunchedEffect(state) {
        delay(80L)
        runCatching { primaryFocus.requestFocus() }
    }

    BackHandler {
        when (state) {
            is VoicePackOverlayState.Downloading -> Unit
            else -> {
                if (state is VoicePackOverlayState.OfferDownload) {
                    completePackFlow(state.language)
                } else if (state is VoicePackOverlayState.Failed) {
                    completePackFlow(state.language)
                } else {
                    onDismiss()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(34.dp),
            color = CreamCard,
            modifier = Modifier
                .width(520.dp)
                .border(4.dp, IslandHomeMain, RoundedCornerShape(34.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LittleBearAvatar(modifier = Modifier.padding(bottom = 8.dp))

                when (val s = state) {
                    is VoicePackOverlayState.OfferDownload -> {
                        val sizeMb = downloader.formatPackSize(s.language)
                        Text(
                            text = strings.offerTitle,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.offerBody(s.language.nativeName, sizeMb),
                            fontSize = 17.sp,
                            color = TextWarmMuted,
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = strings.offerHint,
                            fontSize = 14.sp,
                            color = TextWarmMuted.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(26.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            ToyActionButton(
                                text = strings.btnDownload,
                                containerColor = IslandHomeMain,
                                onFocused = { audioManager.playFocusTick() },
                                onClick = {
                                    audioManager.playSuccessChime()
                                    onStateChange(VoicePackOverlayState.Downloading(s.language, 0))
                                    scope.launch {
                                        val result = downloader.download(s.language) { pct ->
                                            scope.launch(Dispatchers.Main.immediate) {
                                                onStateChange(
                                                    VoicePackOverlayState.Downloading(s.language, pct)
                                                )
                                            }
                                        }
                                        result.fold(
                                            onSuccess = {
                                                completePackFlow(s.language)
                                            },
                                            onFailure = { e ->
                                                onStateChange(
                                                    VoicePackOverlayState.Failed(
                                                        s.language,
                                                        e.message ?: strings.errGeneric
                                                    )
                                                )
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .focusRequester(primaryFocus)
                                    .width(200.dp)
                                    .height(58.dp)
                            )
                            ToyActionButton(
                                text = strings.btnSkip,
                                containerColor = Color(0xFF7A9E8A),
                                onFocused = { audioManager.playFocusTick() },
                                onClick = {
                                    audioManager.playFocusTick()
                                    completePackFlow(s.language)
                                },
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(58.dp)
                            )
                        }
                    }

                    is VoicePackOverlayState.Downloading -> {
                        Text(
                            text = strings.downloadingTitle,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = strings.downloadingBody(s.language.nativeName),
                            fontSize = 17.sp,
                            color = TextWarmMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                        LinearProgressIndicator(
                            progress = { (s.percent.coerceIn(0, 100)) / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp),
                            color = IslandHomeMain,
                            trackColor = Color(0xFFE0E8E2)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${s.percent}%",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = IslandHomeMain
                        )
                    }

                    is VoicePackOverlayState.Failed -> {
                        Text(
                            text = strings.failedTitle,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = s.message,
                            fontSize = 16.sp,
                            color = TextWarmMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            ToyActionButton(
                                text = strings.btnRetry,
                                containerColor = IslandHomeMain,
                                onFocused = { audioManager.playFocusTick() },
                                onClick = {
                                    onStateChange(VoicePackOverlayState.Downloading(s.language, 0))
                                    scope.launch {
                                        val result = downloader.download(s.language) { pct ->
                                            scope.launch(Dispatchers.Main.immediate) {
                                                onStateChange(
                                                    VoicePackOverlayState.Downloading(s.language, pct)
                                                )
                                            }
                                        }
                                        result.fold(
                                            onSuccess = {
                                                completePackFlow(s.language)
                                            },
                                            onFailure = { e ->
                                                onStateChange(
                                                    VoicePackOverlayState.Failed(
                                                        s.language,
                                                        e.message ?: strings.errGeneric
                                                    )
                                                )
                                            }
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .focusRequester(primaryFocus)
                                    .width(190.dp)
                                    .height(58.dp)
                            )
                            ToyActionButton(
                                text = strings.btnSkip,
                                containerColor = Color(0xFF7A9E8A),
                                onFocused = { audioManager.playFocusTick() },
                                onClick = {
                                    onLanguageApplied(s.language)
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .width(180.dp)
                                    .height(58.dp)
                            )
                        }
                    }

                    VoicePackOverlayState.Hidden -> Unit
                }
            }
        }
    }
}

private data class VoicePackUiStrings(
    val offerTitle: String,
    val offerBody: (String, String?) -> String,
    val offerHint: String,
    val btnDownload: String,
    val btnSkip: String,
    val downloadingTitle: String,
    val downloadingBody: (String) -> String,
    val failedTitle: String,
    val btnRetry: String,
    val errGeneric: String
)

private fun voicePackUiStrings(lang: AppLanguage): VoicePackUiStrings {
    val isZh = lang == AppLanguage.ZH || lang == AppLanguage.ZH_TW
    return if (isZh) {
        VoicePackUiStrings(
            offerTitle = "下载语音包？",
            offerBody = { name, size ->
                if (size != null) {
                    "切换到$name 时，可以下载更自然的朗读语音（约 $size），需要 Wi‑Fi。"
                } else {
                    "切换到$name 时，可以下载更自然的朗读语音，需要 Wi‑Fi。"
                }
            },
            offerHint = "固定欢迎语已内置；语音包主要帮助读题目和选项。",
            btnDownload = "下载",
            btnSkip = "暂不下载",
            downloadingTitle = "正在下载语音包…",
            downloadingBody = { name -> "请稍等，正在为 $name 准备语音…" },
            failedTitle = "下载没成功",
            btnRetry = "重试",
            errGeneric = "网络或文件校验失败，请稍后再试。"
        )
    } else {
        VoicePackUiStrings(
            offerTitle = "Download voice pack?",
            offerBody = { name, size ->
                if (size != null) {
                    "For $name, download natural read-aloud voices (~$size) over Wi‑Fi."
                } else {
                    "For $name, download natural read-aloud voices over Wi‑Fi."
                }
            },
            offerHint = "Short welcome lines are already built in; packs help read questions.",
            btnDownload = "Download",
            btnSkip = "Not now",
            downloadingTitle = "Downloading voice pack…",
            downloadingBody = { name -> "Please wait — preparing voices for $name…" },
            failedTitle = "Download failed",
            btnRetry = "Retry",
            errGeneric = "Network or file check failed. Try again later."
        )
    }
}