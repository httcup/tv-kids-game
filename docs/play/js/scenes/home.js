import { Backdrop, drawCard, drawBadge, drawIslandIcon, drawCloud, circle, rr, hexA } from '../art.js';
import { clamp, easeOut, hitRect } from '../engine.js';
import { ISLANDS } from '../data.js';

export class HomeScene {
  constructor(app) {
    this.app = app;
    this.backdrop = new Backdrop();
    this.cards = [];
    this.pressed = null;
    this.pressT = {};
    this.toast = null;
    this.toastT = 0;
    this.soundBtn = null;
    this.enterT = 0;
  }

  enter() {
    this.enterAt = performance.now();
    this.enterT = 0;
    this.app.audio.stop();
  }

  update(dt) {
    // 用墙钟算入场进度：即使没有帧循环（后台标签页），再次渲染时也是正确状态
    this.enterT = (performance.now() - this.enterAt) / 1000;
    if (this.toastT > 0) {
      this.toastT -= dt;
      if (this.toastT <= 0) this.toast = null;
    }
    for (const k of Object.keys(this.pressT)) {
      const target = this.pressed === k ? 1 : 0;
      this.pressT[k] += (target - this.pressT[k]) * Math.min(1, dt * 16);
    }
  }

  _layout(W, H) {
    const padX = 18;
    const topH = 58;
    const bottomPad = 14;
    const gap = 10;

    const gridW = Math.min(W - padX * 2, 640);
    const availH = H - topH - bottomPad;

    const cellH = (availH - gap * 2) / 3;
    let cellW = (gridW - gap * 2) / 3;
    cellW = Math.min(cellW, cellH * 1.9);

    const totalW = cellW * 3 + gap * 2;
    const totalH = cellH * 3 + gap * 2;
    const x0 = (W - totalW) / 2;
    const y0 = topH + (availH - totalH) / 2;

    this.cards = ISLANDS.map((island, i) => {
      const col = i % 3;
      const row = Math.floor(i / 3);
      return {
        island,
        x: x0 + col * (cellW + gap),
        y: y0 + row * (cellH + gap),
        w: cellW,
        h: cellH,
        horizontal: cellW / cellH >= 1.45,
      };
    });

    this.topH = topH;
    this.H = H;
    this.W = W;
  }

  onDown(x, y) {
    this._layout(this.W || 640, this.H || 360);
    if (this.soundBtn && hitRect(this.soundBtn, x, y)) {
      this.pressed = '__sound';
      return;
    }
    for (const c of this.cards) {
      if (hitRect(c, x, y)) {
        this.pressed = c.island.id;
        this.pressT[c.island.id] = this.pressT[c.island.id] || 0;
        return;
      }
    }
    this.pressed = null;
  }

  onUp(x, y) {
    const pressed = this.pressed;
    this.pressed = null;

    if (pressed === '__sound' && this.soundBtn && hitRect(this.soundBtn, x, y)) {
      const next = !this.app.audio.muted;
      this.app.audio.setMuted(next);
      if (!next) this.app.audio.tap();
      return;
    }

    for (const c of this.cards) {
      if (c.island.id === pressed && hitRect(c, x, y)) {
        this._activate(c.island);
        return;
      }
    }
  }

  _activate(island) {
    this.app.audio.tap();
    if (island.ready) {
      this.app.go(this.app.makeColorMatch(island));
      return;
    }
    this.app.audio.play(island.voice);
    this.toast = `${island.name}岛还在建造中`;
    this.toastT = 1.9;
  }

  draw(ctx, W, H, time) {
    this._layout(W, H);
    this.backdrop.draw(ctx, this.app.engine, W, H);

    for (let i = 0; i < 2; i++) {
      const drift = ((time * (4 + i * 2) + i * 300) % (W + 220)) - 110;
      drawCloud(ctx, drift, 30 + i * 22, 0.85 + i * 0.15, 0.5 - i * 0.12);
    }

    this._drawHeader(ctx, W, time);

    for (const c of this.cards) {
      this._drawCard(ctx, c, time);
    }

    this._drawSoundBtn(ctx, W, time);
    this._drawToast(ctx, W, H);
  }

  _drawHeader(ctx, W, time) {
    const cx = W / 2;
    const y = 24;

    ctx.save();
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#3f6b3a';
    ctx.font = '600 19px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('魔法森林探险', cx, y);
    ctx.fillStyle = 'rgba(74, 139, 69, 0.7)';
    ctx.font = '400 11px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('选一个岛，开始今天的小冒险', cx, y + 20);
    ctx.restore();

    // 左侧小叶子
    ctx.save();
    ctx.translate(cx - 70, y - 1);
    ctx.fillStyle = '#7ec86e';
    ctx.beginPath();
    ctx.ellipse(0, 0, 9, 5, -0.6, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.6)';
    ctx.lineWidth = 1;
    ctx.beginPath();
    ctx.moveTo(-6, 3.5);
    ctx.lineTo(6, -3.5);
    ctx.stroke();
    ctx.restore();
  }

  _drawCard(ctx, c, time) {
    const { island } = c;
    const press = this.pressT[island.id] || 0;
    const appear = clamp((this.enterT - (this.cards.indexOf(c) * 0.035)) / 0.36, 0, 1);
    const ease = easeOut(appear);

    const scale = (0.94 + 0.06 * ease) * (1 - press * 0.045);
    const ox = c.x + c.w / 2;
    const oy = c.y + c.h / 2;

    ctx.save();
    ctx.globalAlpha = ease;
    ctx.translate(ox, oy + (1 - ease) * 12);
    ctx.scale(scale, scale);
    ctx.translate(-ox, -oy);

    drawCard(ctx, c.x, c.y, c.w, c.h, { radius: 13, lift: press });

    if (!island.ready) {
      ctx.globalAlpha = ease * 0.55;
    }

    const r = c.horizontal ? Math.min(c.h * 0.3, c.w * 0.24) : Math.min(c.w * 0.24, c.h * 0.27);
    const nameSize = Math.max(11, Math.min(15, c.h * 0.15));
    const enSize = Math.max(8, Math.min(10, c.h * 0.1));
    const nameFont = `600 ${nameSize}px "PingFang SC", system-ui, sans-serif`;
    const enFont = `400 ${enSize}px "PingFang SC", system-ui, sans-serif`;

    let bx, by, lx, ly, align;
    if (c.horizontal) {
      // 量一下最宽的一行字，把「徽章 + 文字」当成一组居中
      ctx.font = nameFont;
      const w1 = ctx.measureText(island.name).width;
      ctx.font = enFont;
      const w2 = ctx.measureText(island.en).width;
      const textW = Math.max(w1, w2);
      const gapX = Math.max(8, c.h * 0.11);
      const groupW = r * 2 + gapX + textW;
      const sx = c.x + (c.w - groupW) / 2;
      bx = sx + r;
      by = c.y + c.h / 2;
      lx = sx + r * 2 + gapX;
      ly = c.y + c.h / 2;
      align = 'left';
    } else {
      bx = c.x + c.w / 2;
      by = c.y + c.h * 0.38;
      lx = c.x + c.w / 2;
      ly = c.y + c.h * 0.76;
      align = 'center';
    }

    drawBadge(ctx, bx, by, r, island.color);
    drawIslandIcon(ctx, island.kind, bx, by, r * 0.62);

    ctx.save();
    ctx.globalAlpha = ease * (island.ready ? 1 : 0.6);
    ctx.textAlign = align;
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#4a6b45';
    ctx.font = nameFont;
    ctx.fillText(island.name, lx, ly - 3);
    ctx.fillStyle = 'rgba(122, 148, 116, 0.85)';
    ctx.font = enFont;
    ctx.fillText(island.en, lx, ly + Math.max(9, Math.min(13, c.h * 0.13)));
    ctx.restore();

    if (!island.ready) {
      ctx.save();
      ctx.globalAlpha = ease * 0.9;
      ctx.fillStyle = 'rgba(255, 255, 255, 0.9)';
      const lockX = c.x + c.w - 12;
      const lockY = c.y + 12;
      circle(ctx, lockX, lockY, 7);
      ctx.fill();
      ctx.fillStyle = '#b9b0a0';
      rr(ctx, lockX - 3, lockY - 1, 6, 5, 1.4);
      ctx.fill();
      ctx.strokeStyle = '#b9b0a0';
      ctx.lineWidth = 1.2;
      ctx.beginPath();
      ctx.arc(lockX, lockY - 2.4, 2.2, Math.PI, 0);
      ctx.stroke();
      ctx.restore();
    }

    ctx.restore();
  }

  _drawSoundBtn(ctx, W, time) {
    const r = 13;
    const x = W - 26;
    const y = 24;
    this.soundBtn = { x: x - r, y: y - r, w: r * 2, h: r * 2 };

    ctx.save();
    ctx.fillStyle = 'rgba(255,255,255,0.8)';
    ctx.shadowColor = 'rgba(74,110,62,0.15)';
    ctx.shadowBlur = 8;
    ctx.shadowOffsetY = 2;
    circle(ctx, x, y, r);
    ctx.fill();
    ctx.restore();

    const muted = this.app.audio.muted;
    ctx.save();
    ctx.translate(x, y);
    ctx.fillStyle = muted ? '#b3aa9a' : '#4a8b45';
    ctx.beginPath();
    ctx.moveTo(-5, -2.6);
    ctx.lineTo(-2.2, -2.6);
    ctx.lineTo(0.8, -5.2);
    ctx.lineTo(0.8, 5.2);
    ctx.lineTo(-2.2, 2.6);
    ctx.lineTo(-5, 2.6);
    ctx.closePath();
    ctx.fill();

    if (muted) {
      ctx.strokeStyle = '#c08080';
      ctx.lineWidth = 1.4;
      ctx.beginPath();
      ctx.moveTo(3, -3);
      ctx.lineTo(7, 3);
      ctx.moveTo(7, -3);
      ctx.lineTo(3, 3);
      ctx.stroke();
    } else {
      ctx.strokeStyle = '#4a8b45';
      ctx.lineWidth = 1.3;
      ctx.beginPath();
      ctx.arc(1.6, 0, 4.2, -0.9, 0.9);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(1.6, 0, 7, -0.85, 0.85);
      ctx.stroke();
    }
    ctx.restore();
  }

  _drawToast(ctx, W, H) {
    if (!this.toast) return;
    const a = clamp(this.toastT / 0.35, 0, 1) * clamp((1.9 - this.toastT) / 0.2, 0, 1);
    ctx.save();
    ctx.globalAlpha = a;
    ctx.font = '400 12px "PingFang SC", system-ui, sans-serif';
    const w = ctx.measureText(this.toast).width + 26;
    const h = 26;
    const x = (W - w) / 2;
    const y = H - 46;
    ctx.fillStyle = 'rgba(60, 89, 56, 0.9)';
    rr(ctx, x, y, w, h, h / 2);
    ctx.fill();
    ctx.fillStyle = '#fdf8e7';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(this.toast, W / 2, y + h / 2 + 0.5);
    ctx.restore();
  }
}
