# Magic Forest Adventure (Android TV kids education)

**[简体中文](README.zh-CN.md)** · License: [MIT](LICENSE)

A **non-touch Android TV** learning game framework for **ages 3–5**, with a **low-saturation, eye-friendly picture-book look**. It supports **six UI/voice languages**, **plugin-based categories and mini-games**, **dual-track audio (recorded voice first, TTS fallback)**, and a **parent eye-care break** flow.

## Highlights

1. **Six languages** — Simplified Chinese (`zh`), English (`en`), Japanese (`ja`), Korean (`ko`), Spanish (`es`), French (`fr`). Switch from the home screen (top-right), persisted across sessions; UI strings and speech stay in sync.
2. **Plugins & categories** (`plugin/GamePluginRegistry.kt`):
   - **New category**: `GamePluginRegistry.registerCategory(GameCategory(...))` adds hubs such as Music Island without changing home navigation.
   - **New mini-game**: implement `MiniGamePlugin` and `GamePluginRegistry.registerPlugin(...)` to appear on the category level-select screen.
3. **Built-in games + sticker home** (level cards per island):
   - **Color island**: levels 1/2 and “fruit detective” use **3+ chapters** each (manifest + chapter JSON); color cauldron has **6 rounds**.
   - **External color packs** without reinstalling the APK — see [EXTERNAL_CONTENT.md](EXTERNAL_CONTENT.md).
   - Chapter ↔ file mapping: [LEVELS_BY_CHAPTER.md](LEVELS_BY_CHAPTER.md).
   - **Number island**: counting (**10** items), compare-more (**8** rounds).
   - **Logic island**: big/medium/small ordering (**6** rounds).
   - **Music island**: instrument sound quiz (**6** rounds).
   - **Sticker home**: persistent collectible stickers.
4. **3D picture-book visuals** (`ui/components/PictureBook3D.kt`) — warm top-left light, clay shapes, floating islands; see [VISUAL_STYLE_3D.md](VISUAL_STYLE_3D.md).
5. **Dual-track audio** (`audio/KidsAudioManager.kt`) — `SoundPool` for `res/raw/<lang>_<cue>.mp3` when present, else multilingual TTS; see [VOICE_ASSET_GUIDE.md](VOICE_ASSET_GUIDE.md).
6. **Eye-care break** (`game/EyeCareRestScreen.kt`) — after **3** completed levels back on home, a rest screen with a simple parent math challenge before play continues.

## Run the app

1. Open the repo in **Android Studio** and wait for Gradle sync.
2. Start an **Android TV (1080p)** emulator and run the `app` module.
3. On emulator keyboard: **arrow keys** move focus, **Enter** selects, **Esc** goes back.

## Physical TV + AI-generated questions

- Install on a connected TV: `./scripts/install_debug_apk.sh`
- External content: [EXTERNAL_CONTENT.md](EXTERNAL_CONTENT.md)
- **Full agent prompt** (install + parent-driven JSON packs): [docs/AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md](docs/AGENT_TV_INSTALL_AND_QUESTIONS_PROMPT.md)

## Project site (GitHub Pages)

Multilingual static site (including **copy AI prompt** tutorial): [docs/GITHUB_PAGES.md](docs/GITHUB_PAGES.md). When enabled: **https://sliiu.github.io/tv-kids-game/**

## Releases (APK)

Push an annotated tag `v*` (e.g. `v1.1.0`) to trigger [`.github/workflows/release.yml`](.github/workflows/release.yml): unit tests, then **release** + **debug** APKs attached to the GitHub Release.

```bash
git tag -a v1.1.0 -m "v1.1.0"
git push origin v1.1.0
```

`main` pushes run CI tests only ([`ci.yml`](.github/workflows/ci.yml)). Release APKs are minified and signed with the debug keystore for TV sideload (`adb install -r`); for Play Store you would use your own signing config/secrets later.
