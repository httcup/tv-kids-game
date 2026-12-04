# 魔法森林探险（Android TV 低幼教育游戏）

**[English](README.md)** · 许可证：[MIT](LICENSE)

面向 **3–5 岁儿童** 的非触屏 Android TV 教育游戏框架，采用**低饱和护眼绘本风**，支持 **6 种常用语言**、**插件化扩展新游戏/新类别**、**双轨音频（真人配音优先 + TTS 自动回退）**与**家长护眼休息模式**。

## 核心特性

1. **多语言支持（6 种常用语言）**：支持简体中文 (`zh`)、English (`en`)、日本語 (`ja`)、한국어 (`ko`)、Español (`es`)、Français (`fr`)，首页右上角遥控器一键切换并持久化保存，自动同步 UI 文案与语音播报语种。
2. **插件化架构 & 可扩展类别（`plugin/GamePluginRegistry.kt`）**：
   - **新增类别**：调用 `GamePluginRegistry.registerCategory(GameCategory(...))` 即可在首页横向扩展“音乐岛”、“自然动物岛”、“拼音字母岛”等新分类。
   - **新增小游戏插件**：实现 `MiniGamePlugin` 接口并调用 `GamePluginRegistry.registerPlugin(...)`，无需修改首页和导航代码即可自动接入对应类别选关页。
3. **内置小游戏 + 贴纸家园**（进各岛可见选关卡片）：
   - 颜色岛：第 1/2 关与果子侦探均按 **3+ 章** 拆题（manifest + 章 JSON）；魔法锅 6 轮。
   - 外置颜色题库（**不重装 APK**，见 [EXTERNAL_CONTENT.md](EXTERNAL_CONTENT.md)）。
   - 章节与内置文件对照见 [LEVELS_BY_CHAPTER.md](LEVELS_BY_CHAPTER.md)。
   - 数字岛：数数有几只（**10 题**）、比一比谁更多（**8 轮**）。
   - 逻辑岛：大中小排队（**6 轮**）。
   - 音乐岛：听音辨乐器（**6 轮**）。
   - 贴纸家园：持久化收集互动贴纸。
4. **3D 绘本视觉（`ui/components/PictureBook3D.kt`）**：统一左上暖光、粘土圆体、浮岛台座与纸面高光，详见 [VISUAL_STYLE_3D.md](VISUAL_STYLE_3D.md)。
5. **双轨音频管理（`audio/KidsAudioManager.kt`）**：优先用 `SoundPool` 播放 `res/raw/<lang>_<cue>.mp3` 真人配音，缺失时自动平滑回退多语言 TTS（详见 [VOICE_ASSET_GUIDE.md](VOICE_ASSET_GUIDE.md)）。
6. **家长护眼休息模式（`game/EyeCareRestScreen.kt`）**：累计完成 3 个关卡返回首页时自动进入星空小熊睡觉界面，需家长完成简单算式验证方可解锁继续游玩。

## 如何运行

1. 用 **Android Studio** 打开本仓库，等待 Gradle 同步完成。
2. 启动 **Android TV (1080p)** 模拟器并运行 `app`。
3. 使用键盘 **方向键** 移动焦点、**Enter** 确认、**Esc** 返回。

## 真机电视 + AI 出题

- 安装到已连接电视：`./scripts/install_debug_apk.sh`
- 外置题库说明：[EXTERNAL_CONTENT.md](EXTERNAL_CONTENT.md)
- **给 Agent 的完整提示词**（安装 + 引导家长描述并生成 JSON）：[docs/AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md](docs/AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md)

## 项目介绍站（GitHub Pages）

多语言静态页（含 **复制 AI 提示词** 教程）：见 [docs/GITHUB_PAGES.md](docs/GITHUB_PAGES.md)。启用后访问 **https://sliiu.github.io/tv-kids-game/**

## 版本发布（APK）

推送附注 tag `v*`（如 `v1.1.0`）会触发 [`.github/workflows/release.yml`](.github/workflows/release.yml)：跑单元测试后，在 GitHub Release 附上 **release**（混淆缩资源）与 **debug** APK。

```bash
git tag -a v1.1.0 -m "v1.1.0"
git push origin v1.1.0
```

推 `main` 仅跑测试（[`ci.yml`](.github/workflows/ci.yml)）。Release 包用 debug 证书签名，便于电视 adb 侧载；上架商店需自行配置正式签名。
