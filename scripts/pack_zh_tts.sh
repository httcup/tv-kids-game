#!/usr/bin/env bash
# Build tts_zh_v1.zip from the official sherpa-onnx Piper huayan archive.
# Output: /tmp/tts_zh_v1.zip  (not committed; upload as GitHub Release asset tts-packs-v1)
set -euo pipefail

SRC_URL="https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/vits-piper-zh_CN-huayan-medium.tar.bz2"
WORK="${TMPDIR:-/tmp}/tvgame-tts-zh-src"
OUT="${TMPDIR:-/tmp}/tvgame-tts-zh-pack"
ZIP="${TMPDIR:-/tmp}/tts_zh_v1.zip"

mkdir -p "$WORK"
cd "$WORK"
if [[ ! -f vits-piper-zh_CN-huayan-medium.tar.bz2 ]]; then
  curl -L --fail --retry 3 -o vits-piper-zh_CN-huayan-medium.tar.bz2 "$SRC_URL"
fi
rm -rf unpacked "$OUT" "$ZIP"
mkdir -p unpacked "$OUT"
tar -xjf vits-piper-zh_CN-huayan-medium.tar.bz2 -C unpacked
BASE=unpacked/vits-piper-zh_CN-huayan-medium
cp "$BASE/zh_CN-huayan-medium.onnx" "$OUT/model.onnx"
cp "$BASE/tokens.txt" "$OUT/tokens.txt"
cp "$BASE/MODEL_CARD" "$OUT/MODEL_CARD"
cp -R "$BASE/espeak-ng-data" "$OUT/espeak-ng-data"
( cd "$OUT" && zip -r -X -q "$ZIP" model.onnx tokens.txt MODEL_CARD espeak-ng-data )
python3 -I - <<PY
import hashlib, os
p = "$ZIP"
h = hashlib.sha256()
with open(p, "rb") as f:
    for chunk in iter(lambda: f.read(1024 * 1024), b""):
        h.update(chunk)
print("zip", p)
print("sizeBytes", os.path.getsize(p))
print("sha256", h.hexdigest())
PY
