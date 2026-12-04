package com.example.tvgame.game

import android.content.Context
import java.io.File

/**
 * 外置内容根目录：[externalFilesDir]/content/
 * 与 assets 使用相同相对路径；外置文件优先，缺失时回退内置 assets。
 */
object ExternalContentStorage {
    const val CONTENT_DIR_NAME = "content"
    const val PACKS_SUBDIR = "packs"

    /** 内置 manifest 仅覆盖题库，不新增选关卡片。 */
    val BUILTIN_MANIFEST_FILES = GameContentIds.ALL_BUILTIN_MANIFESTS

    fun contentRoot(context: Context): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, CONTENT_DIR_NAME).also { it.mkdirs() }
    }

    fun packsRoot(context: Context): File =
        File(contentRoot(context), PACKS_SUBDIR).also { it.mkdirs() }

    fun externalFile(context: Context, relativePath: String): File =
        File(contentRoot(context), relativePath)

    fun hasExternal(context: Context, relativePath: String): Boolean =
        externalFile(context, relativePath).isFile

    /**
     * 读取包内文本：外置优先，否则 assets。
     */
    fun readText(context: Context, relativePath: String): String {
        val ext = externalFile(context, relativePath)
        if (ext.isFile) return ext.readText()
        return context.assets.open(relativePath).bufferedReader().use { it.readText() }
    }

    /**
     * 列举可用于注册新选关的外置 manifest（含 plugin 元数据）。
     */
    fun listDiscoverableManifests(context: Context): List<File> {
        val root = contentRoot(context)
        val found = linkedSetOf<File>()
        root.listFiles { f -> f.isFile && f.name.endsWith("_manifest.json") }
            ?.forEach { f ->
                if (f.name !in BUILTIN_MANIFEST_FILES) found.add(f)
            }
        packsRoot(context).listFiles { f -> f.isFile && f.name.endsWith("_manifest.json") }
            ?.forEach { found.add(it) }
        return found.toList()
    }

    fun absolutePathForDisplay(context: Context): String = contentRoot(context).absolutePath
}
