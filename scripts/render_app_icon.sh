#!/usr/bin/env bash
# App icon + Android TV banner = site logo (.github/magic-forest-logo.webp).
# TV launcher rows show android:banner — must be regenerated with the same source.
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

# Leanback banner 320×180 dp @ 2× for 1080p rows — center-crop logo to 16:9
BANNER_TMP="$ROOT/app/build/tmp/tv_banner_crop.png"
mkdir -p "$ROOT/app/build/tmp"
W=$(sips -g pixelWidth "$MASTER" | awk '/pixelWidth:/ {print $2}')
H=$(sips -g pixelHeight "$MASTER" | awk '/pixelHeight:/ {print $2}')
# cropH:W = 9:16 of width
cropH=$(( W * 9 / 16 ))
if (( cropH > H )); then
  cropH=$H
  cropW=$(( H * 16 / 9 ))
  sips -c "$cropH" "$cropW" "$MASTER" --out "$BANNER_TMP" >/dev/null
else
  sips -c "$cropH" "$W" "$MASTER" --out "$BANNER_TMP" >/dev/null
fi
sips -z 360 640 "$BANNER_TMP" --out "$ROOT/app/src/main/res/drawable-nodpi/tv_banner_img.png" >/dev/null

echo "OK: site logo → README PNGs, mipmaps, adaptive foreground, TV banner"
