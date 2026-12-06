# 关卡章节与题库文件对照

**[English](LEVELS_BY_CHAPTER.md)**

## 课程（每天一课，按顺序解锁）

课表在 [`DailyCurriculum.kt`](app/src/main/java/com/example/tvgame/data/DailyCurriculum.kt)。首页主入口是「今日一课」。后面的课不锁，选中后再按一次确认就能学。

| 课 | 单元 | 目标 | 题库 |
|----|------|------|------|
| 1–2 | 颜色 | 红、黄 | `color_daily_red` · `color_daily_yellow` |
| 3 | 颜色 | 红黄复习 | `color_review_red_yellow` |
| 4–6 | 颜色 | 蓝、绿、橙 | `color_daily_blue` · `green` · `orange` |
| 7 | 颜色 | 红+黄=橙 | 颜料魔法锅 |
| 8 | 颜色 | 五色复习 | 果子侦探 |
| 9–11 | 数量 | 1、2、3 | `number_daily_1` · `_2` · `_3` |
| 12 | 数量 | 1–3 复习 | `number_review_1_3` |
| 13–14 | 数量 | 4、5 | `number_daily_4` · `_5` |
| 15 | 数量 | 谁更多 | 比多少 |
| 16–18 | 大小 | 大 / 中小 / 排队 | 小熊排序第 1–2、3–4、5–6 轮 |

---

## 颜色岛（JSON 按章拆分）

公共物品词典：[`app/src/main/assets/color_match/items_fruits.json`](app/src/main/assets/color_match/items_fruits.json)

| 选关插件 | 清单 manifest | 章节文件（仅 `questions`） |
|----------|---------------|---------------------------|
| 第 1 关 | `color_match_level1_manifest.json` | `level1/ch01.json`（认识红色：看×2 跟×2）· `ch02`（认识黄色：看×2 跟×2）· `ch03`（红黄小测验：测×2） |
| 第 2 关 | `color_match_level2_manifest.json` | `level2/ch01`（1–3）· `ch02`（4–6）· `ch03`（7–8） |
| 果子侦探 | `color_match_detective_manifest.json` | `detective/ch01`（1–3）· `detective/ch02`（4–6） |

游玩时顶栏会显示 **关卡名 · 章节名**，并在教学关展示图形化的 **看一看 › 跟一跟 › 测一测** 阶段条；进入新章会简短播报章节标题。

仍保留整包旧文件（如 `color_match_level1.json`）作回退；推荐只改章文件 + manifest。

加载与教学脚手架逻辑：[`ColorMatchJsonLoader.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchJsonLoader.kt) · [`ColorMatchChapters.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchChapters.kt)

第 1 关遵循蒙台梭利三段式与脚手架渐隐法，按 **看 → 跟 → 测** 编排。题目可写可选 `mode`：

| `mode` | 幼儿教学阶段与画面表现 | 计星 |
|--------|------------------------|------|
| `intro` | **看一看**：第 1 拍「初识孤立属性」（纯色圆盘 → 大果子，无干扰建立色物联结）；第 2 拍「正反对比」（主角保持全尺寸高亮打 `✓`，异色对比物柔化打 `✕`）。支持 `🔊 再看一次` 与 `继续 ▶` | 否 |
| `practice` | **跟一跟（两级渐隐脚手架）**：第 1 次强引导（干扰卡半透明降噪 + 目标卡上方弹跳箭头 `▼ 试一试` + 光环）；第 2 次半引导移焦（双卡等亮 + 目标移至右侧保留轻圆点标，练习按 `▶` 键找颜色） | 是 |
| `quiz`（默认） | **测一测（独立提取 + 动态兜底）**：三选一零提示；选错时先点名所选果子的颜色解惑并淡化已错项，连续错 2 次自动亮起指路箭头扶一把 | 是 |

再玩一次（或通关后再进）会自动跳过 `intro`，直接从 `practice` 开始巩固。

### 新增一章的步骤

1. 在对应目录新增 `chXX.json`（`questions` 数组）。
2. 在 manifest 的 `chapters` 里追加一条：`id`、`title`（多语言）、`questionsAsset` 路径。
3. 无需改 Kotlin。

---

## 数字岛 · 数数（`number_sheep_count_manifest.json` 按章看 → 跟 → 测）

题库清单：[`app/src/main/assets/number_sheep_count_manifest.json`](app/src/main/assets/number_sheep_count_manifest.json) · 教学脚手架：[`NumberCountTeach.kt`](app/src/main/java/com/example/tvgame/game/NumberCountTeach.kt) · [`NumberCountScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCountScreen.kt)

同样支持可选 `mode`（`intro` / `practice` / `quiz`，未写默认 `quiz`）：

| 章 | 题号 | 教学阶段与内容 |
|----|------|----------------|
| 第一章：跟着点数 1~3 | 1–4 | `intro`×2（逐只弹跳点亮 `1..N` 一一对应点数 → 右侧大号基数数字+圆点卡，不计星）· `practice`×2（首题二选一强引导 + 羊群序号，次题恢复等亮并移至右侧练方向键） |
| 第二章：自己数 1~3 | 5–7 | `quiz`×3（1、2、3 只小羊三选一零提示巩固） |
| 第三章：挑战 4~5 | 8–10 | `quiz`×3（4、5、4 只小羊进阶测验；选错提示“还没数完 / 比小羊多啦”，连错 2 次自动浮现羊群序号与指路箭头） |

## 数字岛 · 比多少

[`NumberCompareScreen.kt`](app/src/main/java/com/example/tvgame/game/NumberCompareScreen.kt)：`compareRounds` 8 轮，可按前半/后半自行视为两章（尚未拆顶栏标题）。

---

## 逻辑岛

[`LogicSortScreen.kt`](app/src/main/java/com/example/tvgame/game/LogicSortScreen.kt)：6 轮，`logicChapterTitles` 每 **2 轮** 一章（共 3 章）。

---

## 颜料魔法锅 / 音乐岛

题量仍在单文件列表中（`colorMixRounds`、`instrumentCatalog`）。若要按章拆，可沿用颜色岛 manifest 模式或在该列表旁加 `chapter` 注释分组。
