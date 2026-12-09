/**
 * 3D Clay Picture-Book SVG Primitives, Sculpted Props & Exact Text Metric Library (v3 Upgraded Edition)
 * Crafted for Magic Forest Quest (魔法森林探险) 60fps Motion Promo Videos
 */

const fs = require('fs');
const path = require('path');

const ASSETS_DIR = path.resolve(__dirname, '../../assets');
const LOGO_B64 = fs.readFileSync(path.join(ASSETS_DIR, 'magic-forest-logo.png')).toString('base64');
const SPLASH_B64 = fs.readFileSync(path.join(ASSETS_DIR, 'magic-forest-splash.jpg')).toString('base64');
const LOGO_URI = `data:image/png;base64,${LOGO_B64}`;
const SPLASH_URI = `data:image/jpeg;base64,${SPLASH_B64}`;

const PALETTE = {
  skyTop: '#CFEAF7',
  skyMid: '#E7F5F2',
  skyBottom: '#FBF3E2',
  hillFar: '#C8E3CE',
  hillBack: '#A9D8B8',
  hillFront: '#88C9A1',
  sunYellow: '#FFD166',
  creamCard: '#FFFBF2',
  creamWarm: '#F7EFE0',
  creamBorder: '#E2D3B8',
  focusGold: '#FFB703',
  focusBright: '#FFE066',
  colorMain: '#FF6B6B',
  colorDepth: '#D94A4A',
  numberMain: '#38B6E8',
  numberDepth: '#1F8BB8',
  logicMain: '#9370DB',
  logicDepth: '#6B4BB0',
  animalMain: '#3E9C66',
  animalDepth: '#286E46',
  vehicleMain: '#E85D3F',
  vehicleDepth: '#B53B22',
  dinoMain: '#56A84B',
  dinoDepth: '#397831',
  gardenMain: '#F27D3B',
  gardenDepth: '#B8551D',
  weatherMain: '#38A3D1',
  weatherDepth: '#227296',
  musicMain: '#F08A5D',
  musicDepth: '#C7653B',
  spaceMain: '#5C6BC0',
  spaceDepth: '#3949AB',
  homeMain: '#43B581',
  homeDepth: '#2B875C',
  amberMain: '#FF8C42',
  amberDepth: '#D46822',
  crimson: '#D64550',
  crimsonDark: '#A62B35',
  textDark: '#3B2C24',
  textMuted: '#776355',
  outlineWarm: '#5A4235',
  starGold: '#FFC300',
};

const FONT_STACK = "'PingFang SC', 'Hiragino Sans GB', 'SF Pro Rounded', 'Arial Rounded MT Bold', 'Helvetica Neue', sans-serif";

// ==================== Math & Easing ====================
function clamp(v, min = 0, max = 1) {
  return Math.max(min, Math.min(max, v));
}

function lerp(a, b, t) {
  return a + (b - a) * t;
}

function progress(t, start, dur) {
  return clamp((t - start) / Math.max(0.0001, dur), 0, 1);
}

function easeOutCubic(x) {
  const p = clamp(x);
  return 1 - Math.pow(1 - p, 3);
}

function easeInOutCubic(x) {
  const p = clamp(x);
  return p < 0.5 ? 4 * p * p * p : 1 - Math.pow(-2 * p + 2, 3) / 2;
}

function easeOutBack(x, overshoot = 1.42) {
  const p = clamp(x);
  const c1 = overshoot;
  const c3 = c1 + 1;
  return 1 + c3 * Math.pow(p - 1, 3) + c1 * Math.pow(p - 1, 2);
}

function springPop(x) {
  const p = clamp(x);
  if (p === 0 || p === 1) return p;
  return 1 - Math.exp(-6.2 * p) * Math.cos(11.5 * p);
}

function esc(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

/**
 * High-accuracy glyph-class width estimator for bold rounded sans-serif + CJK
 * Calibrated specifically against Pango/HarfBuzz bold rendering so uppercase,
 * circled numbers, symbols, and letter-spacing never overflow pill boundaries.
 */
function estimateTextWidth(str, fontSize, letterSpacing = 0) {
  const chars = Array.from(String(str));
  if (chars.length === 0) return 0;
  let units = 0;
  for (const ch of chars) {
    const code = ch.codePointAt(0);
    if (
      (code >= 0x2e80 && code <= 0x9fff) ||
      (code >= 0xf900 && code <= 0xfaff) ||
      (code >= 0xff00 && code <= 0xff60) ||
      (code >= 0x1f300 && code <= 0x1faff)
    ) {
      units += 1.06;
    } else if ('①②③④⑤⑥⑦⑧⑨★●▲▼◀▶✓✕⚙◆♪♫🔊'.includes(ch)) {
      units += 1.08;
    } else if ('MW@%&'.includes(ch)) {
      units += 0.98;
    } else if ('mw'.includes(ch)) {
      units += 0.90;
    } else if (ch >= 'A' && ch <= 'Z') {
      units += 'IJ'.includes(ch) ? 0.52 : 0.78;
    } else if (ch >= '0' && ch <= '9') {
      units += ch === '1' ? 0.54 : 0.67;
    } else if ('–—×+=→▸/'.includes(ch)) {
      units += 0.84;
    } else if ('·•'.includes(ch)) {
      units += 0.56;
    } else if ('ijltfr|.,:;\'! '.includes(ch)) {
      units += 0.39;
    } else {
      units += 0.63;
    }
  }
  const tracking = Math.max(0, chars.length - 1) * letterSpacing;
  return units * fontSize * 1.06 + tracking;
}

function hexToRgb(hex) {
  const h = hex.replace('#', '');
  return {
    r: parseInt(h.slice(0, 2), 16),
    g: parseInt(h.slice(2, 4), 16),
    b: parseInt(h.slice(4, 6), 16),
  };
}

function mixHex(hexA, hexB, weightB) {
  const a = hexToRgb(hexA);
  const b = hexToRgb(hexB);
  const r = Math.round(lerp(a.r, b.r, weightB));
  const g = Math.round(lerp(a.g, b.g, weightB));
  const bl = Math.round(lerp(a.b, b.b, weightB));
  return `#${[r, g, bl].map((v) => clamp(v, 0, 255).toString(16).padStart(2, '0')).join('')}`;
}

// ==================== Global Defs & Ambient World ====================
function buildGlobalDefs() {
  return `
  <defs>
    <linearGradient id="skyGrad" x1="0" y1="0" x2="0.15" y2="1">
      <stop offset="0%" stop-color="#C8E8F8"/>
      <stop offset="48%" stop-color="#E7F6F1"/>
      <stop offset="100%" stop-color="#FBF2DF"/>
    </linearGradient>
    <linearGradient id="goldenSkyGrad" x1="0" y1="0" x2="0.2" y2="1">
      <stop offset="0%" stop-color="#CDEBF9"/>
      <stop offset="42%" stop-color="#EFF7EB"/>
      <stop offset="100%" stop-color="#FFECC8"/>
    </linearGradient>
    <radialGradient id="sunHalo" cx="0.10" cy="0.18" r="0.48">
      <stop offset="0%" stop-color="#FFF4B8" stop-opacity="0.86"/>
      <stop offset="48%" stop-color="#FFE699" stop-opacity="0.28"/>
      <stop offset="100%" stop-color="#FFE699" stop-opacity="0"/>
    </radialGradient>
    <radialGradient id="headerReadabilityGlow" cx="0.5" cy="0.10" r="0.42">
      <stop offset="0%" stop-color="#FFFFFF" stop-opacity="0.55"/>
      <stop offset="65%" stop-color="#FFFFFF" stop-opacity="0.18"/>
      <stop offset="100%" stop-color="#FFFFFF" stop-opacity="0"/>
    </radialGradient>
    <linearGradient id="hillFarGrad" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#D4EBDA"/>
      <stop offset="100%" stop-color="#B5D9C0"/>
    </linearGradient>
    <linearGradient id="hillMidGrad" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#B4DFC1"/>
      <stop offset="100%" stop-color="#8EC8A3"/>
    </linearGradient>
    <linearGradient id="hillFrontGrad" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#94D1AA"/>
      <stop offset="100%" stop-color="#6BB589"/>
    </linearGradient>
    <linearGradient id="creamFace" x1="0" y1="0" x2="0.25" y2="1">
      <stop offset="0%" stop-color="#FFFFFF"/>
      <stop offset="35%" stop-color="#FFFBF2"/>
      <stop offset="100%" stop-color="#F7EFE0"/>
    </linearGradient>
    <linearGradient id="warmStageFace" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#FFF3D6"/>
      <stop offset="55%" stop-color="#FFFBF2"/>
      <stop offset="100%" stop-color="#F8EFE0"/>
    </linearGradient>
    <linearGradient id="paperSheen" x1="0" y1="0" x2="0.75" y2="0.65">
      <stop offset="0%" stop-color="#FFFFFF" stop-opacity="0.55"/>
      <stop offset="55%" stop-color="#FFFFFF" stop-opacity="0.08"/>
      <stop offset="100%" stop-color="#FFFFFF" stop-opacity="0"/>
    </linearGradient>
    <linearGradient id="goldGrad" x1="0" y1="0" x2="0.4" y2="1">
      <stop offset="0%" stop-color="#FFE680"/>
      <stop offset="50%" stop-color="#FFC300"/>
      <stop offset="100%" stop-color="#E09600"/>
    </linearGradient>
    <linearGradient id="tvBezel" x1="0" y1="0" x2="0.3" y2="1">
      <stop offset="0%" stop-color="#4B3B33"/>
      <stop offset="50%" stop-color="#2E231E"/>
      <stop offset="100%" stop-color="#1E1613"/>
    </linearGradient>
    <linearGradient id="woodShelf" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#EBC28E"/>
      <stop offset="55%" stop-color="#CFA06A"/>
      <stop offset="100%" stop-color="#AD7D49"/>
    </linearGradient>
    <linearGradient id="starryNight" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0%" stop-color="#1D2849"/>
      <stop offset="55%" stop-color="#2B3C66"/>
      <stop offset="100%" stop-color="#3B4E79"/>
    </linearGradient>
    <filter id="shadowLg" x="-18%" y="-16%" width="136%" height="142%">
      <feDropShadow dx="0" dy="18" stdDeviation="18" flood-color="#3B2C24" flood-opacity="0.18"/>
    </filter>
    <filter id="shadowMd" x="-18%" y="-16%" width="136%" height="140%">
      <feDropShadow dx="0" dy="10" stdDeviation="11" flood-color="#3B2C24" flood-opacity="0.15"/>
    </filter>
    <filter id="shadowSm" x="-18%" y="-18%" width="136%" height="140%">
      <feDropShadow dx="0" dy="4" stdDeviation="4.5" flood-color="#3B2C24" flood-opacity="0.13"/>
    </filter>
    <filter id="glowGold" x="-30%" y="-30%" width="160%" height="160%">
      <feDropShadow dx="0" dy="0" stdDeviation="13" flood-color="#FFC300" flood-opacity="0.60"/>
    </filter>
  </defs>`;
}

function drawCloudPuff(cx, cy, scale = 1, opacity = 0.90) {
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) scale(${scale.toFixed(3)})" opacity="${opacity.toFixed(2)}">
    <circle cx="5" cy="12" r="28" fill="#B8D4E8" opacity="0.42"/>
    <circle cx="-24" cy="16" r="23" fill="#B8D4E8" opacity="0.42"/>
    <circle cx="26" cy="15" r="25" fill="#B8D4E8" opacity="0.42"/>
    <circle cx="0" cy="0" r="30" fill="#FFFFFF"/>
    <circle cx="-27" cy="5" r="23" fill="#FFFFFF"/>
    <circle cx="27" cy="4" r="25" fill="#FFFFFF"/>
    <circle cx="-11" cy="-13" r="10" fill="#FFFFFF" opacity="0.75"/>
  </g>`;
}

function drawFourPointSparkle(cx, cy, r, color = '#FFC300', opacity = 1) {
  const w = r * 0.27;
  const d = [
    `M ${cx.toFixed(1)} ${(cy - r).toFixed(1)}`,
    `L ${(cx + w).toFixed(1)} ${(cy - w).toFixed(1)}`,
    `L ${(cx + r).toFixed(1)} ${cy.toFixed(1)}`,
    `L ${(cx + w).toFixed(1)} ${(cy + w).toFixed(1)}`,
    `L ${cx.toFixed(1)} ${(cy + r).toFixed(1)}`,
    `L ${(cx - w).toFixed(1)} ${(cy + w).toFixed(1)}`,
    `L ${(cx - r).toFixed(1)} ${cy.toFixed(1)}`,
    `L ${(cx - w).toFixed(1)} ${(cy - w).toFixed(1)} Z`,
  ].join(' ');
  return `<path d="${d}" fill="${color}" opacity="${opacity.toFixed(2)}"/>`;
}

function drawSunburst(cx, cy, r, rayCount, angleDeg, color = '#FFC300', opacity = 0.24) {
  const step = 360 / rayCount;
  const half = step * 0.23;
  let paths = '';
  for (let i = 0; i < rayCount; i++) {
    const a1 = ((i * step - half) * Math.PI) / 180;
    const a2 = ((i * step + half) * Math.PI) / 180;
    const x1 = cx + r * Math.cos(a1);
    const y1 = cy + r * Math.sin(a1);
    const x2 = cx + r * Math.cos(a2);
    const y2 = cy + r * Math.sin(a2);
    paths += `M ${cx.toFixed(1)} ${cy.toFixed(1)} L ${x1.toFixed(1)} ${y1.toFixed(1)} L ${x2.toFixed(1)} ${y2.toFixed(1)} Z `;
  }
  return `<g transform="rotate(${angleDeg.toFixed(1)} ${cx.toFixed(1)} ${cy.toFixed(1)})" opacity="${opacity.toFixed(2)}"><path d="${paths}" fill="${color}"/></g>`;
}

let clayGradCounter = 0;
function resetFrameCounters() {
  clayGradCounter = 0;
}

function drawClaySphere(cx, cy, r, baseHex) {
  const id = `cs_${++clayGradCounter}`;
  const lit = mixHex(baseHex, '#FFFFFF', 0.42);
  const deep = mixHex(baseHex, '#231610', 0.30);
  const hx = cx - r * 0.34;
  const hy = cy - r * 0.38;
  return `
  <defs>
    <radialGradient id="${id}" cx="0.33" cy="0.30" r="0.75">
      <stop offset="0%" stop-color="${lit}"/>
      <stop offset="56%" stop-color="${baseHex}"/>
      <stop offset="100%" stop-color="${deep}"/>
    </radialGradient>
  </defs>
  <circle cx="${cx.toFixed(1)}" cy="${cy.toFixed(1)}" r="${r.toFixed(1)}" fill="url(#${id})"/>
  <circle cx="${hx.toFixed(1)}" cy="${hy.toFixed(1)}" r="${(r * 0.19).toFixed(1)}" fill="#FFFFFF" opacity="0.54"/>`;
}

function drawGroundShadow(cx, cy, rx, ry, opacity = 0.17) {
  const id = `gs_${++clayGradCounter}`;
  return `
  <defs>
    <radialGradient id="${id}" cx="0.5" cy="0.5" r="0.5">
      <stop offset="0%" stop-color="#2A3A32" stop-opacity="${opacity.toFixed(2)}"/>
      <stop offset="100%" stop-color="#2A3A32" stop-opacity="0"/>
    </radialGradient>
  </defs>
  <ellipse cx="${cx.toFixed(1)}" cy="${cy.toFixed(1)}" rx="${rx.toFixed(1)}" ry="${ry.toFixed(1)}" fill="url(#${id})"/>`;
}

/**
 * Enchanted Storybook Parallax Backdrop — clouds & sun positioned cleanly outside center headline zone!
 */
function drawStorybookBackdrop(w, h, t, goldenBoost = 0) {
  const isVert = h > w;
  const sunX = (isVert ? w * 0.068 : w * 0.085) + Math.sin(t * 0.35) * 8;
  const sunY = (isVert ? h * 0.036 : h * 0.165) + Math.cos(t * 0.28) * 5;
  const sunR = Math.min(w, h) * (isVert ? 0.028 : 0.046);
  const parallax = Math.sin(t * 0.25) * 26;
  const hillBase = h;

  const farY = h * 0.735;
  const midY = h * 0.805;
  const frontY = h * 0.875;

  let sparkles = '';
  for (let i = 0; i < 12; i++) {
    const sx = ((i * 197 + t * (14 + (i % 4) * 4)) % (w - 100)) + 50;
    const sy = h * (0.20 + ((i * 37) % 52) * 0.01) + Math.sin(t * 1.8 + i) * 10;
    const pulse = 0.45 + 0.55 * Math.abs(Math.sin(t * 2.2 + i * 0.9));
    const sr = (i % 3 === 0 ? 10 : 7) * pulse;
    sparkles += drawFourPointSparkle(sx, sy, sr, i % 2 === 0 ? '#FFC300' : '#FFFFFF', 0.50 * pulse);
  }

  return `
  <rect width="${w}" height="${h}" fill="url(#${goldenBoost > 0.5 ? 'goldenSkyGrad' : 'skyGrad'})"/>
  <rect width="${w}" height="${h}" fill="url(#sunHalo)"/>
  ${drawSunburst(sunX, sunY, Math.min(w, h) * (isVert ? 0.17 : 0.23), 14, t * 7.5, '#FFD166', 0.15 + goldenBoost * 0.09)}
  ${drawClaySphere(sunX, sunY, sunR, '#FFD166')}

  <!-- Outer-wing clouds kept clear of the central header band -->
  ${drawCloudPuff(w * 0.09 + Math.sin(t * 0.3) * 22, isVert ? h * 0.21 : h * 0.32, isVert ? 0.95 : 1.15, 0.82)}
  ${drawCloudPuff(w * 0.90 - Math.cos(t * 0.28) * 24, isVert ? h * 0.17 : h * 0.20, isVert ? 1.05 : 1.32, 0.84)}
  <rect width="${w}" height="${h}" fill="url(#headerReadabilityGlow)"/>

  <!-- Layered Paper-Depth Hills -->
  <path d="M -60 ${farY} Q ${w * 0.26 + parallax * 0.4} ${farY - h * 0.105} ${w * 0.56} ${farY - h * 0.03} T ${w + 60} ${farY - h * 0.06} L ${w + 60} ${hillBase} L -60 ${hillBase} Z" fill="url(#hillFarGrad)"/>
  <path d="M -60 ${midY} Q ${w * 0.32 - parallax * 0.6} ${midY - h * 0.088} ${w * 0.68} ${midY - h * 0.02} T ${w + 60} ${midY - h * 0.075} L ${w + 60} ${hillBase} L -60 ${hillBase} Z" fill="url(#hillMidGrad)"/>
  <path d="M -60 ${frontY} Q ${w * 0.22 + parallax} ${frontY - h * 0.068} ${w * 0.54} ${frontY - h * 0.015} T ${w + 60} ${frontY - h * 0.05} L ${w + 60} ${hillBase} L -60 ${hillBase} Z" fill="url(#hillFrontGrad)"/>

  <!-- Distant 3D Clay Trees & Wildflowers on Meadow -->
  <g opacity="0.86">
    <rect x="${(w * 0.055 - 6).toFixed(1)}" y="${(frontY - 46).toFixed(1)}" width="12" height="34" rx="5" fill="#9C6B4E"/>
    ${drawClaySphere(w * 0.055, frontY - 58, 27, '#5EB580')}
    <rect x="${(w * 0.94 - 7).toFixed(1)}" y="${(midY - 52).toFixed(1)}" width="14" height="36" rx="6" fill="#9C6B4E"/>
    ${drawClaySphere(w * 0.94, midY - 66, 31, '#52AC76')}
    <circle cx="${(w * 0.14).toFixed(1)}" cy="${(frontY + 26).toFixed(1)}" r="5" fill="#FFFDF5" opacity="0.8"/>
    <circle cx="${(w * 0.86).toFixed(1)}" cy="${(frontY + 22).toFixed(1)}" r="5.5" fill="#FFE680" opacity="0.8"/>
  </g>
  ${sparkles}`;
}

/**
 * 2.5D Extruded Clay Toy Block Card
 */
function drawToyCard25D({
  x,
  y,
  w,
  h,
  rx = 36,
  fill = 'url(#creamFace)',
  depthColor = '#E2D3B8',
  depthOffset = 12,
  dxDepth = 0,
  focused = false,
  focusColor = '#FFB703',
  shadow = 'shadowMd',
  children = '',
  transform = '',
  opacity = 1,
}) {
  const halo = focused
    ? `<rect x="${(x - 8).toFixed(1)}" y="${(y - 8).toFixed(1)}" width="${(w + 16).toFixed(1)}" height="${(h + depthOffset + 16).toFixed(1)}" rx="${rx + 8}" fill="none" stroke="${focusColor}" stroke-width="8" opacity="0.34" filter="url(#glowGold)"/>`
    : '';
  const borderStroke = focused
    ? `stroke="${focusColor}" stroke-width="5"`
    : `stroke="${mixHex(depthColor.startsWith('#') ? depthColor : '#E2D3B8', '#FFFFFF', 0.25)}" stroke-width="2.5"`;

  return `
  <g transform="${transform}" opacity="${opacity.toFixed(3)}">
    ${halo}
    <g filter="url(#${shadow})">
      <rect x="${(x + dxDepth).toFixed(1)}" y="${(y + depthOffset).toFixed(1)}" width="${w.toFixed(1)}" height="${h.toFixed(1)}" rx="${rx}" fill="${depthColor}"/>
      <rect x="${x.toFixed(1)}" y="${y.toFixed(1)}" width="${w.toFixed(1)}" height="${h.toFixed(1)}" rx="${rx}" fill="${fill}" ${borderStroke}/>
      <rect x="${(x + 3).toFixed(1)}" y="${(y + 3).toFixed(1)}" width="${(w - 6).toFixed(1)}" height="${(h * 0.46).toFixed(1)}" rx="${Math.max(8, rx - 3)}" fill="url(#paperSheen)"/>
    </g>
    ${children}
  </g>`;
}

/**
 * Auto-sized rounded pill badge with accurate uppercase & tracking calculation
 */
function drawPillBadge({
  cx,
  cy,
  text,
  fontSize = 22,
  letterSpacing = 0,
  bg = '#FFFBF2',
  fg = '#3B2C24',
  borderColor = '#E2D3B8',
  borderWidth = 3,
  depthColor = null,
  padX = 26,
  padY = 12,
  shadow = true,
}) {
  const textW = estimateTextWidth(text, fontSize, letterSpacing);
  const w = textW + padX * 2;
  const h = fontSize + padY * 2;
  const x = cx - w / 2;
  const y = cy - h / 2;
  const rx = h / 2;
  const lsAttr = letterSpacing ? ` letter-spacing="${letterSpacing}"` : '';
  return `
  <g ${shadow ? 'filter="url(#shadowSm)"' : ''}>
    ${depthColor ? `<rect x="${x.toFixed(1)}" y="${(y + 5).toFixed(1)}" width="${w.toFixed(1)}" height="${h.toFixed(1)}" rx="${rx.toFixed(1)}" fill="${depthColor}"/>` : ''}
    <rect x="${x.toFixed(1)}" y="${y.toFixed(1)}" width="${w.toFixed(1)}" height="${h.toFixed(1)}" rx="${rx.toFixed(1)}" fill="${bg}" stroke="${borderColor}" stroke-width="${borderWidth}"/>
    <text x="${cx.toFixed(1)}" y="${(cy + fontSize * 0.35).toFixed(1)}" text-anchor="middle" font-family="${FONT_STACK}" font-weight="800" font-size="${fontSize}"${lsAttr} fill="${fg}">${esc(text)}</text>
  </g>`;
}

function measurePillWidth(text, fontSize, padX = 26, letterSpacing = 0) {
  return estimateTextWidth(text, fontSize, letterSpacing) + padX * 2;
}

function drawFloatingPedestal(cx, topY, width, accentHex) {
  const crust = mixHex(accentHex, '#5A4235', 0.35);
  const deepCrust = mixHex(crust, '#2D1E16', 0.32);
  const grass = mixHex(accentHex, '#62BA58', 0.48);
  const diskH = width * 0.16;
  return `
  <g>
    ${drawGroundShadow(cx, topY + width * 0.24, width * 0.56, width * 0.11, 0.18)}
    <ellipse cx="${cx.toFixed(1)}" cy="${(topY + diskH * 0.72).toFixed(1)}" rx="${(width * 0.39).toFixed(1)}" ry="${(diskH * 0.52).toFixed(1)}" fill="${deepCrust}"/>
    <ellipse cx="${cx.toFixed(1)}" cy="${(topY + diskH * 0.36).toFixed(1)}" rx="${(width * 0.46).toFixed(1)}" ry="${(diskH * 0.54).toFixed(1)}" fill="${crust}"/>
    <ellipse cx="${cx.toFixed(1)}" cy="${topY.toFixed(1)}" rx="${(width * 0.52).toFixed(1)}" ry="${(diskH * 0.56).toFixed(1)}" fill="${grass}"/>
    <ellipse cx="${cx.toFixed(1)}" cy="${(topY - diskH * 0.10).toFixed(1)}" rx="${(width * 0.43).toFixed(1)}" ry="${(diskH * 0.32).toFixed(1)}" fill="#FFFFFF" opacity="0.22"/>
  </g>`;
}

// ==================== Sculpted 3D Clay Characters, Islands & Stickers ====================

function drawClayBear(cx, cy, size, cheer = true, wavePhase = 0) {
  const r = size * 0.34;
  const armWave = cheer ? Math.sin(wavePhase) * 18 : 0;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, size * 0.46, size * 0.38, size * 0.09, 0.18)}
    ${drawClaySphere(0, size * 0.22, size * 0.26, '#C68B59')}
    <ellipse cx="0" cy="${(size * 0.24).toFixed(1)}" rx="${(size * 0.16).toFixed(1)}" ry="${(size * 0.15).toFixed(1)}" fill="#FFE8CC"/>
    <g transform="rotate(${(-28 + armWave).toFixed(1)} ${(-size * 0.20).toFixed(1)} ${(size * 0.12).toFixed(1)})">
      <rect x="${(-size * 0.38).toFixed(1)}" y="${(size * 0.05).toFixed(1)}" width="${(size * 0.20).toFixed(1)}" height="${(size * 0.12).toFixed(1)}" rx="${(size * 0.06).toFixed(1)}" fill="#B87B48"/>
    </g>
    <g transform="rotate(${(28 - armWave).toFixed(1)} ${(size * 0.20).toFixed(1)} ${(size * 0.12).toFixed(1)})">
      <rect x="${(size * 0.18).toFixed(1)}" y="${(size * 0.05).toFixed(1)}" width="${(size * 0.20).toFixed(1)}" height="${(size * 0.12).toFixed(1)}" rx="${(size * 0.06).toFixed(1)}" fill="#B87B48"/>
    </g>
    ${drawClaySphere(-r * 0.72, -r * 0.85, r * 0.36, '#B87B48')}
    <circle cx="${(-r * 0.72).toFixed(1)}" cy="${(-r * 0.85).toFixed(1)}" r="${(r * 0.18).toFixed(1)}" fill="#FFD6BA"/>
    ${drawClaySphere(r * 0.72, -r * 0.85, r * 0.36, '#B87B48')}
    <circle cx="${(r * 0.72).toFixed(1)}" cy="${(-r * 0.85).toFixed(1)}" r="${(r * 0.18).toFixed(1)}" fill="#FFD6BA"/>
    ${drawClaySphere(0, -size * 0.08, r, '#CE925E')}
    <ellipse cx="0" cy="${(-size * 0.01).toFixed(1)}" rx="${(r * 0.42).toFixed(1)}" ry="${(r * 0.31).toFixed(1)}" fill="#FFF0DB"/>
    <ellipse cx="0" cy="${(-size * 0.06).toFixed(1)}" rx="${(r * 0.16).toFixed(1)}" ry="${(r * 0.11).toFixed(1)}" fill="#4A3228"/>
    <circle cx="${(-r * 0.36).toFixed(1)}" cy="${(-size * 0.14).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
    <circle cx="${(r * 0.36).toFixed(1)}" cy="${(-size * 0.14).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
    <circle cx="${(-r * 0.39).toFixed(1)}" cy="${(-size * 0.17).toFixed(1)}" r="${(r * 0.042).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(r * 0.33).toFixed(1)}" cy="${(-size * 0.17).toFixed(1)}" r="${(r * 0.042).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(-r * 0.56).toFixed(1)}" cy="${(-size * 0.03).toFixed(1)}" r="${(r * 0.15).toFixed(1)}" fill="#FF8FA3" opacity="0.65"/>
    <circle cx="${(r * 0.56).toFixed(1)}" cy="${(-size * 0.03).toFixed(1)}" r="${(r * 0.15).toFixed(1)}" fill="#FF8FA3" opacity="0.65"/>
    <path d="M ${(-r * 0.18).toFixed(1)} ${(size * 0.01).toFixed(1)} Q 0 ${(size * 0.10).toFixed(1)} ${(r * 0.18).toFixed(1)} ${(size * 0.01).toFixed(1)}" fill="none" stroke="#4A3228" stroke-width="3.2" stroke-linecap="round"/>
  </g>`;
}

function drawClayBunny(cx, cy, size, earWiggle = 0) {
  const r = size * 0.28;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    <g transform="rotate(${(-11 + earWiggle).toFixed(1)} ${(-r * 0.42).toFixed(1)} ${(-r * 0.7).toFixed(1)})">
      <ellipse cx="${(-r * 0.44).toFixed(1)}" cy="${(-r * 1.45).toFixed(1)}" rx="${(r * 0.27).toFixed(1)}" ry="${(r * 0.74).toFixed(1)}" fill="#FFFCF7" stroke="#E5D6C5" stroke-width="2.5"/>
      <ellipse cx="${(-r * 0.44).toFixed(1)}" cy="${(-r * 1.42).toFixed(1)}" rx="${(r * 0.14).toFixed(1)}" ry="${(r * 0.48).toFixed(1)}" fill="#FF9EBB"/>
    </g>
    <g transform="rotate(${(11 - earWiggle).toFixed(1)} ${(r * 0.42).toFixed(1)} ${(-r * 0.7).toFixed(1)})">
      <ellipse cx="${(r * 0.44).toFixed(1)}" cy="${(-r * 1.45).toFixed(1)}" rx="${(r * 0.27).toFixed(1)}" ry="${(r * 0.74).toFixed(1)}" fill="#FFFCF7" stroke="#E5D6C5" stroke-width="2.5"/>
      <ellipse cx="${(r * 0.44).toFixed(1)}" cy="${(-r * 1.42).toFixed(1)}" rx="${(r * 0.14).toFixed(1)}" ry="${(r * 0.48).toFixed(1)}" fill="#FF9EBB"/>
    </g>
    ${drawClaySphere(0, 0, r, '#FFFDF9')}
    <circle cx="${(-r * 0.35).toFixed(1)}" cy="${(-r * 0.10).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
    <circle cx="${(r * 0.35).toFixed(1)}" cy="${(-r * 0.10).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
    <circle cx="${(-r * 0.38).toFixed(1)}" cy="${(-r * 0.14).toFixed(1)}" r="${(r * 0.042).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(r * 0.32).toFixed(1)}" cy="${(-r * 0.14).toFixed(1)}" r="${(r * 0.042).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="0" cy="${(r * 0.05).toFixed(1)}" r="${(r * 0.12).toFixed(1)}" fill="#FF7597"/>
    <circle cx="${(-r * 0.56).toFixed(1)}" cy="${(r * 0.10).toFixed(1)}" r="${(r * 0.16).toFixed(1)}" fill="#FF9EBB" opacity="0.65"/>
    <circle cx="${(r * 0.56).toFixed(1)}" cy="${(r * 0.10).toFixed(1)}" r="${(r * 0.16).toFixed(1)}" fill="#FF9EBB" opacity="0.65"/>
    ${drawClaySphere(-size * 0.24, size * 0.28, size * 0.19, '#40916C')}
    ${drawClaySphere(size * 0.24, size * 0.28, size * 0.19, '#40916C')}
    ${drawClaySphere(0, size * 0.26, size * 0.23, '#52B788')}
    <circle cx="${(-size * 0.18).toFixed(1)}" cy="${(size * 0.30).toFixed(1)}" r="${(size * 0.04).toFixed(1)}" fill="#FFC300"/>
    <circle cx="${(size * 0.20).toFixed(1)}" cy="${(size * 0.27).toFixed(1)}" r="${(size * 0.04).toFixed(1)}" fill="#FFB3C6"/>
  </g>`;
}

/**
 * 3D Clay Safari Lion Ranger (Animal Island / SAFARI_LION Sticker)
 */
function drawClayLion(cx, cy, size) {
  const r = size * 0.30;
  let mane = '';
  for (let i = 0; i < 10; i++) {
    const a = (i * Math.PI * 2) / 10;
    mane += drawClaySphere(Math.cos(a) * r * 0.92, Math.sin(a) * r * 0.88, r * 0.44, i % 2 === 0 ? '#D97828' : '#E8892E');
  }
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, size * 0.46, size * 0.40, size * 0.09, 0.17)}
    ${mane}
    ${drawClaySphere(-r * 0.68, -r * 0.72, r * 0.32, '#F5B041')}
    <circle cx="${(-r * 0.68).toFixed(1)}" cy="${(-r * 0.72).toFixed(1)}" r="${(r * 0.15).toFixed(1)}" fill="#FFD6A5"/>
    ${drawClaySphere(r * 0.68, -r * 0.72, r * 0.32, '#F5B041')}
    <circle cx="${(r * 0.68).toFixed(1)}" cy="${(-r * 0.72).toFixed(1)}" r="${(r * 0.15).toFixed(1)}" fill="#FFD6A5"/>
    ${drawClaySphere(0, 0, r * 0.90, '#F7BC52')}
    <ellipse cx="0" cy="${(r * 0.22).toFixed(1)}" rx="${(r * 0.44).toFixed(1)}" ry="${(r * 0.30).toFixed(1)}" fill="#FFF4DC"/>
    <polygon points="0,${(r * 0.18).toFixed(1)} ${(-r * 0.17).toFixed(1)},${(r * 0.03).toFixed(1)} ${(r * 0.17).toFixed(1)},${(r * 0.03).toFixed(1)}" fill="#6E3B26"/>
    <circle cx="${(-r * 0.34).toFixed(1)}" cy="${(-r * 0.16).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
    <circle cx="${(r * 0.34).toFixed(1)}" cy="${(-r * 0.16).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
    <circle cx="${(-r * 0.37).toFixed(1)}" cy="${(-r * 0.20).toFixed(1)}" r="${(r * 0.042).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(r * 0.31).toFixed(1)}" cy="${(-r * 0.20).toFixed(1)}" r="${(r * 0.042).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(-r * 0.54).toFixed(1)}" cy="${(r * 0.06).toFixed(1)}" r="${(r * 0.14).toFixed(1)}" fill="#FF8FA3" opacity="0.62"/>
    <circle cx="${(r * 0.54).toFixed(1)}" cy="${(r * 0.06).toFixed(1)}" r="${(r * 0.14).toFixed(1)}" fill="#FF8FA3" opacity="0.62"/>
    <path d="M ${(-r * 0.20).toFixed(1)} ${(r * 0.26).toFixed(1)} Q 0 ${(r * 0.38).toFixed(1)} ${(r * 0.20).toFixed(1)} ${(r * 0.26).toFixed(1)}" fill="none" stroke="#5A3525" stroke-width="2.6" stroke-linecap="round"/>
  </g>`;
}

/**
 * 3D Clay Rescue Firetruck (Vehicle Island / RESCUE_FIRETRUCK Sticker)
 */
function drawClayFiretruck(cx, cy, size) {
  const w = size * 0.86;
  const h = size * 0.50;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, h * 0.68, w * 0.56, h * 0.15, 0.18)}
    <!-- White Roof Rescue Ladder -->
    <rect x="${(-w * 0.44).toFixed(1)}" y="${(-h * 0.54).toFixed(1)}" width="${(w * 0.66).toFixed(1)}" height="${(h * 0.16).toFixed(1)}" rx="5" fill="#FFFDF7" stroke="#D5C8B8" stroke-width="2.2"/>
    <line x1="${(-w * 0.30).toFixed(1)}" y1="${(-h * 0.54).toFixed(1)}" x2="${(-w * 0.30).toFixed(1)}" y2="${(-h * 0.38).toFixed(1)}" stroke="#C0B2A0" stroke-width="2.5"/>
    <line x1="${(-w * 0.12).toFixed(1)}" y1="${(-h * 0.54).toFixed(1)}" x2="${(-w * 0.12).toFixed(1)}" y2="${(-h * 0.38).toFixed(1)}" stroke="#C0B2A0" stroke-width="2.5"/>
    <line x1="${(w * 0.06).toFixed(1)}" y1="${(-h * 0.54).toFixed(1)}" x2="${(w * 0.06).toFixed(1)}" y2="${(-h * 0.38).toFixed(1)}" stroke="#C0B2A0" stroke-width="2.5"/>
    <!-- Flashing Siren Beacon -->
    <rect x="${(w * 0.22).toFixed(1)}" y="${(-h * 0.58).toFixed(1)}" width="${(w * 0.14).toFixed(1)}" height="${(h * 0.18).toFixed(1)}" rx="6" fill="#38B6E8" stroke="#FFFFFF" stroke-width="2"/>
    <!-- 3D Extruded Crimson Truck Body -->
    <rect x="${(-w * 0.48).toFixed(1)}" y="${(-h * 0.36).toFixed(1)}" width="${(w * 0.96).toFixed(1)}" height="${(h * 0.78).toFixed(1)}" rx="16" fill="#E84C3D" stroke="#B52B1E" stroke-width="3.5"/>
    <rect x="${(-w * 0.44).toFixed(1)}" y="${(-h * 0.31).toFixed(1)}" width="${(w * 0.88).toFixed(1)}" height="${(h * 0.20).toFixed(1)}" rx="8" fill="#FFFFFF" opacity="0.24"/>
    <!-- Gold Safety Stripe & Cabin Windshield -->
    <rect x="${(-w * 0.46).toFixed(1)}" y="${(h * 0.06).toFixed(1)}" width="${(w * 0.92).toFixed(1)}" height="${(h * 0.13).toFixed(1)}" rx="4" fill="#FFD166"/>
    <rect x="${(w * 0.12).toFixed(1)}" y="${(-h * 0.24).toFixed(1)}" width="${(w * 0.30).toFixed(1)}" height="${(h * 0.30).toFixed(1)}" rx="9" fill="#CDEEFF" stroke="#FFFFFF" stroke-width="2.5"/>
    <!-- Headlight & Wheels -->
    <circle cx="${(w * 0.45).toFixed(1)}" cy="${(h * 0.20).toFixed(1)}" r="${(h * 0.09).toFixed(1)}" fill="#FFF3B0"/>
    ${drawClaySphere(-w * 0.26, h * 0.44, h * 0.24, '#363945')}
    <circle cx="${(-w * 0.26).toFixed(1)}" cy="${(h * 0.44).toFixed(1)}" r="${(h * 0.10).toFixed(1)}" fill="#FFD166"/>
    ${drawClaySphere(w * 0.24, h * 0.44, h * 0.24, '#363945')}
    <circle cx="${(w * 0.24).toFixed(1)}" cy="${(h * 0.44).toFixed(1)}" r="${(h * 0.10).toFixed(1)}" fill="#FFD166"/>
  </g>`;
}

/**
 * 3D Clay Friendly Brachiosaurus Dino (Dino Island / DINO_EXPLORER Sticker)
 */
function drawClayDino(cx, cy, size) {
  const s = size;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, s * 0.45, s * 0.42, s * 0.09, 0.17)}
    <!-- Cute Curved Tail & Stubby Legs -->
    <path d="M ${(-s * 0.24).toFixed(1)} ${(s * 0.18).toFixed(1)} Q ${(-s * 0.46).toFixed(1)} ${(s * 0.14).toFixed(1)} ${(-s * 0.42).toFixed(1)} ${(-s * 0.02).toFixed(1)}" fill="none" stroke="#48A85A" stroke-width="${(s * 0.13).toFixed(1)}" stroke-linecap="round"/>
    <rect x="${(-s * 0.22).toFixed(1)}" y="${(s * 0.22).toFixed(1)}" width="${(s * 0.14).toFixed(1)}" height="${(s * 0.22).toFixed(1)}" rx="7" fill="#3B944C"/>
    <rect x="${(s * 0.04).toFixed(1)}" y="${(s * 0.22).toFixed(1)}" width="${(s * 0.14).toFixed(1)}" height="${(s * 0.22).toFixed(1)}" rx="7" fill="#3B944C"/>
    <!-- Plump Dino Body & Dorsal Spots -->
    ${drawClaySphere(-s * 0.06, s * 0.14, s * 0.25, '#59C169')}
    <ellipse cx="${(-s * 0.03).toFixed(1)}" cy="${(s * 0.20).toFixed(1)}" rx="${(s * 0.15).toFixed(1)}" ry="${(s * 0.11).toFixed(1)}" fill="#DFF7C8"/>
    <circle cx="${(-s * 0.15).toFixed(1)}" cy="${(s * 0.04).toFixed(1)}" r="${(s * 0.045).toFixed(1)}" fill="#2F7D3E" opacity="0.65"/>
    <circle cx="${(-s * 0.04).toFixed(1)}" cy="${(s * 0.01).toFixed(1)}" r="${(s * 0.038).toFixed(1)}" fill="#2F7D3E" opacity="0.65"/>
    <!-- Long Neck & Cute Rounded Head -->
    <path d="M ${(s * 0.08).toFixed(1)} ${(s * 0.08).toFixed(1)} Q ${(s * 0.18).toFixed(1)} ${(-s * 0.12).toFixed(1)} ${(s * 0.18).toFixed(1)} ${(-s * 0.26).toFixed(1)}" fill="none" stroke="#59C169" stroke-width="${(s * 0.17).toFixed(1)}" stroke-linecap="round"/>
    ${drawClaySphere(s * 0.22, -s * 0.28, s * 0.18, '#65CC75')}
    <circle cx="${(s * 0.26).toFixed(1)}" cy="${(-s * 0.31).toFixed(1)}" r="${(s * 0.042).toFixed(1)}" fill="#2A211B"/>
    <circle cx="${(s * 0.25).toFixed(1)}" cy="${(-s * 0.325).toFixed(1)}" r="${(s * 0.016).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(s * 0.21).toFixed(1)}" cy="${(-s * 0.24).toFixed(1)}" r="${(s * 0.042).toFixed(1)}" fill="#FF8FA3" opacity="0.68"/>
    <path d="M ${(s * 0.24).toFixed(1)} ${(-s * 0.22).toFixed(1)} Q ${(s * 0.31).toFixed(1)} ${(-s * 0.18).toFixed(1)} ${(s * 0.35).toFixed(1)} ${(-s * 0.23).toFixed(1)}" fill="none" stroke="#2D5A36" stroke-width="2.4" stroke-linecap="round"/>
  </g>`;
}

/**
 * Cracking Spotted Dino Egg Reveal (Dino World 3-Act Theater Showcase)
 */
function drawHatchingDinoEgg(cx, cy, size, hatchP = 1) {
  const s = size;
  const p = clamp(hatchP, 0, 1);
  const capLift = s * 0.24 * p;
  const capRot = -16 * p;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, s * 0.44, s * 0.38, s * 0.09, 0.18)}
    <!-- Peeking Baby Dino Head inside Egg -->
    ${
      p > 0.08
        ? `<g transform="translate(0, ${(s * (0.08 - 0.16 * p)).toFixed(1)}) scale(${(0.75 + 0.25 * p).toFixed(3)})">
             ${drawClaySphere(0, -s * 0.05, s * 0.22, '#5CC46C')}
             <circle cx="${(-s * 0.08).toFixed(1)}" cy="${(-s * 0.08).toFixed(1)}" r="${(s * 0.036).toFixed(1)}" fill="#2A211B"/>
             <circle cx="${(s * 0.08).toFixed(1)}" cy="${(-s * 0.08).toFixed(1)}" r="${(s * 0.036).toFixed(1)}" fill="#2A211B"/>
             <circle cx="${(-s * 0.09).toFixed(1)}" cy="${(-s * 0.095).toFixed(1)}" r="${(s * 0.014).toFixed(1)}" fill="#FFFFFF"/>
             <circle cx="${(s * 0.07).toFixed(1)}" cy="${(-s * 0.095).toFixed(1)}" r="${(s * 0.014).toFixed(1)}" fill="#FFFFFF"/>
             <circle cx="${(-s * 0.13).toFixed(1)}" cy="${(-s * 0.02).toFixed(1)}" r="${(s * 0.04).toFixed(1)}" fill="#FF8FA3" opacity="0.65"/>
             <circle cx="${(s * 0.13).toFixed(1)}" cy="${(-s * 0.02).toFixed(1)}" r="${(s * 0.04).toFixed(1)}" fill="#FF8FA3" opacity="0.65"/>
           </g>`
        : ''
    }
    <!-- Bottom Zigzag Spotted Eggshell -->
    <path d="M ${(-s * 0.30).toFixed(1)} ${(s * 0.02).toFixed(1)} L ${(-s * 0.18).toFixed(1)} ${(s * 0.11).toFixed(1)} L ${(-s * 0.06).toFixed(1)} ${(s * 0.01).toFixed(1)} L ${(s * 0.06).toFixed(1)} ${(s * 0.11).toFixed(1)} L ${(s * 0.18).toFixed(1)} ${(s * 0.01).toFixed(1)} L ${(s * 0.30).toFixed(1)} ${(s * 0.04).toFixed(1)} A ${(s * 0.31).toFixed(1)} ${(s * 0.36).toFixed(1)} 0 0 1 ${(-s * 0.30).toFixed(1)} ${(s * 0.02).toFixed(1)} Z"
      fill="#FFF9EB" stroke="#DFC9A6" stroke-width="3" stroke-linejoin="round"/>
    <circle cx="${(-s * 0.12).toFixed(1)}" cy="${(s * 0.22).toFixed(1)}" r="${(s * 0.06).toFixed(1)}" fill="#FF8C42" opacity="0.78"/>
    <circle cx="${(s * 0.13).toFixed(1)}" cy="${(s * 0.25).toFixed(1)}" r="${(s * 0.05).toFixed(1)}" fill="#52B788" opacity="0.78"/>
    <!-- Top Cracking Eggshell Cap -->
    <g transform="translate(0, ${(-capLift).toFixed(1)}) rotate(${capRot.toFixed(1)})">
      <path d="M ${(-s * 0.28).toFixed(1)} ${(s * 0.00).toFixed(1)} A ${(s * 0.29).toFixed(1)} ${(s * 0.34).toFixed(1)} 0 0 1 ${(s * 0.28).toFixed(1)} ${(s * 0.00).toFixed(1)} L ${(s * 0.16).toFixed(1)} ${(-s * 0.06).toFixed(1)} L ${(s * 0.05).toFixed(1)} ${(s * 0.03).toFixed(1)} L ${(-s * 0.07).toFixed(1)} ${(-s * 0.06).toFixed(1)} L ${(-s * 0.18).toFixed(1)} ${(s * 0.03).toFixed(1)} Z"
        fill="#FFFBF0" stroke="#DFC9A6" stroke-width="3" stroke-linejoin="round"/>
      <circle cx="${(-s * 0.06).toFixed(1)}" cy="${(-s * 0.18).toFixed(1)}" r="${(s * 0.05).toFixed(1)}" fill="#52B788" opacity="0.78"/>
      <circle cx="${(s * 0.10).toFixed(1)}" cy="${(-s * 0.14).toFixed(1)}" r="${(s * 0.04).toFixed(1)}" fill="#FF8C42" opacity="0.78"/>
    </g>
  </g>`;
}

/**
 * 3D Clay Garden Veggies & Fruits Duo (Garden Island / VEGGIE_GARDENER Sticker)
 */
function drawClayGarden(cx, cy, size) {
  const s = size;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, s * 0.42, s * 0.44, s * 0.09, 0.17)}
    <!-- Crunchy 3D Clay Carrot tilted right -->
    <g transform="translate(${(s * 0.14).toFixed(1)}, ${(s * 0.02).toFixed(1)}) rotate(22)">
      <ellipse cx="-6" cy="${(-s * 0.34).toFixed(1)}" rx="6" ry="13" transform="rotate(-18 -6 ${(-s * 0.34).toFixed(1)})" fill="#46B868"/>
      <ellipse cx="6" cy="${(-s * 0.34).toFixed(1)}" rx="6" ry="13" transform="rotate(18 6 ${(-s * 0.34).toFixed(1)})" fill="#57C978"/>
      <path d="M ${(-s * 0.15).toFixed(1)} ${(-s * 0.24).toFixed(1)} Q 0 ${(-s * 0.28).toFixed(1)} ${(s * 0.15).toFixed(1)} ${(-s * 0.24).toFixed(1)} L ${(s * 0.03).toFixed(1)} ${(s * 0.30).toFixed(1)} Q 0 ${(s * 0.36).toFixed(1)} ${(-s * 0.03).toFixed(1)} ${(s * 0.30).toFixed(1)} Z" fill="#FF8533" stroke="#D45B12" stroke-width="2.5"/>
      <line x1="${(-s * 0.07).toFixed(1)}" y1="${(-s * 0.09).toFixed(1)}" x2="${(s * 0.05).toFixed(1)}" y2="${(-s * 0.09).toFixed(1)}" stroke="#D45B12" stroke-width="2.2" stroke-linecap="round"/>
      <line x1="${(-s * 0.05).toFixed(1)}" y1="${(s * 0.05).toFixed(1)}" x2="${(s * 0.04).toFixed(1)}" y2="${(s * 0.05).toFixed(1)}" stroke="#D45B12" stroke-width="2.2" stroke-linecap="round"/>
    </g>
    <!-- Glossy Plump Red Tomato in Front Left -->
    <g transform="translate(${(-s * 0.12).toFixed(1)}, ${(s * 0.10).toFixed(1)})">
      ${drawClaySphere(0, 0, s * 0.25, '#EF4B4B')}
      <path d="M 0 ${(-s * 0.26).toFixed(1)} L -9 ${(-s * 0.17).toFixed(1)} M 0 ${(-s * 0.26).toFixed(1)} L 9 ${(-s * 0.17).toFixed(1)} M 0 ${(-s * 0.26).toFixed(1)} L 0 ${(-s * 0.14).toFixed(1)}" stroke="#3FA35D" stroke-width="4" stroke-linecap="round"/>
    </g>
  </g>`;
}

/**
 * 3D Clay Rainbow, Golden Sun & Fluffy Cloud (Weather Island / WEATHER_WIZARD Sticker)
 */
function drawClayWeather(cx, cy, size) {
  const r = size * 0.38;
  const bands = [
    { rad: r, col: '#FF6B6B' },
    { rad: r * 0.82, col: '#FFB703' },
    { rad: r * 0.64, col: '#52B788' },
    { rad: r * 0.46, col: '#38B6E8' },
  ];
  const arcs = bands
    .map(
      (b) =>
        `<path d="M ${(-b.rad).toFixed(1)} ${(size * 0.16).toFixed(1)} A ${b.rad.toFixed(1)} ${b.rad.toFixed(1)} 0 0 1 ${b.rad.toFixed(1)} ${(size * 0.16).toFixed(1)}" fill="none" stroke="${b.col}" stroke-width="${(size * 0.072).toFixed(1)}" stroke-linecap="round"/>`
    )
    .join('');
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, size * 0.40, size * 0.44, size * 0.08, 0.16)}
    ${drawClaySphere(-size * 0.24, -size * 0.18, size * 0.18, '#FFD166')}
    ${arcs}
    <!-- Fluffy 3D Clay Cloud Caps at Both Rainbow Ends -->
    ${drawClaySphere(-r * 0.85, size * 0.18, size * 0.14, '#FFFFFF')}
    ${drawClaySphere(-r * 0.60, size * 0.20, size * 0.12, '#F4FAFF')}
    ${drawClaySphere(r * 0.82, size * 0.18, size * 0.15, '#FFFFFF')}
    ${drawClaySphere(r * 0.56, size * 0.20, size * 0.12, '#F4FAFF')}
  </g>`;
}

/**
 * 3D Clay Space Rocket (External 10th Space Island & Vehicle Capstone Prop)
 */
function drawClayRocket(cx, cy, size) {
  const s = size;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) rotate(18)">
    <!-- Flame Plume -->
    <path d="M ${(-s * 0.11).toFixed(1)} ${(s * 0.26).toFixed(1)} Q 0 ${(s * 0.50).toFixed(1)} ${(s * 0.11).toFixed(1)} ${(s * 0.26).toFixed(1)} Z" fill="#FFB703"/>
    <path d="M ${(-s * 0.06).toFixed(1)} ${(s * 0.26).toFixed(1)} Q 0 ${(s * 0.41).toFixed(1)} ${(s * 0.06).toFixed(1)} ${(s * 0.26).toFixed(1)} Z" fill="#FFF3B0"/>
    <!-- Side Fins -->
    <polygon points="${(-s * 0.18).toFixed(1)},${(s * 0.08).toFixed(1)} ${(-s * 0.32).toFixed(1)},${(s * 0.28).toFixed(1)} ${(-s * 0.14).toFixed(1)},${(s * 0.24).toFixed(1)}" fill="#EF5B5B"/>
    <polygon points="${(s * 0.18).toFixed(1)},${(s * 0.08).toFixed(1)} ${(s * 0.32).toFixed(1)},${(s * 0.28).toFixed(1)} ${(s * 0.14).toFixed(1)},${(s * 0.24).toFixed(1)}" fill="#EF5B5B"/>
    <!-- Fuselage & Nose Cone -->
    <ellipse cx="0" cy="0" rx="${(s * 0.20).toFixed(1)}" ry="${(s * 0.32).toFixed(1)}" fill="#FFFDF9" stroke="#DCE6F2" stroke-width="2.5"/>
    <path d="M ${(-s * 0.15).toFixed(1)} ${(-s * 0.18).toFixed(1)} Q 0 ${(-s * 0.44).toFixed(1)} ${(s * 0.15).toFixed(1)} ${(-s * 0.18).toFixed(1)} Z" fill="#EF5B5B"/>
    <circle cx="0" cy="${(-s * 0.02).toFixed(1)}" r="${(s * 0.095).toFixed(1)}" fill="#38B6E8" stroke="#FFB703" stroke-width="3"/>
    <circle cx="${(-s * 0.03).toFixed(1)}" cy="${(-s * 0.05).toFixed(1)}" r="${(s * 0.03).toFixed(1)}" fill="#FFFFFF" opacity="0.75"/>
  </g>`;
}

function drawClayApple(cx, cy, r) {
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, r * 1.06, r * 0.86, r * 0.20, 0.18)}
    <path d="M 0 ${(-r * 0.78).toFixed(1)} Q ${(r * 0.06).toFixed(1)} ${(-r * 1.12).toFixed(1)} ${(r * 0.14).toFixed(1)} ${(-r * 1.25).toFixed(1)}" fill="none" stroke="#7D4F2B" stroke-width="${Math.max(4.5, r * 0.14).toFixed(1)}" stroke-linecap="round"/>
    <ellipse cx="${(r * 0.38).toFixed(1)}" cy="${(-r * 1.06).toFixed(1)}" rx="${(r * 0.34).toFixed(1)}" ry="${(r * 0.17).toFixed(1)}" transform="rotate(-22 ${(r * 0.38).toFixed(1)} ${(-r * 1.06).toFixed(1)})" fill="#57C478"/>
    ${drawClaySphere(0, 0, r, '#EF5252')}
    <ellipse cx="0" cy="${(-r * 0.74).toFixed(1)}" rx="${(r * 0.22).toFixed(1)}" ry="${(r * 0.08).toFixed(1)}" fill="#B83232" opacity="0.45"/>
  </g>`;
}

function drawClayPear(cx, cy, r) {
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, r * 1.08, r * 0.82, r * 0.19, 0.17)}
    <path d="M 0 ${(-r * 0.92).toFixed(1)} Q ${(-r * 0.06).toFixed(1)} ${(-r * 1.22).toFixed(1)} ${(-r * 0.14).toFixed(1)} ${(-r * 1.32).toFixed(1)}" fill="none" stroke="#7D4F2B" stroke-width="${Math.max(4, r * 0.13).toFixed(1)}" stroke-linecap="round"/>
    <ellipse cx="${(r * 0.26).toFixed(1)}" cy="${(-r * 1.14).toFixed(1)}" rx="${(r * 0.30).toFixed(1)}" ry="${(r * 0.15).toFixed(1)}" transform="rotate(-16 ${(r * 0.26).toFixed(1)} ${(-r * 1.14).toFixed(1)})" fill="#4BB56B"/>
    ${drawClaySphere(0, r * 0.20, r * 0.86, '#76C452')}
    ${drawClaySphere(0, -r * 0.42, r * 0.56, '#84CE5E')}
  </g>`;
}

function drawClayBlueberries(cx, cy, r) {
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, r * 1.06, r * 0.92, r * 0.20, 0.17)}
    <ellipse cx="${(-r * 0.22).toFixed(1)}" cy="${(-r * 0.88).toFixed(1)}" rx="${(r * 0.38).toFixed(1)}" ry="${(r * 0.18).toFixed(1)}" transform="rotate(-26 ${(-r * 0.22).toFixed(1)} ${(-r * 0.88).toFixed(1)})" fill="#4EB870"/>
    <ellipse cx="${(r * 0.24).toFixed(1)}" cy="${(-r * 0.88).toFixed(1)}" rx="${(r * 0.38).toFixed(1)}" ry="${(r * 0.18).toFixed(1)}" transform="rotate(24 ${(r * 0.24).toFixed(1)} ${(-r * 0.88).toFixed(1)})" fill="#5CC97D"/>
    ${drawClaySphere(-r * 0.46, r * 0.16, r * 0.56, '#2F8AD0')}
    ${drawClaySphere(r * 0.46, r * 0.18, r * 0.54, '#3695DC')}
    ${drawClaySphere(0, -r * 0.22, r * 0.60, '#44A6EC')}
    <circle cx="${(-r * 0.48).toFixed(1)}" cy="${(r * 0.32).toFixed(1)}" r="${(r * 0.09).toFixed(1)}" fill="#1B4F7A" opacity="0.55"/>
    <circle cx="${(r * 0.48).toFixed(1)}" cy="${(r * 0.34).toFixed(1)}" r="${(r * 0.09).toFixed(1)}" fill="#1B4F7A" opacity="0.55"/>
    <circle cx="0" cy="${(-r * 0.06).toFixed(1)}" r="${(r * 0.10).toFixed(1)}" fill="#1B4F7A" opacity="0.55"/>
  </g>`;
}

function drawClaySheep(cx, cy, size) {
  const r = size * 0.30;
  let puffs = '';
  for (let i = 0; i < 7; i++) {
    const a = (i * Math.PI * 2) / 7;
    puffs += drawClaySphere(Math.cos(a) * r * 0.68, Math.sin(a) * r * 0.58, r * 0.52, '#FFFDF7');
  }
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, size * 0.44, size * 0.38, size * 0.09, 0.16)}
    <rect x="${(-r * 0.45).toFixed(1)}" y="${(r * 0.65).toFixed(1)}" width="${(r * 0.22).toFixed(1)}" height="${(r * 0.55).toFixed(1)}" rx="6" fill="#5A4235"/>
    <rect x="${(r * 0.23).toFixed(1)}" y="${(r * 0.65).toFixed(1)}" width="${(r * 0.22).toFixed(1)}" height="${(r * 0.55).toFixed(1)}" rx="6" fill="#5A4235"/>
    ${puffs}
    ${drawClaySphere(0, 0, r * 0.64, '#5A4235')}
    ${drawClaySphere(0, -r * 0.55, r * 0.34, '#FFFDF7')}
    <circle cx="${(-r * 0.22).toFixed(1)}" cy="${(-r * 0.05).toFixed(1)}" r="${(r * 0.09).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(r * 0.22).toFixed(1)}" cy="${(-r * 0.05).toFixed(1)}" r="${(r * 0.09).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(-r * 0.22).toFixed(1)}" cy="${(-r * 0.05).toFixed(1)}" r="${(r * 0.05).toFixed(1)}" fill="#231610"/>
    <circle cx="${(r * 0.22).toFixed(1)}" cy="${(-r * 0.05).toFixed(1)}" r="${(r * 0.05).toFixed(1)}" fill="#231610"/>
  </g>`;
}

function drawClayDrum(cx, cy, size) {
  const w = size * 0.68;
  const h = size * 0.50;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, h * 0.72, w * 0.58, h * 0.16, 0.17)}
    <rect x="${(-w / 2).toFixed(1)}" y="${(-h * 0.25).toFixed(1)}" width="${w.toFixed(1)}" height="${h.toFixed(1)}" rx="14" fill="#EF5B5B" stroke="#FFC300" stroke-width="4.5"/>
    <path d="M ${(-w * 0.42).toFixed(1)} ${(-h * 0.22).toFixed(1)} L ${(-w * 0.18).toFixed(1)} ${(h * 0.72).toFixed(1)} L ${(w * 0.08).toFixed(1)} ${(-h * 0.22).toFixed(1)} L ${(w * 0.34).toFixed(1)} ${(h * 0.72).toFixed(1)}" fill="none" stroke="#FFC300" stroke-width="4" stroke-linejoin="round"/>
    <ellipse cx="0" cy="${(-h * 0.25).toFixed(1)}" rx="${(w * 0.51).toFixed(1)}" ry="${(h * 0.24).toFixed(1)}" fill="#FFF6E0" stroke="#E09600" stroke-width="4"/>
    <line x1="${(-w * 0.48).toFixed(1)}" y1="${(-h * 0.72).toFixed(1)}" x2="${(-w * 0.06).toFixed(1)}" y2="${(-h * 0.28).toFixed(1)}" stroke="#B56E3B" stroke-width="5.5" stroke-linecap="round"/>
    ${drawClaySphere(-w * 0.05, -h * 0.27, size * 0.07, '#FFC300')}
    <line x1="${(w * 0.48).toFixed(1)}" y1="${(-h * 0.72).toFixed(1)}" x2="${(w * 0.08).toFixed(1)}" y2="${(-h * 0.28).toFixed(1)}" stroke="#B56E3B" stroke-width="5.5" stroke-linecap="round"/>
    ${drawClaySphere(w * 0.07, -h * 0.27, size * 0.07, '#FFC300')}
  </g>`;
}

function drawRainbowBasket(cx, cy, size) {
  const w = size * 0.76;
  const h = size * 0.46;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    ${drawGroundShadow(0, h * 0.72, w * 0.56, h * 0.16, 0.17)}
    <path d="M ${(-w * 0.38).toFixed(1)} ${(-h * 0.12).toFixed(1)} A ${(w * 0.38).toFixed(1)} ${(h * 0.78).toFixed(1)} 0 0 1 ${(w * 0.38).toFixed(1)} ${(-h * 0.12).toFixed(1)}" fill="none" stroke="#C88E55" stroke-width="7.5"/>
    ${drawClaySphere(-w * 0.24, -h * 0.14, size * 0.15, '#EF5B5B')}
    ${drawClaySphere(0, -h * 0.23, size * 0.15, '#FFD166')}
    ${drawClaySphere(w * 0.24, -h * 0.14, size * 0.14, '#8C6FD1')}
    <path d="M ${(-w * 0.50).toFixed(1)} ${(-h * 0.06).toFixed(1)} L ${(w * 0.50).toFixed(1)} ${(-h * 0.06).toFixed(1)} L ${(w * 0.36).toFixed(1)} ${(h * 0.64).toFixed(1)} L ${(-w * 0.36).toFixed(1)} ${(h * 0.64).toFixed(1)} Z" fill="#D99B5E" stroke="#9C6434" stroke-width="3.8" stroke-linejoin="round"/>
    <rect x="${(-w * 0.54).toFixed(1)}" y="${(-h * 0.12).toFixed(1)}" width="${(w * 1.08).toFixed(1)}" height="${(h * 0.20).toFixed(1)}" rx="8" fill="#EBB47A" stroke="#9C6434" stroke-width="3.2"/>
  </g>`;
}

/**
 * Mini animal heads for 3x3 Treehouse Sudoku windows ('bear' | 'bunny' | 'frog')
 */
function drawMiniAnimalHead(type, cx, cy, r) {
  if (type === 'bear') {
    return `
    <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
      <circle cx="${(-r * 0.68).toFixed(1)}" cy="${(-r * 0.68).toFixed(1)}" r="${(r * 0.36).toFixed(1)}" fill="#B87B48"/>
      <circle cx="${(r * 0.68).toFixed(1)}" cy="${(-r * 0.68).toFixed(1)}" r="${(r * 0.36).toFixed(1)}" fill="#B87B48"/>
      ${drawClaySphere(0, 0, r * 0.92, '#CE925E')}
      <circle cx="${(-r * 0.32).toFixed(1)}" cy="${(-r * 0.12).toFixed(1)}" r="${(r * 0.12).toFixed(1)}" fill="#3B2C24"/>
      <circle cx="${(r * 0.32).toFixed(1)}" cy="${(-r * 0.12).toFixed(1)}" r="${(r * 0.12).toFixed(1)}" fill="#3B2C24"/>
      <ellipse cx="0" cy="${(r * 0.18).toFixed(1)}" rx="${(r * 0.32).toFixed(1)}" ry="${(r * 0.22).toFixed(1)}" fill="#FFF0DB"/>
      <circle cx="0" cy="${(r * 0.12).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#4A3228"/>
    </g>`;
  }
  if (type === 'bunny') {
    return `
    <g transform="translate(${cx.toFixed(1)}, ${(cy + r * 0.16).toFixed(1)})">
      <ellipse cx="${(-r * 0.38).toFixed(1)}" cy="${(-r * 0.92).toFixed(1)}" rx="${(r * 0.24).toFixed(1)}" ry="${(r * 0.56).toFixed(1)}" fill="#FFFCF7" stroke="#DFD0BE" stroke-width="1.5"/>
      <ellipse cx="${(r * 0.38).toFixed(1)}" cy="${(-r * 0.92).toFixed(1)}" rx="${(r * 0.24).toFixed(1)}" ry="${(r * 0.56).toFixed(1)}" fill="#FFFCF7" stroke="#DFD0BE" stroke-width="1.5"/>
      <ellipse cx="${(-r * 0.38).toFixed(1)}" cy="${(-r * 0.90).toFixed(1)}" rx="${(r * 0.11).toFixed(1)}" ry="${(r * 0.36).toFixed(1)}" fill="#FF9EBB"/>
      <ellipse cx="${(r * 0.38).toFixed(1)}" cy="${(-r * 0.90).toFixed(1)}" rx="${(r * 0.11).toFixed(1)}" ry="${(r * 0.36).toFixed(1)}" fill="#FF9EBB"/>
      ${drawClaySphere(0, 0, r * 0.82, '#FFFDF9')}
      <circle cx="${(-r * 0.30).toFixed(1)}" cy="${(-r * 0.08).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
      <circle cx="${(r * 0.30).toFixed(1)}" cy="${(-r * 0.08).toFixed(1)}" r="${(r * 0.11).toFixed(1)}" fill="#3B2C24"/>
      <circle cx="0" cy="${(r * 0.10).toFixed(1)}" r="${(r * 0.12).toFixed(1)}" fill="#FF7597"/>
    </g>`;
  }
  return `
  <g transform="translate(${cx.toFixed(1)}, ${(cy + r * 0.08).toFixed(1)})">
    <circle cx="${(-r * 0.48).toFixed(1)}" cy="${(-r * 0.62).toFixed(1)}" r="${(r * 0.34).toFixed(1)}" fill="#52B788"/>
    <circle cx="${(r * 0.48).toFixed(1)}" cy="${(-r * 0.62).toFixed(1)}" r="${(r * 0.34).toFixed(1)}" fill="#52B788"/>
    <circle cx="${(-r * 0.48).toFixed(1)}" cy="${(-r * 0.62).toFixed(1)}" r="${(r * 0.18).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(r * 0.48).toFixed(1)}" cy="${(-r * 0.62).toFixed(1)}" r="${(r * 0.18).toFixed(1)}" fill="#FFFFFF"/>
    <circle cx="${(-r * 0.48).toFixed(1)}" cy="${(-r * 0.62).toFixed(1)}" r="${(r * 0.10).toFixed(1)}" fill="#231610"/>
    <circle cx="${(r * 0.48).toFixed(1)}" cy="${(-r * 0.62).toFixed(1)}" r="${(r * 0.10).toFixed(1)}" fill="#231610"/>
    ${drawClaySphere(0, 0, r * 0.84, '#57C478')}
    <path d="M ${(-r * 0.32).toFixed(1)} ${(r * 0.10).toFixed(1)} Q 0 ${(r * 0.34).toFixed(1)} ${(r * 0.32).toFixed(1)} ${(r * 0.10).toFixed(1)}" fill="none" stroke="#2D5A3C" stroke-width="2.2" stroke-linecap="round"/>
  </g>`;
}

/**
 * Upgraded Tucked-in Sleeping Bear with Starry Blue Nightcap, Golden Pom-Pom & Star Quilt (EyeCareRestScreen.kt)
 */
function drawSleepingBearIllustration(cx, cy, size, zFloat = 0) {
  const s = size;
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)})">
    <!-- Cream Pillow -->
    <rect x="${(-s * 0.42).toFixed(1)}" y="${(-s * 0.28).toFixed(1)}" width="${(s * 0.84).toFixed(1)}" height="${(s * 0.42).toFixed(1)}" rx="${(s * 0.14).toFixed(1)}" fill="#FFF8E8" stroke="#E2D3B8" stroke-width="2"/>
    <!-- Bear Ears & Head -->
    <circle cx="${(-s * 0.20).toFixed(1)}" cy="${(-s * 0.20).toFixed(1)}" r="${(s * 0.11).toFixed(1)}" fill="#C68B59"/>
    <circle cx="${(-s * 0.20).toFixed(1)}" cy="${(-s * 0.20).toFixed(1)}" r="${(s * 0.055).toFixed(1)}" fill="#FFD6BA"/>
    <circle cx="${(s * 0.20).toFixed(1)}" cy="${(-s * 0.20).toFixed(1)}" r="${(s * 0.11).toFixed(1)}" fill="#C68B59"/>
    <circle cx="${(s * 0.20).toFixed(1)}" cy="${(-s * 0.20).toFixed(1)}" r="${(s * 0.055).toFixed(1)}" fill="#FFD6BA"/>
    ${drawClaySphere(0, -s * 0.03, s * 0.24, '#CE925E')}
    <!-- Cute Blue Nightcap & Golden Pom-Pom -->
    <path d="M ${(-s * 0.18).toFixed(1)} ${(-s * 0.20).toFixed(1)} Q ${(s * 0.04).toFixed(1)} ${(-s * 0.44).toFixed(1)} ${(s * 0.26).toFixed(1)} ${(-s * 0.26).toFixed(1)} Z" fill="#4D96D6" stroke="#A8D8FF" stroke-width="2"/>
    ${drawClaySphere(s * 0.27, -s * 0.26, s * 0.055, '#FFD166')}
    <!-- Closed Sleeping Eyes -->
    <path d="M ${(-s * 0.14).toFixed(1)} ${(-s * 0.05).toFixed(1)} Q ${(-s * 0.08).toFixed(1)} ${(s * 0.01).toFixed(1)} ${(-s * 0.03).toFixed(1)} ${(-s * 0.05).toFixed(1)}" fill="none" stroke="#3B2C24" stroke-width="2.8" stroke-linecap="round"/>
    <path d="M ${(s * 0.03).toFixed(1)} ${(-s * 0.05).toFixed(1)} Q ${(s * 0.08).toFixed(1)} ${(s * 0.01).toFixed(1)} ${(s * 0.14).toFixed(1)} ${(-s * 0.05).toFixed(1)}" fill="none" stroke="#3B2C24" stroke-width="2.8" stroke-linecap="round"/>
    <!-- Starry Blue Blanket -->
    <rect x="${(-s * 0.36).toFixed(1)}" y="${(s * 0.08).toFixed(1)}" width="${(s * 0.72).toFixed(1)}" height="${(s * 0.28).toFixed(1)}" rx="${(s * 0.12).toFixed(1)}" fill="#5CA9E6" stroke="#A8D8FF" stroke-width="2.5"/>
    ${drawFourPointSparkle(-s * 0.14, s * 0.22, 5.5, '#FFF3B0', 0.9)}
    ${drawFourPointSparkle(s * 0.14, s * 0.21, 5.0, '#FFF3B0', 0.9)}
    <!-- Floating Zzz -->
    <text x="${(s * 0.32).toFixed(1)}" y="${(-s * 0.24 + zFloat).toFixed(1)}" font-family="${FONT_STACK}" font-weight="900" font-size="${Math.round(s * 0.18)}" fill="#FBE79A">Zzz</text>
  </g>`;
}

/**
 * 2.5D Tactile TV Remote Controller
 */
function drawRemoteController25D({
  cx,
  cy,
  scale = 1,
  tiltDeg = -11,
  activeBtn = null,
  pressPulse = 0,
}) {
  const rw = 166;
  const rh = 340;
  const ringR = 58;
  const btnGlow = (name) => (activeBtn === name ? '#FFC300' : '#4A3A32');
  const btnTextCol = (name) => (activeBtn === name ? '#3B2C24' : '#F4ECE1');

  let ripple = '';
  if (activeBtn && pressPulse > 0.02) {
    let bx = 0;
    let by = -32;
    if (activeBtn === 'RIGHT') bx = 42;
    if (activeBtn === 'LEFT') bx = -42;
    if (activeBtn === 'UP') by = -74;
    if (activeBtn === 'DOWN') by = 10;
    const rad = lerp(18, 78, pressPulse);
    const op = (1 - pressPulse) * 0.82;
    ripple = `<circle cx="${bx}" cy="${by}" r="${rad.toFixed(1)}" fill="none" stroke="#FFC300" stroke-width="6" opacity="${op.toFixed(2)}"/>`;
  }

  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) rotate(${tiltDeg}) scale(${scale.toFixed(3)})">
    <g filter="url(#shadowLg)">
      <rect x="-77" y="-156" width="${rw}" height="${rh}" rx="54" fill="#1C1411"/>
      <rect x="-83" y="-168" width="${rw}" height="${rh}" rx="54" fill="url(#tvBezel)" stroke="#6E584D" stroke-width="3"/>
      <rect x="-73" y="-160" width="${rw - 20}" height="120" rx="44" fill="url(#paperSheen)" opacity="0.28"/>
    </g>
    <circle cx="0" cy="-142" r="5.5" fill="${activeBtn ? '#52B788' : '#776355'}"/>
    <circle cx="0" cy="-32" r="${ringR}" fill="#3A2D27" stroke="#6E584D" stroke-width="3"/>
    <circle cx="0" cy="-74" r="17" fill="${btnGlow('UP')}"/>
    <text x="0" y="-68" text-anchor="middle" font-family="${FONT_STACK}" font-size="15" font-weight="800" fill="${btnTextCol('UP')}">▲</text>
    <circle cx="0" cy="10" r="17" fill="${btnGlow('DOWN')}"/>
    <text x="0" y="16" text-anchor="middle" font-family="${FONT_STACK}" font-size="15" font-weight="800" fill="${btnTextCol('DOWN')}">▼</text>
    <circle cx="-42" cy="-32" r="17" fill="${btnGlow('LEFT')}"/>
    <text x="-42" y="-26" text-anchor="middle" font-family="${FONT_STACK}" font-size="15" font-weight="800" fill="${btnTextCol('LEFT')}">◀</text>
    <circle cx="42" cy="-32" r="17" fill="${btnGlow('RIGHT')}"/>
    <text x="42" y="-26" text-anchor="middle" font-family="${FONT_STACK}" font-size="15" font-weight="800" fill="${btnTextCol('RIGHT')}">▶</text>

    <g transform="translate(0, ${activeBtn === 'OK' ? -29 : -32})">
      <circle cx="0" cy="3" r="24" fill="#C98300"/>
      <circle cx="0" cy="0" r="24" fill="url(#goldGrad)" stroke="#FFF6CC" stroke-width="2.5"/>
      <text x="0" y="6" text-anchor="middle" font-family="${FONT_STACK}" font-size="16" font-weight="900" fill="#3B2C24">OK</text>
    </g>

    <rect x="-48" y="54" width="40" height="28" rx="14" fill="#3D302A" stroke="#624E44" stroke-width="2"/>
    <text x="-28" y="73" text-anchor="middle" font-family="${FONT_STACK}" font-size="15" font-weight="800" fill="#E8DDD3">↩</text>
    <rect x="8" y="54" width="40" height="28" rx="14" fill="#3D302A" stroke="#624E44" stroke-width="2"/>
    <text x="28" y="73" text-anchor="middle" font-family="${FONT_STACK}" font-size="14" font-weight="800" fill="#E8DDD3">★</text>

    <rect x="-24" y="118" width="48" height="8" rx="4" fill="#5A483F"/>
    ${ripple}
  </g>`;
}

/**
 * 2.5D Clay Kids Tablet in Protective Bumper Case + Live Magic Forest Screen & Touch Ripple
 */
function drawTabletTouch25D({ cx, cy, w = 268, h = 182, scale = 1, tiltDeg = 7, tapActive = false, tapPulse = 0 }) {
  const hw = w / 2;
  const hh = h / 2;
  const pad = 12;
  const sx = -hw + pad;
  const sy = -hh + pad;
  const sw = w - pad * 2;
  const sh = h - pad * 2;
  const clipId = `tabClip_${++clayGradCounter}`;
  const tapX = sx + sw * 0.68;
  const tapY = sy + sh * 0.56;
  const ringR = 16 + tapPulse * 24;
  const ringOp = clamp(1 - tapPulse, 0, 1) * 0.92;

  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) rotate(${tiltDeg.toFixed(1)}) scale(${scale.toFixed(3)})" filter="url(#shadowLg)">
    <defs>
      <clipPath id="${clipId}">
        <rect x="${sx.toFixed(1)}" y="${sy.toFixed(1)}" width="${sw.toFixed(1)}" height="${sh.toFixed(1)}" rx="18"/>
      </clipPath>
    </defs>
    <!-- 3D Sky-Blue Kids Bumper Case Depth & Rim -->
    <rect x="${(-hw + 4).toFixed(1)}" y="${(-hh + 9).toFixed(1)}" width="${w}" height="${h}" rx="28" fill="#1F7EA8"/>
    <rect x="${(-hw).toFixed(1)}" y="${(-hh).toFixed(1)}" width="${w}" height="${h}" rx="28" fill="#46BCEB" stroke="#FFFFFF" stroke-width="3"/>
    <rect x="${(-hw + 5).toFixed(1)}" y="${(-hh + 5).toFixed(1)}" width="${(w - 10).toFixed(1)}" height="${(h - 10).toFixed(1)}" rx="23" fill="#26201D"/>

    <g clip-path="url(#${clipId})">
      <rect x="${sx.toFixed(1)}" y="${sy.toFixed(1)}" width="${sw.toFixed(1)}" height="${sh.toFixed(1)}" fill="url(#skyGrad)"/>
      <path d="M ${sx} ${(sy + sh * 0.72).toFixed(1)} Q ${(sx + sw * 0.45).toFixed(1)} ${(sy + sh * 0.58).toFixed(1)} ${(sx + sw).toFixed(1)} ${(sy + sh * 0.74).toFixed(1)} L ${(sx + sw).toFixed(1)} ${(sy + sh).toFixed(1)} L ${sx} ${(sy + sh).toFixed(1)} Z" fill="#88C9A1"/>
      <!-- Mini Top Back Pill + Island Cards inside Tablet -->
      <circle cx="${(sx + 20).toFixed(1)}" cy="${(sy + 20).toFixed(1)}" r="10" fill="#FFFBF2" stroke="#FFB703" stroke-width="2"/>
      <text x="${(sx + 20).toFixed(1)}" y="${(sy + 24).toFixed(1)}" text-anchor="middle" font-family="${FONT_STACK}" font-size="11" font-weight="900" fill="#3B2C24">↩</text>
      <rect x="${(sx + 36).toFixed(1)}" y="${(sy + 11).toFixed(1)}" width="76" height="18" rx="9" fill="#FFFBF2" stroke="#43B581" stroke-width="1.8"/>
      <circle cx="${(sx + 46).toFixed(1)}" cy="${(sy + 20).toFixed(1)}" r="4" fill="#43B581"/>
      <rect x="${(sx + sw - 52).toFixed(1)}" y="${(sy + 11).toFixed(1)}" width="40" height="18" rx="9" fill="#FFFBF2" stroke="#FFC300" stroke-width="1.8"/>
      <text x="${(sx + sw - 32).toFixed(1)}" y="${(sy + 24).toFixed(1)}" text-anchor="middle" font-family="${FONT_STACK}" font-size="11" font-weight="900" fill="#E09600">★ 9</text>

      <!-- Mini Stage + 2x2 Touch Tiles -->
      <rect x="${(sx + 14).toFixed(1)}" y="${(sy + 38).toFixed(1)}" width="${(sw * 0.42).toFixed(1)}" height="${(sh - 50).toFixed(1)}" rx="14" fill="#FFF7E2" stroke="#FFB703" stroke-width="2.5"/>
      ${drawClayBear(sx + 14 + sw * 0.21, sy + 38 + (sh - 50) * 0.56, 56, true, 2)}

      <rect x="${(sx + sw * 0.48).toFixed(1)}" y="${(sy + 38).toFixed(1)}" width="${(sw * 0.22).toFixed(1)}" height="${((sh - 56) / 2).toFixed(1)}" rx="11" fill="#FFFBF2" stroke="#FF6B6B" stroke-width="2"/>
      ${drawClayApple(sx + sw * 0.59, sy + 38 + (sh - 56) * 0.27, 13)}
      <rect x="${(sx + sw * 0.73).toFixed(1)}" y="${(sy + 38).toFixed(1)}" width="${(sw * 0.22).toFixed(1)}" height="${((sh - 56) / 2).toFixed(1)}" rx="11" fill="${tapActive ? '#FFF3CC' : '#FFFBF2'}" stroke="${tapActive ? '#FFB703' : '#56A84B'}" stroke-width="${tapActive ? 3.2 : 2}"/>
      ${drawClaySphere(sx + sw * 0.84, sy + 38 + (sh - 56) * 0.26, 12, '#56A84B')}

      <rect x="${(sx + sw * 0.48).toFixed(1)}" y="${(sy + 44 + (sh - 56) / 2).toFixed(1)}" width="${(sw * 0.22).toFixed(1)}" height="${((sh - 56) / 2).toFixed(1)}" rx="11" fill="#FFFBF2" stroke="#38B6E8" stroke-width="2"/>
      ${drawClaySphere(sx + sw * 0.59, sy + 44 + (sh - 56) * 0.76, 11, '#38B6E8')}
      <rect x="${(sx + sw * 0.73).toFixed(1)}" y="${(sy + 44 + (sh - 56) / 2).toFixed(1)}" width="${(sw * 0.22).toFixed(1)}" height="${((sh - 56) / 2).toFixed(1)}" rx="11" fill="#FFFBF2" stroke="#9370DB" stroke-width="2"/>
      ${drawClaySphere(sx + sw * 0.84, sy + 44 + (sh - 56) * 0.76, 11, '#9370DB')}

      <polygon points="${sx},${sy} ${(sx + sw * 0.38).toFixed(1)},${sy} ${(sx + sw * 0.16).toFixed(1)},${(sy + sh).toFixed(1)} ${sx},${(sy + sh).toFixed(1)}" fill="#FFFFFF" opacity="0.14"/>
      ${
        tapActive
          ? `<circle cx="${tapX.toFixed(1)}" cy="${tapY.toFixed(1)}" r="${ringR.toFixed(1)}" fill="none" stroke="#FFB703" stroke-width="3.5" opacity="${ringOp.toFixed(2)}"/>`
          : ''
      }
    </g>
    ${drawTouchHandBadge(tapX + 14, tapY + 18, 0.86, tapActive ? 0.92 : 1.0)}
  </g>`;
}

/**
 * 2.5D Clay Landscape Smartphone with Punch-Hole Cutout Safe Area & Touch UI
 */
function drawPhoneTouch25D({ cx, cy, w = 188, h = 98, scale = 1, tiltDeg = -6, tapActive = false }) {
  const hw = w / 2;
  const hh = h / 2;
  const pad = 7;
  const sx = -hw + pad;
  const sy = -hh + pad;
  const sw = w - pad * 2;
  const sh = h - pad * 2;
  const clipId = `phClip_${++clayGradCounter}`;

  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) rotate(${tiltDeg.toFixed(1)}) scale(${scale.toFixed(3)})" filter="url(#shadowMd)">
    <defs>
      <clipPath id="${clipId}">
        <rect x="${sx.toFixed(1)}" y="${sy.toFixed(1)}" width="${sw.toFixed(1)}" height="${sh.toFixed(1)}" rx="15"/>
      </clipPath>
    </defs>
    <!-- Warm Coral-Amber Protective Phone Shell -->
    <rect x="${(-hw + 3).toFixed(1)}" y="${(-hh + 7).toFixed(1)}" width="${w}" height="${h}" rx="21" fill="#C75C3A"/>
    <rect x="${(-hw).toFixed(1)}" y="${(-hh).toFixed(1)}" width="${w}" height="${h}" rx="21" fill="#FF926B" stroke="#FFFFFF" stroke-width="2.5"/>
    <rect x="${(-hw + 3.5).toFixed(1)}" y="${(-hh + 3.5).toFixed(1)}" width="${(w - 7).toFixed(1)}" height="${(h - 7).toFixed(1)}" rx="18" fill="#231C19"/>

    <g clip-path="url(#${clipId})">
      <rect x="${sx.toFixed(1)}" y="${sy.toFixed(1)}" width="${sw.toFixed(1)}" height="${sh.toFixed(1)}" fill="url(#skyGrad)"/>
      <path d="M ${sx} ${(sy + sh * 0.74).toFixed(1)} Q ${(sx + sw * 0.5).toFixed(1)} ${(sy + sh * 0.60).toFixed(1)} ${(sx + sw).toFixed(1)} ${(sy + sh * 0.75).toFixed(1)} L ${(sx + sw).toFixed(1)} ${(sy + sh).toFixed(1)} L ${sx} ${(sy + sh).toFixed(1)} Z" fill="#7CC497"/>
      <!-- Punch-hole camera on left edge (full-bleed sky behind it, UI safely inset!) -->
      <circle cx="${(sx + 10).toFixed(1)}" cy="0" r="4.2" fill="#1B1614"/>
      <!-- Cutout-safe 3 option cards -->
      <rect x="${(sx + 22).toFixed(1)}" y="${(sy + 20).toFixed(1)}" width="42" height="46" rx="10" fill="#FFFBF2" stroke="#E2D3B8" stroke-width="2"/>
      ${drawClayPear(sx + 43, sy + 45, 11)}
      <rect x="${(sx + 70).toFixed(1)}" y="${(sy + 17).toFixed(1)}" width="46" height="50" rx="11" fill="#FFF8DC" stroke="${tapActive ? '#43B581' : '#FFB703'}" stroke-width="2.8"/>
      ${drawClayApple(sx + 93, sy + 44, 12.5)}
      <rect x="${(sx + 122).toFixed(1)}" y="${(sy + 20).toFixed(1)}" width="42" height="46" rx="10" fill="#FFFBF2" stroke="#E2D3B8" stroke-width="2"/>
      ${drawClayBlueberries(sx + 143, sy + 44, 11)}
    </g>
  </g>`;
}

/**
 * Cute 3D Clay Touch Finger / Tap Indicator Badge
 */
function drawTouchHandBadge(cx, cy, scale = 1, pressScale = 1) {
  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) scale(${(scale * pressScale).toFixed(3)})" filter="url(#shadowSm)">
    <circle cx="0" cy="0" r="21" fill="#FFFBF2" stroke="#FFB703" stroke-width="3"/>
    <!-- Cute rounded 3D cartoon pointer hand -->
    <g transform="rotate(-18)">
      <rect x="-4.5" y="-13" width="9" height="16" rx="4.5" fill="#FFD6B0" stroke="#8C583A" stroke-width="2"/>
      <rect x="-9.5" y="-3" width="20" height="15" rx="7.5" fill="#FFD6B0" stroke="#8C583A" stroke-width="2"/>
      <circle cx="0" cy="-10" r="2" fill="#FFFFFF" opacity="0.65"/>
    </g>
  </g>`;
}

/**
 * 16-Lobe Scalloped Die-Cut Sticker Medal (supporting all 17 sticker icon themes!)
 */
function drawScallopedStickerMedal({ cx, cy, r, accentColor, iconType, label = '', scale = 1, rotDeg = 0 }) {
  const lobes = 16;
  const baseR = r * 0.84;
  const lobeR = r * 0.21;
  let lobeCircles = '';
  let shadowLobes = '';
  for (let i = 0; i < lobes; i++) {
    const a = (i * Math.PI * 2) / lobes;
    const lx = Math.cos(a) * baseR;
    const ly = Math.sin(a) * baseR;
    shadowLobes += `<circle cx="${lx.toFixed(1)}" cy="${(ly + 5).toFixed(1)}" r="${(lobeR + 2).toFixed(1)}" fill="#3B2C24" opacity="0.14"/>`;
    lobeCircles += `<circle cx="${lx.toFixed(1)}" cy="${ly.toFixed(1)}" r="${lobeR.toFixed(1)}" fill="#FFFEFA"/>`;
  }

  let art = '';
  const ir = r * 0.64;
  if (iconType === 'bunny') art = drawClayBunny(0, ir * 0.14, ir * 1.35, 4);
  else if (iconType === 'basket') art = drawRainbowBasket(0, ir * 0.08, ir * 1.45);
  else if (iconType === 'sheep') art = drawClaySheep(0, ir * 0.05, ir * 1.45);
  else if (iconType === 'drum') art = drawClayDrum(0, ir * 0.08, ir * 1.45);
  else if (iconType === 'bear') art = drawClayBear(0, ir * 0.08, ir * 1.35, true, 1);
  else if (iconType === 'apple') art = drawClayApple(0, ir * 0.10, ir * 0.56);
  else if (iconType === 'lion') art = drawClayLion(0, ir * 0.04, ir * 1.42);
  else if (iconType === 'firetruck') art = drawClayFiretruck(0, ir * 0.06, ir * 1.44);
  else if (iconType === 'dino') art = drawClayDino(0, ir * 0.06, ir * 1.44);
  else if (iconType === 'garden') art = drawClayGarden(0, ir * 0.06, ir * 1.44);
  else if (iconType === 'weather') art = drawClayWeather(0, ir * 0.08, ir * 1.44);

  const softTint = mixHex(accentColor, '#FFFFFF', 0.82);

  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) rotate(${rotDeg.toFixed(1)}) scale(${scale.toFixed(3)})">
    ${shadowLobes}
    <circle cx="0" cy="5" r="${(baseR + lobeR * 0.4).toFixed(1)}" fill="#3B2C24" opacity="0.15"/>
    <circle cx="0" cy="0" r="${(baseR + lobeR * 0.36).toFixed(1)}" fill="#FFFEFA"/>
    ${lobeCircles}
    <circle cx="0" cy="0" r="${(baseR * 0.86).toFixed(1)}" fill="${softTint}" stroke="${accentColor}" stroke-width="5"/>
    ${art}
    ${
      label
        ? `<g transform="translate(0, ${(r * 1.22).toFixed(1)})">
             ${drawPillBadge({ cx: 0, cy: 0, text: label, fontSize: Math.max(15, Math.round(r * 0.215)), bg: '#FFFBF2', fg: '#3B2C24', borderColor: accentColor, borderWidth: 3, padX: 16, padY: 6 })}
           </g>`
        : ''
    }
  </g>`;
}

/**
 * 3D Crimson & Gold Treasure Chest
 */
function drawTreasureChest({ cx, cy, w, h, openProgress = 0, rockDeg = 0, pulse = 1 }) {
  const p = clamp(openProgress, 0, 1);
  const lidLift = h * 0.24 * p;
  const lidH = h * 0.32 * (1 - 0.22 * p);
  let beam = '';
  if (p > 0.04) {
    beam = `
    <polygon points="${(-w * 0.30).toFixed(1)},${(-h * 0.04).toFixed(1)} ${(-w * 0.56).toFixed(1)},${(-h * (0.14 + 0.74 * p)).toFixed(1)} ${(w * 0.56).toFixed(1)},${(-h * (0.14 + 0.74 * p)).toFixed(1)} ${(w * 0.30).toFixed(1)},${(-h * 0.04).toFixed(1)}"
      fill="#FFE680" opacity="${(0.60 * p).toFixed(2)}"/>`;
  }

  return `
  <g transform="translate(${cx.toFixed(1)}, ${cy.toFixed(1)}) rotate(${rockDeg.toFixed(1)})">
    ${drawGroundShadow(0, h * 0.45, w * 0.46, h * 0.09, 0.22)}
    ${beam}
    <rect x="${(-w * 0.38).toFixed(1)}" y="${(-h * 0.04).toFixed(1)}" width="${(w * 0.76).toFixed(1)}" height="${(h * 0.46).toFixed(1)}" rx="22" fill="#C83B46" stroke="#F6C445" stroke-width="8"/>
    <rect x="${(-w * 0.20).toFixed(1)}" y="${(-h * 0.04).toFixed(1)}" width="${(w * 0.07).toFixed(1)}" height="${(h * 0.46).toFixed(1)}" rx="4" fill="#F6C445"/>
    <rect x="${(w * 0.13).toFixed(1)}" y="${(-h * 0.04).toFixed(1)}" width="${(w * 0.07).toFixed(1)}" height="${(h * 0.46).toFixed(1)}" rx="4" fill="#F6C445"/>

    <rect x="${(-w * 0.41).toFixed(1)}" y="${(-h * 0.34 - lidLift).toFixed(1)}" width="${(w * 0.82).toFixed(1)}" height="${lidH.toFixed(1)}" rx="28" fill="#EF5E68" stroke="#F6C445" stroke-width="8"/>
    <rect x="${(-w * 0.30).toFixed(1)}" y="${(-h * 0.28 - lidLift).toFixed(1)}" width="${(w * 0.60).toFixed(1)}" height="${(lidH * 0.24).toFixed(1)}" rx="10" fill="#FFFFFF" opacity="0.34"/>

    ${
      p < 0.85
        ? `<g opacity="${(1 - p * 1.15).toFixed(2)}" transform="translate(0, ${(-h * 0.03 - lidLift * 0.55).toFixed(1)})">
             <rect x="${(-w * 0.09).toFixed(1)}" y="${(-h * 0.09).toFixed(1)}" width="${(w * 0.18).toFixed(1)}" height="${(h * 0.19).toFixed(1)}" rx="12" fill="#FFE169" stroke="#D4941C" stroke-width="4"/>
             <circle cx="0" cy="${(-h * 0.01).toFixed(1)}" r="${(w * 0.028).toFixed(1)}" fill="#9C5A25"/>
             <line x1="0" y1="0" x2="0" y2="${(h * 0.045).toFixed(1)}" stroke="#9C5A25" stroke-width="5" stroke-linecap="round"/>
           </g>`
        : ''
    }
    ${drawFourPointSparkle(-w * 0.46, -h * 0.26, 15 * pulse, '#FFC300', 0.92)}
    ${drawFourPointSparkle(w * 0.47, -h * 0.22, 17 * (1.5 - pulse * 0.5), '#FFC300', 0.92)}
  </g>`;
}

module.exports = {
  LOGO_URI,
  SPLASH_URI,
  PALETTE,
  FONT_STACK,
  clamp,
  lerp,
  progress,
  easeOutCubic,
  easeInOutCubic,
  easeOutBack,
  springPop,
  esc,
  estimateTextWidth,
  measurePillWidth,
  mixHex,
  resetFrameCounters,
  buildGlobalDefs,
  drawStorybookBackdrop,
  drawToyCard25D,
  drawPillBadge,
  drawFloatingPedestal,
  drawClaySphere,
  drawGroundShadow,
  drawFourPointSparkle,
  drawSunburst,
  drawClayBear,
  drawClayBunny,
  drawClayLion,
  drawClayFiretruck,
  drawClayDino,
  drawHatchingDinoEgg,
  drawClayGarden,
  drawClayWeather,
  drawClayRocket,
  drawClayApple,
  drawClayPear,
  drawClayBlueberries,
  drawClaySheep,
  drawClayDrum,
  drawRainbowBasket,
  drawMiniAnimalHead,
  drawSleepingBearIllustration,
  drawRemoteController25D,
  drawTabletTouch25D,
  drawPhoneTouch25D,
  drawTouchHandBadge,
  drawScallopedStickerMedal,
  drawTreasureChest,
};
