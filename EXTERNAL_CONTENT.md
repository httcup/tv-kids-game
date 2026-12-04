# External question packs (no APK reinstall)

**[简体中文](EXTERNAL_CONTENT.zh-CN.md)**

Every built-in mini-game reads its **manifest** from the app's **private external storage**. Paths match those under `assets/`: **if a file exists on disk, it wins**; otherwise the APK bundled copy is used. After changing files, restart the app — no reinstall.

## Folder

```text
Android/data/com.example.tvgame/files/content/
```

Created on cold start via `mkdirs()`. On TV, use adb, a file manager (if it can reach app data), or your own delivery pipeline.

## Mode 1: Replace built-in level questions (no new level card)

Put a manifest with the **same filename** as built-in at the `content/` root, plus any referenced files:

| Game | Same-name files (`content/` root) | `gameType` |
|------|-----------------------------------|------------|
| Color match levels 1 / 2, fruit detective | `color_match_level1_manifest.json`, etc. + `color_match/...` | `color_match` |
| Counting sheep | `number_sheep_count_manifest.json` | `number_count` |
| More or less | `number_compare_more_manifest.json` | `number_compare` |
| Bear size ordering | `logic_bear_sort_manifest.json` | `logic_bear_sort` |
| Color cauldron | `color_mix_cauldron_manifest.json` | `color_mix` |
| Instrument listening | `music_instrument_quiz_manifest.json` | `music_listen` |

Copy the tree from `app/src/main/assets/` (including `color_match/`), edit questions, then **force-stop and reopen** the app (no APK reinstall).

### adb example (emulator / authorized TV)

```bash
adb shell mkdir -p /sdcard/Android/data/com.example.tvgame/files/content/color_match/level1
adb push app/src/main/assets/color_match/items_fruits.json \
  /sdcard/Android/data/com.example.tvgame/files/content/color_match/items_fruits.json
adb push app/src/main/assets/color_match_level1_manifest.json \
  /sdcard/Android/data/com.example.tvgame/files/content/color_match_level1_manifest.json
# push your edited ch01.json, etc.
```

## Mode 2: New level-select card (external pack)

Place a new `*_manifest.json` under `content/packs/` with a **`plugin`** block (same shape as chapter metadata; see below).

On startup, `GamePluginRegistry.registerExternalContentPacks` scans and registers; **only one registration per `plugin.id`**.

### Example `content/packs/summer_pack_manifest.json`

```json
{
  "version": 1,
  "packId": "summer_pack",
  "itemsAsset": "color_match/items_fruits.json",
  "plugin": {
    "id": "ext_summer_colors",
    "categoryId": "color",
    "ageMin": 3,
    "ageMax": 5,
    "title": { "zh": "夏日加题", "en": "Summer pack" },
    "subtitle": { "zh": "外置题库", "en": "External" },
    "levelTitle": { "zh": "颜色岛 · 夏日加题", "en": "Color Island · Summer" }
  },
  "chapters": [
    {
      "id": "ch01",
      "title": { "zh": "第一章", "en": "Chapter 1" },
      "questionsAsset": "color_match/packs/summer/ch01.json"
    }
  ]
}
```

`ch01.json` matches built-in chapter files (`questions` array). `itemsAsset` / `questionsAsset` paths are relative to the **`content/` root**.

Template in repo: [`content_pack_example/summer_pack_manifest.json`](content_pack_example/summer_pack_manifest.json).

### Validate the example pack

| Method | Command |
|--------|---------|
| Automated (recommended) | `./gradlew :app:testDebugUnitTest --tests com.example.tvgame.game.ExternalContentExamplePackTest` |
| On a connected device | `./scripts/push_example_content_pack.sh`, force-stop app, open Color island — look for the example summer card |

The unit test installs `content_pack_example/` into a fake external dir and checks scanning, `parseMeta`, `ColorMatchJsonLoader.loadPack`, and `registerExternalContentPacks`.

## Limits

- External packs can only use existing game types (color match, count, compare, sort, mix, listen) — not new interactions.
- Mix option ids: `orange` / `green` / `purple` only. Listen: `DRUM` / `PIANO` / `BELL` only. Sort `initialOrder`: `LARGE` / `MEDIUM` / `SMALL` only.
- After editing external files, **restart the app** (no hot reload yet).

## Code entry points

- [`ExternalContentStorage.kt`](app/src/main/java/com/example/tvgame/game/ExternalContentStorage.kt)
- [`ColorMatchJsonLoader.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchJsonLoader.kt) · [`ExternalColorPackRegistrar.kt`](app/src/main/java/com/example/tvgame/plugin/ExternalColorPackRegistrar.kt)
