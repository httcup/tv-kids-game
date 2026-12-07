package com.example.tvgame.plugin.music

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.audio.VoiceCue
import com.example.tvgame.data.StickerId
import com.example.tvgame.game.GameContentIds
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import com.example.tvgame.plugin.GameCategory
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.plugin.MiniGamePlugin

/**
 * 扩展范例：只需独立编写一个 Registrar，调用 registerCategory + registerPlugin，
 * 无需改动 HomeIslandScreen、CategoryHubScreen 或核心路由代码，
 * 即可在首页自动出现「音乐岛」并支持遥控器进入游玩！
 */
object MusicIslandRegistrar {
    const val CATEGORY_ID = "music"

    fun register() {
        GamePluginRegistry.registerCategory(
            GameCategory(
                id = CATEGORY_ID,
                title = LocalizedText("音乐岛", "Music Island", "おんがくの島", "음악 섬", "Isla Música", "Île Musique"),
                subtitle = LocalizedText("听音辨乐器", "Guess Sounds", "おとあて遊び", "악기 소리", "Adivina sonidos", "Devine les sons"),
                voicePrompt = LocalizedText(
                    "音乐岛，听声音猜猜是哪种小乐器",
                    "Music Island. Listen and guess the musical instrument.",
                    "おんがくの島。おとをきいて楽器をあてよう。",
                    "음악 섬이에요. 소리를 듣고 어떤 악기인지 맞혀봐요.",
                    "Isla Música. Escucha y adivina el instrumento.",
                    "Île Musique. Écoute et devine l'instrument."
                ),
                voiceCue = VoiceCue.ISLAND_MUSIC,
                accentColor = Color(0xFFF08A5D),
                depthColor = Color(0xFFC9683E),
                icon = { CuteDrumIllustration(modifier = Modifier.size(104.dp)) }
            )
        )

        GamePluginRegistry.registerPlugin(MusicInstrumentQuizPlugin)
        GamePluginRegistry.registerPlugin(MusicForestConcertPlugin)
    }
}

private object MusicInstrumentQuizPlugin : MiniGamePlugin {
    override val id = "music_instrument_quiz"
    override val categoryId = MusicIslandRegistrar.CATEGORY_ID
    override val title = LocalizedText("听音辨乐器", "Guess the Instrument", "おとあてクイズ", "악기 소리 맞히기", "Adivina el instrumento", "Devine l'instrument")
    override val subtitle = LocalizedText("小鼓 · 钢琴 · 摇铃", "Drum, Piano & Bell", "たいこ・ピアノ・すず", "북 · 피아노 · 딸랑이", "Tambor, piano y campana", "Tambour, piano et clochette")
    override val ageRange = 2..5
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.MUSIC_DRUM

    @Composable
    override fun Icon(modifier: Modifier) {
        CuteDrumIllustration(modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        MusicListenScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent
        )
    }
}

private object MusicForestConcertPlugin : MiniGamePlugin {
    override val id = "music_forest_concert"
    override val categoryId = MusicIslandRegistrar.CATEGORY_ID
    override val title = LocalizedText("森林乐团大合奏", "Forest Orchestra Concert", "もりのコンサート", "숲속 오케스트라 합주", "Concierto del bosque", "Concert de la forêt")
    override val subtitle = LocalizedText("进阶9曲辨音", "9-Round Concert", "9きょくチャレンジ", "9곡 소리 챌린지")
    override val ageRange = 3..6
    override val supportedLanguages = AppLanguage.entries.toSet()
    override val rewardSticker = StickerId.MUSIC_DRUM

    @Composable
    override fun Icon(modifier: Modifier) {
        CutePianoIllustration(modifier = modifier)
    }

    @Composable
    override fun Content(
        language: AppLanguage,
        audioManager: KidsAudioManager,
        onLevelCompleted: (stars: Int) -> Unit,
        onExitToParent: () -> Unit
    ) {
        MusicListenScreen(
            language = language,
            audioManager = audioManager,
            onLevelCompleted = onLevelCompleted,
            onBackToHome = onExitToParent,
            contentManifest = GameContentIds.MUSIC_FOREST_CONCERT,
            levelTitle = title
        )
    }
}
