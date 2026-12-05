<div align="center">

<a href="https://sliiu.github.io/tv-kids-game/"><img src=".github/logo-256.png" width="112" alt="魔法森林探险"></a>

<br>

# 魔法森林探险

### 电视上的绘本风低幼学习应用。

**面向 3–5 岁，纯遥控器操作。** 六语语音、四座主题岛，<br>
题目可用 JSON 外置到电视，不必每次重装 APK。

[![Release](https://img.shields.io/github/v/release/sliiu/tv-kids-game?label=release&color=111111)](https://github.com/sliiu/tv-kids-game/releases/latest) [![License](https://img.shields.io/badge/license-MIT-111111)](LICENSE)<br>
![Android TV](https://img.shields.io/badge/Android%20TV-3DDC84?logo=android&logoColor=white) ![API](https://img.shields.io/badge/minSdk-21-111111)

**[下载](https://github.com/sliiu/tv-kids-game/releases/latest)** &nbsp;·&nbsp; **[介绍站](https://sliiu.github.io/tv-kids-game/)** &nbsp;·&nbsp; [English](README.md) · **简体中文**

</div>

<br>

## 安装

在 [Releases](https://github.com/sliiu/tv-kids-game/releases/latest) 下载最新 **release APK**，或开发者在已连接设备上执行 `./scripts/install_debug_apk.sh`。侧载示例：

```bash
adb install -r tv-kids-game-v*.apk
```

在 Android TV 应用列表中打开（**方向键**移动焦点，**确认**进入，**返回**退出）。外置题库目录：`/sdcard/Android/data/com.example.tvgame/files/content/`，详见 [EXTERNAL_CONTENT.zh-CN.md](EXTERNAL_CONTENT.zh-CN.md)。

> 开发需 **JDK 17** 与 Android Studio；面向 **API 21+** 的 Android TV / 盒子。

## 玩法与扩展

内置 **颜色 / 数字 / 逻辑 / 音乐** 四座岛与 **贴纸家园**；颜色关可按 manifest + 章 JSON 拆题。

- **插件** — 通过 [`GamePluginRegistry`](app/src/main/java/com/example/tvgame/plugin/GamePluginRegistry.kt) 注册分类与小游戏，无需改首页导航。
- **外置包** — `content/packs/` 下放新 manifest **增加选关卡**；在 `content/` 根目录放与内置同名 manifest **只换题**。
- **音频** — 优先 `res/raw/` 真人配音，缺失则多语言 TTS（[VOICE_ASSET_GUIDE.zh-CN.md](VOICE_ASSET_GUIDE.zh-CN.md)）。
- **护眼休息** — 连续完成若干关后，家长简单验证再继续。

绘本 3D 视觉见 [VISUAL_STYLE_3D.zh-CN.md](VISUAL_STYLE_3D.zh-CN.md)；章节对照 [LEVELS_BY_CHAPTER.zh-CN.md](LEVELS_BY_CHAPTER.zh-CN.md)。

用 **AI 助手装电视并出题**：在 [介绍站](https://sliiu.github.io/tv-kids-game/) 复制提示词。它会要求助手按 [`skills/tv-kids-game/SKILL.zh-CN.md`](skills/tv-kids-game/SKILL.zh-CN.md) 执行（[English](skills/tv-kids-game/SKILL.md)）。

## 开发

需要 **JDK 17**。

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

用 Android Studio 打开工程，在 **Android TV (1080p)** 模拟器运行 `app`。`main` 推送跑 CI；推送 **`v*`** tag 触发 [release 工作流](.github/workflows/release.yml) 并附上 release / debug APK：

```bash
git tag -a v1.1.0 -m "v1.1.0"
git push origin v1.1.0
```

Release 包为混淆后 **debug 签名**，便于 adb 侧载；上架商店请配置正式签名。

## 说明与限制

- 外置 JSON 会改变电视上的题目内容，请仅安装可信包；玩法类型固定，不能通过 JSON 执行任意代码。
- 修改外置文件后须 **完全退出应用再进入**（暂无热更新）。
- 极老旧或低内存电视（API 21–27 / 约 1 GB）会自动降低部分动效（[`TvPerformanceProfile`](app/src/main/java/com/example/tvgame/ui/theme/TvPerformanceProfile.kt)）。

## 许可证

[MIT](LICENSE) — Copyright (c) Sliiu Inc.
