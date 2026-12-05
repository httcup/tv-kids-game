# 真人配音文件命名表

**[English](VOICE_ASSET_GUIDE.md)**（`app/src/main/res/raw/`）

`KidsAudioManager` 采用**双轨音频架构**：
- 只要把对应语言的 `.mp3` 或 `.ogg` 文件放入 `app/src/main/res/raw/`，游戏会自动用 `SoundPool` 零延迟播放真人配音；
- 若某个文件尚未录制放入，系统会自动回退到对应语言的 `TextToSpeech`（`QUEUE_FLUSH` 防打架），不影响开发调试。

**要更自然、且多语言尽量不依赖电视系统 TTS**：固定句继续用本表 `res/raw`；动态朗读（读题、选项名、外置 JSON）规划见 [`docs/EMBEDDED_TTS.zh-CN.md`](docs/EMBEDDED_TTS.zh-CN.md)（推荐 **Piper + Sherpa-ONNX**，按语言下载或内置模型）。

## 文件命名规范：`<语言代码>_<VoiceCue.rawKey>.mp3`

| VoiceCue 枚举 | 中文文件名 (`zh`) | 英文文件名 (`en`) | 建议台词（温柔慢速） |
| :--- | :--- | :--- | :--- |
| `HOME_WELCOME` | `zh_home_welcome.mp3` | `en_home_welcome.mp3` | 欢迎来到魔法森林！用左右键选一个好玩的小岛吧！ |
| `ISLAND_COLOR` | `zh_island_color.mp3` | `en_island_color.mp3` | 颜色岛，找同色果子和颜料魔法锅 |
| `ISLAND_NUMBER` | `zh_island_number.mp3` | `en_island_number.mp3` | 数字岛，数数草地上有几只小羊 |
| `ISLAND_LOGIC` | `zh_island_logic.mp3` | `en_island_logic.mp3` | 逻辑岛，帮小熊按大中小排排队 |
| `ISLAND_HOME` | `zh_island_home.mp3` | `en_island_home.mp3` | 贴纸家园，看看我收集的小动物贴纸 |
| `COLOR_HUB_WELCOME` | `zh_color_hub_welcome.mp3` | `en_color_hub_welcome.mp3` | 欢迎来到颜色岛！你想玩找同色果子，还是颜料魔法锅呢？ |
| `MIX_RED_YELLOW` | `zh_mix_red_yellow.mp3` | `en_mix_red_yellow.mp3` | 咕嘟咕嘟！红色加上黄色，会变成什么颜色呢？ |
| `MIX_BLUE_YELLOW` | `zh_mix_blue_yellow.mp3` | `en_mix_blue_yellow.mp3` | 咕嘟咕嘟！蓝色加上黄色，会变成什么颜色呢？ |
| `MIX_RED_BLUE` | `zh_mix_red_blue.mp3` | `en_mix_red_blue.mp3` | 咕嘟咕嘟！红色加上蓝色，会变成什么颜色呢？ |
| `FEEDBACK_GREAT` | `zh_feedback_great.mp3` | `en_feedback_great.mp3` | 太棒啦！你真聪明！ |
| `FEEDBACK_RETRY` | `zh_feedback_retry.mp3` | `en_feedback_retry.mp3` | 没关系，我们再试一次吧！ |
| `EYE_CARE_SLEEP` | `zh_eye_care_sleep.mp3` | `en_eye_care_sleep.mp3` | 小动物打哈欠要睡觉啦，我们也休息一下眼睛吧！ |
| `EXIT_CONFIRM` | `zh_exit_confirm.mp3` | `en_exit_confirm.mp3` | 要休息一下退出魔法森林吗？ |

## TTS 回退时的表现（无 raw 文件时）

- **语速/音调**：中文/日韩略慢（约 0.86）、音调略降（约 1.04），减少「机器人感」。
- **答对**：随机播放多句鼓励（见 `KidsVoicePhrases`），不再读选项全名。
- **答错**：先播安抚语，再**自动重读本题**（颜色关读 `spokenPrompt` + `promptAudioKey`；混色关读混色题干；数数关读场景提问；逻辑/音乐关读关卡引导语）。
- 放入真人 `zh_feedback_great.mp3` / `zh_feedback_retry.mp3` 后，鼓励与安抚仍会优先走 SoundPool。

## 音乐岛乐器采样（可选，`res/raw/`，与语言无关）

| 文件名 | 用途 |
| :--- | :--- |
| `instrument_drum.ogg` | 小鼓试听 |
| `instrument_piano.ogg` | 钢琴试听 |
| `instrument_bell.ogg` | 摇铃试听 |

未放入时自动使用内置合成音效；**不会**再用 TTS 读「咚咚咚」等拟声词。

## 录制建议
- 采样率 `44.1kHz`、单声道、音量标准化至 `-14 LUFS`，单条时长建议控制在 **1.5–4 秒** 内（`SoundPool` 适合短音频，超过 10 秒的长独白建议后续用 `MediaPlayer`）。
