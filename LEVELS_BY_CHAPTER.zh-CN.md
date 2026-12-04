# 关卡章节与题库文件对照

**[English](LEVELS_BY_CHAPTER.md)**

## 颜色岛（JSON 按章拆分）

公共物品词典：[`app/src/main/assets/color_match/items_fruits.json`](app/src/main/assets/color_match/items_fruits.json)

| 选关插件 | 清单 manifest | 章节文件（仅 `questions`） |
|----------|---------------|---------------------------|
| 第 1 关 | `color_match_level1_manifest.json` | `level1/ch01.json`（题 1–2）· `ch02`（3–5）· `ch03`（6–8） |
| 第 2 关 | `color_match_level2_manifest.json` | `level2/ch01`（1–3）· `ch02`（4–6）· `ch03`（7–8） |
| 果子侦探 | `color_match_detective_manifest.json` | `detective/ch01`（1–3）· `ch02`（4–6） |

游玩时顶栏会显示 **关卡名 · 章节名**；进入新章会简短播报章节标题。

仍保留整包旧文件（如 `color_match_level1.json`）作回退；推荐只改章文件 + manifest。

加载逻辑：[`ColorMatchJsonLoader.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchJsonLoader.kt) · [`ColorMatchChapters.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchChapters.kt)

### 新增一章的步骤

1. 在对应目录新增 `chXX.json`（`questions` 数组）。
2. 在 manifest 的 `chapters` 里追加一条：`id`、`title`（多语言）、`questionsAsset` 路径。
3. 无需改 Kotlin。

---

## 数字岛 · 数数（代码内章节）

[`NumberCountScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCountScreen.kt) 中 `numberChapters`：

| 章 | 题号 | 内容 |
|----|------|------|
| 第一章 | 1–3 | 数 2、3、4 只羊 |
| 第二章 | 4–6 | 5 只、1 只、5 只（选项到 6） |
| 第三章 | 7–10 | 巩固 3、4、2、5 |

## 数字岛 · 比多少

[`NumberCompareScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCompareScreen.kt)：`compareRounds` 8 轮，可按前半/后半自行视为两章（尚未拆顶栏标题）。

---

## 逻辑岛

[`LogicSortScreen.kt`](app/src/main/java/com/example/tvgame/game/LogicSortScreen.kt)：6 轮，`logicChapterTitles` 每 **2 轮** 一章（共 3 章）。

---

## 颜料魔法锅 / 音乐岛

题量仍在单文件列表中（`colorMixRounds`、`instrumentCatalog`）。若要按章拆，可沿用颜色岛 manifest 模式或在该列表旁加 `chapter` 注释分组。
