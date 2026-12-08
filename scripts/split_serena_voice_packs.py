#!/usr/bin/env python3
"""
Deterministic, idempotent splitter & packager for Magic Forest Quest (tvgame) Serena offline audio:
1. Partitions all 2,967 Serena MP3s + instrument samples across:
   - Tier-0 Starter (`app/src/main/res/raw/` — bundled in BOTH `lite` and `full` flavors)
   - 3 downloadable packs (`app/src/full/res/raw/` — bundled in `full`, zipped into `build/serena_voice_packs/` for `lite`):
     * `serena_zh_courses` (`serena-zh-courses-v1.zip`)
     * `serena_en_core`    (`serena-en-core-v1.zip`)
     * `serena_en_courses` (`serena-en-courses-v1.zip`)
2. Generates flavor-specific `BundledVoiceRawIds.kt` (`src/lite/` and `src/full/`) and updates
   `src/main/.../VoiceRawResources.kt` while keeping 100% of `exactZhTextToKey` & `exactEnTextToKey`
   in `src/main` so dynamic text->key resolution works for external `content/audio/` packs in `lite`.
3. Writes `app/src/main/assets/audio/serena_voice_packs.json` inheriting mirror URL topology from
   `app/src/main/assets/tts/voice_packs.json`.
"""
import hashlib
import json
import re
import shutil
import zipfile
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
MAIN_RAW_DIR = REPO / "app/src/main/res/raw"
FULL_RAW_DIR = REPO / "app/src/full/res/raw"
VOICE_RAW_KT = REPO / "app/src/main/java/com/example/tvgame/audio/VoiceRawResources.kt"
LITE_IDS_KT = REPO / "app/src/lite/java/com/example/tvgame/audio/BundledVoiceRawIds.kt"
FULL_IDS_KT = REPO / "app/src/full/java/com/example/tvgame/audio/BundledVoiceRawIds.kt"
TTS_CATALOG_JSON = REPO / "app/src/main/assets/tts/voice_packs.json"
CATALOG_JSON = REPO / "app/src/main/assets/audio/serena_voice_packs.json"
OUT_ZIP_DIR = REPO / "build/serena_voice_packs"

VOICE_CUE_KEYS = {
    "home_welcome",
    "island_color",
    "island_number",
    "island_logic",
    "island_music",
    "island_animal",
    "island_vehicle",
    "island_dino",
    "island_garden",
    "island_weather",
    "island_home",
    "color_hub_welcome",
    "number_hub_welcome",
    "logic_hub_welcome",
    "music_hub_welcome",
    "animal_hub_welcome",
    "vehicle_hub_welcome",
    "dino_hub_welcome",
    "garden_hub_welcome",
    "weather_hub_welcome",
    "mix_red_yellow",
    "mix_blue_yellow",
    "mix_red_blue",
    "feedback_great",
    "feedback_retry",
    "eye_care_sleep",
    "exit_confirm",
}

EN_STARTER_ESSENTIAL_KEYS = VOICE_CUE_KEYS | {
    "back_to_home",
    "parent_map_intro",
    "chest_open_invite",
    "home_switch_profile",
    "lang_not_supported",
    "eye_care_unlocked",
    "profile_select_intro",
    "profile_create_intro",
    "profile_gate_intro",
    "profile_manage_pick_intro",
    "profile_manage_edit_intro",
    "bridge_step_1_done",
    "bridge_step_2_done",
}

CORE_KEY_PREFIXES = (
    "home_",
    "hub_",
    "island_",
    "profile_",
    "sticker_",
    "plugin_title_",
    "bridge_",
    "peek_ears_",
    "peek_opt_",
    "sound_clue_puppy",
    "sound_clue_kitten",
    "sound_clue_duck",
    "sound_clue_sheep",
    "sound_clue_frog",
    "sound_opt_puppy_bark",
    "sound_opt_kitten_meow",
    "sound_opt_duck_quack",
    "sound_opt_sheep_baa",
    "sound_opt_frog_ribbit",
    "sound_open_puppy_bark",
    "sound_open_kitten_meow",
    "sound_open_duck_quack",
    "sound_open_sheep_baa",
    "sound_open_frog_ribbit",
    "sound_clue_rhythm_",
    "sound_opt_rhythm_",
    "sound_open_rhythm_",
    "shape_circle_",
    "shape_cir_",
    "shape_opt_",
    "music_quiz_",
    "music_opt_",
    "puzzle_bp_",
    "patch_opt_",
    "boat_make5_",
    "boat_b5_",
    "maze_shop_",
    "maze_tray_",
    "item_",
    "cm_daily_red_apple_",
    "num_daily_1_",
)

CORE_EXACT_KEYS = VOICE_CUE_KEYS | EN_STARTER_ESSENTIAL_KEYS | {
    "peek_reveal_done",
    "sound_window_intro",
    "puzzle_balloon_intro",
    "puzzle_intro_done",
    "color_orchard_shake_invite",
    "q_color_red",
    "number_barn_knock_invite",
    "number_default_quiz_prompt",
}


def is_core_raw_key(raw_key: str) -> bool:
    if raw_key in CORE_EXACT_KEYS:
        return True
    if re.fullmatch(r"num_(?:[1-9]|10)", raw_key):
        return True
    return raw_key.startswith(CORE_KEY_PREFIXES)


def classify_stem(stem: str) -> str:
    if not (stem.startswith("zh_") or stem.startswith("en_")):
        return "tier0_starter"
    lang = stem[:2]
    raw_key = stem[3:]
    if lang == "zh":
        return "tier0_starter" if is_core_raw_key(raw_key) else "serena_zh_courses"
    else:
        if raw_key in EN_STARTER_ESSENTIAL_KEYS:
            return "tier0_starter"
        return "serena_en_core" if is_core_raw_key(raw_key) else "serena_en_courses"


def extract_text_maps(kt_text: str) -> tuple[str, str]:
    zh_m = re.search(
        r"(    private val exactZhTextToKey: Map<String, String> (?:= buildMap(?:\([^)]*\))? \{.*?\n    \}|by lazy \{\n        buildMap(?:\([^)]*\))? \{.*?\n        \}\n    \}))",
        kt_text,
        flags=re.S,
    )
    en_m = re.search(
        r"(    private val exactEnTextToKey: Map<String, String> (?:= buildMap(?:\([^)]*\))? \{.*?\n    \}|by lazy \{\n        buildMap(?:\([^)]*\))? \{.*?\n        \}\n    \}))",
        kt_text,
        flags=re.S,
    )
    if not zh_m or not en_m:
        raise RuntimeError("Could not extract exactZhTextToKey / exactEnTextToKey from VoiceRawResources.kt")
    return _ensure_lazy_map_block(zh_m.group(1), "exactZhTextToKey"), _ensure_lazy_map_block(en_m.group(1), "exactEnTextToKey")


def _ensure_lazy_map_block(block: str, prop_name: str) -> str:
    if "by lazy {" in block:
        return block
    put_count = block.count("        put(")
    capacity = max(16, put_count + 16)
    inner_lines = block.splitlines()[1:-1]
    indented = "\n".join("    " + ln for ln in inner_lines)
    return (
        f"    private val {prop_name}: Map<String, String> by lazy {{\n"
        f"        buildMap(capacity = {capacity}) {{\n"
        f"{indented}\n"
        f"        }}\n"
        f"    }}"
    )


def derive_mirror_urls(zip_name: str) -> tuple[str, list[str]]:
    tts_doc = json.loads(TTS_CATALOG_JSON.read_text(encoding="utf-8"))
    ref_pack = tts_doc["packs"][0]
    primary_tpl = ref_pack["downloadUrl"].replace("piper/models/tts_zh_v1.zip", f"serena/v1/{zip_name}")
    secondary_urls = [
        u.replace("tts-packs-v1/tts_zh_v1.zip", f"serena-audio-v1/{zip_name}")
        for u in ref_pack.get("downloadUrls", [])
    ]
    return primary_tpl, secondary_urls


def render_bundled_ids_kt(stems: list[str], is_full: bool) -> str:
    flavor_label = "full (all 2,967 offline cues bundled)" if is_full else "lite (Tier-0 core starter cues bundled; expansion packs loaded from content/audio/)"
    lines = [
        "package com.example.tvgame.audio",
        "",
        "import com.example.tvgame.R",
        "",
        "/**",
        f" * Auto-generated flavor-specific [R.raw] registry for {flavor_label}.",
        " * Generated by `scripts/split_serena_voice_packs.py`.",
        " */",
        "internal object BundledVoiceRawIds {",
        f"    const val isFullBundle: Boolean = {'true' if is_full else 'false'}",
        "",
        "    val ids: Map<String, Int> = buildMap(",
        f"        capacity = {len(stems) + 8}",
        "    ) {",
    ]
    for st in stems:
        lines.append(f'        put("{st}", R.raw.{st})')
    lines += [
        "    }",
        "",
        "    fun id(resourceName: String): Int = ids[resourceName] ?: 0",
        "}",
        "",
    ]
    return "\n".join(lines)


def render_main_voice_raw_resources_kt(all_stems: list[str], zh_map_block: str, en_map_block: str) -> str:
    lines = [
        "package com.example.tvgame.audio",
        "",
        "/**",
        " * Shared voice catalog & flavor-delegated [BundledVoiceRawIds] lookup:",
        " * - `full` flavor bundles all 2,967 Serena cues directly in `res/raw/`.",
        " * - `lite` flavor bundles Tier-0 core & Day-1 starter cues in `res/raw/` and loads",
        " *   `serena_zh_courses`, `serena_en_core`, and `serena_en_courses` on demand from `content/audio/`.",
        " * - Full `exactZhTextToKey` and `exactEnTextToKey` dictionaries remain in `main` (~90 KB DEX)",
        " *   so `KidsAudioManager.speakByKey` resolves dynamic text to `<lang>_<rawKey>` before checking `content/audio/`.",
        " */",
        "object VoiceRawResources {",
        "    private val catalogNames: Set<String> by lazy {",
        f"        buildSet(capacity = {len(all_stems) + 16}) {{",
    ]
    for st in all_stems:
        lines.append(f'            add("{st}")')
    lines += [
        "        }",
        "    }",
        "",
        zh_map_block,
        "",
        en_map_block,
        "",
        "    fun id(resourceName: String): Int = BundledVoiceRawIds.id(resourceName)",
        "",
        "    fun isBundled(resourceName: String): Boolean = BundledVoiceRawIds.id(resourceName) != 0",
        "",
        "    fun isFullBundle(): Boolean = BundledVoiceRawIds.isFullBundle",
        "",
        "    fun rawKeyForText(langCode: String, text: String): String? {",
        "        val trimmed = text.trim()",
        "        if (trimmed.isEmpty()) return null",
        "        return when (langCode) {",
        '            "zh" -> exactZhTextToKey[trimmed]',
        '            "en" -> exactEnTextToKey[trimmed]',
        "            else -> null",
        "        }",
        "    }",
        "",
        "    /** Bundled `R.raw` resource names present in the current APK build flavor. */",
        "    fun allNames(): Set<String> = BundledVoiceRawIds.ids.keys",
        "",
        "    /** All 2,967 logical Serena cue names across Tier-0 core + downloadable packs. */",
        "    fun allCatalogNames(): Set<String> = catalogNames",
        "}",
        "",
    ]
    return "\n".join(lines)


def build_deterministic_zip(zip_path: Path, files: list[Path]) -> tuple[int, str]:
    zip_path.parent.mkdir(parents=True, exist_ok=True)
    tmp_path = zip_path.with_suffix(".zip.tmp")
    if tmp_path.exists():
        tmp_path.unlink()
    with zipfile.ZipFile(tmp_path, mode="w", compression=zipfile.ZIP_STORED) as zf:
        for f in sorted(files, key=lambda p: p.name):
            zi = zipfile.ZipInfo(filename=f.name, date_time=(2026, 12, 1, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_STORED
            zi.external_attr = 0o644 << 16
            zf.writestr(zi, f.read_bytes())
    tmp_path.replace(zip_path)
    digest = hashlib.sha256(zip_path.read_bytes()).hexdigest()
    return zip_path.stat().st_size, digest


def main():
    MAIN_RAW_DIR.mkdir(parents=True, exist_ok=True)
    FULL_RAW_DIR.mkdir(parents=True, exist_ok=True)

    by_stem: dict[str, Path] = {}
    for d in (FULL_RAW_DIR, MAIN_RAW_DIR):
        for p in sorted(d.glob("*.mp3")):
            by_stem[p.stem] = p

    if len(by_stem) != 2967:
        raise RuntimeError(f"Expected 2,967 total Serena + instrument MP3s, found {len(by_stem)}")

    kt_original = VOICE_RAW_KT.read_text(encoding="utf-8")
    zh_map_block, en_map_block = extract_text_maps(kt_original)

    buckets: dict[str, list[str]] = {
        "tier0_starter": [],
        "serena_zh_courses": [],
        "serena_en_core": [],
        "serena_en_courses": [],
    }
    for stem in sorted(by_stem):
        buckets[classify_stem(stem)].append(stem)

    starter_set = set(buckets["tier0_starter"])
    for stem, src_path in sorted(by_stem.items()):
        target_dir = MAIN_RAW_DIR if stem in starter_set else FULL_RAW_DIR
        target_path = target_dir / f"{stem}.mp3"
        other_dir = FULL_RAW_DIR if stem in starter_set else MAIN_RAW_DIR
        other_path = other_dir / f"{stem}.mp3"
        if src_path.resolve() != target_path.resolve():
            shutil.move(str(src_path), str(target_path))
        if other_path.exists() and other_path.resolve() != target_path.resolve():
            other_path.unlink()

    all_stems = sorted(by_stem.keys())
    starter_stems = sorted(buckets["tier0_starter"])

    LITE_IDS_KT.parent.mkdir(parents=True, exist_ok=True)
    FULL_IDS_KT.parent.mkdir(parents=True, exist_ok=True)
    LITE_IDS_KT.write_text(render_bundled_ids_kt(starter_stems, is_full=False), encoding="utf-8")
    FULL_IDS_KT.write_text(render_bundled_ids_kt(all_stems, is_full=True), encoding="utf-8")
    VOICE_RAW_KT.write_text(
        render_main_voice_raw_resources_kt(all_stems, zh_map_block, en_map_block),
        encoding="utf-8",
    )

    OUT_ZIP_DIR.mkdir(parents=True, exist_ok=True)
    pack_specs = [
        (
            "serena_zh_courses",
            "zh",
            "courses",
            1,
            "serena-zh-courses-v1.zip",
            {"zh": "苏瑶中文 · 九岛完整课程语音包", "en": "Serena Chinese · Full 9-Island Courses"},
            {"zh": "覆盖九大主题岛全部关卡题干、引导与选项真人级离线配音", "en": "All in-level prompts, guides, and option voices in Chinese"},
        ),
        (
            "serena_en_core",
            "en",
            "core",
            1,
            "serena-en-core-v1.zip",
            {"zh": "苏瑶英文 · 全局导航与首日核心包", "en": "Serena English · Global UI & Starter Pack"},
            {"zh": "覆盖英文首页、17枚百宝箱贴纸、全部选关卡片标题与首日体验课", "en": "English Home, 17 stickers, all level titles, and Day 1 lessons"},
        ),
        (
            "serena_en_courses",
            "en",
            "courses",
            2,
            "serena-en-courses-v1.zip",
            {"zh": "苏瑶英文 · 九岛完整课程语音包", "en": "Serena English · Full 9-Island Courses"},
            {"zh": "覆盖九大主题岛全部英文关卡题干、引导与选项真人级离线配音", "en": "All in-level prompts, guides, and option voices in English"},
        ),
    ]

    catalog_packs = []
    for pack_id, lang_code, tier, priority, zip_name, title_i18n, subtitle_i18n in pack_specs:
        stems = buckets[pack_id]
        mp3_files = [FULL_RAW_DIR / f"{s}.mp3" for s in stems]
        zip_out = OUT_ZIP_DIR / zip_name
        size_bytes, sha256_hex = build_deterministic_zip(zip_out, mp3_files)
        sample_files = [f"{stems[0]}.mp3", f"{stems[-1]}.mp3"] if stems else []
        primary_url, secondary_urls = derive_mirror_urls(zip_name)
        catalog_packs.append(
            {
                "packId": pack_id,
                "languageCode": lang_code,
                "tier": tier,
                "priority": priority,
                "version": 1,
                "zipFileName": zip_name,
                "fileCount": len(mp3_files),
                "sizeBytes": size_bytes,
                "sha256": sha256_hex,
                "sampleFiles": sample_files,
                "title": title_i18n,
                "subtitle": subtitle_i18n,
                "downloadUrl": primary_url,
                "downloadUrls": secondary_urls,
            }
        )

    starter_bytes = sum((MAIN_RAW_DIR / f"{s}.mp3").stat().st_size for s in starter_stems)
    catalog_doc = {
        "schemaVersion": 1,
        "notes": "Lite APK bundles Tier-0 starter audio in res/raw and downloads language/course Serena MP3 packs into files/content/audio/packs/<packId>/ by racing Aliyun OSS against GitHub Release serena-audio-v1.",
        "bundledStarter": {
            "fileCount": len(starter_stems),
            "sizeBytes": starter_bytes,
        },
        "packs": catalog_packs,
    }
    CATALOG_JSON.parent.mkdir(parents=True, exist_ok=True)
    CATALOG_JSON.write_text(json.dumps(catalog_doc, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    print(f"[OK] Tier-0 Starter (app/src/main/res/raw): {len(starter_stems)} files, {starter_bytes / 1048576:.2f} MiB")
    for p in catalog_packs:
        print(
            f"[OK] {p['packId']:18s} -> {p['zipFileName']:26s} | "
            f"{p['fileCount']:4d} files | {p['sizeBytes'] / 1048576:6.2f} MiB | sha256={p['sha256'][:16]}..."
        )
    print(f"[OK] Wrote {LITE_IDS_KT.relative_to(REPO)}, {FULL_IDS_KT.relative_to(REPO)}, {VOICE_RAW_KT.relative_to(REPO)}, and {CATALOG_JSON.relative_to(REPO)}")


if __name__ == "__main__":
    main()
