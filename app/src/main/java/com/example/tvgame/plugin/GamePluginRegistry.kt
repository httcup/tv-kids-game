package com.example.tvgame.plugin

import android.content.Context
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.data.DailyCurriculum
import com.example.tvgame.data.StickerId
import com.example.tvgame.game.ColorMatchScreen
import com.example.tvgame.game.ColorMixCauldronScreen
import com.example.tvgame.game.FruitType
import com.example.tvgame.game.GameContentIds
import com.example.tvgame.game.LogicSortScreen
import com.example.tvgame.game.NumberCompareScreen
import com.example.tvgame.game.NumberCountScreen
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.ui.components.CuteBearIslandIcon
import com.example.tvgame.ui.components.CuteFruitIllustration
import com.example.tvgame.ui.components.CuteSheepIllustration
import com.example.tvgame.ui.components.MagicCauldronIllustration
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
    val icon: @Composable () -> Unit
)

interface MiniGamePlugin {
    val id: String
    val categoryId: String
    val title: LocalizedText
    val subtitle: LocalizedText
    val ageRange: IntRange
    val supportedLanguages: Set<AppLanguage>
    val rewardSticker: StickerId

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
    private val categories = mutableListOf<GameCategory>()
    private val plugins = mutableListOf<MiniGamePlugin>()
    private var initialized = false

    fun ensureBuiltInRegistered() {
        if (initialized) return
        initialized = true

        registerCategory(
            GameCategory(
                id = "color",
                title = LocalizedText("颜色岛", "Color Island", "いろの島", "색깔 섬", "Isla Color", "Île Couleurs"),
                subtitle = LocalizedText("每日一色 · 认跟测", "1 Color a Day", "1にち1いろ", "하루 한 색깔", "1 color al día", "1 couleur par jour"),
                voicePrompt = LocalizedText(
                    "颜色岛，每天认识一种颜色和果子",
                    "Color Island. Learn one color fruit each day!",
                    "いろの島。まいにちひとつずついろをおぼえよう。",
                    "색깔 섬이에요. 매일 하나씩 색깔과 과일을 배워요.",
                    "Isla Color. Aprende un color cada día.",
                    "Île Couleurs. Apprends une couleur par jour."
                ),
                voiceCue = VoiceCue.ISLAND_COLOR,
                accentColor = IslandColorMain,
                depthColor = IslandColorDepth,
                icon = {
                    CuteFruitIllustration(
                        fruitType = FruitType.APPLE,
                        color = Color(0xFFEF5B5B),
                        modifier = Modifier.size(100.dp)
                    )
                }
            )
        )

        registerCategory(
            GameCategory(
                id = "number",
                title = LocalizedText("数字岛", "Number Island", "かずの島", "숫자 섬", "Isla Números", "Île Nombres"),
                subtitle = LocalizedText("每日一数 · 认跟测", "1 Number a Day", "1にち1つのかず", "하루 한 숫자", "1 número al día", "1 nombre par jour"),
                voicePrompt = LocalizedText(
                    "数字岛，先认识几只小羊，再跟着数和测一测",
                    "Number Island. Meet, follow, and count the sheep!",
                    "かずの島。ひつじがなんびきいるかかぞえよう。",
                    "숫자 섬이에요. 양이 몇 마리 있는지 배워봐요.",
                    "Isla Números. Cuenta cuántas ovejas hay.",
                    "Île Nombres. Compte les moutons dans le pré."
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
                subtitle = LocalizedText("大中小排队", "Sort by Size", "おおきさならべ", "크기 순서", "Ordenar tamaños", "Trier par taille"),
                voicePrompt = LocalizedText(
                    "逻辑岛，帮小熊按大中小排排队",
                    "Logic Island. Sort the bears from big to small.",
                    "パズルの島。くまをおおきいじゅんにならべよう。",
                    "논리 섬이에요. 곰 인형을 크기 순서대로 줄 세워봐요.",
                    "Isla Lógica. Ordena los osos de grande a pequeño.",
                    "Île Logique. Range les ours du plus grand au plus petit."
                ),
                voiceCue = VoiceCue.ISLAND_LOGIC,
                accentColor = IslandLogicMain,
                depthColor = IslandLogicDepth,
                icon = {
                    CuteBearIslandIcon(
                        accentColor = IslandLogicMain,
                        modifier = Modifier.size(100.dp)
                    )
                }
            )
        )

        // 颜色岛：每天一个单一认知（先认识 -> 再跟 -> 再测），后接魔法混色锅与综合侦探
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_1_RED,
                title = LocalizedText("红色的苹果", "Red Apple", "あかいりんご", "빨간 사과", "Manzana Roja", "Pomme Rouge", "紅色的蘋果", "Táo Đỏ", "Maçã Vermelha"),
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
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
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
                fruitType = FruitType.BANANA,
                fruitColor = Color(0xFFF6C65B),
                manifestFile = GameContentIds.COLOR_DAILY_YELLOW,
                ageRange = 2..4
            )
        )
        registerPlugin(
            DailyColorLessonPlugin(
                id = DailyCurriculum.COLOR_DAY_3_BLUE,
                title = LocalizedText("蓝色的蓝莓", "Blue Blueberry", "あおいブルーベリー", "파란 블루베리", "Arándano Azul", "Myrtille Bleue", "藍色的藍莓", "Việt Quất Xanh", "Mirtilo Azul"),
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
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
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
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
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
                fruitType = FruitType.ORANGE,
                fruitColor = Color(0xFFFF8C42),
                manifestFile = GameContentIds.COLOR_DAILY_ORANGE,
                ageRange = 3..5
            )
        )
        registerPlugin(ColorMixCauldronPlugin)
        registerPlugin(ColorFruitDetectivePlugin)

        // 数字岛：每天认识一个数量（认 → 跟 → 测），后接数量比较
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_1_TWO,
                title = LocalizedText("2 只小羊", "2 Sheep", "2ひきのひつじ", "양 2마리", "2 Ovejas", "2 Moutons", "2 隻小羊", "2 Chú Cừu", "2 Ovelhas"),
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
                manifestFile = GameContentIds.NUMBER_DAILY_2,
                ageRange = 2..4
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_2_THREE,
                title = LocalizedText("3 只小羊", "3 Sheep", "3びきのひつじ", "양 3마리", "3 Ovejas", "3 Moutons", "3 隻小羊", "3 Chú Cừu", "3 Ovelhas"),
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
                manifestFile = GameContentIds.NUMBER_DAILY_3,
                ageRange = 3..5
            )
        )
        registerPlugin(
            DailyNumberLessonPlugin(
                id = DailyCurriculum.NUMBER_DAY_3_FOUR,
                title = LocalizedText("4 只小羊", "4 Sheep", "4ひきのひつじ", "양 4마리", "4 Ovejas", "4 Moutons", "4 隻小羊", "4 Chú Cừu", "4 Ovelhas"),
                subtitle = LocalizedText("认 → 跟 → 测", "Meet · Follow · Quiz", "みる・まね・クイズ", "보기 · 따라 · 퀴즈", "Mira · Sigue · Quiz", "Voir · Suivre · Quiz", "認 → 跟 → 測", "Xem · Theo · Đố", "Ver · Seguir · Quiz"),
                manifestFile = GameContentIds.NUMBER_DAILY_4,
                ageRange = 3..5
            )
        )
        registerPlugin(NumberCompareMorePlugin)

        // 逻辑岛
        registerPlugin(LogicBearSortPlugin)
    }

    fun registerExternalContentPacks(context: Context) {
        ExternalColorPackRegistrar.registerDiscoveredPacks(context)
    }

    fun registerCategory(category: GameCategory) {
        if (categories.none { it.id == category.id }) {
            categories.add(category)
        }
    }

    fun registerPlugin(plugin: MiniGamePlugin) {
        if (plugins.none { it.id == plugin.id }) {
            plugins.add(plugin)
        }
    }

    fun getCategories(language: AppLanguage? = null): List<GameCategory> {
        if (language == null) return categories.toList()
        return categories.filter { cat ->
            getPluginsByCategory(cat.id, language = language).isNotEmpty()
        }
    }

    fun getCategory(categoryId: String): GameCategory? = categories.firstOrNull { it.id == categoryId }

    fun getPluginsByCategory(
        categoryId: String,
        language: AppLanguage? = null,
        childAge: Int? = null
    ): List<MiniGamePlugin> = plugins.filter { plugin ->
        plugin.categoryId == categoryId &&
            (language == null || plugin.supportsLanguage(language)) &&
            (childAge == null || childAge in plugin.ageRange)
    }

    fun getCategoryAgeRange(categoryId: String, language: AppLanguage? = null): IntRange? {
        val list = getPluginsByCategory(categoryId, language = language)
        if (list.isEmpty()) return null
        return list.minOf { it.ageRange.first }..list.maxOf { it.ageRange.last }
    }

    fun getPlugin(pluginId: String): MiniGamePlugin? = plugins.firstOrNull { it.id == pluginId }
}

private class DailyColorLessonPlugin(
    override val id: String,
    override val title: LocalizedText,
    override val subtitle: LocalizedText,
    private val fruitType: FruitType,
    private val fruitColor: Color,
    private val manifestFile: String,
    override val ageRange: IntRange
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
    override val ageRange: IntRange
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
    override val subtitle = LocalizedText(
        "综合复习挑战",
        "Review Challenge",
        "まとめクイズ",
        "종합 퀴즈",
        "Reto final",
        "Défi révision"
    )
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
    override val subtitle = LocalizedText("神奇混色", "Mix Colors", "いろをまぜよう", "색 섞기", "Mezcla colores", "Mélange couleurs")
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
    override val subtitle = LocalizedText(
        "左右比多少",
        "Compare Groups",
        "かずくらべ",
        "수 비교",
        "Comparar",
        "Comparer"
    )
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

private object LogicBearSortPlugin : MiniGamePlugin {
    override val id = "logic_bear_sort"
    override val categoryId = "logic"
    override val title = LocalizedText("大中小排排队", "Sort by Size", "おおきさならべ", "크기 순서대로", "Ordenar tamaños", "Trier par taille")
    override val subtitle = LocalizedText("按大小摆放", "Big to Small", "もってならべよう", "집어서 놓기", "Grande a pequeño", "Grand au petit")
    override val ageRange = 3..5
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
            onBackToHome = onExitToParent
        )
    }
}
