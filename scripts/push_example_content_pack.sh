#!/usr/bin/env bash
# 将 content_pack_example 推到设备外置目录，用于真机/模拟器一键解锁 4 套外置扩展课包（颜色岛/数字岛/音乐岛）。
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PKG="com.example.tvgame"
DEST="/sdcard/Android/data/${PKG}/files/content"
EXAMPLE="${ROOT}/content_pack_example"

if ! command -v adb >/dev/null 2>&1; then
  echo "未找到 adb，请先安装 Android platform-tools" >&2
  exit 1
fi
if [[ ! -d "$EXAMPLE" ]]; then
  echo "缺少目录: $EXAMPLE" >&2
  exit 1
fi

echo "→ 创建外置目录 ${DEST}"
adb shell mkdir -p "${DEST}/packs" \
  "${DEST}/color_match/packs/summer_example" \
  "${DEST}/color_match/packs/orchard_feast"

echo "→ 推送章节题与物品表"
adb push "${EXAMPLE}/color_match/items_fruits.json" \
  "${DEST}/color_match/items_fruits.json"
adb push "${EXAMPLE}/color_match/packs/summer_example/ch01.json" \
  "${DEST}/color_match/packs/summer_example/ch01.json"
adb push "${EXAMPLE}/color_match/packs/orchard_feast/ch01.json" \
  "${DEST}/color_match/packs/orchard_feast/ch01.json"

echo "→ 推送全部外置选关 manifest（须在 packs/ 下才会被扫描为新卡片）"
adb push "${EXAMPLE}/summer_pack_manifest.json" \
  "${DEST}/packs/summer_pack_manifest.json"
for manifest in "${EXAMPLE}/packs/"*_manifest.json; do
  if [[ -f "$manifest" ]]; then
    adb push "$manifest" "${DEST}/packs/$(basename "$manifest")"
  fi
done

echo ""
echo "完成。请完全退出并重新打开应用，颜色岛/数字岛/音乐岛将自动出现 4 套外置扩展课包卡片。"
echo "自动化校验（本机）: ./gradlew :app:testDebugUnitTest --tests com.example.tvgame.game.ExternalContentExamplePackTest"
