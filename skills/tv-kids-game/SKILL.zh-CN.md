---
name: tv-kids-game
description: 用 adb 把「魔法森林探险」装到 Android TV 并启动，再按家长描述写外置 JSON 题库并推送。用户给出电视 IP、要侧载儿童应用、或要加题/换题且不重装 APK 时使用。
metadata:
  requires:
    bins: ["adb", "curl"]
---

# 魔法森林探险 — 装电视与出题

**[English](SKILL.md)**

Android TV 低幼应用，包名 `com.example.tvgame`。两条线：**A. 安装并启动**，然后**询问**要不要加题；**B. 外置 JSON** 仅在对方说要之后。不要为了出题重编 APK。

仓库：https://github.com/sliiu/tv-kids-game

## 硬性规则

1. 优先装 **GitHub Release APK**。除非下载失败或用户要求 debug，否则不要克隆编译。
2. `adb install` 之后**由你启动应用**，不要等用户在电视应用列表里找。
3. 启动后**先问**要不要增加或替换题目，并给出下面的例子。对方说要之前不要写 JSON。
4. 只写 JSON — 除非用户要求新玩法，不要改 Kotlin/Compose。
5. 每次推送题目后：`am force-stop` 再重新启动。
6. 每一轮只做一个新包或一次覆盖。
7. 写 JSON 前阅读 [`EXTERNAL_CONTENT.md`](../../EXTERNAL_CONTENT.md) 与 [`LEVELS_BY_CHAPTER.md`](../../LEVELS_BY_CHAPTER.md)。从 `app/src/main/assets/` 或 `content_pack_example/` 拷最近的范本再改。

## 常量

| | |
|--|--|
| 包名 | `com.example.tvgame` |
| Activity | `com.example.tvgame/.MainActivity` |
| 设备题库目录 | `/sdcard/Android/data/com.example.tvgame/files/content/` |
| 玩法 | `color_match` `number_count` `number_compare` `logic_bear_sort` `color_mix` `music_listen` |
| 新卡片 `plugin.categoryId` | `color` `number` `logic` `music` |
| 水果 id | `red_apple` `yellow_banana` `blue_berry` `green_pear` `orange_fruit` `purple_grape` `pink_strawberry` |
| 混色 `optionIds` / `resultId` | `orange` `green` `purple` |
| 听音 `instrument` | `DRUM` `PIANO` `BELL` |
| 排队 `initialOrder` | `LARGE` `MEDIUM` `SMALL` |

用户（或项目站）已填电视 IP / 版本 / APK 链接时直接用，连接失败前不要再问。

默认 adb 地址：`{{TV_IP}}:5555`（IP 已带端口则原样使用）。

## A. 安装并启动

1. **电脑 adb** — 安装 [platform-tools](https://developer.android.com/studio/releases/platform-tools)，`adb` 在 PATH。电脑与电视同一 Wi‑Fi。
2. **电视开启远程 ADB（用户做一次）** — 开发者选项 → USB 调试 + 网络/无线调试。若未开启，按[项目站](https://sliiu.github.io/tv-kids-game/#tutorial)对应品牌步骤引导。Android 11+ 只有无线调试时：`adb pair IP:配对端口`（6 位码）再 `adb connect IP:无线调试端口`，两个端口不一样。电视弹出「允许 USB 调试？」时点允许。
3. **连接**
   ```bash
   adb kill-server && adb start-server
   adb connect {{TV_ADB}}
   adb devices -l
   ```
   应看到 `{{TV_ADB}} device`。`unauthorized` → 电视上点允许。`offline` → 关掉重开网络调试。连不上 → 同网段 / IP 是否正确。
4. **下载最新 Release APK**（文件名 `tv-kids-game-v*.apk`，不要 `*-debug.apk`）
   ```bash
   curl -fsSL -o /tmp/tv-kids-game.apk "{{APK_URL}}"
   ```
   若 404：请求 `https://api.github.com/repos/sliiu/tv-kids-game/releases/latest`，用非 debug APK 的 `browser_download_url` 再 curl。
5. **安装**
   ```bash
   adb -s {{TV_ADB}} install -r /tmp/tv-kids-game.apk
   ```
   失败时引导：未知来源、卸载旧包、架构不兼容。
6. **由你启动**
   ```bash
   adb -s {{TV_ADB}} shell am start -n com.example.tvgame/.MainActivity
   ```
   失败则：`adb -s {{TV_ADB}} shell monkey -p com.example.tvgame -c android.intent.category.LEANBACK_LAUNCHER 1`。遥控器：方向键、确认、返回。

仅当用户要求或 Release 下载失败时，才用 `./scripts/install_debug_apk.sh`，然后同样启动。

## 装好以后先问再出题

应用已在电视上跑起来后，问家长要不要**增加或替换题目**。对方说要之前不要生成 JSON。给出可直接复制的例子：

- 「给 3 岁加 5 道数羊题，新的一关卡片，标题『春日数羊』。」
- 「把颜色岛第一关换成认识红黄蓝三种颜色。」

如果对方说先玩内置关卡、暂时不加题，安装到此结束。

## B. 出题（仅在对方说要之后）

每轮 1～3 个简短、家长能懂的问题。问清再写文件。

| 主题 | 要问 |
|------|------|
| 目标 | 新选关卡还是替换内置某一关？ |
| 玩法 | 六个 `gameType` 之一 |
| 年龄 | 2–6 岁 → `ageMin` / `ageMax` |
| 语言 | JSON 文案至少含 zh、en |
| 内容 | 主题、题量、是否分章 |
| 文案 | 仅**新卡片**需要标题/副标题（`plugin` 块） |

**JSON 形态**（拷最近的内置文件再改）：

- `color_match` — 章文件里 `targetItemId` / `optionIds` 必须来自水果表；manifest 的 `itemsAsset` 为 `color_match/items_fruits.json`。不要自造 id。
- `number_count` — `sheepCount` 建议 1–6，每题 3 个整数 `options` 且包含答案。
- `number_compare` — `rounds[]` 的 `left` / `right`。
- `logic_bear_sort` — `initialOrder` 只能是 LARGE/MEDIUM/SMALL 的排列。
- `color_mix` — `resultId` 必须落在 `optionIds`（`orange|green|purple`）。
- `music_listen` — `instrument` 仅 DRUM/PIANO/BELL。

**新卡片：** `generated_content/packs/<name>_manifest.json`，带 `plugin`（`id` 唯一，前缀 `ext_`，不要占用 `ext_summer_colors_example` 除非就是用示例）。`categoryId` 对应岛屿。manifest 里的路径相对设备 `content/` 根目录。

**覆盖内置：** 与 assets 同名的 manifest 放在 `generated_content/` 根（见 EXTERNAL_CONTENT.md 表格），外加引用的章文件。

文案：3–5 岁能听懂的短句。

## C. 推到电视

1. 在 `generated_content/` 按设备 `content/` 目录写好。
2. JSON 合法；英文 `id` / `plugin.id` 唯一。
3. 推送：
   ```bash
   adb -s {{TV_ADB}} shell mkdir -p /sdcard/Android/data/com.example.tvgame/files/content
   ./scripts/push_content_dir.sh generated_content
   ```
   脚本若不带 `-s`：命令前加 `adb -s {{TV_ADB}}`，或 `export ANDROID_SERIAL={{TV_ADB}}`。
4. 重启：
   ```bash
   adb -s {{TV_ADB}} shell am force-stop com.example.tvgame
   adb -s {{TV_ADB}} shell am start -n com.example.tvgame/.MainActivity
   ```
5. 告诉家长去哪看：对应小岛多一张卡，或原来那张卡题目已换。

## 开始

连接 `{{TV_ADB}}`，安装 **{{RELEASE_TAG}}**，启动应用，再用上面的例子询问要不要加题。
