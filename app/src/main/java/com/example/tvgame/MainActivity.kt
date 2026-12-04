package com.example.tvgame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.tvgame.audio.KidsAudioManager
import com.example.tvgame.data.KidsProgressStore
import com.example.tvgame.game.CategoryHubScreen
import com.example.tvgame.game.EyeCareRestScreen
import com.example.tvgame.game.HomeIslandScreen
import com.example.tvgame.game.ProfilePickerScreen
import com.example.tvgame.game.StickerHomeScreen
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.plugin.music.MusicIslandRegistrar
import com.example.tvgame.ui.theme.TvKidsEduTheme

private sealed interface NavRoute {
    data object Home : NavRoute
    data object ProfilePicker : NavRoute
    data class CategoryHub(val categoryId: String) : NavRoute
    data class PlayPlugin(val pluginId: String, val returnCategoryId: String?) : NavRoute
    data object StickerHome : NavRoute
    data object EyeCareRest : NavRoute
}

private const val LEVELS_BEFORE_EYE_CARE = 3

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        GamePluginRegistry.ensureBuiltInRegistered()
        MusicIslandRegistrar.register()
        GamePluginRegistry.registerExternalContentPacks(this)
        val progressStore = KidsProgressStore(this)

        setContent {
            val audioManager = remember { KidsAudioManager(this) }
            DisposableEffect(Unit) {
                onDispose { audioManager.release() }
            }

            val progress by progressStore.progress.collectAsState()
            LaunchedEffect(progress.language) {
                audioManager.setLanguage(progress.language)
            }

            var currentRoute by remember { mutableStateOf<NavRoute>(NavRoute.Home) }
            var sessionCompletedLevels by remember { mutableIntStateOf(0) }
            var needsEyeCareBreak by remember { mutableStateOf(false) }

            val categories = remember(progress.language) {
                GamePluginRegistry.getCategories(language = progress.language)
            }

            TvKidsEduTheme {
                when (val route = currentRoute) {
                    NavRoute.Home -> HomeIslandScreen(
                        categories = categories,
                        progress = progress,
                        audioManager = audioManager,
                        onSelectCategory = { category ->
                            val plugins = GamePluginRegistry.getPluginsByCategory(
                                categoryId = category.id,
                                language = progress.language
                            )
                            currentRoute = if (plugins.size == 1) {
                                NavRoute.PlayPlugin(plugins.first().id, returnCategoryId = null)
                            } else {
                                NavRoute.CategoryHub(category.id)
                            }
                        },
                        onOpenStickerHome = { currentRoute = NavRoute.StickerHome },
                        onOpenProfilePicker = { currentRoute = NavRoute.ProfilePicker },
                        onSwitchLanguage = { newLang -> progressStore.setLanguage(newLang) },
                        onExitApp = { finish() }
                    )

                    NavRoute.ProfilePicker -> ProfilePickerScreen(
                        progress = progress,
                        audioManager = audioManager,
                        onSelectProfile = { profile ->
                            progressStore.selectProfile(profile.id)
                            sessionCompletedLevels = 0
                            currentRoute = NavRoute.Home
                        },
                        onAddProfile = { avatar, age ->
                            progressStore.addProfile(avatar, age)
                            sessionCompletedLevels = 0
                            currentRoute = NavRoute.Home
                        },
                        onUpdateProfileAge = { profileId, newAge ->
                            progressStore.updateProfileAge(profileId, newAge)
                        },
                        onDeleteProfile = { profileId ->
                            progressStore.deleteProfile(profileId)
                            sessionCompletedLevels = 0
                        },
                        onBack = { currentRoute = NavRoute.Home }
                    )

                    is NavRoute.CategoryHub -> {
                        val category = GamePluginRegistry.getCategory(route.categoryId)
                        val plugins = GamePluginRegistry.getPluginsByCategory(
                            categoryId = route.categoryId,
                            language = progress.language
                        )
                        if (category != null) {
                            CategoryHubScreen(
                                category = category,
                                plugins = plugins,
                                progress = progress,
                                audioManager = audioManager,
                                onSelectPlugin = { plugin ->
                                    currentRoute = NavRoute.PlayPlugin(plugin.id, returnCategoryId = category.id)
                                },
                                onBackToHome = { currentRoute = NavRoute.Home }
                            )
                        } else {
                            currentRoute = NavRoute.Home
                        }
                    }

                    is NavRoute.PlayPlugin -> {
                        val plugin = GamePluginRegistry.getPlugin(route.pluginId)
                        if (plugin != null) {
                            plugin.Content(
                                language = progress.language,
                                audioManager = audioManager,
                                onLevelCompleted = { stars ->
                                    progressStore.recordPluginComplete(plugin.id, plugin.rewardSticker, stars)
                                    sessionCompletedLevels += 1
                                    if (sessionCompletedLevels >= LEVELS_BEFORE_EYE_CARE) {
                                        needsEyeCareBreak = true
                                    }
                                },
                                onExitToParent = {
                                    currentRoute = when {
                                        needsEyeCareBreak -> NavRoute.EyeCareRest
                                        route.returnCategoryId != null -> NavRoute.CategoryHub(route.returnCategoryId)
                                        else -> NavRoute.Home
                                    }
                                }
                            )
                        } else {
                            currentRoute = NavRoute.Home
                        }
                    }

                    NavRoute.StickerHome -> StickerHomeScreen(
                        progress = progress,
                        audioManager = audioManager,
                        onBackToHome = { currentRoute = NavRoute.Home }
                    )

                    NavRoute.EyeCareRest -> EyeCareRestScreen(
                        language = progress.language,
                        audioManager = audioManager,
                        onUnlocked = {
                            sessionCompletedLevels = 0
                            needsEyeCareBreak = false
                            currentRoute = NavRoute.Home
                        }
                    )
                }
            }
        }
    }
}
