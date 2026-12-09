#!/usr/bin/env bash
# Sync the 4 rendered 60fps promo MP4 videos in docs/promo/ to Aliyun OSS
# so mainland China visitors on https://forest.sliiu.app/ stream the latest promo videos at full speed.
#
# Usage:
#   ./scripts/sync_promo_oss.sh
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
REGION="${OSS_REGION:-cn-shanghai}"
BUCKET="${OSS_BUCKET:-oss://sliiu-open}"
PREFIX="${OSS_PREFIX:-tv-kids-game}"
PROMO_DIR="${ROOT_DIR}/docs/promo"
BASE_URL="https://sliiu-open.oss-${REGION}.aliyuncs.com/${PREFIX}/promo"

VIDEOS=(
  "magic-forest-promo-zh-16x9.mp4"
  "magic-forest-promo-zh-9x16.mp4"
  "magic-forest-promo-en-16x9.mp4"
  "magic-forest-promo-en-9x16.mp4"
)

for name in "${VIDEOS[@]}"; do
  src="${PROMO_DIR}/${name}"
  if [[ ! -f "$src" ]]; then
    echo "ERROR: Missing promo video: $src" >&2
    exit 1
  fi
  echo "→ Uploading ${name} to ${BUCKET}/${PREFIX}/promo/${name}..."
  aliyun oss cp "$src" "${BUCKET}/${PREFIX}/promo/${name}" \
    --region "$REGION" -f --acl public-read \
    --meta "Content-Type:video/mp4#Cache-Control:public, max-age=3600"
  echo "   Public URL: ${BASE_URL}/${name}"
done

echo "✅ All 4 promo MP4 videos synced to Aliyun OSS!"
