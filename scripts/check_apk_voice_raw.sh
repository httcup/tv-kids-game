#!/usr/bin/env bash
# Fail if a release APK is missing bundled VoiceCue / instrument resources.
# Supports optional second argument <min_mp3_count> (defaults to 29; lite passes >=500, full passes 2967).
set -euo pipefail

APK="${1:-}"
MIN_MP3="${2:-29}"
if [[ -z "$APK" || ! -f "$APK" ]]; then
  echo "usage: $0 <path-to.apk> [min-mp3-count]" >&2
  exit 2
fi

REQUIRED=(
  zh_home_welcome
  zh_island_color
  zh_island_number
  zh_island_logic
  zh_island_music
  zh_island_animal
  zh_island_vehicle
  zh_island_dino
  zh_island_garden
  zh_island_weather
  zh_island_home
  zh_color_hub_welcome
  zh_mix_red_yellow
  zh_mix_blue_yellow
  zh_mix_red_blue
  zh_feedback_great
  zh_feedback_retry
  zh_eye_care_sleep
  zh_exit_confirm
  en_home_welcome
  en_island_color
  en_island_number
  en_island_logic
  en_island_music
  en_island_animal
  en_island_vehicle
  en_island_dino
  en_island_garden
  en_island_weather
  en_island_home
  en_color_hub_welcome
  en_mix_red_yellow
  en_mix_blue_yellow
  en_mix_red_blue
  en_feedback_great
  en_feedback_retry
  en_eye_care_sleep
  en_exit_confirm
  instrument_drum
  instrument_piano
  instrument_bell
)

TABLE=$(unzip -p "$APK" resources.arsc | strings -n 8)
MISSING=()
for key in "${REQUIRED[@]}"; do
  if ! grep -qxF "$key" <<< "$TABLE"; then
    MISSING+=("$key")
  fi
done

MP3_COUNT=$(unzip -Z1 "$APK" | grep -cE '\.mp3$' || true)

if (( ${#MISSING[@]} > 0 )); then
  echo "APK is missing bundled narration resource names: ${MISSING[*]}" >&2
  echo "--- raw-like strings in resources.arsc ---" >&2
  grep -E '^(zh_|en_|instrument_)' <<< "$TABLE" | sort -u >&2 || true
  exit 1
fi

if (( MP3_COUNT < MIN_MP3 )); then
  echo "APK $(basename "$APK") has only $MP3_COUNT mp3 files (need >= $MIN_MP3)" >&2
  exit 1
fi

echo "OK: $(basename "$APK") contains ${#REQUIRED[@]} core named cues ($MP3_COUNT mp3 files, min=$MIN_MP3)"
