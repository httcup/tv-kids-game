#!/usr/bin/env bash
# Copy published Piper zips from GitHub Release tts-packs-v1 onto Aliyun OSS.
# The TV races this host against GitHub and keeps whichever returns the first 32KB.
#
# Defaults (override with env):
#   OSS_TTS_BUCKET=oss://sliiu-open/tv-kids-game/piper/models
#   OSS_TTS_PUBLIC_BASE=https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/piper/models
#   OSS_TTS_REGION=cn-shanghai
#   OSS_TTS_PACKS="tts_zh_v1.zip tts_en_v1.zip"
#
# Needs a valid `aliyun` login (`aliyun configure --mode OAuth --oauth-site-type CN`) and `gh`.
set -euo pipefail

BUCKET="${OSS_TTS_BUCKET:-oss://sliiu-open/tv-kids-game/piper/models}"
PUBLIC_BASE="${OSS_TTS_PUBLIC_BASE:-https://sliiu-open.oss-cn-shanghai.aliyuncs.com/tv-kids-game/piper/models}"
REGION="${OSS_TTS_REGION:-cn-shanghai}"
REPO="${OSS_TTS_REPO:-sliiu/tv-kids-game}"
TAG="${OSS_TTS_TAG:-tts-packs-v1}"
PACKS=(${OSS_TTS_PACKS:-tts_zh_v1.zip tts_en_v1.zip})
DEST_PREFIX="${BUCKET%/}"
WORKDIR="$(mktemp -d)"
trap 'rm -rf "$WORKDIR"' EXIT

for name in "${PACKS[@]}"; do
  echo "Downloading $TAG/$name"
  gh release download "$TAG" --repo "$REPO" --pattern "$name" --dir "$WORKDIR" --clobber
  echo "Uploading to $DEST_PREFIX/$name ($REGION)"
  aliyun oss cp "$WORKDIR/$name" "$DEST_PREFIX/$name" \
    --region "$REGION" \
    -f \
    --acl public-read \
    --meta "Content-Type:application/zip"
  echo "Public URL: ${PUBLIC_BASE%/}/$name"
done

echo "Catalog already points at ${PUBLIC_BASE%/}/. After a new zip, ship a new APK only if SHA-256 or filenames changed."
