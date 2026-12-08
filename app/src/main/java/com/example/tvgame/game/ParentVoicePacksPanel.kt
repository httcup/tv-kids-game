package com.example.tvgame.game

import com.example.tvgame.ui.components.StorybookSymbolText
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.audio.VoiceRawResources
import com.example.tvgame.audio.serena.SerenaAudioPackCatalog
import com.example.tvgame.audio.serena.SerenaAudioPackEntry
import com.example.tvgame.audio.serena.SerenaAudioPackManager
import com.example.tvgame.audio.serena.SerenaPackStatus
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.ui.components.ToyFocusCard
import com.example.tvgame.ui.theme.CreamBorder
import com.example.tvgame.ui.theme.CreamCard
import com.example.tvgame.ui.theme.FocusRingGold
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandHomeMain
import com.example.tvgame.ui.theme.IslandLogicMain
import com.example.tvgame.ui.theme.IslandNumberMain
import com.example.tvgame.ui.theme.TextWarmDark
import com.example.tvgame.ui.theme.TextWarmMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private val PackReadyGreen = Color(0xFF3E9C6B)
private val PackPendingAmber = Color(0xFFE08E2B)

/**
 * 家长中心 · 苏瑶（Serena）高清离线语音分包管理面板（适配 960×540dp Android TV 一屏零滚动）：
 * - 顶部展示当前 APK 构建形态（Lite 按需版 vs Full 全量版）、内置保底语音条数与 `O(1)` 内存外置音频索引实时总数；
 * - 中部三张遥控器焦点卡片分别管理：`serena_zh_courses`、`serena_en_core`、`serena_en_courses`，支持一键竞速下载、重试或释放存储空间。
 */
@Composable
fun ParentVoicePacksPanel(
    language: AppLanguage,
    audioManager: KidsAudioManager,
    onBackToMap: () -> Unit
) {
    val context = LocalContext.current
    val packManager = remember { SerenaAudioPackManager.getInstance(context) }
    val statuses by packManager.statuses.collectAsState()
    val isFullApk = remember { VoiceRawResources.isFullBundle() }
    val packs = packManager.catalog.packs
    var pendingDeletePackId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingDeletePackId) {
        if (pendingDeletePackId != null) {
            delay(3_500L)
            pendingDeletePackId = null
        }
    }

    // 仅在“已安装/未安装”集合变化时重查外置索引计数，避免下载期间每 1% 进度反复 IO 扫描
    val installedStateKey = remember(statuses) {
        statuses.entries
            .sortedBy { it.key }
            .joinToString("|") { (k, v) ->
                val tag = when (v) {
                    SerenaPackStatus.BundledInFullApk -> "F"
                    is SerenaPackStatus.Installed -> "I:${v.installedFiles}"
                    is SerenaPackStatus.Downloading -> "D"
                    is SerenaPackStatus.Failed -> "E"
                    SerenaPackStatus.NotInstalled -> "N"
                }
                "$k=$tag"
            }
    }
    var indexedExtCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(installedStateKey) {
        indexedExtCount = withContext(Dispatchers.IO) {
            ExternalContentStorage.indexedExternalAudioCount(context)
        }
    }

    val previewBtnFocus = remember { FocusRequester() }
    val downloadAllBtnFocus = remember { FocusRequester() }
    val backMapBtnFocus = remember { FocusRequester() }
    val cardFocuses = remember(packs.size) { List(packs.size) { FocusRequester() } }

    LaunchedEffect(Unit) {
        packManager.refreshStatusesAsync()
        delay(90L)
        if (cardFocuses.isNotEmpty()) {
            runCatching { cardFocuses[0].requestFocus() }
        } else {
            runCatching { backMapBtnFocus.requestFocus() }
        }
    }

    val starterCount = packManager.catalog.bundledStarter.fileCount
    val starterMb = SerenaAudioPackCatalog.formatSizeMb(packManager.catalog.bundledStarter.sizeBytes)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. 顶部概览与快捷操作栏
        Surface(
            color = CreamCard,
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .border(2.dp, CreamBorder, RoundedCornerShape(22.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StorybookSymbolText(
                            text = LocalizedText(
                                "🔊 苏瑶（Serena）离线语音包管理",
                                "🔊 Serena Offline Voice Packs"
                            ).get(language),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWarmDark
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isFullApk) PackReadyGreen.copy(alpha = 0.16f)
                                    else IslandLogicMain.copy(alpha = 0.16f)
                                )
                                .padding(horizontal = 9.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isFullApk) {
                                    LocalizedText("Full 全量内置版", "Full Bundled APK").get(language)
                                } else {
                                    LocalizedText("Lite 轻量按需版", "Lite On-Demand APK").get(language)
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isFullApk) PackReadyGreen else IslandLogicMain
                            )
                        }
                    }

                    Text(
                        text = if (isFullApk) {
                            LocalizedText(
                                "全库 2,967 条中英双语语音已内置于 APK · O(1) 外置扩展索引 $indexedExtCount 条",
                                "All 2,967 bilingual cues bundled in APK · O(1) external index: $indexedExtCount cues"
                            ).get(language)
                        } else {
                            LocalizedText(
                                "内置核心保底 $starterCount 条 ($starterMb) · O(1) 外置已索引 $indexedExtCount 条（OSS + GitHub 双源竞速）",
                                "Bundled core: $starterCount cues ($starterMb) · O(1) external indexed: $indexedExtCount cues"
                            ).get(language)
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextWarmMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(previewBtnFocus)
                            .focusProperties {
                                if (cardFocuses.isNotEmpty()) down = cardFocuses[0]
                                right = if (!isFullApk) downloadAllBtnFocus else backMapBtnFocus
                            }
                            .width(126.dp)
                            .height(42.dp),
                        baseColor = Color(0xFFF3EFE3),
                        depthColor = CreamBorder,
                        cornerRadius = 15.dp,
                        focusedScale = 1.06f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.speak(
                                LocalizedText(
                                    "太棒啦！苏瑶离线语音清晰又温柔，陪宝宝快乐探索魔法森林！",
                                    "Wonderful! Serena offline voice is ready for your Magic Forest adventure!"
                                ).get(language),
                                VoiceCue.FEEDBACK_GREAT
                            )
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            StorybookSymbolText(
                                text = LocalizedText("▶ 试听音色", "▶ Sample Voice").get(language),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                        }
                    }

                    if (!isFullApk) {
                        ToyFocusCard(
                            modifier = Modifier
                                .focusRequester(downloadAllBtnFocus)
                                .focusProperties {
                                    left = previewBtnFocus
                                    right = backMapBtnFocus
                                    if (cardFocuses.isNotEmpty()) down = cardFocuses[minOf(1, cardFocuses.lastIndex)]
                                }
                                .width(154.dp)
                                .height(42.dp),
                            baseColor = IslandHomeMain,
                            depthColor = Color(0xFF2B7A5B),
                            cornerRadius = 15.dp,
                            focusedScale = 1.06f,
                            onFocused = { audioManager.playFocusTick() },
                            onSelected = {
                                audioManager.playSuccessChime()
                                packManager.downloadAllMissingAsync()
                            }
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                StorybookSymbolText(
                                    text = LocalizedText("⚡ 一键下载全部", "⚡ Download All").get(language),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    ToyFocusCard(
                        modifier = Modifier
                            .focusRequester(backMapBtnFocus)
                            .focusProperties {
                                left = if (!isFullApk) downloadAllBtnFocus else previewBtnFocus
                                if (cardFocuses.isNotEmpty()) down = cardFocuses.last()
                            }
                            .width(126.dp)
                            .height(42.dp),
                        baseColor = Color(0xFFFFF4E0),
                        depthColor = FocusRingGold.copy(alpha = 0.55f),
                        cornerRadius = 15.dp,
                        focusedScale = 1.06f,
                        onFocused = { audioManager.playFocusTick() },
                        onSelected = {
                            audioManager.playFocusTick()
                            onBackToMap()
                        }
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            StorybookSymbolText(
                                text = LocalizedText("↩ 课程地图", "↩ Back to Map").get(language),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextWarmDark
                            )
                        }
                    }
                }
            }
        }

        // 2. 三张分语种核心/扩展语音包卡片（横向等宽，遥控器左右直达）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(294.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            packs.forEachIndexed { idx, entry ->
                val status = statuses[entry.packId] ?: SerenaPackStatus.NotInstalled
                val confirmingDelete = pendingDeletePackId == entry.packId && status is SerenaPackStatus.Installed
                SerenaPackFocusCard(
                    entry = entry,
                    status = status,
                    confirmingDelete = confirmingDelete,
                    language = language,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .focusRequester(cardFocuses[idx])
                        .focusProperties {
                            up = when (idx) {
                                0 -> previewBtnFocus
                                1 -> if (!isFullApk) downloadAllBtnFocus else previewBtnFocus
                                else -> backMapBtnFocus
                            }
                            if (idx > 0) left = cardFocuses[idx - 1]
                            if (idx < cardFocuses.lastIndex) right = cardFocuses[idx + 1]
                        },
                    onFocused = {
                        if (pendingDeletePackId != null && pendingDeletePackId != entry.packId) {
                            pendingDeletePackId = null
                        }
                        audioManager.playFocusTick()
                    },
                    onSelected = {
                        when (status) {
                            is SerenaPackStatus.BundledInFullApk -> {
                                pendingDeletePackId = null
                                audioManager.playSuccessChime()
                            }
                            is SerenaPackStatus.Downloading -> Unit
                            is SerenaPackStatus.Installed -> {
                                if (confirmingDelete) {
                                    pendingDeletePackId = null
                                    audioManager.playGentleRetry()
                                    packManager.removeInstalledPackAsync(entry.packId)
                                } else {
                                    pendingDeletePackId = entry.packId
                                    audioManager.playFocusTick()
                                }
                            }
                            is SerenaPackStatus.NotInstalled, is SerenaPackStatus.Failed -> {
                                pendingDeletePackId = null
                                audioManager.playSuccessChime()
                                packManager.downloadPackAsync(entry.packId)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SerenaPackFocusCard(
    entry: SerenaAudioPackEntry,
    status: SerenaPackStatus,
    confirmingDelete: Boolean,
    language: AppLanguage,
    modifier: Modifier = Modifier,
    onFocused: () -> Unit,
    onSelected: () -> Unit
) {
    val isZhPack = entry.languageCode.equals("zh", ignoreCase = true)
    val accent = if (isZhPack) IslandHomeMain else IslandNumberMain
    val statusBadge: Pair<String, Color> = when (status) {
        SerenaPackStatus.BundledInFullApk ->
            LocalizedText("✓ 完整版已内置", "✓ Bundled in APK").get(language) to PackReadyGreen
        is SerenaPackStatus.Installed ->
            LocalizedText(
                "✓ 已就绪 (${status.installedFiles} 条)",
                "✓ Ready (${status.installedFiles})"
            ).get(language) to PackReadyGreen
        is SerenaPackStatus.Downloading ->
            LocalizedText("↓ 下载中 ${status.percent}%", "↓ ${status.percent}%").get(language) to IslandLogicMain
        is SerenaPackStatus.Failed ->
            LocalizedText("⚠ 校验未过", "⚠ Retry Needed").get(language) to IslandColorMain
        SerenaPackStatus.NotInstalled ->
            LocalizedText("待下载 · ${entry.formattedSize()}", "On-Demand · ${entry.formattedSize()}").get(language) to PackPendingAmber
    }

    val actionLabel = when (status) {
        SerenaPackStatus.BundledInFullApk ->
            LocalizedText("内置永久免下载", "Permanently Bundled").get(language)
        is SerenaPackStatus.Installed -> if (confirmingDelete) {
            LocalizedText("再按 OK 确认删除 (${entry.formattedSize()})", "Press OK Again to Delete").get(language)
        } else {
            LocalizedText("按 OK 清理释放 (${entry.formattedSize()})", "Press OK to Free (${entry.formattedSize()})").get(language)
        }
        is SerenaPackStatus.Downloading ->
            LocalizedText("正在竞速拉取与校验…", "Downloading & Verifying…").get(language)
        is SerenaPackStatus.Failed ->
            LocalizedText("按 OK 重新竞速下载", "Press OK to Retry").get(language)
        SerenaPackStatus.NotInstalled ->
            LocalizedText("按 OK 立即下载 (${entry.formattedSize()})", "Press OK to Download (${entry.formattedSize()})").get(language)
    }

    ToyFocusCard(
        modifier = modifier,
        baseColor = CreamCard,
        depthColor = when (status) {
            is SerenaPackStatus.Installed, SerenaPackStatus.BundledInFullApk -> PackReadyGreen.copy(alpha = 0.65f)
            is SerenaPackStatus.Downloading -> IslandLogicMain.copy(alpha = 0.65f)
            else -> CreamBorder
        },
        cornerRadius = 26.dp,
        focusedScale = 1.04f,
        onFocused = onFocused,
        onSelected = onSelected
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (isZhPack) "中文 · ZH" else "English · EN",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = accent
                        )
                    }

                    StorybookSymbolText(
                        text = statusBadge.first,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusBadge.second
                    )
                }

                Text(
                    text = entry.title.get(language),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWarmDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = entry.subtitle.get(language),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextWarmMuted,
                    lineHeight = 18.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = LocalizedText(
                        "收录 ${entry.fileCount} 条 MP3 · 包体 ${entry.formattedSize()}",
                        "${entry.fileCount} MP3 cues · ${entry.formattedSize()}"
                    ).get(language),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWarmMuted
                )

                if (status is SerenaPackStatus.Downloading) {
                    LinearProgressIndicator(
                        progress = { (status.percent.coerceIn(0, 100)) / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = IslandLogicMain,
                        trackColor = Color(0xFFE5DFD2)
                    )
                } else if (status is SerenaPackStatus.Failed) {
                    Text(
                        text = status.message,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = IslandColorMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when (status) {
                                SerenaPackStatus.BundledInFullApk -> Color(0xFFE6F4EC)
                                is SerenaPackStatus.Installed -> if (confirmingDelete) IslandColorMain else Color(0xFFF3EFE3)
                                is SerenaPackStatus.Downloading -> IslandLogicMain.copy(alpha = 0.16f)
                                is SerenaPackStatus.Failed -> IslandColorMain
                                SerenaPackStatus.NotInstalled -> accent
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = actionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = when (status) {
                            SerenaPackStatus.NotInstalled, is SerenaPackStatus.Failed -> Color.White
                            SerenaPackStatus.BundledInFullApk -> PackReadyGreen
                            is SerenaPackStatus.Downloading -> IslandLogicMain
                            is SerenaPackStatus.Installed -> if (confirmingDelete) Color.White else TextWarmDark
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
