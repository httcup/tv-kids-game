/**
 * 6-Act 2.5D / 3D Clay Picture-Book Scene Composer (v2 Refined Edition)
 * - Zero text/pill overflow across ALL uppercase, symbol, and bilingual labels
 * - Sculpted 3D clay fruits, corked bottles, Frog Captain boat, 3x3 animal sudoku & Sleeping Bear
 * - Responsive Landscape 16:9 (1920x1080) & Vertical 9:16 (1080x1920) in ZH & EN
 */

const P = require('./svg_primitives');

const COPY = {
  zh: {
    brandBadge: '★ 魔法森林探险 · Android TV 早教剧场',
    act1Title1: '把客厅电视大屏',
    act1Title2: '变成 3D 绘本早教森林',
    act1Sub: '专为 2–6 岁设计 · 远距护眼观看 · 零识字全语音陪伴',
    act1Pills: [
      { dot: '#FFB703', text: '纯遥控器操控' },
      { dot: '#38B6E8', text: '离线双语自然配音' },
      { dot: '#43B581', text: '四阶 48 天课程' },
    ],
    tvHudReady: '★ 今日小剧场 · 按 OK 开启探险',
    tvHudWait: '● 按遥控器 OK 键唤醒森林',

    act2Eyebrow: '零识字门槛 · 直觉遥控器手感',
    act2Title: '方向键 + 确认键，孩子自己就能玩',
    act2Sub: '左「今日连播小剧场」× 右「四大主题浮岛」一屏直达',
    stageBadge: '★ 4岁规律班 · 第 3 天',
    mysterySticker: '神秘贴纸 ?',
    stageLessonTitle: '嘟嘟火车 AB 接龙',
    stepsShort: ['①主课', '②闪回', '③律动'],
    islands: [
      { name: '颜色岛', sub: '色彩与混色', count: '★ 6/8' },
      { name: '数字岛', sub: '数感与分合', count: '★ 8/10' },
      { name: '逻辑岛', sub: '形状与推理', count: '★ 9/12' },
      { name: '音乐岛', sub: '听音与节奏', count: '★ 5/6' },
    ],

    act3Eyebrow: '儿童认知发展心理学 · 循序渐进',
    act3Title: '2–6 岁四阶分龄 · 48 天螺旋式成长',
    act3Sub: '蒙氏「看一看 → 跟一跟 → 测一测」渐隐引导，答错温柔扶一把',
    tiers: [
      { age: '2 岁', days: '12 天大纲', name: '感官萌芽班', meta: '每日 2 节 · 约 4 分钟', desc: '躲猫猫 · 三原色 · 自然听音', color: '#52B788', depth: '#2B875C' },
      { age: '3 岁', days: '12 天大纲', name: '分类数感班', meta: '每日 3 节 · 约 6 分钟', desc: '圆方三角 · 用途归类 · 1–4取物', color: '#38B6E8', depth: '#1F8BB8' },
      { age: '4 岁', days: '12 天大纲', name: '规律关系班', meta: '每日 3 节 · 约 7 分钟', desc: '双维补丁 · 混色锅 · 规律火车', color: '#FF8C42', depth: '#D46822' },
      { age: '5–6 岁', days: '12 天大纲', name: '逻辑思维班', meta: '每日 3 节 · 约 9 分钟', desc: '凑十木船 · 树屋数独 · 编程迷宫', color: '#9370DB', depth: '#6B4BB0' },
    ],
    montessoriStages: ['① 看一看 · 认特征', '② 跟一跟 · 箭头带练', '③ 测一测 · 独立闯关'],
    montessoriPrompts: [
      '看一看：认识圆圆亮亮的红苹果！',
      '跟一跟：跟着小箭头，选出红苹果！',
      '测一测：自己找出红彤彤的大苹果，按 OK！',
    ],
    tryArrow: '▼ 试一试',
    watchTag: '★ 红苹果',
    solvedTag: '★ 答对啦 ✓',

    act4Eyebrow: '原生电视大屏交互 · 拒绝触屏生搬硬套',
    act4Title: '十大交互剧场引擎，玩懂数理与逻辑',
    act4Sub: '每一次按下 OK 键，都是一场鲜活有趣的绘本因果实验',
    engines: [
      { tag: '色彩科学', title: '颜料魔法锅', desc: '红 + 黄 = 神奇橙色 ★' },
      { tag: '序列推理', title: '嘟嘟规律小火车', desc: 'AB / AABB / ABC 车厢接龙' },
      { tag: '具象加减', title: '渡河十格小木船', desc: '已坐 7 只 + 空 3 格 = 凑满 10' },
      { tag: '空间与编程', title: '树屋数独 & 编程', desc: '3×3 交叉排除 · 三步指令寻宝' },
    ],

    act5Eyebrow: '正向激励闭环 × 家庭安心守护',
    act5Title: '亲手开启贴纸百宝箱 · 家长省心更护眼',
    act5Sub: '12 枚会说话的模切贴纸 · 可视化 12 天课程地图 · 星空晚安护眼锁',
    chestLocked: '★ 按 OK 键开启神秘贴纸宝箱！',
    chestOpened: '★ 获得新贴纸 · 收入 6×2 贴纸家园！',
    stickerNames: ['躲猫猫小兔', '彩虹小果篮', '咩咩小绵羊', '叮咚小鼓手', '套娃熊宝宝'],
    parentMapTitle: '家长 12 天课程进度地图',
    parentMapDesc: '一屏查看已点亮能力 · 支持任意一天一键跳课',
    eyeCareTitle: '星空晚安护眼锁 & 多孩档案',
    eyeCareDesc: '完成小节提醒远眺 · 家长算式解锁',

    act6Title: '魔法森林探险',
    act6Sub: '每天 5–10 分钟，陪伴 2–6 岁孩子的客厅绘本启蒙时光',
    act6Badges: [
      { dot: '#43B581', text: 'Android TV 大屏原生' },
      { dot: '#38B6E8', text: '9 语界面 · 离线双语自然配音' },
      { dot: '#FFB703', text: '48 天分龄课 & 12 枚互动贴纸' },
    ],
    act6Cta: '按遥控器 OK 键，开启今日森林小剧场 ★',
  },
  en: {
    brandBadge: '★ Magic Forest Quest · Android TV Learning',
    act1Title1: 'Turn Your Family TV',
    act1Title2: 'Into a 3D Storybook Forest',
    act1Sub: 'Ages 2–6 · Eye-Friendly 10-Foot Viewing · Full Voice Guidance',
    act1Pills: [
      { dot: '#FFB703', text: 'Pure D-Pad Remote' },
      { dot: '#38B6E8', text: 'Offline Neural Voice' },
      { dot: '#43B581', text: '48-Day Spiral Path' },
    ],
    tvHudReady: "★ Today's Stage · Press OK to Play",
    tvHudWait: '● Press OK on Your Remote to Begin',

    act2Eyebrow: 'ZERO READING REQUIRED · TACTILE TV CONTROLS',
    act2Title: 'Arrows + OK. Simple for Little Hands.',
    act2Sub: "Today's 3-Part Stage × Four Floating Islands on One Screen",
    stageBadge: '★ Age 4 Tier · Day 3',
    mysterySticker: 'Mystery ?',
    stageLessonTitle: 'Choo-Choo AB Train',
    stepsShort: ['① Learn', '② Review', '③ Rhythm'],
    islands: [
      { name: 'Color Island', sub: 'Colors & Mixing', count: '★ 6/8' },
      { name: 'Number Island', sub: 'Counting & Bonds', count: '★ 8/10' },
      { name: 'Logic Island', sub: 'Shapes & Puzzles', count: '★ 9/12' },
      { name: 'Music Island', sub: 'Sounds & Rhythm', count: '★ 5/6' },
    ],

    act3Eyebrow: 'DEVELOPMENTALLY TAILORED FOR AGES 2–6',
    act3Title: '4 Age Tiers · 48-Day Spiral Curriculum',
    act3Sub: 'Montessori Watch → Follow → Quiz Scaffolding with Gentle Hints',
    tiers: [
      { age: 'Age 2', days: '12 Days', name: 'Sensory Sprouts', meta: '2 parts/day · ~4 min', desc: 'Peek-a-Boo · Primary Colors', color: '#52B788', depth: '#2B875C' },
      { age: 'Age 3', days: '12 Days', name: 'Sorting & Count', meta: '3 parts/day · ~6 min', desc: 'Shapes · Sorting · Count 1–4', color: '#38B6E8', depth: '#1F8BB8' },
      { age: 'Age 4', days: '12 Days', name: 'Patterns & Mix', meta: '3 parts/day · ~7 min', desc: '2D Patches · Mixing · Trains', color: '#FF8C42', depth: '#D46822' },
      { age: 'Ages 5–6', days: '12 Days', name: 'Logic & Prep', meta: '3 parts/day · ~9 min', desc: 'Make-10 Boat · Sudoku · Maze', color: '#9370DB', depth: '#6B4BB0' },
    ],
    montessoriStages: ['① Watch · Isolate', '② Follow · Guided', '③ Quiz · Independent'],
    montessoriPrompts: [
      'Watch: Meet the bright round Red Apple!',
      'Follow: Guided pointer leads right to Red Apple!',
      'Quiz: Pick the bright Red Apple on your own!',
    ],
    tryArrow: '▼ Try Me',
    watchTag: '★ Red Apple',
    solvedTag: '★ Great Job ✓',

    act4Eyebrow: 'PURPOSE-BUILT FOR LIVING-ROOM BIG SCREENS',
    act4Title: '10 Interactive Theater Engines in Motion',
    act4Sub: 'Every OK press sparks hands-on cause, effect, and discovery',
    engines: [
      { tag: 'COLOR LAB', title: 'Magic Mixing Pot', desc: 'Red + Yellow = Bright Orange ★' },
      { tag: 'SEQUENCING', title: 'Pattern Train', desc: 'Couple AB / AABB / ABC Cars' },
      { tag: 'NUMBER BONDS', title: 'Make-10 Boat', desc: '7 Frogs + 3 Open Seats = 10' },
      { tag: 'LOGIC & CODING', title: 'Sudoku & Maze', desc: '3×3 Treehouse & 3-Step Bear' },
    ],

    act5Eyebrow: 'JOYFUL REWARDS × PEACE OF MIND FOR PARENTS',
    act5Title: 'Pop Open the Sticker Chest · Built-In Eye Care',
    act5Sub: '12 Talking Die-Cut Stickers · 12-Day Skill Map · Starry Rest Gate',
    chestLocked: '★ Press OK to Pop Open the Sticker Chest!',
    chestOpened: '★ Sticker Unlocked · Saved to 6×2 Album!',
    stickerNames: ['Peek Bunny', 'Rainbow Basket', 'Fluffy Sheep', 'Happy Drum', 'Bear Trio'],
    parentMapTitle: 'Visual 12-Day Parent Skill Map',
    parentMapDesc: 'Track mastered skills & jump to any day in one click',
    eyeCareTitle: 'Starry Eye-Care & Profiles',
    eyeCareDesc: 'Auto rest reminder · Parent math gate',

    act6Title: 'Magic Forest Quest',
    act6Sub: '5–10 Joyful Minutes a Day on the Family Big Screen',
    act6Badges: [
      { dot: '#43B581', text: 'Built for Android TV' },
      { dot: '#38B6E8', text: '9 Languages · Offline Neural Voice' },
      { dot: '#FFB703', text: '48-Day Curriculum & 12 Stickers' },
    ],
    act6Cta: "Press OK to Start Today's Forest Stage ★",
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

function drawSectionHeader({ cx, y, eyebrow, title, sub, isVertical, lang, enterP = 1 }) {
  const lift = (1 - enterP) * 26;
  const titleSize = isVertical ? (lang === 'zh' ? 48 : 41) : lang === 'zh' ? 54 : 48;
  const subSize = isVertical ? (lang === 'zh' ? 24 : 21) : lang === 'zh' ? 26 : 24;
  const ls = lang === 'en' ? 0.8 : 0.4;
  return `
  <g transform="translate(0, ${lift.toFixed(1)})" opacity="${enterP.toFixed(3)}">
    ${P.drawPillBadge({
      cx,
      cy: y,
      text: eyebrow,
      fontSize: isVertical ? 18 : 19,
      letterSpacing: ls,
      bg: '#FFF7E0',
      fg: '#965D0E',
      borderColor: '#FFB703',
      borderWidth: 2.8,
      padX: 28,
      padY: 10,
    })}
    <text x="${cx}" y="${y + (isVertical ? 66 : 70)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#3B2C24">${P.esc(title)}</text>
    <text x="${cx}" y="${y + (isVertical ? 108 : 112)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="${subSize}" fill="#655244">${P.esc(sub)}</text>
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
      <!-- Warm Living-Room Console Shelf & Toy Blocks -->
      ${P.drawGroundShadow(tvX + tvW / 2, tvY + tvH + 58, tvW * 0.56, 24, 0.22)}
      <path d="M ${tvX + tvW * 0.34} ${tvY + tvH - 4} L ${tvX + tvW * 0.29} ${tvY + tvH + 40} M ${tvX + tvW * 0.66} ${tvY + tvH - 4} L ${tvX + tvW * 0.71} ${tvY + tvH + 40}" stroke="#4B3B33" stroke-width="14" stroke-linecap="round"/>
      <rect x="${tvX - 32}" y="${tvY + tvH + 34}" width="${tvW + 64}" height="24" rx="12" fill="url(#woodShelf)" stroke="#9C6B3B" stroke-width="2.5"/>
      <!-- Cute Wooden Toy Blocks on Shelf -->
      <rect x="${tvX + 26}" y="${tvY + tvH + 6}" width="28" height="28" rx="6" fill="#FF6B6B" stroke="#FFFFFF" stroke-width="2"/>
      <polygon points="${tvX + 40},${tvY + tvH - 16} ${tvX + 24},${tvY + tvH + 6} ${tvX + 56},${tvY + tvH + 6}" fill="#FFC300" stroke="#FFFFFF" stroke-width="2"/>
      ${P.drawClaySphere(tvX + 74, tvY + tvH + 20, 13, '#38B6E8')}

      <!-- 2.5D Extruded TV Outer Frame -->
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
    const leftX = 104;
    const titleSize = lang === 'zh' ? 66 : 54;
    let pillsSvg = '';
    let cursorX = leftX;
    const fs = lang === 'zh' ? 20 : 18.5;
    c.act1Pills.forEach((p, idx) => {
      const pPop = P.easeOutBack(P.progress(t, 0.55 + idx * 0.14, 0.55));
      const pw = measureDotPillWidth(p.text, fs, 20);
      const cx = cursorX + pw / 2;
      pillsSvg += `<g transform="translate(${cx.toFixed(1)}, 776) scale(${pPop.toFixed(3)}) translate(${(-cx).toFixed(1)}, -776)">
        ${drawDotPillBadge({ cx, cy: 776, dotColor: p.dot, text: p.text, fontSize: fs, borderColor: p.dot, padX: 20, padY: 12 })}
      </g>`;
      cursorX += pw + 14;
    });

    const badgeW = P.measurePillWidth(c.brandBadge, 20, 24);
    return `
    <g>
      <g transform="translate(${((1 - enter) * -45).toFixed(1)}, 0)" opacity="${enter.toFixed(3)}">
        <g filter="url(#shadowMd)">
          <rect x="${leftX}" y="172" width="100" height="100" rx="28" fill="#FFFBF2" stroke="#FFB703" stroke-width="4"/>
          <clipPath id="logoClip1H"><rect x="${leftX + 6}" y="178" width="88" height="88" rx="22"/></clipPath>
          <image href="${P.LOGO_URI}" x="${leftX + 6}" y="178" width="88" height="88" clip-path="url(#logoClip1H)"/>
        </g>
        ${P.drawPillBadge({
          cx: leftX + 118 + badgeW / 2,
          cy: 222,
          text: c.brandBadge,
          fontSize: 20,
          bg: '#FFF6DC',
          fg: '#8C5811',
          borderColor: '#FFB703',
          padX: 24,
          padY: 11,
        })}

        <text x="${leftX}" y="388" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#3B2C24">${P.esc(c.act1Title1)}</text>
        <text x="${leftX}" y="${388 + titleSize * 1.24}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#2B875C">${P.esc(c.act1Title2)}</text>
        <text x="${leftX}" y="558" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 26 : 23.5}" fill="#655244">${P.esc(c.act1Sub)}</text>

        <g transform="translate(${leftX + 58}, 660)">
          ${P.drawClayBear(0, 0, 96, true, t * 5)}
          ${P.drawClayBunny(128, 8, 92, Math.sin(t * 4.5) * 6)}
          ${P.drawRainbowBasket(254, 14, 88)}
        </g>
        ${pillsSvg}
      </g>

      <g transform="translate(1360, 440) scale(${(0.86 + 0.14 * tvPop).toFixed(3)}) translate(-1360, -440)" opacity="${clamp01(tvPop)}">
        ${drawSmartTv25D(956, 178, 824, 496)}
      </g>
      ${P.drawRemoteController25D({
        cx: 1712,
        cy: 766 + Math.sin(t * 2.6 + 1) * 6,
        scale: 0.88 * P.easeOutBack(P.progress(t, 0.45, 0.7)),
        tiltDeg: -13,
        activeBtn: okPressed && t < 3.1 ? 'OK' : null,
        pressPulse,
      })}
    </g>`;
  } else {
    const titleSize = lang === 'zh' ? 60 : 48;
    const pillY = 1238;
    const pillFs = lang === 'zh' ? 19.5 : 17.5;
    const pillWidths = c.act1Pills.map((p) => measureDotPillWidth(p.text, pillFs, 15));
    const totalW = pillWidths.reduce((a, b) => a + b, 0) + 12 * 2;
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
        padX: 15,
        padY: 11,
      });
      curX += pw + 12;
    });

    return `
    <g>
      <g transform="translate(0, ${((1 - enter) * -32).toFixed(1)})" opacity="${enter.toFixed(3)}">
        <g filter="url(#shadowMd)">
          <rect x="${w / 2 - 56}" y="102" width="112" height="112" rx="30" fill="#FFFBF2" stroke="#FFB703" stroke-width="4"/>
          <clipPath id="logoClip1V"><rect x="${w / 2 - 48}" y="110" width="96" height="96" rx="24"/></clipPath>
          <image href="${P.LOGO_URI}" x="${w / 2 - 48}" y="110" width="96" height="96" clip-path="url(#logoClip1V)"/>
        </g>
        ${P.drawPillBadge({
          cx: w / 2,
          cy: 256,
          text: c.brandBadge,
          fontSize: 20,
          bg: '#FFF6DC',
          fg: '#8C5811',
          borderColor: '#FFB703',
          padX: 26,
          padY: 10,
        })}
        <text x="${w / 2}" y="356" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#3B2C24">${P.esc(c.act1Title1)}</text>
        <text x="${w / 2}" y="${356 + titleSize * 1.24}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${titleSize}" fill="#2B875C">${P.esc(c.act1Title2)}</text>
        <text x="${w / 2}" y="494" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 24 : 21}" fill="#655244">${P.esc(c.act1Sub)}</text>
      </g>

      <g transform="translate(540, 845) scale(${(0.86 + 0.14 * tvPop).toFixed(3)}) translate(-540, -845)">
        ${drawSmartTv25D(88, 556, 904, 540)}
      </g>

      ${pillsSvg}

      ${P.drawClayBear(236, 1565, 132, true, t * 5)}
      ${P.drawClayBunny(844, 1575, 128, Math.sin(t * 4.5) * 6)}
      ${P.drawRemoteController25D({
        cx: 540,
        cy: 1555 + Math.sin(t * 2.5) * 6,
        scale: 0.94 * P.easeOutBack(P.progress(t, 0.45, 0.7)),
        tiltDeg: -8,
        activeBtn: okPressed && t < 3.1 ? 'OK' : null,
        pressPulse,
      })}
    </g>`;
  }
}

// ==================== ACT 2 (5.0s – 10.5s): Home Stage & 4 Floating Islands ====================
function renderAct2({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 5.0;
  const enter = P.easeOutCubic(P.progress(localT, 0, 0.65));

  let focusTarget = -1;
  let activeBtn = null;
  let pressPulse = 0;
  if (t >= 9.55) {
    focusTarget = 1;
    activeBtn = 'UP';
    pressPulse = P.easeOutCubic(P.progress(t, 9.55, 0.55));
  } else if (t >= 8.50) {
    focusTarget = 3;
    activeBtn = 'RIGHT';
    pressPulse = P.easeOutCubic(P.progress(t, 8.50, 0.55));
  } else if (t >= 7.35) {
    focusTarget = 2;
    activeBtn = 'DOWN';
    pressPulse = P.easeOutCubic(P.progress(t, 7.35, 0.55));
  } else if (t >= 6.20) {
    focusTarget = 0;
    activeBtn = 'RIGHT';
    pressPulse = P.easeOutCubic(P.progress(t, 6.20, 0.55));
  } else if (t >= 5.35) {
    focusTarget = -1;
    activeBtn = 'OK';
    pressPulse = P.easeOutCubic(P.progress(t, 5.35, 0.55));
  }

  function drawHeroTheaterCard(x, y, cw, ch, focused) {
    const lift = focused ? -8 : 0;
    const scallopCount = 6;
    const sw = cw / scallopCount;
    let scallops = '';
    for (let i = 0; i < scallopCount; i++) {
      scallops += `<circle cx="${(x + sw * (i + 0.5)).toFixed(1)}" cy="${(y + lift + 8).toFixed(1)}" r="${(sw * 0.52).toFixed(1)}" fill="${i % 2 === 0 ? '#F2735B' : '#D6533D'}" opacity="0.90"/>`;
    }
    const clipId = `heroStageClip_${isVertical ? 'v' : 'h'}`;
    const trainY = y + lift + ch * 0.53;
    const stripY = y + lift + ch - 44;
    const stepsText = c.stepsShort.join(' ▸ ');
    const stepsPillW = P.measurePillWidth(stepsText, 16, 16);
    const leftBadgeW = P.measurePillWidth(c.stageBadge, 18, 18);

    // Custom Mystery Treasure Chest Capsule (with mini crimson-gold vector chest!)
    const mystTextW = P.estimateTextWidth(c.mysterySticker, 17);
    const mystW = mystTextW + 70;
    const mystX = x + cw - 22 - mystW;
    const mystY = y + lift + 34;

    const inner = `
      <defs>
        <clipPath id="${clipId}">
          <rect x="${x}" y="${y + lift}" width="${cw}" height="${ch}" rx="38"/>
        </clipPath>
      </defs>
      <g clip-path="url(#${clipId})">
        ${scallops}
        ${P.drawSunburst(x + cw * 0.52, y + lift + ch * 0.48, Math.min(cw, ch) * 0.36, 12, t * 18, '#FFC300', 0.22)}
        <ellipse cx="${x + cw * 0.5}" cy="${y + lift + ch * 0.72}" rx="${cw * 0.40}" ry="${ch * 0.12}" fill="#E5B67E" opacity="0.55"/>

        ${P.drawPillBadge({
          cx: x + 22 + leftBadgeW / 2,
          cy: y + lift + 54,
          text: c.stageBadge,
          fontSize: 18,
          bg: '#FF8C42',
          fg: '#FFFFFF',
          borderColor: '#FFFFFF',
          borderWidth: 3,
          padX: 18,
          padY: 8,
        })}

        <!-- Mini Crimson-Gold Vector Chest + Mystery Label -->
        <g filter="url(#shadowSm)">
          <rect x="${mystX.toFixed(1)}" y="${mystY.toFixed(1)}" width="${mystW.toFixed(1)}" height="40" rx="20" fill="#FFF5D6" stroke="#FFC300" stroke-width="3"/>
          <g transform="translate(${(mystX + 26).toFixed(1)}, ${(mystY + 21).toFixed(1)}) rotate(${(Math.sin(t * 4) * 5).toFixed(1)})">
            <rect x="-11" y="-2" width="22" height="12" rx="3" fill="#C83B46" stroke="#F6C445" stroke-width="2"/>
            <rect x="-12" y="-10" width="24" height="9" rx="5" fill="#EF5E68" stroke="#F6C445" stroke-width="2"/>
            <rect x="-3" y="-4" width="6" height="6" rx="1.5" fill="#FFE169"/>
          </g>
          <text x="${(mystX + 46).toFixed(1)}" y="${(mystY + 26).toFixed(1)}" font-family="${P.FONT_STACK}" font-weight="800" font-size="17" fill="#8A5416">${P.esc(c.mysterySticker)}</text>
        </g>

        ${P.drawClayBear(x + cw * 0.20, trainY + 14, isVertical ? 112 : 124, true, t * 5.2)}

        <g transform="translate(${(x + cw * 0.52).toFixed(1)}, ${(trainY + Math.sin(t * 3.5) * 6).toFixed(1)})">
          ${P.drawClaySphere(-46, -68, 15, '#FF8FAB')}
          ${P.drawClaySphere(-22, -84, 13, '#FFC300')}
          <rect x="-56" y="-48" width="24" height="34" rx="6" fill="#3D405B"/>
          <rect x="-66" y="-18" width="92" height="58" rx="18" fill="#EF646E" stroke="#F6C445" stroke-width="4"/>
          <rect x="6" y="-44" width="66" height="84" rx="16" fill="#D64550" stroke="#F6C445" stroke-width="4"/>
          <rect x="20" y="-30" width="38" height="28" rx="8" fill="#D8F3FA"/>
          <polygon points="-66,12 -82,36 -62,36" fill="#FFC300"/>
          ${P.drawClaySphere(-34, 46, 20, '#3D405B')}
          <circle cx="-34" cy="46" r="7" fill="#FFC300"/>
          ${P.drawClaySphere(36, 46, 22, '#3D405B')}
          <circle cx="36" cy="46" r="8" fill="#FFC300"/>
        </g>

        <g transform="translate(${(x + cw * 0.84).toFixed(1)}, ${(trainY + 12).toFixed(1)}) scale(${(1 + 0.06 * Math.sin(t * 5)).toFixed(3)})">
          <circle cx="0" cy="0" r="38" fill="#FF8C42" stroke="#FFFFFF" stroke-width="4.5"/>
          <polygon points="-10,-16 18,0 -10,16" fill="#FFFFFF"/>
        </g>

        <rect x="${x}" y="${y + lift + ch - 84}" width="${cw}" height="84" fill="${focused ? '#FF8C42' : '#FFFDF8'}"/>
        <text x="${x + 26}" y="${stripY + 8}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 26 : 24}" fill="${focused ? '#FFFFFF' : '#3B2C24'}">${P.esc(c.stageLessonTitle)}</text>
        ${P.drawPillBadge({
          cx: x + cw - 20 - stepsPillW / 2,
          cy: stripY,
          text: stepsText,
          fontSize: 16,
          bg: focused ? '#FFF6E5' : '#F5EDE0',
          fg: '#3B2C24',
          borderColor: '#FFB703',
          borderWidth: 2,
          padX: 16,
          padY: 7,
          shadow: false,
        })}
      </g>`;

    return P.drawToyCard25D({
      x,
      y: y + lift,
      w: cw,
      h: ch,
      rx: 38,
      fill: 'url(#warmStageFace)',
      depthColor: '#E09600',
      depthOffset: 14,
      focused,
      focusColor: '#FFB703',
      shadow: 'shadowLg',
      children: inner,
    });
  }

  const islandThemes = [
    {
      main: '#FF6B6B',
      depth: '#D94A4A',
      drawIcon: (cx, cy, s) => P.drawRainbowBasket(cx, cy, s),
    },
    {
      main: '#38B6E8',
      depth: '#1F8BB8',
      drawIcon: (cx, cy, s) => `
        ${P.drawClaySheep(cx - s * 0.10, cy, s * 0.94)}
        <g transform="translate(${(cx + s * 0.44).toFixed(1)}, ${(cy - s * 0.10).toFixed(1)})">
          <rect x="-18" y="-18" width="36" height="36" rx="10" fill="#FFB703" stroke="#FFFFFF" stroke-width="2.5"/>
          <text x="0" y="7" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="20" fill="#3B2C24">3</text>
        </g>`,
    },
    {
      main: '#9370DB',
      depth: '#6B4BB0',
      drawIcon: (cx, cy, s) => `
        ${P.drawClayBear(cx - s * 0.12, cy + 4, s * 0.92, true, t * 4)}
        <g transform="translate(${(cx + s * 0.44).toFixed(1)}, ${(cy + 6).toFixed(1)})">
          <polygon points="0,-24 -20,10 20,10" fill="#FF6B6B" stroke="#FFFFFF" stroke-width="2.2"/>
          <rect x="-16" y="12" width="32" height="26" rx="6" fill="#FFD166" stroke="#FFFFFF" stroke-width="2.2"/>
        </g>`,
    },
    {
      main: '#F08A5D',
      depth: '#C7653B',
      drawIcon: (cx, cy, s) => `
        ${P.drawClayDrum(cx, cy + 4, s)}
        <text x="${(cx - s * 0.48).toFixed(1)}" y="${(cy - s * 0.24 + Math.sin(t * 5) * 4).toFixed(1)}" font-family="${P.FONT_STACK}" font-weight="900" font-size="22" fill="#E06D3B">♪</text>
        <text x="${(cx + s * 0.42).toFixed(1)}" y="${(cy - s * 0.28 + Math.cos(t * 5) * 4).toFixed(1)}" font-family="${P.FONT_STACK}" font-weight="900" font-size="22" fill="#FFB703">♫</text>`,
    },
  ];

  function drawIslandCard(idx, x, y, iw, ih) {
    const focused = focusTarget === idx;
    const pop = P.springPop(P.progress(localT, 0.12 + idx * 0.09, 0.7));
    const theme = islandThemes[idx];
    const info = c.islands[idx];
    const lift = (focused ? -12 : 0) + Math.sin(t * 2.4 + idx * 1.3) * 4;
    const scale = focused ? 1.055 : 1.0;
    const cx = x + iw / 2;
    const cy = y + ih / 2;
    const tintTop = P.mixHex(theme.main, '#FFFFFF', focused ? 0.76 : 0.86);
    const cntW = P.measurePillWidth(info.count, 16, 13);

    const children = `
      <rect x="${x + 4}" y="${y + lift + 4}" width="${iw - 8}" height="${ih * 0.66}" rx="28" fill="${tintTop}" opacity="0.65"/>
      ${P.drawPillBadge({
        cx: x + iw - 18 - cntW / 2,
        cy: y + lift + 34,
        text: info.count,
        fontSize: 16,
        bg: '#FFFFFF',
        fg: '#3B2C24',
        borderColor: theme.main,
        borderWidth: 2.5,
        padX: 13,
        padY: 5,
        shadow: false,
      })}
      ${theme.drawIcon(cx, y + lift + ih * 0.41, Math.min(iw, ih) * 0.50)}
      <rect x="${x + 3}" y="${y + lift + ih - 72}" width="${iw - 6}" height="69" rx="24" fill="${focused ? theme.main : '#FFFFFF'}"/>
      <text x="${cx}" y="${y + lift + ih - 39}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="25" fill="${focused ? '#FFFFFF' : '#3B2C24'}">${P.esc(info.name)}</text>
      <text x="${cx}" y="${y + lift + ih - 14}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="16" fill="${focused ? '#FFF8EB' : '#776355'}">${P.esc(info.sub)}</text>
    `;

    return `
    <g transform="translate(${cx}, ${cy}) scale(${(pop * scale).toFixed(3)}) translate(${-cx}, ${-cy})">
      ${P.drawFloatingPedestal(cx, y + lift + ih + 16, iw * 0.86, theme.main)}
      ${P.drawToyCard25D({
        x,
        y: y + lift,
        w: iw,
        h: ih,
        rx: 32,
        depthColor: theme.depth,
        depthOffset: 11,
        focused,
        focusColor: '#FFB703',
        children,
      })}
    </g>`;
  }

  if (!isVertical) {
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 66, eyebrow: c.act2Eyebrow, title: c.act2Title, sub: c.act2Sub, isVertical, lang, enterP: enter })}
      ${drawHeroTheaterCard(92, 246, 686, 636, focusTarget === -1)}
      ${drawIslandCard(0, 824, 246, 364, 276)}
      ${drawIslandCard(1, 1222, 246, 364, 276)}
      ${drawIslandCard(2, 824, 594, 364, 276)}
      ${drawIslandCard(3, 1222, 594, 364, 276)}
      ${P.drawRemoteController25D({
        cx: 1748,
        cy: 576,
        scale: 0.84,
        tiltDeg: -8,
        activeBtn,
        pressPulse,
      })}
    </g>`;
  } else {
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 96, eyebrow: c.act2Eyebrow, title: c.act2Title, sub: c.act2Sub, isVertical, lang, enterP: enter })}
      ${drawHeroTheaterCard(76, 300, 928, 434, focusTarget === -1)}
      ${drawIslandCard(0, 76, 784, 444, 286)}
      ${drawIslandCard(1, 560, 784, 444, 286)}
      ${drawIslandCard(2, 76, 1138, 444, 286)}
      ${drawIslandCard(3, 560, 1138, 444, 286)}
      ${P.drawRemoteController25D({
        cx: 540,
        cy: 1665,
        scale: 0.76,
        tiltDeg: -10,
        activeBtn,
        pressPulse,
      })}
    </g>`;
  }
}

// ==================== ACT 3 (10.5s – 16.0s): 4 Age Tiers & Montessori Scaffolding ====================
function renderAct3({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 10.5;
  const enter = P.easeOutCubic(P.progress(localT, 0, 0.6));

  // True 3-beat Montessori progression:
  // Beat 0 (0..1.65s): ① Watch (Isolate Red Apple vs softened Pear/Blueberries)
  // Beat 1 (1.65..3.35s): ② Follow (Bouncing ▼ Try Me arrow guides choice)
  // Beat 2 (3.35..5.5s): ③ Quiz (Arrow disappears -> at 3.85s OK confirms -> ★ Great Job ✓ + sparkles!)
  const mStage = localT < 1.65 ? 0 : localT < 3.35 ? 1 : 2;
  const solved = localT >= 3.85;
  const solvePop = solved ? P.springPop(P.progress(localT, 3.85, 0.55)) : 0;

  function drawTierCard(idx, x, y, cw, ch) {
    const tr = c.tiers[idx];
    const pop = P.springPop(P.progress(localT, 0.18 + idx * 0.24, 0.70));
    const cx = x + cw / 2;
    const cy = y + ch / 2;
    const soft = P.mixHex(tr.color, '#FFFFFF', 0.85);
    const agePillW = P.measurePillWidth(tr.age, 19, 18);
    const daysPillW = P.measurePillWidth(tr.days, 15, 13);

    const children = `
      <rect x="${x + 4}" y="${y + 4}" width="${cw - 8}" height="62" rx="24" fill="${soft}"/>
      ${P.drawPillBadge({
        cx: x + 18 + agePillW / 2,
        cy: y + 35,
        text: tr.age,
        fontSize: 19,
        bg: tr.color,
        fg: '#FFFFFF',
        borderColor: '#FFFFFF',
        borderWidth: 2.5,
        padX: 18,
        padY: 7,
        shadow: false,
      })}
      ${P.drawPillBadge({
        cx: x + cw - 18 - daysPillW / 2,
        cy: y + 35,
        text: tr.days,
        fontSize: 15,
        bg: '#FFFFFF',
        fg: tr.depth,
        borderColor: P.mixHex(tr.color, '#FFFFFF', 0.45),
        borderWidth: 2,
        padX: 13,
        padY: 5,
        shadow: false,
      })}
      <text x="${x + 24}" y="${y + 110}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 29 : 28}" fill="#3B2C24">${P.esc(tr.name)}</text>
      <text x="${x + 24}" y="${y + 146}" font-family="${P.FONT_STACK}" font-weight="800" font-size="18.5" fill="${tr.depth}">${P.esc(tr.meta)}</text>
      <text x="${x + 24}" y="${y + 184}" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 19.5 : 17.5}" fill="#655244">${P.esc(tr.desc)}</text>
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
    const stepPills = c.montessoriStages
      .map((st, idx) => {
        const active = idx === mStage && !solved;
        const done = idx < mStage || (idx === 2 && solved);
        const px = x + cw * (0.20 + idx * 0.30);
        return P.drawPillBadge({
          cx: px,
          cy: y + 46,
          text: done ? `✓ ${st}` : st,
          fontSize: isVertical ? 17 : 19,
          bg: active ? '#FFB703' : done ? '#43B581' : '#F4ECE0',
          fg: active ? '#3B2C24' : done ? '#FFFFFF' : '#776355',
          borderColor: active ? '#3B2C24' : done ? '#2B875C' : '#E2D3B8',
          borderWidth: 2.5,
          padX: isVertical ? 16 : 22,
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
      <text x="${x + cw / 2}" y="${y + 108}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="800" font-size="${isVertical ? 22.5 : 24.5}" fill="#3B2C24">${P.esc(c.montessoriPrompts[mStage])}</text>

      <!-- Option 1: Sculpted 3D Clay Green Pear -->
      <g opacity="${distractorOp}">
        <rect x="${centers[0] - slotW / 2}" y="${slotY}" width="${slotW}" height="${slotH}" rx="26" fill="#F6EFE2" stroke="#E2D3B8" stroke-width="3"/>
        ${P.drawClayPear(centers[0], slotY + slotH * 0.55, 41)}
      </g>

      <!-- Option 2: Sculpted 3D Clay Red Apple -->
      <g transform="translate(${centers[1]}, ${slotY + slotH / 2}) scale(${(1 + 0.07 * solvePop).toFixed(3)}) translate(${-centers[1]}, ${-(slotY + slotH / 2)})">
        <rect x="${centers[1] - slotW / 2}" y="${slotY}" width="${slotW}" height="${slotH}" rx="26" fill="#FFF9E6" stroke="${solved ? '#43B581' : '#FFB703'}" stroke-width="6" filter="url(#glowGold)"/>
        ${P.drawClayApple(centers[1], slotY + slotH * 0.56, 44)}
        ${topAppleBadge}
      </g>

      <!-- Option 3: Sculpted 3D Clay Blueberry Trio -->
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
      <!-- Golden Spiral Progression Connector Arc behind the 4 Tier Cards -->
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
      ${drawSectionHeader({ cx: w / 2, y: 96, eyebrow: c.act3Eyebrow, title: c.act3Title, sub: c.act3Sub, isVertical, lang, enterP: enter })}
      ${drawTierCard(0, 76, 316, cw, ch)}
      ${drawTierCard(1, 558, 316, cw, ch)}
      ${drawTierCard(2, 76, 576, cw, ch)}
      ${drawTierCard(3, 558, 576, cw, ch)}
      ${drawMontessoriCard(76, 864, 928, 392)}
      <g transform="translate(0, 1315)">
        ${P.drawClayBear(230, 185, 136, true, t * 5)}
        ${P.drawScallopedStickerMedal({ cx: 540, cy: 175, r: 96, accentColor: '#FF6B6B', iconType: 'apple', label: lang === 'zh' ? '零挫败温柔引导' : 'Zero-Stress Hints', scale: 1, rotDeg: Math.sin(t * 2) * 4 })}
        ${P.drawClaySheep(850, 190, 136)}
      </g>
    </g>`;
  }
}

// ==================== ACT 4 (16.0s – 21.5s): 10 Interactive Theater Engines ====================
function renderAct4({ t, w, h, isVertical, lang }) {
  const c = COPY[lang];
  const localT = t - 16.0;
  const enter = P.easeOutCubic(P.progress(localT, 0, 0.55));
  const mixDone = t >= 17.25;
  const mixP = P.easeInOutCubic(P.progress(t, 16.7, 0.75));
  const trainSnap = P.easeOutBack(P.progress(t, 18.2, 0.85));
  const boatSnap = P.easeOutBack(P.progress(t, 19.3, 0.75));

  function drawEngineCard(idx, x, y, cw, ch) {
    const info = c.engines[idx];
    const accents = [
      { main: '#FF8C42', depth: '#D46822' },
      { main: '#D64550', depth: '#A62B35' },
      { main: '#38B6E8', depth: '#1F8BB8' },
      { main: '#9370DB', depth: '#6B4BB0' },
    ][idx];
    const pop = P.springPop(P.progress(localT, 0.1 + idx * 0.12, 0.68));
    const cx = x + cw / 2;
    const cy = y + ch / 2;

    let stageArt = '';
    const artX = x + cw * 0.73;
    const artY = y + ch * 0.55;

    if (idx === 0) {
      // Upgraded Corked Glass Paint Bottles + Handled Cauldron + Swirling Vortex
      const liqCol = P.mixHex('#EF5B5B', '#FF8C42', mixP);
      const bLift = (t * 36) % 34;
      stageArt = `
      <g transform="translate(${artX.toFixed(1)}, ${artY.toFixed(1)})">
        <g transform="translate(-84, -76) rotate(40)">
          <rect x="-7" y="-36" width="14" height="12" rx="3" fill="#B5835A"/>
          <rect x="-17" y="-26" width="34" height="50" rx="12" fill="#EF5B5B" stroke="#FFFFFF" stroke-width="3.5"/>
          <rect x="-10" y="-18" width="8" height="32" rx="4" fill="#FFFFFF" opacity="0.35"/>
        </g>
        <g transform="translate(84, -76) rotate(-40)">
          <rect x="-7" y="-36" width="14" height="12" rx="3" fill="#B5835A"/>
          <rect x="-17" y="-26" width="34" height="50" rx="12" fill="#FFD166" stroke="#FFFFFF" stroke-width="3.5"/>
          <rect x="-10" y="-18" width="8" height="32" rx="4" fill="#FFFFFF" opacity="0.38"/>
        </g>
        <line x1="-58" y1="-52" x2="-22" y2="-10" stroke="#EF5B5B" stroke-width="8" stroke-linecap="round"/>
        <line x1="58" y1="-52" x2="22" y2="-10" stroke="#FFD166" stroke-width="8" stroke-linecap="round"/>
        ${P.drawClaySphere(-18, -22 - bLift, 11, liqCol)}
        ${P.drawClaySphere(20, -14 - ((bLift + 16) % 34), 14, '#FFB703')}
        ${P.drawGroundShadow(0, 74, 88, 16, 0.20)}
        <!-- Side Ring Handles -->
        <circle cx="-76" cy="24" r="13" fill="none" stroke="#F6C445" stroke-width="5"/>
        <circle cx="76" cy="24" r="13" fill="none" stroke="#F6C445" stroke-width="5"/>
        <rect x="-74" y="-8" width="148" height="76" rx="36" fill="#3D314A" stroke="#F6C445" stroke-width="5"/>
        <ellipse cx="0" cy="-8" rx="68" ry="18" fill="${liqCol}" stroke="#F6C445" stroke-width="4"/>
        <ellipse cx="0" cy="-8" rx="38" ry="8" fill="#FFF3B0" opacity="0.55"/>
        ${mixDone ? P.drawFourPointSparkle(0, -56, 20, '#FFC300', 1) : ''}
      </g>`;
    } else if (idx === 1) {
      // Upgraded Pattern Train with Cowcatcher, Sleepers & A-B-A Badges
      const snapX = P.lerp(48, 0, clamp01(trainSnap));
      let sleepers = '';
      for (let s = -124; s <= 128; s += 28) {
        sleepers += `<rect x="${s}" y="41" width="12" height="7" rx="2" fill="#8D5B38"/>`;
      }
      stageArt = `
      <g transform="translate(${(artX - 14).toFixed(1)}, ${(artY + 12).toFixed(1)})">
        ${sleepers}
        <line x1="-134" y1="40" x2="140" y2="40" stroke="#B5835A" stroke-width="6" stroke-linecap="round"/>
        <polygon points="-120,10 -134,32 -116,32" fill="#FFC300"/>
        <rect x="-118" y="-22" width="54" height="52" rx="12" fill="#D64550" stroke="#F6C445" stroke-width="3.5"/>
        <rect x="-94" y="-12" width="20" height="16" rx="4" fill="#D8F3FA"/>
        <rect x="-112" y="-42" width="15" height="22" rx="4" fill="#3D405B"/>
        ${P.drawClaySphere(-104, -56 - Math.abs(Math.sin(t * 4)) * 10, 11, '#FFD166')}

        <!-- Coupled Pattern Cars: A (Red) - B (Blue) - A (Red snapping) -->
        <rect x="-54" y="-12" width="46" height="42" rx="10" fill="#EF5B5B" stroke="#FFFFFF" stroke-width="3"/>
        <text x="-31" y="15" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="18" fill="#FFFFFF">A</text>
        <rect x="-1" y="-12" width="46" height="42" rx="10" fill="#38B6E8" stroke="#FFFFFF" stroke-width="3"/>
        <text x="22" y="15" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="18" fill="#FFFFFF">B</text>
        <g transform="translate(${snapX.toFixed(1)}, 0)">
          <rect x="52" y="-12" width="46" height="42" rx="10" fill="#EF5B5B" stroke="#FFC300" stroke-width="4"/>
          <text x="75" y="15" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="18" fill="#FFFFFF">A</text>
        </g>
        ${[-92, -31, 22, 75 + snapX].map((wx) => `${P.drawClaySphere(wx, 35, 11.5, '#3D405B')}<circle cx="${wx.toFixed(1)}" cy="35" r="4" fill="#FFC300"/>`).join('')}
      </g>`;
    } else if (idx === 2) {
      // Upgraded Make-10 Boat with Cute Sailor Frog Captain & Waves
      let slots = '';
      for (let i = 0; i < 10; i++) {
        const col = i % 5;
        const row = Math.floor(i / 5);
        const sx = -72 + col * 38;
        const sy = -34 + row * 32;
        const isInitial7 = i < 7;
        const filled = isInitial7 || boatSnap > 0.35;
        slots += `<rect x="${sx - 15}" y="${sy - 12}" width="30" height="24" rx="7" fill="${filled ? '#E6F9EC' : '#FFF4D6'}" stroke="${isInitial7 ? '#43B581' : '#FFB703'}" stroke-width="2.5"/>`;
        if (filled) {
          slots += P.drawClaySphere(sx, sy, 9.5, isInitial7 ? '#52B788' : '#FFB703');
        }
      }
      stageArt = `
      <g transform="translate(${artX.toFixed(1)}, ${(artY + Math.sin(t * 3.2) * 5).toFixed(1)})">
        <!-- Frog Captain at Bow -->
        <g transform="translate(-108, -10)">
          ${P.drawMiniAnimalHead('frog', 0, 0, 18)}
          <rect x="-13" y="-23" width="26" height="8" rx="4" fill="#FFFFFF" stroke="#1F4E8C" stroke-width="2"/>
        </g>
        ${slots}
        <path d="M -126 18 L 112 18 L 90 54 L -102 54 Z" fill="#C98A4B" stroke="#8D5B38" stroke-width="4" stroke-linejoin="round"/>
        <rect x="-130" y="48" width="252" height="16" rx="8" fill="#38B6E8" opacity="0.88"/>
        <rect x="-102" y="53" width="188" height="6" rx="3" fill="#A8E6FF" opacity="0.75"/>
      </g>`;
    } else {
      // Upgraded 3x3 Treehouse Animal Sudoku (Bear, Bunny, Frog faces!) + Dripping Golden Honey Jar
      const gridTypes = ['bear', 'bunny', 'frog', 'frog', 'bear', 'bunny', 'bunny', 'frog', 'bear'];
      let cells = '';
      for (let i = 0; i < 9; i++) {
        const gx = -94 + (i % 3) * 44;
        const gy = -44 + Math.floor(i / 3) * 44;
        const isTarget = i === 8;
        cells += `<rect x="${gx - 19}" y="${gy - 19}" width="38" height="38" rx="10" fill="${isTarget ? '#FFF3C4' : '#FFFBF2'}" stroke="${isTarget ? '#FFB703' : '#C88E55'}" stroke-width="${isTarget ? 4 : 2.5}"/>`;
        cells += P.drawMiniAnimalHead(gridTypes[i], gx, gy, 11.5);
      }
      stageArt = `
      <g transform="translate(${artX.toFixed(1)}, ${artY.toFixed(1)})">
        ${cells}
        <g transform="translate(76, -16)">
          ${P.drawPillBadge({ cx: 0, cy: -26, text: '▶ ▼ ▶', fontSize: 16, bg: '#9370DB', fg: '#FFFFFF', borderColor: '#FFFFFF', borderWidth: 2.5, padX: 14, padY: 5 })}
          <rect x="-25" y="10" width="50" height="52" rx="16" fill="#FFB703" stroke="#B56E3B" stroke-width="4"/>
          <path d="M -18 14 Q -8 28 0 18 Q 10 30 18 14" fill="#FFE680"/>
          <rect x="-29" y="4" width="58" height="13" rx="6" fill="#B56E3B"/>
        </g>
      </g>`;
    }

    const ls = lang === 'en' ? 0.6 : 0;
    const tagW = P.measurePillWidth(info.tag, 16, 18, ls);
    const children = `
      ${P.drawPillBadge({
        cx: x + 28 + tagW / 2,
        cy: y + 46,
        text: info.tag,
        fontSize: 16,
        letterSpacing: ls,
        bg: P.mixHex(accents.main, '#FFFFFF', 0.84),
        fg: accents.depth,
        borderColor: accents.main,
        borderWidth: 2.5,
        padX: 18,
        padY: 6,
        shadow: false,
      })}
      <text x="${x + 28}" y="${y + 114}" font-family="${P.FONT_STACK}" font-weight="900" font-size="${isVertical ? 32 : 33}" fill="#3B2C24">${P.esc(info.title)}</text>
      <text x="${x + 28}" y="${y + 156}" font-family="${P.FONT_STACK}" font-weight="700" font-size="${isVertical ? 21 : 21.5}" fill="#655244">${P.esc(info.desc)}</text>
      ${stageArt}
    `;

    return `
    <g transform="translate(${cx}, ${cy}) scale(${pop.toFixed(3)}) translate(${-cx}, ${-cy})" opacity="${clamp01(pop)}">
      ${P.drawToyCard25D({
        x,
        y,
        w: cw,
        h: ch,
        rx: 34,
        depthColor: accents.depth,
        depthOffset: 12,
        focused: idx === 0 && mixDone,
        focusColor: '#FFB703',
        children,
      })}
    </g>`;
  }

  if (!isVertical) {
    const cw = 824;
    const ch = 344;
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 60, eyebrow: c.act4Eyebrow, title: c.act4Title, sub: c.act4Sub, isVertical, lang, enterP: enter })}
      ${drawEngineCard(0, 114, 232, cw, ch)}
      ${drawEngineCard(1, 982, 232, cw, ch)}
      ${drawEngineCard(2, 114, 616, cw, ch)}
      ${drawEngineCard(3, 982, 616, cw, ch)}
    </g>`;
  } else {
    const cw = 928;
    const ch = 318;
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 88, eyebrow: c.act4Eyebrow, title: c.act4Title, sub: c.act4Sub, isVertical, lang, enterP: enter })}
      ${drawEngineCard(0, 76, 286, cw, ch)}
      ${drawEngineCard(1, 76, 640, cw, ch)}
      ${drawEngineCard(2, 76, 994, cw, ch)}
      ${drawEngineCard(3, 76, 1348, cw, ch)}
    </g>`;
  }
}

// ==================== ACT 5 (21.5s – 26.2s): Treasure Chest Pop, 12 Stickers & Parent Care ====================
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
      { icon: 'bunny', col: '#52B788', dx: -cw * 0.33, dy: -ch * 0.24, rot: -10 },
      { icon: 'basket', col: '#FF6B6B', dx: -cw * 0.16, dy: -ch * 0.36, rot: -5 },
      { icon: 'sheep', col: '#38B6E8', dx: 0, dy: -ch * 0.40, rot: 0 },
      { icon: 'drum', col: '#F08A5D', dx: cw * 0.17, dy: -ch * 0.36, rot: 6 },
      { icon: 'bear', col: '#9370DB', dx: cw * 0.34, dy: -ch * 0.24, rot: 11 },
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
          r: isVertical ? 62 : 68,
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
        cy: y + 50,
        text: opened ? c.chestOpened : c.chestLocked,
        fontSize: isVertical ? 21 : 23,
        bg: opened ? '#43B581' : '#FFF6DC',
        fg: opened ? '#FFFFFF' : '#3B2C24',
        borderColor: opened ? '#FFFFFF' : '#FFB703',
        borderWidth: 3.5,
        padX: 26,
        padY: 10,
      })}
      ${confetti}
      ${P.drawTreasureChest({
        cx: chestCx,
        cy: chestCy + (opened ? 36 : 0),
        w: isVertical ? 244 : 264,
        h: isVertical ? 200 : 214,
        openProgress: clamp01(openP),
        rockDeg,
        pulse: 0.7 + 0.3 * Math.sin(t * 6),
      })}
      <!-- Cheering Little Bear Beside the Treasure Chest -->
      ${P.drawClayBear(chestCx + (isVertical ? 198 : 216), chestCy + (opened ? 62 : 34), isVertical ? 114 : 124, true, t * 5.8)}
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

  function drawParentMapCard(x, y, cw, ch) {
    let nodes = '';
    const cols = 6;
    const nw = (cw - 76) / cols;
    const row1Y = y + 138;
    const row2Y = y + 198;
    const trail = `
      <line x1="${x + 48}" y1="${row1Y}" x2="${x + cw - 48}" y2="${row1Y}" stroke="#DCC9AF" stroke-width="5" stroke-dasharray="10 8"/>
      <line x1="${x + 48}" y1="${row2Y}" x2="${x + cw - 48}" y2="${row2Y}" stroke="#DCC9AF" stroke-width="5" stroke-dasharray="10 8"/>`;
    for (let i = 0; i < 12; i++) {
      const r = Math.floor(i / 6);
      const col = i % 6;
      const nx = x + 28 + col * (nw + 4);
      const ny = y + 114 + r * 60;
      const done = i < 5;
      const today = i === 5;
      nodes += `<rect x="${nx.toFixed(1)}" y="${ny.toFixed(1)}" width="${(nw - 6).toFixed(1)}" height="48" rx="13" fill="${today ? '#FFF3C4' : done ? '#E6F7EE' : '#F6EFE2'}" stroke="${today ? '#FFB703' : done ? '#43B581' : '#E2D3B8'}" stroke-width="2.5"/>`;
      nodes += `<text x="${(nx + (nw - 6) / 2).toFixed(1)}" y="${(ny + 31).toFixed(1)}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="15.5" fill="${today ? '#B87400' : done ? '#2B875C' : '#776355'}">D${i + 1}${done ? '✓' : today ? '★' : ''}</text>`;
    }
    const children = `
      <circle cx="${x + 44}" cy="${y + 44}" r="16" fill="#43B581"/>
      <polygon points="${x + 44},${y + 33} ${x + 49},${y + 44} ${x + 44},${y + 55} ${x + 39},${y + 44}" fill="#FFFFFF"/>
      <text x="${x + 70}" y="${y + 53}" font-family="${P.FONT_STACK}" font-weight="900" font-size="25" fill="#3B2C24">${P.esc(c.parentMapTitle)}</text>
      <text x="${x + 28}" y="${y + 88}" font-family="${P.FONT_STACK}" font-weight="700" font-size="18.5" fill="#655244">${P.esc(c.parentMapDesc)}</text>
      ${trail}
      ${nodes}
    `;
    return P.drawToyCard25D({ x, y, w: cw, h: ch, rx: 32, depthColor: '#2B875C', depthOffset: 11, children });
  }

  function drawEyeCareCard(x, y, cw, ch) {
    const clipId = `eyeClip_${isVertical ? 'v' : 'h'}`;
    const zFloat = Math.sin(t * 2.8) * 6;
    const gateText = lang === 'zh' ? '家长解锁：7 + 5 = 12 ✓' : 'Parent Gate: 7 + 5 = 12 ✓';
    const gateW = P.measurePillWidth(gateText, 18, 20);
    const children = `
      <defs><clipPath id="${clipId}"><rect x="${x}" y="${y}" width="${cw}" height="${ch}" rx="32"/></clipPath></defs>
      <g clip-path="url(#${clipId})">
        <rect x="${x}" y="${y}" width="${cw}" height="${ch}" fill="url(#starryNight)"/>
        <circle cx="${x + cw - 46}" cy="${y + 46}" r="22" fill="#FBE79A"/>
        <circle cx="${x + cw - 37}" cy="${y + 39}" r="19" fill="#1F2B4D"/>
        ${P.drawFourPointSparkle(x + cw - 88, y + 38, 7.5, '#FFF3B0', 0.85)}
        ${P.drawFourPointSparkle(x + cw - 48, y + 92, 6.5, '#FFF3B0', 0.75)}

        <circle cx="${x + 44}" cy="${y + 45}" r="15" fill="#38B6E8"/>
        <text x="${x + 44}" y="${y + 51}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="16" fill="#FFFFFF">★</text>
        <text x="${x + 68}" y="${y + 53}" font-family="${P.FONT_STACK}" font-weight="900" font-size="24" fill="#FFF8E8">${P.esc(c.eyeCareTitle)}</text>
        <text x="${x + 28}" y="${y + 88}" font-family="${P.FONT_STACK}" font-weight="700" font-size="18.5" fill="#D5E1F8">${P.esc(c.eyeCareDesc)}</text>

        <!-- Tucked-In Sleeping Bear Illustration (from EyeCareRestScreen.kt) -->
        ${P.drawSleepingBearIllustration(x + cw - (isVertical ? 140 : 112), y + ch * 0.56, isVertical ? 116 : 112, zFloat)}

        ${P.drawPillBadge({
          cx: x + 28 + gateW / 2,
          cy: y + ch - 52,
          text: gateText,
          fontSize: 18,
          bg: '#FFFBF2',
          fg: '#3B2C24',
          borderColor: '#FFB703',
          borderWidth: 3,
          padX: 20,
          padY: 10,
        })}
      </g>
    `;
    return P.drawToyCard25D({ x, y, w: cw, h: ch, rx: 32, depthColor: '#16203B', depthOffset: 11, children });
  }

  if (!isVertical) {
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 58, eyebrow: c.act5Eyebrow, title: c.act5Title, sub: c.act5Sub, isVertical, lang, enterP: enter })}
      ${drawChestStageCard(96, 232, 1020, 710)}
      ${drawParentMapCard(1152, 232, 672, 336)}
      ${drawEyeCareCard(1152, 606, 672, 336)}
    </g>`;
  } else {
    return `
    <g opacity="${enter.toFixed(3)}">
      ${drawSectionHeader({ cx: w / 2, y: 86, eyebrow: c.act5Eyebrow, title: c.act5Title, sub: c.act5Sub, isVertical, lang, enterP: enter })}
      ${drawChestStageCard(76, 286, 928, 760)}
      ${drawParentMapCard(76, 1088, 928, 256)}
      ${drawEyeCareCard(76, 1380, 928, 224)}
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
    const cardW = 1360;
    const cardH = 680;
    const cardX = cx - cardW / 2;
    const cardY = 190;

    let badges = '';
    const fs = lang === 'zh' ? 20.5 : 19;
    const widths = c.act6Badges.map((b) => measureDotPillWidth(b.text, fs, 22));
    const totalW = widths.reduce((a, b) => a + b, 0) + 18 * 2;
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
        padX: 22,
        padY: 12,
      });
      curX += bw + 18;
    });

    const inner = `
      ${P.drawSunburst(cx, cardY + 145, 250, 16, t * 14, '#FFC300', 0.24)}
      <g filter="url(#shadowLg)">
        <rect x="${cx - 88}" y="${cardY + 42}" width="176" height="176" rx="44" fill="#FFFBF2" stroke="#FFB703" stroke-width="6"/>
        <clipPath id="logoClip6H"><rect x="${cx - 78}" y="${cardY + 52}" width="156" height="156" rx="36"/></clipPath>
        <image href="${P.LOGO_URI}" x="${cx - 78}" y="${cardY + 52}" width="156" height="156" clip-path="url(#logoClip6H)"/>
      </g>

      <text x="${cx}" y="${cardY + 308}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="76" fill="#3B2C24">${P.esc(c.act6Title)}</text>
      <text x="${cx}" y="${cardY + 374}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="29" fill="#5E4B3E">${P.esc(c.act6Sub)}</text>

      ${badges}

      ${P.drawPillBadge({
        cx,
        cy: cardY + 586,
        text: c.act6Cta,
        fontSize: 25,
        bg: '#43B581',
        fg: '#FFFFFF',
        borderColor: '#FFFFFF',
        borderWidth: 4,
        depthColor: '#2B875C',
        padX: 38,
        padY: 15,
      })}

      ${P.drawClayBear(cardX + 124, cardY + 265, 168, true, t * 5.2)}
      ${P.drawClayBunny(cardX + cardW - 124, cardY + 275, 164, Math.sin(t * 4.6) * 7)}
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
    const cardH = 1140;
    const cardX = cx - cardW / 2;
    const cardY = 320;

    const badgeStack = c.act6Badges
      .map((b, idx) =>
        drawDotPillBadge({
          cx,
          cy: cardY + 570 + idx * 88,
          dotColor: b.dot,
          text: b.text,
          fontSize: 23,
          bg: '#FFFBF2',
          fg: '#3B2C24',
          borderColor: b.dot,
          borderWidth: 3.5,
          depthColor: '#E2D3B8',
          padX: 28,
          padY: 14,
        })
      )
      .join('');

    const inner = `
      ${P.drawSunburst(cx, cardY + 165, 250, 16, t * 14, '#FFC300', 0.24)}
      <g filter="url(#shadowLg)">
        <rect x="${cx - 100}" y="${cardY + 58}" width="200" height="200" rx="50" fill="#FFFBF2" stroke="#FFB703" stroke-width="6"/>
        <clipPath id="logoClip6V"><rect x="${cx - 88}" y="${cardY + 70}" width="176" height="176" rx="40"/></clipPath>
        <image href="${P.LOGO_URI}" x="${cx - 88}" y="${cardY + 70}" width="176" height="176" clip-path="url(#logoClip6V)"/>
      </g>

      <text x="${cx}" y="${cardY + 362}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="900" font-size="${lang === 'zh' ? 74 : 64}" fill="#3B2C24">${P.esc(c.act6Title)}</text>
      <text x="${cx}" y="${cardY + 432}" text-anchor="middle" font-family="${P.FONT_STACK}" font-weight="700" font-size="${lang === 'zh' ? 27 : 24.5}" fill="#5E4B3E">${P.esc(c.act6Sub)}</text>

      ${badgeStack}

      ${P.drawPillBadge({
        cx,
        cy: cardY + 895,
        text: c.act6Cta,
        fontSize: lang === 'zh' ? 24 : 23,
        bg: '#43B581',
        fg: '#FFFFFF',
        borderColor: '#FFFFFF',
        borderWidth: 4,
        depthColor: '#2B875C',
        padX: 32,
        padY: 15,
      })}

      ${P.drawClayBear(cardX + 185, cardY + 1025, 146, true, t * 5.2)}
      ${P.drawRainbowBasket(cx, cardY + 1038, 128)}
      ${P.drawClayBunny(cardX + cardW - 185, cardY + 1030, 142, Math.sin(t * 4.6) * 7)}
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

  const progW = w * clamp01(t / 30.0);

  return `<svg xmlns="http://www.w3.org/2000/svg" width="${w}" height="${h}" viewBox="0 0 ${w} ${h}">
    ${P.buildGlobalDefs()}
    ${P.drawStorybookBackdrop(w, h, t, goldenBoost)}
    ${activeLayers}
    <rect x="0" y="${h - 8}" width="${progW.toFixed(1)}" height="8" fill="#FFB703" opacity="0.82"/>
  </svg>`;
}

module.exports = { renderFrameSvg };
