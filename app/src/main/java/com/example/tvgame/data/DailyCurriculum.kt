package com.example.tvgame.data

import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GamePluginRegistry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 十大电视遥控器原生交互剧场引擎（对应 docs/AGE_CURRICULUM.md）
 */
enum class EngineArchetype(val capabilityBadge: LocalizedText) {
    PEEK_PAIR(LocalizedText("特征与配对", "Feature & Pairing", "ペアあわせ", "특징과 짝맞추기")),
    SOUND_WINDOW(LocalizedText("听觉与律动", "Listening & Rhythm", "おととリズム", "청각과 리듬")),
    COLOR_LAB(LocalizedText("色彩与混色", "Color & Mixing", "いろと混色", "색채와 혼색")),
    SHAPE_BUILDER(LocalizedText("图形与空间", "Shapes & Vision", "図形と空間", "도형과 공간")),
    SORT_SPACE(LocalizedText("分类与方位", "Sorting & Space", "なかま分け", "분류와 위치")),
    COUNT_STOP(LocalizedText("数感与守恒", "Number Sense", "かずの感覚", "수 감각과 보존")),
    PATTERN_TRAIN(LocalizedText("规律与排序", "Patterns & Order", "きまりと順序", "규칙과 순서")),
    BOAT_SPLIT(LocalizedText("分合与加减", "Number Bonds", "数の合成・分解", "가르기와 모으기")),
    GRID_SYMMETRY(LocalizedText("数独与推理", "Sudoku & Symmetry", "推理と対称", "스도쿠와 대칭")),
    MAZE_MEMORY(LocalizedText("路径与记忆", "Maze & Memory", "めいろと記憶", "미로와 작업기억"))
}

/**
 * 2–6 岁四阶独立早教课程体系（每阶段 18 天独立大纲，共 72 天 / 198 小节连播）：
 * - [AGE_2]   2 岁托班（感官萌芽）：每日 2 小节（18天 · 36节），客体恒常、三原色+紫粉甜果、生活配对、农场与自然听音；
 * - [AGE_3]   3 岁小班（分类数感）：每日 3 小节（18天 · 54节），基础形状与综合工坊、功能归类、1–5 数感、七色彩虹与空间管家；
 * - [AGE_4]   4 岁中班（规律关系）：每日 3 小节（18天 · 54节），双维合成、炼金大师混色、生命成长规律、6–8 双排数感与数量守恒；
 * - [AGE_5_6] 5–6 岁大班（逻辑思维）：每日 3 小节（18天 · 54节），1–10 满牧场、十格木船凑十与减法、树屋数独大师赛、方向迷宫与工作记忆。
 */
enum class CurriculumTier(
    val ageRange: IntRange,
    val dailyStepCount: Int,
    val shortBadge: LocalizedText,
    val parentSummary: LocalizedText
) {
    AGE_2(
        ageRange = 2..2,
        dailyStepCount = 2,
        shortBadge = LocalizedText("感官", "Age 2", "2さい", "2세", "2 años", "2 ans", "感官", "2 tuổi", "2 anos"),
        parentSummary = LocalizedText(
            "🌱 2岁感官班（每日 2 节 · 18天）：躲猫猫配对 · 红黄蓝紫粉甜果 · 农场声音屋",
            "🌱 Age 2 Sensory (2 parts/day · 18d): Peek-a-boo pairs, five bright colors & farm sound windows",
            "🌱 2さい感覚コース（1日2ステージ・18日）：いないいないばあ・カラフル果物・おとの窓",
            "🌱 2세 감각반 (하루 2단계 · 18일): 까꿍 짝맞추기 · 다섯 색깔 과일 · 소리 창문"
        )
    ),
    AGE_3(
        ageRange = 3..3,
        dailyStepCount = 3,
        shortBadge = LocalizedText("分类", "Age 3", "3さい", "3세", "3 años", "3 ans", "分類", "3 tuổi", "3 anos"),
        parentSummary = LocalizedText(
            "🌿 3岁小班（每日 3 节 · 18天）：形状大工坊 · 七色果园 · 1–5 数感 · 生活空间大管家",
            "🌿 Age 3 Pre-K (3 parts/day · 18d): Shape workshop, 7-color orchard, count 1–5 & space steward",
            "🌿 3さいコース（1日3ステージ・18日）：かたち工房・7いろ果樹園・1〜5のかず・空間整理",
            "🌿 3세 놀이반 (하루 3단계 · 18일): 모양 공방 · 7색 과수원 · 숫자 1–5 · 생활 공간 대장"
        )
    ),
    AGE_4(
        ageRange = 4..4,
        dailyStepCount = 3,
        shortBadge = LocalizedText("规律", "Age 4", "4さい", "4세", "4 años", "4 ans", "規律", "4 tuổi", "4 anos"),
        parentSummary = LocalizedText(
            "🎈 4岁中班（每日 3 节 · 18天）：双维补丁 · 大师炼金锅 · 生命成长规律 · 6–8 守恒与比多少",
            "🎈 Age 4 Explorer (3 parts/day · 18d): 2D patches, master color pot, life cycles & 6–8 conservation",
            "🎈 4さいコース（1日3ステージ・18日）：いろ×かたち・混色マスター・成長の順序・6〜8の保存",
            "🎈 4세 탐구반 (하루 3단계 · 18일): 색×모양 패치 · 마스터 혼색 · 성장 이야기 · 6–8 수 보존"
        )
    ),
    AGE_5_6(
        ageRange = 5..6,
        dailyStepCount = 3,
        shortBadge = LocalizedText("思维", "Ages 5–6", "5〜6さい", "5–6세", "5–6 años", "5–6 ans", "思維", "5–6 tuổi", "5–6 anos"),
        parentSummary = LocalizedText(
            "🚀 5–6岁大班（每日 3 节 · 18天）：10羊满牧场 · 十格船加减法 · 树屋逻辑大师赛 · 迷宫编程",
            "🚀 Ages 5–6 Logic (3 parts/day · 18d): 10-sheep meadow, make-10 & subtraction boats, sudoku master & coding",
            "🚀 5〜6さい思考コース（1日3ステージ・18日）：10の牧場・加減ボート・3×3推理マスター・めいろ",
            "🚀 5–6세 사고력반 (하루 3단계 · 18일): 10마리 목장 · 가르기·모으기 배 · 논리 마스터 · 코딩 미로"
        )
    )
}

enum class DailyStepRole {
    /** 第 1 节：今日唯一主新知（完整交互剧场） */
    NEW_CONCEPT,
    /** 第 2 节：艾宾浩斯旧知闪回（跳过初见长前摇，直入跟练+小测） */
    FLASHBACK,
    /** 跨维听觉/空间/因果应用甜点 */
    CROSS_TREAT
}

data class BlueprintExtraStep(
    val role: DailyStepRole,
    val blueprintId: String,
    val fallbackPluginId: String
)

/**
 * 四阶 72 天大纲中的单日完整课程蓝图定义：
 * - [blueprintId] 为新体系独立课程 ID（如 `age2_d01_peek_ears`、`age56_d17_treehouse_master_cup`）；
 * - 当对应新引擎关卡已在 `GamePluginRegistry` 注册时直接激活；尚未注册时平滑回退到 [fallbackPluginId]。
 */
data class CurriculumDayBlueprint(
    val tier: CurriculumTier,
    val dayNumber: Int,
    val blueprintId: String,
    val engine: EngineArchetype,
    val title: LocalizedText,
    val teachingGoal: String,
    val fallbackPluginId: String,
    val extraSteps: List<BlueprintExtraStep>
)

data class DailySessionStep(
    val stepIndex: Int,
    val role: DailyStepRole,
    val pluginId: String,
    val blueprintId: String = pluginId,
    val quickReview: Boolean = false
)

data class TodayLessonPlan(
    val tier: CurriculumTier,
    val dayNumber: Int,
    val blueprintId: String,
    val todayPluginId: String,
    val steps: List<DailySessionStep>,
    val completedStepsToday: Int,
    val completedToday: Boolean,
    val tomorrowBlueprintId: String,
    val tomorrowPluginId: String
) {
    val totalSteps: Int get() = steps.size
    val nextStepIndex: Int
        get() = if (completedToday || steps.isEmpty()) {
            0
        } else {
            completedStepsToday.coerceIn(0, steps.lastIndex)
        }
}

object DailyCurriculum {
    // 已注册基础与扩容独立课包插件常量
    const val COLOR_DAY_1_RED = "color_day1_red_apple"
    const val COLOR_DAY_2_YELLOW = "color_day2_yellow_banana"
    const val COLOR_REVIEW_RED_YELLOW = "color_review_red_yellow"
    const val COLOR_DAY_3_BLUE = "color_day3_blue_berry"
    const val COLOR_DAY_4_GREEN = "color_day4_green_pear"
    const val COLOR_DAY_5_ORANGE = "color_day5_orange_fruit"
    const val COLOR_DAY_6_PURPLE = "color_day6_purple_grape"
    const val COLOR_DAY_7_PINK = "color_day7_pink_strawberry"
    const val COLOR_REVIEW_PURPLE_PINK = "color_review_purple_pink"
    const val COLOR_RAINBOW_SEVEN = "color_rainbow_seven"
    const val COLOR_MATCH_L1_PACK = "color_match_level1_pack"
    const val COLOR_MATCH_L2_PACK = "color_match_level2_pack"
    const val COLOR_APPLY_MIX = "color_mix_cauldron"
    const val COLOR_APPLY_MIX_MASTER = "color_mix_master"
    const val COLOR_APPLY_DETECTIVE = "color_fruit_detective"

    const val NUMBER_DAY_1_ONE = "number_day1_one"
    const val NUMBER_DAY_2_TWO = "number_day2_two"
    const val NUMBER_DAY_3_THREE = "number_day3_three"
    const val NUMBER_REVIEW_1_3 = "number_review_1_3"
    const val NUMBER_DAY_4_FOUR = "number_day4_four"
    const val NUMBER_DAY_5_FIVE = "number_day5_five"
    const val NUMBER_DAY_6_7 = "number_day6_7"
    const val NUMBER_DAY_8_9 = "number_day8_9"
    const val NUMBER_DAY_10_TEN = "number_day10_ten"
    const val NUMBER_SHEEP_FULL = "number_sheep_count_full"
    const val NUMBER_APPLY_COMPARE = "number_compare_more"
    const val NUMBER_APPLY_COMPARE_PLUS = "number_compare_challenge"

    const val LOGIC_BIG = "logic_sort_big"
    const val LOGIC_MEDIUM_SMALL = "logic_sort_medium_small"
    const val LOGIC_LINEUP = "logic_sort_lineup"
    const val LOGIC_THREE_BEARS_FULL = "logic_three_bears_full"

    const val MUSIC_TREAT_INSTRUMENT = "music_instrument_quiz"
    const val MUSIC_FOREST_CONCERT = "music_forest_concert"
    const val SOUND_FARM_CHORUS = "sound_farm_chorus"
    const val SOUND_NATURE_VEHICLE_MIX = "sound_nature_vehicle_mix"
    const val SOUND_TEMPO_PITCH_MIX = "sound_tempo_pitch_mix"

    // 四阶独立蓝图课程 ID 常量（4 × 18 = 72 课）
    const val AGE2_D01_PEEK_EARS = "age2_d01_peek_ears"
    const val AGE2_D02_RED_APPLE = "age2_d02_red_apple"
    const val AGE2_D03_FEED_CARROT = "age2_d03_feed_carrot"
    const val AGE2_D04_YELLOW_BANANA = "age2_d04_yellow_banana"
    const val AGE2_D05_BIG_UMBRELLA = "age2_d05_big_umbrella"
    const val AGE2_D06_RED_YELLOW_PARTY = "age2_d06_red_yellow_party"
    const val AGE2_D07_PEEK_TAILS = "age2_d07_peek_tails"
    const val AGE2_D08_BLUE_BERRY = "age2_d08_blue_berry"
    const val AGE2_D09_ONE_AND_MANY = "age2_d09_one_and_many"
    const val AGE2_D10_WEAR_HAT_SHOES = "age2_d10_wear_hat_shoes"
    const val AGE2_D11_WHO_KNOCKS_BARK = "age2_d11_who_knocks_bark"
    const val AGE2_D12_TODDLER_GALA = "age2_d12_toddler_gala"
    const val AGE2_D13_PURPLE_GRAPE = "age2_d13_purple_grape"
    const val AGE2_D14_FARM_CHORUS = "age2_d14_farm_chorus"
    const val AGE2_D15_PINK_STRAWBERRY = "age2_d15_pink_strawberry"
    const val AGE2_D16_FOREST_TREATS = "age2_d16_forest_treats"
    const val AGE2_D17_PURPLE_PINK_BASKET = "age2_d17_purple_pink_basket"
    const val AGE2_D18_WIND_CAR_PARADE = "age2_d18_wind_car_parade"

    const val AGE3_D01_ROUND_WHEEL = "age3_d01_round_wheel"
    const val AGE3_D02_COUNT_1_2 = "age3_d02_count_1_2"
    const val AGE3_D03_GREEN_PEAR = "age3_d03_green_pear"
    const val AGE3_D04_SQUARE_WINDOW = "age3_d04_square_window"
    const val AGE3_D05_TOY_FRUIT_SORT = "age3_d05_toy_fruit_sort"
    const val AGE3_D06_HEDGEHOG_TAKE_3 = "age3_d06_hedgehog_take_3"
    const val AGE3_D07_TRIANGLE_ROOF = "age3_d07_triangle_roof"
    const val AGE3_D08_UP_DOWN_IN_OUT = "age3_d08_up_down_in_out"
    const val AGE3_D09_ORANGE_TANGERINE = "age3_d09_orange_tangerine"
    const val AGE3_D10_COUNT_4_DUCKS = "age3_d10_count_4_ducks"
    const val AGE3_D11_RAINY_OUTFIT = "age3_d11_rainy_outfit"
    const val AGE3_D12_THREE_BEARS_SIZE = "age3_d12_three_bears_size"
    const val AGE3_D13_PURPLE_PINK_ORCHARD = "age3_d13_purple_pink_orchard"
    const val AGE3_D14_FIVE_SHEEP_MEADOW = "age3_d14_five_sheep_meadow"
    const val AGE3_D15_SHAPE_WORKSHOP = "age3_d15_shape_workshop"
    const val AGE3_D16_TEMPO_PITCH_CONCERT = "age3_d16_tempo_pitch_concert"
    const val AGE3_D17_RAINBOW_SEVEN_FRUITS = "age3_d17_rainbow_seven_fruits"
    const val AGE3_D18_LITTLE_STEWARD_GALA = "age3_d18_little_steward_gala"

    const val AGE4_D01_BALLOON_PATCH = "age4_d01_balloon_patch"
    const val AGE4_D02_COLOR_MIX_POT = "age4_d02_color_mix_pot"
    const val AGE4_D03_TRAIN_AB = "age4_d03_train_ab"
    const val AGE4_D04_PINECONE_5_6 = "age4_d04_pinecone_5_6"
    const val AGE4_D05_SHADOW_DETECTIVE = "age4_d05_shadow_detective"
    const val AGE4_D06_NUMBER_CONSERVE = "age4_d06_number_conserve"
    const val AGE4_D07_TRAIN_AABB = "age4_d07_train_aabb"
    const val AGE4_D08_MISSING_PUZZLE = "age4_d08_missing_puzzle"
    const val AGE4_D09_SEED_STORY_ORDER = "age4_d09_seed_story_order"
    const val AGE4_D10_COMPARE_7_8 = "age4_d10_compare_7_8"
    const val AGE4_D11_TRIPLE_ATTRIBUTE = "age4_d11_triple_attribute"
    const val AGE4_D12_RAINBOW_CAPTAIN = "age4_d12_rainbow_captain"
    const val AGE4_D13_SHEEP_6_7_PASTURE = "age4_d13_sheep_6_7_pasture"
    const val AGE4_D14_MASTER_ALCHEMY_POT = "age4_d14_master_alchemy_pot"
    const val AGE4_D15_LIFE_CYCLE_TRILOGY = "age4_d15_life_cycle_trilogy"
    const val AGE4_D16_PASTURE_COMPARE_PLUS = "age4_d16_pasture_compare_plus"
    const val AGE4_D17_FRUIT_STALL_GALA = "age4_d17_fruit_stall_gala"
    const val AGE4_D18_DETECTIVE_GRAD_SHOW = "age4_d18_detective_grad_show"

    const val AGE56_D01_BOAT_SPLIT_5 = "age56_d01_boat_split_5"
    const val AGE56_D02_FOREST_MAZE = "age56_d02_forest_maze"
    const val AGE56_D03_SUDOKU_2X2 = "age56_d03_sudoku_2x2"
    const val AGE56_D04_BUTTERFLY_MIRROR = "age56_d04_butterfly_mirror"
    const val AGE56_D05_BOAT_SUBTRACT = "age56_d05_boat_subtract"
    const val AGE56_D06_SHOP_MEMORY = "age56_d06_shop_memory"
    const val AGE56_D07_SUDOKU_3X3 = "age56_d07_sudoku_3x3"
    const val AGE56_D08_BOAT_MAKE_10 = "age56_d08_boat_make_10"
    const val AGE56_D09_SHAPE_COMPOSE = "age56_d09_shape_compose"
    const val AGE56_D10_CLUE_ELIMINATION = "age56_d10_clue_elimination"
    const val AGE56_D11_CODE_BEAR_3STEP = "age56_d11_code_bear_3step"
    const val AGE56_D12_MAGIC_ACADEMY = "age56_d12_magic_academy"
    const val AGE56_D13_SHEEP_8_9_MEADOW = "age56_d13_sheep_8_9_meadow"
    const val AGE56_D14_BOAT_SUBTRACT_10 = "age56_d14_boat_subtract_10"
    const val AGE56_D15_TEN_SHEEP_FULL = "age56_d15_ten_sheep_full"
    const val AGE56_D16_PASTURE_EQUAL_MORE = "age56_d16_pasture_equal_more"
    const val AGE56_D17_TREEHOUSE_MASTER_CUP = "age56_d17_treehouse_master_cup"
    const val AGE56_D18_ORCHESTRA_GRAD_GALA = "age56_d18_orchestra_grad_gala"

    // 颜色岛自由选关页专属的 4–6 岁多维色彩交互剧场入口 ID（与对应分龄主课蓝图互通完成星标）
    const val COLOR_HUB_BALLOON_PATCH = "color_hub_balloon_patch"
    const val COLOR_HUB_RAINBOW_CORNER = "color_hub_rainbow_corner"
    const val COLOR_HUB_TRIPLE_COLOR = "color_hub_triple_color"
    const val COLOR_HUB_RAINBOW_TRAIN = "color_hub_rainbow_train"
    const val COLOR_HUB_BUTTERFLY_MIRROR = "color_hub_butterfly_mirror"

    private val LEGACY_IDS = mapOf(
        "number_day1_two" to NUMBER_DAY_2_TWO,
        "number_day2_three" to NUMBER_DAY_3_THREE,
        "number_day3_four" to NUMBER_DAY_4_FOUR
    )

    private val EQUIVALENT_PLUGIN_GROUPS: List<Set<String>> = listOf(
        setOf(COLOR_DAY_1_RED, AGE2_D02_RED_APPLE),
        setOf(COLOR_DAY_2_YELLOW, AGE2_D04_YELLOW_BANANA),
        setOf(COLOR_REVIEW_RED_YELLOW, AGE2_D06_RED_YELLOW_PARTY),
        setOf(COLOR_DAY_3_BLUE, AGE2_D08_BLUE_BERRY),
        setOf(COLOR_DAY_4_GREEN, AGE3_D03_GREEN_PEAR),
        setOf(COLOR_DAY_5_ORANGE, AGE3_D09_ORANGE_TANGERINE),
        setOf(COLOR_DAY_6_PURPLE, AGE2_D13_PURPLE_GRAPE),
        setOf(COLOR_DAY_7_PINK, AGE2_D15_PINK_STRAWBERRY),
        setOf(COLOR_REVIEW_PURPLE_PINK, AGE2_D17_PURPLE_PINK_BASKET, AGE3_D13_PURPLE_PINK_ORCHARD),
        setOf(COLOR_RAINBOW_SEVEN, AGE3_D17_RAINBOW_SEVEN_FRUITS),
        setOf(COLOR_APPLY_MIX, AGE4_D02_COLOR_MIX_POT),
        setOf(COLOR_APPLY_MIX_MASTER, AGE4_D14_MASTER_ALCHEMY_POT),
        setOf(NUMBER_DAY_5_FIVE, AGE3_D14_FIVE_SHEEP_MEADOW),
        setOf(NUMBER_DAY_6_7, AGE4_D13_SHEEP_6_7_PASTURE),
        setOf(NUMBER_DAY_8_9, AGE56_D13_SHEEP_8_9_MEADOW),
        setOf(NUMBER_DAY_10_TEN, AGE56_D15_TEN_SHEEP_FULL),
        setOf(NUMBER_APPLY_COMPARE_PLUS, AGE4_D16_PASTURE_COMPARE_PLUS, AGE56_D16_PASTURE_EQUAL_MORE),
        setOf(SOUND_FARM_CHORUS, AGE2_D14_FARM_CHORUS),
        setOf(SOUND_NATURE_VEHICLE_MIX, AGE2_D18_WIND_CAR_PARADE),
        setOf(SOUND_TEMPO_PITCH_MIX, AGE3_D16_TEMPO_PITCH_CONCERT, AGE56_D18_ORCHESTRA_GRAD_GALA),
        setOf(LOGIC_LINEUP, AGE3_D12_THREE_BEARS_SIZE),
        setOf(AGE4_D01_BALLOON_PATCH, COLOR_HUB_BALLOON_PATCH),
        setOf(AGE4_D08_MISSING_PUZZLE, COLOR_HUB_RAINBOW_CORNER),
        setOf(AGE4_D11_TRIPLE_ATTRIBUTE, COLOR_HUB_TRIPLE_COLOR),
        setOf(AGE4_D12_RAINBOW_CAPTAIN, COLOR_HUB_RAINBOW_TRAIN),
        setOf(AGE56_D04_BUTTERFLY_MIRROR, COLOR_HUB_BUTTERFLY_MIRROR)
    )

    /** 一、2 岁阶段（托班 · 每日 2 节 · 18 天完整大纲） */
    private val AGE_2_SYLLABUS: List<CurriculumDayBlueprint> = listOf(
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 1,
            blueprintId = AGE2_D01_PEEK_EARS, engine = EngineArchetype.PEEK_PAIR,
            title = LocalizedText("长耳朵躲猫猫", "Long-Eared Peek-a-Boo"),
            teachingGoal = "建立客体永久性，通过长耳朵局部特征识别小兔子",
            fallbackPluginId = COLOR_DAY_1_RED,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age2_sound_animals", MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 2,
            blueprintId = AGE2_D02_RED_APPLE, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("红彤彤的大苹果", "Bright Red Apple"),
            teachingGoal = "单维感知正红色，建立遥控器按键摇树掉果的因果控制感",
            fallbackPluginId = COLOR_DAY_1_RED,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D01_PEEK_EARS, COLOR_DAY_1_RED))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 3,
            blueprintId = AGE2_D03_FEED_CARROT, engine = EngineArchetype.PEEK_PAIR,
            title = LocalizedText("小兔子吃胡萝卜", "Feed Bunny a Carrot"),
            teachingGoal = "建立常见动物与食物的一一对应生活常识",
            fallbackPluginId = COLOR_DAY_2_YELLOW,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age2_sound_weather", MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 4,
            blueprintId = AGE2_D04_YELLOW_BANANA, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("黄澄澄的小香蕉", "Sunny Yellow Banana"),
            teachingGoal = "单维感知明亮黄色，能在红黄高反差二选一中准确指认",
            fallbackPluginId = COLOR_DAY_2_YELLOW,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D02_RED_APPLE, COLOR_DAY_1_RED))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 5,
            blueprintId = AGE2_D05_BIG_UMBRELLA, engine = EngineArchetype.SORT_SPACE,
            title = LocalizedText("大象的大雨伞", "Big Umbrella for Elephant"),
            teachingGoal = "感知显著的大与小二元反差，为大象与小老鼠匹配雨伞",
            fallbackPluginId = LOGIC_BIG,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age2_sound_animals", MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 6,
            blueprintId = AGE2_D06_RED_YELLOW_PARTY, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("红黄果篮小派对", "Red & Yellow Basket Party"),
            teachingGoal = "在不同果形中稳定提取红、黄颜色属性",
            fallbackPluginId = COLOR_REVIEW_RED_YELLOW,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D05_BIG_UMBRELLA, LOGIC_BIG))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 7,
            blueprintId = AGE2_D07_PEEK_TAILS, engine = EngineArchetype.PEEK_PAIR,
            title = LocalizedText("大尾巴藏哪儿了", "Whose Fluffy Tail?"),
            teachingGoal = "拓展局部特征推理，通过尾巴特征区分松鼠与小猫",
            fallbackPluginId = COLOR_DAY_3_BLUE,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age2_sound_vehicles", MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 8,
            blueprintId = AGE2_D08_BLUE_BERRY, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("蓝莹莹的蓝莓果", "Sweet Blueberries"),
            teachingGoal = "完成红、黄、蓝三原色闭环，能在两两对比中稳定辨识",
            fallbackPluginId = COLOR_DAY_3_BLUE,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D03_FEED_CARROT, COLOR_DAY_2_YELLOW))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 9,
            blueprintId = AGE2_D09_ONE_AND_MANY, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("一颗星与许多星", "One Star & Many Stars"),
            teachingGoal = "不数数，直观区分1个与许多的集合视觉差异",
            fallbackPluginId = NUMBER_DAY_1_ONE,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 10,
            blueprintId = AGE2_D10_WEAR_HAT_SHOES, engine = EngineArchetype.PEEK_PAIR,
            title = LocalizedText("宝宝穿鞋戴帽", "Put On Hat & Shoes"),
            teachingGoal = "身体部位与穿戴物一一配对",
            fallbackPluginId = COLOR_DAY_4_GREEN,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D08_BLUE_BERRY, COLOR_DAY_3_BLUE))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 11,
            blueprintId = AGE2_D11_WHO_KNOCKS_BARK, engine = EngineArchetype.SOUND_WINDOW,
            title = LocalizedText("谁在敲门汪汪叫", "Who Goes Woof at the Door?"),
            teachingGoal = "听觉专注与声源匹配，区分四类典型小动物叫声",
            fallbackPluginId = MUSIC_TREAT_INSTRUMENT,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D09_ONE_AND_MANY, NUMBER_DAY_1_ONE))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 12,
            blueprintId = AGE2_D12_TODDLER_GALA, engine = EngineArchetype.PEEK_PAIR,
            title = LocalizedText("森林周岁游园会", "Forest Toddler Gala"),
            teachingGoal = "综合串联躲猫猫特征识别、食物配对与红黄蓝三原色",
            fallbackPluginId = NUMBER_DAY_2_TWO,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_REVIEW_RED_YELLOW, COLOR_REVIEW_RED_YELLOW))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 13,
            blueprintId = AGE2_D13_PURPLE_GRAPE, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("紫莹莹的甜葡萄", "Sweet Purple Grapes"),
            teachingGoal = "拓展紫色感知，在一串串葡萄与原色水果对比中准确辨识紫色",
            fallbackPluginId = COLOR_DAY_6_PURPLE,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D10_WEAR_HAT_SHOES, COLOR_DAY_4_GREEN))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 14,
            blueprintId = AGE2_D14_FARM_CHORUS, engine = EngineArchetype.SOUND_WINDOW,
            title = LocalizedText("热闹农场合唱窗", "Happy Farm Chorus"),
            teachingGoal = "多动物音色记忆与声源辨析，区分小狗、小猫、小鸭、小羊与青蛙叫声",
            fallbackPluginId = SOUND_FARM_CHORUS,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D13_PURPLE_GRAPE, COLOR_DAY_6_PURPLE))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 15,
            blueprintId = AGE2_D15_PINK_STRAWBERRY, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("粉嫩嫩的甜草莓", "Sweet Pink Strawberry"),
            teachingGoal = "认识柔和粉色，区分粉草莓与红苹果、黄香蕉的色相差异",
            fallbackPluginId = COLOR_DAY_7_PINK,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 16,
            blueprintId = AGE2_D16_FOREST_TREATS, engine = EngineArchetype.PEEK_PAIR,
            title = LocalizedText("森林野餐小衣橱", "Forest Picnic & Closet"),
            teachingGoal = "综合动物爱吃的食物与出门穿戴物品配对，强化生活经验迁移",
            fallbackPluginId = COLOR_DAY_3_BLUE,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D15_PINK_STRAWBERRY, COLOR_DAY_7_PINK))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 17,
            blueprintId = AGE2_D17_PURPLE_PINK_BASKET, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("紫粉甜果小果篮", "Purple & Pink Basket"),
            teachingGoal = "巩固紫色与粉色双色提取，在多彩果园中稳定分类装篮",
            fallbackPluginId = COLOR_REVIEW_PURPLE_PINK,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D12_TODDLER_GALA, NUMBER_DAY_2_TWO))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 18,
            blueprintId = AGE2_D18_WIND_CAR_PARADE, engine = EngineArchetype.SOUND_WINDOW,
            title = LocalizedText("风雨车船大巡游", "Weather & Vehicle Parade"),
            teachingGoal = "跨类别听觉总复习：分辨风雨雷声与火车、消防车、轮船汽笛",
            fallbackPluginId = SOUND_NATURE_VEHICLE_MIX,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D17_PURPLE_PINK_BASKET, COLOR_REVIEW_PURPLE_PINK))
        )
    )

    /** 二、3 岁阶段（小班 · 每日 3 节 · 18 天完整大纲） */
    private val AGE_3_SYLLABUS: List<CurriculumDayBlueprint> = listOf(
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 1,
            blueprintId = AGE3_D01_ROUND_WHEEL, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("咕噜噜的圆轮子", "Rolling Round Wheels"),
            teachingGoal = "认识圆形特征，帮森林小推车装上圆轮子",
            fallbackPluginId = NUMBER_DAY_1_ONE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT),
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D01_ROUND_WHEEL, NUMBER_DAY_1_ONE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 2,
            blueprintId = AGE3_D02_COUNT_1_2, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("敲木屋叫 1 和 2", "Knock & Count 1 and 2"),
            teachingGoal = "建立 1 与 2 的手口一致点数与基数概念",
            fallbackPluginId = NUMBER_DAY_2_TWO,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D01_ROUND_WHEEL, NUMBER_DAY_1_ONE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_tempo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 3,
            blueprintId = AGE3_D03_GREEN_PEAR, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("绿草地与绿小梨", "Green Meadow & Pear"),
            teachingGoal = "扩充绿色感知，区分绿、黄、蓝相近色调",
            fallbackPluginId = COLOR_DAY_4_GREEN,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D02_COUNT_1_2, NUMBER_DAY_2_TWO),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 4,
            blueprintId = AGE3_D04_SQUARE_WINDOW, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("四四方方的窗户", "Square Cabin Window"),
            teachingGoal = "认识正方形直边四角特征并修好木屋窗",
            fallbackPluginId = LOGIC_BIG,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D03_GREEN_PEAR, COLOR_DAY_4_GREEN),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_pitch", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 5,
            blueprintId = AGE3_D05_TOY_FRUIT_SORT, engine = EngineArchetype.SORT_SPACE,
            title = LocalizedText("玩具水果分分家", "Sort Toys & Fruits"),
            teachingGoal = "单一功能类别归类：将食物与玩具分装两箱",
            fallbackPluginId = COLOR_REVIEW_RED_YELLOW,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D04_SQUARE_WINDOW, LOGIC_BIG),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 6,
            blueprintId = AGE3_D06_HEDGEHOG_TAKE_3, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("小刺猬背 3 颗果", "Hedgehog Carries 3 Fruits"),
            teachingGoal = "掌握基数 3 与按数取物停止规则",
            fallbackPluginId = NUMBER_DAY_3_THREE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D05_TOY_FRUIT_SORT, COLOR_REVIEW_RED_YELLOW),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_tempo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 7,
            blueprintId = AGE3_D07_TRIANGLE_ROOF, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("尖尖角的三角形", "Pointy Triangle Roof"),
            teachingGoal = "认识三角形，完成圆、方、三角三大基础几何图形辨析",
            fallbackPluginId = COLOR_DAY_3_BLUE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D06_HEDGEHOG_TAKE_3, NUMBER_DAY_3_THREE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_pitch", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 8,
            blueprintId = AGE3_D08_UP_DOWN_IN_OUT, engine = EngineArchetype.SORT_SPACE,
            title = LocalizedText("树上小鸟屋里狗", "Up in the Tree, Inside the House"),
            teachingGoal = "理解空间方位词上下与里外",
            fallbackPluginId = NUMBER_REVIEW_1_3,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D07_TRIANGLE_ROOF, COLOR_DAY_3_BLUE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 9,
            blueprintId = AGE3_D09_ORANGE_TANGERINE, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("暖洋洋的橙橘子", "Juicy Orange Tangerine"),
            teachingGoal = "扩充橙色感知，区分红色与橙色相邻色相",
            fallbackPluginId = COLOR_DAY_5_ORANGE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D08_UP_DOWN_IN_OUT, NUMBER_REVIEW_1_3),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_tempo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 10,
            blueprintId = AGE3_D10_COUNT_4_DUCKS, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("4 只小鸭排成行", "4 Little Ducks in a Row"),
            teachingGoal = "掌握基数 4 的点数与按数取物",
            fallbackPluginId = NUMBER_DAY_4_FOUR,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D09_ORANGE_TANGERINE, COLOR_DAY_5_ORANGE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_pitch", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 11,
            blueprintId = AGE3_D11_RAINY_OUTFIT, engine = EngineArchetype.SORT_SPACE,
            title = LocalizedText("下雨天穿什么呀", "Dress for Rainy & Sunny Days"),
            teachingGoal = "天气情境与穿戴雨具生活逻辑配对",
            fallbackPluginId = LOGIC_MEDIUM_SMALL,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D10_COUNT_4_DUCKS, NUMBER_DAY_4_FOUR),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 12,
            blueprintId = AGE3_D12_THREE_BEARS_SIZE, engine = EngineArchetype.SORT_SPACE,
            title = LocalizedText("三只小熊比高矮", "Three Bears Size & Height"),
            teachingGoal = "理解高矮、长短、大小相对比较，完成三元顺序排座",
            fallbackPluginId = LOGIC_LINEUP,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D11_RAINY_OUTFIT, LOGIC_MEDIUM_SMALL),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_REVIEW_1_3, NUMBER_REVIEW_1_3)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 13,
            blueprintId = AGE3_D13_PURPLE_PINK_ORCHARD, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("紫葡萄与粉草莓", "Purple Grape & Pink Berry"),
            teachingGoal = "进阶辨识紫色与粉色相近暖冷色系，扩充七色词汇表",
            fallbackPluginId = COLOR_REVIEW_PURPLE_PINK,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D12_THREE_BEARS_SIZE, LOGIC_LINEUP),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 14,
            blueprintId = AGE3_D14_FIVE_SHEEP_MEADOW, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("5 只小羊站一排", "5 Sheep in a Row"),
            teachingGoal = "迈向五格满排基数 5，建立一只手五指对应的数量锚点",
            fallbackPluginId = NUMBER_DAY_5_FIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D13_PURPLE_PINK_ORCHARD, COLOR_REVIEW_PURPLE_PINK),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_tempo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 15,
            blueprintId = AGE3_D15_SHAPE_WORKSHOP, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("形状木匠大工坊", "Master Shape Workshop"),
            teachingGoal = "圆、方、三角三大生活原型混合辨析（甜甜圈、闹钟、花格窗、西瓜与披萨）",
            fallbackPluginId = LOGIC_BIG,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D14_FIVE_SHEEP_MEADOW, NUMBER_DAY_5_FIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_pitch", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 16,
            blueprintId = AGE3_D16_TEMPO_PITCH_CONCERT, engine = EngineArchetype.SOUND_WINDOW,
            title = LocalizedText("快慢高低音乐会", "Tempo & Pitch Concert"),
            teachingGoal = "综合听辨快慢节拍、高低音高与长短节奏型",
            fallbackPluginId = SOUND_TEMPO_PITCH_MIX,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D15_SHAPE_WORKSHOP, LOGIC_BIG),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_REVIEW_PURPLE_PINK, COLOR_REVIEW_RED_YELLOW)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 17,
            blueprintId = AGE3_D17_RAINBOW_SEVEN_FRUITS, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("七色彩虹大果园", "Seven-Color Rainbow Orchard"),
            teachingGoal = "红、黄、蓝、绿、橙、紫、粉七色果园双章总检阅",
            fallbackPluginId = COLOR_RAINBOW_SEVEN,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D16_TEMPO_PITCH_CONCERT, SOUND_TEMPO_PITCH_MIX),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_REVIEW_1_3, NUMBER_REVIEW_1_3)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 18,
            blueprintId = AGE3_D18_LITTLE_STEWARD_GALA, engine = EngineArchetype.SORT_SPACE,
            title = LocalizedText("生活空间大管家", "Little Space Steward"),
            teachingGoal = "小班毕业综合挑战：串联大小反差、用途归类、上下里外方位与天气穿搭",
            fallbackPluginId = LOGIC_LINEUP,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D17_RAINBOW_SEVEN_FRUITS, COLOR_RAINBOW_SEVEN),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        )
    )

    /** 三、4 岁阶段（中班 · 每日 3 节 · 18 天完整大纲） */
    private val AGE_4_SYLLABUS: List<CurriculumDayBlueprint> = listOf(
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 1,
            blueprintId = AGE4_D01_BALLOON_PATCH, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("热气球双色补丁", "Balloon Color-Shape Patch"),
            teachingGoal = "双维属性合成：同时锁定颜色与形状两个条件",
            fallbackPluginId = COLOR_DAY_3_BLUE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT),
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D01_BALLOON_PATCH, COLOR_DAY_3_BLUE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 2,
            blueprintId = AGE4_D02_COLOR_MIX_POT, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("红黄变橙魔法锅", "Magic Color Mixing Pot"),
            teachingGoal = "三原色混合因果实验：红+黄变橙、蓝+黄变绿、红+蓝变紫",
            fallbackPluginId = COLOR_APPLY_MIX,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D01_BALLOON_PATCH, COLOR_DAY_3_BLUE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 3,
            blueprintId = AGE4_D03_TRAIN_AB, engine = EngineArchetype.PATTERN_TRAIN,
            title = LocalizedText("嘟嘟火车 AB 接龙", "Choo-Choo AB Pattern Train"),
            teachingGoal = "发现 ABAB 双元素交替规律并续接车厢",
            fallbackPluginId = LOGIC_MEDIUM_SMALL,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D02_COLOR_MIX_POT, COLOR_APPLY_MIX),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 4,
            blueprintId = AGE4_D04_PINECONE_5_6, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("5 与 6 的松果阵", "5 & 6 Pinecones in Patterns"),
            teachingGoal = "掌握 5–6 点数，在不同空间排布下理解总数不变",
            fallbackPluginId = NUMBER_DAY_4_FOUR,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D03_TRAIN_AB, LOGIC_MEDIUM_SMALL),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 5,
            blueprintId = AGE4_D05_SHADOW_DETECTIVE, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("谁的影子藏树后", "Forest Shadow Detective"),
            teachingGoal = "剥离内部细节，仅凭外轮廓剪影匹配动物与物品",
            fallbackPluginId = COLOR_DAY_4_GREEN,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D04_PINECONE_5_6, NUMBER_DAY_4_FOUR),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 6,
            blueprintId = AGE4_D06_NUMBER_CONSERVE, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("松果排宽还是一样多", "Same Count, Wide or Tight!"),
            teachingGoal = "皮亚杰数量守恒：理解排得长不等于数量变多",
            fallbackPluginId = NUMBER_DAY_5_FIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D05_SHADOW_DETECTIVE, COLOR_DAY_4_GREEN),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 7,
            blueprintId = AGE4_D07_TRAIN_AABB, engine = EngineArchetype.PATTERN_TRAIN,
            title = LocalizedText("小火车 AABB 变奏", "AABB Pattern Train"),
            teachingGoal = "识别 AABB 与 ABB 进阶重复规律单元",
            fallbackPluginId = LOGIC_LINEUP,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D06_NUMBER_CONSERVE, NUMBER_DAY_5_FIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 8,
            blueprintId = AGE4_D08_MISSING_PUZZLE, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("缺失一角的绘本画", "Missing Picture Piece"),
            teachingGoal = "观察缺口边缘线条与色块延续性补全局部拼图",
            fallbackPluginId = COLOR_DAY_5_ORANGE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D07_TRAIN_AABB, LOGIC_LINEUP),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 9,
            blueprintId = AGE4_D09_SEED_STORY_ORDER, engine = EngineArchetype.PATTERN_TRAIN,
            title = LocalizedText("小种子发芽记", "Little Seed Story Order"),
            teachingGoal = "时间先后与生长因果三幕卡排序",
            fallbackPluginId = NUMBER_REVIEW_1_3,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D08_MISSING_PUZZLE, COLOR_DAY_5_ORANGE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 10,
            blueprintId = AGE4_D10_COMPARE_7_8, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("7 与 8 的果子摊", "Compare 7 & 8 Fruit Stalls"),
            teachingGoal = "较大数群计点与两组数量多少比较",
            fallbackPluginId = NUMBER_APPLY_COMPARE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D09_SEED_STORY_ORDER, NUMBER_REVIEW_1_3),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 11,
            blueprintId = AGE4_D11_TRIPLE_ATTRIBUTE, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("大小形状三合一", "Size, Color & Shape Match"),
            teachingGoal = "高阶三维特征组合精准筛选",
            fallbackPluginId = COLOR_APPLY_DETECTIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D10_COMPARE_7_8, NUMBER_APPLY_COMPARE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 12,
            blueprintId = AGE4_D12_RAINBOW_CAPTAIN, engine = EngineArchetype.PATTERN_TRAIN,
            title = LocalizedText("彩虹列车长毕业秀", "Rainbow Train Captain"),
            teachingGoal = "ABC 规律推理、双维补丁与数量守恒综合毕业闯关",
            fallbackPluginId = NUMBER_DAY_3_THREE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D11_TRIPLE_ATTRIBUTE, COLOR_APPLY_DETECTIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, LOGIC_LINEUP, LOGIC_LINEUP)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 13,
            blueprintId = AGE4_D13_SHEEP_6_7_PASTURE, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("双排牧场 6 与 7", "6 & 7 Sheep Pasture"),
            teachingGoal = "借助五格双排阵（上5+下1/2）直观掌握 6 与 7 的结构化点数",
            fallbackPluginId = NUMBER_DAY_6_7,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D12_RAINBOW_CAPTAIN, NUMBER_DAY_3_THREE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 14,
            blueprintId = AGE4_D14_MASTER_ALCHEMY_POT, engine = EngineArchetype.COLOR_LAB,
            title = LocalizedText("大魔法师炼金锅", "Master Alchemy Cauldron"),
            teachingGoal = "在原色与间色七色颜料瓶干扰下，稳定推理三原色两两混合结果",
            fallbackPluginId = COLOR_APPLY_MIX_MASTER,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D13_SHEEP_6_7_PASTURE, NUMBER_DAY_6_7),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 15,
            blueprintId = AGE4_D15_LIFE_CYCLE_TRILOGY, engine = EngineArchetype.PATTERN_TRAIN,
            title = LocalizedText("生命成长三部曲", "Life Cycle Trilogy"),
            teachingGoal = "串联种子开花、小鸡破壳与蝴蝶化茧成蝶三大自然生长时序推理",
            fallbackPluginId = LOGIC_LINEUP,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D14_MASTER_ALCHEMY_POT, COLOR_APPLY_MIX_MASTER),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_RAINBOW_SEVEN, COLOR_APPLY_DETECTIVE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 16,
            blueprintId = AGE4_D16_PASTURE_COMPARE_PLUS, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("双牧场比多少挑战", "Pasture More-or-Equal"),
            teachingGoal = "4–9 只双排小羊群落多少比较与相等判断",
            fallbackPluginId = NUMBER_APPLY_COMPARE_PLUS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D15_LIFE_CYCLE_TRILOGY, LOGIC_LINEUP),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 17,
            blueprintId = AGE4_D17_FRUIT_STALL_GALA, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("丰收五格果摊秀", "Harvest Five-Frame Gala"),
            teachingGoal = "综合运用五格阵结构一眼识数与跨摊位 6–8 数量比较",
            fallbackPluginId = NUMBER_APPLY_COMPARE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D16_PASTURE_COMPARE_PLUS, NUMBER_APPLY_COMPARE_PLUS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX_MASTER, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 18,
            blueprintId = AGE4_D18_DETECTIVE_GRAD_SHOW, engine = EngineArchetype.SHAPE_BUILDER,
            title = LocalizedText("森林大侦探毕业秀", "Forest Detective Finale"),
            teachingGoal = "中班毕业大满贯：综合双维补丁、外轮廓剪影、缺角拼图与三维特征推理",
            fallbackPluginId = COLOR_APPLY_DETECTIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D17_FRUIT_STALL_GALA, NUMBER_APPLY_COMPARE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        )
    )

    /** 四、5–6 岁阶段（大班/幼小衔接 · 每日 3 节 · 18 天完整大纲） */
    private val AGE_5_6_SYLLABUS: List<CurriculumDayBlueprint> = listOf(
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 1,
            blueprintId = AGE56_D01_BOAT_SPLIT_5, engine = EngineArchetype.BOAT_SPLIT,
            title = LocalizedText("5 座小木船凑满员", "Make-5 River Boat"),
            teachingGoal = "5 的分合与具象加法：看空位推算还差几只坐满",
            fallbackPluginId = NUMBER_APPLY_COMPARE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D06_SHOP_MEMORY, MUSIC_TREAT_INSTRUMENT),
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D01_BOAT_SPLIT_5, NUMBER_APPLY_COMPARE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 2,
            blueprintId = AGE56_D02_FOREST_MAZE, engine = EngineArchetype.MAZE_MEMORY,
            title = LocalizedText("森林寻宝走迷宫", "D-Pad Forest Treasure Maze"),
            teachingGoal = "空间路径规划：用遥控器方向键绕开障碍拿到蜂蜜",
            fallbackPluginId = LOGIC_LINEUP,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D01_BOAT_SPLIT_5, NUMBER_APPLY_COMPARE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 3,
            blueprintId = AGE56_D03_SUDOKU_2X2, engine = EngineArchetype.GRID_SYMMETRY,
            title = LocalizedText("树屋 2×2 捉迷藏", "2×2 Treehouse Sudoku"),
            teachingGoal = "矩阵数独启蒙：每行每列动物不重复推理缺格",
            fallbackPluginId = COLOR_APPLY_DETECTIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D02_FOREST_MAZE, LOGIC_LINEUP),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 4,
            blueprintId = AGE56_D04_BUTTERFLY_MIRROR, engine = EngineArchetype.GRID_SYMMETRY,
            title = LocalizedText("蝴蝶翅膀画对称", "Butterfly Mirror Wings"),
            teachingGoal = "空间镜像变换：选出与左翅完全左右对称的右翅",
            fallbackPluginId = COLOR_APPLY_MIX,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D03_SUDOKU_2X2, COLOR_APPLY_DETECTIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_APPLY_COMPARE, NUMBER_APPLY_COMPARE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 5,
            blueprintId = AGE56_D05_BOAT_SUBTRACT, engine = EngineArchetype.BOAT_SPLIT,
            title = LocalizedText("小木船下船减法记", "Hop-Ashore Subtraction Boat"),
            teachingGoal = "具象减法互逆模型：跳上岸几只后推算船上剩余数量",
            fallbackPluginId = NUMBER_DAY_5_FIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D04_BUTTERFLY_MIRROR, COLOR_APPLY_MIX),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, LOGIC_LINEUP, LOGIC_LINEUP)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 6,
            blueprintId = AGE56_D06_SHOP_MEMORY, engine = EngineArchetype.MAZE_MEMORY,
            title = LocalizedText("松鼠店员记订单", "Squirrel Shop Memory Order"),
            teachingGoal = "听觉工作记忆：记住 2–3 样点单商品并凭记忆取货",
            fallbackPluginId = MUSIC_TREAT_INSTRUMENT,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D05_BOAT_SUBTRACT, NUMBER_DAY_5_FIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_DETECTIVE, COLOR_APPLY_DETECTIVE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 7,
            blueprintId = AGE56_D07_SUDOKU_3X3, engine = EngineArchetype.GRID_SYMMETRY,
            title = LocalizedText("树屋 3×3 大推理", "3×3 Treehouse Sudoku"),
            teachingGoal = "利用三行三列交叉排除法找出空缺小动物",
            fallbackPluginId = LOGIC_MEDIUM_SMALL,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D06_SHOP_MEMORY, MUSIC_TREAT_INSTRUMENT),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 8,
            blueprintId = AGE56_D08_BOAT_MAKE_10, engine = EngineArchetype.BOAT_SPLIT,
            title = LocalizedText("双船凑 8 与凑 10", "Make-8 & Make-10 Boats"),
            teachingGoal = "幼小衔接核心凑十法具象化建模",
            fallbackPluginId = NUMBER_DAY_4_FOUR,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D07_SUDOKU_3X3, LOGIC_MEDIUM_SMALL),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_APPLY_COMPARE, NUMBER_APPLY_COMPARE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 9,
            blueprintId = AGE56_D09_SHAPE_COMPOSE, engine = EngineArchetype.GRID_SYMMETRY,
            title = LocalizedText("积木翻转拼新形", "Flip & Combine Shapes"),
            teachingGoal = "图形分割与组合守恒：两个三角形/半圆拼合空间想象",
            fallbackPluginId = COLOR_DAY_5_ORANGE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D08_BOAT_MAKE_10, NUMBER_DAY_4_FOUR),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_TREAT_INSTRUMENT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 10,
            blueprintId = AGE56_D10_CLUE_ELIMINATION, engine = EngineArchetype.GRID_SYMMETRY,
            title = LocalizedText("神秘朋友排除法", "Mystery Friend Elimination"),
            teachingGoal = "多条件否定逻辑推理排除干扰项",
            fallbackPluginId = COLOR_DAY_3_BLUE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D09_SHAPE_COMPOSE, COLOR_DAY_5_ORANGE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_APPLY_COMPARE, NUMBER_APPLY_COMPARE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 11,
            blueprintId = AGE56_D11_CODE_BEAR_3STEP, engine = EngineArchetype.MAZE_MEMORY,
            title = LocalizedText("小熊编程三步走", "3-Step Coding Bear"),
            teachingGoal = "算法序列化启蒙：预排 3 个方向箭头指令自动走完迷宫",
            fallbackPluginId = NUMBER_DAY_3_THREE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D10_CLUE_ELIMINATION, COLOR_DAY_3_BLUE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, LOGIC_LINEUP, LOGIC_LINEUP)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 12,
            blueprintId = AGE56_D12_MAGIC_ACADEMY, engine = EngineArchetype.BOAT_SPLIT,
            title = LocalizedText("魔法学院毕业礼", "Magic Academy Graduation"),
            teachingGoal = "大班毕业综合：串联凑十分合、九宫排除与三步路径规划",
            fallbackPluginId = NUMBER_REVIEW_1_3,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D11_CODE_BEAR_3STEP, NUMBER_DAY_3_THREE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_DETECTIVE, COLOR_APPLY_DETECTIVE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 13,
            blueprintId = AGE56_D13_SHEEP_8_9_MEADOW, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("丰收牧场 8 与 9", "8 & 9 Sheep Meadow"),
            teachingGoal = "依托双排五格阵（5+3、5+4）快速构建 8 与 9 的准十格数感",
            fallbackPluginId = NUMBER_DAY_8_9,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D12_MAGIC_ACADEMY, NUMBER_REVIEW_1_3),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 14,
            blueprintId = AGE56_D14_BOAT_SUBTRACT_10, engine = EngineArchetype.BOAT_SPLIT,
            title = LocalizedText("十格大船靠岸减法", "Ten-Seat Boat Subtraction"),
            teachingGoal = "8 与 10 以内退位/拆分减法建模：观察跳上岸青蛙数推算十格船余量",
            fallbackPluginId = NUMBER_DAY_5_FIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D13_SHEEP_8_9_MEADOW, NUMBER_DAY_8_9),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX_MASTER, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 15,
            blueprintId = AGE56_D15_TEN_SHEEP_FULL, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("十全十美 10 只羊", "Full Ten-Sheep Pasture"),
            teachingGoal = "掌握双排满十（5+5=10）十进制基石与 6–10 邻近数精准辨析",
            fallbackPluginId = NUMBER_DAY_10_TEN,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D14_BOAT_SUBTRACT_10, NUMBER_DAY_5_FIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 16,
            blueprintId = AGE56_D16_PASTURE_EQUAL_MORE, engine = EngineArchetype.COUNT_STOP,
            title = LocalizedText("大牧场多少与相等", "Big Pasture More & Equal"),
            teachingGoal = "大数群（5–9）快速结构化比多少与双边等量守恒判断",
            fallbackPluginId = NUMBER_APPLY_COMPARE_PLUS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D15_TEN_SHEEP_FULL, NUMBER_DAY_10_TEN),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_RAINBOW_SEVEN, COLOR_APPLY_DETECTIVE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 17,
            blueprintId = AGE56_D17_TREEHOUSE_MASTER_CUP, engine = EngineArchetype.GRID_SYMMETRY,
            title = LocalizedText("树屋逻辑大师赛", "Treehouse Logic Master Cup"),
            teachingGoal = "综合挑战 3×3 九宫数独、蝴蝶镜像对称、几何拼合与双否定线索排除",
            fallbackPluginId = COLOR_APPLY_DETECTIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D16_PASTURE_EQUAL_MORE, NUMBER_APPLY_COMPARE_PLUS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 18,
            blueprintId = AGE56_D18_ORCHESTRA_GRAD_GALA, engine = EngineArchetype.SOUND_WINDOW,
            title = LocalizedText("魔法森林毕业盛典", "Magic Forest Grand Finale"),
            teachingGoal = "幼小衔接毕业音乐盛典：综合快慢节拍、高低音区与复杂节奏回声记忆",
            fallbackPluginId = SOUND_TEMPO_PITCH_MIX,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D17_TREEHOUSE_MASTER_CUP, COLOR_APPLY_DETECTIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, LOGIC_THREE_BEARS_FULL, LOGIC_LINEUP)
            )
        )
    )

    val ALL_BLUEPRINTS: List<CurriculumDayBlueprint> =
        AGE_2_SYLLABUS + AGE_3_SYLLABUS + AGE_4_SYLLABUS + AGE_5_6_SYLLABUS

    /** 兼容全量插件识别表（包含现有插件 ID 与全部 72 个分龄蓝图 ID） */
    val ORDERED_LESSONS: List<String> = buildList {
        addAll(
            listOf(
                COLOR_DAY_1_RED, COLOR_DAY_2_YELLOW, NUMBER_DAY_1_ONE, NUMBER_DAY_2_TWO,
                LOGIC_BIG, COLOR_REVIEW_RED_YELLOW, COLOR_DAY_3_BLUE, COLOR_DAY_4_GREEN,
                NUMBER_DAY_3_THREE, NUMBER_REVIEW_1_3, LOGIC_MEDIUM_SMALL, COLOR_APPLY_MIX,
                COLOR_DAY_5_ORANGE, COLOR_DAY_6_PURPLE, COLOR_DAY_7_PINK, COLOR_REVIEW_PURPLE_PINK,
                COLOR_RAINBOW_SEVEN, COLOR_MATCH_L1_PACK, COLOR_MATCH_L2_PACK, COLOR_APPLY_MIX_MASTER,
                NUMBER_DAY_4_FOUR, NUMBER_DAY_5_FIVE, NUMBER_DAY_6_7, NUMBER_DAY_8_9,
                NUMBER_DAY_10_TEN, NUMBER_SHEEP_FULL, LOGIC_LINEUP, LOGIC_THREE_BEARS_FULL,
                NUMBER_APPLY_COMPARE, NUMBER_APPLY_COMPARE_PLUS, COLOR_APPLY_DETECTIVE,
                MUSIC_TREAT_INSTRUMENT, MUSIC_FOREST_CONCERT, SOUND_FARM_CHORUS,
                SOUND_NATURE_VEHICLE_MIX, SOUND_TEMPO_PITCH_MIX
            )
        )
        ALL_BLUEPRINTS.forEach { bp ->
            if (bp.blueprintId !in this) add(bp.blueprintId)
        }
    }

    fun tierForAge(childAge: Int): CurriculumTier = when {
        childAge <= 2 -> CurriculumTier.AGE_2
        childAge == 3 -> CurriculumTier.AGE_3
        childAge == 4 -> CurriculumTier.AGE_4
        else -> CurriculumTier.AGE_5_6
    }

    /** 获取指定年龄阶段的完整 18 天独立课程蓝图 */
    fun syllabusForTier(tier: CurriculumTier): List<CurriculumDayBlueprint> = when (tier) {
        CurriculumTier.AGE_2 -> AGE_2_SYLLABUS
        CurriculumTier.AGE_3 -> AGE_3_SYLLABUS
        CurriculumTier.AGE_4 -> AGE_4_SYLLABUS
        CurriculumTier.AGE_5_6 -> AGE_5_6_SYLLABUS
    }

    fun syllabusForAge(childAge: Int): List<CurriculumDayBlueprint> =
        syllabusForTier(tierForAge(childAge))

    /** 返回某阶段 18 天的蓝图课程 ID 序列 */
    fun orderedBlueprintIdsForTier(tier: CurriculumTier): List<String> =
        syllabusForTier(tier).map { it.blueprintId }

    fun resolvePlayablePluginId(
        blueprintId: String,
        fallbackId: String,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): String = if (isPluginRegistered(blueprintId)) blueprintId else fallbackId

    fun orderedLessonsForTier(
        tier: CurriculumTier,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): List<String> = activeBlueprintsForTier(tier, isPluginRegistered).map { bp ->
        resolvePlayablePluginId(bp.blueprintId, bp.fallbackPluginId, isPluginRegistered)
    }

    fun orderedLessonsForAge(
        childAge: Int,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): List<String> = orderedLessonsForTier(tierForAge(childAge), isPluginRegistered)

    private fun activeBlueprintsForTier(
        tier: CurriculumTier,
        isPluginRegistered: (String) -> Boolean
    ): List<CurriculumDayBlueprint> {
        val seenPlayable = mutableSetOf<String>()
        val result = mutableListOf<CurriculumDayBlueprint>()
        for (bp in syllabusForTier(tier)) {
            val playable = resolvePlayablePluginId(bp.blueprintId, bp.fallbackPluginId, isPluginRegistered)
            if (seenPlayable.add(playable)) {
                result.add(bp)
            }
        }
        return result
    }

    fun lessonOrderInTier(
        pluginId: String,
        childAge: Int,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): Int {
        val equivalents = equivalentPluginIds(pluginId)
        return orderedLessonsForAge(childAge, isPluginRegistered).indexOfFirst { it in equivalents }
    }

    fun canonicalId(pluginId: String): String = LEGACY_IDS[pluginId] ?: pluginId

    fun equivalentPluginIds(pluginId: String): Set<String> {
        val id = canonicalId(pluginId)
        val matched = EQUIVALENT_PLUGIN_GROUPS.firstOrNull { id in it }
        return matched ?: setOf(id)
    }

    fun isPluginMasteredInSet(pluginId: String, completedPlugins: Set<String>): Boolean {
        val done = completedPlugins.map { canonicalId(it) }.toSet()
        return equivalentPluginIds(pluginId).any { it in done }
    }

    fun isDailyPlugin(pluginId: String): Boolean =
        equivalentPluginIds(pluginId).any { it in ORDERED_LESSONS }

    fun recordsAsCompletedLesson(stepPluginId: String, primaryPluginId: String): Boolean {
        val stepId = canonicalId(stepPluginId)
        val primaryId = canonicalId(primaryPluginId)
        if (stepId == primaryId || stepId in equivalentPluginIds(primaryId)) return true
        return ALL_BLUEPRINTS.none { it.blueprintId == stepId }
    }

    fun isDayBlueprintMastered(
        bp: CurriculumDayBlueprint,
        completedPlugins: Set<String>,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): Boolean {
        val playable = resolvePlayablePluginId(bp.blueprintId, bp.fallbackPluginId, isPluginRegistered)
        return isPluginMasteredInSet(bp.blueprintId, completedPlugins) ||
            isPluginMasteredInSet(playable, completedPlugins)
    }

    /** 构建指定阶段完整 18 天蓝图中第 [dayIndex]（0..17）天的蓝图连播步骤 */
    fun blueprintStepsForDay(
        tier: CurriculumTier,
        dayIndex: Int,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): List<DailySessionStep> {
        val syllabus = syllabusForTier(tier)
        val bp = syllabus[dayIndex.coerceIn(0, syllabus.lastIndex)]
        return buildStepsFromBlueprint(bp, isPluginRegistered)
    }

    private fun buildStepsFromBlueprint(
        bp: CurriculumDayBlueprint,
        isPluginRegistered: (String) -> Boolean
    ): List<DailySessionStep> = buildList {
        val primaryPlayable = resolvePlayablePluginId(bp.blueprintId, bp.fallbackPluginId, isPluginRegistered)
        add(
            DailySessionStep(
                stepIndex = 0,
                role = DailyStepRole.NEW_CONCEPT,
                pluginId = primaryPlayable,
                blueprintId = bp.blueprintId,
                quickReview = false
            )
        )
        bp.extraSteps.forEachIndexed { idx, extra ->
            val stepPlayable = resolvePlayablePluginId(extra.blueprintId, extra.fallbackPluginId, isPluginRegistered)
            add(
                DailySessionStep(
                    stepIndex = idx + 1,
                    role = extra.role,
                    pluginId = stepPlayable,
                    blueprintId = extra.blueprintId,
                    quickReview = extra.role == DailyStepRole.FLASHBACK
                )
            )
        }
    }

    fun stepsForTierLessonIndex(
        tier: CurriculumTier,
        lessonIndex: Int,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): List<DailySessionStep> {
        val active = activeBlueprintsForTier(tier, isPluginRegistered)
        val bp = active[lessonIndex.coerceIn(0, active.lastIndex)]
        return buildStepsFromBlueprint(bp, isPluginRegistered)
    }

    fun isAhead(
        pluginId: String,
        completedPlugins: Set<String>,
        childAge: Int = 4,
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): Boolean {
        if (isPluginMasteredInSet(pluginId, completedPlugins)) return false
        val tier = tierForAge(childAge)
        val tierList = orderedLessonsForTier(tier, isPluginRegistered)
        val equivalents = equivalentPluginIds(pluginId)

        val indexInTier = tierList.indexOfFirst { it in equivalents }
        if (indexInTier >= 0) {
            val firstOpen = tierList.indexOfFirst { !isPluginMasteredInSet(it, completedPlugins) }
            return firstOpen >= 0 && indexInTier > firstOpen
        }

        return tier == CurriculumTier.AGE_2 && isDailyPlugin(pluginId)
    }

    fun currentDateKey(nowMillis: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMillis))

    fun resolveTodayPlan(
        completedPlugins: Set<String>,
        lastDailyDate: String?,
        lastDailyPluginId: String?,
        lastDailyStepsDone: Int = 0,
        childAge: Int = 4,
        todayDate: String = currentDateKey(),
        isPluginRegistered: (String) -> Boolean = { id -> GamePluginRegistry.getPlugin(id) != null }
    ): TodayLessonPlan {
        val tier = tierForAge(childAge)
        val activeBps = activeBlueprintsForTier(tier, isPluginRegistered)
        val playableIds = activeBps.map { bp ->
            resolvePlayablePluginId(bp.blueprintId, bp.fallbackPluginId, isPluginRegistered)
        }
        val done = completedPlugins.map { canonicalId(it) }.toSet()
        val lastId = lastDailyPluginId?.let { canonicalId(it) }

        if (lastDailyDate == todayDate && lastId != null) {
            val lockedIdx = playableIds.indexOf(lastId).takeIf { it >= 0 }
                ?: activeBps.indexOfFirst { it.blueprintId == lastId }.takeIf { it >= 0 }
            if (lockedIdx != null) {
                val bp = activeBps[lockedIdx]
                val steps = buildStepsFromBlueprint(bp, isPluginRegistered)
                val clampedStepsDone = lastDailyStepsDone.coerceIn(0, steps.size)
                val isPackComplete = clampedStepsDone >= steps.size
                val nextIdx = playableIds.indices.firstOrNull { i ->
                    i != lockedIdx && playableIds[i] !in done && activeBps[i].blueprintId !in done
                } ?: ((lockedIdx + 1) % activeBps.size)
                val tomorrowBp = activeBps[nextIdx]
                return TodayLessonPlan(
                    tier = tier,
                    dayNumber = lockedIdx + 1,
                    blueprintId = bp.blueprintId,
                    todayPluginId = steps.first().pluginId,
                    steps = steps,
                    completedStepsToday = clampedStepsDone,
                    completedToday = isPackComplete,
                    tomorrowBlueprintId = tomorrowBp.blueprintId,
                    tomorrowPluginId = resolvePlayablePluginId(
                        tomorrowBp.blueprintId,
                        tomorrowBp.fallbackPluginId,
                        isPluginRegistered
                    )
                )
            }
        }

        val firstUnfinishedIdx = activeBps.indices.firstOrNull { i ->
            playableIds[i] !in done && activeBps[i].blueprintId !in done
        }
        val targetIdx = if (firstUnfinishedIdx != null) {
            firstUnfinishedIdx
        } else {
            val daySeed = todayDate.filter { it.isDigit() }.toIntOrNull() ?: 0
            daySeed % activeBps.size
        }
        val todayBp = activeBps[targetIdx]
        val steps = buildStepsFromBlueprint(todayBp, isPluginRegistered)
        val tomorrowIdx = ((targetIdx + 1 until activeBps.size).firstOrNull { i ->
            playableIds[i] !in done && activeBps[i].blueprintId !in done
        }) ?: ((targetIdx + 1) % activeBps.size)
        val tomorrowBp = activeBps[tomorrowIdx]

        return TodayLessonPlan(
            tier = tier,
            dayNumber = targetIdx + 1,
            blueprintId = todayBp.blueprintId,
            todayPluginId = steps.first().pluginId,
            steps = steps,
            completedStepsToday = 0,
            completedToday = false,
            tomorrowBlueprintId = tomorrowBp.blueprintId,
            tomorrowPluginId = resolvePlayablePluginId(
                tomorrowBp.blueprintId,
                tomorrowBp.fallbackPluginId,
                isPluginRegistered
            )
        )
    }
}
