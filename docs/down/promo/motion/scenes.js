/**
 * 6-Act 2.5D / 3D Clay Picture-Book Scene Composer (v3 Upgraded Project Edition)
 * - Showcases 9 Built-in Islands (3x3 Grid) + External 10th Space Island Pager
 * - 4 Age Tiers x 30 Days = 120-Day Spiral Curriculum (330 Daily Parts)
 * - 15 Interactive Theater Engines (Math, Logic, Coding + 5 3-Act Nature/Science Worlds)
 * - 17 Talking Die-Cut Stickers (9x2 Wall), 3x10 30-Day Parent Map, 2,967 Serena Voice Cues & Eye Care
 * - Zero text/pill overflow across ALL uppercase, symbol, and bilingual labels in 16:9 & 9:16
 */

const P = require('./svg_primitives');

const COPY = {
  zh: {
    brandBadge: '★ 魔法森林探险 · 电视 · 平板 · 手机全端通用',
    act1Title1: '电视大屏与平板手机',
    act1Title2: '秒变 3D 黏土早教森林',
    act1Sub: '专为 2–6 岁设计 · 电视遥控器 + 平板/手机触控双原生',
    act1Pills: [
      { dot: '#FFB703', text: '遥控器 + 触控通用' },
      { dot: '#38B6E8', text: '9大岛+外置扩展' },
      { dot: '#43B581', text: '四阶 120 天课程' },
    ],
    tvHudReady: '★ 今日小剧场 · 电视/平板/手机已就绪',
    tvHudWait: '● 按遥控器 OK 或轻触屏幕唤醒森林',

    act2Eyebrow: '遥控器移焦 + 触屏直点 · 一屏直达与外置热扩展',
    act2Title: '左「今日连播剧场」× 右「3×3 九大主题岛」',
    act2Sub: '电视方向键 / 平板手机直点横滑 · 免重装可热扩展第 10+ 座新岛',
    stageBadge: '★ 4岁规律班 · 第 25 天',
    mysterySticker: '神秘贴纸 ?',
    stageLessonTitle: '咔嚓恐龙蛋探秘',
    stepsShort: ['①主课', '②闪回', '③百科'],
    islands: [
      { name: '颜色岛', count: '★ 8/8' },
      { name: '数字岛', count: '★ 9/9' },
      { name: '逻辑岛', count: '★ 10/10' },
      { name: '动物岛', count: '★ 5/6' },
      { name: '交通岛', count: '★ 5/6' },
      { name: '恐龙岛', count: '★ 6/6' },
      { name: '蔬果岛', count: '★ 4/6' },
      { name: '天气岛', count: '★ 5/6' },
      { name: '音乐岛', count: '★ 7/7' },
    ],
    pagerText: '◀ 岛屿 1/2 ▶',
    pagerExt: '外置热扩展：第 10 岛「太空岛」',

    act3Eyebrow: '儿童认知与百科发展里程碑 · 循序渐进',
    act3Title: '2–6 岁四阶分龄 · 120 天螺旋成长（330 节）',
    act3Sub: '蒙氏「看一看 → 跟一跟 → 测一测」渐隐引导，答错温柔扶一把',
    tiers: [
      { age: '2 岁', days: '30天 · 60节', name: '感官萌芽班', meta: '每日 2 节 · 约 4 分钟', desc: '躲猫猫 · 七彩果 · 动物车船', color: '#52B788', depth: '#2B875C' },
      { age: '3 岁', days: '30天 · 90节', name: '分类数感班', meta: '每日 3 节 · 约 6 分钟', desc: '图形工坊 · 1–5取物 · 恐龙果切', color: '#38B6E8', depth: '#1F8BB8' },
      { age: '4 岁', days: '30天 · 90节', name: '规律关系班', meta: '每日 3 节 · 约 7 分钟', desc: '炼金锅 · 规律火车 · 彩虹科学', color: '#FF8C42', depth: '#D46822' },
      { age: '5–6 岁', days: '30天 · 90节', name: '逻辑思维班', meta: '每日 3 节 · 约 9 分钟', desc: '凑十木船 · 数独编程 · 化石水循环', color: '#9370DB', depth: '#6B4BB0' },
    ],
    montessoriStages: ['① 看一看 · 认特征', '② 跟一跟 · 箭头带练', '③ 测一测 · 独立闯关'],
    montessoriPrompts: [
      '看一看：认识圆圆亮亮的红苹果！',
      '跟一跟：跟着小箭头，选出红苹果！',
      '测一测：按 OK 或轻触卡片，找出红彤彤的大苹果！',
    ],
    tryArrow: '▼ 试一试',
    watchTag: '★ 红苹果',
    solvedTag: '★ 答对啦 ✓',

    act4Eyebrow: '电视遥控器 + 平板/手机触控双原生 · 全科覆盖',
    act4Title: '15 套互动剧场引擎，按 OK 或轻点都是奇妙实验',
    act4Sub: '十大数理逻辑律动引擎 + 五大「认 → 跟 → 测」三幕式百科剧场',
    engines: [
      { tag: '色彩炼金', title: '大师颜料魔法锅', desc: '红 + 黄 = 神奇亮橙色 ★' },
      { tag: '具象加减', title: '渡河十格小木船', desc: '已坐 7 只 + 空 3 格 = 凑满 10' },
      { tag: '空间编程', title: '树屋数独 & 迷宫', desc: '方向键/滑屏走格 · 三步指令寻宝' },
      { tag: '史前恐龙', title: '恐龙破壳 & 考古', desc: '敲开斑点恐龙蛋 · 刷出神秘化石' },
      { tag: '陆海空调度', title: '救援车队 & 航天', desc: '消防车出动 · 红绿灯与星际火箭' },
      { tag: '生态与气象', title: '四季彩虹 & 田园', desc: '雨后彩虹科学 · 动物生态与果蔬' },
    ],

    act5Eyebrow: '正向激励闭环 × 双形态离线语音与安心守护',
    act5Title: '开启 17 枚有声贴纸宝箱 · 家长省心更护眼',
    act5Sub: '9×2 有声贴纸墙 · 3×10 三十天家长地图 · 2,967 条离线双语配音',
    chestLocked: '★ 按 OK 或点一点开启神秘贴纸百宝箱！',
    chestOpened: '★ 解锁有声贴纸 · 收入 9×2 图鉴墙（共 17 枚）',
    stickerNames: ['躲猫猫小兔', '动物小博士', '恐龙小专家', '救援小车长', '气象小博士'],
    parentMapTitle: '家长 30 天（3×10）课程地图',
    parentMapDesc: '触屏点选预览 / 遥控器一键跳播任意天',
    eyeCareTitle: '2,967 条离线配音 & 星空护眼锁',
    eyeCareDesc: 'Lite 按需竞速包 / Full 纯离线 · 算式解锁',
    voicePill: '🔊 苏瑶双语包 ✓',
    gatePill: '家长解锁 7+5=12 ✓',

    act6Title: '魔法森林探险',
    act6Sub: '电视遥控器 + 平板/手机触控全端通用 · 陪伴 2–6 岁快乐启蒙',
    act6Badges: [
      { dot: '#43B581', text: '电视 · 平板 · 手机通用' },
      { dot: '#38B6E8', text: '9 语界面 · 2,967 条离线配音' },
      { dot: '#FFB703', text: '9+ 岛屿 · 120 天螺旋课' },
    ],
    act6Cta: '全端免费开源 · forest.sliiu.app ★',
  },
  en: {
    brandBadge: '★ Magic Forest Quest · TV · Tablet · Phone',
    act1Title1: 'TV, Tablet & Phone',
    act1Title2: 'One 3D Clay Forest',
    act1Sub: 'Ages 2–6 · Couch TV Remote + Direct Tablet & Phone Touch',
    act1Pills: [
      { dot: '#FFB703', text: 'Remote + Touch' },
      { dot: '#38B6E8', text: '9+ Islands & Packs' },
      { dot: '#43B581', text: '120-Day Curriculum' },
    ],
    tvHudReady: "★ Today's Stage · Ready on Every Screen",
    tvHudWait: '● Press OK or Tap Screen to Begin',

    act2Eyebrow: 'REMOTE & TOUCH NATIVE · 3×3 GRID + HOT EXPANSION',
    act2Title: "Today's Stage × 9 Built-In Islands on One Screen",
    act2Sub: 'D-Pad Remote or Direct Tap & Swipe · Add External Islands Like Space',
    stageBadge: '★ Age 4 Tier · Day 25',
    mysterySticker: 'Mystery ?',
    stageLessonTitle: 'Hatching Dino Quest',
    stepsShort: ['① Learn', '② Review', '③ Science'],
    islands: [
      { name: 'Color Island', count: '★ 8/8' },
      { name: 'Number Island', count: '★ 9/9' },
      { name: 'Logic Island', count: '★ 10/10' },
      { name: 'Animal Island', count: '★ 5/6' },
      { name: 'Vehicle Island', count: '★ 5/6' },
      { name: 'Dino Island', count: '★ 6/6' },
      { name: 'Garden Island', count: '★ 4/6' },
      { name: 'Weather Island', count: '★ 5/6' },
      { name: 'Music Island', count: '★ 7/7' },
    ],
    pagerText: '◀ Islands 1/2 ▶',
    pagerExt: 'External Expansion: Space Island',

    act3Eyebrow: 'DEVELOPMENTALLY TAILORED FOR AGES 2–6',
    act3Title: '4 Age Tiers · 120-Day Spiral Path (330 Parts)',
    act3Sub: 'Montessori Watch → Follow → Quiz Scaffolding with Gentle Hints',
    tiers: [
      { age: 'Age 2', days: '30d · 60p', name: 'Sensory Sprouts', meta: '2 parts/day · ~4 min', desc: 'Peek · 7 Colors · Farm & Cars', color: '#52B788', depth: '#2B875C' },
      { age: 'Age 3', days: '30d · 90p', name: 'Sorting & Count', meta: '3 parts/day · ~6 min', desc: 'Shapes · Count 1–5 · Dinos', color: '#38B6E8', depth: '#1F8BB8' },
      { age: 'Age 4', days: '30d · 90p', name: 'Patterns & Mix', meta: '3 parts/day · ~7 min', desc: 'Paint Pot · Trains · Science', color: '#FF8C42', depth: '#D46822' },
      { age: 'Ages 5–6', days: '30d · 90p', name: 'Logic & Prep', meta: '3 parts/day · ~9 min', desc: 'Make-10 · Sudoku · Fossils', color: '#9370DB', depth: '#6B4BB0' },
    ],
    montessoriStages: ['① Watch · Isolate', '② Follow · Guided', '③ Quiz · Independent'],
    montessoriPrompts: [
      'Watch: Meet the bright round Red Apple!',
      'Follow: Guided pointer leads right to Red Apple!',
      'Quiz: Press OK or Tap the bright Red Apple!',
    ],
    tryArrow: '▼ Try Me',
    watchTag: '★ Red Apple',
    solvedTag: '★ Great Job ✓',

    act4Eyebrow: 'TV REMOTE + TABLET & PHONE TOUCH · ALL-IN-ONE',
    act4Title: '15 Interactive Theater Engines on Every Screen',
    act4Sub: '10 Math, Logic & Rhythm Stages + 5 Three-Act Science Worlds',
    engines: [
      { tag: 'COLOR LAB', title: 'Master Paint Pot', desc: 'Red + Yellow = Bright Orange ★' },
      { tag: 'NUMBER BONDS', title: 'Make-10 River Boat', desc: '7 Frogs + 3 Open Seats = 10' },
      { tag: 'LOGIC & CODE', title: 'Sudoku & Mazes', desc: 'D-Pad / Swipe Maze & 3-Step Bear' },
      { tag: 'DINO WORLD', title: 'Dino Egg & Fossils', desc: 'Crack Eggs & Brush Fossils' },
      { tag: 'VEHICLE TOWN', title: 'Rescue & Rockets', desc: 'Firetrucks, Signals & Space' },
      { tag: 'NATURE & SKY', title: 'Seasons & Ecology', desc: 'Rainbow Science, Animals & Garden' },
    ],

    act5Eyebrow: 'JOYFUL REWARDS × OFFLINE VOICE & EYE CARE',
    act5Title: '17 Talking Stickers · 30-Day Map & Voice Packs',
    act5Sub: '9×2 Die-Cut Album · 3×10 Parent Skill Map · 2,967 Offline Cues',
    chestLocked: '★ Press OK or Tap to Open the Sticker Chest!',
    chestOpened: '★ 17 Talking Stickers · Saved to 9×2 Album!',
    stickerNames: ['Peek Bunny', 'Animal Ranger', 'Dino Explorer', 'Rescue Capt.', 'Weather Wiz'],
    parentMapTitle: '30-Day (3×10) Parent Skill Map',
    parentMapDesc: 'Tap to preview goals or jump to any day',
    eyeCareTitle: '2,967 Voice Cues & Eye Care',
    eyeCareDesc: 'Lite On-Demand / Full Offline · Math Gate',
    voicePill: '🔊 Serena Packs ✓',
    gatePill: 'Gate: 7+5=12 ✓',

    act6Title: 'Magic Forest Quest',
    act6Sub: 'TV Remote + Tablet & Phone Touch · Joyful Learning for Ages 2–6',
    act6Badges: [
      { dot: '#43B581', text: 'TV · Tablet · Phone' },
      { dot: '#38B6E8', text: '9 Languages · 2,967 Voice Cues' },
      { dot: '#FFB703', text: '9+ Islands · 120-Day Path' },
    ],
    act6Cta: 'Play on Every Screen · forest.sliiu.app ★',
  },
};

function clamp01(v) {
  return P.clamp(v, 0, 1);
}

function drawDotPillBadge({
  cx,
  cy,
  dotColor,
  text,
  fontSize = 21,
  bg = '#FFFBF2',
  fg = '#3B2C24',
  borderColor = '#E2D3B8',
  borderWidth = 3,
  depthColor = '#E2D3B8',
  padX = 24,
  padY = 12,
}) {
  const dotSpace = 26;
  const textW = P.estimateTextWidth(text, fontSize);
  const w = textW + dotSpace + padX * 2;
  const h = fontSize + padY * 2;
  const x = cx - w / 2;
  const y = cy - h / 2;
  const rx = h / 2;
  return `
  <g filter="url(#shadowSm)">
    ${depthColor ? `<rect x="${x.toFixed(1)}" y="${(y + 5).toFixed(1)}" width="${w.toFixed(1)}" height="${h.toFixed(1)}" rx="${rx.toFixed(1)}" fill="${depthColor}"/>` : ''}
    <rect x="${x.toFixed(1)}" y="${y.toFixed(1)}" width="${w.toFixed(1)}" height="${h.toFixed(1)}" rx="${rx.toFixed(1)}" fill="${bg}" stroke="${borderColor}" stroke-width="${borderWidth}"/>
    ${P.drawClaySphere(x + padX + 8, cy, 8.5, dotColor)}
    <text x="${(x + padX + dotSpace).toFixed(1)}" y="${(cy + fontSize * 0.35).toFixed(1)}" font-family="${P.FONT_STACK}" font-weight="800" font-size="${fontSize}" fill="${fg}">${P.esc(text)}</text>
  </g>`;
}

function measureDotPillWidth(text, fontSize, padX = 24) {
  return P.estimateTextWidth(text, fontSize) + 26 + padX * 2;
}

function drawSectionHeader({ cx, y, eyebrow, title, sub, isVertical, lang, enterP = 1, maxW = null }) {
  const lift = (1 - enterP) * 24;
  const safeMaxW = maxW || (isVertical ? 936 : 1720);
  let titleSize = isVertical ? (lang === 'zh' ? 42 : 36) : lang === 'zh' ? 50 : 45;
  const rawTitleW = P.estimateTextWidth(title, titleSize);
  if (rawTitleW > safeMaxW) {
    titleSize = Math.floor(titleSize * (safeMaxW / rawTitleW) * 10) / 10;
  }
  let subSize = isVertical ? (lang === 'zh' ? 22 : 19.5) : lang === 'zh' ? 24.5 : 23;
  const rawSubW = P.estimateTextWidth(sub, subSize);
  if (rawSubW > safeMaxW) {
    subSize = Math.floor(subSize * (safeMaxW / rawSubW) * 10) / 10;
  }
  const ls = lang === 'en' ? 0.7 : 0.35;
  return `
  <g transform="translate(0, ${lift.toFixed(1)})" opacity="${enterP.toFixed(3)}">
    ${P.drawPillBadge({
      cx,
      cy: y,
      text: eyebrow,
      fontSize: isVertical ? 16.5 : 18.5,
      letterSpacing: ls,
      bg: '#FFF7E0',
      fg: '#965D0E',
      borderColor: '#FFB703',
      borderWidth: 2.8,
      padX: 25,
      padY: 9,
    })}
    <text x="${cx}" y="${y + (isVertical ? 60 : 66)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#3B2C24">${P.esc(title)}</text>
    <text x="${cx}" y="${y + (isVertical ? 98 : 106)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="${subSize}" fill="#655244">${P.esc(sub)}</text>
  </g>`;
}

// ==================== ACT 1 (0.0s – 5.0s): Living-Room TV Awakening ====================
function renderAct1({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const enter = P.easeOutCubic(P.progress(t, 0.05, 0.85));
  const tvPop = P.springPop(P.progress(t, 0.20, 0.95));
  const okPressed = t >= 2.15;
  const pressPulse = okPressed ? P.easeOutCubic(P.progress(t, 2.15, 0.65)) : 0;
  const awakenGlow = okPressed ? P.easeOutBack(P.progress(t, 2.18, 0.55)) : 0;
  const floatY = Math.sin(t * 2.1) * 6;

  function drawSmartTv25D(tvX, tvY, tvW, tvH) {
    const scrPad = 18;
    const sx = tvX + scrPad;
    const sy = tvY + scrPad;
    const sw = tvW - scrPad * 2;
    const sh = tvH - scrPad * 2;
    const clipId = `tvScreenClip_${isVertical ? 'v' : 'h'}`;
    const imgZoom = 1.03 + 0.05 * P.easeInOutCubic(P.progress(t, 0, 5.0)) + (okPressed ? 0.025 * awakenGlow : 0);
    const imgW = sw * imgZoom;
    const imgH = sh * imgZoom;
    const imgX = sx - (imgW - sw) / 2;
    const imgY = sy - (imgH - sh) / 2;

    return `
    <g transform="translate(0, ${floatY.toFixed(1)})">
      <defs>
        <clipPath id="${clipId}">
          <rect x="${sx}" y="${sy}" width="${sw}" height="${sh}" rx="24"/>
        </clipPath>
      </defs>
      ${P.drawGroundShadow(tvX + tvW / 2, tvY + tvH + 58, tvW * 0.56, 24, 0.22)}
      <path d="M ${tvX + tvW * 0.34} ${tvY + tvH - 4} L ${tvX + tvW * 0.29} ${tvY + tvH + 40} M ${tvX + tvW * 0.66} ${tvY + tvH - 4} L ${tvX + tvW * 0.71} ${tvY + tvH + 40}" stroke="#4B3B33" stroke-width="14" stroke-linecap="round"/>
      <rect x="${tvX - 32}" y="${tvY + tvH + 34}" width="${tvW + 64}" height="24" rx="12" fill="url(#woodShelf)" stroke="#9C6B3B" stroke-width="2.5"/>
      <rect x="${tvX + 26}" y="${tvY + tvH + 6}" width="28" height="28" rx="6" fill="#FF6B6B" stroke="#FFFFFF" stroke-width="2"/>
      <polygon points="${tvX + 40},${tvY + tvH - 16} ${tvX + 24},${tvY + tvH + 6} ${tvX + 56},${tvY + tvH + 6}" fill="#FFC300" stroke="#FFFFFF" stroke-width="2"/>
      ${P.drawClaySphere(tvX + 74, tvY + tvH + 20, 13, '#38B6E8')}

      <g filter="url(#shadowLg)">
        <rect x="${tvX + 10}" y="${tvY + 12}" width="${tvW}" height="${tvH}" rx="36" fill="#17110E"/>
        <rect x="${tvX}" y="${tvY}" width="${tvW}" height="${tvH}" rx="36" fill="url(#tvBezel)" stroke="#685348" stroke-width="4"/>
      </g>

      <g clip-path="url(#${clipId})">
        <image href="${P.SPLASH_URI}" x="${imgX.toFixed(1)}" y="${imgY.toFixed(1)}" width="${imgW.toFixed(1)}" height="${imgH.toFixed(1)}" preserveAspectRatio="xMidYMid slice"/>
        ${
          okPressed
            ? `<rect x="${sx}" y="${sy}" width="${sw}" height="${sh}" fill="#FFF6C4" opacity="${(0.22 * (1 - pressPulse)).toFixed(2)}"/>`
            : ''
        }
        <polygon points="${sx},${sy} ${sx + sw * 0.44},${sy} ${sx + sw * 0.20},${sy + sh} ${sx},${sy + sh}" fill="#FFFFFF" opacity="0.12"/>
        <g transform="translate(${(sx + sw / 2).toFixed(1)}, ${(sy + sh - 46).toFixed(1)}) scale(${(okPressed ? 0.92 + 0.08 * awakenGlow : 0.95).toFixed(3)})">
          ${P.drawPillBadge({
            cx: 0,
            cy: 0,
            text: okPressed ? c.tvHudReady : c.tvHudWait,
            fontSize: isVertical ? 21 : 20,
            bg: okPressed ? '#43B581' : '#FFFBF2',
            fg: okPressed ? '#FFFFFF' : '#3B2C24',
            borderColor: okPressed ? '#FFFFFF' : '#FFB703',
            borderWidth: 3.5,
            padX: 26,
            padY: 11,
          })}
        </g>
      </g>
      <circle cx="${tvX + tvW / 2}" cy="${tvY + tvH - 8}" r="4.5" fill="${okPressed ? '#52B788' : '#FFB703'}"/>
    </g>`;
  }

  if (!isVertical) {
    const leftX = 96;
    const titleSize = lang === 'zh' ? 64 : 54;
    let pillsSvg = '';
    let cursorX = leftX;
    const fs = lang === 'zh' ? 19.5 : 18;
    c.act1Pills.forEach((p, idx) => {
      const pPop = P.easeOutBack(P.progress(t, 0.55 + idx * 0.14, 0.55));
      const pw = measureDotPillWidth(p.text, fs, 18);
      const cx = cursorX + pw / 2;
      pillsSvg += `<g transform="translate(${cx.toFixed(1)}, 782) scale(${pPop.toFixed(3)}) translate(${(-cx).toFixed(1)}, -782)">
        ${drawDotPillBadge({ cx, cy: 782, dotColor: p.dot, text: p.text, fontSize: fs, borderColor: p.dot, padX: 18, padY: 11 })}
      </g>`;
      cursorX += pw + 12;
    });

    const badgeW = P.measurePillWidth(c.brandBadge, 19.5, 22);
    return `
    <g>
      <g transform="translate(${((1 - enter) * -45).toFixed(1)}, 0)" opacity="${enter.toFixed(3)}">
        <g filter="url(#shadowMd)">
          <rect x="${leftX}" y="168" width="98" height="98" rx="28" fill="#FFFBF2" stroke="#FFB703" stroke-width="4"/>
          <clipPath id="logoClip1H"><rect x="${leftX + 6}" y="174" width="86" height="86" rx="22"/></clipPath>
          <image href="${P.LOGO_URI}" x="${leftX + 6}" y="174" width="86" height="86" clip-path="url(#logoClip1H)"/>
        </g>
        ${P.drawPillBadge({
          cx: leftX + 114 + badgeW / 2,
          cy: 217,
          text: c.brandBadge,
          fontSize: 19.5,
          bg: '#FFF6DC',
          fg: '#8C5811',
          borderColor: '#FFB703',
          padX: 22,
          padY: 10,
        })}

        <text x="${leftX}" y="380" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#3B2C24">${P.esc(c.act1Title1)}</text>
        <text x="${leftX}" y="${380 + titleSize * 1.23}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#2B875C">${P.esc(c.act1Title2)}</text>
        <text x="${leftX}" y="548" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 25 : 23}" fill="#655244">${P.esc(c.act1Sub)}</text>

        <!-- Upgraded 3D Clay Friends Cast -->
        <g transform="translate(${leftX + 52}, 658)">
          ${P.drawClayBear(0, 0, 94, true, t * 5)}
          ${P.drawClayBunny(120, 8, 90, Math.sin(t * 4.5) * 6)}
          ${P.drawClayDino(242, 4, 96)}
          ${P.drawClayFiretruck(374, 12, 92)}
          ${P.drawRainbowBasket(500, 14, 86)}
        </g>
        ${pillsSvg}
      </g>

      <g transform="translate(1364, 420) scale(${(0.86 + 0.14 * tvPop).toFixed(3)}) translate(-1364, -420)" opacity="${clamp01(tvPop)}">
        ${drawSmartTv25D(968, 154, 808, 486)}
      </g>
      ${P.drawTabletTouch25D({
        cx: 1126,
        cy: 758 + Math.sin(t * 2.3 + 0.4) * 5,
        w: 282,
        h: 188,
        scale: P.easeOutBack(P.progress(t, 0.36, 0.72)),
        tiltDeg: -6,
        tapActive: okPressed,
        tapPulse: pressPulse,
      })}
      ${P.drawPhoneTouch25D({
        cx: 1438,
        cy: 790 + Math.sin(t * 2.5 + 1.1) * 5,
        w: 196,
        h: 102,
        scale: P.easeOutBack(P.progress(t, 0.42, 0.72)),
        tiltDeg: 5,
        tapActive: okPressed,
      })}
      ${P.drawRemoteController25D({
        cx: 1724,
        cy: 758 + Math.sin(t * 2.6 + 1) * 6,
        scale: 0.86 * P.easeOutBack(P.progress(t, 0.48, 0.7)),
        tiltDeg: -12,
        activeBtn: okPressed && t < 3.1 ? 'OK' : null,
        pressPulse,
      })}
    </g>`;
  } else {
    const titleSize = lang === 'zh' ? 58 : 47;
    const pillY = 1236;
    const pillFs = lang === 'zh' ? 19 : 17;
    const pillWidths = c.act1Pills.map((p) => measureDotPillWidth(p.text, pillFs, 14));
    const totalW = pillWidths.reduce((a, b) => a + b, 0) + 10 * 2;
    let curX = (w - totalW) / 2;
    let pillsSvg = '';
    c.act1Pills.forEach((p, idx) => {
      const pw = pillWidths[idx];
      const cx = curX + pw / 2;
      pillsSvg += drawDotPillBadge({
        cx,
        cy: pillY,
        dotColor: p.dot,
        text: p.text,
        fontSize: pillFs,
        borderColor: p.dot,
        padX: 14,
        padY: 10,
      });
      curX += pw + 10;
    });

    return `
    <g>
      <g transform="translate(0, ${((1 - enter) * -32).toFixed(1)})" opacity="${enter.toFixed(3)}">
        <g filter="url(#shadowMd)">
          <rect x="${w / 2 - 56}" y="100" width="112" height="112" rx="30" fill="#FFFBF2" stroke="#FFB703" stroke-width="4"/>
          <clipPath id="logoClip1V"><rect x="${w / 2 - 48}" y="108" width="96" height="96" rx="24"/></clipPath>
          <image href="${P.LOGO_URI}" x="${w / 2 - 48}" y="108" width="96" height="96" clip-path="url(#logoClip1V)"/>
        </g>
        ${P.drawPillBadge({
          cx: w / 2,
          cy: 252,
          text: c.brandBadge,
          fontSize: 19.5,
          bg: '#FFF6DC',
          fg: '#8C5811',
          borderColor: '#FFB703',
          padX: 24,
          padY: 10,
        })}
        <text x="${w / 2}" y="352" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#3B2C24">${P.esc(c.act1Title1)}</text>
        <text x="${w / 2}" y="${352 + titleSize * 1.24}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#2B875C">${P.esc(c.act1Title2)}</text>
        <text x="${w / 2}" y="490" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 23.5 : 20.5}" fill="#655244">${P.esc(c.act1Sub)}</text>
      </g>

      <g transform="translate(540, 804) scale(${(0.86 + 0.14 * tvPop).toFixed(3)}) translate(-540, -804)">
        ${drawSmartTv25D(96, 526, 888, 516)}
      </g>

      ${pillsSvg}

      ${P.drawClayBear(148, 1618, 108, true, t * 5)}
      ${P.drawTabletTouch25D({
        cx: 356,
        cy: 1528 + Math.sin(t * 2.3 + 0.4) * 5,
        w: 274,
        h: 184,
        scale: 0.96 * P.easeOutBack(P.progress(t, 0.38, 0.7)),
        tiltDeg: -6,
        tapActive: okPressed,
        tapPulse: pressPulse,
      })}
      ${P.drawPhoneTouch25D({
        cx: 604,
        cy: 1564 + Math.sin(t * 2.5 + 1.1) * 5,
        w: 188,
        h: 98,
        scale: 0.96 * P.easeOutBack(P.progress(t, 0.44, 0.7)),
        tiltDeg: 5,
        tapActive: okPressed,
      })}
      ${P.drawRemoteController25D({
        cx: 812,
        cy: 1526 + Math.sin(t * 2.5) * 6,
        scale: 0.84 * P.easeOutBack(P.progress(t, 0.48, 0.7)),
        tiltDeg: -10,
        activeBtn: okPressed && t < 3.1 ? 'OK' : null,
        pressPulse,
      })}
      ${P.drawClayBunny(942, 1624, 106, Math.sin(t * 4.5) * 6)}
    </g>`;
  }
}

// ==================== ACT 2 (5.0s – 10.5s): Today's Stage × 3x3 9-Island Grid + External Space Island Pager ====================
function renderAct2({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 5.0;
  const enter = P.easeOutCubic(P.progress(localT, 0, 0.65));

  // Focus choreography across Today's Stage (-1) -> Color (0) -> Animal (3) -> Dino (5) -> Weather (7) -> External Space Island Pager (9)
  let focusTarget = -1;
  let activeBtn = null;
  let pressPulse = 0;
  if (t >= 9.65) {
    focusTarget = 9; // External Island Pager
    activeBtn = 'DOWN';
    pressPulse = P.easeOutCubic(P.progress(t, 9.65, 0.50));
  } else if (t >= 8.80) {
    focusTarget = 7; // Weather Island
    activeBtn = 'RIGHT';
    pressPulse = P.easeOutCubic(P.progress(t, 8.80, 0.50));
  } else if (t >= 7.95) {
    focusTarget = 5; // Dino Island
    activeBtn = 'DOWN';
    pressPulse = P.easeOutCubic(P.progress(t, 7.95, 0.50));
  } else if (t >= 7.05) {
    focusTarget = 3; // Animal Island
    activeBtn = 'DOWN';
    pressPulse = P.easeOutCubic(P.progress(t, 7.05, 0.50));
  } else if (t >= 6.15) {
    focusTarget = 0; // Color Island
    activeBtn = 'RIGHT';
    pressPulse = P.easeOutCubic(P.progress(t, 6.15, 0.50));
  } else if (t >= 5.35) {
    focusTarget = -1;
    activeBtn = 'OK';
    pressPulse = P.easeOutCubic(P.progress(t, 5.35, 0.55));
  }

  function drawHeroTheaterCard(x, y, cw, ch, focused) {
    const lift = focused ? -6 : 0;
    const scallopCount = 6;
    const sw = cw / scallopCount;
    let scallops = '';
    for (let i = 0; i < scallopCount; i++) {
      scallops += `<circle cx="${(x + sw * (i + 0.5)).toFixed(1)}" cy="${(y + lift + 8).toFixed(1)}" r="${(sw * 0.52).toFixed(1)}" fill="${i % 2 === 0 ? '#F2735B' : '#D6533D'}" opacity="0.90"/>`;
    }
    const clipId = `heroStageClip_${isVertical ? 'v' : 'h'}`;
    const centerStageY = y + lift + ch * 0.53;
    const stripY = y + lift + ch - 42;
    const stepsText = c.stepsShort.join(' ▸ ');
    const stepsFs = isVertical ? 15.5 : 15;
    const stepsPillW = P.measurePillWidth(stepsText, stepsFs, 14);
    const leftBadgeW = P.measurePillWidth(c.stageBadge, 17, 16);

    const mystTextW = P.estimateTextWidth(c.mysterySticker, 16);
    const mystW = mystTextW + 66;
    const mystX = x + cw - 20 - mystW;
    const mystY = y + lift + 32;
    const hatchAnim = 0.55 + 0.45 * Math.sin(t * 2.8);

    const inner = `
      <defs>
        <clipPath id="${clipId}">
          <rect x="${x}" y="${y + lift}" width="${cw}" height="${ch}" rx="36"/>
        </clipPath>
      </defs>
      <g clip-path="url(#${clipId})">
        ${scallops}
        ${P.drawSunburst(x + cw * 0.52, y + lift + ch * 0.47, Math.min(cw, ch) * 0.36, 12, t * 18, '#FFC300', 0.22)}
        <ellipse cx="${x + cw * 0.5}" cy="${y + lift + ch * 0.72}" rx="${cw * 0.40}" ry="${ch * 0.12}" fill="#E5B67E" opacity="0.55"/>

        ${P.drawPillBadge({
          cx: x + 20 + leftBadgeW / 2,
          cy: y + lift + 52,
          text: c.stageBadge,
          fontSize: 17,
          bg: '#FF8C42',
          fg: '#FFFFFF',
          borderColor: '#FFFFFF',
          borderWidth: 3,
          padX: 16,
          padY: 7,
        })}

        <g filter="url(#shadowSm)">
          <rect x="${mystX.toFixed(1)}" y="${mystY.toFixed(1)}" width="${mystW.toFixed(1)}" height="38" rx="19" fill="#FFF5D6" stroke="#FFC300" stroke-width="2.8"/>
          <g transform="translate(${(mystX + 24).toFixed(1)}, ${(mystY + 20).toFixed(1)}) rotate(${(Math.sin(t * 4) * 5).toFixed(1)})">
            <rect x="-10" y="-2" width="20" height="11" rx="3" fill="#C83B46" stroke="#F6C445" stroke-width="2"/>
            <rect x="-11" y="-9" width="22" height="8" rx="4" fill="#EF5E68" stroke="#F6C445" stroke-width="2"/>
            <rect x="-3" y="-4" width="6" height="5" rx="1.5" fill="#FFE169"/>
          </g>
          <text x="${(mystX + 43).toFixed(1)}" y="${(mystY + 25).toFixed(1)}" font-family="${P.FONT_STACK}" font-weight="800" font-size="16" fill="#8A5416">${P.esc(c.mysterySticker)}</text>
        </g>

        ${P.drawClayBear(x + cw * 0.20, centerStageY + 12, isVertical ? 104 : 118, true, t * 5.2)}
        ${P.drawHatchingDinoEgg(x + cw * 0.52, centerStageY + 4, isVertical ? 132 : 156, hatchAnim)}

        <g transform="translate(${(x + cw * 0.84).toFixed(1)}, ${(centerStageY + 10).toFixed(1)}) scale(${(1 + 0.06 * Math.sin(t * 5)).toFixed(3)})">
          <circle cx="0" cy="0" r="35" fill="#FF8C42" stroke="#FFFFFF" stroke-width="4.5"/>
          <polygon points="-9,-15 17,0 -9,15" fill="#FFFFFF"/>
        </g>

        <rect x="${x}" y="${y + lift + ch - 80}" width="${cw}" height="80" fill="${focused ? '#FF8C42' : '#FFFDF8'}"/>
        <text x="${x + 22}" y="${stripY + 7}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 24 : 23}" fill="${focused ? '#FFFFFF' : '#3B2C24'}">${P.esc(c.stageLessonTitle)}</text>
        ${P.drawPillBadge({
          cx: x + cw - 18 - stepsPillW / 2,
          cy: stripY,
          text: stepsText,
          fontSize: stepsFs,
          bg: focused ? '#FFF6E5' : '#F5EDE0',
          fg: '#3B2C24',
          borderColor: '#FFB703',
          borderWidth: 2,
          padX: 14,
          padY: 6,
          shadow: false,
        })}
      </g>`;

    return P.drawToyCard25D({
      x,
      y: y + lift,
      w: cw,
      h: ch,
      rx: 36,
      fill: 'url(#warmStageFace)',
      depthColor: '#E09600',
      depthOffset: 13,
      focused,
      focusColor: '#FFB703',
      shadow: 'shadowLg',
      children: inner,
    });
  }

  const islandThemes = [
    { main: '#FF6B6B', depth: '#D94A4A', drawIcon: (cx, cy, s) => P.drawRainbowBasket(cx, cy, s) },
    {
      main: '#38B6E8',
      depth: '#1F8BB8',
      drawIcon: (cx, cy, s) => `
        ${P.drawClaySheep(cx - s * 0.10, cy, s * 0.94)}
        <g transform="translate(${(cx + s * 0.42).toFixed(1)}, ${(cy - s * 0.08).toFixed(1)})">
          <rect x="-16" y="-15" width="32" height="30" rx="9" fill="#FFB703" stroke="#FFFFFF" stroke-width="2.2"/>
          <text x="0" y="6" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="16" fill="#3B2C24">10</text>
        </g>`,
    },
    {
      main: '#9370DB',
      depth: '#6B4BB0',
      drawIcon: (cx, cy, s) => `
        ${P.drawClayBear(cx - s * 0.12, cy + 4, s * 0.92, true, t * 4)}
        <g transform="translate(${(cx + s * 0.42).toFixed(1)}, ${(cy + 4).toFixed(1)})">
          <polygon points="0,-20 -16,8 16,8" fill="#FF6B6B" stroke="#FFFFFF" stroke-width="2"/>
          <rect x="-13" y="10" width="26" height="21" rx="5" fill="#FFD166" stroke="#FFFFFF" stroke-width="2"/>
        </g>`,
    },
    { main: '#3E9C66', depth: '#286E46', drawIcon: (cx, cy, s) => P.drawClayLion(cx, cy + 2, s * 0.98) },
    { main: '#E85D3F', depth: '#B53B22', drawIcon: (cx, cy, s) => P.drawClayFiretruck(cx, cy + 4, s * 1.02) },
    { main: '#56A84B', depth: '#397831', drawIcon: (cx, cy, s) => P.drawClayDino(cx, cy + 4, s * 1.04) },
    { main: '#F27D3B', depth: '#B8551D', drawIcon: (cx, cy, s) => P.drawClayGarden(cx, cy + 2, s * 1.02) },
    { main: '#38A3D1', depth: '#227296', drawIcon: (cx, cy, s) => P.drawClayWeather(cx, cy + 4, s * 1.04) },
    {
      main: '#F08A5D',
      depth: '#C7653B',
      drawIcon: (cx, cy, s) => `
        ${P.drawClayDrum(cx, cy + 4, s * 0.96)}
        <text x="${(cx - s * 0.48).toFixed(1)}" y="${(cy - s * 0.22 + Math.sin(t * 5) * 3).toFixed(1)}" font-family="${P.FONT_STACK}" font-weight="900" font-size="18" fill="#E06D3B">♪</text>
        <text x="${(cx + s * 0.38).toFixed(1)}" y="${(cy - s * 0.25 + Math.cos(t * 5) * 3).toFixed(1)}" font-family="${P.FONT_STACK}" font-weight="900" font-size="18" fill="#FFB703">♫</text>`,
    },
  ];

  function drawCompactIslandTile(idx, x, y, iw, ih) {
    const focused = focusTarget === idx;
    const pop = P.springPop(P.progress(localT, 0.08 + idx * 0.045, 0.62));
    const theme = islandThemes[idx];
    const info = c.islands[idx];
    const lift = (focused ? -8 : 0) + Math.sin(t * 2.4 + idx * 0.9) * 2.5;
    const scale = focused ? 1.045 : 1.0;
    const cx = x + iw / 2;
    const cy = y + ih / 2;
    const tintTop = P.mixHex(theme.main, '#FFFFFF', focused ? 0.74 : 0.86);
    const cntW = P.measurePillWidth(info.count, 13.5, 10);
    const nameFs = lang === 'en' ? 19 : 21;

    const children = `
      <rect x="${x + 3}" y="${y + lift + 3}" width="${iw - 6}" height="${ih - 52}" rx="22" fill="${tintTop}" opacity="0.72"/>
      ${P.drawPillBadge({
        cx: x + iw - 12 - cntW / 2,
        cy: y + lift + 23,
        text: info.count,
        fontSize: 13.5,
        bg: '#FFFFFF',
        fg: '#3B2C24',
        borderColor: theme.main,
        borderWidth: 2,
        padX: 10,
        padY: 3.5,
        shadow: false,
      })}
      ${theme.drawIcon(cx, y + lift + (ih - 48) * 0.54, Math.min(iw, ih) * 0.56)}
      <rect x="${x + 3}" y="${y + lift + ih - 48}" width="${iw - 6}" height="45" rx="18" fill="${focused ? theme.main : '#FFFFFF'}"/>
      <text x="${cx}" y="${y + lift + ih - 18}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${nameFs}" fill="${focused ? '#FFFFFF' : '#3B2C24'}">${P.esc(info.name)}</text>
    `;

    return `
    <g transform="translate(${cx}, ${cy}) scale(${(pop * scale).toFixed(3)}) translate(${-cx}, ${-cy})">
      ${P.drawToyCard25D({
        x,
        y: y + lift,
        w: iw,
        h: ih,
        rx: 24,
        depthColor: theme.depth,
        depthOffset: 8,
        focused,
        focusColor: '#FFB703',
        shadow: 'shadowSm',
        children,
      })}
    </g>`;
  }

  function drawExternalIslandPagerBar(cx, cy, showTouchTap = false, tapScale = 1) {
    const focused = focusTarget === 9;
    const hBar = 54;
    const p1W = P.measurePillWidth(c.pagerText, 16.5, 16);
    const extFs = lang === 'zh' ? 18 : 17;
    const extTextW = P.estimateTextWidth(c.pagerExt, extFs);
    const contentW = p1W + 94 + extTextW;
    const barW = contentW + 40;
    const x = cx - barW / 2;
    const y = cy - hBar / 2;
    const innerLeft = cx - contentW / 2;
    const children = `
      ${P.drawPillBadge({
        cx: innerLeft + p1W / 2,
        cy,
        text: c.pagerText,
        fontSize: 16.5,
        bg: focused ? '#43B581' : '#EFF9F3',
        fg: focused ? '#FFFFFF' : '#2B875C',
        borderColor: '#43B581',
        borderWidth: 2.5,
        padX: 16,
        padY: 6,
        shadow: false,
      })}
      <circle cx="${innerLeft + p1W + 16}" cy="${cy}" r="5.5" fill="#43B581"/>
      <circle cx="${innerLeft + p1W + 32}" cy="${cy}" r="4.5" fill="#5C6BC0"/>
      ${P.drawClayRocket(innerLeft + p1W + 64, cy + 1, 36)}
      <text x="${innerLeft + p1W + 90}" y="${cy + 6}" font-family="${P.FONT_STACK}" font-weight="800" font-size="${extFs}" fill="#3949AB">${P.esc(c.pagerExt)}</text>
    `;
    const cardSvg = P.drawToyCard25D({
      x,
      y,
      w: barW,
      h: hBar,
      rx: 27,
      depthColor: focused ? '#3949AB' : '#C8D6E5',
      depthOffset: 6,
      focused,
      focusColor: '#FFB703',
      shadow: 'shadowSm',
      children,
    });
    const tapSvg = showTouchTap
      ? P.drawTouchHandBadge(innerLeft + p1W - 4, cy + 20, 0.90, tapScale)
      : '';
    return cardSvg + tapSvg;
  }

  if (!isVertical) {
    const iw = 258;
    const ih = 180;
    const gapX = 24;
    const gapY = 20;
    const gridX = 752;
    const gridY = 228;
    let gridSvg = '';
    for (let i = 0; i < 9; i++) {
      const col = i % 3;
      const row = Math.floor(i / 3);
      gridSvg += drawCompactIslandTile(i, gridX + col * (iw + gapX), gridY + row * (ih + gapY), iw, ih);
    }
    const gridW = iw * 3 + gapX * 2;
    let touchBadge2H = '';
    if (focusTarget >= 0 && focusTarget < 9) {
      const fCol = focusTarget % 3;
      const fRow = Math.floor(focusTarget / 3);
      const tx = gridX + fCol * (iw + gapX) + iw - 28;
      const ty = gridY + fRow * (ih + gapY) + ih - 24;
      touchBadge2H = P.drawTouchHandBadge(tx, ty, 0.94, 1 - 0.1 * (1 - pressPulse));
    }
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 58, eyebrow: c.act2Eyebrow, title: c.act2Title, sub: c.act2Sub, isVertical, lang, enterP: enter })}
      ${drawHeroTheaterCard(88, 228, 632, 666, focusTarget === -1)}
      ${gridSvg}
      ${drawExternalIslandPagerBar(gridX + gridW / 2, 864, focusTarget === 9, 1 - 0.1 * (1 - pressPulse))}
      ${touchBadge2H}
      ${P.drawRemoteController25D({
        cx: 1748,
        cy: 566,
        scale: 0.82,
        tiltDeg: -8,
        activeBtn,
        pressPulse,
      })}
    </g>`;
  } else {
    const iw = 294;
    const ih = 184;
    const gapX = 23;
    const gapY = 20;
    const gridX = 76;
    const gridY = 668;
    let gridSvg = '';
    for (let i = 0; i < 9; i++) {
      const col = i % 3;
      const row = Math.floor(i / 3);
      gridSvg += drawCompactIslandTile(i, gridX + col * (iw + gapX), gridY + row * (ih + gapY), iw, ih);
    }
    let touchBadge2V = '';
    if (focusTarget >= 0 && focusTarget < 9) {
      const fCol = focusTarget % 3;
      const fRow = Math.floor(focusTarget / 3);
      const tx = gridX + fCol * (iw + gapX) + iw - 26;
      const ty = gridY + fRow * (ih + gapY) + ih - 22;
      touchBadge2V = P.drawTouchHandBadge(tx, ty, 0.96, 1 - 0.1 * (1 - pressPulse));
    }
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 88, eyebrow: c.act2Eyebrow, title: c.act2Title, sub: c.act2Sub, isVertical, lang, enterP: enter })}
      ${drawHeroTheaterCard(76, 272, 928, 366, focusTarget === -1)}
      ${gridSvg}
      ${drawExternalIslandPagerBar(540, 1318, focusTarget === 9, 1 - 0.1 * (1 - pressPulse))}
      ${touchBadge2V}
      ${P.drawClayBear(174, 1660, 120, true, t * 5)}
      ${P.drawTabletTouch25D({
        cx: 540,
        cy: 1648,
        w: 244,
        h: 164,
        scale: 0.92,
        tiltDeg: -4,
        tapActive: true,
        tapPulse: pressPulse,
      })}
      ${P.drawRemoteController25D({
        cx: 856,
        cy: 1644,
        scale: 0.72,
        tiltDeg: -10,
        activeBtn,
        pressPulse,
      })}
    </g>`;
  }
}

// ==================== ACT 3 (10.5s – 16.0s): 4 Age Tiers x 30 Days = 120-Day Spiral Path ====================
function renderAct3({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 10.5;
  const enter = P.easeOutCubic(P.progress(localT, 0, 0.6));

  const mStage = localT < 1.65 ? 0 : localT < 3.35 ? 1 : 2;
  const solved = localT >= 3.85;
  const solvePop = solved ? P.springPop(P.progress(localT, 3.85, 0.55)) : 0;

  function drawTierCard(idx, x, y, cw, ch) {
    const tr = c.tiers[idx];
    const pop = P.springPop(P.progress(localT, 0.18 + idx * 0.22, 0.68));
    const cx = x + cw / 2;
    const cy = y + ch / 2;
    const soft = P.mixHex(tr.color, '#FFFFFF', 0.85);
    const agePillW = P.measurePillWidth(tr.age, 18, 16);
    const daysPillW = P.measurePillWidth(tr.days, 14.5, 12);

    const children = `
      <rect x="${x + 4}" y="${y + 4}" width="${cw - 8}" height="60" rx="24" fill="${soft}"/>
      ${P.drawPillBadge({
        cx: x + 16 + agePillW / 2,
        cy: y + 34,
        text: tr.age,
        fontSize: 18,
        bg: tr.color,
        fg: '#FFFFFF',
        borderColor: '#FFFFFF',
        borderWidth: 2.5,
        padX: 16,
        padY: 6.5,
        shadow: false,
      })}
      ${P.drawPillBadge({
        cx: x + cw - 16 - daysPillW / 2,
        cy: y + 34,
        text: tr.days,
        fontSize: 14.5,
        bg: '#FFFFFF',
        fg: tr.depth,
        borderColor: P.mixHex(tr.color, '#FFFFFF', 0.45),
        borderWidth: 2,
        padX: 12,
        padY: 5,
        shadow: false,
      })}
      <text x="${x + 22}" y="${y + 108}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 28 : 27}" fill="#3B2C24">${P.esc(tr.name)}</text>
      <text x="${x + 22}" y="${y + 144}" font-family="${P.FONT_STACK}" font-weight="800" font-size="18" fill="${tr.depth}">${P.esc(tr.meta)}</text>
      <text x="${x + 22}" y="${y + 182}" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 18 : 16.8}" fill="#655244">${P.esc(tr.desc)}</text>
    `;
    return `
    <g transform="translate(${cx}, ${cy}) scale(${pop.toFixed(3)}) translate(${-cx}, ${-cy})" opacity="${clamp01(pop)}">
      ${P.drawToyCard25D({
        x,
        y,
        w: cw,
        h: ch,
        rx: 28,
        depthColor: tr.depth,
        depthOffset: 11,
        focused: idx === Math.min(3, Math.floor(localT * 0.85)),
        focusColor: tr.color,
        children,
      })}
    </g>`;
  }

  function drawMontessoriCard(x, y, cw, ch) {
    const bounceY = Math.sin(t * 7.2) * 6;
    const mFs = isVertical ? 15 : 18.5;
    const mPadX = isVertical ? 13 : 20;
    const mLabels = c.montessoriStages.map((st, idx) => {
      const done = idx < mStage || (idx === 2 && solved);
      return done ? `✓ ${st}` : st;
    });
    const mWidths = mLabels.map((lbl) => P.measurePillWidth(lbl, mFs, mPadX));
    const mGap = isVertical ? 22 : 56;
    const mTotalW = mWidths.reduce((a, b) => a + b, 0) + mGap * 2;
    let mCurX = x + (cw - mTotalW) / 2;
    const stepPills = mLabels
      .map((lbl, idx) => {
        const active = idx === mStage && !solved;
        const done = idx < mStage || (idx === 2 && solved);
        const pw = mWidths[idx];
        const px = mCurX + pw / 2;
        mCurX += pw + mGap;
        return P.drawPillBadge({
          cx: px,
          cy: y + 46,
          text: lbl,
          fontSize: mFs,
          bg: active ? '#FFB703' : done ? '#43B581' : '#F4ECE0',
          fg: active ? '#3B2C24' : done ? '#FFFFFF' : '#776355',
          borderColor: active ? '#3B2C24' : done ? '#2B875C' : '#E2D3B8',
          borderWidth: 2.5,
          padX: mPadX,
          padY: 8,
          shadow: active,
        });
      })
      .join('');

    const slotW = isVertical ? 216 : 236;
    const slotH = isVertical ? 164 : 162;
    const slotY = y + (isVertical ? 176 : 184);
    const centers = [x + cw * 0.24, x + cw * 0.50, x + cw * 0.76];
    const distractorOp = mStage === 0 ? '0.45' : mStage === 1 ? '0.56' : solved ? '0.52' : '0.92';

    let topAppleBadge = '';
    if (mStage === 0) {
      topAppleBadge = P.drawPillBadge({
        cx: centers[1],
        cy: slotY - 24,
        text: c.watchTag,
        fontSize: 16.5,
        bg: '#FFF6DC',
        fg: '#9A6212',
        borderColor: '#FFB703',
        borderWidth: 2.5,
        padX: 16,
        padY: 5,
      });
    } else if (mStage === 1) {
      topAppleBadge = `<g transform="translate(0, ${bounceY.toFixed(1)})">
        ${P.drawPillBadge({
          cx: centers[1],
          cy: slotY - 24,
          text: c.tryArrow,
          fontSize: 17,
          bg: '#FFB703',
          fg: '#3B2C24',
          borderColor: '#FFFFFF',
          borderWidth: 2.5,
          padX: 18,
          padY: 5,
        })}
      </g>`;
    } else if (solved) {
      topAppleBadge = `
      ${P.drawPillBadge({
        cx: centers[1],
        cy: slotY - 24,
        text: c.solvedTag,
        fontSize: 17.5,
        bg: '#43B581',
        fg: '#FFFFFF',
        borderColor: '#FFFFFF',
        borderWidth: 2.5,
        padX: 18,
        padY: 5,
      })}
      ${P.drawFourPointSparkle(centers[1] - slotW * 0.54, slotY + 18, 15 * solvePop, '#FFC300', 0.95)}
      ${P.drawFourPointSparkle(centers[1] + slotW * 0.54, slotY + 22, 16 * solvePop, '#FFC300', 0.95)}
      ${P.drawFourPointSparkle(centers[1] + slotW * 0.48, slotY + slotH - 18, 12 * solvePop, '#43B581', 0.9)}`;
    }

    const children = `
      ${stepPills}
      <text x="${x + cw / 2}" y="${y + 108}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="800" font-size="${isVertical ? 22 : 24}" fill="#3B2C24">${P.esc(c.montessoriPrompts[mStage])}</text>

      <g opacity="${distractorOp}">
        <rect x="${centers[0] - slotW / 2}" y="${slotY}" width="${slotW}" height="${slotH}" rx="26" fill="#F6EFE2" stroke="#E2D3B8" stroke-width="3"/>
        ${P.drawClayPear(centers[0], slotY + slotH * 0.55, 41)}
      </g>

      <g transform="translate(${centers[1]}, ${slotY + slotH / 2}) scale(${(1 + 0.07 * solvePop).toFixed(3)}) translate(${-centers[1]}, ${-(slotY + slotH / 2)})">
        <rect x="${centers[1] - slotW / 2}" y="${slotY}" width="${slotW}" height="${slotH}" rx="26" fill="#FFF9E6" stroke="${solved ? '#43B581' : '#FFB703'}" stroke-width="6" filter="url(#glowGold)"/>
        ${P.drawClayApple(centers[1], slotY + slotH * 0.56, 44)}
        ${topAppleBadge}
        ${mStage === 2 ? P.drawTouchHandBadge(centers[1] + slotW * 0.36, slotY + slotH * 0.80, 0.94, solved ? 0.90 : 1.0) : ''}
      </g>

      <g opacity="${distractorOp}">
        <rect x="${centers[2] - slotW / 2}" y="${slotY}" width="${slotW}" height="${slotH}" rx="26" fill="#F6EFE2" stroke="#E2D3B8" stroke-width="3"/>
        ${P.drawClayBlueberries(centers[2], slotY + slotH * 0.54, 42)}
      </g>
    `;

    return P.drawToyCard25D({
      x,
      y,
      w: cw,
      h: ch,
      rx: 34,
      depthColor: '#D8C39E',
      depthOffset: 12,
      shadow: 'shadowLg',
      children,
    });
  }

  if (!isVertical) {
    const cw = 398;
    const ch = 212;
    const gap = 34;
    const startX = (w - (cw * 4 + gap * 3)) / 2;
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 58, eyebrow: c.act3Eyebrow, title: c.act3Title, sub: c.act3Sub, isVertical, lang, enterP: enter })}
      <path d="M ${startX + cw * 0.5} 372 L ${startX + cw * 1.5 + gap} 356 L ${startX + cw * 2.5 + gap * 2} 340 L ${startX + cw * 3.5 + gap * 3} 324" fill="none" stroke="#FFB703" stroke-width="5" stroke-dasharray="12 10" opacity="0.55"/>
      ${drawTierCard(0, startX + (cw + gap) * 0, 266, cw, ch)}
      ${drawTierCard(1, startX + (cw + gap) * 1, 250, cw, ch)}
      ${drawTierCard(2, startX + (cw + gap) * 2, 234, cw, ch)}
      ${drawTierCard(3, startX + (cw + gap) * 3, 218, cw, ch)}
      ${drawMontessoriCard(210, 526, 1500, 384)}
    </g>`;
  } else {
    const cw = 446;
    const ch = 224;
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 92, eyebrow: c.act3Eyebrow, title: c.act3Title, sub: c.act3Sub, isVertical, lang, enterP: enter })}
      ${drawTierCard(0, 76, 312, cw, ch)}
      ${drawTierCard(1, 558, 312, cw, ch)}
      ${drawTierCard(2, 76, 572, cw, ch)}
      ${drawTierCard(3, 558, 572, cw, ch)}
      ${drawMontessoriCard(76, 860, 928, 392)}
      <g transform="translate(0, 1315)">
        ${P.drawClayLion(210, 185, 134)}
        ${P.drawScallopedStickerMedal({ cx: 540, cy: 175, r: 94, accentColor: '#56A84B', iconType: 'dino', label: lang === 'zh' ? '零挫败温柔引导' : 'Zero-Stress Hints', scale: 1, rotDeg: Math.sin(t * 2) * 4 })}
        ${P.drawClaySheep(870, 190, 134)}
      </g>
    </g>`;
  }
}

// ==================== ACT 4 (16.0s – 21.5s): 15 Interactive Theater Engines (6-Card Showcase) ====================
function renderAct4({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 16.0;
  const enter = P.easeOutCubic(P.progress(localT, 0, 0.55));
  const mixDone = t >= 17.20;
  const mixP = P.easeInOutCubic(P.progress(t, 16.65, 0.75));
  const boatSnap = P.easeOutBack(P.progress(t, 17.85, 0.75));
  const dinoHatchP = P.easeOutBack(P.progress(t, 18.65, 0.85));

  const accentsList = [
    { main: '#FF8C42', depth: '#D46822' },
    { main: '#38B6E8', depth: '#1F8BB8' },
    { main: '#9370DB', depth: '#6B4BB0' },
    { main: '#56A84B', depth: '#397831' },
    { main: '#E85D3F', depth: '#B53B22' },
    { main: '#38A3D1', depth: '#227296' },
  ];

  function drawEngineCard(idx, x, y, cw, ch) {
    const info = c.engines[idx];
    const accents = accentsList[idx];
    const pop = P.springPop(P.progress(localT, 0.08 + idx * 0.08, 0.65));
    const cx = x + cw / 2;
    const cy = y + ch / 2;

    const stageX = x + 18;
    const stageY = y + 128;
    const stageW = cw - 36;
    const stageH = ch - 146;
    const artCx = stageX + stageW / 2;
    const artCy = stageY + stageH * 0.54;
    const stageTint = P.mixHex(accents.main, '#FFFDF8', 0.90);

    let stageArt = '';
    if (idx === 0) {
      // 1. Color Mixing Cauldron
      const liqCol = P.mixHex('#EF5B5B', '#FF8C42', mixP);
      const bLift = (t * 34) % 26;
      stageArt = `
      <g transform="translate(${artCx.toFixed(1)}, ${(artCy + 10).toFixed(1)}) scale(0.84)">
        <g transform="translate(-88, -66) rotate(40)">
          <rect x="-6" y="-32" width="12" height="10" rx="3" fill="#B5835A"/>
          <rect x="-15" y="-23" width="30" height="44" rx="10" fill="#EF5B5B" stroke="#FFFFFF" stroke-width="3"/>
        </g>
        <g transform="translate(88, -66) rotate(-40)">
          <rect x="-6" y="-32" width="12" height="10" rx="3" fill="#B5835A"/>
          <rect x="-15" y="-23" width="30" height="44" rx="10" fill="#FFD166" stroke="#FFFFFF" stroke-width="3"/>
        </g>
        <line x1="-60" y1="-44" x2="-22" y2="-8" stroke="#EF5B5B" stroke-width="7" stroke-linecap="round"/>
        <line x1="60" y1="-44" x2="22" y2="-8" stroke="#FFD166" stroke-width="7" stroke-linecap="round"/>
        ${P.drawClaySphere(-16, -18 - bLift, 9.5, liqCol)}
        ${P.drawClaySphere(18, -12 - ((bLift + 13) % 26), 12, '#FFB703')}
        ${P.drawGroundShadow(0, 66, 82, 14, 0.18)}
        <circle cx="-72" cy="20" r="11" fill="none" stroke="#F6C445" stroke-width="4.5"/>
        <circle cx="72" cy="20" r="11" fill="none" stroke="#F6C445" stroke-width="4.5"/>
        <rect x="-70" y="-8" width="140" height="68" rx="32" fill="#3D314A" stroke="#F6C445" stroke-width="4.5"/>
        <ellipse cx="0" cy="-8" rx="64" ry="16" fill="${liqCol}" stroke="#F6C445" stroke-width="3.5"/>
        ${mixDone ? P.drawFourPointSparkle(0, -48, 17, '#FFC300', 1) : ''}
      </g>`;
    } else if (idx === 1) {
      // 2. Make-10 Frog Captain Boat
      let slots = '';
      for (let i = 0; i < 10; i++) {
        const col = i % 5;
        const row = Math.floor(i / 5);
        const sx = -62 + col * 36;
        const sy = -28 + row * 30;
        const isInitial7 = i < 7;
        const filled = isInitial7 || boatSnap > 0.35;
        slots += `<rect x="${sx - 14}" y="${sy - 11}" width="28" height="22" rx="6" fill="${filled ? '#E6F9EC' : '#FFF4D6'}" stroke="${isInitial7 ? '#43B581' : '#FFB703'}" stroke-width="2.2"/>`;
        if (filled) slots += P.drawClaySphere(sx, sy, 8.5, isInitial7 ? '#52B788' : '#FFB703');
      }
      stageArt = `
      <g transform="translate(${(artCx + 6).toFixed(1)}, ${(artCy + Math.sin(t * 3.2) * 4).toFixed(1)}) scale(0.92)">
        <g transform="translate(-102, -8)">
          ${P.drawMiniAnimalHead('frog', 0, 0, 17)}
          <rect x="-12" y="-21" width="24" height="7" rx="3.5" fill="#FFFFFF" stroke="#1F4E8C" stroke-width="2"/>
        </g>
        ${slots}
        <path d="M -118 16 L 108 16 L 88 48 L -96 48 Z" fill="#C98A4B" stroke="#8D5B38" stroke-width="3.5" stroke-linejoin="round"/>
        <rect x="-124" y="43" width="242" height="14" rx="7" fill="#38B6E8" opacity="0.88"/>
      </g>`;
    } else if (idx === 2) {
      // 3. 3x3 Animal Treehouse Sudoku + 3-Step Coding Honey Jar
      const gridTypes = ['bear', 'bunny', 'frog', 'frog', 'bear', 'bunny', 'bunny', 'frog', 'bear'];
      let cells = '';
      for (let i = 0; i < 9; i++) {
        const gx = -90 + (i % 3) * 40;
        const gy = -38 + Math.floor(i / 3) * 40;
        const isTarget = i === 8;
        cells += `<rect x="${gx - 17}" y="${gy - 17}" width="34" height="34" rx="9" fill="${isTarget ? '#FFF3C4' : '#FFFBF2'}" stroke="${isTarget ? '#FFB703' : '#C88E55'}" stroke-width="${isTarget ? 3.5 : 2.2}"/>`;
        cells += P.drawMiniAnimalHead(gridTypes[i], gx, gy, 10.5);
      }
      stageArt = `
      <g transform="translate(${artCx.toFixed(1)}, ${(artCy + 2).toFixed(1)})">
        ${cells}
        <g transform="translate(74, -12)">
          ${P.drawPillBadge({ cx: 0, cy: -24, text: '▶ ▼ ▶', fontSize: 15, bg: '#9370DB', fg: '#FFFFFF', borderColor: '#FFFFFF', borderWidth: 2.2, padX: 13, padY: 4 })}
          <rect x="-22" y="8" width="44" height="46" rx="14" fill="#FFB703" stroke="#B56E3B" stroke-width="3.5"/>
          <path d="M -15 12 Q -6 24 0 15 Q 8 26 15 12" fill="#FFE680"/>
          <rect x="-25" y="3" width="50" height="11" rx="5" fill="#B56E3B"/>
        </g>
      </g>`;
    } else if (idx === 3) {
      // 4. Dino World: Cracking Spotted Dino Egg + Friendly Brachiosaurus + Fossil Bone
      stageArt = `
      <g transform="translate(${artCx.toFixed(1)}, ${(artCy + 4).toFixed(1)})">
        ${P.drawClayDino(-86, 4, 112)}
        ${P.drawHatchingDinoEgg(14, 2, 118, clamp01(dinoHatchP))}
        <g transform="translate(102, 14) rotate(-18)">
          <rect x="-24" y="-7" width="48" height="14" rx="7" fill="#F5EDE0" stroke="#C7B299" stroke-width="2.5"/>
          <circle cx="-24" cy="-7" r="9" fill="#F5EDE0" stroke="#C7B299" stroke-width="2"/>
          <circle cx="-24" cy="7" r="9" fill="#F5EDE0" stroke="#C7B299" stroke-width="2"/>
          <circle cx="24" cy="-7" r="9" fill="#F5EDE0" stroke="#C7B299" stroke-width="2"/>
          <circle cx="24" cy="7" r="9" fill="#F5EDE0" stroke="#C7B299" stroke-width="2"/>
        </g>
      </g>`;
    } else if (idx === 4) {
      // 5. Vehicle Town: Rescue Firetruck + 3-Lamp Traffic Signal + Launching Rocket
      const rocketLift = Math.sin(t * 4) * 6;
      stageArt = `
      <g transform="translate(${artCx.toFixed(1)}, ${(artCy + 6).toFixed(1)})">
        ${P.drawClayFiretruck(-68, 4, 118)}
        <!-- 3D Traffic Signal Post -->
        <g transform="translate(26, 2)">
          <rect x="-4" y="18" width="8" height="32" rx="3" fill="#6D7A88"/>
          <rect x="-18" y="-44" width="36" height="68" rx="14" fill="#363945" stroke="#FFFFFF" stroke-width="2.5"/>
          <circle cx="0" cy="-27" r="8" fill="#EF5B5B"/>
          <circle cx="0" cy="-10" r="8" fill="#FFD166"/>
          <circle cx="0" cy="7" r="8.5" fill="#43B581"/>
        </g>
        ${P.drawClayRocket(102, -4 + rocketLift, 96)}
      </g>`;
    } else {
      // 6. Weather, Animal & Garden Science
      stageArt = `
      <g transform="translate(${artCx.toFixed(1)}, ${(artCy + 6).toFixed(1)})">
        ${P.drawClayLion(-96, 2, 106)}
        ${P.drawClayWeather(4, 2, 116)}
        ${P.drawClayGarden(102, 4, 104)}
      </g>`;
    }

    const ls = lang === 'en' ? 0.5 : 0;
    const tagW = P.measurePillWidth(info.tag, 14.5, 15, ls);
    const numBadge = `#${idx + 1}`;
    const children = `
      ${P.drawPillBadge({
        cx: x + 22 + tagW / 2,
        cy: y + 34,
        text: info.tag,
        fontSize: 14.5,
        letterSpacing: ls,
        bg: P.mixHex(accents.main, '#FFFFFF', 0.84),
        fg: accents.depth,
        borderColor: accents.main,
        borderWidth: 2.2,
        padX: 15,
        padY: 4.5,
        shadow: false,
      })}
      <text x="${x + cw - 24}" y="${y + 40}" text-anchor="end" font-family="${P.FONT_STACK}" font-weight="900" font-size="16" fill="${accents.main}">${numBadge}</text>
      <text x="${x + 24}" y="${y + 82}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 26 : 27}" fill="#3B2C24">${P.esc(info.title)}</text>
      <text x="${x + 24}" y="${y + 113}" font-family="${P.FONT_STACK}" font-weight="700" font-size="${isVertical ? 17.5 : 18.5}" fill="#655244">${P.esc(info.desc)}</text>
      <rect x="${stageX}" y="${stageY}" width="${stageW}" height="${stageH}" rx="22" fill="${stageTint}" stroke="${P.mixHex(accents.main, '#E2D3B8', 0.55)}" stroke-width="2"/>
      ${stageArt}
    `;

    const spotIdx = Math.min(5, Math.floor(localT * 1.15));
    return `
    <g transform="translate(${cx}, ${cy}) scale(${pop.toFixed(3)}) translate(${-cx}, ${-cy})" opacity="${clamp01(pop)}">
      ${P.drawToyCard25D({
        x,
        y,
        w: cw,
        h: ch,
        rx: 30,
        depthColor: accents.depth,
        depthOffset: 10,
        focused: idx === spotIdx,
        focusColor: '#FFB703',
        children,
      })}
    </g>`;
  }

  if (!isVertical) {
    const cw = 552;
    const ch = 338;
    const gapX = 28;
    const gapY = 28;
    const startX = (w - (cw * 3 + gapX * 2)) / 2;
    let cards = '';
    for (let i = 0; i < 6; i++) {
      const col = i % 3;
      const row = Math.floor(i / 3);
      cards += drawEngineCard(i, startX + col * (cw + gapX), 222 + row * (ch + gapY), cw, ch);
    }
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 56, eyebrow: c.act4Eyebrow, title: c.act4Title, sub: c.act4Sub, isVertical, lang, enterP: enter })}
      ${cards}
    </g>`;
  } else {
    const cw = 450;
    const ch = 422;
    const gapX = 28;
    const gapY = 26;
    const startX = (w - (cw * 2 + gapX)) / 2;
    let cards = '';
    for (let i = 0; i < 6; i++) {
      const col = i % 2;
      const row = Math.floor(i / 2);
      cards += drawEngineCard(i, startX + col * (cw + gapX), 276 + row * (ch + gapY), cw, ch);
    }
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 84, eyebrow: c.act4Eyebrow, title: c.act4Title, sub: c.act4Sub, isVertical, lang, enterP: enter })}
      ${cards}
    </g>`;
  }
}

// ==================== ACT 5 (21.5s – 26.2s): 17 Stickers Chest, 3x10 30-Day Parent Map & 2,967 Voice Packs ====================
function renderAct5({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 21.5;
  const enter = P.easeOutCubic(P.progress(localT, 0, 0.55));
  const opened = t >= 22.50;
  const openP = P.springPop(P.progress(t, 22.48, 0.68));
  const rockDeg = !opened ? Math.sin(t * 22) * 7 * P.progress(t, 21.7, 0.7) : 0;

  function drawChestStageCard(x, y, cw, ch) {
    const chestCx = x + cw * 0.48;
    const chestCy = y + ch * 0.65;

    const stickerSpecs = [
      { icon: 'bunny', col: '#52B788', dx: -cw * 0.37, dy: -ch * 0.21, rot: -10 },
      { icon: 'lion', col: '#3E9C66', dx: -cw * 0.185, dy: -ch * 0.34, rot: -5 },
      { icon: 'dino', col: '#56A84B', dx: 0, dy: -ch * 0.42, rot: 0 },
      { icon: 'firetruck', col: '#E85D3F', dx: cw * 0.185, dy: -ch * 0.34, rot: 6 },
      { icon: 'weather', col: '#38A3D1', dx: cw * 0.37, dy: -ch * 0.21, rot: 11 },
    ];

    let flyingStickers = '';
    let confetti = '';
    if (opened) {
      const burstT = t - 22.50;
      const confettiCols = ['#FF6B6B', '#FFC300', '#43B581', '#38B6E8', '#9370DB', '#FF8C42'];
      for (let i = 0; i < 24; i++) {
        const ang = (-165 + (i * 150) / 23) * (Math.PI / 180);
        const dist = (90 + (i % 4) * 55) * P.easeOutCubic(Math.min(1, burstT / 1.4));
        const fx = chestCx + Math.cos(ang) * dist * (cw / 900);
        const fy = chestCy - 40 + Math.sin(ang) * dist + burstT * burstT * 38;
        const op = clamp01(1.35 - burstT * 0.45);
        confetti += `<rect x="${fx.toFixed(1)}" y="${fy.toFixed(1)}" width="14" height="8" rx="3" transform="rotate(${(i * 37 + burstT * 140).toFixed(1)} ${fx.toFixed(1)} ${fy.toFixed(1)})" fill="${confettiCols[i % confettiCols.length]}" opacity="${op.toFixed(2)}"/>`;
      }

      stickerSpecs.forEach((sp, idx) => {
        const spP = P.springPop(P.progress(t, 22.54 + idx * 0.07, 0.75));
        const sx = x + cw / 2 + sp.dx * spP;
        const sy = chestCy + sp.dy * spP + Math.sin(t * 3 + idx) * 5;
        flyingStickers += P.drawScallopedStickerMedal({
          cx: sx,
          cy: sy,
          r: isVertical ? 56 : 63,
          accentColor: sp.col,
          iconType: sp.icon,
          label: c.stickerNames[idx],
          scale: clamp01(spP),
          rotDeg: sp.rot,
        });
      });
    }

    const children = `
      ${P.drawSunburst(chestCx, chestCy - 40, Math.min(cw, ch) * 0.44, 14, t * 20, '#FFC300', opened ? 0.30 : 0.16)}
      ${P.drawPillBadge({
        cx: x + cw / 2,
        cy: y + 48,
        text: opened ? c.chestOpened : c.chestLocked,
        fontSize: isVertical ? 19.5 : 21.5,
        bg: opened ? '#43B581' : '#FFF6DC',
        fg: opened ? '#FFFFFF' : '#3B2C24',
        borderColor: opened ? '#FFFFFF' : '#FFB703',
        borderWidth: 3.5,
        padX: 24,
        padY: 10,
      })}
      ${confetti}
      ${P.drawTreasureChest({
        cx: chestCx,
        cy: chestCy + (opened ? 36 : 0),
        w: isVertical ? 236 : 258,
        h: isVertical ? 194 : 210,
        openProgress: clamp01(openP),
        rockDeg,
        pulse: 0.7 + 0.3 * Math.sin(t * 6),
      })}
      ${P.drawClayBear(chestCx + (isVertical ? 194 : 214), chestCy + (opened ? 60 : 34), isVertical ? 110 : 122, true, t * 5.8)}
      ${flyingStickers}
    `;

    return P.drawToyCard25D({
      x,
      y,
      w: cw,
      h: ch,
      rx: 38,
      fill: 'url(#warmStageFace)',
      depthColor: '#E09600',
      depthOffset: 14,
      focused: true,
      focusColor: '#FFB703',
      shadow: 'shadowLg',
      children,
    });
  }

  function drawParentMap30Card(x, y, cw, ch) {
    let nodes = '';
    const cols = 10;
    const padSide = 26;
    const gap = 5;
    const nw = (cw - padSide * 2 - gap * (cols - 1)) / cols;
    const nh = isVertical ? 36 : 42;
    const startY = y + (isVertical ? 102 : 112);
    const rowStep = isVertical ? 44 : 56;

    const r1Y = startY + nh / 2;
    const r2Y = startY + rowStep + nh / 2;
    const r3Y = startY + rowStep * 2 + nh / 2;
    const trail = `
      <path d="M ${x + padSide + 12} ${r1Y} L ${x + cw - padSide - 12} ${r1Y} L ${x + cw - padSide - 12} ${r2Y} L ${x + padSide + 12} ${r2Y} L ${x + padSide + 12} ${r3Y} L ${x + cw - padSide - 12} ${r3Y}"
        fill="none" stroke="#DCC9AF" stroke-width="4" stroke-dasharray="8 6"/>`;

    for (let i = 0; i < 30; i++) {
      const r = Math.floor(i / 10);
      const rawCol = i % 10;
      const col = r === 1 ? 9 - rawCol : rawCol; // Authentic winding S-path like ParentCurriculumMapPanel.kt!
      const nx = x + padSide + col * (nw + gap);
      const ny = startY + r * rowStep;
      const done = i < 18;
      const today = i === 18;
      nodes += `<rect x="${nx.toFixed(1)}" y="${ny.toFixed(1)}" width="${nw.toFixed(1)}" height="${nh}" rx="10" fill="${today ? '#FFF3C4' : done ? '#E6F7EE' : '#F6EFE2'}" stroke="${today ? '#FFB703' : done ? '#43B581' : '#E2D3B8'}" stroke-width="${today ? 3 : 2}"/>`;
      nodes += `<text x="${(nx + nw / 2).toFixed(1)}" y="${(ny + nh * 0.64).toFixed(1)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 13 : 13.5}" fill="${today ? '#B87400' : done ? '#2B875C' : '#776355'}">${i + 1}${today ? '★' : ''}</text>`;
    }

    const children = `
      <circle cx="${x + 42}" cy="${y + 40}" r="15" fill="#43B581"/>
      <polygon points="${x + 42},${y + 30} ${x + 47},${y + 40} ${x + 42},${y + 50} ${x + 37},${y + 40}" fill="#FFFFFF"/>
      <text x="${x + 66}" y="${y + 48}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 23 : 24}" fill="#3B2C24">${P.esc(c.parentMapTitle)}</text>
      <text x="${x + 28}" y="${y + 80}" font-family="${P.FONT_STACK}" font-weight="700" font-size="${isVertical ? 17.5 : 18}" fill="#655244">${P.esc(c.parentMapDesc)}</text>
      ${trail}
      ${nodes}
    `;
    return P.drawToyCard25D({ x, y, w: cw, h: ch, rx: 32, depthColor: '#2B875C', depthOffset: 11, children });
  }

  function drawVoiceAndEyeCareCard(x, y, cw, ch) {
    const clipId = `eyeClip_${isVertical ? 'v' : 'h'}`;
    const zFloat = Math.sin(t * 2.8) * 6;
    const vW = P.measurePillWidth(c.voicePill, 16.5, 16);
    const gW = P.measurePillWidth(c.gatePill, 16.5, 16);
    const pillY = y + ch - (isVertical ? 44 : 50);

    const children = `
      <defs><clipPath id="${clipId}"><rect x="${x}" y="${y}" width="${cw}" height="${ch}" rx="32"/></clipPath></defs>
      <g clip-path="url(#${clipId})">
        <rect x="${x}" y="${y}" width="${cw}" height="${ch}" fill="url(#starryNight)"/>
        <circle cx="${x + cw - 46}" cy="${y + 44}" r="21" fill="#FBE79A"/>
        <circle cx="${x + cw - 37}" cy="${y + 37}" r="18" fill="#1D2849"/>
        ${P.drawFourPointSparkle(x + cw - 88, y + 36, 7.5, '#FFF3B0', 0.85)}
        ${P.drawFourPointSparkle(x + cw - 48, y + 88, 6.5, '#FFF3B0', 0.75)}

        <circle cx="${x + 42}" cy="${y + 43}" r="15" fill="#38B6E8"/>
        <text x="${x + 42}" y="${y + 49}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="16" fill="#FFFFFF">★</text>
        <text x="${x + 66}" y="${y + 50}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 22.5 : 23}" fill="#FFF8E8">${P.esc(c.eyeCareTitle)}</text>
        <text x="${x + 28}" y="${y + 84}" font-family="${P.FONT_STACK}" font-weight="700" font-size="${isVertical ? 17 : 17.5}" fill="#D5E1F8">${P.esc(c.eyeCareDesc)}</text>

        ${P.drawSleepingBearIllustration(x + cw - (isVertical ? 128 : 106), y + ch * 0.56, isVertical ? 110 : 108, zFloat)}

        ${P.drawPillBadge({
          cx: x + 26 + vW / 2,
          cy: pillY,
          text: c.voicePill,
          fontSize: 16.5,
          bg: '#E8F7FF',
          fg: '#1C5D8A',
          borderColor: '#38B6E8',
          borderWidth: 2.5,
          padX: 16,
          padY: 8,
        })}
        ${P.drawPillBadge({
          cx: x + 38 + vW + gW / 2,
          cy: pillY,
          text: c.gatePill,
          fontSize: 16.5,
          bg: '#FFFBF2',
          fg: '#3B2C24',
          borderColor: '#FFB703',
          borderWidth: 2.5,
          padX: 16,
          padY: 8,
        })}
      </g>
    `;
    return P.drawToyCard25D({ x, y, w: cw, h: ch, rx: 32, depthColor: '#16203B', depthOffset: 11, children });
  }

  if (!isVertical) {
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 56, eyebrow: c.act5Eyebrow, title: c.act5Title, sub: c.act5Sub, isVertical, lang, enterP: enter })}
      ${drawChestStageCard(88, 226, 1024, 714)}
      ${drawParentMap30Card(1144, 226, 688, 344)}
      ${drawVoiceAndEyeCareCard(1144, 604, 688, 336)}
    </g>`;
  } else {
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 84, eyebrow: c.act5Eyebrow, title: c.act5Title, sub: c.act5Sub, isVertical, lang, enterP: enter })}
      ${drawChestStageCard(76, 276, 928, 744)}
      ${drawParentMap30Card(76, 1058, 928, 274)}
      ${drawVoiceAndEyeCareCard(76, 1368, 928, 232)}
    </g>`;
  }
}

// ==================== ACT 6 (26.2s – 30.0s): Grand Brand Finale ====================
function renderAct6({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 26.2;
  const enter = P.springPop(P.progress(localT, 0, 0.85));
  const cx = w / 2;

  if (!isVertical) {
    const cardW = 1400;
    const cardH = 684;
    const cardX = cx - cardW / 2;
    const cardY = 188;

    let badges = '';
    const fs = lang === 'zh' ? 19.5 : 18;
    const widths = c.act6Badges.map((b) => measureDotPillWidth(b.text, fs, 20));
    const totalW = widths.reduce((a, b) => a + b, 0) + 16 * 2;
    let curX = cx - totalW / 2;
    c.act6Badges.forEach((b, idx) => {
      const bw = widths[idx];
      badges += drawDotPillBadge({
        cx: curX + bw / 2,
        cy: cardY + 472,
        dotColor: b.dot,
        text: b.text,
        fontSize: fs,
        bg: '#FFFBF2',
        fg: '#3B2C24',
        borderColor: b.dot,
        borderWidth: 3.5,
        depthColor: '#E2D3B8',
        padX: 20,
        padY: 12,
      });
      curX += bw + 16;
    });

    const inner = `
      ${P.drawSunburst(cx, cardY + 145, 250, 16, t * 14, '#FFC300', 0.24)}
      <g filter="url(#shadowLg)">
        <rect x="${cx - 88}" y="${cardY + 40}" width="176" height="176" rx="44" fill="#FFFBF2" stroke="#FFB703" stroke-width="6"/>
        <clipPath id="logoClip6H"><rect x="${cx - 78}" y="${cardY + 50}" width="156" height="156" rx="36"/></clipPath>
        <image href="${P.LOGO_URI}" x="${cx - 78}" y="${cardY + 50}" width="156" height="156" clip-path="url(#logoClip6H)"/>
      </g>

      <text x="${cx}" y="${cardY + 306}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="74" fill="#3B2C24">${P.esc(c.act6Title)}</text>
      <text x="${cx}" y="${cardY + 372}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="28" fill="#5E4B3E">${P.esc(c.act6Sub)}</text>

      ${badges}

      ${P.drawPillBadge({
        cx,
        cy: cardY + 586,
        text: c.act6Cta,
        fontSize: 24.5,
        bg: '#43B581',
        fg: '#FFFFFF',
        borderColor: '#FFFFFF',
        borderWidth: 4,
        depthColor: '#2B875C',
        padX: 36,
        padY: 15,
      })}

      ${P.drawClayBear(cardX + 114, cardY + 216, 148, true, t * 5.2)}
      ${P.drawClayDino(cardX + 242, cardY + 248, 130)}
      ${P.drawClayLion(cardX + cardW - 244, cardY + 248, 128)}
      ${P.drawClayBunny(cardX + cardW - 114, cardY + 228, 144, Math.sin(t * 4.6) * 7)}
      ${P.drawTabletTouch25D({
        cx: cardX + 178,
        cy: cardY + 592,
        w: 224,
        h: 148,
        scale: 0.78,
        tiltDeg: -7,
        tapActive: true,
        tapPulse: (t * 0.9) % 1,
      })}
      ${P.drawPhoneTouch25D({
        cx: cardX + cardW - 232,
        cy: cardY + 610,
        w: 176,
        h: 92,
        scale: 0.78,
        tiltDeg: 5,
        tapActive: true,
      })}
      ${P.drawRemoteController25D({
        cx: cardX + cardW - 108,
        cy: cardY + 586,
        scale: 0.62,
        tiltDeg: -10,
        activeBtn: 'OK',
        pressPulse: (t * 0.9) % 1,
      })}
    `;

    return `
    <g transform="translate(${cx}, ${h / 2}) scale(${(0.88 + 0.12 * enter).toFixed(3)}) translate(${-cx}, ${-h / 2})" opacity="${clamp01(enter)}">
      ${P.drawFloatingPedestal(cx, cardY + cardH + 22, cardW * 0.82, '#43B581')}
      ${P.drawToyCard25D({
        x: cardX,
        y: cardY,
        w: cardW,
        h: cardH,
        rx: 48,
        fill: 'url(#warmStageFace)',
        depthColor: '#2B875C',
        depthOffset: 16,
        focused: true,
        focusColor: '#FFB703',
        shadow: 'shadowLg',
        children: inner,
      })}
    </g>`;
  } else {
    const cardW = 924;
    const cardH = 1148;
    const cardX = cx - cardW / 2;
    const cardY = 316;

    const badgeStack = c.act6Badges
      .map((b, idx) =>
        drawDotPillBadge({
          cx,
          cy: cardY + 566 + idx * 88,
          dotColor: b.dot,
          text: b.text,
          fontSize: 22.5,
          bg: '#FFFBF2',
          fg: '#3B2C24',
          borderColor: b.dot,
          borderWidth: 3.5,
          depthColor: '#E2D3B8',
          padX: 26,
          padY: 13,
        })
      )
      .join('');

    const inner = `
      ${P.drawSunburst(cx, cardY + 165, 250, 16, t * 14, '#FFC300', 0.24)}
      <g filter="url(#shadowLg)">
        <rect x="${cx - 100}" y="${cardY + 56}" width="200" height="200" rx="50" fill="#FFFBF2" stroke="#FFB703" stroke-width="6"/>
        <clipPath id="logoClip6V"><rect x="${cx - 88}" y="${cardY + 68}" width="176" height="176" rx="40"/></clipPath>
        <image href="${P.LOGO_URI}" x="${cx - 88}" y="${cardY + 68}" width="176" height="176" clip-path="url(#logoClip6V)"/>
      </g>

      <text x="${cx}" y="${cardY + 358}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${lang === 'zh' ? 74 : 64}" fill="#3B2C24">${P.esc(c.act6Title)}</text>
      <text x="${cx}" y="${cardY + 428}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 26 : 24}" fill="#5E4B3E">${P.esc(c.act6Sub)}</text>

      ${badgeStack}

      ${P.drawPillBadge({
        cx,
        cy: cardY + 872,
        text: c.act6Cta,
        fontSize: lang === 'zh' ? 23.5 : 22.5,
        bg: '#43B581',
        fg: '#FFFFFF',
        borderColor: '#FFFFFF',
        borderWidth: 4,
        depthColor: '#2B875C',
        padX: 30,
        padY: 14,
      })}

      ${P.drawClayBear(cardX + 126, cardY + 1028, 122, true, t * 5.2)}
      ${P.drawTabletTouch25D({
        cx: cardX + 336,
        cy: cardY + 1030,
        w: 222,
        h: 148,
        scale: 0.78,
        tiltDeg: -6,
        tapActive: true,
        tapPulse: (t * 0.9) % 1,
      })}
      ${P.drawPhoneTouch25D({
        cx: cardX + 544,
        cy: cardY + 1044,
        w: 174,
        h: 92,
        scale: 0.78,
        tiltDeg: 5,
        tapActive: true,
      })}
      ${P.drawRemoteController25D({
        cx: cardX + 694,
        cy: cardY + 1024,
        scale: 0.58,
        tiltDeg: -10,
        activeBtn: 'OK',
        pressPulse: (t * 0.9) % 1,
      })}
      ${P.drawClayBunny(cardX + cardW - 116, cardY + 1030, 120, Math.sin(t * 4.6) * 7)}
    `;

    return `
    <g transform="translate(${cx}, ${h / 2}) scale(${(0.88 + 0.12 * enter).toFixed(3)}) translate(${-cx}, ${-h / 2})" opacity="${clamp01(enter)}">
      ${P.drawFloatingPedestal(cx, cardY + cardH + 24, cardW * 0.88, '#43B581')}
      ${P.drawToyCard25D({
        x: cardX,
        y: cardY,
        w: cardW,
        h: cardH,
        rx: 48,
        fill: 'url(#warmStageFace)',
        depthColor: '#2B875C',
        depthOffset: 16,
        focused: true,
        focusColor: '#FFB703',
        shadow: 'shadowLg',
        children: inner,
      })}
    </g>`;
  }
}

// ==================== Bilingual / English Subtitle Overlay ====================
const fs = require('fs');
const VO_MANIFEST_PATH = '/tmp/magic_forest_vo/manifest.json';

const DEFAULT_SUBTITLE_CUES = [
  {
    act: 1,
    startSec: 0.18,
    endSec: 4.35,
    zhText: '欢迎来到魔法森林！遥控器和触屏都能玩哦！',
    enText: 'Welcome to Magic Forest! Play by TV remote, or tap any screen!',
  },
  {
    act: 2,
    startSec: 5.18,
    endSec: 9.75,
    zhText: '每天三节小剧场，九大主题岛，还能扩展新岛屿呢！',
    enText: 'Three daily mini-stages, nine fun islands, plus new worlds to explore!',
  },
  {
    act: 3,
    startSec: 10.68,
    endSec: 15.35,
    zhText: '二到六岁分龄螺旋课，蒙氏三步引导，轻松学会啦！',
    enText: 'Age-matched spiral lessons for ages 2 to 6, with gentle 3-step guidance!',
  },
  {
    act: 4,
    startSec: 16.18,
    endSec: 20.85,
    zhText: '十五套互动小剧场，混色、数感与百科探秘超好玩！',
    enText: 'Fifteen fun stages bring color mixing, math, and science to life!',
  },
  {
    act: 5,
    startSec: 21.66,
    endSec: 25.75,
    zhText: '打开有声贴纸宝箱，家长省心又护眼哦！',
    enText: 'Open the talking sticker chest, easy for parents and gentle on eyes!',
  },
  {
    act: 6,
    startSec: 26.30,
    endSec: 29.40,
    zhText: '魔法森林，免费开源快出发吧！',
    enText: "Magic Forest Quest — free, open source, let's go!",
  },
];

let cachedVoMtime = -1;
let cachedVoManifest = null;

function getSubtitleCuesForLang(lang) {
  try {
    if (fs.existsSync(VO_MANIFEST_PATH)) {
      const st = fs.statSync(VO_MANIFEST_PATH);
      if (st.mtimeMs !== cachedVoMtime) {
        cachedVoManifest = JSON.parse(fs.readFileSync(VO_MANIFEST_PATH, 'utf8'));
        cachedVoMtime = st.mtimeMs;
      }
      const list = cachedVoManifest?.cues?.[lang];
      if (Array.isArray(list) && list.length > 0) {
        return list.map((c, idx) => ({
          startSec: c.startSec,
          endSec: c.endSec,
          zhText: c.zhText || DEFAULT_SUBTITLE_CUES[idx]?.zhText || c.text,
          enText: c.enText || DEFAULT_SUBTITLE_CUES[idx]?.enText || c.text,
        }));
      }
    }
  } catch (_) {
    // Use fallback timings
  }
  return DEFAULT_SUBTITLE_CUES;
}

function splitBalancedTwoLines(str) {
  const words = String(str).trim().split(/\s+/);
  if (words.length <= 4) return [str];
  const totalLen = str.length;
  const target = totalLen * 0.5;
  let bestIdx = Math.floor(words.length / 2);
  let bestDist = Infinity;
  let acc = 0;
  for (let i = 1; i < words.length; i++) {
    acc += words[i - 1].length + (i > 1 ? 1 : 0);
    const commaBonus = words[i - 1].endsWith(',') || words[i - 1].endsWith('!') ? -5 : 0;
    const dist = Math.abs(acc - target) + commaBonus;
    if (dist < bestDist) {
      bestDist = dist;
      bestIdx = i;
    }
  }
  return [words.slice(0, bestIdx).join(' '), words.slice(bestIdx).join(' ')];
}

function fitFontSize(text, initialFs, minFs, maxWidth) {
  let fsVal = initialFs;
  const wEst = P.estimateTextWidth(text, fsVal);
  if (wEst > maxWidth && wEst > 0) {
    fsVal = Math.max(minFs, fsVal * (maxWidth / wEst) * 0.98);
  }
  return fsVal;
}

function drawSubtitleOverlay({ t, w, h, isVertical, lang }) {
  const cues = getSubtitleCuesForLang(lang);
  const active = cues.find((c) => t >= c.startSec - 0.08 && t <= c.endSec + 0.18);
  if (!active) return '';

  const inP = P.easeOutCubic(P.progress(t, active.startSec - 0.08, 0.20));
  const outP = P.easeInOutCubic(P.progress(t, active.endSec - 0.02, 0.20));
  const op = clamp01(inP * (1 - outP));
  if (op <= 0.01) return '';

  const slideY = (1 - inP) * 10 - outP * 4;
  const cx = w / 2;
  const maxPillW = isVertical ? w - 72 : w - 180;
  const padX = isVertical ? 34 : 42;
  const maxTextW = maxPillW - padX * 2;

  if (lang === 'zh') {
    // Bilingual subtitle: Primary Chinese + Secondary English
    const zhFs = fitFontSize(active.zhText, isVertical ? 29.5 : 29.5, 22, maxTextW);
    const enFs = fitFontSize(active.enText, isVertical ? 18.5 : 19.5, 14.5, maxTextW);
    const zhW = P.estimateTextWidth(active.zhText, zhFs);
    const enW = P.estimateTextWidth(active.enText, enFs);
    const pillW = Math.min(maxPillW, Math.max(zhW, enW) + padX * 2);
    const pillH = isVertical ? 96 : 92;
    const pillCy = isVertical ? 1816 : 1010;
    const px = cx - pillW / 2;
    const py = pillCy - pillH / 2;

    return `
    <g opacity="${op.toFixed(3)}" transform="translate(0, ${slideY.toFixed(2)})">
      <rect x="${px.toFixed(1)}" y="${(py + 4).toFixed(1)}" width="${pillW.toFixed(1)}" height="${pillH}" rx="25" fill="#120B08" opacity="0.46"/>
      <rect x="${px.toFixed(1)}" y="${py.toFixed(1)}" width="${pillW.toFixed(1)}" height="${pillH}" rx="25" fill="#231812" fill-opacity="0.90" stroke="#FFB703" stroke-width="2.6"/>
      <text x="${cx}" y="${(py + (isVertical ? 41 : 40)).toFixed(1)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${zhFs.toFixed(1)}" fill="#FFFDF7">${P.esc(active.zhText)}</text>
      <text x="${cx}" y="${(py + (isVertical ? 74 : 72)).toFixed(1)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="${enFs.toFixed(1)}" fill="#FFE08A">${P.esc(active.enText)}</text>
    </g>`;
  }

  // English subtitle (1 line on 16:9, auto 1-2 balanced lines on 9:16)
  const oneLineW = P.estimateTextWidth(active.enText, isVertical ? 24.5 : 26.5);
  if (!isVertical || oneLineW <= maxTextW) {
    const enFs = fitFontSize(active.enText, isVertical ? 24.5 : 26.5, 18.5, maxTextW);
    const enW = P.estimateTextWidth(active.enText, enFs);
    const pillW = Math.min(maxPillW, enW + padX * 2);
    const pillH = 66;
    const pillCy = isVertical ? 1820 : 1016;
    const px = cx - pillW / 2;
    const py = pillCy - pillH / 2;
    return `
    <g opacity="${op.toFixed(3)}" transform="translate(0, ${slideY.toFixed(2)})">
      <rect x="${px.toFixed(1)}" y="${(py + 4).toFixed(1)}" width="${pillW.toFixed(1)}" height="${pillH}" rx="23" fill="#120B08" opacity="0.46"/>
      <rect x="${px.toFixed(1)}" y="${py.toFixed(1)}" width="${pillW.toFixed(1)}" height="${pillH}" rx="23" fill="#231812" fill-opacity="0.90" stroke="#FFB703" stroke-width="2.6"/>
      <text x="${cx}" y="${(py + 42).toFixed(1)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="800" font-size="${enFs.toFixed(1)}" fill="#FFFDF7">${P.esc(active.enText)}</text>
    </g>`;
  }

  const [line1, line2] = splitBalancedTwoLines(active.enText);
  const fs1 = fitFontSize(line1, 23.5, 17.5, maxTextW);
  const fs2 = fitFontSize(line2, 23.5, 17.5, maxTextW);
  const enFs = Math.min(fs1, fs2);
  const pillW = Math.min(
    maxPillW,
    Math.max(P.estimateTextWidth(line1, enFs), P.estimateTextWidth(line2, enFs)) + padX * 2
  );
  const pillH = 92;
  const pillCy = 1816;
  const px = cx - pillW / 2;
  const py = pillCy - pillH / 2;
  return `
  <g opacity="${op.toFixed(3)}" transform="translate(0, ${slideY.toFixed(2)})">
    <rect x="${px.toFixed(1)}" y="${(py + 4).toFixed(1)}" width="${pillW.toFixed(1)}" height="${pillH}" rx="25" fill="#120B08" opacity="0.46"/>
    <rect x="${px.toFixed(1)}" y="${py.toFixed(1)}" width="${pillW.toFixed(1)}" height="${pillH}" rx="25" fill="#231812" fill-opacity="0.90" stroke="#FFB703" stroke-width="2.6"/>
    <text x="${cx}" y="${(py + 39).toFixed(1)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="800" font-size="${enFs.toFixed(1)}" fill="#FFFDF7">${P.esc(line1)}</text>
    <text x="${cx}" y="${(py + 71).toFixed(1)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="800" font-size="${enFs.toFixed(1)}" fill="#FFFDF7">${P.esc(line2)}</text>
  </g>`;
}

// ==================== Master Frame Composer ====================
const ACTS = [
  { start: 0.0, end: 5.0, fn: renderAct1 },
  { start: 5.0, end: 10.5, fn: renderAct2 },
  { start: 10.5, end: 16.0, fn: renderAct3 },
  { start: 16.0, end: 21.5, fn: renderAct4 },
  { start: 21.5, end: 26.2, fn: renderAct5 },
  { start: 26.2, end: 30.05, fn: renderAct6 },
];

function renderFrameSvg({ t, w, h, lang }) {
  P.resetFrameCounters();
  const isVertical = h > w;
  const goldenBoost = t >= 25.8 ? P.easeInOutCubic(P.progress(t, 25.8, 0.8)) : 0;

  const transDur = 0.36;
  let activeLayers = '';

  for (let i = 0; i < ACTS.length; i++) {
    const act = ACTS[i];
    if (t >= act.start - transDur && t <= act.end + 0.02) {
      let op = 1.0;
      let scale = 1.0;
      if (i > 0 && t < act.start + transDur) {
        const p = P.easeInOutCubic(P.progress(t, act.start - transDur * 0.5, transDur));
        op = p;
        scale = P.lerp(0.965, 1.0, p);
      }
      if (i < ACTS.length - 1 && t > act.end - transDur * 0.5) {
        const p = P.easeInOutCubic(P.progress(t, act.end - transDur * 0.5, transDur));
        op *= 1 - p;
        scale = P.lerp(1.0, 1.03, p);
      }
      if (op > 0.008) {
        const cx = w / 2;
        const cy = h / 2;
        activeLayers += `
        <g opacity="${op.toFixed(3)}" transform="translate(${cx}, ${cy}) scale(${scale.toFixed(4)}) translate(${-cx}, ${-cy})">
          ${act.fn({ t: Math.max(act.start, t), w, h, isVertical, lang })}
        </g>`;
      }
    }
  }

  const stageLiftY = isVertical ? -16 : -18;
  const subtitleLayer = drawSubtitleOverlay({ t, w, h, isVertical, lang });
  const progW = w * clamp01(t / 30.0);

  return `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">
    ${P.buildGlobalDefs()}
    ${P.drawStorybookBackdrop(w, h, t, goldenBoost)}
    <g transform="translate(0, ${stageLiftY})">
      ${activeLayers}
    </g>
    ${subtitleLayer}
    <rect x="0" y="${h - 8}" width="${progW.toFixed(1)}" height="8" fill="#FFB703" opacity="0.82"/>
  </svg>`;
}

module.exports = { renderFrameSvg };
