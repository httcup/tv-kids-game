<div align="center">

<a href="https://sliiu.github.io/tv-kids-game/"><img src=".github/logo-256.png" width="112" alt="魔法森林探险"></a>

<br>

# 魔法森林探险

### 电视上的绘本风低幼学习应用。

**面向 2–6 岁，纯遥控器操作。** 六语语音、四座主题岛，<br>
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
- **音频** — `res/raw/` 内置 **1,728 条** 离线中英双语绘本配音（**864 组**双语词条 + **3 条**乐器音效，由开源 **Qwen3-TTS-12Hz-1.7B** 苏瑶 `Serena` 温柔姐姐声线合成，通过 `MediaPlayer` 完整零截断播放），外置动态题包与其余语种平滑回退多语言 TTS（[VOICE_ASSET_GUIDE.zh-CN.md](VOICE_ASSET_GUIDE.zh-CN.md)）。
- **护眼休息** — 连续完成若干关后，家长简单验证再继续。

绘本 3D 视觉见 [VISUAL_STYLE_3D.zh-CN.md](VISUAL_STYLE_3D.zh-CN.md)；章节对照 [LEVELS_BY_CHAPTER.zh-CN.md](LEVELS_BY_CHAPTER.zh-CN.md)。

用 **AI 助手装电视并出题**：在 [介绍站](https://sliiu.github.io/tv-kids-game/) 复制提示词。提示词带上当前页面语言，并要求助手按英文 [`skills/tv-kids-game/SKILL.md`](skills/tv-kids-game/SKILL.md) 执行，安装 GitHub 当前最新 Release。

## 开发

需要 **JDK 17**。

```bash
chmod +x gradlew
./gradlew :app:assembleLiteDebug
./gradlew :app:testLiteDebugUnitTest :app:testFullDebugUnitTest
```

用 Android Studio 打开工程，在 **Android TV (1080p)** 模拟器运行 `app`。修改图标源文件 [`.github/magic-forest-logo.webp`](.github/magic-forest-logo.webp) 后可执行 `./scripts/render_app_icon.sh` 重新渲染启动图标。

### 离线双语绘本语音生成（`llama.cpp` + `Qwen3-TTS-12Hz-1.7B`）

全量 `zh_*` / `en_*` 语音资源（`app/src/main/res/raw/`）、静态注册表 [`VoiceRawResources.kt`](app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt) 与完整台词表 [`docs/ENGINE_VOICE_LINES.md`](docs/ENGINE_VOICE_LINES.md) 均通过本机 **llama.cpp**（`brew install llama.cpp ffmpeg`）驱动开源模型 [`ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`](https://huggingface.co/ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF)（Apache-2.0），结合内置 **苏瑶（`Serena`）** 参考音频（`scripts/voices/serena_suyao_ref.wav`）离线生成：

```bash
./scripts/generate_voice_raw.sh           # 增量合成 / 断点续跑（自动启用 Apple Silicon Metal GPU + 常驻 Unix 套接字并发池）
./scripts/generate_voice_raw.sh --force   # 忽略缓存，强制全量重生成全部 1,728 条中英 MP3
```

本地模型权重与增量缓存统一存放在已加入 `.gitignore` 的 `.models/` 目录下（重启系统不会丢失，中断后重新运行自动跳过已合成词条）：

- `.models/Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf`（`1.7 GB` 主干模型）与 `.models/mmproj-Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf`（`426 MB` 音频编码/声码器权重，若缺失会由 `llama.cpp` 自动拉取）
- `.models/qwen3_serena_utt_cache/` 与 `.models/qwen3_raw_cache.json`（按文本去重的内容寻址 MP3 缓存与词条校验摘要，详见 [VOICE_ASSET_GUIDE.zh-CN.md](VOICE_ASSET_GUIDE.zh-CN.md)）

`main` 推送跑 CI；推送 **`v*`** tag 触发 [release 工作流](.github/workflows/release.yml) 并附上 release / debug APK：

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
