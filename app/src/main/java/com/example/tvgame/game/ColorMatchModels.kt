package com.example.tvgame.game

import androidx.compose.ui.graphics.Color
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import kotlin.random.Random

enum class FruitType {
    APPLE,
    BANANA,
    BLUEBERRY,
    PEAR,
    ORANGE,
    GRAPE,
    STRAWBERRY
}

data class ColorOption(
    val id: String,
    val colorName: LocalizedText,
    val itemName: LocalizedText,
    val spokenLabel: LocalizedText,
    val color: Color,
    val fruitType: FruitType,
    val audioKey: String? = null,
    val imageToken: String? = null
) {
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ZH, AppLanguage.ZH_TW -> "${colorName.get(lang)}${itemName.get(lang)}"
        AppLanguage.JA -> "${colorName.get(lang)}の${itemName.get(lang)}"
        else -> "${colorName.get(lang)} ${itemName.get(lang)}"
    }
}

enum class ColorQuestionMode {
    /** Look & perceive: pure color + hero fruit, then contrastive discrimination. Does not award a star. */
    INTRO,
    /** Guided follow-along with progressive scaffolding fading. Awards a star. */
    PRACTICE,
    /** Unguided recall & discrimination quiz (with dynamic rescue after repeated misses). Awards a star. */
    QUIZ
}

data class ColorQuestion(
    val id: Int,
    val targetColorName: LocalizedText,
    val targetColor: Color,
    val promptText: LocalizedText,
    val spokenPrompt: LocalizedText,
    val correctOptionId: String,
    val options: List<ColorOption>,
    val showGuideHint: Boolean = false,
    val promptAudioKey: String? = null,
    val mode: ColorQuestionMode = ColorQuestionMode.QUIZ
) {
    val awardsStar: Boolean get() = mode != ColorQuestionMode.INTRO
}

object ColorMatchRepository {
    private val redApple = ColorOption(
        id = "red_apple",
        colorName = LocalizedText("红色", "Red", "あか", "빨간", "Rojo", "Rouge", "紅色", "Đỏ", "Vermelho"),
        itemName = LocalizedText("苹果", "Apple", "りんご", "사과", "Manzana", "Pomme", "蘋果", "Táo", "Maçã"),
        spokenLabel = LocalizedText("红色的苹果", "Red Apple", "あかいりんご", "빨간 사과", "Manzana roja", "Pomme rouge", "紅色的蘋果", "Quả táo màu đỏ", "Maçã vermelha"),
        color = Color(0xFFEF5B5B),
        fruitType = FruitType.APPLE,
        audioKey = "item_red_apple"
    )
    private val yellowBanana = ColorOption(
        id = "yellow_banana",
        colorName = LocalizedText("黄色", "Yellow", "きいろ", "노란", "Amarillo", "Jaune", "黃色", "Vàng", "Amarelo"),
        itemName = LocalizedText("香蕉", "Banana", "バナナ", "바나나", "Plátano", "Banane", "香蕉", "Chuối", "Banana"),
        spokenLabel = LocalizedText("黄色的香蕉", "Yellow Banana", "きいろいバナナ", "노란 바나나", "Plátano amarillo", "Banane jaune", "黃色的香蕉", "Quả chuối màu vàng", "Banana amarela"),
        color = Color(0xFFF6C65B),
        fruitType = FruitType.BANANA,
        audioKey = "item_yellow_banana"
    )
    private val blueBerry = ColorOption(
        id = "blue_berry",
        colorName = LocalizedText("蓝色", "Blue", "あお", "파란", "Azul", "Bleu", "藍色", "Xanh dương", "Azul"),
        itemName = LocalizedText("蓝莓", "Blueberry", "ブルーベリー", "블루베리", "Arándano", "Myrtille", "藍莓", "Việt quất", "Mirtilo"),
        spokenLabel = LocalizedText("蓝色的蓝莓", "Blue Blueberry", "あおいブルーベリー", "파란 블루베리", "Arándano azul", "Myrtille bleue", "藍色的藍莓", "Việt quất xanh", "Mirtilo azul"),
        color = Color(0xFF3CAED8),
        fruitType = FruitType.BLUEBERRY,
        audioKey = "item_blue_berry"
    )
    private val greenPear = ColorOption(
        id = "green_pear",
        colorName = LocalizedText("绿色", "Green", "みどり", "초록", "Verde", "Vert", "綠色", "Xanh lá", "Verde"),
        itemName = LocalizedText("小梨", "Pear", "なし", "배", "Pera", "Poire", "小梨子", "Lê", "Pera"),
        spokenLabel = LocalizedText("绿色的小梨", "Green Pear", "みどりのなし", "초록 배", "Pera verde", "Poire verte", "綠色的小梨子", "Quả lê xanh lá", "Pera verde"),
        color = Color(0xFF6AB04C),
        fruitType = FruitType.PEAR,
        audioKey = "item_green_pear"
    )
    private val orangeFruit = ColorOption(
        id = "orange_fruit",
        colorName = LocalizedText("橙色", "Orange", "オレンジ", "주황", "Naranja", "Orange", "橙色", "Cam", "Laranja"),
        itemName = LocalizedText("橘子", "Orange", "みかん", "귤", "Naranja", "Orange", "橘子", "Quả cam", "Laranja"),
        spokenLabel = LocalizedText("橙色的橘子", "Orange", "オレンジのみかん", "주황 귤", "Naranja", "Orange", "橙色的橘子", "Quả cam", "Laranja"),
        color = Color(0xFFFF8C42),
        fruitType = FruitType.ORANGE,
        audioKey = "item_orange_fruit"
    )
    private val purpleGrape = ColorOption(
        id = "purple_grape",
        colorName = LocalizedText("紫色", "Purple", "むらさき", "보라", "Morado", "Violet", "紫色", "Tím", "Roxo"),
        itemName = LocalizedText("葡萄", "Grape", "ぶどう", "포도", "Uva", "Raisin", "葡萄", "Nho", "Uva"),
        spokenLabel = LocalizedText("紫色的葡萄", "Purple Grape", "むらさきのぶどう", "보라 포도", "Uva morada", "Raisin violet", "紫色的葡萄", "Nho tím", "Uva roxa"),
        color = Color(0xFF8C6FD1),
        fruitType = FruitType.GRAPE,
        audioKey = "item_purple_grape"
    )
    private val pinkStrawberry = ColorOption(
        id = "pink_strawberry",
        colorName = LocalizedText("粉色", "Pink", "ピンク", "분홍", "Rosa", "Rose", "粉色", "Hồng", "Rosa"),
        itemName = LocalizedText("小草莓", "Strawberry", "いちご", "딸기", "Fresa", "Fraise", "小草莓", "Dâu tây", "Morango"),
        spokenLabel = LocalizedText("粉色的小草莓", "Pink Strawberry", "ピンクのいちご", "분홍 딸기", "Fresa rosa", "Fraise rose", "粉色的小草莓", "Dâu hồng", "Morango rosa"),
        color = Color(0xFFFF6B9D),
        fruitType = FruitType.STRAWBERRY,
        audioKey = "item_pink_strawberry"
    )

    fun allSevenFruits(): List<ColorOption> = listOf(
        redApple,
        yellowBanana,
        blueBerry,
        greenPear,
        orangeFruit,
        purpleGrape,
        pinkStrawberry
    )

    fun getLevelOneQuestions(): List<ColorQuestion> = listOf(
        levelOneQuestion(
            id = 1,
            target = redApple,
            promptText = LocalizedText("红色", "Red", "あか", "빨강", "Rojo", "Rouge"),
            spokenPrompt = LocalizedText("看，这是红色！红彤彤的大苹果。", "Look, this is red! A bright red apple.", "あかだよ。あかいりんごをみてね。", "빨강이에요! 빨간 사과를 봐요.", "Mira, es rojo. Una manzana roja.", "Regarde, c'est rouge ! Une pomme rouge."),
            options = listOf(redApple),
            mode = ColorQuestionMode.INTRO,
            promptAudioKey = "cm_repo_q1"
        ),
        levelOneQuestion(
            id = 2,
            target = redApple,
            promptText = LocalizedText("谁是红色？", "Red?", "あかは？", "빨강은?", "¿Rojo?", "Rouge ?"),
            spokenPrompt = LocalizedText("比一比：绿小梨不是红色；圆圆的红苹果，才是红色！", "Compare: the green pear is not red — the round red apple is red!", "くらべてみよう。まるくてあかいりんごがあかだよ。", "초록 배는 아니에요. 동그랗고 빨간 사과가 빨강이에요!", "La pera verde no es roja; ¡la manzana es roja!", "La poire verte n'est pas rouge ; la pomme est rouge !"),
            options = listOf(redApple, greenPear),
            mode = ColorQuestionMode.INTRO,
            promptAudioKey = "cm_repo_q2"
        ),
        levelOneQuestion(
            id = 3,
            target = redApple,
            promptText = LocalizedText("找红色", "Find Red", "あか", "빨강 찾기", "Rojo", "Rouge"),
            spokenPrompt = LocalizedText("跟着小箭头试一试！按确认键，把红色的苹果放进果篮吧！", "Follow the arrow! Press OK to put the red apple in the basket!", "やじるしをみて OK をおしてね！", "화살표를 보고 OK 를 눌러 빨간 사과를 넣어봐요!", "Sigue la flecha y pulsa OK.", "Suis la flèche et appuie sur OK."),
            options = listOf(redApple, greenPear),
            mode = ColorQuestionMode.PRACTICE,
            promptAudioKey = "q_color_red"
        ),
        levelOneQuestion(
            id = 4,
            target = redApple,
            promptText = LocalizedText("找红色", "Find Red", "あか", "빨강 찾기", "Rojo", "Rouge"),
            spokenPrompt = LocalizedText("按右键移过去，把红色的苹果放进果篮吧！", "Press Right to find the red apple, then press OK!", "みぎへうごかして、あかいりんごをえらぼう！", "오른쪽으로 움직여 빨간 사과를 골라봐요!", "Mueve a la derecha y elige la manzana roja.", "Va à droite et choisis la pomme rouge."),
            options = listOf(greenPear, redApple),
            mode = ColorQuestionMode.PRACTICE,
            promptAudioKey = "cm_repo_q4"
        ),
        levelOneQuestion(
            id = 5,
            target = yellowBanana,
            promptText = LocalizedText("黄色", "Yellow", "きいろ", "노랑", "Amarillo", "Jaune"),
            spokenPrompt = LocalizedText("看，这是黄色！黄澄澄的弯香蕉。", "Look, this is yellow! A curved yellow banana.", "きいろだよ。きいろいバナナをみてね。", "노랑이에요! 노란 바나나를 봐요.", "Mira, es amarillo. Un plátano amarillo.", "Regarde, c'est jaune ! Une banane jaune."),
            options = listOf(yellowBanana),
            mode = ColorQuestionMode.INTRO,
            promptAudioKey = "cm_repo_q5"
        ),
        levelOneQuestion(
            id = 6,
            target = yellowBanana,
            promptText = LocalizedText("找黄色", "Find Yellow", "きいろ", "노랑 찾기", "Amarillo", "Jaune"),
            spokenPrompt = LocalizedText("跟着小箭头，把黄色的香蕉放进果篮吧！", "Follow the arrow and put the yellow banana in the basket!", "きいろいバナナをいれてね！", "노란 바나나를 바구니에 넣어보세요!", "Pon el plátano amarillo en la cesta.", "Mets la banane jaune dans le panier."),
            options = listOf(yellowBanana, redApple),
            mode = ColorQuestionMode.PRACTICE,
            promptAudioKey = "cm_repo_q6"
        ),
        levelOneQuestion(
            id = 7,
            target = redApple,
            promptText = LocalizedText("找红色", "Find Red", "あかは？", "빨강은?", "¿Rojo?", "Rouge ?"),
            spokenPrompt = LocalizedText("小测验来啦！哪一个是红色的苹果？", "Quiz time! Which one is the red apple?", "クイズだよ！あかいりんごはどれかな？", "퀴즈 시간! 빨간 사과는 어느 것일까요?", "¿Cuál es la manzana roja?", "Quelle pomme est rouge ?"),
            options = listOf(yellowBanana, redApple, greenPear),
            mode = ColorQuestionMode.QUIZ,
            promptAudioKey = "cm_repo_q7"
        )
    )

    private fun levelOneQuestion(
        id: Int,
        target: ColorOption,
        promptText: LocalizedText,
        spokenPrompt: LocalizedText,
        options: List<ColorOption>,
        mode: ColorQuestionMode = ColorQuestionMode.QUIZ,
        promptAudioKey: String? = null
    ): ColorQuestion = ColorQuestion(
        id = id,
        targetColorName = target.colorName,
        targetColor = target.color,
        promptText = promptText,
        spokenPrompt = spokenPrompt,
        correctOptionId = target.id,
        options = options,
        showGuideHint = mode != ColorQuestionMode.QUIZ,
        promptAudioKey = promptAudioKey,
        mode = mode
    )
}

/**
 * 为颜色岛关卡测验题（[ColorQuestionMode.QUIZ]）注入 7 色水果动态干扰项池与随机顺序，
 * 让孩子重复刷同一节颜色课或果子小侦探时，每次都能遇到不同的异色水果组合与槽位顺序。
 */
internal fun enrichColorQuizQuestions(
    baseQuestions: List<ColorQuestion>,
    shuffleQuizOrder: Boolean,
    seed: Int
): List<ColorQuestion> {
    val rng = Random(seed xor 0x3A5C91)
    val standardFruitPool = ColorMatchRepository.allSevenFruits()
    val standardIds = standardFruitPool.map { it.id }.toSet()

    val enriched = baseQuestions.map { q ->
        when {
            q.mode == ColorQuestionMode.INTRO || q.options.size <= 1 -> q
            q.mode == ColorQuestionMode.PRACTICE -> q.copy(options = q.options.shuffled(rng))
            else -> {
                val targetOpt = q.options.firstOrNull { it.id == q.correctOptionId }
                if (targetOpt != null && targetOpt.id in standardIds) {
                    val neededDistractors = (q.options.size - 1).coerceAtLeast(1)
                    val distractors = standardFruitPool
                        .filter { it.id != targetOpt.id && it.colorName.zh != targetOpt.colorName.zh }
                        .shuffled(rng)
                        .take(neededDistractors)
                    q.copy(options = (listOf(targetOpt) + distractors).shuffled(rng))
                } else {
                    q.copy(options = q.options.shuffled(rng))
                }
            }
        }
    }
    return if (shuffleQuizOrder && enriched.all { it.mode == ColorQuestionMode.QUIZ }) {
        enriched.shuffled(rng)
    } else {
        enriched
    }
}
