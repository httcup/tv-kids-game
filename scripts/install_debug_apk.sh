#!/usr/bin/env bash
# 编译 debug APK 并安装到已连接的 Android TV / 模拟器
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PKG="com.example.tvgame"
cd "$ROOT"

if ! command -v adb >/dev/null 2>&1; then
  echo "未找到 adb。请安装 Android platform-tools 并加入 PATH。" >&2
  exit 1
fi

echo "→ 编译 debug APK"
./gradlew :app:assembleDebug
APK="$ROOT/app/build/outputs/apk/debug/app-debug.apk"
if [[ ! -f "$APK" ]]; then
  echo "未找到 APK: $APK" >&2
  exit 1
fi

echo "→ 已连接设备："
adb devices -l

echo "→ 安装（覆盖升级）"
adb install -r "$APK"

echo ""
echo "完成。在电视上打开「魔法森林探险」或包名 $PKG 对应的应用。"
echo "外置题库目录: /sdcard/Android/data/${PKG}/files/content/"
