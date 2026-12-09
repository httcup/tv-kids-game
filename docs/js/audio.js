// 音频：语音走 HTMLAudioElement（iOS 静音键不会掐断），音效走 Web Audio 合成。
// 颜色岛用原项目 Serena 录好的语音；其余岛的题干用 speechSynthesis 朗读原文，
// 保证念出来的话和屏幕上的字永远一致。

const BASE = './audio/zh/';

const CLIPS = [
  'zh_home_welcome', 'zh_feedback_great', 'zh_feedback_retry',
  'zh_island_color', 'zh_island_number', 'zh_island_logic', 'zh_island_animal',
  'zh_island_vehicle', 'zh_island_dino', 'zh_island_garden', 'zh_island_weather',
  'zh_island_music',
  'zh_q_color_red', 'zh_q_color_yellow', 'zh_q_color_blue', 'zh_q_color_green',
  'zh_q_color_orange', 'zh_q_color_purple', 'zh_q_color_pink',
];

// 语音文件缺失时的兜底文案
const FALLBACK_TEXT = {
  zh_home_welcome: '欢迎来到魔法森林',
  zh_feedback_great: '太棒了',
  zh_feedback_retry: '再试一次',
  zh_q_color_red: '哪一个是红色',
  zh_q_color_yellow: '哪一个是黄色',
  zh_q_color_blue: '哪一个是蓝色',
  zh_q_color_green: '哪一个是绿色',
  zh_q_color_orange: '哪一个是橙色',
  zh_q_color_purple: '哪一个是紫色',
  zh_q_color_pink: '哪一个是粉色',
};

export class AudioKit {
  constructor() {
    this.pool = new Map();
    this.muted = localStorage.getItem('mf.muted') === '1';
    this.ctx = null;
    this._unlocked = false;
    this._current = null;
    this._voices = new Map();

    // 有些浏览器首次拿不到音色列表，等它准备好了再清缓存
    if ('speechSynthesis' in window) {
      try {
        speechSynthesis.addEventListener('voiceschanged', () => { this._voices.clear(); });
      } catch { /* 忽略 */ }
    }
  }

  preload() {
    for (const name of CLIPS) {
      const el = new Audio();
      el.preload = 'auto';
      el.src = BASE + name + '.mp3';
      this.pool.set(name, el);
    }
  }

  // Web Audio 上下文：懒创建，每次发声前都顺手 resume 一次。
  // 手机切后台、来电、静音键都会把 ctx 挂起，不 resume 就再也没声音。
  _ensureCtx() {
    if (!this.ctx) {
      try {
        const AC = window.AudioContext || window.webkitAudioContext;
        if (AC) this.ctx = new AC();
      } catch { /* 忽略 */ }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      try { this.ctx.resume(); } catch { /* 忽略 */ }
    }
    return this.ctx;
  }

  // 必须在真实手势里调用，否则 iOS / 安卓都不会出声。
  // 每次点击都调一遍：首次做静音预热，之后只负责把 ctx 唤醒。
  unlock() {
    const ctx = this._ensureCtx();

    if (this._unlocked) return;
    this._unlocked = true;

    try {
      if (ctx) {
        const g = ctx.createGain();
        g.gain.value = 0;
        g.connect(ctx.destination);
        const o = ctx.createOscillator();
        o.connect(g);
        o.start();
        o.stop(ctx.currentTime + 0.01);
      }
    } catch { /* 忽略 */ }

    // 逐个静音播一下再暂停，拿到各浏览器的播放许可。
    // 暂停要等 play() 的 promise 落地，否则同步 pause 会让 play 直接 abort，
    // 有些机型就当作"没解锁"。同时别把正在播的那条掐掉。
    for (const el of this.pool.values()) {
      el.muted = true;
      const p = el.play();
      const done = () => {
        if (this._current !== el) {
          try { el.pause(); el.currentTime = 0; } catch { /* 忽略 */ }
        }
        el.muted = false;
      };
      if (p && p.then) p.then(done, () => { el.muted = false; });
      else done();
    }
  }

  setMuted(v) {
    this.muted = v;
    localStorage.setItem('mf.muted', v ? '1' : '0');
    if (v) this.stop();
  }

  play(name) {
    if (this.muted) return;
    const el = this.pool.get(name);
    if (!el) return;
    if (this._current && this._current !== el) {
      this._current.pause();
      try { this._current.currentTime = 0; } catch { /* 忽略 */ }
    }
    this._current = el;
    try {
      el.currentTime = 0;
      const p = el.play();
      if (p && p.catch) p.catch(() => this._speak(name));
    } catch {
      this._speak(name);
    }
  }

  stop() {
    if (this._current) {
      this._current.pause();
      try { this._current.currentTime = 0; } catch { /* 忽略 */ }
      this._current = null;
    }
  }

  // ------------------------------------------------------------ 朗读

  // 按语言挑音色；某些浏览器首次 getVoices() 是空的，靠 voiceschanged 补
  _voiceFor(lang) {
    const key = (lang || 'zh-CN').slice(0, 2).toLowerCase();
    if (this._voices.has(key)) return this._voices.get(key);
    let picked = null;
    try {
      const vs = speechSynthesis.getVoices() || [];
      const norm = (v) => (v.lang || '').replace('_', '-').toLowerCase();
      picked = vs.find((v) => norm(v) === (lang || 'zh-CN').toLowerCase())
        || vs.find((v) => norm(v).startsWith(key))
        || null;
    } catch { /* 忽略 */ }
    this._voices.set(key, picked);
    return picked;
  }

  // 直接朗读一段文字。题干走这条路，念的和屏幕上的字必然一致。
  say(text, lang = 'zh-CN') {
    if (this.muted || !text) return false;
    if (!('speechSynthesis' in window)) return false;
    this.stop();
    try {
      speechSynthesis.cancel();
      const u = new SpeechSynthesisUtterance(text);
      u.lang = lang;
      u.rate = lang.startsWith('zh') ? 0.86 : 0.92;
      u.pitch = 1.08;
      u.volume = 1;
      const v = this._voiceFor(lang);
      if (v) u.voice = v;
      speechSynthesis.speak(u);
      return true;
    } catch {
      return false;
    }
  }

  // 答对时的统一反馈：一句短促的 "GOOD"
  praise() {
    if (this.say('GOOD', 'en-US')) return;
    // 没有语音合成能力时退回录制音，至少还有声音
    this.play('zh_feedback_great');
  }

  _speak(name) {
    const text = FALLBACK_TEXT[name];
    if (!text) return;
    this.say(text);
  }

  // ------------------------------------------------------------ 音效

  _beep({ freq = 660, to = 880, dur = 0.12, type = 'sine', vol = 0.14, delay = 0 }) {
    const ctx = this._ensureCtx();
    if (!ctx || this.muted) return;
    const t0 = ctx.currentTime + delay;
    const osc = ctx.createOscillator();
    const gain = ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(freq, t0);
    osc.frequency.exponentialRampToValueAtTime(Math.max(40, to), t0 + dur);
    gain.gain.setValueAtTime(0, t0);
    gain.gain.linearRampToValueAtTime(vol, t0 + 0.012);
    gain.gain.exponentialRampToValueAtTime(0.0001, t0 + dur);
    osc.connect(gain).connect(this.ctx.destination);
    osc.start(t0);
    osc.stop(t0 + dur + 0.02);
  }

  tap() {
    this._beep({ freq: 520, to: 760, dur: 0.09, vol: 0.1 });
  }

  ding() {
    this._beep({ freq: 880, to: 1320, dur: 0.16, vol: 0.13 });
    this._beep({ freq: 1320, to: 1760, dur: 0.2, vol: 0.08, delay: 0.1 });
  }

  oops() {
    this._beep({ freq: 300, to: 190, dur: 0.22, type: 'triangle', vol: 0.1 });
  }

  whoosh() {
    this._beep({ freq: 240, to: 620, dur: 0.24, type: 'sine', vol: 0.07 });
  }

  // ------------------------------------------------------------ 乐器

  // 音乐岛专用：四种乐器用不同的合成方式，孩子能靠音色分辨
  playInstrument(kind) {
    if (this.muted) return;
    const ctx = this._ensureCtx();
    if (!ctx) return;
    const t = ctx.currentTime + 0.02;

    const tone = (freq, at, dur, type = 'sine', vol = 0.14, glideTo = null) => {
      const osc = ctx.createOscillator();
      const g = ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freq, at);
      if (glideTo) osc.frequency.exponentialRampToValueAtTime(Math.max(40, glideTo), at + dur);
      g.gain.setValueAtTime(0.0001, at);
      g.gain.linearRampToValueAtTime(vol, at + 0.008);
      g.gain.exponentialRampToValueAtTime(0.0001, at + dur);
      osc.connect(g).connect(ctx.destination);
      osc.start(at);
      osc.stop(at + dur + 0.02);
    };

    const noise = (at, dur, vol = 0.16, hz = 2200) => {
      const len = Math.max(1, Math.ceil(ctx.sampleRate * dur));
      const buf = ctx.createBuffer(1, len, ctx.sampleRate);
      const d = buf.getChannelData(0);
      for (let i = 0; i < len; i++) d[i] = (Math.random() * 2 - 1) * (1 - i / len);
      const src = ctx.createBufferSource();
      src.buffer = buf;
      const bp = ctx.createBiquadFilter();
      bp.type = 'bandpass';
      bp.frequency.value = hz;
      bp.Q.value = 0.8;
      const g = ctx.createGain();
      g.gain.value = vol;
      src.connect(bp).connect(g).connect(ctx.destination);
      src.start(at);
    };

    switch (kind) {
      case 'piano':
        // 三连音，正弦 + 泛音，衰减较长
        [523.25, 659.25, 783.99].forEach((f, i) => {
          tone(f, t + i * 0.12, 0.95, 'sine', 0.13);
          tone(f * 2, t + i * 0.12, 0.4, 'triangle', 0.045);
        });
        break;

      case 'drum':
        // 低频鼓皮 + 短噪声，敲两下
        for (const at of [t, t + 0.3]) {
          tone(130, at, 0.28, 'sine', 0.3, 52);
          noise(at, 0.1, 0.15, 2600);
        }
        break;

      case 'xylophone':
        // 三角波短促上行音阶，衰减很快
        [1046.5, 1318.5, 1568, 2093].forEach((f, i) => {
          tone(f, t + i * 0.13, 0.36, 'triangle', 0.11);
          tone(f * 3, t + i * 0.13, 0.14, 'sine', 0.03);
        });
        break;

      case 'bell':
      default:
        // 高音正弦叠泛音，拖尾长
        tone(1046.5, t, 1.15, 'sine', 0.13);
        tone(1568, t, 0.9, 'sine', 0.07);
        tone(2093, t + 0.02, 0.65, 'sine', 0.045);
        break;
    }
  }
}
