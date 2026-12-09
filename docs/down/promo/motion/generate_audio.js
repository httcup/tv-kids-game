/**
 * 30.0s Stereo 48kHz Storybook Instrumental Score + Frame-Synced Tactile Motion SFX
 * + Sidechain-Ducked Bilingual TTS Voiceover (Qwen3-TTS Serena 苏瑶 `zh` / `en`, or `'clean'`)
 */

const fs = require('fs');
const path = require('path');

const SAMPLE_RATE = 48000;
const DURATION = 30.0;
const TOTAL_SAMPLES = Math.floor(SAMPLE_RATE * DURATION);

function midiToFreq(midi) {
  return 440 * Math.pow(2, (midi - 69) / 12);
}

function addMarimbaNote(L, R, startSec, midi, durSec, amp = 0.145, pan = 0) {
  const f = midiToFreq(midi);
  const i0 = Math.max(0, Math.floor(startSec * SAMPLE_RATE));
  const len = Math.floor(durSec * SAMPLE_RATE);
  const gainL = amp * Math.cos(((pan + 1) * Math.PI) / 4);
  const gainR = amp * Math.sin(((pan + 1) * Math.PI) / 4);
  for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
    const t = i / SAMPLE_RATE;
    const att = Math.min(1, t / 0.0045);
    const env = att * Math.exp(-5.1 * t);
    const wood = att * Math.exp(-19.0 * t);
    const sig =
      Math.sin(2 * Math.PI * f * t) * env +
      0.25 * Math.sin(2 * Math.PI * f * 2 * t) * wood +
      0.09 * Math.sin(2 * Math.PI * f * 4 * t) * wood;
    L[i0 + i] += sig * gainL;
    R[i0 + i] += sig * gainR;
  }
}

function addFeltPianoNote(L, R, startSec, midi, durSec, amp = 0.075, pan = 0) {
  const f = midiToFreq(midi);
  const i0 = Math.max(0, Math.floor(startSec * SAMPLE_RATE));
  const len = Math.floor(durSec * SAMPLE_RATE);
  const gainL = amp * Math.cos(((pan + 1) * Math.PI) / 4);
  const gainR = amp * Math.sin(((pan + 1) * Math.PI) / 4);
  for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
    const t = i / SAMPLE_RATE;
    const att = Math.min(1, t / 0.012);
    const fadeOut = Math.min(1, Math.max(0, (durSec - t) / 0.14));
    const env = att * Math.exp(-2.1 * t) * fadeOut;
    const h2 = att * Math.exp(-4.5 * t) * fadeOut;
    const sig =
      Math.sin(2 * Math.PI * f * t) * env +
      0.30 * Math.sin(2 * Math.PI * (f * 2.001) * t) * h2 +
      0.08 * Math.sin(2 * Math.PI * (f * 3.002) * t) * h2;
    L[i0 + i] += sig * gainL;
    R[i0 + i] += sig * gainR;
  }
}

function addCelestaNote(L, R, startSec, midi, durSec, amp = 0.085, pan = 0.15) {
  const f = midiToFreq(midi);
  const i0 = Math.max(0, Math.floor(startSec * SAMPLE_RATE));
  const len = Math.floor(durSec * SAMPLE_RATE);
  const gainL = amp * Math.cos(((pan + 1) * Math.PI) / 4);
  const gainR = amp * Math.sin(((pan + 1) * Math.PI) / 4);
  for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
    const t = i / SAMPLE_RATE;
    const att = Math.min(1, t / 0.003);
    const env = att * Math.exp(-3.6 * t);
    const bell = att * Math.exp(-11.0 * t);
    const sig =
      Math.sin(2 * Math.PI * f * t) * env +
      0.30 * Math.sin(2 * Math.PI * f * 2.0 * t) * bell +
      0.12 * Math.sin(2 * Math.PI * f * 3.0 * t) * bell;
    L[i0 + i] += sig * gainL;
    R[i0 + i] += sig * gainR;
  }
}

function addWarmPadChord(L, R, startSec, durSec, midis, amp = 0.046) {
  const freqs = midis.map(midiToFreq);
  const i0 = Math.max(0, Math.floor(startSec * SAMPLE_RATE));
  const len = Math.floor(durSec * SAMPLE_RATE);
  for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
    const t = i / SAMPLE_RATE;
    const fadeIn = Math.min(1, t / 0.24);
    const fadeOut = Math.min(1, Math.max(0, (durSec - t) / 0.32));
    const env = fadeIn * fadeOut;
    let sL = 0;
    let sR = 0;
    for (let k = 0; k < freqs.length; k++) {
      const f = freqs[k];
      const chorus = Math.sin(2 * Math.PI * (f * 1.0018) * t + k);
      const base = Math.sin(2 * Math.PI * f * t) + 0.18 * Math.sin(2 * Math.PI * f * 2 * t) * 0.5;
      sL += base * 0.7 + chorus * 0.3;
      sR += base * 0.3 + chorus * 0.7;
    }
    L[i0 + i] += (sL / freqs.length) * amp * env;
    R[i0 + i] += (sR / freqs.length) * amp * env;
  }
}

function addPizzBass(L, R, startSec, midi, amp = 0.155) {
  const f = midiToFreq(midi);
  const i0 = Math.max(0, Math.floor(startSec * SAMPLE_RATE));
  const len = Math.floor(0.52 * SAMPLE_RATE);
  for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
    const t = i / SAMPLE_RATE;
    const env = Math.min(1, t / 0.006) * Math.exp(-7.0 * t);
    const sig =
      (Math.sin(2 * Math.PI * f * t) + 0.32 * Math.sin(2 * Math.PI * f * 2 * t) * Math.exp(-12 * t)) *
      env *
      amp;
    L[i0 + i] += sig;
    R[i0 + i] += sig;
  }
}

function addSoftWoodShaker(L, R, startSec, amp = 0.018, pan = 0.2) {
  const i0 = Math.max(0, Math.floor(startSec * SAMPLE_RATE));
  const len = Math.floor(0.055 * SAMPLE_RATE);
  const gainL = amp * Math.cos(((pan + 1) * Math.PI) / 4);
  const gainR = amp * Math.sin(((pan + 1) * Math.PI) / 4);
  let seed = 1337 + i0;
  let prev = 0;
  for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
    seed = (seed * 16807) % 2147483647;
    const white = seed / 1073741823.5 - 1.0;
    const hp = white - prev;
    prev = white * 0.85;
    const t = i / SAMPLE_RATE;
    const env = Math.sin((Math.PI * t) / 0.055) * Math.exp(-24 * t);
    L[i0 + i] += hp * env * gainL;
    R[i0 + i] += hp * env * gainR;
  }
}

function addDpadClick(L, R, startSec, isOk = false) {
  const i0 = Math.max(0, Math.floor(startSec * SAMPLE_RATE));
  const len = Math.floor((isOk ? 0.22 : 0.09) * SAMPLE_RATE);
  const f1 = isOk ? 1046.5 : 880;
  const f2 = isOk ? 1567.98 : 1174.66;
  for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
    const t = i / SAMPLE_RATE;
    const wood = Math.sin(2 * Math.PI * 320 * t) * Math.exp(-95 * t) * 0.18;
    const ping =
      (Math.sin(2 * Math.PI * f1 * t) * Math.exp(-22 * t) +
        (isOk
          ? 0.55 * Math.sin(2 * Math.PI * f2 * Math.max(0, t - 0.035)) * Math.exp(-16 * Math.max(0, t - 0.035))
          : 0)) *
      (isOk ? 0.13 : 0.085);
    L[i0 + i] += wood + ping;
    R[i0 + i] += wood + ping;
  }
}

function addBubbleSfx(L, R, startSec) {
  const notes = [392, 523.25, 659.25, 880.0];
  notes.forEach((f0, idx) => {
    const s = startSec + idx * 0.085;
    const i0 = Math.floor(s * SAMPLE_RATE);
    const len = Math.floor(0.11 * SAMPLE_RATE);
    for (let i = 0; i < len && i0 + i < TOTAL_SAMPLES; i++) {
      const t = i / SAMPLE_RATE;
      const f = f0 * (1 + 0.65 * (t / 0.11));
      const env = Math.sin((Math.PI * t) / 0.11) * 0.105;
      const sig = Math.sin(2 * Math.PI * f * t) * env;
      L[i0 + i] += sig;
      R[i0 + i] += sig;
    }
  });
}

function addSparkleSweep(L, R, startSec, baseMidi = 77, count = 6, stepSec = 0.055, amp = 0.095) {
  const intervals = [0, 4, 7, 12, 16, 19, 24];
  for (let i = 0; i < count; i++) {
    addCelestaNote(
      L,
      R,
      startSec + i * stepSec,
      baseMidi + intervals[i % intervals.length],
      0.65,
      amp,
      -0.4 + (i / count) * 0.8
    );
  }
}

/**
 * Parse a 16-bit PCM WAV file (48 kHz mono or stereo) into Float32Array mono samples [-1, 1].
 */
function readPcm16WavMono(wavPath) {
  const buf = fs.readFileSync(wavPath);
  if (buf.toString('ascii', 0, 4) !== 'RIFF' || buf.toString('ascii', 8, 12) !== 'WAVE') {
    throw new Error(`Invalid WAV header in ${wavPath}`);
  }
  let pos = 12;
  let channels = 1;
  let sampleRate = SAMPLE_RATE;
  let bitsPerSample = 16;
  let dataOffset = -1;
  let dataSize = 0;

  while (pos + 8 <= buf.length) {
    const chunkId = buf.toString('ascii', pos, pos + 4);
    const chunkSize = buf.readUInt32LE(pos + 4);
    if (chunkId === 'fmt ') {
      const audioFormat = buf.readUInt16LE(pos + 8);
      if (audioFormat !== 1) {
        throw new Error(`Expected PCM WAV (format=1), got ${audioFormat} in ${wavPath}`);
      }
      channels = buf.readUInt16LE(pos + 10);
      sampleRate = buf.readUInt32LE(pos + 12);
      bitsPerSample = buf.readUInt16LE(pos + 22);
    } else if (chunkId === 'data') {
      dataOffset = pos + 8;
      dataSize = chunkSize;
      break;
    }
    pos += 8 + chunkSize + (chunkSize % 2);
  }

  if (dataOffset < 0 || bitsPerSample !== 16) {
    throw new Error(`Unsupported WAV layout in ${wavPath} (bits=${bitsPerSample})`);
  }

  const frameBytes = channels * 2;
  const numFrames = Math.floor(Math.min(dataSize, buf.length - dataOffset) / frameBytes);
  const rawMono = new Float32Array(numFrames);
  for (let i = 0; i < numFrames; i++) {
    let sum = 0;
    for (let c = 0; c < channels; c++) {
      sum += buf.readInt16LE(dataOffset + i * frameBytes + c * 2) / 32768.0;
    }
    rawMono[i] = sum / channels;
  }

  if (sampleRate === SAMPLE_RATE) {
    return rawMono;
  }

  // Linear resample fallback if WAV is not already 48 kHz
  const outLen = Math.round((numFrames * SAMPLE_RATE) / sampleRate);
  const out = new Float32Array(outLen);
  const ratio = sampleRate / SAMPLE_RATE;
  for (let i = 0; i < outLen; i++) {
    const srcPos = i * ratio;
    const idx = Math.floor(srcPos);
    const frac = srcPos - idx;
    const a = rawMono[Math.min(numFrames - 1, idx)];
    const b = rawMono[Math.min(numFrames - 1, idx + 1)];
    out[i] = a + (b - a) * frac;
  }
  return out;
}

function loadVoiceoverTrack(lang, voManifestPath) {
  const voL = new Float32Array(TOTAL_SAMPLES);
  const voR = new Float32Array(TOTAL_SAMPLES);
  const speechGate = new Float32Array(TOTAL_SAMPLES);

  if (!lang || lang === 'clean') {
    return { voL, voR, speechGate, hasVoiceover: false };
  }

  const manifestFile = voManifestPath || '/tmp/magic_forest_vo/manifest.json';
  if (!fs.existsSync(manifestFile)) {
    throw new Error(`Voiceover manifest missing: ${manifestFile}. Run generate_voiceover.py first.`);
  }
  const manifest = JSON.parse(fs.readFileSync(manifestFile, 'utf8'));
  const cues = (manifest.cues && manifest.cues[lang]) || [];
  if (cues.length === 0) {
    throw new Error(`No '${lang}' voiceover cues found in ${manifestFile}`);
  }

  const preDuckSamples = Math.floor(0.11 * SAMPLE_RATE);
  const postDuckSamples = Math.floor(0.18 * SAMPLE_RATE);
  const voGain = 0.96;

  for (const cue of cues) {
    const samples = readPcm16WavMono(cue.wavPath);
    const startIdx = Math.max(0, Math.floor(cue.startSec * SAMPLE_RATE));
    const endIdx = Math.min(TOTAL_SAMPLES, startIdx + samples.length);

    for (let i = startIdx; i < endIdx; i++) {
      const s = samples[i - startIdx] * voGain;
      voL[i] += s;
      voR[i] += s;
    }

    const g0 = Math.max(0, startIdx - preDuckSamples);
    const g1 = Math.min(TOTAL_SAMPLES, endIdx + postDuckSamples);
    for (let i = g0; i < g1; i++) {
      speechGate[i] = 1.0;
    }
  }

  // Smooth one-pole attack/release follower on speechGate so music ducks/swells organically
  const smoothDuck = new Float32Array(TOTAL_SAMPLES);
  const attCoeff = 1 - Math.exp(-1 / (0.085 * SAMPLE_RATE));
  const relCoeff = 1 - Math.exp(-1 / (0.26 * SAMPLE_RATE));
  let env = 0;
  for (let i = 0; i < TOTAL_SAMPLES; i++) {
    const target = speechGate[i];
    const coeff = target > env ? attCoeff : relCoeff;
    env += (target - env) * coeff;
    smoothDuck[i] = env;
  }

  return { voL, voR, speechGate: smoothDuck, hasVoiceover: true };
}

function writeStereoWav(filePath, L, R) {
  const dataBytes = TOTAL_SAMPLES * 4;
  const buf = Buffer.alloc(44 + dataBytes);
  buf.write('RIFF', 0);
  buf.writeUInt32LE(36 + dataBytes, 4);
  buf.write('WAVE', 8);
  buf.write('fmt ', 12);
  buf.writeUInt32LE(16, 16);
  buf.writeUInt16LE(1, 20);
  buf.writeUInt16LE(2, 22);
  buf.writeUInt32LE(SAMPLE_RATE, 24);
  buf.writeUInt32LE(SAMPLE_RATE * 4, 28);
  buf.writeUInt16LE(4, 32);
  buf.writeUInt16LE(16, 34);
  buf.write('data', 36);
  buf.writeUInt32LE(dataBytes, 40);

  let offset = 44;
  for (let i = 0; i < TOTAL_SAMPLES; i++) {
    const sL = Math.tanh(L[i] * 1.04) * 0.90;
    const sR = Math.tanh(R[i] * 1.04) * 0.90;
    buf.writeInt16LE(Math.round(sL * 32767), offset);
    buf.writeInt16LE(Math.round(sR * 32767), offset + 2);
    offset += 4;
  }
  fs.mkdirSync(path.dirname(filePath), { recursive: true });
  fs.writeFileSync(filePath, buf);
}

function generateSoundtrack(lang, outWavPath, voManifestPath) {
  const musicL = new Float32Array(TOTAL_SAMPLES);
  const musicR = new Float32Array(TOTAL_SAMPLES);
  const sfxL = new Float32Array(TOTAL_SAMPLES);
  const sfxR = new Float32Array(TOTAL_SAMPLES);

  // 112 BPM -> 14 bars = 30.0s exact
  const beat = 60 / 112;
  const bar = beat * 4;

  const progression = [
    { bass: 53, chord: [60, 65, 69, 72], mel: [77, 79, 81, 77] },
    { bass: 52, chord: [60, 64, 67, 72], mel: [79, 76, 72, 76] },
    { bass: 50, chord: [57, 62, 65, 69], mel: [74, 77, 81, 79] },
    { bass: 46, chord: [58, 62, 65, 69], mel: [77, 74, 72, 74] },
    { bass: 53, chord: [60, 65, 69, 72], mel: [77, 81, 84, 81] },
    { bass: 55, chord: [60, 64, 67, 70], mel: [79, 76, 74, 76] },
    { bass: 50, chord: [57, 62, 65, 69], mel: [77, 79, 81, 84] },
    { bass: 46, chord: [58, 62, 65, 69], mel: [82, 81, 79, 77] },
    { bass: 53, chord: [60, 65, 69, 72], mel: [77, 79, 81, 84] },
    { bass: 52, chord: [60, 64, 67, 72], mel: [84, 82, 79, 76] },
    { bass: 46, chord: [58, 62, 65, 69], mel: [74, 77, 81, 84] },
    { bass: 55, chord: [60, 64, 67, 70], mel: [84, 86, 88, 84] },
    { bass: 53, chord: [60, 65, 69, 72], mel: [81, 79, 77, 72] },
    { bass: 53, chord: [57, 60, 65, 69], mel: [77, 81, 89, null] },
  ];

  progression.forEach((b, barIdx) => {
    const tBar = barIdx * bar;
    const barDur = barIdx === 13 ? bar * 0.94 : bar;
    addWarmPadChord(musicL, musicR, tBar, barDur, b.chord, barIdx === 13 ? 0.052 : 0.044);

    b.chord.forEach((cMidi, cIdx) => {
      if (barIdx < 13) {
        addFeltPianoNote(musicL, musicR, tBar + cIdx * (beat * 0.5), cMidi, beat * 1.4, 0.048, -0.25 + cIdx * 0.16);
      }
    });

    addPizzBass(musicL, musicR, tBar, b.bass, 0.145);
    if (barIdx < 13) {
      addPizzBass(musicL, musicR, tBar + beat * 2, b.bass + 7, 0.115);
    }

    b.mel.forEach((note, beatIdx) => {
      const tNote = tBar + beatIdx * beat;
      if (barIdx >= 2 && barIdx < 12) {
        addSoftWoodShaker(musicL, musicR, tNote + beat * 0.5, 0.016, beatIdx % 2 === 0 ? 0.25 : -0.25);
      }
      if (!note) return;
      const pan = (beatIdx % 2 === 0 ? -1 : 1) * 0.26;
      addMarimbaNote(musicL, musicR, tNote, note, beat * 1.15, 0.135, pan);
      if (barIdx < 13 && beatIdx % 2 === 1) {
        const arpNote = b.chord[beatIdx % b.chord.length] + 12;
        addMarimbaNote(musicL, musicR, tNote + beat * 0.5, arpNote, beat * 0.72, 0.072, -pan);
      }
      if (beatIdx === 0 && barIdx % 2 === 0) {
        addCelestaNote(musicL, musicR, tNote, note + 12, beat * 1.6, 0.056, 0.22);
      }
    });
  });

  [65, 69, 72, 77, 81, 89].forEach((m, idx) => {
    addCelestaNote(musicL, musicR, 13 * bar + beat * 1.8 + idx * 0.055, m, 2.2, 0.072, -0.3 + idx * 0.12);
  });

  // ==================== Frame-Synced Motion UI SFX ====================
  addSparkleSweep(sfxL, sfxR, 0.30, 77, 5, 0.06, 0.072);
  addDpadClick(sfxL, sfxR, 2.15, true);

  // Act 2: D-Pad / Touch hops across Today's Stage -> Color -> Animal -> Dino -> Weather -> Space Island Pager
  addDpadClick(sfxL, sfxR, 5.35, true);
  addDpadClick(sfxL, sfxR, 6.15, false);
  addDpadClick(sfxL, sfxR, 7.05, false);
  addDpadClick(sfxL, sfxR, 7.95, false);
  addDpadClick(sfxL, sfxR, 8.80, false);
  addDpadClick(sfxL, sfxR, 9.65, true);

  // Act 3: 4-tier cascade & Montessori Quiz solve
  [72, 76, 79, 84].forEach((m, i) => {
    addCelestaNote(sfxL, sfxR, 10.75 + i * 0.24, m, 0.45, 0.082, -0.3 + i * 0.2);
  });
  addDpadClick(sfxL, sfxR, 14.35, true);
  addSparkleSweep(sfxL, sfxR, 14.40, 81, 4, 0.05, 0.075);

  // Act 4: Paint cauldron bubble, Make-10 boat snap, Dino egg crack & Rocket sparkle
  addBubbleSfx(sfxL, sfxR, 16.85);
  addSparkleSweep(sfxL, sfxR, 17.22, 79, 5, 0.05, 0.082);
  addDpadClick(sfxL, sfxR, 17.90, false);
  addDpadClick(sfxL, sfxR, 18.75, true);
  addSparkleSweep(sfxL, sfxR, 19.60, 81, 4, 0.05, 0.072);

  // Act 5: Treasure Chest Pop Fanfare
  addDpadClick(sfxL, sfxR, 22.45, true);
  addSparkleSweep(sfxL, sfxR, 22.52, 77, 7, 0.05, 0.105);

  const { voL, voR, speechGate, hasVoiceover } = loadVoiceoverTrack(lang, voManifestPath);

  const masterL = new Float32Array(TOTAL_SAMPLES);
  const masterR = new Float32Array(TOTAL_SAMPLES);
  for (let i = 0; i < TOTAL_SAMPLES; i++) {
    const t = i / SAMPLE_RATE;
    const masterFade =
      Math.min(1, t / 0.16) * (t > 29.25 ? Math.max(0, 1 - (t - 29.25) / 0.72) : 1.0);
    const duck = hasVoiceover ? speechGate[i] : 0;
    const musicGain = 1.0 - 0.66 * duck; // 1.00 in gaps -> 0.34 (-9.4 dB) under voiceover
    const sfxGain = 1.0 - 0.46 * duck;   // 1.00 in gaps -> 0.54 (-5.3 dB) under voiceover

    masterL[i] = (musicL[i] * musicGain + sfxL[i] * sfxGain) * masterFade + voL[i];
    masterR[i] = (musicR[i] * musicGain + sfxR[i] * sfxGain) * masterFade + voR[i];
  }

  writeStereoWav(outWavPath, masterL, masterR);
  return outWavPath;
}

if (require.main === module) {
  const langArg = process.argv[2] || 'zh';
  const out = process.argv[3] || `/tmp/magic_forest_audio_${langArg}.wav`;
  generateSoundtrack(langArg, out);
  console.log(`Generated '${langArg}' soundtrack:`, out);
}

module.exports = { generateSoundtrack };
