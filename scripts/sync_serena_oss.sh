#!/usr/bin/env bash
# Upload generated Serena offline MP3 packs (build/serena_voice_packs/*.zip) to GitHub Release & Aliyun OSS.
# Reads zip filenames and OSS prefix dynamically from app/src/main/assets/audio/serena_voice_packs.json.
#
# Usage:
#   python3 scripts/split_serena_voice_packs.py
#   ./scripts/sync_serena_oss.sh
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
MANIFEST="$ROOT_DIR/app/src/main/assets/audio/serena_voice_packs.json"
ZIP_DIR="$ROOT_DIR/build/serena_voice_packs"
REGION="${OSS_SERENA_REGION:-cn-shanghai}"
REPO="${OSS_SERENA_REPO:-sliiu/tv-kids-game}"
TAG="${OSS_SERENA_TAG:-serena-audio-v1}"

if [[ ! -d "$ZIP_DIR" ]]; then
  echo "Generating Serena ZIP packs via scripts/split_serena_voice_packs.py ..."
  python3 "$ROOT_DIR/scripts/split_serena_voice_packs.py"
fi

BUCKET_DEFAULT="$(python3 - "$MANIFEST" <<'PY'
import json, sys, urllib.parse
data = json.load(open(sys.argv[1], encoding="utf-8"))
u = urllib.parse.urlparse(data["packs"][0]["downloadUrl"])
bucket = u.netloc.split(".")[0]
prefix = u.path.rsplit("/", 1)[0].lstrip("/")
print(f"oss://{bucket}/{prefix}")
PY
)"
BUCKET="${OSS_SERENA_BUCKET:-$BUCKET_DEFAULT}"
DEST_PREFIX="${BUCKET%/}"

PACK_ZIPS=()
while IFS= read -r line; do
  [[ -n "$line" ]] && PACK_ZIPS+=("$line")
done < <(python3 - "$MANIFEST" <<'PY'
import json, sys
data = json.load(open(sys.argv[1], encoding="utf-8"))
for p in data["packs"]:
    print(p["zipFileName"])
PY
)

for name in "${PACK_ZIPS[@]}"; do
  file_path="$ZIP_DIR/$name"
  if [[ ! -f "$file_path" ]]; then
    echo "ERROR: missing $file_path" >&2
    exit 1
  fi
  if command -v gh >/dev/null 2>&1; then
    echo "Uploading $name to GitHub Release $TAG ($REPO)"
    gh release upload "$TAG" "$file_path" --repo "$REPO" --clobber || true
  fi
  if command -v aliyun >/dev/null 2>&1; then
    echo "Uploading $name to $DEST_PREFIX/$name ($REGION)"
    aliyun oss cp "$file_path" "$DEST_PREFIX/$name" \
      --region "$REGION" \
      -f \
      --acl public-read \
      --meta "Content-Type:application/zip"
  fi
done

echo "Serena offline voice packs synced."
