import { Backdrop, drawCard, drawStar, drawSparkle, circle, ellipse, rr } from '../art.js';
import { easeOut } from '../engine.js';

export class SplashScene {
  constructor(app) {
    this.app = app;
    this.backdrop = new Backdrop();
    this.t = 0;
    this.ready = false;
  }

  enter() {
    this.t = 0;
    this.ready = true;
    this.app.audio.stop();
  }

  update(dt) {
    this.t += dt;
  }

  onDown() {
    this.app.audio.unlock();
    this.app.audio.tap();
    this.app.audio.play('zh_home_welcome');
    this.app.go(this.app.makeHome());
  }

  draw(ctx, W, H, time) {
    this.backdrop.draw(ctx, this.app.engine, W, H);

    // 飘动的云
    for (let i = 0; i < 3; i++) {
      const drift = ((time * (5 + i * 2) + i * 260) % (W + 200)) - 100;
      const y = 44 + i * 26;
      ctx.save();
      ctx.globalAlpha = 0.75 - i * 0.12;
      ctx.fillStyle = '#ffffff';
      circle(ctx, drift, y, 12 + i * 2);
      ctx.fill();
      circle(ctx, drift + 15 + i * 2, y + 3, 9 + i);
      ctx.fill();
      circle(ctx, drift - 15, y + 4, 8 + i);
      ctx.fill();
      ellipse(ctx, drift, y + 6, 23 + i * 3, 7);
      ctx.fill();
      ctx.restore();
    }

    const cx = W / 2;
    const bob = Math.sin(time * 1.6) * 4;
    const cy = 126 + bob;

    // 光晕
    const glow = ctx.createRadialGradient(cx, cy - 10, 10, cx, cy - 10, 118);
    glow.addColorStop(0, 'rgba(255, 253, 224, 0.85)');
    glow.addColorStop(1, 'rgba(255, 253, 224, 0)');
    ctx.fillStyle = glow;
    ctx.beginPath();
    ctx.arc(cx, cy - 10, 118, 0, Math.PI * 2);
    ctx.fill();

    // 树干
    ctx.save();
    ctx.fillStyle = '#a8723d';
    rr(ctx, cx - 10, cy + 16, 20, 58, 10);
    ctx.fill();
    ctx.restore();

    // 树冠
    ctx.save();
    ctx.shadowColor = 'rgba(70, 105, 60, 0.2)';
    ctx.shadowBlur = 20;
    ctx.shadowOffsetY = 9;
    const crown = [
      [cx, cy - 56, 32],
      [cx - 34, cy - 20, 31],
      [cx + 34, cy - 20, 31],
      [cx, cy - 14, 40],
    ];
    ctx.fillStyle = '#fdf8e7';
    for (const [x, y, r] of crown) { circle(ctx, x, y, r); ctx.fill(); }
    ctx.restore();

    // 眼睛
    ctx.fillStyle = '#3c5938';
    const blink = Math.sin(time * 3.1) > 0.985 ? 0.14 : 1;
    ellipse(ctx, cx - 15, cy - 26, 4.2, 4.2 * blink);
    ctx.fill();
    ellipse(ctx, cx + 15, cy - 26, 4.2, 4.2 * blink);
    ctx.fill();

    // 腮红
    ctx.fillStyle = 'rgba(239, 146, 120, 0.5)';
    circle(ctx, cx - 27, cy - 12, 5.6);
    ctx.fill();
    circle(ctx, cx + 27, cy - 12, 5.6);
    ctx.fill();

    // 周围的小星星
    for (let i = 0; i < 5; i++) {
      const a = time * 0.5 + (i / 5) * Math.PI * 2;
      const rr2 = 92 + Math.sin(time * 1.4 + i) * 6;
      const sx = cx + Math.cos(a) * rr2;
      const sy = cy - 10 + Math.sin(a) * rr2 * 0.62;
      drawSparkle(ctx, sx, sy, 4 + Math.sin(time * 2 + i) * 1.5, 0.55 + Math.sin(time * 2 + i) * 0.3);
    }

    // 标题
    ctx.save();
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#3f6b3a';
    ctx.font = '600 25px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('魔法森林探险', cx, 228);
    ctx.fillStyle = 'rgba(74, 139, 69, 0.72)';
    ctx.font = '400 11.5px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('网页版 · 九个岛都能玩', cx, 254);
    ctx.restore();

    // 开始按钮
    const bw = 176, bh = 40;
    const bx = cx - bw / 2;
    const by = 300 - bh / 2 + Math.sin(time * 2.4) * 2.5;
    ctx.save();
    ctx.shadowColor = 'rgba(58, 110, 52, 0.28)';
    ctx.shadowBlur = 14;
    ctx.shadowOffsetY = 6;
    const bg = ctx.createLinearGradient(0, by, 0, by + bh);
    bg.addColorStop(0, '#78c96a');
    bg.addColorStop(1, '#4f9c48');
    ctx.fillStyle = bg;
    rr(ctx, bx, by, bw, bh, bh / 2);
    ctx.fill();
    ctx.restore();

    ctx.save();
    ctx.strokeStyle = 'rgba(255,255,255,0.45)';
    ctx.lineWidth = 1.2;
    rr(ctx, bx + 1, by + 1, bw - 2, bh - 2, (bh - 2) / 2);
    ctx.stroke();
    ctx.fillStyle = '#ffffff';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.font = '600 15px "PingFang SC", system-ui, sans-serif';
    ctx.fillText('点一下开始', cx, by + bh / 2 + 0.5);
    ctx.restore();
  }
}
