package com.example.tvgame.game

import com.example.tvgame.ui.components.StorybookCheckGlyph
import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.focus.focusProperties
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
import com.example.tvgame.ui.components.LittleBearAvatar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.TouchBackPillButton
import com.example.tvgame.ui.components.ToyActionButton
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.LocalDeviceFormFactor
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

private enum class OnboardingStep {
    LANGUAGE,
    AGE,
    VOICE_PACK
}

/**
 * 首次启动向导：选择界面语言 → 选择宝宝年龄段（2–6岁，实时展示分班课程目标） → 按需离线语音包引导。
 */
@Composable
fun FirstLaunchOnboardingScreen(
    audioManager: KidsAudioManager,
    splashVisible: Boolean = false,
    onFinished: (AppLanguage, Int) -> Unit
) {
    var step by remember { mutableStateOf(OnboardingStep.LANGUAGE) }
    var selectedLanguage by remember { mutableStateOf(AppLanguage.fromCode(null)) }
    var selectedAge by remember { mutableIntStateOf(4) }
    var voiceOverlay by remember { mutableStateOf<VoicePackOverlayState>(VoicePackOverlayState.Hidden) }

    val context = LocalContext.current
    val formFactor = LocalDeviceFormFactor.current
    val voiceDownloader = remember { TtsVoicePackDownloader(context) }
    val uiStrings = remember(selectedLanguage, formFactor.isTouchDevice) {
        onboardingStrings(selectedLanguage, isTouchDevice = formFactor.isTouchDevice)
    }
    val langFocusRequesters = remember {
        List(AppLanguage.entries.size) { FocusRequester() }
    }
    val ageFocusRequesters = remember { List(5) { FocusRequester() } }
    val continueLangFocus = remember { FocusRequester() }
    val startFocus = remember { FocusRequester() }

    LaunchedEffect(step, splashVisible) {
        if (splashVisible) return@LaunchedEffect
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
        if (voiceDownloader.shouldOfferInteractivePrompt(selectedLanguage)) {
            voiceOverlay = VoicePackOverlayState.OfferDownload(selectedLanguage)
        } else {
            finishOnboarding()
        }
    }

    StorybookTvScaffold {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (formFactor.isTouchDevice && step == OnboardingStep.AGE) {
                        TouchBackPillButton(
                            accentColor = IslandHomeMain,
                            onBack = { step = OnboardingStep.LANGUAGE },
                            modifier = Modifier.align(Alignment.CenterStart)
                        )
                    }
                    Box(modifier = Modifier.align(Alignment.Center)) {
                        MascotPromptBubble(
                            title = when (step) {
                                OnboardingStep.LANGUAGE -> uiStrings.titleLanguage
                                OnboardingStep.AGE -> uiStrings.titleAge
                                else -> uiStrings.titleAge
                            },
                            subtitle = when (step) {
                                OnboardingStep.LANGUAGE -> uiStrings.subLanguage
                                OnboardingStep.AGE -> uiStrings.subAge
                                else -> null
                            },
                            accentColor = IslandHomeMain,
                            leadingContent = {
                                LittleBearAvatar(
                                    cheer = step == OnboardingStep.AGE,
                                    modifier = Modifier.size(58.dp)
                                )
                            }
                        )
                    }
                }

                when (step) {
                    OnboardingStep.LANGUAGE -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                color = CreamCard,
                                shape = RoundedCornerShape(28.dp),
                                shadowElevation = 8.dp,
                                modifier = Modifier
                                    .width(360.dp)
                                    .heightIn(max = 264.dp)
                                    .border(3.5.dp, FocusRingGold, RoundedCornerShape(28.dp))
                            ) {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    itemsIndexed(AppLanguage.entries, key = { _, l -> l.code }) { idx, item ->
                                        val selected = item == selectedLanguage
                                        ToyFocusCard(
                                            modifier = Modifier
                                                .focusRequester(langFocusRequesters[idx])
                                                .focusProperties { right = continueLangFocus }
                                                .fillMaxWidth()
                                                .height(48.dp),
                                            baseColor = if (selected) Color(0xFFE6F7EE) else Color(0xFFF6F0E4),
                                            depthColor = if (selected) IslandHomeMain.copy(alpha = 0.5f) else CreamBorder,
                                            cornerRadius = 16.dp,
                                            focusedScale = 1.04f,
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
                                                    .padding(horizontal = 16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${item.badgeLabel}  ·  ${item.nativeName}",
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (selected) IslandHomeMain else TextWarmDark
                                                )
                                                if (selected) {
                                                    StorybookCheckGlyph(
                                                        tint = IslandHomeMain,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            ToyActionButton(
                                text = onboardingStrings(selectedLanguage, formFactor.isTouchDevice).btnNext,
                                containerColor = IslandHomeMain,
                                onFocused = { audioManager.playFocusTick() },
                                onClick = { step = OnboardingStep.AGE },
                                modifier = Modifier
                                    .focusRequester(continueLangFocus)
                                    .focusProperties {
                                        val idx = AppLanguage.entries.indexOf(selectedLanguage).coerceAtLeast(0)
                                        up = langFocusRequesters[idx]
                                        left = langFocusRequesters[idx]
                                    }
                                    .width(248.dp)
                                    .height(56.dp)
                            )
                        }
                    }

                    OnboardingStep.AGE -> {
                        val selectedAgeFocus = ageFocusRequesters[(selectedAge - 2).coerceIn(0, 4)]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (2..6).forEachIndexed { idx, age ->
                                    val selected = age == selectedAge
                                    val tierShort = DailyCurriculum.tierForAge(age).shortBadge.get(selectedLanguage)
                                    ToyFocusCard(
                                        modifier = Modifier
                                            .focusRequester(ageFocusRequesters[idx])
                                            .focusProperties { down = startFocus }
                                            .width(116.dp)
                                            .height(114.dp),
                                        baseColor = if (selected) IslandHomeMain else CreamCard,
                                        depthColor = if (selected) FocusRingGold else CreamBorder,
                                        cornerRadius = 26.dp,
                                        focusedScale = 1.09f,
                                        selectedRingColor = if (selected) StarGold else null,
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
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "$age",
                                                fontSize = 36.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (selected) Color.White else TextWarmDark
                                            )
                                            Text(
                                                text = tierShort,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (selected) Color.White.copy(alpha = 0.92f) else TextWarmMuted
                                            )
                                        }
                                    }
                                }
                            }

                            Surface(
                                color = CreamCard.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.border(2.dp, IslandHomeMain.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                            ) {
                                Text(
                                    text = DailyCurriculum.tierForAge(selectedAge).parentSummary.get(selectedLanguage),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = IslandHomeMain,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                )
                            }

                            ToyActionButton(
                                text = uiStrings.btnStart,
                                containerColor = IslandHomeMain,
                                onFocused = { audioManager.playFocusTick() },
                                onClick = { tryFinishAfterAge() },
                                modifier = Modifier
                                    .focusRequester(startFocus)
                                    .focusProperties { up = selectedAgeFocus }
                                    .width(268.dp)
                                    .height(58.dp)
                            )
                        }
                    }

                    OnboardingStep.VOICE_PACK -> Spacer(modifier = Modifier.height(10.dp))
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

private fun onboardingStrings(lang: AppLanguage, isTouchDevice: Boolean = false): OnboardingStrings {
    val zh = lang == AppLanguage.ZH || lang == AppLanguage.ZH_TW
    return if (zh) {
        OnboardingStrings(
            titleLanguage = "欢迎来到魔法森林！先选一种语言吧",
            subLanguage = if (isTouchDevice) {
                "已按系统语言预选；点选一种语言后再点下一步"
            } else {
                "已按电视系统预选；按 ▲▼ 切换，按 OK 选中，再按 OK 进入下一步"
            },
            titleAge = "宝宝今年几岁啦？",
            subAge = "系统会自动匹配适龄螺旋小剧场（其他年龄关卡也可自由探索）",
            ageHint = { range -> "适合 $range 岁的内容" },
            btnNext = "下一步 ▸",
            btnStart = "开始森林探险 ▸",
            btnBackLang = "返回改语言",
            guideLanguageMove = "▲▼ 选择语言",
            guideLanguageOk = "● OK 确认并继续",
            guideAge = "◀ ▶ 选年龄  ·  ● OK 开始",
            guideAgeBack = "↩ 返回改语言"
        )
    } else {
        OnboardingStrings(
            titleLanguage = "Welcome to Magic Forest! Pick a language",
            subLanguage = if (isTouchDevice) {
                "Pre-selected from your device; tap a language, then tap Next"
            } else {
                "Pre-selected from your TV; use ▲▼ to move, OK to select, OK again to continue"
            },
            titleAge = "How old is your child?",
            subAge = "We match daily spiral stages to your child's age while keeping all levels open",
            ageHint = { range -> "Great for ages $range" },
            btnNext = "Next ▸",
            btnStart = "Start Adventure ▸",
            btnBackLang = "Change language",
            guideLanguageMove = "▲▼ Select language",
            guideLanguageOk = "● OK Confirm",
            guideAge = "◀ ▶ Pick age  ·  ● OK Start",
            guideAgeBack = "↩ Change language"
        )
    }
}
