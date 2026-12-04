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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.ChildProfile
import com.example.tvgame.data.KidsProgress
import com.example.tvgame.data.ProfileAvatar
import com.example.tvgame.i18n.AppStringsProvider
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.formatAgeRange
import com.example.tvgame.plugin.music.CuteDrumIllustration
import com.example.tvgame.ui.components.CuteFruitIllustration
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.KidsLevelTopBar
import com.example.tvgame.ui.components.LittleBearAvatar
import com.example.tvgame.ui.components.MascotPromptBubble
import com.example.tvgame.ui.components.RemoteGuideBar
import com.example.tvgame.ui.components.StorybookTvScaffold
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.StarGold
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.delay

private enum class ProfileMode {
    SELECT,
    CREATE,
    PARENT_GATE,
    MANAGE_PICK,
    MANAGE_EDIT
}

/**
 * 家庭多孩子档案切换、新建与家长验证管理页：
 * - 普通模式：零键盘切换或添加新宝宝
 * - 家长管理模式：通过简单算式验证后，可修改任意宝宝年龄或安全删除档案（至少保留 1 个档案）
 */
@Composable
fun ProfilePickerScreen(
    progress: KidsProgress,
    audioManager: KidsAudioManager,
    onSelectProfile: (ChildProfile) -> Unit,
    onAddProfile: (ProfileAvatar, Int) -> Unit,
    onUpdateProfileAge: (profileId: String, newAge: Int) -> Unit,
    onDeleteProfile: (profileId: String) -> Unit,
    onBack: () -> Unit
) {
    val lang = progress.language
    val strings = AppStringsProvider.get(lang)
    var mode by remember { mutableStateOf(ProfileMode.SELECT) }
    var selectedAvatar by remember { mutableStateOf(ProfileAvatar.SHEEP) }
    var selectedAge by remember { mutableIntStateOf(3) }
    var editingProfile by remember { mutableStateOf<ChildProfile?>(null) }
    var editingAge by remember { mutableIntStateOf(4) }

    // 家长验证算式状态
    var gateA by remember { mutableIntStateOf(7) }
    var gateB by remember { mutableIntStateOf(5) }
    var gateError by remember { mutableStateOf<String?>(null) }

    val firstFocus = remember(mode, editingProfile?.id) { FocusRequester() }

    BackHandler {
        when (mode) {
            ProfileMode.SELECT -> onBack()
            ProfileMode.MANAGE_EDIT -> mode = ProfileMode.MANAGE_PICK
            else -> mode = ProfileMode.SELECT
        }
    }

    LaunchedEffect(mode, lang) {
        val voice = when (mode) {
            ProfileMode.SELECT -> LocalizedText("现在是谁在玩呀？选一个宝宝头像，或者添加新宝宝！", "Who is playing today? Pick a profile or add a child!").get(lang)
            ProfileMode.CREATE -> LocalizedText("选一个可爱头像和宝宝年龄，就可以创建新档案啦！", "Pick a cute avatar and age to add a child!").get(lang)
            ProfileMode.PARENT_GATE -> LocalizedText("请爸爸妈妈算一算，验证通过后即可修改或删除宝宝档案。", "Parent check! Solve the sum to manage profiles.").get(lang)
            ProfileMode.MANAGE_PICK -> LocalizedText("家长管理模式：请选择要修改年龄或删除的宝宝档案。", "Parent mode: pick a profile to edit age or delete.").get(lang)
            ProfileMode.MANAGE_EDIT -> LocalizedText("请选择新的年龄保存，或删除该档案。", "Pick a new age to save, or delete this profile.").get(lang)
        }
        audioManager.speak(voice)
        delay(120L)
        runCatching { firstFocus.requestFocus() }
    }

    StorybookTvScaffold {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            KidsLevelTopBar(
                islandTitle = LocalizedText("家庭宝宝档案", "Family Profiles", "かぞくプロフィール", "가족 프로필", "Perfiles", "Profils").get(lang),
                accentColor = if (mode == ProfileMode.MANAGE_PICK || mode == ProfileMode.MANAGE_EDIT) IslandColorMain else IslandHomeMain,
                earnedStars = progress.profiles.size,
                totalStars = 4
            )

            when (mode) {
                ProfileMode.SELECT -> {
                    MascotPromptBubble(
                        title = LocalizedText("今天是谁来探险呀？", "Who is playing today?", "きょうはだれがあそぶ？", "오늘은 누가 놀까요?", "¿Quién juega hoy?", "Qui joue aujourd'hui ?").get(lang),
                        subtitle = LocalizedText("每个宝宝都有自己独立的星星、贴纸和适龄推荐", "Each child keeps their own stars, stickers & age fit", "それぞれ別のほしとシールを保存します", "아이마다 별과 스티커가 따로 저장돼요").get(lang),
                        accentColor = IslandHomeMain
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemsIndexed(progress.profiles, key = { _, p -> p.id }) { idx, profile ->
                            val isActive = profile.id == progress.activeProfile.id
                            ToyFocusCard(
                                modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                    .width(196.dp)
                                    .height(224.dp),
                                baseColor = CreamCard,
                                depthColor = if (isActive) FocusRingGold else CreamBorder,
                                cornerRadius = 32.dp,
                                focusedScale = 1.10f,
                                selectedRingColor = if (isActive) IslandHomeMain else null,
                                onFocused = {
                                    audioManager.playFocusTick()
                                    audioManager.speak("${profile.name}，${formatAgeRange(profile.age..profile.age, lang)}")
                                },
                                onSelected = { onSelectProfile(profile) }
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (isActive) {
                                        Text(
                                            text = LocalizedText("当前", "Active", "選択中", "현재").get(lang),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(12.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(IslandHomeMain)
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        ProfileAvatarArt(profile.avatar, modifier = Modifier.size(96.dp))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = profile.name,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextWarmDark
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = formatAgeRange(profile.age..profile.age, lang),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = IslandNumberMain
                                        )
                                    }
                                }
                            }
                        }

                        if (progress.profiles.size < 4) {
                            item(key = "add_child") {
                                ToyFocusCard(
                                    modifier = Modifier
                                        .width(196.dp)
                                        .height(224.dp),
                                    baseColor = Color(0xFFF3EFE3),
                                    depthColor = CreamBorder,
                                    cornerRadius = 32.dp,
                                    focusedScale = 1.10f,
                                    onFocused = { audioManager.playFocusTick() },
                                    onSelected = { mode = ProfileMode.CREATE }
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(76.dp)
                                                .clip(CircleShape)
                                                .background(IslandHomeMain.copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = "+", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = IslandHomeMain)
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = LocalizedText("添加新宝宝", "Add Child", "ついかする", "아이 추가", "Añadir niño", "Ajouter").get(lang),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextWarmDark
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 家长管理入口（修改年龄 / 删除档案）
                    ToyFocusCard(
                        modifier = Modifier
                            .width(300.dp)
                            .height(54.dp),
                        baseColor = Color(0xFFFFF4E0),
                        depthColor = FocusRingGold.copy(alpha = 0.55f),
                        cornerRadius = 24.dp,
                        focusedScale = 1.07f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            gateA = (6..9).random()
                            gateB = (4..8).random()
                            gateError = null
                            mode = ProfileMode.PARENT_GATE
                        }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = LocalizedText("🔒 家长管理（修改年龄 / 删除）", "🔒 Parent Manage (Edit / Delete)", "🔒 保護者管理（編集・削除）", "🔒 보호자 관리 (나이 수정 / 삭제)").get(lang),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                        }
                    }
                }

                ProfileMode.CREATE -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = LocalizedText("1. 选一个可爱头像", "1. Pick a cute avatar").get(lang),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            ProfileAvatar.entries.forEachIndexed { idx, avatar ->
                                ToyFocusCard(
                                    modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                        .width(124.dp)
                                        .height(112.dp),
                                    baseColor = CreamCard,
                                    depthColor = CreamBorder,
                                    cornerRadius = 26.dp,
                                    selectedRingColor = if (selectedAvatar == avatar) StarGold else null,
                                    onFocused = { audioManager.playFocusTick() },
                                    onSelected = { selectedAvatar = avatar }
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        ProfileAvatarArt(avatar, modifier = Modifier.size(76.dp))
                                    }
                                }
                            }
                        }

                        Text(
                            text = LocalizedText("2. 选宝宝年龄", "2. Pick child's age").get(lang),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            (2..6).forEach { age ->
                                ToyFocusCard(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(62.dp),
                                    baseColor = if (selectedAge == age) Color(0xFFFFF3CC) else CreamCard,
                                    depthColor = CreamBorder,
                                    cornerRadius = 20.dp,
                                    selectedRingColor = if (selectedAge == age) IslandNumberMain else null,
                                    onFocused = { audioManager.playFocusTick() },
                                    onSelected = { selectedAge = age }
                                ) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(text = "$age", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextWarmDark)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                audioManager.playSuccessChime()
                                onAddProfile(selectedAvatar, selectedAge)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = IslandHomeMain),
                            shape = RoundedCornerShape(26.dp),
                            modifier = Modifier
                                .height(56.dp)
                                .width(260.dp)
                        ) {
                            Text(
                                text = LocalizedText("完成创建并进入 (OK)", "Create & Play (OK)").get(lang),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                ProfileMode.PARENT_GATE -> {
                    val answer = gateA + gateB
                    val options = remember(gateA, gateB) {
                        listOf(answer - 2, answer, answer + 3).shuffled()
                    }
                    Surface(
                        color = CreamCard,
                        shape = RoundedCornerShape(34.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.76f)
                            .border(4.dp, FocusRingGold, RoundedCornerShape(34.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(30.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = strings.eyeCareGatePrompt(gateA, gateB),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                            Text(
                                text = gateError ?: LocalizedText("验证通过后可修改宝宝年龄或删除档案", "Solve to edit age or delete profiles").get(lang),
                                fontSize = 17.sp,
                                color = if (gateError != null) IslandColorMain else TextWarmMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                options.forEachIndexed { idx, value ->
                                    ToyFocusCard(
                                        modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                            .width(136.dp)
                                            .height(78.dp),
                                        baseColor = Color(0xFFF3EFE3),
                                        depthColor = CreamBorder,
                                        cornerRadius = 22.dp,
                                        focusedScale = 1.12f,
                                        onFocused = { audioManager.playFocusTick() },
                                        onSelected = {
                                            if (value == answer) {
                                                audioManager.playSuccessChime()
                                                mode = ProfileMode.MANAGE_PICK
                                            } else {
                                                gateError = strings.eyeCareWrongHint
                                                audioManager.playGentleRetry()
                                            }
                                        }
                                    ) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Text(text = "$value", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = TextWarmDark)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                ProfileMode.MANAGE_PICK -> {
                    MascotPromptBubble(
                        title = LocalizedText("家长管理：选择要编辑的宝宝档案", "Parent Manage: Select a Profile").get(lang),
                        subtitle = LocalizedText("按 OK 进入修改年龄或删除，按返回退出管理", "Press OK to edit age or delete, Back to exit").get(lang),
                        accentColor = IslandColorMain
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        itemsIndexed(progress.profiles, key = { _, p -> p.id }) { idx, profile ->
                            ToyFocusCard(
                                modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                    .width(204.dp)
                                    .height(232.dp),
                                baseColor = CreamCard,
                                depthColor = IslandColorMain.copy(alpha = 0.45f),
                                cornerRadius = 32.dp,
                                focusedScale = 1.10f,
                                onFocused = { audioManager.playFocusTick() },
                                onSelected = {
                                    editingProfile = profile
                                    editingAge = profile.age
                                    mode = ProfileMode.MANAGE_EDIT
                                }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    ProfileAvatarArt(profile.avatar, modifier = Modifier.size(96.dp))
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(text = profile.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextWarmDark)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${formatAgeRange(profile.age..profile.age, lang)} · " + LocalizedText("编辑", "Edit").get(lang),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = IslandColorMain
                                    )
                                }
                            }
                        }
                    }
                }

                ProfileMode.MANAGE_EDIT -> {
                    val target = editingProfile
                    if (target != null) {
                        val canDelete = progress.profiles.size > 1
                        Surface(
                            color = CreamCard,
                            shape = RoundedCornerShape(34.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.80f)
                                .border(4.dp, IslandColorMain.copy(alpha = 0.6f), RoundedCornerShape(34.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    ProfileAvatarArt(target.avatar, modifier = Modifier.size(68.dp))
                                    Column {
                                        Text(text = target.name, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextWarmDark)
                                        Text(
                                            text = LocalizedText("修改宝宝年龄（2–6 岁）", "Change child's age (2–6)").get(lang),
                                            fontSize = 16.sp,
                                            color = TextWarmMuted
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    (2..6).forEachIndexed { idx, age ->
                                        ToyFocusCard(
                                            modifier = (if (idx == 0) Modifier.focusRequester(firstFocus) else Modifier)
                                                .width(96.dp)
                                                .height(64.dp),
                                            baseColor = if (editingAge == age) Color(0xFFFFF3CC) else Color(0xFFF3EFE3),
                                            depthColor = CreamBorder,
                                            cornerRadius = 20.dp,
                                            selectedRingColor = if (editingAge == age) IslandNumberMain else null,
                                            onFocused = { audioManager.playFocusTick() },
                                            onSelected = { editingAge = age }
                                        ) {
                                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Text(text = "$age", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextWarmDark)
                                            }
                                        }
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                    Button(
                                        onClick = {
                                            audioManager.playSuccessChime()
                                            onUpdateProfileAge(target.id, editingAge)
                                            mode = ProfileMode.SELECT
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = IslandHomeMain),
                                        shape = RoundedCornerShape(24.dp),
                                        modifier = Modifier
                                            .height(56.dp)
                                            .width(210.dp)
                                    ) {
                                        Text(
                                            text = LocalizedText("保存年龄 (OK)", "Save Age").get(lang),
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (canDelete) {
                                        Button(
                                            onClick = {
                                                audioManager.playGentleRetry()
                                                onDeleteProfile(target.id)
                                                mode = ProfileMode.SELECT
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = IslandColorMain),
                                            shape = RoundedCornerShape(24.dp),
                                            modifier = Modifier
                                                .height(56.dp)
                                                .width(210.dp)
                                        ) {
                                            Text(
                                                text = LocalizedText("删除此档案", "Delete Profile").get(lang),
                                                fontSize = 19.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                if (!canDelete) {
                                    Text(
                                        text = LocalizedText("至少需要保留 1 个宝宝档案，无法删除最后一个", "At least 1 child profile must be kept").get(lang),
                                        fontSize = 14.sp,
                                        color = TextWarmMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            RemoteGuideBar(
                hints = listOf(
                    "◀ ▶ " + LocalizedText("切换选项", "Navigate").get(lang),
                    "● OK " + LocalizedText("确认", "Select").get(lang),
                    "↩ " + LocalizedText("返回", "Back").get(lang)
                )
            )
        }
    }
}

@Composable
fun ProfileAvatarArt(avatar: ProfileAvatar, modifier: Modifier = Modifier) {
    when (avatar) {
        ProfileAvatar.BEAR -> LittleBearAvatar(modifier = modifier)
        ProfileAvatar.SHEEP -> CuteSheepIllustration(modifier = modifier)
        ProfileAvatar.APPLE -> CuteFruitIllustration(
            fruitType = FruitType.APPLE,
            color = Color(0xFFEF5B5B),
            modifier = modifier
        )
        ProfileAvatar.DRUM -> CuteDrumIllustration(modifier = modifier)
    }
}
