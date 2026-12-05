# Optional TTS voice packs (outside the main APK)

**[简体中文](TTS_VOICE_PACKS.zh-CN.md)**

The main **tv-kids-game** APK ships:

- Game + `res/raw` short MP3 cues (welcome, islands, feedback, …)
- A catalog only: `app/src/main/assets/tts/voice_packs.json` (**no** Piper ONNX inside the APK)

Natural **dynamic** speech uses **Piper** ONNX voices (same files as rhasspy/piper). On Android TV we load them with **sherpa-onnx** (JNI + espeak-ng G2P); there is no official Piper Android AAR for minSdk 21. The voice is still Piper — sherpa is only the runtime.

## Layout on device

After download:

```text
/sdcard/Android/data/com.example.tvgame/files/tts/<languageCode>/v<version>/
  model.onnx
  tokens.txt
  espeak-ng-data/     # Piper G2P (required for huayan and most Piper voices)
  .installed          # contains version number
```

Code: `TtsVoicePackStorage`, `TtsVoicePackDownloader`.

## Publishing a pack (maintainers)

1. Pick a Piper **medium** voice for that language (see [EMBEDDED_TTS.md](EMBEDDED_TTS.md)).
2. Create a zip whose **root** is the pack (no wrapping folder). Keep `espeak-ng-data/` as a **subdirectory**:
   - `model.onnx`
   - `tokens.txt`
   - `espeak-ng-data/…` (Piper phonemizer; required for `zh_CN-huayan-medium`)
   Set catalog `dataDir` to `espeak-ng-data`.
3. Compute SHA-256 of the zip:
   ```bash
   shasum -a 256 tts_zh_v1.zip
   ```
4. Upload to **GitHub Release** (separate from the game APK), e.g. tag `tts-packs-v1` with asset `tts_zh_v1.zip`.
5. Edit `voice_packs.json` for that `languageCode`:
   - `downloadUrl` — first HTTPS URL the TV tries (**China-reachable CDN / accelerator first**)
   - `downloadUrls` — extra mirrors (GitHub origin last). Same zip; SHA-256 still checked.
   - `sizeBytes` — file size (for progress UI)
   - `sha256` — lowercase hex (required for CDN mirrors)
   - bump `version` when you replace the zip (old dirs ignored)
6. Ship a **new game APK** only when the catalog changes (URLs/version), not when you add zips alone.

## App behaviour

| Situation | Speech for fixed cues | Speech for dynamic text |
|-----------|------------------------|-------------------------|
| No pack, has `res/raw` | MP3 | System TTS (or silent if no engine) |
| Pack downloaded | MP3 | Piper via sherpa-onnx (`PiperSherpaSpeaker`) |

`TtsVoicePackDownloader.needsDownload(language)` is true when a URL is set and files are missing. Chinese tries `gh-proxy.com` first, then an EdgeOne mirror, then GitHub; SHA-256 must match.

## TV UX (to implement)

- When user switches language and `needsDownload` → simple full-screen: “正在下载语音包…” with D-pad OK / cancel.
- No download URL yet → skip silently; `res/raw` + system TTS only.

## Permissions

`INTERNET` is required **only** for optional voice pack download, not for built-in gameplay.
