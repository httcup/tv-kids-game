#!/usr/bin/env node
/**
 * Multi-Core 60fps 2.5D Picture-Book Motion Promo Video Renderer
 * Synthesizes bilingual TTS voiceover cues (Qwen3-TTS Serena 苏瑶 `zh` & `en`),
 * mixes them with sidechain-ducked marimba/celesta score + frame-synced UI SFX,
 * and outputs 4 H.264 + AAC MP4s:
 *  - docs/promo/magic-forest-promo-zh-16x9.mp4 (1920x1080, 60fps, 30.0s, Chinese VO)
 *  - docs/promo/magic-forest-promo-zh-9x16.mp4 (1080x1920, 60fps, 30.0s, Chinese VO)
 *  - docs/promo/magic-forest-promo-en-16x9.mp4 (1920x1080, 60fps, 30.0s, English VO)
 *  - docs/promo/magic-forest-promo-en-9x16.mp4 (1080x1920, 60fps, 30.0s, English VO)
 *
 * Flags:
 *  --preview-only : Render 24 diagnostic PNG keyframes to /tmp/magic_forest_previews
 *  --audio-only   : Losslessly remux updated zh/en TTS soundtracks onto existing 60fps H.264 MP4s (-c:v copy)
 *  --clean-audio  : Render instrumental-only soundtrack without TTS voiceover
 *  --regen-vo     : Force re-synthesis of TTS voiceover WAVs
 */

const fs = require('fs');
const os = require('os');
const path = require('path');
const { spawn, spawnSync } = require('child_process');
const { renderFrameSvg } = require('./scenes');
const { generateSoundtrack } = require('./generate_audio');

const FPS = 60;
const DURATION = 30.0;
const TOTAL_FRAMES = Math.round(FPS * DURATION); // 1800 frames
const PROMO_DIR = path.resolve(__dirname, '..');
const VO_DIR = '/tmp/magic_forest_vo';
const VO_MANIFEST = path.join(VO_DIR, 'manifest.json');

const VARIANTS = [
  { id: 'zh-16x9', lang: 'zh', w: 1920, h: 1080, out: path.join(PROMO_DIR, 'magic-forest-promo-zh-16x9.mp4') },
  { id: 'zh-9x16', lang: 'zh', w: 1080, h: 1920, out: path.join(PROMO_DIR, 'magic-forest-promo-zh-9x16.mp4') },
  { id: 'en-16x9', lang: 'en', w: 1920, h: 1080, out: path.join(PROMO_DIR, 'magic-forest-promo-en-16x9.mp4') },
  { id: 'en-9x16', lang: 'en', w: 1080, h: 1920, out: path.join(PROMO_DIR, 'magic-forest-promo-en-9x16.mp4') },
];

function ensureVoiceovers(forceRegen = false) {
  if (!forceRegen && fs.existsSync(VO_MANIFEST)) {
    try {
      const m = JSON.parse(fs.readFileSync(VO_MANIFEST, 'utf8'));
      const allExist = ['zh', 'en'].every(
        (l) => Array.isArray(m.cues?.[l]) && m.cues[l].length === 6 && m.cues[l].every((c) => fs.existsSync(c.wavPath))
      );
      if (allExist) return VO_MANIFEST;
    } catch (_) {
      // Fall through to regenerate
    }
  }
  const pyScript = path.join(__dirname, 'generate_voiceover.py');
  const pyArgs = [pyScript, '--out-dir', VO_DIR];
  if (forceRegen) pyArgs.push('--force');
  console.log('[VO] Generating 6-act bilingual TTS voiceovers via generate_voiceover.py...');
  const res = spawnSync('python3', pyArgs, { stdio: 'inherit' });
  if (res.status !== 0) {
    throw new Error('generate_voiceover.py failed');
  }
  return VO_MANIFEST;
}

function renderSinglePng(svgStr, outPng) {
  return new Promise((resolve, reject) => {
    const child = spawn('rsvg-convert', ['-o', outPng], { stdio: ['pipe', 'ignore', 'pipe'] });
    let errBuf = '';
    child.stderr.on('data', (d) => (errBuf += d.toString()));
    child.on('error', reject);
    child.on('close', (code) => {
      if (code === 0) resolve();
      else reject(new Error(`rsvg-convert exited ${code}: ${errBuf}`));
    });
    child.stdin.end(svgStr);
  });
}

async function renderDiagnosticPreviews() {
  const previewDir = '/tmp/magic_forest_previews';
  fs.mkdirSync(previewDir, { recursive: true });
  const sampleTimes = [2.6, 9.8, 14.5, 19.6, 23.8, 28.0];
  const tasks = [];
  for (const v of VARIANTS) {
    for (let i = 0; i < sampleTimes.length; i++) {
      const t = sampleTimes[i];
      const svg = renderFrameSvg({ t, w: v.w, h: v.h, lang: v.lang });
      const outPng = path.join(previewDir, `${v.id}_act${i + 1}.png`);
      tasks.push(renderSinglePng(svg, outPng));
    }
  }
  await Promise.all(tasks);
  console.log(`Rendered ${tasks.length} diagnostic keyframes to ${previewDir}`);
}

function remuxAudioIntoExistingVideo(variant, wavPath) {
  if (!fs.existsSync(variant.out)) {
    throw new Error(`Cannot --audio-only remux; existing video not found: ${variant.out}`);
  }
  const tmpOut = `${variant.out}.remux.mp4`;
  const enc = spawnSync(
    'ffmpeg',
    [
      '-y',
      '-v', 'error',
      '-i', variant.out,
      '-i', wavPath,
      '-map', '0:v:0',
      '-map', '1:a:0',
      '-c:v', 'copy',
      '-c:a', 'aac',
      '-b:a', '192k',
      '-ar', '48000',
      '-shortest',
      '-movflags', '+faststart',
      tmpOut,
    ],
    { stdio: 'inherit' }
  );
  if (enc.status !== 0) {
    fs.rmSync(tmpOut, { force: true });
    throw new Error(`ffmpeg audio remux failed for ${variant.id}`);
  }
  fs.renameSync(tmpOut, variant.out);
  const stat = fs.statSync(variant.out);
  console.log(`[${variant.id}] Remuxed H.264 + TTS AAC -> ${variant.out} (${(stat.size / 1024 / 1024).toFixed(2)} MB)`);
}

async function renderVariantVideo(variant, wavPath, concurrency) {
  const t0 = Date.now();
  const tmpFramesDir = `/tmp/mf_frames_${variant.id}`;
  fs.rmSync(tmpFramesDir, { recursive: true, force: true });
  fs.mkdirSync(tmpFramesDir, { recursive: true });

  let nextFrame = 0;
  async function worker() {
    while (true) {
      const f = nextFrame++;
      if (f >= TOTAL_FRAMES) break;
      const t = f / FPS;
      const svg = renderFrameSvg({ t, w: variant.w, h: variant.h, lang: variant.lang });
      const pngPath = path.join(tmpFramesDir, `f_${String(f).padStart(5, '0')}.png`);
      await renderSinglePng(svg, pngPath);
    }
  }

  console.log(`[${variant.id}] Rendering ${TOTAL_FRAMES} frames (${variant.w}x${variant.h} @ ${FPS}fps) across ${concurrency} workers...`);
  await Promise.all(Array.from({ length: concurrency }, () => worker()));
  const renderSec = ((Date.now() - t0) / 1000).toFixed(1);
  console.log(`[${variant.id}] Frames rendered in ${renderSec}s. Encoding H.264 + AAC MP4...`);

  fs.mkdirSync(path.dirname(variant.out), { recursive: true });
  const enc = spawnSync(
    'ffmpeg',
    [
      '-y',
      '-v', 'error',
      '-framerate', String(FPS),
      '-i', path.join(tmpFramesDir, 'f_%05d.png'),
      '-i', wavPath,
      '-c:v', 'libx264',
      '-preset', 'medium',
      '-crf', '17',
      '-pix_fmt', 'yuv420p',
      '-r', String(FPS),
      '-c:a', 'aac',
      '-b:a', '192k',
      '-ar', '48000',
      '-shortest',
      '-movflags', '+faststart',
      variant.out,
    ],
    { stdio: 'inherit' }
  );

  fs.rmSync(tmpFramesDir, { recursive: true, force: true });
  if (enc.status !== 0) {
    throw new Error(`ffmpeg encoding failed for ${variant.id}`);
  }
  const stat = fs.statSync(variant.out);
  const totalSec = ((Date.now() - t0) / 1000).toFixed(1);
  console.log(`[${variant.id}] Done in ${totalSec}s -> ${variant.out} (${(stat.size / 1024 / 1024).toFixed(2)} MB)`);
}

async function main() {
  const args = process.argv.slice(2);
  if (args.includes('--preview-only')) {
    await renderDiagnosticPreviews();
    return;
  }

  const audioOnly = args.includes('--audio-only');
  const cleanAudio = args.includes('--clean-audio');
  const regenVo = args.includes('--regen-vo');

  const filterId = args.find((a) => !a.startsWith('--'));
  const selected = filterId ? VARIANTS.filter((v) => v.id === filterId) : VARIANTS;
  if (selected.length === 0) {
    throw new Error(`No variant matched: ${filterId}`);
  }

  const voManifestPath = cleanAudio ? null : ensureVoiceovers(regenVo);
  const wavByLang = {};
  for (const v of selected) {
    const audioKey = cleanAudio ? 'clean' : v.lang;
    if (!wavByLang[audioKey]) {
      wavByLang[audioKey] = generateSoundtrack(
        audioKey,
        `/tmp/magic_forest_audio_${audioKey}.wav`,
        voManifestPath
      );
    }
  }

  if (audioOnly) {
    for (const v of selected) {
      const audioKey = cleanAudio ? 'clean' : v.lang;
      remuxAudioIntoExistingVideo(v, wavByLang[audioKey]);
    }
    return;
  }

  const concurrency = Math.max(4, Math.min(16, os.cpus().length - 1));
  for (const v of selected) {
    const audioKey = cleanAudio ? 'clean' : v.lang;
    await renderVariantVideo(v, wavByLang[audioKey], concurrency);
  }
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
