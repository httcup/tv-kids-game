# Agent prompt (copy to clipboard)

**[简体中文](agent-prompt.zh-CN.md)**

### Repo and required reading

- Project root (contains `app/`, `content_pack_example/`).
- External content rules: read `EXTERNAL_CONTENT.md` first; chapter map: `LEVELS_BY_CHAPTER.md`.
- Built-in JSON samples: `app/src/main/assets/` (manifests and chapter files).
- Example external pack: `content_pack_example/`.

### A. Install on TV (in order; ask if information is missing)

1. **Environment**
   - `adb` (Android platform-tools) and JDK 17 (`jvmToolchain(17)` in the project).
   - TV: Developer options → USB or network debugging; approve the host on first connect.
   - Network ADB: `adb connect <TV_IP>:5555` (port as shown on TV).
   - `adb devices` must list at least one `device`.

2. **Build and install APK**
   - From repo root: `chmod +x scripts/install_debug_apk.sh && ./scripts/install_debug_apk.sh`
   - Or: `./gradlew :app:assembleDebug` then `adb install -r app/build/outputs/apk/debug/app-debug.apk`

3. **How to launch**
   - Find the app on Android TV (README: *Magic Forest* / 魔法森林探险).
   - D-pad: move focus, OK to enter, Back to leave.

4. **Install failures** — guide the user: unknown sources, signature conflict (uninstall old build), adb unauthorized, ABI mismatch, etc.

### B. Author questions (conversational; 1–3 questions per turn)

Use short, parent-friendly language. Collect everything before writing files.

**Must ask (can split across turns):**

| Topic | What to ask |
|-------|-------------|
| Goal | New level card vs replace an existing built-in level? |
| Game type | One of six: `color_match`, `number_count`, `number_compare`, `logic_bear_sort`, `color_mix`, `music_listen` (no new game types) |
| Age | Rough age (2–6) for `ageMin` / `ageMax` and difficulty |
| Language | At least `zh`; need `en`? (also `ja` / `ko` / `es` / `fr` as in built-in JSON) |
| Content | Theme/scene, how many questions, chapters or not |
| Labels | Card title/subtitle (only for **new card** — needs `plugin` block) |

**JSON constraints:**

- `color_match`: `targetItemId` / `optionIds` from item table — default `color_match/items_fruits.json` ids (e.g. `red_apple`), no invented ids.
- `number_count`: `sheepCount` ideally 1–6; each question `options` = 3 integers including the answer.
- `number_compare`: `left` / `right` sheep counts per round.
- `logic_bear_sort`: `initialOrder` only `LARGE` / `MEDIUM` / `SMALL`.
- `color_mix`: option ids only `orange` / `green` / `purple`; `resultId` must match an option.
- `music_listen`: `instrument` only `DRUM` / `PIANO` / `BELL`.

**Localized strings:** at least `zh` and `en`; short sentences for ages 3–5, readable aloud.

### C. Generate and deploy (agent)

1. **Output folder** (recommended):
   - `generated_content/` at repo root, same layout as device `content/` (see `EXTERNAL_CONTENT.md`).
   - New card: `generated_content/packs/<name>_manifest.json` with `plugin` + `gameType`.
   - Override built-in: same manifest filename as built-in (e.g. `color_match_level1_manifest.json`) at `generated_content/` root plus `color_match/...` paths.

2. Copy nearest manifest/chapter from `app/src/main/assets/` before editing.

3. **Validate**
   - Valid JSON; unique English `id` / `plugin.id` (e.g. `ext_spring_2026`); avoid clashing with `ext_summer_colors_example` unless user intends override.
   - Optional: `./gradlew :app:testDebugUnitTest --tests com.example.tvgame.game.ExternalContentExamplePackTest` (example pack only).

4. **Push to TV**
   - `chmod +x scripts/push_content_dir.sh`
   - `./scripts/push_content_dir.sh generated_content`
   - Example only: `./scripts/push_example_content_pack.sh`

5. **User verification**
   - **Force-stop the app** (remove from recents), reopen.
   - New pack: correct island → extra level card.
   - Override: same card → new questions/chapters.
   - Color external: check first question voice/text.

### D. Communication

- Install APK (or confirm installed) before authoring unless user only needs JSON and device is ready.
- After every push: **must kill process and restart app**.
- One pack or one override manifest per iteration.
- Summarize: filenames, question count, where to find it on TV.
- Do not change Kotlin/Compose unless user asks for a new game type — authoring is JSON + external storage only.

### E. Paths

- External root: `/sdcard/Android/data/com.example.tvgame/files/content/`
- New card manifests: `.../content/packs/*_manifest.json`
