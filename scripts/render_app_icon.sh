#!/usr/bin/env bash
# Rasterize .github/templates/app-icon.html to PNG (headless Chrome).
# Output: .github/logo.png (512), logo-256.png, and mipmap-* launcher icons.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
HTML="$ROOT/.github/templates/app-icon.html"
OUT_MASTER="$ROOT/.github/logo-master.png"

find_browser() {
  for p in \
    "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" \
    "/Applications/Microsoft Edge.app/Contents/MacOS/Microsoft Edge"; do
    [[ -x "$p" ]] && echo "$p" && return 0
  done
  local cache="$HOME/Library/Caches/ms-playwright"
  if [[ -d "$cache" ]]; then
    local bin
    bin=$(find "$cache" -name chrome-headless-shell -type f 2>/dev/null | head -1)
    [[ -n "$bin" && -x "$bin" ]] && echo "$bin" && return 0
  fi
  return 1
}

BROWSER="$(find_browser)" || {
  echo "Need Chrome or: npx playwright install chromium" >&2
  exit 1
}

"$BROWSER" --headless --disable-gpu --hide-scrollbars --no-sandbox \
  --force-device-scale-factor=2 \
  --window-size=512,512 \
  --screenshot="$OUT_MASTER" \
  "file://$HTML"

sips -z 512 512 "$OUT_MASTER" --out "$ROOT/.github/logo.png" >/dev/null
sips -z 256 256 "$OUT_MASTER" --out "$ROOT/.github/logo-256.png" >/dev/null

for px in 48:mipmap-mdpi 72:mipmap-hdpi 96:mipmap-xhdpi 144:mipmap-xxhdpi 192:mipmap-xxxhdpi; do
  size="${px%%:*}"
  dir="${px##*:}"
  mkdir -p "$ROOT/app/src/main/res/$dir"
  sips -z "$size" "$size" "$OUT_MASTER" --out "$ROOT/app/src/main/res/$dir/ic_launcher.png" >/dev/null
  cp "$ROOT/app/src/main/res/$dir/ic_launcher.png" "$ROOT/app/src/main/res/$dir/ic_launcher_round.png"
done

echo "OK: .github/logo.png, logo-256.png, mipmap PNGs (from HTML raster)"
