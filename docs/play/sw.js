const VERSION = 'mf-play-v2';

const SHELL = [
  './',
  './index.html',
  './manifest.webmanifest',
  './css/play.css',
  './js/main.js',
  './js/engine.js',
  './js/art.js',
  './js/audio.js',
  './js/data.js',
  './js/scenes/splash.js',
  './js/scenes/home.js',
  './js/scenes/colormatch.js',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './icons/apple-touch-icon.png',
];

const AUDIO = [
  'zh_home_welcome', 'zh_feedback_great', 'zh_feedback_retry',
  'zh_island_color', 'zh_island_number', 'zh_island_logic', 'zh_island_animal',
  'zh_island_vehicle', 'zh_island_dino', 'zh_island_garden', 'zh_island_weather',
  'zh_island_music',
  'zh_q_color_red', 'zh_q_color_yellow', 'zh_q_color_blue', 'zh_q_color_green',
  'zh_q_color_orange', 'zh_q_color_purple', 'zh_q_color_pink',
].map((n) => `./audio/zh/${n}.mp3`);

self.addEventListener('install', (event) => {
  event.waitUntil((async () => {
    const cache = await caches.open(VERSION);
    await Promise.all([...SHELL, ...AUDIO].map((url) =>
      cache.add(url).catch(() => { /* 单个失败不阻塞安装 */ })
    ));
    self.skipWaiting();
  })());
});

self.addEventListener('activate', (event) => {
  event.waitUntil((async () => {
    const keys = await caches.keys();
    await Promise.all(keys.filter((k) => k !== VERSION).map((k) => caches.delete(k)));
    self.clients.claim();
  })());
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  if (req.method !== 'GET') return;

  const url = new URL(req.url);
  if (url.origin !== self.location.origin) return;

  event.respondWith((async () => {
    const cached = await caches.match(req, { ignoreSearch: true });
    if (cached) return cached;

    try {
      const res = await fetch(req);
      if (res && res.status === 200 && res.type === 'basic') {
        const cache = await caches.open(VERSION);
        cache.put(req, res.clone());
      }
      return res;
    } catch {
      if (req.mode === 'navigate') {
        const fallback = await caches.match('./index.html');
        if (fallback) return fallback;
      }
      throw new Error('offline');
    }
  })());
});
