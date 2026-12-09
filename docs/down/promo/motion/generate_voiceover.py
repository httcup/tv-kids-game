#!/usr/bin/env python3
"""
Synthesize 6-Act Chinese & English Promo Voiceover Cues for Magic Forest Quest (30.0s Promo).
Primary engine: Local open-source `Qwen3-TTS-12Hz-1.7B` (`llama-tts`)
using upbeat, smiling Serena (苏瑶) storybook welcome references from `app/src/main/res/raw/`
(`zh_chest_open_invite.mp3` & `en_home_welcome.mp3`, falling back to `scripts/voices/serena_suyao_ref.wav`).
Fallback engine: macOS `say` (`--fallback-say`) when Qwen3-TTS is unavailable.

Outputs 48 kHz 16-bit mono normalized WAV clips + `manifest.json` to `/tmp/magic_forest_vo`
(with deterministic SHA-256 utterance caching in `.models/promo_vo_cache/`).
"""

import argparse
import array
import concurrent.futures
import hashlib
import json
import math
import os
import shutil
import subprocess
import sys
import tempfile
import wave
from pathlib import Path

VOICEOVER_ACTS = [
    {
        "act": 1,
        "startSec": 0.18,
        "actEndSec": 5.00,
        "minDurSec": 1.80,
        "maxDurSec": 4.56,
        "zh": "欢迎来到魔法森林！遥控器和触屏都能玩哦！",
        "en": "Welcome to Magic Forest! Play by TV remote, or tap any screen!",
        "ttsEn": "Welcome to Magic Forest! Play by TV remote, or tap any screen!",
    },
    {
        "act": 2,
        "startSec": 5.18,
        "actEndSec": 10.50,
        "minDurSec": 2.00,
        "maxDurSec": 5.00,
        "zh": "每天三节小剧场，九大主题岛，还能扩展新岛屿呢！",
        "en": "Three daily mini-stages, nine fun islands, plus new worlds to explore!",
        "ttsEn": "Three daily mini stages, nine fun islands, plus new worlds to explore!",
    },
    {
        "act": 3,
        "startSec": 10.68,
        "actEndSec": 16.00,
        "minDurSec": 2.00,
        "maxDurSec": 5.00,
        "zh": "二到六岁分龄螺旋课，蒙氏三步引导，轻松学会啦！",
        "en": "Age-matched spiral lessons for ages 2 to 6, with gentle 3-step guidance!",
        "ttsEn": "Age matched spiral lessons for ages two to six, with gentle three step guidance!",
    },
    {
        "act": 4,
        "startSec": 16.18,
        "actEndSec": 21.50,
        "minDurSec": 2.00,
        "maxDurSec": 5.00,
        "zh": "十五套互动小剧场，混色、数感与百科探秘超好玩！",
        "en": "Fifteen fun stages bring color mixing, math, and science to life!",
        "ttsEn": "Fifteen fun stages bring color mixing, math, and science to life!",
    },
    {
        "act": 5,
        "startSec": 21.66,
        "actEndSec": 26.20,
        "minDurSec": 1.80,
        "maxDurSec": 4.28,
        "zh": "打开有声贴纸宝箱，家长省心又护眼哦！",
        "en": "Open the talking sticker chest, easy for parents and gentle on eyes!",
        "ttsEn": "Open the talking sticker chest, easy for parents and gentle on eyes!",
    },
    {
        "act": 6,
        "startSec": 26.30,
        "actEndSec": 30.00,
        "minDurSec": 1.40,
        "maxDurSec": 3.18,
        "zh": "魔法森林，免费开源快出发吧！",
        "en": "Magic Forest Quest — free, open source, let's go!",
        "ttsEn": "Magic Forest Quest, free and open source, let's go!",
    },
]


def resolve_bin(name: str) -> str:
    for prefix in (Path("/opt/homebrew/bin"), Path("/usr/local/bin")):
        cand = prefix / name
        if cand.is_file() and os.access(cand, os.X_OK):
            return str(cand)
    return shutil.which(name) or ""


def discover_qwen3_models(repo_root: Path):
    home = Path.home()
    for root in (
        repo_root / ".models",
        home / "Library/Caches/llama.cpp",
        home / ".cache/llama.cpp",
    ):
        if not root.is_dir():
            continue
        models = sorted(
            [p for p in root.rglob("*Qwen3-TTS-12Hz-1.7B*Q8_0*.gguf") if "mmproj" not in p.name.lower()]
            or [p for p in root.rglob("*Qwen3-TTS-12Hz-1.7B*.gguf") if "mmproj" not in p.name.lower()]
        )
        mmprojs = sorted(
            [p for p in root.rglob("*mmproj*Qwen3-TTS-12Hz-1.7B*Q8_0*.gguf")]
            or [p for p in root.rglob("*mmproj*Qwen3-TTS-12Hz-12Hz*.gguf")]
            or [p for p in root.rglob("*mmproj*Qwen3-TTS-12Hz-1.7B*.gguf")]
        )
        if models and mmprojs:
            return models[-1], mmprojs[-1]
    return None, None


def detect_device_flags(llama_tts_bin: str, force_cpu: bool = False):
    if not force_cpu:
        try:
            out = subprocess.run(
                [llama_tts_bin, "--list-devices"],
                capture_output=True,
                text=True,
                timeout=8,
            )
            devs = (out.stdout or "") + "\n" + (out.stderr or "")
            if "MTL0" in devs or "Metal" in devs:
                return "metal", ["-ngl", "99"]
            if "BLAS:" in devs:
                return "blas", [
                    "-fit", "off",
                    "-dev", "BLAS",
                    "-mmdev", "BLAS",
                    "-ngl", "99",
                    "--poll", "0",
                    "--poll-batch", "0",
                ]
        except Exception:
            pass
    return "cpu", [
        "-fit", "off",
        "-dev", "none",
        "-mmdev", "none",
        "-ngl", "0",
        "--no-mmproj-offload",
        "--poll", "0",
        "--poll-batch", "0",
    ]


def prepare_upbeat_speaker_refs(repo_root: Path, ffmpeg_bin: str, work_dir: Path) -> dict:
    """
    Prepare 24 kHz mono PCM speaker reference WAVs from the liveliest bundled Serena storybook cues
    so Qwen3-TTS clones Serena's warm, smiling, upbeat hostess intonation instead of neutral caption prosody.
    """
    fallback = repo_root / "scripts/voices/serena_suyao_ref.wav"
    zh_mp3 = repo_root / "app/src/main/res/raw/zh_chest_open_invite.mp3"
    en_mp3 = repo_root / "app/src/main/res/raw/en_home_welcome.mp3"
    refs = {}
    for lang, src in (("zh", zh_mp3), ("en", en_mp3)):
        if src.is_file():
            dst = work_dir / f"speaker_ref_{lang}_upbeat.wav"
            r = subprocess.run(
                [
                    ffmpeg_bin,
                    "-nostdin",
                    "-y",
                    "-loglevel",
                    "error",
                    "-i",
                    str(src),
                    "-ac",
                    "1",
                    "-ar",
                    "24000",
                    "-c:a",
                    "pcm_s16le",
                    str(dst),
                ],
                capture_output=True,
            )
            if r.returncode == 0 and dst.is_file() and dst.stat().st_size > 8000:
                refs[lang] = dst
                continue
        refs[lang] = fallback
    return refs


def trim_and_fade_pcm16_wav(in_wav: Path, out_wav: Path) -> float:
    """Trim leading/trailing dead air gently without clipping soft consonant tails, add micro-fades."""
    with wave.open(str(in_wav), "rb") as wf:
        nch = wf.getnchannels()
        sw = wf.getsampwidth()
        sr = wf.getframerate()
        nframes = wf.getnframes()
        raw = wf.readframes(nframes)

    if sw != 2:
        raise RuntimeError(f"Expected 16-bit PCM WAV, got sampwidth={sw}")

    samples = array.array("h")
    samples.frombytes(raw)
    if sys.byteorder != "little":
        samples.byteswap()

    if nch > 1:
        mono = array.array("h", [0] * nframes)
        for i in range(nframes):
            acc = 0
            for c in range(nch):
                acc += samples[i * nch + c]
            mono[i] = int(acc / nch)
    else:
        mono = samples

    total = len(mono)
    if total == 0:
        raise RuntimeError(f"Empty WAV: {in_wav}")

    win = max(1, int(sr * 0.010))  # 10 ms RMS window
    nwin = max(1, total // win)
    rms_list = []
    for w_idx in range(nwin):
        s0 = w_idx * win
        s1 = min(total, s0 + win)
        sq = 0.0
        for j in range(s0, s1):
            v = float(mono[j])
            sq += v * v
        rms_list.append(math.sqrt(sq / max(1, s1 - s0)))

    peak_rms = max(rms_list) if rms_list else 0.0
    start_thr = max(175.0, peak_rms * 0.040)
    end_thr = max(120.0, peak_rms * 0.024)

    first_w = 0
    for idx, r in enumerate(rms_list):
        if r >= start_thr:
            first_w = idx
            break

    last_w = len(rms_list) - 1
    for idx in range(len(rms_list) - 1, -1, -1):
        if rms_list[idx] >= end_thr:
            last_w = idx
            break

    pre_pad = int(sr * 0.028)
    post_pad = int(sr * 0.080)
    i_start = max(0, first_w * win - pre_pad)
    i_end = min(total, (last_w + 1) * win + post_pad)
    if i_end <= i_start + int(sr * 0.15):
        i_start, i_end = 0, total

    trimmed = mono[i_start:i_end]
    n_trim = len(trimmed)

    fade_in = min(int(sr * 0.018), n_trim // 4)
    fade_out = min(int(sr * 0.050), n_trim // 4)
    for i in range(fade_in):
        g = 0.5 * (1.0 - math.cos(math.pi * i / max(1, fade_in)))
        trimmed[i] = int(round(trimmed[i] * g))
    for i in range(fade_out):
        idx = n_trim - 1 - i
        g = 0.5 * (1.0 - math.cos(math.pi * i / max(1, fade_out)))
        trimmed[idx] = int(round(trimmed[idx] * g))

    out_wav.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(out_wav), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sr)
        wf.writeframes(trimmed.tobytes())

    return n_trim / float(sr)


def normalize_to_48k_wav(ffmpeg_bin: str, src_audio: Path, dst_wav: Path, atempo: float = 1.0) -> float:
    # Subtle warm studio EQ: gentle 80Hz highpass + soft 3.6kHz presence air + broadcast loudness
    filters = [
        "highpass=f=80",
        "equalizer=f=3600:t=q:w=1.2:g=1.6",
    ]
    if abs(atempo - 1.0) > 0.005:
        filters.append(f"atempo={atempo:.4f}")
    filters.append("loudnorm=I=-15.2:TP=-1.5:LRA=11")
    af = ",".join(filters)

    with tempfile.TemporaryDirectory(prefix="mf_norm_") as tmpd:
        norm_raw = Path(tmpd) / "norm.wav"
        cmd = [
            ffmpeg_bin,
            "-nostdin",
            "-y",
            "-loglevel", "error",
            "-i", str(src_audio),
            "-af", af,
            "-ac", "1",
            "-ar", "48000",
            "-c:a", "pcm_s16le",
            str(norm_raw),
        ]
        r = subprocess.run(cmd, capture_output=True)
        if r.returncode != 0 or not norm_raw.is_file():
            err = (r.stderr or b"").decode("utf-8", errors="replace")
            raise RuntimeError(f"ffmpeg normalize failed: {err}")
        return trim_and_fade_pcm16_wav(norm_raw, dst_wav)


def wav_duration_sec(wav_path: Path) -> float:
    with wave.open(str(wav_path), "rb") as wf:
        return wf.getnframes() / float(wf.getframerate())


def main():
    repo_root = Path(__file__).resolve().parents[3]
    parser = argparse.ArgumentParser()
    parser.add_argument("--out-dir", type=Path, default=Path("/tmp/magic_forest_vo"))
    parser.add_argument("--fallback-say", action="store_true")
    parser.add_argument("--force", action="store_true")
    parser.add_argument("--cpu-only", action="store_true")
    parser.add_argument("--workers", type=int, default=2)
    args = parser.parse_args()

    ffmpeg_bin = resolve_bin("ffmpeg")
    if not ffmpeg_bin:
        raise FileNotFoundError("ffmpeg not found")

    args.out_dir.mkdir(parents=True, exist_ok=True)
    cache_dir = repo_root / ".models/promo_vo_cache"
    cache_dir.mkdir(parents=True, exist_ok=True)

    speaker_refs = prepare_upbeat_speaker_refs(repo_root, ffmpeg_bin, cache_dir)
    llama_tts_bin = resolve_bin("llama-tts")
    model_path, mmproj_path = discover_qwen3_models(repo_root)

    use_qwen3 = (
        not args.fallback_say
        and bool(llama_tts_bin)
        and model_path is not None
        and mmproj_path is not None
        and all(p.is_file() for p in speaker_refs.values())
    )

    if use_qwen3:
        zh_h = hashlib.sha256(speaker_refs["zh"].read_bytes()).hexdigest()[:8]
        en_h = hashlib.sha256(speaker_refs["en"].read_bytes()).hexdigest()[:8]
        voice_sig = f"qwen3_1.7b_serena_upbeat_{zh_h}_{en_h}_v3"
        accel_mode, device_flags = detect_device_flags(llama_tts_bin, force_cpu=args.cpu_only)
        workers = max(1, min(args.workers, 2 if accel_mode == "metal" else 3))
        threads_per_worker = max(2, (os.cpu_count() or 8) // workers)
        print(
            f"[Promo-VO] Engine=Qwen3-TTS-12Hz-1.7B (Serena 苏瑶 Upbeat Storybook) | accel={accel_mode} | "
            f"workers={workers} x threads={threads_per_worker}",
            flush=True,
        )
    else:
        voice_sig = "macos_say_v3"
        accel_mode, device_flags = "say", []
        workers = 2
        threads_per_worker = 2
        print("[Promo-VO] Engine=macOS say fallback", flush=True)

    env = dict(os.environ)
    if accel_mode == "blas":
        env["VECLIB_MAXIMUM_THREADS"] = str(threads_per_worker)

    jobs = []
    for lang in ("zh", "en"):
        for item in VOICEOVER_ACTS:
            jobs.append((lang, item))

    def process_one(job):
        lang, item = job
        act = item["act"]
        display_text = item[lang]
        tts_text = item["ttsEn"] if lang == "en" else item["zh"]
        min_dur = item["minDurSec"]
        max_dur = item["maxDurSec"]
        key_hash = hashlib.sha256(
            f"{voice_sig}||{lang}||act{act}||{tts_text}||{max_dur:.2f}".encode("utf-8")
        ).hexdigest()[:18]
        cached_wav = cache_dir / f"{lang}_act{act}_{key_hash}.wav"
        dst_wav = args.out_dir / f"{lang}_act{act}.wav"

        if not args.force and cached_wav.is_file() and cached_wav.stat().st_size > 4000:
            shutil.copy2(cached_wav, dst_wav)
            dur = wav_duration_sec(dst_wav)
            print(
                f"  [Cache] {lang} Act {act}: {dur:.2f}s / {max_dur:.2f}s "
                f"({item['startSec']:.2f}s -> {item['startSec'] + dur:.2f}s < {item['actEndSec']:.2f}s) | {display_text}",
                flush=True,
            )
            return lang, item, dst_wav, dur

        if use_qwen3:
            # Higher expressive temperature (0.80) for warm, lively storybook pitch variation
            temps = [0.80, 0.74, 0.84]
            max_tokens = max(84, min(280, len(tts_text) * 10 + 56))
            ref_wav = speaker_refs[lang]
            with tempfile.TemporaryDirectory(prefix=f"mf_vo_{lang}_{act}_") as tmpd:
                chosen_raw = None
                raw_dur = 0.0
                for attempt, temp in enumerate(temps):
                    raw_wav = Path(tmpd) / f"attempt_{attempt}.wav"
                    norm_try = Path(tmpd) / f"norm_{attempt}.wav"
                    cmd = [
                        llama_tts_bin,
                        "-m", str(model_path),
                        "-mm", str(mmproj_path),
                        *device_flags,
                        "-t", str(threads_per_worker),
                        "-tb", str(threads_per_worker),
                        "-c", "512",
                        "-n", str(max_tokens),
                        "--temp", f"{temp:.2f}",
                        "--top-k", "50",
                        "--tts-lang", lang,
                        "--tts-speaker-file", str(ref_wav),
                        "-p", tts_text,
                        "-o", str(raw_wav),
                    ]
                    r = subprocess.run(cmd, capture_output=True, env=env, timeout=600)
                    if r.returncode != 0 or not raw_wav.is_file() or raw_wav.stat().st_size < 4000:
                        continue
                    d = normalize_to_48k_wav(ffmpeg_bin, raw_wav, norm_try, atempo=1.0)
                    if min_dur * 0.75 <= d <= max_dur * 1.16 or attempt == len(temps) - 1:
                        chosen_raw = raw_wav
                        raw_dur = d
                        break
                    if chosen_raw is None or abs(d - max_dur) < abs(raw_dur - max_dur):
                        chosen_raw = raw_wav
                        raw_dur = d

                if chosen_raw is None:
                    raise RuntimeError(f"Qwen3-TTS failed to synthesize [{lang}] Act {act}: {tts_text}")

                if raw_dur > max_dur:
                    needed_tempo = min(1.18, (raw_dur / max_dur) * 1.015)
                    dur = normalize_to_48k_wav(ffmpeg_bin, chosen_raw, dst_wav, atempo=needed_tempo)
                    tempo_note = f" (atempo={needed_tempo:.3f} from {raw_dur:.2f}s)"
                else:
                    dur = normalize_to_48k_wav(ffmpeg_bin, chosen_raw, dst_wav, atempo=1.0)
                    tempo_note = ""

            shutil.copy2(dst_wav, cached_wav)
            print(
                f"  [Synth] {lang} Act {act}: {dur:.2f}s / {max_dur:.2f}s{tempo_note} "
                f"({item['startSec']:.2f}s -> {item['startSec'] + dur:.2f}s < {item['actEndSec']:.2f}s) | {display_text}",
                flush=True,
            )
            return lang, item, dst_wav, dur

        voice = "Tingting" if lang == "zh" else "Samantha"
        with tempfile.TemporaryDirectory(prefix="mf_say_") as tmpd:
            aiff = Path(tmpd) / "utt.aiff"
            subprocess.run(["say", "-v", voice, "-r", "180", tts_text, "-o", str(aiff)], check=True)
            dur = normalize_to_48k_wav(ffmpeg_bin, aiff, dst_wav, atempo=1.0)
            if dur > max_dur:
                needed_tempo = min(1.18, (dur / max_dur) * 1.015)
                dur = normalize_to_48k_wav(ffmpeg_bin, aiff, dst_wav, atempo=needed_tempo)
        shutil.copy2(dst_wav, cached_wav)
        print(f"  [Say] {lang} Act {act}: {dur:.2f}s / {max_dur:.2f}s | {display_text}", flush=True)
        return lang, item, dst_wav, dur

    results = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=workers) as ex:
        futures = [ex.submit(process_one, j) for j in jobs]
        for f in concurrent.futures.as_completed(futures):
            results.append(f.result())

    manifest = {"engine": voice_sig, "sampleRate": 48000, "cues": {"zh": [], "en": []}}
    for lang in ("zh", "en"):
        lang_rows = sorted([r for r in results if r[0] == lang], key=lambda x: x[1]["act"])
        for _, item, dst_wav, dur in lang_rows:
            manifest["cues"][lang].append(
                {
                    "act": item["act"],
                    "startSec": item["startSec"],
                    "durationSec": round(dur, 4),
                    "endSec": round(item["startSec"] + dur, 4),
                    "actEndSec": item["actEndSec"],
                    "wavPath": str(dst_wav),
                    "text": item[lang],
                    "zhText": item["zh"],
                    "enText": item["en"],
                }
            )

    manifest_path = args.out_dir / "manifest.json"
    manifest_path.write_text(json.dumps(manifest, ensure_ascii=False, indent=2), encoding="utf-8")
    print(f"[Promo-VO] Wrote manifest -> {manifest_path}", flush=True)


if __name__ == "__main__":
    main()
