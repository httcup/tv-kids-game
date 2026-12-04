# 3D picture-book visual style (Magic Forest)

**[简体中文](VISUAL_STYLE_3D.zh-CN.md)**

Characters and scenes are drawn with **Compose Canvas** vectors by default — no bitmaps required for a clay / picture-book 3D feel.

## Unified light

- Key light from the **upper left** (~10:30), warm highlights, slightly deeper toward lower right.
- Ground contact uses `drawPictureBookGroundShadow` (ellipse + radial fade), not hard black edges.

## Core APIs (`ui/components/PictureBook3D.kt`)

| Function | Use |
|----------|-----|
| `drawClaySphere` | Fruit, sun, tree tops, bear heads, etc. |
| `drawFloatingIslandPedestal` | Three-layer “floating island” under home cards |
| `drawPictureBookCloudPuff` | Volumetric clouds (gray base + bright face) |
| `drawHillWithPaperDepth` | Layered gradient hills |
| `drawPaperSheenStrip` | Paper highlight on `ToyFocusCard` |

## Card “block” look

`ToyFocusCard` keeps a 7dp bottom “thickness” layer + `shadowElevation`; paper sheen on top; lifts when focused.

## If you add PNG sprites later

1. Match light direction (bright upper left).
2. Soft elliptical shadow under characters.
3. At 1080p TV, main character short edge ≥ 256px; optional @2x.
4. Put assets in `res/drawable-nodpi/`; swap into `Cute*Illustration` with `Image(painterResource(...))` — **do not change** `GameCategory.icon` composable signatures.
