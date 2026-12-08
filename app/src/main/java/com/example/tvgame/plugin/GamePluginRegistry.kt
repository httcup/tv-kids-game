package com.example.tvgame.plugin

import java.util.concurrent.CopyOnWriteArrayList
import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.data.CurriculumTier
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.StickerId
import com.example.tvgame.game.Age4NumberLessonMode
import com.example.tvgame.game.Age4PineconeModeIcon
import com.example.tvgame.game.Age4VisualPuzzleIcon
import com.example.tvgame.game.Age4VisualPuzzleMode
import com.example.tvgame.game.Age56BoatMode
import com.example.tvgame.game.Age56BoatModeIcon
import com.example.tvgame.game.Age56GridMode
import com.example.tvgame.game.Age56GridModeIcon
import com.example.tvgame.game.Age56MazeMemoryIcon
import com.example.tvgame.game.Age56MazeMemoryMode
import com.example.tvgame.game.AnimalArtKind
import com.example.tvgame.game.AnimalLessonMode
import com.example.tvgame.game.AnimalWorldArtCanvas
import com.example.tvgame.game.AnimalWorldScreen
import com.example.tvgame.game.BasicShapeKind
import com.example.tvgame.game.BoatSplitScreen
import com.example.tvgame.game.ColorMatchScreen
import com.example.tvgame.game.ColorMixCauldronScreen
import com.example.tvgame.game.CountStopModeIcon
import com.example.tvgame.game.DinoArtKind
import com.example.tvgame.game.DinoLessonMode
import com.example.tvgame.game.DinoWorldArtCanvas
import com.example.tvgame.game.DinoWorldScreen
import com.example.tvgame.game.DualAttributePuzzleScreen
import com.example.tvgame.game.FruitType
import com.example.tvgame.game.GameContentIds
import com.example.tvgame.game.GardenArtKind
import com.example.tvgame.game.GardenLessonMode
import com.example.tvgame.game.GridSymmetryScreen
import com.example.tvgame.game.HedgehogCountStopScreen
import com.example.tvgame.game.HedgehogLessonMode
import com.example.tvgame.game.LocomotiveHeadCanvas
import com.example.tvgame.game.LogicSortScreen
import com.example.tvgame.game.MazeMemoryScreen
import com.example.tvgame.game.NumberCompareScreen
import com.example.tvgame.game.NumberCountScreen
import com.example.tvgame.game.PatternTokenCanvas
import com.example.tvgame.game.PatternTrainScreen
import com.example.tvgame.game.PatternTrainTheme
import com.example.tvgame.game.PeekPairLessonTheme
import com.example.tvgame.game.PeekPairScreen
import com.example.tvgame.game.PeekPairTokenArtwork
import com.example.tvgame.game.PeekVisualToken
import com.example.tvgame.game.PineconeConservationScreen
import com.example.tvgame.game.ShapeBuilderScreen
import com.example.tvgame.game.ShapeItemCanvas
import com.example.tvgame.game.ShapeLifeItem
import com.example.tvgame.game.SortSpaceIcon
import com.example.tvgame.game.SortSpaceMode
import com.example.tvgame.game.SortSpaceScreen
import com.example.tvgame.game.SoundWindowIcon
import com.example.tvgame.game.SoundWindowScreen
import com.example.tvgame.game.SoundWindowTheme
import com.example.tvgame.game.TrainToken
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
import com.example.tvgame.ui.components.CuteBearIslandIcon
import com.example.tvgame.ui.components.CuteFruitIllustration
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.DinoExplorerStickerIllustration
import com.example.tvgame.ui.components.MagicCauldronIllustration
import com.example.tvgame.ui.components.RainbowBasketIllustration
import com.example.tvgame.ui.components.RescueFiretruckStickerIllustration
import com.example.tvgame.ui.components.SafariLionStickerIllustration
import com.example.tvgame.ui.components.VeggieGardenerStickerIllustration
import com.example.tvgame.ui.components.WeatherWizardStickerIllustration
import com.example.tvgame.ui.theme.IslandColorDepth
import com.example.tvgame.ui.theme.IslandColorMain
import com.example.tvgame.ui.theme.IslandLogicDepth
import com.example.tvgame.ui.theme.IslandLogicMain
import com.example.tvgame.ui.theme.IslandNumberDepth
import com.example.tvgame.ui.theme.IslandNumberMain

/**
 * 可扩展的游戏大类（如颜色岛、数字岛、逻辑岛、音乐岛等）
 */
data class GameCategory(
    val id: String,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val voicePrompt: LocalizedText,
    val voiceCue: VoiceCue? = null,
    val accentColor: Color,
    val depthColor: Color,
    val icon: @Composable () -> Unit,
    val voiceRawKey: String? = null,
    val hubWelcomeVoice: LocalizedText? = null,
    val hubWelcomeRawKey: String? = null,
    val isExternal: Boolean = false
)

interface MiniGamePlugin {
    val id: String
    val categoryId: String
    val title: LocalizedText
    val subtitle: LocalizedText
    val ageRange: IntRange
    val supportedLanguages: Set<AppLanguage>
    val rewardSticker: StickerId
    val showInCategoryHub: Boolean get() = true
    val titleAudioKey: String
        get() = "plugin_title_${id.lowercase().replace(Regex("[^a-z0-9_]"), "_")}"

    fun supportsLanguage(language: AppLanguage): Boolean = language in supportedLanguages

    fun ageBadge(language: AppLanguage): String = formatAgeRange(ageRange, language)

    @Composable
    fun Icon(modifier: Modifier)

    @Composable
    fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    )
}

fun formatAgeRange(range: IntRange, language: AppLanguage): String {
    val single = range.first == range.last
    return when (language) {
        AppLanguage.ZH -> if (single) "${range.first}岁" else "${range.first}–${range.last}岁"
        AppLanguage.ZH_TW -> if (single) "${range.first}歲" else "${range.first}–${range.last}歲"
        AppLanguage.EN -> if (single) "Age ${range.first}" else "Ages ${range.first}–${range.last}"
        AppLanguage.JA -> if (single) "${range.first}さい" else "${range.first}〜${range.last}さい"
        AppLanguage.KO -> if (single) "${range.first}세" else "${range.first}–${range.last}세"
        AppLanguage.ES -> if (single) "${range.first} años" else "${range.first}–${range.last} años"
        AppLanguage.FR -> if (single) "${range.first} ans" else "${range.first}–${range.last} ans"
        AppLanguage.VI -> if (single) "${range.first} tuổi" else "${range.first}–${range.last} tuổi"
        AppLanguage.PT -> if (single) "${range.first} anos" else "${range.first}–${range.last} anos"
    }
}

enum class AgeFitKind { FIT, TOO_YOUNG, TOO_OLD }

fun ageFitKind(childAge: Int, range: IntRange): AgeFitKind = when {
    childAge < range.first -> AgeFitKind.TOO_YOUNG
    childAge > range.last -> AgeFitKind.TOO_OLD
    else -> AgeFitKind.FIT
}

fun isChildAgeInRange(childAge: Int, range: IntRange): Boolean =
    childAge in range

fun formatAgeBadgeWithHint(childAge: Int, range: IntRange, language: AppLanguage): String {
    val base = formatAgeRange(range, language)
    return when (ageFitKind(childAge, range)) {
        AgeFitKind.FIT -> when (language) {
            AppLanguage.ZH -> "$base · 适中"
            AppLanguage.ZH_TW -> "$base · 適中"
            AppLanguage.EN -> "$base · Just right"
            AppLanguage.JA -> "$base · ちょうどいい"
            AppLanguage.KO -> "$base · 딱 맞아요"
            AppLanguage.ES -> "$base · A su medida"
            AppLanguage.FR -> "$base · Bien adapté"
            AppLanguage.VI -> "$base · Vừa sức"
            AppLanguage.PT -> "$base · Na medida"
        }
        AgeFitKind.TOO_YOUNG -> when (language) {
            AppLanguage.ZH -> "$base · 偏难"
            AppLanguage.ZH_TW -> "$base · 偏難"
            AppLanguage.EN -> "$base · Harder"
            AppLanguage.JA -> "$base · ややむずかしい"
            AppLanguage.KO -> "$base · 어려워요"
            AppLanguage.ES -> "$base · Más difícil"
            AppLanguage.FR -> "$base · Plus difficile"
            AppLanguage.VI -> "$base · Hơi khó"
            AppLanguage.PT -> "$base · Mais difícil"
        }
        AgeFitKind.TOO_OLD -> when (language) {
            AppLanguage.ZH -> "$base · 偏易"
            AppLanguage.ZH_TW -> "$base · 偏易"
            AppLanguage.EN -> "$base · Easier"
            AppLanguage.JA -> "$base · やさしい"
            AppLanguage.KO -> "$base · 쉬워요"
            AppLanguage.ES -> "$base · Más fácil"
            AppLanguage.FR -> "$base · Plus facile"
            AppLanguage.VI -> "$base · Hơi dễ"
            AppLanguage.PT -> "$base · Mais fácil"
        }
    }
}

fun ageMismatchContentAlpha(childAge: Int, range: IntRange, focused: Boolean): Float =
    if (isChildAgeInRange(childAge, range)) 1f
    else if (focused) 0.88f else 0.68f

fun formatLanguageUnsupportedHint(plugin: MiniGamePlugin, language: AppLanguage): String? {
    if (plugin.supportsLanguage(language)) return null
    return when (language) {
        AppLanguage.ZH, AppLanguage.ZH_TW -> "当前语言暂不支持"
        AppLanguage.EN -> "Not in this language"
        AppLanguage.JA -> "この言語では未対応"
        AppLanguage.KO -> "현재 언어 미지원"
        AppLanguage.ES -> "No disponible en este idioma"
        AppLanguage.FR -> "Pas disponible dans cette langue"
        AppLanguage.VI -> "Chưa hỗ trợ ngôn ngữ này"
        AppLanguage.PT -> "Indisponível neste idioma"
    }
}

fun languageMismatchContentAlpha(supportsCurrentLanguage: Boolean, focused: Boolean): Float =
    if (supportsCurrentLanguage) 1f
    else if (focused) 0.88f else 0.68f

fun hubCardContentAlpha(
    childAge: Int,
    ageRange: IntRange,
    supportsCurrentLanguage: Boolean,
    focused: Boolean
): Float = minOf(
    ageMismatchContentAlpha(childAge, ageRange, focused),
    languageMismatchContentAlpha(supportsCurrentLanguage, focused)
)

object GamePluginRegistry {
    private val registryLock = Any()
    private val categories = CopyOnWriteArrayList<GameCategory>()
    private val plugins = CopyOnWriteArrayList<MiniGamePlugin>()
    @Volatile
    private var initialized = false

    fun ensureBuiltInRegistered() {
        if (initialized) return
        synchronized(registryLock) {
            if (initialized) return
            ensureBuiltInRegisteredLocked()
            initialized = true
        }
    }

    private fun ensureBuiltInRegisteredLocked() {

        registerCategory(
            GameCategory(
                id = "color",
                title = LocalizedText("颜色岛", "Color Island", "いろの島", "색깔 섬", "Isla Color", "Île Couleurs"),
                subtitle = LocalizedText("颜色课", "Color lessons", "いろのかす", "색 수업", "Lecciones de color", "Leçons de couleur"),
                voicePrompt = LocalizedText(
                    "颜色岛，认识漂亮的色彩与魔法混色",
                    "Color Island. Explore colors and magic mixing!",
                    "いろの島。いろとまほうの混色であそぼう。",
                    "색깔 섬이에요. 알록달록 색깔을 배워요.",
                    "Isla Color. Explora los colores.",
                    "Île Couleurs. Découvre les couleurs."
                ),
                voiceCue = VoiceCue.ISLAND_COLOR,
                accentColor = IslandColorMain,
                depthColor = IslandColorDepth,
                icon = { RainbowBasketIllustration(modifier = Modifier.size(100.dp)) }
            )
        )

        registerCategory(
            GameCategory(
                id = "number",
                title = LocalizedText("数字岛", "Number Island", "かずの島", "숫자 섬", "Isla Números", "Île Nombres"),
                subtitle = LocalizedText("数感课", "Number lessons", "かずのかす", "수 수업", "Lecciones de números", "Leçons de nombres"),
                voicePrompt = LocalizedText(
                    "数字岛，和小羊、小刺猬一起学数数",
                    "Number Island. Count with sheep and hedgehog!",
                    "かずの島。ひつじやハリネズミとかぞえよう。",
                    "숫자 섬이에요. 양과 고슴도치와 숫자를 배워봐요.",
                    "Isla Números. Cuenta con los amigos del bosque.",
                    "Île Nombres. Compte avec les amis de la forêt."
                ),
                voiceCue = VoiceCue.ISLAND_NUMBER,
                accentColor = IslandNumberMain,
                depthColor = IslandNumberDepth,
                icon = { CuteSheepIllustration(modifier = Modifier.size(104.dp)) }
            )
        )

        registerCategory(
            GameCategory(
                id = "logic",
                title = LocalizedText("逻辑岛", "Logic Island", "パズルの島", "논리 섬", "Isla Lógica", "Île Logique"),
                subtitle = LocalizedText("形状与配对", "Shapes & Logic", "かたちとパズル", "모양과 논리", "Formas y lógica", "Formes et logique"),
                voicePrompt = LocalizedText(
                    "逻辑岛，玩躲猫猫、搭形状、比大小",
                    "Logic Island. Peek-a-boo, shapes, and size puzzles!",
                    "パズルの島。かたちやおおきさであそぼう。",
                    "논리 섬이에요. 까꿍 놀이와 모양 맞추기를 해봐요.",
                    "Isla Lógica. Formas, parejas y tamaños.",
                    "Île Logique. Formes, paires et tailles."
                ),
                voiceCue = VoiceCue.ISLAND_LOGIC,
                accentColor = IslandLogicMain,
                depthColor = IslandLogicDepth,
                icon = { CuteBearIslandIcon(accentColor = IslandLogicMain, modifier = Modifier.size(100.dp)) }
            )
        )

        registerCategory(
            GameCategory(
                id = "animal",
                title = LocalizedText("动物岛", "Animal Island", "どうぶつの島", "동물 섬", "Isla Animal", "Île Animaux"),
                subtitle = LocalizedText("动物与生态", "Animals & Nature", "どうぶつと自然", "동물과 생태", "Animales y natura", "Animaux et nature"),
                voicePrompt = LocalizedText(
                    "动物岛，认识农场朋友、动物宝宝和自然家园吧！",
                    "Animal Island. Meet farm friends, animal babies, and cozy habitats!",
                    "どうぶつの島。農場や森のなかまとあそぼう。",
                    "동물 섬이에요. 농장 친구들과 아기 동물을 만나요.",
                    "Isla Animal. Conoce animales y sus hogares.",
                    "Île Animaux. Découvre les animaux et leurs maisons."
                ),
                voiceCue = VoiceCue.ISLAND_ANIMAL,
                accentColor = Color(0xFF3E9C66),
                depthColor = Color(0xFF286E46),
                icon = { SafariLionStickerIllustration(modifier = Modifier.size(100.dp)) }
            )
        )

        registerCategory(
            GameCategory(
                id = "vehicle",
                title = LocalizedText("交通岛", "Vehicle Island", "のりものの島", "탈것 섬", "Isla Vehículos", "Île Véhicules"),
                subtitle = LocalizedText("车船与安全", "Vehicles & Safety", "のりものと安全", "탈것과 안전", "Vehículos y seguridad", "Véhicules et sécurité"),
                voicePrompt = LocalizedText(
                    "交通岛，开消防车、大飞机、工程车，学红绿灯安全吧！",
                    "Vehicle Island. Explore rescue trucks, planes, builders, and road safety!",
                    "のりものの島。消防車や飛行機、信号をおぼえよう。",
                    "탈것 섬이에요. 소방차, 비행기, 중장비와 신호등을 배워요.",
                    "Isla Vehículos. Camiones, aviones y semáforos.",
                    "Île Véhicules. Camions, avions et feux tricolores."
                ),
                voiceCue = VoiceCue.ISLAND_VEHICLE,
                accentColor = Color(0xFFE85D3F),
                depthColor = Color(0xFFB53B22),
                icon = { RescueFiretruckStickerIllustration(modifier = Modifier.size(100.dp)) }
            )
        )

        registerCategory(
            GameCategory(
                id = "dino",
                title = LocalizedText("恐龙岛", "Dino Island", "きょうりゅうの島", "공룡 섬", "Isla Dinosaurio", "Île Dinosaures"),
                subtitle = LocalizedText("恐龙与化石", "Dinos & Fossils", "きょうりゅうと化石", "공룡과 화석", "Dinos y fósiles", "Dinos et fossiles"),
                voicePrompt = LocalizedText(
                    "恐龙岛，孵化恐龙蛋，认识霸王龙、三角龙和神奇化石吧！",
                    "Dinosaur Island. Hatch dino eggs, meet T-Rex and Triceratops, and dig fossils!",
                    "きょうりゅうの島。恐竜のたまごや化石をたんけんしよう。",
                    "공룡 섬이에요. 공룡 알과 티라노, 화석을 만나요.",
                    "Isla Dinosaurio. Conoce dinosaurios y fósiles.",
                    "Île Dinosaures. Découvre les dinosaures et les fossiles."
                ),
                voiceCue = VoiceCue.ISLAND_DINO,
                accentColor = Color(0xFF56A84B),
                depthColor = Color(0xFF397831),
                icon = { DinoExplorerStickerIllustration(modifier = Modifier.size(100.dp)) }
            )
        )

        registerCategory(
            GameCategory(
                id = "garden",
                title = LocalizedText("蔬果岛", "Garden Island", "やさいの島", "채소과일 섬", "Isla Huerta", "Île Potager"),
                subtitle = LocalizedText("蔬果与营养", "Veggies & Fruits", "やさいと果物", "채소와 과일", "Frutas y verduras", "Fruits et légumes"),
                voicePrompt = LocalizedText(
                    "蔬果岛，采摘新鲜蔬菜香甜水果，发现植物生长的秘密吧！",
                    "Garden Island. Harvest crunchy veggies, sweet fruits, and explore how plants grow!",
                    "やさいの島。新鮮なやさいや甘いくだものを収穫しよう。",
                    "채소과일 섬이에요. 신선한 채소와 달콤한 과일을 배워요.",
                    "Isla Huerta. Cosecha verduras y frutas.",
                    "Île Potager. Récolte légumes et fruits."
                ),
                voiceCue = VoiceCue.ISLAND_GARDEN,
                accentColor = Color(0xFFF27D3B),
                depthColor = Color(0xFFB8551D),
                icon = { VeggieGardenerStickerIllustration(modifier = Modifier.size(100.dp)) }
            )
        )

        registerCategory(
            GameCategory(
                id = "weather",
                title = LocalizedText("天气岛", "Weather Island", "おてんきの島", "날씨계절 섬", "Isla del Clima", "Île Météo"),
                subtitle = LocalizedText("四季与气象", "Seasons & Sky", "四季とおてんき", "사계절과 날씨", "Clima y estaciones", "Météo et saisons"),
                voicePrompt = LocalizedText(
                    "天气岛，观察晴雨风雪与七彩彩虹，体验春夏秋冬四季变化吧！",
                    "Weather Island. Discover sun, rain, rainbows, and the four seasons!",
                    "おてんきの島。晴れや雨、虹と春夏秋冬をあそぼう。",
                    "날씨계절 섬이에요. 맑음, 비, 무지개와 사계절을 배워요.",
                    "Isla del Clima. Sol, lluvia y cuatro estaciones.",
                    "Île Météo. Soleil, pluie et quatre saisons."
                ),
                voiceCue = VoiceCue.ISLAND_WEATHER,
                accentColor = Color(0xFF38A3D1),
                depthColor = Color(0xFF227296),
                icon = { WeatherWizardStickerIllustration(modifier = Modifier.size(100.dp)) }
            )
        )

        val lesson = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz")
        val review = LocalizedText("小复习", "Review", "おさらい", "다시", "Repaso", "Révision", "小複習", "Ôn lại", "Revisão")
        val apply = LocalizedText("用一用", "Use it", "つかってみよう", "써 봐요", "Úsalo", "À toi de jouer", "用一用", "Dùng thử", "Use")
        val pack = LocalizedText("多章课包", "Chapter Pack", "コースパック", "챕터 코스")

        // 1. 颜色岛核心关卡 + 新增紫葡萄、粉草莓、紫粉复习、七色彩虹、多章果园与大师炼金锅
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_1_RED,
                title = LocalizedText("红色的苹果", "Red Apple", "あかいりんご", "빨간 사과", "Manzana Roja", "Pomme Rouge", "紅色的蘋果", "Táo Đỏ", "Maçã Vermelha"),
                subtitle = lesson,
                fruitType = FruitType.APPLE,
                fruitColor = Color(0xFFEF5B5B),
                manifestFile = GameContentIds.COLOR_DAILY_RED,
                ageRange = 2..4
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_2_YELLOW,
                title = LocalizedText("黄色的香蕉", "Yellow Banana", "きいろいバナナ", "노란 바나나", "Plátano Amarillo", "Banane Jaune", "黃色的香蕉", "Chuối Vàng", "Banana Amarela"),
                subtitle = lesson,
                fruitType = FruitType.BANANA,
                fruitColor = Color(0xFFF6C65B),
                manifestFile = GameContentIds.COLOR_DAILY_YELLOW,
                ageRange = 2..4
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_REVIEW_RED_YELLOW,
                title = LocalizedText("红黄小复习", "Red & Yellow Review", "あかときいろ", "빨강과 노랑", "Rojo y amarillo", "Rouge et jaune", "紅黃小複習", "Ôn đỏ và vàng", "Vermelho e amarelo"),
                subtitle = review,
                fruitType = FruitType.APPLE,
                fruitColor = Color(0xFFEF5B5B),
                manifestFile = GameContentIds.COLOR_REVIEW_RED_YELLOW,
                ageRange = 2..4
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_3_BLUE,
                title = LocalizedText("蓝色的蓝莓", "Blue Blueberry", "あおいブルーベリー", "파란 블루베리", "Arándano Azul", "Myrtille Bleue", "藍色的藍莓", "Việt Quất Xanh", "Mirtilo Azul"),
                subtitle = lesson,
                fruitType = FruitType.BLUEBERRY,
                fruitColor = Color(0xFF3CAED8),
                manifestFile = GameContentIds.COLOR_DAILY_BLUE,
                ageRange = 2..5
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_4_GREEN,
                title = LocalizedText("绿色的小梨", "Green Pear", "みどりのなし", "초록 배", "Pera Verde", "Poire Verte", "綠色的小梨子", "Lê Xanh Lá", "Pera Verde"),
                subtitle = lesson,
                fruitType = FruitType.PEAR,
                fruitColor = Color(0xFF6AB04C),
                manifestFile = GameContentIds.COLOR_DAILY_GREEN,
                ageRange = 2..5
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_5_ORANGE,
                title = LocalizedText("橙色的橘子", "Orange", "オレンジのみかん", "주황 귤", "Naranja", "Orange", "橘色的橘子", "Quả Cam", "Laranja"),
                subtitle = lesson,
                fruitType = FruitType.ORANGE,
                fruitColor = Color(0xFFFF8C42),
                manifestFile = GameContentIds.COLOR_DAILY_ORANGE,
                ageRange = 3..5
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_6_PURPLE,
                title = LocalizedText("紫色的葡萄", "Purple Grape", "むらさきのぶどう", "보라 포도"),
                subtitle = lesson,
                fruitType = FruitType.GRAPE,
                fruitColor = Color(0xFF8C6FD1),
                manifestFile = GameContentIds.COLOR_DAILY_PURPLE,
                ageRange = 2..5
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_7_PINK,
                title = LocalizedText("粉色的小草莓", "Pink Strawberry", "ピンクのいちご", "분홍 딸기"),
                subtitle = lesson,
                fruitType = FruitType.STRAWBERRY,
                fruitColor = Color(0xFFFF6B9D),
                manifestFile = GameContentIds.COLOR_DAILY_PINK,
                ageRange = 2..5
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_REVIEW_PURPLE_PINK,
                title = LocalizedText("紫粉甜果复习", "Purple & Pink Review", "むらさきとピンク", "보라·분홍 복습"),
                subtitle = review,
                fruitType = FruitType.STRAWBERRY,
                fruitColor = Color(0xFFFF6B9D),
                manifestFile = GameContentIds.COLOR_REVIEW_PURPLE_PINK,
                ageRange = 2..5
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_RAINBOW_SEVEN,
                title = LocalizedText("七色彩虹大果园", "Rainbow Seven Orchard", "7いろの果樹園", "7색 무지개 과수원"),
                subtitle = pack,
                fruitType = FruitType.GRAPE,
                fruitColor = Color(0xFF8C6FD1),
                manifestFile = GameContentIds.COLOR_RAINBOW_SEVEN,
                ageRange = 3..6
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_MATCH_L1_PACK,
                title = LocalizedText("双色果园入门包", "Two-Color Starter Pack", "2いろ入門コース", "두 색깔 입문 코스"),
                subtitle = pack,
                fruitType = FruitType.APPLE,
                fruitColor = Color(0xFFEF5B5B),
                manifestFile = GameContentIds.COLOR_MATCH_L1,
                ageRange = 2..4
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_MATCH_L2_PACK,
                title = LocalizedText("多彩果园进阶包", "Multi-Color Course Pack", "カラフル応用コース", "알록달록 심화 코스"),
                subtitle = pack,
                fruitType = FruitType.ORANGE,
                fruitColor = Color(0xFFFF8C42),
                manifestFile = GameContentIds.COLOR_MATCH_L2,
                ageRange = 3..6
            )
        )
        registerPlugin(ColorMixCauldronPlugin)
        registerPlugin(
            ColorMixLessonPlugin(
                id = DailyCurriculum.COLOR_APPLY_MIX_MASTER,
                title = LocalizedText("大师炼金魔法锅", "Master Paint Cauldron", "混色マスターなべ", "마스터 물감 솥"),
                subtitle = apply,
                manifestFile = GameContentIds.COLOR_MIX_MASTER,
                ageRange = 4..6,
                liquidColor = Color(0xFF8C6FD1)
            )
        )
        registerPlugin(ColorFruitDetectivePlugin)

        // 2. 数字岛核心关卡 + 1–10 双排五格小羊牧场 + 刺猬取物 + 松果守恒 + 十格渡河木船
        registerPlugin(
            HedgehogCountStopPlugin(
                id = DailyCurriculum.AGE2_D09_ONE_AND_MANY,
                title = LocalizedText("一颗星与许多星", "One & Many Stars", "ひとつとたくさん", "하나와 여러 개"),
                subtitle = lesson,
                mode = HedgehogLessonMode.ONE_AND_MANY,
                ageRange = 2..3
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_1_ONE,
                title = LocalizedText("1 只小羊", "1 Sheep", "1ぴきのひつじ", "양 1마리", "1 Oveja", "1 Mouton", "1 隻小羊", "1 Chú Cừu", "1 Ovelha"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_1,
                ageRange = 2..4
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_2_TWO,
                title = LocalizedText("2 只小羊", "2 Sheep", "2ひきのひつじ", "양 2마리", "2 Ovejas", "2 Moutons", "2 隻小羊", "2 Chú Cừu", "2 Ovelhas"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_2,
                ageRange = 2..4
            )
        )
        registerPlugin(
            HedgehogCountStopPlugin(
                id = DailyCurriculum.AGE3_D06_HEDGEHOG_TAKE_3,
                title = LocalizedText("小刺猬背 3 颗果", "Hedgehog Takes 3", "3このくだもの", "열매 3개 모으기"),
                subtitle = lesson,
                mode = HedgehogLessonMode.TAKE_UP_TO_3,
                ageRange = 3..4
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_3_THREE,
                title = LocalizedText("3 只小羊", "3 Sheep", "3びきのひつじ", "양 3마리", "3 Ovejas", "3 Moutons", "3 隻小羊", "3 Chú Cừu", "3 Ovelhas"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_3,
                ageRange = 3..5
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_REVIEW_1_3,
                title = LocalizedText("1到3 小复习", "Review 1–3", "1〜3 おさらい", "1~3 다시", "Repaso 1–3", "Révision 1–3", "1到3 小複習", "Ôn 1–3", "Revisão 1–3"),
                subtitle = review,
                manifestFile = GameContentIds.NUMBER_REVIEW_1_3,
                ageRange = 2..5
            )
        )
        registerPlugin(
            HedgehogCountStopPlugin(
                id = DailyCurriculum.AGE3_D10_COUNT_4_DUCKS,
                title = LocalizedText("4 只小鸭排成行", "4 Little Ducks in a Row", "4わのあひる", "오리 4마리 줄서기"),
                subtitle = lesson,
                mode = HedgehogLessonMode.TAKE_UP_TO_4,
                ageRange = 3..5
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_4_FOUR,
                title = LocalizedText("4 只小羊", "4 Sheep", "4ひきのひつじ", "양 4마리", "4 Ovejas", "4 Moutons", "4 隻小羊", "4 Chú Cừu", "4 Ovelhas"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_4,
                ageRange = 3..5
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_5_FIVE,
                title = LocalizedText("5 只小羊", "5 Sheep", "5ひきのひつじ", "양 5마리", "5 Ovejas", "5 Moutons", "5 隻小羊", "5 Chú Cừu", "5 Ovelhas"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_5,
                ageRange = 3..5
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_6_7,
                title = LocalizedText("6 与 7 只小羊", "6 & 7 Sheep", "6と7のひつじ", "양 6과 7마리"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_6_7,
                ageRange = 4..6
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_8_9,
                title = LocalizedText("8 与 9 只小羊", "8 & 9 Sheep", "8と9のひつじ", "양 8과 9마리"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_8_9,
                ageRange = 4..6
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_10_TEN,
                title = LocalizedText("10 只小羊满牧场", "10 Sheep Meadow", "10ぴきのひつじ", "양 10마리 목장"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_10,
                ageRange = 5..6
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_SHEEP_FULL,
                title = LocalizedText("小羊牧场三章闯关", "Sheep Meadow 3-Chapter", "ひつじ牧場3章パック", "양 목장 3챕터 코스"),
                subtitle = pack,
                manifestFile = GameContentIds.NUMBER_COUNT,
                ageRange = 3..6
            )
        )
        registerPlugin(
            Age4PineconeLessonPlugin(
                id = DailyCurriculum.AGE4_D04_PINECONE_5_6,
                title = LocalizedText("5 与 6 的松果阵", "5 & 6 Pinecones", "5と6のまつぼっくり", "솔방울 5와 6"),
                subtitle = lesson,
                mode = Age4NumberLessonMode.PINECONE_5_6,
                ageRange = 4..5
            )
        )
        registerPlugin(
            Age4PineconeLessonPlugin(
                id = DailyCurriculum.AGE4_D06_NUMBER_CONSERVE,
                title = LocalizedText("松果排宽还是一样多", "Same Count, Wide or Tight!", "おなじかずだよ", "넓어도 똑같은 수"),
                subtitle = lesson,
                mode = Age4NumberLessonMode.PIAGET_CONSERVATION,
                ageRange = 4..5
            )
        )
        registerPlugin(
            Age4PineconeLessonPlugin(
                id = DailyCurriculum.AGE4_D10_COMPARE_7_8,
                title = LocalizedText("7 与 8 的果子摊", "7 & 8 Fruit Stalls", "7と8をかぞえよう", "7과 8 세어보기"),
                subtitle = lesson,
                mode = Age4NumberLessonMode.STALL_COMPARE_7_8,
                ageRange = 4..5
            )
        )
        registerPlugin(
            Age4PineconeLessonPlugin(
                id = DailyCurriculum.AGE4_D17_FRUIT_STALL_GALA,
                title = LocalizedText("丰收五格果摊秀", "Harvest Five-Frame Gala", "豊作くだもの屋台", "풍성한 다섯칸 과일가게"),
                subtitle = apply,
                mode = Age4NumberLessonMode.NUMBER_MASTER_GALA,
                ageRange = 4..6
            )
        )
        registerPlugin(
            Age56BoatLessonPlugin(
                id = DailyCurriculum.AGE56_D01_BOAT_SPLIT_5,
                title = LocalizedText("5 座小木船凑满员", "Make-5 River Boat", "5のボート", "5인승 통나무배"),
                subtitle = lesson,
                mode = Age56BoatMode.MAKE_5,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56BoatLessonPlugin(
                id = DailyCurriculum.AGE56_D05_BOAT_SUBTRACT,
                title = LocalizedText("小木船下船减法记", "Hop-Ashore Subtraction", "ひきざんボート", "배에서 내리기 뺄셈"),
                subtitle = lesson,
                mode = Age56BoatMode.SUBTRACT_ASHORE,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56BoatLessonPlugin(
                id = DailyCurriculum.AGE56_D08_BOAT_MAKE_10,
                title = LocalizedText("双船凑 8 与凑 10", "Make-8 & Make-10 Boats", "10をつくるボート", "8과 10 모으기 배"),
                subtitle = lesson,
                mode = Age56BoatMode.MAKE_8_AND_10,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56BoatLessonPlugin(
                id = DailyCurriculum.AGE56_D14_BOAT_SUBTRACT_10,
                title = LocalizedText("十格大船靠岸减法", "Ten-Seat Boat Subtraction", "10のひきざんボート", "10칸 큰배 뺄셈"),
                subtitle = lesson,
                mode = Age56BoatMode.SUBTRACT_FROM_8_10,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56BoatLessonPlugin(
                id = DailyCurriculum.AGE56_D12_MAGIC_ACADEMY,
                title = LocalizedText("魔法学院毕业礼", "Magic Academy Graduation", "まほう学園そつぎょう", "마법학교 졸업식"),
                subtitle = apply,
                mode = Age56BoatMode.MAGIC_ACADEMY_GRAD,
                ageRange = 5..6
            )
        )
        registerPlugin(NumberCompareMorePlugin)
        registerPlugin(
            NumberCompareLessonPlugin(
                id = DailyCurriculum.NUMBER_APPLY_COMPARE_PLUS,
                title = LocalizedText("双排牧场比多少", "Big Pasture Compare", "おおきな牧場くらべ", "큰 목장 수 비교"),
                subtitle = apply,
                manifestFile = GameContentIds.NUMBER_COMPARE_CHALLENGE,
                ageRange = 4..6
            )
        )

        // 3. 逻辑岛：2–6 岁全阶交互剧场与新增毕业/综合关卡
        registerPlugin(
            PeekPairLessonPlugin(
                id = DailyCurriculum.AGE2_D01_PEEK_EARS,
                title = LocalizedText("长耳朵躲猫猫", "Long-Eared Peek-a-Boo", "ながいおみみ", "긴 귀 까꿍"),
                subtitle = lesson,
                theme = PeekPairLessonTheme.PEEK_EARS,
                iconToken = PeekVisualToken.BUSH_RABBIT_EARS,
                ageRange = 2..3
            )
        )
        registerPlugin(
            PeekPairLessonPlugin(
                id = DailyCurriculum.AGE2_D03_FEED_CARROT,
                title = LocalizedText("小兔子吃胡萝卜", "Feed Bunny a Carrot", "うさぎとにんじん", "토끼와 당근"),
                subtitle = lesson,
                theme = PeekPairLessonTheme.FEED_ANIMALS,
                iconToken = PeekVisualToken.ITEM_CARROT,
                ageRange = 2..3
            )
        )
        registerPlugin(
            PeekPairLessonPlugin(
                id = DailyCurriculum.AGE2_D07_PEEK_TAILS,
                title = LocalizedText("大尾巴藏哪儿了", "Whose Fluffy Tail?", "しっぽはだれ？", "누구 꼬리일까?"),
                subtitle = lesson,
                theme = PeekPairLessonTheme.PEEK_TAILS,
                iconToken = PeekVisualToken.BUSH_SQUIRREL_TAIL,
                ageRange = 2..3
            )
        )
        registerPlugin(
            PeekPairLessonPlugin(
                id = DailyCurriculum.AGE2_D10_WEAR_HAT_SHOES,
                title = LocalizedText("宝宝穿鞋戴帽", "Put On Hat & Shoes", "ぼうしとくつ", "모자와 신발"),
                subtitle = lesson,
                theme = PeekPairLessonTheme.WEAR_OUTFIT,
                iconToken = PeekVisualToken.ITEM_SUN_HAT,
                ageRange = 2..3
            )
        )
        registerPlugin(
            PeekPairLessonPlugin(
                id = DailyCurriculum.AGE2_D16_FOREST_TREATS,
                title = LocalizedText("森林野餐小衣橱", "Forest Picnic & Closet", "もりのおべんとうと服", "숲속 소풍과 옷장"),
                subtitle = apply,
                theme = PeekPairLessonTheme.FOREST_TREATS,
                iconToken = PeekVisualToken.ITEM_PINECONE,
                ageRange = 2..3
            )
        )
        registerPlugin(
            PeekPairLessonPlugin(
                id = DailyCurriculum.AGE2_D12_TODDLER_GALA,
                title = LocalizedText("森林周岁游园会", "Forest Toddler Gala", "もりのパーティー", "숲속 놀이잔치"),
                subtitle = apply,
                theme = PeekPairLessonTheme.TODDLER_GALA,
                iconToken = PeekVisualToken.ANIMAL_RABBIT,
                ageRange = 2..3
            )
        )
        registerPlugin(
            ShapeBuilderLessonPlugin(
                id = DailyCurriculum.AGE3_D01_ROUND_WHEEL,
                title = LocalizedText("咕噜噜的圆轮子", "Rolling Round Wheels", "まるいタイヤ", "동그란 바퀴"),
                subtitle = lesson,
                shape = BasicShapeKind.CIRCLE,
                iconItem = ShapeLifeItem.PURE_CIRCLE,
                ageRange = 3..4
            )
        )
        registerPlugin(
            ShapeBuilderLessonPlugin(
                id = DailyCurriculum.AGE3_D04_SQUARE_WINDOW,
                title = LocalizedText("四四方方的窗户", "Square Cabin Window", "しかくい窓", "네모난 창문"),
                subtitle = lesson,
                shape = BasicShapeKind.SQUARE,
                iconItem = ShapeLifeItem.PURE_SQUARE,
                ageRange = 3..4
            )
        )
        registerPlugin(
            SortSpaceLessonPlugin(
                id = DailyCurriculum.AGE3_D05_TOY_FRUIT_SORT,
                title = LocalizedText("玩具水果分分家", "Sort Toys & Fruits", "なかま分け", "장난감·과일 분류"),
                subtitle = lesson,
                mode = SortSpaceMode.TOY_FRUIT_SORT,
                ageRange = 3..4
            )
        )
        registerPlugin(
            ShapeBuilderLessonPlugin(
                id = DailyCurriculum.AGE3_D07_TRIANGLE_ROOF,
                title = LocalizedText("尖尖角的三角形", "Pointy Triangle Roof", "さんかく屋根", "세모 지붕"),
                subtitle = lesson,
                shape = BasicShapeKind.TRIANGLE,
                iconItem = ShapeLifeItem.PURE_TRIANGLE,
                ageRange = 3..4
            )
        )
        registerPlugin(
            ShapeBuilderLessonPlugin(
                id = DailyCurriculum.AGE3_D15_SHAPE_WORKSHOP,
                title = LocalizedText("形状木匠大工坊", "Master Shape Workshop", "かたち大工こうぼう", "모양 목수 대공방"),
                subtitle = apply,
                shape = BasicShapeKind.CIRCLE,
                iconItem = ShapeLifeItem.LIFE_CLOCK_CIRCLE,
                ageRange = 3..5,
                mixAllShapes = true
            )
        )
        registerPlugin(
            SortSpaceLessonPlugin(
                id = DailyCurriculum.AGE3_D08_UP_DOWN_IN_OUT,
                title = LocalizedText("树上小鸟屋里狗", "Up, Down, Inside & Out", "うえ・した・なか", "위·아래·안·밖"),
                subtitle = lesson,
                mode = SortSpaceMode.UP_DOWN_IN_OUT,
                ageRange = 3..4
            )
        )
        registerPlugin(
            SortSpaceLessonPlugin(
                id = DailyCurriculum.AGE3_D11_RAINY_OUTFIT,
                title = LocalizedText("下雨天穿什么呀", "Dress for the Weather", "お天気とふく", "날씨에 맞는 옷차림"),
                subtitle = lesson,
                mode = SortSpaceMode.WEATHER_OUTFIT,
                ageRange = 3..4
            )
        )
        registerPlugin(
            SortSpaceLessonPlugin(
                id = DailyCurriculum.AGE3_D18_LITTLE_STEWARD_GALA,
                title = LocalizedText("生活空间大管家", "Little Space Steward", "せいかつ空間マスター", "생활 공간 대장"),
                subtitle = apply,
                mode = SortSpaceMode.ALL_AROUND_GALA,
                ageRange = 3..5
            )
        )
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.AGE4_D01_BALLOON_PATCH,
                title = LocalizedText("热气球双色补丁", "Balloon Color-Shape Patch", "ききゅうのパッチ", "열기구 색·모양 패치"),
                subtitle = lesson,
                mode = Age4VisualPuzzleMode.BALLOON_DUAL_PATCH,
                ageRange = 4..5
            )
        )
        registerPlugin(
            PatternTrainLessonPlugin(
                id = DailyCurriculum.AGE4_D03_TRAIN_AB,
                title = LocalizedText("嘟嘟火车 AB 接龙", "Choo-Choo AB Train", "ABきまり列車", "칙칙폭폭 AB 기차"),
                subtitle = lesson,
                theme = PatternTrainTheme.TRAIN_AB,
                ageRange = 4..5
            )
        )
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.AGE4_D05_SHADOW_DETECTIVE,
                title = LocalizedText("谁的影子藏树后", "Forest Shadow Detective", "だれの影かな？", "숲속 그림자 탐정"),
                subtitle = lesson,
                mode = Age4VisualPuzzleMode.SHADOW_DETECTIVE,
                ageRange = 4..5
            )
        )
        registerPlugin(
            PatternTrainLessonPlugin(
                id = DailyCurriculum.AGE4_D07_TRAIN_AABB,
                title = LocalizedText("小火车 AABB 变奏", "AABB Pattern Train", "AABBきまり列車", "AABB 규칙 기차"),
                subtitle = lesson,
                theme = PatternTrainTheme.TRAIN_AABB,
                ageRange = 4..5
            )
        )
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.AGE4_D08_MISSING_PUZZLE,
                title = LocalizedText("缺失一角的绘本画", "Missing Picture Piece", "かけたパズル", "빠진 그림 조각"),
                subtitle = lesson,
                mode = Age4VisualPuzzleMode.MISSING_CORNER_PUZZLE,
                ageRange = 4..5
            )
        )
        registerPlugin(
            PatternTrainLessonPlugin(
                id = DailyCurriculum.AGE4_D09_SEED_STORY_ORDER,
                title = LocalizedText("小种子发芽记", "Little Seed Story Order", "たねのじゅんばん", "씨앗이 자라는 순서"),
                subtitle = lesson,
                theme = PatternTrainTheme.STORY_SEED_ORDER,
                ageRange = 4..5
            )
        )
        registerPlugin(
            PatternTrainLessonPlugin(
                id = DailyCurriculum.AGE4_D15_LIFE_CYCLE_TRILOGY,
                title = LocalizedText("生命成长三部曲", "Life Cycle Trilogy", "いのちの成長ものがたり", "생명 성장 3부작"),
                subtitle = apply,
                theme = PatternTrainTheme.LIFE_CYCLE_STORIES,
                ageRange = 4..6
            )
        )
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.AGE4_D11_TRIPLE_ATTRIBUTE,
                title = LocalizedText("大小形状三合一", "Size, Color & Shape Match", "3つのヒント", "크기·색·모양 맞추기"),
                subtitle = apply,
                mode = Age4VisualPuzzleMode.TRIPLE_ATTRIBUTE,
                ageRange = 4..5
            )
        )
        registerPlugin(
            PatternTrainLessonPlugin(
                id = DailyCurriculum.AGE4_D12_RAINBOW_CAPTAIN,
                title = LocalizedText("彩虹列车长毕业秀", "Rainbow Train Captain", "にじいろ列車長", "무지개 기관사 졸업쇼"),
                subtitle = apply,
                theme = PatternTrainTheme.RAINBOW_CAPTAIN,
                ageRange = 4..5
            )
        )
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.AGE4_D18_DETECTIVE_GRAD_SHOW,
                title = LocalizedText("森林大侦探毕业秀", "Forest Detective Finale", "もり名探偵ファイナル", "숲속 명탐정 졸업쇼"),
                subtitle = apply,
                mode = Age4VisualPuzzleMode.DETECTIVE_MASTER_MIX,
                ageRange = 4..6
            )
        )
        registerPlugin(
            Age56MazeMemoryPlugin(
                id = DailyCurriculum.AGE56_D02_FOREST_MAZE,
                title = LocalizedText("森林寻宝走迷宫", "D-Pad Forest Maze", "もりのめいろ", "숲속 보물 미로"),
                subtitle = lesson,
                mode = Age56MazeMemoryMode.FOREST_DPAD_MAZE,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56GridLessonPlugin(
                id = DailyCurriculum.AGE56_D03_SUDOKU_2X2,
                title = LocalizedText("树屋 2×2 捉迷藏", "2×2 Treehouse Sudoku", "2×2ツリーハウス", "2×2 나무집 스도쿠"),
                subtitle = lesson,
                mode = Age56GridMode.SUDOKU_2X2,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56GridLessonPlugin(
                id = DailyCurriculum.AGE56_D04_BUTTERFLY_MIRROR,
                title = LocalizedText("蝴蝶翅膀画对称", "Butterfly Mirror Wings", "ちょうちょの鏡あわせ", "나비 날개 대칭"),
                subtitle = lesson,
                mode = Age56GridMode.BUTTERFLY_MIRROR,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56MazeMemoryPlugin(
                id = DailyCurriculum.AGE56_D06_SHOP_MEMORY,
                title = LocalizedText("松鼠店员记订单", "Squirrel Shop Memory", "りすのおみせやさん", "다람쥐 가게 주문 기억"),
                subtitle = lesson,
                mode = Age56MazeMemoryMode.SHOP_MEMORY_ORDER,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56GridLessonPlugin(
                id = DailyCurriculum.AGE56_D07_SUDOKU_3X3,
                title = LocalizedText("树屋 3×3 大推理", "3×3 Treehouse Sudoku", "3×3ツリーハウス", "3×3 나무집 추리"),
                subtitle = lesson,
                mode = Age56GridMode.SUDOKU_3X3,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56GridLessonPlugin(
                id = DailyCurriculum.AGE56_D09_SHAPE_COMPOSE,
                title = LocalizedText("积木翻转拼新形", "Flip & Combine Shapes", "かたちをがったい", "도형 합치기"),
                subtitle = lesson,
                mode = Age56GridMode.SHAPE_COMPOSE,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56GridLessonPlugin(
                id = DailyCurriculum.AGE56_D10_CLUE_ELIMINATION,
                title = LocalizedText("神秘朋友排除法", "Mystery Friend Clues", "なぞのともだち推理", "수수께끼 친구 추리"),
                subtitle = apply,
                mode = Age56GridMode.CLUE_ELIMINATION,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56MazeMemoryPlugin(
                id = DailyCurriculum.AGE56_D11_CODE_BEAR_3STEP,
                title = LocalizedText("小熊编程三步走", "3-Step Coding Bear", "3ステップめいれい", "곰돌이 3단계 코딩"),
                subtitle = apply,
                mode = Age56MazeMemoryMode.CODE_BEAR_3STEP,
                ageRange = 5..6
            )
        )
        registerPlugin(
            Age56GridLessonPlugin(
                id = DailyCurriculum.AGE56_D17_TREEHOUSE_MASTER_CUP,
                title = LocalizedText("树屋逻辑大师赛", "Treehouse Logic Master Cup", "ツリーハウス推理マスター", "나무집 논리 마스터컵"),
                subtitle = apply,
                mode = Age56GridMode.GRAND_LOGIC_MIX,
                ageRange = 5..6
            )
        )
        registerPlugin(LogicLessonPlugin(DailyCurriculum.LOGIC_BIG, 0..2, LocalizedText("认识大", "Meet Big", "おおきい", "큰 것", "Grande", "Grand", "認識大", "Chú lớn", "Grande"), lesson))
        registerPlugin(LogicLessonPlugin(DailyCurriculum.LOGIC_MEDIUM_SMALL, 3..5, LocalizedText("中和小", "Medium & Small", "ちゅうとちいさい", "중간과 작은", "Mediano y pequeño", "Moyen et petit", "中和小", "Vừa và nhỏ", "Médio e pequeno"), lesson))
        registerPlugin(LogicLessonPlugin(DailyCurriculum.LOGIC_LINEUP, 6..8, LocalizedText("大中小排队", "Line Them Up", "ならべよう", "줄 세우기", "A ponerlos en fila", "On les aligne", "大中小排隊", "Xếp hàng", "Na fila"), apply))
        registerPlugin(LogicLessonPlugin(DailyCurriculum.LOGIC_THREE_BEARS_FULL, 0..8, LocalizedText("三只小熊全集挑战", "Three Bears Full Pack", "3びきのくま全9問", "곰 세 마리 9라운드"), pack, ageRange = 3..6))

        // 4. 点亮各年龄段蓝图中的专属课次别名（不在分岛重复列出同源卡片，供 72 天分龄大纲 1:1 精确激活）
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE2_D02_RED_APPLE,
                title = LocalizedText("红彤彤的大苹果", "Bright Red Apple", "まっかなりんご", "새빨간 사과"),
                subtitle = lesson,
                fruitType = FruitType.APPLE,
                fruitColor = Color(0xFFEF5B5B),
                manifestFile = GameContentIds.COLOR_DAILY_RED,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE2_D04_YELLOW_BANANA,
                title = LocalizedText("黄澄澄的小香蕉", "Sunny Yellow Banana", "きいろいバナナ", "노란 바나나"),
                subtitle = lesson,
                fruitType = FruitType.BANANA,
                fruitColor = Color(0xFFF6C65B),
                manifestFile = GameContentIds.COLOR_DAILY_YELLOW,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            SortSpaceLessonPlugin(
                id = DailyCurriculum.AGE2_D05_BIG_UMBRELLA,
                title = LocalizedText("大象的大雨伞", "Big Umbrella for Elephant", "ぞうさんのおおきなかさ", "코끼리의 큰 우산"),
                subtitle = lesson,
                mode = SortSpaceMode.BIG_SMALL_UMBRELLA,
                ageRange = 2..3
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE2_D06_RED_YELLOW_PARTY,
                title = LocalizedText("红黄果篮小派对", "Red & Yellow Party", "あかときいろ", "빨강과 노랑"),
                subtitle = review,
                fruitType = FruitType.APPLE,
                fruitColor = Color(0xFFEF5B5B),
                manifestFile = GameContentIds.COLOR_REVIEW_RED_YELLOW,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE2_D08_BLUE_BERRY,
                title = LocalizedText("蓝莹莹的蓝莓果", "Sweet Blueberries", "あおいブルーベリー", "파란 블루베리"),
                subtitle = lesson,
                fruitType = FruitType.BLUEBERRY,
                fruitColor = Color(0xFF3CAED8),
                manifestFile = GameContentIds.COLOR_DAILY_BLUE,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE2_D13_PURPLE_GRAPE,
                title = LocalizedText("紫莹莹的甜葡萄", "Sweet Purple Grapes", "むらさきのぶどう", "달콤한 보라 포도"),
                subtitle = lesson,
                fruitType = FruitType.GRAPE,
                fruitColor = Color(0xFF8C6FD1),
                manifestFile = GameContentIds.COLOR_DAILY_PURPLE,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE2_D15_PINK_STRAWBERRY,
                title = LocalizedText("粉嫩嫩的甜草莓", "Sweet Pink Strawberry", "ピンクのいちご", "달콤한 분홍 딸기"),
                subtitle = lesson,
                fruitType = FruitType.STRAWBERRY,
                fruitColor = Color(0xFFFF6B9D),
                manifestFile = GameContentIds.COLOR_DAILY_PINK,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE2_D17_PURPLE_PINK_BASKET,
                title = LocalizedText("紫粉甜果小果篮", "Purple & Pink Basket", "むらさき・ピンクかご", "보라·분홍 과일바구니"),
                subtitle = review,
                fruitType = FruitType.STRAWBERRY,
                fruitColor = Color(0xFFFF6B9D),
                manifestFile = GameContentIds.COLOR_REVIEW_PURPLE_PINK,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            HedgehogCountStopPlugin(
                id = DailyCurriculum.AGE3_D02_COUNT_1_2,
                title = LocalizedText("敲木屋叫 1 和 2", "Knock & Count 1 and 2", "1と2をかぞえよう", "1과 2 세어보기"),
                subtitle = lesson,
                mode = HedgehogLessonMode.CABIN_KNOCK_1_2,
                ageRange = 3..4
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE3_D03_GREEN_PEAR,
                title = LocalizedText("绿草地与绿小梨", "Green Meadow & Pear", "みどりのなし", "초록 배"),
                subtitle = lesson,
                fruitType = FruitType.PEAR,
                fruitColor = Color(0xFF6AB04C),
                manifestFile = GameContentIds.COLOR_DAILY_GREEN,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE3_D09_ORANGE_TANGERINE,
                title = LocalizedText("暖洋洋的橙橘子", "Juicy Orange Tangerine", "オレンジのみかん", "주황 귤"),
                subtitle = lesson,
                fruitType = FruitType.ORANGE,
                fruitColor = Color(0xFFFF8C42),
                manifestFile = GameContentIds.COLOR_DAILY_ORANGE,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            LogicLessonPlugin(
                id = DailyCurriculum.AGE3_D12_THREE_BEARS_SIZE,
                roundRange = 6..8,
                title = LocalizedText("三只小熊比高矮", "Three Bears Size Order", "くまさんのじゅんばん", "곰돌이 크기 순서"),
                subtitle = apply,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE3_D13_PURPLE_PINK_ORCHARD,
                title = LocalizedText("紫葡萄与粉草莓", "Purple Grape & Pink Berry", "ぶどうといちご", "보라 포도와 분홍 딸기"),
                subtitle = review,
                fruitType = FruitType.GRAPE,
                fruitColor = Color(0xFF8C6FD1),
                manifestFile = GameContentIds.COLOR_REVIEW_PURPLE_PINK,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.AGE3_D14_FIVE_SHEEP_MEADOW,
                title = LocalizedText("5 只小羊站一排", "5 Sheep in a Row", "5ひきならんだよ", "양 5마리 한 줄 서기"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_5,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.AGE3_D17_RAINBOW_SEVEN_FRUITS,
                title = LocalizedText("七色彩虹大果园", "Seven-Color Rainbow Orchard", "7いろの果樹園", "7색 무지개 과수원"),
                subtitle = pack,
                fruitType = FruitType.GRAPE,
                fruitColor = Color(0xFF8C6FD1),
                manifestFile = GameContentIds.COLOR_RAINBOW_SEVEN,
                ageRange = 3..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            Age4ColorMixAliasPlugin(
                id = DailyCurriculum.AGE4_D02_COLOR_MIX_POT,
                title = LocalizedText("红黄变橙魔法锅", "Magic Color Mixing Pot", "まほうの混色なべ", "마법 혼색 솥"),
                subtitle = lesson,
                ageRange = 4..5
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.AGE4_D13_SHEEP_6_7_PASTURE,
                title = LocalizedText("双排牧场 6 与 7", "6 & 7 Sheep Pasture", "6と7の牧場", "6과 7 두 줄 목장"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_6_7,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            ColorMixLessonPlugin(
                id = DailyCurriculum.AGE4_D14_MASTER_ALCHEMY_POT,
                title = LocalizedText("大魔法师炼金锅", "Master Alchemy Cauldron", "大まほう混色なべ", "대마법사 연금술 솥"),
                subtitle = apply,
                manifestFile = GameContentIds.COLOR_MIX_MASTER,
                ageRange = 4..5,
                liquidColor = Color(0xFF8C6FD1),
                showInCategoryHub = false
            )
        )
        registerPlugin(
            NumberCompareLessonPlugin(
                id = DailyCurriculum.AGE4_D16_PASTURE_COMPARE_PLUS,
                title = LocalizedText("双牧场比多少挑战", "Pasture More-or-Equal", "牧場かずくらべ", "두 목장 수 비교"),
                subtitle = apply,
                manifestFile = GameContentIds.NUMBER_COMPARE_CHALLENGE,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.AGE56_D13_SHEEP_8_9_MEADOW,
                title = LocalizedText("丰收牧场 8 与 9", "8 & 9 Sheep Meadow", "8と9の豊作牧場", "8과 9 풍년 목장"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_8_9,
                ageRange = 5..6,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.AGE56_D15_TEN_SHEEP_FULL,
                title = LocalizedText("十全十美 10 只羊", "Full Ten-Sheep Pasture", "10ぴき満員牧場", "꽉 찬 양 10마리 목장"),
                subtitle = lesson,
                manifestFile = GameContentIds.NUMBER_DAILY_10,
                ageRange = 5..6,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            NumberCompareLessonPlugin(
                id = DailyCurriculum.AGE56_D16_PASTURE_EQUAL_MORE,
                title = LocalizedText("大牧场多少与相等", "Big Pasture More & Equal", "おおきな牧場くらべ", "큰 목장 많고 같음"),
                subtitle = apply,
                manifestFile = GameContentIds.NUMBER_COMPARE_CHALLENGE,
                ageRange = 5..6,
                showInCategoryHub = false
            )
        )

        // 5. 音乐岛：奇妙声音窗户（SOUND_WINDOW）主课、新增综合音乐会与跨岛听觉律动副节全量点亮
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.AGE2_D11_WHO_KNOCKS_BARK,
                title = LocalizedText("谁在敲门汪汪叫", "Who Goes Woof?", "だれの声かな？", "누가 멍멍 짖을까?"),
                subtitle = lesson,
                theme = SoundWindowTheme.ANIMAL_KNOCK,
                ageRange = 2..3,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = "age2_sound_animals",
                title = LocalizedText("动物叫声屋", "Animal Sound Window", "どうぶつの窓", "동물 소리 창문"),
                subtitle = review,
                theme = SoundWindowTheme.ANIMAL_KNOCK,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = "age2_sound_weather",
                title = LocalizedText("雨声雷声小木窗", "Rain & Thunder Window", "お天気の音", "빗소리·천둥소리"),
                subtitle = lesson,
                theme = SoundWindowTheme.NATURE_WEATHER,
                ageRange = 2..3,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = "age2_sound_vehicles",
                title = LocalizedText("呜呜嘀嘀交通屋", "Choo-Choo & Beep-Beep", "のりものの音", "기차·자동차 소리"),
                subtitle = lesson,
                theme = SoundWindowTheme.VEHICLES,
                ageRange = 2..3,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.SOUND_FARM_CHORUS,
                title = LocalizedText("热闹农场合唱窗", "Happy Farm Chorus", "牧場の大合唱", "시끌벅적 농장 합창"),
                subtitle = apply,
                theme = SoundWindowTheme.FARM_CHORUS,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.AGE2_D14_FARM_CHORUS,
                title = LocalizedText("热闹农场合唱窗", "Happy Farm Chorus", "牧場の大合唱", "시끌벅적 농장 합창"),
                subtitle = apply,
                theme = SoundWindowTheme.FARM_CHORUS,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.SOUND_NATURE_VEHICLE_MIX,
                title = LocalizedText("风雨车船听音窗", "Weather & Vehicle Sounds", "お天気とのりもの", "날씨와 탈것 소리"),
                subtitle = apply,
                theme = SoundWindowTheme.NATURE_VEHICLE_MIX,
                ageRange = 2..5,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.AGE2_D18_WIND_CAR_PARADE,
                title = LocalizedText("风雨车船大巡游", "Weather & Vehicle Parade", "風とくるまパレード", "비바람 탈것 퍼레이드"),
                subtitle = apply,
                theme = SoundWindowTheme.NATURE_VEHICLE_MIX,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = "age3_sound_tempo",
                title = LocalizedText("快快鼓与慢慢鼓", "Fast & Slow Drumbeats", "はやい・ゆっくり", "빠른 북·느린 북"),
                subtitle = lesson,
                theme = SoundWindowTheme.TEMPO_FAST_SLOW,
                ageRange = 3..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = "age3_sound_pitch",
                title = LocalizedText("高音鸟与低音熊", "High Bird & Low Bear", "たかい音・ひくい音", "높은 소리·낮은 소리"),
                subtitle = lesson,
                theme = SoundWindowTheme.PITCH_HIGH_LOW,
                ageRange = 3..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = "age4_rhythm_echo",
                title = LocalizedText("节奏回声小拍手", "Rhythm Pattern Echo", "リズムまねっこ", "리듬 메아리"),
                subtitle = apply,
                theme = SoundWindowTheme.RHYTHM_ECHO,
                ageRange = 4..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.SOUND_TEMPO_PITCH_MIX,
                title = LocalizedText("快慢高低音乐会", "Tempo & Pitch Concert", "リズムと音階コンサート", "빠르기·높낮이 음악회"),
                subtitle = apply,
                theme = SoundWindowTheme.TEMPO_PITCH_MIX,
                ageRange = 3..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.AGE3_D16_TEMPO_PITCH_CONCERT,
                title = LocalizedText("快慢高低音乐会", "Tempo & Pitch Concert", "リズムと音階コンサート", "빠르기·높낮이 음악회"),
                subtitle = apply,
                theme = SoundWindowTheme.TEMPO_PITCH_MIX,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            SoundWindowLessonPlugin(
                id = DailyCurriculum.AGE56_D18_ORCHESTRA_GRAD_GALA,
                title = LocalizedText("魔法森林毕业盛典", "Magic Forest Grand Finale", "まほうの森フィナーレ", "마법의 숲 졸업 음악회"),
                subtitle = apply,
                theme = SoundWindowTheme.TEMPO_PITCH_MIX,
                ageRange = 5..6,
                showInCategoryHub = false
            )
        )

        // 6. 颜色岛 4–6 岁进阶多维色彩交互剧场卡片
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.COLOR_HUB_BALLOON_PATCH,
                title = LocalizedText("热气球双色补丁", "Balloon Color-Shape Patch", "ききゅうのパッチ", "열기구 색·모양 패치"),
                subtitle = lesson,
                mode = Age4VisualPuzzleMode.BALLOON_DUAL_PATCH,
                ageRange = 4..5,
                categoryId = "color"
            )
        )
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.COLOR_HUB_RAINBOW_CORNER,
                title = LocalizedText("彩虹圆环补拼图", "Rainbow Ring Puzzle", "にじいろパズル", "무지개 고리 퍼즐"),
                subtitle = lesson,
                mode = Age4VisualPuzzleMode.MISSING_CORNER_PUZZLE,
                ageRange = 4..5,
                categoryId = "color"
            )
        )
        registerPlugin(
            Age4VisualPuzzlePlugin(
                id = DailyCurriculum.COLOR_HUB_TRIPLE_COLOR,
                title = LocalizedText("大小颜色三合一", "Size, Color & Shape Match", "いろとかたち3ヒント", "크기·색·모양 맞추기"),
                subtitle = apply,
                mode = Age4VisualPuzzleMode.TRIPLE_ATTRIBUTE,
                ageRange = 4..6,
                categoryId = "color"
            )
        )
        registerPlugin(
            PatternTrainLessonPlugin(
                id = DailyCurriculum.COLOR_HUB_RAINBOW_TRAIN,
                title = LocalizedText("彩虹三色规律车", "Rainbow Color Train", "にじいろ列車", "무지개 색깔 기차"),
                subtitle = apply,
                theme = PatternTrainTheme.RAINBOW_CAPTAIN,
                ageRange = 4..6,
                categoryId = "color"
            )
        )
        registerPlugin(
            Age56GridLessonPlugin(
                id = DailyCurriculum.COLOR_HUB_BUTTERFLY_MIRROR,
                title = LocalizedText("彩蝶对称花翅膀", "Color Mirror Butterfly", "いろあわせの羽", "알록달록 대칭 나비"),
                subtitle = lesson,
                mode = Age56GridMode.BUTTERFLY_MIRROR,
                ageRange = 5..6,
                categoryId = "color"
            )
        )

        // 7. 动物岛（ANIMAL_WORLD）6 大分龄主题选关课包 + 12 节分龄大纲专属蓝图
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.ANIMAL_FARM_FRIENDS,
                title = LocalizedText("农场动物好朋友", "Farm Animal Friends", "牧場のなかまたち", "농장 동물 친구들"),
                subtitle = lesson,
                mode = AnimalLessonMode.FARM_FRIENDS,
                iconArt = AnimalArtKind.COW,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.ANIMAL_BABY_MOM,
                title = LocalizedText("动物宝宝找妈妈", "Animal Baby & Mom", "あかちゃんとママ", "아기 동물 엄마 찾기"),
                subtitle = lesson,
                mode = AnimalLessonMode.BABY_FIND_MOM,
                iconArt = AnimalArtKind.CHICK,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.ANIMAL_FAVORITE_FOOD,
                title = LocalizedText("小动物爱吃啥", "Animal Favorite Foods", "どうぶつのごはん", "동물이 좋아하는 먹이"),
                subtitle = lesson,
                mode = AnimalLessonMode.ANIMAL_FAVORITE_FOOD,
                iconArt = AnimalArtKind.PANDA,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.ANIMAL_HOMES_HABITATS,
                title = LocalizedText("动物温暖的家", "Cozy Animal Homes", "どうぶつのおうち", "동물의 따뜻한 집"),
                subtitle = lesson,
                mode = AnimalLessonMode.ANIMAL_HOMES_HABITATS,
                iconArt = AnimalArtKind.WHALE,
                ageRange = 3..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.ANIMAL_COATS_FOOTPRINTS,
                title = LocalizedText("花纹与小脚印", "Coats & Pawprints", "もようと足あと", "무늬와 발자국"),
                subtitle = apply,
                mode = AnimalLessonMode.COATS_AND_FOOTPRINTS,
                iconArt = AnimalArtKind.ZEBRA,
                ageRange = 4..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.ANIMAL_SUPER_SKILLS,
                title = LocalizedText("神奇动物本领", "Animal Super Skills", "どうぶつのとくぎ", "신기한 동물 능력"),
                subtitle = apply,
                mode = AnimalLessonMode.ANIMAL_SUPER_SKILLS,
                iconArt = AnimalArtKind.OWL,
                ageRange = 4..6,
                showInCategoryHub = true
            )
        )

        // 8. 交通岛（VEHICLE_TOWN）6 大分龄主题选关课包 + 12 节分龄大纲专属蓝图
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.VEHICLE_EVERYDAY_WHEELS,
                title = LocalizedText("马路车车总动员", "Busy Road Vehicles", "まちのくるまたち", "도로 위 탈것 친구들"),
                subtitle = lesson,
                mode = VehicleLessonMode.EVERYDAY_WHEELS,
                iconArt = VehicleArtKind.SCHOOL_BUS,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.VEHICLE_LAND_SEA_AIR,
                title = LocalizedText("陆海空大出发", "Land, Sea & Sky", "陸・海・空ののりもの", "육해공 탈것 출발"),
                subtitle = lesson,
                mode = VehicleLessonMode.LAND_SEA_AIR,
                iconArt = VehicleArtKind.AIRPLANE,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.VEHICLE_RESCUE_SQUAD,
                title = LocalizedText("城市救援车队", "City Rescue Squad", "レスキュー隊出動", "도시 구조대 출동"),
                subtitle = lesson,
                mode = VehicleLessonMode.RESCUE_HERO_SQUAD,
                iconArt = VehicleArtKind.FIRE_TRUCK,
                ageRange = 2..5,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.VEHICLE_BUILDER_TEAM,
                title = LocalizedText("大力工程车队", "Mighty Builder Trucks", "はたらく工事車両", "힘센 중장비 구조대"),
                subtitle = lesson,
                mode = VehicleLessonMode.BUILDER_TRUCK_TEAM,
                iconArt = VehicleArtKind.EXCAVATOR,
                ageRange = 3..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.VEHICLE_TRAFFIC_SAFETY,
                title = LocalizedText("红绿灯小交警", "Traffic Light Safety", "しんごうのやくそく", "신호등 교통안전"),
                subtitle = apply,
                mode = VehicleLessonMode.TRAFFIC_LIGHT_SAFETY,
                iconArt = VehicleArtKind.LIGHT_GREEN_GO,
                ageRange = 4..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.VEHICLE_SPECIAL_DISPATCH,
                title = LocalizedText("火箭潜艇探险队", "Rocket & Sub Fleet", "宇宙と深海たんけん", "로켓·잠수함 탐험대"),
                subtitle = pack,
                mode = VehicleLessonMode.SPECIAL_MISSION_DISPATCH,
                iconArt = VehicleArtKind.ROCKET,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = true
            )
        )

        // 9. 四阶第 19–24 天动物岛与交通岛专属分龄蓝图（共 24 节，与独立选关课包双向同步星级）
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE2_D19_FARM_FRIENDS,
                title = LocalizedText("农场动物好朋友", "Farm Animal Friends", "牧場のなかまたち", "농장 동물 친구들"),
                subtitle = lesson,
                mode = AnimalLessonMode.FARM_FRIENDS,
                iconArt = AnimalArtKind.COW,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE2_D20_EVERYDAY_WHEELS,
                title = LocalizedText("马路车车总动员", "Busy Road Vehicles", "まちのくるまたち", "도로 위 탈것 친구들"),
                subtitle = lesson,
                mode = VehicleLessonMode.EVERYDAY_WHEELS,
                iconArt = VehicleArtKind.CAR,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE2_D21_BABY_FIND_MOM,
                title = LocalizedText("小蝌蚪找妈妈", "Baby Finds Mommy", "おたまじゃくしとママ", "올챙이 엄마 찾기"),
                subtitle = lesson,
                mode = AnimalLessonMode.BABY_FIND_MOM,
                iconArt = AnimalArtKind.TADPOLE,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE2_D22_LAND_SEA_AIR,
                title = LocalizedText("汽车轮船大飞机", "Car, Boat & Airplane", "くるま・ふね・飛行機", "자동차·배·비행기"),
                subtitle = lesson,
                mode = VehicleLessonMode.LAND_SEA_AIR,
                iconArt = VehicleArtKind.AIRPLANE,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE2_D23_PANDA_BAMBOO,
                title = LocalizedText("大熊猫吃翠竹子", "Panda Loves Bamboo", "パンダと竹ごはん", "판다와 초록 대나무"),
                subtitle = lesson,
                mode = AnimalLessonMode.ANIMAL_FAVORITE_FOOD,
                iconArt = AnimalArtKind.PANDA,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE2_D24_RESCUE_SIRENS,
                title = LocalizedText("消防车出动啦", "Fire Truck to the Rescue", "消防車しゅつどう", "소방차 출동이야"),
                subtitle = apply,
                mode = VehicleLessonMode.RESCUE_HERO_SQUAD,
                iconArt = VehicleArtKind.FIRE_TRUCK,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE3_D19_ANIMAL_MENU,
                title = LocalizedText("小动物美食家", "Animal Favorite Foods", "どうぶつのごはん", "동물 미식가"),
                subtitle = lesson,
                mode = AnimalLessonMode.ANIMAL_FAVORITE_FOOD,
                iconArt = AnimalArtKind.BUNNY,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE3_D20_SKY_SEA_ROAD,
                title = LocalizedText("陆海空大出发", "Land, Sea & Sky Trip", "陸・海・空のたび", "육해공 대출발"),
                subtitle = lesson,
                mode = VehicleLessonMode.LAND_SEA_AIR,
                iconArt = VehicleArtKind.SAILBOAT,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE3_D21_ANIMAL_HOMES,
                title = LocalizedText("小动物住哪里", "Where Animals Live", "どうぶつのおうち", "동물은 어디 살까"),
                subtitle = lesson,
                mode = AnimalLessonMode.ANIMAL_HOMES_HABITATS,
                iconArt = AnimalArtKind.BEE,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE3_D22_RESCUE_HEROES,
                title = LocalizedText("城市救援英雄车", "City Rescue Squad", "まちのレスキュー車", "도시 구조 영웅차"),
                subtitle = lesson,
                mode = VehicleLessonMode.RESCUE_HERO_SQUAD,
                iconArt = VehicleArtKind.AMBULANCE,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE3_D23_BABY_MOM_PARTY,
                title = LocalizedText("动物母子团圆会", "Baby & Mom Reunion", "おやこ大集合", "엄마와 아기 동물 파티"),
                subtitle = apply,
                mode = AnimalLessonMode.BABY_FIND_MOM,
                iconArt = AnimalArtKind.HEN,
                ageRange = 3..4,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE3_D24_BUILDER_TRUCKS,
                title = LocalizedText("工程车大建造", "Mighty Builder Trucks", "工事車両でつくろう", "중장비 대건설"),
                subtitle = apply,
                mode = VehicleLessonMode.BUILDER_TRUCK_TEAM,
                iconArt = VehicleArtKind.EXCAVATOR,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE4_D19_HABITAT_EXPLORER,
                title = LocalizedText("森林海洋栖息地", "Forest & Ocean Homes", "森と海のすみか", "숲과 바다 서식지"),
                subtitle = lesson,
                mode = AnimalLessonMode.ANIMAL_HOMES_HABITATS,
                iconArt = AnimalArtKind.WHALE,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE4_D20_DIG_AND_LIFT,
                title = LocalizedText("挖掘机与大吊车", "Excavator & Big Crane", "ショベルとクレーン", "굴착기와 큰 크레인"),
                subtitle = lesson,
                mode = VehicleLessonMode.BUILDER_TRUCK_TEAM,
                iconArt = VehicleArtKind.CRANE_TRUCK,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE4_D21_STRIPES_FOOTPRINTS,
                title = LocalizedText("花纹脚印大侦探", "Stripes & Pawprints", "しま模様と足あと探偵", "무늬·발자국 탐정"),
                subtitle = lesson,
                mode = AnimalLessonMode.COATS_AND_FOOTPRINTS,
                iconArt = AnimalArtKind.ZEBRA,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE4_D22_TRAFFIC_SAFETY,
                title = LocalizedText("红绿灯安全卫士", "Traffic Light Safety", "交通あんぜん隊", "신호등 안전 수비대"),
                subtitle = lesson,
                mode = VehicleLessonMode.TRAFFIC_LIGHT_SAFETY,
                iconArt = VehicleArtKind.LIGHT_GREEN_GO,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE4_D23_ANIMAL_SUPERPOWERS,
                title = LocalizedText("动物本领大百科", "Animal Super Skills", "どうぶつ博士ずかん", "동물 능력 대백과"),
                subtitle = apply,
                mode = AnimalLessonMode.ANIMAL_SUPER_SKILLS,
                iconArt = AnimalArtKind.GIRAFFE,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE4_D24_RESCUE_CAPTAIN,
                title = LocalizedText("救援车队总动员", "Rescue Fleet Captain", "レスキュー隊長", "구조대 총출동"),
                subtitle = apply,
                mode = VehicleLessonMode.RESCUE_HERO_SQUAD,
                iconArt = VehicleArtKind.POLICE_CAR,
                ageRange = 4..5,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE56_D19_FOOTPRINT_TRACKER,
                title = LocalizedText("脚印纹理追踪师", "Pawprint & Coat Tracker", "足あと追跡マスター", "발자국·무늬 추적사"),
                subtitle = apply,
                mode = AnimalLessonMode.COATS_AND_FOOTPRINTS,
                iconArt = AnimalArtKind.LADYBUG,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE56_D20_ROAD_SAFETY_PRO,
                title = LocalizedText("交通安全小交警", "Little Traffic Officer", "ちびっこ交通警察", "교통안전 꼬마 경찰"),
                subtitle = apply,
                mode = VehicleLessonMode.TRAFFIC_LIGHT_SAFETY,
                iconArt = VehicleArtKind.ZEBRA_CROSSWALK,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE56_D21_NATURE_ENCYCLOPEDIA,
                title = LocalizedText("奇妙动物生态秀", "Amazing Animal Science", "ふしぎ動物生態ショー", "신비한 동물 생태쇼"),
                subtitle = apply,
                mode = AnimalLessonMode.ANIMAL_SUPER_SKILLS,
                iconArt = AnimalArtKind.OWL,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE56_D22_MEGA_CONSTRUCTION,
                title = LocalizedText("超级工程建造师", "Mega Construction Team", "スーパー建設マイスター", "슈퍼 중장비 건축가"),
                subtitle = apply,
                mode = VehicleLessonMode.BUILDER_TRUCK_TEAM,
                iconArt = VehicleArtKind.ROAD_ROLLER,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            AnimalWorldLessonPlugin(
                id = DailyCurriculum.AGE56_D23_HABITAT_GUARDIAN,
                title = LocalizedText("地球家园守护官", "Earth Habitat Guardian", "地球のすみか守護隊", "지구 서식지 수호대"),
                subtitle = apply,
                mode = AnimalLessonMode.ANIMAL_HOMES_HABITATS,
                iconArt = AnimalArtKind.HOME_OCEAN,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VehicleTownLessonPlugin(
                id = DailyCurriculum.AGE56_D24_WORLD_CAPTAIN_FINALE,
                title = LocalizedText("火箭潜艇总指挥", "Space & Sea Commander", "宇宙・深海コマンダー", "우주·심해 총사령관"),
                subtitle = pack,
                mode = VehicleLessonMode.SPECIAL_MISSION_DISPATCH,
                iconArt = VehicleArtKind.ROCKET,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )

        // 10. 恐龙岛（DINO_WORLD）6 大分龄主题选关课包
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.DINO_GENTLE_GIANTS,
                title = LocalizedText("温柔长颈大恐龙", "Gentle Dino Giants", "やさしい大恐竜", "온순한 목긴 공룡"),
                subtitle = lesson,
                mode = DinoLessonMode.GENTLE_GIANTS,
                iconArt = DinoArtKind.BRACHIOSAURUS,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.DINO_HORNS_ARMOR,
                title = LocalizedText("尖角铠甲恐龙队", "Horns & Dino Armor", "ツノとよろいの恐竜", "뿔과 갑옷 공룡대"),
                subtitle = lesson,
                mode = DinoLessonMode.HORNS_AND_ARMOR,
                iconArt = DinoArtKind.TRICERATOPS,
                ageRange = 2..5,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.DINO_SKY_SEA,
                title = LocalizedText("飞天翼龙与海龙", "Sky & Sea Reptiles", "空と海の古生物", "하늘 익룡과 바다룡"),
                subtitle = lesson,
                mode = DinoLessonMode.SKY_AND_SEA_DINO,
                iconArt = DinoArtKind.PTEROSAUR,
                ageRange = 3..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.DINO_EGG_BABIES,
                title = LocalizedText("恐龙蛋与龙宝宝", "Dino Eggs & Babies", "恐竜のたまごと赤ちゃん", "공룡 알과 아기공룡"),
                subtitle = lesson,
                mode = DinoLessonMode.DINO_EGG_BABIES,
                iconArt = DinoArtKind.BABY_DINO_EGG,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.DINO_DIETS_TEETH,
                title = LocalizedText("食草龙与霸王龙", "Dino Diets & T-Rex", "草食とティラノ", "초식공룡과 티라노"),
                subtitle = apply,
                mode = DinoLessonMode.DINO_DIETS_TEETH,
                iconArt = DinoArtKind.TREX,
                ageRange = 3..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.DINO_FOSSIL_DIGGERS,
                title = LocalizedText("恐龙化石小考古", "Dino Fossil Diggers", "恐竜の化石ほり", "공룡 화석 발굴대"),
                subtitle = pack,
                mode = DinoLessonMode.FOSSIL_DIGGERS,
                iconArt = DinoArtKind.FOSSIL_SKULL,
                ageRange = 4..6,
                isCapstone = true,
                showInCategoryHub = true
            )
        )

        // 11. 蔬果岛（VEGGIE_GARDEN）6 大分龄主题选关课包
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.GARDEN_CRUNCHY_VEGGIES,
                title = LocalizedText("菜园新鲜大蔬菜", "Crunchy Garden Veggies", "畑の新鮮やさい", "텃밭 신선한 채소"),
                subtitle = lesson,
                mode = GardenLessonMode.CRUNCHY_VEGGIES,
                iconArt = GardenArtKind.TOMATO,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.GARDEN_SWEET_FRUITS,
                title = LocalizedText("果园香甜水果篮", "Sweet Orchard Fruits", "果樹園のあまい果物", "과수원 달콤 과일"),
                subtitle = lesson,
                mode = GardenLessonMode.SWEET_FRUITS,
                iconArt = GardenArtKind.STRAWBERRY,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.GARDEN_WHERE_GROW,
                title = LocalizedText("地上地下哪儿长", "Soil, Vine & Tree", "どこで育つかな", "땅속과 나무 어디 자랄까"),
                subtitle = lesson,
                mode = GardenLessonMode.WHERE_THEY_GROW,
                iconArt = GardenArtKind.CARROT,
                ageRange = 3..5,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.GARDEN_SLICED_SECRETS,
                title = LocalizedText("切开果肉看秘密", "Inside Fruit Slices", "切った断面ひみつ", "과일 단면 속 비밀"),
                subtitle = lesson,
                mode = GardenLessonMode.SLICED_SECRETS,
                iconArt = GardenArtKind.SLICE_WATERMELON,
                ageRange = 3..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.GARDEN_RAINBOW_NUTRITION,
                title = LocalizedText("彩虹蔬果营养盘", "Rainbow Healthy Plate", "虹いろ栄養プレート", "무지개 영양 식판"),
                subtitle = apply,
                mode = GardenLessonMode.RAINBOW_NUTRITION,
                iconArt = GardenArtKind.BROCCOLI,
                ageRange = 4..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.GARDEN_FARM_TABLE,
                title = LocalizedText("从农田到小餐桌", "From Farm to Table", "畑から食卓へ", "농장에서 식탁까지"),
                subtitle = pack,
                mode = GardenLessonMode.FARM_TO_TABLE,
                iconArt = GardenArtKind.CORN,
                ageRange = 4..6,
                isCapstone = true,
                showInCategoryHub = true
            )
        )

        // 12. 天气岛（WEATHER_SEASONS）6 大分龄主题选关课包
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.WEATHER_SKY_SYMBOLS,
                title = LocalizedText("晴雨风雪小天空", "Sun, Rain, Wind & Snow", "晴れ・雨・雪の空", "맑음·비·눈 하늘"),
                subtitle = lesson,
                mode = WeatherLessonMode.SKY_WEATHER,
                iconArt = WeatherArtKind.SUNNY_SUN,
                ageRange = 2..4,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.WEATHER_FOUR_SEASONS,
                title = LocalizedText("春夏秋冬四季歌", "Four Seasons Wheel", "春夏秋冬の季節", "봄여름가을겨울 사계절"),
                subtitle = lesson,
                mode = WeatherLessonMode.FOUR_SEASONS,
                iconArt = WeatherArtKind.SPRING_BLOSSOM,
                ageRange = 2..5,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.WEATHER_DRESS_GEAR,
                title = LocalizedText("看天气穿衣带伞", "Dress for Weather", "おてんきと服装", "날씨에 맞는 옷과 우산"),
                subtitle = lesson,
                mode = WeatherLessonMode.WEATHER_OUTFITS,
                iconArt = WeatherArtKind.YELLOW_UMBRELLA,
                ageRange = 2..5,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.WEATHER_RAINBOW_SCIENCE,
                title = LocalizedText("彩虹水滴小科学", "Rainbow & Water Cycle", "虹と水のふしぎ", "무지개와 물의 과학"),
                subtitle = apply,
                mode = WeatherLessonMode.RAINBOW_WATER_SCIENCE,
                iconArt = WeatherArtKind.RAINBOW_BRIDGE,
                ageRange = 4..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.WEATHER_SEASON_PLAY,
                title = LocalizedText("四季踏青与雪人", "Four-Season Fun", "季節のそとあそび", "사계절 신나는 놀이"),
                subtitle = apply,
                mode = WeatherLessonMode.SEASON_ACTIVITIES,
                iconArt = WeatherArtKind.SNOWMAN,
                ageRange = 3..6,
                showInCategoryHub = true
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.WEATHER_FORECASTER,
                title = LocalizedText("小小气象播报员", "Little Weather Host", "ちびっこ気象キャスター", "꼬마 기상캐스터"),
                subtitle = pack,
                mode = WeatherLessonMode.LITTLE_FORECASTER,
                iconArt = WeatherArtKind.THERMOMETER_WARM,
                ageRange = 4..6,
                isCapstone = true,
                showInCategoryHub = true
            )
        )

        // 13. 四阶第 25–30 天恐龙岛、蔬果岛、天气岛专属分龄蓝图（共 24 节，与独立选关课包双向同步星级）
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE2_D25_GENTLE_BRACHIO,
                title = LocalizedText("长脖子大腕龙", "Tall Brachiosaurus", "首ながブラキオ", "목이 긴 브라키오"),
                subtitle = lesson,
                mode = DinoLessonMode.GENTLE_GIANTS,
                iconArt = DinoArtKind.BRACHIOSAURUS,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE2_D26_CRUNCHY_VEGGIES,
                title = LocalizedText("红番茄与甜玉米", "Red Tomato & Corn", "赤トマトとコーン", "빨간 토마토와 옥수수"),
                subtitle = lesson,
                mode = GardenLessonMode.CRUNCHY_VEGGIES,
                iconArt = GardenArtKind.TOMATO,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE2_D27_SUN_RAIN_SNOW,
                title = LocalizedText("大太阳与下雨云", "Sunny & Rainy Sky", "おひさまと雨ぐも", "해님과 비구름"),
                subtitle = lesson,
                mode = WeatherLessonMode.SKY_WEATHER,
                iconArt = WeatherArtKind.SUNNY_SUN,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE2_D28_HATCH_DINO_EGG,
                title = LocalizedText("咔嚓恐龙蛋破壳", "Hatching Dino Egg", "パカッ恐竜たまご", "우드득 공룡알 부화"),
                subtitle = lesson,
                mode = DinoLessonMode.DINO_EGG_BABIES,
                iconArt = DinoArtKind.BABY_DINO_EGG,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE2_D29_SWEET_FRUIT_PICK,
                title = LocalizedText("大西瓜与甜草莓", "Watermelon & Berry", "スイカと甘いいちご", "수박과 달콤 딸기"),
                subtitle = lesson,
                mode = GardenLessonMode.SWEET_FRUITS,
                iconArt = GardenArtKind.WATERMELON,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE2_D30_UMBRELLA_RAIN_GEAR,
                title = LocalizedText("下雨撑起小黄伞", "Yellow Rain Umbrella", "雨のきいろい傘", "비 오는 날 노란 우산"),
                subtitle = apply,
                mode = WeatherLessonMode.WEATHER_OUTFITS,
                iconArt = WeatherArtKind.YELLOW_UMBRELLA,
                ageRange = 2..3,
                showInCategoryHub = false
            )
        )

        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE3_D25_TRICERATOPS_ARMOR,
                title = LocalizedText("三角龙与背板龙", "Triceratops & Armor", "トリケラとよろい竜", "트리케라와 갑옷공룡"),
                subtitle = lesson,
                mode = DinoLessonMode.HORNS_AND_ARMOR,
                iconArt = DinoArtKind.TRICERATOPS,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE3_D26_SOIL_TREE_VINE,
                title = LocalizedText("拔萝卜与摘苹果", "Pull Carrots & Apples", "にんじん掘りとリンゴ", "당근 뽑기와 사과 따기"),
                subtitle = lesson,
                mode = GardenLessonMode.WHERE_THEY_GROW,
                iconArt = GardenArtKind.CARROT,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE3_D27_FOUR_SEASONS_WHEEL,
                title = LocalizedText("春夏秋冬四季窗", "Four Seasons Window", "四季のまど", "봄여름가을겨울 창문"),
                subtitle = lesson,
                mode = WeatherLessonMode.FOUR_SEASONS,
                iconArt = WeatherArtKind.SPRING_BLOSSOM,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE3_D28_DINO_MOM_NEST,
                title = LocalizedText("慈母龙找蛋宝宝", "Dino Mom & Babies", "恐竜ママとたまご", "엄마 공룡과 아기알"),
                subtitle = lesson,
                mode = DinoLessonMode.DINO_EGG_BABIES,
                iconArt = DinoArtKind.MAIA_MOM,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE3_D29_FRUIT_SLICE_STAR,
                title = LocalizedText("西瓜瓤与苹果星", "Watermelon & Apple Star", "スイカとリンゴの星", "수박 속살과 사과 별"),
                subtitle = apply,
                mode = GardenLessonMode.SLICED_SECRETS,
                iconArt = GardenArtKind.SLICE_APPLE_STAR,
                ageRange = 3..4,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE3_D30_SEASON_OUTDOOR_FUN,
                title = LocalizedText("放风筝与堆雪人", "Fly Kites & Snowman", "たこあげと雪だるま", "연날리기와 눈사람"),
                subtitle = apply,
                mode = WeatherLessonMode.SEASON_ACTIVITIES,
                iconArt = WeatherArtKind.SNOWMAN,
                ageRange = 3..4,
                isCapstone = true,
                showInCategoryHub = false
            )
        )

        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE4_D25_PTEROSAUR_SEA_DINO,
                title = LocalizedText("飞天翼龙与海龙", "Pterosaur & Sea Dino", "翼竜と海の恐竜", "익룡과 바다 공룡"),
                subtitle = lesson,
                mode = DinoLessonMode.SKY_AND_SEA_DINO,
                iconArt = DinoArtKind.PTEROSAUR,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE4_D26_RAINBOW_VEGGIE_PLATE,
                title = LocalizedText("彩虹蔬果不挑食", "Rainbow Healthy Plate", "虹いろやさい皿", "무지개 채소 식판"),
                subtitle = lesson,
                mode = GardenLessonMode.RAINBOW_NUTRITION,
                iconArt = GardenArtKind.BROCCOLI,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE4_D27_RAINBOW_AFTER_RAIN,
                title = LocalizedText("雨后彩虹小科学", "Rainbow Water Science", "雨あがりの虹科学", "비 온 뒤 무지개 과학"),
                subtitle = lesson,
                mode = WeatherLessonMode.RAINBOW_WATER_SCIENCE,
                iconArt = WeatherArtKind.RAINBOW_BRIDGE,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE4_D28_TREX_PLANT_DIETS,
                title = LocalizedText("霸王龙与食草龙", "T-Rex & Plant Eaters", "ティラノと草食竜", "티라노와 초식공룡"),
                subtitle = apply,
                mode = DinoLessonMode.DINO_DIETS_TEETH,
                iconArt = DinoArtKind.TREX,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE4_D29_POPCORN_FARM_KITCHEN,
                title = LocalizedText("玉米变出爆米花", "Corn to Popcorn", "コーンとポップコーン", "옥수수와 팝콘 요리"),
                subtitle = apply,
                mode = GardenLessonMode.FARM_TO_TABLE,
                iconArt = GardenArtKind.FOOD_POPCORN,
                ageRange = 4..5,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE4_D30_WEATHER_DRESS_SMART,
                title = LocalizedText("晴雨冬夏巧穿搭", "Smart Weather Outfits", "四季のおでかけ服", "사계절 똑똑한 옷차림"),
                subtitle = apply,
                mode = WeatherLessonMode.WEATHER_OUTFITS,
                iconArt = WeatherArtKind.WOOL_SCARF_HAT,
                ageRange = 4..5,
                isCapstone = true,
                showInCategoryHub = false
            )
        )

        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE56_D25_DINO_FOSSIL_HUNTER,
                title = LocalizedText("恐龙化石考古队", "Dino Fossil Expedition", "恐竜化石発掘隊", "공룡 화석 탐사대"),
                subtitle = apply,
                mode = DinoLessonMode.FOSSIL_DIGGERS,
                iconArt = DinoArtKind.FOSSIL_SKULL,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE56_D26_FARM_TABLE_CHEF,
                title = LocalizedText("农田餐桌营养师", "Farm-to-Table Master", "農園キッチン博士", "농장 식탁 영양사"),
                subtitle = apply,
                mode = GardenLessonMode.FARM_TO_TABLE,
                iconArt = GardenArtKind.FOOD_TOMATO_SAUCE,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE56_D27_WATER_CYCLE_MASTER,
                title = LocalizedText("水循环与冰晶谜", "Water Cycle Explorer", "水の循環マスター", "물의 순환과 얼음 과학"),
                subtitle = apply,
                mode = WeatherLessonMode.RAINBOW_WATER_SCIENCE,
                iconArt = WeatherArtKind.WATER_VAPOR_SEA,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            DinoWorldLessonPlugin(
                id = DailyCurriculum.AGE56_D28_PREHISTORIC_ECOLOGY,
                title = LocalizedText("史前恐龙大百科", "Prehistoric Dino Atlas", "恐竜生態大図鑑", "선사시대 공룡 대백과"),
                subtitle = apply,
                mode = DinoLessonMode.DINO_DIETS_TEETH,
                iconArt = DinoArtKind.SPINOSAURUS,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            VeggieGardenLessonPlugin(
                id = DailyCurriculum.AGE56_D29_BOTANY_SLICE_LAB,
                title = LocalizedText("植物果实解剖室", "Botany Fruit Lab", "植物断面ラボ", "식물 열매 단면 연구소"),
                subtitle = apply,
                mode = GardenLessonMode.SLICED_SECRETS,
                iconArt = GardenArtKind.SLICE_KIWI,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
        registerPlugin(
            WeatherSeasonsLessonPlugin(
                id = DailyCurriculum.AGE56_D30_JUNIOR_METEOROLOGIST,
                title = LocalizedText("首席气象小博士", "Chief Weather Wizard", "おてんき博士ファイナル", "수석 기상 꼬마박사"),
                subtitle = pack,
                mode = WeatherLessonMode.LITTLE_FORECASTER,
                iconArt = WeatherArtKind.THERMOMETER_WARM,
                ageRange = 5..6,
                isCapstone = true,
                showInCategoryHub = false
            )
        )
    }

    fun registerExternalContentPacks(context: Context) {
        ExternalColorPackRegistrar.registerDiscoveredPacks(context)
    }

    /** 供单元测试在清理外置目录后重置动态注册的外置岛屿与外置关卡。 */
    internal fun clearExternalRegistrationsForTest() {
        synchronized(registryLock) {
            categories.removeAll { it.isExternal }
            plugins.removeAll { it is ExternalGamePlugin }
        }
    }

    fun registerCategory(category: GameCategory) {
        synchronized(registryLock) {
            val existingIdx = categories.indexOfFirst { it.id == category.id }
            if (existingIdx < 0) {
                categories.add(category)
            } else if (categories[existingIdx].isExternal && category.isExternal) {
                categories[existingIdx] = category
            }
        }
    }

    fun registerPlugin(plugin: MiniGamePlugin) {
        synchronized(registryLock) {
            val existingIdx = plugins.indexOfFirst { it.id == plugin.id }
            if (existingIdx < 0) {
                plugins.add(plugin)
            } else if (plugins[existingIdx] is ExternalGamePlugin && plugin is ExternalGamePlugin) {
                plugins[existingIdx] = plugin
            }
        }
    }

    fun getCategories(language: AppLanguage? = null): List<GameCategory> {
        if (language == null) return categories.toList()
        return categories.filter { cat ->
            getPluginsByCategory(cat.id, language = language).isNotEmpty()
        }
    }

    fun getCategory(categoryId: String): GameCategory? = categories.firstOrNull { it.id == categoryId }

    fun getAllRegisteredPlugins(): List<MiniGamePlugin> = plugins.toList()

    fun getPluginsByCategory(
        categoryId: String,
        language: AppLanguage? = null,
        childAge: Int? = null
    ): List<MiniGamePlugin> = plugins.filter { plugin ->
        plugin.showInCategoryHub &&
            plugin.categoryId == categoryId &&
            (language == null || plugin.supportsLanguage(language)) &&
            (childAge == null || childAge in plugin.ageRange)
    }

    /**
     * 按当前宝宝所处年龄段（2岁/3岁/4岁/5–6岁）返回颜色岛、数字岛、逻辑岛、音乐岛的适龄交互剧场精选关卡序列。
     */
    fun getCuratedHubPlugins(
        categoryId: String,
        childAge: Int,
        language: AppLanguage? = null
    ): List<MiniGamePlugin> {
        val tier = DailyCurriculum.tierForAge(childAge)
        val curatedIds: List<String> = when (categoryId) {
            "color" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D02_RED_APPLE,
                    DailyCurriculum.AGE2_D04_YELLOW_BANANA,
                    DailyCurriculum.AGE2_D06_RED_YELLOW_PARTY,
                    DailyCurriculum.AGE2_D08_BLUE_BERRY,
                    DailyCurriculum.AGE2_D13_PURPLE_GRAPE,
                    DailyCurriculum.AGE2_D15_PINK_STRAWBERRY,
                    DailyCurriculum.AGE2_D17_PURPLE_PINK_BASKET,
                    DailyCurriculum.COLOR_MATCH_L1_PACK
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D03_GREEN_PEAR,
                    DailyCurriculum.AGE3_D09_ORANGE_TANGERINE,
                    DailyCurriculum.AGE3_D13_PURPLE_PINK_ORCHARD,
                    DailyCurriculum.AGE3_D17_RAINBOW_SEVEN_FRUITS,
                    DailyCurriculum.COLOR_DAY_1_RED,
                    DailyCurriculum.COLOR_DAY_2_YELLOW,
                    DailyCurriculum.COLOR_DAY_3_BLUE,
                    DailyCurriculum.COLOR_REVIEW_RED_YELLOW,
                    DailyCurriculum.COLOR_MATCH_L2_PACK
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D02_COLOR_MIX_POT,
                    DailyCurriculum.AGE4_D14_MASTER_ALCHEMY_POT,
                    DailyCurriculum.COLOR_HUB_BALLOON_PATCH,
                    DailyCurriculum.COLOR_HUB_RAINBOW_CORNER,
                    DailyCurriculum.COLOR_HUB_TRIPLE_COLOR,
                    DailyCurriculum.COLOR_RAINBOW_SEVEN,
                    DailyCurriculum.COLOR_APPLY_DETECTIVE,
                    DailyCurriculum.COLOR_MATCH_L2_PACK
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.COLOR_HUB_BUTTERFLY_MIRROR,
                    DailyCurriculum.COLOR_HUB_RAINBOW_TRAIN,
                    DailyCurriculum.COLOR_APPLY_MIX_MASTER,
                    DailyCurriculum.COLOR_APPLY_MIX,
                    DailyCurriculum.COLOR_HUB_TRIPLE_COLOR,
                    DailyCurriculum.COLOR_HUB_RAINBOW_CORNER,
                    DailyCurriculum.COLOR_RAINBOW_SEVEN,
                    DailyCurriculum.COLOR_APPLY_DETECTIVE
                )
            }
            "number" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D09_ONE_AND_MANY,
                    DailyCurriculum.NUMBER_DAY_1_ONE,
                    DailyCurriculum.NUMBER_DAY_2_TWO,
                    DailyCurriculum.NUMBER_REVIEW_1_3
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D02_COUNT_1_2,
                    DailyCurriculum.AGE3_D06_HEDGEHOG_TAKE_3,
                    DailyCurriculum.AGE3_D10_COUNT_4_DUCKS,
                    DailyCurriculum.AGE3_D14_FIVE_SHEEP_MEADOW,
                    DailyCurriculum.NUMBER_DAY_3_THREE,
                    DailyCurriculum.NUMBER_DAY_4_FOUR,
                    DailyCurriculum.NUMBER_REVIEW_1_3,
                    DailyCurriculum.NUMBER_SHEEP_FULL
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D04_PINECONE_5_6,
                    DailyCurriculum.AGE4_D06_NUMBER_CONSERVE,
                    DailyCurriculum.AGE4_D10_COMPARE_7_8,
                    DailyCurriculum.AGE4_D13_SHEEP_6_7_PASTURE,
                    DailyCurriculum.AGE4_D16_PASTURE_COMPARE_PLUS,
                    DailyCurriculum.AGE4_D17_FRUIT_STALL_GALA,
                    DailyCurriculum.NUMBER_DAY_5_FIVE,
                    DailyCurriculum.NUMBER_APPLY_COMPARE,
                    DailyCurriculum.NUMBER_SHEEP_FULL
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D01_BOAT_SPLIT_5,
                    DailyCurriculum.AGE56_D05_BOAT_SUBTRACT,
                    DailyCurriculum.AGE56_D08_BOAT_MAKE_10,
                    DailyCurriculum.AGE56_D13_SHEEP_8_9_MEADOW,
                    DailyCurriculum.AGE56_D14_BOAT_SUBTRACT_10,
                    DailyCurriculum.AGE56_D15_TEN_SHEEP_FULL,
                    DailyCurriculum.AGE56_D16_PASTURE_EQUAL_MORE,
                    DailyCurriculum.AGE56_D12_MAGIC_ACADEMY,
                    DailyCurriculum.AGE4_D17_FRUIT_STALL_GALA,
                    DailyCurriculum.NUMBER_APPLY_COMPARE
                )
            }
            "logic" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D01_PEEK_EARS,
                    DailyCurriculum.AGE2_D03_FEED_CARROT,
                    DailyCurriculum.AGE2_D05_BIG_UMBRELLA,
                    DailyCurriculum.AGE2_D07_PEEK_TAILS,
                    DailyCurriculum.AGE2_D10_WEAR_HAT_SHOES,
                    DailyCurriculum.AGE2_D16_FOREST_TREATS,
                    DailyCurriculum.AGE2_D12_TODDLER_GALA
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D01_ROUND_WHEEL,
                    DailyCurriculum.AGE3_D04_SQUARE_WINDOW,
                    DailyCurriculum.AGE3_D05_TOY_FRUIT_SORT,
                    DailyCurriculum.AGE3_D07_TRIANGLE_ROOF,
                    DailyCurriculum.AGE3_D15_SHAPE_WORKSHOP,
                    DailyCurriculum.AGE3_D08_UP_DOWN_IN_OUT,
                    DailyCurriculum.AGE3_D11_RAINY_OUTFIT,
                    DailyCurriculum.AGE3_D12_THREE_BEARS_SIZE,
                    DailyCurriculum.AGE3_D18_LITTLE_STEWARD_GALA,
                    DailyCurriculum.LOGIC_THREE_BEARS_FULL
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D01_BALLOON_PATCH,
                    DailyCurriculum.AGE4_D03_TRAIN_AB,
                    DailyCurriculum.AGE4_D05_SHADOW_DETECTIVE,
                    DailyCurriculum.AGE4_D07_TRAIN_AABB,
                    DailyCurriculum.AGE4_D08_MISSING_PUZZLE,
                    DailyCurriculum.AGE4_D09_SEED_STORY_ORDER,
                    DailyCurriculum.AGE4_D15_LIFE_CYCLE_TRILOGY,
                    DailyCurriculum.AGE4_D11_TRIPLE_ATTRIBUTE,
                    DailyCurriculum.AGE4_D12_RAINBOW_CAPTAIN,
                    DailyCurriculum.AGE4_D18_DETECTIVE_GRAD_SHOW
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D02_FOREST_MAZE,
                    DailyCurriculum.AGE56_D03_SUDOKU_2X2,
                    DailyCurriculum.AGE56_D04_BUTTERFLY_MIRROR,
                    DailyCurriculum.AGE56_D06_SHOP_MEMORY,
                    DailyCurriculum.AGE56_D07_SUDOKU_3X3,
                    DailyCurriculum.AGE56_D09_SHAPE_COMPOSE,
                    DailyCurriculum.AGE56_D10_CLUE_ELIMINATION,
                    DailyCurriculum.AGE56_D11_CODE_BEAR_3STEP,
                    DailyCurriculum.AGE56_D17_TREEHOUSE_MASTER_CUP
                )
            }
            "music" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D11_WHO_KNOCKS_BARK,
                    DailyCurriculum.AGE2_D14_FARM_CHORUS,
                    "age2_sound_weather",
                    "age2_sound_vehicles",
                    DailyCurriculum.AGE2_D18_WIND_CAR_PARADE,
                    DailyCurriculum.MUSIC_TREAT_INSTRUMENT
                )
                CurriculumTier.AGE_3 -> listOf(
                    "age3_sound_tempo",
                    "age3_sound_pitch",
                    DailyCurriculum.AGE3_D16_TEMPO_PITCH_CONCERT,
                    DailyCurriculum.SOUND_FARM_CHORUS,
                    DailyCurriculum.MUSIC_TREAT_INSTRUMENT,
                    DailyCurriculum.MUSIC_FOREST_CONCERT
                )
                CurriculumTier.AGE_4 -> listOf(
                    "age4_rhythm_echo",
                    DailyCurriculum.SOUND_TEMPO_PITCH_MIX,
                    "age3_sound_tempo",
                    "age3_sound_pitch",
                    DailyCurriculum.SOUND_NATURE_VEHICLE_MIX,
                    DailyCurriculum.MUSIC_TREAT_INSTRUMENT,
                    DailyCurriculum.MUSIC_FOREST_CONCERT
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D18_ORCHESTRA_GRAD_GALA,
                    "age4_rhythm_echo",
                    "age3_sound_tempo",
                    "age3_sound_pitch",
                    DailyCurriculum.SOUND_NATURE_VEHICLE_MIX,
                    DailyCurriculum.MUSIC_FOREST_CONCERT,
                    DailyCurriculum.MUSIC_TREAT_INSTRUMENT
                )
            }
            "animal" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D19_FARM_FRIENDS,
                    DailyCurriculum.AGE2_D21_BABY_FIND_MOM,
                    DailyCurriculum.AGE2_D23_PANDA_BAMBOO
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D19_ANIMAL_MENU,
                    DailyCurriculum.AGE3_D21_ANIMAL_HOMES,
                    DailyCurriculum.AGE3_D23_BABY_MOM_PARTY,
                    DailyCurriculum.ANIMAL_FARM_FRIENDS
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D19_HABITAT_EXPLORER,
                    DailyCurriculum.AGE4_D21_STRIPES_FOOTPRINTS,
                    DailyCurriculum.AGE4_D23_ANIMAL_SUPERPOWERS,
                    DailyCurriculum.ANIMAL_FAVORITE_FOOD,
                    DailyCurriculum.ANIMAL_BABY_MOM
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D19_FOOTPRINT_TRACKER,
                    DailyCurriculum.AGE56_D21_NATURE_ENCYCLOPEDIA,
                    DailyCurriculum.AGE56_D23_HABITAT_GUARDIAN,
                    DailyCurriculum.ANIMAL_FAVORITE_FOOD,
                    DailyCurriculum.ANIMAL_BABY_MOM,
                    DailyCurriculum.ANIMAL_FARM_FRIENDS
                )
            }
            "vehicle" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D20_EVERYDAY_WHEELS,
                    DailyCurriculum.AGE2_D22_LAND_SEA_AIR,
                    DailyCurriculum.AGE2_D24_RESCUE_SIRENS
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D20_SKY_SEA_ROAD,
                    DailyCurriculum.AGE3_D22_RESCUE_HEROES,
                    DailyCurriculum.AGE3_D24_BUILDER_TRUCKS,
                    DailyCurriculum.VEHICLE_EVERYDAY_WHEELS
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D20_DIG_AND_LIFT,
                    DailyCurriculum.AGE4_D22_TRAFFIC_SAFETY,
                    DailyCurriculum.AGE4_D24_RESCUE_CAPTAIN,
                    DailyCurriculum.VEHICLE_LAND_SEA_AIR,
                    DailyCurriculum.VEHICLE_EVERYDAY_WHEELS
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D20_ROAD_SAFETY_PRO,
                    DailyCurriculum.AGE56_D22_MEGA_CONSTRUCTION,
                    DailyCurriculum.AGE56_D24_WORLD_CAPTAIN_FINALE,
                    DailyCurriculum.VEHICLE_RESCUE_SQUAD,
                    DailyCurriculum.VEHICLE_LAND_SEA_AIR,
                    DailyCurriculum.VEHICLE_EVERYDAY_WHEELS
                )
            }
            "dino" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D25_GENTLE_BRACHIO,
                    DailyCurriculum.AGE2_D28_HATCH_DINO_EGG,
                    DailyCurriculum.DINO_HORNS_ARMOR
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D25_TRICERATOPS_ARMOR,
                    DailyCurriculum.AGE3_D28_DINO_MOM_NEST,
                    DailyCurriculum.DINO_GENTLE_GIANTS,
                    DailyCurriculum.DINO_SKY_SEA
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D25_PTEROSAUR_SEA_DINO,
                    DailyCurriculum.AGE4_D28_TREX_PLANT_DIETS,
                    DailyCurriculum.DINO_HORNS_ARMOR,
                    DailyCurriculum.DINO_FOSSIL_DIGGERS
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D25_DINO_FOSSIL_HUNTER,
                    DailyCurriculum.AGE56_D28_PREHISTORIC_ECOLOGY,
                    DailyCurriculum.DINO_SKY_SEA,
                    DailyCurriculum.DINO_HORNS_ARMOR,
                    DailyCurriculum.DINO_GENTLE_GIANTS
                )
            }
            "garden" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D26_CRUNCHY_VEGGIES,
                    DailyCurriculum.AGE2_D29_SWEET_FRUIT_PICK
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D26_SOIL_TREE_VINE,
                    DailyCurriculum.AGE3_D29_FRUIT_SLICE_STAR,
                    DailyCurriculum.GARDEN_CRUNCHY_VEGGIES,
                    DailyCurriculum.GARDEN_SWEET_FRUITS
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D26_RAINBOW_VEGGIE_PLATE,
                    DailyCurriculum.AGE4_D29_POPCORN_FARM_KITCHEN,
                    DailyCurriculum.GARDEN_WHERE_GROW,
                    DailyCurriculum.GARDEN_SLICED_SECRETS
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D26_FARM_TABLE_CHEF,
                    DailyCurriculum.AGE56_D29_BOTANY_SLICE_LAB,
                    DailyCurriculum.GARDEN_RAINBOW_NUTRITION,
                    DailyCurriculum.GARDEN_WHERE_GROW,
                    DailyCurriculum.GARDEN_CRUNCHY_VEGGIES
                )
            }
            "weather" -> when (tier) {
                CurriculumTier.AGE_2 -> listOf(
                    DailyCurriculum.AGE2_D27_SUN_RAIN_SNOW,
                    DailyCurriculum.AGE2_D30_UMBRELLA_RAIN_GEAR,
                    DailyCurriculum.WEATHER_FOUR_SEASONS
                )
                CurriculumTier.AGE_3 -> listOf(
                    DailyCurriculum.AGE3_D27_FOUR_SEASONS_WHEEL,
                    DailyCurriculum.AGE3_D30_SEASON_OUTDOOR_FUN,
                    DailyCurriculum.WEATHER_SKY_SYMBOLS,
                    DailyCurriculum.WEATHER_DRESS_GEAR
                )
                CurriculumTier.AGE_4 -> listOf(
                    DailyCurriculum.AGE4_D27_RAINBOW_AFTER_RAIN,
                    DailyCurriculum.AGE4_D30_WEATHER_DRESS_SMART,
                    DailyCurriculum.WEATHER_FOUR_SEASONS,
                    DailyCurriculum.WEATHER_FORECASTER
                )
                CurriculumTier.AGE_5_6 -> listOf(
                    DailyCurriculum.AGE56_D27_WATER_CYCLE_MASTER,
                    DailyCurriculum.AGE56_D30_JUNIOR_METEOROLOGIST,
                    DailyCurriculum.WEATHER_SEASON_PLAY,
                    DailyCurriculum.WEATHER_DRESS_GEAR,
                    DailyCurriculum.WEATHER_FOUR_SEASONS
                )
            }
            else -> emptyList()
        }

        val resolved = curatedIds.mapNotNull { id -> getPlugin(id) }
            .filter { language == null || it.supportsLanguage(language) }
        val externalExtras = plugins.filter { plugin ->
            plugin is ExternalGamePlugin &&
                plugin.categoryId == categoryId &&
                (language == null || plugin.supportsLanguage(language)) &&
                resolved.none { it.id == plugin.id }
        }
        return if (resolved.isNotEmpty() || externalExtras.isNotEmpty()) {
            resolved + externalExtras
        } else {
            getPluginsByCategory(categoryId, language = language)
        }
    }

    /**
     * 返回分岛「全部关卡」视图列表：当前年龄段精选排在最前，其余跨龄关卡按顺序附在后面，并自动去除同源重复别名卡。
     */
    fun getAllHubPluginsOrdered(
        categoryId: String,
        childAge: Int,
        language: AppLanguage? = null
    ): List<MiniGamePlugin> {
        val curated = getCuratedHubPlugins(categoryId, childAge, language)
        val coveredIds = curated.flatMap { DailyCurriculum.equivalentPluginIds(it.id) }.toMutableSet()
        val rest = getPluginsByCategory(categoryId, language = language).filter { candidate ->
            val eq = DailyCurriculum.equivalentPluginIds(candidate.id)
            val alreadyShown = eq.any { it in coveredIds }
            if (!alreadyShown) {
                coveredIds.addAll(eq)
                true
            } else {
                false
            }
        }
        return curated + rest
    }

    fun getCategoryAgeRange(categoryId: String, language: AppLanguage? = null): IntRange? {
        val list = getPluginsByCategory(categoryId, language = language)
        if (list.isEmpty()) return null
        return list.minOf { it.ageRange.first }..list.maxOf { it.ageRange.last }
    }

    fun getPlugin(pluginId: String): MiniGamePlugin? = plugins.firstOrNull { it.id == pluginId }
}

private class PeekPairLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val theme: PeekPairLessonTheme,
    private val iconToken: PeekVisualToken,
    override val ageRange: IntRange
) : MiniGamePlugin {
    override val categoryId = "logic"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker: StickerId = when (theme) {
        PeekPairLessonTheme.PEEK_TAILS -> StickerId.FOREST_DETECTIVE
        else -> StickerId.PEEK_BUNNY
    }

    @Composable
    override fun Icon(modifier: Modifier) {
        PeekPairTokenArtwork(token = iconToken, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        PeekPairScreen(
            language = language,
            audioManager = audioManager,
            lessonTheme = theme,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class ShapeBuilderLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val shape: BasicShapeKind,
    private val iconItem: ShapeLifeItem,
    override val ageRange: IntRange,
    private val mixAllShapes: Boolean = false
) : MiniGamePlugin {
    override val categoryId = "logic"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.SHAPE_CARPENTER

    @Composable
    override fun Icon(modifier: Modifier) {
        ShapeItemCanvas(item = iconItem, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        ShapeBuilderScreen(
            language = language,
            audioManager = audioManager,
            focusShape = shape,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent,
            mixAllShapes = mixAllShapes
        )
    }
}

private class HedgehogCountStopPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: HedgehogLessonMode,
    override val ageRange: IntRange
) : MiniGamePlugin {
    override val categoryId = "number"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker: StickerId = when (mode) {
        HedgehogLessonMode.CABIN_KNOCK_1_2 -> StickerId.PEEK_BUNNY
        HedgehogLessonMode.TAKE_UP_TO_4 -> StickerId.FLUFFY_SHEEP
        HedgehogLessonMode.ONE_AND_MANY,
        HedgehogLessonMode.TAKE_UP_TO_3 -> StickerId.BERRY_HEDGEHOG
    }

    @Composable
    override fun Icon(modifier: Modifier) {
        CountStopModeIcon(mode = mode, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        HedgehogCountStopScreen(
            language = language,
            audioManager = audioManager,
            lessonMode = mode,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class PatternTrainLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val theme: PatternTrainTheme,
    override val ageRange: IntRange,
    override val categoryId: String = "logic"
) : MiniGamePlugin {
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.PATTERN_CAPTAIN

    @Composable
    override fun Icon(modifier: Modifier) {
        when (theme) {
            PatternTrainTheme.STORY_SEED_ORDER ->
                PatternTokenCanvas(token = TrainToken.STORY_SEED_3, modifier = modifier)
            PatternTrainTheme.LIFE_CYCLE_STORIES ->
                PatternTokenCanvas(token = TrainToken.STORY_CATERPILLAR_3, modifier = modifier)
            else ->
                LocomotiveHeadCanvas(modifier = modifier)
        }
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        PatternTrainScreen(
            language = language,
            audioManager = audioManager,
            theme = theme,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class Age4VisualPuzzlePlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: Age4VisualPuzzleMode,
    override val ageRange: IntRange,
    override val categoryId: String = "logic"
) : MiniGamePlugin {
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker: StickerId = when (mode) {
        Age4VisualPuzzleMode.SHADOW_DETECTIVE,
        Age4VisualPuzzleMode.TRIPLE_ATTRIBUTE,
        Age4VisualPuzzleMode.DETECTIVE_MASTER_MIX -> StickerId.FOREST_DETECTIVE
        Age4VisualPuzzleMode.BALLOON_DUAL_PATCH,
        Age4VisualPuzzleMode.MISSING_CORNER_PUZZLE -> StickerId.SHAPE_CARPENTER
    }

    @Composable
    override fun Icon(modifier: Modifier) {
        Age4VisualPuzzleIcon(mode = mode, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        DualAttributePuzzleScreen(
            language = language,
            audioManager = audioManager,
            puzzleMode = mode,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class Age4PineconeLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: Age4NumberLessonMode,
    override val ageRange: IntRange
) : MiniGamePlugin {
    override val categoryId = "number"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker: StickerId = when (mode) {
        Age4NumberLessonMode.STALL_COMPARE_7_8,
        Age4NumberLessonMode.NUMBER_MASTER_GALA -> StickerId.RAINBOW_BASKET
        Age4NumberLessonMode.PINECONE_5_6,
        Age4NumberLessonMode.PIAGET_CONSERVATION -> StickerId.BERRY_HEDGEHOG
    }

    @Composable
    override fun Icon(modifier: Modifier) {
        Age4PineconeModeIcon(mode = mode, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        PineconeConservationScreen(
            language = language,
            audioManager = audioManager,
            lessonMode = mode,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class Age4ColorMixAliasPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    override val ageRange: IntRange
) : MiniGamePlugin {
    override val categoryId = "color"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.MAGIC_CAULDRON
    override val showInCategoryHub = false

    @Composable
    override fun Icon(modifier: Modifier) {
        MagicCauldronIllustration(liquidColor = Color(0xFFFF8C42), bubbleLift = 6f, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        ColorMixCauldronScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBack = onExitToParent,
            levelTitle = title
        )
    }
}

private class ColorMixLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val manifestFile: String,
    override val ageRange: IntRange,
    private val liquidColor: Color = Color(0xFFFF8C42),
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "color"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.MAGIC_CAULDRON

    @Composable
    override fun Icon(modifier: Modifier) {
        MagicCauldronIllustration(liquidColor = liquidColor, bubbleLift = 6f, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        ColorMixCauldronScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBack = onExitToParent,
            contentManifest = manifestFile,
            levelTitle = title
        )
    }
}

private class Age56BoatLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: Age56BoatMode,
    override val ageRange: IntRange
) : MiniGamePlugin {
    override val categoryId = "number"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.RIVER_CAPTAIN

    @Composable
    override fun Icon(modifier: Modifier) {
        Age56BoatModeIcon(mode = mode, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        BoatSplitScreen(
            language = language,
            audioManager = audioManager,
            boatMode = mode,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class Age56GridLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: Age56GridMode,
    override val ageRange: IntRange,
    override val categoryId: String = "logic"
) : MiniGamePlugin {
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker: StickerId = when (mode) {
        Age56GridMode.SUDOKU_2X2,
        Age56GridMode.SUDOKU_3X3,
        Age56GridMode.CLUE_ELIMINATION,
        Age56GridMode.GRAND_LOGIC_MIX -> StickerId.FOREST_DETECTIVE
        Age56GridMode.BUTTERFLY_MIRROR,
        Age56GridMode.SHAPE_COMPOSE -> StickerId.SHAPE_CARPENTER
    }

    @Composable
    override fun Icon(modifier: Modifier) {
        Age56GridModeIcon(mode = mode, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        GridSymmetryScreen(
            language = language,
            audioManager = audioManager,
            gridMode = mode,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class Age56MazeMemoryPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: Age56MazeMemoryMode,
    override val ageRange: IntRange
) : MiniGamePlugin {
    override val categoryId = "logic"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.MAZE_EXPLORER

    @Composable
    override fun Icon(modifier: Modifier) {
        Age56MazeMemoryIcon(mode = mode, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        MazeMemoryScreen(
            language = language,
            audioManager = audioManager,
            mode = mode,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class SortSpaceLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: SortSpaceMode,
    override val ageRange: IntRange
) : MiniGamePlugin {
    override val categoryId = "logic"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker: StickerId = when (mode) {
        SortSpaceMode.BIG_SMALL_UMBRELLA,
        SortSpaceMode.TOY_FRUIT_SORT,
        SortSpaceMode.ALL_AROUND_GALA -> StickerId.BEAR_TRIO
        SortSpaceMode.UP_DOWN_IN_OUT -> StickerId.MAZE_EXPLORER
        SortSpaceMode.WEATHER_OUTFIT -> StickerId.PEEK_BUNNY
    }

    @Composable
    override fun Icon(modifier: Modifier) {
        SortSpaceIcon(mode = mode, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        SortSpaceScreen(
            language = language,
            audioManager = audioManager,
            mode = mode,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class SoundWindowLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val theme: SoundWindowTheme,
    override val ageRange: IntRange,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "music"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.MUSIC_DRUM

    @Composable
    override fun Icon(modifier: Modifier) {
        SoundWindowIcon(theme = theme, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        SoundWindowScreen(
            language = language,
            audioManager = audioManager,
            theme = theme,
            levelTitle = title,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class DailyColorLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val fruitType: FruitType,
    private val fruitColor: Color,
    private val manifestFile: String,
    override val ageRange: IntRange,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "color"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.RAINBOW_BASKET

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteFruitIllustration(fruitType = fruitType, color = fruitColor, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        ColorMatchScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent,
            assetFileName = manifestFile,
            levelTitle = title
        )
    }
}

private class DailyNumberLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val manifestFile: String,
    override val ageRange: IntRange,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "number"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.FLUFFY_SHEEP

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteSheepIllustration(modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        NumberCountScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent,
            contentManifest = manifestFile,
            levelTitlePrefix = title
        )
    }
}

private object ColorFruitDetectivePlugin : MiniGamePlugin {
    override val id = "color_fruit_detective"
    override val categoryId = "color"
    override val title = LocalizedText(
        "果子小侦探",
        "Fruit Detective",
        "くだものたんてい",
        "과일 탐정",
        "Detective de frutas",
        "Détective des fruits"
    )
    override val subtitle = LocalizedText("七色复习", "Color Review", "いろのおさらい", "색 복습", "Repaso de colores", "Révision des couleurs")
    override val ageRange = 4..6
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.RAINBOW_BASKET

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteFruitIllustration(fruitType = FruitType.GRAPE, color = Color(0xFF8C6FD1), modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        ColorMatchScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent,
            assetFileName = GameContentIds.COLOR_DETECTIVE,
            levelTitle = title
        )
    }
}

private object ColorMixCauldronPlugin : MiniGamePlugin {
    override val id = "color_mix_cauldron"
    override val categoryId = "color"
    override val title = LocalizedText("颜料魔法锅", "Magic Color Pot", "まほうのなべ", "마법 물감 솥", "Caldero Mágico", "Chaudron Magique")
    override val subtitle = LocalizedText("用一用", "Use it", "つかってみよう", "써 봐요", "Úsalo", "À toi de jouer")
    override val ageRange = 4..5
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.MAGIC_CAULDRON

    @Composable
    override fun Icon(modifier: Modifier) {
        MagicCauldronIllustration(liquidColor = Color(0xFFFF8C42), bubbleLift = 6f, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        ColorMixCauldronScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBack = onExitToParent
        )
    }
}

private object NumberCompareMorePlugin : MiniGamePlugin {
    override val id = "number_compare_more"
    override val categoryId = "number"
    override val title = LocalizedText(
        "比一比谁更多",
        "More or Less",
        "どちらがおおい？",
        "어느 쪽이 더 많을까?",
        "¿Cuál tiene más?",
        "Lequel en a plus ?"
    )
    override val subtitle = LocalizedText("用一用", "Use it", "つかってみよう", "써 봐요", "Úsalo", "À toi de jouer")
    override val ageRange = 4..6
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.FLUFFY_SHEEP

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteSheepIllustration(modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        NumberCompareScreen(
            language = language,
            audioManager = audioManager,
            onStageCompleted = { onLevelCompleted(1) },
            onBackToHub = onExitToParent
        )
    }
}

private class NumberCompareLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val manifestFile: String,
    override val ageRange: IntRange,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "number"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.FLUFFY_SHEEP

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteSheepIllustration(modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        NumberCompareScreen(
            language = language,
            audioManager = audioManager,
            onStageCompleted = { onLevelCompleted(1) },
            onBackToHub = onExitToParent,
            contentManifest = manifestFile,
            levelTitle = title
        )
    }
}

private class LogicLessonPlugin(
    override val id: String,
    private val roundRange: IntRange,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    override val showInCategoryHub: Boolean = true,
    override val ageRange: IntRange = 3..5
) : MiniGamePlugin {
    override val categoryId = "logic"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.BEAR_TRIO

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteBearIslandIcon(accentColor = IslandLogicMain, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        LogicSortScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent,
            roundRange = roundRange,
            levelTitle = title
        )
    }
}

private class AnimalWorldLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: AnimalLessonMode,
    private val iconArt: AnimalArtKind,
    override val ageRange: IntRange,
    private val isCapstone: Boolean = false,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "animal"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.SAFARI_LION

    @Composable
    override fun Icon(modifier: Modifier) {
        AnimalWorldArtCanvas(art = iconArt, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        AnimalWorldScreen(
            language = language,
            audioManager = audioManager,
            mode = mode,
            levelTitle = title,
            rewardSticker = rewardSticker,
            isCapstone = isCapstone,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class VehicleTownLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: VehicleLessonMode,
    private val iconArt: VehicleArtKind,
    override val ageRange: IntRange,
    private val isCapstone: Boolean = false,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "vehicle"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.RESCUE_FIRETRUCK

    @Composable
    override fun Icon(modifier: Modifier) {
        VehicleTownArtCanvas(art = iconArt, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        VehicleTownScreen(
            language = language,
            audioManager = audioManager,
            mode = mode,
            levelTitle = title,
            rewardSticker = rewardSticker,
            isCapstone = isCapstone,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class DinoWorldLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: DinoLessonMode,
    private val iconArt: DinoArtKind,
    override val ageRange: IntRange,
    private val isCapstone: Boolean = false,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "dino"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.DINO_EXPLORER

    @Composable
    override fun Icon(modifier: Modifier) {
        DinoWorldArtCanvas(art = iconArt, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        DinoWorldScreen(
            language = language,
            audioManager = audioManager,
            mode = mode,
            levelTitle = title,
            rewardSticker = rewardSticker,
            isCapstone = isCapstone,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class VeggieGardenLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: GardenLessonMode,
    private val iconArt: GardenArtKind,
    override val ageRange: IntRange,
    private val isCapstone: Boolean = false,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "garden"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.VEGGIE_GARDENER

    @Composable
    override fun Icon(modifier: Modifier) {
        VeggieGardenArtCanvas(art = iconArt, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        VeggieGardenScreen(
            language = language,
            audioManager = audioManager,
            mode = mode,
            levelTitle = title,
            rewardSticker = rewardSticker,
            isCapstone = isCapstone,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private class WeatherSeasonsLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val mode: WeatherLessonMode,
    private val iconArt: WeatherArtKind,
    override val ageRange: IntRange,
    private val isCapstone: Boolean = false,
    override val showInCategoryHub: Boolean = true
) : MiniGamePlugin {
    override val categoryId = "weather"
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.WEATHER_WIZARD

    @Composable
    override fun Icon(modifier: Modifier) {
        WeatherSeasonsArtCanvas(art = iconArt, modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        WeatherSeasonsScreen(
            language = language,
            audioManager = audioManager,
            mode = mode,
            levelTitle = title,
            rewardSticker = rewardSticker,
            isCapstone = isCapstone,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}
