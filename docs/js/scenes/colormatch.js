import {
  Backdrop, drawCard, drawFruit, drawStar, drawSparkle, circle, rr, hexA,
} from '../art.js';
import { clamp, easeOut, easeOutBack, hitRect } from '../engine.js';
import { buildRounds, ROUNDS_PER_LEVEL } from '../data.js';

export class ColorMatchScene {
  constructor(app, island) {
    this.app = app;
    this.island = island;
    this.backdrop = new Backdrop();

    this.rounds = buildRounds(ROUNDS_PER_LEVEL);
    this.index = 0;
    this.state = 'ask';        // ask | correct | wrong | done
    this.stars = 0;
    this.lock = false;
    this.timer = 0;
    this.enterT = 0;
    this.hintShown = false;

    this.cards = [];
    this.backBtn = null;
    this.bubble = null;
    this.confetti = [];
    this.flyStar = null;
    this.starPop = new Array(ROUNDS_PER_LEVEL).fill(0);
    this.pressT = {};
    this.pressed = null;
  }

  enter() {
    this.enterAt = performance.now();
    this.enterT = 0;
    this._ask();
  }

  exit() {
    this.app.audio.stop();
  }

  _ask() {
    const round = this.rounds[this.index];
    this.state = 'ask';
    this.lock = false;
    this.hintShown = false;
    this.app.audio.play(round.target.voice);
  }

  update(dt) {
    // 入场进度和换题计时都用墙钟，后台标签页没有帧循环时也不会卡住
    this.enterT = (performance.now() - this.enterAt) / 1000;

    for (const k of Object.keys(this.pressT)) {
      const target = this.pressed === k ? 1 : 0;
      this.pressT[k] += (target - this.pressT[k]) * Math.min(1, dt * 16);
    }

    for (const c of this.cards) {
      c.shakeT = Math.max(0, c.shakeT - dt);
      c.popT = Math.max(0, c.popT - dt);
      c.settle += ((c.state === 'right' ? 1 : 0) - c.settle) * Math.min(1, dt * 10);
    }

    if (this.flyStar) {
      this.flyStar.t += dt / 0.55;
      if (this.flyStar.t >= 1) {
        this.starPop[this.index] = 1;
        this.flyStar = null;
      }
    }

    for (let i = 0; i < this.starPop.length; i++) {
      this.starPop[i] = Math.max(0, this.starPop[i] - dt * 2.2);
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

    if (this.state === 'correct' && this.correctAt
        && performance.now() - this.correctAt > 1150) {
      this.correctAt = 0;
      this.confetti.length = 0;
      this.flyStar = null;
      this.index += 1;
      if (this.index >= this.rounds.length) {
        this.state = 'done';
        this.app.audio.play('zh_feedback_great');
      } else {
        this._ask();
      }
    }
  }

  _layout(W, H) {
    const padX = 20;
    const topH = 40;
    const bubbleY = 40;
    const bubbleH = 32;
    const gap = 14;

    const rowW = Math.min(W - padX * 2, 620);
    const cardW = (rowW - gap * 2) / 3;
    const areaTop = bubbleY + bubbleH + 14;
    const areaBottom = H - 20;
    const cardH = Math.min(cardW * 1.02, areaBottom - areaTop);
    const rowX = (W - rowW) / 2;
    const rowY = areaTop + (areaBottom - areaTop - cardH) / 2;

    const round = this.rounds[Math.min(this.index, this.rounds.length - 1)];
    const prevByKey = new Map(this.cards.map((c) => [c.item.key, c]));
    this.cards = round.choices.map((item, i) => {
      const prev = prevByKey.get(item.key);
      // 只有同一题才继承状态，换题一律重置
      const same = prev && prev.roundIndex === this.index;
      return {
        item,
        roundIndex: this.index,
        x: rowX + i * (cardW + gap),
        y: rowY,
        w: cardW,
        h: cardH,
        state: same ? prev.state : 'idle',
        shakeT: same ? prev.shakeT : 0,
        popT: same ? prev.popT : 0,
        settle: same ? prev.settle : 0,
      };
    });

    this.backBtn = { x: 14, y: 12, w: 30, h: 30 };
    this.bubble = { x: (W - Math.min(rowW, 320)) / 2, y: bubbleY, w: Math.min(rowW, 320), h: bubbleH };
    this.starRow = { cx: W / 2, y: 22 };
    this.W = W;
    this.H = H;
  }

  onDown(x, y) {
    if (!this.W) this._layout(640, 360);
    if (hitRect(this.backBtn, x, y)) { this.pressed = '__back'; return; }
    if (this.state === 'done') {
      if (this.doneBtn && hitRect(this.doneBtn, x, y)) this.pressed = '__done';
      return;
    }
    if (this.state !== 'ask' || this.lock) return;
    for (const c of this.cards) {
      if (hitRect(c, x, y)) { this.pressed = c.item.key; return; }
    }
    this.pressed = null;
  }

  onUp(x, y) {
    const pressed = this.pressed;
    this.pressed = null;

    if (pressed === '__back' && hitRect(this.backBtn, x, y)) {
      this.app.audio.tap();
      this.app.go(this.app.makeHome());
      return;
    }

    if (this.state === 'done') {
      if (pressed === '__done' && this.doneBtn && hitRect(this.doneBtn, x, y)) {
        this.app.audio.tap();
        this.app.go(this.app.makeHome());
      }
      return;
    }

    if (this.state !== 'ask' || this.lock) return;

    for (const c of this.cards) {
      if (c.item.key !== pressed || !hitRect(c, x, y)) continue;
      this._pick(c);
      return;
    }
  }

  _pick(card) {
    const round = this.rounds[this.index];
    const correct = card.item.key === round.target.key;

    if (correct) {
      this.lock = true;
      this.state = 'correct';
      this.correctAt = performance.now();
      this.stars += 1;
      card.state = 'right';
      card.popT = 1;

      this.app.audio.ding();
      this.app.audio.play('zh_feedback_great');

      const cx = card.x + card.w / 2;
      const cy = card.y + card.h * 0.42;
      this.flyStar = { fromX: cx, fromY: cy, t: 0 };
      this._burst(cx, cy);
    } else {
      card.state = 'wrong';
      card.shakeT = 0.42;
      this.hintShown = true;
      this.app.audio.oops();
      this.app.audio.play('zh_feedback_retry');
    }
  }

  _burst(cx, cy) {
    const palette = ['#ffd76e', '#ff9f6e', '#7ed17a', '#8fbdf0', '#f0a0d0'];
    for (let i = 0; i < 26; i++) {
      const a = Math.random() * Math.PI * 2;
      const sp = 60 + Math.random() * 130;
      this.confetti.push({
        x: cx, y: cy,
        vx: Math.cos(a) * sp,
        vy: Math.sin(a) * sp - 60,
        rot: Math.random() * 6,
        spin: (Math.random() - 0.5) * 10,
        size: 3 + Math.random() * 3.5,
        color: palette[i % palette.length],
        life: 0.7 + Math.random() * 0.5,
        max: 1.2,
      });
    }
  }

  draw(ctx, W, H, time) {
    this._layout(W, H);
    this.backdrop.draw(ctx, this.app.engine, W, H);

    this._drawTopBar(ctx, W, time);
    this._drawBubble(ctx, W, time);

    for (const c of this.cards) this._drawChoice(ctx, c, time);

    if (this.state === 'done') this._drawDone(ctx, W, H, time);

    this._drawConfetti(ctx);
    this._drawFlyStar(ctx, time);
  }

  _drawTopBar(ctx, W, time) {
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

    // 进度星星
    const n = this.rounds.length;
    const gap = 22;
    const startX = W / 2 - ((n - 1) * gap) / 2;
    for (let i = 0; i < n; i++) {
      const filled = i < this.stars;
      const pop = this.starPop[i];
      const s = 7.4 * (1 + pop * 0.55);
      drawStar(ctx, startX + i * gap, this.starRow.y, s,
        filled ? '#ffd76e' : 'rgba(255, 255, 255, 0.78)');
    }
  }

  _drawBubble(ctx, W, time) {
    const b = this.bubble;
    const round = this.rounds[Math.min(this.index, this.rounds.length - 1)];
    const text = `哪一个是${round.target.label}？`;

    ctx.save();
    ctx.font = '600 14px "PingFang SC", system-ui, sans-serif';
    const tw = ctx.measureText(text).width;
    const dotW = this.hintShown ? 22 : 0;
    const totalW = tw + dotW + 44;
    const w = Math.min(totalW, b.w + 40);
    const x = (W - w) / 2;
    const y = b.y;
    const h = b.h;

    ctx.fillStyle = 'rgba(255, 254, 248, 0.95)';
    ctx.shadowColor = 'rgba(74,110,62,0.14)';
    ctx.shadowBlur = 10;
    ctx.shadowOffsetY = 3;
    rr(ctx, x, y, w, h, h / 2);
    ctx.fill();
    ctx.restore();

    // 小喇叭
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
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#3f6b3a';
    ctx.font = '600 14px "PingFang SC", system-ui, sans-serif';
    const textCx = x + 28 + tw / 2 + (dotW ? dotW / 2 : 0);
    ctx.fillText(text, textCx, sy + 0.5);
    ctx.restore();

    if (this.hintShown) {
      ctx.save();
      const dx = x + w - 20;
      ctx.fillStyle = round.target.color;
      circle(ctx, dx, sy, 7);
      ctx.fill();
      ctx.strokeStyle = 'rgba(255,255,255,0.9)';
      ctx.lineWidth = 1.4;
      ctx.stroke();
      ctx.restore();
    }
  }

  _drawChoice(ctx, c, time) {
    const press = this.pressT[c.item.key] || 0;
    const shake = c.shakeT > 0 ? Math.sin(c.shakeT * 62) * c.shakeT * 14 : 0;
    const appear = clamp((this.enterT - 0.05) / 0.3, 0, 1);

    const scale = (1 + c.settle * 0.07) * (1 + (c.popT > 0 ? 0.05 * Math.sin(c.popT * Math.PI) : 0))
      * (1 - press * 0.05) * (0.95 + 0.05 * easeOut(appear));

    const ox = c.x + c.w / 2;
    const oy = c.y + c.h / 2;

    ctx.save();
    ctx.globalAlpha = easeOut(appear) * (c.state === 'wrong' ? 0.55 : 1);
    ctx.translate(ox + shake, oy);
    ctx.scale(scale, scale);
    ctx.translate(-ox, -oy);

    if (c.state === 'right') {
      ctx.save();
      ctx.shadowColor = hexA(c.item.color, 0.45);
      ctx.shadowBlur = 18;
      drawCard(ctx, c.x, c.y, c.w, c.h, { radius: 16, lift: 1 });
      ctx.restore();
      ctx.save();
      ctx.strokeStyle = hexA(c.item.color, 0.75);
      ctx.lineWidth = 2.2;
      rr(ctx, c.x + 1, c.y + 1, c.w - 2, c.h - 2, 15);
      ctx.stroke();
      ctx.restore();
    } else {
      drawCard(ctx, c.x, c.y, c.w, c.h, { radius: 16, lift: press });
    }

    const s = Math.min(c.w, c.h) * 0.28;
    const fy = c.y + c.h * (c.state === 'right' ? 0.46 : 0.5);
    drawFruit(ctx, c.item.fruit, c.x + c.w / 2, fy, s, c.item.color);

    if (c.state === 'right') {
      ctx.save();
      ctx.translate(c.x + c.w - 14, c.y + 14);
      const t = 1 - c.popT;
      ctx.globalAlpha = clamp(t * 3, 0, 1);
      drawStar(ctx, 0, 0, 8 * easeOutBack(clamp(t * 2, 0, 1)), '#ffd76e');
      ctx.restore();
    }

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

  _drawFlyStar(ctx, time) {
    if (!this.flyStar) return;
    const f = this.flyStar;
    const t = easeOut(f.t);
    const n = this.rounds.length;
    const gap = 22;
    const startX = this.W / 2 - ((n - 1) * gap) / 2;
    const toX = startX + this.index * gap;
    const toY = this.starRow.y;

    const x = f.fromX + (toX - f.fromX) * t;
    const y = f.fromY + (toY - f.fromY) * t - Math.sin(t * Math.PI) * 46;
    const s = 10 * (1 - t * 0.3);
    drawStar(ctx, x, y, s, '#ffd76e', t * 6);
  }

  _drawDone(ctx, W, H, time) {
    ctx.save();
    ctx.fillStyle = 'rgba(253, 248, 231, 0.965)';
    ctx.fillRect(0, 0, W, H);
    ctx.restore();

    const cx = W / 2;
    const cy = H * 0.36;
    const bob = Math.sin(time * 2) * 4;

    for (let i = 0; i < 8; i++) {
      const a = time * 0.8 + (i / 8) * Math.PI * 2;
      drawSparkle(ctx, cx + Math.cos(a) * 120, cy + Math.sin(a) * 58,
        4 + Math.sin(time * 3 + i) * 2, 0.5);
    }

    drawStar(ctx, cx, cy + bob, 38, '#ffd76e');

    ctx.save();
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#3f6b3a';
    ctx.font = '600 23px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('全部找到了！', cx, H * 0.63);
    ctx.fillStyle = 'rgba(74, 139, 69, 0.8)';
    ctx.font = '400 13px "PingFang SC", system-ui, sans-serif';
    ctx.fillText(`你收集了 ${this.stars} 颗星星`, cx, H * 0.63 + 24);
    ctx.restore();

    const bw = 150, bh = 38;
    const bx = cx - bw / 2;
    const by = H * 0.82 - bh / 2;
    ctx.save();
    ctx.shadowColor = 'rgba(58, 110, 52, 0.28)';
    ctx.shadowBlur = 12;
    ctx.shadowOffsetY = 5;
    const bg = ctx.createLinearGradient(0, by, 0, by + bh);
    bg.addColorStop(0, '#78c96a');
    bg.addColorStop(1, '#4f9c48');
    ctx.fillStyle = bg;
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
