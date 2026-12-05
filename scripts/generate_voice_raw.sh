#!/usr/bin/env bash
# Generate app/src/main/res/raw voice MP3s (macOS `say` + ffmpeg).
# Re-run when copy changes; filenames must match KidsAudioManager / VOICE_ASSET_GUIDE.md.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/app/src/main/res/raw"
TMP="$(mktemp -d)"
mkdir -p "$OUT"

gen_mp3() {
  local name="$1" voice="$2" text="$3"
  local aiff="$TMP/${name}.aiff"
  local mp3="$OUT/${name}.mp3"
  say -v "$voice" -r 165 "$text" -o "$aiff"
  ffmpeg -y -loglevel error -i "$aiff" -ac 1 -ar 44100 -af "loudnorm=I=-14:TP=-1.5:LRA=11" "$mp3"
  echo "  $mp3"
}

echo "Generating zh voices…"
gen_mp3 zh_home_welcome Tingting "欢迎来到魔法森林！用左右键选一个好玩的小岛吧！"
gen_mp3 zh_island_color Tingting "颜色岛，找同色果子和颜料魔法锅。"
gen_mp3 zh_island_number Tingting "数字岛，数数草地上有几只小羊。"
gen_mp3 zh_island_logic Tingting "逻辑岛，帮小熊按大中小排排队。"
gen_mp3 zh_island_home Tingting "贴纸家园，看看我收集的小动物贴纸。"
gen_mp3 zh_color_hub_welcome Tingting "欢迎来到颜色岛！选果子配对，还是玩魔法颜料锅呢？"
gen_mp3 zh_mix_red_yellow Tingting "咕嘟咕嘟！红色加上黄色，会变成什么颜色呢？"
gen_mp3 zh_mix_blue_yellow Tingting "咕嘟咕嘟！蓝色加上黄色，会变成什么颜色呢？"
gen_mp3 zh_mix_red_blue Tingting "咕嘟咕嘟！红色加上蓝色，会变成什么颜色呢？"
gen_mp3 zh_feedback_great Tingting "太棒啦！你真聪明！"
gen_mp3 zh_feedback_retry Tingting "没关系，我们再试一次吧！"
gen_mp3 zh_eye_care_sleep Tingting "小动物打哈欠要睡觉啦，我们也休息一下眼睛吧！"
gen_mp3 zh_exit_confirm Tingting "要休息一下，退出魔法森林吗？"

echo "Generating en voices…"
gen_mp3 en_home_welcome Samantha "Welcome to Magic Forest! Use left and right to pick an island!"
gen_mp3 en_island_color Samantha "Color Island. Match fruits and mix colors in the magic cauldron."
gen_mp3 en_island_number Samantha "Number Island. Count how many sheep are on the grass."
gen_mp3 en_island_logic Samantha "Logic Island. Help the bears line up big, medium, and small."
gen_mp3 en_island_home Samantha "Sticker Home. See the animal stickers you collected."
gen_mp3 en_color_hub_welcome Samantha "Welcome to Color Island! Match fruits or try the magic cauldron?"
gen_mp3 en_mix_red_yellow Samantha "Bubble bubble! Red and yellow. What color do we get?"
gen_mp3 en_mix_blue_yellow Samantha "Bubble bubble! Blue and yellow. What color do we get?"
gen_mp3 en_mix_red_blue Samantha "Bubble bubble! Red and blue. What color do we get?"
gen_mp3 en_feedback_great Samantha "Great job! You are so clever!"
gen_mp3 en_feedback_retry Samantha "That is okay. Let us try again!"
gen_mp3 en_eye_care_sleep Samantha "The animals are sleepy. Let us rest our eyes too!"
gen_mp3 en_exit_confirm Samantha "Take a break and leave the magic forest?"

echo "Generating instrument MP3…"
gen_inst() {
  local name="$1" lavfi="$2"
  ffmpeg -y -loglevel error -f lavfi -i "$lavfi" -ac 1 -ar 44100 -c:a libmp3lame -q:a 4 "$OUT/${name}.mp3"
  echo "  $OUT/${name}.mp3"
}

gen_inst instrument_drum "sine=frequency=80:duration=0.35,afade=t=out:st=0.22:d=0.12,volume=2.5"
gen_inst instrument_piano "sine=frequency=523:duration=0.24,afade=t=out:st=0.18:d=0.06,volume=1.2"
gen_inst instrument_bell "sine=frequency=988:duration=0.75,afade=t=out:st=0.45:d=0.3,volume=1.8"

rm -rf "$TMP"
echo "Done. $(ls "$OUT" | wc -l | tr -d ' ') files in res/raw."
