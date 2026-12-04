#!/usr/bin/env bash
# Regenerate launcher PNGs and README logos from the canonical artwork.
# Source (in order): .github/magic-forest-logo.webp, .github/logo-master.png
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
MASTER="$ROOT/.github/logo-master.png"
WEBP="$ROOT/.github/magic-forest-logo.webp"

if [[ -f "$WEBP" ]]; then
  sips -s format png "$WEBP" --out "$MASTER" >/dev/null
elif [[ ! -f "$MASTER" ]]; then
  echo "Missing .github/magic-forest-logo.webp or logo-master.png" >&2
  exit 1
fi

sips -z 512 512 "$MASTER" --out "$ROOT/.github/logo.png" >/dev/null
sips -z 256 256 "$MASTER" --out "$ROOT/.github/logo-256.png" >/dev/null
mkdir -p "$ROOT/app/src/main/res/drawable-nodpi"
sips -z 512 512 "$MASTER" --out "$ROOT/app/src/main/res/drawable-nodpi/ic_launcher_foreground_img.png" >/dev/null

for px in 48:mipmap-mdpi 72:mipmap-hdpi 96:mipmap-xhdpi 144:mipmap-xxhdpi 192:mipmap-xxxhdpi; do
  size="${px%%:*}"
  dir="${px##*:}"
  mkdir -p "$ROOT/app/src/main/res/$dir"
  sips -z "$size" "$size" "$MASTER" --out "$ROOT/app/src/main/res/$dir/ic_launcher.png" >/dev/null
  cp "$ROOT/app/src/main/res/$dir/ic_launcher.png" "$ROOT/app/src/main/res/$dir/ic_launcher_round.png"
done

echo "OK: logos + mipmaps from canonical artwork"
