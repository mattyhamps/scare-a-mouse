// Shared bits for the screenshot scripts: serve the built game and open a phone-sized browser page.
// The game is served from web/target/site (build it first: mvn -q package -DskipTests -pl web -am),
// or from the folder in the SITE environment variable.
const fs = require('fs'), http = require('http'), path = require('path');
const { chromium } = require('playwright');
const root = process.env.SITE || path.resolve(__dirname, '../../web/target/site');
const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json', '.css': 'text/css', '.woff2': 'font/woff2' };

function serve(port) {
  return http.createServer((q, r) => {
    // Work on the URL path, not the file path: on Windows path.join turns '/' into '\\', so checking the
    // file path for a trailing '/' never matched and the page itself came back as "not found".
    let u = decodeURIComponent(q.url.split('?')[0].split('#')[0]);
    if (u.endsWith('/')) u += 'index.html';
    const f = path.join(root, ...u.split('/'));
    if (path.relative(root, f).startsWith('..')) { r.writeHead(403); r.end(); return; }   // stay inside the site folder
    fs.readFile(f, (e, d) => { if (e) { r.writeHead(404); r.end(); return; }
      r.writeHead(200, { 'content-type': TYPES[path.extname(f)] || 'application/octet-stream' }); r.end(d); });
  }).listen(port);
}
async function browser() { return chromium.launch(process.env.CHROME ? { executablePath: process.env.CHROME } : {}); }
// The same layout key the game uses for progress (js/game.js, levelKey).
const levelKey = l => { const parts = [l.hole, l.walls, l.fixed, l.inv]; if (l.turns && l.turns.length) parts.push(l.turns);
  if (l.traps && l.traps.length) parts.push(['traps', ...l.traps]); if (l.trapdoors && l.trapdoors.length) parts.push(['trapdoors', ...l.trapdoors]); const s = JSON.stringify(parts);
  let h = 5381; for (let i = 0; i < s.length; i++) h = ((h << 5) + h + s.charCodeAt(i)) | 0; return (h >>> 0).toString(36); };
// Pretend every level before n is solved and open level n (1-based), through the home screen's Continue. A level's
// card is closed unless showCards.
async function openLevel(p, base, n, { showCards = false } = {}) {
  await p.goto(base); await p.waitForTimeout(300);
  await p.evaluate(async ({ n, showCards, src }) => { const levelKey = eval(src); const L = await (await fetch('levels.json')).json(); const solved = {};
    for (let i = 0; i < Math.min(n - 1, L.length); i++) solved[levelKey(L[i])] = L[i].solution;   // test levels (?lab) can go past the last real one
    localStorage.clear(); localStorage.setItem('cm_solved', JSON.stringify(solved)); localStorage.setItem('cm_intro', 'true');
    localStorage.setItem('cm_level', String(n - 1)); },
    { n, showCards, src: levelKey.toString() });
  await p.goto(base); await p.waitForTimeout(1200);
  // from the second launch on the game opens on the home screen: Continue goes to the level (and shows its cards)
  if (await p.$('#home.show')) { await p.click('#homeContinue'); await p.waitForTimeout(400); }
  // levels with something new show their cards every time (a floor's first level can show two, level 1 the story and how to play)
  for (let k = 0; !showCards && k < 12 && await p.$('#guide.show'); k++) { await p.click('#guideNext'); await p.waitForTimeout(300); }
}
// The home screen on a given day, in developer mode (its ?day= test date), with every level before `reach` solved (201:
// past the castle gate, so the daily is open, and before the turn tiles, so a daily with them shows their card). `set`
// is put in localStorage too (say a streak, cm_streak). The daily's number on that day is in the card.
// A streak is saved with the Daily #1 it counts from (js/game.js, anchorDaily): the game's own DAILY_ONE unless `set` says.
const dailyOne = () => JSON.parse(/const DAILY_ONE = (\[[^\]]*\])/.exec(fs.readFileSync(path.join(root, 'js/game.js'), 'utf8'))[1]).join('-');
async function openHomeOn(p, base, day, { reach = 201, set = {} } = {}) {
  if (set.cm_streak && !set.cm_streak.one) set = { ...set, cm_streak: { ...set.cm_streak, one: dailyOne() } };
  await openLevel(p, base, reach);
  await p.evaluate(set => { localStorage.setItem('sam_dev', '1'); for (const k in set) localStorage.setItem(k, JSON.stringify(set[k])); }, set);
  await p.goto(`${base}?day=${day}`); await p.waitForTimeout(1200);
}
// Play the daily that's open with its intended solution (after `fails` runs with nothing placed), up to its result card.
async function playDaily(p, { fails = 0, solve = true } = {}) {
  for (let k = 0; k < 12 && await p.$('#guide.show'); k++) { await p.click('#guideNext'); await p.waitForTimeout(300); }
  for (let k = 0; k < fails; k++) { await p.click('#goBtn'); await p.waitForFunction(() => !document.getElementById('goBtn').disabled || document.querySelector('#dailyOut.show'), null, { timeout: 30000 }); await p.waitForTimeout(3000); }
  if (!solve) return;
  const n = +(await p.textContent('#tip')).match(/#(\d+)/)[1];
  const L = await p.evaluate(async n => (await (await fetch('dailies.json')).json())[n - 1], n), rem = [...L.inv];
  for (const s of L.solution) { const i = rem.indexOf(s.t); await p.click(`.piece[data-i="${i}"]`); rem.splice(i, 1);
    await p.evaluate(s => [...document.querySelectorAll('.floor')].find(e => +e.dataset.x === s.x && +e.dataset.y === s.y && !e.classList.contains('turn')).click(), s); }
  await p.click('#goBtn');
  for (let k = 0; k < 150 && !(await p.$('#dailyWin.show')); k++) await p.waitForTimeout(100);
  await p.waitForTimeout(500);
}
// Open the map from a level: through home's Castle map button (the tester link keeps a Level button instead).
async function openMap(p) {
  if (await p.$('#lvlBtn:not([hidden])')) await p.click('#lvlBtn');
  else { await p.click('#homeBtn'); await p.waitForTimeout(300); await p.click('#homeMap'); }
}
module.exports = { serve, browser, openLevel, openMap, openHomeOn, playDaily, root, levelKey };
