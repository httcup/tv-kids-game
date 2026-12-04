package com.example.tvgame.game

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.tvgame.plugin.ExternalColorPackRegistrar
import com.example.tvgame.plugin.ExternalGamePlugin
import com.example.tvgame.plugin.GamePluginRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * 使用仓库根目录 [content_pack_example] 模拟外置加题：扫描 packs/、加载章节题、注册选关。
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ExternalContentExamplePackTest {

    private lateinit var context: Context
    private lateinit var contentRoot: File
    private var installedExample = false

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        contentRoot = ExternalContentStorage.contentRoot(context)
        wipeContentRoot(contentRoot)
        installExamplePack(contentRoot)
        installedExample = true
    }

    @After
    fun tearDown() {
        if (installedExample) {
            wipeContentRoot(contentRoot)
        }
    }

    @Test
    fun discoverableManifest_listsExamplePackUnderPacks() {
        val manifests = ExternalContentStorage.listDiscoverableManifests(context)
        val names = manifests.map { it.name }.toSet()
        assertTrue("应发现 packs/summer_pack_manifest.json", names.contains("summer_pack_manifest.json"))
        manifests.forEach { f ->
            assertTrue(
                "发现列表不应包含内置同名覆盖包: ${f.name}",
                f.name !in GameContentIds.ALL_BUILTIN_MANIFESTS
            )
        }
    }

    @Test
    fun parseMeta_exampleManifest_hasExpectedPluginId() {
        val manifestFile = File(contentRoot, "packs/summer_pack_manifest.json")
        val meta = ExternalColorPackRegistrar.parseExternalGamePluginMeta(
            manifestRelativePath = "packs/summer_pack_manifest.json",
            manifestJson = manifestFile.readText()
        )
        requireNotNull(meta)
        assertEquals("ext_summer_colors_example", meta.pluginId)
        assertEquals(ExternalGameType.COLOR_MATCH, meta.gameType)
        assertEquals("color", meta.categoryId)
        assertEquals("packs/summer_pack_manifest.json", meta.manifestRelativePath)
    }

    @Test
    fun loadPack_exampleManifest_loadsExternalSampleQuestion() {
        val pack = ColorMatchJsonLoader.loadPack(context, "packs/summer_pack_manifest.json")
        assertEquals("summer_pack_example", pack.packId)
        assertEquals(1, pack.chapters.size)
        assertTrue(pack.chapters[0].title.zh.contains("示例"))
        val questions = pack.allQuestions
        assertEquals(1, questions.size)
        assertTrue(
            questions[0].spokenPrompt?.zh?.contains("外置") == true ||
                questions[0].promptText?.zh?.contains("外置") == true
        )
        assertTrue(
            ExternalContentStorage.hasExternal(context, "color_match/packs/summer_example/ch01.json")
        )
    }

    @Test
    fun registerDiscoveredPacks_registersExamplePlugin() {
        val before = GamePluginRegistry.getPlugin("ext_summer_colors_example")
        GamePluginRegistry.registerExternalContentPacks(context)
        val plugin = GamePluginRegistry.getPlugin("ext_summer_colors_example")
        assertNotNull("冷启动扫描应注册示例外置卡", plugin)
        assertTrue(plugin is ExternalGamePlugin)
        assertEquals("color", plugin!!.categoryId)
        val colorPlugins = GamePluginRegistry.getPluginsByCategory("color")
        assertTrue(colorPlugins.any { it.id == "ext_summer_colors_example" })
        if (before == null) {
            // 测试进程内重复注册无副作用
            GamePluginRegistry.registerExternalContentPacks(context)
            assertNotNull(GamePluginRegistry.getPlugin("ext_summer_colors_example"))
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
