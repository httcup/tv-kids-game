// 通用小图形库：所有岛屿的选项/主体都用这里的手绘图形，零贴图。
// 每个图形以 (cx, cy) 为中心、s 为半径尺度绘制。

import { circle, ellipse, rr, lighten, darken } from './art.js';

const INK = '#fffdf4';

function bodyGrad(ctx, color, s) {
  const g = ctx.createRadialGradient(-s * 0.3, -s * 0.35, s * 0.1, 0, 0, s * 1.2);
  g.addColorStop(0, lighten(color, 0.38));
  g.addColorStop(0.62, color);
  g.addColorStop(1, darken(color, 0.16));
  return g;
}

function shadeOn(ctx, s) {
  ctx.shadowColor = 'rgba(70, 100, 60, 0.18)';
  ctx.shadowBlur = s * 0.22;
  ctx.shadowOffsetY = s * 0.1;
}

export function drawItem(ctx, kind, cx, cy, s, color = '#8fb877') {
  ctx.save();
  ctx.translate(cx, cy);
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';
  const fn = ITEMS[kind] || ITEMS.ball;
  fn(ctx, s, color);
  ctx.restore();
}

const ITEMS = {
  ball(ctx, s, color) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, color, s);
    circle(ctx, 0, 0, s * 0.8);
    ctx.fill();
  },

  // ---------------- 数字：小羊
  sheep(ctx, s) {
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#8f9a86';
    for (const dx of [-0.28, -0.09, 0.09, 0.28]) {
      rr(ctx, dx * s - s * 0.045, s * 0.34, s * 0.09, s * 0.28, s * 0.045);
      ctx.fill();
    }
    shadeOn(ctx, s);
    ctx.fillStyle = '#fffdf4';
    circle(ctx, -s * 0.26, s * 0.02, s * 0.34);
    ctx.fill();
    circle(ctx, s * 0.24, s * 0.02, s * 0.34);
    ctx.fill();
    circle(ctx, 0, -s * 0.14, s * 0.4);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#e6ddc8';
    ctx.beginPath();
    ctx.moveTo(-s * 0.46, s * 0.28);
    ctx.quadraticCurveTo(0, s * 0.5, s * 0.46, s * 0.28);
    ctx.quadraticCurveTo(0, s * 0.16, -s * 0.46, s * 0.28);
    ctx.fill();
    ctx.fillStyle = '#4b4a44';
    circle(ctx, s * 0.46, -s * 0.06, s * 0.2);
    ctx.fill();
    ctx.fillStyle = '#fffdf4';
    circle(ctx, s * 0.52, -s * 0.1, s * 0.045);
    ctx.fill();
  },

  // ---------------- 逻辑：熊
  bear(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#b98a5c', s);
    circle(ctx, -s * 0.34, -s * 0.5, s * 0.2);
    ctx.fill();
    circle(ctx, s * 0.34, -s * 0.5, s * 0.2);
    ctx.fill();
    circle(ctx, 0, 0, s * 0.72);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#e8cba6';
    ellipse(ctx, 0, s * 0.22, s * 0.34, s * 0.26);
    ctx.fill();
    ctx.fillStyle = '#4b3a2a';
    circle(ctx, -s * 0.26, -s * 0.16, s * 0.08);
    ctx.fill();
    circle(ctx, s * 0.26, -s * 0.16, s * 0.08);
    ctx.fill();
    ellipse(ctx, 0, s * 0.12, s * 0.1, s * 0.075);
    ctx.fill();
  },

  // ---------------- 动物
  rabbit(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#f3efe4', s);
    ellipse(ctx, -s * 0.22, -s * 0.56, s * 0.14, s * 0.36, -0.18);
    ctx.fill();
    ellipse(ctx, s * 0.22, -s * 0.56, s * 0.14, s * 0.36, 0.18);
    ctx.fill();
    circle(ctx, 0, s * 0.02, s * 0.56);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#f0c9cf';
    ellipse(ctx, -s * 0.22, -s * 0.56, s * 0.07, s * 0.24, -0.18);
    ctx.fill();
    ellipse(ctx, s * 0.22, -s * 0.56, s * 0.07, s * 0.24, 0.18);
    ctx.fill();
    ctx.fillStyle = '#5a4a42';
    circle(ctx, -s * 0.19, -s * 0.04, s * 0.07);
    ctx.fill();
    circle(ctx, s * 0.19, -s * 0.04, s * 0.07);
    ctx.fill();
    ctx.fillStyle = '#e8a0a8';
    ellipse(ctx, 0, s * 0.16, s * 0.09, s * 0.07);
    ctx.fill();
  },

  monkey(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#a9784f', s);
    circle(ctx, -s * 0.56, -s * 0.1, s * 0.22);
    ctx.fill();
    circle(ctx, s * 0.56, -s * 0.1, s * 0.22);
    ctx.fill();
    circle(ctx, 0, 0, s * 0.62);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#f0d3b0';
    ellipse(ctx, 0, s * 0.16, s * 0.4, s * 0.32);
    ctx.fill();
    ctx.fillStyle = '#4b3a2a';
    circle(ctx, -s * 0.22, -s * 0.14, s * 0.075);
    ctx.fill();
    circle(ctx, s * 0.22, -s * 0.14, s * 0.075);
    ctx.fill();
    ellipse(ctx, 0, s * 0.22, s * 0.11, s * 0.07);
    ctx.fill();
  },

  bird(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#7cc0e8', s);
    ellipse(ctx, 0, s * 0.06, s * 0.6, s * 0.46);
    ctx.fill();
    circle(ctx, s * 0.36, -s * 0.34, s * 0.3);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = darken('#7cc0e8', 0.18);
    ctx.beginPath();
    ctx.moveTo(-s * 0.5, s * 0.1);
    ctx.quadraticCurveTo(-s * 0.95, s * 0.34, -s * 0.52, s * 0.42);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#f2a04c';
    ctx.beginPath();
    ctx.moveTo(s * 0.62, -s * 0.32);
    ctx.lineTo(s * 0.9, -s * 0.24);
    ctx.lineTo(s * 0.62, -s * 0.16);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#3c3a34';
    circle(ctx, s * 0.44, -s * 0.4, s * 0.06);
    ctx.fill();
  },

  fish(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#f0925c', s);
    ellipse(ctx, -s * 0.06, 0, s * 0.62, s * 0.44);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.beginPath();
    ctx.moveTo(s * 0.44, 0);
    ctx.lineTo(s * 0.9, -s * 0.34);
    ctx.lineTo(s * 0.9, s * 0.34);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#fffdf4';
    circle(ctx, -s * 0.34, -s * 0.1, s * 0.11);
    ctx.fill();
    ctx.fillStyle = '#3c3a34';
    circle(ctx, -s * 0.36, -s * 0.1, s * 0.055);
    ctx.fill();
  },

  // ---------------- 食物
  carrot(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#ef8a3c', s);
    ctx.beginPath();
    ctx.moveTo(-s * 0.34, -s * 0.34);
    ctx.quadraticCurveTo(s * 0.42, -s * 0.4, s * 0.1, s * 0.86);
    ctx.quadraticCurveTo(-s * 0.16, s * 0.3, -s * 0.34, -s * 0.34);
    ctx.closePath();
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#6cbb63';
    for (const dx of [-0.2, 0, 0.2]) {
      ellipse(ctx, dx * s, -s * 0.56, s * 0.13, s * 0.26, dx * 1.2);
      ctx.fill();
    }
  },

  honey(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#e0a33c', s);
    rr(ctx, -s * 0.5, -s * 0.24, s, s * 0.92, s * 0.16);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#f6d98a';
    ellipse(ctx, 0, -s * 0.24, s * 0.5, s * 0.14);
    ctx.fill();
    ctx.fillStyle = '#c9812c';
    rr(ctx, -s * 0.5, s * 0.16, s, s * 0.16, s * 0.04);
    ctx.fill();
  },

  banana(ctx, s, color = '#f2c14e') {
    ctx.shadowColor = 'transparent';
    // 月牙形：外弧 + 内弧围成一个尖头香蕉
    const g = ctx.createLinearGradient(-s * 0.6, -s * 0.7, s * 0.6, s * 0.5);
    g.addColorStop(0, lighten(color, 0.34));
    g.addColorStop(0.5, color);
    g.addColorStop(1, darken(color, 0.18));
    ctx.fillStyle = g;
    ctx.beginPath();
    ctx.moveTo(-s * 0.78, s * 0.2);
    ctx.quadraticCurveTo(-s * 0.24, -s * 0.86, s * 0.72, -s * 0.34);
    ctx.quadraticCurveTo(s * 0.16, -s * 0.34, -s * 0.62, s * 0.4);
    ctx.closePath();
    ctx.fill();

    // 两端的小梗
    ctx.strokeStyle = '#8a6a30';
    ctx.lineWidth = s * 0.11;
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(-s * 0.78, s * 0.2);
    ctx.lineTo(-s * 0.9, s * 0.36);
    ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(s * 0.72, -s * 0.34);
    ctx.lineTo(s * 0.84, -s * 0.44);
    ctx.stroke();
  },

  worm(ctx, s, color = '#f2a0a8') {
    ctx.shadowColor = 'transparent';
    ctx.strokeStyle = bodyGrad(ctx, color, s);
    ctx.lineWidth = s * 0.32;
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(-s * 0.6, s * 0.36);
    ctx.bezierCurveTo(-s * 0.12, s * 0.78, s * 0.26, -s * 0.06, s * 0.5, -s * 0.42);
    ctx.stroke();
    ctx.strokeStyle = 'rgba(255, 255, 255, 0.34)';
    ctx.lineWidth = s * 0.06;
    for (const [px, py] of [[-0.34, 0.46], [-0.02, 0.36], [0.22, 0.06]]) {
      ctx.beginPath();
      ctx.moveTo(px * s - s * 0.1, py * s + s * 0.02);
      ctx.lineTo(px * s + s * 0.08, py * s - s * 0.12);
      ctx.stroke();
    }
    ctx.fillStyle = '#3c3a34';
    circle(ctx, s * 0.56, -s * 0.46, s * 0.06);
    ctx.fill();
  },

  // ---------------- 交通
  car(ctx, s, color = '#ef7b6c') {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, color, s);
    rr(ctx, -s * 0.82, -s * 0.16, s * 1.64, s * 0.62, s * 0.2);
    ctx.fill();
    rr(ctx, -s * 0.44, -s * 0.68, s * 0.88, s * 0.56, s * 0.18);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = 'rgba(255,255,255,0.72)';
    rr(ctx, -s * 0.32, -s * 0.58, s * 0.64, s * 0.34, s * 0.1);
    ctx.fill();
    ctx.fillStyle = '#4a4a44';
    circle(ctx, -s * 0.42, s * 0.46, s * 0.2);
    ctx.fill();
    circle(ctx, s * 0.42, s * 0.46, s * 0.2);
    ctx.fill();
    ctx.fillStyle = '#d8d3c4';
    circle(ctx, -s * 0.42, s * 0.46, s * 0.08);
    ctx.fill();
    circle(ctx, s * 0.42, s * 0.46, s * 0.08);
    ctx.fill();
  },

  boat(ctx, s, color = '#5b9be8') {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#c98a4e', s);
    ctx.beginPath();
    ctx.moveTo(-s * 0.82, s * 0.06);
    ctx.lineTo(s * 0.82, s * 0.06);
    ctx.lineTo(s * 0.54, s * 0.52);
    ctx.lineTo(-s * 0.54, s * 0.52);
    ctx.closePath();
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.strokeStyle = '#8d6a44';
    ctx.lineWidth = s * 0.09;
    ctx.beginPath();
    ctx.moveTo(0, s * 0.06);
    ctx.lineTo(0, -s * 0.8);
    ctx.stroke();
    ctx.fillStyle = bodyGrad(ctx, color, s);
    ctx.beginPath();
    ctx.moveTo(s * 0.06, -s * 0.76);
    ctx.quadraticCurveTo(s * 0.72, -s * 0.3, s * 0.06, s * 0.0);
    ctx.closePath();
    ctx.fill();
  },

  plane(ctx, s, color = '#8d8ee8') {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, color, s);
    // 机身（俯视，机头朝上）
    ellipse(ctx, 0, 0, s * 0.18, s * 0.82);
    ctx.fill();
    // 主翼
    ctx.beginPath();
    ctx.moveTo(-s * 0.94, s * 0.2);
    ctx.lineTo(-s * 0.18, -s * 0.14);
    ctx.lineTo(s * 0.18, -s * 0.14);
    ctx.lineTo(s * 0.94, s * 0.2);
    ctx.lineTo(s * 0.2, s * 0.26);
    ctx.lineTo(-s * 0.2, s * 0.26);
    ctx.closePath();
    ctx.fill();
    // 尾翼
    ctx.beginPath();
    ctx.moveTo(-s * 0.46, s * 0.68);
    ctx.lineTo(-s * 0.12, s * 0.5);
    ctx.lineTo(s * 0.12, s * 0.5);
    ctx.lineTo(s * 0.46, s * 0.68);
    ctx.lineTo(s * 0.12, s * 0.74);
    ctx.lineTo(-s * 0.12, s * 0.74);
    ctx.closePath();
    ctx.fill();
    ctx.shadowColor = 'transparent';
    // 座舱
    ctx.fillStyle = 'rgba(255, 255, 255, 0.78)';
    ellipse(ctx, 0, -s * 0.4, s * 0.11, s * 0.15);
    ctx.fill();
    ctx.fillStyle = darken(color, 0.2);
    circle(ctx, 0, s * 0.62, s * 0.06);
    ctx.fill();
  },

  // ---------------- 恐龙
  trex(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#6cbb63', s);
    ellipse(ctx, 0, s * 0.16, s * 0.5, s * 0.36);
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(-s * 0.42, s * 0.08);
    ctx.quadraticCurveTo(-s * 0.95, s * 0.02, -s * 0.86, -s * 0.34);
    ctx.quadraticCurveTo(-s * 0.6, -s * 0.06, -s * 0.4, s * 0.0);
    ctx.closePath();
    ctx.fill();
    rr(ctx, -s * 0.26, s * 0.3, s * 0.2, s * 0.34, s * 0.08);
    ctx.fill();
    rr(ctx, s * 0.08, s * 0.3, s * 0.2, s * 0.34, s * 0.08);
    ctx.fill();
    circle(ctx, s * 0.4, -s * 0.34, s * 0.3);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = darken('#6cbb63', 0.25);
    ctx.beginPath();
    ctx.moveTo(s * 0.3, -s * 0.6);
    ctx.lineTo(s * 0.44, -s * 0.74);
    ctx.lineTo(s * 0.5, -s * 0.56);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#3c3a34';
    circle(ctx, s * 0.5, -s * 0.4, s * 0.07);
    ctx.fill();
  },

  ptero(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#4fbfae', s);
    ctx.beginPath();
    ctx.moveTo(0, -s * 0.1);
    ctx.lineTo(-s * 0.98, -s * 0.56);
    ctx.lineTo(-s * 0.42, s * 0.24);
    ctx.closePath();
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(0, -s * 0.1);
    ctx.lineTo(s * 0.98, -s * 0.56);
    ctx.lineTo(s * 0.42, s * 0.24);
    ctx.closePath();
    ctx.fill();
    ellipse(ctx, 0, s * 0.06, s * 0.2, s * 0.4);
    ctx.fill();
    circle(ctx, 0, -s * 0.4, s * 0.2);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#f2a04c';
    ctx.beginPath();
    ctx.moveTo(-s * 0.02, -s * 0.36);
    ctx.lineTo(-s * 0.44, -s * 0.28);
    ctx.lineTo(-s * 0.02, -s * 0.22);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#3c3a34';
    circle(ctx, s * 0.1, -s * 0.46, s * 0.055);
    ctx.fill();
  },

  icthy(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#5b9be8', s);
    ellipse(ctx, -s * 0.08, s * 0.04, s * 0.66, s * 0.34);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.beginPath();
    ctx.moveTo(s * 0.46, s * 0.02);
    ctx.lineTo(s * 0.94, -s * 0.36);
    ctx.lineTo(s * 0.94, s * 0.38);
    ctx.closePath();
    ctx.fill();
    ctx.beginPath();
    ctx.moveTo(-s * 0.1, -s * 0.26);
    ctx.lineTo(s * 0.1, -s * 0.66);
    ctx.lineTo(s * 0.24, -s * 0.24);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#fffdf4';
    circle(ctx, -s * 0.42, -s * 0.06, s * 0.1);
    ctx.fill();
    ctx.fillStyle = '#3c3a34';
    circle(ctx, -s * 0.44, -s * 0.06, s * 0.05);
    ctx.fill();
  },

  // ---------------- 天气用品
  umbrella(ctx, s, color = '#ef7b6c') {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, color, s);
    ctx.beginPath();
    ctx.arc(0, -s * 0.06, s * 0.78, Math.PI, 0);
    ctx.closePath();
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = 'rgba(255,255,255,0.4)';
    ctx.beginPath();
    ctx.arc(0, -s * 0.06, s * 0.78, Math.PI * 1.15, Math.PI * 1.45);
    ctx.lineTo(0, -s * 0.06);
    ctx.closePath();
    ctx.fill();
    ctx.strokeStyle = '#8d6a44';
    ctx.lineWidth = s * 0.1;
    ctx.beginPath();
    ctx.moveTo(0, -s * 0.06);
    ctx.lineTo(0, s * 0.62);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(-s * 0.14, s * 0.62, s * 0.14, 0, Math.PI);
    ctx.stroke();
  },

  glasses(ctx, s, color = '#4a4a44') {
    ctx.shadowColor = 'transparent';
    ctx.strokeStyle = color;
    ctx.lineCap = 'round';
    // 镜腿（往斜上方甩出去，才不像望远镜）
    ctx.lineWidth = s * 0.08;
    ctx.beginPath();
    ctx.moveTo(-s * 0.66, -s * 0.06);
    ctx.lineTo(-s * 0.92, -s * 0.3);
    ctx.moveTo(s * 0.66, -s * 0.06);
    ctx.lineTo(s * 0.92, -s * 0.3);
    ctx.stroke();
    // 鼻梁
    ctx.lineWidth = s * 0.09;
    ctx.beginPath();
    ctx.moveTo(-s * 0.28, -s * 0.08);
    ctx.quadraticCurveTo(0, -s * 0.2, s * 0.28, -s * 0.08);
    ctx.stroke();
    // 镜片
    ctx.fillStyle = color;
    ellipse(ctx, -s * 0.42, s * 0.02, s * 0.3, s * 0.26);
    ctx.fill();
    ellipse(ctx, s * 0.42, s * 0.02, s * 0.3, s * 0.26);
    ctx.fill();
    // 高光
    ctx.fillStyle = 'rgba(255, 255, 255, 0.42)';
    ellipse(ctx, -s * 0.5, -s * 0.08, s * 0.1, s * 0.055, -0.5);
    ctx.fill();
    ellipse(ctx, s * 0.34, -s * 0.08, s * 0.1, s * 0.055, -0.5);
    ctx.fill();
  },

  scarf(ctx, s, color = '#ef92b4') {
    ctx.shadowColor = 'transparent';
    ctx.lineCap = 'round';
    // 绕在脖子上的一圈
    ctx.strokeStyle = bodyGrad(ctx, color, s);
    ctx.lineWidth = s * 0.34;
    ctx.beginPath();
    ctx.moveTo(-s * 0.76, -s * 0.24);
    ctx.quadraticCurveTo(-s * 0.12, -s * 0.76, s * 0.52, -s * 0.22);
    ctx.stroke();
    // 垂下来的一条
    ctx.beginPath();
    ctx.moveTo(s * 0.2, -s * 0.36);
    ctx.quadraticCurveTo(s * 0.46, s * 0.14, s * 0.34, s * 0.62);
    ctx.stroke();
    // 流苏
    ctx.strokeStyle = darken(color, 0.2);
    ctx.lineWidth = s * 0.08;
    for (const dx of [-0.16, 0, 0.16]) {
      ctx.beginPath();
      ctx.moveTo(s * 0.34 + dx * s, s * 0.62);
      ctx.lineTo(s * 0.34 + dx * s * 1.2, s * 0.86);
      ctx.stroke();
    }
  },

  // ---------------- 乐器
  piano(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = '#f4efe2';
    rr(ctx, -s * 0.82, -s * 0.34, s * 1.64, s * 0.7, s * 0.1);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#3c3a34';
    for (let i = 0; i < 5; i++) {
      rr(ctx, -s * 0.66 + i * s * 0.3, -s * 0.34, s * 0.13, s * 0.42, s * 0.03);
      ctx.fill();
    }
    ctx.strokeStyle = '#c9c2b0';
    ctx.lineWidth = s * 0.03;
    for (let i = 1; i < 7; i++) {
      const x = -s * 0.82 + i * (s * 1.64 / 7);
      ctx.beginPath();
      ctx.moveTo(x, -s * 0.34);
      ctx.lineTo(x, s * 0.36);
      ctx.stroke();
    }
  },

  drum(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#ef7b6c', s);
    rr(ctx, -s * 0.62, -s * 0.16, s * 1.24, s * 0.66, s * 0.1);
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#fdf3dc';
    ellipse(ctx, 0, -s * 0.16, s * 0.62, s * 0.18);
    ctx.fill();
    ctx.strokeStyle = '#c98a4e';
    ctx.lineWidth = s * 0.08;
    for (const dx of [-0.3, 0.3]) {
      ctx.beginPath();
      ctx.moveTo(dx * s, -s * 0.3);
      ctx.lineTo(dx * s * 1.6, -s * 0.86);
      ctx.stroke();
    }
  },

  xylophone(ctx, s) {
    shadeOn(ctx, s);
    const cols = ['#ef7b6c', '#f0a94c', '#6fc47a', '#5b9be8'];
    for (let i = 0; i < 4; i++) {
      ctx.fillStyle = cols[i];
      rr(ctx, -s * 0.74 + i * s * 0.38, -s * 0.4 + i * s * 0.06, s * 0.3, s * 0.72, s * 0.06);
      ctx.fill();
    }
    ctx.shadowColor = 'transparent';
    ctx.strokeStyle = '#8d6a44';
    ctx.lineWidth = s * 0.07;
    ctx.beginPath();
    ctx.moveTo(-s * 0.9, s * 0.42);
    ctx.lineTo(s * 0.9, s * 0.42);
    ctx.stroke();
  },

  bell(ctx, s) {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, '#f0c14e', s);
    ctx.beginPath();
    ctx.moveTo(-s * 0.6, s * 0.4);
    ctx.quadraticCurveTo(-s * 0.6, -s * 0.62, 0, -s * 0.62);
    ctx.quadraticCurveTo(s * 0.6, -s * 0.62, s * 0.6, s * 0.4);
    ctx.closePath();
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#d8a838';
    ellipse(ctx, 0, s * 0.42, s * 0.66, s * 0.12);
    ctx.fill();
    ctx.fillStyle = '#a8822c';
    circle(ctx, 0, s * 0.62, s * 0.12);
    ctx.fill();
  },

  // ---------------- 花园
  sprout(ctx, s, color = '#6cbb63') {
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#8d6a44';
    ellipse(ctx, 0, s * 0.74, s * 0.5, s * 0.14);
    ctx.fill();
    ctx.strokeStyle = '#6cbb63';
    ctx.lineWidth = s * 0.11;
    ctx.beginPath();
    ctx.moveTo(0, s * 0.72);
    ctx.quadraticCurveTo(-s * 0.06, s * 0.2, 0, -s * 0.1);
    ctx.stroke();
    ctx.fillStyle = bodyGrad(ctx, color, s);
    ellipse(ctx, -s * 0.3, s * 0.28, s * 0.3, s * 0.16, -0.5);
    ctx.fill();
    ellipse(ctx, s * 0.3, s * 0.02, s * 0.3, s * 0.16, 0.5);
    ctx.fill();
  },

  flowerPlant(ctx, s, color = '#ef92b4') {
    ctx.shadowColor = 'transparent';
    ctx.strokeStyle = '#6cbb63';
    ctx.lineWidth = s * 0.1;
    ctx.beginPath();
    ctx.moveTo(0, s * 0.76);
    ctx.quadraticCurveTo(-s * 0.05, s * 0.2, 0, -s * 0.12);
    ctx.stroke();
    ctx.fillStyle = '#6cbb63';
    ellipse(ctx, -s * 0.26, s * 0.34, s * 0.26, s * 0.13, -0.5);
    ctx.fill();
    ellipse(ctx, s * 0.26, s * 0.12, s * 0.26, s * 0.13, 0.5);
    ctx.fill();
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, color, s);
    for (let i = 0; i < 5; i++) {
      const a = (i / 5) * Math.PI * 2 - Math.PI / 2;
      ellipse(ctx, Math.cos(a) * s * 0.28, -s * 0.24 + Math.sin(a) * s * 0.28, s * 0.2, s * 0.15, a);
      ctx.fill();
    }
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#ffe08a';
    circle(ctx, 0, -s * 0.24, s * 0.16);
    ctx.fill();
  },

  seed(ctx, s) {
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#8d6a44';
    ellipse(ctx, 0, s * 0.62, s * 0.42, s * 0.12);
    ctx.fill();
    ctx.fillStyle = '#a8825c';
    ellipse(ctx, 0, s * 0.3, s * 0.16, s * 0.22);
    ctx.fill();
  },

  waterDrop(ctx, s, color = '#6cc3e8') {
    shadeOn(ctx, s);
    ctx.fillStyle = bodyGrad(ctx, color, s);
    ctx.beginPath();
    ctx.moveTo(0, -s * 0.82);
    ctx.quadraticCurveTo(s * 0.62, -s * 0.06, 0, s * 0.6);
    ctx.quadraticCurveTo(-s * 0.62, -s * 0.06, 0, -s * 0.82);
    ctx.closePath();
    ctx.fill();
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = 'rgba(255,255,255,0.45)';
    ellipse(ctx, -s * 0.14, s * 0.12, s * 0.1, s * 0.18, 0.3);
    ctx.fill();
  },

  sun(ctx, s) {
    ctx.shadowColor = 'transparent';
    ctx.strokeStyle = '#f2c14e';
    ctx.lineWidth = s * 0.11;
    for (let i = 0; i < 8; i++) {
      const a = (i / 8) * Math.PI * 2;
      ctx.beginPath();
      ctx.moveTo(Math.cos(a) * s * 0.56, Math.sin(a) * s * 0.56);
      ctx.lineTo(Math.cos(a) * s * 0.82, Math.sin(a) * s * 0.82);
      ctx.stroke();
    }
    ctx.fillStyle = bodyGrad(ctx, '#f7d264', s);
    circle(ctx, 0, 0, s * 0.46);
    ctx.fill();
  },

  rain(ctx, s) {
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#cfe3ef';
    circle(ctx, -s * 0.28, -s * 0.2, s * 0.34);
    ctx.fill();
    circle(ctx, s * 0.24, -s * 0.2, s * 0.34);
    ctx.fill();
    ellipse(ctx, 0, -s * 0.02, s * 0.62, s * 0.26);
    ctx.fill();
    ctx.strokeStyle = '#6cc3e8';
    ctx.lineWidth = s * 0.1;
    for (const dx of [-0.34, 0, 0.34]) {
      ctx.beginPath();
      ctx.moveTo(dx * s, s * 0.34);
      ctx.lineTo(dx * s - s * 0.1, s * 0.62);
      ctx.stroke();
    }
  },

  snow(ctx, s) {
    ctx.shadowColor = 'transparent';
    ctx.fillStyle = '#cfe3ef';
    circle(ctx, -s * 0.28, -s * 0.22, s * 0.32);
    ctx.fill();
    circle(ctx, s * 0.24, -s * 0.22, s * 0.32);
    ctx.fill();
    ellipse(ctx, 0, -s * 0.04, s * 0.6, s * 0.24);
    ctx.fill();
    ctx.fillStyle = '#ffffff';
    for (const [dx, dy] of [[-0.34, 0.46], [0, 0.58], [0.34, 0.46]]) {
      circle(ctx, dx * s, dy * s, s * 0.09);
      ctx.fill();
    }
  },
};
