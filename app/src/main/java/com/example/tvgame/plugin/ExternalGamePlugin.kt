package com.example.tvgame.plugin

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.StickerId
import com.example.tvgame.game.ColorMatchScreen
import com.example.tvgame.game.ColorMixCauldronScreen
import com.example.tvgame.game.ExternalGamePluginMeta
import com.example.tvgame.game.ExternalGameType
import com.example.tvgame.game.FruitType
import com.example.tvgame.game.LogicSortScreen
import com.example.tvgame.game.NumberCompareScreen
import com.example.tvgame.game.NumberCountScreen
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.music.CuteDrumIllustration
import com.example.tvgame.plugin.music.MusicListenScreen
import com.example.tvgame.ui.components.CuteBearIslandIcon
import com.example.tvgame.ui.components.CuteFruitIllustration
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.MagicCauldronIllustration
import com.example.tvgame.ui.theme.IslandLogicMain

class ExternalGamePlugin(
    private val meta: ExternalGamePluginMeta
) : MiniGamePlugin {
    override val id: String = meta.pluginId
    override val categoryId: String = meta.categoryId
    override val title: LocalizedText = meta.title
    override val subtitle: LocalizedText = meta.subtitle
    override val ageRange: IntRange = meta.ageRange
    override val supportedLanguages: Set<AppLanguage> = AppLanguage.entries.toSet()
    override val rewardSticker: StickerId = when (meta.gameType) {
        ExternalGameType.COLOR_MIX -> StickerId.MAGIC_CAULDRON
        ExternalGameType.NUMBER_COUNT, ExternalGameType.NUMBER_COMPARE -> StickerId.FLUFFY_SHEEP
        ExternalGameType.LOGIC_BEAR_SORT -> StickerId.BEAR_TRIO
        ExternalGameType.MUSIC_LISTEN -> StickerId.MUSIC_DRUM
        ExternalGameType.COLOR_MATCH -> StickerId.RAINBOW_BASKET
    }

    @Composable
    override fun Icon(modifier: Modifier) {
        when (meta.gameType) {
            ExternalGameType.COLOR_MATCH -> CuteFruitIllustration(
                fruitType = FruitType.PEAR,
                color = Color(0xFF6AB04C),
                modifier = modifier
            )
            ExternalGameType.NUMBER_COUNT, ExternalGameType.NUMBER_COMPARE ->
                CuteSheepIllustration(modifier = modifier)
            ExternalGameType.LOGIC_BEAR_SORT ->
                CuteBearIslandIcon(accentColor = IslandLogicMain, modifier = modifier)
            ExternalGameType.COLOR_MIX ->
                MagicCauldronIllustration(liquidColor = Color(0xFFFF8C42), bubbleLift = 6f, modifier = modifier)
            ExternalGameType.MUSIC_LISTEN ->
                CuteDrumIllustration(modifier = modifier)
        }
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        val path = meta.manifestRelativePath
        when (meta.gameType) {
            ExternalGameType.COLOR_MATCH -> ColorMatchScreen(
                language = language,
                audioManager = audioManager,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent,
                assetFileName = path,
                levelTitle = meta.levelTitle
            )
            ExternalGameType.NUMBER_COUNT -> NumberCountScreen(
                language = language,
                audioManager = audioManager,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent,
                contentManifest = path,
                levelTitlePrefix = meta.levelTitle
            )
            ExternalGameType.NUMBER_COMPARE -> NumberCompareScreen(
                language = language,
                audioManager = audioManager,
                onStageCompleted = { onLevelCompleted(1) },
                onBackToHub = onExitToParent,
                contentManifest = path,
                levelTitle = meta.levelTitle
            )
            ExternalGameType.LOGIC_BEAR_SORT -> LogicSortScreen(
                language = language,
                audioManager = audioManager,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent,
                contentManifest = path,
                levelTitle = meta.levelTitle
            )
            ExternalGameType.COLOR_MIX -> ColorMixCauldronScreen(
                language = language,
                audioManager = audioManager,
                onLevelCompleted = onLevelCompleted,
                onBack = onExitToParent,
                contentManifest = path,
                levelTitle = meta.levelTitle
            )
            ExternalGameType.MUSIC_LISTEN -> MusicListenScreen(
                language = language,
                audioManager = audioManager,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent,
                contentManifest = path,
                levelTitle = meta.levelTitle
            )
        }
    }
}
