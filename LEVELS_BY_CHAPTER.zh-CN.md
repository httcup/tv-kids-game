# 关卡章节与题库文件对照

**[English](LEVELS_BY_CHAPTER.md)**

## 一、四阶 72 天螺旋课程体系（每阶段 18 天，共 198 节连播）

分龄螺旋课程大纲定义在 [`DailyCurriculum.kt`](app/src/main/java/com/example/tvgame/data/DailyCurriculum.kt)，完整课表见 [`docs/AGE_CURRICULUM.md`](docs/AGE_CURRICULUM.md)：

- **2 岁感官班（18 天 × 2 节 = 36 节）**：拨草躲猫猫、红黄蓝紫粉五色鲜果、生活喂食穿戴配对、农场动物与风雨车船声音木窗。
- **3 岁小班（18 天 × 3 节 = 54 节）**：圆方三角修理铺与形状大工坊、红黄蓝绿橙紫粉七色大果园、`1–5` 小羊与刺猬按数取物、生活空间大管家。
- **4 岁中班（18 天 × 3 节 = 54 节）**：双维补丁、大师炼金混色锅、`AB/AABB/ABC` 规律火车与生命成长三部曲、`6–8` 双排五格数感与皮亚杰数量守恒。
- **5–6 岁大班（18 天 × 3 节 = 54 节）**：`1–10` 双排满牧场、十格木船凑十与靠岸减法、树屋逻辑大师赛（3×3 数独+镜像+拼合+排除）、方向键迷宫与三步编程。

## 二、内置 JSON 题库清单总览（共 30 个内置 Manifest）

### 1. 颜色岛（15 个内置 Manifest）
公共物品词典：[`app/src/main/assets/color_match/items_fruits.json`](app/src/main/assets/color_match/items_fruits.json)（7 种鲜果全覆盖离线双语语音）

| 选关插件 / 课包 | 清单 Manifest | 题量与结构 |
| :--- | :--- | :--- |
| 单色每日课（红/黄/蓝/绿/橙/紫/粉） | `color_daily_{red,yellow,blue,green,orange,purple,pink}_manifest.json` | 每包 **8 题**（`intro`×2 + `practice`×2 + `quiz`×4） |
| 红黄小复习 / 紫粉甜果复习 | `color_review_{red_yellow,purple_pink}_manifest.json` | 每包 **6 题**（`practice`×2 + `quiz`×4） |
| 七色彩虹大果园 | `color_rainbow_seven_manifest.json` | 双章共 **8 题**（覆盖红黄蓝绿橙紫粉全部 7 色） |
| 双色果园入门包 / 多彩果园进阶包 | `color_match_level1_manifest.json` · `color_match_level2_manifest.json` | 各 3 章递进（保留单元测试基准结构） |
| 果子小侦探 | `color_match_detective_manifest.json` | 双章 6 题 + 动态 7 色干扰抽样 |
| 颜料魔法锅 / 大师炼金魔法锅 | `color_mix_cauldron_manifest.json` · `color_mix_master_manifest.json` | 各 **9 轮**（大师锅引入原色+粉色七色颜料瓶干扰） |

### 2. 数字岛（12 个内置 Manifest）

| 选关插件 / 课包 | 清单 Manifest | 题量与结构 |
| :--- | :--- | :--- |
| 每日单数课（1~5 只小羊） | `number_daily_{1,2,3,4,5}_manifest.json` | 每包 **8 题**（`intro`×2 + `practice`×2 + `quiz`×4） |
| 双排五格进阶课（6–7 / 8–9 / 10 只小羊） | `number_daily_{6_7,8_9,10}_manifest.json` | 每包 **8 题**（双排 `5 + (N-5)` 五格牧场排布） |
| 1 到 3 小复习 | `number_review_1_3_manifest.json` | **6 题**（`practice`×2 + `quiz`×4） |
| 小羊牧场三章闯关 | `number_sheep_count_manifest.json` | 3 章共 **10 题**（看 → 跟 → 测完整基准包） |
| 比一比谁更多 / 双排牧场比多少 | `number_compare_more_manifest.json` · `number_compare_challenge_manifest.json` | 各 **10 轮**（进阶包覆盖 `4–9` 只双排羊群多少与相等判断） |

### 3. 逻辑岛与音乐岛（3 个内置 JSON Manifest + 10 大交互引擎动态题池）

| 选关插件 / 课包 | 清单 Manifest | 题量与结构 |
| :--- | :--- | :--- |
| 三只小熊比大小（大 / 中小 / 排队 / 全集） | `logic_bear_sort_manifest.json` | **9 轮**（3 章 × 每章 3 轮，亦可一次畅玩全 9 轮） |
| 听音辨乐器 / 森林乐团大合奏 | `music_instrument_quiz_manifest.json` · `music_forest_concert_manifest.json` | 各 **9 轮**（小鼓、钢琴、摇铃多曲目听辨） |

## 三、外置扩展题包示例（`content_pack_example/packs/`，共 4 套）

可通过 `./scripts/push_example_content_pack.sh` 一键通过 ADB 推送到电视/模拟器外置目录热加载：

1. `summer_pack_manifest.json`：夏日色彩示例包（颜色岛）
2. `orchard_feast_pack_manifest.json`：金秋七色果园盛宴包（颜色岛 · 6 题）
3. `pasture_party_pack_manifest.json`：十羊丰收牧场派对包（数字岛 · `4–10` 只双排小羊 · 6 题）
4. `forest_symphony_pack_manifest.json`：森林交响乐团扩展包（音乐岛 · 8 轮）
