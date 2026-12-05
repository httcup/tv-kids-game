# Recorded voice file naming (`app/src/main/res/raw/`)

**[简体中文](VOICE_ASSET_GUIDE.zh-CN.md)**

`KidsAudioManager` uses **dual-track audio**:
- Drop `.mp3` or `.ogg` under `app/src/main/res/raw/` and the game plays them via `SoundPool` with low latency.
- Missing files fall back to multilingual `TextToSpeech` (`QUEUE_FLUSH` to avoid overlap) — fine for development.

For **natural multi-language offline** dynamic speech (not system TTS), see [`docs/EMBEDDED_TTS.md`](docs/EMBEDDED_TTS.md) (Piper + Sherpa-ONNX per `AppLanguage`).

## Naming: `<lang>_<VoiceCue.rawKey>.mp3`

| VoiceCue | Chinese file (`zh`) | English file (`en`) | Suggested line (gentle, slow) |
|----------|---------------------|---------------------|------------------------------|
| `HOME_WELCOME` | `zh_home_welcome.mp3` | `en_home_welcome.mp3` | Welcome to the magic forest! Use left/right to pick an island! |
| `ISLAND_COLOR` | `zh_island_color.mp3` | `en_island_color.mp3` | Color island — match fruits and the magic cauldron |
| `ISLAND_NUMBER` | `zh_island_number.mp3` | `en_island_number.mp3` | Number island — count the sheep on the grass |
| `ISLAND_LOGIC` | `zh_island_logic.mp3` | `en_island_logic.mp3` | Logic island — help bears line up big, medium, small |
| `ISLAND_HOME` | `zh_island_home.mp3` | `en_island_home.mp3` | Sticker home — see collected animal stickers |
| `COLOR_HUB_WELCOME` | `zh_color_hub_welcome.mp3` | `en_color_hub_welcome.mp3` | Welcome to Color island! Match fruits or try the cauldron? |
| `MIX_RED_YELLOW` | `zh_mix_red_yellow.mp3` | `en_mix_red_yellow.mp3` | Bubble bubble! Red and yellow — what color do we get? |
| `MIX_BLUE_YELLOW` | `zh_mix_blue_yellow.mp3` | `en_mix_blue_yellow.mp3` | Bubble bubble! Blue and yellow — what color do we get? |
| `MIX_RED_BLUE` | `zh_mix_red_blue.mp3` | `en_mix_red_blue.mp3` | Bubble bubble! Red and blue — what color do we get? |
| `FEEDBACK_GREAT` | `zh_feedback_great.mp3` | `en_feedback_great.mp3` | Great job! You're so clever! |
| `FEEDBACK_RETRY` | `zh_feedback_retry.mp3` | `en_feedback_retry.mp3` | That's okay — let's try again! |
| `EYE_CARE_SLEEP` | `zh_eye_care_sleep.mp3` | `en_eye_care_sleep.mp3` | The animals are sleepy — let's rest our eyes too! |
| `EXIT_CONFIRM` | `zh_exit_confirm.mp3` | `en_exit_confirm.mp3` | Take a break and leave the magic forest? |

## TTS fallback (no raw file)

- **Rate / pitch**: zh/ja/ko slightly slower (~0.86), pitch slightly lower (~1.04) to sound less robotic.
- **Correct**: random encouragement from `KidsVoicePhrases` — does not read full option names.
- **Wrong**: comfort line, then **re-read the question** (color: `spokenPrompt` + `promptAudioKey`; mix/count/logic/music per screen prompts).
- After adding `zh_feedback_great.mp3` / `zh_feedback_retry.mp3`, SoundPool still wins for praise/retry.

## Music island samples (optional, `res/raw/`, language-independent)

| File | Use |
|------|-----|
| `instrument_drum.ogg` | Drum preview |
| `instrument_piano.ogg` | Piano preview |
| `instrument_bell.ogg` | Bell preview |

Without files, built-in synth sounds play; TTS is **not** used for onomatopoeia.

## Recording tips

- 44.1 kHz, mono, normalize to about **-14 LUFS**; **1.5–4 s** per cue (`SoundPool` is for short clips; longer lines may need `MediaPlayer` later).
