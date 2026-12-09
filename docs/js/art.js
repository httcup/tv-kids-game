// 绘本风格绘制库：所有画面都用 Canvas 手绘，不依赖任何贴图。

export function rr(ctx, x, y, w, h, r) {
  const rad = Math.min(r, w / 2, h / 2);
  ctx.beginPath();
  ctx.moveTo(x + rad, y);
  ctx.lineTo(x + w - rad, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + rad);
  ctx.lineTo(x + w, y + h - rad);
  ctx.quadraticCurveTo(x + w, y + h, x + w - rad, y + h);
  ctx.lineTo(x + rad, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - rad);
  ctx.lineTo(x, y + rad);
  ctx.quadraticCurveTo(x, y, x + rad, y);
  ctx.closePath();
}

export function circle(ctx, cx, cy, r) {
  ctx.beginPath();
  ctx.arc(cx, cy, r, 0, Math.PI * 2);
  ctx.closePath();
}

export function ellipse(ctx, cx, cy, rx, ry, rot = 0) {
  ctx.beginPath();
  ctx.ellipse(cx, cy, rx, ry, rot, 0, Math.PI * 2);
  ctx.closePath();
}

// ---------------------------------------------------------------- 背景

export class Backdrop {
  constructor() {
    this.canvas = document.createElement('canvas');
    this.key = '';
  }

  draw(ctx, engine, W, H) {
    const key = `${W.toFixed(1)}|${H.toFixed(1)}|${engine.scale.toFixed(3)}|${engine.dpr}|${engine.offsetX.toFixed(1)}|${engine.canvas.width}`;
    if (key !== this.key) {
      this.build(engine, W, H);
      this.key = key;
    }
    ctx.save();
    ctx.setTransform(1, 0, 0, 1, 0, 0);
    ctx.drawImage(this.canvas, 0, 0);
    ctx.restore();
  }

  build(engine, W, H) {
    const bw = engine.canvas.width;
    const bh = engine.canvas.height;
    if (bw < 2 || bh < 2) return;
    this.canvas.width = bw;
    this.canvas.height = bh;
    const ctx = this.canvas.getContext('2d');
    const s = engine.scale * engine.dpr;
    ctx.setTransform(s, 0, 0, s, engine.offsetX * engine.dpr, 0);

    const x0 = -engine.offsetX / engine.scale - 40;
    const x1 = W + engine.offsetX / engine.scale + 40;

    // 天空
    const sky = ctx.createLinearGradient(0, 0, 0, H);
    sky.addColorStop(0, '#eef9e9');
    sky.addColorStop(0.55, '#dff3d8');
    sky.addColorStop(1, '#d2eeca');
    ctx.fillStyle = sky;
    ctx.fillRect(x0, 0, x1 - x0, H);

    // 暖阳
    const sunX = x1 - 92;
    const sun = ctx.createRadialGradient(sunX, 54, 6, sunX, 54, 118);
    sun.addColorStop(0, 'rgba(255, 246, 205, 0.95)');
    sun.addColorStop(0.35, 'rgba(255, 244, 198, 0.42)');
    sun.addColorStop(1, 'rgba(255, 244, 198, 0)');
    ctx.fillStyle = sun;
    ctx.fillRect(x0, 0, x1 - x0, H);

    // 远山
    hillBand(ctx, x0, x1, H, H * 0.66, '#cbe9bd', 0.012, 7);
    hillBand(ctx, x0, x1, H, H * 0.745, '#b6e0a5', 0.016, 5.5);

    // 地平线上的小树
    const treeY = H * 0.745;
    for (let i = 0; i < 7; i++) {
      const tx = x0 + 60 + i * ((x1 - x0 - 120) / 6) + ((i * 37) % 19);
      const sc = 0.7 + ((i * 13) % 7) / 12;
      ctx.fillStyle = 'rgba(126, 186, 112, 0.55)';
      circle(ctx, tx, treeY - 9 * sc, 8 * sc);
      ctx.fill();
      ctx.fillStyle = 'rgba(126, 186, 112, 0.4)';
      circle(ctx, tx + 7 * sc, treeY - 5 * sc, 6 * sc);
      ctx.fill();
    }

    // 草地
    hillBand(ctx, x0, x1, H, H * 0.845, '#a3d992', 0.02, 3.5);
    const ground = ctx.createLinearGradient(0, H * 0.845, 0, H);
    ground.addColorStop(0, 'rgba(150, 214, 134, 0)');
    ground.addColorStop(1, 'rgba(126, 196, 112, 0.55)');
    ctx.fillStyle = ground;
    ctx.fillRect(x0, H * 0.845, x1 - x0, H * 0.155);
  }
}

function hillBand(ctx, x0, x1, H, baseY, color, freq, amp) {
  ctx.beginPath();
  ctx.moveTo(x0, H + 30);
  ctx.lineTo(x0, baseY);
  for (let x = x0; x <= x1; x += 12) {
    const y = baseY + Math.sin(x * freq) * amp + Math.sin(x * freq * 2.7 + 1.2) * (amp * 0.4);
    ctx.lineTo(x, y);
  }
  ctx.lineTo(x1, H + 30);
  ctx.closePath();
  ctx.fillStyle = color;
  ctx.fill();
}

export function drawCloud(ctx, x, y, s, alpha = 1) {
  ctx.save();
  ctx.globalAlpha = alpha;
  ctx.fillStyle = 'rgba(255, 255, 255, 0.86)';
  circle(ctx, x, y, 13 * s);
  ctx.fill();
  circle(ctx, x + 16 * s, y + 3 * s, 10 * s);
  ctx.fill();
  circle(ctx, x - 16 * s, y + 4 * s, 9 * s);
  ctx.fill();
  ctx.fillStyle = 'rgba(255, 255, 255, 0.95)';
  ellipse(ctx, x, y + 6 * s, 25 * s, 8 * s);
  ctx.fill();
  ctx.restore();
}

// ---------------------------------------------------------------- 卡片

export function drawCard(ctx, x, y, w, h, opts = {}) {
  const r = opts.radius ?? 14;
  const lift = opts.lift ?? 0;

  ctx.save();
  ctx.shadowColor = `rgba(74, 110, 62, ${0.14 + lift * 0.06})`;
  ctx.shadowBlur = 9 + lift * 8;
  ctx.shadowOffsetY = 4 + lift * 4;
  const g = ctx.createLinearGradient(0, y, 0, y + h);
  g.addColorStop(0, '#fffefb');
  g.addColorStop(1, '#faf1dd');
  ctx.fillStyle = g;
  rr(ctx, x, y, w, h, r);
  ctx.fill();
  ctx.restore();

  ctx.save();
  ctx.strokeStyle = 'rgba(198, 178, 134, 0.42)';
  ctx.lineWidth = 1;
  rr(ctx, x + 0.5, y + 0.5, w - 1, h - 1, r - 0.5);
  ctx.stroke();
  ctx.restore();
}

export function drawBadge(ctx, cx, cy, r, color) {
  ctx.save();
  ctx.shadowColor = hexA(color, 0.35);
  ctx.shadowBlur = 8;
  ctx.shadowOffsetY = 3;
  const g = ctx.createRadialGradient(cx - r * 0.35, cy - r * 0.4, r * 0.15, cx, cy, r);
  g.addColorStop(0, lighten(color, 0.34));
  g.addColorStop(1, color);
  ctx.fillStyle = g;
  circle(ctx, cx, cy, r);
  ctx.fill();
  ctx.restore();

  ctx.save();
  ctx.strokeStyle = 'rgba(255, 255, 255, 0.5)';
  ctx.lineWidth = 1.4;
  circle(ctx, cx, cy, r - 0.7);
  ctx.stroke();
  ctx.restore();
}

// ---------------------------------------------------------------- 岛屿图标

const INK = '#fffdf4';

export function drawIslandIcon(ctx, kind, cx, cy, s) {
  ctx.save();
  ctx.translate(cx, cy);
  ctx.fillStyle = INK;
  ctx.strokeStyle = INK;
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';

  switch (kind) {
    case 'color': {
      ctx.globalAlpha = 0.55; circle(ctx, -s * 0.26, s * 0.14, s * 0.34); ctx.fill();
      ctx.globalAlpha = 0.75; circle(ctx, s * 0.26, s * 0.14, s * 0.34); ctx.fill();
      ctx.globalAlpha = 1;    circle(ctx, 0, -s * 0.2, s * 0.36); ctx.fill();
      break;
    }
    case 'number': {
      ctx.font = `600 ${s * 0.78}px "PingFang SC", system-ui, sans-serif`;
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      ctx.fillText('123', 0, s * 0.04);
      break;
    }
    case 'logic': {
      const u = s * 0.36, gap = s * 0.08;
      ctx.globalAlpha = 0.95;
      rr(ctx, -u - gap / 2, -u - gap / 2, u, u, s * 0.1); ctx.fill();
      ctx.globalAlpha = 0.55;
      rr(ctx, gap / 2, -u - gap / 2, u, u, s * 0.1); ctx.fill();
      rr(ctx, -u - gap / 2, gap / 2, u, u, s * 0.1); ctx.fill();
      break;
    }
    case 'animal': {
      ctx.save();
      ellipse(ctx, -s * 0.2, -s * 0.46, s * 0.13, s * 0.3, -0.22); ctx.fill();
      ellipse(ctx, s * 0.2, -s * 0.46, s * 0.13, s * 0.3, 0.22); ctx.fill();
      ctx.restore();
      circle(ctx, 0, s * 0.1, s * 0.42); ctx.fill();
      ctx.fillStyle = 'rgba(90, 120, 80, 0.55)';
      circle(ctx, -s * 0.15, s * 0.03, s * 0.06); ctx.fill();
      circle(ctx, s * 0.15, s * 0.03, s * 0.06); ctx.fill();
      break;
    }
    case 'vehicle': {
      rr(ctx, -s * 0.46, -s * 0.12, s * 0.92, s * 0.38, s * 0.14); ctx.fill();
      rr(ctx, -s * 0.28, -s * 0.42, s * 0.56, s * 0.34, s * 0.12); ctx.fill();
      ctx.fillStyle = 'rgba(90, 120, 80, 0.38)';
      rr(ctx, -s * 0.19, -s * 0.35, s * 0.38, s * 0.19, s * 0.07); ctx.fill();
      ctx.fillStyle = 'rgba(90, 120, 80, 0.55)';
      circle(ctx, -s * 0.24, s * 0.28, s * 0.13); ctx.fill();
      circle(ctx, s * 0.24, s * 0.28, s * 0.13); ctx.fill();
      break;
    }
    case 'dino': {
      ctx.lineWidth = s * 0.15;
      ctx.beginPath();
      ctx.moveTo(s * 0.24, s * 0.04);
      ctx.quadraticCurveTo(s * 0.46, -s * 0.1, s * 0.45, -s * 0.3);
      ctx.stroke();
      ctx.beginPath();
      ctx.moveTo(-s * 0.3, s * 0.08);
      ctx.quadraticCurveTo(-s * 0.52, s * 0.02, -s * 0.62, -s * 0.13);
      ctx.stroke();
      ellipse(ctx, 0, s * 0.12, s * 0.36, s * 0.24); ctx.fill();
      rr(ctx, -s * 0.18, s * 0.2, s * 0.13, s * 0.24, s * 0.06); ctx.fill();
      rr(ctx, s * 0.06, s * 0.2, s * 0.13, s * 0.24, s * 0.06); ctx.fill();
      circle(ctx, s * 0.45, -s * 0.34, s * 0.14); ctx.fill();
      ctx.fillStyle = 'rgba(90, 120, 80, 0.55)';
      circle(ctx, s * 0.49, -s * 0.37, s * 0.04); ctx.fill();
      break;
    }
    case 'garden': {
      for (let i = 0; i < 5; i++) {
        const a = (i / 5) * Math.PI * 2 - Math.PI / 2;
        ctx.globalAlpha = 0.85;
        circle(ctx, Math.cos(a) * s * 0.3, Math.sin(a) * s * 0.3, s * 0.2);
        ctx.fill();
      }
      ctx.globalAlpha = 1;
      ctx.fillStyle = 'rgba(255, 232, 160, 0.95)';
      circle(ctx, 0, 0, s * 0.19); ctx.fill();
      break;
    }
    case 'weather': {
      ctx.fillStyle = INK;
      circle(ctx, -s * 0.22, s * 0.02, s * 0.24); ctx.fill();
      circle(ctx, s * 0.2, s * 0.02, s * 0.24); ctx.fill();
      circle(ctx, -s * 0.02, -s * 0.16, s * 0.28); ctx.fill();
      ellipse(ctx, -s * 0.01, s * 0.2, s * 0.46, s * 0.16); ctx.fill();
      ctx.globalAlpha = 0.8;
      circle(ctx, -s * 0.24, s * 0.46, s * 0.07); ctx.fill();
      circle(ctx, s * 0.02, s * 0.56, s * 0.07); ctx.fill();
      circle(ctx, s * 0.28, s * 0.46, s * 0.07); ctx.fill();
      break;
    }
    case 'music': {
      ellipse(ctx, -s * 0.16, s * 0.3, s * 0.17, s * 0.13, -0.4); ctx.fill();
      ellipse(ctx, s * 0.34, s * 0.16, s * 0.17, s * 0.13, -0.4); ctx.fill();
      ctx.lineWidth = s * 0.1;
      ctx.beginPath();
      ctx.moveTo(-s * 0.02, s * 0.26);
      ctx.lineTo(-s * 0.02, -s * 0.36);
      ctx.lineTo(s * 0.48, -s * 0.48);
      ctx.lineTo(s * 0.48, s * 0.12);
      ctx.stroke();
      break;
    }
    default: {
      circle(ctx, 0, 0, s * 0.36); ctx.fill();
    }
  }
  ctx.restore();
}

// ---------------------------------------------------------------- 水果

export function drawFruit(ctx, kind, cx, cy, s, color) {
  ctx.save();
  ctx.translate(cx, cy);
  const body = color;

  const shade = (c) => {
    const g = ctx.createRadialGradient(-s * 0.3, -s * 0.34, s * 0.1, 0, 0, s * 1.15);
    g.addColorStop(0, lighten(c, 0.4));
    g.addColorStop(0.62, c);
    g.addColorStop(1, darken(c, 0.16));
    return g;
  };

  ctx.shadowColor = 'rgba(70, 100, 60, 0.18)';
  ctx.shadowBlur = s * 0.24;
  ctx.shadowOffsetY = s * 0.12;

  switch (kind) {
    case 'apple': {
      ctx.fillStyle = shade(body);
      ctx.beginPath();
      ctx.moveTo(0, -s * 0.62);
      ctx.bezierCurveTo(-s * 0.95, -s * 0.9, -s * 1.02, s * 0.55, 0, s * 0.92);
      ctx.bezierCurveTo(s * 1.02, s * 0.55, s * 0.95, -s * 0.9, 0, -s * 0.62);
      ctx.closePath();
      ctx.fill();
      ctx.shadowColor = 'transparent';
      ctx.strokeStyle = '#8a5a32';
      ctx.lineWidth = s * 0.11;
      ctx.beginPath();
      ctx.moveTo(0, -s * 0.58);
      ctx.quadraticCurveTo(s * 0.06, -s * 0.9, s * 0.2, -s * 1.0);
      ctx.stroke();
      ctx.fillStyle = '#6cbb63';
      ellipse(ctx, s * 0.36, -s * 0.92, s * 0.26, s * 0.13, -0.5);
      ctx.fill();
      break;
    }
    case 'banana': {
      // 内外两条同心圆弧围出有厚度的月牙（R 外 0.95、内 0.5）
      const cy = -s * 0.55;
      const a0 = Math.PI * 0.17;
      const a1 = Math.PI * 0.83;

      ctx.shadowColor = 'rgba(70, 100, 60, 0.16)';
      ctx.shadowBlur = s * 0.2;
      ctx.shadowOffsetY = s * 0.1;
      const g = ctx.createLinearGradient(-s * 0.7, -s * 0.4, s * 0.7, s * 0.3);
      g.addColorStop(0, lighten(color, 0.36));
      g.addColorStop(0.5, color);
      g.addColorStop(1, darken(color, 0.2));
      ctx.fillStyle = g;
      ctx.beginPath();
      ctx.arc(0, cy, s * 0.95, a0, a1);
      ctx.arc(0, cy, s * 0.5, a1, a0, true);
      ctx.closePath();
      ctx.fill();

      ctx.shadowColor = 'transparent';
      // 内缘浅色棱
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.42)';
      ctx.lineWidth = s * 0.07;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.arc(0, cy, s * 0.72, Math.PI * 0.26, Math.PI * 0.74);
      ctx.stroke();

      // 两端深色蕉尖
      const tipR = s * 0.725;
      ctx.fillStyle = '#9a7530';
      for (const a of [a0, a1]) {
        ellipse(ctx, Math.cos(a) * tipR, cy + Math.sin(a) * tipR,
          s * 0.075, s * 0.13, a - Math.PI / 2);
        ctx.fill();
      }

      // 一端的短梗
      ctx.strokeStyle = '#7d5c24';
      ctx.lineWidth = s * 0.12;
      ctx.beginPath();
      ctx.moveTo(Math.cos(a1) * s * 0.9, cy + Math.sin(a1) * s * 0.9);
      ctx.lineTo(Math.cos(a1) * s * 1.06, cy + Math.sin(a1) * s * 1.06);
      ctx.stroke();
      break;
    }
    case 'grape': {
      const pts = [[0, -0.3], [-0.42, -0.06], [0.42, -0.06], [-0.22, 0.36], [0.22, 0.36], [0, 0.72]];
      ctx.fillStyle = shade(body);
      for (const [px, py] of pts) {
        circle(ctx, px * s, py * s, s * 0.3);
        ctx.fill();
      }
      ctx.shadowColor = 'transparent';
      ctx.fillStyle = 'rgba(255,255,255,0.3)';
      for (const [px, py] of pts) {
        circle(ctx, px * s - s * 0.09, py * s - s * 0.1, s * 0.08);
        ctx.fill();
      }
      ctx.strokeStyle = '#6cbb63';
      ctx.lineWidth = s * 0.1;
      ctx.beginPath();
      ctx.moveTo(0, -s * 0.5);
      ctx.quadraticCurveTo(s * 0.1, -s * 0.85, s * 0.34, -s * 0.92);
      ctx.stroke();
      break;
    }
    case 'leaf': {
      // 杏仁形叶片：两端尖、中间宽，斜着放；再加主脉和侧脉
      const ax = -s * 0.92;
      const ay = s * 0.52;
      const bx = s * 0.88;
      const by = -s * 0.52;

      ctx.fillStyle = shade(body);
      ctx.beginPath();
      ctx.moveTo(ax, ay);
      ctx.quadraticCurveTo(-s * 0.5, -s * 0.72, bx, by);
      ctx.quadraticCurveTo(s * 0.12, s * 0.62, ax, ay);
      ctx.closePath();
      ctx.fill();

      ctx.shadowColor = 'transparent';
      // 主叶脉
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.7)';
      ctx.lineWidth = s * 0.065;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(ax * 0.92, ay * 0.92);
      ctx.quadraticCurveTo(-s * 0.08, -s * 0.04, bx * 0.92, by * 0.92);
      ctx.stroke();

      // 侧脉：沿主脉等距分叉
      ctx.lineWidth = s * 0.042;
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.55)';
      const dx = bx - ax;
      const dy = by - ay;
      const len = Math.hypot(dx, dy) || 1;
      const px = -dy / len;
      const py = dx / len;
      for (const t of [0.26, 0.48, 0.7]) {
        const cx2 = ax + dx * t;
        const cy2 = ay + dy * t;
        for (const sign of [1, -1]) {
          ctx.beginPath();
          ctx.moveTo(cx2, cy2);
          ctx.lineTo(cx2 + px * s * 0.26 * sign + dx / len * s * 0.1,
            cy2 + py * s * 0.26 * sign + dy / len * s * 0.1);
          ctx.stroke();
        }
      }

      // 叶柄
      ctx.strokeStyle = '#8a6a30';
      ctx.lineWidth = s * 0.09;
      ctx.beginPath();
      ctx.moveTo(ax * 0.96, ay * 0.96);
      ctx.lineTo(ax * 1.16, ay * 1.16);
      ctx.stroke();
      break;
    }
    case 'orange': {
      ctx.fillStyle = shade(body);
      circle(ctx, 0, s * 0.04, s * 0.86);
      ctx.fill();
      ctx.shadowColor = 'transparent';
      ctx.fillStyle = 'rgba(255,255,255,0.26)';
      circle(ctx, -s * 0.3, -s * 0.26, s * 0.24);
      ctx.fill();
      ctx.fillStyle = '#6cbb63';
      ellipse(ctx, s * 0.3, -s * 0.78, s * 0.28, s * 0.14, -0.6);
      ctx.fill();
      break;
    }
    case 'berry': {
      ctx.fillStyle = shade(body);
      circle(ctx, 0, s * 0.14, s * 0.78);
      ctx.fill();
      ctx.shadowColor = 'transparent';
      ctx.fillStyle = 'rgba(255,255,255,0.3)';
      for (let i = 0; i < 5; i++) {
        const a = (i / 5) * Math.PI * 2;
        circle(ctx, Math.cos(a) * s * 0.3 - s * 0.06, Math.sin(a) * s * 0.3 + s * 0.04, s * 0.07);
        ctx.fill();
      }
      ctx.fillStyle = '#5fae57';
      for (let i = 0; i < 5; i++) {
        const a = (i / 5) * Math.PI * 2 - Math.PI / 2;
        ellipse(ctx, Math.cos(a) * s * 0.26, -s * 0.62 + Math.sin(a) * s * 0.12, s * 0.22, s * 0.1, a);
        ctx.fill();
      }
      break;
    }
    case 'flower': {
      ctx.fillStyle = shade(body);
      for (let i = 0; i < 5; i++) {
        const a = (i / 5) * Math.PI * 2 - Math.PI / 2;
        ellipse(ctx, Math.cos(a) * s * 0.46, Math.sin(a) * s * 0.46, s * 0.38, s * 0.3, a);
        ctx.fill();
      }
      ctx.shadowColor = 'transparent';
      ctx.fillStyle = '#ffe08a';
      circle(ctx, 0, 0, s * 0.3);
      ctx.fill();
      ctx.fillStyle = 'rgba(190, 150, 40, 0.35)';
      circle(ctx, 0, 0, s * 0.12);
      ctx.fill();
      break;
    }
    default: {
      ctx.fillStyle = shade(body);
      circle(ctx, 0, 0, s * 0.8);
      ctx.fill();
    }
  }
  ctx.restore();
}

// ---------------------------------------------------------------- 装饰

export function drawStar(ctx, cx, cy, r, color = '#ffd76e', rot = 0) {
  ctx.save();
  ctx.translate(cx, cy);
  ctx.rotate(rot);
  ctx.beginPath();
  for (let i = 0; i < 10; i++) {
    const rad = i % 2 === 0 ? r : r * 0.46;
    const a = (i / 10) * Math.PI * 2 - Math.PI / 2;
    const x = Math.cos(a) * rad;
    const y = Math.sin(a) * rad;
    i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y);
  }
  ctx.closePath();
  ctx.fillStyle = color;
  ctx.fill();
  ctx.strokeStyle = 'rgba(214, 158, 40, 0.5)';
  ctx.lineWidth = Math.max(0.6, r * 0.1);
  ctx.stroke();
  ctx.restore();
}

export function drawSparkle(ctx, cx, cy, r, alpha = 1) {
  ctx.save();
  ctx.globalAlpha = alpha;
  ctx.fillStyle = '#fff6c9';
  ctx.beginPath();
  ctx.moveTo(cx, cy - r);
  ctx.quadraticCurveTo(cx + r * 0.2, cy - r * 0.2, cx + r, cy);
  ctx.quadraticCurveTo(cx + r * 0.2, cy + r * 0.2, cx, cy + r);
  ctx.quadraticCurveTo(cx - r * 0.2, cy + r * 0.2, cx - r, cy);
  ctx.quadraticCurveTo(cx - r * 0.2, cy - r * 0.2, cx, cy - r);
  ctx.fill();
  ctx.restore();
}

// ---------------------------------------------------------------- 颜色工具

export function hexToRgb(hex) {
  const h = hex.replace('#', '');
  const v = h.length === 3
    ? h.split('').map((c) => c + c).join('')
    : h;
  return [parseInt(v.slice(0, 2), 16), parseInt(v.slice(2, 4), 16), parseInt(v.slice(4, 6), 16)];
}

export function hexA(hex, a) {
  const [r, g, b] = hexToRgb(hex);
  return `rgba(${r}, ${g}, ${b}, ${a})`;
}

export function lighten(hex, t) {
  const [r, g, b] = hexToRgb(hex);
  return `rgb(${Math.round(r + (255 - r) * t)}, ${Math.round(g + (255 - g) * t)}, ${Math.round(b + (255 - b) * t)})`;
}

export function darken(hex, t) {
  const [r, g, b] = hexToRgb(hex);
  return `rgb(${Math.round(r * (1 - t))}, ${Math.round(g * (1 - t))}, ${Math.round(b * (1 - t))})`;
}
