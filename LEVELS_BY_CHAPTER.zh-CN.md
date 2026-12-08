# 关卡章节与题库文件对照

**[English](LEVELS_BY_CHAPTER.md)**

## 一、四阶 120 天螺旋课程体系（每阶段 30 天，共 330 节连播，覆盖九大主题岛屿）

分龄螺旋课程大纲定义在 [`DailyCurriculum.kt`](app/src/main/java/com/example/tvgame/data/DailyCurriculum.kt)，完整课表见 [`docs/AGE_CURRICULUM.md`](docs/AGE_CURRICULUM.md)：

- **2 岁感官班（30 天 × 2 节 = 60 节）**：拨草躲猫猫、五色鲜果、生活喂食穿戴配对、农场动物与小蝌蚪找妈妈、常见车船飞机与消防车、温和长颈恐龙与恐龙蛋破壳、常见新鲜蔬菜香甜水果、晴雨风雪与小黄伞、声音木窗。
- **3 岁小班（30 天 × 3 节 = 90 节）**：圆方三角修理铺与形状大工坊、七色彩虹大果园、`1–5` 小羊与刺猬按数取物、动物食性与温暖家园、陆海空救援与大力工程车、三角龙铠甲与慈母龙蛋窝、地上地下藤架蔬果与横切面、春夏秋冬四季画卷与户外游戏。
- **4 岁中班（30 天 × 3 节 = 90 节）**：双维补丁、大师炼金混色锅、`AB/AABB/ABC` 规律火车与生命成长三部曲、`6–8` 双排五格数感与数量守恒、动物花纹脚印与本领、红绿灯交通安全、飞天翼龙深海沧龙与恐龙食性、彩虹蔬果营养盘与玉米变爆米花、雨后彩虹水循环与四季巧穿搭。
- **5–6 岁大班（30 天 × 3 节 = 90 节）**：`1–10` 双排满牧场、十格木船凑十与靠岸减法、树屋逻辑大师赛、方向键迷宫与三步编程、动物生态足迹追踪、太空火箭与深海潜艇全能调度、恐龙化石小考古与史前生态、农田餐桌营养师与植物果实解剖室、水循环冰晶科学及首席气象小博士。

## 二、内置课程与题库清单总览（9 大岛屿 · 197 个内置注册插件 · 30 个 JSON Manifest + 15 大动态剧场引擎）

### 1. 颜色岛（15 个内置 JSON Manifest + 5 个多维色彩剧场）
公共物品词典：[`app/src/main/assets/color_match/items_fruits.json`](app/src/main/assets/color_match/items_fruits.json)（7 种鲜果全覆盖离线双语语音）

| 选关插件 / 课包 | 清单 Manifest | 题量与结构 |
| :--- | :--- | :--- |
| 单色每日课（红/黄/蓝/绿/橙/紫/粉） | `color_daily_{red,yellow,blue,green,orange,purple,pink}_manifest.json` | 每包 **8 题**（`intro`×2 + `practice`×2 + `quiz`×4） |
| 红黄小复习 / 紫粉甜果复习 | `color_review_{red_yellow,purple_pink}_manifest.json` | 每包 **6 题**（`practice`×2 + `quiz`×4） |
| 七色彩虹大果园 | `color_rainbow_seven_manifest.json` | 双章共 **8 题**（覆盖红黄蓝绿橙紫粉全部 7 色） |
| 双色果园入门包 / 多彩果园进阶包 | `color_match_level1_manifest.json` · `color_match_level2_manifest.json` | 各 3 章递进（保留单元测试基准结构） |
| 果子小侦探 | `color_match_detective_manifest.json` | 双章 6 题 + 动态 7 色干扰抽样 |
| 颜料魔法锅 / 大师炼金魔法锅 | `color_mix_cauldron_manifest.json` · `color_mix_master_manifest.json` | 各 **9 轮**（大师锅引入原色+粉色七色颜料瓶干扰） |

### 2. 数字岛（12 个内置 JSON Manifest + 刺猬取物 / 松果守恒 / 渡河木船动态剧场）

| 选关插件 / 课包 | 清单 Manifest | 题量与结构 |
| :--- | :--- | :--- |
| 每日单数课（1~5 只小羊） | `number_daily_{1,2,3,4,5}_manifest.json` | 每包 **8 题**（`intro`×2 + `practice`×2 + `quiz`×4） |
| 双排五格进阶课（6–7 / 8–9 / 10 只小羊） | `number_daily_{6_7,8_9,10}_manifest.json` | 每包 **8 题**（双排 `5 + (N-5)` 五格牧场排布） |
| 1 到 3 小复习 | `number_review_1_3_manifest.json` | **6 题**（`practice`×2 + `quiz`×4） |
| 小羊牧场三章闯关 | `number_sheep_count_manifest.json` | 3 章共 **10 题**（看 → 跟 → 测完整基准包） |
| 比一比谁更多 / 双排牧场比多少 | `number_compare_more_manifest.json` · `number_compare_challenge_manifest.json` | 各 **10 轮**（进阶包覆盖 `4–9` 只双排羊群多少与相等判断） |

### 3. 动物岛（`AnimalWorldScreen.kt` · 6 大主题选关课包 + 12 节分龄蓝图 · 35 种 3D 黏土图元）

| 选关插件 / 课包 | 教学主题模式（`AnimalLessonMode`） | 题量与教学内容 |
| :--- | :--- | :--- |
| 农场动物好朋友 | `FARM_FRIENDS` | 谷仓推门互动 + 花奶牛、粉小猪、黄小鸭、小绵羊、小猫咪、小狗狗辨识（4–5 轮） |
| 动物宝宝找妈妈 | `BABY_FIND_MOM` | 小蝌蚪找青蛙妈妈、小鸡找母鸡妈妈、小羊羔找绵羊妈妈双向亲子配对（4–5 轮） |
| 小动物爱吃啥 | `ANIMAL_FAVORITE_FOOD` | 大熊猫吃翠竹、小白兔吃胡萝卜、小猫吃鱼、小猴吃香蕉、小狗啃骨头（4–5 轮） |
| 动物温暖的家 | `ANIMAL_HOMES_HABITATS` | 鲸鱼与蔚蓝大海、蜜蜂与金色蜂巢、小鸟与树枝鸟窝、青蛙与荷叶池塘（4–5 轮） |
| 花纹与小脚印 | `COATS_AND_FOOTPRINTS` | 斑马黑白条纹、长颈鹿棕黄斑块、七星瓢虫红底黑点、小鸭连蹼与猫咪梅花脚印（4–5 轮） |
| 神奇动物本领 | `ANIMAL_SUPER_SKILLS` | 蜜蜂采粉酿蜜、猫头鹰夜间巡逻、长颈鹿吃高树嫩叶、鲸鱼喷水换气、青蛙荷塘捉虫（4–5 轮） |

### 4. 交通岛（`VehicleTownScreen.kt` · 6 大主题选关课包 + 12 节分龄蓝图 · 29 种 3D 黏土图元）

| 选关插件 / 课包 | 教学主题模式（`VehicleLessonMode`） | 题量与教学内容 |
| :--- | :--- | :--- |
| 马路车车总动员 | `EVERYDAY_WHEELS` | 车库卷帘门发车 + 红色小轿车、黄色大巴士、两轮小自行车、高铁动车与运货卡车（4–5 轮） |
| 陆海空大出发 | `LAND_SEA_AIR` | 大飞机与直升机飞蓝天、小帆船与大轮船航行海面、汽车奔跑柏油马路（4–5 轮） |
| 城市救援车队 | `RESCUE_HERO_SQUAD` | 云梯消防车救火、红十字救护车送医、红蓝警灯巡逻警车与旋转圆刷清扫车（4–5 轮） |
| 大力工程车队 | `BUILDER_TRUCK_TEAM` | 挖掘机挖土、翻斗车卸沙石、大吊车高空吊梁、压路机压平路面与搅拌车拌水泥（4–5 轮） |
| 红绿灯小交警 | `TRAFFIC_LIGHT_SAFETY` | 红灯停、黄灯等、绿灯行、过马路走白色斑马线、骑自行车戴安全头盔（4–5 轮） |
| 火箭潜艇探险队 | `SPECIAL_MISSION_DISPATCH` | 太空火箭升空、深海潜水艇探秘、无跑道山顶直升机悬停与海港重型吊装调度（5 轮毕业秀） |

### 5. 恐龙岛（`DinoWorldScreen.kt` · 6 大主题选关课包 + 8 节分龄蓝图 · 28 种 3D 黏土图元）

| 选关插件 / 课包 | 教学主题模式（`DinoLessonMode`） | 题量与教学内容 |
| :--- | :--- | :--- |
| 温柔长颈大恐龙 | `GENTLE_GIANTS` | 恐龙蛋破壳登场 + 长颈腕龙、喇叭冠副栉龙、背板剑龙与慈母龙辨识（4–5 轮） |
| 尖角铠甲恐龙队 | `HORNS_AND_ARMOR` | 三角龙三只尖角与扇形头盾、甲龙尾锤、肿头龙圆拱铁头盔、剑龙骨板防御（4–5 轮） |
| 飞天翼龙与海龙 | `SKY_AND_SEA_DINO` | 飞天翼龙悬崖翱翔、长颈蛇颈龙与深海沧龙畅游、背帆棘龙河边捕鱼（4–5 轮） |
| 恐龙蛋与龙宝宝 | `DINO_EGG_BABIES` | 破壳龙宝宝、斑点恐龙蛋窝、小三角龙与小腕龙双向亲子找妈妈（4–5 轮） |
| 食草龙与霸王龙 | `DINO_DIETS_TEETH` | 长颈腕龙吃高树蕨叶、三角龙吃嫩青草、霸王龙吃肉排、背帆棘龙捕小鱼（4–5 轮） |
| 恐龙化石小考古 | `FOSSIL_DIGGERS` | 软毛考古刷清理泥沙、三趾足迹化石、肋骨骨架化石、恐龙头骨与金色松脂琥珀（5 轮毕业秀） |

### 6. 蔬果岛（`VeggieGardenScreen.kt` · 6 大主题选关课包 + 8 节分龄蓝图 · 28 种 3D 黏土图元）

| 选关插件 / 课包 | 教学主题模式（`GardenLessonMode`） | 题量与教学内容 |
| :--- | :--- | :--- |
| 菜园新鲜大蔬菜 | `CRUNCHY_VEGGIES` | 拨叶摘菜互动 + 红番茄、胡萝卜、小树西兰花、金黄甜玉米与紫茄子（4–5 轮） |
| 果园香甜水果篮 | `SWEET_FRUITS` | 甜草莓、条纹大西瓜、一串紫葡萄、皇冠金菠萝与月牙黄香蕉（4–5 轮） |
| 地上地下哪儿长 | `WHERE_THEY_GROW` | 泥土地下（胡萝卜、圆土豆、白萝卜）、高高果树（红苹果）与田园藤架（紫葡萄）（4–5 轮） |
| 切开果肉看秘密 | `SLICED_SECRETS` | 红瓤黑籽西瓜切面、五角星苹果心、翡翠绿心猕猴桃、车轮橙瓣与青豌豆荚（4–5 轮） |
| 彩虹蔬果营养盘 | `RAINBOW_NUTRITION` | 绿橙紫色彩营养配餐 + 蔬菜与水果双维属性辨析（4–5 轮） |
| 从农田到小餐桌 | `FARM_TO_TABLE` | 玉米爆成爆米花、番茄熬成番茄酱、草莓榨成鲜榨果汁正反向食物溯源（5 轮毕业秀） |

### 7. 天气岛（`WeatherSeasonsScreen.kt` · 6 大主题选关课包 + 8 节分龄蓝图 · 28 种 3D 黏土图元）

| 选关插件 / 课包 | 教学主题模式（`WeatherLessonMode`） | 题量与教学内容 |
| :--- | :--- | :--- |
| 晴雨风雪小天空 | `SKY_WEATHER` | 拨云见日互动 + 大太阳、下雨云、六角白雪花、呼呼大风与闪电雷雨云（4–5 轮） |
| 春夏秋冬四季歌 | `FOUR_SEASONS` | 春暖桃花开、夏日粉荷塘、秋日橙红枫叶、冬日白雪松树与四季轮转顺序（4–5 轮） |
| 看天气穿衣带伞 | `WEATHER_OUTFITS` | 下雨撑小黄伞穿防水雨靴、晴晒戴遮阳草帽、严冬下雪戴保暖手套与毛线帽围巾（4–5 轮） |
| 彩虹水滴小科学 | `RAINBOW_WATER_SCIENCE` | 雨后阳光折射七彩彩虹、海水蒸发成软白云、水滴聚重降雨、遇冷结冰与遇热融化（4–5 轮） |
| 四季踏青与雪人 | `SEASON_ACTIVITIES` | 春风放风筝、盛夏吃清凉冰棒、金秋收获果篮与冬雪堆胡萝卜雪人（4–5 轮） |
| 小小气象播报员 | `LITTLE_FORECASTER` | 读懂红柱高温/蓝柱低温温度计、屋顶旋转风向标、清晨白茫大雾与雷雨躲进安全木屋（5 轮毕业秀） |

### 8. 逻辑岛与音乐岛（3 个内置 JSON Manifest + 8 大认知/音乐交互引擎动态题池）

| 选关插件 / 课包 | 清单 Manifest / 引擎 | 题量与结构 |
| :--- | :--- | :--- |
| 三只小熊比大小（大 / 中小 / 排队 / 全集） | `logic_bear_sort_manifest.json` | **9 轮**（3 章 × 每章 3 轮，亦可一次畅玩全 9 轮） |
| 听音辨乐器 / 森林乐团大合奏 | `music_instrument_quiz_manifest.json` · `music_forest_concert_manifest.json` | 各 **9 轮**（题目语音先行，小鼓、钢琴、摇铃多曲目听辨） |
| 逻辑岛与声音木窗动态引擎群 | `PEEK_PAIR` · `SHAPE_BUILDER` · `SORT_SPACE` · `PATTERN_TRAIN` · `GRID_SYMMETRY` · `MAZE_MEMORY` · `SOUND_WINDOW` | 标准课 **4 轮**、综合/毕业课 **5 轮**，全部配备预生成苏瑶（Serena）离线双语语音 |

## 三、外置新岛、自定义图片与扩展题包示例（`content_pack_example/`，含第 10 座外置「太空岛」+ 6 张 PNG/WebP 插画 + 13 套课包 + 64 条外置 MP3）

可通过 `./scripts/push_example_content_pack.sh --restart`（或仅推送外置太空岛 `./scripts/push_example_content_pack.sh --space --restart`）一键通过 ADB 推送到电视/模拟器外置目录热加载：

1. `islands/space_island.json` + `images/*.{png,webp}` + `packs/space_{rocket_voyage,sky_station,planet_explorer}_pack_manifest.json` + `audio/*.mp3`：**外置新增第 10 座岛「太空岛（`space`）」**（配备 `space_astronaut_bear.png` 等 **6 张** `256×256` 3D 黏土透明 `.png`/`.webp` 自定义插画、「星际火箭发射台」「太阳系云端空间站」「星际宇航员探秘」**3 套**三幕式关卡及 **64 条** `content/audio/` 苏瑶离线双语 MP3 直读语音，首页自动开启 `3 × 3` 遥控器左右翻页）
2. `packs/logic_bear_camp_pack_manifest.json`：**逻辑岛 · 森林木屋小熊茶会（外置包）**（`logic_bear_sort` · 自定义三拍试坐一幕 + 1 引导 + 5 彩熊家庭闯关）
3. `packs/animal_safari_pack_manifest.json`：**动物岛 · 奇妙生态巡护营（外置包）**（`animal_world` · 自定义长颈鹿斑纹揭示一幕 + 1 引导 + 5 闯关）
4. `packs/vehicle_mission_pack_manifest.json`：**交通岛 · 海陆空救援调度站（外置包）**（`vehicle_town` · 自定义旋翼直升机升空一幕 + 1 引导 + 5 闯关）
5. `packs/dino_expedition_pack_manifest.json`：**恐龙岛 · 琥珀火山寻宝营（外置包）**（`dino_world` · 自定义棘龙破壳一幕 + 1 引导 + 5 闯关）
6. `packs/garden_harvest_pack_manifest.json`：**蔬果岛 · 田园丰收美食节（外置包）**（`veggie_garden` · 自定义金菠萝采收一幕 + 1 引导 + 5 闯关）
7. `packs/weather_observatory_pack_manifest.json`：**天气岛 · 彩虹云端观象台（外置包）**（`weather_seasons` · 自定义拨云见彩虹一幕 + 1 引导 + 5 闯关）
8. `summer_pack_manifest.json`：夏日色彩示例包（颜色岛）
9. `packs/orchard_feast_pack_manifest.json`：丰收七彩果园外置包（颜色岛 · 6 题）
10. `packs/pasture_party_pack_manifest.json`：双排牧场数羊派对外置包（数字岛 · `4–10` 只双排小羊 · 6 题）
11. `packs/forest_symphony_pack_manifest.json`：星空森林交响夜外置包（音乐岛 · 8 轮）
