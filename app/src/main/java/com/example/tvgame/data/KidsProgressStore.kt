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
        titleText = LocalizedText("彩虹小果篮", "Rainbow Basket", "にじのバスケット", "무지개 과일바구니", "Cesta Arcoíris", "Panier Arc-en-ciel", "彩虹小果籃", "Giỏ Quả Cầu Vồng", "Cesta Arco-Íris"),
        islandNameText = LocalizedText("颜色岛", "Color Island", "いろの島", "색깔 섬", "Isla Color", "Île Couleurs", "顏色島", "Đảo Màu Sắc", "Ilha das Cores"),
        unlockHintText = LocalizedText("通关颜色岛解锁", "Finish Color Island", "いろの島で解放", "색깔 섬 완료", "Completa Isla Color", "Finis Île Couleurs", "通關顏色島解鎖", "Hoàn thành Đảo Màu Sắc", "Complete a Ilha das Cores"),
        voiceLineText = LocalizedText(
            "哇！获得彩虹小果篮贴纸啦！红黄蓝绿紫，水果真香甜！",
            "Yay! You got the Rainbow Basket sticker! Colorful fruits are so yummy!",
            "やったね！にじのバスケットシールだよ！くだものはおいしいね！",
            "와! 무지개 과일바구니 스티커예요! 알록달록 과일이 정말 맛있어요!",
            "¡Bien! ¡Ganaste la pegatina Cesta Arcoíris!",
            "Super ! Tu as gagné l'autocollant Panier Arc-en-ciel !",
            "哇！獲得彩虹小果籃貼紙啦！紅黃藍綠紫，水果真香甜！",
            "Hoan hô! Bé nhận được nhãn dán Giỏ Quả Cầu Vồng rồi!",
            "Eba! Você ganhou a figurinha Cesta Arco-Íris!"
        )
    ),
    MAGIC_CAULDRON(
        titleText = LocalizedText("魔法颜料锅", "Magic Color Pot", "まほうのなべ", "마법 물감 솥", "Caldero Mágico", "Chaudron Magique", "魔法顏料鍋", "Nồi Pha Màu", "Caldeirão Mágico"),
        islandNameText = LocalizedText("颜料魔法锅", "Magic Color Pot", "まほうのなべ", "마법 물감 솥", "Caldero Mágico", "Chaudron Magique", "顏料魔法鍋", "Nồi Pha Màu", "Caldeirão Mágico"),
        unlockHintText = LocalizedText("通关颜料魔法锅解锁", "Finish Magic Color Pot", "まほうのなべで解放", "마법 물감 솥 완료", "Completa Caldero", "Finis le Chaudron", "通關顏料魔法鍋解鎖", "Hoàn thành Nồi Pha Màu", "Complete o Caldeirão"),
        voiceLineText = LocalizedText(
            "咕嘟咕嘟！获得魔法颜料锅贴纸啦！混色魔法真神奇！",
            "Bubble bubble! You unlocked the Magic Color Pot sticker!",
            "ぐつぐつ！まほうのなべシールをゲットしたよ！",
            "보글보글! 마법 물감 솥 스티커를 받았어요!",
            "¡Glup glup! ¡Ganaste la pegatina Caldero Mágico!",
            "Glouglou ! Tu as gagné l'autocollant Chaudron Magique !",
            "咕嘟咕嘟！獲得魔法顏料鍋貼紙啦！混色魔法真神奇！",
            "Ùng ục! Bé nhận được nhãn dán Nồi Pha Màu kỳ diệu rồi!",
            "Borbulhando! Você ganhou a figurinha Caldeirão Mágico!"
        )
    ),
    FLUFFY_SHEEP(
        titleText = LocalizedText("咩咩小绵羊", "Fluffy Sheep", "ふわふわひつじ", "복슬복슬 양", "Oveja Esponjosa", "Mouton Doux", "咩咩小綿羊", "Cừu Bông Xù", "Ovelhinha Fofa"),
        islandNameText = LocalizedText("数字岛", "Number Island", "かずの島", "숫자 섬", "Isla Números", "Île Nombres", "數字島", "Đảo Số Đếm", "Ilha dos Números"),
        unlockHintText = LocalizedText("通关数字岛解锁", "Finish Number Island", "かずの島で解放", "숫자 섬 완료", "Completa Números", "Finis Île Nombres", "通關數字島解鎖", "Hoàn thành Đảo Số Đếm", "Complete a Ilha dos Números"),
        voiceLineText = LocalizedText(
            "咩咩咩！获得小绵羊贴纸啦！一二三四五，数数真开心！",
            "Baa baa! You got the Fluffy Sheep sticker! Counting is so much fun!",
            "メェメェ！ふわふわひつじシールだよ！かぞえるのたのしいね！",
            "메에! 복슬복슬 양 스티커를 받았어요! 숫자 세기 정말 재밌어요!",
            "¡Beee! ¡Ganaste la pegatina Oveja Esponjosa!",
            "Bêê ! Tu as gagné l'autocollant Mouton Doux !",
            "咩咩咩！獲得小綿羊貼紙啦！一二三四五，數數真開心！",
            "Be be! Bé nhận được nhãn dán Cừu Bông Xù đáng yêu rồi!",
            "Méé! Você ganhou a figurinha Ovelhinha Fofa!"
        )
    ),
    BEAR_TRIO(
        titleText = LocalizedText("套娃熊宝宝", "Bear Trio", "くまさんトリオ", "곰돌이 삼형제", "Trío de Osos", "Trio d'Ours", "套娃熊寶寶", "Ba Anh Em Gấu", "Trio de Ursinhos"),
        islandNameText = LocalizedText("逻辑岛", "Logic Island", "パズルの島", "논리 섬", "Isla Lógica", "Île Logique", "邏輯島", "Đảo Tư Duy", "Ilha da Lógica"),
        unlockHintText = LocalizedText("通关逻辑岛解锁", "Finish Logic Island", "パズルの島で解放", "논리 섬 완료", "Completa Lógica", "Finis Île Logique", "通關邏輯島解鎖", "Hoàn thành Đảo Tư Duy", "Complete a Ilha da Lógica"),
        voiceLineText = LocalizedText(
            "哇！获得套娃熊宝宝贴纸啦！大中小排好队，你真聪明！",
            "Hooray! You got the Bear Trio sticker! Big, medium, and small!",
            "やった！くまさんトリオのシールだよ！じょうずにならんだね！",
            "우와! 곰돌이 삼형제 스티커예요! 크기대로 정말 잘 줄 세웠어요!",
            "¡Genial! ¡Ganaste la pegatina Trío de Osos!",
            "Bravo ! Tu as gagné l'autocollant Trio d'Ours !",
            "哇！獲得套娃熊寶寶貼紙啦！大中小排好隊，你真聰明！",
            "Tuyệt quá! Bé nhận được nhãn dán Ba Anh Em Gấu rồi!",
            "Viva! Você ganhou a figurinha Trio de Ursinhos!"
        )
    ),
    MUSIC_DRUM(
        titleText = LocalizedText("叮咚小鼓手", "Happy Drum", "たのしい太鼓", "신나는 북", "Tambor Feliz", "Tambour Joyeux", "叮咚小鼓手", "Trống Nhỏ Vui Nhộn", "Tambor Feliz"),
        islandNameText = LocalizedText("音乐岛", "Music Island", "おんがくの島", "음악 섬", "Isla Música", "Île Musique", "音樂島", "Đảo Âm Nhạc", "Ilha da Música"),
        unlockHintText = LocalizedText("通关音乐岛解锁", "Finish Music Island", "おんがくの島で解放", "음악 섬 완료", "Completa Música", "Finis Île Musique", "通關音樂島解鎖", "Hoàn thành Đảo Âm Nhạc", "Complete a Ilha da Música"),
        voiceLineText = LocalizedText(
            "咚咚咚！获得叮咚小鼓手贴纸啦！你的小耳朵真灵敏！",
            "Boom boom! You unlocked the Happy Drum sticker! Great listening!",
            "ドンドンドン！たのしい太鼓シールだよ！よくきけたね！",
            "둥둥둥! 신나는 북 스티커를 받았어요! 귀가 정말 밝아요!",
            "¡Pom pom! ¡Ganaste la pegatina Tambor Feliz!",
            "Boum boum ! Tu as gagné l'autocollant Tambour Joyeux !",
            "咚咚咚！獲得叮咚小鼓手貼紙啦！你的小耳朵真靈敏！",
            "Tùng tùng! Bé nhận được nhãn dán Trống Nhỏ Vui Nhộn rồi!",
            "Tum tum! Você ganhou a figurinha Tambor Feliz!"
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
    val lastDailyDate: String? = null,
    val lastDailyPluginId: String? = null,
    val lastDailyStepsDone: Int = 0,
    val language: AppLanguage = AppLanguage.fromCode(null)
) {
    fun todayLessonPlan(todayDate: String = DailyCurriculum.currentDateKey()): TodayLessonPlan =
        DailyCurriculum.resolveTodayPlan(
            completedPlugins = completedPlugins,
            lastDailyDate = lastDailyDate,
            lastDailyPluginId = lastDailyPluginId,
            lastDailyStepsDone = lastDailyStepsDone,
            todayDate = todayDate
        )
}

/**
 * 家庭多孩子档案 + 独立星星/贴纸进度 + 每日 3 小节连播进度存储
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
        val lastDailyDate = prefs.getString("${prefix}daily_date", null)
        val lastDailyPlugin = prefs.getString("${prefix}daily_plugin", null)
        val lastDailySteps = prefs.getInt("${prefix}daily_steps", 0)
        return KidsProgress(
            profiles = profiles,
            activeProfile = active,
            unlockedStickers = stickers,
            totalStars = totalStars,
            completedPlugins = completed,
            lastDailyDate = lastDailyDate,
            lastDailyPluginId = lastDailyPlugin,
            lastDailyStepsDone = lastDailySteps,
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
            .remove("${prefix}daily_date")
            .remove("${prefix}daily_plugin")
            .remove("${prefix}daily_steps")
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

    /**
     * 记录「每日 3 小节连播包」中的某一小节完成：
     * - 绑定当日 `daily_date` 与 `primaryPluginId`，并将当日已完成节数推进到 `max(existing, completedStepsCount)`；
     * - 同时累计星星、贴纸与小节关卡完成集合，中途退出回首页也可随时断点续学。
     */
    fun recordDailyStepComplete(
        primaryPluginId: String,
        completedStepsCount: Int,
        stepPluginId: String,
        stickersToUnlock: Set<StickerId>,
        starsEarned: Int,
        todayDate: String = DailyCurriculum.currentDateKey()
    ) {
        val current = _progress.value
        val prefix = "p_${current.activeProfile.id}_"
        val newStickers = current.unlockedStickers + stickersToUnlock
        val newCompleted = if (DailyCurriculum.recordsAsCompletedLesson(stepPluginId, primaryPluginId)) {
            current.completedPlugins + stepPluginId
        } else {
            current.completedPlugins
        }
        val newTotalStars = current.totalStars + starsEarned

        val prevStepsForToday = if (current.lastDailyDate == todayDate && current.lastDailyPluginId == primaryPluginId) {
            current.lastDailyStepsDone
        } else {
            0
        }
        val updatedSteps = maxOf(prevStepsForToday, completedStepsCount)

        prefs.edit()
            .putStringSet("${prefix}stickers", newStickers.map { it.name }.toSet())
            .putStringSet("${prefix}plugins", newCompleted)
            .putInt("${prefix}stars", newTotalStars)
            .putString("${prefix}daily_date", todayDate)
            .putString("${prefix}daily_plugin", primaryPluginId)
            .putInt("${prefix}daily_steps", updatedSteps)
            .apply()

        _progress.value = current.copy(
            unlockedStickers = newStickers,
            totalStars = newTotalStars,
            completedPlugins = newCompleted,
            lastDailyDate = todayDate,
            lastDailyPluginId = primaryPluginId,
            lastDailyStepsDone = updatedSteps
        )
    }

    /**
     * 自由选岛单关完成记录（若恰好在分岛完成了今日主课的第 1 节，也自动记入当日进度 1/3）
     */
    fun recordPluginComplete(
        pluginId: String,
        sticker: StickerId,
        starsEarned: Int,
        todayDate: String = DailyCurriculum.currentDateKey()
    ) {
        val current = _progress.value
        val planBefore = current.todayLessonPlan(todayDate)
        val prefix = "p_${current.activeProfile.id}_"
        val newStickers = current.unlockedStickers + sticker
        val newCompleted = current.completedPlugins + pluginId
        val newTotalStars = current.totalStars + starsEarned

        val matchesTodayPrimary = DailyCurriculum.canonicalId(pluginId) == DailyCurriculum.canonicalId(planBefore.todayPluginId)
        val updatedDailyDate: String?
        val updatedDailyPlugin: String?
        val updatedDailySteps: Int

        if (matchesTodayPrimary) {
            updatedDailyDate = todayDate
            updatedDailyPlugin = planBefore.todayPluginId
            val prev = if (current.lastDailyDate == todayDate) current.lastDailyStepsDone else 0
            updatedDailySteps = maxOf(prev, 1)
        } else {
            updatedDailyDate = current.lastDailyDate
            updatedDailyPlugin = current.lastDailyPluginId
            updatedDailySteps = current.lastDailyStepsDone
        }

        val editor = prefs.edit()
            .putStringSet("${prefix}stickers", newStickers.map { it.name }.toSet())
            .putStringSet("${prefix}plugins", newCompleted)
            .putInt("${prefix}stars", newTotalStars)
        if (updatedDailyDate != null && updatedDailyPlugin != null) {
            editor.putString("${prefix}daily_date", updatedDailyDate)
            editor.putString("${prefix}daily_plugin", updatedDailyPlugin)
            editor.putInt("${prefix}daily_steps", updatedDailySteps)
        }
        editor.apply()

        _progress.value = current.copy(
            unlockedStickers = newStickers,
            totalStars = newTotalStars,
            completedPlugins = newCompleted,
            lastDailyDate = updatedDailyDate,
            lastDailyPluginId = updatedDailyPlugin,
            lastDailyStepsDone = updatedDailySteps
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
