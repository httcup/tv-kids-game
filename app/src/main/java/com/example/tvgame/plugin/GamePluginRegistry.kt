package com.example.tvgame.plugin

import androidx.compose.foundation.layout.size
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.data.StickerId
import com.example.tvgame.game.ColorMatchJsonLoader
import com.example.tvgame.game.ColorMatchScreen
import com.example.tvgame.game.ColorMixCauldronScreen
import com.example.tvgame.game.FruitType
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

/**
 * 迷你游戏插件接口：
 * 每个插件必须声明：
 * - [ageRange]：适合的儿童年龄段（如 2..4、3..5、4..6）
 * - [supportedLanguages]：该插件支持的语言集合（例如拼音插件可仅声明 setOf(AppLanguage.ZH)）
 */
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

/** Home / hub badge: recommended age + relative difficulty (still playable). */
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

/** Slight dim alpha for non-matching age (mild — card stays selectable). */
fun ageMismatchContentAlpha(childAge: Int, range: IntRange, focused: Boolean): Float =
    if (isChildAgeInRange(childAge, range)) 1f
    else if (focused) 0.88f else 0.68f

/** Hub badge only when the current UI language is not supported (no "🌐 N" when OK). */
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

/**
 * 插件与类别注册中心（支持按语言与年龄段查询过滤）
 */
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
                subtitle = LocalizedText("找果子 · 进阶 · 魔法锅", "Fruits · More colors · Pot", "くだもの・もっと・なべ", "과일 · 심화 · 솥", "Frutas y más", "Fruits et chaudron"),
                voicePrompt = LocalizedText(
                    "颜色岛，找同色果子和颜料魔法锅",
                    "Color Island. Match fruits and mix magic colors.",
                    "いろの島。くだものとまほうのなべであそぼう。",
                    "색깔 섬이에요. 과일 찾기와 마법 물감 놀이가 있어요.",
                    "Isla Color. Empareja frutas y mezcla colores.",
                    "Île Couleurs. Associe les fruits et mélange les couleurs."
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
                subtitle = LocalizedText("数数 · 比多少", "Count · More or less", "かぞえ・くらべ", "세기 · 비교", "Contar y comparar", "Compter et comparer"),
                voicePrompt = LocalizedText(
                    "数字岛，数数草地上有几只小羊",
                    "Number Island. Count how many sheep are on the grass.",
                    "かずの島。ひつじがなんびきいるかかぞえよう。",
                    "숫자 섬이에요. 풀밭에 양이 몇 마리 있는지 세어봐요.",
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

        registerPlugin(ColorFruitMatchPlugin)
        registerPlugin(ColorFruitMatchAdvPlugin)
        registerPlugin(ColorFruitDetectivePlugin)
        registerPlugin(ColorMixCauldronPlugin)
        registerPlugin(NumberSheepCountPlugin)
        registerPlugin(NumberCompareMorePlugin)
        registerPlugin(LogicBearSortPlugin)
    }

    /**
     * 读取 [ExternalContentStorage] 下的 manifest，注册外置颜色选关（覆盖内置题在加载时自动生效）。
     * 每次冷启动调用即可。
     */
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

private object ColorFruitMatchPlugin : MiniGamePlugin {
    override val id = "color_fruit_match"
    override val categoryId = "color"
    override val title = LocalizedText("第 1 关：找同色果子", "Level 1: Match Fruits", "レベル1：くだもの探し", "1단계: 같은 색 과일", "Nivel 1: Frutas", "Niveau 1 : Fruits")
    override val subtitle = LocalizedText("认识红黄蓝绿紫", "Learn basic colors", "いろをおぼえよう", "기본 색깔 익히기", "Aprende colores", "Apprends les couleurs")
    override val ageRange = 2..4
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.RAINBOW_BASKET

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteFruitIllustration(fruitType = FruitType.APPLE, color = Color(0xFFEF5B5B), modifier = modifier)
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
            assetFileName = ColorMatchJsonLoader.DEFAULT_ASSET_FILE,
            levelTitle = LocalizedText(
                "颜色岛 · 第 1 关",
                "Color Island · Level 1",
                "いろの島 · レベル 1",
                "색깔 섬 · 1단계",
                "Isla Color · Nivel 1",
                "Île Couleurs · Niv. 1"
            )
        )
    }
}

private object ColorFruitMatchAdvPlugin : MiniGamePlugin {
    override val id = "color_fruit_match_adv"
    override val categoryId = "color"
    override val title = LocalizedText(
        "第 2 关：颜色大考验",
        "Level 2: Color Challenge",
        "レベル2：いろチャレンジ",
        "2단계: 색깔 도전",
        "Nivel 2: Reto de colores",
        "Niveau 2 : Défi couleurs"
    )
    override val subtitle = LocalizedText(
        "黄橙蓝紫粉",
        "Yellow, orange & more",
        "いろをくらべよう",
        "색 구분하기",
        "Más colores",
        "Encore des couleurs"
    )
    override val ageRange = 3..5
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.RAINBOW_BASKET

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteFruitIllustration(fruitType = FruitType.STRAWBERRY, color = Color(0xFFFF7EB3), modifier = modifier)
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
            assetFileName = "color_match_level2_manifest.json",
            levelTitle = LocalizedText(
                "颜色岛 · 第 2 关",
                "Color Island · Level 2",
                "いろの島 · レベル 2",
                "색깔 섬 · 2단계",
                "Isla Color · Nivel 2",
                "Île Couleurs · Niv. 2"
            )
        )
    }
}

private object ColorFruitDetectivePlugin : MiniGamePlugin {
    override val id = "color_fruit_detective"
    override val categoryId = "color"
    override val title = LocalizedText(
        "果子侦探",
        "Fruit Detective",
        "くだものたんてい",
        "과일 탐정",
        "Detective de frutas",
        "Détective des fruits"
    )
    override val subtitle = LocalizedText(
        "四选一难关",
        "Pick 1 of 4",
        "4つからえらぶ",
        "4개 중 고르기",
        "Elige entre 4",
        "Choisis parmi 4"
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
            assetFileName = "color_match_detective_manifest.json",
            levelTitle = LocalizedText(
                "颜色岛 · 果子侦探",
                "Color Island · Fruit Detective",
                "いろの島 · くだものたんてい",
                "색깔 섬 · 과일 탐정",
                "Isla Color · Detective",
                "Île Couleurs · Détective"
            )
        )
    }
}

private object ColorMixCauldronPlugin : MiniGamePlugin {
    override val id = "color_mix_cauldron"
    override val categoryId = "color"
    override val title = LocalizedText("第 3 关：颜料魔法锅", "Level 3: Magic Color Pot", "レベル3：まほうのなべ", "3단계: 마법 물감 솥", "Nivel 3: Caldero Mágico", "Niveau 3 : Chaudron")
    override val subtitle = LocalizedText("神奇混色变变变", "Mix two colors", "いろをまぜよう", "두 가지 색 섞기", "Mezcla colores", "Mélange les couleurs")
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

private object NumberSheepCountPlugin : MiniGamePlugin {
    override val id = "number_sheep_count"
    override val categoryId = "number"
    override val title = LocalizedText("数数有几只", "Count the Sheep", "ひつじをかぞえよう", "양 세기 놀이", "Contar ovejas", "Compter les moutons")
    override val subtitle = LocalizedText("1–6 数量启蒙", "Numbers 1 to 6", "1から6まで", "1~6 숫자", "Números 1–6", "Nombres 1 à 6")
    override val ageRange = 3..5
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
            onBackToHome = onExitToParent
        )
    }
}

private object NumberCompareMorePlugin : MiniGamePlugin {
    override val id = "number_compare_more"
    override val categoryId = "number"
    override val title = LocalizedText(
        "比一比谁更多",
        "Which Side Has More?",
        "どちらがおおい？",
        "어느 쪽이 더 많을까?",
        "¿Qué lado tiene más?",
        "Quel côté en a plus ?"
    )
    override val subtitle = LocalizedText(
        "左右两群比数量",
        "Compare two groups",
        "ひだりみぎくらべ",
        "양쪽 비교",
        "Comparar grupos",
        "Comparer les groupes"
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
    override val subtitle = LocalizedText("两步式拿起放下", "Pick up & place", "もってならべよう", "집어서 놓기", "Recoger y colocar", "Prendre et poser")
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
