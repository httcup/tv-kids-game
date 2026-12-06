# Level chapters vs content files

**[简体中文](LEVELS_BY_CHAPTER.zh-CN.md)**

The course in [`DailyCurriculum.kt`](app/src/main/java/com/example/tvgame/data/DailyCurriculum.kt) is one lesson a day. Home leads with today's lesson. Later lessons stay playable; opening one asks for a second OK.

| Lesson | Unit | Goal | Pack |
|--------|------|------|------|
| 1–2 | Color | Red, yellow | `color_daily_red` · `color_daily_yellow` |
| 3 | Color | Red & yellow review | `color_review_red_yellow` |
| 4–6 | Color | Blue, green, orange | `color_daily_blue` · `green` · `orange` |
| 7 | Color | Red + yellow = orange | Magic color pot |
| 8 | Color | Five-color review | Fruit detective |
| 9–11 | Number | 1, 2, 3 | `number_daily_1` · `_2` · `_3` |
| 12 | Number | Review 1–3 | `number_review_1_3` |
| 13–14 | Number | 4, 5 | `number_daily_4` · `_5` |
| 15 | Number | More or less | Compare |
| 16–18 | Size | Big / medium-small / line up | Bear sort rounds 1–2, 3–4, 5–6 |

## Color island (JSON by chapter)

Shared item dictionary: [`app/src/main/assets/color_match/items_fruits.json`](app/src/main/assets/color_match/items_fruits.json)

| Level plugin | Manifest | Chapter files (`questions` only) |
|--------------|----------|-----------------------------------|
| Level 1 | `color_match_level1_manifest.json` | `level1/ch01.json` (meet red: watch×2 + follow×2) · `ch02` (meet yellow: watch×2 + follow×2) · `ch03` (red/yellow quiz×2) |
| Level 2 | `color_match_level2_manifest.json` | `level2/ch01` (1–3) · `ch02` (4–6) · `ch03` (7–8) |
| Fruit detective | `color_match_detective_manifest.json` | `detective/ch01` (1–3) · `detective/ch02` (4–6) |

In play, the top bar shows **level name · chapter name** alongside a visual **Watch › Follow › Quiz** stage indicator on tutorial packs; entering a new chapter plays a short chapter title.

Legacy full-pack files (e.g. `color_match_level1.json`) remain as fallback; prefer editing chapter files + manifest.

Loader & scaffolding: [`ColorMatchJsonLoader.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchJsonLoader.kt) · [`ColorMatchChapters.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchChapters.kt)

Level 1 follows a Montessori-inspired **Watch → Follow → Quiz** progression with progressive scaffolding fading. Optional `mode` on each question:

| `mode` | Early-childhood stage & screen behavior | Star |
|--------|-----------------------------------------|------|
| `intro` | **Watch**: Beat 1 isolates stimulus (pure clay color disc → full-size hero fruit, zero distractors); Beat 2 contrasts a dimmed non-target (`✕`) beside the full-size spotlighted target (`✓`). Includes `🔊 Watch again` + `Next ▶` | no |
| `practice` | **Follow (2-step fading)**: Beat 1 full guide (distractor dimmed + bouncing `▼ Try Me` pointer & color ring); Beat 2 fading guide (equal brightness + target moved to right with soft color-dot tag to practice D-pad movement) | yes |
| `quiz` (default) | **Quiz (independent recall + rescue)**: 3 unguided choices; wrong picks name the chosen fruit's color first, dim tried wrong cards, and reveal a rescue pointer after 2 misses | yes |

Replay (or a later visit after finishing the level) skips `intro` beats.

### Add a chapter

1. Add `chXX.json` under the right folder (`questions` array).
2. Append to manifest `chapters`: `id`, multilingual `title`, `questionsAsset` path.
3. No Kotlin changes required.

---

## Number island · counting (`number_sheep_count_manifest.json` Watch → Follow → Quiz)

Manifest: [`app/src/main/assets/number_sheep_count_manifest.json`](app/src/main/assets/number_sheep_count_manifest.json) · Scaffolding: [`NumberCountTeach.kt`](app/src/main/java/com/example/tvgame/game/NumberCountTeach.kt) · [`NumberCountScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCountScreen.kt)

Supports optional `mode` (`intro` / `practice` / `quiz`, defaulting to `quiz`):

| Chapter | Questions | Stage & content |
|---------|-----------|-----------------|
| Ch.1 Watch & Count 1–3 | 1–4 | `intro`×2 (one-to-one animated sheep hops `1..N` → cardinality number + dot card, un-scored) · `practice`×2 (Beat 1 2-choice full guide with sheep badges; Beat 2 equal brightness with target on right to train D-pad movement) |
| Ch.2 Count 1–3 Quiz | 5–7 | `quiz`×3 (1, 2, 3 sheep across 3 unguided choices) |
| Ch.3 Count 4–5 | 8–10 | `quiz`×3 (4, 5, 4 sheep; magnitude-aware gentle retry hints + automatic sheep numbering & rescue pointer after 2 misses) |

## Number island · compare more

[`NumberCompareScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCompareScreen.kt): `compareRounds` — 8 rounds; you may treat first/second half as two chapters (top bar not split yet).

---

## Logic island

[`LogicSortScreen.kt`](app/src/main/java/com/example/tvgame/game/LogicSortScreen.kt): 6 rounds; `logicChapterTitles` — one chapter title every **2 rounds** (3 chapters).

---

## Color cauldron / music island

Round lists still live in single code lists (`colorMixRounds`, `instrumentCatalog`). To split by chapter, follow the color-island manifest pattern or group with `chapter` comments in those lists.
