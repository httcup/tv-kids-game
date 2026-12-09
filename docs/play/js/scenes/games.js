// 8 个岛的玩法定义。全部走 QuizScene 框架，各自提供题目数据与绘制方式；
// 花园岛是「浇水养成」，用独立的 GrowScene。

import { QuizScene } from './quiz.js';
import { drawItem } from '../items.js';
import { Backdrop, drawStar, drawSparkle, circle, rr } from '../art.js';
import { clamp, easeOutBack, hitRect } from '../engine.js';
import { shuffle } from '../data.js';

const ROUNDS = 5;

function pickN(list, n) {
  return shuffle(list).slice(0, n);
}

function iconOption(ctx, c, ratio = 0.3) {
  const s = Math.min(c.w, c.h) * ratio;
  drawItem(ctx, c.item.kind, c.x + c.w / 2, c.y + c.h / 2, s, c.item.color);
}

// ---------------------------------------------------------------- 数字

export function numberConfig() {
  return {
    hasStimulus: true,
    optionCount: 3,
    doneTitle: '数得真准！',
    buildRounds() {
      const nums = pickN([1, 2, 3, 4, 5], ROUNDS);
      return nums.map((n) => {
        const wrongs = pickN([1, 2, 3, 4, 5].filter((x) => x !== n), 2);
        return {
          voice: 'zh_num_sheep_count_c1_q1',
          prompt: '数一数，有几只小羊？',
          stimulus: { count: n },
          options: shuffle([n, ...wrongs]).map((v) => ({
            key: 'n' + v, kind: 'num', num: v,
          })),
          answer: 'n' + n,
          hint: '再数一遍',
        };
      });
    },
    drawStimulus(ctx, rect, time) {
      const round = this._round;
      const n = round.stimulus.count;
      const perRow = Math.min(n, 3);
      const rows = Math.ceil(n / perRow);
      const cellW = Math.min(rect.w / 3, 128);
      const cellH = rect.h / rows;
      for (let i = 0; i < n; i++) {
        const r = Math.floor(i / perRow);
        const col = i % perRow;
        const inRow = Math.min(perRow, n - r * perRow);
        const rowW = inRow * cellW;
        const x = rect.x + (rect.w - rowW) / 2 + col * cellW + cellW / 2;
        const y = rect.y + r * cellH + cellH / 2;
        const bob = Math.sin(time * 2.2 + i * 0.9) * 2.5;
        drawItem(ctx, 'sheep', x, y + bob, Math.min(cellW, cellH) * 0.34);
      }
    },
    drawOption(ctx, c) {
      const v = c.item.num;
      ctx.save();
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillStyle = '#3f6b3a';
      ctx.font = `600 ${Math.min(c.w, c.h) * 0.46}px "PingFang SC", system-ui, sans-serif`;
      ctx.fillText(String(v), c.x + c.w / 2, c.y + c.h * 0.44);
      ctx.fillStyle = 'rgba(122, 148, 116, 0.6)';
      for (let i = 0; i < v; i++) {
        const dotR = Math.min(c.w, c.h) * 0.035;
        const gap = dotR * 2.9;
        const total = v * gap - dotR;
        circle(ctx, c.x + c.w / 2 - total / 2 + i * gap, c.y + c.h * 0.76, dotR);
        ctx.fill();
      }
      ctx.restore();
    },
  };
}

// ---------------------------------------------------------------- 逻辑

export function logicConfig() {
  const SIZES = [0.56, 0.8, 1.06];
  return {
    hasStimulus: false,
    optionCount: 3,
    doneTitle: '分得真清楚！',
    buildRounds() {
      const modes = ['max', 'min', 'max', 'min', 'max'];
      return modes.map((mode) => {
        const scales = shuffle(SIZES);
        const target = mode === 'max' ? Math.max(...scales) : Math.min(...scales);
        return {
          voice: 'zh_sort_bs_q1_prompt',
          prompt: mode === 'max' ? '哪一只熊最大？' : '哪一只熊最小？',
          options: scales.map((s, i) => ({
            key: 'b' + i, kind: 'bear', scale: s, color: '#b98a5c',
          })),
          answer: 'b' + scales.indexOf(target),
          hint: '比一比个头',
        };
      });
    },
    drawOption(ctx, c) {
      const s = Math.min(c.w, c.h) * 0.36 * (c.item.scale / 1.06);
      drawItem(ctx, 'bear', c.x + c.w / 2, c.y + c.h / 2, s);
    },
  };
}

// ---------------------------------------------------------------- 动物

export function animalConfig() {
  const PAIRS = [
    { animal: 'rabbit', food: 'carrot', label: '小兔子' },
    { animal: 'monkey', food: 'banana', label: '小猴子' },
    { animal: 'bear', food: 'honey', label: '小熊' },
    { animal: 'bird', food: 'worm', label: '小鸟' },
  ];
  const FOODS = ['carrot', 'banana', 'honey', 'worm'];
  const COLORS = { carrot: '#ef8a3c', banana: '#f2c14e', honey: '#e0a33c', worm: '#f2a0a8' };
  return {
    hasStimulus: true,
    optionCount: 3,
    doneTitle: '都吃对啦！',
    buildRounds() {
      return shuffle(PAIRS).map((p) => {
        const wrongs = pickN(FOODS.filter((f) => f !== p.food), 2);
        return {
          voice: 'zh_animal_food_q1_prompt',
          prompt: `${p.label}爱吃什么？`,
          stimulus: { animal: p.animal },
          options: shuffle([p.food, ...wrongs]).map((f) => ({
            key: f, kind: f, color: COLORS[f],
          })),
          answer: p.food,
          hint: '它平时吃什么',
        };
      });
    },
    drawStimulus(ctx, rect, time) {
      const a = this._round.stimulus.animal;
      const cx = rect.x + rect.w / 2;
      const cy = rect.y + rect.h / 2 + Math.sin(time * 2) * 3;
      const s = Math.min(rect.h * 0.42, 56);
      ctx.save();
      const halo = ctx.createRadialGradient(cx, cy, s * 0.2, cx, cy, s * 1.55);
      halo.addColorStop(0, 'rgba(255, 255, 255, 0.72)');
      halo.addColorStop(0.55, 'rgba(255, 255, 255, 0.4)');
      halo.addColorStop(1, 'rgba(255, 255, 255, 0)');
      ctx.fillStyle = halo;
      ctx.fillRect(rect.x - 20, rect.y - 20, rect.w + 40, rect.h + 40);
      ctx.restore();
      drawItem(ctx, a, cx, cy, s);
    },
    drawOption(ctx, c) {
      iconOption(ctx, c, 0.3);
    },
  };
}

// ---------------------------------------------------------------- 交通

export function vehicleConfig() {
  const SET = [
    { kind: 'car', color: '#ef7b6c', place: '马路上跑', voice: 'zh_vehicle_road_q1_prompt' },
    { kind: 'boat', color: '#5b9be8', place: '水里开', voice: 'zh_vehicle_road_q1_prompt' },
    { kind: 'plane', color: '#8d8ee8', place: '天上飞', voice: 'zh_vehicle_road_q1_prompt' },
  ];
  return {
    hasStimulus: false,
    optionCount: 3,
    doneTitle: '都找到啦！',
    buildRounds() {
      return shuffle(SET).map((t) => ({
        voice: t.voice,
        prompt: `谁在${t.place}？`,
        options: SET.map((o) => ({ key: o.kind, kind: o.kind, color: o.color })),
        answer: t.kind,
        hint: '想想它在哪里',
      }));
    },
    drawOption(ctx, c) {
      iconOption(ctx, c, 0.3);
    },
  };
}

// ---------------------------------------------------------------- 恐龙

export function dinoConfig() {
  const SET = [
    { kind: 'icthy', color: '#5b9be8', place: '海里' },
    { kind: 'ptero', color: '#4fbfae', place: '天上' },
    { kind: 'trex', color: '#6cbb63', place: '陆地上' },
  ];
  return {
    hasStimulus: false,
    optionCount: 3,
    doneTitle: '恐龙专家！',
    buildRounds() {
      return shuffle(SET).map((t) => ({
        voice: 'zh_dino_skysea_q1_prompt',
        prompt: `哪一只恐龙住在${t.place}？`,
        options: SET.map((o) => ({ key: o.kind, kind: o.kind, color: o.color })),
        answer: t.kind,
        hint: '想想它住在哪里',
      }));
    },
    drawOption(ctx, c) {
      iconOption(ctx, c, 0.3);
    },
  };
}

// ---------------------------------------------------------------- 天气

export function weatherConfig() {
  const SET = [
    { weather: 'rain', prompt: '下雨了，要带什么？', item: 'umbrella', color: '#ef7b6c', label: '雨伞' },
    { weather: 'sun', prompt: '太阳好大，要戴什么？', item: 'glasses', color: '#4a4a44', label: '太阳镜' },
    { weather: 'snow', prompt: '好冷呀，要围什么？', item: 'scarf', color: '#ef92b4', label: '围巾' },
  ];
  return {
    hasStimulus: true,
    optionCount: 3,
    doneTitle: '准备得真好！',
    buildRounds() {
      return SET.map((t) => ({
        voice: 'zh_weather_outfit_q1_prompt',
        prompt: t.prompt,
        stimulus: { weather: t.weather },
        options: SET.map((o) => ({ key: o.item, kind: o.item, color: o.color })),
        answer: t.item,
        hint: '看看外面的天气',
      }));
    },
    drawStimulus(ctx, rect, time) {
      const w = this._round.stimulus.weather;
      const cx = rect.x + rect.w / 2;
      const cy = rect.y + rect.h / 2 + Math.sin(time * 1.8) * 3;
      drawItem(ctx, w, cx, cy, Math.min(rect.h * 0.4, 50));
    },
    drawOption(ctx, c) {
      iconOption(ctx, c, 0.3);
    },
  };
}

// ---------------------------------------------------------------- 音乐

export function musicConfig() {
  const INSTR = [
    { kind: 'piano', color: '#f4efe2', label: '钢琴' },
    { kind: 'drum', color: '#ef7b6c', label: '小鼓' },
    { kind: 'xylophone', color: '#6fc47a', label: '木琴' },
    { kind: 'bell', color: '#f0c14e', label: '铃铛' },
  ];
  return {
    hasStimulus: true,
    stimulusTappable: true,
    optionCount: 4,
    doneTitle: '耳朵真灵！',
    buildRounds() {
      return shuffle(INSTR).map((t) => ({
        prompt: '听一听，是哪个乐器？',
        stimulus: { kind: t.kind },
        options: INSTR.map((o) => ({ key: o.kind, kind: o.kind, color: o.color })),
        answer: t.kind,
        hint: '再听一次',
        onEnter: (scene) => scene.app.audio.playInstrument(t.kind),
      }));
    },
    drawStimulus(ctx, rect, time) {
      const round = this._round;
      const cx = rect.x + rect.w / 2;
      const cy = rect.y + rect.h / 2;
      const r = Math.min(rect.h * 0.34, 42);
      const pulse = 1 + Math.sin(time * 3) * 0.04;

      ctx.save();
      ctx.shadowColor = 'rgba(74,110,62,0.18)';
      ctx.shadowBlur = 12;
      ctx.shadowOffsetY = 4;
      ctx.fillStyle = '#fffefb';
      circle(ctx, cx, cy, r * pulse);
      ctx.fill();
      ctx.restore();

      ctx.save();
      ctx.strokeStyle = 'rgba(198,178,134,0.5)';
      ctx.lineWidth = 1;
      circle(ctx, cx, cy, r * pulse);
      ctx.stroke();
      ctx.restore();

      // 喇叭图标
      ctx.save();
      ctx.translate(cx, cy);
      ctx.fillStyle = '#4a8b45';
      ctx.beginPath();
      ctx.moveTo(-9, -5);
      ctx.lineTo(-4, -5);
      ctx.lineTo(2, -10);
      ctx.lineTo(2, 10);
      ctx.lineTo(-4, 5);
      ctx.lineTo(-9, 5);
      ctx.closePath();
      ctx.fill();
      ctx.strokeStyle = '#4a8b45';
      ctx.lineWidth = 2;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.arc(2, 0, 8, -0.9, 0.9);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(2, 0, 13, -0.85, 0.85);
      ctx.stroke();
      ctx.restore();

      ctx.save();
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillStyle = 'rgba(74,139,69,0.7)';
      ctx.font = '400 11px "PingFang SC", system-ui, sans-serif';
      ctx.fillText('点这里再听一次', cx, cy + r + 14);
      ctx.restore();
    },
    drawOption(ctx, c) {
      iconOption(ctx, c, 0.34);
    },
  };
}

// ---------------------------------------------------------------- 场景子类

class MiniScene extends QuizScene {
  constructor(app, island, cfg) {
    super(app, island, cfg);
    this._cfg = cfg;
  }

  // 把当前题暴露给绘制回调
  draw(ctx, W, H, time) {
    this._round = this.rounds[Math.min(this.index, this.rounds.length - 1)];
    this.cfg._round = this._round;
    super.draw(ctx, W, H, time);
  }

  _ask() {
    super._ask();
    const r = this.rounds[this.index];
    if (r && r.onEnter) r.onEnter(this);
  }

  onDown(x, y) {
    if (!this.W) this._layout(640, 360);
    // 音乐岛：点喇叭区重播乐器声
    if (this.cfg.stimulusTappable && this.stimRect && hitRect(this.stimRect, x, y)) {
      this.pressed = '__instrument';
      return;
    }
    super.onDown(x, y);
  }

  onUp(x, y) {
    if (this.pressed === '__instrument') {
      this.pressed = null;
      const r = this.rounds[Math.min(this.index, this.rounds.length - 1)];
      if (r && r.stimulus && r.stimulus.kind) this.app.audio.playInstrument(r.stimulus.kind);
      return;
    }
    super.onUp(x, y);
  }
}

export function makeGameScene(app, island) {
  const builders = {
    number: numberConfig,
    logic: logicConfig,
    animal: animalConfig,
    vehicle: vehicleConfig,
    dino: dinoConfig,
    weather: weatherConfig,
    music: musicConfig,
  };
  const build = builders[island.id];
  if (!build) return null;
  return new MiniScene(app, island, build());
}

// ---------------------------------------------------------------- 花园（浇水养成）

export class GardenScene {
  constructor(app, island) {
    this.app = app;
    this.island = island;
    this.backdrop = new Backdrop();
    this.stage = 0;
    this.seedIndex = 0;
    this.total = 3;
    this.stars = 0;
    this.state = 'grow';
    this.drops = [];
    this.confetti = [];
    this.enterT = 0;
    this.doneAt = 0;
    this.doneBtn = null;
    this.pressed = null;
  }

  enter() {
    this.enterAt = performance.now();
    this.app.audio.play('zh_garden_grow_q1_prompt');
  }

  exit() {
    this.app.audio.stop();
  }

  update(dt) {
    this.enterT = (performance.now() - this.enterAt) / 1000;
    for (let i = this.drops.length - 1; i >= 0; i--) {
      const d = this.drops[i];
      d.vy += 460 * dt;
      d.y += d.vy * dt;
      d.life -= dt;
      if (d.life <= 0) this.drops.splice(i, 1);
    }
    for (let i = this.confetti.length - 1; i >= 0; i--) {
      const p = this.confetti[i];
      p.life -= dt;
      p.vy += 210 * dt;
      p.x += p.vx * dt;
      p.y += p.vy * dt;
      p.rot += p.spin * dt;
      if (p.life <= 0) this.confetti.splice(i, 1);
    }
    if (this.state === 'bloom' && this.doneAt && performance.now() - this.doneAt > 1500) {
      this.doneAt = 0;
      this.seedIndex += 1;
      this.stage = 0;
      this.confetti.length = 0;
      if (this.seedIndex >= this.total) {
        this.state = 'done';
        this.app.audio.play('zh_feedback_great');
      } else {
        this.state = 'grow';
      }
    }
  }

  _layout(W, H) {
    this.W = W;
    this.H = H;
    this.backBtn = { x: 14, y: 12, w: 30, h: 30 };
    const bw = 120, bh = 44;
    this.waterBtn = { x: (W - bw) / 2, y: H - bh - 22, w: bw, h: bh };
    this.plantCx = W / 2;
    this.plantCy = H * 0.5;
    this.bubble = { x: 0, y: 40, w: W, h: 32 };
  }

  onDown(x, y) {
    if (!this.W) this._layout(640, 360);
    if (hitRect(this.backBtn, x, y)) { this.pressed = '__back'; return; }
    if (this.state === 'grow' && hitRect(this.waterBtn, x, y)) { this.pressed = '__water'; return; }
    if (this.state === 'done' && this.doneBtn && hitRect(this.doneBtn, x, y)) this.pressed = '__done';
  }

  onUp(x, y) {
    const pressed = this.pressed;
    this.pressed = null;

    if (pressed === '__back' && hitRect(this.backBtn, x, y)) {
      this.app.audio.tap();
      this.app.go(this.app.makeHome());
      return;
    }
    if (pressed === '__done' && this.doneBtn && hitRect(this.doneBtn, x, y)) {
      this.app.audio.tap();
      this.app.go(this.app.makeHome());
      return;
    }
    if (pressed === '__water' && this.state === 'grow' && hitRect(this.waterBtn, x, y)) {
      this._water();
    }
  }

  _water() {
    this.app.audio.tap();
    this.stage += 1;
    // 水从上方落到花盆里
    for (let i = 0; i < 12; i++) {
      this.drops.push({
        x: this.plantCx + (Math.random() - 0.5) * 62,
        y: this.plantCy - 58 - Math.random() * 18,
        vy: 30 + Math.random() * 50,
        life: 0.5 + Math.random() * 0.2,
      });
    }
    if (this.stage >= 3) {
      this.state = 'bloom';
      this.stars += 1;
      this.doneAt = performance.now();
      this.app.audio.ding();
      this.app.audio.play('zh_feedback_great');
      this._burst(this.plantCx, this.plantCy - 30);
    }
  }

  _burst(cx, cy) {
    const palette = ['#ffd76e', '#ff9f6e', '#7ed17a', '#8fbdf0', '#f0a0d0'];
    for (let i = 0; i < 24; i++) {
      const a = Math.random() * Math.PI * 2;
      const sp = 60 + Math.random() * 120;
      this.confetti.push({
        x: cx, y: cy,
        vx: Math.cos(a) * sp,
        vy: Math.sin(a) * sp - 60,
        rot: Math.random() * 6,
        spin: (Math.random() - 0.5) * 10,
        size: 3 + Math.random() * 3,
        color: palette[i % palette.length],
        life: 0.7 + Math.random() * 0.5,
      });
    }
  }

  draw(ctx, W, H, time) {
    this._layout(W, H);
    this.backdrop.draw(ctx, this.app.engine, W, H);

    // 返回
    const b = this.backBtn;
    ctx.save();
    ctx.fillStyle = 'rgba(255,255,255,0.82)';
    ctx.shadowColor = 'rgba(74,110,62,0.16)';
    ctx.shadowBlur = 8;
    ctx.shadowOffsetY = 2;
    circle(ctx, b.x + b.w / 2, b.y + b.h / 2, 13);
    ctx.fill();
    ctx.restore();
    ctx.save();
    ctx.strokeStyle = '#4a8b45';
    ctx.lineWidth = 1.8;
    ctx.lineCap = 'round';
    ctx.lineJoin = 'round';
    ctx.beginPath();
    ctx.moveTo(b.x + 17, b.y + 8);
    ctx.lineTo(b.x + 11, b.y + 15);
    ctx.lineTo(b.x + 17, b.y + 22);
    ctx.stroke();
    ctx.restore();

    this._drawBubble(ctx, W);

    // 进度：几朵花
    for (let i = 0; i < this.total; i++) {
      drawStar(ctx, W / 2 - (this.total - 1) * 11 + i * 22, 22, 7.4,
        i < this.stars ? '#ffd76e' : 'rgba(255,255,255,0.78)');
    }

    // 花盆
    const px = this.plantCx;
    const py = this.plantCy + 46;
    ctx.save();
    ctx.fillStyle = '#c98a4e';
    ctx.beginPath();
    ctx.moveTo(px - 38, py - 12);
    ctx.lineTo(px + 38, py - 12);
    ctx.lineTo(px + 28, py + 30);
    ctx.lineTo(px - 28, py + 30);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#a8723d';
    rr(ctx, px - 42, py - 18, 84, 12, 5);
    ctx.fill();
    ctx.restore();

    // 植物
    const grow = this.state === 'bloom' ? 1 : Math.min(this.stage / 3, 1);
    const base = 54;
    if (this.state === 'bloom') {
      const pop = easeOutBack(clamp((performance.now() - this.doneAt) / 420, 0, 1));
      drawItem(ctx, 'flowerPlant', px, py - 34, base * (1 + pop * 0.08));
    } else if (this.stage === 0) {
      drawItem(ctx, 'seed', px, py - 6, 26);
    } else {
      drawItem(ctx, 'sprout', px, py - 16 - grow * 14, base * (0.55 + grow * 0.4));
    }

    // 水滴
    for (const d of this.drops) {
      ctx.save();
      ctx.globalAlpha = clamp(d.life * 2.4, 0, 1);
      ctx.fillStyle = '#6cc3e8';
      ctx.beginPath();
      ctx.ellipse(d.x, d.y, 2.6, 4, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    }

    // 浇水进度点
    if (this.state !== 'done') {
      for (let i = 0; i < 3; i++) {
        ctx.save();
        ctx.fillStyle = i < this.stage ? '#6cc3e8' : 'rgba(255, 255, 255, 0.85)';
        circle(ctx, px - 13 + i * 13, py + 44, 4);
        ctx.fill();
        ctx.restore();
      }
    }

    this._drawButton(ctx, time);
    this._drawConfetti(ctx);

    if (this.state === 'done') this._drawDone(ctx, W, H, time);
  }

  _drawBubble(ctx, W) {
    const text = this.state === 'bloom' ? '开花啦！' : '浇三次水，小花就会开';
    const font = '600 14px "PingFang SC", system-ui, sans-serif';
    ctx.save();
    ctx.font = font;
    const tw = ctx.measureText(text).width;
    ctx.restore();

    const w = Math.min(tw + 46, W - 36);
    const x = (W - w) / 2;
    const y = this.bubble.y;
    const h = this.bubble.h;

    ctx.save();
    ctx.fillStyle = 'rgba(255, 254, 248, 0.95)';
    ctx.shadowColor = 'rgba(74,110,62,0.14)';
    ctx.shadowBlur = 10;
    ctx.shadowOffsetY = 3;
    rr(ctx, x, y, w, h, h / 2);
    ctx.fill();
    ctx.restore();

    // 喇叭图标
    const sx = x + 18;
    const sy = y + h / 2;
    ctx.save();
    ctx.fillStyle = '#7fb377';
    ctx.beginPath();
    ctx.moveTo(sx - 4, sy - 2.4);
    ctx.lineTo(sx - 1.6, sy - 2.4);
    ctx.lineTo(sx + 1, sy - 4.8);
    ctx.lineTo(sx + 1, sy + 4.8);
    ctx.lineTo(sx - 1.6, sy + 2.4);
    ctx.lineTo(sx - 4, sy + 2.4);
    ctx.closePath();
    ctx.fill();
    ctx.strokeStyle = '#7fb377';
    ctx.lineWidth = 1.1;
    ctx.beginPath();
    ctx.arc(sx + 1.2, sy, 3.6, -0.9, 0.9);
    ctx.stroke();
    ctx.restore();

    ctx.save();
    ctx.textAlign = 'left';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#3f6b3a';
    ctx.font = font;
    ctx.fillText(text, x + 28, sy + 0.5);
    ctx.restore();

    this.bubble = { x, y, w, h };
  }

  _drawButton(ctx, time) {
    if (this.state === 'done') return;
    const b = this.waterBtn;
    const enabled = this.state === 'grow';
    const bob = enabled ? Math.sin(time * 2.4) * 2 : 0;

    ctx.save();
    ctx.globalAlpha = enabled ? 1 : 0.5;
    ctx.shadowColor = 'rgba(58, 110, 52, 0.25)';
    ctx.shadowBlur = 12;
    ctx.shadowOffsetY = 5;
    const g = ctx.createLinearGradient(0, b.y + bob, 0, b.y + b.h + bob);
    g.addColorStop(0, '#7cc9e8');
    g.addColorStop(1, '#4d9dc4');
    ctx.fillStyle = g;
    rr(ctx, b.x, b.y + bob, b.w, b.h, b.h / 2);
    ctx.fill();
    ctx.restore();

    drawItem(ctx, 'waterDrop', b.x + 26, b.y + b.h / 2 + bob, 13, '#ffffff');

    ctx.save();
    ctx.fillStyle = '#ffffff';
    ctx.textAlign = 'left';
    ctx.textBaseline = 'middle';
    ctx.font = '600 15px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('浇水', b.x + 44, b.y + b.h / 2 + bob + 0.5);
    ctx.restore();
  }

  _drawConfetti(ctx) {
    for (const p of this.confetti) {
      ctx.save();
      ctx.globalAlpha = clamp(p.life / 0.4, 0, 1);
      ctx.translate(p.x, p.y);
      ctx.rotate(p.rot);
      ctx.fillStyle = p.color;
      rr(ctx, -p.size / 2, -p.size / 4, p.size, p.size / 2, 1);
      ctx.fill();
      ctx.restore();
    }
  }

  _drawDone(ctx, W, H, time) {
    ctx.save();
    ctx.globalAlpha = 1;
    ctx.fillStyle = '#fdf8e7';
    ctx.fillRect(0, 0, W, H);
    ctx.restore();

    const cx = W / 2;
    const cy = H * 0.34;
    for (let i = 0; i < 8; i++) {
      const a = time * 0.8 + (i / 8) * Math.PI * 2;
      drawSparkle(ctx, cx + Math.cos(a) * 118, cy + Math.sin(a) * 54, 4, 0.5);
    }
    drawItem(ctx, 'flowerPlant', cx, cy, 44);

    ctx.save();
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#3f6b3a';
    ctx.font = '600 23px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('开花了！', cx, H * 0.62);
    ctx.fillStyle = 'rgba(74, 139, 69, 0.8)';
    ctx.font = '400 13px "PingFang SC", system-ui, sans-serif';
    ctx.fillText(`你种出了 ${this.stars} 朵花`, cx, H * 0.62 + 24);
    ctx.restore();

    const bw = 150, bh = 38;
    const bx = cx - bw / 2;
    const by = H * 0.82 - bh / 2;
    ctx.save();
    ctx.shadowColor = 'rgba(58, 110, 52, 0.28)';
    ctx.shadowBlur = 12;
    ctx.shadowOffsetY = 5;
    const g = ctx.createLinearGradient(0, by, 0, by + bh);
    g.addColorStop(0, '#78c96a');
    g.addColorStop(1, '#4f9c48');
    ctx.fillStyle = g;
    rr(ctx, bx, by, bw, bh, bh / 2);
    ctx.fill();
    ctx.restore();

    ctx.save();
    ctx.fillStyle = '#ffffff';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.font = '600 15px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('回到森林', cx, by + bh / 2 + 0.5);
    ctx.restore();

    this.doneBtn = { x: bx, y: by, w: bw, h: bh };
  }
}
