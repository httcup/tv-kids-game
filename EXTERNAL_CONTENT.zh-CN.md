# 外置题库、外置新岛屿、外置自定义图片（PNG/WebP）与分包 O(1) 离线语音直读

**[English](EXTERNAL_CONTENT.md)**

应用完整支持通过 **私有外置目录** 免重装 APK 热扩展全部四类资产，并配合 **`lite` / `full` 双变体 + ABI 分包** 实现大幅 APK 瘦身：
1. **外置新增完整主题岛（第 10+ 座新岛）**：在 `content/islands/` 下投放 `*.json`（或在课包清单内嵌 `"island": { ... }`），首页超过 9 座岛时自动启用 **`3 × 3` 遥控器左右无缝跨页导航**；
2. **外置自定义插画图元（`content/images/*.png`、`*.webp`、`*.jpg`）**：在 `content/images/` 下投放透明背景 `.png` 或 `.webp` 插画，外置岛屿首页图标、选关卡片图标、五大三幕式百科引擎（一幕揭幕主角/搭档、题干小徽章、全部选项卡片）以及颜色岛物品表均可直接使用自定义图片，不受内置矢量枚举限制；解码器内置 Android TV 内存保护（`BitmapFactory` 自动二次幂下采样至 `<= 512px` + `16 MB LruCache` + 文件时间戳热刷新）；
3. **分片外置离线 MP3 语音与 `O(1)` 内存哈希索引（`content/audio/` & `content/audio/packs/`）**：
   - `ExternalContentStorage` 在内存中维护 `O(1)` `HashMap<String, File>` 音频索引（带 2,000 ms `stat()` 节流），遥控器高频切焦点时主线程**零磁盘 `stat()` 阻塞**；
   - 先扫描按语种/核心拆分的语音分包目录 `content/audio/packs/<packId>/*.mp3`，再扫描根目录 `content/audio/*.mp3`（根目录同名文件拥有最高覆盖优先级），未命中时回退至内置 `res/raw/` 与离线 TTS；
   - `lite` 变体仅内置 `580` 条（`11.12 MiB`）Tier-0 核心导航与首日主课语音，其余 `2,387` 条苏瑶（Serena）高清语音拆分为 3 个按需 ZIP 包（`serena_zh_courses`、`serena_en_core`、`serena_en_courses`），在 Wi-Fi/有线网下经阿里云 OSS + GitHub Release 前 32KB 竞速自动后台补齐，亦可在 **家长中心 -> 🔊 离线语音包** 中一键下载或释放存储，或将 ZIP 放入 `content/downloads/` 离线校验秒装；`full` 变体则 100% 内置全部 `2,967` 条语音免下载。
4. **外置新增选关课包或覆盖内置题库**：在 `content/packs/` 下投放 `*_manifest.json` 新增选关卡片，或在 `content/` 根目录放置同名文件覆盖内置题库。

## 设备端外置目录结构

```text
/sdcard/Android/data/com.example.tvgame/files/content/
├── islands/    # 外置新增完整岛屿定义（如 space_island.json -> 第 10 座「太空岛」）
├── images/     # 外置自定义透明背景插画图元（*.png / *.webp / *.jpg，如 space_astronaut_bear.png）
├── packs/      # 外置新增选关课包（共 13 套官方示例包，含太空岛 3 套关卡）
├── downloads/  # 可选离线预置苏瑶语音 ZIP 包目录（serena-zh-courses-v1.zip 等，SHA-256 校验后原子解压）
└── audio/      # 外置离线语音直读根目录（单文件最高优先级覆盖，含 64 条太空岛苏瑶双语 MP3）
    └── packs/  # 按语种与核心/关卡拆分的苏瑶离线语音分包目录（O(1) 内存哈希索引）
        ├── serena_zh_courses/  # 中文关卡全集包（945 条 MP3，25.60 MiB）
        ├── serena_en_core/     # 英文核心导航包（497 条 MP3，8.14 MiB）
        └── serena_en_courses/  # 英文关卡全集包（945 条 MP3，22.28 MiB）
```

## `lite` / `full` 构建变体与 ABI 分包速查

| 构建变体 | 内置 `res/raw` 语音 | 目标设备 / 场景 | 构建命令 |
| :--- | :--- | :--- | :--- |
| **`lite`（默认轻量按需版）** | `580` 条 Tier-0 保底（`11.12 MiB`） | 联网智能电视 / 4K 盒子（按语种自动静默拉取苏瑶分包，单 ABI 包约 `25–26 MiB`） | `./gradlew :app:assembleLiteRelease` |
| **`full`（全量离线版）** | `2,967` 条全量内置（`66.84 MiB`） | 无网教室 / U 盘纯离线装机（单 ABI 包约 `81–82 MiB`） | `./gradlew :app:assembleFullRelease` |

重新切分 `2,967` 条语音并生成 `build/serena_voice_packs/*.zip` 与 `assets/audio/serena_voice_packs.json`：

```bash
python3 scripts/split_serena_voice_packs.py
./scripts/sync_serena_oss.sh
```

## 官方 ADB 侧载示例包（1 座外置「太空岛」+ 6 张自定义 3D 黏土 PNG/WebP 插画 + 13 套课包 + 64 条外置苏瑶 MP3）

仓库根目录的 `content_pack_example/` 内置了 **1 座完整外置新岛（太空岛 `space`，配备 6 张 `256×256` 3D 黏土透明 `.png`/`.webp` 自定义插画、3 套关卡与 64 条外置苏瑶 Serena 双语 MP3）** 以及 **九大内置岛屿 100% 覆盖的 10 套外置课包**：

| 所属岛屿 | 示例清单文件（`content_pack_example/`） | `plugin.id` / `island.id` | 类型 / `gameType` | 内容配置 |
| :--- | :--- | :--- | :--- | :--- |
| **太空岛（外置新岛）** | `islands/space_island.json` | `space` | 外置主题岛定义 | 第 10 座新岛：星空靛蓝主题、自定义 `space_astronaut_bear.png` 宇航员小熊图标与外置 MP3 语音 |
| **太空岛 · 关卡 1** | `packs/space_rocket_voyage_pack_manifest.json` | `ext_space_rocket_voyage` | `vehicle_town` | 「星际火箭发射台」：内置 3D 矢量火箭升空一幕 + 1 引导 + 4 航天调度闯关（外置 MP3） |
| **太空岛 · 关卡 2** | `packs/space_sky_station_pack_manifest.json` | `ext_space_sky_station` | `weather_seasons` | 「太阳系云端空间站」：金色恒星太阳一幕 + 1 引导 + 4 太空冰晶气象闯关（外置 MP3） |
| **太空岛 · 关卡 3** | `packs/space_planet_explorer_pack_manifest.json` | `ext_space_planet_explorer` | `vehicle_town` | 「星际宇航员探秘」：**100% 外置 `.png`/`.webp` 自定义插画**（宇航员小熊、光环土星、弯月亮、月球车、望远镜、小飞碟）+ 外置 MP3 |
| **逻辑岛** | `packs/logic_bear_camp_pack_manifest.json` | `ext_logic_bear_cabin_party` | `logic_bear_sort` | 「森林木屋小熊茶会」：蜂蜜熊三拍试坐一幕 + 1 引导 + 5 彩熊家庭闯关 |
| **动物岛** | `packs/animal_safari_pack_manifest.json` | `ext_animal_safari_ranger` | `animal_world` | 「奇妙生态巡护营」：长颈鹿斑纹揭示一幕 + 1 引导 + 5 闯关 |
| **交通岛** | `packs/vehicle_mission_pack_manifest.json` | `ext_vehicle_fleet_dispatch` | `vehicle_town` | 「海陆空救援调度站」：旋翼直升机升空一幕 + 1 引导 + 5 闯关 |
| **恐龙岛** | `packs/dino_expedition_pack_manifest.json` | `ext_dino_jurassic_camp` | `dino_world` | 「琥珀火山寻宝营」：棘龙破壳一幕 + 1 引导 + 5 闯关 |
| **蔬果岛** | `packs/garden_harvest_pack_manifest.json` | `ext_garden_harvest_feast` | `veggie_garden` | 「田园丰收美食节」：金菠萝采收一幕 + 1 引导 + 5 闯关 |
| **天气岛** | `packs/weather_observatory_pack_manifest.json` | `ext_weather_sky_station` | `weather_seasons` | 「彩虹云端观象台」：拨云见彩虹一幕 + 1 引导 + 5 闯关 |
| **颜色岛（2 套）** | `summer_pack_manifest.json` / `packs/orchard_feast_pack_manifest.json` | `ext_summer_colors_example` / `ext_color_orchard_feast` | `color_match` | 夏日加题示例 + 丰收七彩果园外置包（物品表支持可选 `"image"` 自定义图片） |
| **数字岛** | `packs/pasture_party_pack_manifest.json` | `ext_number_pasture_party` | `number_count` | 双排牧场 1–10 只小羊进阶派对 |
| **音乐岛** | `packs/forest_symphony_pack_manifest.json` | `ext_music_forest_symphony` | `music_listen` | 星空森林交响夜 8 轮乐器辨音 |

### 快捷侧载与清理命令

连接 Android TV 真机或模拟器后，在项目根目录执行：

```bash
# 1. 仅侧载外置新增第 10 座岛「太空岛」（岛定义 + 6 张 PNG/WebP 插画 + 3 套关卡 + 64 条外置苏瑶 MP3）并重启
./scripts/push_example_content_pack.sh --space --restart

# 2. 侧载「太空岛」+ 九大内置岛全部 13 套外置课包、自定义图片及语音并重启应用
./scripts/push_example_content_pack.sh --restart

# 3. 清空设备上的外置目录，立即恢复纯内置 9 岛
./scripts/push_example_content_pack.sh --clean
```

## 本机自动化校验

```bash
./gradlew :app:testLiteDebugUnitTest :app:testFullDebugUnitTest
```

## 代码入口

- [`ExternalContentStorage.kt`](app/src/main/java/com/example/tvgame/game/ExternalContentStorage.kt) · [`SerenaAudioPackManager.kt`](app/src/main/java/com/example/tvgame/audio/serena/SerenaAudioPackManager.kt) · [`ParentVoicePacksPanel.kt`](app/src/main/java/com/example/tvgame/game/ParentVoicePacksPanel.kt)
- [`ExternalImageLoader.kt`](app/src/main/java/com/example/tvgame/ui/components/ExternalImageLoader.kt) · [`KidsAudioManager.kt`](app/src/main/java/com/example/tvgame/audio/KidsAudioManager.kt) · [`VoiceRawResources.kt`](app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt)
- [`ExternalColorPackRegistrar.kt`](app/src/main/java/com/example/tvgame/plugin/ExternalColorPackRegistrar.kt) · [`ExternalGamePlugin.kt`](app/src/main/java/com/example/tvgame/plugin/ExternalGamePlugin.kt) · [`GameContentJsonLoader.kt`](app/src/main/java/com/example/tvgame/game/GameContentJsonLoader.kt)
