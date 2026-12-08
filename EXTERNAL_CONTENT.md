# External Islands, Custom Images (`PNG`/`WebP`), Course Packs & Sharded `O(1)` Serena Audio Packs

**[简体中文](EXTERNAL_CONTENT.zh-CN.md)**

Magic Forest Quest supports full hot-extensibility from the app's **private external directory** (`Android/data/com.example.tvgame/files/content/`) paired with **`lite` / `full` Gradle product flavors + ABI splits**:
1. **External Whole-Island Expansion (10th+ Islands)**: Drop `*.json` into `content/islands/` (or embed `"island": { ... }` inside a pack manifest). When total islands exceed 9, `HomeIslandScreen` automatically activates **D-pad `3 × 3` cross-page navigation** (`◀ Islands 1/2 ▶`).
2. **External Custom Illustrations (`content/images/*.png`, `*.webp`, `*.jpg`)**: Drop transparent `.png` or `.webp` illustrations into `content/images/`. External island Home icons, CategoryHub level cards, all 5 Montessori 3-Act encyclopedia engines, and `color_match` item catalogs render external bitmaps directly—backed by TV memory-safe power-of-2 `BitmapFactory` downsampling (`<= 512px`), a `16 MB LruCache`, and `lastModified` hot-reload invalidation.
3. **Sharded `O(1)` External MP3 Voice Playback (`content/audio/` & `content/audio/packs/`)**:
   - `ExternalContentStorage` maintains an in-memory `O(1)` `HashMap<String, File>` audio snapshot (with a 2,000 ms `stat()` throttle so rapid D-pad navigation performs zero main-thread disk `stat()` calls), scanning `content/audio/packs/<packId>/*.mp3` first and allowing root `content/audio/*.mp3` files to override.
   - The default **`lite` flavor** bundles `580` Tier-0 starter cues (`11.12 MiB`) and fetches the remaining `2,387` Serena cues on demand (`serena_zh_courses`, `serena_en_core`, `serena_en_courses`) via Aliyun OSS + GitHub Release 32KB range-probe racing (or offline staged ZIPs in `content/downloads/`), manageable from **Parent Center -> 🔊 Voice Packs**. The **`full` flavor** bundles all `2,967` cues (`66.84 MiB`) for 100% zero-download offline deployments.
4. **External Course Packs & Built-In Overrides**: Drop `*_manifest.json` into `content/packs/` for new hub cards across any built-in or external island.

## Device Storage Layout

```text
/sdcard/Android/data/com.example.tvgame/files/content/
├── islands/    # External island definitions (e.g., space_island.json -> 10th "Space Island")
├── images/     # External custom transparent illustrations (*.png / *.webp / *.jpg, 6 Space Island clay artworks)
├── packs/      # External course manifests (13 official example packs across all 10 islands)
├── downloads/  # Optional offline staged Serena ZIP packs (serena-zh-courses-v1.zip, etc.)
└── audio/      # Direct external MP3 audio root (highest override priority, 64 Serena MP3s for Space Island)
    └── packs/  # Sharded on-demand Serena packs indexed in O(1) memory
        ├── serena_zh_courses/  # 945 MP3s (25.60 MiB)
        ├── serena_en_core/     # 497 MP3s (8.14 MiB)
        └── serena_en_courses/  # 945 MP3s (22.28 MiB)
```

## Build Flavors & ABI Splits

```bash
# Run unit tests across both Lite and Full flavors
./gradlew :app:testLiteDebugUnitTest :app:testFullDebugUnitTest

# Build per-ABI & universal APKs for Lite (on-demand voice packs) and Full (all 2,967 MP3s bundled)
./gradlew :app:assembleLiteRelease :app:assembleFullRelease -Ptvgame.signReleaseWithDebugKey=true

# Re-partition MP3s and regenerate deterministic Serena ZIP archives + serena_voice_packs.json
python3 scripts/split_serena_voice_packs.py
```

## One-Command ADB Sideload Script

```bash
# 1. Push only the new external 10th island "Space Island" (island JSON + 6 PNG/WebP images + 3 packs + 64 external MP3s)
./scripts/push_example_content_pack.sh --space --restart

# 2. Push Space Island + all 13 external course packs, custom images, and external audio across all 10 islands
./scripts/push_example_content_pack.sh --restart

# 3. Clean all external packs, images, and audio to restore the 9 built-in islands
./scripts/push_example_content_pack.sh --clean
```
