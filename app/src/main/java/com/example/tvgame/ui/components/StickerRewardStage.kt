package com.example.tvgame.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.music.CuteDrumIllustration
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.IslandLogicMain
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.LocalDeviceFormFactor
import com.example.tvgame.ui.theme.LocalTvPerformanceProfile
import com.example.tvgame.ui.theme.OutlineWarm
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val StepBridgeOrange = Color(0xFFFF8C42)
private val StepBridgeGreen = Color(0xFF52B788)
private val ChestCrimson = Color(0xFFD64550)
private val ChestCrimsonDark = Color(0xFFA62B35)
private val ChestWoodWarm = Color(0xFFB56E3B)
private val ChestGoldRim = Color(0xFFF6C445)
private val ChestGoldDeep = Color(0xFFD4941C)

/**
 * 统一的关卡完成舞台：
 * - 若处于「每日连播包」的中间小节（`dailyCtx.stepNumber < dailyCtx.totalSteps`）：
 *   自动切换为轻快连贯的 **「过关驿站 · 下一节预告舞台」**；
 * - 若处于连播包最后 1 节或自由选岛单关：
 *   上演两幕式 **「手动开启神秘百宝箱 → 立体模切贴纸破箱而出」**：
 *   1. 第一阶段（待开启态）：舞台中央呈现轻轻晃动发光的百宝箱，上方防遮挡弹跳箭头 + 温柔语音引导宝宝亲自按遥控器 `OK` 打开宝箱；
 *   2. 第二阶段（开箱揭晓态）：宝箱咔嗒弹开金锁、掀开箱盖喷涌金光与漫天礼花，16 瓣模切白边贴纸从箱中跃出闪耀！
 */
@Composable
fun StickerRewardStage(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    sticker: StickerId,
    earnedStars: Int,
    accentColor: Color,
    onGrantReward: () -> Unit,
    onBackToHome: () -> Unit,
    onReplay: () -> Unit
) {
    val dailyCtx = LocalDailySessionContext.current
    if (dailyCtx != null && dailyCtx.stepNumber < dailyCtx.totalSteps) {
        DailyStepBridgeStage(
            language = language,
            audioManager = audioManager,
            dailyCtx = dailyCtx,
            accentColor = accentColor,
            onGrantReward = onGrantReward,
            onContinueNextStep = onBackToHome
        )
        return
    }

    val effectiveSticker = dailyCtx?.primaryRewardSticker ?: sticker
    val stickerAccent = remember(effectiveSticker) { stickerThemeColor(effectiveSticker) }
    val strings = AppStringsProvider.get(language)
    val perf = LocalTvPerformanceProfile.current
    val formFactor = LocalDeviceFormFactor.current
    val scope = rememberCoroutineScope()

    val chestFocus = remember { FocusRequester() }
    val primaryFocus = remember { FocusRequester() }

    var rewardGranted by remember { mutableStateOf(false) }
    var isChestOpened by remember { mutableStateOf(false) }
    var isOpeningChest by remember { mutableStateOf(false) }
    var fireworkBurstKey by remember { mutableIntStateOf(0) }

    val chestShakeDeg = remember { Animatable(0f) }
    val lidOpenProgress = remember { Animatable(0f) }
    val medalScale = remember { Animatable(0.18f) }
    val medalLiftY = remember { Animatable(48f) }
    val medalRotation = remember { Animatable(-12f) }
    val shimmerProgress = remember { Animatable(0f) }
    val bannerAlpha = remember { Animatable(0f) }

    val chestInviteVoice = remember(language) {
        LocalizedText(
            zh = "哇，发现一个神秘贴纸宝箱！快按一下确认键，亲手打开宝箱领贴纸吧！",
            en = "Wow, a mystery sticker chest! Press OK to open the treasure chest!",
            ja = "わあ、たからばこだよ！OK をおして、あけてみよう！",
            ko = "우와, 신비한 스티커 보물상자예요! 확인 버튼을 눌러 열어보세요!",
            es = "¡Un cofre misterioso! ¡Pulsa OK para abrirlo!",
            fr = "Un coffre aux trésors ! Appuie sur OK pour l'ouvrir !",
            zhTw = "哇，發現一個神秘貼紙寶箱！快按一下確認鍵，親手打開寶箱領貼紙吧！",
            vi = "Ôi, rương kho báu nhãn dán! Bấm OK để mở rương nhé!",
            pt = "Uau, um baú misterioso! Aperte OK para abrir!"
        ).get(language)
    }

    val chestPromptTitle = remember(language, formFactor.isTouchDevice) {
        if (formFactor.isTouchDevice) {
            LocalizedText(
                zh = "🎁 闯关成功！点一点打开贴纸宝箱！",
                en = "🎁 Quest Clear! Tap to open the sticker chest!",
                ja = "🎁 クリア！タップしてたからばこをあけよう！",
                ko = "🎁 성공! 터치해서 보물상자를 열어요!",
                es = "🎁 ¡Toca para abrir el cofre!",
                fr = "🎁 Touche pour ouvrir le coffre !",
                zhTw = "🎁 闖關成功！點一點打開貼紙寶箱！",
                vi = "🎁 Chạm để mở rương nhãn dán!",
                pt = "🎁 Toque para abrir o baú!"
            ).get(language)
        } else {
            LocalizedText(
                zh = "🎁 闯关成功！按确认键打开贴纸宝箱！",
                en = "🎁 Quest Clear! Press OK to open the sticker chest!",
                ja = "🎁 クリア！OK でたからばこをあけよう！",
                ko = "🎁 성공! 확인 버튼으로 보물상자를 열어요!",
                es = "🎁 ¡Pulsa OK para abrir el cofre!",
                fr = "🎁 Appuie sur OK pour ouvrir le coffre !",
                zhTw = "🎁 闖關成功！按確認鍵打開貼紙寶箱！",
                vi = "🎁 Bấm OK để mở rương nhãn dán!",
                pt = "🎁 Aperte OK para abrir o baú!"
            ).get(language)
        }
    }

    // 即使宝宝在开箱前误按遥控器返回键，也先安全落库本关星星与贴纸，绝不丢失进度
    BackHandler {
        if (!rewardGranted) {
            rewardGranted = true
            onGrantReward()
        }
        audioManager.speakByKey(strings.backToHomeVoice, "back_to_home")
        onBackToHome()
    }

    suspend fun playStickerEmergeShow(replayVoice: Boolean) {
        fireworkBurstKey += 1
        audioManager.playSuccessChime()
        if (replayVoice) {
            audioManager.speakByKey(
                fallbackText = effectiveSticker.voiceLine(language),
                rawKey = effectiveSticker.voiceRawKey
            )
        }
        shimmerProgress.snapTo(0f)
        if (perf.isLowPowerDevice) {
            medalLiftY.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
            medalScale.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
            medalRotation.snapTo(0f)
            bannerAlpha.animateTo(1f, tween(200))
            shimmerProgress.animateTo(1f, tween(520))
        } else {
            scope.launch {
                bannerAlpha.animateTo(1f, tween(260))
            }
            scope.launch {
                medalLiftY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            medalScale.animateTo(
                targetValue = 1.08f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            fireworkBurstKey += 1
            scope.launch {
                shimmerProgress.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
            }
            listOf(11f, -9f, 6f, -3f, 0f).forEach { deg ->
                medalRotation.animateTo(deg, tween(90))
            }
            medalScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    // 第一阶段入场：聚焦神秘宝箱，稍作视觉落定后从容播报开箱引导语音
    LaunchedEffect(Unit) {
        delay(80L)
        runCatching { chestFocus.requestFocus() }
        audioManager.playSuccessChime()
        delay(240L)
        audioManager.speakByKey(
            fallbackText = chestInviteVoice,
            rawKey = "chest_open_invite"
        )
    }

    // 第二阶段宝箱开启后：自动把焦点移交给底部主完成按钮
    LaunchedEffect(isChestOpened) {
        if (isChestOpened) {
            delay(140L)
            runCatching { primaryFocus.requestFocus() }
        }
    }

    val ambientSpin: Float
    val sparklePulse: Float
    val chestRockDeg: Float
    if (perf.enableAmbientAnimations) {
        val infinite = rememberInfiniteTransition(label = "sticker_reward_ambient")
        val spin by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart),
            label = "outer_spin"
        )
        val pulse by infinite.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "sparkle_twinkle"
        )
        val rock by infinite.animateFloat(
            initialValue = -3.4f,
            targetValue = 3.4f,
            animationSpec = infiniteRepeatable(tween(780, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "chest_rock"
        )
        ambientSpin = spin
        sparklePulse = pulse
        chestRockDeg = rock
    } else {
        ambientSpin = 18f
        sparklePulse = 0.88f
        chestRockDeg = 0f
    }

    val rewardBannerTitle = remember(language, effectiveSticker) {
        "★ ${effectiveSticker.title(language)}"
    }

    val finishBtnText = if (dailyCtx != null) {
        LocalizedText(
            "✓ 完成今日课程",
            "✓ All Done!",
            "✓ きょう完了！",
            "✓ 오늘 수업 완료!",
            "✓ ¡Listo por hoy!",
            "✓ Terminé !",
            "✓ 完成今日課程",
            "✓ Hoàn thành!",
            "✓ Concluído!"
        ).get(language)
    } else {
        strings.btnBackHome
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { ev ->
                if (!isChestOpened && ev.type == KeyEventType.KeyUp && ev.key == Key.DirectionUp) {
                    audioManager.playFocusTick()
                    audioManager.speakByKey(chestInviteVoice, "chest_open_invite")
                    true
                } else {
                    false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (!isChestOpened) {
            // ==================== 第一幕：等待宝宝亲手按 OK 点开神秘贴纸宝箱 ====================
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (dailyCtx != null) {
                        DailyStepTrainStrip(
                            completedCount = dailyCtx.totalSteps,
                            activeNextStep = null,
                            totalSteps = dailyCtx.totalSteps
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    } else if (earnedStars > 0) {
                        LevelStarBadge(
                            earnedStars = earnedStars,
                            totalStars = earnedStars,
                            lowPower = perf.isLowPowerDevice
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Surface(
                        color = CreamCard,
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = if (perf.enableRichShadows) 6.dp else 2.dp
                    ) {
                        Text(
                            text = chestPromptTitle,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .border(3.5.dp, StarGold, RoundedCornerShape(28.dp))
                                .padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GuidedCardPointer(
                        mode = GuidedPointerMode.FULL_BOUNCE,
                        accentColor = StarGold,
                        isCardFocused = false
                    )

                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(chestFocus)
                            .width(496.dp)
                            .height(244.dp),
                        baseColor = Color(0xFFFFFAF0),
                        depthColor = FocusRingGold,
                        cornerRadius = 38.dp,
                        focusedScale = 1.05f,
                        selectedRingColor = StarGold,
                        onSelected = {
                            if (isOpeningChest) return@ToyFocusCard
                            isOpeningChest = true
                            scope.launch {
                                if (!rewardGranted) {
                                    rewardGranted = true
                                    onGrantReward()
                                }
                                audioManager.playFocusTick()
                                // 1. 宝箱蓄力欢快晃动
                                listOf(-12f, 12f, -9f, 9f, -5f, 0f).forEach { deg ->
                                    chestShakeDeg.animateTo(deg, tween(55))
                                }
                                // 2. 金锁弹开、掀开箱盖喷涌金光
                                lidOpenProgress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                                // 3. 切换至贴纸跃出闪耀舞台
                                isChestOpened = true
                                isOpeningChest = false
                                playStickerEmergeShow(replayVoice = true)
                            }
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFFFF3C4),
                                            Color(0xFFFFFBF2),
                                            Color(0xFFF6ECD9)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            RotatingSunburst(
                                color = StarGold,
                                modifier = Modifier.size(226.dp)
                            )

                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                StorybookTreasureChestCanvas(
                                    openProgress = lidOpenProgress.value,
                                    sparklePulse = sparklePulse,
                                    modifier = Modifier
                                        .size(width = 216.dp, height = 186.dp)
                                        .graphicsLayer {
                                            val rot = if (isOpeningChest) chestShakeDeg.value else chestRockDeg
                                            rotationZ = rot
                                        }
                                )

                                LittleBearAvatar(
                                    cheer = true,
                                    modifier = Modifier
                                        .size(78.dp)
                                        .padding(bottom = 12.dp)
                                )
                            }
                        }
                    }
                }

                RemoteGuideBar(
                    hints = listOf(
                        "● OK " + LocalizedText("打开宝箱", "Open Chest", "あける", "열기").get(language),
                        "▲ 🔊",
                        "↩"
                    )
                )
            }
        } else {
            // ==================== 第二幕：宝箱开启 · 16 瓣模切贴纸跃出闪耀 ====================
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer { alpha = bannerAlpha.value }
                ) {
                    if (dailyCtx != null) {
                        DailyStepTrainStrip(
                            completedCount = dailyCtx.totalSteps,
                            activeNextStep = null,
                            totalSteps = dailyCtx.totalSteps
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    } else if (earnedStars > 0) {
                        LevelStarBadge(
                            earnedStars = earnedStars,
                            totalStars = earnedStars,
                            lowPower = perf.isLowPowerDevice
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Surface(
                        color = CreamCard,
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = if (perf.enableRichShadows) 6.dp else 2.dp
                    ) {
                        StorybookSymbolText(
                            text = rewardBannerTitle,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .border(3.5.dp, StarGold, RoundedCornerShape(28.dp))
                                .padding(horizontal = 26.dp, vertical = 8.dp)
                        )
                    }
                }

                // 中央：底部敞开涌光的百宝箱底座 + 上方跃出的立体模切贴纸
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .width(320.dp)
                        .height(250.dp)
                ) {
                    // 敞开的宝箱底座与金色光束衬底
                    OpenChestCradleCanvas(
                        modifier = Modifier
                            .size(width = 216.dp, height = 92.dp)
                            .align(Alignment.BottomCenter)
                    )

                    // 双层旋转星芒与四角闪星
                    Canvas(
                        modifier = Modifier
                            .size(226.dp)
                            .align(Alignment.TopCenter)
                    ) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension * 0.50f

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    StarGold.copy(alpha = 0.38f),
                                    stickerAccent.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                center = c,
                                radius = maxR
                            ),
                            radius = maxR,
                            center = c
                        )

                        rotate(degrees = ambientSpin, pivot = c) {
                            drawSunburstRays(c, maxR * 0.96f, 12, StarGold.copy(alpha = 0.40f))
                        }
                        rotate(degrees = -ambientSpin * 0.7f, pivot = c) {
                            drawSunburstRays(c, maxR * 0.80f, 8, stickerAccent.copy(alpha = 0.26f))
                        }

                        val sparkleAngles = listOf(-150f, -120f, -55f, -22f, 24f, 58f, 125f, 156f)
                        sparkleAngles.forEachIndexed { idx, deg ->
                            val rad = (deg * PI / 180.0).toFloat()
                            val dist = maxR * (if (idx % 2 == 0) 0.90f else 0.78f)
                            val pt = Offset(c.x + cos(rad) * dist, c.y + sin(rad) * dist)
                            val localPulse = if (idx % 2 == 0) sparklePulse else (1.35f - sparklePulse * 0.5f)
                            val starColor = if (idx % 2 == 0) StarGold else lerp(stickerAccent, Color.White, 0.25f)
                            drawFourPointSparkle(
                                center = pt,
                                radius = (if (idx % 3 == 0) 13f else 9.5f) * localPulse,
                                color = starColor.copy(alpha = (0.88f * localPulse).coerceIn(0.3f, 1f))
                            )
                        }
                    }

                    // 从宝箱跃出的 16 瓣模切白边贴纸
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(174.dp)
                            .align(Alignment.TopCenter)
                            .offset { IntOffset(0, (medalLiftY.value * density).roundToInt()) }
                            .graphicsLayer {
                                scaleX = medalScale.value
                                scaleY = medalScale.value
                                rotationZ = medalRotation.value
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawScallopedStickerSeal(accentColor = stickerAccent)
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(138.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            lerp(stickerAccent, Color.White, 0.80f),
                                            Color(0xFFFFFDF8),
                                            lerp(stickerAccent, Color.White, 0.72f)
                                        )
                                    )
                                )
                                .border(4.dp, stickerAccent.copy(alpha = 0.80f), CircleShape)
                        ) {
                            StickerRewardArtwork(
                                sticker = effectiveSticker,
                                modifier = Modifier.size(110.dp)
                            )

                            val s = shimmerProgress.value
                            if (s in 0.02f..0.98f) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val bandCenter = -size.width * 0.4f + s * size.width * 1.8f
                                    drawRect(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.58f),
                                                Color.Transparent
                                            ),
                                            start = Offset(bandCenter - 44f, 0f),
                                            end = Offset(bandCenter + 44f, size.height)
                                        )
                                    )
                                }
                            }
                        }
                    }

                    LittleBearAvatar(
                        cheer = true,
                        modifier = Modifier
                            .size(58.dp)
                            .align(Alignment.BottomEnd)
                            .offset(x = (-8).dp, y = (-4).dp)
                            .graphicsLayer { alpha = bannerAlpha.value }
                    )
                }

                // 底部清爽遥控器操作栏
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToyActionButton(
                        text = "🔊",
                        containerColor = CreamCard,
                        contentColor = TextWarmDark,
                        fontSize = 22.sp,
                        onFocused = { audioManager.playFocusTick() },
                        onClick = {
                            scope.launch {
                                medalScale.snapTo(0.72f)
                                medalLiftY.snapTo(32f)
                                playStickerEmergeShow(replayVoice = true)
                            }
                        },
                        modifier = Modifier
                            .height(58.dp)
                            .width(108.dp)
                    )
                    ToyActionButton(
                        text = finishBtnText,
                        containerColor = IslandHomeMain,
                        fontSize = 20.sp,
                        onFocused = { audioManager.playFocusTick() },
                        onClick = onBackToHome,
                        modifier = Modifier
                            .focusRequester(primaryFocus)
                            .height(60.dp)
                            .width(228.dp)
                    )
                    if (dailyCtx == null) {
                        ToyActionButton(
                            text = strings.btnReplay,
                            containerColor = accentColor,
                            fontSize = 20.sp,
                            onFocused = { audioManager.playFocusTick() },
                            onClick = onReplay,
                            modifier = Modifier
                                .height(60.dp)
                                .width(188.dp)
                        )
                    }
                }
            }
        }

        CelebrationConfettiOverlay(
            burstKey = fireworkBurstKey,
            grandCelebration = true
        )
    }
}

/**
 * 立体绘本魔法贴纸百宝箱插画（支持闭合摇晃与箱盖弹开喷金光过渡）
 */
@Composable
private fun StorybookTreasureChestCanvas(
    openProgress: Float,
    sparklePulse: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawPictureBookGroundShadow(w * 0.50f, h * 0.91f, w * 0.78f, h * 0.10f, alpha = 0.20f)

        // 开箱瞬间从箱内喷涌而出的暖金光束
        if (openProgress > 0.05f) {
            val beam = Path().apply {
                moveTo(w * 0.22f, h * 0.48f)
                lineTo(w * 0.06f, h * (0.44f - 0.40f * openProgress))
                lineTo(w * 0.94f, h * (0.44f - 0.40f * openProgress))
                lineTo(w * 0.78f, h * 0.48f)
                close()
            }
            drawPath(
                path = beam,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        StarGold.copy(alpha = 0.75f * openProgress),
                        Color(0xFFFFF3B0).copy(alpha = 0.85f * openProgress),
                        Color.Transparent
                    )
                )
            )
        }

        // 宝箱下半部箱体（红丝绒木箱 + 金色包边竖条）
        val baseTop = h * 0.46f
        val baseH = h * 0.42f
        val baseLeft = w * 0.14f
        val baseW = w * 0.72f

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(ChestCrimson, ChestCrimsonDark)),
            topLeft = Offset(baseLeft, baseTop),
            size = Size(baseW, baseH),
            cornerRadius = CornerRadius(20f, 20f)
        )
        drawRoundRect(
            color = ChestGoldRim,
            topLeft = Offset(baseLeft, baseTop),
            size = Size(baseW, baseH),
            cornerRadius = CornerRadius(20f, 20f),
            style = Stroke(width = 7f)
        )

        // 两条竖向金箍条
        listOf(w * 0.31f, w * 0.63f).forEach { strapX ->
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(ChestGoldRim, ChestGoldDeep)),
                topLeft = Offset(strapX, baseTop),
                size = Size(w * 0.06f, baseH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // 拱形宝箱上盖（随 openProgress 向上掀起）
        val lidLift = h * 0.20f * openProgress
        val lidTop = h * 0.18f - lidLift
        val lidH = h * 0.30f * (1f - 0.25f * openProgress)

        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFEF646E), ChestCrimson)),
            topLeft = Offset(w * 0.12f, lidTop),
            size = Size(w * 0.76f, lidH),
            cornerRadius = CornerRadius(28f, 28f)
        )
        drawRoundRect(
            color = ChestGoldRim,
            topLeft = Offset(w * 0.12f, lidTop),
            size = Size(w * 0.76f, lidH),
            cornerRadius = CornerRadius(28f, 28f),
            style = Stroke(width = 7f)
        )
        // 盖面高光弧条
        drawRoundRect(
            color = Color.White.copy(alpha = 0.34f),
            topLeft = Offset(w * 0.20f, lidTop + lidH * 0.18f),
            size = Size(w * 0.60f, lidH * 0.22f),
            cornerRadius = CornerRadius(12f, 12f)
        )

        // 中央星形大金锁（未开启时闪耀呼吸，开启时弹飞淡出）
        if (openProgress < 0.85f) {
            val lockAlpha = (1f - openProgress * 1.15f).coerceIn(0f, 1f)
            val lockCenter = Offset(w * 0.50f, h * 0.47f - lidLift * 0.6f)
            drawRoundRect(
                color = ChestGoldDeep.copy(alpha = lockAlpha),
                topLeft = Offset(lockCenter.x - w * 0.095f, lockCenter.y - h * 0.09f),
                size = Size(w * 0.19f, h * 0.20f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color(0xFFFFE169).copy(alpha = lockAlpha),
                topLeft = Offset(lockCenter.x - w * 0.08f, lockCenter.y - h * 0.075f),
                size = Size(w * 0.16f, h * 0.17f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            // 锁芯五角星孔
            drawCircle(
                color = ChestWoodWarm.copy(alpha = lockAlpha),
                radius = w * 0.032f,
                center = Offset(lockCenter.x, lockCenter.y - h * 0.005f)
            )
            drawLine(
                color = ChestWoodWarm.copy(alpha = lockAlpha),
                start = Offset(lockCenter.x, lockCenter.y),
                end = Offset(lockCenter.x, lockCenter.y + h * 0.048f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
        }

        // 宝箱四周闪烁的魔法四角星
        drawFourPointSparkle(Offset(w * 0.10f, h * 0.26f), 11f * sparklePulse, StarGold)
        drawFourPointSparkle(Offset(w * 0.90f, h * 0.24f), 13f * (1.3f - sparklePulse * 0.4f), StarGold)
        drawFourPointSparkle(Offset(w * 0.86f, h * 0.72f), 9.5f * sparklePulse, Color(0xFFFFB703))
    }
}

/**
 * 第二幕贴纸下方的「已敞开百宝箱金色光芒托座」
 */
@Composable
private fun OpenChestCradleCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.80f, h * 0.14f, alpha = 0.18f)

        // 从敞开宝箱口向上托起贴纸的暖金光梯形
        val glowCone = Path().apply {
            moveTo(w * 0.24f, h * 0.44f)
            lineTo(w * 0.08f, 0f)
            lineTo(w * 0.92f, 0f)
            lineTo(w * 0.76f, h * 0.44f)
            close()
        }
        drawPath(
            path = glowCone,
            brush = Brush.verticalGradient(
                colors = listOf(
                    StarGold.copy(alpha = 0.0f),
                    StarGold.copy(alpha = 0.42f),
                    Color(0xFFFFF1A8).copy(alpha = 0.78f)
                )
            )
        )

        // 敞开后仰的箱盖边缘
        drawRoundRect(
            color = ChestCrimsonDark,
            topLeft = Offset(w * 0.16f, h * 0.26f),
            size = Size(w * 0.68f, h * 0.22f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = ChestGoldRim,
            topLeft = Offset(w * 0.16f, h * 0.26f),
            size = Size(w * 0.68f, h * 0.22f),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 5f)
        )

        // 宝箱下半部箱身
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(ChestCrimson, ChestCrimsonDark)),
            topLeft = Offset(w * 0.18f, h * 0.42f),
            size = Size(w * 0.64f, h * 0.46f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawRoundRect(
            color = ChestGoldRim,
            topLeft = Offset(w * 0.18f, h * 0.42f),
            size = Size(w * 0.64f, h * 0.46f),
            cornerRadius = CornerRadius(16f, 16f),
            style = Stroke(width = 5.5f)
        )
        listOf(w * 0.34f, w * 0.61f).forEach { sx ->
            drawRoundRect(
                color = ChestGoldRim,
                topLeft = Offset(sx, h * 0.42f),
                size = Size(w * 0.05f, h * 0.46f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}

/**
 * 每日连播包专用的「中场过关驿站」（第 1 节 → 第 2 节、第 2 节 → 第 3 节）
 */
@Composable
private fun DailyStepBridgeStage(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    dailyCtx: DailySessionUiContext,
    accentColor: Color,
    onGrantReward: () -> Unit,
    onContinueNextStep: () -> Unit
) {
    val perf = LocalTvPerformanceProfile.current
    val nextBtnFocus = remember { FocusRequester() }
    var rewardGranted by remember { mutableStateOf(false) }
    var burstKey by remember { mutableIntStateOf(0) }
    val popScale = remember { Animatable(0.35f) }

    val nextTitle = dailyCtx.nextStepTitle?.get(language) ?: ""
    val bridgeRawKey = if (dailyCtx.stepNumber <= 1) "bridge_step_1_done" else "bridge_step_2_done"
    val bridgeVoice = remember(language, dailyCtx.stepNumber, nextTitle) {
        if (dailyCtx.stepNumber <= 1) {
            LocalizedText(
                "太棒啦！第 1 节闯关成功！按确认键开启下一节吧！",
                "Awesome, part one complete! Press OK for the next adventure!",
                "やったね！つぎは「$nextTitle」！OK をおしてね！",
                "참 잘했어요! 다음은 $nextTitle! 확인 버튼을 눌러요!",
                "¡Genial! Pulsa OK para seguir con $nextTitle.",
                "Super ! Appuie sur OK pour la suite : $nextTitle !",
                "太棒啦！第 1 節闖關成功！按確認鍵開啟下一節吧！",
                "Giỏi quá! Bấm OK sang phần tiếp: $nextTitle!",
                "Muito bem! Aperte OK para o próximo: $nextTitle!"
            ).get(language)
        } else {
            LocalizedText(
                "好厉害！第 2 节也过关啦！按确认键冲刺最后一节领百宝箱吧！",
                "Amazing, part two complete! Press OK for the final part and the treasure chest!",
                "やったね！つぎでさいご！OK をおしてね！",
                "참 잘했어요! 마지막 단계로 출발해요!",
                "¡Genial! Pulsa OK para la última parte.",
                "Super ! Appuie sur OK pour la dernière étape !",
                "好厲害！第 2 節也過關啦！按確認鍵衝刺最後一節領百寶箱吧！",
                "Giỏi quá! Bấm OK sang phần cuối nhận rương kho báu nhé!",
                "Muito bem! Aperte OK para a parte final!"
            ).get(language)
        }
    }

    val nextBtnLabel = remember(language) {
        LocalizedText(
            "下一节 ▶",
            "Next ▶",
            "つぎへ ▶",
            "다음 ▶",
            "Siguiente ▶",
            "Suivant ▶",
            "下一節 ▶",
            "Tiếp ▶",
            "Próximo ▶"
        ).get(language)
    }

    LaunchedEffect(Unit) {
        if (!rewardGranted) {
            rewardGranted = true
            onGrantReward()
        }
        burstKey += 1
        audioManager.playSuccessChime()
        delay(80L)
        runCatching { nextBtnFocus.requestFocus() }
        delay(200L)
        audioManager.speakByKey(bridgeVoice, bridgeRawKey)
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = if (perf.isLowPowerDevice) {
                tween(220, easing = FastOutSlowInEasing)
            } else {
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            DailyStepTrainStrip(
                completedCount = dailyCtx.stepNumber,
                activeNextStep = dailyCtx.stepNumber + 1,
                totalSteps = dailyCtx.totalSteps
            )

            Surface(
                color = CreamCard,
                shape = RoundedCornerShape(36.dp),
                shadowElevation = if (perf.enableRichShadows) 8.dp else 2.dp,
                modifier = Modifier
                    .width(490.dp)
                    .height(252.dp)
                    .graphicsLayer {
                        scaleX = popScale.value
                        scaleY = popScale.value
                    }
                    .border(4.dp, StepBridgeOrange, RoundedCornerShape(36.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFFFFF4DA), CreamCard)
                            )
                        )
                        .padding(horizontal = 28.dp, vertical = 18.dp)
                ) {
                    RotatingSunburst(
                        color = StarGold,
                        modifier = Modifier
                            .size(182.dp)
                            .align(Alignment.Center)
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LittleBearAvatar(
                            cheer = true,
                            modifier = Modifier.size(84.dp)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            FloatingJoyBox(
                                active = true,
                                modifier = Modifier.size(124.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val iconSlot = dailyCtx.nextStepIcon
                                    if (iconSlot != null) {
                                        iconSlot(Modifier.fillMaxSize(0.92f))
                                    } else {
                                        StickerRewardArtwork(
                                            sticker = dailyCtx.primaryRewardSticker,
                                            modifier = Modifier.size(108.dp)
                                        )
                                    }
                                }
                            }
                            if (nextTitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = nextTitle,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextWarmDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ToyActionButton(
                    text = "🔊",
                    containerColor = CreamCard,
                    contentColor = TextWarmDark,
                    fontSize = 22.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = { audioManager.speakByKey(bridgeVoice, bridgeRawKey) },
                    modifier = Modifier
                        .height(58.dp)
                        .width(104.dp)
                )
                ToyActionButton(
                    text = nextBtnLabel,
                    containerColor = StepBridgeOrange,
                    fontSize = 22.sp,
                    onFocused = { audioManager.playFocusTick() },
                    onClick = onContinueNextStep,
                    modifier = Modifier
                        .focusRequester(nextBtnFocus)
                        .height(64.dp)
                        .width(248.dp)
                )
            }
        }

        CelebrationConfettiOverlay(
            burstKey = burstKey,
            grandCelebration = false
        )
    }
}

/**
 * 直观零阅读门槛的「每日 3 节进度条」（① ✓ ── ② ── ③）
 */
@Composable
fun DailyStepTrainStrip(
    completedCount: Int,
    activeNextStep: Int?,
    totalSteps: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CreamCard,
        shape = RoundedCornerShape(28.dp),
        shadowElevation = 3.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .border(2.5.dp, CreamBorder, RoundedCornerShape(28.dp))
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            for (step in 1..totalSteps) {
                val isDone = step <= completedCount
                val isNext = step == activeNextStep
                val circleBg = when {
                    isDone -> StepBridgeGreen
                    isNext -> StepBridgeOrange
                    else -> Color(0xFFEAE2D3)
                }
                val fg = if (isDone || isNext) Color.White else TextWarmMuted

                Box(
                    modifier = Modifier
                        .size(if (isNext) 38.dp else 34.dp)
                        .clip(CircleShape)
                        .background(circleBg)
                        .border(
                            width = if (isNext) 2.5.dp else 1.5.dp,
                            color = if (isNext) StarGold else Color.White,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        StorybookCheckGlyph(
                            tint = fg,
                            modifier = Modifier.size(17.dp)
                        )
                    } else {
                        Text(
                            text = "$step",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = fg
                        )
                    }
                }

                if (step < totalSteps) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (step < completedCount) StepBridgeGreen else CreamBorder)
                    )
                }
            }
        }
    }
}

fun stickerThemeColor(sticker: StickerId): Color = when (sticker) {
    StickerId.RAINBOW_BASKET -> IslandColorMain
    StickerId.MAGIC_CAULDRON -> Color(0xFFFF8C42)
    StickerId.FLUFFY_SHEEP -> IslandNumberMain
    StickerId.BEAR_TRIO -> IslandLogicMain
    StickerId.MUSIC_DRUM -> Color(0xFFF08A5D)
    StickerId.PEEK_BUNNY -> Color(0xFF52B788)
    StickerId.SHAPE_CARPENTER -> Color(0xFFE9A820)
    StickerId.BERRY_HEDGEHOG -> Color(0xFFE05780)
    StickerId.PATTERN_CAPTAIN -> Color(0xFFD64550)
    StickerId.FOREST_DETECTIVE -> Color(0xFF2D8A68)
    StickerId.RIVER_CAPTAIN -> Color(0xFF2189B8)
    StickerId.MAZE_EXPLORER -> Color(0xFFD97724)
    StickerId.SAFARI_LION -> Color(0xFF3E9C66)
    StickerId.RESCUE_FIRETRUCK -> Color(0xFFE85D3F)
    StickerId.DINO_EXPLORER -> Color(0xFF56A84B)
    StickerId.VEGGIE_GARDENER -> Color(0xFFF27D3B)
    StickerId.WEATHER_WIZARD -> Color(0xFF38A3D1)
}

@Composable
fun StickerRewardArtwork(
    sticker: StickerId,
    modifier: Modifier = Modifier
) {
    when (sticker) {
        StickerId.RAINBOW_BASKET -> RainbowBasketIllustration(modifier = modifier)
        StickerId.MAGIC_CAULDRON -> MagicCauldronIllustration(
            liquidColor = Color(0xFFFF8C42),
            bubbleLift = 8f,
            modifier = modifier
        )
        StickerId.FLUFFY_SHEEP -> CuteSheepIllustration(modifier = modifier)
        StickerId.BEAR_TRIO -> CuteBearDollIllustration(
            bodyColor = Color(0xFF8C6FD1),
            bellyColor = Color(0xFFF0E9FF),
            modifier = modifier
        )
        StickerId.MUSIC_DRUM -> CuteDrumIllustration(modifier = modifier)
        StickerId.PEEK_BUNNY -> PeekBunnyStickerIllustration(modifier = modifier)
        StickerId.SHAPE_CARPENTER -> ShapeCarpenterStickerIllustration(modifier = modifier)
        StickerId.BERRY_HEDGEHOG -> BerryHedgehogStickerIllustration(modifier = modifier)
        StickerId.PATTERN_CAPTAIN -> PatternCaptainStickerIllustration(modifier = modifier)
        StickerId.FOREST_DETECTIVE -> ForestDetectiveStickerIllustration(modifier = modifier)
        StickerId.RIVER_CAPTAIN -> RiverCaptainStickerIllustration(modifier = modifier)
        StickerId.MAZE_EXPLORER -> MazeExplorerStickerIllustration(modifier = modifier)
        StickerId.SAFARI_LION -> SafariLionStickerIllustration(modifier = modifier)
        StickerId.RESCUE_FIRETRUCK -> RescueFiretruckStickerIllustration(modifier = modifier)
        StickerId.DINO_EXPLORER -> DinoExplorerStickerIllustration(modifier = modifier)
        StickerId.VEGGIE_GARDENER -> VeggieGardenerStickerIllustration(modifier = modifier)
        StickerId.WEATHER_WIZARD -> WeatherWizardStickerIllustration(modifier = modifier)
    }
}

/** 15. 恐龙小专家：从斑点恐龙蛋壳里欢快探头的绿色小腕龙/霸王龙宝宝 */
@Composable
fun DinoExplorerStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.70f, h * 0.09f, alpha = 0.17f)
        val dinoGreen = Color(0xFF5DBE54)
        val crestOrange = Color(0xFFFF9F1C)
        listOf(0.32f to 0.20f, 0.25f to 0.30f, 0.23f to 0.42f).forEach { (sx, sy) ->
            drawClaySphere(Offset(w * sx, h * sy), w * 0.058f, crestOrange)
        }
        drawClaySphere(Offset(w * 0.47f, h * 0.34f), w * 0.22f, dinoGreen)
        drawClayOval(Offset(w * 0.44f, h * 0.26f), Size(w * 0.34f, h * 0.22f), Color(0xFF72CF67))
        drawClayOval(Offset(w * 0.36f, h * 0.44f), Size(w * 0.28f, h * 0.20f), Color(0xFFDFF7C8))
        drawCircle(OutlineWarm, radius = w * 0.036f, center = Offset(w * 0.48f, h * 0.31f))
        drawCircle(Color.White, radius = w * 0.013f, center = Offset(w * 0.47f, h * 0.30f))
        drawCircle(Color(0xFFFF8FAB).copy(alpha = 0.75f), radius = w * 0.038f, center = Offset(w * 0.44f, h * 0.39f))
        drawArc(
            color = OutlineWarm,
            startAngle = 15f,
            sweepAngle = 125f,
            useCenter = false,
            topLeft = Offset(w * 0.53f, h * 0.38f),
            size = Size(w * 0.16f, h * 0.08f),
            style = Stroke(width = (w * 0.022f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
        )
        val shell = Path().apply {
            moveTo(w * 0.18f, h * 0.56f)
            lineTo(w * 0.28f, h * 0.63f)
            lineTo(w * 0.38f, h * 0.54f)
            lineTo(w * 0.50f, h * 0.64f)
            lineTo(w * 0.62f, h * 0.54f)
            lineTo(w * 0.72f, h * 0.63f)
            lineTo(w * 0.82f, h * 0.55f)
            quadraticTo(w * 0.84f, h * 0.88f, w * 0.50f, h * 0.88f)
            quadraticTo(w * 0.16f, h * 0.88f, w * 0.18f, h * 0.56f)
            close()
        }
        drawPath(
            path = shell,
            brush = Brush.verticalGradient(listOf(Color(0xFFFFFCF2), Color(0xFFF3E5C8)))
        )
        drawCircle(Color(0xFF7BC96F), radius = w * 0.052f, center = Offset(w * 0.36f, h * 0.73f))
        drawCircle(Color(0xFFFFB703), radius = w * 0.044f, center = Offset(w * 0.61f, h * 0.74f))
        drawCircle(Color(0xFF7BC96F), radius = w * 0.034f, center = Offset(w * 0.49f, h * 0.80f))
    }
}

/** 16. 蔬果小园丁：装满红番茄、甜胡萝卜、脆西兰花与金玉米的丰收田园竹篮 */
@Composable
fun VeggieGardenerStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.72f, h * 0.09f, alpha = 0.17f)
        drawClaySphere(Offset(w * 0.31f, h * 0.34f), w * 0.13f, Color(0xFF3E9C59))
        drawClaySphere(Offset(w * 0.41f, h * 0.28f), w * 0.12f, Color(0xFF52B765))
        drawClayOval(Offset(w * 0.53f, h * 0.18f), Size(w * 0.20f, h * 0.34f), Color(0xFFFFD13B))
        drawClayOval(Offset(w * 0.49f, h * 0.34f), Size(w * 0.09f, h * 0.20f), Color(0xFF63C779))
        drawClaySphere(Offset(w * 0.40f, h * 0.48f), w * 0.155f, Color(0xFFE63946))
        drawOval(Color(0xFF52B765), Offset(w * 0.35f, h * 0.31f), Size(w * 0.10f, h * 0.05f))
        val carrot = Path().apply {
            moveTo(w * 0.58f, h * 0.38f)
            lineTo(w * 0.79f, h * 0.44f)
            lineTo(w * 0.62f, h * 0.66f)
            close()
        }
        drawPath(carrot, Color(0xFFFF8C24))
        drawClayOval(Offset(w * 0.69f, h * 0.27f), Size(w * 0.10f, h * 0.14f), Color(0xFF52B765))
        val basket = Path().apply {
            moveTo(w * 0.14f, h * 0.54f)
            lineTo(w * 0.86f, h * 0.54f)
            lineTo(w * 0.75f, h * 0.85f)
            lineTo(w * 0.25f, h * 0.85f)
            close()
        }
        drawPath(basket, Brush.verticalGradient(listOf(Color(0xFFE0A463), Color(0xFFA66832))))
        drawRoundRect(Color(0xFFF3C68F), Offset(w * 0.12f, h * 0.51f), Size(w * 0.76f, h * 0.075f), CornerRadius(w * 0.04f, w * 0.04f))
        for (bx in listOf(0.34f, 0.50f, 0.66f)) {
            drawLine(Color(0xFF8C5223), Offset(w * bx, h * 0.59f), Offset(w * bx, h * 0.83f), strokeWidth = (w * 0.024f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
        }
    }
}

/** 17. 气象小博士：七彩弯弯彩虹桥 + 金色微笑大太阳 + 软绵绵白云与晶莹水滴 */
@Composable
fun WeatherWizardStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.72f, h * 0.09f, alpha = 0.16f)
        val rainbowBands = listOf(
            Color(0xFFFF595E) to 0.00f,
            Color(0xFFFFCA3A) to 0.055f,
            Color(0xFF8AC926) to 0.11f,
            Color(0xFF38B6FF) to 0.165f
        )
        rainbowBands.forEach { (bandColor, inset) ->
            drawArc(
                color = bandColor,
                startAngle = 185f,
                sweepAngle = 170f,
                useCenter = false,
                topLeft = Offset(w * (0.14f + inset), h * (0.20f + inset)),
                size = Size(w * (0.72f - inset * 2f), h * (0.68f - inset * 2f)),
                style = Stroke(width = (w * 0.055f).coerceAtLeast(2f), cap = StrokeCap.Round)
            )
        }
        val sunCenter = Offset(w * 0.70f, h * 0.30f)
        for (i in 0 until 8) {
            val a = (i * 45.0) * PI / 180.0
            drawLine(
                color = Color(0xFFFFB703),
                start = Offset(sunCenter.x + (w * 0.16f * cos(a)).toFloat(), sunCenter.y + (h * 0.16f * sin(a)).toFloat()),
                end = Offset(sunCenter.x + (w * 0.22f * cos(a)).toFloat(), sunCenter.y + (h * 0.22f * sin(a)).toFloat()),
                strokeWidth = (w * 0.032f).coerceAtLeast(1.2f),
                cap = StrokeCap.Round
            )
        }
        drawClaySphere(sunCenter, w * 0.15f, Color(0xFFFFD43B))
        drawProportionalCuteFace(sunCenter, w * 0.082f)
        val cloudWhite = Color(0xFFFFFEFA)
        drawClaySphere(Offset(w * 0.26f, h * 0.65f), w * 0.13f, cloudWhite)
        drawClaySphere(Offset(w * 0.42f, h * 0.60f), w * 0.165f, cloudWhite)
        drawClaySphere(Offset(w * 0.58f, h * 0.66f), w * 0.125f, cloudWhite)
        drawClayOval(Offset(w * 0.20f, h * 0.64f), Size(w * 0.46f, h * 0.16f), cloudWhite)
        drawClayOval(Offset(w * 0.34f, h * 0.80f), Size(w * 0.07f, h * 0.10f), Color(0xFF4CC9F0))
        drawClayOval(Offset(w * 0.50f, h * 0.81f), Size(w * 0.07f, h * 0.10f), Color(0xFF4CC9F0))
    }
}

/** 6. 躲猫猫小兔：从缀满小黄花的翠绿灌木丛后欢快探头露长耳朵的小白兔 */
@Composable
private fun PeekBunnyStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val whiteFur = Color(0xFFFFFCF7)
        val pinkEar = Color(0xFFFF9EBB)
        val earStroke = (w * 0.022f).coerceAtLeast(1.1f)
        rotate(-11f, pivot = Offset(w * 0.37f, h * 0.30f)) {
            drawClayOval(Offset(w * 0.28f, h * 0.05f), Size(w * 0.16f, h * 0.38f), whiteFur, highlightAlpha = 0.3f)
            drawOval(Color(0xFFE6D8CA), Offset(w * 0.28f, h * 0.05f), Size(w * 0.16f, h * 0.38f), style = Stroke(earStroke))
            drawOval(pinkEar, Offset(w * 0.32f, h * 0.11f), Size(w * 0.08f, h * 0.24f))
        }
        rotate(11f, pivot = Offset(w * 0.63f, h * 0.30f)) {
            drawClayOval(Offset(w * 0.56f, h * 0.05f), Size(w * 0.16f, h * 0.38f), whiteFur, highlightAlpha = 0.3f)
            drawOval(Color(0xFFE6D8CA), Offset(w * 0.56f, h * 0.05f), Size(w * 0.16f, h * 0.38f), style = Stroke(earStroke))
            drawOval(pinkEar, Offset(w * 0.60f, h * 0.11f), Size(w * 0.08f, h * 0.24f))
        }
        drawClaySphere(Offset(w * 0.50f, h * 0.50f), w * 0.25f, whiteFur)
        drawProportionalCuteFace(Offset(w * 0.50f, h * 0.49f), w * 0.135f, eyeColor = OutlineWarm)
        drawCircle(Color(0xFFFF7597), radius = w * 0.032f, center = Offset(w * 0.50f, h * 0.50f))

        drawClaySphere(Offset(w * 0.26f, h * 0.77f), w * 0.19f, Color(0xFF40916C))
        drawClaySphere(Offset(w * 0.74f, h * 0.77f), w * 0.19f, Color(0xFF40916C))
        drawClaySphere(Offset(w * 0.50f, h * 0.75f), w * 0.23f, Color(0xFF52B788))
        drawClayOval(Offset(w * 0.28f, h * 0.58f), Size(w * 0.13f, h * 0.10f), whiteFur)
        drawClayOval(Offset(w * 0.59f, h * 0.58f), Size(w * 0.13f, h * 0.10f), whiteFur)
        drawClaySphere(Offset(w * 0.32f, h * 0.80f), w * 0.038f, StarGold)
        drawClaySphere(Offset(w * 0.69f, h * 0.78f), w * 0.038f, Color(0xFFFFB3C6))
    }
}

/** 7. 巧手小木匠：红三角尖屋顶 + 暖黄正方形木屋 + 绿圆轮与小木槌 */
@Composable
private fun ShapeCarpenterStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.5f, h * 0.90f, w * 0.68f, h * 0.10f, alpha = 0.16f)
        drawClayRoundBlock(
            topLeft = Offset(w * 0.20f, h * 0.42f),
            blockSize = Size(w * 0.44f, h * 0.42f),
            baseColor = Color(0xFFFFCA3A),
            cornerRadius = w * 0.08f
        )
        val roof = Path().apply {
            moveTo(w * 0.42f, h * 0.12f)
            lineTo(w * 0.13f, h * 0.44f)
            lineTo(w * 0.71f, h * 0.44f)
            close()
        }
        drawPath(
            path = roof,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFF8585), Color(0xFFEF5B5B), Color(0xFFC23B3B)),
                start = Offset(w * 0.24f, h * 0.14f),
                end = Offset(w * 0.66f, h * 0.44f)
            )
        )
        val winCr = CornerRadius(w * 0.04f, w * 0.04f)
        drawRoundRect(Color(0xFF4CC9F0), Offset(w * 0.33f, h * 0.52f), Size(w * 0.18f, h * 0.18f), winCr)
        drawRoundRect(Color.White, Offset(w * 0.33f, h * 0.52f), Size(w * 0.18f, h * 0.18f), winCr, style = Stroke((w * 0.024f).coerceAtLeast(1.2f)))
        drawClaySphere(Offset(w * 0.70f, h * 0.72f), w * 0.16f, Color(0xFF52B788))
        drawCircle(Color.White, radius = w * 0.055f, center = Offset(w * 0.70f, h * 0.72f))
        rotate(28f, pivot = Offset(w * 0.76f, h * 0.34f)) {
            drawRoundRect(Color(0xFF8D5B38), Offset(w * 0.73f, h * 0.28f), Size(w * 0.06f, h * 0.28f), CornerRadius(w * 0.03f, w * 0.03f))
            drawClayRoundBlock(Offset(w * 0.64f, h * 0.17f), Size(w * 0.24f, h * 0.14f), Color(0xFFC98A4B), cornerRadius = w * 0.05f)
        }
    }
}

/** 8. 果果小刺猬：背着三颗红亮浆果的微笑小刺猬 */
@Composable
private fun BerryHedgehogStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.89f, w * 0.70f, h * 0.11f, alpha = 0.18f)
        val spineDark = Color(0xFF7D5337)
        val spineMid = Color(0xFFA06D4B)
        for (i in 0..8) {
            val a = (-158.0 + i * 17.5) * PI / 180.0
            val cx = w * 0.43f + (w * 0.25f * cos(a)).toFloat()
            val cy = h * 0.63f + (h * 0.31f * sin(a)).toFloat()
            drawClaySphere(Offset(cx, cy), w * 0.088f, if (i % 2 == 0) spineDark else spineMid)
        }
        drawClayOval(Offset(w * 0.16f, h * 0.38f), Size(w * 0.54f, h * 0.46f), spineMid, highlightAlpha = 0.22f)
        val snout = Path().apply {
            moveTo(w * 0.56f, h * 0.46f)
            quadraticTo(w * 0.89f, h * 0.57f, w * 0.87f, h * 0.69f)
            quadraticTo(w * 0.72f, h * 0.84f, w * 0.52f, h * 0.81f)
            close()
        }
        drawPath(
            snout,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF7EB), Color(0xFFFFE6C7)),
                start = Offset(w * 0.56f, h * 0.48f),
                end = Offset(w * 0.86f, h * 0.80f)
            )
        )
        drawCircle(OutlineWarm, radius = w * 0.032f, center = Offset(w * 0.69f, h * 0.59f))
        drawCircle(Color.White, radius = w * 0.012f, center = Offset(w * 0.68f, h * 0.58f))
        drawClaySphere(Offset(w * 0.86f, h * 0.67f), w * 0.040f, OutlineWarm)
        drawCircle(Color(0xFFFF8FAB).copy(alpha = 0.75f), radius = w * 0.038f, center = Offset(w * 0.65f, h * 0.69f))
        drawArc(
            color = OutlineWarm,
            startAngle = 15f,
            sweepAngle = 135f,
            useCenter = false,
            topLeft = Offset(w * 0.67f, h * 0.69f),
            size = Size(w * 0.10f, h * 0.06f),
            style = Stroke(width = (w * 0.020f).coerceAtLeast(1.1f), cap = StrokeCap.Round)
        )
        listOf(
            Offset(w * 0.28f, h * 0.34f),
            Offset(w * 0.45f, h * 0.26f),
            Offset(w * 0.60f, h * 0.35f)
        ).forEach { pt ->
            drawCircle(Color.White, radius = w * 0.082f, center = pt)
            drawClaySphere(pt, w * 0.072f, Color(0xFFE63956))
            drawOval(Color(0xFF52B788), Offset(pt.x - w * 0.01f, pt.y - h * 0.092f), Size(w * 0.056f, h * 0.034f))
        }
    }
}

/** 9. 规律小火车长：红金蒸汽火车头 + 规律彩云烟团 + 金星列车长徽章 */
@Composable
private fun PatternCaptainStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.74f, h * 0.09f, alpha = 0.17f)
        drawClaySphere(Offset(w * 0.25f, h * 0.22f), w * 0.075f, Color(0xFFFF8FAB))
        drawClaySphere(Offset(w * 0.39f, h * 0.14f), w * 0.068f, StarGold)
        drawClaySphere(Offset(w * 0.53f, h * 0.10f), w * 0.056f, Color(0xFF4CC9F0))
        drawClayRoundBlock(Offset(w * 0.20f, h * 0.29f), Size(w * 0.13f, h * 0.20f), Color(0xFF3D405B), cornerRadius = w * 0.04f)
        drawRoundRect(StarGold, Offset(w * 0.18f, h * 0.26f), Size(w * 0.17f, h * 0.06f), CornerRadius(w * 0.03f, w * 0.03f))
        drawClayRoundBlock(Offset(w * 0.48f, h * 0.27f), Size(w * 0.38f, h * 0.47f), Color(0xFFD64550), cornerRadius = w * 0.09f)
        drawRoundRect(Color(0xFFF6C445), Offset(w * 0.45f, h * 0.24f), Size(w * 0.44f, h * 0.07f), CornerRadius(w * 0.04f, w * 0.04f))
        drawClayRoundBlock(Offset(w * 0.14f, h * 0.43f), Size(w * 0.44f, h * 0.31f), Color(0xFFEF646E), cornerRadius = w * 0.10f)
        drawRoundRect(Color(0xFFD8F3FA), Offset(w * 0.56f, h * 0.35f), Size(w * 0.22f, h * 0.18f), CornerRadius(w * 0.05f, w * 0.05f))
        drawFourPointSparkle(Offset(w * 0.34f, h * 0.58f), w * 0.075f, StarGold)
        val bumper = Path().apply {
            moveTo(w * 0.14f, h * 0.60f)
            lineTo(w * 0.05f, h * 0.76f)
            lineTo(w * 0.16f, h * 0.76f)
            close()
        }
        drawPath(bumper, StarGold)
        drawClaySphere(Offset(w * 0.28f, h * 0.78f), w * 0.115f, Color(0xFF3D405B))
        drawCircle(StarGold, radius = w * 0.045f, center = Offset(w * 0.28f, h * 0.78f))
        drawClaySphere(Offset(w * 0.66f, h * 0.78f), w * 0.130f, Color(0xFF3D405B))
        drawCircle(StarGold, radius = w * 0.052f, center = Offset(w * 0.66f, h * 0.78f))
    }
}

/** 10. 森林小侦探：暖棕猎鹿侦探帽 + 金边放大镜 + 镜内梅花小脚印线索 */
@Composable
private fun ForestDetectiveStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.62f, h * 0.09f, alpha = 0.16f)
        drawClayOval(Offset(w * 0.12f, h * 0.26f), Size(w * 0.64f, h * 0.13f), Color(0xFFA66E38), highlightAlpha = 0.2f)
        drawArc(
            brush = Brush.verticalGradient(listOf(Color(0xFFE7B37C), Color(0xFFB57B45))),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.20f, h * 0.08f),
            size = Size(w * 0.48f, h * 0.42f)
        )
        drawRoundRect(Color(0xFF2D8A68), Offset(w * 0.22f, h * 0.25f), Size(w * 0.44f, h * 0.06f), CornerRadius(w * 0.03f, w * 0.03f))
        drawClaySphere(Offset(w * 0.44f, h * 0.09f), w * 0.038f, StarGold)

        drawLine(
            color = Color(0xFF7D4F2B),
            start = Offset(w * 0.61f, h * 0.67f),
            end = Offset(w * 0.85f, h * 0.86f),
            strokeWidth = w * 0.10f,
            cap = StrokeCap.Round
        )
        val lensCenter = Offset(w * 0.45f, h * 0.57f)
        val lensR = w * 0.24f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, Color(0xFFD8F3FF), Color(0xFFB3E5FC)),
                center = lensCenter + Offset(-lensR * 0.25f, -lensR * 0.25f),
                radius = (lensR * 1.4f).coerceAtLeast(1f)
            ),
            radius = lensR,
            center = lensCenter
        )
        drawOval(Color(0xFF2D8A68), Offset(lensCenter.x - w * 0.065f, lensCenter.y - h * 0.01f), Size(w * 0.13f, h * 0.10f))
        listOf(-0.07f to -0.06f, 0.0f to -0.085f, 0.07f to -0.06f).forEach { (dx, dy) ->
            drawCircle(Color(0xFF2D8A68), radius = w * 0.026f, center = Offset(lensCenter.x + w * dx, lensCenter.y + h * dy))
        }
        drawArc(
            color = Color.White.copy(alpha = 0.78f),
            startAngle = 205f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = Offset(lensCenter.x - lensR * 0.74f, lensCenter.y - lensR * 0.74f),
            size = Size(lensR * 1.48f, lensR * 1.48f),
            style = Stroke(width = (w * 0.036f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
        )
        drawCircle(StarGold, radius = lensR, center = lensCenter, style = Stroke(width = w * 0.055f))
    }
}

/** 11. 渡河小船长：戴白蓝水手帽的小青蛙船长驾驶木船乘风破浪 */
@Composable
private fun RiverCaptainStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val frogGreen = Color(0xFF57B868)
        drawClaySphere(Offset(w * 0.37f, h * 0.30f), w * 0.085f, frogGreen)
        drawClaySphere(Offset(w * 0.63f, h * 0.30f), w * 0.085f, frogGreen)
        drawClaySphere(Offset(w * 0.50f, h * 0.42f), w * 0.21f, frogGreen)
        drawCircle(Color.White, radius = w * 0.048f, center = Offset(w * 0.37f, h * 0.30f))
        drawCircle(Color.White, radius = w * 0.048f, center = Offset(w * 0.63f, h * 0.30f))
        drawCircle(OutlineWarm, radius = w * 0.026f, center = Offset(w * 0.37f, h * 0.30f))
        drawCircle(OutlineWarm, radius = w * 0.026f, center = Offset(w * 0.63f, h * 0.30f))
        drawCircle(Color.White, radius = w * 0.010f, center = Offset(w * 0.36f, h * 0.29f))
        drawCircle(Color.White, radius = w * 0.010f, center = Offset(w * 0.62f, h * 0.29f))
        drawArc(
            color = OutlineWarm,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.42f, h * 0.39f),
            size = Size(w * 0.16f, h * 0.09f),
            style = Stroke(width = (w * 0.024f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )
        drawClayRoundBlock(Offset(w * 0.33f, h * 0.09f), Size(w * 0.34f, h * 0.14f), Color.White, cornerRadius = w * 0.07f)
        drawRoundRect(Color(0xFF1D4E89), Offset(w * 0.31f, h * 0.19f), Size(w * 0.38f, h * 0.06f), CornerRadius(w * 0.03f, w * 0.03f))
        drawClaySphere(Offset(w * 0.50f, h * 0.15f), w * 0.026f, StarGold)

        val hull = Path().apply {
            moveTo(w * 0.10f, h * 0.55f)
            lineTo(w * 0.90f, h * 0.55f)
            lineTo(w * 0.76f, h * 0.80f)
            lineTo(w * 0.24f, h * 0.80f)
            close()
        }
        drawPath(hull, brush = Brush.verticalGradient(listOf(Color(0xFFE6AD78), Color(0xFFA66332))))
        drawRoundRect(Color(0xFFF3C697), Offset(w * 0.09f, h * 0.53f), Size(w * 0.82f, h * 0.05f), CornerRadius(w * 0.025f, w * 0.025f))
        drawCircle(StarGold, radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.67f), style = Stroke(width = (w * 0.036f).coerceAtLeast(1.3f)))
        drawClaySphere(Offset(w * 0.50f, h * 0.67f), w * 0.032f, StarGold)

        drawRoundRect(Color(0xFF3CAED8), Offset(w * 0.14f, h * 0.78f), Size(w * 0.72f, h * 0.10f), CornerRadius(w * 0.08f, w * 0.08f))
        drawRoundRect(Color(0xFF90E0EF), Offset(w * 0.24f, h * 0.82f), Size(w * 0.52f, h * 0.05f), CornerRadius(w * 0.05f, w * 0.05f))
    }
}

/** 12. 迷宫小探险家：金色指北寻宝罗盘 + 香甜金蜂蜜罐 */
@Composable
private fun MazeExplorerStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.68f, h * 0.09f, alpha = 0.17f)
        val compCenter = Offset(w * 0.40f, h * 0.52f)
        val compR = w * 0.28f
        drawClaySphere(compCenter, compR + w * 0.03f, Color(0xFFE09F24))
        drawCircle(Color(0xFFFFFBF0), radius = compR * 0.84f, center = compCenter)
        drawCircle(
            color = StarGold,
            radius = w * 0.06f,
            center = Offset(compCenter.x, compCenter.y - compR - w * 0.025f),
            style = Stroke(width = (w * 0.032f).coerceAtLeast(1.2f))
        )
        val northNeedle = Path().apply {
            moveTo(compCenter.x, compCenter.y - compR * 0.68f)
            lineTo(compCenter.x - compR * 0.22f, compCenter.y)
            lineTo(compCenter.x + compR * 0.22f, compCenter.y)
            close()
        }
        val southNeedle = Path().apply {
            moveTo(compCenter.x, compCenter.y + compR * 0.68f)
            lineTo(compCenter.x - compR * 0.22f, compCenter.y)
            lineTo(compCenter.x + compR * 0.22f, compCenter.y)
            close()
        }
        drawPath(northNeedle, Color(0xFFEF5B5B))
        drawPath(southNeedle, Color(0xFF3CAED8))
        drawClaySphere(compCenter, w * 0.045f, StarGold)

        val potLeft = w * 0.56f
        val potTop = h * 0.50f
        drawClayRoundBlock(Offset(potLeft, potTop), Size(w * 0.32f, h * 0.34f), Color(0xFFFFB703), cornerRadius = w * 0.11f)
        drawRoundRect(Color(0xFFFFE98A), Offset(potLeft + w * 0.03f, potTop + h * 0.04f), Size(w * 0.26f, h * 0.09f), CornerRadius(w * 0.05f, w * 0.05f))
        drawClayRoundBlock(Offset(potLeft - w * 0.02f, potTop - h * 0.06f), Size(w * 0.36f, h * 0.095f), Color(0xFFB56E3B), cornerRadius = w * 0.045f)
        drawFourPointSparkle(Offset(w * 0.78f, h * 0.24f), w * 0.08f, StarGold)
    }
}

/** 13. 动物小博士：蓬松太阳鬃毛微笑小狮子 + 森林探险嫩叶徽章 */
@Composable
fun SafariLionStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.90f, w * 0.66f, h * 0.09f, alpha = 0.17f)
        val center = Offset(w * 0.50f, h * 0.49f)
        val maneOrange = Color(0xFFE6832C)
        val maneWarm = Color(0xFFF39C38)
        for (i in 0 until 12) {
            val a = (i * 30.0) * PI / 180.0
            val mx = center.x + (w * 0.27f * cos(a)).toFloat()
            val my = center.y + (h * 0.27f * sin(a)).toFloat()
            drawClaySphere(Offset(mx, my), w * 0.115f, if (i % 2 == 0) maneOrange else maneWarm)
        }
        drawClaySphere(Offset(w * 0.30f, h * 0.27f), w * 0.095f, Color(0xFFF8C662))
        drawClaySphere(Offset(w * 0.70f, h * 0.27f), w * 0.095f, Color(0xFFF8C662))
        drawCircle(Color(0xFFFF9EBB), radius = w * 0.045f, center = Offset(w * 0.30f, h * 0.27f))
        drawCircle(Color(0xFFFF9EBB), radius = w * 0.045f, center = Offset(w * 0.70f, h * 0.27f))
        drawClaySphere(center, w * 0.245f, Color(0xFFFFD573))
        drawClayOval(Offset(w * 0.36f, h * 0.51f), Size(w * 0.28f, h * 0.17f), Color(0xFFFFF6DE), highlightAlpha = 0.3f)
        drawProportionalCuteFace(Offset(w * 0.50f, h * 0.47f), w * 0.125f, eyeColor = OutlineWarm)
        drawClayOval(Offset(w * 0.455f, h * 0.50f), Size(w * 0.09f, h * 0.06f), Color(0xFFB55D35))
        drawOval(Color(0xFF3E9C66), Offset(w * 0.67f, h * 0.72f), Size(w * 0.20f, h * 0.12f))
        drawOval(Color(0xFF63C789), Offset(w * 0.72f, h * 0.65f), Size(w * 0.16f, h * 0.11f))
    }
}

/** 14. 救援小车长：亮红圆润消防救援车 + 云梯 + 闪亮蓝警灯 */
@Composable
fun RescueFiretruckStickerIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawPictureBookGroundShadow(w * 0.50f, h * 0.89f, w * 0.76f, h * 0.09f, alpha = 0.18f)
        // 顶部白色云梯
        drawRoundRect(Color(0xFFFFFDF8), Offset(w * 0.14f, h * 0.21f), Size(w * 0.46f, h * 0.10f), CornerRadius(w * 0.04f, w * 0.04f))
        drawRoundRect(Color(0xFFD6CFC2), Offset(w * 0.14f, h * 0.21f), Size(w * 0.46f, h * 0.10f), CornerRadius(w * 0.04f, w * 0.04f), style = Stroke((w * 0.022f).coerceAtLeast(1.1f)))
        for (rx in listOf(0.22f, 0.32f, 0.42f, 0.52f)) {
            drawLine(Color(0xFFD6CFC2), Offset(w * rx, h * 0.22f), Offset(w * rx, h * 0.30f), strokeWidth = (w * 0.022f).coerceAtLeast(1.1f))
        }
        // 车顶蓝警灯与星芒
        drawClaySphere(Offset(w * 0.70f, h * 0.24f), w * 0.068f, Color(0xFF38B6FF))
        drawFourPointSparkle(Offset(w * 0.82f, h * 0.17f), w * 0.065f, StarGold)
        // 红色车身与车头
        drawClayRoundBlock(Offset(w * 0.10f, h * 0.33f), Size(w * 0.50f, h * 0.41f), Color(0xFFE63946), cornerRadius = w * 0.08f)
        drawClayRoundBlock(Offset(w * 0.54f, h * 0.30f), Size(w * 0.35f, h * 0.44f), Color(0xFFF2545B), cornerRadius = w * 0.09f)
        // 金色车身救援条纹与天蓝前挡风窗
        drawRoundRect(StarGold, Offset(w * 0.12f, h * 0.55f), Size(w * 0.75f, h * 0.065f), CornerRadius(w * 0.03f, w * 0.03f))
        drawRoundRect(Color(0xFFD8F3FF), Offset(w * 0.62f, h * 0.37f), Size(w * 0.21f, h * 0.16f), CornerRadius(w * 0.045f, w * 0.045f))
        // 前后大圆车轮
        drawClaySphere(Offset(w * 0.28f, h * 0.76f), w * 0.12f, Color(0xFF343A40))
        drawCircle(Color(0xFFFFFDF8), radius = w * 0.052f, center = Offset(w * 0.28f, h * 0.76f))
        drawClaySphere(Offset(w * 0.70f, h * 0.76f), w * 0.12f, Color(0xFF343A40))
        drawCircle(Color(0xFFFFFDF8), radius = w * 0.052f, center = Offset(w * 0.70f, h * 0.76f))
    }
}

private fun DrawScope.drawScallopedStickerSeal(accentColor: Color) {
    val cx = size.width * 0.5f
    val cy = size.height * 0.5f
    val baseR = size.minDimension * 0.425f
    val lobeR = size.minDimension * 0.088f
    val count = 16

    drawCircle(
        color = Color(0xFF3A2A1E).copy(alpha = 0.18f),
        radius = baseR + lobeR * 0.55f,
        center = Offset(cx, cy + 6f)
    )
    for (i in 0 until count) {
        val a = (i * 360.0 / count) * PI / 180.0
        val lx = cx + (baseR * cos(a)).toFloat()
        val ly = cy + (baseR * sin(a)).toFloat()
        drawCircle(
            color = CreamBorder.copy(alpha = 0.85f),
            radius = lobeR + 1.8f,
            center = Offset(lx, ly + 3f)
        )
    }

    val dieCutWhite = Color(0xFFFFFEFA)
    drawCircle(color = dieCutWhite, radius = baseR + lobeR * 0.35f, center = Offset(cx, cy))
    for (i in 0 until count) {
        val a = (i * 360.0 / count) * PI / 180.0
        val lx = cx + (baseR * cos(a)).toFloat()
        val ly = cy + (baseR * sin(a)).toFloat()
        drawCircle(color = dieCutWhite, radius = lobeR, center = Offset(lx, ly))
    }

    drawCircle(
        color = lerp(accentColor, StarGold, 0.5f).copy(alpha = 0.35f),
        radius = baseR * 0.96f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawSunburstRays(
    center: Offset,
    radius: Float,
    rayCount: Int,
    color: Color
) {
    val stepDeg = 360.0 / rayCount
    val halfSweep = stepDeg * 0.22
    val path = Path().apply {
        for (i in 0 until rayCount) {
            val a1 = (i * stepDeg - halfSweep) * PI / 180.0
            val a2 = (i * stepDeg + halfSweep) * PI / 180.0
            moveTo(center.x, center.y)
            lineTo(center.x + (radius * cos(a1)).toFloat(), center.y + (radius * sin(a1)).toFloat())
            lineTo(center.x + (radius * cos(a2)).toFloat(), center.y + (radius * sin(a2)).toFloat())
            close()
        }
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color
) {
    val waist = radius * 0.26f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + waist, center.y - waist)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + waist, center.y + waist)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - waist, center.y + waist)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - waist, center.y - waist)
        close()
    }
    drawPath(path, color = color)
}
