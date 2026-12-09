// 画布引擎：固定逻辑高度、按高度等比缩放、DPR 封顶 2。
// 逻辑高度恒为 360，宽度随设备宽高比变化（手机 16:9~2.2:1、iPad 4:3 都能自适应）。
// 竖屏时 CSS 会把画布整体转 90°，这里负责把点击坐标换算回画布自身坐标。

export const LOGICAL_H = 360;
const MIN_W = 420;
const MAX_W = 860;
const DPR_CAP = 2;

export class Engine {
  constructor(canvas) {
    this.canvas = canvas;
    this.ctx = canvas.getContext('2d', { alpha: false });
    this.W = 640;
    this.H = LOGICAL_H;
    this.scale = 1;
    this.dpr = 1;
    this.offsetX = 0;
    this.rotated = false;
    this.scene = null;
    this.time = 0;

    this._raf = 0;
    this._last = 0;
    this._pending = null;
    this._fade = 0;        // 0 透明 → 1 全遮
    this._fadeDir = 0;

    this._onResize = () => this.resize();
    window.addEventListener('resize', this._onResize);
    // 转屏时浏览器改完媒体查询有延迟，多补几次
    window.addEventListener('orientationchange', () => {
      this.resize();
      setTimeout(this._onResize, 120);
      setTimeout(this._onResize, 420);
    });
    if (window.visualViewport) {
      window.visualViewport.addEventListener('resize', this._onResize);
    }

    this._bindPointer();
    this.resize();
  }

  resize() {
    const el = this.canvas;
    // offsetWidth/Height 是元素自身的布局尺寸（不受 transform 影响）；
    // getBoundingClientRect() 返回的是旋转之后的外接矩形，用来判断有没有被转 90°。
    const layoutW = Math.max(1, el.offsetWidth || el.clientWidth || 1);
    const layoutH = Math.max(1, el.offsetHeight || el.clientHeight || 1);
    const rect = el.getBoundingClientRect();
    this.rotated = layoutW > layoutH && rect.height > rect.width;

    const cssW = layoutW;
    const cssH = layoutH;
    this.dpr = Math.min(window.devicePixelRatio || 1, DPR_CAP);

    const bw = Math.round(cssW * this.dpr);
    const bh = Math.round(cssH * this.dpr);
    if (this.canvas.width !== bw || this.canvas.height !== bh) {
      this.canvas.width = bw;
      this.canvas.height = bh;
    }

    this.scale = cssH / LOGICAL_H;
    this.H = LOGICAL_H;
    this.W = clamp(cssW / this.scale, MIN_W, MAX_W);

    // 画布比逻辑区更宽时，内容居中
    this.offsetX = (cssW - this.W * this.scale) / 2;

    this.ctx.setTransform(this.scale * this.dpr, 0, 0, this.scale * this.dpr,
      this.offsetX * this.dpr, 0);
    this.ctx.imageSmoothingQuality = 'high';

    if (this.scene && this.scene.resize) this.scene.resize(this.W, this.H);
  }

  _bindPointer() {
    const toLocal = (ev) => {
      const el = this.canvas;
      let cx;
      let cy;

      if (this.rotated) {
        // 画布被 rotate(90deg)：视觉位移 (dx, dy) 对应画布本地 (dy, -dx)
        const rect = el.getBoundingClientRect();
        const dx = ev.clientX - rect.left - rect.width / 2;
        const dy = ev.clientY - rect.top - rect.height / 2;
        cx = dy + el.offsetWidth / 2;
        cy = -dx + el.offsetHeight / 2;
      } else {
        const rect = el.getBoundingClientRect();
        cx = ev.clientX - rect.left;
        cy = ev.clientY - rect.top;
      }

      return {
        x: (cx - this.offsetX) / this.scale,
        y: cy / this.scale,
      };
    };

    this.canvas.addEventListener('pointerdown', (ev) => {
      ev.preventDefault();
      const p = toLocal(ev);
      this.canvas.setPointerCapture?.(ev.pointerId);
      this.scene?.onDown?.(p.x, p.y, ev.pointerId);
      this.render();
    }, { passive: false });

    this.canvas.addEventListener('pointermove', (ev) => {
      const p = toLocal(ev);
      this.scene?.onMove?.(p.x, p.y, ev.pointerId);
    }, { passive: true });

    const up = (ev) => {
      const p = toLocal(ev);
      this.scene?.onUp?.(p.x, p.y, ev.pointerId);
      this.render();
    };
    this.canvas.addEventListener('pointerup', up, { passive: true });
    this.canvas.addEventListener('pointercancel', up, { passive: true });

    this.canvas.addEventListener('contextmenu', (e) => e.preventDefault());
    this.canvas.addEventListener('gesturestart', (e) => e.preventDefault());
  }

  // 立即切场景并同步渲染一帧：不依赖动画循环，后台标签页里也能正确换屏
  go(scene) {
    if (scene === this.scene) return;
    this.scene?.exit?.();
    this.scene = scene;
    scene.enter?.();
    scene.resize?.(this.W, this.H);
    // 后台标签页里没有帧循环，转场动画没有意义，直接跳过
    this._fade = document.hidden ? 0 : 1;
    this._fadeDir = this._fade > 0 ? -1 : 0;
    this.render();
  }

  render() {
    if (!this.scene) return;
    // 后台标签页没有帧循环，借每次渲染把状态机跟墙钟对齐一次
    if (document.hidden) this.scene.update?.(0);
    const ctx = this.ctx;
    this.scene.draw?.(ctx, this.W, this.H, this.time);
    if (this._fade > 0) {
      ctx.save();
      ctx.globalAlpha = this._fade;
      ctx.fillStyle = '#eef8e9';
      ctx.fillRect(-this.offsetX / this.scale - 20, 0, this.W + 200, this.H);
      ctx.restore();
    }
  }

  start() {
    this._last = performance.now();
    const tick = (now) => {
      const dt = Math.min((now - this._last) / 1000, 0.05);
      this._last = now;
      this.time += dt;
      this._frame(dt);
      this._raf = requestAnimationFrame(tick);
    };
    this._raf = requestAnimationFrame(tick);
  }

  _frame(dt) {
    if (this._fadeDir === -1) {
      this._fade = Math.max(0, this._fade - dt * 4.5);
      if (this._fade <= 0) this._fadeDir = 0;
    }
    this.scene?.update?.(dt);
    this.render();
  }
}

export function clamp(v, lo, hi) {
  return v < lo ? lo : v > hi ? hi : v;
}

export function lerp(a, b, t) {
  return a + (b - a) * t;
}

export function easeOut(t) {
  return 1 - Math.pow(1 - clamp(t, 0, 1), 3);
}

export function easeOutBack(t) {
  const c = 1.70158;
  const x = clamp(t, 0, 1) - 1;
  return 1 + (c + 1) * x * x * x + c * x * x;
}

export function hitRect(r, x, y) {
  return x >= r.x && x <= r.x + r.w && y >= r.y && y <= r.y + r.h;
}
