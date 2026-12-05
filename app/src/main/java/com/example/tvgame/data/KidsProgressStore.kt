package com.example.tvgame.data

import android.content.Context
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.i18n.LocalizedText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ProfileAvatar(val displayName: LocalizedText) {
    BEAR(LocalizedText("小熊", "Bear", "くま", "곰돌이", "Osito", "Ourson")),
    SHEEP(LocalizedText("小羊", "Sheep", "ひつじ", "양", "Oveja", "Mouton")),
    APPLE(LocalizedText("苹果", "Apple", "りんご", "사과", "Manzana", "Pomme")),
    DRUM(LocalizedText("鼓手", "Drummer", "たいこ", "북", "Tambor", "Tambour"))
}

data class ChildProfile(
    val id: String,
    val name: String,
    val age: Int,
    val avatar: ProfileAvatar
)

enum class StickerId(
    private val titleText: LocalizedText,
    private val islandNameText: LocalizedText,
    private val unlockHintText: LocalizedText,
    private val voiceLineText: LocalizedText
) {
    RAINBOW_BASKET(
        titleText = LocalizedText("彩虹小果篮", "Rainbow Basket", "にじのバスケット", "무지개 과일바구니", "Cesta Arcoíris", "Panier Arc-en-ciel"),
        islandNameText = LocalizedText("颜色岛", "Color Island", "いろの島", "색깔 섬", "Isla Color", "Île Couleurs"),
        unlockHintText = LocalizedText("通关颜色岛第 1 关解锁", "Finish Color Level 1", "いろの島レベル1で解放", "색깔 섬 1단계 완료", "Completa Nivel 1", "Finis Niveau 1"),
        voiceLineText = LocalizedText(
            "我是彩虹小果篮！红黄蓝绿紫，水果真香甜！",
            "I am the Rainbow Basket! Red, yellow, blue, and green fruits are yummy!",
            "にじのバスケットだよ！くだものはおいしいね！",
            "무지개 과일바구니예요! 알록달록 과일이 정말 맛있어요!"
        )
    ),
    MAGIC_CAULDRON(
        titleText = LocalizedText("魔法颜料锅", "Magic Color Pot", "まほうのなべ", "마법 물감 솥", "Caldero Mágico", "Chaudron Magique"),
        islandNameText = LocalizedText("颜料魔法锅", "Magic Color Pot", "まほうのなべ", "마법 물감 솥", "Caldero Mágico", "Chaudron Magique"),
        unlockHintText = LocalizedText("通关颜料魔法锅解锁", "Finish Magic Color Pot", "まほうのなべで解放", "마법 물감 솥 완료", "Completa Caldero", "Finis le Chaudron"),
        voiceLineText = LocalizedText(
            "咕嘟咕嘟！红黄变橙，蓝黄变绿，红蓝变紫，好神奇！",
            "Bubble bubble! Mix two colors and watch the magic happen!",
            "ぐつぐつ！いろをまぜるとふしぎだね！",
            "보글보글! 두 가지 색을 섞으면 마법이 일어나요!"
        )
    ),
    FLUFFY_SHEEP(
        titleText = LocalizedText("咩咩小绵羊", "Fluffy Sheep", "ふわふわひつじ", "복슬복슬 양", "Oveja Esponjosa", "Mouton Doux"),
        islandNameText = LocalizedText("数字岛", "Number Island", "かずの島", "숫자 섬", "Isla Números", "Île Nombres"),
        unlockHintText = LocalizedText("通关数字岛解锁", "Finish Number Island", "かずの島で解放", "숫자 섬 완료", "Completa Números", "Finis Île Nombres"),
        voiceLineText = LocalizedText(
            "咩咩咩！一二三四五，我们一起数数真开心！",
            "Baa baa! One, two, three, four, five! Counting is so much fun!",
            "メェメェ！いーち、にーい、さーん、かぞえるのたのしいね！",
            "메에! 하나, 둘, 셋, 넷, 다섯! 숫자 세기는 정말 재밌어요!"
        )
    ),
    BEAR_TRIO(
        titleText = LocalizedText("套娃熊宝宝", "Bear Trio", "くまさんトリオ", "곰돌이 삼형제", "Trío de Osos", "Trio d'Ours"),
        islandNameText = LocalizedText("逻辑岛", "Logic Island", "パズルの島", "논리 섬", "Isla Lógica", "Île Logique"),
        unlockHintText = LocalizedText("通关逻辑岛解锁", "Finish Logic Island", "パズルの島で解放", "논리 섬 완료", "Completa Lógica", "Finis Île Logique"),
        voiceLineText = LocalizedText(
            "大熊、中熊、小熊排好队，你真聪明！",
            "Big bear, medium bear, small bear! You sorted us so neatly!",
            "おおきいくま、ちゅうくらいのくま、ちいさいくま、じょうずにならんだね！",
            "큰 곰, 중간 곰, 작은 곰이 예쁘게 줄 섰어요!"
        )
    ),
    MUSIC_DRUM(
        titleText = LocalizedText("叮咚小鼓手", "Happy Drum", "たのしい太鼓", "신나는 북", "Tambor Feliz", "Tambour Joyeux"),
        islandNameText = LocalizedText("音乐岛", "Music Island", "おんがくの島", "음악 섬", "Isla Música", "Île Musique"),
        unlockHintText = LocalizedText("通关音乐岛解锁", "Finish Music Island", "おんがくの島で解放", "음악 섬 완료", "Completa Música", "Finis Île Musique"),
        voiceLineText = LocalizedText(
            "咚咚咚！叮叮咚！我们一起开森林音乐会吧！",
            "Boom boom! Plink plonk! Let's play music together in the forest!",
            "ドンドンドン！もりのおんがくかいをはじめよう！",
            "둥둥둥! 숲속 음악회를 함께 열어요!"
        )
    );

    fun title(lang: AppLanguage): String = titleText.get(lang)
    fun islandName(lang: AppLanguage): String = islandNameText.get(lang)
    fun unlockHint(lang: AppLanguage): String = unlockHintText.get(lang)
    fun voiceLine(lang: AppLanguage): String = voiceLineText.get(lang)
}

data class KidsProgress(
    val profiles: List<ChildProfile> = emptyList(),
    val activeProfile: ChildProfile = ChildProfile("child_1", "小熊宝宝", 4, ProfileAvatar.BEAR),
    val unlockedStickers: Set<StickerId> = emptySet(),
    val totalStars: Int = 0,
    val completedPlugins: Set<String> = emptySet(),
    val language: AppLanguage = AppLanguage.fromCode(null)
)

/**
 * 家庭多孩子档案 + 独立星星/贴纸进度 + 语言偏好本地持久化存储
 */
class KidsProgressStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _progress = MutableStateFlow(loadState())
    val progress: StateFlow<KidsProgress> = _progress.asStateFlow()

    private fun loadState(): KidsProgress {
        val profiles = loadProfiles()
        val activeId = prefs.getString(KEY_ACTIVE_PROFILE, null) ?: profiles.first().id
        val activeProfile = profiles.firstOrNull { it.id == activeId } ?: profiles.first()
        val lang = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null))
        return buildProgress(profiles, activeProfile, lang)
    }

    private fun buildProgress(
        profiles: List<ChildProfile>,
        active: ChildProfile,
        language: AppLanguage
    ): KidsProgress {
        val prefix = "p_${active.id}_"
        val stickerNames = prefs.getStringSet("${prefix}stickers", emptySet()).orEmpty()
        val stickers = stickerNames.mapNotNull { runCatching { StickerId.valueOf(it) }.getOrNull() }.toSet()
        val totalStars = prefs.getInt("${prefix}stars", 0)
        val completed = prefs.getStringSet("${prefix}plugins", emptySet()).orEmpty()
        return KidsProgress(
            profiles = profiles,
            activeProfile = active,
            unlockedStickers = stickers,
            totalStars = totalStars,
            completedPlugins = completed,
            language = language
        )
    }

    private fun loadProfiles(): List<ChildProfile> {
        val raw = prefs.getString(KEY_PROFILES_LIST, null)
        if (raw.isNullOrBlank()) {
            val defaultProfiles = listOf(
                ChildProfile("child_1", "小熊宝宝", 4, ProfileAvatar.BEAR)
            )
            saveProfiles(defaultProfiles)
            return defaultProfiles
        }
        val parsed = raw.split(";").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size == 4) {
                val avatar = runCatching { ProfileAvatar.valueOf(parts[3]) }.getOrDefault(ProfileAvatar.BEAR)
                val age = parts[2].toIntOrNull()?.coerceIn(2, 6) ?: 4
                ChildProfile(id = parts[0], name = parts[1], age = age, avatar = avatar)
            } else {
                null
            }
        }
        return parsed.ifEmpty { listOf(ChildProfile("child_1", "小熊宝宝", 4, ProfileAvatar.BEAR)) }
    }

    private fun saveProfiles(profiles: List<ChildProfile>) {
        val encoded = profiles.joinToString(";") { "${it.id}|${it.name}|${it.age}|${it.avatar.name}" }
        prefs.edit().putString(KEY_PROFILES_LIST, encoded).apply()
    }

    fun selectProfile(profileId: String) {
        val current = _progress.value
        val target = current.profiles.firstOrNull { it.id == profileId } ?: return
        prefs.edit().putString(KEY_ACTIVE_PROFILE, target.id).apply()
        _progress.value = buildProgress(current.profiles, target, current.language)
    }

    fun addProfile(avatar: ProfileAvatar, age: Int): ChildProfile {
        val current = _progress.value
        val nextIndex = current.profiles.size + 1
        val nickname = "${avatar.displayName.get(current.language)} #$nextIndex"
        val newProfile = ChildProfile(
            id = "child_${System.currentTimeMillis()}",
            name = nickname,
            age = age.coerceIn(2, 6),
            avatar = avatar
        )
        val updatedList = current.profiles + newProfile
        saveProfiles(updatedList)
        prefs.edit().putString(KEY_ACTIVE_PROFILE, newProfile.id).apply()
        _progress.value = buildProgress(updatedList, newProfile, current.language)
        return newProfile
    }

    fun updateProfileAge(profileId: String, newAge: Int) {
        val current = _progress.value
        val clampedAge = newAge.coerceIn(2, 6)
        val updatedList = current.profiles.map { profile ->
            if (profile.id == profileId) profile.copy(age = clampedAge) else profile
        }
        saveProfiles(updatedList)
        val updatedActive = updatedList.firstOrNull { it.id == current.activeProfile.id } ?: updatedList.first()
        _progress.value = buildProgress(updatedList, updatedActive, current.language)
    }

    fun deleteProfile(profileId: String): Boolean {
        val current = _progress.value
        if (current.profiles.size <= 1) return false
        val updatedList = current.profiles.filterNot { it.id == profileId }
        if (updatedList.size == current.profiles.size) return false

        val prefix = "p_${profileId}_"
        prefs.edit()
            .remove("${prefix}stickers")
            .remove("${prefix}plugins")
            .remove("${prefix}stars")
            .apply()

        saveProfiles(updatedList)
        val nextActive = if (current.activeProfile.id == profileId) {
            updatedList.first()
        } else {
            updatedList.firstOrNull { it.id == current.activeProfile.id } ?: updatedList.first()
        }
        prefs.edit().putString(KEY_ACTIVE_PROFILE, nextActive.id).apply()
        _progress.value = buildProgress(updatedList, nextActive, current.language)
        return true
    }

    fun isOnboardingComplete(): Boolean =
        prefs.getBoolean(KEY_ONBOARDING_DONE, false)

    /**
     * First launch: language + child age (creates first profile). Marks onboarding done.
     */
    fun completeFirstLaunch(language: AppLanguage, age: Int, avatar: ProfileAvatar = ProfileAvatar.BEAR) {
        val clampedAge = age.coerceIn(2, 6)
        val name = avatar.displayName.get(language)
        val profile = ChildProfile(
            id = "child_1",
            name = name,
            age = clampedAge,
            avatar = avatar
        )
        saveProfiles(listOf(profile))
        prefs.edit()
            .putString(KEY_ACTIVE_PROFILE, profile.id)
            .putString(KEY_LANGUAGE, language.code)
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .apply()
        _progress.value = buildProgress(listOf(profile), profile, language)
    }

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
        _progress.value = _progress.value.copy(language = language)
    }

    fun recordPluginComplete(pluginId: String, sticker: StickerId, starsEarned: Int) {
        val current = _progress.value
        val prefix = "p_${current.activeProfile.id}_"
        val newStickers = current.unlockedStickers + sticker
        val newCompleted = current.completedPlugins + pluginId
        val newTotalStars = current.totalStars + starsEarned

        prefs.edit()
            .putStringSet("${prefix}stickers", newStickers.map { it.name }.toSet())
            .putStringSet("${prefix}plugins", newCompleted)
            .putInt("${prefix}stars", newTotalStars)
            .apply()

        _progress.value = current.copy(
            unlockedStickers = newStickers,
            totalStars = newTotalStars,
            completedPlugins = newCompleted
        )
    }

    companion object {
        private const val PREFS_NAME = "tv_kids_edu_progress_v2"
        private const val KEY_PROFILES_LIST = "family_profiles"
        private const val KEY_ACTIVE_PROFILE = "active_profile_id"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_ONBOARDING_DONE = "onboarding_complete"
    }
}
