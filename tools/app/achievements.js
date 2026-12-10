// The Game Center achievements (docs/APP_STORE.md, step 3; Matt picked the list, 9 December 2026): their badges, drawn
// from the game's own icons in js/game.js, as 1024x1024 PNGs in app/achievements/, and app/achievements/README.md with
// what goes into App Store Connect for each one (ID, title, both descriptions, points). The IDs must match ACHIEVEMENTS
// in js/game.js (this script checks), and they're fixed for good once they're in App Store Connect.
// Usage: node tools/app/achievements.js            (add --sheet FILE for one picture of them all, to show Matt)
const fs = require('fs'), path = require('path');
const { browser } = require('../screens/common');
const root = path.resolve(__dirname, '../..'), out = path.join(root, 'app/achievements');
const src = fs.readFileSync(path.join(root, 'web/src/main/webapp/js/game.js'), 'utf8');
const ICONS_SRC = src.slice(src.indexOf('  const ICONS = {'), src.indexOf('  const icon = (k, px)'));
const FONT = path.join(root, 'web/src/main/webapp/fonts/fredoka-latin.woff2');
// each room's colour in the game (ROOMS in js/game.js): a floor's badge shows its boss room's drawing on that colour, as
// the floor maps do (the room drawings are light, for a dark tile)
const ROOM_BG = Object.fromEntries([...src.matchAll(/name:'([^']+)',\s*bg:'(#[0-9a-f]{6})'/g)].map(m => [m[1], m[2]]));

// colour of the ring: the climb gold, bosses red, flames orange, the daily navy
const GOLD = '#d9a43a', RED = '#a8353a', FLAME = '#b5622a', NAVY = '#2f4f8f';
// [id, title, before (not yet earned), after (earned), points, ring, icon, number]. Points add up to 460 of Apple's 1000
// (Matt, 9 December 2026: halved, so later achievements have room). A live achievement's points can never change.
const LIST = [
  ['floor.outside', 'Through the Gate', 'Clear the Outside and reach the castle gate.', 'You cleared the Outside and reached the castle gate.', 5, GOLD, 'Gate'],
  ['floor.cellars', 'Cellars Cleared', 'Clear every level in the cellars.', 'You cleared the cellars.', 10, GOLD, 'Kitchens'],
  ['floor.first_floor', 'First Floor Cleared', 'Clear every level on the first floor.', 'You cleared the first floor.', 15, GOLD, 'Gallery'],
  ['floor.second_floor', 'Second Floor Cleared', 'Clear every level on the second floor.', 'You cleared the second floor.', 20, GOLD, 'Armory'],
  ['floor.third_floor', 'Third Floor Cleared', 'Clear every level on the third floor.', 'You cleared the third floor.', 25, GOLD, 'Trophy room'],
  ['floor.fourth_floor', 'Fourth Floor Cleared', 'Clear every level on the fourth floor.', 'You cleared the fourth floor.', 30, GOLD, 'Clock tower'],
  ['floor.royal_floor', 'Royal Floor Cleared', 'Clear every level on the royal floor.', 'You cleared the royal floor.', 35, GOLD, 'Throne room'],
  ['floor.towers', 'On the Roof', 'Clear the towers and the roof.', 'You cleared the towers and the roof.', 40, GOLD, 'Belfry'],
  ['floor.top', 'Top of the Castle', 'Help Pip reach the very top of the castle.', 'Pip made it to the top of the castle!', 50, GOLD, 'Tower top'],
  ['boss.first', 'Boss Beaten', 'Beat your first boss level.', 'You beat your first boss level.', 5, RED, 'crown'],
  ['boss.all', 'Every Boss', 'Beat all nine boss levels.', 'You beat all nine boss levels.', 50, RED, 'crown', '9'],
  ['boss.clean', 'No Help Needed', 'Beat a boss level without using a hint.', 'You beat a boss level without a single hint.', 15, RED, 'crown', 'tick'],
  ['flame.first', 'Extra Hard', 'Solve your first extra-hard level.', 'You solved your first extra-hard level.', 10, FLAME, 'flame'],
  ['flame.ten', 'Ten Flames', 'Solve ten extra-hard levels.', 'You solved ten extra-hard levels.', 20, FLAME, 'flame', '10'],
  ['daily.first', 'Daily Puzzler', 'Solve a daily puzzle.', 'You solved your first daily puzzle.', 5, NAVY, 'calendar'],
  ['streak.7', 'One Week', 'Solve the daily puzzle 7 days in a row.', 'You solved the daily puzzle 7 days in a row.', 10, NAVY, 'paws', '7'],
  ['streak.30', 'One Month', 'Solve the daily puzzle 30 days in a row.', 'You solved the daily puzzle 30 days in a row.', 25, NAVY, 'paws', '30'],
  ['streak.100', 'Hundred Days', 'Solve the daily puzzle 100 days in a row.', 'You solved the daily puzzle 100 days in a row.', 40, NAVY, 'paws', '100'],
  ['streak.365', 'A Whole Year', 'Solve the daily puzzle 365 days in a row.', 'You solved the daily puzzle every day for a year.', 50, NAVY, 'paws', '365'],
];

// the IDs in the game (ACHIEVEMENTS in js/game.js): floors from FLOOR_IDS, the rest written out
const floors = JSON.parse(/const FLOOR_IDS = (\[[^\]]*\])/.exec(src)[1].replace(/'/g, '"')).map(f => 'floor.' + f);
const others = [...src.slice(src.indexOf('const ACHIEVEMENTS = ['), src.indexOf('const earnedAchievements')).matchAll(/\['([a-z]+\.[a-z0-9_]+)'/g)].map(m => m[1]);
const streaks = JSON.parse(/\.\.\.(\[[0-9, ]+\])\.map\(n => \['streak\./.exec(src)[1]).map(n => 'streak.' + n);
const inGame = new Set([...floors, ...others.filter(id => !id.startsWith('floor.')), ...streaks]);
const here = new Set(LIST.map(a => a[0]));
const missing = [...inGame].filter(id => !here.has(id)), extra = [...here].filter(id => !inGame.has(id));
if (missing.length || extra.length) { console.error(`IDs differ from js/game.js: missing here ${missing}, not in the game ${extra}`); process.exit(1); }
for (const a of LIST) if (a[0].startsWith('floor.') && !ROOM_BG[a[6]]) { console.error('no room called ' + a[6]); process.exit(1); }
if (LIST.reduce((s, a) => s + a[4], 0) > 1000) { console.error('Apple allows 1000 points in all'); process.exit(1); }
for (const a of LIST) if (a[1].length > 30 || a[2].length > 200 || a[3].length > 200) { console.error('too long for App Store Connect: ' + a[0]); process.exit(1); }

// one badge: the game's brown page, a cream medal with a coloured ring, the icon, and a number on a ribbon
function badge([, , , , , ring, ic, num], ICONS) {
  const glyph = ic === 'calendar'
    ? `<rect x="2.5" y="4.5" width="19" height="17.5" rx="2.6" fill="#e0cb9c"/><rect x="2.5" y="3.5" width="19" height="17" rx="2.6" fill="#fffaf0"/><path d="M2.5 9 V6.1 A2.6 2.6 0 0 1 5.1 3.5 H18.9 A2.6 2.6 0 0 1 21.5 6.1 V9 Z" fill="#a8353a"/><rect x="6.5" y="1.5" width="2" height="4" rx="1" fill="#857e72"/><rect x="15.5" y="1.5" width="2" height="4" rx="1" fill="#857e72"/><text x="12" y="18.4" text-anchor="middle" font-family="Fredoka" font-weight="600" font-size="9.5" fill="#2b1d14">1</text>`
    : ICONS[ic];
  const small = !!num, s = small ? 19 : 23, y = small ? 238 : 252;   // the icon shrinks a little to make room for the number
  const label = num === 'tick' ? `<g transform="translate(442 700) scale(5.8)" style="color:#fffaf0">${ICONS.tick}</g>`
    : num ? `<text x="512" y="${num.length > 2 ? 800 : 806}" text-anchor="middle" font-family="Fredoka" font-weight="700" font-size="${num.length > 2 ? 104 : 120}" fill="#fffaf0">${num}</text>` : '';
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024" width="1024" height="1024" style="display:block;color:${ring === NAVY ? '#a8353a' : ring}">
    <rect width="1024" height="1024" fill="#4a3328"/>
    <circle cx="512" cy="512" r="430" fill="${ring}"/><circle cx="512" cy="512" r="430" fill="none" stroke="#2b1d14" stroke-opacity=".25" stroke-width="10"/>
    <circle cx="512" cy="512" r="370" fill="${ROOM_BG[ic] || '#f1e3c2'}"/><circle cx="512" cy="512" r="370" fill="none" stroke="${ROOM_BG[ic] ? '#2b1d14' : '#e0cb9c'}" stroke-opacity="${ROOM_BG[ic] ? .3 : 1}" stroke-width="18"/>
    <g transform="translate(${512 - 12 * s} ${y}) scale(${s})">${glyph}</g>
    ${num ? `<rect x="${num.length > 2 ? 362 : 392}" y="${num === 'tick' ? 690 : 690}" width="${num.length > 2 ? 300 : 240}" height="150" rx="75" fill="${ring}"/>` : ''}${label}</svg>`;
}

(async () => {
  const sheetAt = process.argv.indexOf('--sheet'), sheet = sheetAt > 0 ? process.argv[sheetAt + 1] : null;
  const b = await browser(), p = await b.newPage({ viewport: { width: 1024, height: 1024 }, deviceScaleFactor: 1 });
  const font = `@font-face{font-family:'Fredoka';font-weight:500 700;src:url(data:font/woff2;base64,${fs.readFileSync(FONT).toString('base64')}) format('woff2')}`;
  await p.setContent(`<style>${font} body{margin:0}</style><div id="b"></div>`);
  const ICONS = await p.evaluate(code => { return new Function(code + '; return ICONS;')(); }, ICONS_SRC);
  fs.mkdirSync(out, { recursive: true });
  for (const a of LIST) {
    await p.evaluate(svg => { document.getElementById('b').innerHTML = svg; return document.fonts.ready; }, badge(a, ICONS));
    await p.screenshot({ path: path.join(out, `pipsqueak.${a[0]}.png`), clip: { x: 0, y: 0, width: 1024, height: 1024 } });
  }
  if (sheet) {
    // all of them small, cropped to circles as Game Center shows them, with their titles
    const cells = LIST.map(a => `<figure><div class="m">${badge(a, ICONS)}</div><figcaption><b>${a[1]}</b><br>${a[2]}<br><i>${a[4]} points</i></figcaption></figure>`).join('');
    const q = await b.newPage({ viewport: { width: 1000, height: 100 }, deviceScaleFactor: 1 });
    await q.setContent(`<style>${font} body{margin:0;padding:16px;background:#faf6ee;font:13px/1.3 Fredoka,system-ui;color:#2b1d14;display:grid;grid-template-columns:repeat(5,1fr);gap:14px}
      figure{margin:0;text-align:center} .m{width:150px;height:150px;margin:0 auto 6px;border-radius:50%;overflow:hidden} .m svg{width:150px;height:150px} i{color:#857e72}</style>${cells}`);
    await q.evaluate(() => document.fonts.ready); await q.screenshot({ path: sheet, fullPage: true });
  }
  await b.close();
  const total = LIST.reduce((s, a) => s + a[4], 0);
  fs.writeFileSync(path.join(out, 'README.md'), `# Game Center achievements

What goes into App Store Connect for each achievement, made by \`tools/app/achievements.js\` with the badges in this
folder. The "Game Center achievements" workflow puts them in (\`tools/app/game-center.js\` reads this table), or by hand:
the app → Game Center → Achievements. The **Achievement ID** must be exactly as below: the game
sends it (ACHIEVEMENTS in \`js/game.js\`), and it can never change once saved. Reference name: the same as the title.
Hidden: No. Achievable more than once: No. Points: ${total} of Apple's 1000 in all.

| Achievement ID | Title | Before it's earned | Once earned | Points | Image |
| --- | --- | --- | --- | --- | --- |
${LIST.map(a => `| \`pipsqueak.${a[0]}\` | ${a[1]} | ${a[2]} | ${a[3]} | ${a[4]} | \`pipsqueak.${a[0]}.png\` |`).join('\n')}
`);
  console.log(`Wrote ${LIST.length} badges and README.md in app/achievements (${total} points).`);
})();
