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
const SAFE_BOTTOM = 34;                          // the home bar's safe area on a 6.9-inch iPhone, in points
const PORT = 8794, base = `http://localhost:${PORT}/`;

const SHOTS = [
  { file: '1-chain-reaction', caption: 'Every animal scares the next one', make: chainReaction },
  { file: '2-hard-level', caption: '1,100 puzzles up a castle', make: hardLevel },
  { file: '3-castle-map', caption: 'Climb room by room', make: castleMap },
  { file: '4-daily-puzzle', caption: 'A new puzzle every day', make: dailyPuzzle },
  { file: '5-pip-home', caption: 'Get Pip home', make: pipHome },
  { file: '6-help', caption: "Help when you're stuck", make: help },
];

// The game in a page the size of the screen below the band, with the app's safe areas (env() is 0 in a browser).
async function gamePage(b) {
  const p = await b.newPage({ viewport: { width: W, height: H - BAND }, deviceScaleFactor: SCALE });
  await p.route('**/css/game.css', async route => {
    const r = await route.fetch(); let css = await r.text();
    css = css.replace(/env\(safe-area-inset-top\)/g, '6px').replace(/env\(safe-area-inset-bottom\)/g, SAFE_BOTTOM + 'px')
      .replace(/env\(safe-area-inset-(left|right)\)/g, '0px');
    await route.fulfill({ response: r, body: css });
  });
  // a player with some cheese (with none, Check and Sweep would offer ads), set again after openLevel clears storage
  await p.addInitScript(() => { if (localStorage.getItem('cm_cheese') == null) localStorage.setItem('cm_cheese', '37'); });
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

// 1. A chain reaction mid-run on a 10x10 board: the step with the most animals moving at once.
async function chainReaction(p) {
  const n = 1038;   // Hanging Bats, a flame level of the Towers with 14 animals on the board
  await openLevel(p, base, n); await place(p, await level(p, n));
  const k = await scoreRun(p, (k, moved) => moved);
  await runTo(p, n, k);
}
// 2. A hard castle level with a turn tile and trapdoors, every animal placed, just before Go.
async function hardLevel(p) {
  const n = 1070;   // Precious Stones: a flame level with a turn tile and two trapdoors
  await openLevel(p, base, n); await place(p, await level(p, n));
  await p.waitForTimeout(400);
}
// 3. The floor map, part way up the castle.
async function castleMap(p) {
  await openLevel(p, base, 640); await openMap(p); await p.waitForTimeout(900);
  await p.click('#pickBack'); await p.waitForTimeout(900);
}
// 4. The daily puzzle, a Sunday (the hardest day), two animals placed.
async function dailyPuzzle(p) {
  await openHomeOn(p, base, '2026-12-20', { reach: 640, set: { cm_streak: { n: 12, last: 13 } } });
  await p.click('#homeDailyMain');
  await p.waitForTimeout(800); await closeCards(p);
  const n = +(await p.textContent('#tip')).match(/#(\d+)/)[1];
  const D = await p.evaluate(async n => (await (await fetch('dailies.json')).json())[n - 1], n);
  await place(p, D, 2); await p.waitForTimeout(400);
}
// 5. Pip running into the hole: the last step of a winning run, caught as Pip goes in.
async function pipHome(p) {
  const n = 646;   // Tournament Cup, a flame level of the Second floor
  await openLevel(p, base, n); await place(p, await level(p, n));
  // the step Pip makes into the hole: the last one Pip moves on (the mouse is the board's first animal)
  const k = await scoreRun(p, (k, moved, now, before) => now[0] !== before[0] ? k : -1);
  await runTo(p, n, k);
}
// 6. Help on a hard level: a sweep (the squares still in play glow gold) and a hint's 3x3 patch.
async function help(p) {
  const n = 899;   // Mind the Step, a flame level of the Royal floor with a turn tile
  await openLevel(p, base, n);
  await p.evaluate(() => localStorage.setItem('cm_cheese', '60')); await p.reload(); await p.waitForTimeout(1200);
  if (await p.$('#home.show')) { await p.click('#homeContinue'); await p.waitForTimeout(400); }
  await closeCards(p);
  await p.click('#sweepBtn'); await p.waitForTimeout(1200);
  await p.click('#hintBtn'); await p.waitForTimeout(1200);
}

// The caption band over the game's screenshot, in the game's colours and its title font (Almendra), on the brown
// page the app has.
async function compose(b, shot, png) {
  const p = await b.newPage({ viewport: { width: W, height: H }, deviceScaleFactor: SCALE });
  await p.goto(base); await p.waitForTimeout(600);
  const look = await p.evaluate(() => { const s = getComputedStyle(document.body), h = getComputedStyle(document.querySelector('#lvlName'));
    return { bg: s.backgroundColor, ink: h.color, gold: getComputedStyle(document.documentElement).getPropertyValue('--gold').trim() || '#d9a23a' }; });
  await p.evaluate(async ({ shot, img, look, W, H, BAND }) => {
    const im = new Image(); im.src = img; await im.decode();
    const c = document.createElement('canvas'); c.width = 4; c.height = 4; const g = c.getContext('2d'); g.drawImage(im, 0, 0, 4, 4, 0, 0, 4, 4);
    const [r, gr, bl] = g.getImageData(1, 1, 1, 1).data; look.bg = `rgb(${r},${gr},${bl})`;
    document.head.insertAdjacentHTML('beforeend', `<style>
      html,body{margin:0;width:${W}px;height:${H}px;overflow:hidden;background:${look.bg}}
      .band{height:${BAND}px;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:12px;padding:20px 26px 0;box-sizing:border-box}
      .band b{font:700 38px/1.08 Almendra,serif;color:${look.ink};text-align:center;letter-spacing:.2px}
      .band i{display:block;width:64px;height:4px;border-radius:2px;background:${look.gold}}
      img{display:block;width:${W}px;height:${H - BAND}px}</style>`);
    document.body.innerHTML = `<div class="band"><b>${shot.caption}</b><i></i></div><img src="${img}">`;
  }, { shot: { caption: shot.caption }, img: 'data:image/png;base64,' + png.toString('base64'), look, W, H, BAND });
  await p.waitForTimeout(500);
  await p.evaluate(() => document.fonts.ready);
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
    const png = await p.screenshot();
    await p.close();
    files.push(await compose(b, shot, png));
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
