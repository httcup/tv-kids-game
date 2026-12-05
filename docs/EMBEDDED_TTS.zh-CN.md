# 自然听感的多语言离线语音

**[English](EMBEDDED_TTS.md)**

在低幼 TV 上要 **尽量自然**、又不依赖系统 TTS（小米等盒子常缺语音包），推荐 **两层** 方案，而不是 eSpeak（多语言一个库，但非常机械，不适合儿童）：

```text
第 1 层 — res/raw/<语言>_<key>.mp3   固定话术（音质最好）
第 2 层 — Piper + Sherpa-ONNX       动态文案，按 AppLanguage 选模型
第 3 层 — 系统 TextToSpeech         仅兜底
```

## 为什么选 Piper

- **自然度**：离线里接近「能接受的朗读」，适合读题、选项名、JSON 题干。  
- **多语言**：没有「一个模型通吃九语」；每种语言一个 **medium** 级 ONNX 模型（约 20–50 MB/语言）。  
- **Android TV**：Sherpa-ONNX 支持 API 21+，与当前 `minSdk = 21` 一致。

固定欢迎语、岛屿介绍、鼓励语：优先 **真人或 Piper 预生成进 res/raw**，比运行时合成更稳、更好听。

## 和 `AppLanguage` 的对应

与代码里九种语言一致：`zh`、`zh_tw`、`en`、`ja`、`ko`、`es`、`fr`、`vi`、`pt`。  
每种语言在运行时加载对应 Piper 模型（或该语言已下载到 `files/tts/` 的模型）。

详细型号示例与体积策略见英文版 [EMBEDDED_TTS.md](EMBEDDED_TTS.md) 表格。

## 包体建议（侧载 APK）

**可以额外下载 TTS，主包不带模型** — 已实现清单与下载器骨架，见 **[TTS_VOICE_PACKS.zh-CN.md](TTS_VOICE_PACKS.zh-CN.md)**。

- **主 APK**：游戏 + `res/raw` + `assets/tts/voice_packs.json`（仅 URL/版本，无 ONNX）。  
- **语音包**：按语言单独 zip，挂 GitHub Release；电视 Wi‑Fi 下载到 `files/tts/`。  
- 九种 Piper 若全塞进 APK 往往 **200 MB+**；按需下载可保持主包约 **2MB 级**（含现有 mp3）。

## 实现顺序（研发）

1. 继续扩 `scripts/generate_voice_raw.sh`（可用 Piper CLI 替代 `say` 生成更自然的 mp3 进仓库）。  
2. 集成 Sherpa-ONNX，在 `KidsAudioManager` 的 `speak` / `speakByKey` 中：**raw → Piper → 系统 TTS**。  
3. 可选：语言首次使用时的「语音包下载」界面（TV 上一句话提示即可）。

## 给用户 / Agent

- **要自然 + 多语言离线**：靠 **Piper 按语言** + **raw 固定句**，不是单一「万能 TTS」。  
- 安装排查仍见 [skills/tv-kids-game/SKILL.zh-CN.md](../skills/tv-kids-game/SKILL.zh-CN.md) 的 TTS 章节。
