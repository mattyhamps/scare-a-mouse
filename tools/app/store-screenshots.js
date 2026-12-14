// The App Store screenshots for version 1.0 (iPhone, Apple's 6.9-inch size: 1320x2868 portrait, PNG with no
// transparency), made from the real game: each scene is played in a phone-sized page (440x956 points at 3x, the
// iPhone's own size), with the phone's home-bar safe area as the app has it, under a caption band in the game's own
// fonts and colours. Puzzle-focused, as docs/APP_STORE.md ("Age") asks: hard 10x10 levels, not just the first ones.
// Usage (after mvn -q -pl web -am package -DskipTests):
//   node tools/app/store-screenshots.js           all six, into app/store-screenshots/
//   node tools/app/store-screenshots.js 1 5       just those
// Python with Pillow takes the alpha channel out at the end (App Store Connect refuses PNGs that have one).
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process');
const { serve, browser, openLevel, openMap, openHomeOn } = require('../screens/common');
const root = path.resolve(__dirname, '../..'), OUT = path.join(root, 'app/store-screenshots');
const W = 440, H = 956, SCALE = 3, BAND = 156;   // points; the band takes the status bar's place at the top
const SAFE_BOTTOM = 34;
// The game is laid out a little narrower (GW points) and drawn at the full width, so it fills the space under the
// caption a bit bigger while keeping its own side margins.
const GW = 416, GS = W / GW;                          // the home bar's safe area on a 6.9-inch iPhone, in points
const PORT = 8794, base = `http://localhost:${PORT}/`;

const CHEESE = 37;
const HELP_LEVEL = +(process.env.HELP_LEVEL || 104);   // an early castle level (101-110)   // the same cheese count in every shot (Matt)
// Matt's order and captions (14 December 2026). No button is greyed out, and the daily shows nothing placed.
const SHOTS = [
  { file: '1-hard-level', caption: '1,100 puzzles', make: hardLevel },
  { file: '2-help', caption: 'Stuck? Get a hint', make: help },
  { file: '3-daily-puzzle', caption: 'A puzzle every day', make: dailyPuzzle },
  { file: '4-chain-reaction', caption: 'Every animal scares the next one', make: chainReaction },
  { file: '5-castle-map', caption: 'Climb room by room', make: castleMap },
  { file: '6-pip-home', caption: 'Get Pip home', make: pipHome },
];

// The game in a page the size of the screen below the band, with the app's safe areas (env() is 0 in a browser).
async function gamePage(b) {
  const p = await b.newPage({ viewport: { width: GW, height: Math.floor((H - BAND) / GS) }, deviceScaleFactor: SCALE * GS });
  await p.route('**/css/game.css', async route => {
    const r = await route.fetch(); let css = await r.text();
    css = css.replace(/env\(safe-area-inset-top\)/g, '6px').replace(/env\(safe-area-inset-bottom\)/g, SAFE_BOTTOM + 'px')
      .replace(/env\(safe-area-inset-(left|right)\)/g, '0px');
    await route.fulfill({ response: r, body: css });
  });
  // a player with some cheese (with none, Check and Sweep would offer ads), set again after openLevel clears storage
  await p.addInitScript(c => { if (localStorage.getItem('cm_cheese') == null) localStorage.setItem('cm_cheese', String(c)); }, CHEESE);
  return p;
}
const closeCards = async p => { for (let k = 0; k < 12 && await p.$('#guide.show'); k++) { await p.click('#guideNext'); await p.waitForTimeout(300); } };
const level = (p, n) => p.evaluate(async i => (await (await fetch('levels.json')).json())[i], n - 1);
async function place(p, L, upTo = L.solution.length) {
  const rem = [...L.inv];
  for (const s of L.solution.slice(0, upTo)) {
    const i = rem.indexOf(s.t); await p.click(`.piece[data-i="${i}"]`); rem.splice(i, 1);
    await p.evaluate(s => [...document.querySelectorAll('.floor')].find(e => +e.dataset.x === s.x && +e.dataset.y === s.y && !e.classList.contains('turn')).click(), s);
    await p.waitForTimeout(200);
  }
  await p.evaluate(() => document.activeElement && document.activeElement.blur());
}
// Holds the run's steps (the game's 170 ms ticks) so the run can be stepped one move at a time.
const holdSteps = p => p.evaluate(() => { const st = window.setTimeout; window.__steps = [];
  window.setTimeout = (f, ms, ...a) => ms === 170 ? (window.__steps.push(f), 0) : st(f, ms, ...a); });
const step = p => p.evaluate(() => { const f = window.__steps.shift(); if (f) f(); return !!f; });
// where each animal is now (its translate), the mouse first
const where = p => p.evaluate(() => [...document.querySelectorAll('#board .animal')].map(e => e.style.transform));
// Steps a run, calling score(k, moved, positions, positions before) after each step; returns the step it liked best (its highest score).
async function scoreRun(p, score) {
  await holdSteps(p); await p.click('#goBtn'); await p.waitForTimeout(100);
  let before = await where(p), best = { k: 0, s: -1 };
  for (let k = 1; k < 400 && await step(p); k++) {
    await p.waitForTimeout(30); const now = await where(p);
    const s = score(k, now.filter((t, i) => t !== before[i]).length, now, before);
    if (s >= best.s) best = { k, s };
    before = now;
  }
  return best.k;
}
// Plays level n with its intended solution up to step k of the run, and leaves it there mid-move.
async function runTo(p, n, k) {
  await openLevel(p, base, n); const L = await level(p, n); await place(p, L);
  await holdSteps(p); await p.click('#goBtn'); await p.waitForTimeout(100);
  for (let i = 1; i < k; i++) { await step(p); await p.waitForTimeout(30); }
  await p.waitForTimeout(250); await step(p); await p.waitForTimeout(70);   // the last one caught as it moves
}

// No animal picked, so no drop dots (Matt). The game picks the first one on opening; as a player would, put it on
// a free square, then tap it twice, which sends it back to the tray with nothing picked.
async function unpick(p) {
  const box = await p.evaluate(() => { const e = [...document.querySelectorAll('.floor')].find(f => !f.classList.contains('turn') && !f.classList.contains('hole'));
    e.click(); const r = e.getBoundingClientRect(); return { x: r.x + r.width / 2, y: r.y + r.height / 2 }; });
  await p.waitForTimeout(300);
  for (let k = 0; k < 2; k++) { await p.mouse.click(box.x, box.y); await p.waitForTimeout(300); }
  await p.mouse.move(1, 1); await p.waitForTimeout(400);
}
// Round 4 (Matt): no shot may give away any part of a solution, so nothing is placed on any board.
// 1. A hard castle level with a turn tile and trapdoors, the full tray ready to place.
async function hardLevel(p) {
  const n = 1070;   // Precious Stones: a flame level with a turn tile and two trapdoors
  await openLevel(p, base, n); await closeCards(p); await unpick(p);
}
// 2. Help on an early castle level, so the hint gives little away: nothing placed, a sweep (the squares still in
// play glow gold) and a hint's 3x3 patch. Sweep then reads "done". It starts with the 6 cheese they cost, so it ends
// with the same count as the others.
async function help(p) {
  const n = HELP_LEVEL;
  await openLevel(p, base, n);
  await p.evaluate(c => localStorage.setItem('cm_cheese', String(c)), CHEESE + 6); await p.reload(); await p.waitForTimeout(1200);
  if (await p.$('#home.show')) { await p.click('#homeContinue'); await p.waitForTimeout(400); }
  await closeCards(p); await unpick(p);
  await p.click('#sweepBtn'); await p.waitForTimeout(1200);
  await p.click('#hintBtn'); await p.waitForTimeout(1200);
}
// 3. The daily puzzle with nothing placed: the last of the 28 made (a Sunday, the hardest day), four weeks after
// Daily #1, so it isn't the one live around launch.
async function dailyPuzzle(p) {
  const [y, m, d] = JSON.parse(/const DAILY_ONE = (\[[^\]]*\])/.exec(fs.readFileSync(path.join(root, 'web/src/main/webapp/js/game.js'), 'utf8'))[1]);
  const day = new Date(Date.UTC(y, m - 1, d + 27)).toISOString().slice(0, 10);
  await openHomeOn(p, base, day, { reach: 640 });
  await p.click('#homeDailyMain'); await p.waitForTimeout(800); await closeCards(p);
  await unpick(p);
  const tip = await p.textContent('#tip');
  if (!/#28\b/.test(tip)) throw new Error('expected Daily #28, got: ' + tip);
}
// 4. A chain reaction to set up: a flame level with 14 animals on the board, the full tray ready to place.
async function chainReaction(p) {
  const n = 1038;   // Hanging Bats, a flame level of the Towers
  await openLevel(p, base, n); await closeCards(p); await unpick(p);
}
// 5. The floor map, part way up the castle.
async function castleMap(p) {
  await openLevel(p, base, 640); await openMap(p); await p.waitForTimeout(900);
  await p.click('#pickBack'); await p.waitForTimeout(900);
}
// 6. Get Pip home: the win card after a run, the board behind it blurred and darker so it shows no answer.
// Solving pays a cheese, so it starts one short.
async function pipHome(p) {
  const n = 646;   // Tournament Cup, a flame level of the Second floor
  await openLevel(p, base, n);
  await p.evaluate(c => localStorage.setItem('cm_cheese', String(c)), CHEESE - 1); await p.reload(); await p.waitForTimeout(1200);
  if (await p.$('#home.show')) { await p.click('#homeContinue'); await p.waitForTimeout(400); }
  await closeCards(p);
  await place(p, await level(p, n));
  await p.click('#goBtn');
  await p.waitForSelector('#win.show', { timeout: 60000 });
  await p.addStyleTag({ content: '#win.show{background:rgba(43,29,20,.9);backdrop-filter:blur(14px);-webkit-backdrop-filter:blur(14px)}' });
  await p.waitForTimeout(2500);
}

// What's on screen ends at the lowest of the level's own rows or an open card: the shot is cut there, and set in the
// middle of the space under the band (Matt: no empty strip at the bottom).
const contentBottom = p => p.evaluate(() => {
  const vis = e => { const r = e.getBoundingClientRect(), s = getComputedStyle(e); return r.height > 0 && s.display !== 'none' && s.visibility !== 'hidden'; };
  let bottom = 0;
  for (const e of document.querySelectorAll('.app > *, .overlay.show .card')) if (vis(e)) bottom = Math.max(bottom, e.getBoundingClientRect().bottom);
  return Math.ceil(bottom);
});
const cheeseShown = p => p.evaluate(() => { const e = document.getElementById('cheese'); return e && !e.hidden ? e.textContent.trim() : null; });

// The caption band over the game's screenshot, in the game's colours and its title font (Almendra), on the brown
// page the app has.
async function compose(b, shot, png, height) {
  const p = await b.newPage({ viewport: { width: W, height: H }, deviceScaleFactor: SCALE });
  await p.goto(base); await p.waitForTimeout(600);
  const look = await p.evaluate(() => { const s = getComputedStyle(document.body), h = getComputedStyle(document.querySelector('#lvlName'));
    return { bg: s.backgroundColor, ink: h.color, gold: getComputedStyle(document.documentElement).getPropertyValue('--gold').trim() || '#d9a23a' }; });
  const lone = await p.evaluate(async ({ shot, img, look, W, H, BAND, height }) => {
    const im = new Image(); im.src = img; await im.decode();
    const c = document.createElement('canvas'); c.width = im.width; c.height = im.height; const g = c.getContext('2d'); g.drawImage(im, 0, 0);
    const px = (x, y) => { const [r, gr, bl] = g.getImageData(x, y, 1, 1).data; return `rgb(${r},${gr},${bl})`; };
    look.bg = px(3, 3); const under = px(3, im.height - 3);   // the band takes the screen's top colour, the space under it its bottom
    const top = Math.round((H - BAND - height) / 2);
    document.head.insertAdjacentHTML('beforeend', `<style>
      html,body{margin:0;width:${W}px;height:${H}px;overflow:hidden;background:${look.bg}}
      .band{display:flex;flex-direction:column;align-items:center;gap:12px;padding:46px 26px 0;box-sizing:border-box}
      .band b{font:700 38px/1.08 Almendra,serif;color:${look.ink};text-align:center;letter-spacing:.2px}
      .band i{display:block;width:64px;height:4px;border-radius:2px;background:${look.gold}}
      .band b{text-wrap:balance}
      html,body{background:linear-gradient(${look.bg} 30%,${under})}
      .shot{display:flex;flex-direction:column;justify-content:center;align-items:center;overflow:hidden}
      img{display:block;flex:none}</style>`);
    document.body.innerHTML = `<div class="band"><b>${shot.caption}</b><i></i></div><div class="shot"><img src="${img}"></div>`;
    await document.fonts.ready;
    const band = document.querySelector('.band').getBoundingClientRect().bottom, room = H - band - 16;
    const s = Math.min(room / height, 1), shotEl = document.querySelector('.shot'), imgEl = document.querySelector('img');
    shotEl.style.height = room + 16 + 'px'; imgEl.style.width = W * s + 'px'; imgEl.style.height = height * s + 'px';
    // Matt: no word alone on a line
    const b = document.querySelector('.band b'), words = b.textContent.split(' '), r = document.createRange(), node = b.firstChild, lines = {};
    let at = 0;
    for (const w of words) { r.setStart(node, at); r.setEnd(node, at + w.length); const t = Math.round(r.getClientRects()[0].top); (lines[t] = lines[t] || []).push(w); at += w.length + 1; }
    const rows = Object.values(lines);
    return rows.length > 1 && rows.some(l => l.length === 1) ? rows.map(l => l.join(' ')).join(' / ') : null;
  }, { shot: { caption: shot.caption }, img: 'data:image/png;base64,' + png.toString('base64'), look, W, H, BAND, height });
  if (lone) throw new Error(`${shot.file}: a word alone on a line: ${lone}`);
  await p.waitForTimeout(300);
  const file = path.join(OUT, shot.file + '.png');
  await p.screenshot({ path: file });
  await p.close();
  return file;
}

(async () => {
  const only = process.argv.slice(2).map(Number);
  fs.mkdirSync(OUT, { recursive: true });
  const srv = serve(PORT), b = await browser(), files = [];
  for (const [i, shot] of SHOTS.entries()) {
    if (only.length && !only.includes(i + 1)) continue;
    const p = await gamePage(b);
    await shot.make(p);
    const shown = await cheeseShown(p);
    if (shown !== null && shown !== String(CHEESE)) throw new Error(`${shot.file}: the cheese count is ${shown}, not ${CHEESE}`);
    const cut = Math.min(Math.floor((H - BAND) / GS), (await contentBottom(p)) + 10);
    const png = await p.screenshot({ clip: { x: 0, y: 0, width: GW, height: cut } });
    await p.close();
    files.push(await compose(b, shot, png, cut * GS));
    console.log(`${shot.file}: ${shot.caption}`);
  }
  await b.close(); srv.close();
  // no alpha channel: App Store Connect refuses screenshots that have one
  execFileSync('python', ['-c', `import sys
from PIL import Image
for f in sys.argv[1:]:
    im = Image.open(f)
    assert im.size == (${W * SCALE}, ${H * SCALE}), (f, im.size)
    im.convert('RGB').save(f, optimize=True)`, ...files], { stdio: 'inherit' });
  console.log(`${files.length} screenshots in ${path.relative(root, OUT)}, ${W * SCALE}x${H * SCALE}, no transparency`);
})();
