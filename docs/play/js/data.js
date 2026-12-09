// 内容数据。真实项目里这些来自 content pack JSON，可热扩展；
// 原型阶段先内联，结构和外部包保持一致。

export const ISLANDS = [
  { id: 'color',   name: '颜色',   en: 'Colors',   kind: 'color',   color: '#ef7b6c', voice: 'zh_island_color',   ready: true },
  { id: 'number',  name: '数字',   en: 'Numbers',  kind: 'number',  color: '#5b9be8', voice: 'zh_island_number',  ready: false },
  { id: 'logic',   name: '逻辑',   en: 'Logic',    kind: 'logic',   color: '#a98ae0', voice: 'zh_island_logic',   ready: false },
  { id: 'animal',  name: '动物',   en: 'Animals',  kind: 'animal',  color: '#6fc47a', voice: 'zh_island_animal',  ready: false },
  { id: 'vehicle', name: '交通',   en: 'Vehicles', kind: 'vehicle', color: '#f0a94c', voice: 'zh_island_vehicle', ready: false },
  { id: 'dino',    name: '恐龙',   en: 'Dinos',    kind: 'dino',    color: '#4fbfae', voice: 'zh_island_dino',    ready: false },
  { id: 'garden',  name: '花园',   en: 'Garden',   kind: 'garden',  color: '#ef92b4', voice: 'zh_island_garden',  ready: false },
  { id: 'weather', name: '天气',   en: 'Weather',  kind: 'weather', color: '#6cc3e8', voice: 'zh_island_weather', ready: false },
  { id: 'music',   name: '音乐',   en: 'Music',    kind: 'music',   color: '#8d8ee8', voice: 'zh_island_music',   ready: false },
];

// 每个颜色配一个水果/植物，孩子靠"物体颜色"来认，而不是纯色块
export const COLOR_ITEMS = [
  { key: 'red',    label: '红色', voice: 'zh_q_color_red',    color: '#e8564d', fruit: 'apple',  name: '苹果' },
  { key: 'yellow', label: '黄色', voice: 'zh_q_color_yellow', color: '#f2c14e', fruit: 'banana', name: '香蕉' },
  { key: 'blue',   label: '蓝色', voice: 'zh_q_color_blue',   color: '#5b8fd6', fruit: 'berry',  name: '蓝莓' },
  { key: 'green',  label: '绿色', voice: 'zh_q_color_green',  color: '#63bd6a', fruit: 'leaf',   name: '叶子' },
  { key: 'orange', label: '橙色', voice: 'zh_q_color_orange', color: '#f09248', fruit: 'orange', name: '橘子' },
  { key: 'purple', label: '紫色', voice: 'zh_q_color_purple', color: '#9b7fd4', fruit: 'grape',  name: '葡萄' },
  { key: 'pink',   label: '粉色', voice: 'zh_q_color_pink',   color: '#ef8fb8', fruit: 'flower', name: '小花' },
];

export const ROUNDS_PER_LEVEL = 5;

export function shuffle(list) {
  const a = list.slice();
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
}

// 一局 5 题：每题一个目标颜色 + 2 个干扰项
export function buildRounds(count = ROUNDS_PER_LEVEL) {
  const picks = shuffle(COLOR_ITEMS).slice(0, count);
  return picks.map((target) => {
    const others = shuffle(COLOR_ITEMS.filter((c) => c.key !== target.key)).slice(0, 2);
    return { target, choices: shuffle([target, ...others]) };
  });
}
