#!/usr/bin/env bash
# 将 content_pack_example 推到设备外置目录，用于真机/模拟器一键侧载测试：
# 1. 外置新增完整岛屿：「太空岛 (space)」（含 content/islands/space_island.json + 6 张 content/images/*.png|*.webp 自定义透明插画 + 3 套太空关卡 + 64 条外置苏瑶离线 MP3 语音）
# 2. 九大内置岛屿 100% 全覆盖的 10 套外置扩展课包（颜色岛×2 / 数字岛 / 逻辑岛 / 动物岛 / 交通岛 / 恐龙岛 / 蔬果岛 / 天气岛 / 音乐岛）
# 合计 1 座外置新岛 + 13 套外置选关课包 + 6 张外置自定义插画 + 64 个外置 MP3 音频文件！
#
# 用法：
#   ./scripts/push_example_content_pack.sh              # 推送外置「太空岛」（含外置 PNG/WebP 图片 + 外置 MP3）+ 九大岛全部 13 套外置课包
#   ./scripts/push_example_content_pack.sh --space      # 仅推送外置新岛「太空岛」（岛定义 + 6 张自定义插画 + 3 套关卡 + 64 条外置苏瑶 MP3）
#   ./scripts/push_example_content_pack.sh --logic      # 仅推送逻辑岛外置包
#   ./scripts/push_example_content_pack.sh --new-two    # 仅推送动物岛 / 交通岛 2 套外置包
#   ./scripts/push_example_content_pack.sh --new-five   # 仅推送动物 / 交通 / 恐龙 / 蔬果 / 天气 5 大百科岛外置包
#   ./scripts/push_example_content_pack.sh --new-three  # 仅推送恐龙岛 / 蔬果岛 / 天气岛 3 套外置包
#   ./scripts/push_example_content_pack.sh --restart    # 推送后自动 force-stop 并重启应用
#   ./scripts/push_example_content_pack.sh --clean      # 清空设备上的外置测试课包目录（恢复 9 座内置岛）
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PKG="com.example.tvgame"
MAIN_ACTIVITY="${PKG}/.MainActivity"
DEST="/sdcard/Android/data/${PKG}/files/content"
EXAMPLE="${ROOT}/content_pack_example"

PUSH_FILTER="all"
AUTO_RESTART=false
CLEAN_ONLY=false

for arg in "$@"; do
  case "$arg" in
    --space)     PUSH_FILTER="space_only" ;;
    --logic)     PUSH_FILTER="logic_only" ;;
    --new-two)   PUSH_FILTER="new_two" ;;
    --new-five)  PUSH_FILTER="new_five" ;;
    --new-three) PUSH_FILTER="new_three" ;;
    --restart)   AUTO_RESTART=true ;;
    --clean)     CLEAN_ONLY=true ;;
    *)
      echo "未知参数: $arg" >&2
      echo "支持参数: --space | --logic | --new-two | --new-five | --new-three | --restart | --clean" >&2
      exit 1
      ;;
  esac
done

if ! command -v adb >/dev/null 2>&1; then
  echo "未找到 adb，请先安装 Android platform-tools 并确保设备已连接 (adb devices)" >&2
  exit 1
fi
if [[ ! -d "$EXAMPLE" ]]; then
  echo "缺少目录: $EXAMPLE" >&2
  exit 1
fi

if [[ "$CLEAN_ONLY" == "true" ]]; then
  echo "→ 清理设备外置示例课包目录（保留 content/audio/packs/ 下已下载的苏瑶按需语音包与 content/downloads/）"
  adb shell rm -rf \
    "${DEST}/islands" \
    "${DEST}/packs" \
    "${DEST}/images" \
    "${DEST}/color_match" \
    "${DEST}/summer_pack_manifest.json"
  adb shell "find '${DEST}/audio' -maxdepth 1 -type f -delete 2>/dev/null || true"
  echo "已清理外置示例岛屿、图片、课包及顶层单文件配音，并保留已安装的按需语音分包。重启应用后恢复纯内置 9 岛。"
  exit 0
fi

push_space_island_bundle() {
  echo "→ 创建外置新岛目录 ${DEST}/islands、${DEST}/packs、${DEST}/images 与 ${DEST}/audio"
  adb shell mkdir -p "${DEST}/islands" "${DEST}/packs" "${DEST}/images" "${DEST}/audio"
  adb push "${EXAMPLE}/islands/space_island.json" \
    "${DEST}/islands/space_island.json"
  adb push "${EXAMPLE}/packs/space_rocket_voyage_pack_manifest.json" \
    "${DEST}/packs/space_rocket_voyage_pack_manifest.json"
  adb push "${EXAMPLE}/packs/space_sky_station_pack_manifest.json" \
    "${DEST}/packs/space_sky_station_pack_manifest.json"
  adb push "${EXAMPLE}/packs/space_planet_explorer_pack_manifest.json" \
    "${DEST}/packs/space_planet_explorer_pack_manifest.json"
  if [[ -d "${EXAMPLE}/images" ]]; then
    echo "→ 推送外置自定义 3D 黏土透明插画图片 (*.png / *.webp / *.jpg) 到 ${DEST}/images/"
    shopt -s nullglob
    for img in "${EXAMPLE}/images/"*.png "${EXAMPLE}/images/"*.webp "${EXAMPLE}/images/"*.jpg "${EXAMPLE}/images/"*.jpeg; do
      adb push "$img" "${DEST}/images/$(basename "$img")"
    done
    shopt -u nullglob
  fi
  if [[ -d "${EXAMPLE}/audio" ]]; then
    echo "→ 推送太空岛外置苏瑶（Serena）离线双语 MP3 语音包到 ${DEST}/audio/"
    for mp3 in "${EXAMPLE}/audio/"*.mp3; do
      if [[ -f "$mp3" ]]; then
        adb push "$mp3" "${DEST}/audio/$(basename "$mp3")"
      fi
    done
  fi
}

echo "→ 创建外置扩展目录 ${DEST}/packs"
adb shell mkdir -p "${DEST}/packs"

case "$PUSH_FILTER" in
  space_only)
    push_space_island_bundle
    ;;
  logic_only)
    echo "→ 推送逻辑岛外置扩展课包 manifest"
    adb push "${EXAMPLE}/packs/logic_bear_camp_pack_manifest.json" \
      "${DEST}/packs/logic_bear_camp_pack_manifest.json"
    ;;
  new_two)
    echo "→ 推送动物岛 / 交通岛 2 套外置扩展课包 manifest"
    for name in \
      animal_safari_pack_manifest.json \
      vehicle_mission_pack_manifest.json; do
      adb push "${EXAMPLE}/packs/${name}" "${DEST}/packs/${name}"
    done
    ;;
  new_three)
    echo "→ 推送恐龙岛 / 蔬果岛 / 天气岛 3 套外置扩展课包 manifest"
    for name in \
      dino_expedition_pack_manifest.json \
      garden_harvest_pack_manifest.json \
      weather_observatory_pack_manifest.json; do
      adb push "${EXAMPLE}/packs/${name}" "${DEST}/packs/${name}"
    done
    ;;
  new_five)
    echo "→ 推送动物岛 / 交通岛 / 恐龙岛 / 蔬果岛 / 天气岛 5 套百科岛外置扩展课包 manifest"
    for name in \
      animal_safari_pack_manifest.json \
      vehicle_mission_pack_manifest.json \
      dino_expedition_pack_manifest.json \
      garden_harvest_pack_manifest.json \
      weather_observatory_pack_manifest.json; do
      adb push "${EXAMPLE}/packs/${name}" "${DEST}/packs/${name}"
    done
    ;;
  all)
    echo "→ 创建颜色岛章节子目录并推送物品表与章节题"
    adb shell mkdir -p \
      "${DEST}/color_match/packs/summer_example" \
      "${DEST}/color_match/packs/orchard_feast"
    adb push "${EXAMPLE}/color_match/items_fruits.json" \
      "${DEST}/color_match/items_fruits.json"
    adb push "${EXAMPLE}/color_match/packs/summer_example/ch01.json" \
      "${DEST}/color_match/packs/summer_example/ch01.json"
    adb push "${EXAMPLE}/color_match/packs/orchard_feast/ch01.json" \
      "${DEST}/color_match/packs/orchard_feast/ch01.json"

    push_space_island_bundle

    echo "→ 推送全部 13 套外置选关 manifest（九大内置岛 10 套 + 外置太空岛 3 套）"
    adb push "${EXAMPLE}/summer_pack_manifest.json" \
      "${DEST}/packs/summer_pack_manifest.json"
    for manifest in "${EXAMPLE}/packs/"*_manifest.json; do
      if [[ -f "$manifest" ]]; then
        adb push "$manifest" "${DEST}/packs/$(basename "$manifest")"
      fi
    done
    ;;
esac

if [[ "$AUTO_RESTART" == "true" ]]; then
  echo "→ 自动重启 ${PKG} 以触发冷启动外置岛屿、图片与课包扫描"
  adb shell am force-stop "${PKG}"
  adb shell am start -n "${MAIN_ACTIVITY}"
fi

echo ""
echo "✅ 外置扩展侧载完成！"
echo "   - 🆕 第 10 座外置新岛：太空岛 (space) [自定义 PNG 岛标: space_astronaut_bear.png]"
echo "     ├─ 「星际火箭发射台」 (ext_space_rocket_voyage)"
echo "     ├─ 「太阳系云端空间站」 (ext_space_sky_station)"
echo "     └─ 「星际宇航员探秘」 (ext_space_planet_explorer — 100% 外置 PNG/WebP 自定义插画图元)"
echo "     （附带 6 张 content/images/ 透明插画 + 64 条 content/audio/ 外置苏瑶离线双语 MP3 直读配音）"
if [[ "$AUTO_RESTART" == "false" ]]; then
  echo "请执行以下命令重启应用（无需重装 APK）："
  echo "   adb shell am force-stop ${PKG} && adb shell am start -n ${MAIN_ACTIVITY}"
fi
echo "本机单元测试校验: ./gradlew :app:testLiteDebugUnitTest --tests com.example.tvgame.game.ExternalContentExamplePackTest"
