---
name: tv-kids-game
description: Install Magic Forest Quest on Android TV over adb, launch it, and author/generate/push external islands, question packs, custom 3D clay PNG/WebP illustrations, and companion audio (asking the user whether to use on-device TTS, cloud TTS APIs/Edge-TTS, their own recordings/downloaded audio, or local Qwen3-TTS/system TTS) without rebuilding the APK.
metadata:
  requires:
    bins: ["adb", "curl"]
---

# Magic Forest Quest — TV Install & External Content Generation

Android TV, Tablet & Phone 3D clay picture-book early-learning app (`com.example.tvgame`, ages 2–6). Two tracks: **A. Install + launch**, then **ask** whether to customize content; **B. External hot-expansion** (new islands, level packs, custom 3D clay `PNG`/`WebP` images, and companion audio) without rebuilding the APK.

Repo: https://github.com/sliiu/tv-kids-game · Site: https://forest.sliiu.app/

## Hard rules

1. Install the **current GitHub latest Release APK** resolved at run time from `releases/latest` — **always detect the TV's actual supported CPU ABIs (`ro.product.cpu.abilist`, fallback `ro.product.cpu.abi`) BEFORE choosing an APK**. Many 64-bit Smart TVs (Xiaomi, Redmi, Sony, TCL, Hisense) run a **32-bit `armeabi-v7a` Android userspace**, so never guess `arm64-v8a` and never blindly fall back to an arbitrary APK asset. Match `-{flavor}-{abi}.apk` strictly against the device's reported ABI list, and if no per-ABI APK matches (e.g. `x86_64` emulators or older releases), fall back **only** to the matching **universal APK** (`tv-kids-game-v*.apk` for `lite`, or `tv-kids-game-v*-full-universal.apk` for `full`). Use `lite` by default (~25–26 MiB, auto-downloads Serena packs over Wi‑Fi), or `full` if the TV has no internet access and wants all 2,967 MP3s bundled offline. Never hardcode a stale tag or URL, never install `*-debug.apk`, and never compile from source unless download fails or the user asks for a debug build.
2. After `adb install`, **you** launch `com.example.tvgame/.MainActivity` immediately.
3. If starting from Track A (install), **ask** whether to add custom levels, a new external island, or sideload the official Space Island example before writing JSON. (If the user directly asked you to author external packs, images, or audio, proceed straight to Track B.)
4. **NEVER assume the user uses local `Qwen3-TTS` for voice files.** Before generating companion audio for any custom island or pack, **always ask the user which audio method they prefer**:
   - **Option 1 (Zero-MP3 On-Device TTS)**: Push JSON only; TV speaks automatically via offline Piper ONNX / system TTS.
   - **Option 2 (Cloud / Online TTS)**: Free zero-key `edge-tts`, or the user's preferred API/service (OpenAI TTS, ElevenLabs, Aliyun DashScope CosyVoice/Qwen-TTS, Azure, Volcengine, web TTS download).
   - **Option 3 (User's Own Recordings / Existing Audio)**: Parent/child recorded clips (`.m4a`/`.wav`/`.mp3`/`.ogg`) or audio files/URLs provided by the user.
   - **Option 4 (Local Offline TTS)**: Local `Qwen3-TTS-12Hz-1.7B` (`Serena` voice) or macOS `say`.
   Then cooperate with their choice to generate, download, or convert the files and place them at `generated_content/audio/<lang>_<audioKey>.mp3` → `/sdcard/Android/data/com.example.tvgame/files/content/audio/<lang>_<audioKey>.mp3`.
5. External assets only (`JSON` + optional `PNG`/`WebP` + optional audio) — do not edit Kotlin/Compose unless the user explicitly asks for an engine code change.
6. Every external push requires `am force-stop com.example.tvgame` followed by `am start` so cold-start island/pack/audio indexing runs cleanly.
7. Read [`references/EXTERNAL_AUTHORING.md`](references/EXTERNAL_AUTHORING.md), [`EXTERNAL_CONTENT.md`](../../EXTERNAL_CONTENT.md), and [`VOICE_ASSET_GUIDE.md`](../../VOICE_ASSET_GUIDE.md) (plus nearest examples in `content_pack_example/`) before authoring custom packs.

## Constants & Supported Values

| Item | Value |
|------|-------|
| Package & Activity | `com.example.tvgame` / `com.example.tvgame/.MainActivity` |
| Device external root | `/sdcard/Android/data/com.example.tvgame/files/content/` |
| Device external audio dir | `/sdcard/Android/data/com.example.tvgame/files/content/audio/` (supports `.mp3` preferred, `.ogg`, `.wav`, `.m4a`) |
| 9 Built-in `categoryId`s | `color` `number` `logic` `animal` `vehicle` `dino` `garden` `weather` `music` (plus any custom external island `id` such as `space`) |
| 11 `gameType`s | Classic 6: `color_match` `color_mix` `number_count` `number_compare` `logic_bear_sort` `music_listen`<br>3-Act Montessori Discovery 5: `animal_world` `vehicle_town` `dino_world` `veggie_garden` `weather_seasons` |
| 17 `rewardSticker` IDs | `RAINBOW_BASKET` `MAGIC_CAULDRON` `FLUFFY_SHEEP` `BEAR_TRIO` `MUSIC_DRUM` `PEEK_BUNNY` `SHAPE_CARPENTER` `BERRY_HEDGEHOG` `PATTERN_CAPTAIN` `FOREST_DETECTIVE` `RIVER_CAPTAIN` `MAZE_EXPLORER` `SAFARI_LION` `RESCUE_FIRETRUCK` `DINO_EXPLORER` `VEGGIE_GARDENER` `WEATHER_WIZARD` |
| Classic constants | `color_match` fruits: `red_apple` `yellow_banana` `blue_berry` `green_pear` `orange_fruit` `purple_grape` `pink_strawberry` (or custom items in an external `itemsAsset`)<br>`color_mix` results: `orange` `green` `purple` \| `music_listen`: `DRUM` `PIANO` `BELL` \| `logic_bear_sort`: permutation of `LARGE` `MEDIUM` `SMALL` |

If the user or project site already supplied the TV IP, use it directly (`{{TV_IP}}:5555` unless a port is already included).

## A. Install and launch

1. **Prerequisites** — `adb` in `PATH`, computer and TV/device on the same LAN, and **USB debugging + network/wireless debugging** enabled (brand guides: https://forest.sliiu.app/#tutorial). On Android 11+ wireless-only devices: `adb pair IP:PAIR_PORT` (6-digit code), then `adb connect IP:WIRELESS_PORT` (different ports).
2. **Connect & detect TV supported ABIs** — Always read `ro.product.cpu.abilist` first (comma-separated in priority order) with fallback to `ro.product.cpu.abi`, because many Smart TVs have 64-bit hardware but run a 32-bit (`armeabi-v7a`-only) Android OS:
   ```bash
   adb kill-server && adb start-server
   adb connect {{TV_ADB}}
   adb devices -l
   ABILIST=$(adb -s {{TV_ADB}} shell getprop ro.product.cpu.abilist | tr -d '\r ')
   if [ -z "$ABILIST" ]; then
     ABILIST=$(adb -s {{TV_ADB}} shell getprop ro.product.cpu.abi | tr -d '\r ')
   fi
   echo "TV supported ABIs: $ABILIST"
   ```
   (`unauthorized` → tap Allow on TV; `offline` → toggle network debugging.)

   **Release APK Flavor & ABI Matrix** (supported native ABIs: `armeabi-v7a`, `arm64-v8a`, `x86_64`; 32-bit `x86`-only devices are unsupported):

   | Device ABI (`ro.product.cpu.abilist`) | `lite` (Default, Wi‑Fi on-demand voice packs) | `full` (100% offline, all 2,967 Serena MP3s bundled) |
   |---|---|---|
   | Includes `arm64-v8a` (64-bit TV Box / Shield / Android Phone & Tablet / Apple-Silicon emulator) | `tv-kids-game-v*-lite-arm64-v8a.apk` (~26 MiB) | `tv-kids-game-v*-full-arm64-v8a.apk` (~81 MiB) |
   | `armeabi-v7a` only (most 32-bit Smart TVs: Xiaomi / Redmi / Sony / TCL) | `tv-kids-game-v*-lite-armeabi-v7a.apk` (~25 MiB) | `tv-kids-game-v*-full-armeabi-v7a.apk` (fallback `*-full-universal.apk`) |
   | `x86_64` (Intel/AMD Android TV emulator) or unknown ABI | `tv-kids-game-v*.apk` (Lite Universal, ~50 MiB) | `tv-kids-game-v*-full-universal.apk` |
   | `x86` only (no `x86_64` / `armeabi-v7a` / `arm64-v8a`) | **Unsupported** — inform user; do not install mismatched ARM APK | **Unsupported** |

3. **Download latest Release APK matching the TV's ABI (OSS / GitHub direct first, proxy fallback)** — Set `FLAVOR=lite` (default) or `FLAVOR=full` (when the user explicitly requests a 100% offline TV install). Try Aliyun OSS direct and GitHub direct first, and fall back to `edgeone.gh-proxy.com` / `gh-proxy.com` only if both direct endpoints are unreachable:
   ```bash
   FLAVOR=lite   # or "full" for 100% offline all-in-one install
   OSS_JSON_URL="https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/releases/latest/latest.json"
   GH_JSON_URL="https://api.github.com/repos/sliiu/tv-kids-game/releases/latest"
   REL_JSON=$(curl -fsSL --connect-timeout 6 "$OSS_JSON_URL" 2>/dev/null || \
     curl -fsSL --connect-timeout 6 -H "Accept: application/vnd.github+json" "$GH_JSON_URL" 2>/dev/null || \
     curl -fsSL --connect-timeout 8 "https://edgeone.gh-proxy.com/$GH_JSON_URL")
   read -r TAG url <<EOF
   $(printf '%s\n' "$REL_JSON" | python3 -c '
   import json, sys

   abilist = [a.strip() for a in sys.argv[1].split(",") if a.strip()]
   flavor = sys.argv[2].strip().lower()
   supported_abis = {"arm64-v8a", "armeabi-v7a", "x86_64"}

   if abilist and not any(a in supported_abis for a in abilist):
       sys.stderr.write(f"ERROR: Unsupported TV ABI list: {abilist} (requires arm64-v8a, armeabi-v7a, or x86_64)\n")
       sys.exit(2)

   doc = json.load(sys.stdin)
   tag = doc.get("tag_name", "latest")
   assets = [
       a for a in doc.get("assets", [])
       if a["name"].endswith(".apk") and "debug" not in a["name"].lower()
   ]

   def find_exact(suffix):
       return next((a for a in assets if a["name"].endswith(suffix)), None)

   pick = None
   # 1. Strict per-ABI match in device priority order
   for abi in abilist:
       if abi in supported_abis:
           pick = find_exact(f"-{flavor}-{abi}.apk")
           if pick:
               break

   # 2. Safe universal fallback for the requested flavor (never pick a mismatched per-ABI APK!)
   if not pick:
       if flavor == "full":
           pick = find_exact("-full-universal.apk")
       else:
           pick = (
               find_exact("-lite-universal.apk")
               or next((a for a in assets if "-full-" not in a["name"] and "-lite-" not in a["name"]), None)
           )

   if not pick:
       names = [a["name"] for a in assets]
       sys.stderr.write(f"ERROR: No compatible {flavor} APK found for ABIs={abilist}. Assets={names}\n")
       sys.exit(3)

   picked_name = pick["name"]
   sys.stderr.write(f"Selected APK: {picked_name} (TV ABIs: {abilist})\n")
   print(tag, pick["browser_download_url"])
   ' "$ABILIST" "$FLAVOR")
   EOF
   APK_NAME=$(basename "$url")
   OSS_APK="https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/releases/latest/${APK_NAME}"
   GH_APK="https://github.com/sliiu/tv-kids-game/releases/download/${TAG}/${APK_NAME}"
   # OSS / GitHub direct first; proxy fallback only if both direct downloads fail
   curl -fsSL --connect-timeout 8 -L -o /tmp/tv-kids-game.apk "$OSS_APK" || \
     curl -fsSL --connect-timeout 8 -L -o /tmp/tv-kids-game.apk "$GH_APK" || \
     curl -fsSL --connect-timeout 10 -L -o /tmp/tv-kids-game.apk "https://edgeone.gh-proxy.com/${GH_APK}" || \
     curl -fsSL --connect-timeout 10 -L -o /tmp/tv-kids-game.apk "https://gh-proxy.com/${GH_APK}"
   ```
4. **Install & launch (with ABI / upgrade error recovery)**
   ```bash
   adb -s {{TV_ADB}} install -r /tmp/tv-kids-game.apk
   adb -s {{TV_ADB}} shell am start -n com.example.tvgame/.MainActivity
   ```
   - **If `adb install` fails with `INSTALL_FAILED_NO_MATCHING_ABIS`**: Do **not** retry the same file. Re-check `ro.product.cpu.abilist`, download the **universal APK** (`tv-kids-game-v*.apk` for `lite`, `tv-kids-game-v*-full-universal.apk` for `full`), and install that instead.
   - **If `adb install` fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`**: Signature mismatch (e.g. switching from a local custom-signed build). Ask the user before running `adb uninstall com.example.tvgame` because uninstalling clears saved child profiles and progress.
   - **If `adb install` fails with `INSTALL_FAILED_VERSION_DOWNGRADE`**: Use `adb -s {{TV_ADB}} install -r -d /tmp/tv-kids-game.apk` only if the user intentionally wants to downgrade.
   - **Optional offline voice-pack sideload for `lite` APK** (if the TV has slow/no Wi‑Fi): Download `serena-zh-courses-v1.zip`, `serena-en-core-v1.zip`, or `serena-en-courses-v1.zip` from `releases/latest` and push to `/sdcard/Android/data/com.example.tvgame/files/content/downloads/`; the app verifies SHA-256 and installs them offline automatically on launch.
   - **Fallback launch**: `adb -s {{TV_ADB}} shell monkey -p com.example.tvgame -c android.intent.category.LEANBACK_LAUNCHER 1`.

## After install — ask before authoring

Once the app is running, offer concrete customization examples and wait for confirmation:

- *"Sideload the official 10th **Space Island** expansion (6 custom 3D clay artworks + 3 space missions + 64 bilingual MP3s)."*
- *"Add a 5-question **Dino Island** pack for a 4-year-old titled Amber Dino Hunt."*
- *"Create a brand-new **Ocean Island** with custom 3D clay sea-creature illustrations and your choice of voiceover (on-device TTS, cloud TTS, parent recording, or local neural voice)."*

## B. Author & Generate External Assets (4 Hot-Expansion Capabilities)

Before generating files, confirm these essentials with the user in 1 concise turn:

| Decision | What to Confirm |
|----------|-----------------|
| Scope & Target | New external island (`islands/*.json`) + packs, new card on an existing island (`packs/*_manifest.json`), or override a built-in level? |
| Age, Theme & Engine | Child age (`2–6`), theme/question count, and matching `gameType` (among the 11 supported engines) |
| Visuals | Reuse the 148 built-in 3D vector tokens, or generate/import custom `256×256` transparent 3D clay `PNG`/`WebP` images? |
| **Voice / Audio Method** | **Ask explicitly**: ① Zero-MP3 on-device TTS, ② Cloud TTS (`edge-tts` / OpenAI / ElevenLabs / DashScope / Azure / Volcengine), ③ User's own recordings or audio files/URLs, or ④ Local `Qwen3-TTS` (`Serena`) / macOS `say`? |

Stage all generated files locally under `generated_content/` mirroring `/sdcard/Android/data/com.example.tvgame/files/content/`:

```text
generated_content/
├── islands/    # B1: 10th+ whole-island definitions (<id>_island.json)
├── packs/      # B2: New level manifests (ext_<name>_manifest.json)
├── images/     # B3: Custom 256x256 / 512x512 transparent 3D clay PNG/WebP artworks
└── audio/      # B4: Companion <lang>_<audioKey>.mp3 (or .ogg/.wav/.m4a) voice files
```

For full JSON templates and all **148 built-in 3D clay vector art tokens**, consult [`references/EXTERNAL_AUTHORING.md`](references/EXTERNAL_AUTHORING.md).

### B1. External Whole-Island Expansion (`generated_content/islands/<id>_island.json`)

- Adds a 10th+ themed island; Home automatically unlocks `◀ Islands 1/2 ▶` `3×3` D-pad paging when total islands > 9.
- Required fields: `id` (lowercase slug, e.g. `"ocean"`), `order` (`>= 10`), `accentColor` & `depthColor` (`#RRGGBB`), `icon` (either a custom filename in `images/` like `"ocean_submarine.png"` or any built-in art token like `"WHALE"`), `title` (`{zh, en}`), `subtitle` (`{zh, en}`), `voicePrompt` (`{zh, en}`), `voiceAudioKey` (`ext_island_<id>`), `hubWelcomeVoice` (`{zh, en}`), `hubWelcomeAudioKey` (`ext_<id>_hub_welcome`).
- Packs targeting this island set `"plugin": { "categoryId": "<id>", ... }`. You can also inline `"island": { ... }` inside a pack manifest.

### B2. External Course Packs (`generated_content/packs/*_manifest.json`) & Overrides

- **New level card**: Put `ext_<topic>_manifest.json` in `generated_content/packs/` with a `"plugin"` block (`id` starting with `ext_`, `categoryId`, `ageMin`/`ageMax` in `2..6`, `title`, `subtitle`, `levelTitle`, optional `icon`, optional `rewardSticker`).
- **3-Act Montessori Discovery Packs** (`animal_world`, `vehicle_town`, `dino_world`, `veggie_garden`, `weather_seasons`):
  - Structure: 1 `intro` (Act 1 closed invite → OK → reveal) + `rounds[]` (start with 1 guided round `"isGuided": true` with 2 options, followed by 3–5 quiz rounds `"isGuided": false` with 3 options).
  - **Built-in vector mode** (zero images needed): Use `intro.showcaseArt` / `companionArt`, `rounds[].badgeArt`, `options: ["TOKEN_A", "TOKEN_B", ...]`, `correctArt` from the matching enum in [`references/EXTERNAL_AUTHORING.md`](references/EXTERNAL_AUTHORING.md).
  - **Custom image mode**: Use `intro.showcaseImage` / `companionImage`, `rounds[].badgeImage`, `correctId`, and object `options: [{ "id", "image", "label": {zh,en}, "spokenName": {zh,en}, "audioKey" }]`.
- **Replace a built-in level**: Write the exact built-in manifest filename (see `GameContentIds.ALL_BUILTIN_MANIFESTS`) at `generated_content/<builtin_manifest>.json` without a `plugin` block.
- Keep all spoken prompts warm, concrete, and concise for 2–6 year olds (at least `zh` and `en` in every localized object).

### B3. Generating Custom 3D Clay Transparent Artworks (`generated_content/images/`)

When creating a new island or custom objects not covered by built-in tokens:

1. Generate `256×256` or `512×512` **RGBA transparent `.png` or `.webp`** files into `generated_content/images/<slug>.png` (the app safely decodes `<= 512px` bitmaps into a `16 MB LruCache`).
2. Match the **Magic Forest 3D clay picture-book aesthetic**: chunky rounded matte clay / soft vinyl toy miniature, warm upper-left (`10:30`) key lighting, centered single object with ~10% safe padding, clean transparent alpha background (`alpha == 0` at corners; strip solid backgrounds with `rembg` / Pillow if needed), and zero baked-in text.
3. Reference the filename directly in JSON (`"icon": "my_icon.png"`, `"showcaseImage": "my_hero.png"`, `"image": "my_item.webp"`, or `color_match` `"items": [{ "image": "my_fruit.png", ... }]`).

### B4. Preparing & Placing Companion Audio (Consult User First → Stage in `generated_content/audio/`)

#### 3-Tier Runtime Playback Priority
1. **Priority 1 — External root override**: `/sdcard/Android/data/com.example.tvgame/files/content/audio/<lang>_<audioKey>.mp3` (indexed in an `O(1)` in-memory `HashMap`, highest priority — hot-overrides any built-in or pack cue without rebuilding the APK).
2. **Priority 2 — On-demand Serena packs & bundled `res/raw/`**: `content/audio/packs/<packId>/` (Lite Wi-Fi packs) and bundled `res/raw/` (580 Tier-0 starter cues in Lite, or all 2,967 Serena cues in Full).
3. **Priority 3 — Zero-MP3 dynamic fallback**: On-device Piper ONNX offline TTS or system Android `TextToSpeech` speaking the JSON localized text fields.

#### Naming & Placement Rules
- **Local staging path**: `generated_content/audio/<lang>_<audioKey>.mp3` (also supports `.ogg`, `.wav`, `.m4a` when `.mp3` transcoding is unavailable; `.mp3` `24 kHz` mono `48 kbps` `-16 LUFS` + `70 ms` tail pad is preferred).
- **Target TV path**: `/sdcard/Android/data/com.example.tvgame/files/content/audio/<lang>_<audioKey>.mp3`.
- **Key format**: `^[a-z][a-z0-9_]*$`, producing `zh_<audioKey>.mp3` and `en_<audioKey>.mp3`:
  - `islands/*.json`: `voiceAudioKey` (default `ext_island_<id>`) & `hubWelcomeAudioKey` (default `ext_<id>_hub_welcome`)
  - `packs/*_manifest.json`: Auto-derived `plugin_title_<plugin.id>` (`plugin.title`), `intro.inviteAudioKey` / `revealAudioKey` / `step1AudioKey` / `step2AudioKey`, `rounds[].promptAudioKey`, custom `rounds[].options[].audioKey`, and `questions[].promptAudioKey` / `items[].audioKey`.
  - Example layout (`content/audio/`): `zh_ext_island_space.mp3`, `en_ext_island_space.mp3`, `zh_ext_space_hub_welcome.mp3`, `zh_plugin_title_ext_space_planet_explorer.mp3`, `zh_ext_space_planet_q1_prompt.mp3`, `zh_ext_space_item_astronaut.mp3`.
- **Inspect / export checklist first**:
  ```bash
  python3 scripts/generate_external_audio.py generated_content --dry-run --export-plan /tmp/audio_plan.json
  ```

#### Execute the User's Chosen Audio Method

1. **If User Chooses Option 1 — Zero-MP3 On-Device TTS (Fastest)**:
   - Skip `generated_content/audio/`. Ensure all JSON localized text fields (`voicePrompt`, `hubWelcomeVoice`, `inviteVoice`, `revealVoice`, `spokenPrompt`, `spokenName`, `spokenLabel`) are populated; `KidsAudioManager` speaks them offline via on-device **Piper ONNX** or system `TextToSpeech`.

2. **If User Chooses Option 2 — Cloud / Online TTS (`edge-tts` or Any Cloud API)**:
   - **Free zero-key Edge-TTS**:
     ```bash
     pip install edge-tts
     python3 scripts/generate_external_audio.py generated_content --backend edge \
       --zh-voice zh-CN-XiaoxiaoNeural --en-voice en-US-AnaNeural
     ```
   - **OpenAI / ElevenLabs / Aliyun DashScope / Azure / Volcengine / Custom API**:
     Call the user's chosen API/SDK for each entry in `/tmp/audio_plan.json` (or hook via `--backend cmd --cmd-template '...'` which passes `$TVGAME_TTS_LANG`, `$TVGAME_TTS_KEY`, `$TVGAME_TTS_TEXT`, `$TVGAME_TTS_OUT`), normalize via `ffmpeg` (`-af "loudnorm=I=-16:TP=-1.5:LRA=11,apad=pad_dur=0.07" -ac 1 -ar 24000 -c:a libmp3lame -b:a 48k`), and save directly to `generated_content/audio/<lang>_<audioKey>.mp3`.

3. **If User Chooses Option 3 — User's Own Recordings or Pre-Downloaded Audio Files / URLs**:
   - Share the spoken lines from `/tmp/audio_plan.json` if they want to record parent/child voice clips, or download any audio URLs they provide into a folder (or JSON map `{ "zh_<key>": "/path/to/clip.m4a" }`).
   - Run the import & normalization pipeline to rename/convert and place every file into `generated_content/audio/<lang>_<audioKey>.mp3`:
     ```bash
     python3 scripts/generate_external_audio.py generated_content \
       --backend import --import-src /path/to/user_audio_dir_or_map.json
     ```

4. **If User Chooses Option 4 — Local Offline Synthesis (`Qwen3-TTS` Serena Voice or macOS `say`)**:
   - **Local `Qwen3-TTS-12Hz-1.7B` (`Serena` / 苏瑶 voice)**:
     ```bash
     brew install llama.cpp ffmpeg
     python3 scripts/generate_external_audio.py generated_content --backend qwen3
     ```
   - **Fast macOS `say` system voice (no model weights needed)**:
     ```bash
     python3 scripts/generate_external_audio.py generated_content --backend say
     ```

## C. Deploy & Verify on TV

1. **Push `generated_content/` (JSON + `images/` + `audio/`) to the designated TV folder and restart**:
   ```bash
   export ANDROID_SERIAL={{TV_ADB}}
   ./scripts/push_content_dir.sh generated_content
   adb -s {{TV_ADB}} shell am force-stop com.example.tvgame
   adb -s {{TV_ADB}} shell am start -n com.example.tvgame/.MainActivity
   ```
   *(Direct `adb` without helper script: `adb -s {{TV_ADB}} shell mkdir -p /sdcard/Android/data/com.example.tvgame/files/content/audio && adb -s {{TV_ADB}} push generated_content/. /sdcard/Android/data/com.example.tvgame/files/content/` then force-stop and start.)*
2. **Or sideload the official Space Island + 13 example packs in one command**:
   ```bash
   export ANDROID_SERIAL={{TV_ADB}}
   ./scripts/push_example_content_pack.sh --space --restart   # Space Island + 6 images + 3 packs + 64 MP3s
   ./scripts/push_example_content_pack.sh --restart           # All 13 example packs across all 10 islands
   ./scripts/push_example_content_pack.sh --clean             # Remove external content and restore 9 built-in islands
   ```
3. Tell the user exactly where to find the new content (e.g. press Right on the Home `3×3` grid to page to `◀ Islands 2/2 ▶` for a new island, or open the target island hub for a new level card).

## TTS / Voice Troubleshooting

| Symptom on TV | Cause | Fix |
|---------------|-------|-----|
| Focus **beep** works, core welcome works, but course/English voices use robotic TTS or are missing on `Lite` APK | `Lite` bundles 580 Tier-0 starter MP3s; the 3 extended Serena packs (`serena_zh_courses`, `serena_en_core`, `serena_en_courses`) haven't been downloaded yet | Open **Parent Center → 🔊 Offline Voice Packs** on TV to download over Wi‑Fi (OSS + GitHub dual-CDN racing), or install the `Full` Release APK (`*-full-*.apk`) |
| Focus **beep** works, no voice at all | Outdated APK (`≤ v1.2.1` stripped raw MP3s) | Sideload current `releases/latest` APK, then `force-stop` and relaunch |
| No beep and no voice | TV media volume (`STREAM_MUSIC`) muted | Raise TV media volume |
| Custom external JSON pack is silent on a TV with no system TTS | Neither companion `content/audio/<lang>_<key>.mp3` nor on-device Piper pack is present | Prepare & push companion audio into `content/audio/` using the user's preferred method (Section B4) or download the language pack in Parent Center |

### Developer Built-In `res/raw/` Regeneration (only when building APK from source)

```bash
./scripts/generate_voice_raw.sh                     # Incremental bilingual synthesis + VoiceRawResources.kt
python3 scripts/split_serena_voice_packs.py         # Shard 580 Tier-0 cues & 3 Lite on-demand ZIP packs
```

## Start

Connect to `{{TV_ADB}}`, install the **current** `releases/latest` APK matching the TV's ABI, launch `com.example.tvgame/.MainActivity`, and ask how they want to customize islands, levels, and companion audio.
