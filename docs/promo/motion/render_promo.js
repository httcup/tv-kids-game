#!/usr/bin/env node
/**
 * Multi-Core 60fps 2.5D Picture-Book Motion Promo Video Renderer
 * Outputs 4 H.264 + AAC MP4s:
 *  - docs/promo/magic-forest-promo-zh-16x9.mp4 (1920x1080, 60fps, 30.0s)
 *  - docs/promo/magic-forest-promo-zh-9x16.mp4 (1080x1920, 60fps, 30.0s)
 *  - docs/promo/magic-forest-promo-en-16x9.mp4 (1920x1080, 60fps, 30.0s)
 *  - docs/promo/magic-forest-promo-en-9x16.mp4 (1080x1920, 60fps, 30.0s)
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

const VARIANTS = [
  { id: 'zh-16x9', lang: 'zh', w: 1920, h: 1080, out: path.join(PROMO_DIR, 'magic-forest-promo-zh-16x9.mp4') },
  { id: 'zh-9x16', lang: 'zh', w: 1080, h: 1920, out: path.join(PROMO_DIR, 'magic-forest-promo-zh-9x16.mp4') },
  { id: 'en-16x9', lang: 'en', w: 1920, h: 1080, out: path.join(PROMO_DIR, 'magic-forest-promo-en-16x9.mp4') },
  { id: 'en-9x16', lang: 'en', w: 1080, h: 1920, out: path.join(PROMO_DIR, 'magic-forest-promo-en-9x16.mp4') },
];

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
  const sampleTimes = [2.6, 7.8, 14.3, 18.8, 23.6, 28.0];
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

  const filterId = args.find((a) => !a.startsWith('--'));
  const selected = filterId ? VARIANTS.filter((v) => v.id === filterId) : VARIANTS;
  if (selected.length === 0) {
    throw new Error(`No variant matched: ${filterId}`);
  }

  const cleanAudioWav = generateSoundtrack('clean', '/tmp/magic_forest_audio_clean.wav');

  const concurrency = Math.max(4, Math.min(16, os.cpus().length - 1));
  for (const v of selected) {
    await renderVariantVideo(v, cleanAudioWav, concurrency);
  }
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
