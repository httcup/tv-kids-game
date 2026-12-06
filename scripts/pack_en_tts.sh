#!/usr/bin/env bash
# Build tts_en_v1.zip from the official sherpa-onnx Piper en_US-lessac-medium archive,
# compute sizeBytes + sha256, and update app/src/main/assets/tts/voice_packs.json.
#
# Usage:
#   ./scripts/pack_en_tts.sh                  # builds /tmp/tts_en_v1.zip and updates voice_packs.json
#   ./scripts/pack_en_tts.sh --no-write-json  # builds /tmp/tts_en_v1.zip only
#
# Upload to GitHub Release tag tts-packs-v1:
#   gh release upload tts-packs-v1 /tmp/tts_en_v1.zip --clobber
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
CATALOG_JSON="$REPO_ROOT/app/src/main/assets/tts/voice_packs.json"
WRITE_JSON=1
if [[ "${1:-}" == "--no-write-json" ]]; then
  WRITE_JSON=0
fi

ARCHIVE="vits-piper-en_US-lessac-medium.tar.bz2"
SRC_URL="https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/$ARCHIVE"
WORK="${TMPDIR:-/tmp}/tvgame-tts-en-src"
OUT="${TMPDIR:-/tmp}/tvgame-tts-en-pack"
ZIP="/tmp/tts_en_v1.zip"

mkdir -p "$WORK"
cd "$WORK"
if [[ ! -f "$ARCHIVE" ]]; then
  echo "Downloading $ARCHIVE ..."
  curl -L --fail --retry 3 -o "$ARCHIVE" "$SRC_URL"
fi

rm -rf unpacked "$OUT" "$ZIP"
mkdir -p unpacked "$OUT"
tar -xjf "$ARCHIVE" -C unpacked
BASE="unpacked/vits-piper-en_US-lessac-medium"
cp "$BASE/en_US-lessac-medium.onnx" "$OUT/model.onnx"
cp "$BASE/tokens.txt" "$OUT/tokens.txt"
if [[ -f "$BASE/MODEL_CARD" ]]; then
  cp "$BASE/MODEL_CARD" "$OUT/MODEL_CARD"
fi
cp -R "$BASE/espeak-ng-data" "$OUT/espeak-ng-data"

(
  cd "$OUT"
  if [[ -f MODEL_CARD ]]; then
    zip -r -X -q "$ZIP" model.onnx tokens.txt MODEL_CARD espeak-ng-data
  else
    zip -r -X -q "$ZIP" model.onnx tokens.txt espeak-ng-data
  fi
)

python3 -I - "$ZIP" "$CATALOG_JSON" "$WRITE_JSON" <<'PY'
import hashlib, json, os, sys
from pathlib import Path

zip_path, catalog_path, write_flag = sys.argv[1], Path(sys.argv[2]), int(sys.argv[3])
h = hashlib.sha256()
with open(zip_path, "rb") as f:
    for chunk in iter(lambda: f.read(1024 * 1024), b""):
        h.update(chunk)
size_bytes = os.path.getsize(zip_path)
sha256_hex = h.hexdigest()

print("zip:", zip_path)
print("sizeBytes:", size_bytes)
print("sha256:", sha256_hex)

if write_flag == 1 and catalog_path.is_file():
    data = json.loads(catalog_path.read_text(encoding="utf-8"))
    zh_entry = next((p for p in data.get("packs", []) if p.get("languageCode") == "zh"), {})
    zh_urls = [zh_entry.get("downloadUrl", "")] + zh_entry.get("downloadUrls", [])
    en_urls = [u.replace("tts_zh_v1.zip", "tts_en_v1.zip") for u in zh_urls if u]
    for entry in data.get("packs", []):
        if entry.get("languageCode") == "en":
            entry["packId"] = "en_US-lessac-medium"
            entry["version"] = 1
            entry["sizeBytes"] = size_bytes
            entry["sha256"] = sha256_hex
            if en_urls:
                entry["downloadUrl"] = en_urls[0]
                entry["downloadUrls"] = en_urls[1:]
            entry["entryFiles"] = ["model.onnx", "tokens.txt"]
            entry["modelType"] = "vits"
            entry["modelFile"] = "model.onnx"
            entry["tokensFile"] = "tokens.txt"
            entry["dataDir"] = "espeak-ng-data"
            entry["lengthScale"] = 1.08
            break
    catalog_path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print("Updated catalog:", catalog_path)
    print("Next step: gh release upload tts-packs-v1", zip_path, "--clobber")
PY
