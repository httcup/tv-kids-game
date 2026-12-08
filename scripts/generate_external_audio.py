#!/usr/bin/env python3
"""
Discover all audio keys and bilingual ({zh, en}) spoken lines from an external content
folder (e.g. `generated_content/` or `content_pack_example/`) and prepare companion
audio files at `<content_dir>/audio/<lang>_<audioKey>.mp3` (ready to push to
`/sdcard/Android/data/com.example.tvgame/files/content/audio/`).

Supported workflows / backends (ask the user which method they prefer first!):
  1. `edge`   : Free zero-key cloud neural TTS via `edge-tts` (`pip install edge-tts`),
                default gentle kids voices `zh-CN-XiaoxiaoNeural` & `en-US-AnaNeural`.
  2. `cmd`    : Any cloud TTS API / CLI / SDK (OpenAI, ElevenLabs, Aliyun DashScope
                CosyVoice/Qwen-TTS, Azure, Volcengine, etc.) via `--cmd-template`.
                Receives env vars: TVGAME_TTS_LANG, TVGAME_TTS_KEY, TVGAME_TTS_TEXT,
                TVGAME_TTS_OUT (raw audio path before ffmpeg normalization).
  3. `import` : Import user-recorded or pre-downloaded audio files (`.mp3`, `.m4a`,
                `.wav`, `.ogg`, `.aac`) from a folder or JSON map (`--import-src`),
                rename to `<lang>_<audioKey>.mp3`, and normalize via `ffmpeg`.
  4. `qwen3`  : Local offline `Qwen3-TTS-12Hz-1.7B` (`llama-tts`) with the built-in
                `Serena` (苏瑶) reference voice (`scripts/voices/serena_suyao_ref.wav`).
  5. `say`    : Fast offline macOS `say` (`Tingting` / `Samantha`) system voice.

Inspection & planning flags:
  - `--dry-run`           : Print all discovered `<lang>_<audioKey>` items & status.
  - `--export-plan FILE`  : Write structured JSON plan of all required audio files,
                            texts, and target device paths for external download/recording.
"""

import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

VALID_RAW_KEY_RE = re.compile(r"^[a-z][a-z0-9_]*$")
DEVICE_AUDIO_DIR = "/sdcard/Android/data/com.example.tvgame/files/content/audio"
IMPORT_EXTS = (".mp3", ".wav", ".m4a", ".ogg", ".aac", ".flac", ".aiff")


def clean_tts_text(text: str, is_en: bool, backend: str = "qwen3") -> str:
    t = (
        text.replace("——", "，")
        .replace("—", ", ")
        .replace("…", "，")
        .replace("「", "")
        .replace("」", "")
        .replace("【", "")
        .replace("】", "")
        .replace("·", "，")
    )
    if is_en:
        t = re.sub(r"(\d+)\s*×\s*(\d+)", r"\1 by \2", t)
        t = t.replace("&", " and ")
        t = t.replace("–", " to ")
        if backend == "say":
            t = re.sub(r"\bOK\b", "O K", t)
        else:
            t = re.sub(r"\bO\s+K\b", "OK", t)
        t = re.sub(r"\s+", " ", t)
    else:
        t = re.sub(r"(\d+)\s*×\s*(\d+)", r"\1乘\2", t)
        t = t.replace("–", "到")
    return t.strip()


def extract_zh_en(loc_obj) -> tuple:
    if not isinstance(loc_obj, dict):
        return "", ""
    zh = str(loc_obj.get("zh") or loc_obj.get("en") or "").strip()
    en = str(loc_obj.get("en") or loc_obj.get("zh") or "").strip()
    return zh, en


class CueCollector:
    def __init__(self):
        self.cues = {}
        self.warnings = []

    def add(self, key: str, loc_obj, source_rel: str):
        k = (key or "").strip()
        if not k:
            return
        if not VALID_RAW_KEY_RE.match(k):
            self.warnings.append(f"[{source_rel}] Invalid audioKey '{k}' (must match ^[a-z][a-z0-9_]*$)")
            return
        zh, en = extract_zh_en(loc_obj)
        if not zh and not en:
            self.warnings.append(f"[{source_rel}] Missing localized text for audioKey '{k}'")
            return
        if k not in self.cues:
            self.cues[k] = (zh, en, source_rel)

    def collect_island_obj(self, obj: dict, fallback_id: str, source_rel: str):
        island_id = str(obj.get("id") or obj.get("categoryId") or fallback_id).strip().lower()
        if not island_id:
            return
        v_key = str(obj.get("voiceAudioKey") or obj.get("voiceRawKey") or "").strip()
        v_loc = obj.get("voicePrompt") or obj.get("title")
        if v_key and v_loc:
            self.add(v_key, v_loc, source_rel)
        elif obj.get("voicePrompt"):
            self.add(f"ext_island_{island_id}", v_loc, source_rel)

        h_key = str(obj.get("hubWelcomeAudioKey") or obj.get("hubWelcomeRawKey") or "").strip()
        h_loc = obj.get("hubWelcomeVoice")
        if h_key and h_loc:
            self.add(h_key, h_loc, source_rel)
        elif h_loc:
            self.add(f"ext_{island_id}_hub_welcome", h_loc, source_rel)

    def collect_items_and_questions(self, data: dict, source_rel: str):
        for item in data.get("items", []) if isinstance(data.get("items"), list) else []:
            if not isinstance(item, dict):
                continue
            akey = str(item.get("audioKey") or "").strip()
            loc = item.get("spokenLabel") or item.get("itemName")
            if akey and loc:
                self.add(akey, loc, source_rel)

        q_lists = []
        if isinstance(data.get("questions"), list):
            q_lists.append(data["questions"])
        for ch in data.get("chapters", []) if isinstance(data.get("chapters"), list) else []:
            if isinstance(ch, dict) and isinstance(ch.get("questions"), list):
                q_lists.append(ch["questions"])

        for q_list in q_lists:
            for q in q_list:
                if not isinstance(q, dict):
                    continue
                pkey = str(q.get("promptAudioKey") or "").strip()
                loc = q.get("spokenPrompt") or q.get("promptText")
                if pkey and loc:
                    self.add(pkey, loc, source_rel)

    def collect_manifest(self, content_dir: Path, mf_path: Path):
        rel = mf_path.relative_to(content_dir).as_posix()
        data = json.loads(mf_path.read_text(encoding="utf-8"))

        if isinstance(data.get("island"), dict):
            fallback_cat = (data.get("plugin") or {}).get("categoryId") or data.get("categoryId") or "custom"
            self.collect_island_obj(data["island"], str(fallback_cat), rel)

        plugin = data.get("plugin") if isinstance(data.get("plugin"), dict) else None
        if plugin:
            pid = str(plugin.get("id") or plugin.get("pluginId") or "").strip().lower()
            if pid and isinstance(plugin.get("title"), dict):
                self.add(f"plugin_title_{pid}", plugin["title"], rel)

        intro = data.get("intro") if isinstance(data.get("intro"), dict) else None
        if intro:
            for key_field, text_field in (
                ("inviteAudioKey", "inviteVoice"),
                ("revealAudioKey", "revealVoice"),
                ("step1AudioKey", "step1Voice"),
                ("step2AudioKey", "step2Voice"),
            ):
                if intro.get(key_field) and intro.get(text_field):
                    self.add(str(intro[key_field]), intro[text_field], rel)

        for rnd in data.get("rounds", []) if isinstance(data.get("rounds"), list) else []:
            if not isinstance(rnd, dict):
                continue
            pkey = str(rnd.get("promptAudioKey") or "").strip()
            ploc = rnd.get("spokenPrompt") or rnd.get("promptTitle")
            if pkey and ploc:
                self.add(pkey, ploc, rel)
            for opt in rnd.get("options", []) if isinstance(rnd.get("options"), list) else []:
                if isinstance(opt, dict):
                    okey = str(opt.get("audioKey") or "").strip()
                    oloc = opt.get("spokenName") or opt.get("label")
                    if okey and oloc:
                        self.add(okey, oloc, rel)

        self.collect_items_and_questions(data, rel)

        items_asset = str(data.get("itemsAsset") or "").strip()
        if items_asset:
            ext_items = content_dir / items_asset
            if ext_items.is_file():
                self.collect_items_and_questions(
                    json.loads(ext_items.read_text(encoding="utf-8")),
                    ext_items.relative_to(content_dir).as_posix(),
                )

        for ch in data.get("chapters", []) if isinstance(data.get("chapters"), list) else []:
            if not isinstance(ch, dict):
                continue
            q_asset = str(ch.get("questionsAsset") or "").strip()
            if q_asset:
                ext_q = content_dir / q_asset
                if ext_q.is_file():
                    self.collect_items_and_questions(
                        json.loads(ext_q.read_text(encoding="utf-8")),
                        ext_q.relative_to(content_dir).as_posix(),
                    )


def discover_external_cues(content_dir: Path) -> CueCollector:
    collector = CueCollector()
    islands_dir = content_dir / "islands"
    if islands_dir.is_dir():
        for jf in sorted(islands_dir.glob("*.json")):
            fallback_id = jf.name.removesuffix("_island.json").removesuffix(".json")
            data = json.loads(jf.read_text(encoding="utf-8"))
            collector.collect_island_obj(data, fallback_id, jf.relative_to(content_dir).as_posix())

    manifests = list(sorted(content_dir.glob("*_manifest.json")))
    packs_dir = content_dir / "packs"
    if packs_dir.is_dir():
        manifests.extend(sorted(packs_dir.glob("*_manifest.json")))

    for mf in manifests:
        collector.collect_manifest(content_dir, mf)

    return collector


def find_optional_binary(name: str) -> str:
    for prefix in (Path("/opt/homebrew/bin"), Path("/usr/local/bin")):
        cand = prefix / name
        if cand.is_file() and os.access(cand, os.X_OK):
            return str(cand)
    return shutil.which(name) or ""


def resolve_binary(name: str, hint: str = "") -> str:
    found = find_optional_binary(name)
    if found:
        return found
    extra = f" ({hint})" if hint else ""
    raise FileNotFoundError(f"Required binary '{name}' not found{extra}.")


def discover_local_qwen3_gguf(repo_root: Path):
    env_m = os.environ.get("QWEN3_TTS_MODEL", "").strip()
    env_mm = os.environ.get("QWEN3_TTS_MMPROJ", "").strip()
    if env_m and env_mm and Path(env_m).is_file() and Path(env_mm).is_file():
        return Path(env_m), Path(env_mm)

    home = Path.home()
    roots = [
        repo_root / ".models",
        Path.cwd() / ".models",
        home / "Library/Caches/llama.cpp",
        home / ".cache/llama.cpp",
    ]
    for r in roots:
        if not r.is_dir():
            continue
        models = sorted(
            [p for p in r.rglob("*Qwen3-TTS-12Hz-1.7B*Q8_0*.gguf") if "mmproj" not in p.name.lower()]
            or [p for p in r.rglob("*Qwen3-TTS-12Hz-1.7B*.gguf") if "mmproj" not in p.name.lower()]
        )
        mmprojs = sorted(
            [p for p in r.rglob("*mmproj*Qwen3-TTS-12Hz-1.7B*Q8_0*.gguf")]
            or [p for p in r.rglob("*mmproj*Qwen3-TTS-12Hz-1.7B*.gguf")]
        )
        if models and mmprojs:
            return models[-1], mmprojs[-1]
    return None, None


def finalize_audio_file(ffmpeg_bin: str, src_audio: Path, dst_mp3: Path):
    """
    Normalize to 24 kHz mono 48 kbps MP3 (-16 LUFS + 70 ms anti-clipping tail silence)
    when ffmpeg is available; if ffmpeg is unavailable and src_audio is already MP3/OGG/WAV/M4A,
    copy directly using its native supported extension so the TV can still play it.
    """
    dst_mp3.parent.mkdir(parents=True, exist_ok=True)
    if not ffmpeg_bin:
        ext = src_audio.suffix.lower()
        if ext == ".mp3":
            shutil.copy2(src_audio, dst_mp3)
            return dst_mp3
        if ext in (".ogg", ".wav", ".m4a"):
            alt_dst = dst_mp3.with_suffix(ext)
            shutil.copy2(src_audio, alt_dst)
            return alt_dst
        raise RuntimeError(
            f"ffmpeg is required to convert '{src_audio.name}' to MP3 (install via: brew install ffmpeg)"
        )

    tmp_mp3 = dst_mp3.with_suffix(".tmp.mp3")
    try:
        for af in (
            "loudnorm=I=-16:TP=-1.5:LRA=11,apad=pad_dur=0.07",
            "apad=pad_dur=0.07",
        ):
            cmd = [
                ffmpeg_bin,
                "-nostdin",
                "-y",
                "-loglevel",
                "error",
                "-i",
                str(src_audio),
                "-af",
                af,
                "-ac",
                "1",
                "-ar",
                "24000",
                "-c:a",
                "libmp3lame",
                "-b:a",
                "48k",
                str(tmp_mp3),
            ]
            r = subprocess.run(cmd, capture_output=True)
            if r.returncode == 0 and tmp_mp3.is_file() and tmp_mp3.stat().st_size > 250:
                os.replace(tmp_mp3, dst_mp3)
                return dst_mp3
        raise RuntimeError(f"ffmpeg failed for {src_audio}")
    finally:
        if tmp_mp3.exists():
            tmp_mp3.unlink(missing_ok=True)


def synth_one_edge(
    ffmpeg_bin: str,
    zh_voice: str,
    en_voice: str,
    lang: str,
    text: str,
    dst_mp3: Path,
):
    clean = clean_tts_text(text, is_en=(lang == "en"), backend="edge")
    voice = zh_voice if lang == "zh" else en_voice
    edge_cli = find_optional_binary("edge-tts")
    with tempfile.TemporaryDirectory(prefix="ext_edge_") as tmpd:
        raw_mp3 = Path(tmpd) / "raw.mp3"
        if edge_cli:
            cmd = [edge_cli, "--voice", voice, "--text", clean, "--write-media", str(raw_mp3)]
        else:
            cmd = [
                sys.executable,
                "-m",
                "edge_tts",
                "--voice",
                voice,
                "--text",
                clean,
                "--write-media",
                str(raw_mp3),
            ]
        r = subprocess.run(cmd, capture_output=True)
        if r.returncode != 0 or not raw_mp3.is_file() or raw_mp3.stat().st_size < 200:
            err = (r.stderr or b"").decode("utf-8", errors="replace").strip()
            raise RuntimeError(
                f"edge-tts failed (install via `pip install edge-tts`): {err}"
            )
        finalize_audio_file(ffmpeg_bin, raw_mp3, dst_mp3)


def synth_one_custom_cmd(
    ffmpeg_bin: str,
    cmd_template: str,
    lang: str,
    key: str,
    text: str,
    dst_mp3: Path,
):
    clean = clean_tts_text(text, is_en=(lang == "en"), backend="cmd")
    with tempfile.TemporaryDirectory(prefix="ext_cmd_") as tmpd:
        raw_out = Path(tmpd) / f"{lang}_{key}_raw.mp3"
        env = dict(os.environ)
        env["TVGAME_TTS_LANG"] = lang
        env["TVGAME_TTS_KEY"] = key
        env["TVGAME_TTS_TEXT"] = clean
        env["TVGAME_TTS_OUT"] = str(raw_out)
        r = subprocess.run(cmd_template, shell=True, env=env, capture_output=True)
        if r.returncode != 0:
            err = (r.stderr or b"").decode("utf-8", errors="replace").strip()
            raise RuntimeError(f"Custom TTS command failed for {lang}_{key}: {err}")
        candidates = [p for p in Path(tmpd).iterdir() if p.is_file() and p.stat().st_size > 100]
        src_file = raw_out if raw_out.is_file() else (candidates[0] if candidates else None)
        if not src_file:
            raise RuntimeError(
                f"Custom TTS command did not write output to $TVGAME_TTS_OUT ({raw_out})"
            )
        finalize_audio_file(ffmpeg_bin, src_file, dst_mp3)


def load_import_index(import_src: Path) -> dict:
    """
    Build a lookup map from `<lang>_<key>` (or `<key>`) -> source Path.
    `import_src` can be either:
      - a directory containing `<lang>_<key>.(mp3|m4a|wav|ogg|aac|...)` files, or
      - a JSON mapping `{ "zh_ext_space_hub_welcome": "/path/to/recording.m4a", ... }`.
    """
    if import_src.is_file():
        raw_map = json.loads(import_src.read_text(encoding="utf-8"))
        base = import_src.parent
        out = {}
        for k, v in raw_map.items():
            stem = Path(str(k).strip().lower()).stem
            p = Path(v)
            if not p.is_absolute():
                p = (base / p).resolve()
            out[stem] = p
        return out

    if import_src.is_dir():
        out = {}
        for f in sorted(import_src.rglob("*")):
            if f.is_file() and f.suffix.lower() in IMPORT_EXTS:
                out[f.stem.lower()] = f
        return out

    raise FileNotFoundError(f"--import-src not found: {import_src}")


def synth_one_qwen3(
    llama_tts_bin: str,
    ffmpeg_bin: str,
    model_args: list,
    speaker_ref: Path,
    lang: str,
    text: str,
    dst_mp3: Path,
):
    clean = clean_tts_text(text, is_en=(lang == "en"), backend="qwen3")
    max_tokens = max(72, min(320, len(clean) * 10 + 56))
    with tempfile.TemporaryDirectory(prefix="ext_qwen3_") as tmpd:
        wav_out = Path(tmpd) / "utt.wav"
        for attempt, (temp, ngl) in enumerate(((0.78, "99"), (0.68, "99"), (0.65, "0"))):
            prompt_t = clean
            if attempt > 0 and len(prompt_t) <= 2 and prompt_t[-1] not in "。！？.!?":
                prompt_t += "。" if lang == "zh" else "."
            cmd = [
                llama_tts_bin,
                *model_args,
                "-ngl",
                ngl,
                "-c",
                "512",
                "-n",
                str(max_tokens),
                "--temp",
                f"{temp:.2f}",
                "--top-k",
                "50",
                "--tts-lang",
                lang,
                "--tts-speaker-file",
                str(speaker_ref),
                "-p",
                prompt_t,
                "-o",
                str(wav_out),
            ]
            r = subprocess.run(cmd, capture_output=True, timeout=600)
            if r.returncode == 0 and wav_out.is_file() and wav_out.stat().st_size > 2000:
                finalize_audio_file(ffmpeg_bin, wav_out, dst_mp3)
                return
        raise RuntimeError(f"Qwen3-TTS failed for [{lang}] {clean!r}")


def synth_one_macos_say(ffmpeg_bin: str, lang: str, text: str, dst_mp3: Path):
    say_bin = shutil.which("say")
    if not say_bin:
        raise FileNotFoundError("macOS 'say' command is not available on this platform.")
    clean = clean_tts_text(text, is_en=(lang == "en"), backend="say")
    voice = "Tingting" if lang == "zh" else "Samantha"
    with tempfile.TemporaryDirectory(prefix="ext_say_") as tmpd:
        aiff_out = Path(tmpd) / "utt.aiff"
        r = subprocess.run([say_bin, "-v", voice, "-o", str(aiff_out), clean], capture_output=True)
        if r.returncode != 0 or not aiff_out.is_file():
            r2 = subprocess.run([say_bin, "-o", str(aiff_out), clean], capture_output=True)
            if r2.returncode != 0 or not aiff_out.is_file():
                raise RuntimeError(f"macOS say failed for [{lang}] {clean!r}")
        finalize_audio_file(ffmpeg_bin, aiff_out, dst_mp3)


def main():
    repo_root = Path(__file__).resolve().parent.parent
    parser = argparse.ArgumentParser(
        description="Discover, import, or synthesize companion audio (<content_dir>/audio/<lang>_<key>.mp3)."
    )
    parser.add_argument(
        "content_dir",
        nargs="?",
        default="generated_content",
        help="External content root directory (default: generated_content)",
    )
    parser.add_argument(
        "--backend",
        choices=["edge", "cmd", "import", "qwen3", "say"],
        default="qwen3",
        help="Audio source: edge (free cloud Edge-TTS), cmd (any cloud API/SDK), import (existing recordings/downloads), qwen3 (local Serena GGUF), or say (macOS)",
    )
    parser.add_argument(
        "--zh-voice",
        default="zh-CN-XiaoxiaoNeural",
        help="Chinese voice ID for --backend edge (default: zh-CN-XiaoxiaoNeural)",
    )
    parser.add_argument(
        "--en-voice",
        default="en-US-AnaNeural",
        help="English voice ID for --backend edge (default: en-US-AnaNeural)",
    )
    parser.add_argument(
        "--cmd-template",
        default="",
        help="Shell command for --backend cmd (reads $TVGAME_TTS_LANG, $TVGAME_TTS_KEY, $TVGAME_TTS_TEXT, writes $TVGAME_TTS_OUT)",
    )
    parser.add_argument(
        "--import-src",
        type=Path,
        default=None,
        help="Directory of user audio files or JSON mapping file for --backend import",
    )
    parser.add_argument(
        "--hf-repo",
        default="ggml-org/Qwen3-TTS-12Hz-1.7B-Base-GGUF:Q8_0",
    )
    parser.add_argument(
        "--speaker-ref",
        type=Path,
        default=repo_root / "scripts/voices/serena_suyao_ref.wav",
    )
    parser.add_argument("--only-keys", default="")
    parser.add_argument("--only-prefix", default="")
    parser.add_argument("--langs", default="zh,en")
    parser.add_argument("--force", action="store_true")
    parser.add_argument("--dry-run", action="store_true")
    parser.add_argument(
        "--export-plan",
        type=Path,
        default=None,
        help="Export JSON checklist of all required audio files, texts, and target device paths",
    )
    args = parser.parse_args()

    content_dir = Path(args.content_dir).resolve()
    if not content_dir.is_dir():
        print(f"Error: content directory not found: {content_dir}", file=sys.stderr)
        sys.exit(1)

    collector = discover_external_cues(content_dir)
    for w in collector.warnings:
        print(f"WARN: {w}", file=sys.stderr)

    only_keys = {k.strip() for k in args.only_keys.split(",") if k.strip()}
    langs = [l.strip() for l in args.langs.split(",") if l.strip() in ("zh", "en")]
    if not langs:
        print("Error: --langs must include zh and/or en", file=sys.stderr)
        sys.exit(1)

    selected = []
    for key in sorted(collector.cues.keys()):
        if only_keys and key not in only_keys:
            continue
        if args.only_prefix and not key.startswith(args.only_prefix):
            continue
        zh, en, src_rel = collector.cues[key]
        selected.append((key, zh, en, src_rel))

    out_audio_dir = content_dir / "audio"
    print(
        f"Discovered {len(collector.cues)} external audio keys in {content_dir} "
        f"(selected={len(selected)}, langs={','.join(langs)}, out={out_audio_dir})"
    )

    if args.export_plan:
        plan_items = []
        for key, zh, en, src_rel in selected:
            for lang in langs:
                fname = f"{lang}_{key}.mp3"
                local_file = out_audio_dir / fname
                plan_items.append(
                    {
                        "audioKey": key,
                        "lang": lang,
                        "filename": fname,
                        "localStagePath": str(local_file),
                        "deviceTargetPath": f"{DEVICE_AUDIO_DIR}/{fname}",
                        "text": zh if lang == "zh" else en,
                        "sourceJson": src_rel,
                        "existsLocally": local_file.is_file() and local_file.stat().st_size > 250,
                    }
                )
        args.export_plan.parent.mkdir(parents=True, exist_ok=True)
        args.export_plan.write_text(
            json.dumps(
                {
                    "contentDir": str(content_dir),
                    "localAudioDir": str(out_audio_dir),
                    "deviceAudioDir": DEVICE_AUDIO_DIR,
                    "totalFiles": len(plan_items),
                    "items": plan_items,
                },
                ensure_ascii=False,
                indent=2,
            )
            + "\n",
            encoding="utf-8",
        )
        print(f"Exported audio checklist ({len(plan_items)} files) -> {args.export_plan}")

    if args.dry_run:
        for key, zh, en, src_rel in selected:
            status = []
            for lang in langs:
                p = out_audio_dir / f"{lang}_{key}.mp3"
                status.append(f"{lang}:{'OK' if p.is_file() else 'MISSING'}")
            print(f"  {key} [{' '.join(status)}] ({src_rel})")
            print(f"    zh: {zh}")
            print(f"    en: {en}")
        return

    if not selected:
        print("Nothing to process.")
        return

    ffmpeg_bin = find_optional_binary("ffmpeg")
    if args.backend in ("qwen3", "say") and not ffmpeg_bin:
        ffmpeg_bin = resolve_binary("ffmpeg", "brew install ffmpeg")

    llama_tts_bin = ""
    model_args = []
    speaker_ref = args.speaker_ref
    import_index = {}

    if args.backend == "qwen3":
        llama_tts_bin = resolve_binary("llama-tts", "brew install llama.cpp")
        if not speaker_ref.is_file():
            raise FileNotFoundError(f"Missing Serena reference WAV: {speaker_ref}")
        m_path, mm_path = discover_local_qwen3_gguf(repo_root)
        if m_path and mm_path:
            print(f"[Qwen3-TTS] Using local GGUF: {m_path.name} + {mm_path.name}")
            model_args = ["-m", str(m_path), "-mm", str(mm_path)]
        else:
            print(f"[Qwen3-TTS] Using Hugging Face GGUF: -hf {args.hf_repo}")
            model_args = ["-hf", args.hf_repo]
    elif args.backend == "cmd":
        if not args.cmd_template.strip():
            print("Error: --backend cmd requires --cmd-template", file=sys.stderr)
            sys.exit(1)
    elif args.backend == "import":
        if not args.import_src:
            print("Error: --backend import requires --import-src <dir_or_json>", file=sys.stderr)
            sys.exit(1)
        import_index = load_import_index(args.import_src.resolve())

    utt_cache = {}
    generated = 0
    skipped = 0
    missing_imports = []

    for idx, (key, zh, en, src_rel) in enumerate(selected, start=1):
        for lang in langs:
            text = zh if lang == "zh" else en
            stem = f"{lang}_{key}"
            dst_mp3 = out_audio_dir / f"{stem}.mp3"
            if not args.force and dst_mp3.is_file() and dst_mp3.stat().st_size > 250:
                skipped += 1
                continue

            if args.backend == "import":
                src_file = import_index.get(stem.lower()) or (
                    import_index.get(key.lower()) if len(langs) == 1 else None
                )
                if not src_file or not src_file.is_file():
                    missing_imports.append(stem)
                    continue
                written = finalize_audio_file(ffmpeg_bin, src_file, dst_mp3)
                print(f"[{idx}/{len(selected)}] Imported {src_file.name} -> {written.name}", flush=True)
                generated += 1
                continue

            cache_sig = hashlib.sha256(
                f"{args.backend}||{args.zh_voice}||{args.en_voice}||{lang}||{text}".encode("utf-8")
            ).hexdigest()
            if cache_sig in utt_cache and utt_cache[cache_sig].is_file():
                dst_mp3.parent.mkdir(parents=True, exist_ok=True)
                shutil.copy2(utt_cache[cache_sig], dst_mp3)
                generated += 1
                continue

            print(f"[{idx}/{len(selected)}] ({args.backend}) {dst_mp3.name}: {text}", flush=True)
            if args.backend == "edge":
                synth_one_edge(ffmpeg_bin, args.zh_voice, args.en_voice, lang, text, dst_mp3)
            elif args.backend == "cmd":
                synth_one_custom_cmd(ffmpeg_bin, args.cmd_template, lang, key, text, dst_mp3)
            elif args.backend == "qwen3":
                synth_one_qwen3(
                    llama_tts_bin, ffmpeg_bin, model_args, speaker_ref, lang, text, dst_mp3
                )
            else:
                synth_one_macos_say(ffmpeg_bin, lang, text, dst_mp3)
            if dst_mp3.is_file():
                utt_cache[cache_sig] = dst_mp3
            generated += 1

    if missing_imports:
        print(
            f"WARN: {len(missing_imports)} cues had no matching file in {args.import_src} "
            f"(they will fall back to on-device Piper/system TTS): {', '.join(missing_imports[:10])}",
            file=sys.stderr,
        )

    print(
        f"\nDone! Prepared {generated} audio files, skipped {skipped} existing files in {out_audio_dir}."
    )
    print(f"Target TV path: {DEVICE_AUDIO_DIR}/")
    print(f"Push to TV with: ./scripts/push_content_dir.sh {content_dir}")


if __name__ == "__main__":
    main()
