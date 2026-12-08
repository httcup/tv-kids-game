package com.example.tvgame.plugin

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.StickerId
import com.example.tvgame.game.AnimalArtKind
import com.example.tvgame.game.AnimalLessonMode
import com.example.tvgame.game.AnimalWorldArtCanvas
import com.example.tvgame.game.AnimalWorldScreen
import com.example.tvgame.game.ColorMatchScreen
import com.example.tvgame.game.ColorMixCauldronScreen
import com.example.tvgame.game.DinoArtKind
import com.example.tvgame.game.DinoLessonMode
import com.example.tvgame.game.DinoWorldArtCanvas
import com.example.tvgame.game.DinoWorldScreen
import com.example.tvgame.game.ExternalContentStorage
import com.example.tvgame.game.ExternalGamePluginMeta
import com.example.tvgame.game.ExternalGameType
import com.example.tvgame.game.FruitType
import com.example.tvgame.game.GardenArtKind
import com.example.tvgame.game.GardenLessonMode
import com.example.tvgame.game.LogicSortScreen
import com.example.tvgame.game.NumberCompareScreen
import com.example.tvgame.game.NumberCountScreen
import com.example.tvgame.game.VeggieGardenArtCanvas
import com.example.tvgame.game.VeggieGardenScreen
import com.example.tvgame.game.VehicleArtKind
import com.example.tvgame.game.VehicleLessonMode
import com.example.tvgame.game.VehicleTownArtCanvas
import com.example.tvgame.game.VehicleTownScreen
import com.example.tvgame.game.WeatherArtKind
import com.example.tvgame.game.WeatherLessonMode
import com.example.tvgame.game.WeatherSeasonsArtCanvas
import com.example.tvgame.game.WeatherSeasonsScreen
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.music.CuteDrumIllustration
import com.example.tvgame.plugin.music.MusicListenScreen
import com.example.tvgame.ui.components.CuteBearIslandIcon
import com.example.tvgame.ui.components.CuteFruitIllustration
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.ExternalBitmapArtwork
import com.example.tvgame.ui.components.MagicCauldronIllustration
import com.example.tvgame.ui.components.RainbowBasketIllustration
import com.example.tvgame.ui.components.StickerRewardArtwork
import com.example.tvgame.ui.theme.IslandLogicMain

private val VehicleArtByName: Map<String, VehicleArtKind> by lazy {
    VehicleArtKind.entries.associateBy { it.name }
}
private val WeatherArtByName: Map<String, WeatherArtKind> by lazy {
    WeatherArtKind.entries.associateBy { it.name }
}
private val AnimalArtByName: Map<String, AnimalArtKind> by lazy {
    AnimalArtKind.entries.associateBy { it.name }
}
private val DinoArtByName: Map<String, DinoArtKind> by lazy {
    DinoArtKind.entries.associateBy { it.name }
}
private val GardenArtByName: Map<String, GardenArtKind> by lazy {
    GardenArtKind.entries.associateBy { it.name }
}
private val FruitByName: Map<String, FruitType> by lazy {
    FruitType.entries.associateBy { it.name }
}
private val StickerByName: Map<String, StickerId> by lazy {
    StickerId.entries.associateBy { it.name }
}

/**
 * 外置自定义图片（`content/images/` 下的 `.png` / `.webp`）+ 跨全库 150+ 种 3D 黏土绘本矢量图元与 17 枚贴纸插画解析器：
 * - 对显式图片令牌（含扩展名 / `images/` / `IMG:` 前缀）优先异步加载外置图片；
 * - 对内置枚举令牌直接 O(1) 哈希表查图，避免主线程无谓磁盘 stat 与重复异常构造。
 */
@Composable
internal fun RenderExternalArtworkToken(
    iconToken: String?,
    fallbackColor: Color = IslandLogicMain,
    modifier: Modifier = Modifier
) {
    val clean = iconToken?.trim().orEmpty()
    val key = clean.uppercase().removePrefix("STICKER:")
    val isBuiltInToken = key.isNotEmpty() && (
        key in VehicleArtByName ||
            key in WeatherArtByName ||
            key in AnimalArtByName ||
            key in DinoArtByName ||
            key in GardenArtByName ||
            key in FruitByName ||
            key in StickerByName ||
            key == "RAINBOW_BASKET" ||
            key == "SHEEP" ||
            key == "BEAR" ||
            key == "CAULDRON" ||
            key == "DRUM"
        )

    if (clean.isNotEmpty() && (ExternalContentStorage.isExplicitImageToken(clean) || !isBuiltInToken)) {
        ExternalBitmapArtwork(
            tokenOrPath = clean,
            modifier = modifier,
            fallback = {
                RenderBuiltInArtworkFallback(
                    key = key,
                    fallbackColor = fallbackColor,
                    modifier = modifier
                )
            }
        )
        return
    }
    RenderBuiltInArtworkFallback(
        key = key,
        fallbackColor = fallbackColor,
        modifier = modifier
    )
}

@Composable
private fun RenderBuiltInArtworkFallback(
    key: String,
    fallbackColor: Color,
    modifier: Modifier
) {
    if (key.isNotEmpty()) {
        VehicleArtByName[key]?.let { art ->
            VehicleTownArtCanvas(art = art, modifier = modifier)
            return
        }
        WeatherArtByName[key]?.let { art ->
            WeatherSeasonsArtCanvas(art = art, modifier = modifier)
            return
        }
        AnimalArtByName[key]?.let { art ->
            AnimalWorldArtCanvas(art = art, modifier = modifier)
            return
        }
        DinoArtByName[key]?.let { art ->
            DinoWorldArtCanvas(art = art, modifier = modifier)
            return
        }
        GardenArtByName[key]?.let { art ->
            VeggieGardenArtCanvas(art = art, modifier = modifier)
            return
        }
        FruitByName[key]?.let { fruit ->
            CuteFruitIllustration(fruitType = fruit, color = fallbackColor, modifier = modifier)
            return
        }
        StickerByName[key]?.let { sticker ->
            StickerRewardArtwork(sticker = sticker, modifier = modifier)
            return
        }
        when (key) {
            "RAINBOW_BASKET" -> {
                RainbowBasketIllustration(modifier = modifier)
                return
            }
            "SHEEP" -> {
                CuteSheepIllustration(modifier = modifier)
                return
            }
            "BEAR" -> {
                CuteBearIslandIcon(accentColor = fallbackColor, modifier = modifier)
                return
            }
            "CAULDRON" -> {
                MagicCauldronIllustration(liquidColor = fallbackColor, bubbleLift = 6f, modifier = modifier)
                return
            }
            "DRUM" -> {
                CuteDrumIllustration(modifier = modifier)
                return
            }
        }
    }
    VehicleTownArtCanvas(art = VehicleArtKind.ROCKET, modifier = modifier)
}

@Composable
internal fun ExternalIslandCategoryIcon(
    iconToken: String?,
    accentColor: Color
) {
    RenderExternalArtworkToken(
        iconToken = iconToken,
        fallbackColor = accentColor,
        modifier = Modifier.size(100.dp)
    )
}

class ExternalGamePlugin(
    private val meta: ExternalGamePluginMeta
) : MiniGamePlugin {
    override val id: String = meta.pluginId
    override val categoryId: String = meta.categoryId
    override val title: LocalizedText = meta.title
    override val subtitle: LocalizedText = meta.subtitle
    override val ageRange: IntRange = meta.ageRange
    override val supportedLanguages: Set<AppLanguage> = AppLanguage.entries.toSet()

    private val defaultStickerByType: StickerId = when (meta.gameType) {
        ExternalGameType.COLOR_MIX -> StickerId.MAGIC_CAULDRON
        ExternalGameType.NUMBER_COUNT, ExternalGameType.NUMBER_COMPARE -> StickerId.FLUFFY_SHEEP
        ExternalGameType.LOGIC_BEAR_SORT -> StickerId.BEAR_TRIO
        ExternalGameType.MUSIC_LISTEN -> StickerId.MUSIC_DRUM
        ExternalGameType.COLOR_MATCH -> StickerId.RAINBOW_BASKET
        ExternalGameType.ANIMAL_WORLD -> StickerId.SAFARI_LION
        ExternalGameType.VEHICLE_TOWN -> StickerId.RESCUE_FIRETRUCK
        ExternalGameType.DINO_WORLD -> StickerId.DINO_EXPLORER
        ExternalGameType.VEGGIE_GARDEN -> StickerId.VEGGIE_GARDENER
        ExternalGameType.WEATHER_SEASONS -> StickerId.WEATHER_WIZARD
    }

    override val rewardSticker: StickerId = meta.rewardStickerOverride ?: defaultStickerByType

    @Composable
    override fun Icon(modifier: Modifier) {
        if (!meta.iconToken.isNullOrBlank()) {
            RenderExternalArtworkToken(iconToken = meta.iconToken, modifier = modifier)
            return
        }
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
            ExternalGameType.ANIMAL_WORLD ->
                AnimalWorldArtCanvas(art = AnimalArtKind.PANDA, modifier = modifier)
            ExternalGameType.VEHICLE_TOWN ->
                VehicleTownArtCanvas(art = VehicleArtKind.FIRE_TRUCK, modifier = modifier)
            ExternalGameType.DINO_WORLD ->
                DinoWorldArtCanvas(art = DinoArtKind.SPINOSAURUS, modifier = modifier)
            ExternalGameType.VEGGIE_GARDEN ->
                VeggieGardenArtCanvas(art = GardenArtKind.PINEAPPLE, modifier = modifier)
            ExternalGameType.WEATHER_SEASONS ->
                WeatherSeasonsArtCanvas(art = WeatherArtKind.RAINBOW_BRIDGE, modifier = modifier)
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
            ExternalGameType.ANIMAL_WORLD -> AnimalWorldScreen(
                language = language,
                audioManager = audioManager,
                mode = AnimalLessonMode.ANIMAL_SUPER_SKILLS,
                levelTitle = meta.levelTitle,
                rewardSticker = rewardSticker,
                contentManifest = path,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent
            )
            ExternalGameType.VEHICLE_TOWN -> VehicleTownScreen(
                language = language,
                audioManager = audioManager,
                mode = VehicleLessonMode.SPECIAL_MISSION_DISPATCH,
                levelTitle = meta.levelTitle,
                rewardSticker = rewardSticker,
                contentManifest = path,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent
            )
            ExternalGameType.DINO_WORLD -> DinoWorldScreen(
                language = language,
                audioManager = audioManager,
                mode = DinoLessonMode.FOSSIL_DIGGERS,
                levelTitle = meta.levelTitle,
                rewardSticker = rewardSticker,
                contentManifest = path,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent
            )
            ExternalGameType.VEGGIE_GARDEN -> VeggieGardenScreen(
                language = language,
                audioManager = audioManager,
                mode = GardenLessonMode.FARM_TO_TABLE,
                levelTitle = meta.levelTitle,
                rewardSticker = rewardSticker,
                contentManifest = path,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent
            )
            ExternalGameType.WEATHER_SEASONS -> WeatherSeasonsScreen(
                language = language,
                audioManager = audioManager,
                mode = WeatherLessonMode.RAINBOW_WATER_SCIENCE,
                levelTitle = meta.levelTitle,
                rewardSticker = rewardSticker,
                contentManifest = path,
                onLevelCompleted = onLevelCompleted,
                onBackToHome = onExitToParent
            )
        }
    }
}
