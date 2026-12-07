# 离线 Qwen3-TTS 配音生成与资源命名指南

**[English](VOICE_ASSET_GUIDE.md)**（`app/src/main/res/raw/`）

`KidsAudioManager` 采用**三级离线语音架构**：
- **第 1 级（APK 内置全量预生成 · `MediaPlayer` 零截断直出）**：采用开源 **Qwen3-TTS-12Hz-1.7B**（[`ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`](https://huggingface.co/ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF)，Apache-2.0）与官方温柔姐姐参考声线 **苏瑶（`Serena`）**（`scripts/voices/serena_suyao_ref.wav`），离线预合成全应用 **864 组中/英双语词条（共 1,728 条 MP3 + 3 条乐器采样 = 1,731 个 `res/raw` 文件）**，静态注册于 [`VoiceRawResources.kt`](app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt)，由单实例复用 `MediaPlayer`（`openRawResourceFd`）直接流式解码播放，彻底消除长句截断与缓存溢出回退。完整 864 组台词表见 [`docs/ENGINE_VOICE_LINES.md`](docs/ENGINE_VOICE_LINES.md)。
- **第 2 级（外置动态题包 Piper ONNX 离线合成）**：电视外置 `/sdcard/.../content/` 自定义 JSON 新题干可按需使用 `PiperSherpaSpeaker` 离线合成（见 [`docs/EMBEDDED_TTS.zh-CN.md`](docs/EMBEDDED_TTS.zh-CN.md) 与 `assets/tts/voice_packs.json`）。
- **第 3 级（系统 `TextToSpeech` 兜底）**：其他扩展语种或未内置外置动态文本自动回退系统 TTS（`QUEUE_FLUSH` 防重叠）。

## 一、本机一键生成与 `.models/` 目录说明

macOS 环境依赖：

```bash
brew install llama.cpp ffmpeg
```

常用生成与同步命令：

```bash
./scripts/generate_voice_raw.sh                      # 默认增量合成 / 断点续跑（自动启用 Metal GPU + 常驻 Unix 套接字并发池）
./scripts/generate_voice_raw.sh --force              # 忽略缓存，强制全量重刷全部 1,728 条双语 MP3
python3 scripts/generate_piper_voice_raw.py --sync-registry-only  # 仅将已缓存语音同步至 res/raw 并刷新 VoiceRawResources.kt 与文档
```

### `.models/` 本地持久化目录（已在 `.gitignore` 忽略）

- `.models/Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf`（`1.7 GB`）与 `.models/mmproj-Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf`（`426 MB`）：本地 GGUF 主干与音频编码/声码器权重；脚本优先自动扫描 `.models/`，缺失时才由 `llama.cpp` 通过 `-hf` 拉取，重启电脑不会丢失。
- `.models/qwen3_serena_utt_cache/`：按 `(语言, 规范化文本)` 去重的内容寻址 MP3 缓存目录（将 1,728 个目标文件去重为 1,702 条唯一语音，每合成 12 条实时刷盘）。
- `.models/qwen3_raw_cache.json`：各 `rawKey` 对应的音色与文本哈希索引，中途随时中断后再次执行 `./scripts/generate_voice_raw.sh` 即可无缝续跑。
- 硬件加速与备选后端：在 macOS 终端下自动启用 **Apple Silicon Metal GPU（`-ngl 99`）** 与常驻 `llama-server` Unix 域套接字并发进程池；在受限沙盒下自动降级至 Apple Accelerate `BLAS` 与 `llama-tts`。如需切换历史轻量模型，仍支持 `--backend kokoro` 或 `--backend piper`。

## 二、资源文件命名规范：`<语言代码>_<rawKey>.mp3`

| 示例 `rawKey` | 中文文件名 (`zh`) | 英文文件名 (`en`) | 所属模块 |
| :--- | :--- | :--- | :--- |
| `home_welcome` | `zh_home_welcome.mp3` | `en_home_welcome.mp3` | 首页剧场欢迎词 |
| `color_hub_welcome` | `zh_color_hub_welcome.mp3` | `en_color_hub_welcome.mp3` | 颜色岛选关欢迎词 |
| `peek_ears_intro` | `zh_peek_ears_intro.mp3` | `en_peek_ears_intro.mp3` | `PEEK_PAIR` 拨草躲猫猫 |
| `sound_window_intro` | `zh_sound_window_intro.mp3` | `en_sound_window_intro.mp3` | `SOUND_WINDOW` 声音木窗 |
| `stall_78_intro` | `zh_stall_78_intro.mp3` | `en_stall_78_intro.mp3` | `COUNT_STOP` 五格果子摊 |
| `sticker_rainbow_basket` | `zh_sticker_rainbow_basket.mp3` | `en_sticker_rainbow_basket.mp3` | 百宝箱贴纸解锁播报 |

## 三、音乐岛乐器采样（`res/raw/`，与语言无关）

| 文件名 | 用途 |
| :--- | :--- |
| `instrument_drum.mp3` | 小鼓试听 |
| `instrument_piano.mp3` | 钢琴试听 |
| `instrument_bell.mp3` | 摇铃试听 |

## 四、音频编码与响度规范
- 采样率 `24 kHz`，统一经 `ffmpeg` 执行广播级响度均衡（`loudnorm=I=-16:TP=-1.5:LRA=11`）与末尾 `70 ms` 防吞字静音留白（`apad=pad_dur=0.07`），编码为单声道 `48 kbps` MP3（全量 1,731 个文件合计约 `33 MB`）。
