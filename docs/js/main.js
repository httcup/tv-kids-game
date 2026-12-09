import { Engine } from './engine.js';
import { AudioKit } from './audio.js';
import { SplashScene } from './scenes/splash.js';
import { HomeScene } from './scenes/home.js';
import { ColorMatchScene } from './scenes/colormatch.js';
import { makeGameScene, GardenScene } from './scenes/games.js';

const canvas = document.getElementById('stage');
const engine = new Engine(canvas);
const audio = new AudioKit();
audio.preload();

const app = {
  engine,
  audio,
  go: (scene) => engine.go(scene),
  makeHome: () => new HomeScene(app),
  makeColorMatch: (island) => new ColorMatchScene(app, island),
  // 所有岛屿的入口：颜色岛是原版一比一移植，花园是浇水养成，其余走通用答题框架
  startIsland: (island) => {
    if (island.id === 'color') return new ColorMatchScene(app, island);
    if (island.id === 'garden') return new GardenScene(app, island);
    return makeGameScene(app, island) || new ColorMatchScene(app, island);
  },
};

engine.go(new SplashScene(app));
engine.start();

// 收起启动遮罩（不依赖 rAF，后台标签页也能正常收起）
setTimeout(() => {
  const boot = document.getElementById('boot');
  if (!boot) return;
  boot.classList.add('is-gone');
  setTimeout(() => boot.remove(), 500);
}, 300);

// 切后台时停掉语音，避免回来还在播
document.addEventListener('visibilitychange', () => {
  if (document.hidden) audio.stop();
  else audio.unlock();
});

// 手机上音频必须由真实手势解锁。这里挂一个全局监听：
// 首次负责静音预热，之后每次点击顺手把被挂起的 AudioContext 唤醒。
const wakeAudio = () => audio.unlock();
window.addEventListener('pointerdown', wakeAudio, { passive: true });
window.addEventListener('touchstart', wakeAudio, { passive: true });
window.addEventListener('keydown', wakeAudio);
window.addEventListener('focus', wakeAudio);

// 阻止双击缩放 / 双指手势
document.addEventListener('gesturestart', (e) => e.preventDefault());
document.addEventListener('dblclick', (e) => e.preventDefault(), { passive: false });

// PWA 离线缓存（本地开发时反注册，避免缓存掩盖改动）
const DEV = /^(localhost|127\.0\.0\.1)$/.test(location.hostname);
if ('serviceWorker' in navigator) {
  if (DEV) {
    navigator.serviceWorker.getRegistrations()
      .then((rs) => rs.forEach((r) => r.unregister()))
      .catch(() => {});
  } else {
    // 新版本接管后自动刷新一次，避免老用户停在旧代码上
    const hadController = !!navigator.serviceWorker.controller;
    let refreshing = false;
    navigator.serviceWorker.addEventListener('controllerchange', () => {
      if (!hadController || refreshing) return;
      refreshing = true;
      location.reload();
    });

    window.addEventListener('load', () => {
      navigator.serviceWorker.register('./sw.js').catch(() => {});
    });
  }
}
