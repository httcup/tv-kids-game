# Level chapters vs content files

**[简体中文](LEVELS_BY_CHAPTER.zh-CN.md)**

## Color island (JSON by chapter)

Shared item dictionary: [`app/src/main/assets/color_match/items_fruits.json`](app/src/main/assets/color_match/items_fruits.json)

| Level plugin | Manifest | Chapter files (`questions` only) |
|--------------|----------|-----------------------------------|
| Level 1 | `color_match_level1_manifest.json` | `level1/ch01.json` (Q1–2) · `ch02` (3–5) · `ch03` (6–8) |
| Level 2 | `color_match_level2_manifest.json` | `level2/ch01` (1–3) · `ch02` (4–6) · `ch03` (7–8) |
| Fruit detective | `color_match_detective_manifest.json` | `detective/ch01` (1–3) · `ch02` (4–6) |

In play, the top bar shows **level name · chapter name**; entering a new chapter plays a short chapter title.

Legacy full-pack files (e.g. `color_match_level1.json`) remain as fallback; prefer editing chapter files + manifest.

Loader: [`ColorMatchJsonLoader.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchJsonLoader.kt) · [`ColorMatchChapters.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchChapters.kt)

### Add a chapter

1. Add `chXX.json` under the right folder (`questions` array).
2. Append to manifest `chapters`: `id`, multilingual `title`, `questionsAsset` path.
3. No Kotlin changes required.

---

## Number island · counting

[`NumberCountScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCountScreen.kt) — `numberChapters`:

| Chapter | Questions | Content |
|---------|-----------|---------|
| 1 | 1–3 | Count 2, 3, 4 sheep |
| 2 | 4–6 | 5, 1, 5 sheep (options up to 6) |
| 3 | 7–10 | Reinforce 3, 4, 2, 5 |

## Number island · compare more

[`NumberCompareScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCompareScreen.kt): `compareRounds` — 8 rounds; you may treat first/second half as two chapters (top bar not split yet).

---

## Logic island

[`LogicSortScreen.kt`](app/src/main/java/com/example/tvgame/game/LogicSortScreen.kt): 6 rounds; `logicChapterTitles` — one chapter title every **2 rounds** (3 chapters).

---

## Color cauldron / music island

Round lists still live in single code lists (`colorMixRounds`, `instrumentCatalog`). To split by chapter, follow the color-island manifest pattern or group with `chapter` comments in those lists.
