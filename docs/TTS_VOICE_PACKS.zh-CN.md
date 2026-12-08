# 离线语音分包与按需下载架构（苏瑶 MP3 分包 + Piper 动态 TTS）

**[English](TTS_VOICE_PACKS.md)**

项目同时支持两套互补的按需离线语音体系，均复用 `TtsRouteSelector` 的 **阿里云 OSS + GitHub Release 前 32KB 双源竞速 + 代理兜底 + SHA-256 原子校验**：

1. **苏瑶（Serena）高清预录制 MP3 分包（`SerenaAudioPackManager`）**：
   - **`lite` 默认轻量变体**：APK 内仅保留 **Tier-0 核心保底包（`580` 条，`11.12 MiB`）**（涵盖三件乐器采样、54 条双语 `VoiceCue`、全部中文 UI/档案/17 张贴纸/216 个关卡标题及各年龄段首日开箱主课），其余 **`2,387` 条（`55.72 MiB`）** 拆为 3 个按需 ZIP 包：
     - `serena_zh_courses`（`serena-zh-courses-v1.zip`）：中文九大岛屿与 120 天螺旋课全集（`945` 条，`25.60 MiB`）
     - `serena_en_core`（`serena-en-core-v1.zip`）：英文首页、岛屿导航、贴纸墙与 216 关卡标题核心包（`497` 条，`8.14 MiB`）
     - `serena_en_courses`（`serena-en-courses-v1.zip`）：英文九大岛屿与 120 天螺旋课全集（`945` 条，`22.28 MiB`）
   - **`full` 全量离线变体**：合并 `app/src/main/res/raw/` 与 `app/src/full/res/raw/`，全部 `2,967` 条 MP3 100% 内置于 APK，`SerenaAudioPackManager` 自动识别 `BundledInFullApk`，零网络请求。
   - **设备落盘与 `O(1)` 索引**：解压至 `files/content/audio/packs/<packId>/`（写入 `.installed`），由 `ExternalContentStorage` 构建内存 `HashMap<String, File>` `O(1)` 索引；家长可在 **家长中心 -> 🔊 离线语音包**（`ParentVoicePacksPanel`）中试听、一键下载或释放空间，也可将离线 ZIP 放入 `files/content/downloads/` 免网秒装。
2. **Piper ONNX 动态合成模型包（`TtsVoicePackDownloader` + `PiperSherpaSpeaker`）**：
   - 用于朗读外置自定义题库中未提供预录 MP3 的任意动态文本（中文 `zh_CN-huayan-medium`、英文 `en_US-lessac-medium`），解压至 `files/tts/<languageCode>/v1/`。

## 一键生成与同步苏瑶 MP3 分包

```bash
# 1. 按规则零重叠切分 2,967 条 MP3 并生成 build/serena_voice_packs/*.zip 与 assets/audio/serena_voice_packs.json
python3 scripts/split_serena_voice_packs.py

# 2. 上传 3 个 ZIP 分包至 GitHub Release 与阿里云 OSS
./scripts/sync_serena_oss.sh
```

## 一键打包与同步 Piper 动态 TTS 模型包

```bash
./scripts/pack_zh_tts.sh
./scripts/pack_en_tts.sh
./scripts/sync_tts_oss.sh
```

## 权限

已声明 `INTERNET` 与 `ACCESS_NETWORK_STATE`，仅用于检测非计费 Wi-Fi / 以太网并执行可选离线语音包竞速下载。
