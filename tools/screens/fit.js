// Checks that the game fits a phone without scrolling: the level screen (header, tip, board, tray and the
// Hint, Reset and Go buttons), the home screen, the daily puzzle (its home card, screen, result card and panels, and the archive), the floor-map pop-ups (its bottom buttons, and all nine floors' maps) and the cards,
// at 390×664 (an iPhone browser), 360×640, the iPhone screens 375×667, 390×844 and 430×932, and the Android 360×800 and 412×915. Takes a screenshot of
// each and fails if anything needs scrolling, or if any text or icon is clipped by the box around it.
// Usage: node tools/screens/fit.js [level ...]    (images go to tools/screens/out/fit-<w>x<h>-*.png)
// Build the site first: mvn -q package -DskipTests -pl web -am
const fs = require('fs'), path = require('path'), { serve, browser, openLevel, openMap, openHomeOn, playDaily } = require('./common');
const SIZES = [[390, 664], [360, 640], [375, 667], [390, 844], [430, 932], [360, 800], [412, 915]];
// A spread of boards: small early ones, 10×10 with a long name and tip, a boss, a moving level, a card.
const LEVELS = process.argv.slice(2).map(Number).filter(Boolean);
const levels = LEVELS.length ? LEVELS : [1, 33, 200, 501, 800, 950, 1075, 1100];
(async () => {
  const PORT = 8794, base = `http://localhost:${PORT}/`, out = process.env.OUT || path.join(__dirname, 'out'); fs.mkdirSync(out, { recursive: true });
  const srv = serve(PORT), b = await browser(); const bad = [];
  // How far the page, or a pop-up card, runs past the screen (0 = fits).
  const overflow = p => p.evaluate(() => {
    const d = document.scrollingElement, page = Math.max(0, d.scrollHeight - innerHeight), wide = Math.max(0, d.scrollWidth - innerWidth);
    let card = 0; document.querySelectorAll('.overlay.show .card').forEach(c => { card = Math.max(card, c.scrollHeight - c.clientHeight, c.getBoundingClientRect().bottom - innerHeight); });
    // the level screen's last row (the buttons) must be on screen
    const ctl = document.querySelector('.controls:not(.replay-controls)'), btn = ctl ? Math.max(0, ctl.getBoundingClientRect().bottom - innerHeight) : 0;
    // the home screen scrolls inside itself, so it must fit too
    const home = document.querySelector('.home.show'), hs = home ? Math.max(0, home.scrollHeight - home.clientHeight) : 0;
    return { page, wide, card: Math.max(0, Math.round(card)), btn: Math.round(btn), home: hs };
  });
  // Text or an icon cut off by its box: an element that hides its overflow (on the level screen or a pop-up that's
  // showing) whose content runs past it, or a word, icon or count poking out of it. Drawings that are cropped on
  // purpose are left out: the board and its pieces, the room drawings and the castle's scenery.
  const clipped = p => p.evaluate(() => {
    const home = document.querySelector('.home.show');
    const scope = [home || document.querySelector('.app'), ...document.querySelectorAll('.overlay.show .card')].filter(Boolean);
    const DECOR = '.home-scene, .home-scene *, .board, .board *, .room-body, .room-body *, .fog, .confetti, .confetti *, .plan .corridors, .plan .castle-wall, .plan .moat, svg *';
    const shown = e => { const r = e.getBoundingClientRect(), cs = getComputedStyle(e); return r.width > 0 && r.height > 0 && cs.visibility !== 'hidden' && cs.display !== 'none'; };
    const name = e => (e.id ? '#' + e.id : e.tagName.toLowerCase() + (typeof e.className === 'string' && e.className.trim() ? '.' + e.className.trim().split(/\s+/).join('.') : '')) + (e.textContent.trim() ? ` "${e.textContent.trim().slice(0, 24)}"` : '');
    const out = [];
    for (const root of scope) for (const e of [root, ...root.querySelectorAll('*')]) {
      if (e.matches(DECOR) || !shown(e)) continue;
      const cs = getComputedStyle(e); if (!/hidden|clip/.test(cs.overflowX + cs.overflowY)) continue;
      const tooTall = /hidden|clip/.test(cs.overflowY) && e.scrollHeight > e.clientHeight + 1, tooWide = /hidden|clip/.test(cs.overflowX) && e.scrollWidth > e.clientWidth + 1;
      const r = e.getBoundingClientRect();
      const poking = [...e.querySelectorAll('b, small, span, svg, img')].filter(c => !c.matches(DECOR) && shown(c) && (c.textContent.trim() || c.tagName === 'svg' || c.tagName === 'IMG'))
        .filter(c => { const q = c.getBoundingClientRect(); return q.top < r.top - 1 || q.bottom > r.bottom + 1 || q.left < r.left - 1 || q.right > r.right + 1; });
      if (tooTall || tooWide || poking.length) out.push(name(e) + (poking.length ? ': ' + poking.slice(0, 2).map(name).join(', ') : tooTall ? ': too tall' : ': too wide'));
    }
    // a badge in a map tile's corner (the boss crown) must not sit on the tile's icon or name
    const hit = (x, y) => x.left < y.right - 1 && y.left < x.right - 1 && x.top < y.bottom - 1 && y.top < x.bottom - 1;
    for (const t of document.querySelectorAll('.overlay.show .plan-room')) { const c = t.querySelector('.crown'); if (!c) continue;
      const cr = c.getBoundingClientRect(); for (const e of t.querySelectorAll('.pr-ic svg, b')) if (shown(e) && hit(cr, e.getBoundingClientRect())) out.push(name(t) + ': the crown covers ' + name(e)); }
    return [...new Set(out)];
  });
  const check = async (p, what, w, h) => {
    const o = await overflow(p), name = `fit-${w}x${h}-${what}.png`;
    await p.screenshot({ path: path.join(out, name) });
    // behind a pop-up only the pop-up itself counts
    const worst = what.startsWith('level') ? Math.max(o.page, o.wide, o.btn) : what.startsWith('home') ? Math.max(o.wide, o.home) : Math.max(o.wide, o.card), cut = await clipped(p);
    console.log(`${w}x${h} ${what.padEnd(14)} ${worst ? 'NEEDS SCROLLING ' + JSON.stringify(o) : cut.length ? 'CLIPPED ' + cut.join('; ') : 'fits'}`);
    if (worst || cut.length) bad.push(`${w}x${h} ${what}`);
  };
  for (const [w, h] of SIZES) {
    const p = await b.newPage({ viewport: { width: w, height: h }, deviceScaleFactor: 2, isMobile: true, hasTouch: true });
    // The home screen a new player opens on, then (after Play) the cards they see before level 1.
    await p.goto(base); await p.evaluate(() => localStorage.clear()); await p.goto(base); await p.waitForTimeout(1200);
    await check(p, 'home-new', w, h); await p.click('#homeContinue'); await p.waitForTimeout(500);
    for (let k = 1; await p.$('#guide.show') && k < 10; k++) { await check(p, `intro-${k}`, w, h); await p.click('#guideNext'); await p.waitForTimeout(350); }
    for (const n of levels) {
      await openLevel(p, base, n, { showCards: true });
      for (let k = 1; await p.$('#guide.show') && k < 12; k++) { await check(p, k > 1 ? `card-${n}-${k}` : `card-${n}`, w, h); await p.click('#guideNext'); await p.waitForTimeout(400); }
      await check(p, `level-${n}`, w, h);
    }
    // The home screen (tapping the game's name), before the castle gate and inside it, with a long level name.
    for (const n of [12, 200]) { await openLevel(p, base, n); await p.click('#brand'); await p.waitForTimeout(500); await check(p, `home-${n}`, w, h); }
    // The daily puzzle, on test dates (developer mode): the home card with a streak, the turn tiles' card before a daily that
    // has them, the daily screen, its result card (solved on the second run), out of runs, and keep your streak.
    await openHomeOn(p, base, '2027-01-01', { set: { cm_streak: { n: 11, last: 4 } } }); await check(p, 'home-daily', w, h);
    await p.click('#homeDaily'); await p.waitForTimeout(500); await check(p, 'daily-card', w, h);
    await p.click('#guideNext'); await p.waitForTimeout(400); await check(p, 'level-daily', w, h);
    await playDaily(p, { fails: 1 }); await p.waitForTimeout(2600); await check(p, 'daily-solved', w, h);   // after the confetti
    await openHomeOn(p, base, '2026-12-30'); await p.click('#homeDaily'); await p.waitForTimeout(400);
    await playDaily(p, { fails: 3, solve: false }); await check(p, 'daily-out', w, h);
    await openHomeOn(p, base, '2026-12-30', { set: { cm_streak: { n: 12, last: 1 } } }); await check(p, 'daily-streak', w, h);
    // Before launch day (the card says when it starts) and after the last daily in data/dailies.json (more on the way).
    await openHomeOn(p, base, '2026-12-20', { set: { cm_streak: { n: 4, last: 0 } } }); await check(p, 'home-before-launch', w, h);
    await openHomeOn(p, base, '2027-12-31'); await check(p, 'home-after-last', w, h);
    // The archive (on 24 January 2027, so two months): the card's archive row, the panel, last month's long list, and an
    // archive puzzle's result card.
    await openHomeOn(p, base, '2027-01-24'); await check(p, 'home-archive', w, h);
    await p.click('#homeArch'); await p.waitForTimeout(500); await check(p, 'archive', w, h);
    await p.click('#arPrev'); await p.waitForTimeout(300); await check(p, 'archive-month', w, h);
    await p.click('#arNext'); await p.waitForTimeout(300); await p.click('.ar-row[data-n="27"]'); await p.waitForTimeout(500);
    await playDaily(p); await p.waitForTimeout(2600); await check(p, 'archive-solved', w, h);
    // The floor map, opened from home's Castle map button, then the castle view (Castle button).
    // From level 900: the room's map, the floor's map (Back) with its stairs buttons, then the whole castle.
    await openLevel(p, base, 900);
    await openMap(p); await p.waitForTimeout(800); await check(p, 'map-room', w, h);
    await p.click('#pickBack'); await p.waitForTimeout(600); await check(p, 'map-floor', w, h);
    await p.click('#pickCastle'); await p.waitForTimeout(600); await check(p, 'map-castle', w, h);
    // All nine floors' maps with every room reached (from level 1100), so every tile shows its icon, name and count.
    for (let a = 0; a <= 8; a++) {
      await openLevel(p, base, 1100); await openMap(p); await p.waitForTimeout(700);
      if (await p.$('#pickCastle:not([hidden])')) { await p.click('#pickCastle'); await p.waitForTimeout(600); }
      await p.click(`.castle-cut [data-a="${a}"]`); await p.waitForTimeout(700); await check(p, `map-floor-${a}`, w, h);
    }
    // The tester link: the rest of the castle says "Coming soon".
    await p.evaluate(() => localStorage.clear()); await p.goto(base + '?demo'); await p.waitForTimeout(1200);
    if (await p.$('#guide.show')) { await p.click('#guideSkip'); await p.waitForTimeout(400); }
    await openMap(p); await p.waitForTimeout(800);
    if (await p.$('#pickCastle:not([hidden])')) { await p.click('#pickCastle'); await p.waitForTimeout(600); }
    await check(p, 'map-demo', w, h);
    await p.click('.band-floor[data-a="0"], .castle-cut [data-a="0"]').catch(() => {}); await p.waitForTimeout(600); await check(p, 'map-demo-outside', w, h);
    await p.close();
  }
  await b.close(); srv.close();
  if (bad.length) { console.log(`\n${bad.length} screen(s) need scrolling or clip something: ${bad.join(', ')}`); process.exit(1); }
  console.log('\nEverything fits.');
})();
