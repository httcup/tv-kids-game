#!/usr/bin/env bash
# 编译 debug APK（默认 lite 按需版，传 --full 编译全量离线版）并按设备 ABI 安装到已连接的 Android TV / 模拟器
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PKG="com.example.tvgame"
FLAVOR="lite"
CAP_FLAVOR="Lite"

if [[ "${1:-}" == "--full" ]]; then
  FLAVOR="full"
  CAP_FLAVOR="Full"
elif [[ "${1:-}" == "--lite" ]]; then
  FLAVOR="lite"
  CAP_FLAVOR="Lite"
fi

cd "$ROOT"

if ! command -v adb >/dev/null 2>&1; then
  echo "未找到 adb。请安装 Android platform-tools 并加入 PATH。" >&2
  exit 1
fi

echo "→ 编译 ${FLAVOR}Debug APK"
./gradlew ":app:assemble${CAP_FLAVOR}Debug"

APK_DIR="$ROOT/app/build/outputs/apk/${FLAVOR}/debug"
DEVICE_ABI="$(adb shell getprop ro.product.cpu.abi 2>/dev/null | tr -d '\r\n' || true)"
APK=""
if [[ -n "$DEVICE_ABI" && -f "$APK_DIR/app-${FLAVOR}-${DEVICE_ABI}-debug.apk" ]]; then
  APK="$APK_DIR/app-${FLAVOR}-${DEVICE_ABI}-debug.apk"
elif [[ -f "$APK_DIR/app-${FLAVOR}-universal-debug.apk" ]]; then
  APK="$APK_DIR/app-${FLAVOR}-universal-debug.apk"
else
  APK="$(ls "$APK_DIR"/app-${FLAVOR}-*-debug.apk 2>/dev/null | head -1 || true)"
fi

if [[ -z "$APK" || ! -f "$APK" ]]; then
  echo "未找到 APK: $APK_DIR" >&2
  exit 1
fi

echo "→ 已连接设备（匹配 ABI: ${DEVICE_ABI:-universal} -> $(basename "$APK")）："
adb devices -l

echo "→ 安装（覆盖升级）"
adb install -r "$APK"

echo ""
echo "完成。已安装 ${CAP_FLAVOR} 变体 ($(basename "$APK"))。"
echo "外置内容与语音分包目录: /sdcard/Android/data/${PKG}/files/content/"
