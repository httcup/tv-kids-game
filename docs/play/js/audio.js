// 音频：语音走 HTMLAudioElement（iOS 静音键不会掐断），音效走 Web Audio 合成。

const BASE = './audio/zh/';

const CLIPS = [
  'zh_home_welcome', 'zh_feedback_great', 'zh_feedback_retry',
  'zh_island_color', 'zh_island_number', 'zh_island_logic', 'zh_island_animal',
  'zh_island_vehicle', 'zh_island_dino', 'zh_island_garden', 'zh_island_weather',
  'zh_island_music',
  'zh_q_color_red', 'zh_q_color_yellow', 'zh_q_color_blue', 'zh_q_color_green',
  'zh_q_color_orange', 'zh_q_color_purple', 'zh_q_color_pink',
  // 8 个新岛的题干
  'zh_num_sheep_count_c1_q1', 'zh_sort_bs_q1_prompt', 'zh_animal_food_q1_prompt',
  'zh_vehicle_road_q1_prompt', 'zh_dino_skysea_q1_prompt', 'zh_garden_grow_q1_prompt',
  'zh_weather_outfit_q1_prompt', 'zh_sound_window_intro',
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
  zh_num_sheep_count_c1_q1: '数一数，有几只小羊',
  zh_sort_bs_q1_prompt: '比一比，谁最大',
  zh_animal_food_q1_prompt: '它爱吃什么',
  zh_vehicle_road_q1_prompt: '谁在哪里跑',
  zh_dino_skysea_q1_prompt: '哪一只恐龙住在这里',
  zh_garden_grow_q1_prompt: '我们一起来浇水吧',
  zh_weather_outfit_q1_prompt: '这样的天气要带什么',
  zh_sound_window_intro: '听一听，是什么声音',
};

export class AudioKit {
  constructor() {
    this.pool = new Map();
    this.muted = localStorage.getItem('mf.muted') === '1';
    this.ctx = null;
    this._unlocked = false;
    this._current = null;
  }

  preload() {
    for (const name of CLIPS) {
      const el = new Audio();
      el.preload = 'auto';
      el.src = BASE + name + '.mp3';
      this.pool.set(name, el);
    }
  }

  // 必须在真实手势里调用，否则 iOS 不会出声
  unlock() {
    if (this._unlocked) return;
    this._unlocked = true;

    try {
      const AC = window.AudioContext || window.webkitAudioContext;
      if (AC) {
        this.ctx = new AC();
        if (this.ctx.state === 'suspended') this.ctx.resume();
        const g = this.ctx.createGain();
        g.gain.value = 0;
        g.connect(this.ctx.destination);
        const o = this.ctx.createOscillator();
        o.connect(g);
        o.start();
        o.stop(this.ctx.currentTime + 0.01);
      }
    } catch { /* 忽略 */ }

    for (const el of this.pool.values()) {
      el.muted = true;
      const p = el.play();
      if (p && p.catch) p.catch(() => {});
      el.pause();
      try { el.currentTime = 0; } catch { /* 忽略 */ }
      el.muted = false;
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

  _speak(name) {
    if (this.muted || !('speechSynthesis' in window)) return;
    const text = FALLBACK_TEXT[name];
    if (!text) return;
    try {
      speechSynthesis.cancel();
      const u = new SpeechSynthesisUtterance(text);
      u.lang = 'zh-CN';
      u.rate = 0.92;
      u.pitch = 1.12;
      speechSynthesis.speak(u);
    } catch { /* 忽略 */ }
  }

  // ------------------------------------------------------------ 音效

  _beep({ freq = 660, to = 880, dur = 0.12, type = 'sine', vol = 0.14, delay = 0 }) {
    if (!this.ctx || this.muted) return;
    const t0 = this.ctx.currentTime + delay;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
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
    if (this.muted || !this.ctx) return;
    const ctx = this.ctx;
    if (ctx.state === 'suspended') ctx.resume();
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
