<div align="center">

<a href="https://sliiu.github.io/tv-kids-game/"><img src=".github/logo-256.png" width="112" alt="Magic Forest Quest"></a>

<br>

# Magic Forest Quest

### A picture-book learning forest on Android TV.

**Remote-only play for ages 2–6.** Six languages, four themed islands,<br>
and new questions from JSON on the device—no APK reinstall every time.

[![Release](https://img.shields.io/github/v/release/sliiu/tv-kids-game?label=release&color=111111)](https://github.com/sliiu/tv-kids-game/releases/latest) [![License](https://img.shields.io/badge/license-MIT-111111)](LICENSE)<br>
![Android TV](https://img.shields.io/badge/Android%20TV-3DDC84?logo=android&logoColor=white) ![API](https://img.shields.io/badge/minSdk-21-111111)

**[Download](https://github.com/sliiu/tv-kids-game/releases/latest)** &nbsp;·&nbsp; **[Site](https://sliiu.github.io/tv-kids-game/)** &nbsp;·&nbsp; **English** · [简体中文](README.zh-CN.md)

</div>

<br>

## Install

Grab the latest **release APK** from [Releases](https://github.com/sliiu/tv-kids-game/releases) (or build debug with `./scripts/install_debug_apk.sh` if you have adb). On a connected TV:

```bash
adb install -r tv-kids-game-v*.apk
```

Open the app from the Android TV launcher (**D-pad** moves focus, **OK** confirms, **Back** exits). External question packs live under `/sdcard/Android/data/com.example.tvgame/files/content/` — see [EXTERNAL_CONTENT.md](EXTERNAL_CONTENT.md).

> **JDK 17** and Android Studio are enough to hack on the project; **API 21+** Android TV / TV boxes are the target.

## Play & extend

Built-in hubs cover **color**, **number**, **logic**, and **music**, plus a **sticker home**. Each island exposes level cards; color levels can be split into chapters via manifest + JSON.

- **Plugins** — register categories and mini-games with [`GamePluginRegistry`](app/src/main/java/com/example/tvgame/plugin/GamePluginRegistry.kt); home navigation stays unchanged.
- **External packs** — drop manifests under `content/packs/` for a **new card**, or replace built-in manifests at the `content/` root to **swap questions only**.
- **Audio** — **1,728** bundled Chinese/English storybook voice cues (**864** bilingual keys + **3** instrument samples in `res/raw/`, played via `MediaPlayer` with zero truncation) pre-generated offline with **Qwen3-TTS-12Hz-1.7B** (`Serena` / 苏瑶 voice, Apache-2.0), plus on-demand TTS fallback for external packs ([VOICE_ASSET_GUIDE.md](VOICE_ASSET_GUIDE.md)).
- **Eye-care break** — after enough levels, a parent gate before play continues.

Picture-book 3D styling is documented in [VISUAL_STYLE_3D.md](VISUAL_STYLE_3D.md); chapter ↔ file mapping in [LEVELS_BY_CHAPTER.md](LEVELS_BY_CHAPTER.md).

To **install on TV and author questions with an AI assistant**, copy the prompt from the [project site](https://sliiu.github.io/tv-kids-game/). It includes the current site language and points the assistant at [`skills/tv-kids-game/SKILL.md`](skills/tv-kids-game/SKILL.md), which installs the latest GitHub Release.

## Develop

Requires **JDK 17** (see `jvmToolchain` in Gradle).

```bash
chmod +x gradlew
./gradlew :app:assembleLiteDebug
./gradlew :app:testLiteDebugUnitTest :app:testFullDebugUnitTest
```

Open the repo in **Android Studio**, run the `app` module on an **Android TV (1080p)** emulator. The **launcher icon** matches the site logo; after editing [`.github/magic-forest-logo.webp`](.github/magic-forest-logo.webp), regenerate assets:

```bash
./scripts/render_app_icon.sh
```

### Regenerating offline storybook voices (`Qwen3-TTS-12Hz-1.7B`)

Bundled `zh_*` / `en_*` voice cues (`app/src/main/res/raw/`), [`VoiceRawResources.kt`](app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt), and [`docs/ENGINE_VOICE_LINES.md`](docs/ENGINE_VOICE_LINES.md) are generated locally via **llama.cpp** (`brew install llama.cpp ffmpeg`) using [`ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`](https://huggingface.co/ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF) (Apache-2.0) and the bundled `Serena` (苏瑶) reference voice (`scripts/voices/serena_suyao_ref.wav`):

```bash
./scripts/generate_voice_raw.sh           # Incremental synthesis (Metal GPU + persistent Unix-socket workers)
./scripts/generate_voice_raw.sh --force   # Force full regeneration of all 1,728 bilingual MP3s
```

Local GGUF weights (`Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf` + `mmproj-Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf`) and incremental utterance caches (`qwen3_serena_utt_cache/` + `qwen3_raw_cache.json`) live under git-ignored `.models/` so runs survive reboots and resume cleanly after interruption. See [VOICE_ASSET_GUIDE.md](VOICE_ASSET_GUIDE.md) for details.

CI on `main` runs unit tests; pushing a **`v*`** tag builds release + debug APKs via [`.github/workflows/release.yml`](.github/workflows/release.yml):

```bash
git tag -a v1.1.0 -m "v1.1.0"
git push origin v1.1.0
```

Release artifacts are minified and signed with the **debug keystore** for sideloading; use your own signing for store distribution.

## Trust & limits

- External JSON can change what children see on TV—only install packs you trust. Scenes follow fixed game types (`color_match`, `number_count`, etc.); arbitrary code execution is not supported.
- After updating external files, **force-stop the app** and reopen (no hot reload yet).
- On very old or low-RAM TV boxes (API 21–27 / ~1 GB), the app may reduce ambient animation and effects automatically ([`TvPerformanceProfile`](app/src/main/java/com/example/tvgame/ui/theme/TvPerformanceProfile.kt)).

## License

[MIT](LICENSE) — Copyright (c) Sliiu Inc.
