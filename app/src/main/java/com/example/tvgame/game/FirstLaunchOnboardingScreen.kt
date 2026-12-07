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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.tts.TtsVoicePackDownloader
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.plugin.formatAgeRange
import com.example.tvgame.ui.components.LittleBearAvatar
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

private enum class OnboardingStep {
    LANGUAGE,
    AGE,
    VOICE_PACK
}

/**
 * First-time setup: pick interface language, then child age (2–6), then optional voice-pack download.
 */
@Composable
fun FirstLaunchOnboardingScreen(
    audioManager: KidsAudioManager,
    onFinished: (AppLanguage, Int) -> Unit
) {
    var step by remember { mutableStateOf(OnboardingStep.LANGUAGE) }
    var selectedLanguage by remember { mutableStateOf(AppLanguage.fromCode(null)) }
    var selectedAge by remember { mutableIntStateOf(4) }
    var voiceOverlay by remember { mutableStateOf<VoicePackOverlayState>(VoicePackOverlayState.Hidden) }

    val context = LocalContext.current
    val voiceDownloader = remember { TtsVoicePackDownloader(context) }
    val uiStrings = remember(selectedLanguage) { onboardingStrings(selectedLanguage) }
    val langFocusRequesters = remember {
        List(AppLanguage.entries.size) { FocusRequester() }
    }
    val ageFocusRequesters = remember { List(5) { FocusRequester() } }
    val continueLangFocus = remember { FocusRequester() }
    val startFocus = remember { FocusRequester() }

    LaunchedEffect(step) {
        delay(100L)
        when (step) {
            OnboardingStep.LANGUAGE -> {
                val idx = AppLanguage.entries.indexOf(selectedLanguage).coerceAtLeast(0)
                runCatching { langFocusRequesters[idx].requestFocus() }
            }
            OnboardingStep.AGE -> {
                audioManager.setLanguage(selectedLanguage)
                val ageIdx = (selectedAge - 2).coerceIn(0, 4)
                runCatching { ageFocusRequesters[ageIdx].requestFocus() }
            }
            else -> Unit
        }
    }

    BackHandler(enabled = step == OnboardingStep.AGE) {
        step = OnboardingStep.LANGUAGE
    }

    fun finishOnboarding() {
        onFinished(selectedLanguage, selectedAge)
    }

    fun tryFinishAfterAge() {
        if (voiceDownloader.needsDownload(selectedLanguage)) {
            voiceOverlay = VoicePackOverlayState.OfferDownload(selectedLanguage)
        } else {
            finishOnboarding()
        }
    }

    StorybookTvScaffold {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 48.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    LittleBearAvatar(modifier = Modifier.padding(bottom = 8.dp))
                    Text(
                        text = when (step) {
                            OnboardingStep.LANGUAGE -> uiStrings.titleLanguage
                            OnboardingStep.AGE -> uiStrings.titleAge
                            else -> uiStrings.titleAge
                        },
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWarmDark,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when (step) {
                            OnboardingStep.LANGUAGE -> uiStrings.subLanguage
                            OnboardingStep.AGE -> uiStrings.subAge
                            else -> ""
                        },
                        fontSize = 17.sp,
                        color = TextWarmMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    when (step) {
                        OnboardingStep.LANGUAGE -> {
                            Surface(
                                color = CreamCard,
                                shape = RoundedCornerShape(28.dp),
                                shadowElevation = 8.dp,
                                modifier = Modifier
                                    .width(320.dp)
                                    .heightIn(max = 360.dp)
                                    .border(4.dp, FocusRingGold, RoundedCornerShape(28.dp))
                            ) {
                                LazyColumn(
                                    contentPadding = PaddingValues(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(AppLanguage.entries, key = { _, l -> l.code }) { idx, item ->
                                        val selected = item == selectedLanguage
                                        ToyFocusCard(
                                            modifier = Modifier
                                                .focusRequester(langFocusRequesters[idx])
                                                .fillMaxWidth()
                                                .height(50.dp),
                                            baseColor = if (selected) Color(0xFFE6F7EE) else Color(0xFFF6F0E4),
                                            depthColor = CreamBorder,
                                            cornerRadius = 16.dp,
                                            selectedRingColor = if (selected) IslandHomeMain else null,
                                            onFocused = { audioManager.playFocusTick() },
                                            onSelected = {
                                                audioManager.playSuccessChime()
                                                if (item == selectedLanguage) {
                                                    step = OnboardingStep.AGE
                                                } else {
                                                    selectedLanguage = item
                                                }
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = item.nativeName,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) IslandHomeMain else TextWarmDark
                                                )
                                                if (selected) Text("✓", fontSize = 17.sp, color = IslandHomeMain)
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(22.dp))
                            ToyActionButton(
                                text = onboardingStrings(selectedLanguage).btnNext,
                                containerColor = IslandHomeMain,
                                onFocused = { audioManager.playFocusTick() },
                                onClick = {
                                    step = OnboardingStep.AGE
                                },
                                modifier = Modifier
                                    .focusRequester(continueLangFocus)
                                    .width(240.dp)
                                    .height(58.dp)
                            )
                        }

                        OnboardingStep.AGE -> {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                (2..6).forEachIndexed { idx, age ->
                                    val selected = age == selectedAge
                                    ToyFocusCard(
                                        modifier = Modifier
                                            .focusRequester(ageFocusRequesters[idx])
                                            .width(88.dp)
                                            .height(88.dp),
                                        baseColor = if (selected) IslandHomeMain else CreamCard,
                                        depthColor = CreamBorder,
                                        cornerRadius = 22.dp,
                                        selectedRingColor = if (selected) Color.White else null,
                                        onFocused = { audioManager.playFocusTick() },
                                        onSelected = {
                                            audioManager.playSuccessChime()
                                            if (age == selectedAge) {
                                                tryFinishAfterAge()
                                            } else {
                                                selectedAge = age
                                            }
                                        }
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$age",
                                                fontSize = 32.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color.White else TextWarmDark
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = DailyCurriculum.tierForAge(selectedAge).parentSummary.get(selectedLanguage),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = IslandHomeMain,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                            ToyActionButton(
                                text = uiStrings.btnStart,
                                containerColor = IslandHomeMain,
                                onFocused = { audioManager.playFocusTick() },
                                onClick = { tryFinishAfterAge() },
                                modifier = Modifier
                                    .focusRequester(startFocus)
                                    .width(260.dp)
                                    .height(58.dp)
                            )
                        }

                        OnboardingStep.VOICE_PACK -> Unit
                    }
                }

                if (step == OnboardingStep.LANGUAGE) {
                    RemoteGuideBar(
                        hints = listOf(
                            uiStrings.guideLanguageMove,
                            uiStrings.guideLanguageOk
                        )
                    )
                } else if (step == OnboardingStep.AGE) {
                    RemoteGuideBar(
                        hints = listOf(
                            uiStrings.guideAge,
                            uiStrings.guideAgeBack
                        )
                    )
                }
            }

            VoicePackDownloadOverlay(
                state = voiceOverlay,
                downloader = voiceDownloader,
                audioManager = audioManager,
                uiLanguage = selectedLanguage,
                onDismiss = { voiceOverlay = VoicePackOverlayState.Hidden },
                onLanguageApplied = { },
                onStateChange = { voiceOverlay = it },
                onPackFlowComplete = { finishOnboarding() }
            )
        }
    }
}

private data class OnboardingStrings(
    val titleLanguage: String,
    val subLanguage: String,
    val titleAge: String,
    val subAge: String,
    val ageHint: (String) -> String,
    val btnNext: String,
    val btnStart: String,
    val btnBackLang: String,
    val guideLanguageMove: String,
    val guideLanguageOk: String,
    val guideAge: String,
    val guideAgeBack: String
)

private fun onboardingStrings(lang: AppLanguage): OnboardingStrings {
    val zh = lang == AppLanguage.ZH || lang == AppLanguage.ZH_TW
    return if (zh) {
        OnboardingStrings(
            titleLanguage = "先选一种语言吧",
            subLanguage = "已按电视系统预选一项；▲▼ 换语言，OK 选中，再按 OK 或移到下方「下一步」",
            titleAge = "宝宝几岁了？",
            subAge = "我们会标出推荐年龄和相对难易（偏难、偏易也能玩）；选好后可能提示下载语音包",
            ageHint = { range -> "适合 $range 岁的内容" },
            btnNext = "下一步",
            btnStart = "开始探险",
            btnBackLang = "返回改语言",
            guideLanguageMove = "▲▼ 移动选择语言",
            guideLanguageOk = "OK 选中 · 再按 OK 或点「下一步」",
            guideAge = "◀ ▶ 选年龄 · OK 选中",
            guideAgeBack = "↩ 返回改语言"
        )
    } else {
        OnboardingStrings(
            titleLanguage = "Choose a language",
            subLanguage = "We pre-selected from your TV; ▲▼ to move, OK to pick, OK again or «Next» below",
            titleAge = "How old is your child?",
            subAge = "We label recommended ages and relative difficulty — harder or easier levels are still playable; a voice download may appear next",
            ageHint = { range -> "Great for ages $range" },
            btnNext = "Next",
            btnStart = "Start adventure",
            btnBackLang = "Change language",
            guideLanguageMove = "▲▼ Move to a language",
            guideLanguageOk = "OK select · OK again or «Next»",
            guideAge = "◀ ▶ Pick age · OK select",
            guideAgeBack = "↩ Change language"
        )
    }
}
