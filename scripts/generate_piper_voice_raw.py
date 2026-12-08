#!/usr/bin/env python3
"""
Batch pre-generate ALL Chinese and English storybook voice cues across:
  - Home stage, 9 Island Hubs, all 78+ level card titles, Family Profiles, Bridge & Eye-Care
  - All 15 Interactive Theater Engines (intro + guided rounds + quiz variation pools + options + 1..10)
  - Manual Treasure Chest sticker reveal + all 17 Stickers (titles, hints, locked, unlocked)
  - All JSON question/chapter/item packs under app/src/main/assets/
into app/src/main/res/raw/ for instant local MediaPlayer playback, and regenerate:
  - app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt
  - docs/ENGINE_VOICE_LINES.md

Default backend: Open-Source `Qwen3-TTS-12Hz-1.7B` (`ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`, Apache-2.0)
  via local `llama.cpp` (`llama-server` Unix-socket worker pool / `llama-tts` parallel pool)
  with the gentle `Serena` (苏瑶) reference voice (`scripts/voices/serena_suyao_ref.wav`).
Optional fallback backends: `--backend kokoro` (`Kokoro-82M v1.1`) or `--backend piper`.
"""

import argparse
import base64
import concurrent.futures
import glob
import hashlib
import json
import os
import re
import shutil
import socket
import subprocess
import sys
import tempfile
import threading
import time
from pathlib import Path

VALID_RAW_KEY_RE = re.compile(r"^[a-z][a-z0-9_]*$")

BASE_VOICE_LINES = [
    # 0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest) (383 keys)
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_welcome', '欢迎来到魔法森林！按确认键开启今天的小剧场，或者去好玩的小岛探险吧！', "Welcome to Magic Forest! Press O K for today's stage, or pick a fun island!"),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_color', '颜色岛，认识漂亮的色彩与魔法混色！', 'Color Island. Explore bright colors and magic paint mixing!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_number', '数字岛，和小羊、小刺猬一起快乐学数数！', 'Number Island. Count with little sheep, hedgehogs, and river boats!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_logic', '逻辑岛，玩躲猫猫、修形状、开规律小火车！', 'Logic Island. Play peek a boo, build shapes, and drive pattern trains!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_home', '贴纸家园，看看我收集的可爱贴纸吧！', 'Sticker Home. Come see all the cute stickers you collected!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'color_hub_welcome', '欢迎来到颜色岛！选一节好玩的颜色课开始吧！', 'Welcome to Color Island! Pick a colorful lesson to begin!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'mix_red_yellow', '咕嘟咕嘟！红色加上黄色，会变成什么颜色呢？', 'Bubble bubble! What color do you get when you mix Red and Yellow?'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'mix_blue_yellow', '咕嘟咕嘟！蓝色加上黄色，会变成什么颜色呢？', 'Bubble bubble! What color do you get when you mix Blue and Yellow?'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'mix_red_blue', '咕嘟咕嘟！红色加上蓝色，会变成什么颜色呢？', 'Bubble bubble! What color do you get when you mix Red and Blue?'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'feedback_great', '太棒啦！你真聪明！', 'Great job! You are so clever!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'feedback_retry', '没关系，我们再仔细看一看，再试一次吧！', 'That is okay. Let us look closely and try again!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'eye_care_sleep', '今天的探险完成啦，小动物要睡觉咯，我们也闭上眼睛休息一下吧！', "Today's adventure is complete! The animals are sleepy, let us rest our eyes too!"),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'exit_confirm', '要休息一下，退出魔法森林吗？', 'Ready to take a break and leave the magic forest?'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'back_to_home', '回到魔法森林首页', 'Back to Magic Forest home.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'parent_map_intro', '家长课程进度地图：按方向键查看每天培养的能力，按确认键可跳选任意一天课程。', '30-Day Curriculum Map: inspect skills and press OK to jump to any day.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'chest_open_invite', '哇，发现一个神秘贴纸宝箱！快按一下确认键，亲手打开宝箱领贴纸吧！', 'Wow, a mystery sticker chest! Press O K to open the treasure chest!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_rainbow_basket', '哇！获得彩虹小果篮贴纸啦！红黄蓝绿紫，水果真香甜！', 'Yay! You got the Rainbow Basket sticker! Colorful fruits are so yummy!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_magic_cauldron', '咕嘟咕嘟！获得魔法颜料锅贴纸啦！混色魔法真神奇！', 'Bubble bubble! You unlocked the Magic Color Pot sticker!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_fluffy_sheep', '咩咩咩！获得小绵羊贴纸啦！一二三四五，数数真开心！', 'Baa baa! You got the Fluffy Sheep sticker! Counting is so much fun!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_bear_trio', '哇！获得套娃熊宝宝贴纸啦！大中小排好队，你真聪明！', 'Hooray! You got the Bear Trio sticker! Big, medium, and small!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_music_drum', '咚咚咚！获得叮咚小鼓手贴纸啦！你的小耳朵真灵敏！', 'Boom boom! You unlocked the Happy Drum sticker! Great listening!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_peek_bunny', '蹦蹦跳！获得躲猫猫小兔贴纸啦！长耳朵藏不住，一下就被你找到咯！', "Hop hop! You got the Peek a Boo Bunny sticker! Those long ears couldn't hide from you!"),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_shape_carpenter', '叮叮当！获得巧手小木匠贴纸啦！圆轮子、方窗户、尖屋顶，全都修好咯！', 'Tap tap! You unlocked the Shape Builder sticker! Circles, squares, and triangles fit right in!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_berry_hedgehog', '沙沙沙！获得果果小刺猬贴纸啦！不多不少背满红果子，数感真棒！', 'Rustle rustle! You got the Berry Hedgehog sticker! You counted every berry just right!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_pattern_captain', '呜呜咔嚓！获得规律小火车长贴纸啦！车厢按规律排得整整齐齐，出发咯！', 'Choo choo! You unlocked the Pattern Captain sticker! All aboard the rainbow pattern train!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_forest_detective', '咔嚓发现线索！获得森林小侦探贴纸啦！火眼金睛，什么秘密都难不倒你！', 'Case solved! You got the Forest Detective sticker! Nothing escapes your sharp eyes!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_river_captain', '扬帆起航！获得渡河小船长贴纸啦！凑五凑十算得又快又准，开船咯！', 'Anchors aweigh! You unlocked the River Boat Captain sticker! Make five, make ten, full speed ahead!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_maze_explorer', '叮咚寻宝成功！获得迷宫小探险家贴纸啦！记得牢、走得准，金蜂蜜归你咯！', 'Treasure found! You unlocked the Maze Explorer sticker! Smart memory and super navigation!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_0', '欢迎来到贴纸家园！去各个小岛闯关开启百宝箱，就能收集可爱贴纸哦！', 'Welcome to Sticker Home! Open treasure chests on the islands to collect cute stickers!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_1', '欢迎来到贴纸家园！你已经收集了 1 枚贴纸，按确认键听听它说话吧！', 'Welcome to Sticker Home! You have 1 sticker. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_2', '欢迎来到贴纸家园！你已经收集了 2 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 2 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_3', '欢迎来到贴纸家园！你已经收集了 3 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 3 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_4', '欢迎来到贴纸家园！你已经收集了 4 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 4 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_5', '欢迎来到贴纸家园！你已经收集了 5 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 5 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_6', '欢迎来到贴纸家园！你已经收集了 6 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 6 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_7', '欢迎来到贴纸家园！你已经收集了 7 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 7 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_8', '欢迎来到贴纸家园！你已经收集了 8 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 8 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_9', '欢迎来到贴纸家园！你已经收集了 9 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 9 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_10', '欢迎来到贴纸家园！你已经收集了 10 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 10 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_11', '欢迎来到贴纸家园！你已经收集了 11 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 11 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_12', '欢迎来到贴纸家园！你已经收集了 12 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 12 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_rainbow_basket', '彩虹小果篮', 'Rainbow Basket'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_magic_cauldron', '魔法颜料锅', 'Magic Color Pot'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_fluffy_sheep', '咩咩小绵羊', 'Fluffy Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_bear_trio', '套娃熊宝宝', 'Bear Trio'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_music_drum', '叮咚小鼓手', 'Happy Drum'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_peek_bunny', '躲猫猫小兔', 'Peek a Boo Bunny'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_shape_carpenter', '巧手小木匠', 'Shape Builder'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_berry_hedgehog', '果果小刺猬', 'Berry Hedgehog'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_pattern_captain', '规律小火车长', 'Pattern Captain'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_forest_detective', '森林小侦探', 'Forest Detective'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_river_captain', '渡河小船长', 'River Boat Captain'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_maze_explorer', '迷宫小探险家', 'Maze Explorer'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_rainbow_basket', '果园认颜色解锁', 'Play Color Orchard'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_magic_cauldron', '混色实验解锁', 'Mix Magic Colors'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_fluffy_sheep', '数小羊与比多少解锁', 'Count Fluffy Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_bear_trio', '比大小与分类箱解锁', 'Sort Sizes and Boxes'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_music_drum', '木窗听音与节奏解锁', 'Play Sound Window'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_peek_bunny', '拨草躲猫猫配对解锁', 'Play Peek a Boo'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_shape_carpenter', '圆方三角修补拼图解锁', 'Fix Shapes and Wings'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_berry_hedgehog', '刺猬背果与松果阵解锁', 'Count Berries and Cones'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_pattern_captain', '开规律小火车接龙解锁', 'Drive Pattern Train'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_forest_detective', '影子侦探与树屋数独解锁', 'Solve Clues and Sudoku'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_river_captain', '木船凑五凑十渡河解锁', 'Sail Make Five and Make Ten'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_maze_explorer', '方向键迷宫与记订单解锁', 'Clear Maze and Memory'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_rainbow_basket', '去颜色岛摘果子，打开百宝箱就能获得彩虹小果篮贴纸啦！', 'Pick colorful fruits on Color Island and open the treasure chest to unlock Rainbow Basket!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_magic_cauldron', '去颜色岛玩颜料魔法锅，打开百宝箱就能获得魔法颜料锅贴纸啦！', 'Mix colors in the Magic Color Pot and open the chest to unlock this sticker!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_fluffy_sheep', '去数字岛和小绵羊一起学数数，打开百宝箱就能获得咩咩小绵羊贴纸啦！', 'Count sheep on Number Island and open the chest to unlock Fluffy Sheep!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_bear_trio', '去逻辑岛帮三只小熊排排坐，打开百宝箱就能获得套娃熊宝宝贴纸啦！', 'Help the three bears sort by size on Logic Island to unlock Bear Trio!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_music_drum', '去音乐岛推开奇妙声音木窗，打开百宝箱就能获得叮咚小鼓手贴纸啦！', 'Listen closely on Music Island and open the chest to unlock Happy Drum!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_peek_bunny', '去逻辑岛玩长耳朵躲猫猫与喂胡萝卜，打开百宝箱就能获得躲猫猫小兔贴纸啦！', 'Play Peek a Boo and feed Little Bunny on Logic Island to unlock Peek a Boo Bunny!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_shape_carpenter', '去逻辑岛修好圆轮子、方窗户和对称翅膀，打开百宝箱就能获得巧手小木匠贴纸啦！', 'Fix round wheels, square windows, and mirror wings to unlock Shape Builder!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_berry_hedgehog', '去数字岛帮小刺猬按数背果子、数松果，打开百宝箱就能获得果果小刺猬贴纸啦！', 'Help Hedgehog count berries and pinecones on Number Island to unlock Berry Hedgehog!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_pattern_captain', '去逻辑岛开嘟嘟规律小火车接好车厢，打开百宝箱就能获得规律小火车长贴纸啦！', 'Connect the cars on the Pattern Train and open the chest to unlock Pattern Captain!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_forest_detective', '去逻辑岛找影子线索、闯树屋数独，打开百宝箱就能获得森林小侦探贴纸啦！', 'Solve shadow mysteries and Treehouse Sudoku to unlock Forest Detective!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_river_captain', '去数字岛开渡河小木船凑满五和十，打开百宝箱就能获得渡河小船长贴纸啦！', 'Fill the Make Five and Make Ten river boats on Number Island to unlock River Boat Captain!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_maze_explorer', '去逻辑岛闯方向键迷宫和松鼠小超市，打开百宝箱就能获得迷宫小探险家贴纸啦！', 'Guide Bear through the forest maze and Squirrel Shop to unlock Maze Explorer!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_1', '一', 'One'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_2', '二', 'Two'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_3', '三', 'Three'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_4', '四', 'Four'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_5', '五', 'Five'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_6', '六', 'Six'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_7', '七', 'Seven'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_8', '八', 'Eight'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_9', '九', 'Nine'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'num_10', '十', 'Ten'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_music', '音乐岛，推开奇妙声音木窗，听动物、自然与乐器的歌声吧！', 'Music Island. Open the sound window and listen to animals, nature, and instruments!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'number_hub_welcome', '欢迎来到数字岛！选一节好玩的数感课开始吧！', 'Welcome to Number Island! Pick a fun counting game to begin!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'logic_hub_welcome', '欢迎来到逻辑岛！选一节有趣的思维小剧场开始吧！', 'Welcome to Logic Island! Pick a fun puzzle stage to begin!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'music_hub_welcome', '欢迎来到音乐岛！竖起小耳朵，选一扇声音木窗推开吧！', 'Welcome to Music Island! Pick a sound window and listen closely!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_switch_profile', '切换宝宝档案或年龄段课程', 'Switch child profile or age path.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_start_age_2', '感官小剧场开启啦！一共 2 小节，按确认键开始探险吧！', 'Age two sensory stage! Two fun parts today, press O K to start!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_start_age_3', '分类小剧场开启啦！一共 3 小节，按确认键开始探险吧！', 'Age three stage! Three fun parts today, press O K to start!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_start_age_4', '规律小剧场开启啦！一共 3 小节，按确认键开始探险吧！', 'Age four explorer stage! Three fun parts today, press O K to start!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_start_age_5_6', '思维小剧场开启啦！一共 3 小节，按确认键开始探险吧！', 'Ages five to six logic stage! Three fun parts today, press O K to start!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_continue_2', '太棒啦！按确认键继续今天的第 2 小节吧！', 'Awesome! Press O K to continue with part two!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_continue_3', '马上通关开宝箱啦！按确认键继续今天的第 3 小节吧！', 'Almost at the treasure chest! Press O K to continue with part three!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_done_2', '今天 2 节课都完成啦！按确认键可以再玩一遍哦！', 'All two parts done today! Press O K anytime to play again!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'home_stage_done_3', '今天 3 节课都完成啦！按确认键可以再玩一遍哦！', 'All three parts done today! Press O K anytime to play again!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'hub_filter_show_all', '按确认键展开全部年龄段关卡', 'Press O K to show all age levels.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'hub_filter_age_fit', '按确认键只看当前年龄段精选课程', 'Press O K to show age matched picks.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'hub_ahead_confirm_prompt', '这是后面的课，再按一次确认键也可以提前玩哦！', 'This lesson comes later. Press O K again to start anyway!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'lang_not_supported', '当前语言暂不支持这一关哦', 'This level is not available in the current language.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'bridge_step_1_done', '第 1 节完成啦！按确认键进入下一节趣味闯关吧！', 'Part one complete! Press O K for the next fun stage!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'bridge_step_2_done', '第 2 节完成啦！再闯一关就能开启今日神秘百宝箱咯！', 'Part two complete! One more stage to unlock the mystery treasure chest!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'eye_care_unlocked', '验证成功，欢迎回到魔法森林！', 'Unlocked! Welcome back to Magic Forest!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_select_intro', '现在是谁在玩呀？选一个宝宝头像，或者进入家长中心查看课程进度地图！', 'Who is playing today? Pick a profile or open Parent Center!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_create_intro', '选一个可爱头像和宝宝年龄，就可以创建新档案啦！', 'Pick a cute avatar and age to add a child!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_gate_intro', '请爸爸妈妈算一算，验证通过后进入 30 天课程进度地图与档案管理。', 'Parent check! Solve the sum to open the 30-day curriculum map.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_manage_pick_intro', '家长管理模式：请选择要修改年龄或删除的宝宝档案。', 'Parent mode: pick a profile to edit age or delete.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_manage_edit_intro', '请选择新的年龄保存，或删除该档案。', 'Pick a new age to save, or delete this profile.'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_bear_2', '小熊，2岁', 'Bear, Age 2'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_bear_3', '小熊，3岁', 'Bear, Age 3'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_bear_4', '小熊，4岁', 'Bear, Age 4'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_bear_5', '小熊，5岁', 'Bear, Age 5'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_bear_6', '小熊，6岁', 'Bear, Age 6'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_sheep_2', '小羊，2岁', 'Sheep, Age 2'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_sheep_3', '小羊，3岁', 'Sheep, Age 3'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_sheep_4', '小羊，4岁', 'Sheep, Age 4'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_sheep_5', '小羊，5岁', 'Sheep, Age 5'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_sheep_6', '小羊，6岁', 'Sheep, Age 6'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_apple_2', '苹果，2岁', 'Apple, Age 2'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_apple_3', '苹果，3岁', 'Apple, Age 3'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_apple_4', '苹果，4岁', 'Apple, Age 4'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_apple_5', '苹果，5岁', 'Apple, Age 5'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_apple_6', '苹果，6岁', 'Apple, Age 6'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_drum_2', '鼓手，2岁', 'Drummer, Age 2'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_drum_3', '鼓手，3岁', 'Drummer, Age 3'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_drum_4', '鼓手，4岁', 'Drummer, Age 4'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_drum_5', '鼓手，5岁', 'Drummer, Age 5'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'profile_card_drum_6', '鼓手，6岁', 'Drummer, Age 6'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_day1_red_apple', '红色的苹果', 'Red Apple'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_day2_yellow_banana', '黄色的香蕉', 'Yellow Banana'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_review_red_yellow', '红黄小复习', 'Red & Yellow Review'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_day3_blue_berry', '蓝色的蓝莓', 'Blue Blueberry'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_day4_green_pear', '绿色的小梨', 'Green Pear'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_day5_orange_fruit', '橙色的橘子', 'Orange'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d09_one_and_many', '一颗星与许多星', 'One & Many Stars'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day1_one', '1 只小羊', '1 Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day2_two', '2 只小羊', '2 Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d06_hedgehog_take_3', '小刺猬背 3 颗果', 'Hedgehog Takes 3'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day3_three', '3 只小羊', '3 Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_review_1_3', '1到3 小复习', 'Review 1–3'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d10_count_4_ducks', '4 只小鸭排成行', '4 Little Ducks in a Row'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day4_four', '4 只小羊', '4 Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day5_five', '5 只小羊', '5 Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d04_pinecone_5_6', '5 与 6 的松果阵', '5 & 6 Pinecones'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d06_number_conserve', '松果排宽还是一样多', 'Same Count, Wide or Tight!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d10_compare_7_8', '7 与 8 的果子摊', '7 & 8 Fruit Stalls'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d01_boat_split_5', '5 座小木船凑满员', 'Make-5 River Boat'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d05_boat_subtract', '小木船下船减法记', 'Hop-Ashore Subtraction'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d08_boat_make_10', '双船凑 8 与凑 10', 'Make-8 & Make-10 Boats'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d12_magic_academy', '魔法学院毕业礼', 'Magic Academy Graduation'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d01_peek_ears', '长耳朵躲猫猫', 'Long-Eared Peek-a-Boo'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d03_feed_carrot', '小兔子吃胡萝卜', 'Feed Bunny a Carrot'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d07_peek_tails', '大尾巴藏哪儿了', 'Whose Fluffy Tail?'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d10_wear_hat_shoes', '宝宝穿鞋戴帽', 'Put On Hat & Shoes'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d12_toddler_gala', '森林周岁游园会', 'Forest Toddler Gala'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d01_round_wheel', '咕噜噜的圆轮子', 'Rolling Round Wheels'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d04_square_window', '四四方方的窗户', 'Square Cabin Window'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d05_toy_fruit_sort', '玩具水果分分家', 'Sort Toys & Fruits'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d07_triangle_roof', '尖尖角的三角形', 'Pointy Triangle Roof'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d08_up_down_in_out', '树上小鸟屋里狗', 'Up, Down, Inside & Out'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d11_rainy_outfit', '下雨天穿什么呀', 'Dress for the Weather'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d01_balloon_patch', '热气球双色补丁', 'Balloon Color-Shape Patch'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d03_train_ab', '嘟嘟火车 AB 接龙', 'Choo-Choo AB Train'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d05_shadow_detective', '谁的影子藏树后', 'Forest Shadow Detective'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d07_train_aabb', '小火车 AABB 变奏', 'AABB Pattern Train'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d08_missing_puzzle', '缺失一角的绘本画', 'Missing Picture Piece'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d09_seed_story_order', '小种子发芽记', 'Little Seed Story Order'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d11_triple_attribute', '大小形状三合一', 'Size, Color & Shape Match'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d12_rainbow_captain', '彩虹列车长毕业秀', 'Rainbow Train Captain'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d02_forest_maze', '森林寻宝走迷宫', 'D-Pad Forest Maze'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d03_sudoku_2x2', '树屋 2×2 捉迷藏', '2×2 Treehouse Sudoku'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d04_butterfly_mirror', '蝴蝶翅膀画对称', 'Butterfly Mirror Wings'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d06_shop_memory', '松鼠店员记订单', 'Squirrel Shop Memory'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d07_sudoku_3x3', '树屋 3×3 大推理', '3×3 Treehouse Sudoku'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d09_shape_compose', '积木翻转拼新形', 'Flip & Combine Shapes'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d10_clue_elimination', '神秘朋友排除法', 'Mystery Friend Clues'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d11_code_bear_3step', '小熊编程三步走', '3-Step Coding Bear'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_logic_sort_big', '认识大', 'Meet Big'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_logic_sort_medium_small', '中和小', 'Medium & Small'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_logic_sort_lineup', '大中小排队', 'Line Them Up'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d02_red_apple', '红彤彤的大苹果', 'Bright Red Apple'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d04_yellow_banana', '黄澄澄的小香蕉', 'Sunny Yellow Banana'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d05_big_umbrella', '大象的大雨伞', 'Big Umbrella for Elephant'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d06_red_yellow_party', '红黄果篮小派对', 'Red & Yellow Party'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d08_blue_berry', '蓝莹莹的蓝莓果', 'Sweet Blueberries'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d02_count_1_2', '敲木屋叫 1 和 2', 'Knock & Count 1 and 2'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d03_green_pear', '绿草地与绿小梨', 'Green Meadow & Pear'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d09_orange_tangerine', '暖洋洋的橙橘子', 'Juicy Orange Tangerine'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d12_three_bears_size', '三只小熊比高矮', 'Three Bears Size Order'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d02_color_mix_pot', '红黄变橙魔法锅', 'Magic Color Mixing Pot'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d11_who_knocks_bark', '谁在敲门汪汪叫', 'Who Goes Woof?'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_sound_animals', '动物叫声屋', 'Animal Sound Window'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_sound_weather', '雨声雷声小木窗', 'Rain & Thunder Window'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_sound_vehicles', '呜呜嘀嘀交通屋', 'Choo-Choo & Beep-Beep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_sound_tempo', '快快鼓与慢慢鼓', 'Fast & Slow Drumbeats'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_sound_pitch', '高音鸟与低音熊', 'High Bird & Low Bear'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_rhythm_echo', '节奏回声小拍手', 'Rhythm Pattern Echo'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_hub_balloon_patch', '热气球双色补丁', 'Balloon Color-Shape Patch'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_hub_rainbow_corner', '彩虹圆环补拼图', 'Rainbow Ring Puzzle'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_hub_triple_color', '大小颜色三合一', 'Size, Color & Shape Match'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_hub_rainbow_train', '彩虹三色规律车', 'Rainbow Color Train'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_hub_butterfly_mirror', '彩蝶对称花翅膀', 'Color Mirror Butterfly'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_fruit_detective', '果子小侦探', 'Fruit Detective'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_mix_cauldron', '颜料魔法锅', 'Magic Color Pot'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_compare_more', '比一比谁更多', 'More or Less'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_music_instrument_quiz', '听音辨乐器', 'Guess the Instrument'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_summer_colors_example', '夏日色彩示例包', 'Summer Colors Pack'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d13_purple_grape', '紫莹莹的甜葡萄', 'Sweet Purple Grapes'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d14_farm_chorus', '热闹农场合唱窗', 'Happy Farm Chorus'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d15_pink_strawberry', '粉嫩嫩的甜草莓', 'Sweet Pink Strawberry'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d16_forest_treats', '森林野餐小衣橱', 'Forest Picnic & Closet'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d17_purple_pink_basket', '紫粉甜果小果篮', 'Purple & Pink Basket'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d18_wind_car_parade', '风雨车船大巡游', 'Weather & Vehicle Parade'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d13_purple_pink_orchard', '紫葡萄与粉草莓', 'Purple Grape & Pink Berry'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d14_five_sheep_meadow', '5 只小羊站一排', '5 Sheep in a Row'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d15_shape_workshop', '形状木匠大工坊', 'Master Shape Workshop'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d16_tempo_pitch_concert', '快慢高低音乐会', 'Tempo & Pitch Concert'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d17_rainbow_seven_fruits', '七色彩虹大果园', 'Seven-Color Rainbow Orchard'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d18_little_steward_gala', '生活空间大管家', 'Little Space Steward'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d13_sheep_6_7_pasture', '双排牧场 6 与 7', '6 & 7 Sheep Pasture'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d14_master_alchemy_pot', '大魔法师炼金锅', 'Master Alchemy Cauldron'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d15_life_cycle_trilogy', '生命成长三部曲', 'Life Cycle Trilogy'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d16_pasture_compare_plus', '双牧场比多少挑战', 'Pasture More-or-Equal'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d17_fruit_stall_gala', '丰收五格果摊秀', 'Harvest Five-Frame Gala'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d18_detective_grad_show', '森林大侦探毕业秀', 'Forest Detective Finale'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d13_sheep_8_9_meadow', '丰收牧场 8 与 9', '8 & 9 Sheep Meadow'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d14_boat_subtract_10', '十格大船靠岸减法', 'Ten-Seat Boat Subtraction'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d15_ten_sheep_full', '十全十美 10 只羊', 'Full Ten-Sheep Pasture'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d16_pasture_equal_more', '大牧场多少与相等', 'Big Pasture More & Equal'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d17_treehouse_master_cup', '树屋逻辑大师赛', 'Treehouse Logic Master Cup'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d18_orchestra_grad_gala', '魔法森林毕业盛典', 'Magic Forest Grand Finale'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color', '颜色岛', 'Color Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_day6_purple_grape', '紫色的葡萄', 'Purple Grape'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_day7_pink_strawberry', '粉色的小草莓', 'Pink Strawberry'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_match_level1_pack', '双色果园入门包', 'Two-Color Starter Pack'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_match_level2_pack', '多彩果园进阶包', 'Multi-Color Course Pack'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_mix_master', '大师炼金魔法锅', 'Master Paint Cauldron'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_rainbow_seven', '七色彩虹大果园', 'Rainbow Seven Orchard'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_color_review_purple_pink', '紫粉甜果复习', 'Purple & Pink Review'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_color_orchard_feast', '丰收七彩果园（外置包）', 'Harvest Rainbow Orchard'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_music_forest_symphony', '星空森林交响夜（外置包）', 'Starry Forest Symphony'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_number_pasture_party', '双排牧场数羊派对（外置包）', 'Pasture Sheep Party'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_logic', '逻辑岛', 'Logic Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_logic_three_bears_full', '三只小熊全集挑战', 'Three Bears Full Pack'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number', '数字岛', 'Number Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_compare_challenge', '双排牧场比多少', 'Big Pasture Compare'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day10_ten', '10 只小羊满牧场', '10 Sheep Meadow'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day6_7', '6 与 7 只小羊', '6 & 7 Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_day8_9', '8 与 9 只小羊', '8 & 9 Sheep'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_number_sheep_count_full', '小羊牧场三章闯关', 'Sheep Meadow 3-Chapter'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_sound_farm_chorus', '热闹农场合唱窗', 'Happy Farm Chorus'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_sound_nature_vehicle_mix', '风雨车船听音窗', 'Weather & Vehicle Sounds'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_sound_tempo_pitch_mix', '快慢高低音乐会', 'Tempo & Pitch Concert'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_music_forest_concert', '森林乐团大合奏', 'Forest Orchestra Concert'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_animal', '动物岛，认识农场朋友、动物宝宝和自然家园吧！', 'Animal Island. Meet farm friends, animal babies, and cozy habitats!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_vehicle', '交通岛，开消防车、大飞机、工程车，学红绿灯安全吧！', 'Vehicle Island. Explore rescue trucks, planes, builders, and road safety!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'animal_hub_welcome', '欢迎来到动物岛！选一节可爱的动物生态课开始探险吧！', 'Welcome to Animal Island! Pick a cute animal lesson to start exploring!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'vehicle_hub_welcome', '欢迎来到交通岛！选一节酷酷的车船交通课出发吧！', 'Welcome to Vehicle Island! Pick an awesome vehicle lesson and roll out!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_13', '欢迎来到贴纸家园！你已经收集了 13 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 13 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_14', '欢迎来到贴纸家园！你已经收集了 14 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 14 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_safari_lion', '嗷呜真神气！获得动物小博士贴纸啦！农场森林和大海的动物好朋友全都认识你咯！', 'Roar hooray! You unlocked the Animal Ranger sticker! Every farm, forest, and ocean friend loves you!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_rescue_firetruck', '哔呜哔呜出发啦！获得救援小车长贴纸啦！陆海空车队随时听候你的指挥！', 'Wee-oo wee-oo! You unlocked the Rescue Captain sticker! Land, sea, and sky vehicles are ready to roll!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_safari_lion', '动物小博士', 'Animal Ranger'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_rescue_firetruck', '救援小车长', 'Rescue Captain'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_safari_lion', '动物岛认识小动物解锁', 'Explore Animal Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_rescue_firetruck', '交通岛认识车船飞机解锁', 'Explore Vehicle Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_safari_lion', '去动物岛认识可爱的小动物、找妈妈和动物家园，打开百宝箱就能获得动物小博士贴纸啦！', 'Meet cute animals, find animal moms, and explore homes on Animal Island to unlock Animal Ranger!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_rescue_firetruck', '去交通岛认识消防车、工程车、轮船和大飞机，打开百宝箱就能获得救援小车长贴纸啦！', 'Drive fire trucks, diggers, boats, and airplanes on Vehicle Island to unlock Rescue Captain!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_animal', '动物岛', 'Animal Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_vehicle', '交通岛', 'Vehicle Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_music', '音乐岛', 'Music Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_animal_farm_friends', '农场动物好朋友', 'Farm Animal Friends'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_animal_baby_mom', '动物宝宝找妈妈', 'Animal Baby & Mom'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_animal_favorite_food', '小动物爱吃啥', 'Animal Favorite Foods'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_animal_homes_habitats', '动物温暖的家', 'Cozy Animal Homes'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_animal_coats_footprints', '花纹与小脚印', 'Coats & Pawprints'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_animal_super_skills', '神奇动物本领', 'Animal Super Skills'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_vehicle_everyday_wheels', '马路车车总动员', 'Busy Road Vehicles'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_vehicle_land_sea_air', '陆海空大出发', 'Land, Sea & Sky'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_vehicle_rescue_squad', '城市救援车队', 'City Rescue Squad'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_vehicle_builder_team', '大力工程车队', 'Mighty Builder Trucks'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_vehicle_traffic_safety', '红绿灯小交警', 'Traffic Light Safety'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_vehicle_special_dispatch', '火箭潜艇探险队', 'Rocket & Sub Fleet'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d19_farm_friends', '农场动物好朋友', 'Farm Animal Friends'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d20_everyday_wheels', '马路车车总动员', 'Busy Road Vehicles'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d21_baby_find_mom', '小蝌蚪找妈妈', 'Baby Finds Mommy'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d22_land_sea_air', '汽车轮船大飞机', 'Car, Boat & Airplane'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d23_panda_bamboo', '大熊猫吃翠竹子', 'Panda Loves Bamboo'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d24_rescue_sirens', '消防车出动啦', 'Fire Truck to the Rescue'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d19_animal_menu', '小动物美食家', 'Animal Favorite Foods'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d20_sky_sea_road', '陆海空大出发', 'Land, Sea & Sky Trip'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d21_animal_homes', '小动物住哪里', 'Where Animals Live'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d22_rescue_heroes', '城市救援英雄车', 'City Rescue Squad'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d23_baby_mom_party', '动物母子团圆会', 'Baby & Mom Reunion'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d24_builder_trucks', '工程车大建造', 'Mighty Builder Trucks'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d19_habitat_explorer', '森林海洋栖息地', 'Forest & Ocean Homes'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d20_dig_and_lift', '挖掘机与大吊车', 'Excavator & Big Crane'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d21_stripes_footprints', '花纹脚印大侦探', 'Stripes & Pawprints'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d22_traffic_safety', '红绿灯安全卫士', 'Traffic Light Safety'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d23_animal_superpowers', '动物本领大百科', 'Animal Super Skills'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d24_rescue_captain', '救援车队总动员', 'Rescue Fleet Captain'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d19_footprint_tracker', '脚印纹理追踪师', 'Pawprint & Coat Tracker'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d20_road_safety_pro', '交通安全小交警', 'Little Traffic Officer'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d21_nature_encyclopedia', '奇妙动物生态秀', 'Amazing Animal Science'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d22_mega_construction', '超级工程建造师', 'Mega Construction Team'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d23_habitat_guardian', '地球家园守护官', 'Earth Habitat Guardian'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d24_world_captain_finale', '火箭潜艇总指挥', 'Space & Sea Commander'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_dino', '恐龙岛，孵化恐龙蛋，认识霸王龙、三角龙和神奇化石吧！', 'Dinosaur Island. Hatch dino eggs, meet T-Rex and Triceratops, and dig fossils!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_garden', '蔬果岛，采摘新鲜蔬菜香甜水果，发现植物生长的秘密吧！', 'Garden Island. Harvest crunchy veggies, sweet fruits, and explore how plants grow!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'island_weather', '天气岛，观察晴雨风雪与七彩彩虹，体验春夏秋冬四季变化吧！', 'Weather Island. Discover sun, rain, rainbows, and the four seasons!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'dino_hub_welcome', '欢迎来到恐龙岛！选一节神奇的恐龙与化石课开始探险吧！', 'Welcome to Dinosaur Island! Pick an awesome dino lesson to start exploring!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'garden_hub_welcome', '欢迎来到蔬果岛！选一节新鲜的田园蔬果课开始采摘吧！', 'Welcome to Garden Island! Pick a fresh veggie or fruit lesson to start harvesting!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'weather_hub_welcome', '欢迎来到天气岛！选一节奇妙的四季气象课开始观察吧！', 'Welcome to Weather Island! Pick a fun weather or seasons lesson to begin!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_15', '欢迎来到贴纸家园！你已经收集了 15 枚贴纸，按确认键听听它们说话吧！', 'Welcome to Sticker Home! You have 15 stickers. Press O K to play!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_16', '欢迎来到贴纸家园！你已经收集了 16 枚贴纸，马上就要集齐啦！', 'Welcome to Sticker Home! You have 16 stickers, almost the full collection!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_home_intro_17', '欢迎来到贴纸家园！太厉害啦，你已经集齐全部 17 枚魔法森林贴纸啦！', 'Welcome to Sticker Home! Amazing, you collected all 17 Magic Forest stickers!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_dino_explorer', '咔嚓破壳啦！获得恐龙小专家贴纸啦！长脖子腕龙、三角龙和霸王龙都和你做好朋友咯！', 'Crack roar! You unlocked the Dino Explorer sticker! Brachiosaurus, Triceratops, and T-Rex are your dino buddies!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_veggie_gardener', '大丰收啦！获得蔬果小园丁贴纸啦！红番茄、甜玉米、脆西兰花，不挑食身体棒！', 'Harvest hooray! You unlocked the Garden Chef sticker! Fresh veggies and sweet fruits help you grow strong!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_weather_wizard', '阳光彩虹出现啦！获得气象小博士贴纸啦！春夏秋冬晴雨风雪，大自然的秘密你都懂咯！', 'Sunshine and rainbows! You unlocked the Weather Wizard sticker! Sun, rain, snow, and four seasons are your playground!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_dino_explorer', '恐龙小专家', 'Dino Explorer'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_veggie_gardener', '蔬果小园丁', 'Garden Chef'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_title_weather_wizard', '气象小博士', 'Weather Wizard'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_dino_explorer', '恐龙岛认识恐龙与化石解锁', 'Explore Dinosaur Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_veggie_gardener', '蔬果岛采摘蔬菜水果解锁', 'Explore Garden Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_hint_weather_wizard', '天气岛探索四季与彩虹解锁', 'Explore Weather Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_dino_explorer', '去恐龙岛孵化恐龙蛋、认识霸王龙三角龙和恐龙化石，打开百宝箱就能获得恐龙小专家贴纸啦！', 'Hatch dino eggs, meet T-Rex and Triceratops, and dig fossils on Dinosaur Island to unlock Dino Explorer!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_veggie_gardener', '去蔬果岛认识新鲜蔬菜、香甜水果和植物生长的秘密，打开百宝箱就能获得蔬果小园丁贴纸啦！', 'Harvest crunchy veggies and sweet fruits on Garden Island to unlock Garden Chef!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'sticker_locked_weather_wizard', '去天气岛观察晴雨风雪、春夏秋冬和彩虹科学，打开百宝箱就能获得气象小博士贴纸啦！', 'Discover sunny skies, raindrops, rainbows, and the four seasons on Weather Island to unlock Weather Wizard!'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_dino', '恐龙岛', 'Dino Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_garden', '蔬果岛', 'Garden Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_weather', '天气岛', 'Weather Island'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_dino_gentle_giants', '温柔长颈大恐龙', 'Gentle Dino Giants'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_dino_horns_armor', '尖角铠甲恐龙队', 'Horns & Dino Armor'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_dino_sky_sea', '飞天翼龙与海龙', 'Sky & Sea Reptiles'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_dino_egg_babies', '恐龙蛋与龙宝宝', 'Dino Eggs & Babies'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_dino_diets_teeth', '食草龙与霸王龙', 'Dino Diets & T-Rex'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_dino_fossil_diggers', '恐龙化石小考古', 'Dino Fossil Diggers'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_garden_crunchy_veggies', '菜园新鲜大蔬菜', 'Crunchy Garden Veggies'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_garden_sweet_fruits', '果园香甜水果篮', 'Sweet Orchard Fruits'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_garden_where_grow', '地上地下哪儿长', 'Soil, Vine & Tree'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_garden_sliced_secrets', '切开果肉看秘密', 'Inside Fruit Slices'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_garden_rainbow_nutrition', '彩虹蔬果营养盘', 'Rainbow Healthy Plate'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_garden_farm_table', '从农田到小餐桌', 'From Farm to Table'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_weather_sky_symbols', '晴雨风雪小天空', 'Sun, Rain, Wind & Snow'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_weather_four_seasons', '春夏秋冬四季歌', 'Four Seasons Wheel'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_weather_dress_gear', '看天气穿衣带伞', 'Dress for Weather'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_weather_rainbow_science', '彩虹水滴小科学', 'Rainbow & Water Cycle'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_weather_season_play', '四季踏青与雪人', 'Four-Season Fun'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_weather_forecaster', '小小气象播报员', 'Little Weather Host'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d25_gentle_brachio', '长脖子大腕龙', 'Tall Brachiosaurus'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d26_crunchy_veggies', '红番茄与甜玉米', 'Red Tomato & Corn'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d27_sun_rain_snow', '大太阳与下雨云', 'Sunny & Rainy Sky'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d28_hatch_dino_egg', '咔嚓恐龙蛋破壳', 'Hatching Dino Egg'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d29_sweet_fruit_pick', '大西瓜与甜草莓', 'Watermelon & Berry'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age2_d30_umbrella_rain_gear', '下雨撑起小黄伞', 'Yellow Rain Umbrella'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d25_triceratops_armor', '三角龙与背板龙', 'Triceratops & Armor'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d26_soil_tree_vine', '拔萝卜与摘苹果', 'Pull Carrots & Apples'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d27_four_seasons_wheel', '春夏秋冬四季窗', 'Four Seasons Window'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d28_dino_mom_nest', '慈母龙找蛋宝宝', 'Dino Mom & Babies'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d29_fruit_slice_star', '西瓜瓤与苹果星', 'Watermelon & Apple Star'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age3_d30_season_outdoor_fun', '放风筝与堆雪人', 'Fly Kites & Snowman'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d25_pterosaur_sea_dino', '飞天翼龙与海龙', 'Pterosaur & Sea Dino'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d26_rainbow_veggie_plate', '彩虹蔬果不挑食', 'Rainbow Healthy Plate'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d27_rainbow_after_rain', '雨后彩虹小科学', 'Rainbow Water Science'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d28_trex_plant_diets', '霸王龙与食草龙', 'T-Rex & Plant Eaters'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d29_popcorn_farm_kitchen', '玉米变出爆米花', 'Corn to Popcorn'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age4_d30_weather_dress_smart', '晴雨冬夏巧穿搭', 'Smart Weather Outfits'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d25_dino_fossil_hunter', '恐龙化石考古队', 'Dino Fossil Expedition'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d26_farm_table_chef', '农田餐桌营养师', 'Farm-to-Table Master'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d27_water_cycle_master', '水循环与冰晶谜', 'Water Cycle Explorer'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d28_prehistoric_ecology', '史前恐龙大百科', 'Prehistoric Dino Atlas'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d29_botany_slice_lab', '植物果实解剖室', 'Botany Fruit Lab'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_age56_d30_junior_meteorologist', '首席气象小博士', 'Chief Weather Wizard'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_dino_jurassic_camp', '琥珀火山寻宝营（外置包）', 'Amber Volcano Dino Camp'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_garden_harvest_feast', '田园丰收美食节（外置包）', 'Garden Harvest Food Fest'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_weather_sky_station', '彩虹云端观象台（外置包）', 'Rainbow Sky Observatory'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_animal_safari_ranger', '奇妙生态巡护营（外置包）', 'Animal Ranger Camp'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_vehicle_fleet_dispatch', '海陆空救援调度站（外置包）', 'Fleet Dispatch Station'),
    ('0. 全局导览与百宝箱贴纸奖励 (Global & Treasure Chest)', 'plugin_title_ext_logic_bear_cabin_party', '森林木屋小熊茶会（外置包）', 'Bear Cabin Tea Party'),

    # 1. 拨草躲猫猫与喂食配对 (PEEK_PAIR) (36 keys)
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_ears_intro', '草丛动呀动，露出一对长耳朵！按一下确认键，拨开草丛看看是谁藏在里面吧！', 'The bush is wiggling with two long ears! Press O K to peek inside!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_tails_intro', '咦，大树后面露出一条蓬松的大尾巴！按确认键看看是谁藏起来啦！', 'Look, a big fluffy tail is peeking out! Press O K to see who is hiding!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_feed_intro', '小兔子的肚子咕噜噜叫啦！按一下确认键，喂它吃香甜的大胡萝卜吧！', 'Little Bunny is hungry! Press O K to feed Bunny a sweet orange carrot!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_wear_intro', '太阳出来啦，按一下确认键，帮小熊戴好漂亮的小太阳帽出门玩吧！', 'The sun is shining! Press O K to put the cute sun hat on Little Bear!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_gala_intro', '森林游园会开始啦！按一下确认键，跟小动物好朋友们打个招呼吧！', 'Welcome to the Forest Gala! Press O K to say hello to our animal friends!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_reveal_done', '哇！找到了！再按一次确认键，轮到你来找好朋友咯！', 'Yay, found you! Press O K again, now it is your turn to play!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_ears_g1_prompt', '跟着小箭头，按确认键把长耳朵小兔子找出来吧！', "Follow the arrow and find Bunny's long ears!"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_ears_q1_prompt', '小兔子又躲起来啦，找找哪丛草露出了长耳朵？', "Which bush shows Bunny's long ears?"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_feed_g1_prompt', '小兔子肚子咕咕叫，按确认键喂它吃香脆胡萝卜吧！', 'Feed hungry Bunny the crunchy carrot!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_feed_q1_prompt', '小猴子来啦，它最爱吃黄澄澄的香蕉，快选给它吧！', 'Monkey loves yellow bananas! Pick the banana!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_tails_g1_prompt', '看！蓬松的大尾巴是小松鼠的，按确认键找它出来吧！', "Find the squirrel's big fluffy tail!"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_tails_q1_prompt', '喵呜！哪丛草后面藏着小猫咪的花纹尾巴呀？', "Meow! Which bush has Kitty's striped tail?"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_wear_g1_prompt', '大太阳出来啦，给小熊头上戴好小黄帽吧！', "Put the sunny hat on Bear's head!"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_wear_q1_prompt', '要出门踩草地啦，小脚丫应该穿哪双小红鞋呢？', "Pick the red shoes for Bear's feet!"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_rabbit', '长耳朵小兔子', 'Little Bunny'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_bear', '圆耳朵小熊', 'Little Bear'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_squirrel', '大尾巴小松鼠', 'Fluffy Squirrel'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_cat', '花尾巴小猫咪', 'Little Kitty'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_carrot', '香脆胡萝卜', 'Crunchy Carrot'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_banana', '甜甜黄香蕉', 'Sweet Banana'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_block', '硬硬的木积木', 'Wooden Block'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_hat', '遮阳小黄帽', 'Sunny Hat'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_shoes', '漂亮小红鞋', 'Red Shoes'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_ears_q2_prompt', '圆圆的小耳朵露出来啦，哪丛草后藏着小熊？', 'Round little ears are peeking out! Which bush hides Little Bear?'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_ears_q3_prompt', '尖尖的三角耳朵动呀动，哪丛草后是小猫咪？', 'Pointy triangle ears are wiggling! Which bush hides Little Kitty?'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_feed_q2_prompt', '汪汪！小花狗饿啦，快把香香的肉骨头喂给它吧！', 'Woof! Puppy is hungry! Pick the tasty bone for Puppy!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_feed_q3_prompt', '小松鼠来找吃的啦，它最爱啃哪颗小松果呢？', 'Fluffy Squirrel is hungry! Pick the crunchy pinecone for Squirrel!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_tails_q2_prompt', '圆滚滚像雪球一样的短尾巴，是哪只小兔子藏起来啦？', 'A fluffy white cotton tail is peeking out! Which bush hides Little Bunny?'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_wear_q2_prompt', '小手有点冷飕飕，快给小熊戴上暖和的小手套吧！', "Bear's paws feel chilly! Pick the warm mittens for Bear's hands!"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_puppy', '摇尾巴小花狗', 'Happy Puppy'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_bone', '香香肉骨头', 'Tasty Bone'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_pinecone', '香脆小松果', 'Crunchy Pinecone'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_opt_mittens', '暖和小手套', 'Warm Mittens'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_feed_q0_prompt', '小兔子肚子咕咕叫，按确认键喂它吃香脆胡萝卜吧！', 'Feed hungry Bunny the crunchy carrot!'),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_tails_q0_prompt', '看！蓬松的大尾巴是小松鼠的，按确认键找它出来吧！', "Find the squirrel's big fluffy tail!"),
    ('1. 拨草躲猫猫与喂食配对 (PEEK_PAIR)', 'peek_wear_q0_prompt', '大太阳出来啦，给小熊头上戴好小黄帽吧！', "Put the sunny hat on Bear's head!"),

    # 2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW) (63 keys)
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_window_intro', '竖起小耳朵仔细听！木窗后面是谁在发声呀？按确认键推开窗户看看吧！', 'Listen closely! Who is making sounds behind the wooden window? Press O K to open it!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_puppy', '汪！汪汪！是谁在门后叫呀？', 'Woof! Woof woof! Who is knocking at the door?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_kitten', '喵，喵，是谁在窗边唱歌呀？', 'Meow, meow! Who is singing by the window?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_duck', '嘎、嘎、嘎！是谁摇摇摆摆走过来啦？', 'Quack, quack, quack! Who is waddling over?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_rain', '滴答、滴答、哗啦啦！听，窗外下小雨啦！', 'Pitter patter, drip drop! Listen to the gentle rain!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_thunder', '轰隆隆！是谁在天上打大鼓呀？', 'Rumble boom! Hear the big thunder cloud in the sky!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_train', '呜，呜，咔嚓咔嚓！是谁开过来啦？', 'Choo choo! Chugga chugga! Which vehicle is coming?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_car', '嘀嘀！嘀嘀！马路上是谁在按小喇叭呀？', 'Beep beep! Beep beep! Who is honking on the road?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_fast_drum', '咚咚咚咚！敲得又快又欢快，选快快小兔鼓！', 'Fast drumbeats! Pick Fast Bunny!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_slow_drum', '咚，咚，一步一步慢慢敲，选慢慢乌龟鼓！', 'Slow, steady beats! Pick Slow Turtle!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_high_bird', '啾啾啾！尖尖细细的高音，是树梢的小鸟！', 'High, bright notes! Is it Bird or Bear?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_low_bear', '嗡，嗡，粗粗厚厚的低音，是大熊的低音号！', 'Deep, low notes! Is it Bird or Bear?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_rhythm_ssl', '听节奏：两下短、一下长，哒、哒、嗒！', 'Listen: short, short, loooong!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_rhythm_lss', '听节奏：一下长、两下短，嗒，哒、哒！', 'Listen: loooong, short, short!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_puppy_bark', '小花狗', 'Puppy'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_kitten_meow', '小花猫', 'Kitten'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_duck_quack', '小黄鸭', 'Duckling'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_rain_drop', '淅沥小雨', 'Gentle Rain'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_thunder_cloud', '轰隆雷云', 'Thunder Cloud'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_train_whistle', '蒸汽小火车', 'Choo Choo Train'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_car_beep', '红色小汽车', 'Little Red Car'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_fast_bunny_drum', '快快小兔鼓', 'Fast Bunny Beats'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_slow_turtle_drum', '慢慢乌龟鼓', 'Slow Turtle Beats'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_high_bird_note', '高音小鸟', 'High Bird Song'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_low_bear_note', '低音大熊', 'Low Bear Tuba'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_rhythm_short_short_long', '哒、哒、嗒', 'Ta Ta Taaa'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_rhythm_long_short_short', '嗒、哒、哒', 'Taaa Ta Ta'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_puppy_bark', '咔嚓推开窗，原来是小花狗！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Puppy! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_kitten_meow', '咔嚓推开窗，原来是小花猫！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Kitten! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_duck_quack', '咔嚓推开窗，原来是小黄鸭！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Duckling! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_rain_drop', '咔嚓推开窗，原来是淅沥小雨！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Gentle Rain! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_thunder_cloud', '咔嚓推开窗，原来是轰隆雷云！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Thunder Cloud! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_train_whistle', '咔嚓推开窗，原来是蒸汽小火车！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Choo Choo Train! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_car_beep', '咔嚓推开窗，原来是红色小汽车！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Little Red Car! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_fast_bunny_drum', '咔嚓推开窗，原来是快快小兔鼓！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Fast Bunny Beats! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_slow_turtle_drum', '咔嚓推开窗，原来是慢慢乌龟鼓！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Slow Turtle Beats! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_high_bird_note', '咔嚓推开窗，原来是高音小鸟！再按一次确认键开始听音闯关吧！', "Open the shutters, it's High Bird Song! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_low_bear_note', '咔嚓推开窗，原来是低音大熊！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Low Bear Tuba! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_rhythm_short_short_long', '咔嚓推开窗，原来是哒哒嗒节奏卡！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Ta Ta Taaa! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_rhythm_long_short_short', '咔嚓推开窗，原来是嗒哒哒节奏卡！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Taaa Ta Ta! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'music_quiz_intro_prompt', '仔细听，刚才唱歌的是哪种乐器呀？按左右键选出它，再按确认键吧！', 'Listen closely! Which instrument just sang? Use Left and Right to pick it, then press OK!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'music_quiz_round_prompt', '再听一听，这次是哪种乐器在唱歌呀？', 'Listen again! Which instrument is singing now?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'music_opt_drum', '小鼓', 'Drum'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'music_opt_piano', '小钢琴', 'Piano'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'music_opt_bell', '小摇铃', 'Bell'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_sheep', '咩，咩！是谁在草地上叫呀？', 'Baa, baa! Who is calling on the meadow?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_frog', '呱呱、呱呱！荷叶上是谁在唱歌呀？', 'Ribbit, ribbit! Who is singing on the lily pad?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_wind', '呼，沙沙沙！是谁吹动了小树叶呀？', 'Whoosh, rustle! Hear the gentle wind blowing!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_firetruck', '哔呜，哔呜！是谁拉响警笛出发去帮忙啦？', 'Wee woo, wee woo! Which rescue truck is rushing out?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_boat', '嘟，嘟！水面上是谁吹响低沉的汽笛呀？', 'Toot, toot! Which boat is blowing its deep horn on the water?'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_clue_rhythm_sls', '听节奏：一下短、一下长、一下短，哒、嗒、哒！', 'Listen: short, loooong, short!'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_sheep_baa', '小绵羊', 'Fluffy Sheep'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_frog_ribbit', '小青蛙', 'Green Frog'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_wind_breeze', '呼呼微风', 'Gentle Breeze'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_fire_truck_siren', '消防车', 'Fire Truck'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_boat_horn', '大轮船', 'Big Steamboat'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_opt_rhythm_short_long_short', '哒、嗒、哒', 'Ta Taaa Ta'),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_sheep_baa', '咔嚓推开窗，原来是小绵羊！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Fluffy Sheep! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_frog_ribbit', '咔嚓推开窗，原来是小青蛙！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Green Frog! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_wind_breeze', '咔嚓推开窗，原来是呼呼微风！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Gentle Breeze! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_fire_truck_siren', '咔嚓推开窗，原来是消防车！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Fire Truck! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_boat_horn', '咔嚓推开窗，原来是大轮船！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Big Steamboat! Press O K to play!"),
    ('2. 奇妙木窗听音与快慢高低律动 (SOUND_WINDOW)', 'sound_open_rhythm_short_long_short', '咔嚓推开窗，原来是哒嗒哒节奏卡！再按一次确认键开始听音闯关吧！', "Open the shutters, it's Ta Taaa Ta! Press O K to play!"),

    # 3. 果园采摘与魔法混色锅 (COLOR_LAB) (29 keys)
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'color_orchard_shake_invite', '小熊来到果园啦！按一下确认键，摇一摇大果树吧！', 'Bear is in the orchard! Press O K to shake the fruit tree!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'item_red_apple', '红色的苹果', 'Red Apple'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'item_yellow_banana', '黄色的香蕉', 'Yellow Banana'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'item_blue_berry', '蓝色的蓝莓', 'Blue Blueberry'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'item_green_pear', '绿色的小梨', 'Green Pear'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'item_orange_fruit', '橙色的橘子', 'Orange'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'item_purple_grape', '紫色的葡萄', 'Purple Grape'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'item_pink_strawberry', '粉色的小草莓', 'Pink Strawberry'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'cm_repo_q1', '看，这是红色！红彤彤的大苹果。', 'Look, this is red! A bright red apple.'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'cm_repo_q2', '比一比：绿小梨不是红色；圆圆的红苹果，才是红色！', 'Compare: the green pear is not red, the round red apple is red!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'q_color_red', '跟着小箭头试一试！按确认键，把红色的苹果放进果篮吧！', 'Follow the arrow! Press O K to put the red apple in the basket!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'cm_repo_q4', '按右键移过去，把红色的苹果放进果篮吧！', 'Press Right to find the red apple, then press O K!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'cm_repo_q5', '看，这是黄色！黄澄澄的弯香蕉。', 'Look, this is yellow! A curved yellow banana.'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'cm_repo_q6', '跟着小箭头，把黄色的香蕉放进果篮吧！', 'Follow the arrow and put the yellow banana in the basket!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'cm_repo_q7', '小测验来啦！哪一个是红色的苹果？', 'Quiz time! Which one is the red apple?'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'paint_opt_orange', '橙色', 'Orange'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'paint_opt_green', '绿色', 'Green'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'paint_opt_purple', '紫色', 'Purple'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'mix_pour_red_1', '一起来做变色实验！按一下确认键，先把红色倒进魔法锅吧！', "Let's mix magic paint! Press O K to pour Red into the pot!"),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'mix_pour_blue_1', '一起来做变色实验！按一下确认键，先把蓝色倒进魔法锅吧！', "Let's mix magic paint! Press O K to pour Blue into the pot!"),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'mix_pour_yellow_2', '哇！再按一下确认键，把黄色也倒进去，看看会变成什么颜色！', 'Great! Now press O K to pour Yellow in and watch the magic!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'mix_pour_blue_2', '哇！再按一下确认键，把蓝色也倒进去，看看会变成什么颜色！', 'Great! Now press O K to pour Blue in and watch the magic!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'mix_success_orange', '太棒啦！红色加黄色变成了橙色！', 'Awesome! Red plus Yellow makes Orange!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'mix_success_green', '太棒啦！蓝色加黄色变成了绿色！', 'Awesome! Blue plus Yellow makes Green!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'mix_success_purple', '太棒啦！红色加蓝色变成了紫色！', 'Awesome! Red plus Blue makes Purple!'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'paint_opt_red', '红色', 'Red'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'paint_opt_yellow', '黄色', 'Yellow'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'paint_opt_blue', '蓝色', 'Blue'),
    ('3. 果园采摘与魔法混色锅 (COLOR_LAB)', 'paint_opt_pink', '粉色', 'Pink'),

    # 4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER) (108 keys)
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_circle_intro', '小熊的木推车少了一个圆轮子，走不动啦！按一下确认键，装上圆溜溜的轮子吧！', "Bear's wagon is missing a round wheel! Press O K to snap on the round circle wheel!"),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_square_intro', '森林小木屋少了一扇四四方方的窗户！按一下确认键，把正方形窗户装上去吧！', 'The cabin needs a four cornered square window! Press O K to fit the square in!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_triangle_intro', '小鸟木屋还没有屋顶呢！按一下确认键，盖上尖尖角的三角形屋顶吧！', 'The birdhouse needs its pointy roof! Press O K to place the triangle roof!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_circle_reveal', '咔嗒装好啦！没有棱角圆溜溜，圆轮子咕噜噜转起来咯！再按确认键试试看！', 'Click! Round and smooth, the circle wheel rolls right along! Press O K!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_square_reveal', '严丝合缝！四条直边四个角，这就是正方形窗户！再按确认键继续吧！', 'Perfect fit! Four straight sides and four corners, a square! Press O K!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_triangle_reveal', '盖好啦！三条边、三个尖尖角，这就是三角形屋顶！再按确认键继续吧！', 'Hooray! Three sides and three pointy corners, a triangle! Press O K!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_cir_g1_prompt', '跟着小箭头，找出圆溜溜的圆形吧！', 'Follow the arrow and pick the round circle!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_cir_q1_prompt', '仔细看，哪一块是没有尖角的圆形积木呀？', 'Which block is a smooth round circle?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_cir_q2_prompt', '找一找，哪种好吃的点心也是圆圆的圆形？', 'Which yummy snack is round like a circle?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_sq_g1_prompt', '跟着小箭头，找出四四方方的正方形窗户吧！', 'Follow the arrow and pick the square!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_sq_q1_prompt', '找一找，哪一块是有四条直边的正方形呀？', 'Which block is a four sided square?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_sq_q2_prompt', '看一看，哪块点心也是四四方方的正方形？', 'Which snack is shaped like a square?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_tri_g1_prompt', '跟着小箭头，找出三个尖尖角的三角形吧！', 'Follow the arrow and pick the triangle!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_tri_q1_prompt', '在圆形、正方形和三角形里，找出三角形积木吧！', 'Find the pointy triangle block!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_tri_q2_prompt', '找一找，哪块水果也是尖尖角的三角形呀？', 'Which fruit slice is shaped like a triangle?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_c_pure', '圆溜溜的圆形', 'Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_s_pure', '四四方方的正方形', 'Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_t_pure', '尖尖角的三角形', 'Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_c_life', '圆圆的甜甜圈', 'Round Donut'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_s_life', '方方的饼干', 'Square Biscuit'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_t_life', '三角形西瓜片', 'Triangle Watermelon'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_balloon_intro', '热气球破了一个洞！既要看准蓝色，又要看准三角形，按确认键补好它吧！', 'The hot air balloon needs a blue triangle patch! Press O K to patch it up!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_shadow_intro', '树林后面藏着一个黑黑的影子，长着长耳朵！按确认键打亮手电筒看看是谁！', 'Whose dark shadow has long ears? Press O K to shine the flashlight!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_corner_intro', '这幅彩虹圆环画少了一角！按确认键把颜色对得上的拼块装回去吧！', 'This rainbow picture is missing a corner! Press O K to snap the piece in!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_triple_intro', '这次要同时看清大小、颜色和形状三个线索哦！按确认键看示范吧！', 'Match all three clues: size, color, and shape! Press O K to watch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_intro_done', '太棒啦！所有线索都严丝合缝对上咯！再按一次确认键亲自挑战吧！', 'Spot on! Every clue matched! Press O K again to play!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_bp_g1_prompt', '跟着小箭头，找出既是蓝色、又是三角形的补丁吧！', 'Find the patch that is both Blue and a Triangle!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_bp_q1_prompt', '仔细看，哪一块补丁既是红色、又是四四方方的正方形？', 'Which patch is both Red and a Square?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_bp_q2_prompt', '帮黄色热气球找出绿色的圆形补丁吧！', 'Find the Green Circle patch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_sh_g1_prompt', '看影子的轮廓，长长的两只耳朵是小兔子！', 'Look at the outline, long ears belong to Bunny!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_sh_q1_prompt', '只看黑黑的轮廓，卷着蓬松大尾巴的是哪只小动物？', 'Whose shadow has a big fluffy tail?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_sh_q2_prompt', '找一找，背上长着一圈小尖刺的影子是谁呢？', 'Whose shadow has spikes all along its back?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_cp_g1_prompt', '看圆环颜色的衔接，外圈红、中圈黄、内圈蓝，选第一块补全吧！', 'Match the red, yellow, and blue rings to complete the corner!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_cp_q1_prompt', '中间有一圈白圆心，右下角是绿底配白弧线，选哪一块呢？', 'Which green piece completes the white center circle?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_cp_q2_prompt', '看看小房子下半部分墙面的颜色，选出能拼好的那一块吧！', 'Match the yellow wall to finish the house!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_tr_g1_prompt', '看清三个线索：要大的、红色的、圆形补丁！', 'Find the big, red, circle patch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_tr_q1_prompt', '这次要找：小的、蓝色的、正方形补丁！', 'Find the small, blue, square patch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_tr_q2_prompt', '最后一关：找出大的、绿色的、三角形补丁吧！', 'Find the big, green, triangle patch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_blue_tri', '蓝色尖尖角的三角形', 'Blue Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_red_tri', '红色尖尖角的三角形', 'Red Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_blue_cir', '蓝色圆溜溜的圆形', 'Blue Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_red_cir', '红色圆溜溜的圆形', 'Red Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_red_sq', '红色四四方方的正方形', 'Red Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_yellow_sq', '黄色四四方方的正方形', 'Yellow Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_green_tri', '绿色尖尖角的三角形', 'Green Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_green_cir', '绿色圆溜溜的圆形', 'Green Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_red_cir', '大的红色圆溜溜的圆形', 'Big Red Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_red_cir', '小的红色圆溜溜的圆形', 'Small Red Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_blue_cir', '大的蓝色圆溜溜的圆形', 'Big Blue Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_blue_sq', '大的蓝色四四方方的正方形', 'Big Blue Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_blue_sq', '小的蓝色四四方方的正方形', 'Small Blue Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_blue_tri', '小的蓝色尖尖角的三角形', 'Small Blue Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_green_tri', '小的绿色尖尖角的三角形', 'Small Green Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_red_tri', '大的红色尖尖角的三角形', 'Big Red Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_green_tri', '大的绿色尖尖角的三角形', 'Big Green Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shadow_opt_bunny', '长耳朵小兔子', 'Little Bunny'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shadow_opt_squirrel', '大尾巴小松鼠', 'Fluffy Squirrel'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shadow_opt_hedgehog', '尖刺小刺猬', 'Spiky Hedgehog'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shadow_opt_sunflower', '大朵太阳花', 'Sunflower'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_ring_0', '红黄蓝彩虹拼块', 'Red yellow blue ring piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_ring_1', '绿红蓝圆弧拼块', 'Green red blue ring piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_ring_2', '蓝红蓝圆弧拼块', 'Blue red blue ring piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_pinwheel_0', '绿底白圆心拼块', 'Green piece with white arc'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_pinwheel_1', '红底白圆心拼块', 'Red piece with white arc'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_pinwheel_2', '紫色方块拼块', 'Purple corner piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_house_0', '黄色墙面拼块', 'Yellow wall piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_house_1', '蓝色墙面拼块', 'Blue wall piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_house_2', '绿色墙面拼块', 'Green wall piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_cir_q3_prompt', '滴答滴答！找一找，哪件生活物品也是圆溜溜的圆形？', 'Tick tock! Which everyday item is round like a circle?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_sq_q3_prompt', '看一看，哪扇小窗户是四四方方的正方形？', 'Look closely, which little window is a four sided square?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_tri_q3_prompt', '香喷喷的披萨来啦！哪一块是尖尖角的三角形？', 'Yummy pizza time! Which slice is shaped like a pointy triangle?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_c_clock', '圆圆的小闹钟', 'Round Clock'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_s_window', '方方的花格窗', 'Square Window'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shape_opt_t_pizza', '三角形披萨块', 'Triangle Pizza Slice'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_bp_q3_prompt', '帮紫色热气球找出黄色的圆形补丁吧！', 'Find the Yellow Circle patch for the balloon!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_bp_q4_prompt', '仔细看，哪一块补丁既是蓝色、又是正方形？', 'Which patch is both Blue and a Square?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_bp_q5_prompt', '找一找，哪一块补丁既是红色、又是尖尖角的三角形？', 'Find the patch that is both Red and a Triangle!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_sh_q3_prompt', '看黑黑的影子，长着弯弯长鼻子和蒲扇大耳朵的是谁？', 'Whose shadow has a long curved trunk and big ears?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_sh_q4_prompt', '圆圆一圈花瓣加上长花茎，这是谁的影子呀？', 'Round petals on a tall stem, whose shadow is this?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_sh_q5_prompt', '扁扁嘴巴翘尾巴，摇摇摆摆是谁的影子呢？', 'Flat bill and perky tail, whose shadow is waddling by?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_cp_q3_prompt', '大西瓜圆盘少了一角，选哪一块能拼回红瓤配绿皮？', 'Which piece matches the red watermelon center and green rind?'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_tr_q3_prompt', '仔细听三个线索：找出大的、黄色的、正方形补丁！', 'Find the big, yellow, square patch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_tr_q4_prompt', '这次要找：小的、红色的、三角形补丁！', 'Find the small, red, triangle patch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'puzzle_tr_q5_prompt', '看准大小和颜色：找出小的、绿色的、圆形补丁！', 'Find the small, green, circle patch!'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shadow_opt_duck', '扁嘴巴小黄鸭', 'Little Duckling'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'shadow_opt_elephant', '长鼻子大象', 'Big Elephant'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_melon_0', '红瓤绿边西瓜块', 'Red flesh green rind piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_melon_1', '黄瓤蓝边错色块', 'Yellow flesh blue rind piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'corner_opt_melon_2', '纯绿无瓤草地块', 'Plain green corner piece'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_red_sq', '大的红色四四方方的正方形', 'Big Red Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_red_sq', '小的红色四四方方的正方形', 'Small Red Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_red_tri', '小的红色尖尖角的三角形', 'Small Red Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_blue_cir', '小的蓝色圆溜溜的圆形', 'Small Blue Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_blue_sq', '蓝色四四方方的正方形', 'Blue Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_blue_tri', '大的蓝色尖尖角的三角形', 'Big Blue Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_yellow_cir', '黄色圆溜溜的圆形', 'Yellow Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_yellow_cir', '大的黄色圆溜溜的圆形', 'Big Yellow Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_yellow_cir', '小的黄色圆溜溜的圆形', 'Small Yellow Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_yellow_sq', '大的黄色四四方方的正方形', 'Big Yellow Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_yellow_sq', '小的黄色四四方方的正方形', 'Small Yellow Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_yellow_tri', '黄色尖尖角的三角形', 'Yellow Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_yellow_tri', '大的黄色尖尖角的三角形', 'Big Yellow Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_yellow_tri', '小的黄色尖尖角的三角形', 'Small Yellow Pointy Triangle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_green_cir', '大的绿色圆溜溜的圆形', 'Big Green Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_green_cir', '小的绿色圆溜溜的圆形', 'Small Green Round Circle'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_green_sq', '绿色四四方方的正方形', 'Green Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_big_green_sq', '大的绿色四四方方的正方形', 'Big Green Four cornered Square'),
    ('4. 森林修理铺与多维图形侦探 (SHAPE_BUILDER)', 'patch_opt_small_green_sq', '小的绿色四四方方的正方形', 'Small Green Four cornered Square'),

    # 5. 用途分类、空间方位与大小排序 (SORT_SPACE) (81 keys)
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_toy_fruit_intro', '能吃的水果放果篮，能玩的玩具放木箱！按确认键帮红苹果找对家吧！', 'Fruits go in the basket, toys go in the chest! Press O K to sort them!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_up_down_intro', '一起来认上下和里外！按一下确认键，让蓝小鸟飞到大树最上面吧！', 'Let us learn up, down, inside, and out! Press O K to fly Bird up into the tree!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_weather_intro', '哗啦啦下雨啦，出门要撑小雨伞才不会淋湿哦！按确认键撑开雨伞吧！', 'Pitter patter, it is raining! Press O K to open the bright yellow umbrella!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_intro_done', '太棒啦！一眼就分清楚咯！再按一次确认键亲自来挑战吧！', 'Awesome job! Press O K again to play!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sf_g1_prompt', '香蕉是能吃的水果，跟着小箭头放进水果篮箱吧！', 'Banana is a fruit to eat, put it in the Fruit Basket!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sf_q1_prompt', '玩具小汽车是用来玩的，应该收进水果篮还是玩具木箱呢？', 'Where should we put the Toy Car?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sf_q2_prompt', '把彩色积木收进正确的箱子里吧！', 'Put the Toy Blocks away in the right box!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sp_g1_prompt', '看左边这幅画，小鸟停在高高的树冠上面！', 'Pick the bird sitting up on top of the tree!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sp_q1_prompt', '仔细看，哪一幅图里的小狗躲在木屋门洞里面呢？', 'Which picture shows Puppy inside the house?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sp_q2_prompt', '找一找，哪只蓝小鸟站在大树下面的草地上呢？', 'Which bird is standing under the tree?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_wo_g1_prompt', '下雨天出门，要带小黄雨伞才不会淋湿哦！', 'Bring the yellow umbrella on a rainy day!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_wo_q1_prompt', '大晴天太阳好晒呀，选一顶遮阳草帽戴上吧！', 'Pick the straw sun hat for a bright sunny day!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_wo_q2_prompt', '飘雪花了好冷呀，快选暖和的红围巾围上吧！', 'Pick the warm red scarf for a snowy day!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_red_apple', '红苹果', 'Red Apple'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_yellow_banana', '黄香蕉', 'Banana'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_toy_car', '玩具小汽车', 'Toy Car'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_toy_blocks', '彩色积木', 'Toy Blocks'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_bin_fruit_basket', '水果篮箱，能吃的', 'Fruit Basket'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_bin_toy_chest', '玩具木箱，能玩的', 'Toy Chest'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_scene_bird_up_tree', '树上面的小鸟', 'Bird up in the Tree'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_scene_bird_under_tree', '树下面的小鸟', 'Bird under the Tree'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_scene_dog_inside_house', '木屋里面的小狗', 'Puppy inside the House'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_scene_dog_outside_house', '木屋平地外面的小狗', 'Puppy outside the House'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_weather_rainy', '哗啦啦下雨天', 'Rainy Day'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_weather_sunny', '暖洋洋大晴天', 'Sunny Day'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_weather_snowy', '白茫茫下雪天', 'Snowy Day'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_gear_umbrella', '小黄雨伞', 'Rain Umbrella'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_gear_sun_hat', '遮阳草帽', 'Sunny Straw Hat'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_gear_warm_scarf', '保暖红围巾', 'Warm Winter Scarf'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_umbrella_intro', '哗啦啦下雨啦！大象身体大大要撑大雨伞，小老鼠身体小小撑小雨伞！按确认键帮它们撑开伞吧！', 'Pitter patter, it is raining! Big Elephant needs the giant umbrella, tiny Mouse needs the mini umbrella! Press O K!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_bs_g1_prompt', '跟着小箭头，给大大的大象选一把最大的大雨伞吧！', 'Follow the arrow and pick the giant umbrella for Big Elephant!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_bs_q1_prompt', '小小的小老鼠出门啦，哪一把才是它的小雨伞呢？', 'Tiny Mouse is going out! Which one is the little mini umbrella?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_bs_q2_prompt', '大象走累了想坐下，帮大象选一个大大的木凳子吧！', 'Big Elephant wants to sit down! Pick the big wide stool for Elephant!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_animal_big_elephant', '大大的大象', 'Big Elephant'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_animal_tiny_mouse', '小小的小老鼠', 'Tiny Mouse'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_giant_umbrella', '大大蓝雨伞', 'Giant Blue Umbrella'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_mini_umbrella', '小小黄雨伞', 'Mini Yellow Umbrella'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_giant_stool', '大大木圆凳', 'Big Wooden Stool'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_mini_stool', '小小木板凳', 'Tiny Wooden Stool'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_sort_round_prompt', '帮三只小熊找到合适大小的木椅子坐好吧！', 'Help the three bears sit on the right sized wooden chairs!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_sort_place_large', '选好大熊啦！按左右键找一把最大的大木椅，再按确认键坐下吧！', 'Big Bear is ready! Use Left and Right to pick the Big Chair, then press OK!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_sort_place_medium', '选好中熊啦！按左右键找一把大小正合适的中木椅，按确认键坐下吧！', 'Medium Bear is ready! Pick the Medium Chair and press OK!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_sort_place_small', '选好小熊啦！按左右键找一把最小的小木椅，再按确认键坐下吧！', 'Small Bear is ready! Pick the Small Chair and press OK!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_sort_intro_invite', '房间里有大、中、小三把木椅子！按一下确认键，看看大熊坐哪把椅子呢？', 'Look at the Big, Medium, and Small chairs! Press O K to see where Big Bear sits!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_sort_intro_step1', '哎呀，小椅子太小啦，坐不下！大熊要坐最大的大椅子，刚刚好！再按一下确认键吧！', 'Oops, the small chair is too tiny! Big Bear fits right on the Big Chair! Press O K again!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_sort_intro_step2', '中熊坐中椅子，小熊坐小椅子！大、中、小排得真整齐！', 'Medium Bear on the medium chair, Small Bear on the small chair! Big, medium, small!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_opt_bear_large', '大熊', 'Big Bear'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_opt_bear_medium', '中熊', 'Medium Bear'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_opt_bear_small', '小熊', 'Small Bear'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_opt_slot_large', '大位置', 'Big Chair'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_opt_slot_medium', '中位置', 'Medium Chair'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_opt_slot_small', '小位置', 'Small Chair'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_bs_q3_prompt', '小老鼠也想坐板凳休息，哪个才是它的小小木板凳？', 'Tiny Mouse wants to sit too! Which one is the tiny wooden stool?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_bs_q4_prompt', '出大太阳啦，帮大大的大象选一顶大大的宽边帽吧！', 'Sunny day! Pick the giant wide hat for Big Elephant!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sf_q3_prompt', '甜甜的红苹果是水果，应该放进哪个篮子里呢？', 'Sweet Red Apple is a fruit to eat, which basket does it go in?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sf_q4_prompt', '一串串紫葡萄洗干净啦，该放进水果篮还是玩具箱？', 'Juicy purple grapes are ready, fruit basket or toy chest?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sf_q5_prompt', '软乎乎的玩具小熊玩完啦，该收进哪个箱子？', 'Playtime is over, where should we put the Plush Teddy Toy?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sf_q6_prompt', '咚咚响的玩具小花鼓，应该收进哪个箱子里呢？', 'Where does the little Toy Drum belong?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sp_q3_prompt', '找一找，哪只小狗跑到木屋平地外面的草地玩啦？', 'Which picture shows Puppy playing outside the house?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sp_q4_prompt', '喵呜！哪只小猫咪趴在木桌上面晒太阳？', 'Meow! Which kitty is resting on top of the table?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_sp_q5_prompt', '找一找，哪只小猫咪钻到木桌下面捉迷藏啦？', 'Which kitty is hiding under the wooden table?'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_wo_q3_prompt', '地上有好多小水坑，穿哪双防水雨靴去踩水最合适？', 'Splashy rain puddles outside! Pick the waterproof rain boots!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_wo_q4_prompt', '哗啦啦又下雨啦，选一把小黄雨伞带出门吧！', 'It is raining outside! Pick the yellow umbrella to stay dry!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_giant_hat', '大大宽边帽', 'Giant Sun Hat'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_mini_hat', '小小迷你帽', 'Tiny Mini Hat'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_purple_grape', '紫葡萄', 'Purple Grapes'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_teddy_plush', '毛绒玩具熊', 'Plush Teddy Toy'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_item_toy_drum', '玩具小花鼓', 'Toy Drum'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_scene_cat_on_table', '木桌上面的小猫', 'Kitty on the Table'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_scene_cat_under_table', '木桌下面的小猫', 'Kitty under the Table'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_weather_puddles', '雨后小水坑', 'Rainy Puddles'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'sort_tok_gear_rain_boots', '防水小雨靴', 'Waterproof Rain Boots'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'ext_logic_cabin_intro_invite', '欢迎来到森林木屋小熊茶会！桌边摆着大、中、小三把木椅，按一下确认键，看看蜂蜜大熊坐哪把椅子吧！', 'Welcome to the Bear Cabin Tea Party! Look at the Big, Medium, and Small chairs — press OK to see where Honey Big Bear sits!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'ext_logic_cabin_intro_step1', '哎呀，小木椅太窄啦，咯吱咯吱坐不下！蜂蜜大熊跳上左边最大的大木椅，稳稳当当！再按确认键吧！', 'Oops, the tiny chair wobbles — too small! Honey Big Bear hops onto the Big Chair and fits just right! Press OK again!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'ext_logic_cabin_intro_step2', '太棒啦！中熊坐中木椅，小熊坐小木椅，大、中、小排成整齐茶会队形！再按确认键开始帮忙排座位吧！', 'Hooray! Medium Bear sits on the medium chair and Small Bear on the small chair! Press OK to start seating our bear guests!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_ext_cabin_g1_prompt', '蜂蜜熊一家来喝下午茶啦！跟着小箭头先抱起小熊，再帮它们坐上大小正合适的木椅子吧！', 'The Honey Bear family is here for tea! Follow the arrow to pick each bear and match the right-sized wooden chair!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_ext_cabin_q1_prompt', '穿蓝莓紫绒毛衣的三只小熊来啦！仔细比一比谁大谁小，帮它们坐上对应的木椅子吧！', 'Here come the three Blueberry Purple Bears! Compare their sizes and seat each bear on the matching chair!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_ext_cabin_q2_prompt', '松林里的薄荷绿小熊蹦蹦跳跳进屋啦！快帮大熊、中熊和小熊找到各自的木椅坐好吧！', 'The Pine Mint Bears hopped into the cabin! Help Big Bear, Medium Bear, and Small Bear find their own chairs!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_ext_cabin_q3_prompt', '暖洋洋的杏子橙小熊一家排排站！看看椅背的高矮宽窄，帮三只小熊稳稳坐下吧！', 'The Sunshine Apricot Bears are waiting! Look at the tall and small chair backs and seat all three bears!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_ext_cabin_q4_prompt', '冰川天蓝小熊来做客啦！大熊坐大椅、小熊坐小椅，把三把木椅子都坐得满满当当吧！', 'Our Glacier Sky Bear guests arrived! Big Bear on the big chair, Small Bear on the small chair — fill all three seats!'),
    ('5. 用途分类、空间方位与大小排序 (SORT_SPACE)', 'logic_ext_cabin_q5_prompt', '森林茶会最后一桌客人是草莓粉小熊！快帮大、中、小三只小熊全部找对座位开茶会吧！', 'Final table of the tea party! Help the Strawberry Pink Bears match Big, Medium, and Small chairs to start the party!'),

    # 6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP) (98 keys)
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'count_one_many_intro', '看夜空里，左边只有一颗大星星，右边有许多小星星！按确认键找一找吧！', 'Look at the night sky! One big star on one side, and many stars on the other! Press O K to play!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'count_hedgehog_intro', '小刺猬肚子饿啦！每按一次确认键就扎一粒果子，装满数字就停手出发哦！', 'Hungry Hedgehog! Press O K to pick one berry at a time, and stop on the target number!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'count_pinecone_intro', '不管松果排成一排还是围成圆圈，总数都不会变哦！按确认键开始数松果吧！', 'Lined up or in a circle, the total count stays the same! Press O K to count pinecones!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'count_conserve_intro', '上排五颗挤在一起，下排五颗散得很开！按确认键连上线，看看是不是一样多！', 'Five tight on top, five spread wide below! Press O K to connect them one by one!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'number_barn_knock_invite', '小羊躲在小木屋里啦！按一下确认键，叫一只小羊出来吧！', 'The sheep are inside the barn! Press O K to call them out one by one!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'number_default_quiz_prompt', '数一数，草地上有几只小羊呀？', 'How many sheep are on the grass?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'number_compare_intro_prompt', '比一比左右两边，哪一边的小羊更多呀？按左右键选更多的一边，再按确认键吧！', 'Compare both sides! Which side has more sheep? Use Left and Right to pick it, then press OK!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'number_compare_round_prompt', '哪一边的小羊更多呀？', 'Which side has more sheep?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'number_compare_tie_prompt', '看一看左右两边的小羊，两边一样多，选哪边都对哦！', 'Look at both sides! They have the same number of sheep, so either side is right!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_round_2_prompt', '帮小刺猬背上两颗红果子，装够两颗就按绿色小旗子出发吧！', 'Give Hedgehog 2 red berries, then press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_round_3_prompt', '帮小刺猬背上三颗红果子，装够三颗就按绿色小旗子出发吧！', 'Give Hedgehog 3 red berries, then press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_round_4_prompt', '帮小刺猬背上四颗红果子，装够四颗就按绿色小旗子出发吧！', 'Give Hedgehog 4 red berries, then press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_opt_add_berry', '再放一颗红果子', 'Add one berry'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_opt_go_flag', '够啦出发', 'Ready to go'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_enough_2', '二！够两颗啦，快按右边绿色小旗子出发吧！', "Two! That's 2 berries! Press the green flag to go!"),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_enough_3', '三！够三颗啦，快按右边绿色小旗子出发吧！', "Three! That's 3 berries! Press the green flag to go!"),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_enough_4', '四！够四颗啦，快按右边绿色小旗子出发吧！', "Four! That's 4 berries! Press the green flag to go!"),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_over_2', '已经有两颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！', 'Already 2 berries! Stop adding and press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_over_3', '已经有三颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！', 'Already 3 berries! Stop adding and press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_over_4', '已经有四颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！', 'Already 4 berries! Stop adding and press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_0_of_2', '还不够哦，现在还没有果子，需要装满两颗才能出发！', 'Not enough yet! Zero berries, Hedgehog needs 2 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_1_of_2', '还不够哦，现在只有一颗，需要装满两颗才能出发！', 'Not enough yet! Only 1, Hedgehog needs 2 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_0_of_3', '还不够哦，现在还没有果子，需要装满三颗才能出发！', 'Not enough yet! Zero berries, Hedgehog needs 3 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_1_of_3', '还不够哦，现在只有一颗，需要装满三颗才能出发！', 'Not enough yet! Only 1, Hedgehog needs 3 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_2_of_3', '还不够哦，现在只有两颗，需要装满三颗才能出发！', 'Not enough yet! Only 2, Hedgehog needs 3 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_0_of_4', '还不够哦，现在还没有果子，需要装满四颗才能出发！', 'Not enough yet! Zero berries, Hedgehog needs 4 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_1_of_4', '还不够哦，现在只有一颗，需要装满四颗才能出发！', 'Not enough yet! Only 1, Hedgehog needs 4 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_2_of_4', '还不够哦，现在只有两颗，需要装满四颗才能出发！', 'Not enough yet! Only 2, Hedgehog needs 4 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_3_of_4', '还不够哦，现在只有三颗，需要装满四颗才能出发！', 'Not enough yet! Only 3, Hedgehog needs 4 berries!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_intro_done_3', '太棒啦！不多不少正好三颗红果子！再按一次确认键亲自试试吧！', 'Awesome! Exactly 3 red berries! Press O K again to try it yourself!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_intro_done_4', '太棒啦！不多不少正好四颗红果子！再按一次确认键亲自试试吧！', 'Awesome! Exactly 4 red berries! Press O K again to try it yourself!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'one_many_ask_one_prompt', '找一找：哪边只有一颗小星星？', 'Which sky has only one star?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'one_many_ask_many_prompt', '找一找：哪边有许多小星星？', 'Which sky has many stars?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'one_many_opt_one', '一颗大星星', 'One big star'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'one_many_opt_many', '许多小星星', 'Many little stars'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'pinecone_56_round_prompt', '仔细数一数，草地上排着几颗松果？', 'Count carefully, how many pinecones are there?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'pinecone_78_round_prompt', '上面满一排是五颗，合起来一共是几颗松果呢？', 'Five on top plus more below, how many altogether?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_intro_done', '哇！一颗连一颗正好连完，都是五颗，原来一样多！再按确认键开始挑战吧！', "Every pinecone has a partner, both have 5, they're equal! Press O K!"),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_con_g1_prompt', '看连线！一颗对一颗正好连完，虽然下排拉得宽，其实两边一样多！', 'One to one lines match! Even spread wide, both rows are equal!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_con_q1_prompt', '不要被长短骗到哦！数一数上排和下排，选出正确的答案吧！', "Don't be tricked by length, count both rows!"),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_con_q2_prompt', '下排拉得很宽，但上排有五颗、下排只有四颗，哪排真正更多呢？', 'Count carefully, which row truly has more pinecones?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_opt_top_more', '上排多', 'Top More'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_opt_equal', '一样多', 'Equal'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_opt_bottom_more', '下排多', 'Bottom More'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_knock_12_intro', '小兔子躲在森林木屋里啦！每按一次确认键敲一下门，叫出两只小兔子吧！', 'Little bunnies are inside the log cabin! Press O K to knock and call out 2 bunnies!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_intro_done_2', '咚咚两下，跑出来两只小兔子！再按一次确认键亲自来敲门吧！', 'Knock knock, 2 little bunnies hopped out! Press O K again to try it yourself!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_round_1_prompt', '敲一下木屋门，只叫出一只小兔子，就按右边小铃铛开始玩吧！', 'Knock once to call 1 bunny out, then press the green bell!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_round_2_prompt', '敲两下木屋门，叫出两只小兔子，够两只就按右边小铃铛吧！', 'Knock twice to call 2 bunnies out, then press the green bell!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_opt_knock_door', '再敲一下门', 'Knock once more'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_opt_ring_bell', '够啦出来玩', 'Come out and play'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_enough_1', '一！出来一只小兔子啦，快按右边绿色小铃铛吧！', 'One! 1 bunny is out! Now press the green bell!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_enough_2', '二！出来两只小兔子啦，快按右边绿色小铃铛吧！', 'Two! 2 bunnies are out! Now press the green bell!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_over_1', '已经出来一只啦，不用再敲咯，快按右边绿色小铃铛吧！', '1 bunny is already out! Stop knocking and press the green bell!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_over_2', '已经出来两只啦，不用再敲咯，快按右边绿色小铃铛吧！', '2 bunnies are already out! Stop knocking and press the green bell!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_under_0_of_1', '还没敲门呢，先敲一下门把一只小兔子叫出来吧！', 'No bunnies yet! Knock once on the cabin door first!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_under_0_of_2', '还没敲门呢，需要敲出两只小兔子才能开始玩哦！', 'No bunnies yet! Knock to call out 2 bunnies first!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'cabin_under_1_of_2', '现在只有一只小兔子，还要再敲一下凑够两只哦！', 'Only 1 bunny so far, knock one more time to get 2!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_row_4_intro', '鸭妈妈要去池塘游泳啦！每按一次确认键唤来一只小黄鸭，排满四只出发吧！', 'Mama Duck is going for a swim! Press O K one by one to line up 4 little ducks!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_intro_done_4', '一二三四！四只小黄鸭排成整齐一排啦！再按确认键亲自唤小鸭吧！', 'One, two, three, four! 4 little ducks in a neat row! Press O K to play!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_round_3_prompt', '唤来三只小黄鸭排成行，排满三只就按绿色小旗子游走吧！', 'Call 3 little ducks into a row, then press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_round_4_prompt', '唤来四只小黄鸭排成行，排满四只就按绿色小旗子游走吧！', 'Call 4 little ducks into a row, then press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_opt_call_duck', '再唤一只小鸭', 'Call one duckling'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_enough_3', '三！三只小鸭排好队啦，快按右边绿色小旗子出发吧！', 'Three! 3 ducklings in a row! Press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_enough_4', '四！四只小鸭排好队啦，快按右边绿色小旗子出发吧！', 'Four! 4 ducklings in a row! Press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_over_3', '已经有三只小鸭啦，不用再唤咯，快按右边小旗子游走吧！', 'Already 3 ducklings in line! Press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_over_4', '已经有四只小鸭啦，不用再唤咯，快按右边小旗子游走吧！', 'Already 4 ducklings in line! Press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_0_of_3', '池塘里还没有小鸭呢，需要排满三只小鸭才能出发哦！', 'No ducklings in line yet! Call 3 ducklings first!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_1_of_3', '现在只有一只小鸭，需要排满三只小鸭才能出发哦！', 'Only 1 duckling so far, call until there are 3!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_2_of_3', '现在只有两只小鸭，再唤一只凑够三只吧！', 'Only 2 ducklings so far, call one more to make 3!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_0_of_4', '池塘里还没有小鸭呢，需要排满四只小鸭才能出发哦！', 'No ducklings in line yet! Call 4 ducklings first!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_1_of_4', '现在只有一只小鸭，需要排满四只小鸭才能出发哦！', 'Only 1 duckling so far, Mama Duck needs 4!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_2_of_4', '现在只有两只小鸭，需要排满四只小鸭才能出发哦！', 'Only 2 ducklings so far, Mama Duck needs 4!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_3_of_4', '现在只有三只小鸭，再唤一只凑够四只吧！', 'Only 3 ducklings so far, call one more to make 4!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_intro', '森林果子摊开张啦！左摊上五加下二是七颗红苹果，右摊上五加下三是八颗甜橘子！按确认键比一比谁更多！', 'Welcome to the Fruit Stalls! Left has 5 plus 2, 7 apples; right has 5 plus 3, 8 oranges! Press O K to compare!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_intro_done', '上面一排都是五颗，右摊下面多出一颗，所以八比七多！再按确认键开始逛果摊吧！', 'Both top rows have 5, and the right stall has one extra below, so 8 is more than 7! Press O K to play!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_g1_prompt', '比一比两个五格果摊：七颗苹果和八颗甜橘，哪一摊果子更多？', 'Compare the two fruit stalls: 7 apples or 8 oranges, which stall has more?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_q1_prompt', '仔细数数上下两排，八颗甜橘和六颗红果，哪一摊果子更多呢？', 'Count both rows carefully: 8 oranges or 6 apples, which stall has more?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_q2_prompt', '看这个果摊：上排满五颗，下排两颗，合起来一共是几颗红苹果？', 'Five apples on top and two below, how many red apples altogether?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_opt_7_apples', '七颗红苹果', '7 Red Apples'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_opt_8_oranges', '八颗甜橘子', '8 Sweet Oranges'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_opt_6_apples', '六颗红苹果', '6 Red Apples'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_round_1_prompt', '帮小刺猬背上一颗红果子，装够一颗就按绿色小旗子出发吧！', 'Give Hedgehog 1 red berry, then press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_enough_1', '一！够一颗啦，快按右边绿色小旗子出发吧！', "One! That's 1 berry! Press the green flag to go!"),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_over_1', '已经有一颗果子啦，不能再多装咯，快按右边绿色小旗子出发吧！', 'Already 1 berry! Stop adding and press the green flag to go!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'hedgehog_under_0_of_1', '还不够哦，现在还没有果子，需要装满一颗才能出发！', 'Not enough yet! Zero berries, Hedgehog needs 1 berry!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_round_2_prompt', '唤来两只小黄鸭排成行，排满两只就按绿色小旗子游走吧！', 'Call 2 little ducks into a row, then press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_enough_2', '二！两只小鸭排好队啦，快按右边绿色小旗子出发吧！', 'Two! 2 ducklings in a row! Press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_over_2', '已经有两只小鸭啦，不用再唤咯，快按右边小旗子游走吧！', 'Already 2 ducklings in line! Press the green flag to swim!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_0_of_2', '池塘里还没有小鸭呢，需要排满两只小鸭才能出发哦！', 'No ducklings in line yet! Call 2 ducklings first!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'ducks_under_1_of_2', '现在只有一只小鸭，再唤一只凑够两只吧！', 'Only 1 duckling so far, call one more to make 2!'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_con_q3_prompt', '上排和下排都数一数，六颗和六颗，哪排多还是一样多？', 'Count both rows carefully, six on top and six below, which is more or equal?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'conserve_con_q4_prompt', '上排拉得很宽只有四颗，下排挤在一起有五颗，哪排真正更多？', 'Top is spread wide with four, bottom is tight with five, which row truly has more?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_q3_prompt', '比一比两个果摊：七颗绿小梨和六颗红苹果，哪一摊果子更多？', 'Compare the stalls: 7 green pears or 6 red apples, which stall has more?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_q4_prompt', '看这个甜橘摊：上排满五颗，下排三颗，合起来一共是几颗甜橘子？', 'Five oranges on top and three below, how many sweet oranges altogether?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_78_q5_prompt', '看这个小梨摊：上排满五颗，下排一颗，合起来一共是几颗绿小梨？', 'Five pears on top and one below, how many green pears altogether?'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_opt_7_pears', '七颗绿小梨', '7 Green Pears'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_opt_6_pears', '六颗绿小梨', '6 Green Pears'),
    ('6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)', 'stall_opt_8_apples', '八颗红苹果', '8 Red Apples'),

    # 7. 规律小火车与故事排序 (PATTERN_TRAIN) (41 keys)
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_pattern_intro', '呜呜！规律小火车进站啦！按一下确认键，听听车厢是怎么按规律排队的吧！', 'Choo choo! The pattern train is here! Press O K to see how the cars line up!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_story_intro', '小种子是怎么长成太阳花的呢？按一下确认键，看它一步步长大吧！', 'How does a little seed grow into a sunflower? Press O K to watch!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_reveal_train_ab', '红、蓝、红、蓝、红！一红一蓝轮流排，规律找出来啦！再按确认键当列车长吧！', 'Red, Blue, Red, Blue, Red! They take turns! Press O K to be the captain!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_reveal_train_aabb', '红、红、黄、黄！两个红再接两个黄，真整齐！再按确认键试试吧！', 'Red, Red, Yellow, Yellow! Two by two! Press O K to play!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_reveal_story_seed_order', '先播下小种子，再长出小绿芽，最后开出大太阳花！再按确认键开始排故事吧！', 'First plant the seed, then sprout leaves, then bloom a flower! Press O K!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_reveal_rainbow_captain', '红、黄、蓝，红、黄、蓝！三种颜色循环排！再按确认键出发吧！', 'Red, Yellow, Blue, three colors repeating! Press O K to start!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_ab_g1_prompt', '跟着小箭头，红、蓝、红、蓝，下一节应该挂红车厢！', 'Red, Blue, Red, Blue, pick the Red car next!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_ab_q1_prompt', '黄车厢、绿车厢、黄车厢，接下来轮到哪种颜色的车厢呢？', 'Yellow, Green, Yellow, which car comes next?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_ab_q2_prompt', '蓝、黄、蓝、黄，帮小火车挂好最后一节车厢发车吧！', 'Blue, Yellow, Blue, Yellow, pick the next car!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_aabb_g1_prompt', '两个红、两个黄，现在只有一个红，还要再接一节红车厢哦！', 'Two Reds, two Yellows, add the second Red car!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_aabb_q1_prompt', '蓝蓝、绿绿！两个蓝后面应该配两个绿车厢，快选出来吧！', 'Blue Blue, Green Green! Pick the Green car!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_abb_q2_prompt', '一红配两黄：红、黄、黄，红、黄，再挂哪一节呢？', 'One Red, two Yellows! Which car finishes it?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_seed_g1_prompt', '先播下种子，再长出嫩芽，最后会开出漂亮的太阳花！', 'After the sprout grows, the sunflower blooms!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_seed_q1_prompt', '想一想，小种子种下之后、开花之前，中间那一步是什么呢？', 'What happens after planting the seed, before it blooms?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_egg_q2_prompt', '圆鸡蛋咔嚓破壳之后，最后钻出来的是谁呀？', 'After the egg cracks open, who hatches out?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_abc_g1_prompt', '红、黄、蓝三种颜色轮流排，红、黄后面该挂蓝车厢啦！', 'Red, Yellow, Blue, pick the Blue car!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_abc_q1_prompt', '仔细看三种颜色的规律：绿、红、黄，绿后面跟哪一节？', 'Green, Red, Yellow, Green, what comes next?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_abc_story_q2_prompt', '破壳孵出小鸡之前，最开始第一步是什么样子呢？', 'Before the shell cracks, what comes first?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_car_red', '红车厢', 'Red Car'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_car_blue', '蓝车厢', 'Blue Car'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_car_yellow', '黄车厢', 'Yellow Car'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_car_green', '绿车厢', 'Green Car'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_seed_1', '播下小种子', 'Plant the Seed'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_seed_2', '长出小绿芽', 'Little Green Sprout'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_seed_3', '开出太阳花', 'Blooming Sunflower'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_egg_1', '圆圆的鸡蛋', 'Whole Egg'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_egg_2', '咔嚓破壳啦', 'Cracking Shell'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_egg_3', '毛茸茸小鸡', 'Fluffy Chick'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_ab_q3_prompt', '红车厢、绿车厢、红车厢、绿车厢，下一节轮到谁啦？', 'Red, Green, Red, Green, which car comes next?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_ab_q4_prompt', '蓝车厢、绿车厢、蓝车厢，接下来该挂哪节车厢呢？', 'Blue, Green, Blue, which car comes next?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_ab_q5_prompt', '红车厢、黄车厢、红车厢、黄车厢，问号挂哪一节？', 'Red, Yellow, Red, Yellow, pick the next car!'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_aabb_q3_prompt', '黄黄、蓝蓝、黄，按两个两个排，再挂哪一节车厢？', 'Yellow Yellow, Blue Blue, Yellow, which car completes the pair?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_aab_q4_prompt', '两节绿配一节红：绿、绿、红，绿、绿，下一节是谁？', 'Two Greens and one Red: Green, Green, Red, Green, Green, what next?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_egg_q5_prompt', '圆圆的鸡蛋和毛茸茸小鸡中间，发生了什么呀？', 'Between the whole egg and the fluffy chick, what happens?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_cat_q3_prompt', '毛毛虫结成小茧蛹之后，最后会变成谁飞出来呢？', 'After the caterpillar rests in its chrysalis, who flies out?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_cat_q4_prompt', '毛毛虫变成花蝴蝶之前，中间要先变成什么呢？', 'Between little caterpillar and butterfly, what comes in the middle?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_abc_q3_prompt', '蓝、黄、绿，蓝、黄，三种颜色轮流排，下一节挂谁？', 'Blue, Yellow, Green, Blue, Yellow, which car comes next?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_abc_q4_prompt', '红、绿、蓝，红，问号这节车厢应该是什么颜色？', 'Red, Green, Blue, Red, which color car belongs at the question mark?'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_caterpillar_1', '圆滚滚毛毛虫', 'Little Caterpillar'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_caterpillar_2', '安静的小茧蛹', 'Cozy Chrysalis'),
    ('7. 规律小火车与故事排序 (PATTERN_TRAIN)', 'train_tok_story_caterpillar_3', '美丽花蝴蝶', 'Colorful Butterfly'),

    # 8. 渡河木船数的分合与十格阵 (BOAT_SPLIT) (31 keys)
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_make5_intro', '五座小木船已经坐了三只小青蛙，还空着两个座位！按确认键让它们跳上船凑满五只吧！', 'The five seat boat has three frogs and two empty seats! Press O K to fill all five!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_subtract_intro', '船上本来有五只小青蛙，按一下确认键，看两只跳上岸后船上还剩几只！', 'Five frogs are on the boat! Press O K to watch two hop ashore and see how many stay!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_make10_intro', '十格大木船已经坐了七只小青蛙，下排还空三格！按确认键凑满十只出发吧！', 'The ten seat boat has seven frogs and three empty seats! Press O K to make ten!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_make5_reveal', '三加二等于五！五个座位全坐满啦！再按确认键亲自当小船长吧！', 'Three plus two makes five! Full boat! Press O K again to play!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_subtract_reveal', '五减二等于三！跳上岸两只，船上还剩三只！再按确认键开始闯关吧！', 'Five minus two leaves three frogs in the boat! Press O K to start!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_make10_reveal', '七加三等于十！十格船满员开船咯！再按确认键开始挑战吧！', 'Seven plus three makes ten! Full ten frame boat! Press O K to challenge!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b5_g1_prompt', '五座小木船坐了三只青蛙，看空位还差两只坐满！', 'Three frogs aboard, two empty seats left to make five!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b5_q1_prompt', '船上已经坐了两只小青蛙，还要再上几只才能坐满五个座位？', 'Two frogs are on the boat, how many more to fill all five seats?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b5_q2_prompt', '四只青蛙坐在船上，还差几只就能凑满五只开船啦？', 'Four frogs aboard, how many more to make five?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub_g1_prompt', '原来五只小青蛙，跳上岸两只，船上还剩三只！', 'Five frogs, two hopped ashore, three are left on the boat!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub_q1_prompt', '五只青蛙里有一只跳到岸上草地啦，木船上还剩几只？', 'Five frogs, one hopped ashore, how many stay in the boat?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub_q2_prompt', '六只小青蛙跳上岸四只，数数船舱里还剩几只呢？', 'Six frogs, four hopped ashore, how many remain?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b10_g1_prompt', '上排五只加下排两只是七只，还空三格，七加三等于十！', 'Seven aboard and three empty seats, seven plus three makes ten!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b8_q1_prompt', '八座木船已经坐了五只小青蛙，还差几只凑满八只？', 'Five frogs in an eight seat boat, how many more to make eight?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b10_q2_prompt', '十格大船已经坐了六只青蛙，还要几只才能凑满十只？', 'Six frogs in the ten seat boat, how many more make ten?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_grad_g1_prompt', '十格大船坐了八只青蛙，还差两只凑成十！', 'Eight aboard, add two more to make ten!'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_grad_q1_prompt', '六只青蛙跳上岸两只，木船上还剩几只呢？', 'Six frogs, two hopped ashore, how many remain?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_grad_q2_prompt', '上排坐满五只，下排全空着，五加几等于十呢？', 'Top row has five, how many more in the bottom row to make ten?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b5_q3_prompt', '五座小木船只坐了一只小青蛙，还要再上几只才能坐满五只？', 'One frog is on the five seat boat, how many more to make five?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b5_q4_prompt', '三只小青蛙坐在五座木船上，还空着几个座位呢？', 'Three frogs are on the five seat boat, how many empty seats are left?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub_q3_prompt', '五只小青蛙跳上岸三只，木船上还剩几只小青蛙？', 'Five frogs, three hopped ashore, how many frogs stay in the boat?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub_q4_prompt', '六只小青蛙跳上岸三只，数一数船舱里还剩几只？', 'Six frogs, three hopped ashore, how many remain in the boat?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub_q5_prompt', '六只小青蛙有一只跳上岸啦，木船上还剩几只呢？', 'Six frogs, one hopped ashore, how many stay on the boat?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b8_q3_prompt', '八座木船已经坐了六只小青蛙，还差几只凑满八只？', 'Six frogs in an eight seat boat, how many more to make eight?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b10_q4_prompt', '十格大船已经坐了九只小青蛙，只差几只就凑满十只啦？', 'Nine frogs in the ten seat boat, how many more to make ten?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_b10_q5_prompt', '十格大船坐了七只小青蛙，还要再上几只凑成十？', 'Seven frogs in the ten seat boat, how many more make ten?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_grad_q3_prompt', '八只小青蛙跳上岸三只，大木船上还剩几只呢？', 'Eight frogs, three hopped ashore, how many remain on the boat?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_grad_q4_prompt', '十格大船已经坐了八只青蛙，还要几只凑满十只？', 'Eight frogs in the ten seat boat, how many more make ten?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub10_q1_prompt', '十格大船十只青蛙跳上岸三只，船上还剩几只？', 'Ten frogs on the big boat, three hopped ashore, how many stay on the boat?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub10_q2_prompt', '十只小青蛙跳上岸四只，数一数大木船上还剩几只？', 'Ten frogs, four hopped ashore, how many frogs remain on the boat?'),
    ('8. 渡河木船数的分合与十格阵 (BOAT_SPLIT)', 'boat_sub8_q3_prompt', '八只小青蛙跳上岸两只，木船上还剩几只小青蛙？', 'Eight frogs, two hopped ashore, how many remain in the boat?'),

    # 9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY) (69 keys)
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sudoku_intro', '动物树屋捉迷藏：每一横排、每一竖列的小动物都不能重复哦！按确认键揭晓问号窗是谁！', 'In the Treehouse Sudoku, each row and column has every friend once! Press O K!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_mirror_intro', '蝴蝶左右两片翅膀像照镜子一样对称！靠近身体的斑点还在里面，按确认键合上对称右翅吧！', 'Butterfly wings are mirror images! Press O K to mirror the left wing onto the right!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_compose_intro', '看这两块弯弯的半圆积木，按一下确认键把它们面对面拼起来会变成什么呢？', 'Press O K to slide the two semicircles together into a brand new shape!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_clue_intro', '侦探排除法：打叉的线索代表不是它！按确认键排除干扰，抓出真正的神秘朋友吧！', 'Crossed out clues tell us what to rule out! Press O K to find the mystery friend!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_intro_done', '推理完全正确！再按一次确认键亲自开始大闯关吧！', 'Brilliant deduction! Press O K again to start the challenge!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s2_g1_prompt', '看第二排已经有棕小熊了，不能重复，所以右下角是小白兔！', 'Row two already has Bear, so Bunny goes in the corner!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s2_q1_prompt', '第一排已经有绿青蛙、下面有小白兔，右上角该住谁呢？', 'Top row has Frog already, who belongs top right?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s2_q2_prompt', '每排都有青蛙和小熊，左上角窗户缺了谁呢？', 'Each row has Frog and Bear, who is missing top left?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_mir_g1_prompt', '靠近身体的是黄大点，外边是蓝小点，选第一片镜像右翅！', 'Big yellow dot near the body, small blue dot outside, pick wing one!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_mir_q1_prompt', '注意看靠近身体中轴的大红点，哪一片右翅膀才是照镜子对称的？', 'Red big dot stays closest to the body, which wing mirrors it?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_mir_q2_prompt', '内侧绿大点、外侧红小点，找出对称的右翅膀吧！', 'Green inside, red outside, pick the mirror wing!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s3_g1_prompt', '最下面一排已经有绿青蛙和小白兔啦，还缺棕小熊！', 'Bottom row has Frog and Bunny, so Bear completes it!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s3_q1_prompt', '第一横排已经有小白兔和棕小熊，中间问号格应该住谁呢？', 'Top row has Bunny and Bear, who belongs in the middle?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s3_q2_prompt', '看正中间这一排和这一列，已经有白兔和青蛙，正中心是谁？', 'Check the middle row and column, who is missing in the center?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_g1_prompt', '两块弯弯的蓝半圆面对面合起来，正好拼成大圆球！', 'Two blue semicircles join into a full circle!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_q1_prompt', '两块红色直角三角形斜边贴在一起，会拼成什么图形呢？', 'Put the two red right triangles together, what shape do they form?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_q2_prompt', '把红三角屋顶盖在黄方块上面，会拼成什么呢？', 'Put the red triangle on top of the yellow square!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_el_g1_prompt', '排除小白兔，再排除蓝帽子，剩下的神秘朋友就是戴红帽的棕小熊！', "Not Bunny, not Blue Hat, it's Bear in the Red Hat!"),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_el_q1_prompt', '看上面的打叉线索：它不是棕小熊，也没戴红帽子，猜猜是谁？', 'Not Bear, and not wearing a Red Hat, who is it?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_el_q2_prompt', '排除绿青蛙，再排除黄帽子，找出真正的神秘朋友吧！', 'Rule out Frog and Yellow Hat, who is left?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_opt_bunny', '小白兔', 'Bunny'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_opt_bear', '棕小熊', 'Bear'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_opt_frog', '绿青蛙', 'Frog'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_yellow_blue_mir', '内侧大黄点、外侧小蓝点', 'Big yellow inside, small blue outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_yellow_blue_shift', '外侧大黄点、内侧小蓝点', 'Big yellow outside, small blue inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_green_red_mir', '内侧大绿点、外侧小红点', 'Big green inside, small red outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_green_red_shift', '外侧大绿点、内侧小红点', 'Big green outside, small red inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_red_yellow_mir', '内侧大红点、外侧小黄点', 'Big red inside, small yellow outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_red_yellow_shift', '外侧大红点、内侧小黄点', 'Big red outside, small yellow inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_blue_yellow_mir', '内侧大蓝点、外侧小黄点', 'Big blue inside, small yellow outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_red_green_mir', '内侧大红点、外侧小绿点', 'Big red inside, small green outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_two_semicircles_to_circle', '拼成大圆球', 'Full Circle'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_two_triangles_to_square', '拼成正方形', 'Square Block'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_square_triangle_to_house', '拼成尖顶小屋', 'Pointy House'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_red_bear', '红帽棕小熊', 'Red Hat Bear'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_red_bunny', '红帽小白兔', 'Red Hat Bunny'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_red_frog', '红帽绿青蛙', 'Red Hat Frog'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_blue_bear', '蓝帽棕小熊', 'Blue Hat Bear'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_blue_bunny', '蓝帽小白兔', 'Blue Hat Bunny'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_blue_frog', '蓝帽绿青蛙', 'Blue Hat Frog'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_yellow_bear', '黄帽棕小熊', 'Yellow Hat Bear'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_yellow_bunny', '黄帽小白兔', 'Yellow Hat Bunny'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_sus_yellow_frog', '黄帽绿青蛙', 'Yellow Hat Frog'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s2_q3_prompt', '第一排有小白兔和棕小熊，左下角窗户该住谁呢？', 'Top row has Bunny and Bear, who belongs in the bottom left window?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s2_q4_prompt', '看清楚每排每列都不重复，右下角问号窗藏着谁？', 'No repeats in any row or column, who is in the bottom right window?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_mir_q3_prompt', '靠近身体是大蓝点，外缘是小黄点，选出镜像对称的右翅膀！', 'Big blue dot near the body, small yellow dot outside, pick the mirror wing!'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_mir_q4_prompt', '帮金黄蝴蝶找右翅：内侧大绿点、外侧小蓝点，选哪一片？', 'Big green dot inside, small blue dot outside, which wing mirrors it?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s3_q3_prompt', '看最下面一排，已经有棕小熊和绿青蛙，左下角是谁？', 'Bottom row has Bear and Frog already, who goes bottom left?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_s3_q4_prompt', '看最右边一列，已经有小白兔和绿青蛙，右上角缺了谁？', 'Right column has Bunny and Frog, who is missing top right?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_q3_prompt', '两块绿色小正方形并排贴在一起，会拼成什么图形呢？', 'Slide two green squares side by side, what shape do they make?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_el_q3_prompt', '看打叉线索：不是小白兔，也没戴红帽子，神秘朋友是谁？', 'Check the clues: not Bunny, and not Red Hat, who is the mystery friend?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_el_q4_prompt', '排除棕小熊，再排除黄帽子，剩下的好朋友是谁呢？', 'Rule out Bear and rule out Yellow Hat, who is left?'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'grid_cmp_two_squares_to_rectangle', '拼成长方形', 'Long Rectangle'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_yellow_green_mir', '内侧大黄点、外侧小绿点', 'Big yellow inside, small green outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_yellow_green_shift', '外侧大黄点、内侧小绿点', 'Big yellow outside, small green inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_yellow_red_mir', '内侧大黄点、外侧小红点', 'Big yellow inside, small red outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_yellow_red_shift', '外侧大黄点、内侧小红点', 'Big yellow outside, small red inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_blue_yellow_shift', '外侧大蓝点、内侧小黄点', 'Big blue outside, small yellow inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_blue_green_mir', '内侧大蓝点、外侧小绿点', 'Big blue inside, small green outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_blue_green_shift', '外侧大蓝点、内侧小绿点', 'Big blue outside, small green inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_blue_red_mir', '内侧大蓝点、外侧小红点', 'Big blue inside, small red outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_blue_red_shift', '外侧大蓝点、内侧小红点', 'Big blue outside, small red inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_green_yellow_mir', '内侧大绿点、外侧小黄点', 'Big green inside, small yellow outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_green_yellow_shift', '外侧大绿点、内侧小黄点', 'Big green outside, small yellow inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_green_blue_mir', '内侧大绿点、外侧小蓝点', 'Big green inside, small blue outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_green_blue_shift', '外侧大绿点、内侧小蓝点', 'Big green outside, small blue inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_red_blue_mir', '内侧大红点、外侧小蓝点', 'Big red inside, small blue outside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_red_blue_shift', '外侧大红点、内侧小蓝点', 'Big red outside, small blue inside'),
    ('9. 树屋数独、蝴蝶镜像与排除推理 (GRID_SYMMETRY)', 'wing_opt_red_green_shift', '外侧大红点、内侧小绿点', 'Big red outside, small green inside'),

    # 10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY) (29 keys)
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_dpad_intro', '欢迎来到森林迷宫！按遥控器上下左右方向键，就能带小熊绕开石头拿到蜂蜜！', 'Welcome to the forest maze! Use the D pad arrows to guide Bear around rocks to the honey!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_intro', '欢迎来到松鼠小超市！先看清小顾客点了哪几样商品，红帘子拉上后凭记忆拿对托盘吧！', 'Welcome to Squirrel Shop! Memorize the order before the curtain closes!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_code_intro', '小熊编程三步走！先排好三个箭头指令，小熊就会按顺序自动走到蜂蜜罐！', 'Coding Bear! Line up three arrow commands and watch Bear walk step by step!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_dpad_intro_done', '耶！小熊吃到香甜的蜂蜜啦！再按一次确认键亲自用方向键走迷宫吧！', 'Yum! Bear reached the honey! Press O K to steer with arrows!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_dpad_round_prompt', '按上下左右方向键，帮小熊避开灰石头，走到金灿灿的蜂蜜罐吧！', 'Press Up, Down, Left, or Right to walk Bear to the golden honey jar!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_g1_prompt', '快记住订单：红苹果、蓝牛奶！', 'Remember this order: Apple, Milk!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_q1_prompt', '快记住订单：黄香蕉、胡萝卜！', 'Remember this order: Banana, Carrot!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_q2_prompt', '快记住订单：红苹果、黄香蕉、蓝牛奶！', 'Remember this order: Apple, Banana, Milk!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_retry_prompt', '再回想一下刚才小顾客点的颜色和食物哦！', 'Think back to the items in the window!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_apple_milk', '红苹果、蓝牛奶', 'Apple, Milk'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_banana_milk', '黄香蕉、蓝牛奶', 'Banana, Milk'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_apple_carrot', '红苹果、胡萝卜', 'Apple, Carrot'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_banana_carrot', '黄香蕉、胡萝卜', 'Banana, Carrot'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_apple_carrot_milk', '红苹果、胡萝卜、蓝牛奶', 'Apple, Carrot, Milk'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_banana_milk_carrot', '黄香蕉、蓝牛奶、胡萝卜', 'Banana, Milk, Carrot'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_apple_banana_milk', '红苹果、黄香蕉、蓝牛奶', 'Apple, Banana, Milk'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_code_round_prompt', '想一想小熊走完前两步到了哪一格？补上第三步箭头指令吧！', 'Trace the first two steps in your head, which arrow finishes step three?'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_code_retry_prompt', '跟着前两个箭头在格子里比划一下，第三步该往哪边走才能拿到蜂蜜呢？', 'Follow the first two arrows on the map, which way reaches the honey?'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_dir_up', '向上', 'Up'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_dir_down', '向下', 'Down'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_dir_left', '向左', 'Left'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_dir_right', '向右', 'Right'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_q3_prompt', '快记住订单：红苹果、黄香蕉！', 'Remember this order: Apple, Banana!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_q4_prompt', '快记住订单：胡萝卜、蓝牛奶！', 'Remember this order: Carrot, Milk!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_shop_q5_prompt', '快记住订单：黄香蕉、胡萝卜、红苹果！', 'Remember this order: Banana, Carrot, Apple!'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_code_mid_prompt', '仔细看小熊的起点和终点，中间第二步应该填哪个方向箭头？', "Look at Bear's start and the honey jar, which arrow belongs in step two?"),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_apple_banana', '红苹果、黄香蕉', 'Apple, Banana'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_carrot_milk', '胡萝卜、蓝牛奶', 'Carrot, Milk'),
    ('10. 方向键迷宫、超市记忆与三步编程 (MAZE_MEMORY)', 'maze_tray_banana_carrot_apple', '黄香蕉、胡萝卜、红苹果', 'Banana, Carrot, Apple'),

    # 11. 动物岛生态小剧场 (ANIMAL_WORLD) (86 keys)
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_intro', '欢迎来到阳光小农场！小动物藏在红木谷仓里啦，按一下确认键，敲开门认识它们吧！', 'Welcome to Sunny Farm! Press OK to open the red barn door and meet our animal friends!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_reveal', '哞哞哞！黑白花斑的花奶牛出来打招呼啦！再按确认键，一起认识更多农场朋友吧！', 'Moo moo! Spotted Cow came out to say hello! Press OK to meet more farm friends!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_baby_intro', '池塘边的小蝌蚪正在找妈妈呢！按一下确认键，看看它长大后会变成谁吧！', 'Little Tadpole is looking for Mommy by the pond! Press OK to see who Mommy is!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_baby_reveal', '呱呱呱！小蝌蚪长出四条腿，妈妈就是绿衣裳大眼睛的青蛙妈妈！再按确认键帮宝宝找妈妈吧！', 'Ribbit ribbit! Tadpole grows up to look just like Green Frog Mommy! Press OK!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_food_intro', '动物餐厅开饭啦！小动物肚子咕咕叫，按一下确认键，看看大熊猫最爱吃什么吧！', "Animal Cafe is open! Press OK to see Giant Panda's favorite crunchy snack!"),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_food_reveal', '咔嚓咔嚓！圆滚滚的大熊猫最爱吃翠绿竹子啦！再按确认键，给小动物们喂美食吧！', 'Crunch crunch! Giant Panda loves fresh green bamboo! Press OK to feed our animal friends!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_home_intro', '每种小动物都有温暖的家！按一下确认键，看看喷水的大鲸鱼住在哪里吧！', 'Every animal has a cozy home! Press OK to see where the big spouting whale lives!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_home_reveal', '哗啦啦！大鲸鱼住在浪花朵朵的蔚蓝大海里！再按确认键，送小动物们回各自的家吧！', 'Splash! Blue Whale lives in the wide blue ocean! Press OK to match animal homes!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_coat_intro', '森林小侦探出发！小动物留下了漂亮花纹和脚印，按一下确认键，揭开条纹花衣的主人吧！', 'Animal Detective time! Press OK to reveal who wears the black-and-white striped coat!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_coat_reveal', '找到啦！穿黑白条纹漂亮衣服的就是小斑马！再按确认键，继续追踪花纹和脚印吧！', 'Found it! Little Zebra wears the black-and-white stripes! Press OK to track more clues!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_skill_intro', '动物世界藏着许多神奇本领！按一下确认键，看看夜里睁大眼睛守护森林的是谁吧！', 'Animals have amazing super skills! Press OK to meet the big-eyed night guardian!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_skill_reveal', '咕咕咕！猫头鹰夜里眼睛亮晶晶，本领真高强！再按确认键，探索更多动物本领吧！', 'Hoot hoot! Night Owl sees clearly in the dark! Press OK to discover more animal skills!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_g1_prompt', '跟着小箭头，找出哞哞叫的黑白花奶牛吧！', 'Follow the arrow and pick the mooing spotted cow!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_q1_prompt', '呼噜噜，顶着圆圆粉鼻子的是哪只粉小猪呀？', 'Oink oink! Which friend is the pink piggy with a round snout?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_q2_prompt', '嘎嘎嘎，长着橙色扁嘴巴、爱游水的是哪只黄小鸭？', 'Quack quack! Who has an orange bill and loves to swim?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_q3_prompt', '咩咩咩，像白云一样披着蓬松卷毛的是哪只小绵羊？', 'Baa baa! Which animal wears fluffy white wool like a cloud?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_q4_prompt', '喵喵喵，长着尖尖耳朵和翘胡须的是哪只小猫咪？', 'Meow meow! Who has pointy ears and cute whiskers?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_farm_q5_prompt', '汪汪汪，摇着尾巴吐着粉舌头的是哪只小狗狗？', 'Woof woof! Which friend is the happy puppy with floppy ears?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_baby_g1_prompt', '小蝌蚪游呀游，跟着小箭头，帮它找到绿衣裳的青蛙妈妈吧！', 'Little Tadpole is swimming! Follow the arrow to find Green Frog Mommy!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_baby_q1_prompt', '黄绒毛小鸡叽叽叫，快帮小鸡宝宝找到头戴红冠的母鸡妈妈吧！', 'Peep peep! Help fluffy Baby Chick find Mother Hen with a red comb!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_baby_q2_prompt', '小羊羔想妈妈啦，哪一位是披着厚厚白卷毛的绵羊妈妈？', 'Little Lamb misses Mommy! Which one is fluffy Mother Sheep?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_baby_q3_prompt', '青蛙妈妈在荷叶边呼唤，哪个在水里甩尾巴的是它的宝宝呀？', 'Frog Mommy is calling by the pond! Which swimming baby is hers?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_baby_q4_prompt', '母鸡妈妈张开温暖的翅膀，哪只黄绒毛宝宝是它的孩子呀？', 'Mother Hen opens her warm wings! Which yellow baby belongs to her?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_food_g1_prompt', '大熊猫饿啦，跟着小箭头，喂它吃清脆的翠绿竹子吧！', 'Giant Panda is hungry! Follow the arrow to feed Panda green bamboo!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_food_q1_prompt', '长耳朵小白兔蹦蹦跳，哪一样是它最爱吃的甜胡萝卜？', "Hop hop! Which yummy food is White Bunny's favorite sweet carrot?"),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_food_q2_prompt', '小猫咪喵喵叫，快给小猫咪挑一条鲜美的小鱼吧！', 'Meow meow! Pick the yummy little fish for Little Kitty!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_food_q3_prompt', '小猴子爬上树梢，哪一样是它最爱吃的弯弯黄香蕉？', 'Little Monkey climbed up high! Which snack is the curved yellow banana?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_food_q4_prompt', '小狗狗摇着尾巴跑来啦，哪一样是它最爱啃的香骨头？', 'Happy Puppy is wagging its tail! Which treat is the crunchy bone?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_home_g1_prompt', '跟着小箭头，把喷水的大鲸鱼送回浪花朵朵的蔚蓝大海吧！', 'Follow the arrow and send Blue Whale home to the sparkling ocean!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_home_q1_prompt', '小蜜蜂采满花粉要回家酿蜜啦，哪一个是金色蜂巢小屋？', 'Busy Bee is flying home to make honey! Which home is the golden hive?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_home_q2_prompt', '天快黑啦，快送唱歌小鸟回树枝编成的温暖鸟窝吧！', 'Evening is coming! Help Songbird fly back to its cozy twig nest!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_home_q3_prompt', '绿青蛙最爱跳上大荷叶唱歌，哪一个是荷叶池塘家园？', 'Green Frog loves singing on lily pads! Which home is the lotus pond?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_home_q4_prompt', '浪花翻滚的蔚蓝大海，是下面哪位动物朋友的家呀？', 'The wide blue ocean is home to which animal friend below?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_coat_g1_prompt', '跟着小箭头，找出穿黑白相间条纹衣服的小斑马吧！', 'Follow the arrow to find Little Zebra wearing black-and-white stripes!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_coat_q1_prompt', '仔细看这块暖黄底棕色斑纹，它是哪位高个子朋友的衣裳？', 'Look at the golden coat with brown spots! Which tall friend wears it?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_coat_q2_prompt', '红彤彤的外壳上点缀着小黑圆点，这是哪只小昆虫呀？', 'A shiny red shell with black polka dots belongs to which little bug?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_coat_q3_prompt', '泥地上留下了像小扇子一样的连蹼脚印，是谁走过去啦？', 'Fan-shaped webbed footprints on the sand! Who walked by here?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_coat_q4_prompt', '地板上有几朵像小梅花一样的肉垫脚印，是哪只小动物留下的？', 'Cute plum-blossom pawprints on the floor! Which furry friend left them?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_skill_g1_prompt', '跟着小箭头，找出飞在花丛里采花粉、酿香甜蜂蜜的小能手吧！', 'Follow the arrow to pick the little flyer that gathers pollen and makes honey!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_skill_q1_prompt', '天黑以后大家睡着了，谁睁着大眼睛在夜里巡逻捉害兽？', 'When night falls, who stays awake with big bright eyes to guard the woods?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_skill_q2_prompt', '大树顶上的嫩叶子好高呀，谁伸长脖子就能轻松吃到？', 'The tender leaves are way up high! Who has a long neck to reach them?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_skill_q3_prompt', '在大海深处游泳，浮出水面时头顶喷出高高水柱的是谁呀？', 'Who swims deep in the sea and spouts a tall water fountain on top?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_skill_q4_prompt', '荷花池塘里，谁蹲在绿荷叶上呱呱叫，帮农夫捉害虫？', 'Sitting on a green lily pad, who hops and catches pesky bugs?'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_cow', '花奶牛', 'Spotted Cow'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_piggy', '粉小猪', 'Pink Piggy'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_duck', '黄小鸭', 'Yellow Duck'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_sheep', '小绵羊', 'Fluffy Sheep'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_kitty', '小猫咪', 'Little Kitty'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_puppy', '小狗狗', 'Happy Puppy'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_hen', '母鸡妈妈', 'Mother Hen'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_chick', '小鸡宝宝', 'Baby Chick'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_frog', '青蛙妈妈', 'Green Frog'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_tadpole', '小蝌蚪', 'Little Tadpole'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_lamb', '小羊羔', 'Baby Lamb'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_panda', '大熊猫', 'Giant Panda'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_bunny', '小白兔', 'White Bunny'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_monkey', '小猴子', 'Little Monkey'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_whale', '大鲸鱼', 'Blue Whale'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_bee', '小蜜蜂', 'Busy Bee'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_bird', '唱歌小鸟', 'Songbird'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_owl', '猫头鹰', 'Night Owl'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_zebra', '小斑马', 'Striped Zebra'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_giraffe', '长颈鹿', 'Tall Giraffe'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_ladybug', '七星瓢虫', 'Red Ladybug'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_food_bamboo', '翠绿竹子', 'Green Bamboo'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_food_fish', '美味小鱼', 'Little Fish'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_food_carrot', '甜胡萝卜', 'Sweet Carrot'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_food_banana', '黄香蕉', 'Yellow Banana'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_food_bone', '香骨头', 'Yummy Bone'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_home_ocean', '蔚蓝大海', 'Blue Ocean'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_home_hive', '金色蜂巢', 'Honeycomb Hive'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_home_nest', '树枝鸟窝', 'Cozy Bird Nest'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_home_pond', '荷叶池塘', 'Lotus Pond'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_clue_zebra_stripes', '黑白条纹', 'Striped Coat'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_clue_giraffe_spots', '棕黄斑纹', 'Giraffe Spots'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_clue_ladybug_dots', '红底黑点', 'Polka Shell'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_clue_duck_footprint', '小鸭脚印', 'Webbed Footprint'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_opt_clue_cat_paw', '梅花脚印', 'Plum Pawprint'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'ext_animal_camp_intro', '欢迎来到动物岛奇妙生态巡护营！按一下确认键，拨开绿草丛，认识草原上的高个子朋友吧！', 'Welcome to the Animal Ranger Camp! Press OK to part the tall grass and meet our tall savanna friend!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'ext_animal_camp_reveal', '哇！长着长脖子、穿着棕黄斑纹花衣的长颈鹿出来打招呼啦！再按确认键，开启六轮动物巡护闯关吧！', 'Wow! Long-necked Tall Giraffe with golden brown spots says hello! Press OK to start our animal ranger quest!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_ext_ranger_g1_prompt', '跟着小箭头，找出穿着棕黄斑纹花衣、伸长脖子吃树叶的长颈鹿吧！', 'Follow the arrow and pick Tall Giraffe with golden brown spots and a long neck!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_ext_ranger_q1_prompt', '圆滚滚的黑白大熊猫开饭啦，快帮它挑出最爱吃的清脆翠绿竹子吧！', 'Black and white Giant Panda is ready for lunch! Pick the crunchy green bamboo!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_ext_ranger_q2_prompt', '勤劳的小蜜蜂采满花蜜要回家酿蜜啦，快找出甜甜的金色蜂巢吧！', 'Busy Honey Bee is flying home with sweet nectar! Pick the golden honeycomb hive!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_ext_ranger_q3_prompt', '小蝌蚪慢慢长出四条腿、收起小尾巴，哪只绿衣裳动物是青蛙妈妈？', 'Little Tadpole grows legs in the lotus pond! Pick its Mommy, Green Frog!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_ext_ranger_q4_prompt', '嘎嘎叫的黄小鸭脚趾间连着蹼，快找出像小扇子一样的小鸭脚印吧！', 'Quacking Yellow Duck has webbed feet for swimming! Find the fan-shaped webbed footprint!'),
    ('11. 动物岛生态小剧场 (ANIMAL_WORLD)', 'animal_ext_ranger_q5_prompt', '巡护营最后一关！住在浪花朵朵的蔚蓝大海里，头顶喷水柱的是哪只大鲸鱼？', 'Final ranger challenge! Who swims in the wide blue ocean and spouts a water fountain?'),

    # 12. 交通岛车船与安全剧场 (VEHICLE_TOWN) (79 keys)
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_road_intro', '滴滴叭叭！小镇车库准备发车啦！按一下确认键，打开车库门认识马路上的车车吧！', 'Beep beep! Town Garage is ready! Press OK to open the door and meet road vehicles!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_road_reveal', '嘟嘟出发！黄色大巴士有许多座位，接送小朋友最稳当！再按确认键认识更多车车吧！', 'Honk honk! Big Yellow Bus carries lots of kids safely! Press OK to meet more vehicles!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_lsa_intro', '陆地、大海和蓝天都有交通工具！按一下确认键，看大飞机张开翅膀飞上蓝天吧！', 'Vehicles travel on land, sea, and sky! Press OK to watch Airplane soar into the clouds!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_lsa_reveal', '呼——飞起来啦！大飞机在蓝天飞，轮船在大海游，汽车在马路跑！再按确认键开始配对吧！', 'Whoosh! Airplanes fly in the sky, boats sail at sea, and cars roll on roads! Press OK!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_rescue_intro', '城市救援站响起铃声啦！按一下确认键，派红彤彤的消防车亮起警灯出动吧！', 'The Rescue Station bell is ringing! Press OK to dispatch the bright red Fire Truck!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_rescue_reveal', '哔呜哔呜！消防车背着长云梯救火，救护车和警车也随时待命！再按确认键指挥救援吧！', 'Wee-oo! Fire Truck carries a tall ladder to fight fires! Press OK to lead the rescue squad!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_builder_intro', '森林游乐园要动工建造啦！按一下确认键，启动挥动长手臂的黄色挖掘机吧！', 'Construction site is ready to build! Press OK to start the mighty yellow Excavator!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_builder_reveal', '轰隆隆！挖掘机挖土、翻斗车运沙、大吊车吊横梁！再按确认键指挥工程车队吧！', 'Rumble! Excavator digs, Dump Truck hauls, and Crane lifts high! Press OK to build!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_safety_intro', '过马路要看红绿灯指挥官！按一下确认键，点亮绿灯学习安全出行规则吧！', 'Watch the traffic lights before crossing! Press OK to light up Green Go and learn road safety!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_safety_reveal', '记牢啦！红灯停、绿灯行，过马路走白色斑马线，骑车戴好头盔！再按确认键当安全小交警吧！', 'Red means stop, green means go, and always walk on the zebra crosswalk! Press OK!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_mission_intro', '海陆空全能调度中心就位！按一下确认键，点燃太空火箭冲向闪亮星空吧！', 'Mission Control is ready! Press OK to launch the Space Rocket toward the stars!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_mission_reveal', '点火成功！太空有火箭，深海有潜水艇，铁轨有高铁！再按确认键开始全能调度吧！', 'Liftoff! Rockets explore space and submarines dive deep! Press OK to dispatch missions!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_road_g1_prompt', '跟着小箭头，找出有许多车窗、接送小朋友的黄色大巴士吧！', 'Follow the arrow and pick the big yellow bus with lots of windows!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_road_q1_prompt', '爸爸妈妈开车带宝宝出门，哪一辆是四个轮子的红色小轿车？', 'Beep beep! Which four-wheeled vehicle is the little red car?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_road_q2_prompt', '叮铃铃，用脚蹬着骑、只有前后两个轮子的是哪辆小自行车？', 'Ring ring! Which one has two wheels and pedals you push with your feet?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_road_q3_prompt', '在长长铁轨上飞快奔跑、车头尖尖的白色列车是哪一列？', 'Which sleek white train zooms super fast along the railway tracks?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_road_q4_prompt', '要把满满一箱水果运到超市，哪一辆是背着大货箱的运货卡车？', 'Which big truck carries a tall blue cargo box on its back?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_lsa_g1_prompt', '看朵朵白云的蓝天！跟着小箭头，选出张开翅膀飞翔的大飞机吧！', 'Look at the blue sky! Follow the arrow to pick the flying Airplane!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_lsa_q1_prompt', '蔚蓝的大海起风啦，哪一艘是挂着高高船帆在水面航行的小帆船？', 'Breezy ocean waves! Which one raises tall sails to glide across the sea?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_lsa_q2_prompt', '不用跑道也能直直飞上天空，头顶竹蜻蜓螺旋桨的是哪架直升机？', 'Which aircraft spins a big top rotor to hover right up into the sky?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_lsa_q3_prompt', '平坦的柏油大马路上，哪一辆车转着四个圆轮胎向前跑？', 'On the wide city road, which vehicle rolls along on four round tires?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_lsa_q4_prompt', '呜——冒着白烟、载着许多旅客跨越大海的是哪艘大轮船？', 'Whoo whoo! Which big ship with a red chimney cruises across the ocean?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_res_g1_prompt', '小木屋冒烟着火啦！跟着小箭头，快派背着云梯的红色消防车去灭火吧！', 'Smoke at the cabin! Follow the arrow to send the red Fire Truck!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_res_q1_prompt', '有人受伤需要医生帮忙，快派哪辆印着红十字的白色救护车出发？', 'Someone needs a doctor! Dispatch the white ambulance with a red cross!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_res_q2_prompt', '在街道上巡逻抓坏人、保护大家平安的是哪辆蓝白巡逻警车？', 'Which blue-and-white vehicle flashes lights to patrol and keep town safe?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_res_q3_prompt', '大风吹落了好多树叶，派哪辆带旋转圆刷的清扫车把马路扫干净？', 'Leaves are everywhere! Send the green street sweeper with a spinning brush!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_res_q4_prompt', '大树顶上需要架起长云梯救援，哪一辆是随时出动的红消防车？', 'We need a tall ladder right away! Which rescue hero is the Fire Truck?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_bld_g1_prompt', '工地要挖大土坑啦！跟着小箭头，选出挥动长机械臂的挖掘机吧！', 'Time to dig! Follow the arrow and pick the yellow Excavator with a bucket arm!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_bld_q1_prompt', '要把挖出来的沙石运走倒出来，哪辆是能翘起大车斗的翻斗车？', 'Which builder truck tilts its big orange bed up to dump rocks and sand?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_bld_q2_prompt', '造大桥要把重重的钢梁吊上高空，哪辆是伸出高吊臂和大铁钩的大吊车？', 'To lift a heavy bridge beam up high, pick the Crane Truck with a tall boom and hook!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_bld_q3_prompt', '新修的马路还不平整，派哪辆推着大铁滚筒的压路机把路面压平？', 'The new road is bumpy! Which machine pushes a heavy steel drum to roll it flat?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_bld_q4_prompt', '盖房子需要新鲜水泥，哪辆车背着蓝色大圆筒一路转着拌水泥？', 'We need fresh cement! Which truck spins a round blue drum on its back?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_saf_g1_prompt', '红灯停，绿灯行！跟着小箭头，找出亮起绿灯可以安全通行的信号灯吧！', 'Red means stop, green means go! Follow the arrow to pick Green Light Go!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_saf_q1_prompt', '走到路口啦，看到哪一盏信号灯亮起时，车子和行人都要停下来？', 'At the intersection, which glowing light tells cars and walkers to stop right away?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_saf_q2_prompt', '绿灯亮了要过马路，我们应该踩着哪一条白色条纹通道安全走过去？', 'Green light is on! Which striped road path keeps pedestrians safe while crossing?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_saf_q3_prompt', '骑小自行车去公园玩，小脑袋上要戴好哪件护具才安全？', 'Before riding your bicycle, what should you wear on your head to stay safe?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_saf_q4_prompt', '红绿灯中间亮起暖黄色光芒，提醒大家慢下来等一等的是哪盏灯？', 'Glowing in the middle, which light tells drivers to slow down and wait?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_mis_g1_prompt', '要去遥远的太空看星星和行星啦！跟着小箭头，派喷火的太空火箭出发吧！', 'Mission to outer space! Follow the arrow to launch the Space Rocket!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_mis_q1_prompt', '任务升级！要潜到深海海底看发光小鱼，该派哪艘带潜望镜的交通工具？', 'Deep-sea mission! Which vessel dives underwater with a periscope on top?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_mis_q2_prompt', '高山顶上没有长跑道，派哪架能在半空稳稳停住的飞机去救援？', 'There is no runway on the mountain peak! Which aircraft can hover in place?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_mis_q3_prompt', '码头上有好重的大箱子要吊起来，该派哪辆长吊臂工程车帮忙？', 'Heavy containers at the harbor! Which engineering truck lifts them high with a hook?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_mis_q4_prompt', '倒计时三二一！要把宇航员送上太空轨道，派谁点火冲上云霄？', 'Three, two, one, liftoff! Which vehicle blasts astronauts into orbit?'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_car', '小轿车', 'Little Car'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_school_bus', '大巴士', 'Yellow Bus'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_bicycle', '小自行车', 'Bicycle'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_bullet_train', '高铁动车', 'Bullet Train'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_delivery_truck', '运货卡车', 'Cargo Truck'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_airplane', '大飞机', 'Airplane'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_helicopter', '直升机', 'Helicopter'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_sailboat', '小帆船', 'Sailboat'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_steam_ship', '大轮船', 'Ocean Ship'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_submarine', '潜水艇', 'Submarine'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_rocket', '太空火箭', 'Space Rocket'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_fire_truck', '消防车', 'Fire Truck'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_ambulance', '救护车', 'Ambulance'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_police_car', '巡逻警车', 'Police Car'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_sweeper_truck', '清扫车', 'Street Sweeper'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_excavator', '挖掘机', 'Excavator'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_dump_truck', '翻斗车', 'Dump Truck'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_crane_truck', '大吊车', 'Crane Truck'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_road_roller', '压路机', 'Road Roller'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_mixer_truck', '搅拌车', 'Cement Mixer'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_light_red_stop', '红灯停', 'Red Light Stop'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_light_yellow_wait', '黄灯等', 'Yellow Light Wait'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_light_green_go', '绿灯行', 'Green Light Go'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_zebra_crosswalk', '斑马线', 'Zebra Crosswalk'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_safety_helmet', '安全头盔', 'Safety Helmet'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_scene_sky_clouds', '蓝天白云', 'Blue Sky'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_scene_blue_sea', '蔚蓝海面', 'Ocean Waves'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_scene_asphalt_road', '宽宽马路', 'City Road'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_opt_scene_outer_space', '璀璨星空', 'Outer Space'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'ext_vehicle_station_intro', '欢迎来到交通岛海陆空救援调度站！按一下确认键，启动停机坪上的旋翼救援直升机吧！', 'Welcome to the Fleet Dispatch Station! Press OK to spin the rotor and launch our rescue Helicopter!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'ext_vehicle_station_reveal', '呼呼呼！螺旋桨飞快旋转，直升机升空待命啦！再按确认键，开启六轮海陆空调度闯关吧！', 'Whirrr! The rotor spins fast and Helicopter lifts off! Press OK to dispatch six land, sea, and sky missions!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_ext_fleet_g1_prompt', '跟着小箭头，找出头顶长着大螺旋桨、能在空中悬停救援的直升机吧！', 'Follow the arrow and pick Helicopter with a big spinning rotor on top!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_ext_fleet_q1_prompt', '救援警铃响起！快派出背着长云梯、能喷水救火的红色消防车出发吧！', 'Rescue alarm! Dispatch the bright red Fire Truck with a tall ladder to put out the fire!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_ext_fleet_q2_prompt', '深海科考任务开始！能在海水下面潜行探险的是哪艘黄色潜水艇？', 'Deep ocean mission! Pick the yellow Submarine that dives beneath the sea waves!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_ext_fleet_q3_prompt', '桥梁工地需要新鲜混凝土，快找出背着圆滚筒一路旋转拌水泥的搅拌车吧！', 'The bridge site needs fresh concrete! Find the Cement Mixer with a spinning drum!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_ext_fleet_q4_prompt', '红灯停、黄灯等，亮起哪一盏信号灯才表示可以走上斑马线安全过马路？', 'Red means stop and yellow means wait — pick Green Light Go to cross safely!'),
    ('12. 交通岛车船与安全剧场 (VEHICLE_TOWN)', 'vehicle_ext_fleet_q5_prompt', '调度站终极任务！三二一点火升空，冲向璀璨星空的是哪枚太空火箭？', 'Final dispatch mission! Three, two, one, liftoff — pick the Space Rocket flying to the stars!'),

    # 13. 恐龙岛史前百科剧场 (DINO_WORLD) (78 keys)
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_giant_intro', '欢迎来到奇妙恐龙谷！高大的蕨树后面藏着温柔的大恐龙，按一下确认键，请它伸出长脖子打招呼吧！', 'Welcome to Dinosaur Valley! Press OK to part the giant fern leaves and meet a gentle giant!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_giant_reveal', '哇！长脖子高个子的长颈腕龙出来啦，它最爱吃高树上的嫩叶！再按确认键认识更多恐龙吧！', 'Wow! Tall long-necked Brachiosaurus says hello! Press OK to meet more gentle dinosaurs!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_armor_intro', '恐龙们有神奇的防御铠甲！按一下确认键，敲开神秘恐龙蛋，看看头顶长三只角的是谁吧！', 'Dinosaurs wear cool armor and horns! Press OK to hatch the egg and meet a three-horned friend!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_armor_reveal', '太酷啦！头戴扇形大头盾、长着三只尖角的就是三角龙！再按确认键探索恐龙铠甲吧！', 'So cool! Triceratops has a big frill shield and three horns! Press OK to explore dino armor!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_skysea_intro', '史前天空和大海里也住着奇妙古生物！按一下确认键，看看张开大翅膀飞过悬崖的是谁吧！', 'Ancient skies and seas had amazing creatures too! Press OK to meet a big-winged sky flyer!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_skysea_reveal', '呼呼展翅高飞！飞天翼龙在蓝天翱翔捕小鱼啦！再按确认键探索天空与海洋古生物吧！', 'Whoosh! Pterosaur soars across the sky with wide wings! Press OK to explore sky and sea reptiles!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_egg_intro', '咔嚓咔嚓，温暖的恐龙窝里蛋壳动起来啦！按一下确认键，帮恐龙小宝宝破壳出来吧！', 'Crack crack! An egg is wiggling in the warm nest! Press OK to help the baby dinosaur hatch!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_egg_reveal', '咔嚓破壳成功！可爱的绿恐龙宝宝从斑点蛋壳里探出头笑啦！再按确认键照顾恐龙宝宝吧！', 'Peek-a-boo! Cute Baby Dino hatched from the spotted shell! Press OK to help dino babies!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_diet_intro', '恐龙开饭啦！有的恐龙吃树叶，有的恐龙嘴巴大牙齿尖，按一下确认键，认识威风的霸王龙吧！', 'Dino mealtime! Some eat leaves and some have big sharp teeth! Press OK to meet mighty T-Rex!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_diet_reveal', '嗷呜！大脑袋小短手的霸王龙登场啦！再按确认键，分辨恐龙爱吃树叶还是爱吃肉吧！', 'Roar! Mighty T-Rex has a big head and tiny arms! Press OK to match dinosaur favorite foods!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_fossil_intro', '小小古生物学家出发！泥土层下面埋着千百万年前的秘密，按一下确认键，刷出恐龙化石吧！', 'Little paleontologist time! Press OK to brush away the sand and uncover a dinosaur fossil!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_fossil_reveal', '考古大发现！完整的恐龙头骨化石显露出来啦！再按确认键，开启恐龙化石寻宝吧！', 'Amazing discovery! You uncovered a dinosaur skull fossil! Press OK to start digging fossils!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_giant_g1_prompt', '跟着小箭头，找出脖子长长、能够到高树嫩叶的长颈腕龙吧！', 'Follow the arrow and pick tall Brachiosaurus with a super long neck!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_giant_q1_prompt', '仔细看看，哪只温柔的大恐龙长着高高的长脖子呀？', 'Look closely! Which gentle dinosaur has a tall long neck?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_giant_q2_prompt', '有只温和的恐龙头顶长着长长的小喇叭头冠，会吹出响亮声音，它是谁？', 'Which gentle dinosaur has a long trumpet-like crest on its head?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_giant_q3_prompt', '哪只吃草恐龙背上长着一排像小山峰一样的骨板呀？', 'Which plant-eating dinosaur has a row of kite-shaped plates on its back?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_giant_q4_prompt', '名字叫好妈妈蜥蜴、温柔守护恐龙蛋的是哪位慈母龙妈妈？', 'Known as the good mother lizard, which gentle dino mom guards her egg?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_armor_g1_prompt', '跟着小箭头，找出头戴扇形大头盾、长着三只尖角的三角龙吧！', 'Follow the arrow to find Triceratops with a big shield frill and three horns!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_armor_q1_prompt', '全身披着坚硬铠甲，尾巴尖上长着圆圆大骨锤的是哪只恐龙？', 'Which armored dinosaur swings a round heavy club at the tip of its tail?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_armor_q2_prompt', '头顶骨头又圆又厚，像戴着黄色安全头盔一样的是哪只恐龙？', 'Which dinosaur has a super thick round dome on top of its head like a helmet?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_armor_q3_prompt', '背上竖着一排橙色菱形大骨板，保护自己的是哪只剑龙？', 'Which dinosaur carries orange diamond plates along its back for protection?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_armor_q4_prompt', '鼻子上一只角、眼睛上两只角，一共三只角的是哪位恐龙勇士？', 'One horn on the nose and two above the eyes! Who has three horns?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_skysea_g1_prompt', '跟着小箭头，找出张开宽宽翅膀、飞过悬崖蓝天的飞天翼龙吧！', 'Follow the arrow and pick Pterosaur flying across the sky with wide wings!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_skysea_q1_prompt', '住在史前蔚蓝大海里，划着鳍脚、伸出长长脖子的是哪只蛇颈龙？', 'Swimming in the ancient sea with four flippers and a long neck — who is it?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_skysea_q2_prompt', '没有翅膀也没有长腿，用宽大尾鳍在深海里飞快游泳的是哪只沧龙？', 'Who rules the deep ancient ocean with flippers and a powerful swimming tail?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_skysea_q3_prompt', '背上竖着像小船帆一样的高高背帆，擅长在河边抓鱼的是哪只棘龙？', 'Which dinosaur has a giant colorful sail on its back and loves catching fish?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_skysea_q4_prompt', '张开大翅膀的飞天翼龙，最喜欢飞上高高的悬崖蓝天，快找出来吧！', 'Where does flying Pterosaur soar and rest? Find the high cliff sky!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_egg_g1_prompt', '恐龙都是从恐龙蛋里孵出来的！跟着小箭头，找出刚破壳的龙宝宝吧！', 'Dinosaurs hatch from eggs! Follow the arrow to pick the hatching baby dino!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_egg_q1_prompt', '小三角龙长出了三只迷你小角，快帮它找到大头盾三角龙妈妈吧！', 'Baby Triceratops has three tiny horns! Help it find big Triceratops Mom!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_egg_q2_prompt', '小腕龙伸着绿色长脖子呼唤妈妈，哪一位是高高长脖子的长颈腕龙？', 'Little Baby Brachio is stretching its neck! Which tall dinosaur is its Mommy?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_egg_q3_prompt', '慈母龙妈妈围着泥窝转呀转，窝里躺着哪一篮圆圆的斑点恐龙蛋？', 'Maiasaura Mom watches her cozy nest! Find the spotted dinosaur eggs!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_egg_q4_prompt', '三角龙妈妈低头蹭蹭孩子，哪只蓝色小恐龙是小三角龙宝宝？', 'Triceratops Mom nuzzles her little one! Which baby dino is Baby Triceratops?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_diet_g1_prompt', '长颈腕龙是温柔的食草恐龙，跟着小箭头，喂它吃高大蕨树上的绿叶吧！', 'Brachiosaurus is a plant-eater! Follow the arrow to feed it tall fern tree leaves!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_diet_q1_prompt', '霸王龙长着锋利的锯齿大牙，它是食肉恐龙，快选出它爱吃的肉排吧！', 'Mighty T-Rex has sharp pointy teeth! Pick the meat that this carnivore eats!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_diet_q2_prompt', '三角龙是食草恐龙，嘴巴离地面很近，最爱吃哪丛鲜嫩青草？', 'Triceratops is a low-browsing plant-eater! Find the fresh green leaves on the ground!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_diet_q3_prompt', '背帆棘龙站在河边盯着水面，它最喜欢捕食哪条游动的史前小鱼？', 'Spinosaurus wades in the river watching the water! Pick the swimming fish it catches!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_diet_q4_prompt', '高大蕨树顶上的叶子太高啦，哪只恐龙伸长脖子就能轻松吃到？', 'The fern tree leaves are way up high! Which dinosaur has a long neck to reach them?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_fossil_g1_prompt', '化石很珍贵不能敲碎哦！跟着小箭头，选软软的考古小刷清理泥沙吧！', 'Fossils are delicate! Follow the arrow and pick the soft digging brush to clean off sand!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_fossil_q1_prompt', '千万年前大恐龙踩在湿泥地上，变成了哪块三趾足迹化石？', 'Millions of years ago a dinosaur stepped in mud! Which stone shows the three-toed footprint fossil?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_fossil_q2_prompt', '博物馆要把恐龙骨头拼起来啦，哪一块是一节节肋骨组成的恐龙骨架化石？', 'The museum is building a dino display! Find the fossil showing ribs and backbone!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_fossil_q3_prompt', '史前松树流下金黄色树脂，把小昆虫包在里面亮晶晶的，哪颗是金色琥珀？', 'Golden pine resin hardened around a tiny ancient bug! Find the glowing golden amber!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_fossil_q4_prompt', '仔细观察岩石上的大眼眶和颌骨，哪一块是完整的恐龙头骨化石？', 'Look for the big eye socket in the stone! Which piece is the dinosaur skull fossil?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_brachiosaurus', '长颈腕龙', 'Brachiosaurus'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_trex', '霸王龙', 'T-Rex'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_triceratops', '三角龙', 'Triceratops'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_stegosaurus', '背板剑龙', 'Stegosaurus'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_ankylosaurus', '锤尾甲龙', 'Ankylosaurus'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_pterosaur', '飞天翼龙', 'Pterosaur'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_plesiosaur', '长颈蛇颈龙', 'Plesiosaur'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_spinosaurus', '背帆棘龙', 'Spinosaurus'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_parasaurolophus', '冠顶副栉龙', 'Parasaurolophus'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_pachycephalosaurus', '铁头肿头龙', 'Dome Dino'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_mosasaurus', '深海沧龙', 'Mosasaurus'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_maia_mom', '慈母龙妈妈', 'Maiasaura Mom'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_baby_dino_egg', '破壳龙宝宝', 'Hatching Dino'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_spotted_egg_nest', '斑点恐龙蛋', 'Dino Egg Nest'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_baby_triceratops', '小三角龙', 'Baby Triceratops'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_baby_brachio', '小腕龙', 'Baby Brachio'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_fern_tree', '高大蕨树', 'Tall Fern Tree'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_tender_grass', '鲜嫩青草', 'Fresh Leaves'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_prehistoric_fish', '史前小鱼', 'Ocean Fish'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_meat_drumstick', '鲜美肉排', 'Dino Meat'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_volcano_island', '冒烟火山', 'Volcano'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_blue_prehistoric_sea', '史前大海', 'Ancient Sea'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_high_cliff_sky', '悬崖蓝天', 'Cliff Sky'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_fossil_skull', '恐龙头骨', 'Skull Fossil'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_fossil_footprint', '三趾足迹', 'Footprint Fossil'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_fossil_skeleton', '恐龙骨架', 'Bone Fossil'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_dig_brush', '考古小刷', 'Digging Brush'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_opt_golden_amber', '金色琥珀', 'Golden Amber'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'ext_dino_camp_intro', '欢迎来到琥珀火山外置寻宝营！按一下确认键，敲开火山脚下的神秘巨型恐龙蛋吧！', 'Welcome to the Amber Volcano Dino Camp! Press OK to hatch the giant egg by the volcano!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'ext_dino_camp_reveal', '哇！背着彩色高船帆的背帆棘龙登场啦！再按确认键，开启六轮恐龙与化石寻宝吧！', 'Wow! Mighty Spinosaurus with its tall colorful sail is here! Press OK to start the expedition!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_ext_camp_g1_prompt', '跟着小箭头，找出背上竖着像小船帆一样彩帆、最爱抓鱼的背帆棘龙吧！', 'Follow the arrow and pick Spinosaurus with a giant colorful sail on its back!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_ext_camp_q1_prompt', '千万年前松树流下金黄树脂，把小虫子包在里面亮晶晶的，快找出金色琥珀吧！', 'Golden pine resin hardened around a tiny ancient insect! Pick the glowing golden amber!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_ext_camp_q2_prompt', '住在史前深海里，用宽大尾鳍和鳍脚飞快游泳捕猎的是哪只深海沧龙？', 'Swimming fast in the deep ancient sea with flippers and a strong tail — pick Mosasaurus!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_ext_camp_q3_prompt', '披着坚硬的棕色铠甲，尾巴末端还带着大骨锤保护自己的是哪只锤尾甲龙？', 'Protected by tough armor plates and a heavy round tail club — find Ankylosaurus!'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_ext_camp_q4_prompt', '仔细观察恐龙的头顶，像戴着圆拱形安全头盔一样的是哪只铁头肿头龙？', 'Look at their heads! Which dinosaur has a thick round dome on top like a safety helmet?'),
    ('13. 恐龙岛史前百科剧场 (DINO_WORLD)', 'dino_ext_camp_q5_prompt', '考古营最后一关！大恐龙在泥地上踩出的三个脚趾印，变成了哪块三趾足迹化石？', 'Final fossil challenge! Which stone preserves the three-toed dinosaur footprint?'),

    # 14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN) (78 keys)
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_veggie_intro', '欢迎来到阳光菜园！翠绿的菜叶下面结满了新鲜蔬菜，按一下确认键，拨开叶子摘菜吧！', 'Welcome to Sunny Veggie Patch! Press OK to part the green leaves and harvest fresh veggies!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_veggie_reveal', '哇！红彤彤、戴绿叶小帽子的红番茄摘下来啦！再按确认键认识更多新鲜蔬菜吧！', 'Yay! Bright Red Tomato with a green leaf cap is ready! Press OK to meet more veggies!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_fruit_intro', '果园里飘来甜甜的果香啦！按一下确认键，拨开绿叶看看熟透了什么香甜水果吧！', 'Sweet smells fill the orchard! Press OK to part the leaves and pick a juicy fruit!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_fruit_reveal', '好香甜呀！红亮亮缀满小芝麻点的甜草莓熟透啦！再按确认键采摘更多美味水果吧！', 'So sweet! Juicy Red Strawberry is ripe and ready! Press OK to pick more yummy fruits!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_grow_intro', '植物生长真奇妙！有的长在树上，有的藏在泥土里，按一下确认键，拔出地下的小宝贝吧！', 'Plants grow in amazing places! Press OK to pull a crunchy root veggie right out of the soil!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_grow_reveal', '嘿哟拔出来啦！橙红脆甜的胡萝卜原来长在泥土下面！再按确认键探索蔬果生长的家吧！', 'Heave-ho! Crunchy orange Carrot grows underground in the soil! Press OK to explore!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_slice_intro', '蔬果切开里面藏着什么秘密呢？按一下确认键，切开圆滚滚的大西瓜看看里面的果肉吧！', 'What hides inside fruits? Press OK to slice open the round watermelon and peek inside!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_slice_reveal', '咔嚓切开啦！绿皮大西瓜里面是红红的果瓤和黑黑的西瓜籽！再按确认键猜猜果肉切面吧！', 'Slice! Inside green Watermelon is bright red flesh and black seeds! Press OK to match slices!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_color_intro', '红橙黄绿紫，彩虹蔬果营养多！按一下确认键，请出像绿色小树一样的健康蔬菜小卫士吧！', 'Rainbow veggies and fruits make us strong! Press OK to meet the little green tree veggie!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_color_reveal', '找到啦！像绿色蓬松小树一样的西兰花营养超丰富！再按确认键搭配彩虹营养餐盘吧！', 'Found it! Green Broccoli looks like a tiny tree packed with vitamins! Press OK to play!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_cook_intro', '餐桌上的美味是从哪儿来的呢？按一下确认键，剥开玉米苞叶看看金灿灿的甜玉米吧！', 'Where does yummy table food come from? Press OK to husk the golden sweet corn!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_cook_reveal', '金灿灿的甜玉米登场啦！它还能爆成香脆爆米花呢！再按确认键体验农田到餐桌吧！', 'Golden Sweet Corn is here, ready to pop into crunchy popcorn! Press OK to match farm foods!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_veggie_g1_prompt', '跟着小箭头，摘下圆溜溜、头戴绿叶小帽子的红番茄吧！', 'Follow the arrow and pick the round red tomato wearing a green leaf cap!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_veggie_q1_prompt', '头顶长绿叶、身体尖尖橙红色，哪一根是脆脆的胡萝卜？', 'Pointy and orange with green leafy hair — which veggie is the carrot?'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_veggie_q2_prompt', '仔细看看，哪一种蔬菜像一棵绿油油的蓬松小树呀？', 'Look closely! Which healthy vegetable looks just like a fluffy green tree?'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_veggie_q3_prompt', '剥开绿衣裳，里面排着整整齐齐金黄颗粒的是哪根甜玉米？', 'Peel back the green husk to see golden kernels! Find the sweet corn!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_veggie_q4_prompt', '圆润修长、穿着紫色亮晶晶外衣的是哪一个紫茄子？', 'Smooth and wearing a shiny purple coat — pick the eggplant!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_fruit_g1_prompt', '跟着小箭头，摘下红亮亮、带黄色小籽点的甜草莓吧！', 'Follow the arrow to pick the bright red strawberry dotted with tiny seeds!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_fruit_q1_prompt', '圆滚滚像皮球，穿着深绿浅绿条纹衣服的是哪个大西瓜？', 'Big and round like a ball with dark green stripes — find the watermelon!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_fruit_q2_prompt', '一颗颗圆溜溜的紫色小果子抱成一串，哪一串是紫葡萄？', 'Little round purple berries hanging together in a bunch — pick the grapes!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_fruit_q3_prompt', '头顶长着绿叶小皇冠，外皮金黄带花纹的是哪个金菠萝？', 'Wearing a spiky green leaf crown and golden checkered skin — find the pineapple!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_fruit_q4_prompt', '像弯弯的小月亮一样黄澄澄、剥开皮软软香甜的是哪根黄香蕉？', 'Curved like a bright yellow crescent moon — pick the banana!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_grow_g1_prompt', '胡萝卜只露绿叶在外面，身体藏在泥土地下！跟着小箭头选泥土地下吧！', 'Carrots hide their orange roots underground! Follow the arrow to pick underground soil!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_grow_q1_prompt', '红苹果高高挂在枝头晒太阳，它是长在哪个高高果树上的？', 'Red apples hang high on branches in the sunshine! Pick the tall fruit tree!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_grow_q2_prompt', '挖开松软的泥土，下面哪一种圆溜溜的蔬菜也是藏在地下长大的？', 'Dig into the soft soil! Which round brown veggie grows underground just like carrots?'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_grow_q3_prompt', '紫葡萄有弯弯的绿色藤蔓，要爬在哪个田园藤架上结果子？', 'Purple grapes grow on climbing green vines! Pick the wooden garden vine trellis!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_grow_q4_prompt', '白白胖胖、头顶绿叶的白萝卜也长在泥土里，快把它找出来吧！', 'Plump White Radish grows underground with green leaves on top! Find the white radish!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_slice_g1_prompt', '跟着小箭头，找出绿皮红瓤带黑籽的红瓤西瓜切面吧！', 'Follow the arrow to find the red juicy watermelon slice with black seeds!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_slice_q1_prompt', '猕猴桃外皮棕毛茸茸，切开却是翡翠绿还围着一圈小黑籽，快找出来吧！', 'Fuzzy brown outside, emerald green with a ring of tiny black seeds inside — pick sliced kiwi!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_slice_q2_prompt', '红苹果横着切一刀，白果肉正中间的苹果籽会排成小星星，找出来吧！', 'Slice an apple across the middle and its seeds make a five-point star! Find the apple core!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_slice_q3_prompt', '甜橙子切开一瓣一瓣像金色小车轮，快找出多汁橙瓣切面吧！', 'Slice open a sweet orange to see bright segments like a sunny wheel! Pick the orange slice!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_slice_q4_prompt', '像绿色小船一样的豆荚打开啦，里面整整齐齐躺着圆豆子的是哪个青豌豆？', 'Open the green pod boat to find round green peas lined up inside! Pick the green peas!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_color_g1_prompt', '绿色蔬菜富含维生素！跟着小箭头，挑一朵翠绿的西兰花吧！', 'Green veggies help us grow strong! Follow the arrow and pick green broccoli!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_color_q1_prompt', '胡萝卜和大南瓜都是亮亮的橙色，保护眼睛最棒啦，快找出大南瓜吧！', 'Orange veggies keep our eyes bright! Pick the big round orange pumpkin!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_color_q2_prompt', '香蕉和紫葡萄是水果盘里的水果，哪一个是蔬菜篮里的脆黄瓜？', 'Banana and grapes are sweet fruits! Which one is the crunchy green cucumber vegetable?'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_color_q3_prompt', '彩虹餐盘还缺一种紫色蔬菜，快把穿紫衣裳的紫茄子放进盘子吧！', 'Our rainbow plate needs a purple vegetable! Pick the shiny purple eggplant!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_color_q4_prompt', '饭后吃点甜水果吧！圆土豆和西兰花是蔬菜，哪一颗是香甜草莓水果？', 'Potato and broccoli are vegetables! Pick the sweet red strawberry for fruit time!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_cook_g1_prompt', '干玉米粒放进锅里加热，砰砰开花！跟着小箭头选香脆爆米花吧！', 'Heat corn kernels and pop! Follow the arrow to pick crunchy popcorn!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_cook_q1_prompt', '红彤彤的番茄果肉酸甜多汁，能做成哪一瓶酸甜番茄酱？', 'Juicy red tomatoes cook down into which bottle of sweet-and-tangy tomato sauce?'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_cook_q2_prompt', '把新鲜甜草莓洗净榨汁，能做成哪一杯插着吸管的鲜榨果汁？', 'Blend fresh sweet strawberries to make which cup of pink fresh juice?'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_cook_q3_prompt', '电影院里香香脆脆的爆米花，原来是农田里哪根金黄植物变出来的？', 'Crunchy white popcorn starts on the farm! Which golden crop makes popcorn?'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_cook_q4_prompt', '意面上的酸甜番茄酱，是用菜园里哪颗红彤彤的蔬菜熬出来的？', 'Sweet red tomato sauce comes from the garden! Pick the vegetable it is made from!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_tomato', '红番茄', 'Red Tomato'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_carrot', '胡萝卜', 'Carrot'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_broccoli', '西兰花', 'Broccoli'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_corn', '甜玉米', 'Sweet Corn'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_eggplant', '紫茄子', 'Eggplant'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_cucumber', '脆黄瓜', 'Cucumber'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_potato', '圆土豆', 'Potato'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_pumpkin', '大南瓜', 'Pumpkin'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_pea_pod', '青豌豆', 'Green Peas'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_white_radish', '白萝卜', 'White Radish'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_strawberry', '甜草莓', 'Strawberry'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_watermelon', '大西瓜', 'Watermelon'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_apple', '红苹果', 'Red Apple'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_banana', '黄香蕉', 'Banana'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_grapes', '紫葡萄', 'Grapes'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_orange', '甜橙子', 'Sweet Orange'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_pineapple', '金菠萝', 'Pineapple'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_kiwi', '猕猴桃', 'Kiwi Fruit'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_slice_watermelon', '红瓤西瓜', 'Watermelon Slice'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_slice_apple_star', '星星苹果心', 'Apple Core'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_slice_kiwi', '绿心猕猴桃', 'Sliced Kiwi'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_slice_orange', '多汁橙瓣', 'Orange Slice'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_grow_underground', '泥土地下', 'Underground Soil'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_grow_orchard_tree', '高高果树', 'Fruit Tree'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_grow_garden_vine', '田园藤架', 'Garden Vine'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_food_popcorn', '香脆爆米花', 'Popcorn'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_food_tomato_sauce', '酸甜番茄酱', 'Tomato Sauce'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_opt_food_fruit_juice', '鲜榨果汁', 'Fresh Juice'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'ext_garden_feast_intro', '欢迎来到田园丰收外置美食节！按一下确认键，拨开翠绿果叶采摘今日特选大水果吧！', "Welcome to the Garden Harvest Food Fest! Press OK to part the leaves and pick today's special fruit!"),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'ext_garden_feast_reveal', '好香甜呀！头戴绿叶小皇冠的金菠萝摘下来啦！再按确认键开启丰收美食挑战吧！', 'So sweet! Golden Pineapple wearing its leafy green crown is ready! Press OK to start!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_ext_feast_g1_prompt', '跟着小箭头，摘下头顶绿叶皇冠、身披金黄菱格花纹的金菠萝吧！', 'Follow the arrow and pick golden Pineapple wearing a spiky green leaf crown!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_ext_feast_q1_prompt', '红苹果横着切一刀，白白果肉正中间的苹果籽会排成小星星，快找出来吧！', 'Cut a red apple across the middle and its seeds make a star! Pick the star apple core!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_ext_feast_q2_prompt', '猕猴桃外皮棕毛茸茸，切开却是翠绿果肉围着一圈小黑籽，选出绿心猕猴桃吧！', 'Fuzzy brown outside and bright green with tiny black seeds inside — pick the sliced kiwi!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_ext_feast_q3_prompt', '红苹果长在树上、紫葡萄挂在藤架上，哪一颗圆土豆是藏在泥土地下长大的？', 'Apples grow on trees and grapes on vines — pick the round potato that grows underground!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_ext_feast_q4_prompt', '金黄玉米粒受热砰砰开花，会变成哪一桶电影院里香香脆脆的爆米花？', 'Warm up golden corn kernels until they pop into a red-striped bucket of crunchy popcorn!'),
    ('14. 蔬果岛田园百科剧场 (VEGGIE_GARDEN)', 'garden_ext_feast_q5_prompt', '丰收美食节压轴题！新鲜甜草莓榨一榨，会变成哪一杯酸甜好喝的鲜榨果汁？', 'Final harvest treat! Blend ripe sweet strawberries to make which cup of fresh fruit juice?'),

    # 15. 天气岛四季气象剧场 (WEATHER_SEASONS) (78 keys)
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_sky_intro', '欢迎来到奇妙气象台！软绵绵的白云后面藏着谁呢？按一下确认键，拨开云朵看看今天的天气吧！', "Welcome to Sky Weather Station! Press OK to part the fluffy clouds and see today's weather!"),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_sky_reveal', '哇，暖洋洋的大太阳笑眯眯出来啦，今天是大晴天！再按确认键认识晴雨风雪吧！', 'Yay! Warm smiling Sun is shining bright on a sunny day! Press OK to explore sky weather!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_season_intro', '一年有春夏秋冬四个美丽的季节！按一下确认键，推开云朵木窗迎接春暖花开吧！', 'A year has four wonderful seasons! Press OK to open the sky window and welcome spring!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_season_reveal', '粉粉桃花朵朵开，春天来啦！春夏秋冬轮流转，再按确认键一起探索四季变化吧！', 'Pink blossoms bloom in warm Spring! Press OK to explore Spring, Summer, Autumn, and Winter!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_outfit_intro', '出门前要先看天气穿衣服带装备哦！滴答滴答下雨啦，按一下确认键，撑开防雨小法宝吧！', 'Check the weather before heading outside! Raindrops are falling — press OK to open our rain gear!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_outfit_reveal', '啪嗒撑开小黄雨伞，下雨也不怕淋湿啦！再按确认键，看天气挑选合适的衣物装备吧！', 'Pop! Yellow Rain Umbrella keeps us dry! Press OK to dress right for every kind of weather!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_science_intro', '刚下完小雨，太阳公公出来啦！按一下确认键，看看阳光照在小水滴上会变出什么奇迹吧！', 'The rain just stopped and the sun came out! Press OK to see the magic sky bridge!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_science_reveal', '太美啦！雨后阳光照亮小水滴，变出了弯弯的七彩彩虹桥！再按确认键探索天气小科学吧！', 'Beautiful! Sunlight shining through raindrops makes a seven-color Rainbow! Press OK!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_play_intro', '每个季节都有最好玩的户外游戏！冬天下大雪啦，按一下确认键，滚出圆滚滚的可爱雪人吧！', 'Every season brings fun outdoor play! Snow is falling — press OK to build a cute snowman!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_play_reveal', '戴围巾插胡萝卜鼻子的雪人堆好啦！再按确认键，体验春夏秋冬最好玩的季节活动吧！', 'Cute Snowman with a carrot nose is ready! Press OK to match fun activities across the seasons!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_forecast_intro', '小小气象播报员准备就绪！按一下确认键，看看温度计红柱升得高高代表冷还是热吧！', 'Little Weather Forecaster on air! Press OK to read the red rising thermometer!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_forecast_reveal', '学会啦！温度计红柱升得高代表天气炎热，蓝柱降得低代表寒冷！再按确认键开始播报天气吧！', 'Got it! A high red thermometer means hot weather! Press OK to start forecasting!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_sky_g1_prompt', '跟着小箭头，找出光芒四射、暖洋洋的大太阳吧！', 'Follow the arrow and pick the bright smiling Sun on a sunny day!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_sky_q1_prompt', '天空滴答滴答落下蓝色小雨滴，快找出正在下雨的下雨云吧！', 'Blue raindrops are falling pitter-patter! Pick the rainy cloud!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_sky_q2_prompt', '天气好冷呀，从天空轻飘飘落下来的六角冰晶是哪朵白雪花？', 'Chilly winter air! Which crystal falling gently from the sky is the white snowflake?'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_sky_q3_prompt', '呼呼呼，把树叶吹得飘呀飘的是哪张呼呼大风天气卡？', 'Whoosh whoosh! Which weather card shows the breezy wind blowing green leaves?'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_sky_q4_prompt', '黑黑的乌云里亮起一道金黄色闪电，轰隆隆响的是哪朵闪电雷雨云？', 'Rumble boom! Which dark storm cloud flashes a bright yellow lightning bolt?'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_season_g1_prompt', '天气变暖和、粉红花朵盛开是春天！跟着小箭头选春暖花开吧！', 'Warm air and blooming pink flowers mean Spring! Follow the arrow to pick Spring Blossom!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_season_q1_prompt', '太阳火辣辣、知了叫不停，池塘里荷花盛开的是哪幅夏日荷塘？', 'Bright hot sun and pink lotus flowers on green pads — pick the Summer Pond!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_season_q2_prompt', '凉爽的秋风吹过，枫叶变成漂亮橙红色，快找出秋日红枫吧！', 'Cool autumn breeze turns maple leaves orange and red! Pick the Autumn Maple!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_season_q3_prompt', '北风呼呼吹，大雪盖在松树枝头白茫茫一片，快找出冬日雪松吧！', 'White snow covers the green pine tree in chilly winter! Pick Winter Snow!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_season_q4_prompt', '春夏秋冬轮流转，冬天冰雪融化以后，紧接着开满粉花的是哪个季节？', 'Seasons go round and round! Right after cold Winter melts away, pick blooming Spring!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_outfit_g1_prompt', '下雨天出门别淋湿啦，跟着小箭头，带上挡雨的小黄雨伞吧！', 'Raindrops are falling! Follow the arrow and bring the yellow rain umbrella!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_outfit_q1_prompt', '大晴天阳光好刺眼，戴上哪一顶宽边遮阳草帽最凉快防晒？', 'The summer sun is super bright! Pick the wide-brim straw sun hat for shade!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_outfit_q2_prompt', '外面飘着白雪花好冷呀，快给小手戴上哪只厚厚的保暖手套？', 'Brrr, snowflakes are falling! Pick the cozy red mittens to keep little hands warm!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_outfit_q3_prompt', '下雨路上有积水，穿上哪一双高筒防水雨靴就能安全走过去？', 'Splashy rain puddles everywhere! Pick the waterproof yellow rain boots!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_outfit_q4_prompt', '冬天北风冷飕飕，快选暖和的毛线帽围巾保护小耳朵和脖子吧！', 'Chilly winter wind! Pick the warm wool hat and scarf set!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_science_g1_prompt', '雨后空气里飘着小水珠，太阳一照就会折射出七彩彩虹！跟着小箭头选吧！', 'Sunlight shining through raindrops after a shower makes a colorful rainbow! Follow the arrow!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_science_q1_prompt', '海水被太阳晒暖变成水蒸气飘上高空，遇冷抱成一团，变成了哪朵软白云？', 'Warm sea water rises as vapor into the cool sky and gathers into a fluffy white cloud! Pick the cloud!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_science_q2_prompt', '气温降到零度以下好冷呀，液态的水结冰变硬，会变成哪块晶莹的结冰冰块？', 'When temperatures drop below freezing, liquid water freezes solid into which ice cube?'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_science_q3_prompt', '云朵里的小水珠越抱越多托不住啦，哗啦啦落回地面，哪一个是下雨云？', 'When tiny droplets in a cloud grow too heavy, they fall back to Earth as rain! Pick the rainy cloud!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_science_q4_prompt', '硬邦邦的冰块遇到暖洋洋的热量就会融化成水，天空中谁能把冰雪晒化呀？', 'Warmth melts ice back into liquid water! Who shines in the sky to warm and melt the snow?'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_play_g1_prompt', '雪地白茫茫，跟着小箭头，一起滚雪球堆一个胡萝卜鼻子的可爱雪人吧！', 'Fresh white winter snow! Follow the arrow to build a cute snowman with a carrot nose!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_play_q1_prompt', '春天草地绿油油、春风轻轻吹，最适合拉着长线把哪只彩色春风风筝放上天？', 'A gentle breeze blows across the green spring grass! Pick the colorful flying kite!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_play_q2_prompt', '秋天果树结满甜甜的苹果橙子和葡萄，快找出满满一筐的秋收果篮吧！', 'Autumn trees are full of ripe apples, oranges, and grapes! Find the autumn harvest basket!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_play_q3_prompt', '夏天太阳晒得好热呀，哪一根冰冰甜甜的清凉冰棒能帮我们降降温？', 'So warm on a sunny summer day! Pick the cool fruity popsicle treat!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_play_q4_prompt', '彩色风筝想飞上蓝天，要有风托着它才行，快选呼呼大风来帮忙吧！', 'A kite needs moving air to lift off! Pick the breezy windy sky to help it fly!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_forecast_g1_prompt', '天气越热温度计红柱升得越高！跟着小箭头选红色高温温度计吧！', 'Hot weather makes the red thermometer rise high! Follow the arrow to pick the hot thermometer!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_forecast_q1_prompt', '冬天下雪气温降得很低，哪一支蓝色液柱矮矮的低温温度计代表寒冷？', 'Snowy days have low freezing temperatures! Pick the cold blue thermometer!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_forecast_q2_prompt', '风吹过来会转动红色小箭头指示方向，哪一件是气象站的风向标？', 'Spinning on the roof to show which way the wind blows — pick the red arrow weather vane!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_forecast_q3_prompt', '遇到闪电雷雨天不能站在空地和大树下，快躲进哪座温暖的安全木屋里吧！', 'During a lightning storm, never stand under a tall tree! Pick the cozy safe house indoors!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_forecast_q4_prompt', '早上空气里飘着一层层白雾，远处的路看不清，快选白茫大雾提醒大家慢行吧！', 'Thick white mist floats low so cars must drive slowly! Pick the foggy mist weather card!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_sunny_sun', '大太阳', 'Sunny Sky'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_rainy_cloud', '下雨云', 'Rainy Cloud'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_snowflake', '白雪花', 'Snowflake'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_windy_breeze', '呼呼大风', 'Windy Sky'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_fluffy_cloud', '软白云', 'Cloudy Sky'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_thunder_cloud', '闪电雷雨', 'Thunderstorm'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_rainbow_bridge', '七彩彩虹', 'Rainbow'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_foggy_mist', '白茫大雾', 'Foggy Mist'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_spring_blossom', '春暖花开', 'Spring Blossom'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_summer_lotus', '夏日荷塘', 'Summer Pond'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_autumn_maple', '秋日红枫', 'Autumn Maple'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_winter_pine', '冬日雪松', 'Winter Snow'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_yellow_umbrella', '小黄雨伞', 'Rain Umbrella'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_rain_boots', '防水雨靴', 'Rain Boots'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_sun_straw_hat', '遮阳草帽', 'Sun Hat'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_sunglasses', '防晒墨镜', 'Sunglasses'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_winter_mittens', '保暖手套', 'Warm Mittens'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_wool_scarf_hat', '毛线帽围巾', 'Scarf & Hat'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_spring_kite', '春风风筝', 'Flying Kite'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_snowman', '胡萝卜雪人', 'Cute Snowman'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_harvest_basket', '秋收果篮', 'Autumn Harvest'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_summer_ice_pop', '清凉冰棒', 'Cool Popsicle'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_water_vapor_sea', '海水蒸发', 'Rising Vapor'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_ice_crystal', '结冰冰块', 'Ice Cube'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_thermometer_warm', '高温温度计', 'Hot Thermometer'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_thermometer_cold', '低温温度计', 'Cold Thermometer'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_wind_vane', '风向标', 'Weather Vane'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_opt_cozy_safe_house', '安全木屋', 'Safe Indoors'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'ext_weather_station_intro', '欢迎登上彩虹云端外置观象台！按一下确认键，拨开蓬松白云看看雨后天空的奇迹吧！', 'Welcome to the Rainbow Sky Observatory! Press OK to part the clouds after a rain shower!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'ext_weather_station_reveal', '太漂亮啦！阳光穿过小雨滴折射出弯弯的七彩彩虹！再按确认键开始云端气象挑战吧！', 'Gorgeous! Sunlight shining through raindrops painted a bright Rainbow! Press OK to begin!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_ext_station_g1_prompt', '刚下完雨太阳出来啦，跟着小箭头，找出天空中弯弯的七彩彩虹吧！', 'Sunlight shines right after rain! Follow the arrow to pick the seven-color rainbow!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_ext_station_q1_prompt', '呼呼大风吹过来，屋顶上哪一件带红箭头的气象仪器会转动指示风向？', 'Breezy wind spins a red arrow on the roof to show wind direction! Pick the weather vane!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_ext_station_q2_prompt', '遇到轰隆隆的闪电雷雨天，千万别在大树下躲雨，快选温暖坚固的安全木屋吧！', 'Rumble boom, lightning storm! Never hide under trees — pick the cozy safe house indoors!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_ext_station_q3_prompt', '冬天下雪好冻手呀，出门玩雪前，快给小手戴上哪双厚厚的红色保暖手套？', 'Snowflakes are chilly! Before building a snowman, pick the cozy red mittens for your hands!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_ext_station_q4_prompt', '春天桃花开了、微风轻轻吹，去草地上牵着细线把哪只春风风筝放上蓝天？', 'Pink spring blossoms and a gentle breeze! Pick the colorful flying kite for meadow fun!'),
    ('15. 天气岛四季气象剧场 (WEATHER_SEASONS)', 'weather_ext_station_q5_prompt', '观象台科学终极题！大海升起的水蒸气飘到高空遇冷凝聚，会变成哪朵软白云？', 'Final sky science quiz! Rising sea vapor cools high up in the sky to form which fluffy white cloud?'),
]


def clean_tts_text(text: str, is_en: bool, backend: str = "qwen3") -> str:
    """Normalize punctuation and math/symbol shorthands for natural TTS prosody."""
    t = (
        text.replace("——", "，")
        .replace("—", ", ")
        .replace("…", "，")
        .replace("「", "")
        .replace("」", "")
        .replace("【", "")
        .replace("】", "")
        .replace("·", "，")
    )
    if is_en:
        t = re.sub(r"(\d+)\s*×\s*(\d+)", r"\1 by \2", t)
        t = t.replace("&", " and ")
        t = t.replace("–", " to ")
        if backend == "qwen3":
            t = re.sub(r"\bO\s+K\b", "OK", t)
        else:
            t = re.sub(r"\bOK\b", "O K", t)
        t = re.sub(r"\s+", " ", t)
    else:
        t = re.sub(r"(\d+)\s*×\s*(\d+)", r"\1乘\2", t)
        t = t.replace("–", "到")
    return t.strip()


def slugify_json_path(rel_path: str) -> str:
    s = rel_path.replace(".json", "").replace("_manifest", "")
    s = s.replace("color_match/", "cm_").replace("color_match_", "cm_")
    s = s.replace("number_", "num_").replace("/", "_").replace("-", "_")
    s = re.sub(r"[^a-z0-9_]", "_", s.lower())
    s = re.sub(r"_+", "_", s).strip("_")
    return s


def sync_json_assets_and_collect_lines(assets_dir: Path, existing_by_pair: dict, write_back: bool = True) -> list:
    """
    Ensure every fruit item in JSON assets has `audioKey: item_<id>`, every chapter title
    has a pre-generated raw audio entry, and every question in color_match & number_*_manifest
    JSON assets has a deterministic `promptAudioKey`.
    """
    added_lines = []
    pair_to_key = dict(existing_by_pair)
    used_keys = set(existing_by_pair.values())

    for jf in sorted(assets_dir.rglob("*.json")):
        if "voice_packs" in jf.name:
            continue
        rel = jf.relative_to(assets_dir).as_posix()
        data = json.loads(jf.read_text(encoding="utf-8"))
        changed = False

        for item in data.get("items", []):
            item_id = item.get("id", "")
            expected_key = f"item_{item_id}"
            if item_id and item.get("audioKey") != expected_key:
                item["audioKey"] = expected_key
                changed = True

        slug = slugify_json_path(rel)
        is_number_pack = rel.startswith("number_")
        cat = (
            "6. 小羊数数、刺猬取物与数量守恒 (COUNT_STOP)"
            if is_number_pack
            else "3. 果园采摘与魔法混色锅 (COLOR_LAB)"
        )

        # Also collect chapter titles so chapter-start announcements hit 0ms res/raw
        for ch_idx, ch in enumerate(data.get("chapters", []), start=1):
            if isinstance(ch, dict) and isinstance(ch.get("title"), dict):
                t_obj = ch["title"]
                zh_t = (t_obj.get("zh") or "").strip()
                en_t = (t_obj.get("en") or "").strip()
                if zh_t and en_t and (zh_t, en_t) not in pair_to_key:
                    ch_tag = re.sub(r"[^a-z0-9_]", "_", str(ch.get("id") or f"c{ch_idx}").lower())
                    cand = re.sub(r"_+", "_", f"{slug}_ch_{ch_tag}_title").strip("_")
                    idx_s = 2
                    base_c = cand
                    while cand in used_keys:
                        cand = f"{base_c}_{idx_s}"
                        idx_s += 1
                    used_keys.add(cand)
                    pair_to_key[(zh_t, en_t)] = cand
                    added_lines.append((cat, cand, zh_t, en_t))

        q_groups = []
        if "questions" in data and isinstance(data["questions"], list):
            q_groups.append(("", data["questions"]))
        for ch_idx, ch in enumerate(data.get("chapters", []), start=1):
            if isinstance(ch, dict) and isinstance(ch.get("questions"), list):
                ch_tag = ch.get("id") or f"c{ch_idx}"
                q_groups.append((f"{ch_tag}_", ch["questions"]))

        for ch_prefix, q_list in q_groups:
            for q in q_list:
                sp = q.get("spokenPrompt") or q.get("promptText")
                if not isinstance(sp, dict):
                    if is_number_pack and q.get("promptAudioKey") != "number_default_quiz_prompt":
                        q["promptAudioKey"] = "number_default_quiz_prompt"
                        changed = True
                    continue
                zh_raw = (sp.get("zh") or "").strip()
                en_raw = (sp.get("en") or "").strip()
                if not zh_raw or not en_raw:
                    continue

                preset_key = (q.get("promptAudioKey") or "").strip()
                pair = (zh_raw, en_raw)

                if preset_key and VALID_RAW_KEY_RE.match(preset_key):
                    key = preset_key
                    if key not in used_keys:
                        used_keys.add(key)
                        pair_to_key[pair] = key
                        added_lines.append((cat, key, zh_raw, en_raw))
                elif pair in pair_to_key:
                    key = pair_to_key[pair]
                else:
                    qid = q.get("id", 0)
                    candidate = f"{slug}_{ch_prefix}q{qid}".lower()
                    candidate = re.sub(r"_+", "_", candidate)
                    idx_suffix = 2
                    base_cand = candidate
                    while candidate in used_keys:
                        candidate = f"{base_cand}_{idx_suffix}"
                        idx_suffix += 1
                    key = candidate
                    used_keys.add(key)
                    pair_to_key[pair] = key
                    added_lines.append((cat, key, zh_raw, en_raw))

                if q.get("promptAudioKey") != key:
                    q["promptAudioKey"] = key
                    changed = True

        if changed and write_back:
            jf.write_text(
                json.dumps(data, ensure_ascii=False, indent=2) + "\n",
                encoding="utf-8",
            )

    return added_lines


def samples_to_mp3_bytes(samples, sample_rate: int) -> bytes:
    import lameenc

    if not samples:
        raise RuntimeError("Empty audio samples produced by TTS")
    peak = max(abs(x) for x in samples) or 1.0
    target_peak = 0.86
    gain = min(target_peak / peak, 3.0)

    tail = int(sample_rate * 0.065)
    pcm = bytearray((len(samples) + tail) * 2)
    idx = 0
    for s in samples:
        v = int(max(-1.0, min(1.0, s * gain)) * 32767.0)
        pcm[idx : idx + 2] = int(v).to_bytes(2, byteorder="little", signed=True)
        idx += 2

    enc = lameenc.Encoder()
    enc.set_bit_rate(48)
    enc.set_in_sample_rate(sample_rate)
    enc.set_channels(1)
    enc.set_quality(2)
    return bytes(enc.encode(bytes(pcm)) + enc.flush())


_WORKER_STATE = {}


def _init_worker(backend: str, kokoro_dir: str, zh_dir: str, en_dir: str, num_threads: int):
    import sherpa_onnx

    global _WORKER_STATE
    if backend == "kokoro":
        d = kokoro_dir
        cfg = sherpa_onnx.OfflineTtsConfig(
            model=sherpa_onnx.OfflineTtsModelConfig(
                kokoro=sherpa_onnx.OfflineTtsKokoroModelConfig(
                    model=f"{d}/model.onnx",
                    voices=f"{d}/voices.bin",
                    tokens=f"{d}/tokens.txt",
                    data_dir=f"{d}/espeak-ng-data",
                    dict_dir=f"{d}/dict",
                    lexicon=f"{d}/lexicon-us-en.txt,{d}/lexicon-zh.txt",
                    length_scale=1.05,
                ),
                num_threads=num_threads,
                debug=False,
                provider="cpu",
            ),
            rule_fsts=f"{d}/phone-zh.fst,{d}/date-zh.fst,{d}/number-zh.fst",
            max_num_sentences=1,
        )
        _WORKER_STATE["tts"] = sherpa_onnx.OfflineTts(cfg)
        _WORKER_STATE["backend"] = "kokoro"
    else:
        def _mk_vits(mdir: str):
            vits = sherpa_onnx.OfflineTtsVitsModelConfig(
                model=f"{mdir}/model.onnx",
                tokens=f"{mdir}/tokens.txt",
                data_dir=f"{mdir}/espeak-ng-data",
                length_scale=1.08,
            )
            return sherpa_onnx.OfflineTts(
                sherpa_onnx.OfflineTtsConfig(
                    model=sherpa_onnx.OfflineTtsModelConfig(vits=vits, num_threads=num_threads),
                    max_num_sentences=1,
                )
            )
        _WORKER_STATE["zh_tts"] = _mk_vits(zh_dir)
        _WORKER_STATE["en_tts"] = _mk_vits(en_dir)
        _WORKER_STATE["backend"] = "piper"


def _synthesize_one(task):
    key, zh_clean, en_clean, out_dir_str, digest, zh_sid, en_sid = task
    out_dir = Path(out_dir_str)
    zh_path = out_dir / f"zh_{key}.mp3"
    en_path = out_dir / f"en_{key}.mp3"

    if _WORKER_STATE["backend"] == "kokoro":
        tts = _WORKER_STATE["tts"]
        zh_audio = tts.generate(zh_clean, sid=zh_sid, speed=0.96)
        en_audio = tts.generate(en_clean, sid=en_sid, speed=0.96)
    else:
        zh_audio = _WORKER_STATE["zh_tts"].generate(zh_clean, sid=0, speed=0.92)
        en_audio = _WORKER_STATE["en_tts"].generate(en_clean, sid=0, speed=0.92)

    zh_mp3 = samples_to_mp3_bytes(zh_audio.samples, zh_audio.sample_rate)
    en_mp3 = samples_to_mp3_bytes(en_audio.samples, en_audio.sample_rate)
    zh_path.write_bytes(zh_mp3)
    en_path.write_bytes(en_mp3)
    return key, digest, len(zh_mp3) + len(en_mp3)


def discover_default_en_dir() -> Path:
    candidates = [Path("/tmp/tvgame-tts-en-pack")] + [
        Path(p) for p in glob.glob("/var/folders/*/*/*/tvgame-tts-en-pack")
    ]
    for c in candidates:
        if (c / "model.onnx").is_file():
            return c
    return Path("/tmp/tvgame-tts-en-pack")


def resolve_binary(name: str, preferred_dir: Path) -> str:
    cand = preferred_dir / name
    if cand.is_file() and os.access(cand, os.X_OK):
        return str(cand)
    found = shutil.which(name)
    if found:
        return found
    raise FileNotFoundError(f"Required binary '{name}' not found in {preferred_dir} or PATH.")


def discover_qwen3_gguf_pair(repo_root: Path, explicit_model: Path = None, explicit_mmproj: Path = None):
    env_m = os.environ.get("QWEN3_TTS_MODEL", "").strip()
    env_mm = os.environ.get("QWEN3_TTS_MMPROJ", "").strip()
    if explicit_model and explicit_mmproj and explicit_model.is_file() and explicit_mmproj.is_file():
        return explicit_model, explicit_mmproj
    if env_m and env_mm and Path(env_m).is_file() and Path(env_mm).is_file():
        return Path(env_m), Path(env_mm)

    home = Path.home()
    search_roots = [
        repo_root / ".models",
        Path("/tmp/llama_cache"),
        home / "Library/Caches/llama.cpp",
        home / ".cache/llama.cpp",
        home / ".cache/huggingface/hub",
    ]
    for root in search_roots:
        if not root.is_dir():
            continue
        models = sorted(
            [p for p in root.rglob("*Qwen3-TTS-12Hz-1.7B*Q8_0*.gguf") if "mmproj" not in p.name.lower()]
            or [p for p in root.rglob("*Qwen3-TTS-12Hz-1.7B*.gguf") if "mmproj" not in p.name.lower()]
        )
        mmprojs = sorted(
            [p for p in root.rglob("*mmproj*Qwen3-TTS-12Hz-1.7B*Q8_0*.gguf")]
            or [p for p in root.rglob("*mmproj*Qwen3-TTS-12Hz-1.7B*.gguf")]
        )
        if models and mmprojs:
            return models[-1], mmprojs[-1]
    return None, None


def detect_qwen3_device_flags(llama_tts_bin: str, force_cpu: bool = False) -> tuple:
    """Auto-select Metal GPU in macOS Terminal, or Apple Accelerate BLAS / CPU inside a restricted sandbox."""
    if not force_cpu:
        try:
            out = subprocess.run(
                [llama_tts_bin, "--list-devices"],
                capture_output=True,
                text=True,
                timeout=8,
            )
            devs = (out.stdout or "") + "\n" + (out.stderr or "")
            if "MTL0" in devs or "Metal" in devs:
                return "metal", ["-ngl", "99"]
            if "BLAS:" in devs:
                return "blas", [
                    "-fit", "off",
                    "-dev", "BLAS",
                    "-mmdev", "BLAS",
                    "-ngl", "99",
                    "--poll", "0",
                    "--poll-batch", "0",
                ]
        except Exception:
            pass
    return "cpu", [
        "-fit", "off",
        "-dev", "none",
        "-mmdev", "none",
        "-ngl", "0",
        "--no-mmproj-offload",
        "--poll", "0",
        "--poll-batch", "0",
    ]


def can_bind_unix_socket() -> bool:
    sock_path = f"/tmp/tvgame_qwen3_probe_{os.getpid()}.sock"
    try:
        if os.path.exists(sock_path):
            os.unlink(sock_path)
        s = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
        try:
            s.bind(sock_path)
            return True
        finally:
            s.close()
            if os.path.exists(sock_path):
                os.unlink(sock_path)
    except OSError:
        return False


def _decode_chunked_body(raw_body: bytes) -> bytes:
    out = bytearray()
    pos = 0
    n = len(raw_body)
    while pos < n:
        line_end = raw_body.find(b"\r\n", pos)
        if line_end < 0:
            break
        size_str = raw_body[pos:line_end].split(b";", 1)[0].strip()
        if not size_str:
            break
        chunk_len = int(size_str, 16)
        pos = line_end + 2
        if chunk_len == 0:
            break
        out.extend(raw_body[pos : pos + chunk_len])
        pos += chunk_len + 2
    return bytes(out)


def _unix_socket_post(sock_path: str, path: str, payload_bytes: bytes, timeout_sec: float = 90.0) -> tuple:
    s = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
    s.settimeout(timeout_sec)
    try:
        s.connect(sock_path)
        req = (
            f"POST {path} HTTP/1.1\r\n"
            "Host: unix\r\n"
            "Content-Type: application/json\r\n"
            f"Content-Length: {len(payload_bytes)}\r\n"
            "Connection: close\r\n\r\n"
        ).encode("ascii") + payload_bytes
        s.sendall(req)
        chunks = []
        while True:
            buf = s.recv(65536)
            if not buf:
                break
            chunks.append(buf)
    finally:
        s.close()

    resp = b"".join(chunks)
    sep = resp.find(b"\r\n\r\n")
    if sep < 0:
        raise RuntimeError("Malformed response from llama-server unix socket")
    header_bytes = resp[:sep]
    body = resp[sep + 4 :]
    header_lines = header_bytes.decode("latin-1", errors="replace").split("\r\n")
    status_parts = header_lines[0].split()
    status_code = int(status_parts[1]) if len(status_parts) >= 2 and status_parts[1].isdigit() else 0
    lower_headers = "\n".join(header_lines[1:]).lower()
    if "transfer-encoding: chunked" in lower_headers:
        body = _decode_chunked_body(body)
    return status_code, body


def transcode_audio_to_mp3(ffmpeg_bin: str, src_audio: Path, dst_mp3: Path) -> bytes:
    tmp_mp3 = dst_mp3.with_suffix(f".tmp.{os.getpid()}.{threading.get_ident()}.mp3")
    try:
        cmd = [
            ffmpeg_bin,
            "-nostdin",
            "-y",
            "-loglevel", "error",
            "-i", str(src_audio),
            "-af", "loudnorm=I=-16:TP=-1.5:LRA=11,apad=pad_dur=0.07",
            "-ac", "1",
            "-ar", "24000",
            "-c:a", "libmp3lame",
            "-b:a", "48k",
            str(tmp_mp3),
        ]
        r = subprocess.run(cmd, capture_output=True)
        if r.returncode != 0 or not tmp_mp3.is_file() or tmp_mp3.stat().st_size < 250:
            fallback_cmd = [
                ffmpeg_bin,
                "-nostdin",
                "-y",
                "-loglevel", "error",
                "-i", str(src_audio),
                "-af", "apad=pad_dur=0.07",
                "-ac", "1",
                "-ar", "24000",
                "-c:a", "libmp3lame",
                "-b:a", "48k",
                str(tmp_mp3),
            ]
            r2 = subprocess.run(fallback_cmd, capture_output=True)
            if r2.returncode != 0 or not tmp_mp3.is_file() or tmp_mp3.stat().st_size < 250:
                raise RuntimeError(f"ffmpeg failed for {src_audio}: {r.stderr.decode(errors='replace')}")
        mp3_bytes = tmp_mp3.read_bytes()
        dst_mp3.parent.mkdir(parents=True, exist_ok=True)
        os.replace(tmp_mp3, dst_mp3)
        return mp3_bytes
    finally:
        if tmp_mp3.exists():
            tmp_mp3.unlink(missing_ok=True)


def expected_wav_bounds(text: str, lang: str) -> tuple:
    # 24 kHz 16-bit mono PCM WAV = 48,000 bytes/sec (+ 44-byte header)
    min_bytes = 9600  # >= 0.20s
    if lang == "zh":
        max_sec = max(5.2, len(text) * 0.58 + 3.2)
    else:
        max_sec = max(5.2, len(text) * 0.19 + 3.2)
    return min_bytes, int(max_sec * 48000) + 1024


class Qwen3LlamaPool:
    """High-throughput Qwen3-TTS pool supporting persistent Unix-socket llama-server workers & llama-tts fallback."""

    def __init__(
        self,
        llama_server_bin: str,
        llama_tts_bin: str,
        ffmpeg_bin: str,
        model_path: Path,
        mmproj_path: Path,
        hf_repo: str,
        speaker_ref: Path,
        workers: int,
        force_cpu: bool = False,
    ):
        self.llama_server_bin = llama_server_bin
        self.llama_tts_bin = llama_tts_bin
        self.ffmpeg_bin = ffmpeg_bin
        self.model_path = model_path
        self.mmproj_path = mmproj_path
        self.hf_repo = hf_repo
        self.speaker_ref = speaker_ref
        self.speaker_b64 = base64.b64encode(speaker_ref.read_bytes()).decode("ascii")

        self.accel_mode, self.device_flags = detect_qwen3_device_flags(llama_tts_bin, force_cpu=force_cpu)
        cpu_total = os.cpu_count() or 8
        if self.accel_mode == "metal":
            self.workers = max(1, min(workers, 2))
            self.threads_per_worker = max(2, min(6, cpu_total // self.workers))
        else:
            self.workers = max(1, workers)
            self.threads_per_worker = max(2, cpu_total // self.workers)

        self.env = dict(os.environ)
        if self.accel_mode == "blas":
            self.env["VECLIB_MAXIMUM_THREADS"] = str(self.threads_per_worker)

        self.model_args = (
            ["-m", str(model_path), "-mm", str(mmproj_path)]
            if (model_path and mmproj_path)
            else ["-hf", hf_repo]
        )
        self.use_unix_servers = bool(llama_server_bin) and can_bind_unix_socket()
        self.server_procs = []
        self.sock_paths = []
        self.worker_locks = []

    def start(self):
        if not self.use_unix_servers:
            print(
                f"[Qwen3-TTS] Mode=llama-tts parallel pool | accel={self.accel_mode} | "
                f"workers={self.workers} x threads={self.threads_per_worker}",
                flush=True,
            )
            return

        print(
            f"[Qwen3-TTS] Starting {self.workers} persistent llama-server Unix-socket workers "
            f"(accel={self.accel_mode}, threads={self.threads_per_worker})...",
            flush=True,
        )
        pid = os.getpid()
        try:
            for idx in range(self.workers):
                sock_path = f"/tmp/tvgame_qwen3_w{idx}_{pid}.sock"
                if os.path.exists(sock_path):
                    os.unlink(sock_path)
                cmd = [
                    self.llama_server_bin,
                    *self.model_args,
                    *self.device_flags,
                    "--no-warmup",
                    "-t", str(self.threads_per_worker),
                    "-tb", str(self.threads_per_worker),
                    "-c", "2048",
                    "--host", sock_path,
                ]
                p = subprocess.Popen(
                    cmd,
                    stdout=subprocess.DEVNULL,
                    stderr=subprocess.DEVNULL,
                    env=self.env,
                )
                self.server_procs.append(p)
                self.sock_paths.append(sock_path)
                self.worker_locks.append(threading.Lock())

            deadline = time.time() + 45.0
            for idx, sock_path in enumerate(self.sock_paths):
                ready = False
                while time.time() < deadline:
                    if self.server_procs[idx].poll() is not None:
                        break
                    if os.path.exists(sock_path):
                        ready = True
                        break
                    time.sleep(0.15)
                if not ready:
                    raise RuntimeError(f"llama-server worker {idx} did not bind {sock_path}")
        except Exception as exc:
            print(f"[Qwen3-TTS] Unix-socket server init fallback to llama-tts ({exc})", flush=True)
            self.stop()
            self.use_unix_servers = False

    def stop(self):
        for p in self.server_procs:
            try:
                if p.poll() is None:
                    p.terminate()
                    p.wait(timeout=4)
            except Exception:
                try:
                    p.kill()
                except Exception:
                    pass
        for sp in self.sock_paths:
            try:
                if os.path.exists(sp):
                    os.unlink(sp)
            except Exception:
                pass
        self.server_procs.clear()
        self.sock_paths.clear()
        self.worker_locks.clear()

    def _synth_via_unix_server(self, slot_idx: int, text: str, lang: str, temp: float, wav_out: Path) -> bool:
        payload = json.dumps(
            {
                "input": text,
                "lang": lang,
                "speaker_ref_b64": self.speaker_b64,
                "temperature": temp,
                "top_k": 50,
            },
            ensure_ascii=False,
        ).encode("utf-8")
        with self.worker_locks[slot_idx]:
            code, body = _unix_socket_post(self.sock_paths[slot_idx], "/tts", payload, timeout_sec=120.0)
        if code == 200 and body[:4] == b"RIFF":
            wav_out.write_bytes(body)
            return True
        return False

    def _synth_via_cli(self, text: str, lang: str, max_tokens: int, temp: float, wav_out: Path) -> bool:
        cmd = [
            self.llama_tts_bin,
            *self.model_args,
            *self.device_flags,
            "-t", str(self.threads_per_worker),
            "-tb", str(self.threads_per_worker),
            "-c", "512",
            "-n", str(max_tokens),
            "--temp", f"{temp:.2f}",
            "--top-k", "50",
            "--tts-lang", lang,
            "--tts-speaker-file", str(self.speaker_ref),
            "-p", text,
            "-o", str(wav_out),
        ]
        r = subprocess.run(cmd, capture_output=True, env=self.env, timeout=600)
        if r.returncode != 0 and self.accel_mode == "metal":
            err_txt = (r.stderr or b"").decode("utf-8", errors="replace")
            if "command queue" in err_txt or "ggml_metal" in err_txt:
                self.accel_mode, self.device_flags = detect_qwen3_device_flags(self.llama_tts_bin, force_cpu=True)
                return self._synth_via_cli(text, lang, max_tokens, temp, wav_out)
        return r.returncode == 0 and wav_out.is_file() and wav_out.stat().st_size > 2000

    def synthesize_to_mp3(self, slot_idx: int, lang: str, clean_text: str, dst_mp3: Path) -> bytes:
        min_b, max_b = expected_wav_bounds(clean_text, lang)
        max_tokens = max(72, min(320, len(clean_text) * 10 + 56))
        temps = [0.82, 0.72, 0.62]

        with tempfile.TemporaryDirectory(prefix="qwen3_utt_") as tmpd:
            wav_path = Path(tmpd) / "utt.wav"
            for attempt, temp in enumerate(temps):
                prompt_text = clean_text
                if attempt > 0 and len(prompt_text) <= 2 and prompt_text[-1] not in "。！？.!?":
                    prompt_text = prompt_text + ("。" if lang == "zh" else ".")
                ok = False
                if self.use_unix_servers and slot_idx < len(self.sock_paths):
                    try:
                        ok = self._synth_via_unix_server(slot_idx, prompt_text, lang, temp, wav_path)
                    except Exception:
                        ok = False
                if not ok:
                    ok = self._synth_via_cli(prompt_text, lang, max_tokens, temp, wav_path)
                if ok and wav_path.is_file():
                    sz = wav_path.stat().st_size
                    if min_b <= sz <= max_b or attempt == len(temps) - 1:
                        return transcode_audio_to_mp3(self.ffmpeg_bin, wav_path, dst_mp3)
            raise RuntimeError(f"Failed to synthesize [{lang}] {clean_text!r} after {len(temps)} attempts")


def kt_escape(s: str) -> str:
    return s.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$")


def write_voice_raw_resources_kt(kt_path: Path, all_lines: list) -> None:
    lines = [
        "package com.example.tvgame.audio",
        "",
        "import com.example.tvgame.R",
        "",
        "/**",
        " * Auto-generated static [R.raw] registry for all bundled Qwen3-TTS-12Hz-1.7B (Serena 苏瑶)",
        " * storybook narration cues (`zh_*` and `en_*`) across Home, all 9 Island Hubs, level card titles,",
        " * Family Profiles, all 15 Interactive Theater Engines, options, numbers, JSON packs,",
        " * and the Treasure Chest, plus language-independent instrument samples.",
        " *",
        " * Keeping static [R.raw] references prevents Android resource shrinking (`isShrinkResources = true`)",
        " * from stripping audio files looked up dynamically by `<lang>_<rawKey>`.",
        " */",
        "object VoiceRawResources {",
        "    private val ids: Map<String, Int> = buildMap(",
        f"        capacity = {len(all_lines) * 2 + 8}",
        "    ) {",
    ]
    for _, key, _, _ in all_lines:
        lines.append(f'        put("zh_{key}", R.raw.zh_{key})')
        lines.append(f'        put("en_{key}", R.raw.en_{key})')
    lines.extend(
        [
            '        put("instrument_drum", R.raw.instrument_drum)',
            '        put("instrument_piano", R.raw.instrument_piano)',
            '        put("instrument_bell", R.raw.instrument_bell)',
            "    }",
            "",
            "    private val exactZhTextToKey: Map<String, String> = buildMap {",
        ]
    )
    seen_zh = set()
    for _, key, zh_text, _ in all_lines:
        if zh_text not in seen_zh:
            seen_zh.add(zh_text)
            lines.append(f'        put("{kt_escape(zh_text)}", "{key}")')
    lines.extend(
        [
            "    }",
            "",
            "    private val exactEnTextToKey: Map<String, String> = buildMap {",
        ]
    )
    seen_en = set()
    for _, key, _, en_text in all_lines:
        if en_text not in seen_en:
            seen_en.add(en_text)
            lines.append(f'        put("{kt_escape(en_text)}", "{key}")')
    lines.extend(
        [
            "    }",
            "",
            "    fun id(resourceName: String): Int = ids[resourceName] ?: 0",
            "",
            "    fun rawKeyForText(langCode: String, text: String): String? {",
            "        val trimmed = text.trim()",
            "        if (trimmed.isEmpty()) return null",
            "        return when (langCode) {",
            '            "zh" -> exactZhTextToKey[trimmed]',
            '            "en" -> exactEnTextToKey[trimmed]',
            "            else -> null",
            "        }",
            "    }",
            "",
            "    fun allNames(): Set<String> = ids.keys",
            "}",
            "",
        ]
    )
    kt_path.write_text("\n".join(lines), encoding="utf-8")


def write_engine_voice_doc(doc_path: Path, all_lines: list, total_bytes: int, backend: str) -> None:
    by_cat = {}
    for cat, key, zh, en in all_lines:
        by_cat.setdefault(cat, []).append((key, zh, en))

    if backend == "qwen3":
        model_desc = (
            "开源 **Qwen3-TTS-12Hz-1.7B (`ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0`, Apache-2.0)** "
            "多语言大模型语音合成（本机 `llama.cpp` 离线推理，**苏瑶 `Serena`** 温柔姐姐参考音色 "
            "`scripts/voices/serena_suyao_ref.wav`，24 kHz 采样率，`-16 LUFS` 响度均衡，48 kbps 单声道 MP3 + 70 ms 防截断尾静音）"
        )
    elif backend == "kokoro":
        model_desc = (
            "开源 **Kokoro-82M v1.1 (`kokoro-multi-lang-v1_1`, Apache-2.0)** 多语自然韵律模型"
            "（中文温柔女声 `zf_001` + 英文绘本女声 `af_sol`，24 kHz 采样率，48 kbps 单声道 MP3 + 65 ms 防截断尾静音）"
        )
    else:
        model_desc = "Piper VITS ONNX 离线神经网络模型（中文 `zh_CN-huayan-medium` + 英文 `en_US-lessac-medium`）"

    md = [
        "# 十五大交互剧场引擎、九岛选关与百宝箱全量预生成语音脚本表 (`res/raw/`)",
        "",
        f"- **双语预生成语音条数**：`{len(all_lines)}` 组双语词条（共 `{len(all_lines) * 2}` 个 MP3 文件，`zh_*.mp3` + `en_*.mp3`，总计约 `{total_bytes / (1024 * 1024):.2f} MB`）",
        f"- **合成模型**：{model_desc}",
        "- **播放链路**：覆盖首页剧场、九大岛屿选关、197+ 关卡卡片标题、家庭档案、过场桥接、百宝箱与十五大交互引擎全量题库，全部绑定 `audioManager.speakByKey(..., rawKey)` 并静态注册至 `VoiceRawResources.kt`，通过 `KidsAudioManager` 内置 `MediaPlayer`（`openRawResourceFd`）实现 **零长句截断、零缓存溢出、零系统机械 TTS 泄漏**。",
        "- **一键重生成命令**：`./scripts/generate_voice_raw.sh`（底层调用 `scripts/generate_piper_voice_raw.py --backend qwen3`）",
        "",
        "## 分模块统计总览",
        "",
        "| 模块 / 引擎分类 | 双语 Key 数量 | 生成 MP3 文件数 |",
        "| :--- | :---: | :---: |",
    ]
    for cat, items in by_cat.items():
        md.append(f"| {cat} | {len(items)} | {len(items) * 2} |")
    md.append(f"| **合计** | **{len(all_lines)}** | **{len(all_lines) * 2}** |")
    md.append("")

    for cat, items in by_cat.items():
        md.append(f"## {cat}")
        md.append("")
        md.append("| `rawKey` | 中文语音 (`zh_<rawKey>.mp3`) | 英文语音 (`en_<rawKey>.mp3`) |")
        md.append("| :--- | :--- | :--- |")
        for key, zh, en in items:
            md.append(f"| `{key}` | {zh} | {en} |")
        md.append("")

    doc_path.parent.mkdir(parents=True, exist_ok=True)
    doc_path.write_text("\n".join(md), encoding="utf-8")


def run_qwen3_pipeline(args, repo_root: Path, all_lines: list, cache: dict, cache_file: Path, voice_sig: str) -> tuple:
    ffmpeg_bin = resolve_binary("ffmpeg", args.llama_bin_dir)
    llama_tts_bin = resolve_binary("llama-tts", args.llama_bin_dir)
    try:
        llama_server_bin = resolve_binary("llama-server", args.llama_bin_dir)
    except FileNotFoundError:
        llama_server_bin = ""

    if not args.speaker_ref.is_file():
        raise FileNotFoundError(f"Missing Serena speaker reference WAV: {args.speaker_ref}")

    model_path, mmproj_path = discover_qwen3_gguf_pair(
        repo_root,
        args.qwen3_model,
        args.qwen3_mmproj,
    )
    if model_path and mmproj_path:
        print(f"[Qwen3-TTS] Using cached GGUF: {model_path.name} + {mmproj_path.name}", flush=True)
    else:
        print(f"[Qwen3-TTS] Local GGUF not found; llama.cpp will fetch -hf {args.qwen3_hf_repo}", flush=True)

    utt_cache_dir = repo_root / ".models/qwen3_serena_utt_cache"
    utt_cache_dir.mkdir(parents=True, exist_ok=True)
    legacy_tmp_cache = Path("/tmp/tvgame_qwen3_serena_utt_cache")
    if legacy_tmp_cache.is_dir():
        for mp3_f in legacy_tmp_cache.glob("*.mp3"):
            dst_f = utt_cache_dir / mp3_f.name
            if not dst_f.is_file() and mp3_f.stat().st_size > 250:
                shutil.copy2(mp3_f, dst_f)
    sig_tag = hashlib.sha256(voice_sig.encode("utf-8")).hexdigest()[:10]

    def utt_cache_path(lang: str, clean_text: str) -> Path:
        h = hashlib.sha256(f"{voice_sig}||{lang}||{clean_text}".encode("utf-8")).hexdigest()[:20]
        return utt_cache_dir / f"{sig_tag}_{lang}_{h}.mp3"

    # Pre-seed utterance cache from verified Serena preview samples if present
    preview_dir = repo_root / "qwen3_voice_samples/serena_suyao"
    key_to_texts = {k: (z, e) for _, k, z, e in all_lines}
    if preview_dir.is_dir() and not args.force:
        for sample_key in ("home_welcome", "color_hub_welcome", "stall_78_intro"):
            if sample_key not in key_to_texts:
                continue
            zt, et = key_to_texts[sample_key]
            for lang, raw_t in (("zh", zt), ("en", et)):
                src_sample = preview_dir / f"{lang}_{sample_key}.mp3"
                cp = utt_cache_path(lang, clean_tts_text(raw_t, is_en=(lang == "en"), backend="qwen3"))
                if src_sample.is_file() and src_sample.stat().st_size > 500 and not cp.is_file():
                    transcode_audio_to_mp3(ffmpeg_bin, src_sample, cp)

    # Map unique (lang, clean_text) -> list of destination res/raw/<lang>_<key>.mp3 paths
    utt_targets = {}  # (lang, clean_text) -> [Path, ...]
    key_digests = {}  # key -> (digest, zh_path, en_path)
    reused_keys = 0
    only_keys_set = {
        k.strip() for k in getattr(args, "only_keys", "").split(",") if k.strip()
    }

    for _, key, zh_text, en_text in all_lines:
        zh_clean = clean_tts_text(zh_text, is_en=False, backend="qwen3")
        en_clean = clean_tts_text(en_text, is_en=True, backend="qwen3")
        digest = hashlib.sha256(f"{voice_sig}||{zh_clean}||{en_clean}".encode("utf-8")).hexdigest()[:16]
        zh_path = args.out_dir / f"zh_{key}.mp3"
        en_path = args.out_dir / f"en_{key}.mp3"
        key_digests[key] = (digest, zh_path, en_path)

        has_valid_mp3s = (
            zh_path.is_file()
            and en_path.is_file()
            and zh_path.stat().st_size > 250
            and en_path.stat().st_size > 250
        )
        if only_keys_set and key not in only_keys_set and has_valid_mp3s:
            reused_keys += 1
            continue

        if (
            not args.force
            and cache.get(key) == digest
            and has_valid_mp3s
        ):
            reused_keys += 1
            continue

        utt_targets.setdefault(("zh", zh_clean), []).append((key, zh_path))
        utt_targets.setdefault(("en", en_clean), []).append((key, en_path))

    # Immediately satisfy any utterances already present in utt_cache_dir
    pending_utts = []
    cache_hits_utt = 0
    for (lang, clean_text), targets in utt_targets.items():
        cp = utt_cache_path(lang, clean_text)
        if not args.force and cp.is_file() and cp.stat().st_size > 250:
            data = cp.read_bytes()
            for _, dst in targets:
                tmp_dst = dst.with_suffix(".tmp.copy.mp3")
                tmp_dst.write_bytes(data)
                os.replace(tmp_dst, dst)
            cache_hits_utt += 1
        else:
            pending_utts.append((lang, clean_text, cp, targets))

    print(
        f"Total bilingual cues: {len(all_lines)} ({len(all_lines) * 2} MP3s) | "
        f"reused_keys={reused_keys} | utt_cache_hits={cache_hits_utt} | "
        f"unique_utterances_to_synthesize={len(pending_utts)} | backend={voice_sig}",
        flush=True,
    )

    if args.sync_registry_only:
        total_bytes = 0
        for _, key, _, _ in all_lines:
            dig, zp, ep = key_digests[key]
            zh_cp = utt_cache_path("zh", clean_tts_text(key_to_texts[key][0], is_en=False, backend="qwen3"))
            en_cp = utt_cache_path("en", clean_tts_text(key_to_texts[key][1], is_en=True, backend="qwen3"))
            if zh_cp.is_file() and en_cp.is_file() and zh_cp.stat().st_size > 250 and en_cp.stat().st_size > 250:
                cache[key] = dig
            if zp.is_file():
                total_bytes += zp.stat().st_size
            if ep.is_file():
                total_bytes += ep.stat().st_size
        return total_bytes, cache_hits_utt, reused_keys

    synthesized_utts = 0
    if pending_utts:
        pool = Qwen3LlamaPool(
            llama_server_bin=llama_server_bin,
            llama_tts_bin=llama_tts_bin,
            ffmpeg_bin=ffmpeg_bin,
            model_path=model_path,
            mmproj_path=mmproj_path,
            hf_repo=args.qwen3_hf_repo,
            speaker_ref=args.speaker_ref,
            workers=args.workers,
            force_cpu=args.cpu_only,
        )
        pool.start()
        t_start = time.time()
        progress_lock = threading.Lock()
        completed_keys_check = set()

        def worker_fn(item_with_idx):
            idx, (lang, clean_text, cp, targets) = item_with_idx
            slot = idx % pool.workers
            mp3_bytes = pool.synthesize_to_mp3(slot, lang, clean_text, cp)
            for _, dst in targets:
                tmp_dst = dst.with_suffix(f".tmp.{os.getpid()}.{slot}.mp3")
                tmp_dst.write_bytes(mp3_bytes)
                os.replace(tmp_dst, dst)
            return lang, clean_text, targets, len(mp3_bytes)

        try:
            with concurrent.futures.ThreadPoolExecutor(max_workers=pool.workers) as ex:
                futures = [ex.submit(worker_fn, (i, item)) for i, item in enumerate(pending_utts)]
                for future in concurrent.futures.as_completed(futures):
                    lang, clean_text, targets, _ = future.result()
                    with progress_lock:
                        synthesized_utts += 1
                        for k, _ in targets:
                            dig, zp, ep = key_digests[k]
                            if zp.is_file() and ep.is_file() and zp.stat().st_size > 250 and ep.stat().st_size > 250:
                                cache[k] = dig
                                completed_keys_check.add(k)
                        log_step = 1 if len(pending_utts) <= 32 else 12
                        if synthesized_utts % log_step == 0 or synthesized_utts == len(pending_utts):
                            elapsed = max(0.01, time.time() - t_start)
                            rate = synthesized_utts / elapsed
                            rem = (len(pending_utts) - synthesized_utts) / max(rate, 1e-6)
                            cache_file.write_text(json.dumps(cache, ensure_ascii=False, indent=2), encoding="utf-8")
                            msg = (
                                f"  [Qwen3-Serena] {synthesized_utts}/{len(pending_utts)} utterances "
                                f"({synthesized_utts * 100.0 / len(pending_utts):.1f}%) | "
                                f"elapsed={elapsed:.0f}s | eta={rem:.0f}s | last=[{lang}] {clean_text[:22]}"
                            )
                            print(msg, flush=True)
                            Path("/tmp/tvgame_qwen3_progress.log").write_text(msg + "\n", encoding="utf-8")
        finally:
            pool.stop()

    total_bytes = 0
    newly_ready_keys = 0
    for _, key, _, _ in all_lines:
        dig, zp, ep = key_digests[key]
        if not zp.is_file() or not ep.is_file() or zp.stat().st_size <= 250 or ep.stat().st_size <= 250:
            raise RuntimeError(f"Missing synthesized MP3 output for key '{key}' ({zp}, {ep})")
        if (not only_keys_set or key in only_keys_set) and cache.get(key) != dig:
            cache[key] = dig
            newly_ready_keys += 1
        total_bytes += zp.stat().st_size + ep.stat().st_size

    synthesized_keys = len(all_lines) - reused_keys
    return total_bytes, synthesized_keys, reused_keys


def main():
    repo_root = Path(__file__).resolve().parent.parent
    parser = argparse.ArgumentParser()
    parser.add_argument("--backend", choices=["qwen3", "kokoro", "piper"], default="qwen3")
    parser.add_argument("--qwen3-model", type=Path, default=None, help="Path to Qwen3-TTS-12Hz-1.7B GGUF")
    parser.add_argument("--qwen3-mmproj", type=Path, default=None, help="Path to mmproj Qwen3-TTS GGUF")
    parser.add_argument(
        "--qwen3-hf-repo",
        type=str,
        default="ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0",
        help="Hugging Face GGUF repo tag if local model is not yet cached",
    )
    parser.add_argument(
        "--speaker-ref",
        type=Path,
        default=repo_root / "scripts/voices/serena_suyao_ref.wav",
        help="Reference voice WAV for Qwen3-TTS speaker cloning (default: Serena 苏瑶)",
    )
    parser.add_argument("--llama-bin-dir", type=Path, default=Path("/opt/homebrew/bin"))
    parser.add_argument("--cpu-only", action="store_true", help="Bypass Metal GPU probing")
    parser.add_argument("--only-keys", type=str, default="", help="Comma-separated rawKeys to synthesize incrementally while keeping existing valid MP3s")
    parser.add_argument("--sync-registry-only", action="store_true", help="Flush cached utterances and regenerate VoiceRawResources.kt & docs without running remaining synthesis")
    parser.add_argument(
        "--kokoro-model-dir",
        type=Path,
        default=Path("/tmp/kokoro-v1_1/kokoro-multi-lang-v1_1"),
    )
    parser.add_argument("--zh-sid", type=int, default=3, help="Kokoro Chinese female speaker ID (3=zf_001)")
    parser.add_argument("--en-sid", type=int, default=1, help="Kokoro English female speaker ID (1=af_sol)")
    parser.add_argument("--workers", type=int, default=6, help="Parallel TTS workers")
    parser.add_argument("--zh-model-dir", type=Path, default=Path("/tmp/tvgame-tts-zh-pack"))
    parser.add_argument("--en-model-dir", type=Path, default=discover_default_en_dir())
    parser.add_argument("--out-dir", type=Path, default=repo_root / "app/src/main/res/raw")
    parser.add_argument("--force", action="store_true", help="Regenerate all MP3s even if cached")
    parser.add_argument("--shard-idx", type=int, default=-1, help="Internal shard worker index")
    parser.add_argument("--shard-count", type=int, default=1, help="Internal total shard count")
    args = parser.parse_args()

    if args.backend == "kokoro":
        assert (args.kokoro_model_dir / "model.onnx").is_file(), (
            f"Missing Kokoro v1.1 model at {args.kokoro_model_dir}"
        )
    elif args.backend == "piper":
        assert (args.zh_model_dir / "model.onnx").is_file(), f"Missing zh Piper model at {args.zh_model_dir}"
        assert (args.en_model_dir / "model.onnx").is_file(), f"Missing en Piper model at {args.en_model_dir}"

    args.out_dir.mkdir(parents=True, exist_ok=True)

    seen_keys = set()
    existing_by_pair = {}
    all_lines = []
    for cat, key, zh_text, en_text in BASE_VOICE_LINES:
        assert VALID_RAW_KEY_RE.match(key), f"Invalid rawKey: {key}"
        assert key not in seen_keys, f"Duplicate rawKey in BASE_VOICE_LINES: {key}"
        seen_keys.add(key)
        existing_by_pair[(zh_text.strip(), en_text.strip())] = key
        all_lines.append((cat, key, zh_text.strip(), en_text.strip()))

    json_lines = sync_json_assets_and_collect_lines(
        repo_root / "app/src/main/assets",
        existing_by_pair,
        write_back=(args.shard_idx < 0),
    )
    for cat, key, zh_text, en_text in json_lines:
        assert VALID_RAW_KEY_RE.match(key), f"Invalid JSON rawKey: {key}"
        assert key not in seen_keys, f"Duplicate JSON rawKey: {key}"
        seen_keys.add(key)
        all_lines.append((cat, key, zh_text, en_text))

    (repo_root / ".models").mkdir(parents=True, exist_ok=True)
    cache_file = (
        repo_root / ".models/qwen3_raw_cache.json"
        if args.backend == "qwen3"
        else Path("/tmp/tvgame_kokoro_raw_cache.json")
    )
    cache = {}
    if cache_file.is_file() and not args.force:
        try:
            cache = json.loads(cache_file.read_text(encoding="utf-8"))
        except Exception:
            cache = {}

    if args.backend == "qwen3":
        ref_hash = (
            hashlib.sha256(args.speaker_ref.read_bytes()).hexdigest()[:12]
            if args.speaker_ref.is_file()
            else "missing"
        )
        voice_sig = f"qwen3_1.7b_q8_0:serena:{ref_hash}"
        total_bytes, synthesized_count, reused_count = run_qwen3_pipeline(
            args, repo_root, all_lines, cache, cache_file, voice_sig
        )
    else:
        voice_sig = (
            f"kokoro_v1_1:zh={args.zh_sid}:en={args.en_sid}"
            if args.backend == "kokoro"
            else "piper_v1"
        )
        tasks = []
        total_bytes = 0
        reused_count = 0

        for _, key, zh_text, en_text in all_lines:
            zh_clean = clean_tts_text(zh_text, is_en=False, backend=args.backend)
            en_clean = clean_tts_text(en_text, is_en=True, backend=args.backend)
            digest = hashlib.sha256(f"{voice_sig}||{zh_clean}||{en_clean}".encode("utf-8")).hexdigest()[:16]

            zh_path = args.out_dir / f"zh_{key}.mp3"
            en_path = args.out_dir / f"en_{key}.mp3"

            if (
                not args.force
                and cache.get(key) == digest
                and zh_path.is_file()
                and en_path.is_file()
                and zh_path.stat().st_size > 200
                and en_path.stat().st_size > 200
            ):
                total_bytes += zh_path.stat().st_size + en_path.stat().st_size
                reused_count += 1
                continue

            tasks.append((key, zh_clean, en_clean, str(args.out_dir), digest, args.zh_sid, args.en_sid))

        if args.shard_idx >= 0:
            my_tasks = [t for i, t in enumerate(tasks) if i % args.shard_count == args.shard_idx]
            cpu_total = os.cpu_count() or 8
            threads_per_worker = max(1, min(3, cpu_total // max(1, args.shard_count)))
            _init_worker(
                args.backend,
                str(args.kokoro_model_dir),
                str(args.zh_model_dir),
                str(args.en_model_dir),
                threads_per_worker,
            )
            shard_cache = {}
            shard_bytes = 0
            for idx, t in enumerate(my_tasks, start=1):
                k, dig, b = _synthesize_one(t)
                shard_cache[k] = dig
                shard_bytes += b
                if idx % 20 == 0 or idx == len(my_tasks):
                    print(f"  [Shard {args.shard_idx}] {idx}/{len(my_tasks)} pairs synthesized", flush=True)
            shard_out = Path(f"/tmp/tvgame_kokoro_shard_{args.shard_idx}.json")
            shard_out.write_text(
                json.dumps({"cache": shard_cache, "bytes": shard_bytes}, ensure_ascii=False),
                encoding="utf-8",
            )
            return

        print(
            f"Total bilingual cues: {len(all_lines)} ({len(all_lines) * 2} MP3s) | "
            f"to_synthesize={len(tasks)} | cached={reused_count} | backend={voice_sig}"
        )

        synthesized_count = 0
        if tasks:
            workers = max(1, min(args.workers, len(tasks)))
            print(f"Launching {workers} parallel {args.backend} shard processes ...", flush=True)
            procs = []
            for s_idx in range(workers):
                shard_json = Path(f"/tmp/tvgame_kokoro_shard_{s_idx}.json")
                if shard_json.exists():
                    shard_json.unlink()
                cmd = [
                    sys.executable,
                    str(Path(__file__).resolve()),
                    "--backend", args.backend,
                    "--kokoro-model-dir", str(args.kokoro_model_dir),
                    "--zh-sid", str(args.zh_sid),
                    "--en-sid", str(args.en_sid),
                    "--zh-model-dir", str(args.zh_model_dir),
                    "--en-model-dir", str(args.en_model_dir),
                    "--out-dir", str(args.out_dir),
                    "--shard-idx", str(s_idx),
                    "--shard-count", str(workers),
                ]
                if args.force:
                    cmd.append("--force")
                procs.append(subprocess.Popen(cmd, stderr=subprocess.DEVNULL))

            for s_idx, p in enumerate(procs):
                rc = p.wait()
                if rc != 0:
                    raise RuntimeError(f"Shard worker {s_idx} failed with exit code {rc}")
                shard_data = json.loads(Path(f"/tmp/tvgame_kokoro_shard_{s_idx}.json").read_text(encoding="utf-8"))
                cache.update(shard_data["cache"])
                total_bytes += shard_data["bytes"]
                synthesized_count += len(shard_data["cache"])

    expected_mp3s = {f"zh_{k}.mp3" for _, k, _, _ in all_lines} | {
        f"en_{k}.mp3" for _, k, _, _ in all_lines
    }
    expected_mp3s |= {"instrument_drum.mp3", "instrument_piano.mp3", "instrument_bell.mp3"}
    removed_orphans = 0
    for f in args.out_dir.iterdir():
        if f.name.startswith(("zh_", "en_")) and f.suffix == ".mp3" and f.name not in expected_mp3s:
            f.unlink()
            removed_orphans += 1

    cache_file.write_text(json.dumps(cache, ensure_ascii=False, indent=2), encoding="utf-8")

    kt_out = repo_root / "app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt"
    write_voice_raw_resources_kt(kt_out, all_lines)

    doc_out = repo_root / "docs/ENGINE_VOICE_LINES.md"
    write_engine_voice_doc(doc_out, all_lines, total_bytes, args.backend)

    by_cat = {}
    for cat, k, _, _ in all_lines:
        by_cat[cat] = by_cat.get(cat, 0) + 1
    print("\n=== Category Summary ===")
    for cat, cnt in by_cat.items():
        print(f"  {cat}: {cnt} keys ({cnt * 2} MP3s)")
    print(
        f"\nDone! Total={len(all_lines)} keys ({len(all_lines) * 2} MP3 files, "
        f"{total_bytes / (1024 * 1024):.2f} MB), newly synthesized={synthesized_count}, "
        f"reused={reused_count}, orphans_removed={removed_orphans}."
    )


if __name__ == "__main__":
    main()
