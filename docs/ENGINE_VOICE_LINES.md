# 十大交互剧场引擎、四岛选关与百宝箱全量预生成语音脚本表 (`res/raw/`)

- **双语预生成语音条数**：`949` 组双语词条（共 `1898` 个 MP3 文件，`zh_*.mp3` + `en_*.mp3`，总计约 `40.29 MB`）
- **合成模型**：开源 **Qwen3-TTS-12Hz-1.7B (`ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`, Apache-2.0)** 多语言大模型语音合成（本机 `llama.cpp` 离线推理，**苏瑶 `Serena`** 温柔姐姐参考音色 `scripts/voices/serena_suyao_ref.wav`，24 kHz 采样率，`-16 LUFS` 响度均衡，48 kbps 单声道 MP3 + 70 ms 防截断尾静音）
- **播放链路**：覆盖首页剧场、四大岛屿选关、78+ 关卡卡片标题、家庭档案、过场桥接、百宝箱与十大交互引擎全量题库，全部绑定 `audioManager.speakByKey(..., rawKey)` 并静态注册至 `VoiceRawResources.kt`，通过 `KidsAudioManager` 内置 `MediaPlayer`（`openRawResourceFd`）实现 **零长句截断、零缓存溢出、零系统机械 TTS 泄漏**。
- **一键重生成命令**：`./scripts/generate_voice_raw.sh`（底层调用 `scripts/generate_piper_voice_raw.py --backend qwen3`）

## 分模块统计总览

| 模块 / 引擎分类 | 双语 Key 数量 | 生成 MP3 文件数 |
| :--- | :---: | :---: |
| 0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest) | 258 | 516 |
| 1. 拨草躲猫猫与喂食配对 (PEEK_PAIR) | 36 | 72 |
| 2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW) | 63 | 126 |
| 3. 果园采摘与魔法混色锅 (COLOR_LAB) | 106 | 212 |
| 4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER) | 108 | 216 |
| 5. 用途分类、空间方位与大小排序 (SORT_SPACE) | 72 | 144 |
| 6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP) | 136 | 272 |
| 7. 规律小火车与故事排序 (PATTERN_TRAIN) | 41 | 82 |
| 8. 渡河木船数的分合与十格阵 (BOAT_SPLIT) | 31 | 62 |
| 9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY) | 69 | 138 |
| 10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY) | 29 | 58 |
| **合计** | **949** | **1898** |

## 0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `home_welcome` | 欢迎来到魔法森林！按确认键开启今天的小剧场，或者去好玩的小岛探险吧！ | Welcome to Magic Forest! Press O K for today's stage, or pick a fun island! |
| `island_color` | 颜色岛，认识漂亮的色彩与魔法混色！ | Color Island. Explore bright colors and magic paint mixing! |
| `island_number` | 数字岛，和小羊、小刺猬一起快乐学数数！ | Number Island. Count with little sheep, hedgehogs, and river boats! |
| `island_logic` | 逻辑岛，玩躲猫猫、修形状、开规律小火车！ | Logic Island. Play peek a boo, build shapes, and drive pattern trains! |
| `island_home` | 贴纸家园，看看我收集的可爱贴纸吧！ | Sticker Home. Come see all the cute stickers you collected! |
| `color_hub_welcome` | 欢迎来到颜色岛！选一节好玩的颜色课开始吧！ | Welcome to Color Island! Pick a colorful lesson to begin! |
| `mix_red_yellow` | 咕嘟咕嘟！红色加上黄色，会变成什么颜色呢？ | Bubble bubble! What color do you get when you mix Red and Yellow? |
| `mix_blue_yellow` | 咕嘟咕嘟！蓝色加上黄色，会变成什么颜色呢？ | Bubble bubble! What color do you get when you mix Blue and Yellow? |
| `mix_red_blue` | 咕嘟咕嘟！红色加上蓝色，会变成什么颜色呢？ | Bubble bubble! What color do you get when you mix Red and Blue? |
| `feedback_great` | 太棒啦！你真聪明！ | Great job! You are so clever! |
| `feedback_retry` | 没关系，我们再仔细看一看，再试一次吧！ | That is okay. Let us look closely and try again! |
| `eye_care_sleep` | 今天的探险完成啦，小动物要睡觉咯，我们也闭上眼睛休息一下吧！ | Today's adventure is complete! The animals are sleepy, let us rest our eyes too! |
| `exit_confirm` | 要休息一下，退出魔法森林吗？ | Ready to take a break and leave the magic forest? |
| `back_to_home` | 回到魔法森林首页 | Back to Magic Forest home. |
| `parent_map_intro` | 家长课程进度地图：按方向键查看每天培养的能力，按确认键可跳选任意一天课程。 | 18-Day Curriculum Map: inspect skills and press OK to jump to any day. |
| `chest_open_invite` | 哇，发现一个神秘贴纸宝箱！快按一下确认键，亲手打开宝箱领贴纸吧！ | Wow, a mystery sticker chest! Press O K to open the treasure chest! |
| `sticker_rainbow_basket` | 哇！获得彩虹小果篮贴纸啦！红黄蓝绿紫，水果真香甜！ | Yay! You got the Rainbow Basket sticker! Colorful fruits are so yummy! |
| `sticker_magic_cauldron` | 咕嘟咕嘟！获得魔法颜料锅贴纸啦！混色魔法真神奇！ | Bubble bubble! You unlocked the Magic Color Pot sticker! |
| `sticker_fluffy_sheep` | 咩咩咩！获得小绵羊贴纸啦！一二三四五，数数真开心！ | Baa baa! You got the Fluffy Sheep sticker! Counting is so much fun! |
| `sticker_bear_trio` | 哇！获得套娃熊宝宝贴纸啦！大中小排好队，你真聪明！ | Hooray! You got the Bear Trio sticker! Big, medium, and small! |
| `sticker_music_drum` | 咚咚咚！获得叮咚小鼓手贴纸啦！你的小耳朵真灵敏！ | Boom boom! You unlocked the Happy Drum sticker! Great listening! |
| `sticker_peek_bunny` | 蹦蹦跳！获得躲猫猫小兔贴纸啦！长耳朵藏不住，一下就被你找到咯！ | Hop hop! You got the Peek a Boo Bunny sticker! Those long ears couldn't hide from you! |
| `sticker_shape_carpenter` | 叮叮当！获得巧手小木匠贴纸啦！圆轮子、方窗户、尖屋顶，全都修好咯！ | Tap tap! You unlocked the Shape Builder sticker! Circles, squares, and triangles fit right in! |
| `sticker_berry_hedgehog` | 沙沙沙！获得果果小刺猬贴纸啦！不多不少背满红果子，数感真棒！ | Rustle rustle! You got the Berry Hedgehog sticker! You counted every berry just right! |
| `sticker_pattern_captain` | 呜呜咔嚓！获得规律小火车长贴纸啦！车厢按规律排得整整齐齐，出发咯！ | Choo choo! You unlocked the Pattern Captain sticker! All aboard the rainbow pattern train! |
| `sticker_forest_detective` | 咔嚓发现线索！获得森林小侦探贴纸啦！火眼金睛，什么秘密都难不倒你！ | Case solved! You got the Forest Detective sticker! Nothing escapes your sharp eyes! |
| `sticker_river_captain` | 扬帆起航！获得渡河小船长贴纸啦！凑五凑十算得又快又准，开船咯！ | Anchors aweigh! You unlocked the River Boat Captain sticker! Make five, make ten, full speed ahead! |
| `sticker_maze_explorer` | 叮咚寻宝成功！获得迷宫小探险家贴纸啦！记得牢、走得准，金蜂蜜归你咯！ | Treasure found! You unlocked the Maze Explorer sticker! Smart memory and super navigation! |
| `sticker_home_intro_0` | 欢迎来到贴纸家园！去各个小岛闯关开启百宝箱，就能收集可爱贴纸哦！ | Welcome to Sticker Home! Open treasure chests on the islands to collect cute stickers! |
| `sticker_home_intro_1` | 欢迎来到贴纸家园！你已经收集了 1 枚贴纸，按确认键听听它说话吧！ | Welcome to Sticker Home! You have 1 sticker. Press O K to play! |
| `sticker_home_intro_2` | 欢迎来到贴纸家园！你已经收集了 2 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 2 stickers. Press O K to play! |
| `sticker_home_intro_3` | 欢迎来到贴纸家园！你已经收集了 3 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 3 stickers. Press O K to play! |
| `sticker_home_intro_4` | 欢迎来到贴纸家园！你已经收集了 4 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 4 stickers. Press O K to play! |
| `sticker_home_intro_5` | 欢迎来到贴纸家园！你已经收集了 5 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 5 stickers. Press O K to play! |
| `sticker_home_intro_6` | 欢迎来到贴纸家园！你已经收集了 6 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 6 stickers. Press O K to play! |
| `sticker_home_intro_7` | 欢迎来到贴纸家园！你已经收集了 7 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 7 stickers. Press O K to play! |
| `sticker_home_intro_8` | 欢迎来到贴纸家园！你已经收集了 8 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 8 stickers. Press O K to play! |
| `sticker_home_intro_9` | 欢迎来到贴纸家园！你已经收集了 9 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 9 stickers. Press O K to play! |
| `sticker_home_intro_10` | 欢迎来到贴纸家园！你已经收集了 10 枚贴纸，按确认键听听它们说话吧！ | Welcome to Sticker Home! You have 10 stickers. Press O K to play! |
| `sticker_home_intro_11` | 欢迎来到贴纸家园！你已经收集了 11 枚贴纸，马上就要集齐啦！ | Welcome to Sticker Home! You have 11 stickers, almost the full collection! |
| `sticker_home_intro_12` | 欢迎来到贴纸家园！太厉害啦，你已经集齐全部 12 枚魔法森林贴纸啦！ | Welcome to Sticker Home! Amazing, you collected all 12 Magic Forest stickers! |
| `sticker_title_rainbow_basket` | 彩虹小果篮 | Rainbow Basket |
| `sticker_title_magic_cauldron` | 魔法颜料锅 | Magic Color Pot |
| `sticker_title_fluffy_sheep` | 咩咩小绵羊 | Fluffy Sheep |
| `sticker_title_bear_trio` | 套娃熊宝宝 | Bear Trio |
| `sticker_title_music_drum` | 叮咚小鼓手 | Happy Drum |
| `sticker_title_peek_bunny` | 躲猫猫小兔 | Peek a Boo Bunny |
| `sticker_title_shape_carpenter` | 巧手小木匠 | Shape Builder |
| `sticker_title_berry_hedgehog` | 果果小刺猬 | Berry Hedgehog |
| `sticker_title_pattern_captain` | 规律小火车长 | Pattern Captain |
| `sticker_title_forest_detective` | 森林小侦探 | Forest Detective |
| `sticker_title_river_captain` | 渡河小船长 | River Boat Captain |
| `sticker_title_maze_explorer` | 迷宫小探险家 | Maze Explorer |
| `sticker_hint_rainbow_basket` | 果园认颜色解锁 | Play Color Orchard |
| `sticker_hint_magic_cauldron` | 混色实验解锁 | Mix Magic Colors |
| `sticker_hint_fluffy_sheep` | 数小羊与比多少解锁 | Count Fluffy Sheep |
| `sticker_hint_bear_trio` | 比大小与分类箱解锁 | Sort Sizes and Boxes |
| `sticker_hint_music_drum` | 木窗听音与节奏解锁 | Play Sound Window |
| `sticker_hint_peek_bunny` | 拨草躲猫猫配对解锁 | Play Peek a Boo |
| `sticker_hint_shape_carpenter` | 圆方三角修补拼图解锁 | Fix Shapes and Wings |
| `sticker_hint_berry_hedgehog` | 刺猬背果与松果阵解锁 | Count Berries and Cones |
| `sticker_hint_pattern_captain` | 开规律小火车接龙解锁 | Drive Pattern Train |
| `sticker_hint_forest_detective` | 影子侦探与树屋数独解锁 | Solve Clues and Sudoku |
| `sticker_hint_river_captain` | 木船凑五凑十渡河解锁 | Sail Make Five and Make Ten |
| `sticker_hint_maze_explorer` | 方向键迷宫与记订单解锁 | Clear Maze and Memory |
| `sticker_locked_rainbow_basket` | 去颜色岛摘果子，打开百宝箱就能获得彩虹小果篮贴纸啦！ | Pick colorful fruits on Color Island and open the treasure chest to unlock Rainbow Basket! |
| `sticker_locked_magic_cauldron` | 去颜色岛玩颜料魔法锅，打开百宝箱就能获得魔法颜料锅贴纸啦！ | Mix colors in the Magic Color Pot and open the chest to unlock this sticker! |
| `sticker_locked_fluffy_sheep` | 去数字岛和小绵羊一起学数数，打开百宝箱就能获得咩咩小绵羊贴纸啦！ | Count sheep on Number Island and open the chest to unlock Fluffy Sheep! |
| `sticker_locked_bear_trio` | 去逻辑岛帮三只小熊排排坐，打开百宝箱就能获得套娃熊宝宝贴纸啦！ | Help the three bears sort by size on Logic Island to unlock Bear Trio! |
| `sticker_locked_music_drum` | 去音乐岛推开奇妙声音木窗，打开百宝箱就能获得叮咚小鼓手贴纸啦！ | Listen closely on Music Island and open the chest to unlock Happy Drum! |
| `sticker_locked_peek_bunny` | 去逻辑岛玩长耳朵躲猫猫与喂胡萝卜，打开百宝箱就能获得躲猫猫小兔贴纸啦！ | Play Peek a Boo and feed Little Bunny on Logic Island to unlock Peek a Boo Bunny! |
| `sticker_locked_shape_carpenter` | 去逻辑岛修好圆轮子、方窗户和对称翅膀，打开百宝箱就能获得巧手小木匠贴纸啦！ | Fix round wheels, square windows, and mirror wings to unlock Shape Builder! |
| `sticker_locked_berry_hedgehog` | 去数字岛帮小刺猬按数背果子、数松果，打开百宝箱就能获得果果小刺猬贴纸啦！ | Help Hedgehog count berries and pinecones on Number Island to unlock Berry Hedgehog! |
| `sticker_locked_pattern_captain` | 去逻辑岛开嘟嘟规律小火车接好车厢，打开百宝箱就能获得规律小火车长贴纸啦！ | Connect the cars on the Pattern Train and open the chest to unlock Pattern Captain! |
| `sticker_locked_forest_detective` | 去逻辑岛找影子线索、闯树屋数独，打开百宝箱就能获得森林小侦探贴纸啦！ | Solve shadow mysteries and Treehouse Sudoku to unlock Forest Detective! |
| `sticker_locked_river_captain` | 去数字岛开渡河小木船凑满五和十，打开百宝箱就能获得渡河小船长贴纸啦！ | Fill the Make Five and Make Ten river boats on Number Island to unlock River Boat Captain! |
| `sticker_locked_maze_explorer` | 去逻辑岛闯方向键迷宫和松鼠小超市，打开百宝箱就能获得迷宫小探险家贴纸啦！ | Guide Bear through the forest maze and Squirrel Shop to unlock Maze Explorer! |
| `num_1` | 一 | One |
| `num_2` | 二 | Two |
| `num_3` | 三 | Three |
| `num_4` | 四 | Four |
| `num_5` | 五 | Five |
| `num_6` | 六 | Six |
| `num_7` | 七 | Seven |
| `num_8` | 八 | Eight |
| `num_9` | 九 | Nine |
| `num_10` | 十 | Ten |
| `island_music` | 音乐岛，推开奇妙声音木窗，听动物、自然与乐器的歌声吧！ | Music Island. Open the sound window and listen to animals, nature, and instruments! |
| `number_hub_welcome` | 欢迎来到数字岛！选一节好玩的数感课开始吧！ | Welcome to Number Island! Pick a fun counting game to begin! |
| `logic_hub_welcome` | 欢迎来到逻辑岛！选一节有趣的思维小剧场开始吧！ | Welcome to Logic Island! Pick a fun puzzle stage to begin! |
| `music_hub_welcome` | 欢迎来到音乐岛！竖起小耳朵，选一扇声音木窗推开吧！ | Welcome to Music Island! Pick a sound window and listen closely! |
| `home_switch_profile` | 切换宝宝档案或年龄段课程 | Switch child profile or age path. |
| `home_stage_start_age_2` | 感官小剧场开启啦！一共 2 小节，按确认键开始探险吧！ | Age two sensory stage! Two fun parts today, press O K to start! |
| `home_stage_start_age_3` | 分类小剧场开启啦！一共 3 小节，按确认键开始探险吧！ | Age three stage! Three fun parts today, press O K to start! |
| `home_stage_start_age_4` | 规律小剧场开启啦！一共 3 小节，按确认键开始探险吧！ | Age four explorer stage! Three fun parts today, press O K to start! |
| `home_stage_start_age_5_6` | 思维小剧场开启啦！一共 3 小节，按确认键开始探险吧！ | Ages five to six logic stage! Three fun parts today, press O K to start! |
| `home_stage_continue_2` | 太棒啦！按确认键继续今天的第 2 小节吧！ | Awesome! Press O K to continue with part two! |
| `home_stage_continue_3` | 马上通关开宝箱啦！按确认键继续今天的第 3 小节吧！ | Almost at the treasure chest! Press O K to continue with part three! |
| `home_stage_done_2` | 今天 2 节课都完成啦！按确认键可以再玩一遍哦！ | All two parts done today! Press O K anytime to play again! |
| `home_stage_done_3` | 今天 3 节课都完成啦！按确认键可以再玩一遍哦！ | All three parts done today! Press O K anytime to play again! |
| `hub_filter_show_all` | 按确认键展开全部年龄段关卡 | Press O K to show all age levels. |
| `hub_filter_age_fit` | 按确认键只看当前年龄段精选课程 | Press O K to show age matched picks. |
| `hub_ahead_confirm_prompt` | 这是后面的课，再按一次确认键也可以提前玩哦！ | This lesson comes later. Press O K again to start anyway! |
| `lang_not_supported` | 当前语言暂不支持这一关哦 | This level is not available in the current language. |
| `bridge_step_1_done` | 第 1 节完成啦！按确认键进入下一节趣味闯关吧！ | Part one complete! Press O K for the next fun stage! |
| `bridge_step_2_done` | 第 2 节完成啦！再闯一关就能开启今日神秘百宝箱咯！ | Part two complete! One more stage to unlock the mystery treasure chest! |
| `eye_care_unlocked` | 验证成功，欢迎回到魔法森林！ | Unlocked! Welcome back to Magic Forest! |
| `profile_select_intro` | 现在是谁在玩呀？选一个宝宝头像，或者进入家长中心查看课程进度地图！ | Who is playing today? Pick a profile or open Parent Center! |
| `profile_create_intro` | 选一个可爱头像和宝宝年龄，就可以创建新档案啦！ | Pick a cute avatar and age to add a child! |
| `profile_gate_intro` | 请爸爸妈妈算一算，验证通过后进入 18 天课程进度地图与档案管理。 | Parent check! Solve the sum to open the 18-day curriculum map. |
| `profile_manage_pick_intro` | 家长管理模式：请选择要修改年龄或删除的宝宝档案。 | Parent mode: pick a profile to edit age or delete. |
| `profile_manage_edit_intro` | 请选择新的年龄保存，或删除该档案。 | Pick a new age to save, or delete this profile. |
| `profile_card_bear_2` | 小熊，2岁 | Bear, Age 2 |
| `profile_card_bear_3` | 小熊，3岁 | Bear, Age 3 |
| `profile_card_bear_4` | 小熊，4岁 | Bear, Age 4 |
| `profile_card_bear_5` | 小熊，5岁 | Bear, Age 5 |
| `profile_card_bear_6` | 小熊，6岁 | Bear, Age 6 |
| `profile_card_sheep_2` | 小羊，2岁 | Sheep, Age 2 |
| `profile_card_sheep_3` | 小羊，3岁 | Sheep, Age 3 |
| `profile_card_sheep_4` | 小羊，4岁 | Sheep, Age 4 |
| `profile_card_sheep_5` | 小羊，5岁 | Sheep, Age 5 |
| `profile_card_sheep_6` | 小羊，6岁 | Sheep, Age 6 |
| `profile_card_apple_2` | 苹果，2岁 | Apple, Age 2 |
| `profile_card_apple_3` | 苹果，3岁 | Apple, Age 3 |
| `profile_card_apple_4` | 苹果，4岁 | Apple, Age 4 |
| `profile_card_apple_5` | 苹果，5岁 | Apple, Age 5 |
| `profile_card_apple_6` | 苹果，6岁 | Apple, Age 6 |
| `profile_card_drum_2` | 鼓手，2岁 | Drummer, Age 2 |
| `profile_card_drum_3` | 鼓手，3岁 | Drummer, Age 3 |
| `profile_card_drum_4` | 鼓手，4岁 | Drummer, Age 4 |
| `profile_card_drum_5` | 鼓手，5岁 | Drummer, Age 5 |
| `profile_card_drum_6` | 鼓手，6岁 | Drummer, Age 6 |
| `plugin_title_color_day1_red_apple` | 红色的苹果 | Red Apple |
| `plugin_title_color_day2_yellow_banana` | 黄色的香蕉 | Yellow Banana |
| `plugin_title_color_review_red_yellow` | 红黄小复习 | Red & Yellow Review |
| `plugin_title_color_day3_blue_berry` | 蓝色的蓝莓 | Blue Blueberry |
| `plugin_title_color_day4_green_pear` | 绿色的小梨 | Green Pear |
| `plugin_title_color_day5_orange_fruit` | 橙色的橘子 | Orange |
| `plugin_title_age2_d09_one_and_many` | 一颗星与许多星 | One & Many Stars |
| `plugin_title_number_day1_one` | 1 只小羊 | 1 Sheep |
| `plugin_title_number_day2_two` | 2 只小羊 | 2 Sheep |
| `plugin_title_age3_d06_hedgehog_take_3` | 小刺猬背 3 颗果 | Hedgehog Takes 3 |
| `plugin_title_number_day3_three` | 3 只小羊 | 3 Sheep |
| `plugin_title_number_review_1_3` | 1到3 小复习 | Review 1–3 |
| `plugin_title_age3_d10_count_4_ducks` | 4 只小鸭排成行 | 4 Little Ducks in a Row |
| `plugin_title_number_day4_four` | 4 只小羊 | 4 Sheep |
| `plugin_title_number_day5_five` | 5 只小羊 | 5 Sheep |
| `plugin_title_age4_d04_pinecone_5_6` | 5 与 6 的松果阵 | 5 & 6 Pinecones |
| `plugin_title_age4_d06_number_conserve` | 松果排宽还是一样多 | Same Count, Wide or Tight! |
| `plugin_title_age4_d10_compare_7_8` | 7 与 8 的果子摊 | 7 & 8 Fruit Stalls |
| `plugin_title_age56_d01_boat_split_5` | 5 座小木船凑满员 | Make-5 River Boat |
| `plugin_title_age56_d05_boat_subtract` | 小木船下船减法记 | Hop-Ashore Subtraction |
| `plugin_title_age56_d08_boat_make_10` | 双船凑 8 与凑 10 | Make-8 & Make-10 Boats |
| `plugin_title_age56_d12_magic_academy` | 魔法学院毕业礼 | Magic Academy Graduation |
| `plugin_title_age2_d01_peek_ears` | 长耳朵躲猫猫 | Long-Eared Peek-a-Boo |
| `plugin_title_age2_d03_feed_carrot` | 小兔子吃胡萝卜 | Feed Bunny a Carrot |
| `plugin_title_age2_d07_peek_tails` | 大尾巴藏哪儿了 | Whose Fluffy Tail? |
| `plugin_title_age2_d10_wear_hat_shoes` | 宝宝穿鞋戴帽 | Put On Hat & Shoes |
| `plugin_title_age2_d12_toddler_gala` | 森林周岁游园会 | Forest Toddler Gala |
| `plugin_title_age3_d01_round_wheel` | 咕噜噜的圆轮子 | Rolling Round Wheels |
| `plugin_title_age3_d04_square_window` | 四四方方的窗户 | Square Cabin Window |
| `plugin_title_age3_d05_toy_fruit_sort` | 玩具水果分分家 | Sort Toys & Fruits |
| `plugin_title_age3_d07_triangle_roof` | 尖尖角的三角形 | Pointy Triangle Roof |
| `plugin_title_age3_d08_up_down_in_out` | 树上小鸟屋里狗 | Up, Down, Inside & Out |
| `plugin_title_age3_d11_rainy_outfit` | 下雨天穿什么呀 | Dress for the Weather |
| `plugin_title_age4_d01_balloon_patch` | 热气球双色补丁 | Balloon Color-Shape Patch |
| `plugin_title_age4_d03_train_ab` | 嘟嘟火车 AB 接龙 | Choo-Choo AB Train |
| `plugin_title_age4_d05_shadow_detective` | 谁的影子藏树后 | Forest Shadow Detective |
| `plugin_title_age4_d07_train_aabb` | 小火车 AABB 变奏 | AABB Pattern Train |
| `plugin_title_age4_d08_missing_puzzle` | 缺失一角的绘本画 | Missing Picture Piece |
| `plugin_title_age4_d09_seed_story_order` | 小种子发芽记 | Little Seed Story Order |
| `plugin_title_age4_d11_triple_attribute` | 大小形状三合一 | Size, Color & Shape Match |
| `plugin_title_age4_d12_rainbow_captain` | 彩虹列车长毕业秀 | Rainbow Train Captain |
| `plugin_title_age56_d02_forest_maze` | 森林寻宝走迷宫 | D-Pad Forest Maze |
| `plugin_title_age56_d03_sudoku_2x2` | 树屋 2×2 捉迷藏 | 2×2 Treehouse Sudoku |
| `plugin_title_age56_d04_butterfly_mirror` | 蝴蝶翅膀画对称 | Butterfly Mirror Wings |
| `plugin_title_age56_d06_shop_memory` | 松鼠店员记订单 | Squirrel Shop Memory |
| `plugin_title_age56_d07_sudoku_3x3` | 树屋 3×3 大推理 | 3×3 Treehouse Sudoku |
| `plugin_title_age56_d09_shape_compose` | 积木翻转拼新形 | Flip & Combine Shapes |
| `plugin_title_age56_d10_clue_elimination` | 神秘朋友排除法 | Mystery Friend Clues |
| `plugin_title_age56_d11_code_bear_3step` | 小熊编程三步走 | 3-Step Coding Bear |
| `plugin_title_logic_sort_big` | 认识大 | Meet Big |
| `plugin_title_logic_sort_medium_small` | 中和小 | Medium & Small |
| `plugin_title_logic_sort_lineup` | 大中小排队 | Line Them Up |
| `plugin_title_age2_d02_red_apple` | 红彤彤的大苹果 | Bright Red Apple |
| `plugin_title_age2_d04_yellow_banana` | 黄澄澄的小香蕉 | Sunny Yellow Banana |
| `plugin_title_age2_d05_big_umbrella` | 大象的大雨伞 | Big Umbrella for Elephant |
| `plugin_title_age2_d06_red_yellow_party` | 红黄果篮小派对 | Red & Yellow Party |
| `plugin_title_age2_d08_blue_berry` | 蓝莹莹的蓝莓果 | Sweet Blueberries |
| `plugin_title_age3_d02_count_1_2` | 敲木屋叫 1 和 2 | Knock & Count 1 and 2 |
| `plugin_title_age3_d03_green_pear` | 绿草地与绿小梨 | Green Meadow & Pear |
| `plugin_title_age3_d09_orange_tangerine` | 暖洋洋的橙橘子 | Juicy Orange Tangerine |
| `plugin_title_age3_d12_three_bears_size` | 三只小熊比高矮 | Three Bears Size Order |
| `plugin_title_age4_d02_color_mix_pot` | 红黄变橙魔法锅 | Magic Color Mixing Pot |
| `plugin_title_age2_d11_who_knocks_bark` | 谁在敲门汪汪叫 | Who Goes Woof? |
| `plugin_title_age2_sound_animals` | 动物叫声屋 | Animal Sound Window |
| `plugin_title_age2_sound_weather` | 雨声雷声小木窗 | Rain & Thunder Window |
| `plugin_title_age2_sound_vehicles` | 呜呜嘀嘀交通屋 | Choo-Choo & Beep-Beep |
| `plugin_title_age3_sound_tempo` | 快快鼓与慢慢鼓 | Fast & Slow Drumbeats |
| `plugin_title_age3_sound_pitch` | 高音鸟与低音熊 | High Bird & Low Bear |
| `plugin_title_age4_rhythm_echo` | 节奏回声小拍手 | Rhythm Pattern Echo |
| `plugin_title_color_hub_balloon_patch` | 热气球双色补丁 | Balloon Color-Shape Patch |
| `plugin_title_color_hub_rainbow_corner` | 彩虹圆环补拼图 | Rainbow Ring Puzzle |
| `plugin_title_color_hub_triple_color` | 大小颜色三合一 | Size, Color & Shape Match |
| `plugin_title_color_hub_rainbow_train` | 彩虹三色规律车 | Rainbow Color Train |
| `plugin_title_color_hub_butterfly_mirror` | 彩蝶对称花翅膀 | Color Mirror Butterfly |
| `plugin_title_color_fruit_detective` | 果子小侦探 | Fruit Detective |
| `plugin_title_color_mix_cauldron` | 颜料魔法锅 | Magic Color Pot |
| `plugin_title_number_compare_more` | 比一比谁更多 | More or Less |
| `plugin_title_music_instrument_quiz` | 听音辨乐器 | Guess the Instrument |
| `plugin_title_ext_summer_colors_example` | 夏日色彩示例包 | Summer Colors Pack |
| `plugin_title_age2_d13_purple_grape` | 紫莹莹的甜葡萄 | Sweet Purple Grapes |
| `plugin_title_age2_d14_farm_chorus` | 热闹农场合唱窗 | Happy Farm Chorus |
| `plugin_title_age2_d15_pink_strawberry` | 粉嫩嫩的甜草莓 | Sweet Pink Strawberry |
| `plugin_title_age2_d16_forest_treats` | 森林野餐小衣橱 | Forest Picnic & Closet |
| `plugin_title_age2_d17_purple_pink_basket` | 紫粉甜果小果篮 | Purple & Pink Basket |
| `plugin_title_age2_d18_wind_car_parade` | 风雨车船大巡游 | Weather & Vehicle Parade |
| `plugin_title_age3_d13_purple_pink_orchard` | 紫葡萄与粉草莓 | Purple Grape & Pink Berry |
| `plugin_title_age3_d14_five_sheep_meadow` | 5 只小羊站一排 | 5 Sheep in a Row |
| `plugin_title_age3_d15_shape_workshop` | 形状木匠大工坊 | Master Shape Workshop |
| `plugin_title_age3_d16_tempo_pitch_concert` | 快慢高低音乐会 | Tempo & Pitch Concert |
| `plugin_title_age3_d17_rainbow_seven_fruits` | 七色彩虹大果园 | Seven-Color Rainbow Orchard |
| `plugin_title_age3_d18_little_steward_gala` | 生活空间大管家 | Little Space Steward |
| `plugin_title_age4_d13_sheep_6_7_pasture` | 双排牧场 6 与 7 | 6 & 7 Sheep Pasture |
| `plugin_title_age4_d14_master_alchemy_pot` | 大魔法师炼金锅 | Master Alchemy Cauldron |
| `plugin_title_age4_d15_life_cycle_trilogy` | 生命成长三部曲 | Life Cycle Trilogy |
| `plugin_title_age4_d16_pasture_compare_plus` | 双牧场比多少挑战 | Pasture More-or-Equal |
| `plugin_title_age4_d17_fruit_stall_gala` | 丰收五格果摊秀 | Harvest Five-Frame Gala |
| `plugin_title_age4_d18_detective_grad_show` | 森林大侦探毕业秀 | Forest Detective Finale |
| `plugin_title_age56_d13_sheep_8_9_meadow` | 丰收牧场 8 与 9 | 8 & 9 Sheep Meadow |
| `plugin_title_age56_d14_boat_subtract_10` | 十格大船靠岸减法 | Ten-Seat Boat Subtraction |
| `plugin_title_age56_d15_ten_sheep_full` | 十全十美 10 只羊 | Full Ten-Sheep Pasture |
| `plugin_title_age56_d16_pasture_equal_more` | 大牧场多少与相等 | Big Pasture More & Equal |
| `plugin_title_age56_d17_treehouse_master_cup` | 树屋逻辑大师赛 | Treehouse Logic Master Cup |
| `plugin_title_age56_d18_orchestra_grad_gala` | 魔法森林毕业盛典 | Magic Forest Grand Finale |
| `plugin_title_color` | 颜色岛 | Color Island |
| `plugin_title_color_day6_purple_grape` | 紫色的葡萄 | Purple Grape |
| `plugin_title_color_day7_pink_strawberry` | 粉色的小草莓 | Pink Strawberry |
| `plugin_title_color_match_level1_pack` | 双色果园入门包 | Two-Color Starter Pack |
| `plugin_title_color_match_level2_pack` | 多彩果园进阶包 | Multi-Color Course Pack |
| `plugin_title_color_mix_master` | 大师炼金魔法锅 | Master Paint Cauldron |
| `plugin_title_color_rainbow_seven` | 七色彩虹大果园 | Rainbow Seven Orchard |
| `plugin_title_color_review_purple_pink` | 紫粉甜果复习 | Purple & Pink Review |
| `plugin_title_ext_color_orchard_feast` | 丰收七彩果园（外置包） | Harvest Rainbow Orchard |
| `plugin_title_ext_music_forest_symphony` | 星空森林交响夜（外置包） | Starry Forest Symphony |
| `plugin_title_ext_number_pasture_party` | 双排牧场数羊派对（外置包） | Pasture Sheep Party |
| `plugin_title_logic` | 逻辑岛 | Logic Island |
| `plugin_title_logic_three_bears_full` | 三只小熊全集挑战 | Three Bears Full Pack |
| `plugin_title_number` | 数字岛 | Number Island |
| `plugin_title_number_compare_challenge` | 双排牧场比多少 | Big Pasture Compare |
| `plugin_title_number_day10_ten` | 10 只小羊满牧场 | 10 Sheep Meadow |
| `plugin_title_number_day6_7` | 6 与 7 只小羊 | 6 & 7 Sheep |
| `plugin_title_number_day8_9` | 8 与 9 只小羊 | 8 & 9 Sheep |
| `plugin_title_number_sheep_count_full` | 小羊牧场三章闯关 | Sheep Meadow 3-Chapter |
| `plugin_title_sound_farm_chorus` | 热闹农场合唱窗 | Happy Farm Chorus |
| `plugin_title_sound_nature_vehicle_mix` | 风雨车船听音窗 | Weather & Vehicle Sounds |
| `plugin_title_sound_tempo_pitch_mix` | 快慢高低音乐会 | Tempo & Pitch Concert |
| `plugin_title_music_forest_concert` | 森林乐团大合奏 | Forest Orchestra Concert |

## 1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `peek_ears_intro` | 草丛动呀动，露出一对长耳朵！按一下确认键，拨开草丛看看是谁藏在里面吧！ | The bush is wiggling with two long ears! Press O K to peek inside! |
| `peek_tails_intro` | 咦，大树后面露出一条蓬松的大尾巴！按确认键看看是谁藏起来啦！ | Look, a big fluffy tail is peeking out! Press O K to see who is hiding! |
| `peek_feed_intro` | 小兔子的肚子咕噜噜叫啦！按一下确认键，喂它吃香甜的大胡萝卜吧！ | Little Bunny is hungry! Press O K to feed Bunny a sweet orange carrot! |
| `peek_wear_intro` | 太阳出来啦，按一下确认键，帮小熊戴好漂亮的小太阳帽出门玩吧！ | The sun is shining! Press O K to put the cute sun hat on Little Bear! |
| `peek_gala_intro` | 森林游园会开始啦！按一下确认键，跟小动物好朋友们打个招呼吧！ | Welcome to the Forest Gala! Press O K to say hello to our animal friends! |
| `peek_reveal_done` | 哇！找到了！再按一次确认键，轮到你来找好朋友咯！ | Yay, found you! Press O K again, now it is your turn to play! |
| `peek_ears_g1_prompt` | 跟着小箭头，按确认键把长耳朵小兔子找出来吧！ | Follow the arrow and find Bunny's long ears! |
| `peek_ears_q1_prompt` | 小兔子又躲起来啦，找找哪丛草露出了长耳朵？ | Which bush shows Bunny's long ears? |
| `peek_feed_g1_prompt` | 小兔子肚子咕咕叫，按确认键喂它吃香脆胡萝卜吧！ | Feed hungry Bunny the crunchy carrot! |
| `peek_feed_q1_prompt` | 小猴子来啦，它最爱吃黄澄澄的香蕉，快选给它吧！ | Monkey loves yellow bananas! Pick the banana! |
| `peek_tails_g1_prompt` | 看！蓬松的大尾巴是小松鼠的，按确认键找它出来吧！ | Find the squirrel's big fluffy tail! |
| `peek_tails_q1_prompt` | 喵呜！哪丛草后面藏着小猫咪的花纹尾巴呀？ | Meow! Which bush has Kitty's striped tail? |
| `peek_wear_g1_prompt` | 大太阳出来啦，给小熊头上戴好小黄帽吧！ | Put the sunny hat on Bear's head! |
| `peek_wear_q1_prompt` | 要出门踩草地啦，小脚丫应该穿哪双小红鞋呢？ | Pick the red shoes for Bear's feet! |
| `peek_opt_rabbit` | 长耳朵小兔子 | Little Bunny |
| `peek_opt_bear` | 圆耳朵小熊 | Little Bear |
| `peek_opt_squirrel` | 大尾巴小松鼠 | Fluffy Squirrel |
| `peek_opt_cat` | 花尾巴小猫咪 | Little Kitty |
| `peek_opt_carrot` | 香脆胡萝卜 | Crunchy Carrot |
| `peek_opt_banana` | 甜甜黄香蕉 | Sweet Banana |
| `peek_opt_block` | 硬硬的木积木 | Wooden Block |
| `peek_opt_hat` | 遮阳小黄帽 | Sunny Hat |
| `peek_opt_shoes` | 漂亮小红鞋 | Red Shoes |
| `peek_ears_q2_prompt` | 圆圆的小耳朵露出来啦，哪丛草后藏着小熊？ | Round little ears are peeking out! Which bush hides Little Bear? |
| `peek_ears_q3_prompt` | 尖尖的三角耳朵动呀动，哪丛草后是小猫咪？ | Pointy triangle ears are wiggling! Which bush hides Little Kitty? |
| `peek_feed_q2_prompt` | 汪汪！小花狗饿啦，快把香香的肉骨头喂给它吧！ | Woof! Puppy is hungry! Pick the tasty bone for Puppy! |
| `peek_feed_q3_prompt` | 小松鼠来找吃的啦，它最爱啃哪颗小松果呢？ | Fluffy Squirrel is hungry! Pick the crunchy pinecone for Squirrel! |
| `peek_tails_q2_prompt` | 圆滚滚像雪球一样的短尾巴，是哪只小兔子藏起来啦？ | A fluffy white cotton tail is peeking out! Which bush hides Little Bunny? |
| `peek_wear_q2_prompt` | 小手有点冷飕飕，快给小熊戴上暖和的小手套吧！ | Bear's paws feel chilly! Pick the warm mittens for Bear's hands! |
| `peek_opt_puppy` | 摇尾巴小花狗 | Happy Puppy |
| `peek_opt_bone` | 香香肉骨头 | Tasty Bone |
| `peek_opt_pinecone` | 香脆小松果 | Crunchy Pinecone |
| `peek_opt_mittens` | 暖和小手套 | Warm Mittens |
| `peek_feed_q0_prompt` | 小兔子肚子咕咕叫，按确认键喂它吃香脆胡萝卜吧！ | Feed hungry Bunny the crunchy carrot! |
| `peek_tails_q0_prompt` | 看！蓬松的大尾巴是小松鼠的，按确认键找它出来吧！ | Find the squirrel's big fluffy tail! |
| `peek_wear_q0_prompt` | 大太阳出来啦，给小熊头上戴好小黄帽吧！ | Put the sunny hat on Bear's head! |

## 2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `sound_window_intro` | 竖起小耳朵仔细听！木窗后面是谁在发声呀？按确认键推开窗户看看吧！ | Listen closely! Who is making sounds behind the wooden window? Press O K to open it! |
| `sound_clue_puppy` | 汪！汪汪！是谁在门后叫呀？ | Woof! Woof woof! Who is knocking at the door? |
| `sound_clue_kitten` | 喵，喵，是谁在窗边唱歌呀？ | Meow, meow! Who is singing by the window? |
| `sound_clue_duck` | 嘎、嘎、嘎！是谁摇摇摆摆走过来啦？ | Quack, quack, quack! Who is waddling over? |
| `sound_clue_rain` | 滴答、滴答、哗啦啦！听，窗外下小雨啦！ | Pitter patter, drip drop! Listen to the gentle rain! |
| `sound_clue_thunder` | 轰隆隆！是谁在天上打大鼓呀？ | Rumble boom! Hear the big thunder cloud in the sky! |
| `sound_clue_train` | 呜，呜，咔嚓咔嚓！是谁开过来啦？ | Choo choo! Chugga chugga! Which vehicle is coming? |
| `sound_clue_car` | 嘀嘀！嘀嘀！马路上是谁在按小喇叭呀？ | Beep beep! Beep beep! Who is honking on the road? |
| `sound_clue_fast_drum` | 咚咚咚咚！敲得又快又欢快，选快快小兔鼓！ | Fast drumbeats! Pick Fast Bunny! |
| `sound_clue_slow_drum` | 咚，咚，一步一步慢慢敲，选慢慢乌龟鼓！ | Slow, steady beats! Pick Slow Turtle! |
| `sound_clue_high_bird` | 啾啾啾！尖尖细细的高音，是树梢的小鸟！ | High, bright notes! Is it Bird or Bear? |
| `sound_clue_low_bear` | 嗡，嗡，粗粗厚厚的低音，是大熊的低音号！ | Deep, low notes! Is it Bird or Bear? |
| `sound_clue_rhythm_ssl` | 听节奏：两下短、一下长，哒、哒、嗒！ | Listen: short, short, loooong! |
| `sound_clue_rhythm_lss` | 听节奏：一下长、两下短，嗒，哒、哒！ | Listen: loooong, short, short! |
| `sound_opt_puppy_bark` | 小花狗 | Puppy |
| `sound_opt_kitten_meow` | 小花猫 | Kitten |
| `sound_opt_duck_quack` | 小黄鸭 | Duckling |
| `sound_opt_rain_drop` | 淅沥小雨 | Gentle Rain |
| `sound_opt_thunder_cloud` | 轰隆雷云 | Thunder Cloud |
| `sound_opt_train_whistle` | 蒸汽小火车 | Choo Choo Train |
| `sound_opt_car_beep` | 红色小汽车 | Little Red Car |
| `sound_opt_fast_bunny_drum` | 快快小兔鼓 | Fast Bunny Beats |
| `sound_opt_slow_turtle_drum` | 慢慢乌龟鼓 | Slow Turtle Beats |
| `sound_opt_high_bird_note` | 高音小鸟 | High Bird Song |
| `sound_opt_low_bear_note` | 低音大熊 | Low Bear Tuba |
| `sound_opt_rhythm_short_short_long` | 哒、哒、嗒 | Ta Ta Taaa |
| `sound_opt_rhythm_long_short_short` | 嗒、哒、哒 | Taaa Ta Ta |
| `sound_open_puppy_bark` | 咔嚓推开窗，原来是小花狗！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Puppy! Press O K to play! |
| `sound_open_kitten_meow` | 咔嚓推开窗，原来是小花猫！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Kitten! Press O K to play! |
| `sound_open_duck_quack` | 咔嚓推开窗，原来是小黄鸭！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Duckling! Press O K to play! |
| `sound_open_rain_drop` | 咔嚓推开窗，原来是淅沥小雨！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Gentle Rain! Press O K to play! |
| `sound_open_thunder_cloud` | 咔嚓推开窗，原来是轰隆雷云！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Thunder Cloud! Press O K to play! |
| `sound_open_train_whistle` | 咔嚓推开窗，原来是蒸汽小火车！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Choo Choo Train! Press O K to play! |
| `sound_open_car_beep` | 咔嚓推开窗，原来是红色小汽车！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Little Red Car! Press O K to play! |
| `sound_open_fast_bunny_drum` | 咔嚓推开窗，原来是快快小兔鼓！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Fast Bunny Beats! Press O K to play! |
| `sound_open_slow_turtle_drum` | 咔嚓推开窗，原来是慢慢乌龟鼓！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Slow Turtle Beats! Press O K to play! |
| `sound_open_high_bird_note` | 咔嚓推开窗，原来是高音小鸟！再按一次确认键开始听音闯关吧！ | Open the shutters, it's High Bird Song! Press O K to play! |
| `sound_open_low_bear_note` | 咔嚓推开窗，原来是低音大熊！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Low Bear Tuba! Press O K to play! |
| `sound_open_rhythm_short_short_long` | 咔嚓推开窗，原来是哒哒嗒节奏卡！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Ta Ta Taaa! Press O K to play! |
| `sound_open_rhythm_long_short_short` | 咔嚓推开窗，原来是嗒哒哒节奏卡！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Taaa Ta Ta! Press O K to play! |
| `music_quiz_intro_prompt` | 仔细听，刚才唱歌的是哪种乐器呀？按左右键选出它，再按确认键吧！ | Listen closely! Which instrument just sang? Use Left and Right to pick it, then press OK! |
| `music_quiz_round_prompt` | 再听一听，这次是哪种乐器在唱歌呀？ | Listen again! Which instrument is singing now? |
| `music_opt_drum` | 小鼓 | Drum |
| `music_opt_piano` | 小钢琴 | Piano |
| `music_opt_bell` | 小摇铃 | Bell |
| `sound_clue_sheep` | 咩，咩！是谁在草地上叫呀？ | Baa, baa! Who is calling on the meadow? |
| `sound_clue_frog` | 呱呱、呱呱！荷叶上是谁在唱歌呀？ | Ribbit, ribbit! Who is singing on the lily pad? |
| `sound_clue_wind` | 呼，沙沙沙！是谁吹动了小树叶呀？ | Whoosh, rustle! Hear the gentle wind blowing! |
| `sound_clue_firetruck` | 哔呜，哔呜！是谁拉响警笛出发去帮忙啦？ | Wee woo, wee woo! Which rescue truck is rushing out? |
| `sound_clue_boat` | 嘟，嘟！水面上是谁吹响低沉的汽笛呀？ | Toot, toot! Which boat is blowing its deep horn on the water? |
| `sound_clue_rhythm_sls` | 听节奏：一下短、一下长、一下短，哒、嗒、哒！ | Listen: short, loooong, short! |
| `sound_opt_sheep_baa` | 小绵羊 | Fluffy Sheep |
| `sound_opt_frog_ribbit` | 小青蛙 | Green Frog |
| `sound_opt_wind_breeze` | 呼呼微风 | Gentle Breeze |
| `sound_opt_fire_truck_siren` | 消防车 | Fire Truck |
| `sound_opt_boat_horn` | 大轮船 | Big Steamboat |
| `sound_opt_rhythm_short_long_short` | 哒、嗒、哒 | Ta Taaa Ta |
| `sound_open_sheep_baa` | 咔嚓推开窗，原来是小绵羊！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Fluffy Sheep! Press O K to play! |
| `sound_open_frog_ribbit` | 咔嚓推开窗，原来是小青蛙！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Green Frog! Press O K to play! |
| `sound_open_wind_breeze` | 咔嚓推开窗，原来是呼呼微风！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Gentle Breeze! Press O K to play! |
| `sound_open_fire_truck_siren` | 咔嚓推开窗，原来是消防车！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Fire Truck! Press O K to play! |
| `sound_open_boat_horn` | 咔嚓推开窗，原来是大轮船！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Big Steamboat! Press O K to play! |
| `sound_open_rhythm_short_long_short` | 咔嚓推开窗，原来是哒嗒哒节奏卡！再按一次确认键开始听音闯关吧！ | Open the shutters, it's Ta Taaa Ta! Press O K to play! |

## 3. 果园采摘与魔法混色锅 (COLOR_LAB)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `color_orchard_shake_invite` | 小熊来到果园啦！按一下确认键，摇一摇大果树吧！ | Bear is in the orchard! Press O K to shake the fruit tree! |
| `item_red_apple` | 红色的苹果 | Red Apple |
| `item_yellow_banana` | 黄色的香蕉 | Yellow Banana |
| `item_blue_berry` | 蓝色的蓝莓 | Blue Blueberry |
| `item_green_pear` | 绿色的小梨 | Green Pear |
| `item_orange_fruit` | 橙色的橘子 | Orange |
| `item_purple_grape` | 紫色的葡萄 | Purple Grape |
| `item_pink_strawberry` | 粉色的小草莓 | Pink Strawberry |
| `cm_repo_q1` | 看，这是红色！红彤彤的大苹果。 | Look, this is red! A bright red apple. |
| `cm_repo_q2` | 比一比：绿小梨不是红色；圆圆的红苹果，才是红色！ | Compare: the green pear is not red, the round red apple is red! |
| `q_color_red` | 跟着小箭头试一试！按确认键，把红色的苹果放进果篮吧！ | Follow the arrow! Press O K to put the red apple in the basket! |
| `cm_repo_q4` | 按右键移过去，把红色的苹果放进果篮吧！ | Press Right to find the red apple, then press O K! |
| `cm_repo_q5` | 看，这是黄色！黄澄澄的弯香蕉。 | Look, this is yellow! A curved yellow banana. |
| `cm_repo_q6` | 跟着小箭头，把黄色的香蕉放进果篮吧！ | Follow the arrow and put the yellow banana in the basket! |
| `cm_repo_q7` | 小测验来啦！哪一个是红色的苹果？ | Quiz time! Which one is the red apple? |
| `paint_opt_orange` | 橙色 | Orange |
| `paint_opt_green` | 绿色 | Green |
| `paint_opt_purple` | 紫色 | Purple |
| `mix_pour_red_1` | 一起来做变色实验！按一下确认键，先把红色倒进魔法锅吧！ | Let's mix magic paint! Press O K to pour Red into the pot! |
| `mix_pour_blue_1` | 一起来做变色实验！按一下确认键，先把蓝色倒进魔法锅吧！ | Let's mix magic paint! Press O K to pour Blue into the pot! |
| `mix_pour_yellow_2` | 哇！再按一下确认键，把黄色也倒进去，看看会变成什么颜色！ | Great! Now press O K to pour Yellow in and watch the magic! |
| `mix_pour_blue_2` | 哇！再按一下确认键，把蓝色也倒进去，看看会变成什么颜色！ | Great! Now press O K to pour Blue in and watch the magic! |
| `mix_success_orange` | 太棒啦！红色加黄色变成了橙色！ | Awesome! Red plus Yellow makes Orange! |
| `mix_success_green` | 太棒啦！蓝色加黄色变成了绿色！ | Awesome! Blue plus Yellow makes Green! |
| `mix_success_purple` | 太棒啦！红色加蓝色变成了紫色！ | Awesome! Red plus Blue makes Purple! |
| `paint_opt_red` | 红色 | Red |
| `paint_opt_yellow` | 黄色 | Yellow |
| `paint_opt_blue` | 蓝色 | Blue |
| `paint_opt_pink` | 粉色 | Pink |
| `color_daily_pink_ch_ch01_title` | 粉色的草莓 | Pink Strawberry |
| `cm_daily_purple_q1` | 先复习紫色，一串紫莹莹的甜葡萄！ | First review purple, a sweet bunch of purple grapes! |
| `cm_daily_pink_q1` | 再复习粉色，一颗粉嫩嫩的甜草莓！ | Next review pink, a sweet pink strawberry! |
| `q_color_purple` | 请找出紫色的葡萄！ | Find the purple grapes! |
| `q_color_pink` | 请找出粉色的草莓！ | Find the pink strawberry! |
| `q_color_orange` | 请找出橙色的橘子！ | Find the orange! |
| `q_color_yellow` | 请找出黄色的香蕉！ | Find the yellow banana! |
| `q_color_green` | 请找出绿色的小梨！ | Find the green pear! |
| `q_color_blue` | 请找出蓝色的蓝莓！ | Find the blue blueberry! |
| `cm_course_red_yellow_review_q1` | 先回想红色！红彤彤的大苹果。 | Remember red! A bright red apple. |
| `cm_course_red_yellow_review_q2` | 再回想黄色！黄澄澄的弯香蕉。 | Remember yellow! A curved yellow banana. |
| `cm_course_red_yellow_review_q3` | 小复习！哪一个是红色的苹果？ | Review! Which one is the red apple? |
| `cm_course_red_yellow_review_q4` | 再找黄色！哪一个是黄香蕉？ | Now yellow! Which one is the yellow banana? |
| `cm_daily_blue_berry_q1` | 今天认识蓝色！看，像天空一样的蓝色小蓝莓！ | Today let's meet Blue! Look, sweet blue blueberries! |
| `cm_daily_blue_berry_q2` | 比一比：黄香蕉不是蓝色；圆圆的小蓝莓，才是蓝色！ | Compare: the yellow banana is not blue — the blueberry is blue! |
| `cm_daily_blue_berry_q3` | 跟着小箭头试一试！按确认键，选蓝色的蓝莓吧！ | Follow the arrow! Press OK to pick the blue blueberry! |
| `cm_daily_blue_berry_q4` | 小蓝莓跑到右边啦！按右键移过去，再按确认键！ | The blueberry moved right! Press Right, then press OK! |
| `cm_daily_blue_berry_q5` | 轮到宝宝自己找啦！哪一个是蓝色的蓝莓？ | Your turn! Which one is the blue blueberry? |
| `cm_daily_blue_berry_q6` | 最后一题！三个果子里，把蓝色的蓝莓找出来吧！ | Last one! Out of the three fruits, find the blue blueberry! |
| `cm_daily_green_pear_q1` | 今天认识绿色！看，像小草一样的绿色小梨！ | Today let's meet Green! Look, a fresh green pear! |
| `cm_daily_green_pear_q2` | 比一比：红苹果不是绿色；可爱的小梨，才是绿色！ | Compare: the red apple is not green — the pear is green! |
| `cm_daily_green_pear_q3` | 跟着小箭头试一试！按确认键，选绿色的小梨吧！ | Follow the arrow! Press OK to pick the green pear! |
| `cm_daily_green_pear_q4` | 绿小梨跑到右边啦！按右键移过去，再按确认键！ | The green pear moved right! Press Right, then press OK! |
| `cm_daily_green_pear_q5` | 轮到宝宝自己找啦！哪一个是绿色的小梨？ | Your turn! Which one is the green pear? |
| `cm_daily_green_pear_q6` | 最后一题！三个果子里，把绿色的小梨找出来吧！ | Last one! Out of the three fruits, find the green pear! |
| `cm_daily_orange_fruit_q1` | 今天认识橙色！看，酸酸甜甜的橙色大橘子！ | Today let's meet Orange! Look, a juicy round orange! |
| `cm_daily_orange_fruit_q2` | 比一比：弯香蕉是黄色；圆圆的大橘子，才是橙色！ | Compare: the banana is yellow — the round orange is orange! |
| `cm_daily_orange_fruit_q3` | 跟着小箭头试一试！按确认键，选橙色的橘子吧！ | Follow the arrow! Press OK to pick the orange! |
| `cm_daily_orange_fruit_q4` | 大橘子跑到右边啦！按右键移过去，再按确认键！ | The orange moved right! Press Right, then press OK! |
| `cm_daily_orange_fruit_q5` | 轮到宝宝自己找啦！哪一个是橙色的橘子？ | Your turn! Which one is the orange? |
| `cm_daily_orange_fruit_q6` | 最后一题！三个果子里，把橙色的橘子找出来吧！ | Last one! Out of the three fruits, find the orange! |
| `cm_daily_pink_q2` | 戴着绿叶小帽的粉草莓真可爱！再按确认键开始找一找吧！ | Cute pink strawberry with a green leaf cap! Press OK to start! |
| `cm_daily_purple_q2` | 圆溜溜的紫葡萄真漂亮！再按一下确认键记住紫色吧！ | Round purple grapes look so yummy! Press OK again to remember purple! |
| `cm_daily_red_apple_q1` | 今天认识红色！看，这是红色，红彤彤的大苹果！ | Today let's meet Red! Look, a bright red apple! |
| `cm_daily_red_apple_q2` | 比一比：绿小梨不是红色；圆圆的红苹果，才是红色！ | Compare: the green pear is not red — the red apple is red! |
| `cm_daily_red_apple_q4` | 红苹果跑到右边啦！按右键移过去，再按确认键！ | The red apple moved right! Press Right, then press OK! |
| `cm_daily_red_apple_q5` | 轮到宝宝自己找啦！哪一个是红色的苹果？ | Your turn! Which one is the red apple? |
| `cm_daily_red_apple_q6` | 最后一题！三个果子里，把红色的苹果找出来吧！ | Last one! Out of the three fruits, find the red apple! |
| `cm_daily_yellow_banana_q1` | 今天认识黄色！看，这是黄色，弯弯的黄香蕉！ | Today let's meet Yellow! Look, a bright yellow banana! |
| `cm_daily_yellow_banana_q2` | 比一比：红苹果不是黄色；弯弯的黄香蕉，才是黄色！ | Compare: the red apple is not yellow — the banana is yellow! |
| `cm_daily_yellow_banana_q3` | 跟着小箭头试一试！按确认键，选黄色的香蕉吧！ | Follow the arrow! Press OK to pick the yellow banana! |
| `cm_daily_yellow_banana_q4` | 黄香蕉跑到右边啦！按右键移过去，再按确认键！ | The yellow banana moved right! Press Right, then press OK! |
| `cm_daily_yellow_banana_q5` | 轮到宝宝自己找啦！哪一个是黄色的香蕉？ | Your turn! Which one is the yellow banana? |
| `cm_daily_yellow_banana_q6` | 最后一题！三个果子里，把黄色的香蕉找出来吧！ | Last one! Out of the three fruits, find the yellow banana! |
| `cm_detective_ch01_q1` | 四种颜色里，只有蓝莓是蓝色的！ | Only the blueberry is blue! |
| `cm_detective_ch01_q2` | 橘子在中间：比红浅、比黄深！ | Orange is between red and yellow! |
| `cm_detective_ch01_q3` | 草莓尖尖的，颜色是可爱的粉色！ | Strawberries are pointy and pink! |
| `cm_detective_ch02_q4` | 小梨绿绿的，像小树丛！ | The pear is green like leaves! |
| `cm_detective_ch02_q5` | 好多小圆球连在一起的是葡萄！ | Many purple balls—that's grapes! |
| `cm_detective_ch02_q6` | 弯弯亮亮黄色，就是香蕉！ | Curvy bright yellow—banana! |
| `cm_level1_ch01_q2` | 比一比：绿小梨不是红色；圆溜溜的红苹果，才是红色！ | Let's compare: the green pear is not red — the round red apple is red! |
| `cm_level1_ch01_q4` | 这次红苹果跑到右边啦！按右键移过去，再按确认键吧！ | Now the red apple moved to the right! Press Right to find it, then press OK! |
| `cm_level1_ch02_q5` | 看，这是黄色！黄澄澄的弯香蕉。 | Look, this is yellow! A bright curved yellow banana. |
| `cm_level1_ch02_q6` | 比一比：红苹果不是黄色；弯弯的黄香蕉，才是黄色！ | Let's compare: the red apple is not yellow — the curved banana is yellow! |
| `cm_level1_ch02_q7` | 跟着小箭头试一试！按确认键，把黄色的香蕉放进果篮吧！ | Follow the little arrow! Press OK to put the yellow banana in the basket! |
| `cm_level1_ch02_q8` | 黄香蕉换到右边啦！按右键移过去，把它放进果篮吧！ | The yellow banana moved to the right! Press Right to find it, then press OK! |
| `cm_level1_ch03_q9` | 轮到你自己找啦！三个果子里，哪一个是红色的？ | Now it's your turn! Out of the three fruits, which one is red? |
| `cm_level1_ch03_q10` | 最后一题！仔细看一看，哪一个是黄色的果子？ | Last question! Look closely — which fruit is yellow? |
| `cm_level2_ch01_q1` | 橙和红很像哦，看看哪一个是黄色的香蕉？ | Orange and red look alike! Which one is the yellow banana? |
| `cm_level2_ch01_q2` | 不是红色的苹果，找找橙色的橘子！ | Not the red apple—find the orange fruit! |
| `cm_level2_ch01_q3` | 蓝莓是蓝色的，你能找出来吗？ | Blueberries are blue. Can you find them? |
| `cm_level2_ch02_q4` | 粉色比红色更浅一点，哪颗是草莓？ | Pink is lighter than red. Where is the strawberry? |
| `cm_level2_ch02_q5` | 最后一题！草地上的绿色小梨在哪？ | Last one! Where is the green pear? |
| `cm_level2_ch02_q6` | 草莓是粉色，苹果是红色！ | Strawberry is pink—the apple is red! |
| `cm_level2_ch03_q7` | 一整串紫色的是葡萄哦！ | A whole bunch of purple—that's grapes! |
| `cm_level2_ch03_q8` | 弯弯的黄色香蕉，胜利在望！ | Curvy yellow banana—you've got this! |
| `cm_detective_ch_ch01_title` | 侦探上篇：三种颜色 | Detective · Part 1 |
| `cm_detective_ch_ch02_title` | 侦探下篇：收官三题 | Detective · Part 2 |
| `cm_level1_ch_ch01_title` | 认识红色 | Meet Red |
| `cm_level1_ch_ch02_title` | 认识黄色 | Meet Yellow |
| `cm_level1_ch_ch03_title` | 红黄小测验 | Red & Yellow Quiz |
| `cm_level2_ch_ch01_title` | 易混色：黄橙 | Yellow vs Orange |
| `cm_level2_ch_ch02_title` | 易混色：蓝紫粉 | Blue, Purple & Pink |
| `cm_level2_ch_ch03_title` | 综合巩固 | Final mix |
| `color_rainbow_seven_ch_ch01_title` | 暖色果园篇 | Warm Orchard |
| `color_rainbow_seven_ch_ch02_title` | 冷色浆果篇 | Cool Berry Woods |
| `color_review_purple_pink_ch_ch01_title` | 紫粉甜果篮 | Purple & Pink Basket |

## 4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `shape_circle_intro` | 小熊的木推车少了一个圆轮子，走不动啦！按一下确认键，装上圆溜溜的轮子吧！ | Bear's wagon is missing a round wheel! Press O K to snap on the round circle wheel! |
| `shape_square_intro` | 森林小木屋少了一扇四四方方的窗户！按一下确认键，把正方形窗户装上去吧！ | The cabin needs a four cornered square window! Press O K to fit the square in! |
| `shape_triangle_intro` | 小鸟木屋还没有屋顶呢！按一下确认键，盖上尖尖角的三角形屋顶吧！ | The birdhouse needs its pointy roof! Press O K to place the triangle roof! |
| `shape_circle_reveal` | 咔嗒装好啦！没有棱角圆溜溜，圆轮子咕噜噜转起来咯！再按确认键试试看！ | Click! Round and smooth, the circle wheel rolls right along! Press O K! |
| `shape_square_reveal` | 严丝合缝！四条直边四个角，这就是正方形窗户！再按确认键继续吧！ | Perfect fit! Four straight sides and four corners, a square! Press O K! |
| `shape_triangle_reveal` | 盖好啦！三条边、三个尖尖角，这就是三角形屋顶！再按确认键继续吧！ | Hooray! Three sides and three pointy corners, a triangle! Press O K! |
| `shape_cir_g1_prompt` | 跟着小箭头，找出圆溜溜的圆形吧！ | Follow the arrow and pick the round circle! |
| `shape_cir_q1_prompt` | 仔细看，哪一块是没有尖角的圆形积木呀？ | Which block is a smooth round circle? |
| `shape_cir_q2_prompt` | 找一找，哪种好吃的点心也是圆圆的圆形？ | Which yummy snack is round like a circle? |
| `shape_sq_g1_prompt` | 跟着小箭头，找出四四方方的正方形窗户吧！ | Follow the arrow and pick the square! |
| `shape_sq_q1_prompt` | 找一找，哪一块是有四条直边的正方形呀？ | Which block is a four sided square? |
| `shape_sq_q2_prompt` | 看一看，哪块点心也是四四方方的正方形？ | Which snack is shaped like a square? |
| `shape_tri_g1_prompt` | 跟着小箭头，找出三个尖尖角的三角形吧！ | Follow the arrow and pick the triangle! |
| `shape_tri_q1_prompt` | 在圆形、正方形和三角形里，找出三角形积木吧！ | Find the pointy triangle block! |
| `shape_tri_q2_prompt` | 找一找，哪块水果也是尖尖角的三角形呀？ | Which fruit slice is shaped like a triangle? |
| `shape_opt_c_pure` | 圆溜溜的圆形 | Round Circle |
| `shape_opt_s_pure` | 四四方方的正方形 | Four cornered Square |
| `shape_opt_t_pure` | 尖尖角的三角形 | Pointy Triangle |
| `shape_opt_c_life` | 圆圆的甜甜圈 | Round Donut |
| `shape_opt_s_life` | 方方的饼干 | Square Biscuit |
| `shape_opt_t_life` | 三角形西瓜片 | Triangle Watermelon |
| `puzzle_balloon_intro` | 热气球破了一个洞！既要看准蓝色，又要看准三角形，按确认键补好它吧！ | The hot air balloon needs a blue triangle patch! Press O K to patch it up! |
| `puzzle_shadow_intro` | 树林后面藏着一个黑黑的影子，长着长耳朵！按确认键打亮手电筒看看是谁！ | Whose dark shadow has long ears? Press O K to shine the flashlight! |
| `puzzle_corner_intro` | 这幅彩虹圆环画少了一角！按确认键把颜色对得上的拼块装回去吧！ | This rainbow picture is missing a corner! Press O K to snap the piece in! |
| `puzzle_triple_intro` | 这次要同时看清大小、颜色和形状三个线索哦！按确认键看示范吧！ | Match all three clues: size, color, and shape! Press O K to watch! |
| `puzzle_intro_done` | 太棒啦！所有线索都严丝合缝对上咯！再按一次确认键亲自挑战吧！ | Spot on! Every clue matched! Press O K again to play! |
| `puzzle_bp_g1_prompt` | 跟着小箭头，找出既是蓝色、又是三角形的补丁吧！ | Find the patch that is both Blue and a Triangle! |
| `puzzle_bp_q1_prompt` | 仔细看，哪一块补丁既是红色、又是四四方方的正方形？ | Which patch is both Red and a Square? |
| `puzzle_bp_q2_prompt` | 帮黄色热气球找出绿色的圆形补丁吧！ | Find the Green Circle patch! |
| `puzzle_sh_g1_prompt` | 看影子的轮廓，长长的两只耳朵是小兔子！ | Look at the outline, long ears belong to Bunny! |
| `puzzle_sh_q1_prompt` | 只看黑黑的轮廓，卷着蓬松大尾巴的是哪只小动物？ | Whose shadow has a big fluffy tail? |
| `puzzle_sh_q2_prompt` | 找一找，背上长着一圈小尖刺的影子是谁呢？ | Whose shadow has spikes all along its back? |
| `puzzle_cp_g1_prompt` | 看圆环颜色的衔接，外圈红、中圈黄、内圈蓝，选第一块补全吧！ | Match the red, yellow, and blue rings to complete the corner! |
| `puzzle_cp_q1_prompt` | 中间有一圈白圆心，右下角是绿底配白弧线，选哪一块呢？ | Which green piece completes the white center circle? |
| `puzzle_cp_q2_prompt` | 看看小房子下半部分墙面的颜色，选出能拼好的那一块吧！ | Match the yellow wall to finish the house! |
| `puzzle_tr_g1_prompt` | 看清三个线索：要大的、红色的、圆形补丁！ | Find the big, red, circle patch! |
| `puzzle_tr_q1_prompt` | 这次要找：小的、蓝色的、正方形补丁！ | Find the small, blue, square patch! |
| `puzzle_tr_q2_prompt` | 最后一关：找出大的、绿色的、三角形补丁吧！ | Find the big, green, triangle patch! |
| `patch_opt_blue_tri` | 蓝色尖尖角的三角形 | Blue Pointy Triangle |
| `patch_opt_red_tri` | 红色尖尖角的三角形 | Red Pointy Triangle |
| `patch_opt_blue_cir` | 蓝色圆溜溜的圆形 | Blue Round Circle |
| `patch_opt_red_cir` | 红色圆溜溜的圆形 | Red Round Circle |
| `patch_opt_red_sq` | 红色四四方方的正方形 | Red Four cornered Square |
| `patch_opt_yellow_sq` | 黄色四四方方的正方形 | Yellow Four cornered Square |
| `patch_opt_green_tri` | 绿色尖尖角的三角形 | Green Pointy Triangle |
| `patch_opt_green_cir` | 绿色圆溜溜的圆形 | Green Round Circle |
| `patch_opt_big_red_cir` | 大的红色圆溜溜的圆形 | Big Red Round Circle |
| `patch_opt_small_red_cir` | 小的红色圆溜溜的圆形 | Small Red Round Circle |
| `patch_opt_big_blue_cir` | 大的蓝色圆溜溜的圆形 | Big Blue Round Circle |
| `patch_opt_big_blue_sq` | 大的蓝色四四方方的正方形 | Big Blue Four cornered Square |
| `patch_opt_small_blue_sq` | 小的蓝色四四方方的正方形 | Small Blue Four cornered Square |
| `patch_opt_small_blue_tri` | 小的蓝色尖尖角的三角形 | Small Blue Pointy Triangle |
| `patch_opt_small_green_tri` | 小的绿色尖尖角的三角形 | Small Green Pointy Triangle |
| `patch_opt_big_red_tri` | 大的红色尖尖角的三角形 | Big Red Pointy Triangle |
| `patch_opt_big_green_tri` | 大的绿色尖尖角的三角形 | Big Green Pointy Triangle |
| `shadow_opt_bunny` | 长耳朵小兔子 | Little Bunny |
| `shadow_opt_squirrel` | 大尾巴小松鼠 | Fluffy Squirrel |
| `shadow_opt_hedgehog` | 尖刺小刺猬 | Spiky Hedgehog |
| `shadow_opt_sunflower` | 大朵太阳花 | Sunflower |
| `corner_opt_ring_0` | 红黄蓝彩虹拼块 | Red yellow blue ring piece |
| `corner_opt_ring_1` | 绿红蓝圆弧拼块 | Green red blue ring piece |
| `corner_opt_ring_2` | 蓝红蓝圆弧拼块 | Blue red blue ring piece |
| `corner_opt_pinwheel_0` | 绿底白圆心拼块 | Green piece with white arc |
| `corner_opt_pinwheel_1` | 红底白圆心拼块 | Red piece with white arc |
| `corner_opt_pinwheel_2` | 紫色方块拼块 | Purple corner piece |
| `corner_opt_house_0` | 黄色墙面拼块 | Yellow wall piece |
| `corner_opt_house_1` | 蓝色墙面拼块 | Blue wall piece |
| `corner_opt_house_2` | 绿色墙面拼块 | Green wall piece |
| `shape_cir_q3_prompt` | 滴答滴答！找一找，哪件生活物品也是圆溜溜的圆形？ | Tick tock! Which everyday item is round like a circle? |
| `shape_sq_q3_prompt` | 看一看，哪扇小窗户是四四方方的正方形？ | Look closely, which little window is a four sided square? |
| `shape_tri_q3_prompt` | 香喷喷的披萨来啦！哪一块是尖尖角的三角形？ | Yummy pizza time! Which slice is shaped like a pointy triangle? |
| `shape_opt_c_clock` | 圆圆的小闹钟 | Round Clock |
| `shape_opt_s_window` | 方方的花格窗 | Square Window |
| `shape_opt_t_pizza` | 三角形披萨块 | Triangle Pizza Slice |
| `puzzle_bp_q3_prompt` | 帮紫色热气球找出黄色的圆形补丁吧！ | Find the Yellow Circle patch for the balloon! |
| `puzzle_bp_q4_prompt` | 仔细看，哪一块补丁既是蓝色、又是正方形？ | Which patch is both Blue and a Square? |
| `puzzle_bp_q5_prompt` | 找一找，哪一块补丁既是红色、又是尖尖角的三角形？ | Find the patch that is both Red and a Triangle! |
| `puzzle_sh_q3_prompt` | 看黑黑的影子，长着弯弯长鼻子和蒲扇大耳朵的是谁？ | Whose shadow has a long curved trunk and big ears? |
| `puzzle_sh_q4_prompt` | 圆圆一圈花瓣加上长花茎，这是谁的影子呀？ | Round petals on a tall stem, whose shadow is this? |
| `puzzle_sh_q5_prompt` | 扁扁嘴巴翘尾巴，摇摇摆摆是谁的影子呢？ | Flat bill and perky tail, whose shadow is waddling by? |
| `puzzle_cp_q3_prompt` | 大西瓜圆盘少了一角，选哪一块能拼回红瓤配绿皮？ | Which piece matches the red watermelon center and green rind? |
| `puzzle_tr_q3_prompt` | 仔细听三个线索：找出大的、黄色的、正方形补丁！ | Find the big, yellow, square patch! |
| `puzzle_tr_q4_prompt` | 这次要找：小的、红色的、三角形补丁！ | Find the small, red, triangle patch! |
| `puzzle_tr_q5_prompt` | 看准大小和颜色：找出小的、绿色的、圆形补丁！ | Find the small, green, circle patch! |
| `shadow_opt_duck` | 扁嘴巴小黄鸭 | Little Duckling |
| `shadow_opt_elephant` | 长鼻子大象 | Big Elephant |
| `corner_opt_melon_0` | 红瓤绿边西瓜块 | Red flesh green rind piece |
| `corner_opt_melon_1` | 黄瓤蓝边错色块 | Yellow flesh blue rind piece |
| `corner_opt_melon_2` | 纯绿无瓤草地块 | Plain green corner piece |
| `patch_opt_big_red_sq` | 大的红色四四方方的正方形 | Big Red Four cornered Square |
| `patch_opt_small_red_sq` | 小的红色四四方方的正方形 | Small Red Four cornered Square |
| `patch_opt_small_red_tri` | 小的红色尖尖角的三角形 | Small Red Pointy Triangle |
| `patch_opt_small_blue_cir` | 小的蓝色圆溜溜的圆形 | Small Blue Round Circle |
| `patch_opt_blue_sq` | 蓝色四四方方的正方形 | Blue Four cornered Square |
| `patch_opt_big_blue_tri` | 大的蓝色尖尖角的三角形 | Big Blue Pointy Triangle |
| `patch_opt_yellow_cir` | 黄色圆溜溜的圆形 | Yellow Round Circle |
| `patch_opt_big_yellow_cir` | 大的黄色圆溜溜的圆形 | Big Yellow Round Circle |
| `patch_opt_small_yellow_cir` | 小的黄色圆溜溜的圆形 | Small Yellow Round Circle |
| `patch_opt_big_yellow_sq` | 大的黄色四四方方的正方形 | Big Yellow Four cornered Square |
| `patch_opt_small_yellow_sq` | 小的黄色四四方方的正方形 | Small Yellow Four cornered Square |
| `patch_opt_yellow_tri` | 黄色尖尖角的三角形 | Yellow Pointy Triangle |
| `patch_opt_big_yellow_tri` | 大的黄色尖尖角的三角形 | Big Yellow Pointy Triangle |
| `patch_opt_small_yellow_tri` | 小的黄色尖尖角的三角形 | Small Yellow Pointy Triangle |
| `patch_opt_big_green_cir` | 大的绿色圆溜溜的圆形 | Big Green Round Circle |
| `patch_opt_small_green_cir` | 小的绿色圆溜溜的圆形 | Small Green Round Circle |
| `patch_opt_green_sq` | 绿色四四方方的正方形 | Green Four cornered Square |
| `patch_opt_big_green_sq` | 大的绿色四四方方的正方形 | Big Green Four cornered Square |
| `patch_opt_small_green_sq` | 小的绿色四四方方的正方形 | Small Green Four cornered Square |

## 5. 用途分类、空间方位与大小排序 (SORT_SPACE)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `sort_toy_fruit_intro` | 能吃的水果放果篮，能玩的玩具放木箱！按确认键帮红苹果找对家吧！ | Fruits go in the basket, toys go in the chest! Press O K to sort them! |
| `sort_up_down_intro` | 一起来认上下和里外！按一下确认键，让蓝小鸟飞到大树最上面吧！ | Let us learn up, down, inside, and out! Press O K to fly Bird up into the tree! |
| `sort_weather_intro` | 哗啦啦下雨啦，出门要撑小雨伞才不会淋湿哦！按确认键撑开雨伞吧！ | Pitter patter, it is raining! Press O K to open the bright yellow umbrella! |
| `sort_intro_done` | 太棒啦！一眼就分清楚咯！再按一次确认键亲自来挑战吧！ | Awesome job! Press O K again to play! |
| `sort_sf_g1_prompt` | 香蕉是能吃的水果，跟着小箭头放进水果篮箱吧！ | Banana is a fruit to eat, put it in the Fruit Basket! |
| `sort_sf_q1_prompt` | 玩具小汽车是用来玩的，应该收进水果篮还是玩具木箱呢？ | Where should we put the Toy Car? |
| `sort_sf_q2_prompt` | 把彩色积木收进正确的箱子里吧！ | Put the Toy Blocks away in the right box! |
| `sort_sp_g1_prompt` | 看左边这幅画，小鸟停在高高的树冠上面！ | Pick the bird sitting up on top of the tree! |
| `sort_sp_q1_prompt` | 仔细看，哪一幅图里的小狗躲在木屋门洞里面呢？ | Which picture shows Puppy inside the house? |
| `sort_sp_q2_prompt` | 找一找，哪只蓝小鸟站在大树下面的草地上呢？ | Which bird is standing under the tree? |
| `sort_wo_g1_prompt` | 下雨天出门，要带小黄雨伞才不会淋湿哦！ | Bring the yellow umbrella on a rainy day! |
| `sort_wo_q1_prompt` | 大晴天太阳好晒呀，选一顶遮阳草帽戴上吧！ | Pick the straw sun hat for a bright sunny day! |
| `sort_wo_q2_prompt` | 飘雪花了好冷呀，快选暖和的红围巾围上吧！ | Pick the warm red scarf for a snowy day! |
| `sort_tok_item_red_apple` | 红苹果 | Red Apple |
| `sort_tok_item_yellow_banana` | 黄香蕉 | Banana |
| `sort_tok_item_toy_car` | 玩具小汽车 | Toy Car |
| `sort_tok_item_toy_blocks` | 彩色积木 | Toy Blocks |
| `sort_tok_bin_fruit_basket` | 水果篮箱，能吃的 | Fruit Basket |
| `sort_tok_bin_toy_chest` | 玩具木箱，能玩的 | Toy Chest |
| `sort_tok_scene_bird_up_tree` | 树上面的小鸟 | Bird up in the Tree |
| `sort_tok_scene_bird_under_tree` | 树下面的小鸟 | Bird under the Tree |
| `sort_tok_scene_dog_inside_house` | 木屋里面的小狗 | Puppy inside the House |
| `sort_tok_scene_dog_outside_house` | 木屋平地外面的小狗 | Puppy outside the House |
| `sort_tok_weather_rainy` | 哗啦啦下雨天 | Rainy Day |
| `sort_tok_weather_sunny` | 暖洋洋大晴天 | Sunny Day |
| `sort_tok_weather_snowy` | 白茫茫下雪天 | Snowy Day |
| `sort_tok_gear_umbrella` | 小黄雨伞 | Rain Umbrella |
| `sort_tok_gear_sun_hat` | 遮阳草帽 | Sunny Straw Hat |
| `sort_tok_gear_warm_scarf` | 保暖红围巾 | Warm Winter Scarf |
| `sort_umbrella_intro` | 哗啦啦下雨啦！大象身体大大要撑大雨伞，小老鼠身体小小撑小雨伞！按确认键帮它们撑开伞吧！ | Pitter patter, it is raining! Big Elephant needs the giant umbrella, tiny Mouse needs the mini umbrella! Press O K! |
| `sort_bs_g1_prompt` | 跟着小箭头，给大大的大象选一把最大的大雨伞吧！ | Follow the arrow and pick the giant umbrella for Big Elephant! |
| `sort_bs_q1_prompt` | 小小的小老鼠出门啦，哪一把才是它的小雨伞呢？ | Tiny Mouse is going out! Which one is the little mini umbrella? |
| `sort_bs_q2_prompt` | 大象走累了想坐下，帮大象选一个大大的木凳子吧！ | Big Elephant wants to sit down! Pick the big wide stool for Elephant! |
| `sort_tok_animal_big_elephant` | 大大的大象 | Big Elephant |
| `sort_tok_animal_tiny_mouse` | 小小的小老鼠 | Tiny Mouse |
| `sort_tok_item_giant_umbrella` | 大大蓝雨伞 | Giant Blue Umbrella |
| `sort_tok_item_mini_umbrella` | 小小黄雨伞 | Mini Yellow Umbrella |
| `sort_tok_item_giant_stool` | 大大木圆凳 | Big Wooden Stool |
| `sort_tok_item_mini_stool` | 小小木板凳 | Tiny Wooden Stool |
| `logic_sort_round_prompt` | 帮三只小熊找到合适大小的木椅子坐好吧！ | Help the three bears sit on the right sized wooden chairs! |
| `logic_sort_place_large` | 选好大熊啦！按左右键找一把最大的大木椅，再按确认键坐下吧！ | Big Bear is ready! Use Left and Right to pick the Big Chair, then press OK! |
| `logic_sort_place_medium` | 选好中熊啦！按左右键找一把大小正合适的中木椅，按确认键坐下吧！ | Medium Bear is ready! Pick the Medium Chair and press OK! |
| `logic_sort_place_small` | 选好小熊啦！按左右键找一把最小的小木椅，再按确认键坐下吧！ | Small Bear is ready! Pick the Small Chair and press OK! |
| `logic_sort_intro_invite` | 房间里有大、中、小三把木椅子！按一下确认键，看看大熊坐哪把椅子呢？ | Look at the Big, Medium, and Small chairs! Press O K to see where Big Bear sits! |
| `logic_sort_intro_step1` | 哎呀，小椅子太小啦，坐不下！大熊要坐最大的大椅子，刚刚好！再按一下确认键吧！ | Oops, the small chair is too tiny! Big Bear fits right on the Big Chair! Press O K again! |
| `logic_sort_intro_step2` | 中熊坐中椅子，小熊坐小椅子！大、中、小排得真整齐！ | Medium Bear on the medium chair, Small Bear on the small chair! Big, medium, small! |
| `logic_opt_bear_large` | 大熊 | Big Bear |
| `logic_opt_bear_medium` | 中熊 | Medium Bear |
| `logic_opt_bear_small` | 小熊 | Small Bear |
| `logic_opt_slot_large` | 大位置 | Big Chair |
| `logic_opt_slot_medium` | 中位置 | Medium Chair |
| `logic_opt_slot_small` | 小位置 | Small Chair |
| `sort_bs_q3_prompt` | 小老鼠也想坐板凳休息，哪个才是它的小小木板凳？ | Tiny Mouse wants to sit too! Which one is the tiny wooden stool? |
| `sort_bs_q4_prompt` | 出大太阳啦，帮大大的大象选一顶大大的宽边帽吧！ | Sunny day! Pick the giant wide hat for Big Elephant! |
| `sort_sf_q3_prompt` | 甜甜的红苹果是水果，应该放进哪个篮子里呢？ | Sweet Red Apple is a fruit to eat, which basket does it go in? |
| `sort_sf_q4_prompt` | 一串串紫葡萄洗干净啦，该放进水果篮还是玩具箱？ | Juicy purple grapes are ready, fruit basket or toy chest? |
| `sort_sf_q5_prompt` | 软乎乎的玩具小熊玩完啦，该收进哪个箱子？ | Playtime is over, where should we put the Plush Teddy Toy? |
| `sort_sf_q6_prompt` | 咚咚响的玩具小花鼓，应该收进哪个箱子里呢？ | Where does the little Toy Drum belong? |
| `sort_sp_q3_prompt` | 找一找，哪只小狗跑到木屋平地外面的草地玩啦？ | Which picture shows Puppy playing outside the house? |
| `sort_sp_q4_prompt` | 喵呜！哪只小猫咪趴在木桌上面晒太阳？ | Meow! Which kitty is resting on top of the table? |
| `sort_sp_q5_prompt` | 找一找，哪只小猫咪钻到木桌下面捉迷藏啦？ | Which kitty is hiding under the wooden table? |
| `sort_wo_q3_prompt` | 地上有好多小水坑，穿哪双防水雨靴去踩水最合适？ | Splashy rain puddles outside! Pick the waterproof rain boots! |
| `sort_wo_q4_prompt` | 哗啦啦又下雨啦，选一把小黄雨伞带出门吧！ | It is raining outside! Pick the yellow umbrella to stay dry! |
| `sort_tok_item_giant_hat` | 大大宽边帽 | Giant Sun Hat |
| `sort_tok_item_mini_hat` | 小小迷你帽 | Tiny Mini Hat |
| `sort_tok_item_purple_grape` | 紫葡萄 | Purple Grapes |
| `sort_tok_item_teddy_plush` | 毛绒玩具熊 | Plush Teddy Toy |
| `sort_tok_item_toy_drum` | 玩具小花鼓 | Toy Drum |
| `sort_tok_scene_cat_on_table` | 木桌上面的小猫 | Kitty on the Table |
| `sort_tok_scene_cat_under_table` | 木桌下面的小猫 | Kitty under the Table |
| `sort_tok_weather_puddles` | 雨后小水坑 | Rainy Puddles |
| `sort_tok_gear_rain_boots` | 防水小雨靴 | Waterproof Rain Boots |

## 6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `count_one_many_intro` | 看夜空里，左边只有一颗大星星，右边有许多小星星！按确认键找一找吧！ | Look at the night sky! One big star on one side, and many stars on the other! Press O K to play! |
| `count_hedgehog_intro` | 小刺猬肚子饿啦！每按一次确认键就扎一粒果子，装满数字就停手出发哦！ | Hungry Hedgehog! Press O K to pick one berry at a time, and stop on the target number! |
| `count_pinecone_intro` | 不管松果排成一排还是围成圆圈，总数都不会变哦！按确认键开始数松果吧！ | Lined up or in a circle, the total count stays the same! Press O K to count pinecones! |
| `count_conserve_intro` | 上排五颗挤在一起，下排五颗散得很开！按确认键连上线，看看是不是一样多！ | Five tight on top, five spread wide below! Press O K to connect them one by one! |
| `number_barn_knock_invite` | 小羊躲在小木屋里啦！按一下确认键，叫一只小羊出来吧！ | The sheep are inside the barn! Press O K to call them out one by one! |
| `number_default_quiz_prompt` | 数一数，草地上有几只小羊呀？ | How many sheep are on the grass? |
| `number_compare_intro_prompt` | 比一比左右两边，哪一边的小羊更多呀？按左右键选更多的一边，再按确认键吧！ | Compare both sides! Which side has more sheep? Use Left and Right to pick it, then press OK! |
| `number_compare_round_prompt` | 哪一边的小羊更多呀？ | Which side has more sheep? |
| `number_compare_tie_prompt` | 看一看左右两边的小羊，两边一样多，选哪边都对哦！ | Look at both sides! They have the same number of sheep, so either side is right! |
| `hedgehog_round_2_prompt` | 帮小刺猬背上两颗红果子，装够两颗就按绿色小旗子出发吧！ | Give Hedgehog 2 red berries, then press the green flag to go! |
| `hedgehog_round_3_prompt` | 帮小刺猬背上三颗红果子，装够三颗就按绿色小旗子出发吧！ | Give Hedgehog 3 red berries, then press the green flag to go! |
| `hedgehog_round_4_prompt` | 帮小刺猬背上四颗红果子，装够四颗就按绿色小旗子出发吧！ | Give Hedgehog 4 red berries, then press the green flag to go! |
| `hedgehog_opt_add_berry` | 再放一颗红果子 | Add one berry |
| `hedgehog_opt_go_flag` | 够啦出发 | Ready to go |
| `hedgehog_enough_2` | 二！够两颗啦，快按右边绿色小旗子出发吧！ | Two! That's 2 berries! Press the green flag to go! |
| `hedgehog_enough_3` | 三！够三颗啦，快按右边绿色小旗子出发吧！ | Three! That's 3 berries! Press the green flag to go! |
| `hedgehog_enough_4` | 四！够四颗啦，快按右边绿色小旗子出发吧！ | Four! That's 4 berries! Press the green flag to go! |
| `hedgehog_over_2` | 已经有两颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！ | Already 2 berries! Stop adding and press the green flag to go! |
| `hedgehog_over_3` | 已经有三颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！ | Already 3 berries! Stop adding and press the green flag to go! |
| `hedgehog_over_4` | 已经有四颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！ | Already 4 berries! Stop adding and press the green flag to go! |
| `hedgehog_under_0_of_2` | 还不够哦，现在还没有果子，需要装满两颗才能出发！ | Not enough yet! Zero berries, Hedgehog needs 2 berries! |
| `hedgehog_under_1_of_2` | 还不够哦，现在只有一颗，需要装满两颗才能出发！ | Not enough yet! Only 1, Hedgehog needs 2 berries! |
| `hedgehog_under_0_of_3` | 还不够哦，现在还没有果子，需要装满三颗才能出发！ | Not enough yet! Zero berries, Hedgehog needs 3 berries! |
| `hedgehog_under_1_of_3` | 还不够哦，现在只有一颗，需要装满三颗才能出发！ | Not enough yet! Only 1, Hedgehog needs 3 berries! |
| `hedgehog_under_2_of_3` | 还不够哦，现在只有两颗，需要装满三颗才能出发！ | Not enough yet! Only 2, Hedgehog needs 3 berries! |
| `hedgehog_under_0_of_4` | 还不够哦，现在还没有果子，需要装满四颗才能出发！ | Not enough yet! Zero berries, Hedgehog needs 4 berries! |
| `hedgehog_under_1_of_4` | 还不够哦，现在只有一颗，需要装满四颗才能出发！ | Not enough yet! Only 1, Hedgehog needs 4 berries! |
| `hedgehog_under_2_of_4` | 还不够哦，现在只有两颗，需要装满四颗才能出发！ | Not enough yet! Only 2, Hedgehog needs 4 berries! |
| `hedgehog_under_3_of_4` | 还不够哦，现在只有三颗，需要装满四颗才能出发！ | Not enough yet! Only 3, Hedgehog needs 4 berries! |
| `hedgehog_intro_done_3` | 太棒啦！不多不少正好三颗红果子！再按一次确认键亲自试试吧！ | Awesome! Exactly 3 red berries! Press O K again to try it yourself! |
| `hedgehog_intro_done_4` | 太棒啦！不多不少正好四颗红果子！再按一次确认键亲自试试吧！ | Awesome! Exactly 4 red berries! Press O K again to try it yourself! |
| `one_many_ask_one_prompt` | 找一找：哪边只有一颗小星星？ | Which sky has only one star? |
| `one_many_ask_many_prompt` | 找一找：哪边有许多小星星？ | Which sky has many stars? |
| `one_many_opt_one` | 一颗大星星 | One big star |
| `one_many_opt_many` | 许多小星星 | Many little stars |
| `pinecone_56_round_prompt` | 仔细数一数，草地上排着几颗松果？ | Count carefully, how many pinecones are there? |
| `pinecone_78_round_prompt` | 上面满一排是五颗，合起来一共是几颗松果呢？ | Five on top plus more below, how many altogether? |
| `conserve_intro_done` | 哇！一颗连一颗正好连完，都是五颗，原来一样多！再按确认键开始挑战吧！ | Every pinecone has a partner, both have 5, they're equal! Press O K! |
| `conserve_con_g1_prompt` | 看连线！一颗对一颗正好连完，虽然下排拉得宽，其实两边一样多！ | One to one lines match! Even spread wide, both rows are equal! |
| `conserve_con_q1_prompt` | 不要被长短骗到哦！数一数上排和下排，选出正确的答案吧！ | Don't be tricked by length, count both rows! |
| `conserve_con_q2_prompt` | 下排拉得很宽，但上排有五颗、下排只有四颗，哪排真正更多呢？ | Count carefully, which row truly has more pinecones? |
| `conserve_opt_top_more` | 上排多 | Top More |
| `conserve_opt_equal` | 一样多 | Equal |
| `conserve_opt_bottom_more` | 下排多 | Bottom More |
| `cabin_knock_12_intro` | 小兔子躲在森林木屋里啦！每按一次确认键敲一下门，叫出两只小兔子吧！ | Little bunnies are inside the log cabin! Press O K to knock and call out 2 bunnies! |
| `cabin_intro_done_2` | 咚咚两下，跑出来两只小兔子！再按一次确认键亲自来敲门吧！ | Knock knock, 2 little bunnies hopped out! Press O K again to try it yourself! |
| `cabin_round_1_prompt` | 敲一下木屋门，只叫出一只小兔子，就按右边小铃铛开始玩吧！ | Knock once to call 1 bunny out, then press the green bell! |
| `cabin_round_2_prompt` | 敲两下木屋门，叫出两只小兔子，够两只就按右边小铃铛吧！ | Knock twice to call 2 bunnies out, then press the green bell! |
| `cabin_opt_knock_door` | 再敲一下门 | Knock once more |
| `cabin_opt_ring_bell` | 够啦出来玩 | Come out and play |
| `cabin_enough_1` | 一！出来一只小兔子啦，快按右边绿色小铃铛吧！ | One! 1 bunny is out! Now press the green bell! |
| `cabin_enough_2` | 二！出来两只小兔子啦，快按右边绿色小铃铛吧！ | Two! 2 bunnies are out! Now press the green bell! |
| `cabin_over_1` | 已经出来一只啦，不用再敲咯，快按右边绿色小铃铛吧！ | 1 bunny is already out! Stop knocking and press the green bell! |
| `cabin_over_2` | 已经出来两只啦，不用再敲咯，快按右边绿色小铃铛吧！ | 2 bunnies are already out! Stop knocking and press the green bell! |
| `cabin_under_0_of_1` | 还没敲门呢，先敲一下门把一只小兔子叫出来吧！ | No bunnies yet! Knock once on the cabin door first! |
| `cabin_under_0_of_2` | 还没敲门呢，需要敲出两只小兔子才能开始玩哦！ | No bunnies yet! Knock to call out 2 bunnies first! |
| `cabin_under_1_of_2` | 现在只有一只小兔子，还要再敲一下凑够两只哦！ | Only 1 bunny so far, knock one more time to get 2! |
| `ducks_row_4_intro` | 鸭妈妈要去池塘游泳啦！每按一次确认键唤来一只小黄鸭，排满四只出发吧！ | Mama Duck is going for a swim! Press O K one by one to line up 4 little ducks! |
| `ducks_intro_done_4` | 一二三四！四只小黄鸭排成整齐一排啦！再按确认键亲自唤小鸭吧！ | One, two, three, four! 4 little ducks in a neat row! Press O K to play! |
| `ducks_round_3_prompt` | 唤来三只小黄鸭排成行，排满三只就按绿色小旗子游走吧！ | Call 3 little ducks into a row, then press the green flag to swim! |
| `ducks_round_4_prompt` | 唤来四只小黄鸭排成行，排满四只就按绿色小旗子游走吧！ | Call 4 little ducks into a row, then press the green flag to swim! |
| `ducks_opt_call_duck` | 再唤一只小鸭 | Call one duckling |
| `ducks_enough_3` | 三！三只小鸭排好队啦，快按右边绿色小旗子出发吧！ | Three! 3 ducklings in a row! Press the green flag to swim! |
| `ducks_enough_4` | 四！四只小鸭排好队啦，快按右边绿色小旗子出发吧！ | Four! 4 ducklings in a row! Press the green flag to swim! |
| `ducks_over_3` | 已经有三只小鸭啦，不用再唤咯，快按右边小旗子游走吧！ | Already 3 ducklings in line! Press the green flag to swim! |
| `ducks_over_4` | 已经有四只小鸭啦，不用再唤咯，快按右边小旗子游走吧！ | Already 4 ducklings in line! Press the green flag to swim! |
| `ducks_under_0_of_3` | 池塘里还没有小鸭呢，需要排满三只小鸭才能出发哦！ | No ducklings in line yet! Call 3 ducklings first! |
| `ducks_under_1_of_3` | 现在只有一只小鸭，需要排满三只小鸭才能出发哦！ | Only 1 duckling so far, call until there are 3! |
| `ducks_under_2_of_3` | 现在只有两只小鸭，再唤一只凑够三只吧！ | Only 2 ducklings so far, call one more to make 3! |
| `ducks_under_0_of_4` | 池塘里还没有小鸭呢，需要排满四只小鸭才能出发哦！ | No ducklings in line yet! Call 4 ducklings first! |
| `ducks_under_1_of_4` | 现在只有一只小鸭，需要排满四只小鸭才能出发哦！ | Only 1 duckling so far, Mama Duck needs 4! |
| `ducks_under_2_of_4` | 现在只有两只小鸭，需要排满四只小鸭才能出发哦！ | Only 2 ducklings so far, Mama Duck needs 4! |
| `ducks_under_3_of_4` | 现在只有三只小鸭，再唤一只凑够四只吧！ | Only 3 ducklings so far, call one more to make 4! |
| `stall_78_intro` | 森林果子摊开张啦！左摊上五加下二是七颗红苹果，右摊上五加下三是八颗甜橘子！按确认键比一比谁更多！ | Welcome to the Fruit Stalls! Left has 5 plus 2, 7 apples; right has 5 plus 3, 8 oranges! Press O K to compare! |
| `stall_78_intro_done` | 上面一排都是五颗，右摊下面多出一颗，所以八比七多！再按确认键开始逛果摊吧！ | Both top rows have 5, and the right stall has one extra below, so 8 is more than 7! Press O K to play! |
| `stall_78_g1_prompt` | 比一比两个五格果摊：七颗苹果和八颗甜橘，哪一摊果子更多？ | Compare the two fruit stalls: 7 apples or 8 oranges, which stall has more? |
| `stall_78_q1_prompt` | 仔细数数上下两排，八颗甜橘和六颗红果，哪一摊果子更多呢？ | Count both rows carefully: 8 oranges or 6 apples, which stall has more? |
| `stall_78_q2_prompt` | 看这个果摊：上排满五颗，下排两颗，合起来一共是几颗红苹果？ | Five apples on top and two below, how many red apples altogether? |
| `stall_opt_7_apples` | 七颗红苹果 | 7 Red Apples |
| `stall_opt_8_oranges` | 八颗甜橘子 | 8 Sweet Oranges |
| `stall_opt_6_apples` | 六颗红苹果 | 6 Red Apples |
| `hedgehog_round_1_prompt` | 帮小刺猬背上一颗红果子，装够一颗就按绿色小旗子出发吧！ | Give Hedgehog 1 red berry, then press the green flag to go! |
| `hedgehog_enough_1` | 一！够一颗啦，快按右边绿色小旗子出发吧！ | One! That's 1 berry! Press the green flag to go! |
| `hedgehog_over_1` | 已经有一颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！ | Already 1 berry! Stop adding and press the green flag to go! |
| `hedgehog_under_0_of_1` | 还不够哦，现在还没有果子，需要装满一颗才能出发！ | Not enough yet! Zero berries, Hedgehog needs 1 berry! |
| `ducks_round_2_prompt` | 唤来两只小黄鸭排成行，排满两只就按绿色小旗子游走吧！ | Call 2 little ducks into a row, then press the green flag to swim! |
| `ducks_enough_2` | 二！两只小鸭排好队啦，快按右边绿色小旗子出发吧！ | Two! 2 ducklings in a row! Press the green flag to swim! |
| `ducks_over_2` | 已经有两只小鸭啦，不用再唤咯，快按右边小旗子游走吧！ | Already 2 ducklings in line! Press the green flag to swim! |
| `ducks_under_0_of_2` | 池塘里还没有小鸭呢，需要排满两只小鸭才能出发哦！ | No ducklings in line yet! Call 2 ducklings first! |
| `ducks_under_1_of_2` | 现在只有一只小鸭，再唤一只凑够两只吧！ | Only 1 duckling so far, call one more to make 2! |
| `conserve_con_q3_prompt` | 上排和下排都数一数，六颗和六颗，哪排多还是一样多？ | Count both rows carefully, six on top and six below, which is more or equal? |
| `conserve_con_q4_prompt` | 上排拉得很宽只有四颗，下排挤在一起有五颗，哪排真正更多？ | Top is spread wide with four, bottom is tight with five, which row truly has more? |
| `stall_78_q3_prompt` | 比一比两个果摊：七颗绿小梨和六颗红苹果，哪一摊果子更多？ | Compare the stalls: 7 green pears or 6 red apples, which stall has more? |
| `stall_78_q4_prompt` | 看这个甜橘摊：上排满五颗，下排三颗，合起来一共是几颗甜橘子？ | Five oranges on top and three below, how many sweet oranges altogether? |
| `stall_78_q5_prompt` | 看这个小梨摊：上排满五颗，下排一颗，合起来一共是几颗绿小梨？ | Five pears on top and one below, how many green pears altogether? |
| `stall_opt_7_pears` | 七颗绿小梨 | 7 Green Pears |
| `stall_opt_6_pears` | 六颗绿小梨 | 6 Green Pears |
| `stall_opt_8_apples` | 八颗红苹果 | 8 Red Apples |
| `num_daily_10_ch_c1_title` | 10 只羊大牧场 | 10 Sheep Meadow |
| `num_daily_10_q1` | 哇！上排 5 只，下排也满 5 只，两个五合起来就是 10 只小羊！ | Wow! 5 on top and 5 below—two fives make 10 sheep! |
| `num_daily_10_q2` | 十全十美！两排整整齐齐站满就是数字 10，按确认键开始挑战吧！ | Two full rows of five make number 10! Press OK for the quiz! |
| `num_daily_1_ch_c1_title` | 认识数字 1 | Meet Number 1 |
| `num_daily_1_c1_q1` | 今天认识数字 1！草地上有 1 只小羊。 | Today let's meet 1! One little sheep. |
| `num_daily_1_c1_q2` | 再看一次：1 只小羊，就是数字 1。 | Look again: 1 sheep is the number 1. |
| `num_daily_1_c1_q3` | 跟着小箭头，选数字 1！ | Follow the arrow and pick 1! |
| `num_daily_1_c1_q4` | 数字 1 跑到右边啦！按右键，再按确认键。 | Number 1 moved right! Press Right, then OK. |
| `num_daily_2_ch_c1_title` | 认识数字 2 | Meet Number 2 |
| `num_daily_2_c1_q1` | 先看 1 只小羊！草地上有 1 只小羊。 | First look at 1 sheep! One little sheep. |
| `num_daily_2_c1_q2` | 今天认识数字 2！跟着数：1、2，一共有 2 只小羊！ | Today let's meet 2! Count: 1, 2 — two sheep! |
| `num_daily_2_c1_q3` | 跟着小箭头试一试！1、2，按确认键选数字 2 吧！ | Follow the arrow! Press OK on number 2! |
| `num_daily_2_c1_q4` | 数字 2 跑到右边啦！按右键移过去，再按确认键！ | Number 2 moved right! Press Right, then OK! |
| `num_daily_3_ch_c1_title` | 认识数字 3 | Meet Number 3 |
| `num_daily_3_c1_q1` | 今天认识数字 3！跟着数：1、2、3，一共有 3 只小羊！ | Today let's meet 3! Count: 1, 2, 3 — three sheep! |
| `num_daily_3_c1_q2` | 跟着小箭头试一试！按确认键选数字 3 吧！ | Follow the arrow and press OK on number 3! |
| `num_daily_3_c1_q3` | 数字 3 跑到右边啦！按右键移过去，再按确认键！ | Number 3 moved right! Press Right, then OK! |
| `num_daily_4_ch_c1_title` | 认识数字 4 | Meet Number 4 |
| `num_daily_4_c1_q1` | 今天认识数字 4！跟着数：1、2、3、4，一共有 4 只小羊！ | Today let's meet 4! Count: 1, 2, 3, 4 — four sheep! |
| `num_daily_4_c1_q2` | 跟着小箭头试一试！按确认键选数字 4 吧！ | Follow the arrow and press OK on number 4! |
| `num_daily_4_c1_q3` | 数字 4 跑到右边啦！按右键移过去，再按确认键！ | Number 4 moved right! Press Right, then OK! |
| `num_daily_5_ch_c1_title` | 认识数字 5 | Meet Number 5 |
| `num_daily_5_c1_q1` | 今天认识数字 5！跟着数：1、2、3、4、5，一共 5 只小羊。 | Today let's meet 5! Count 1, 2, 3, 4, 5 sheep. |
| `num_daily_5_c1_q2` | 再数一遍：1、2、3、4、5，还是 5 只小羊。 | Count again: 1, 2, 3, 4, 5. Still 5 sheep. |
| `num_daily_5_c1_q3` | 跟着小箭头，选数字 5！ | Follow the arrow and pick 5! |
| `num_daily_5_c1_q4` | 数字 5 跑到右边啦！按右键，再按确认键。 | Number 5 moved right! Press Right, then OK. |
| `num_daily_6_7_q1` | 看双排牧场！上排满 5 只，下排添 1 只，合起来是 6 只小羊！ | Look at the two rows! 5 on top and 1 below make 6 sheep! |
| `num_daily_6_7_q2` | 再添一只！上排 5 只加下排 2 只，一共是 7 只小羊！ | One more! 5 on top and 2 below make 7 sheep altogether! |
| `num_daily_8_9_q1` | 上排站满 5 只，下排站 3 只，5 加 3 一共是 8 只小羊！ | 5 on the top row and 3 below—5 plus 3 makes 8 sheep! |
| `num_daily_8_9_q2` | 上排 5 只加下排 4 只，离十只只差一只啦，一共 9 只小羊！ | 5 on top and 4 below—just one shy of ten, that is 9 sheep! |
| `num_review_1_3_c1_q1` | 小复习！草地上有几只小羊？ | Review! How many sheep? |
| `num_sheep_count_ch_c1_title` | 点数 1~3 | 1–3 |
| `num_sheep_count_ch_c2_title` | 数一数 1~3 | Count 1–3 |
| `num_sheep_count_ch_c3_title` | 挑战 4~5 | Count 4–5 |
| `num_sheep_count_c1_q1` | 跟着小熊一起数：1、2！草地上一共有 2 只小羊。 | Count with Bear: 1, 2! There are 2 sheep altogether. |
| `num_sheep_count_c1_q2` | 再数一次：1、2、3！数到 3，一共就是 3 只小羊！ | Let's count again: 1, 2, 3! That makes 3 sheep altogether! |
| `num_sheep_count_c1_q3` | 1、2，有 2 只小羊！跟着小箭头，按确认键选数字 2 吧！ | 1, 2 — two sheep! Follow the arrow and press OK on number 2! |
| `num_sheep_count_c1_q4` | 数一数有 3 只小羊！按右键移到数字 3，再按确认键吧！ | Count the 3 sheep! Press Right to move to 3, then press OK! |

## 7. 规律小火车与故事排序 (PATTERN_TRAIN)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `train_pattern_intro` | 呜呜！规律小火车进站啦！按一下确认键，听听车厢是怎么按规律排队的吧！ | Choo choo! The pattern train is here! Press O K to see how the cars line up! |
| `train_story_intro` | 小种子是怎么长成太阳花的呢？按一下确认键，看它一步步长大吧！ | How does a little seed grow into a sunflower? Press O K to watch! |
| `train_reveal_train_ab` | 红、蓝、红、蓝、红！一红一蓝轮流排，规律找出来啦！再按确认键当列车长吧！ | Red, Blue, Red, Blue, Red! They take turns! Press O K to be the captain! |
| `train_reveal_train_aabb` | 红、红、黄、黄！两个红再接两个黄，真整齐！再按确认键试试吧！ | Red, Red, Yellow, Yellow! Two by two! Press O K to play! |
| `train_reveal_story_seed_order` | 先播下小种子，再长出小绿芽，最后开出大太阳花！再按确认键开始排故事吧！ | First plant the seed, then sprout leaves, then bloom a flower! Press O K! |
| `train_reveal_rainbow_captain` | 红、黄、蓝，红、黄、蓝！三种颜色循环排！再按确认键出发吧！ | Red, Yellow, Blue, three colors repeating! Press O K to start! |
| `train_ab_g1_prompt` | 跟着小箭头，红、蓝、红、蓝，下一节应该挂红车厢！ | Red, Blue, Red, Blue, pick the Red car next! |
| `train_ab_q1_prompt` | 黄车厢、绿车厢、黄车厢，接下来轮到哪种颜色的车厢呢？ | Yellow, Green, Yellow, which car comes next? |
| `train_ab_q2_prompt` | 蓝、黄、蓝、黄，帮小火车挂好最后一节车厢发车吧！ | Blue, Yellow, Blue, Yellow, pick the next car! |
| `train_aabb_g1_prompt` | 两个红、两个黄，现在只有一个红，还要再接一节红车厢哦！ | Two Reds, two Yellows, add the second Red car! |
| `train_aabb_q1_prompt` | 蓝蓝、绿绿！两个蓝后面应该配两个绿车厢，快选出来吧！ | Blue Blue, Green Green! Pick the Green car! |
| `train_abb_q2_prompt` | 一红配两黄：红、黄、黄，红、黄，再挂哪一节呢？ | One Red, two Yellows! Which car finishes it? |
| `train_seed_g1_prompt` | 先播下种子，再长出嫩芽，最后会开出漂亮的太阳花！ | After the sprout grows, the sunflower blooms! |
| `train_seed_q1_prompt` | 想一想，小种子种下之后、开花之前，中间那一步是什么呢？ | What happens after planting the seed, before it blooms? |
| `train_egg_q2_prompt` | 圆鸡蛋咔嚓破壳之后，最后钻出来的是谁呀？ | After the egg cracks open, who hatches out? |
| `train_abc_g1_prompt` | 红、黄、蓝三种颜色轮流排，红、黄后面该挂蓝车厢啦！ | Red, Yellow, Blue, pick the Blue car! |
| `train_abc_q1_prompt` | 仔细看三种颜色的规律：绿、红、黄，绿后面跟哪一节？ | Green, Red, Yellow, Green, what comes next? |
| `train_abc_story_q2_prompt` | 破壳孵出小鸡之前，最开始第一步是什么样子呢？ | Before the shell cracks, what comes first? |
| `train_tok_car_red` | 红车厢 | Red Car |
| `train_tok_car_blue` | 蓝车厢 | Blue Car |
| `train_tok_car_yellow` | 黄车厢 | Yellow Car |
| `train_tok_car_green` | 绿车厢 | Green Car |
| `train_tok_story_seed_1` | 播下小种子 | Plant the Seed |
| `train_tok_story_seed_2` | 长出小绿芽 | Little Green Sprout |
| `train_tok_story_seed_3` | 开出太阳花 | Blooming Sunflower |
| `train_tok_story_egg_1` | 圆圆的鸡蛋 | Whole Egg |
| `train_tok_story_egg_2` | 咔嚓破壳啦 | Cracking Shell |
| `train_tok_story_egg_3` | 毛茸茸小鸡 | Fluffy Chick |
| `train_ab_q3_prompt` | 红车厢、绿车厢、红车厢、绿车厢，下一节轮到谁啦？ | Red, Green, Red, Green, which car comes next? |
| `train_ab_q4_prompt` | 蓝车厢、绿车厢、蓝车厢，接下来该挂哪节车厢呢？ | Blue, Green, Blue, which car comes next? |
| `train_ab_q5_prompt` | 红车厢、黄车厢、红车厢、黄车厢，问号挂哪一节？ | Red, Yellow, Red, Yellow, pick the next car! |
| `train_aabb_q3_prompt` | 黄黄、蓝蓝、黄，按两个两个排，再挂哪一节车厢？ | Yellow Yellow, Blue Blue, Yellow, which car completes the pair? |
| `train_aab_q4_prompt` | 两节绿配一节红：绿、绿、红，绿、绿，下一节是谁？ | Two Greens and one Red: Green, Green, Red, Green, Green, what next? |
| `train_egg_q5_prompt` | 圆圆的鸡蛋和毛茸茸小鸡中间，发生了什么呀？ | Between the whole egg and the fluffy chick, what happens? |
| `train_cat_q3_prompt` | 毛毛虫结成小茧蛹之后，最后会变成谁飞出来呢？ | After the caterpillar rests in its chrysalis, who flies out? |
| `train_cat_q4_prompt` | 毛毛虫变成花蝴蝶之前，中间要先变成什么呢？ | Between little caterpillar and butterfly, what comes in the middle? |
| `train_abc_q3_prompt` | 蓝、黄、绿，蓝、黄，三种颜色轮流排，下一节挂谁？ | Blue, Yellow, Green, Blue, Yellow, which car comes next? |
| `train_abc_q4_prompt` | 红、绿、蓝，红，问号这节车厢应该是什么颜色？ | Red, Green, Blue, Red, which color car belongs at the question mark? |
| `train_tok_story_caterpillar_1` | 圆滚滚毛毛虫 | Little Caterpillar |
| `train_tok_story_caterpillar_2` | 安静的小茧蛹 | Cozy Chrysalis |
| `train_tok_story_caterpillar_3` | 美丽花蝴蝶 | Colorful Butterfly |

## 8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `boat_make5_intro` | 五座小木船已经坐了三只小青蛙，还空着两个座位！按确认键让它们跳上船凑满五只吧！ | The five seat boat has three frogs and two empty seats! Press O K to fill all five! |
| `boat_subtract_intro` | 船上本来有五只小青蛙，按一下确认键，看两只跳上岸后船上还剩几只！ | Five frogs are on the boat! Press O K to watch two hop ashore and see how many stay! |
| `boat_make10_intro` | 十格大木船已经坐了七只小青蛙，下排还空三格！按确认键凑满十只出发吧！ | The ten seat boat has seven frogs and three empty seats! Press O K to make ten! |
| `boat_make5_reveal` | 三加二等于五！五个座位全坐满啦！再按确认键亲自当小船长吧！ | Three plus two makes five! Full boat! Press O K again to play! |
| `boat_subtract_reveal` | 五减二等于三！跳上岸两只，船上还剩三只！再按确认键开始闯关吧！ | Five minus two leaves three frogs in the boat! Press O K to start! |
| `boat_make10_reveal` | 七加三等于十！十格船满员开船咯！再按确认键开始挑战吧！ | Seven plus three makes ten! Full ten frame boat! Press O K to challenge! |
| `boat_b5_g1_prompt` | 五座小木船坐了三只青蛙，看空位还差两只坐满！ | Three frogs aboard, two empty seats left to make five! |
| `boat_b5_q1_prompt` | 船上已经坐了两只小青蛙，还要再上几只才能坐满五个座位？ | Two frogs are on the boat, how many more to fill all five seats? |
| `boat_b5_q2_prompt` | 四只青蛙坐在船上，还差几只就能凑满五只开船啦？ | Four frogs aboard, how many more to make five? |
| `boat_sub_g1_prompt` | 原来五只小青蛙，跳上岸两只，船上还剩三只！ | Five frogs, two hopped ashore, three are left on the boat! |
| `boat_sub_q1_prompt` | 五只青蛙里有一只跳到岸上草地啦，木船上还剩几只？ | Five frogs, one hopped ashore, how many stay in the boat? |
| `boat_sub_q2_prompt` | 六只小青蛙跳上岸四只，数数船舱里还剩几只呢？ | Six frogs, four hopped ashore, how many remain? |
| `boat_b10_g1_prompt` | 上排五只加下排两只是七只，还空三格，七加三等于十！ | Seven aboard and three empty seats, seven plus three makes ten! |
| `boat_b8_q1_prompt` | 八座木船已经坐了五只小青蛙，还差几只凑满八只？ | Five frogs in an eight seat boat, how many more to make eight? |
| `boat_b10_q2_prompt` | 十格大船已经坐了六只青蛙，还要几只才能凑满十只？ | Six frogs in the ten seat boat, how many more make ten? |
| `boat_grad_g1_prompt` | 十格大船坐了八只青蛙，还差两只凑成十！ | Eight aboard, add two more to make ten! |
| `boat_grad_q1_prompt` | 六只青蛙跳上岸两只，木船上还剩几只呢？ | Six frogs, two hopped ashore, how many remain? |
| `boat_grad_q2_prompt` | 上排坐满五只，下排全空着，五加几等于十呢？ | Top row has five, how many more in the bottom row to make ten? |
| `boat_b5_q3_prompt` | 五座小木船只坐了一只小青蛙，还要再上几只才能坐满五只？ | One frog is on the five seat boat, how many more to make five? |
| `boat_b5_q4_prompt` | 三只小青蛙坐在五座木船上，还空着几个座位呢？ | Three frogs are on the five seat boat, how many empty seats are left? |
| `boat_sub_q3_prompt` | 五只小青蛙跳上岸三只，木船上还剩几只小青蛙？ | Five frogs, three hopped ashore, how many frogs stay in the boat? |
| `boat_sub_q4_prompt` | 六只小青蛙跳上岸三只，数一数船舱里还剩几只？ | Six frogs, three hopped ashore, how many remain in the boat? |
| `boat_sub_q5_prompt` | 六只小青蛙有一只跳上岸啦，木船上还剩几只呢？ | Six frogs, one hopped ashore, how many stay on the boat? |
| `boat_b8_q3_prompt` | 八座木船已经坐了六只小青蛙，还差几只凑满八只？ | Six frogs in an eight seat boat, how many more to make eight? |
| `boat_b10_q4_prompt` | 十格大船已经坐了九只小青蛙，只差几只就凑满十只啦？ | Nine frogs in the ten seat boat, how many more to make ten? |
| `boat_b10_q5_prompt` | 十格大船坐了七只小青蛙，还要再上几只凑成十？ | Seven frogs in the ten seat boat, how many more make ten? |
| `boat_grad_q3_prompt` | 八只小青蛙跳上岸三只，大木船上还剩几只呢？ | Eight frogs, three hopped ashore, how many remain on the boat? |
| `boat_grad_q4_prompt` | 十格大船已经坐了八只青蛙，还要几只凑满十只？ | Eight frogs in the ten seat boat, how many more make ten? |
| `boat_sub10_q1_prompt` | 十格大船十只青蛙跳上岸三只，船上还剩几只？ | Ten frogs on the big boat, three hopped ashore, how many stay on the boat? |
| `boat_sub10_q2_prompt` | 十只小青蛙跳上岸四只，数一数大木船上还剩几只？ | Ten frogs, four hopped ashore, how many frogs remain on the boat? |
| `boat_sub8_q3_prompt` | 八只小青蛙跳上岸两只，木船上还剩几只小青蛙？ | Eight frogs, two hopped ashore, how many remain in the boat? |

## 9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `grid_sudoku_intro` | 动物树屋捉迷藏：每一横排、每一竖列的小动物都不能重复哦！按确认键揭晓问号窗是谁！ | In the Treehouse Sudoku, each row and column has every friend once! Press O K! |
| `grid_mirror_intro` | 蝴蝶左右两片翅膀像照镜子一样对称！靠近身体的斑点还在里面，按确认键合上对称右翅吧！ | Butterfly wings are mirror images! Press O K to mirror the left wing onto the right! |
| `grid_compose_intro` | 看这两块弯弯的半圆积木，按一下确认键把它们面对面拼起来会变成什么呢？ | Press O K to slide the two semicircles together into a brand new shape! |
| `grid_clue_intro` | 侦探排除法：打叉的线索代表不是它！按确认键排除干扰，抓出真正的神秘朋友吧！ | Crossed out clues tell us what to rule out! Press O K to find the mystery friend! |
| `grid_intro_done` | 推理完全正确！再按一次确认键亲自开始大闯关吧！ | Brilliant deduction! Press O K again to start the challenge! |
| `grid_s2_g1_prompt` | 看第二排已经有棕小熊了，不能重复，所以右下角是小白兔！ | Row two already has Bear, so Bunny goes in the corner! |
| `grid_s2_q1_prompt` | 第一排已经有绿青蛙、下面有小白兔，右上角该住谁呢？ | Top row has Frog already, who belongs top right? |
| `grid_s2_q2_prompt` | 每排都有青蛙和小熊，左上角窗户缺了谁呢？ | Each row has Frog and Bear, who is missing top left? |
| `grid_mir_g1_prompt` | 靠近身体的是黄大点，外边是蓝小点，选第一片镜像右翅！ | Big yellow dot near the body, small blue dot outside, pick wing one! |
| `grid_mir_q1_prompt` | 注意看靠近身体中轴的大红点，哪一片右翅膀才是照镜子对称的？ | Red big dot stays closest to the body, which wing mirrors it? |
| `grid_mir_q2_prompt` | 内侧绿大点、外侧红小点，找出对称的右翅膀吧！ | Green inside, red outside, pick the mirror wing! |
| `grid_s3_g1_prompt` | 最下面一排已经有绿青蛙和小白兔啦，还缺棕小熊！ | Bottom row has Frog and Bunny, so Bear completes it! |
| `grid_s3_q1_prompt` | 第一横排已经有小白兔和棕小熊，中间问号格应该住谁呢？ | Top row has Bunny and Bear, who belongs in the middle? |
| `grid_s3_q2_prompt` | 看正中间这一排和这一列，已经有白兔和青蛙，正中心是谁？ | Check the middle row and column, who is missing in the center? |
| `grid_cmp_g1_prompt` | 两块弯弯的蓝半圆面对面合起来，正好拼成大圆球！ | Two blue semicircles join into a full circle! |
| `grid_cmp_q1_prompt` | 两块红色直角三角形斜边贴在一起，会拼成什么图形呢？ | Put the two red right triangles together, what shape do they form? |
| `grid_cmp_q2_prompt` | 把红三角屋顶盖在黄方块上面，会拼成什么呢？ | Put the red triangle on top of the yellow square! |
| `grid_el_g1_prompt` | 排除小白兔，再排除蓝帽子，剩下的神秘朋友就是戴红帽的棕小熊！ | Not Bunny, not Blue Hat, it's Bear in the Red Hat! |
| `grid_el_q1_prompt` | 看上面的打叉线索：它不是棕小熊，也没戴红帽子，猜猜是谁？ | Not Bear, and not wearing a Red Hat, who is it? |
| `grid_el_q2_prompt` | 排除绿青蛙，再排除黄帽子，找出真正的神秘朋友吧！ | Rule out Frog and Yellow Hat, who is left? |
| `grid_opt_bunny` | 小白兔 | Bunny |
| `grid_opt_bear` | 棕小熊 | Bear |
| `grid_opt_frog` | 绿青蛙 | Frog |
| `wing_opt_yellow_blue_mir` | 内侧大黄点、外侧小蓝点 | Big yellow inside, small blue outside |
| `wing_opt_yellow_blue_shift` | 外侧大黄点、内侧小蓝点 | Big yellow outside, small blue inside |
| `wing_opt_green_red_mir` | 内侧大绿点、外侧小红点 | Big green inside, small red outside |
| `wing_opt_green_red_shift` | 外侧大绿点、内侧小红点 | Big green outside, small red inside |
| `wing_opt_red_yellow_mir` | 内侧大红点、外侧小黄点 | Big red inside, small yellow outside |
| `wing_opt_red_yellow_shift` | 外侧大红点、内侧小黄点 | Big red outside, small yellow inside |
| `wing_opt_blue_yellow_mir` | 内侧大蓝点、外侧小黄点 | Big blue inside, small yellow outside |
| `wing_opt_red_green_mir` | 内侧大红点、外侧小绿点 | Big red inside, small green outside |
| `grid_cmp_two_semicircles_to_circle` | 拼成大圆球 | Full Circle |
| `grid_cmp_two_triangles_to_square` | 拼成正方形 | Square Block |
| `grid_cmp_square_triangle_to_house` | 拼成尖顶小屋 | Pointy House |
| `grid_sus_red_bear` | 红帽棕小熊 | Red Hat Bear |
| `grid_sus_red_bunny` | 红帽小白兔 | Red Hat Bunny |
| `grid_sus_red_frog` | 红帽绿青蛙 | Red Hat Frog |
| `grid_sus_blue_bear` | 蓝帽棕小熊 | Blue Hat Bear |
| `grid_sus_blue_bunny` | 蓝帽小白兔 | Blue Hat Bunny |
| `grid_sus_blue_frog` | 蓝帽绿青蛙 | Blue Hat Frog |
| `grid_sus_yellow_bear` | 黄帽棕小熊 | Yellow Hat Bear |
| `grid_sus_yellow_bunny` | 黄帽小白兔 | Yellow Hat Bunny |
| `grid_sus_yellow_frog` | 黄帽绿青蛙 | Yellow Hat Frog |
| `grid_s2_q3_prompt` | 第一排有小白兔和棕小熊，左下角窗户该住谁呢？ | Top row has Bunny and Bear, who belongs in the bottom left window? |
| `grid_s2_q4_prompt` | 看清楚每排每列都不重复，右下角问号窗藏着谁？ | No repeats in any row or column, who is in the bottom right window? |
| `grid_mir_q3_prompt` | 靠近身体是大蓝点，外缘是小黄点，选出镜像对称的右翅膀！ | Big blue dot near the body, small yellow dot outside, pick the mirror wing! |
| `grid_mir_q4_prompt` | 帮金黄蝴蝶找右翅：内侧大绿点、外侧小蓝点，选哪一片？ | Big green dot inside, small blue dot outside, which wing mirrors it? |
| `grid_s3_q3_prompt` | 看最下面一排，已经有棕小熊和绿青蛙，左下角是谁？ | Bottom row has Bear and Frog already, who goes bottom left? |
| `grid_s3_q4_prompt` | 看最右边一列，已经有小白兔和绿青蛙，右上角缺了谁？ | Right column has Bunny and Frog, who is missing top right? |
| `grid_cmp_q3_prompt` | 两块绿色小正方形并排贴在一起，会拼成什么图形呢？ | Slide two green squares side by side, what shape do they make? |
| `grid_el_q3_prompt` | 看打叉线索：不是小白兔，也没戴红帽子，神秘朋友是谁？ | Check the clues: not Bunny, and not Red Hat, who is the mystery friend? |
| `grid_el_q4_prompt` | 排除棕小熊，再排除黄帽子，剩下的好朋友是谁呢？ | Rule out Bear and rule out Yellow Hat, who is left? |
| `grid_cmp_two_squares_to_rectangle` | 拼成长方形 | Long Rectangle |
| `wing_opt_yellow_green_mir` | 内侧大黄点、外侧小绿点 | Big yellow inside, small green outside |
| `wing_opt_yellow_green_shift` | 外侧大黄点、内侧小绿点 | Big yellow outside, small green inside |
| `wing_opt_yellow_red_mir` | 内侧大黄点、外侧小红点 | Big yellow inside, small red outside |
| `wing_opt_yellow_red_shift` | 外侧大黄点、内侧小红点 | Big yellow outside, small red inside |
| `wing_opt_blue_yellow_shift` | 外侧大蓝点、内侧小黄点 | Big blue outside, small yellow inside |
| `wing_opt_blue_green_mir` | 内侧大蓝点、外侧小绿点 | Big blue inside, small green outside |
| `wing_opt_blue_green_shift` | 外侧大蓝点、内侧小绿点 | Big blue outside, small green inside |
| `wing_opt_blue_red_mir` | 内侧大蓝点、外侧小红点 | Big blue inside, small red outside |
| `wing_opt_blue_red_shift` | 外侧大蓝点、内侧小红点 | Big blue outside, small red inside |
| `wing_opt_green_yellow_mir` | 内侧大绿点、外侧小黄点 | Big green inside, small yellow outside |
| `wing_opt_green_yellow_shift` | 外侧大绿点、内侧小黄点 | Big green outside, small yellow inside |
| `wing_opt_green_blue_mir` | 内侧大绿点、外侧小蓝点 | Big green inside, small blue outside |
| `wing_opt_green_blue_shift` | 外侧大绿点、内侧小蓝点 | Big green outside, small blue inside |
| `wing_opt_red_blue_mir` | 内侧大红点、外侧小蓝点 | Big red inside, small blue outside |
| `wing_opt_red_blue_shift` | 外侧大红点、内侧小蓝点 | Big red outside, small blue inside |
| `wing_opt_red_green_shift` | 外侧大红点、内侧小绿点 | Big red outside, small green inside |

## 10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)

| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |
| :--- | :--- | :--- |
| `maze_dpad_intro` | 欢迎来到森林迷宫！按遥控器上下左右方向键，就能带小熊绕开石头拿到蜂蜜！ | Welcome to the forest maze! Use the D pad arrows to guide Bear around rocks to the honey! |
| `maze_shop_intro` | 欢迎来到松鼠小超市！先看清小顾客点了哪几样商品，红帘子拉上后凭记忆拿对托盘吧！ | Welcome to Squirrel Shop! Memorize the order before the curtain closes! |
| `maze_code_intro` | 小熊编程三步走！先排好三个箭头指令，小熊就会按顺序自动走到蜂蜜罐！ | Coding Bear! Line up three arrow commands and watch Bear walk step by step! |
| `maze_dpad_intro_done` | 耶！小熊吃到香甜的蜂蜜啦！再按一次确认键亲自用方向键走迷宫吧！ | Yum! Bear reached the honey! Press O K to steer with arrows! |
| `maze_dpad_round_prompt` | 按上下左右方向键，帮小熊避开灰石头，走到金灿灿的蜂蜜罐吧！ | Press Up, Down, Left, or Right to walk Bear to the golden honey jar! |
| `maze_shop_g1_prompt` | 快记住订单：红苹果、蓝牛奶！ | Remember this order: Apple, Milk! |
| `maze_shop_q1_prompt` | 快记住订单：黄香蕉、胡萝卜！ | Remember this order: Banana, Carrot! |
| `maze_shop_q2_prompt` | 快记住订单：红苹果、黄香蕉、蓝牛奶！ | Remember this order: Apple, Banana, Milk! |
| `maze_shop_retry_prompt` | 再回想一下刚才小顾客点的颜色和食物哦！ | Think back to the items in the window! |
| `maze_tray_apple_milk` | 红苹果、蓝牛奶 | Apple, Milk |
| `maze_tray_banana_milk` | 黄香蕉、蓝牛奶 | Banana, Milk |
| `maze_tray_apple_carrot` | 红苹果、胡萝卜 | Apple, Carrot |
| `maze_tray_banana_carrot` | 黄香蕉、胡萝卜 | Banana, Carrot |
| `maze_tray_apple_carrot_milk` | 红苹果、胡萝卜、蓝牛奶 | Apple, Carrot, Milk |
| `maze_tray_banana_milk_carrot` | 黄香蕉、蓝牛奶、胡萝卜 | Banana, Milk, Carrot |
| `maze_tray_apple_banana_milk` | 红苹果、黄香蕉、蓝牛奶 | Apple, Banana, Milk |
| `maze_code_round_prompt` | 想一想小熊走完前两步到了哪一格？补上第三步箭头指令吧！ | Trace the first two steps in your head, which arrow finishes step three? |
| `maze_code_retry_prompt` | 跟着前两个箭头在格子里比划一下，第三步该往哪边走才能拿到蜂蜜呢？ | Follow the first two arrows on the map, which way reaches the honey? |
| `maze_dir_up` | 向上 | Up |
| `maze_dir_down` | 向下 | Down |
| `maze_dir_left` | 向左 | Left |
| `maze_dir_right` | 向右 | Right |
| `maze_shop_q3_prompt` | 快记住订单：红苹果、黄香蕉！ | Remember this order: Apple, Banana! |
| `maze_shop_q4_prompt` | 快记住订单：胡萝卜、蓝牛奶！ | Remember this order: Carrot, Milk! |
| `maze_shop_q5_prompt` | 快记住订单：黄香蕉、胡萝卜、红苹果！ | Remember this order: Banana, Carrot, Apple! |
| `maze_code_mid_prompt` | 仔细看小熊的起点和终点，中间第二步应该填哪个方向箭头？ | Look at Bear's start and the honey jar, which arrow belongs in step two? |
| `maze_tray_apple_banana` | 红苹果、黄香蕉 | Apple, Banana |
| `maze_tray_carrot_milk` | 胡萝卜、蓝牛奶 | Carrot, Milk |
| `maze_tray_banana_carrot_apple` | 黄香蕉、胡萝卜、红苹果 | Banana, Carrot, Apple |
