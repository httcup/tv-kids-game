# 3D 绘本视觉规范（魔法森林）

**[English](VISUAL_STYLE_3D.md)**

本项目的角色与场景默认用 **Compose Canvas 矢量** 绘制，不依赖位图也能呈现「立体绘本 / 粘土玩具」质感。

## 统一光源

- 主光来自 **左上**（约 10:30 方向），暖色高光、右下略深。
- 贴地阴影用 `drawPictureBookGroundShadow`（椭圆 + 径向渐隐），避免硬黑边。

## 核心 API（`ui/components/PictureBook3D.kt`）

| 函数 | 用途 |
|------|------|
| `drawClaySphere` | 水果、太阳、树冠、小熊脑袋等圆体 |
| `drawFloatingIslandPedestal` | 首页小岛卡片下的「浮岛」三层台座 |
| `drawPictureBookCloudPuff` | 体积感云朵（灰底 + 亮面） |
| `drawHillWithPaperDepth` | 远景山丘分层渐变 |
| `drawPaperSheenStrip` | `ToyFocusCard` 纸面高光 |

## 卡片积木感

`ToyFocusCard` 保留底部 7dp 「厚度层」+ `shadowElevation`，顶面叠加纸面高光，聚焦时整体上浮。

## 若后续接入 PNG/Sprite

建议：

1. 光源方向与现有 Canvas 一致（左上亮）。
2. 角色脚底保留半透明椭圆影。
3. 分辨率：TV 1080p 下主角色短边 ≥ 256px，@2x 可选。
4. 放入 `res/drawable-nodpi/`，Compose 用 `Image(painterResource(...))` 替换对应 `Cute*Illustration` 即可，**勿改** `GameCategory.icon` 的 Composable 签名。
