package com.example.tvgame.data

import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GamePluginRegistry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 十五大电视遥控器原生交互剧场引擎（对应 docs/AGE_CURRICULUM.md）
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
    MAZE_MEMORY(LocalizedText("路径与记忆", "Maze & Memory", "めいろと記憶", "미로와 작업기억")),
    ANIMAL_WORLD(LocalizedText("动物与生态", "Animals & Nature", "どうぶつと自然", "동물과 생태")),
    VEHICLE_TOWN(LocalizedText("车船与交通", "Vehicles & Safety", "のりものと交通", "탈것과 교통안전")),
    DINO_WORLD(LocalizedText("恐龙与古生物", "Dinosaurs & Fossils", "きょうりゅうと化石", "공룡과 화석")),
    VEGGIE_GARDEN(LocalizedText("蔬果与植物", "Veggies & Botany", "やさいと植物", "채소과일과 식물")),
    WEATHER_SEASONS(LocalizedText("四季与气象", "Seasons & Weather", "四季とおてんき", "사계절과 날씨"))
}

/**
 * 2–6 岁四阶独立早教课程体系（每阶段 30 天独立大纲，共 120 天 / 330 小节连播）：
 * - [AGE_2]   2 岁托班（感官萌芽）：每日 2 小节（30天 · 60节），躲猫猫配对、五色甜果、农场动物、车船飞机、温顺恐龙、新鲜蔬果与晴雨天；
 * - [AGE_3]   3 岁小班（分类数感）：每日 3 小节（30天 · 90节），形状工坊、1–5 数感、动物家园、救援工程车、三角龙铠甲、地上地下蔬果与春夏秋冬；
 * - [AGE_4]   4 岁中班（规律关系）：每日 3 小节（30天 · 90节），双维补丁、大师混色、6–8 守恒、红绿灯安全、翼龙食性、彩虹营养盘与雨后彩虹科学；
 * - [AGE_5_6] 5–6 岁大班（逻辑思维）：每日 3 小节（30天 · 90节），10羊满牧场、十格船加减、树屋数独、火箭潜艇、恐龙化石考古、植物切面与气象小博士。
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
            "🌱 2岁感官班（每日 2 节 · 30天）：五色甜果 · 农场动物 · 车船飞机 · 温顺恐龙 · 蔬果与晴雨",
            "🌱 Age 2 Sensory (2 parts/day · 30d): Colors, animals, vehicles, gentle dinos, veggies & sky weather",
            "🌱 2さい感覚コース（1日2ステージ・30日）：いろ・動物・のりもの・恐竜・やさい・おてんき",
            "🌱 2세 감각반 (하루 2단계 · 30일): 과일 색깔 · 동물 · 탈것 · 아기공룡 · 채소과일 · 날씨"
        )
    ),
    AGE_3(
        ageRange = 3..3,
        dailyStepCount = 3,
        shortBadge = LocalizedText("分类", "Age 3", "3さい", "3세", "3 años", "3 ans", "分類", "3 tuổi", "3 anos"),
        parentSummary = LocalizedText(
            "🌿 3岁小班（每日 3 节 · 30天）：形状与 1–5 数感 · 动物家园 · 工程车 · 铠甲恐龙 · 蔬果生长与四季",
            "🌿 Age 3 Pre-K (3 parts/day · 30d): Shapes, 1–5 math, animal homes, trucks, dino armor, garden & 4 seasons",
            "🌿 3さいコース（1日3ステージ・30日）：かたち・1〜5・動物・工事車・恐竜・やさい畑・春夏秋冬",
            "🌿 3세 놀이반 (하루 3단계 · 30일): 모양 · 숫자 1–5 · 동물 집 · 중장비 · 공룡 · 채소밭 · 사계절"
        )
    ),
    AGE_4(
        ageRange = 4..4,
        dailyStepCount = 3,
        shortBadge = LocalizedText("规律", "Age 4", "4さい", "4세", "4 años", "4 ans", "規律", "4 tuổi", "4 anos"),
        parentSummary = LocalizedText(
            "🎈 4岁中班（每日 3 节 · 30天）：炼金混色 · 6–8 守恒 · 红绿灯安全 · 翼龙霸王龙 · 彩虹营养与彩虹科学",
            "🎈 Age 4 Explorer (3 parts/day · 30d): Color mixing, 6–8 math, road safety, T-Rex, nutrition & rainbow science",
            "🎈 4さいコース（1日3ステージ・30日）：混色・6〜8・交通ルール・翼竜とティラノ・栄養・虹の科学",
            "🎈 4세 탐구반 (하루 3단계 · 30일): 색 혼색 · 6–8 수 보존 · 신호등 · 익룡과 티라노 · 영양 · 무지개 과학"
        )
    ),
    AGE_5_6(
        ageRange = 5..6,
        dailyStepCount = 3,
        shortBadge = LocalizedText("思维", "Ages 5–6", "5〜6さい", "5–6세", "5–6 años", "5–6 ans", "思維", "5–6 tuổi", "5–6 anos"),
        parentSummary = LocalizedText(
            "🚀 5–6岁大班（每日 3 节 · 30天）：十格船加减 · 树屋数独 · 火箭潜艇 · 恐龙化石考古 · 植物解剖与气象预报",
            "🚀 Ages 5–6 Logic (3 parts/day · 30d): Make-10 boats, sudoku, space fleet, dino fossils, botany & weather lab",
            "🚀 5〜6さい思考コース（1日3ステージ・30日）：加減ボート・数独・ロケット・恐竜化石・植物・おてんき博士",
            "🚀 5–6세 사고력반 (하루 3단계 · 30일): 가르기 배 · 스도쿠 · 우주선 · 공룡 화석 · 식물 해부 · 기상 박사"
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
 * 四阶 96 天大纲中的单日完整课程蓝图定义：
 * - [blueprintId] 为新体系独立课程 ID（如 `age2_d19_farm_friends`、`age56_d24_world_captain_finale`）；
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

    // 动物岛 & 交通岛 12 节独立选关课包常量
    const val ANIMAL_FARM_FRIENDS = "animal_farm_friends"
    const val ANIMAL_BABY_MOM = "animal_baby_mom"
    const val ANIMAL_FAVORITE_FOOD = "animal_favorite_food"
    const val ANIMAL_HOMES_HABITATS = "animal_homes_habitats"
    const val ANIMAL_COATS_FOOTPRINTS = "animal_coats_footprints"
    const val ANIMAL_SUPER_SKILLS = "animal_super_skills"

    const val VEHICLE_EVERYDAY_WHEELS = "vehicle_everyday_wheels"
    const val VEHICLE_LAND_SEA_AIR = "vehicle_land_sea_air"
    const val VEHICLE_RESCUE_SQUAD = "vehicle_rescue_squad"
    const val VEHICLE_BUILDER_TEAM = "vehicle_builder_team"
    const val VEHICLE_TRAFFIC_SAFETY = "vehicle_traffic_safety"
    const val VEHICLE_SPECIAL_DISPATCH = "vehicle_special_dispatch"

    // 恐龙岛、蔬果岛、天气岛 18 节独立选关课包常量
    const val DINO_GENTLE_GIANTS = "dino_gentle_giants"
    const val DINO_HORNS_ARMOR = "dino_horns_armor"
    const val DINO_SKY_SEA = "dino_sky_sea"
    const val DINO_EGG_BABIES = "dino_egg_babies"
    const val DINO_DIETS_TEETH = "dino_diets_teeth"
    const val DINO_FOSSIL_DIGGERS = "dino_fossil_diggers"

    const val GARDEN_CRUNCHY_VEGGIES = "garden_crunchy_veggies"
    const val GARDEN_SWEET_FRUITS = "garden_sweet_fruits"
    const val GARDEN_WHERE_GROW = "garden_where_grow"
    const val GARDEN_SLICED_SECRETS = "garden_sliced_secrets"
    const val GARDEN_RAINBOW_NUTRITION = "garden_rainbow_nutrition"
    const val GARDEN_FARM_TABLE = "garden_farm_table"

    const val WEATHER_SKY_SYMBOLS = "weather_sky_symbols"
    const val WEATHER_FOUR_SEASONS = "weather_four_seasons"
    const val WEATHER_DRESS_GEAR = "weather_dress_gear"
    const val WEATHER_RAINBOW_SCIENCE = "weather_rainbow_science"
    const val WEATHER_SEASON_PLAY = "weather_season_play"
    const val WEATHER_FORECASTER = "weather_forecaster"

    // 四阶独立蓝图课程 ID 常量（4 × 30 = 120 课）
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
    const val AGE2_D19_FARM_FRIENDS = "age2_d19_farm_friends"
    const val AGE2_D20_EVERYDAY_WHEELS = "age2_d20_everyday_wheels"
    const val AGE2_D21_BABY_FIND_MOM = "age2_d21_baby_find_mom"
    const val AGE2_D22_LAND_SEA_AIR = "age2_d22_land_sea_air"
    const val AGE2_D23_PANDA_BAMBOO = "age2_d23_panda_bamboo"
    const val AGE2_D24_RESCUE_SIRENS = "age2_d24_rescue_sirens"
    const val AGE2_D25_GENTLE_BRACHIO = "age2_d25_gentle_brachio"
    const val AGE2_D26_CRUNCHY_VEGGIES = "age2_d26_crunchy_veggies"
    const val AGE2_D27_SUN_RAIN_SNOW = "age2_d27_sun_rain_snow"
    const val AGE2_D28_HATCH_DINO_EGG = "age2_d28_hatch_dino_egg"
    const val AGE2_D29_SWEET_FRUIT_PICK = "age2_d29_sweet_fruit_pick"
    const val AGE2_D30_UMBRELLA_RAIN_GEAR = "age2_d30_umbrella_rain_gear"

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
    const val AGE3_D19_ANIMAL_MENU = "age3_d19_animal_menu"
    const val AGE3_D20_SKY_SEA_ROAD = "age3_d20_sky_sea_road"
    const val AGE3_D21_ANIMAL_HOMES = "age3_d21_animal_homes"
    const val AGE3_D22_RESCUE_HEROES = "age3_d22_rescue_heroes"
    const val AGE3_D23_BABY_MOM_PARTY = "age3_d23_baby_mom_party"
    const val AGE3_D24_BUILDER_TRUCKS = "age3_d24_builder_trucks"
    const val AGE3_D25_TRICERATOPS_ARMOR = "age3_d25_triceratops_armor"
    const val AGE3_D26_SOIL_TREE_VINE = "age3_d26_soil_tree_vine"
    const val AGE3_D27_FOUR_SEASONS_WHEEL = "age3_d27_four_seasons_wheel"
    const val AGE3_D28_DINO_MOM_NEST = "age3_d28_dino_mom_nest"
    const val AGE3_D29_FRUIT_SLICE_STAR = "age3_d29_fruit_slice_star"
    const val AGE3_D30_SEASON_OUTDOOR_FUN = "age3_d30_season_outdoor_fun"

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
    const val AGE4_D19_HABITAT_EXPLORER = "age4_d19_habitat_explorer"
    const val AGE4_D20_DIG_AND_LIFT = "age4_d20_dig_and_lift"
    const val AGE4_D21_STRIPES_FOOTPRINTS = "age4_d21_stripes_footprints"
    const val AGE4_D22_TRAFFIC_SAFETY = "age4_d22_traffic_safety"
    const val AGE4_D23_ANIMAL_SUPERPOWERS = "age4_d23_animal_superpowers"
    const val AGE4_D24_RESCUE_CAPTAIN = "age4_d24_rescue_captain"
    const val AGE4_D25_PTEROSAUR_SEA_DINO = "age4_d25_pterosaur_sea_dino"
    const val AGE4_D26_RAINBOW_VEGGIE_PLATE = "age4_d26_rainbow_veggie_plate"
    const val AGE4_D27_RAINBOW_AFTER_RAIN = "age4_d27_rainbow_after_rain"
    const val AGE4_D28_TREX_PLANT_DIETS = "age4_d28_trex_plant_diets"
    const val AGE4_D29_POPCORN_FARM_KITCHEN = "age4_d29_popcorn_farm_kitchen"
    const val AGE4_D30_WEATHER_DRESS_SMART = "age4_d30_weather_dress_smart"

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
    const val AGE56_D19_FOOTPRINT_TRACKER = "age56_d19_footprint_tracker"
    const val AGE56_D20_ROAD_SAFETY_PRO = "age56_d20_road_safety_pro"
    const val AGE56_D21_NATURE_ENCYCLOPEDIA = "age56_d21_nature_encyclopedia"
    const val AGE56_D22_MEGA_CONSTRUCTION = "age56_d22_mega_construction"
    const val AGE56_D23_HABITAT_GUARDIAN = "age56_d23_habitat_guardian"
    const val AGE56_D24_WORLD_CAPTAIN_FINALE = "age56_d24_world_captain_finale"
    const val AGE56_D25_DINO_FOSSIL_HUNTER = "age56_d25_dino_fossil_hunter"
    const val AGE56_D26_FARM_TABLE_CHEF = "age56_d26_farm_table_chef"
    const val AGE56_D27_WATER_CYCLE_MASTER = "age56_d27_water_cycle_master"
    const val AGE56_D28_PREHISTORIC_ECOLOGY = "age56_d28_prehistoric_ecology"
    const val AGE56_D29_BOTANY_SLICE_LAB = "age56_d29_botany_slice_lab"
    const val AGE56_D30_JUNIOR_METEOROLOGIST = "age56_d30_junior_meteorologist"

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
        setOf(AGE56_D04_BUTTERFLY_MIRROR, COLOR_HUB_BUTTERFLY_MIRROR),
        setOf(ANIMAL_FARM_FRIENDS, AGE2_D19_FARM_FRIENDS),
        setOf(ANIMAL_BABY_MOM, AGE2_D21_BABY_FIND_MOM, AGE3_D23_BABY_MOM_PARTY),
        setOf(ANIMAL_FAVORITE_FOOD, AGE2_D23_PANDA_BAMBOO, AGE3_D19_ANIMAL_MENU),
        setOf(ANIMAL_HOMES_HABITATS, AGE3_D21_ANIMAL_HOMES, AGE4_D19_HABITAT_EXPLORER, AGE56_D23_HABITAT_GUARDIAN),
        setOf(ANIMAL_COATS_FOOTPRINTS, AGE4_D21_STRIPES_FOOTPRINTS, AGE56_D19_FOOTPRINT_TRACKER),
        setOf(ANIMAL_SUPER_SKILLS, AGE4_D23_ANIMAL_SUPERPOWERS, AGE56_D21_NATURE_ENCYCLOPEDIA),
        setOf(VEHICLE_EVERYDAY_WHEELS, AGE2_D20_EVERYDAY_WHEELS),
        setOf(VEHICLE_LAND_SEA_AIR, AGE2_D22_LAND_SEA_AIR, AGE3_D20_SKY_SEA_ROAD),
        setOf(VEHICLE_RESCUE_SQUAD, AGE2_D24_RESCUE_SIRENS, AGE3_D22_RESCUE_HEROES, AGE4_D24_RESCUE_CAPTAIN),
        setOf(VEHICLE_BUILDER_TEAM, AGE3_D24_BUILDER_TRUCKS, AGE4_D20_DIG_AND_LIFT, AGE56_D22_MEGA_CONSTRUCTION),
        setOf(VEHICLE_TRAFFIC_SAFETY, AGE4_D22_TRAFFIC_SAFETY, AGE56_D20_ROAD_SAFETY_PRO),
        setOf(VEHICLE_SPECIAL_DISPATCH, AGE56_D24_WORLD_CAPTAIN_FINALE),
        setOf(DINO_GENTLE_GIANTS, AGE2_D25_GENTLE_BRACHIO),
        setOf(DINO_HORNS_ARMOR, AGE3_D25_TRICERATOPS_ARMOR),
        setOf(DINO_SKY_SEA, AGE4_D25_PTEROSAUR_SEA_DINO),
        setOf(DINO_EGG_BABIES, AGE2_D28_HATCH_DINO_EGG, AGE3_D28_DINO_MOM_NEST),
        setOf(DINO_DIETS_TEETH, AGE4_D28_TREX_PLANT_DIETS, AGE56_D28_PREHISTORIC_ECOLOGY),
        setOf(DINO_FOSSIL_DIGGERS, AGE56_D25_DINO_FOSSIL_HUNTER),
        setOf(GARDEN_CRUNCHY_VEGGIES, AGE2_D26_CRUNCHY_VEGGIES),
        setOf(GARDEN_SWEET_FRUITS, AGE2_D29_SWEET_FRUIT_PICK),
        setOf(GARDEN_WHERE_GROW, AGE3_D26_SOIL_TREE_VINE),
        setOf(GARDEN_SLICED_SECRETS, AGE3_D29_FRUIT_SLICE_STAR, AGE56_D29_BOTANY_SLICE_LAB),
        setOf(GARDEN_RAINBOW_NUTRITION, AGE4_D26_RAINBOW_VEGGIE_PLATE),
        setOf(GARDEN_FARM_TABLE, AGE4_D29_POPCORN_FARM_KITCHEN, AGE56_D26_FARM_TABLE_CHEF),
        setOf(WEATHER_SKY_SYMBOLS, AGE2_D27_SUN_RAIN_SNOW),
        setOf(WEATHER_FOUR_SEASONS, AGE3_D27_FOUR_SEASONS_WHEEL),
        setOf(WEATHER_DRESS_GEAR, AGE2_D30_UMBRELLA_RAIN_GEAR, AGE4_D30_WEATHER_DRESS_SMART),
        setOf(WEATHER_RAINBOW_SCIENCE, AGE4_D27_RAINBOW_AFTER_RAIN, AGE56_D27_WATER_CYCLE_MASTER),
        setOf(WEATHER_SEASON_PLAY, AGE3_D30_SEASON_OUTDOOR_FUN),
        setOf(WEATHER_FORECASTER, AGE56_D30_JUNIOR_METEOROLOGIST)
    )

    /** 一、2 岁阶段（托班 · 每日 2 节 · 24 天完整大纲） */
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
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 19,
            blueprintId = AGE2_D19_FARM_FRIENDS, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("农场动物好朋友", "Farm Animal Friends"),
            teachingGoal = "认识花奶牛、粉小猪、黄小鸭、小绵羊与猫狗的外形特征和叫声",
            fallbackPluginId = ANIMAL_FARM_FRIENDS,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age2_sound_animals", MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 20,
            blueprintId = AGE2_D20_EVERYDAY_WHEELS, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("马路车车总动员", "Busy Road Vehicles"),
            teachingGoal = "认识小轿车、黄色大巴士、小自行车、高铁与运货卡车的轮子与造型",
            fallbackPluginId = VEHICLE_EVERYDAY_WHEELS,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D19_FARM_FRIENDS, ANIMAL_FARM_FRIENDS))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 21,
            blueprintId = AGE2_D21_BABY_FIND_MOM, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("小蝌蚪找妈妈", "Baby Finds Mommy"),
            teachingGoal = "建立生命成长亲情联结：帮小蝌蚪找青蛙妈妈、小鸡找母鸡妈妈",
            fallbackPluginId = ANIMAL_BABY_MOM,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D20_EVERYDAY_WHEELS, VEHICLE_EVERYDAY_WHEELS))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 22,
            blueprintId = AGE2_D22_LAND_SEA_AIR, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("汽车轮船大飞机", "Car, Boat & Airplane"),
            teachingGoal = "启蒙天上飞、海里游与路上跑三大交通工具行驶空间常识",
            fallbackPluginId = VEHICLE_LAND_SEA_AIR,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age2_sound_vehicles", MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 23,
            blueprintId = AGE2_D23_PANDA_BAMBOO, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("大熊猫吃翠竹子", "Panda Loves Bamboo"),
            teachingGoal = "拓展动物饮食习性：为大熊猫、小白兔、小猫咪、小猴子挑选最爱食物",
            fallbackPluginId = ANIMAL_FAVORITE_FOOD,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D21_BABY_FIND_MOM, ANIMAL_BABY_MOM))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 24,
            blueprintId = AGE2_D24_RESCUE_SIRENS, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("消防车出动啦", "Fire Truck to the Rescue"),
            teachingGoal = "认识红消防车、白救护车与巡逻警车的外观特征及助人本领",
            fallbackPluginId = VEHICLE_RESCUE_SQUAD,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D22_LAND_SEA_AIR, VEHICLE_LAND_SEA_AIR))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 25,
            blueprintId = AGE2_D25_GENTLE_BRACHIO, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("长脖子大腕龙", "Tall Brachiosaurus"),
            teachingGoal = "认识长脖子腕龙、背板剑龙、副栉龙与慈母龙等温柔食草大恐龙",
            fallbackPluginId = DINO_GENTLE_GIANTS,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D24_RESCUE_SIRENS, VEHICLE_RESCUE_SQUAD))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 26,
            blueprintId = AGE2_D26_CRUNCHY_VEGGIES, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("红番茄与甜玉米", "Red Tomato & Corn"),
            teachingGoal = "认识红番茄、胡萝卜、西兰花、甜玉米与紫茄子等餐桌常见新鲜蔬菜",
            fallbackPluginId = GARDEN_CRUNCHY_VEGGIES,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D25_GENTLE_BRACHIO, DINO_GENTLE_GIANTS))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 27,
            blueprintId = AGE2_D27_SUN_RAIN_SNOW, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("大太阳与下雨云", "Sunny & Rainy Sky"),
            teachingGoal = "观察天空常见天气符号：大太阳晴天、下雨云、白雪花、大风与雷雨云",
            fallbackPluginId = WEATHER_SKY_SYMBOLS,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age2_sound_weather", MUSIC_TREAT_INSTRUMENT))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 28,
            blueprintId = AGE2_D28_HATCH_DINO_EGG, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("咔嚓恐龙蛋破壳", "Hatching Dino Egg"),
            teachingGoal = "体验恐龙蛋破壳孵化过程，帮小三角龙和小腕龙找到恐龙妈妈",
            fallbackPluginId = DINO_EGG_BABIES,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D26_CRUNCHY_VEGGIES, GARDEN_CRUNCHY_VEGGIES))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 29,
            blueprintId = AGE2_D29_SWEET_FRUIT_PICK, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("大西瓜与甜草莓", "Watermelon & Berry"),
            teachingGoal = "认识甜草莓、大西瓜、紫葡萄、金菠萝与弯香蕉的形状颜色特征",
            fallbackPluginId = GARDEN_SWEET_FRUITS,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D27_SUN_RAIN_SNOW, WEATHER_SKY_SYMBOLS))
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_2, dayNumber = 30,
            blueprintId = AGE2_D30_UMBRELLA_RAIN_GEAR, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("下雨撑起小黄伞", "Yellow Rain Umbrella"),
            teachingGoal = "建立生活自理常识：下雨撑伞穿雨靴、晴天戴遮阳帽、下雪戴手套围巾",
            fallbackPluginId = WEATHER_DRESS_GEAR,
            extraSteps = listOf(BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE2_D28_HATCH_DINO_EGG, DINO_EGG_BABIES))
        )
    )

    /** 二、3 岁阶段（小班 · 每日 3 节 · 24 天完整大纲） */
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
            teachingGoal = "小班空间综合挑战：串联大小反差、用途归类、上下里外方位与天气穿搭",
            fallbackPluginId = LOGIC_LINEUP,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D17_RAINBOW_SEVEN_FRUITS, COLOR_RAINBOW_SEVEN),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 19,
            blueprintId = AGE3_D19_ANIMAL_MENU, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("小动物美食家", "Animal Favorite Foods"),
            teachingGoal = "按食性归类：把竹子、胡萝卜、小鱼、香蕉与香骨头配给对应小动物",
            fallbackPluginId = ANIMAL_FAVORITE_FOOD,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D05_TOY_FRUIT_SORT, COLOR_REVIEW_RED_YELLOW),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, SOUND_FARM_CHORUS, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 20,
            blueprintId = AGE3_D20_SKY_SEA_ROAD, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("陆海空大出发", "Land, Sea & Sky Trip"),
            teachingGoal = "按运行空间分类：把飞机直升机、帆船轮船与汽车分配到蓝天大海和马路",
            fallbackPluginId = VEHICLE_LAND_SEA_AIR,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D19_ANIMAL_MENU, ANIMAL_FAVORITE_FOOD),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, SOUND_NATURE_VEHICLE_MIX, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 21,
            blueprintId = AGE3_D21_ANIMAL_HOMES, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("小动物住哪里", "Where Animals Live"),
            teachingGoal = "建立生态栖息地概念：送大鲸鱼回大海、小蜜蜂回蜂巢、小鸟回鸟窝、青蛙回荷塘",
            fallbackPluginId = ANIMAL_HOMES_HABITATS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D20_SKY_SEA_ROAD, VEHICLE_LAND_SEA_AIR),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_REVIEW_1_3, NUMBER_REVIEW_1_3)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 22,
            blueprintId = AGE3_D22_RESCUE_HEROES, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("城市救援英雄车", "City Rescue Squad"),
            teachingGoal = "理解社会职能车辆分工：灭火派消防车、急救派救护车、巡逻派警车、扫街派清扫车",
            fallbackPluginId = VEHICLE_RESCUE_SQUAD,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D21_ANIMAL_HOMES, ANIMAL_HOMES_HABITATS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_tempo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 23,
            blueprintId = AGE3_D23_BABY_MOM_PARTY, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("动物母子团圆会", "Baby & Mom Reunion"),
            teachingGoal = "双向辨析幼崽与成年动物特征（小蝌蚪与青蛙、小鸡与母鸡、小羊羔与绵羊）",
            fallbackPluginId = ANIMAL_BABY_MOM,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D22_RESCUE_HEROES, VEHICLE_RESCUE_SQUAD),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_RAINBOW_SEVEN, COLOR_REVIEW_RED_YELLOW)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 24,
            blueprintId = AGE3_D24_BUILDER_TRUCKS, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("工程车大建造", "Mighty Builder Trucks"),
            teachingGoal = "认识工程机械结构与用途：挖掘机挖土、翻斗车卸沙、大吊车吊梁、压路机压平路面",
            fallbackPluginId = VEHICLE_BUILDER_TEAM,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D23_BABY_MOM_PARTY, ANIMAL_BABY_MOM),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 25,
            blueprintId = AGE3_D25_TRICERATOPS_ARMOR, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("三角龙与背板龙", "Triceratops & Armor"),
            teachingGoal = "观察恐龙身体防御特征：三角龙三只角与头盾、剑龙骨板、甲龙尾锤与肿头龙头盔",
            fallbackPluginId = DINO_HORNS_ARMOR,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D24_BUILDER_TRUCKS, VEHICLE_BUILDER_TEAM),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_tempo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 26,
            blueprintId = AGE3_D26_SOIL_TREE_VINE, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("拔萝卜与摘苹果", "Pull Carrots & Apples"),
            teachingGoal = "按植物生长空间分类：地下泥土长胡萝卜土豆、高高果树结苹果、田园藤架挂葡萄",
            fallbackPluginId = GARDEN_WHERE_GROW,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D25_TRICERATOPS_ARMOR, DINO_HORNS_ARMOR),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_RAINBOW_SEVEN, COLOR_REVIEW_RED_YELLOW)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 27,
            blueprintId = AGE3_D27_FOUR_SEASONS_WHEEL, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("春夏秋冬四季窗", "Four Seasons Window"),
            teachingGoal = "认识春夏秋冬四季流转标志：春暖花开、夏日荷塘、秋日红枫与冬日雪松",
            fallbackPluginId = WEATHER_FOUR_SEASONS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D26_SOIL_TREE_VINE, GARDEN_WHERE_GROW),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age3_sound_pitch", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 28,
            blueprintId = AGE3_D28_DINO_MOM_NEST, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("慈母龙找蛋宝宝", "Dino Mom & Babies"),
            teachingGoal = "双向配对恐龙幼崽与成年特征：小三角龙、小腕龙与慈母龙守护斑点蛋窝",
            fallbackPluginId = DINO_EGG_BABIES,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D27_FOUR_SEASONS_WHEEL, WEATHER_FOUR_SEASONS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_REVIEW_1_3, NUMBER_REVIEW_1_3)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 29,
            blueprintId = AGE3_D29_FRUIT_SLICE_STAR, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("西瓜瓤与苹果星", "Watermelon & Apple Star"),
            teachingGoal = "空间内外对应：根据红瓤黑籽西瓜、五角星苹果心、绿心猕猴桃与橙瓣匹配完整果实",
            fallbackPluginId = GARDEN_SLICED_SECRETS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D28_DINO_MOM_NEST, DINO_EGG_BABIES),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE3_D15_SHAPE_WORKSHOP, LOGIC_BIG)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_3, dayNumber = 30,
            blueprintId = AGE3_D30_SEASON_OUTDOOR_FUN, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("放风筝与堆雪人", "Fly Kites & Snowman"),
            teachingGoal = "将四季特征与户外活动联结：春天放风筝、夏天吃冰棒、秋天摘果子、冬天堆雪人",
            fallbackPluginId = WEATHER_SEASON_PLAY,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE3_D29_FRUIT_SLICE_STAR, GARDEN_SLICED_SECRETS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        )
    )

    /** 三、4 岁阶段（中班 · 每日 3 节 · 24 天完整大纲） */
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
            teachingGoal = "综合双维补丁、外轮廓剪影、缺角拼图与三维特征推理",
            fallbackPluginId = COLOR_APPLY_DETECTIVE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D17_FRUIT_STALL_GALA, NUMBER_APPLY_COMPARE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 19,
            blueprintId = AGE4_D19_HABITAT_EXPLORER, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("森林海洋栖息地", "Forest & Ocean Homes"),
            teachingGoal = "双向理解海洋、蜂巢、鸟窝与荷塘四类自然生态环境与动物适应关系",
            fallbackPluginId = ANIMAL_HOMES_HABITATS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D15_LIFE_CYCLE_TRILOGY, LOGIC_LINEUP),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 20,
            blueprintId = AGE4_D20_DIG_AND_LIFT, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("挖掘机与大吊车", "Excavator & Big Crane"),
            teachingGoal = "按工程施工任务推理调度挖掘机、翻斗车、大吊车、压路机与水泥搅拌车",
            fallbackPluginId = VEHICLE_BUILDER_TEAM,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D19_HABITAT_EXPLORER, ANIMAL_HOMES_HABITATS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX_MASTER, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 21,
            blueprintId = AGE4_D21_STRIPES_FOOTPRINTS, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("花纹脚印大侦探", "Stripes & Pawprints"),
            teachingGoal = "从局部皮毛纹理（斑马条纹、长颈鹿斑块、瓢虫圆点）与泥地脚印反推动物主人",
            fallbackPluginId = ANIMAL_COATS_FOOTPRINTS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D05_SHADOW_DETECTIVE, COLOR_DAY_4_GREEN),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, SOUND_FARM_CHORUS, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 22,
            blueprintId = AGE4_D22_TRAFFIC_SAFETY, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("红绿灯安全卫士", "Traffic Light Safety"),
            teachingGoal = "建立交通安全规则意识：红灯停、绿灯行、黄灯等、过街走斑马线与骑车戴头盔",
            fallbackPluginId = VEHICLE_TRAFFIC_SAFETY,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D21_STRIPES_FOOTPRINTS, ANIMAL_COATS_FOOTPRINTS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, SOUND_NATURE_VEHICLE_MIX, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 23,
            blueprintId = AGE4_D23_ANIMAL_SUPERPOWERS, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("动物本领大百科", "Animal Super Skills"),
            teachingGoal = "探究自然动物特长：蜜蜂采粉酿蜜、猫头鹰夜间巡逻、长颈鹿吃高叶与鲸鱼喷水",
            fallbackPluginId = ANIMAL_SUPER_SKILLS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D22_TRAFFIC_SAFETY, VEHICLE_TRAFFIC_SAFETY),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, NUMBER_APPLY_COMPARE, NUMBER_APPLY_COMPARE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 24,
            blueprintId = AGE4_D24_RESCUE_CAPTAIN, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("救援车队总动员", "Rescue Fleet Captain"),
            teachingGoal = "中班综合毕业调度：根据火灾、急诊、治安与环卫情境精准派遣救援车队",
            fallbackPluginId = VEHICLE_RESCUE_SQUAD,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D23_ANIMAL_SUPERPOWERS, ANIMAL_SUPER_SKILLS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 25,
            blueprintId = AGE4_D25_PTEROSAUR_SEA_DINO, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("飞天翼龙与海龙", "Pterosaur & Sea Dino"),
            teachingGoal = "跨陆海空史前生态辨析：翼龙翱翔悬崖蓝天、蛇颈龙与沧龙巡游大海、棘龙河畔捕鱼",
            fallbackPluginId = DINO_SKY_SEA,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D24_RESCUE_CAPTAIN, VEHICLE_RESCUE_SQUAD),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, "age4_rhythm_echo", MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 26,
            blueprintId = AGE4_D26_RAINBOW_VEGGIE_PLATE, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("彩虹蔬果不挑食", "Rainbow Healthy Plate"),
            teachingGoal = "双维营养归类：分辨餐桌蔬菜与饭后甜果，搭配绿、橙、紫彩虹营养健康餐盘",
            fallbackPluginId = GARDEN_RAINBOW_NUTRITION,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D25_PTEROSAUR_SEA_DINO, DINO_SKY_SEA),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX_MASTER, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 27,
            blueprintId = AGE4_D27_RAINBOW_AFTER_RAIN, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("雨后彩虹小科学", "Rainbow Water Science"),
            teachingGoal = "自然现象因果启蒙：雨后阳光折射出七彩彩虹、海水蒸发成云、云重降雨与遇冷结冰",
            fallbackPluginId = WEATHER_RAINBOW_SCIENCE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D26_RAINBOW_VEGGIE_PLATE, GARDEN_RAINBOW_NUTRITION),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, SOUND_NATURE_VEHICLE_MIX, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 28,
            blueprintId = AGE4_D28_TREX_PLANT_DIETS, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("霸王龙与食草龙", "T-Rex & Plant Eaters"),
            teachingGoal = "从牙齿与脖子结构推理食性：霸王龙尖牙吃肉、腕龙长颈吃高树蕨叶、棘龙捕鱼",
            fallbackPluginId = DINO_DIETS_TEETH,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D27_RAINBOW_AFTER_RAIN, WEATHER_RAINBOW_SCIENCE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE4_D05_SHADOW_DETECTIVE, COLOR_DAY_4_GREEN)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 29,
            blueprintId = AGE4_D29_POPCORN_FARM_KITCHEN, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("玉米变出爆米花", "Corn to Popcorn"),
            teachingGoal = "双向溯源食物加工链：甜玉米变爆米花、红番茄熬番茄酱、鲜草莓榨果汁",
            fallbackPluginId = GARDEN_FARM_TABLE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D28_TREX_PLANT_DIETS, DINO_DIETS_TEETH),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE4_D09_SEED_STORY_ORDER, NUMBER_REVIEW_1_3)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_4, dayNumber = 30,
            blueprintId = AGE4_D30_WEATHER_DRESS_SMART, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("晴雨冬夏巧穿搭", "Smart Weather Outfits"),
            teachingGoal = "根据烈日、积水小雨、风雪严寒多情境综合决策穿搭帽子雨靴手套与围巾",
            fallbackPluginId = WEATHER_DRESS_GEAR,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE4_D29_POPCORN_FARM_KITCHEN, GARDEN_FARM_TABLE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        )
    )

    /** 四、5–6 岁阶段（大班/幼小衔接 · 每日 3 节 · 24 天完整大纲） */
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
            teachingGoal = "串联凑十分合、九宫排除与三步路径规划",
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
            title = LocalizedText("魔法森林音乐盛典", "Magic Forest Concert Gala"),
            teachingGoal = "综合快慢节拍、高低音区与复杂节奏回声记忆",
            fallbackPluginId = SOUND_TEMPO_PITCH_MIX,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D17_TREEHOUSE_MASTER_CUP, COLOR_APPLY_DETECTIVE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, LOGIC_THREE_BEARS_FULL, LOGIC_LINEUP)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 19,
            blueprintId = AGE56_D19_FOOTPRINT_TRACKER, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("脚印纹理追踪师", "Pawprint & Coat Tracker"),
            teachingGoal = "5 题满贯科考推理：综合皮毛纹理与足迹形态特征锁定动物身份",
            fallbackPluginId = ANIMAL_COATS_FOOTPRINTS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D10_CLUE_ELIMINATION, COLOR_DAY_3_BLUE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, SOUND_FARM_CHORUS, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 20,
            blueprintId = AGE56_D20_ROAD_SAFETY_PRO, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("交通安全小交警", "Little Traffic Officer"),
            teachingGoal = "幼小衔接安全出行全通关：红黄绿信号灯决策、斑马线通行与骑行防护",
            fallbackPluginId = VEHICLE_TRAFFIC_SAFETY,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D19_FOOTPRINT_TRACKER, ANIMAL_COATS_FOOTPRINTS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D06_SHOP_MEMORY, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 21,
            blueprintId = AGE56_D21_NATURE_ENCYCLOPEDIA, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("奇妙动物生态秀", "Amazing Animal Science"),
            teachingGoal = "自然科学百科全测：综合昼夜习性、身体结构进化与食物链捕虫本领",
            fallbackPluginId = ANIMAL_SUPER_SKILLS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D20_ROAD_SAFETY_PRO, VEHICLE_TRAFFIC_SAFETY),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX_MASTER, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 22,
            blueprintId = AGE56_D22_MEGA_CONSTRUCTION, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("超级工程建造师", "Mega Construction Team"),
            teachingGoal = "按复杂施工工序精准调度挖掘机、自卸翻斗车、重型吊车、压路机与搅拌车",
            fallbackPluginId = VEHICLE_BUILDER_TEAM,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D21_NATURE_ENCYCLOPEDIA, ANIMAL_SUPER_SKILLS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D09_SHAPE_COMPOSE, COLOR_DAY_5_ORANGE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 23,
            blueprintId = AGE56_D23_HABITAT_GUARDIAN, engine = EngineArchetype.ANIMAL_WORLD,
            title = LocalizedText("地球家园守护官", "Earth Habitat Guardian"),
            teachingGoal = "生态保护大满贯：跨海洋、森林蜂巢、树冠鸟巢与湿地荷塘完成动物家园配对",
            fallbackPluginId = ANIMAL_HOMES_HABITATS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D22_MEGA_CONSTRUCTION, VEHICLE_BUILDER_TEAM),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D08_BOAT_MAKE_10, NUMBER_DAY_4_FOUR)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 24,
            blueprintId = AGE56_D24_WORLD_CAPTAIN_FINALE, engine = EngineArchetype.VEHICLE_TOWN,
            title = LocalizedText("火箭潜艇总指挥", "Space & Sea Commander"),
            teachingGoal = "统筹太空火箭、深海潜水艇、悬停直升机与海港重型吊车执行跨空间任务",
            fallbackPluginId = VEHICLE_SPECIAL_DISPATCH,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D23_HABITAT_GUARDIAN, ANIMAL_HOMES_HABITATS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 25,
            blueprintId = AGE56_D25_DINO_FOSSIL_HUNTER, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("恐龙化石考古队", "Dino Fossil Expedition"),
            teachingGoal = "古生物科考满贯：运用考古软刷清理岩层，辨析三趾足迹化石、肋骨骨架、头骨与琥珀",
            fallbackPluginId = DINO_FOSSIL_DIGGERS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D24_WORLD_CAPTAIN_FINALE, VEHICLE_SPECIAL_DISPATCH),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D10_CLUE_ELIMINATION, COLOR_DAY_3_BLUE)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 26,
            blueprintId = AGE56_D26_FARM_TABLE_CHEF, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("农田餐桌营养师", "Farm-to-Table Master"),
            teachingGoal = "5 题满贯农产溯源：正反向推理农作物原料与餐桌加工食品的转化关系",
            fallbackPluginId = GARDEN_FARM_TABLE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D25_DINO_FOSSIL_HUNTER, DINO_FOSSIL_DIGGERS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D06_SHOP_MEMORY, MUSIC_TREAT_INSTRUMENT)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 27,
            blueprintId = AGE56_D27_WATER_CYCLE_MASTER, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("水循环与冰晶谜", "Water Cycle Explorer"),
            teachingGoal = "地球水循环科学推理：串联海水蒸发成云、云聚降雨、低温凝固结冰与阳光融雪",
            fallbackPluginId = WEATHER_RAINBOW_SCIENCE,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D26_FARM_TABLE_CHEF, GARDEN_FARM_TABLE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, COLOR_APPLY_MIX_MASTER, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 28,
            blueprintId = AGE56_D28_PREHISTORIC_ECOLOGY, engine = EngineArchetype.DINO_WORLD,
            title = LocalizedText("史前恐龙大百科", "Prehistoric Dino Atlas"),
            teachingGoal = "综合霸王龙、腕龙、三角龙与棘龙的身体构造和栖息高度完成史前食物链配对",
            fallbackPluginId = DINO_DIETS_TEETH,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D27_WATER_CYCLE_MASTER, WEATHER_RAINBOW_SCIENCE),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D08_BOAT_MAKE_10, NUMBER_DAY_4_FOUR)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 29,
            blueprintId = AGE56_D29_BOTANY_SLICE_LAB, engine = EngineArchetype.VEGGIE_GARDEN,
            title = LocalizedText("植物果实解剖室", "Botany Fruit Lab"),
            teachingGoal = "几何截面空间推理：精准辨析苹果五角星横切果核、猕猴桃放射籽环、橙瓣与豆荚结构",
            fallbackPluginId = GARDEN_SLICED_SECRETS,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D28_PREHISTORIC_ECOLOGY, DINO_DIETS_TEETH),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, AGE56_D04_BUTTERFLY_MIRROR, COLOR_APPLY_MIX)
            )
        ),
        CurriculumDayBlueprint(
            tier = CurriculumTier.AGE_5_6, dayNumber = 30,
            blueprintId = AGE56_D30_JUNIOR_METEOROLOGIST, engine = EngineArchetype.WEATHER_SEASONS,
            title = LocalizedText("首席气象小博士", "Chief Weather Wizard"),
            teachingGoal = "大班 120 天毕业盛典：读懂冷热温度计、风向标、大雾预警与雷雨避险安全准则",
            fallbackPluginId = WEATHER_FORECASTER,
            extraSteps = listOf(
                BlueprintExtraStep(DailyStepRole.FLASHBACK, AGE56_D29_BOTANY_SLICE_LAB, GARDEN_SLICED_SECRETS),
                BlueprintExtraStep(DailyStepRole.CROSS_TREAT, MUSIC_FOREST_CONCERT, MUSIC_TREAT_INSTRUMENT)
            )
        )
    )

    val ALL_BLUEPRINTS: List<CurriculumDayBlueprint> =
        AGE_2_SYLLABUS + AGE_3_SYLLABUS + AGE_4_SYLLABUS + AGE_5_6_SYLLABUS

    /** 兼容全量插件识别表（包含现有插件 ID、九岛独立课包与全部 120 个分龄蓝图 ID） */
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
                SOUND_NATURE_VEHICLE_MIX, SOUND_TEMPO_PITCH_MIX,
                ANIMAL_FARM_FRIENDS, ANIMAL_BABY_MOM, ANIMAL_FAVORITE_FOOD,
                ANIMAL_HOMES_HABITATS, ANIMAL_COATS_FOOTPRINTS, ANIMAL_SUPER_SKILLS,
                VEHICLE_EVERYDAY_WHEELS, VEHICLE_LAND_SEA_AIR, VEHICLE_RESCUE_SQUAD,
                VEHICLE_BUILDER_TEAM, VEHICLE_TRAFFIC_SAFETY, VEHICLE_SPECIAL_DISPATCH,
                DINO_GENTLE_GIANTS, DINO_HORNS_ARMOR, DINO_SKY_SEA,
                DINO_EGG_BABIES, DINO_DIETS_TEETH, DINO_FOSSIL_DIGGERS,
                GARDEN_CRUNCHY_VEGGIES, GARDEN_SWEET_FRUITS, GARDEN_WHERE_GROW,
                GARDEN_SLICED_SECRETS, GARDEN_RAINBOW_NUTRITION, GARDEN_FARM_TABLE,
                WEATHER_SKY_SYMBOLS, WEATHER_FOUR_SEASONS, WEATHER_DRESS_GEAR,
                WEATHER_RAINBOW_SCIENCE, WEATHER_SEASON_PLAY, WEATHER_FORECASTER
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

    /** 获取指定年龄阶段的完整 24 天独立课程蓝图 */
    fun syllabusForTier(tier: CurriculumTier): List<CurriculumDayBlueprint> = when (tier) {
        CurriculumTier.AGE_2 -> AGE_2_SYLLABUS
        CurriculumTier.AGE_3 -> AGE_3_SYLLABUS
        CurriculumTier.AGE_4 -> AGE_4_SYLLABUS
        CurriculumTier.AGE_5_6 -> AGE_5_6_SYLLABUS
    }

    fun syllabusForAge(childAge: Int): List<CurriculumDayBlueprint> =
        syllabusForTier(tierForAge(childAge))

    /** 返回某阶段 24 天的蓝图课程 ID 序列 */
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

    /** 构建指定阶段完整 24 天蓝图中第 [dayIndex]（0..23）天的蓝图连播步骤 */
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
