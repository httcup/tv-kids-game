package com.example.tvgame.game

import androidx.compose.ui.graphics.Color
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText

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
    val audioKey: String? = null
) {
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ZH, AppLanguage.ZH_TW -> "${colorName.get(lang)}${itemName.get(lang)}"
        AppLanguage.JA -> "${colorName.get(lang)}の${itemName.get(lang)}"
        else -> "${colorName.get(lang)} ${itemName.get(lang)}"
    }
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
    val promptAudioKey: String? = null
)

object ColorMatchRepository {
    private val redApple = ColorOption(
        id = "red_apple",
        colorName = LocalizedText("红色", "Red", "あか", "빨간", "Rojo", "Rouge"),
        itemName = LocalizedText("苹果", "Apple", "りんご", "사과", "Manzana", "Pomme"),
        spokenLabel = LocalizedText("红色的苹果", "Red Apple", "あかいりんご", "빨간 사과", "Manzana roja", "Pomme rouge"),
        color = Color(0xFFEF5B5B),
        fruitType = FruitType.APPLE
    )
    private val yellowBanana = ColorOption(
        id = "yellow_banana",
        colorName = LocalizedText("黄色", "Yellow", "きいろ", "노란", "Amarillo", "Jaune"),
        itemName = LocalizedText("香蕉", "Banana", "バナナ", "바나나", "Plátano", "Banane"),
        spokenLabel = LocalizedText("黄色的香蕉", "Yellow Banana", "きいろいバナナ", "노란 바나나", "Plátano amarillo", "Banane jaune"),
        color = Color(0xFFF6C65B),
        fruitType = FruitType.BANANA
    )
    private val blueBerry = ColorOption(
        id = "blue_berry",
        colorName = LocalizedText("蓝色", "Blue", "あお", "파란", "Azul", "Bleu"),
        itemName = LocalizedText("蓝莓", "Blueberry", "ブルーベリー", "블루베리", "Arándano", "Myrtille"),
        spokenLabel = LocalizedText("蓝色的蓝莓", "Blue Blueberry", "あおいブルーベリー", "파란 블루베리", "Arándano azul", "Myrtille bleue"),
        color = Color(0xFF3CAED8),
        fruitType = FruitType.BLUEBERRY
    )
    private val greenPear = ColorOption(
        id = "green_pear",
        colorName = LocalizedText("绿色", "Green", "みどり", "초록", "Verde", "Vert"),
        itemName = LocalizedText("小梨", "Pear", "なし", "배", "Pera", "Poire"),
        spokenLabel = LocalizedText("绿色的小梨", "Green Pear", "みどりのなし", "초록 배", "Pera verde", "Poire verte"),
        color = Color(0xFF6AB04C),
        fruitType = FruitType.PEAR
    )
    private val orangeFruit = ColorOption(
        id = "orange_fruit",
        colorName = LocalizedText("橙色", "Orange", "オレンジ", "주황", "Naranja", "Orange"),
        itemName = LocalizedText("橘子", "Orange", "みかん", "귤", "Naranja", "Orange"),
        spokenLabel = LocalizedText("橙色的橘子", "Orange", "オレンジのみかん", "주황 귤", "Naranja", "Orange"),
        color = Color(0xFFFF8C42),
        fruitType = FruitType.ORANGE
    )
    private val purpleGrape = ColorOption(
        id = "purple_grape",
        colorName = LocalizedText("紫色", "Purple", "むらさき", "보라", "Morado", "Violet"),
        itemName = LocalizedText("葡萄", "Grape", "ぶどう", "포도", "Uva", "Raisin"),
        spokenLabel = LocalizedText("紫色的葡萄", "Purple Grape", "むらさきのぶどう", "보라 포도", "Uva morada", "Raisin violet"),
        color = Color(0xFF8C6FD1),
        fruitType = FruitType.GRAPE
    )

    fun getLevelOneQuestions(): List<ColorQuestion> = listOf(
        ColorQuestion(
            id = 1,
            targetColorName = redApple.colorName,
            targetColor = redApple.color,
            promptText = LocalizedText("把红色的果子放进篮子吧", "Put the RED fruit in the basket", "あかいくだものを入れよう", "빨간 과일을 바구니에 넣어요", "Pon la fruta ROJA en la cesta", "Mets le fruit ROUGE dans le panier"),
            spokenPrompt = LocalizedText("请用左右键选一选，把红色的果子放进篮子吧！", "Use left and right buttons to put the red fruit in the basket!", "あかいくだものをえらんでね！", "빨간 과일을 골라 바구니에 넣어보세요!", "Pon la fruta roja en la cesta.", "Mets le fruit rouge dans le panier."),
            correctOptionId = redApple.id,
            options = listOf(redApple, yellowBanana),
            showGuideHint = true
        ),
        ColorQuestion(
            id = 2,
            targetColorName = blueBerry.colorName,
            targetColor = blueBerry.color,
            promptText = LocalizedText("哪个是蓝色的果子呢？", "Which fruit is BLUE?", "あおいくだものはどれかな？", "파란색 과일은 어느 것일까요?", "¿Cuál es la fruta AZUL?", "Quel fruit est BLEU ?"),
            spokenPrompt = LocalizedText("找一找，哪个是蓝色的果子呢？", "Find the blue fruit!", "あおいくだものをみつけてね！", "파란색 과일을 찾아보세요!", "Busca la fruta azul.", "Trouve le fruit bleu."),
            correctOptionId = blueBerry.id,
            options = listOf(yellowBanana, blueBerry, greenPear)
        ),
        ColorQuestion(
            id = 3,
            targetColorName = greenPear.colorName,
            targetColor = greenPear.color,
            promptText = LocalizedText("帮小熊找绿色的果子", "Find the GREEN fruit for Bear", "みどりのくだものをさがそう", "초록색 과일을 찾아줘요", "Busca la fruta VERDE", "Trouve le fruit VERT"),
            spokenPrompt = LocalizedText("小熊想要绿色的果子，快帮它找出来吧！", "Little Bear wants the green fruit! Can you find it?", "くまさんにみどりのくだものをあげよう！", "곰돌이가 초록색 과일을 찾고 있어요!", "El osito quiere la fruta verde.", "L'ourson veut le fruit vert."),
            correctOptionId = greenPear.id,
            options = listOf(redApple, orangeFruit, greenPear)
        ),
        ColorQuestion(
            id = 4,
            targetColorName = purpleGrape.colorName,
            targetColor = purpleGrape.color,
            promptText = LocalizedText("最后一题：找紫色的果子！", "Last one: Find the PURPLE fruit!", "さいご：むらさきのくだものは？", "마지막! 보라색 과일을 찾아요!", "¡Última! Busca la fruta MORADA", "Dernier : trouve le fruit VIOLET !"),
            spokenPrompt = LocalizedText("最后一题啦！哪个是紫色的果子呢？", "Last question! Which fruit is purple?", "さいごだよ！むらさきのくだものはどれかな？", "마지막 문제예요! 보라색 과일은 무엇일까요?", "¿Cuál es la fruta morada?", "Quel fruit est violet ?"),
            correctOptionId = purpleGrape.id,
            options = listOf(yellowBanana, blueBerry, purpleGrape, orangeFruit)
        )
    )
}
