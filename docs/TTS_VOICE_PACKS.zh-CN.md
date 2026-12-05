# 可选语音包（不进主 APK）

**[English](TTS_VOICE_PACKS.md)**

可以。**主包不带 Piper 模型**，只在 Wi‑Fi 下按需下载。

语音本身是 **Piper**（`zh_CN-huayan-medium` ONNX）。**sherpa-onnx** 只是 Android 上跑这个 ONNX 的 JNI 引擎（含 espeak-ng 注音）——Piper 官方没有适合 TV minSdk 21 的 AAR。

## 主 APK 里有什么

- 游戏本体 + 各语言 **`res/raw` 短配音**（欢迎语、岛屿、鼓励等）
- **`assets/tts/voice_packs.json`**：清单（语言、版本、下载地址、SHA-256），**不含**大模型文件

## 设备上的位置

```text
/sdcard/Android/data/com.example.tvgame/files/tts/zh/v1/
  model.onnx
  tokens.txt
  espeak-ng-data/
  .installed
```

实现类：`TtsVoicePackDownloader`、`TtsVoicePackStorage`。

## 维护者发语音包

1. 用 Piper **medium** 模型（中文已发：`zh_CN-huayan-medium`）。  
2. zip 根目录直接是 `model.onnx`、`tokens.txt`、`espeak-ng-data/`（**保留子目录**，不要拍平）。  
3. 上传到 GitHub Release（与游戏 APK 分开的 tag，例如 `tts-packs-v1`）。  
4. 在 `voice_packs.json` 填 `downloadUrl`（**国内可访问的加速站 / CDN 优先**）、`downloadUrls`（GitHub 源站作备选）、`sizeBytes`、`sha256`、`dataDir: espeak-ng-data`。镜像文件必须同 SHA-256。需要时 **version +1**。  
5. 仅改 zip 地址时不必重发游戏包；**改了 catalog** 需要新发一版 APK。

详细步骤见 [TTS_VOICE_PACKS.md](TTS_VOICE_PACKS.md)。

## 运行时逻辑

- 有 **`res/raw`** → 固定句继续用 MP3（不依赖下载）。  
- 需要读 **动态文案** 且已下载语音包 → `KidsAudioManager` 用 **sherpa-onnx Piper**（`PiperSherpaSpeaker`）合成；没下载则系统 TTS。  
- 简体中文优先下 `gh-proxy.com` 加速站，失败再试 EdgeOne 镜像和 GitHub 源站；SHA-256 必须一致。其它语言仍为空 → 不提示下载。电视仍连不上时，用电脑 `adb push` 到 `files/tts/zh/v1/`。

## 权限

已声明 `INTERNET`，**仅用于可选语音包下载**。
