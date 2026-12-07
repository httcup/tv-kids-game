#!/usr/bin/env bash
# Generate all bundled Chinese & English offline storybook voice MP3s into app/src/main/res/raw/
# Default backend: Qwen3-TTS-12Hz-1.7B (Apache-2.0) via local llama.cpp (`llama-server` / `llama-tts`)
# using the warm, gentle `Serena` (苏瑶) voice (`scripts/voices/serena_suyao_ref.wav`),
# plus the 3 music island instrument samples.
# Supports `--backend kokoro`, `--backend piper`, or `--fallback-say` if explicitly passed.
set -euo pipefail

export PATH="/opt/homebrew/bin:/usr/local/bin:$PATH"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/app/src/main/res/raw"
mkdir -p "$OUT"

PY_BIN="${QWEN_TTS_PYTHON:-python3}"

if [[ "${1:-}" != "--fallback-say" ]]; then
  echo "Synthesizing full zh/en storybook voice pack with Qwen3-TTS-12Hz-1.7B (Serena 苏瑶, Apache-2.0)..."
  "$PY_BIN" "$ROOT/scripts/generate_piper_voice_raw.py" --out-dir "$OUT" "$@"
else
  TMP="$(mktemp -d)"
  trap 'rm -rf "$TMP"' EXIT
  gen_mp3() {
    local name="$1" voice="$2" text="$3"
    local aiff="$TMP/${name}.aiff"
    local mp3="$OUT/${name}.mp3"
    say -v "$voice" -r 165 "$text" -o "$aiff"
    ffmpeg -y -loglevel error -i "$aiff" -ac 1 -ar 44100 -af "loudnorm=I=-14:TP=-1.5:LRA=11" "$mp3"
    echo "  $mp3"
  }
  echo "Fallback: generating core zh/en cues via macOS say..."
  gen_mp3 zh_home_welcome Tingting "欢迎来到魔法森林！按确认键开启今天的小剧场，或者去好玩的小岛探险吧！"
  gen_mp3 en_home_welcome Samantha "Welcome to Magic Forest! Press OK for today's stage, or pick a fun island!"
fi

if command -v ffmpeg >/dev/null 2>&1; then
  for inst_spec in \
    "instrument_drum|sine=frequency=80:duration=0.35,afade=t=out:st=0.22:d=0.12,volume=2.5" \
    "instrument_piano|sine=frequency=523:duration=0.24,afade=t=out:st=0.18:d=0.06,volume=1.2" \
    "instrument_bell|sine=frequency=988:duration=0.75,afade=t=out:st=0.45:d=0.3,volume=1.8"; do
    IFS='|' read -r name lavfi <<< "$inst_spec"
    if [[ ! -s "$OUT/${name}.mp3" ]]; then
      ffmpeg -y -loglevel error -f lavfi -i "$lavfi" -ac 1 -ar 44100 -c:a libmp3lame -q:a 4 "$OUT/${name}.mp3"
      echo "  ✓ $OUT/${name}.mp3"
    fi
  done
fi

echo "Done. $(ls "$OUT"/*.mp3 | wc -l | tr -d ' ') MP3 files ready in app/src/main/res/raw/."
