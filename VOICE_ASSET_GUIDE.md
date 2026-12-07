# Offline Qwen3-TTS Voice Asset Guide (`app/src/main/res/raw/`)

**[简体中文](VOICE_ASSET_GUIDE.zh-CN.md)**

`KidsAudioManager` uses a **3-tier offline speech pipeline**:
- **Tier 1 (Bundled `Qwen3-TTS-12Hz-1.7B` `res/raw/` MP3s via `MediaPlayer`)**: All **864 bilingual (`zh` + `en`) cues (1,728 MP3s)** across Home, all 4 Island Hubs, 78+ level card titles, Family Profiles, all 10 Interactive Theater Engines, JSON packs, and the 12-sticker Treasure Chest are pre-synthesized offline with open-source **Qwen3-TTS-12Hz-1.7B** (`ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`, Apache-2.0) in the gentle **`Serena` (苏瑶)** voice (`scripts/voices/serena_suyao_ref.wav`), statically registered in [`VoiceRawResources.kt`](app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt), and played via a reusable `MediaPlayer` (`openRawResourceFd`) with zero long-clip truncation and zero cache eviction. See [`docs/ENGINE_VOICE_LINES.md`](docs/ENGINE_VOICE_LINES.md) for the complete 864-key catalog.
- **Tier 2 (On-demand Piper ONNX packs via `PiperSherpaSpeaker`)**: Unbundled dynamic prompts from external `/sdcard/.../content/` JSON packs use downloadable `tts_zh_v1.zip` / `tts_en_v1.zip` models (`assets/tts/voice_packs.json`; see [`docs/EMBEDDED_TTS.md`](docs/EMBEDDED_TTS.md)).
- **Tier 3 (System `TextToSpeech` fallback)**: Used automatically for additional languages or when dynamic packs are not yet downloaded (`QUEUE_FLUSH`).

## 1. Local Voice Generation (`llama.cpp` + `.models/`)

Prerequisites on macOS:

```bash
brew install llama.cpp ffmpeg
```

Generate or incrementally update all 1,728 voice MP3s + 3 instrument samples:

```bash
./scripts/generate_voice_raw.sh                      # Incremental / crash-safe resume (default: --backend qwen3)
./scripts/generate_voice_raw.sh --force              # Force full regeneration of all 1,728 MP3s
python3 scripts/generate_piper_voice_raw.py --sync-registry-only  # Sync cached MP3s & regenerate VoiceRawResources.kt / docs
```

### `.models/` Directory Layout (Git-Ignored)

- `.models/Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf` (`1.7 GB`) & `.models/mmproj-Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf` (`426 MB`): Local GGUF weights discovered automatically before falling back to `-hf ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`.
- `.models/qwen3_serena_utt_cache/`: Content-addressed `(lang, clean_text)` MP3 cache (deduplicating 1,728 target files into 1,702 unique utterances and flushing every 12 clips).
- `.models/qwen3_raw_cache.json`: Per-`rawKey` digest index for instant incremental runs.
- Hardware acceleration: Automatically enables **Apple Silicon Metal GPU (`-ngl 99`)** + persistent `llama-server` Unix-socket workers in macOS Terminal, with automatic fallback to Apple Accelerate `BLAS` / `llama-tts` in restricted environments. Optional legacy backends remain available via `--backend kokoro` or `--backend piper`.

## 2. Resource Naming: `<lang>_<rawKey>.mp3`

| Example `rawKey` | Chinese file (`zh`) | English file (`en`) | Module |
|------------------|---------------------|---------------------|--------|
| `home_welcome` | `zh_home_welcome.mp3` | `en_home_welcome.mp3` | Global & Home Stage |
| `color_hub_welcome` | `zh_color_hub_welcome.mp3` | `en_color_hub_welcome.mp3` | Color Island Hub |
| `peek_ears_intro` | `zh_peek_ears_intro.mp3` | `en_peek_ears_intro.mp3` | `PEEK_PAIR` Engine |
| `sound_window_intro` | `zh_sound_window_intro.mp3` | `en_sound_window_intro.mp3` | `SOUND_WINDOW` Engine |
| `stall_78_intro` | `zh_stall_78_intro.mp3` | `en_stall_78_intro.mp3` | `COUNT_STOP` Engine |
| `sticker_rainbow_basket` | `zh_sticker_rainbow_basket.mp3` | `en_sticker_rainbow_basket.mp3` | Treasure Chest Stickers |

## 3. Music Island Samples (`res/raw/`, language-independent)

| File | Use |
|------|-----|
| `instrument_drum.mp3` | Drum preview |
| `instrument_piano.mp3` | Piano preview |
| `instrument_bell.mp3` | Bell preview |

## 4. Encoding Profile
- Synthesized at `24 kHz` with **Qwen3-TTS-12Hz-1.7B** (`Serena` reference voice), loudness-normalized via `ffmpeg` (`loudnorm=I=-16:TP=-1.5:LRA=11`) with `70 ms` tail silence padding (`apad=pad_dur=0.07`), mono `48 kbps` MP3 (~`33 MB` total across 1,731 `res/raw/` files).
