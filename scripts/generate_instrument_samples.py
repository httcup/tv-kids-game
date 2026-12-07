#!/usr/bin/env python3
"""
Synthesize rich, natural, unmistakable ~1.3s acoustic instrument samples for Music Island:
  - app/src/main/res/raw/instrument_drum.mp3  (playful 4-beat pitched snare/tom drum cadence)
  - app/src/main/res/raw/instrument_piano.mp3 (warm acoustic upright piano C5-E5-G5-C6 arpeggio + sustain)
  - app/src/main/res/raw/instrument_bell.mp3  (sparkling brass handbell double shake with metallic modal partials)

Replaces the legacy 0.24s–0.35s single-blip MP3s with clear, child-friendly 44.1 kHz -16 LUFS audio.
"""

import math
import random
import struct
import subprocess
import tempfile
import wave
from pathlib import Path

SAMPLE_RATE = 44100


def write_wav(path: Path, samples: list[float]) -> None:
    peak = max((abs(s) for s in samples), default=1.0) or 1.0
    gain = 0.88 / peak
    pcm = bytearray(len(samples) * 2)
    for i, s in enumerate(samples):
        v = int(max(-1.0, min(1.0, s * gain)) * 32767.0)
        struct.pack_into("<h", pcm, i * 2, v)
    with wave.open(str(path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(bytes(pcm))


def transcode_mp3(ffmpeg_bin: str, wav_in: Path, mp3_out: Path) -> None:
    cmd = [
        ffmpeg_bin,
        "-nostdin",
        "-y",
        "-loglevel", "error",
        "-i", str(wav_in),
        "-af", "loudnorm=I=-15:TP=-1.2:LRA=9",
        "-ac", "1",
        "-ar", "44100",
        "-c:a", "libmp3lame",
        "-b:a", "96k",
        str(mp3_out),
    ]
    r = subprocess.run(cmd, capture_output=True)
    if r.returncode != 0:
        raise RuntimeError(f"ffmpeg failed: {r.stderr.decode(errors='replace')}")


def synth_drum() -> list[float]:
    """
    Playful 4-hit toy snare/tom rhythm ('咚 — 咚 — 咚咚!') ~ 1.26s:
    Combines pitched drumhead membrane sweep, warm wood shell modes, and crisp snare wires.
    """
    dur = 1.26
    n = int(SAMPLE_RATE * dur)
    out = [0.0] * n
    rng = random.Random(20261207)

    # (onset_sec, velocity, base_freq)
    hits = [
        (0.02, 1.00, 112.0),
        (0.34, 0.86, 108.0),
        (0.66, 0.78, 116.0),
        (0.86, 1.05, 106.0),
    ]

    for onset, vel, f0 in hits:
        start = int(onset * SAMPLE_RATE)
        hit_len = int(0.36 * SAMPLE_RATE)
        phase1 = 0.0
        phase2 = 0.0
        lp_noise = 0.0
        bp_noise = 0.0
        for i in range(hit_len):
            idx = start + i
            if idx >= n:
                break
            t = i / SAMPLE_RATE
            # Rapid membrane pitch drop on strike (stick impact -> drumhead fundamental)
            f_inst = f0 + 95.0 * math.exp(-38.0 * t)
            phase1 += 2.0 * math.pi * f_inst / SAMPLE_RATE
            # Second circular membrane mode (~1.59x fundamental)
            phase2 += 2.0 * math.pi * (f_inst * 1.59) / SAMPLE_RATE

            attack = min(1.0, t / 0.0025)
            body_env = attack * math.exp(-11.5 * t)
            mode2_env = attack * math.exp(-21.0 * t)
            click_env = math.exp(-140.0 * t)

            # Filtered snare wire & stick transient
            white = rng.uniform(-1.0, 1.0)
            lp_noise = 0.72 * lp_noise + 0.28 * white
            hp_snare = white - lp_noise
            bp_noise = 0.55 * bp_noise + 0.45 * hp_snare
            snare_env = attack * (0.65 * math.exp(-26.0 * t) + 0.35 * math.exp(-14.0 * t))

            membrane = math.sin(phase1) * 0.78 * body_env + math.sin(phase2) * 0.26 * mode2_env
            wood_click = math.sin(2.0 * math.pi * 620.0 * t) * 0.22 * click_env
            snare = bp_noise * 0.38 * snare_env

            out[idx] += vel * (membrane + wood_click + snare)

    return out


def synth_piano() -> list[float]:
    """
    Warm acoustic upright piano arpeggio + gentle chord tail (C5 - E5 - G5 - C6) ~ 1.36s:
    Includes felt-hammer strike transient, string inharmonicity B, and soundboard decay.
    """
    dur = 1.36
    n = int(SAMPLE_RATE * dur)
    out = [0.0] * n

    # (onset_sec, freq_hz, velocity, hold_sec)
    notes = [
        (0.02, 523.25, 0.92, 1.25),   # C5
        (0.24, 659.25, 0.90, 1.05),   # E5
        (0.46, 783.99, 0.92, 0.84),   # G5
        (0.68, 1046.50, 1.02, 0.66),  # C6
    ]
    inharmonicity_b = 0.00038
    partial_amps = [1.00, 0.54, 0.29, 0.16, 0.09, 0.05, 0.025]

    for onset, f0, vel, hold in notes:
        start = int(onset * SAMPLE_RATE)
        note_samples = min(n - start, int(hold * SAMPLE_RATE))
        for i in range(note_samples):
            t = i / SAMPLE_RATE
            attack = min(1.0, t / 0.004)
            # Two-stage piano soundboard decay (initial fast + warm sustain)
            sustain_env = 0.68 * math.exp(-2.8 * t) + 0.32 * math.exp(-0.95 * t)
            # Smooth release over final 80ms
            rem = (note_samples - i) / SAMPLE_RATE
            rel = min(1.0, rem / 0.08)
            env = attack * sustain_env * rel

            sample_val = 0.0
            for k, amp in enumerate(partial_amps, start=1):
                fk = f0 * k * math.sqrt(1.0 + inharmonicity_b * (k * k))
                if fk >= SAMPLE_RATE * 0.45:
                    break
                # Higher partials decay faster like real felt-struck strings
                p_decay = math.exp(-1.35 * (k - 1) * t)
                sample_val += amp * p_decay * math.sin(2.0 * math.pi * fk * t)

            # Subtle wooden hammer thump on attack
            hammer = math.exp(-120.0 * t) * (
                0.14 * math.sin(2.0 * math.pi * (f0 * 2.5) * t)
                + 0.08 * math.sin(2.0 * math.pi * 190.0 * t)
            )
            out[start + i] += vel * (sample_val * env + hammer)

    return out


def synth_bell() -> list[float]:
    """
    Sparkling golden handbell double ring ('叮铃铃~ 叮铃铃~') ~ 1.32s:
    Uses true metallic bell modal overtone ratios with lively clapper shake strikes.
    """
    dur = 1.32
    n = int(SAMPLE_RATE * dur)
    out = [0.0] * n

    # Two joyful handbell shakes, each with primary + rebound clapper taps
    strikes = [
        (0.02, 1.00, 1174.66),  # D6 bright brass handbell
        (0.15, 0.72, 1178.00),
        (0.28, 0.56, 1174.66),
        (0.60, 0.96, 1318.51),  # E6 cheerful second shake
        (0.74, 0.74, 1322.00),
        (0.87, 0.60, 1318.51),
    ]
    # Classic cast brass bell modal ratios & decay rates
    modes = [
        (1.000, 1.00, 3.2),
        (2.000, 0.58, 4.4),
        (2.416, 0.40, 5.8),
        (2.996, 0.30, 7.2),
        (4.175, 0.18, 10.5),
        (5.430, 0.10, 14.0),
    ]

    for onset, vel, f0 in strikes:
        start = int(onset * SAMPLE_RATE)
        ring_len = n - start
        for i in range(ring_len):
            t = i / SAMPLE_RATE
            attack = min(1.0, t / 0.0016)
            rem = (ring_len - i) / SAMPLE_RATE
            rel = min(1.0, rem / 0.06)
            # Gentle shimmer vibrato from hand movement
            shimmer = 1.0 + 0.07 * math.sin(2.0 * math.pi * 6.5 * t)
            val = 0.0
            for ratio, amp, decay in modes:
                fm = f0 * ratio
                if fm >= SAMPLE_RATE * 0.46:
                    break
                val += amp * math.exp(-decay * t) * math.sin(2.0 * math.pi * fm * t)
            # Metallic clapper transient ping
            ping = 0.18 * math.exp(-150.0 * t) * math.sin(2.0 * math.pi * (f0 * 3.6) * t)
            out[start + i] += vel * attack * rel * (val * shimmer + ping)

    return out


def main() -> None:
    repo_root = Path(__file__).resolve().parent.parent
    raw_dir = repo_root / "app/src/main/res/raw"
    ffmpeg_bin = "/opt/homebrew/bin/ffmpeg"

    jobs = [
        ("instrument_drum.mp3", synth_drum()),
        ("instrument_piano.mp3", synth_piano()),
        ("instrument_bell.mp3", synth_bell()),
    ]
    with tempfile.TemporaryDirectory(prefix="tvgame_inst_") as tmpd:
        for fname, samples in jobs:
            wav_p = Path(tmpd) / (fname + ".wav")
            dst_p = raw_dir / fname
            write_wav(wav_p, samples)
            transcode_mp3(ffmpeg_bin, wav_p, dst_p)
            print(f"Generated {dst_p.name}: {dst_p.stat().st_size} bytes")


if __name__ == "__main__":
    main()
