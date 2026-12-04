package com.example.tvgame.audio

import com.example.tvgame.i18n.AppLanguage
import kotlin.random.Random

/**
 * 儿童向语音文案：TTS 回退时比机械读选项名更自然。
 */
object KidsVoicePhrases {

    private val encouragementZh = listOf(
        "太棒啦！你真聪明！",
        "答对啦！小熊为你鼓掌！",
        "哇，做得好！继续加油！",
        "真厉害！你找对了！",
        "好样的！魔法森林为你点赞！"
    )
    private val encouragementEn = listOf(
        "Awesome! You got it!",
        "Great job! Little Bear is so proud!",
        "You did it! Keep going!",
        "Super smart! That's right!",
        "Hooray! You found the right one!"
    )
    private val encouragementJa = listOf(
        "すごいね！せいかい！",
        "やったね！がんばったね！",
        "ぴったり！つぎもいこう！"
    )
    private val encouragementKo = listOf(
        "잘했어요! 정답이에요!",
        "대단해요! 계속 해봐요!",
        "멋져요! 맞췄어요!"
    )
    private val encouragementEs = listOf(
        "¡Genial! ¡Lo lograste!",
        "¡Muy bien! ¡Sigue así!",
        "¡Correcto! ¡Eres listo!"
    )
    private val encouragementFr = listOf(
        "Bravo ! C'est ça !",
        "Super ! Tu as raison !",
        "Génial ! Continue !"
    )
    private val encouragementVi = listOf(
        "Giỏi quá! Đúng rồi!",
        "Làm tốt lắm! Tiếp tục nhé!",
        "Hay quá! Bé giỏi thật!"
    )
    private val encouragementPt = listOf(
        "Muito bem! Acertou!",
        "Ótimo! Você conseguiu!",
        "Isso aí! Continue assim!"
    )
    private val encouragementZhTw = listOf(
        "太棒啦！你真聰明！",
        "答對啦！小熊為你鼓掌！",
        "做得好！繼續加油！"
    )

    fun randomEncouragement(language: AppLanguage): String {
        val pool = when (language) {
            AppLanguage.ZH -> encouragementZh
            AppLanguage.ZH_TW -> encouragementZhTw
            AppLanguage.EN -> encouragementEn
            AppLanguage.JA -> encouragementJa
            AppLanguage.KO -> encouragementKo
            AppLanguage.ES -> encouragementEs
            AppLanguage.FR -> encouragementFr
            AppLanguage.VI -> encouragementVi
            AppLanguage.PT -> encouragementPt
        }
        return pool[Random.nextInt(pool.size)]
    }

    fun gentleWrongHint(language: AppLanguage): String = when (language) {
        AppLanguage.ZH -> "没关系，我们再听听题目，再试一次吧！"
        AppLanguage.ZH_TW -> "沒關係，我們再聽聽題目，再試一次吧！"
        AppLanguage.EN -> "That's okay! Let's hear the question again, then try once more!"
        AppLanguage.JA -> "だいじょうぶ！もういちどきいてみよう！"
        AppLanguage.KO -> "괜찮아요! 문제를 다시 들어보고 해봐요!"
        AppLanguage.ES -> "¡No pasa nada! Escuchemos otra vez la pregunta."
        AppLanguage.FR -> "Ce n'est pas grave ! Réécoutons la consigne."
        AppLanguage.VI -> "Không sao đâu! Mình nghe lại câu hỏi nhé!"
        AppLanguage.PT -> "Tudo bem! Vamos ouvir de novo e tentar!"
    }
}
