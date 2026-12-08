package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.data.StickerId
import com.example.tvgame.i18n.AppLanguage
import com.example.tvgame.plugin.ExternalColorPackRegistrar
import com.example.tvgame.plugin.ExternalGamePlugin
import com.example.tvgame.plugin.GamePluginRegistry
import com.example.tvgame.ui.components.ExternalImageLoader
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 使用仓库根目录 [content_pack_example] 模拟 ADB 外置加题、外置新增整岛与外置自定义图片（`.png` / `.webp`）：
 * 1. 验证外置新增第 10 座完整主题岛「太空岛 (space)」（`content/islands/space_island.json` + 3 套太空关卡 + 6 张外置 `content/images/` 自定义插画 + 64 条外置 `content/audio/` 直读音频）；
 * 2. 验证外置图片解析、路径穿越防护、`BitmapFactory` 下采样解码与无内置枚举纯自定义图片关卡解析；
 * 3. 验证九大内置岛屿 10 套外置扩展课包 + 太空岛 3 套外置课包共 13 套外置课包的扫描、解析与选关聚合。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ExternalContentExamplePackTest {

    private lateinit var context: Context
    private lateinit var contentRoot: File
    private var installedExample = false

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ExternalImageLoader.clearCache()
        GamePluginRegistry.ensureBuiltInRegistered()
        GamePluginRegistry.clearExternalRegistrationsForTest()
        contentRoot = ExternalContentStorage.contentRoot(context)
        wipeContentRoot(contentRoot)
        installExamplePack(contentRoot)
        installedExample = true
    }

    @After
    fun tearDown() {
        ExternalImageLoader.clearCache()
        GamePluginRegistry.clearExternalRegistrationsForTest()
        if (installedExample) {
            wipeContentRoot(contentRoot)
        }
    }

    @Test
    fun discoverableIslandsAndManifests_listsSpaceIslandAndAllThirteenPacks() {
        val islands = ExternalContentStorage.listDiscoverableIslands(context)
        assertEquals(1, islands.size)
        assertEquals("space_island.json", islands.first().name)

        val manifests = ExternalContentStorage.listDiscoverableManifests(context)
        val names = manifests.map { it.name }.toSet()
        assertEquals(13, manifests.size)
        assertTrue(names.contains("summer_pack_manifest.json"))
        assertTrue(names.contains("logic_bear_camp_pack_manifest.json"))
        assertTrue(names.contains("animal_safari_pack_manifest.json"))
        assertTrue(names.contains("vehicle_mission_pack_manifest.json"))
        assertTrue(names.contains("dino_expedition_pack_manifest.json"))
        assertTrue(names.contains("garden_harvest_pack_manifest.json"))
        assertTrue(names.contains("weather_observatory_pack_manifest.json"))
        assertTrue(names.contains("space_rocket_voyage_pack_manifest.json"))
        assertTrue(names.contains("space_sky_station_pack_manifest.json"))
        assertTrue(names.contains("space_planet_explorer_pack_manifest.json"))

        val discoveredCategories = manifests.mapNotNull { file ->
            ExternalColorPackRegistrar.parseExternalGamePluginMeta(
                manifestRelativePath = "packs/${file.name}",
                manifestJson = file.readText()
            )?.categoryId
        }.toSet()
        assertEquals(
            setOf("color", "number", "logic", "animal", "vehicle", "dino", "garden", "weather", "music", "space"),
            discoveredCategories
        )
    }

    @Test
    fun externalCustomImages_resolvesDecodesPngAndWebpAndLoadsPureCustomImagePack() {
        // 1. 测试文件名直写、相对路径、IMG: 前缀与无后缀词干自动匹配 .png / .webp
        val bearPng = ExternalContentStorage.resolveExternalImageFile(context, "space_astronaut_bear.png")
        val saturnWebp = ExternalContentStorage.resolveExternalImageFile(context, "images/space_saturn_rings.webp")
        val roverStem = ExternalContentStorage.resolveExternalImageFile(context, "IMG:space_moon_rover")
        val ufoStem = ExternalContentStorage.resolveExternalImageFile(context, "space_friendly_ufo")
        assertNotNull(bearPng)
        assertNotNull(saturnWebp)
        assertNotNull(roverStem)
        assertNotNull(ufoStem)
        assertEquals("space_moon_rover.webp", roverStem!!.name)
        assertEquals("space_friendly_ufo.png", ufoStem!!.name)

        // 安全边界：禁止 .. 越权访问与不存在的内置枚举名误匹配
        assertNull(ExternalContentStorage.resolveExternalImageFile(context, "../space_island.json"))
        assertNull(ExternalContentStorage.resolveExternalImageFile(context, "ROCKET"))

        // 2. 测试 BitmapFactory 下采样解码与 ImageBitmap 缓存加载（覆盖 PNG 与 WebP）
        for (token in listOf(
            "space_astronaut_bear.png",
            "space_saturn_rings.webp",
            "space_crescent_moon.png",
            "space_moon_rover.webp",
            "space_friendly_ufo.png",
            "space_star_telescope.webp"
        )) {
            val bitmap = ExternalImageLoader.loadImageBitmap(context, token)
            assertNotNull("应成功解码外置透明插画 $token", bitmap)
            assertEquals(256, bitmap!!.width)
            assertEquals(256, bitmap.height)
        }

        // 3. 测试 100% 纯自定义外置图片（无内置枚举名）的关卡加载器
        val explorerPack = GameContentJsonLoader.loadVehicleTownPack(
            context,
            "packs/space_planet_explorer_pack_manifest.json"
        )
        assertEquals("ext_space_planet_explorer_v1", explorerPack.packId)
        assertEquals("space_astronaut_bear.png", explorerPack.intro?.showcaseImage)
        assertEquals("space_saturn_rings.webp", explorerPack.intro?.companionImage)
        assertEquals(5, explorerPack.rounds.size)

        explorerPack.rounds.forEach { round ->
            assertNotNull("每轮题目均应携带外置徽章图片", round.badgeImage)
            assertNotNull(ExternalContentStorage.resolveExternalImageFile(context, round.badgeImage))
            round.options.forEach { opt ->
                assertNotNull("每个选项卡片均应绑定外置自定义图片", opt.imageToken)
                assertNotNull(ExternalContentStorage.resolveExternalImageFile(context, opt.imageToken))
                assertNotNull(ExternalContentStorage.resolveExternalAudioFile(context, "zh_${opt.audioKey}"))
                assertNotNull(ExternalContentStorage.resolveExternalAudioFile(context, "en_${opt.audioKey}"))
            }
        }
    }

    @Test
    fun externalSpaceIsland_registersTenthIslandCategoryThreeCoursesAndExternalMp3Audio() {
        com.example.tvgame.plugin.music.MusicIslandRegistrar.register()
        assertEquals(9, GamePluginRegistry.getCategories().size)
        assertFalse(GamePluginRegistry.getCategories().any { it.id == "space" })

        GamePluginRegistry.registerExternalContentPacks(context)

        val allCategories = GamePluginRegistry.getCategories(language = AppLanguage.ZH)
        assertEquals(10, allCategories.size)
        val spaceCat = GamePluginRegistry.getCategory("space")
        requireNotNull(spaceCat)
        assertTrue(spaceCat.isExternal)
        assertEquals("太空岛", spaceCat.title.zh)
        assertEquals("Space Island", spaceCat.title.en)
        assertEquals("ext_island_space", spaceCat.voiceRawKey)
        assertEquals("ext_space_hub_welcome", spaceCat.hubWelcomeRawKey)

        // 太空岛下聚合了 3 套独立外置关卡（含纯自定义 PNG/WebP 插画的星际宇航员探秘）
        val spaceHubPlugins = GamePluginRegistry.getCuratedHubPlugins("space", childAge = 4)
        assertEquals(3, spaceHubPlugins.size)
        assertEquals(
            setOf("ext_space_rocket_voyage", "ext_space_sky_station", "ext_space_planet_explorer"),
            spaceHubPlugins.map { it.id }.toSet()
        )

        val voyagePack = GameContentJsonLoader.loadVehicleTownPack(
            context,
            "packs/space_rocket_voyage_pack_manifest.json"
        )
        assertEquals(VehicleArtKind.ROCKET, voyagePack.intro?.showcaseArt)
        assertEquals(5, voyagePack.rounds.size)

        val solarPack = GameContentJsonLoader.loadWeatherSeasonsPack(
            context,
            "packs/space_sky_station_pack_manifest.json"
        )
        assertEquals(WeatherArtKind.SUNNY_SUN, solarPack.intro?.showcaseArt)
        assertEquals(5, solarPack.rounds.size)

        // 验证外置 MP3 直读解析：content/audio/ 下存在预合成的苏瑶双语 MP3
        for (rawKey in listOf(
            "ext_island_space",
            "ext_space_hub_welcome",
            "plugin_title_ext_space_rocket_voyage",
            "plugin_title_ext_space_sky_station",
            "plugin_title_ext_space_planet_explorer",
            "ext_space_voyage_intro",
            "space_ext_voyage_q4_prompt",
            "ext_space_solar_intro",
            "space_ext_solar_q4_prompt",
            "ext_space_explorer_intro",
            "ext_space_explorer_reveal",
            "ext_space_exp_q4_prompt",
            "ext_opt_space_saturn_rings",
            "ext_opt_space_astronaut_bear"
        )) {
            val zhFile = ExternalContentStorage.resolveExternalAudioFile(context, "zh_$rawKey")
            val enFile = ExternalContentStorage.resolveExternalAudioFile(context, "en_$rawKey")
            assertNotNull("应命中外置中文音频 zh_$rawKey.mp3", zhFile)
            assertNotNull("应命中外置英文音频 en_$rawKey.mp3", enFile)
            assertTrue(zhFile!!.length() > 500L)
            assertTrue(enFile!!.length() > 500L)
        }
    }

    @Test
    fun parseAndLoad_logicAndFiveEncyclopediaExternalPacks_parseIntroAndSixRoundsEach() {
        val logicPack = GameContentJsonLoader.loadLogicSortPack(context, "packs/logic_bear_camp_pack_manifest.json")
        assertEquals("logic_bear_cabin_external", logicPack.packId)
        assertEquals("ext_logic_cabin_intro_invite", logicPack.intro?.inviteAudioKey)
        assertEquals(6, logicPack.rounds.size)

        val animalPack = GameContentJsonLoader.loadAnimalWorldPack(context, "packs/animal_safari_pack_manifest.json")
        assertEquals(AnimalArtKind.GIRAFFE, animalPack.intro?.showcaseArt)
        assertEquals(6, animalPack.rounds.size)

        val vehiclePack = GameContentJsonLoader.loadVehicleTownPack(context, "packs/vehicle_mission_pack_manifest.json")
        assertEquals(VehicleArtKind.HELICOPTER, vehiclePack.intro?.showcaseArt)
        assertEquals(6, vehiclePack.rounds.size)

        val dinoPack = GameContentJsonLoader.loadDinoWorldPack(context, "packs/dino_expedition_pack_manifest.json")
        assertEquals(DinoArtKind.SPINOSAURUS, dinoPack.intro?.showcaseArt)
        assertEquals(6, dinoPack.rounds.size)

        val gardenPack = GameContentJsonLoader.loadVeggieGardenPack(context, "packs/garden_harvest_pack_manifest.json")
        assertEquals(GardenArtKind.PINEAPPLE, gardenPack.intro?.showcaseArt)
        assertEquals(6, gardenPack.rounds.size)

        val weatherPack = GameContentJsonLoader.loadWeatherSeasonsPack(context, "packs/weather_observatory_pack_manifest.json")
        assertEquals(WeatherArtKind.RAINBOW_BRIDGE, weatherPack.intro?.showcaseArt)
        assertEquals(6, weatherPack.rounds.size)
    }

    @Test
    fun registerDiscoveredPacks_registersExternalPluginsAcrossAllTenIslands() {
        com.example.tvgame.plugin.music.MusicIslandRegistrar.register()
        GamePluginRegistry.registerExternalContentPacks(context)

        val expectedByIsland = mapOf(
            "color" to ("ext_summer_colors_example" to StickerId.RAINBOW_BASKET),
            "number" to ("ext_number_pasture_party" to StickerId.FLUFFY_SHEEP),
            "logic" to ("ext_logic_bear_cabin_party" to StickerId.BEAR_TRIO),
            "animal" to ("ext_animal_safari_ranger" to StickerId.SAFARI_LION),
            "vehicle" to ("ext_vehicle_fleet_dispatch" to StickerId.RESCUE_FIRETRUCK),
            "dino" to ("ext_dino_jurassic_camp" to StickerId.DINO_EXPLORER),
            "garden" to ("ext_garden_harvest_feast" to StickerId.VEGGIE_GARDENER),
            "weather" to ("ext_weather_sky_station" to StickerId.WEATHER_WIZARD),
            "music" to ("ext_music_forest_symphony" to StickerId.MUSIC_DRUM),
            "space" to ("ext_space_planet_explorer" to StickerId.RESCUE_FIRETRUCK)
        )

        expectedByIsland.forEach { (catId, pair) ->
            val (pluginId, sticker) = pair
            val plugin = GamePluginRegistry.getPlugin(pluginId)
            assertNotNull("冷启动扫描应注册 $catId 外置卡 $pluginId", plugin)
            assertTrue(plugin is ExternalGamePlugin)
            assertEquals(catId, plugin!!.categoryId)
            assertEquals(sticker, plugin.rewardSticker)
            assertTrue(
                "选关列表 $catId 应展示外置卡 $pluginId",
                GamePluginRegistry.getCuratedHubPlugins(catId, childAge = 4).any { it.id == pluginId }
            )
        }
    }

    private fun wipeContentRoot(root: File) {
        if (root.exists()) {
            root.deleteRecursively()
        }
        root.mkdirs()
    }

    private fun installExamplePack(root: File) {
        val repoRoot = findRepoRoot()
        val exampleRoot = File(repoRoot, "content_pack_example")
        check(exampleRoot.isDirectory) { "缺少 content_pack_example: ${exampleRoot.absolutePath}" }

        copyRecursivelyInto(exampleRoot, root)

        val packsDir = File(root, ExternalContentStorage.PACKS_SUBDIR).also { it.mkdirs() }
        val manifestSrc = File(exampleRoot, "summer_pack_manifest.json")
        check(manifestSrc.isFile) { "缺少 summer_pack_manifest.json" }
        manifestSrc.copyTo(File(packsDir, "summer_pack_manifest.json"), overwrite = true)
    }

    private fun copyRecursivelyInto(from: File, into: File) {
        from.listFiles()?.forEach { child ->
            if (child.name == "summer_pack_manifest.json") return@forEach
            val dest = File(into, child.name)
            if (child.isDirectory) {
                child.copyRecursively(dest, overwrite = true)
            } else {
                child.copyTo(dest, overwrite = true)
            }
        }
    }

    private fun findRepoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")!!)
        repeat(8) {
            val d = dir ?: return@repeat
            if (File(d, "content_pack_example").isDirectory && File(d, "app").isDirectory) {
                return d
            }
            dir = d.parentFile
        }
        error(
            "无法定位仓库根（需要 content_pack_example/）。请在项目根执行: ./gradlew :app:testDebugUnitTest"
        )
    }
}
