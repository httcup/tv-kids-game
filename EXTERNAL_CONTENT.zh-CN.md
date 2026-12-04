# 外置题库（无需重装 APK）

**[English](EXTERNAL_CONTENT.md)**

所有现有玩法的题目都从 **应用私有外置目录** 读 manifest。路径与 `assets/` 内相对路径一致：**外置文件存在则优先使用**，否则用 APK 内置。改完文件后重启应用即可，不必重装。

## 目录位置

```text
Android/data/com.example.tvgame/files/content/
```

冷启动时会 `mkdirs()`。电视上可用 adb、文件管理器（若可访问应用数据）或自研下发把文件放到该目录。

## 方式一：覆盖内置关卡题目（不增加选关卡片）

把与内置**同名** manifest 放到 `content/` 根目录，并带上它引用的子文件：

| 玩法 | 同名文件（放到 `content/` 根目录） | `gameType` |
|------|----------------------------------|-------------|
| 找同色果子 第 1 / 2 关、果子侦探 | `color_match_level1_manifest.json` 等 + `color_match/...` | `color_match` |
| 数数有几只 | `number_sheep_count_manifest.json` | `number_count` |
| 比一比谁更多 | `number_compare_more_manifest.json` | `number_compare` |
| 大中小排队 | `logic_bear_sort_manifest.json` | `logic_bear_sort` |
| 颜料魔法锅 | `color_mix_cauldron_manifest.json` | `color_mix` |
| 听音辨乐器 | `music_instrument_quiz_manifest.json` | `music_listen` |

可从工程 `app/src/main/assets/` 拷贝整棵 `color_match/` 与 manifest 再改题。**杀掉进程后重新打开应用**（不必重装 APK）即可生效。

### adb 示例（模拟器 / 已授权 adb 的电视）

```bash
adb shell mkdir -p /sdcard/Android/data/com.example.tvgame/files/content/color_match/level1
adb push app/src/main/assets/color_match/items_fruits.json \
  /sdcard/Android/data/com.example.tvgame/files/content/color_match/items_fruits.json
adb push app/src/main/assets/color_match_level1_manifest.json \
  /sdcard/Android/data/com.example.tvgame/files/content/color_match_level1_manifest.json
# 再 push 你改过的 ch01.json …
```

## 方式二：新增一张选关卡片（外置包）

在 `content/packs/` 下放新的 `*_manifest.json`，并包含 **`plugin`** 块（结构与章节题相同，见下）。

启动时 `GamePluginRegistry.registerExternalContentPacks` 会扫描注册；**同 `plugin.id` 仅注册一次**。

### 示例 `content/packs/summer_pack_manifest.json`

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

`ch01.json` 格式与内置章文件相同（`questions` 数组）。`itemsAsset` / `questionsAsset` 路径均相对 **`content/` 根目录**。

工程内可参考模板：[`content_pack_example/summer_pack_manifest.json`](content_pack_example/summer_pack_manifest.json)。

### 验证示例包

| 方式 | 命令 |
|------|------|
| 本机自动校验（推荐） | `./gradlew :app:testDebugUnitTest --tests com.example.tvgame.game.ExternalContentExamplePackTest` |
| 推到已连接设备手动试玩 | `./scripts/push_example_content_pack.sh`，然后杀掉应用再进颜色岛，应出现「【示例】夏日加题」 |

单元测试会把 `content_pack_example/` 安装到模拟外置目录，检查扫描、`parseMeta`、`ColorMatchJsonLoader.loadPack` 与 `registerExternalContentPacks`。

## 限制

- 外置包只能复用已有玩法（找色、数数、比多少、排队、混色、听音），不能新增全新交互。
- 混色选项 id 只能是 `orange` / `green` / `purple`；听音 instrument 只能是 `DRUM` / `PIANO` / `BELL`；排队 `initialOrder` 只能是 `LARGE` / `MEDIUM` / `SMALL`。
- 修改外置文件后需 **重新启动应用**（当前未做热刷新）。

## 代码入口

- [`ExternalContentStorage.kt`](app/src/main/java/com/example/tvgame/game/ExternalContentStorage.kt)
- [`ColorMatchJsonLoader.kt`](app/src/main/java/com/example/tvgame/game/ColorMatchJsonLoader.kt) · [`ExternalColorPackRegistrar.kt`](app/src/main/java/com/example/tvgame/plugin/ExternalColorPackRegistrar.kt)
