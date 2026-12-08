#!/usr/bin/env bash
# Sync GitHub Release APKs, latest.json, and skills/tv-kids-game/ to Aliyun OSS
# so mainland China users & Agents can download APKs and read SKILL.md without GitHub access.
#
# Usage:
#   ./scripts/sync_release_oss.sh          # defaults to current GitHub releases/latest tag
#   ./scripts/sync_release_oss.sh v1.3.0
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
REPO="${OSS_REPO:-sliiu/tv-kids-game}"
REGION="${OSS_REGION:-cn-shanghai}"
BUCKET="${OSS_BUCKET:-oss://sliiu-open}"
PREFIX="${OSS_PREFIX:-tv-kids-game}"
BASE_URL="https://sliiu-open.oss-${REGION}.aliyuncs.com/${PREFIX}"

TAG="${1:-}"
if [[ -z "$TAG" ]]; then
  TAG="$(gh release view --repo "$REPO" --json tagName --jq '.tagName')"
fi

STAGE_DIR="$(mktemp -d "/tmp/tvgame_oss_${TAG}_XXXXXX")"
trap 'rm -rf "$STAGE_DIR"' EXIT

echo "→ Downloading $TAG APKs from GitHub Release ($REPO)..."
gh release download "$TAG" --repo "$REPO" --pattern '*.apk' --dir "$STAGE_DIR"

echo "→ Generating latest.json for $TAG..."
python3 - "$STAGE_DIR" "$TAG" "$BASE_URL" "$REPO" <<'PY'
import json, pathlib, sys

stage = pathlib.Path(sys.argv[1])
tag = sys.argv[2]
base_url = sys.argv[3].rstrip("/")
repo = sys.argv[4]

assets = []
for apk in sorted(stage.glob("*.apk")):
    assets.append({
        "name": apk.name,
        "size": apk.stat().st_size,
        "browser_download_url": f"{base_url}/releases/latest/{apk.name}",
    })

doc = {
    "tag_name": tag,
    "html_url": f"https://github.com/{repo}/releases/tag/{tag}",
    "assets": assets,
}
(stage / "latest.json").write_text(json.dumps(doc, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
PY

echo "→ Uploading APKs to ${BUCKET}/${PREFIX}/releases/${TAG}/ and releases/latest/..."
for apk in "$STAGE_DIR"/*.apk; do
  name="$(basename "$apk")"
  aliyun oss cp "$apk" "${BUCKET}/${PREFIX}/releases/${TAG}/${name}" \
    --region "$REGION" -f --acl public-read \
    --meta "Content-Type:application/vnd.android.package-archive"
  aliyun oss cp "$apk" "${BUCKET}/${PREFIX}/releases/latest/${name}" \
    --region "$REGION" -f --acl public-read \
    --meta "Content-Type:application/vnd.android.package-archive"
done

echo "→ Uploading latest.json..."
aliyun oss cp "${STAGE_DIR}/latest.json" "${BUCKET}/${PREFIX}/releases/latest/latest.json" \
  --region "$REGION" -f --acl public-read \
  --meta "Content-Type:application/json; charset=utf-8"

echo "→ Uploading SKILL.md & EXTERNAL_AUTHORING.md to ${BUCKET}/${PREFIX}/skill/..."
aliyun oss cp "${ROOT_DIR}/skills/tv-kids-game/SKILL.md" \
  "${BUCKET}/${PREFIX}/skill/SKILL.md" \
  --region "$REGION" -f --acl public-read \
  --meta "Content-Type:text/markdown; charset=utf-8"
aliyun oss cp "${ROOT_DIR}/skills/tv-kids-game/references/EXTERNAL_AUTHORING.md" \
  "${BUCKET}/${PREFIX}/skill/references/EXTERNAL_AUTHORING.md" \
  --region "$REGION" -f --acl public-read \
  --meta "Content-Type:text/markdown; charset=utf-8"

echo "✅ Done! China-direct URLs:"
echo "   Skill:  ${BASE_URL}/skill/SKILL.md"
echo "   Latest: ${BASE_URL}/releases/latest/latest.json"
