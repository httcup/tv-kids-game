#!/usr/bin/env bash
# 将本地外置题库目录推到电视（默认: 仓库 generated_content/ 或参数指定）
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PKG="com.example.tvgame"
DEST="/sdcard/Android/data/${PKG}/files/content"
SRC="${1:-$ROOT/generated_content}"

if ! command -v adb >/dev/null 2>&1; then
  echo "未找到 adb" >&2
  exit 1
fi
if [[ ! -d "$SRC" ]]; then
  echo "源目录不存在: $SRC" >&2
  echo "用法: $0 [本地content根目录]" >&2
  exit 1
fi

echo "→ 推送 $SRC  →  设备 ${DEST}"
adb shell mkdir -p "$DEST"
# adb push 对目录：目标需存在；推送目录内容到 content 根
adb push "$SRC/." "$DEST/"

echo ""
echo "完成。请完全退出应用再打开，新题/新选关才会出现。"
