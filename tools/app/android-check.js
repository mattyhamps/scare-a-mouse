// Runs the Android app in an emulator (or on a phone) that adb can see, and checks what only a real Android can show:
//   the edges      with the gesture bar and with the 3-button bar, nothing sits under the bars or the camera
//   the back button  every row of the table in docs/APP_STORE.md, "Android: the back button"
//   what's left out  no purchase, ad or achievement button does anything broken: they aren't there
//   an old web view  says what to update
//   the backup     progress, cheese and the purchase records come back after a reinstall; developer mode doesn't
// Screenshots of the home screen, a level, the castle map and a card, with both bars, go to OUT (tools/screens/out).
// It needs a debug build (Playwright reads the page through the web view's debugging) and wipes the app's progress.
// Usage: node tools/app/android-check.js APP.apk
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process');
const { _android } = require('playwright'), { levelKey } = require('../screens/common');
const APK = process.argv[2], PKG = 'com.pipsqueak.puzzle', OUT = process.env.OUT || path.resolve(__dirname, '../screens/out');
if (!APK || !fs.existsSync(APK)) { console.error('usage: node tools/app/android-check.js APP.apk'); process.exit(2); }
fs.mkdirSync(OUT, { recursive: true });
const adb = (...a) => execFileSync('adb', a, { encoding: 'utf8', maxBuffer: 1 << 28 }), sh = (...a) => adb('shell', ...a).trim();
const wait = ms => new Promise(r => setTimeout(r, ms));
const bad = [], check = (what, ok, more = '') => { console.log(`${ok ? 'ok  ' : 'FAIL'} ${what}${more !== '' ? ' (' + more + ')' : ''}`); if (!ok) bad.push(what); };
const shot = name => fs.writeFileSync(path.join(OUT, name + '.png'), execFileSync('adb', ['exec-out', 'screencap', '-p'], { maxBuffer: 1 << 28 }));
const until = async (f, ms = 15000) => { for (const end = Date.now() + ms; Date.now() < end; await wait(250)) { try { const v = await f(); if (v) return v; } catch (e) {} } return false; };

(async () => {
  const [device] = await _android.devices(); if (!device) throw new Error('adb sees no phone or emulator');
  const api = +sh('getprop', 'ro.build.version.sdk');
  let page;
  async function open() {
    sh('am', 'start', '-W', '-a', 'android.intent.action.MAIN', '-c', 'android.intent.category.LAUNCHER', '-n', `${PKG}/.MainActivity`);
    // this start's own web view: Playwright can still list the one from before the app was closed
    let view; if (!await until(() => { const pid = +sh('pidof', PKG); return view = device.webViews().find(v => v.pid() === pid); }, 60000)) throw new Error("the app's web view never came");
    page = await view.page();
    if (!await until(() => up('home'), 60000)) throw new Error('the home screen never came'); await wait(1200);
  }
  const close = async () => { sh('am', 'force-stop', PKG); await wait(800); };
  // saves progress the way the game does (so through js/native.js to the phone's storage), then starts the app again
  async function progress(n, more = {}) {
    await page.evaluate(async ({ n, more, src }) => { const key = eval(src), L = await (await fetch('levels.json')).json(), solved = {};
      for (let i = 0; i < n - 1; i++) solved[key(L[i])] = L[i].solution;
      const all = { cm_solved: solved, cm_intro: true, cm_level: n - 1, cm_gift: true, cm_cheese: 7, ...more };
      for (const k in all) localStorage.setItem(k, typeof all[k] === 'string' ? all[k] : JSON.stringify(all[k])); }, { n, more, src: levelKey.toString() });
    await wait(1500); await close(); await open();
  }
  const up = id => page.evaluate(id => document.getElementById(id).classList.contains('show'), id);
  const none = async () => page.evaluate(() => ![...document.querySelectorAll('.overlay.show, .home.show')].length);
  const click = async sel => { await page.evaluate(sel => document.querySelector(sel).click(), sel); await wait(450); };
  const back = async () => { sh('input', 'keyevent', 'KEYCODE_BACK'); await wait(700); };
  const cards = async () => { for (let k = 0; k < 12 && await up('guide'); k++) await click('#guideNext'); };
  const front = () => new RegExp(`(topResumedActivity|mResumedActivity|ResumedActivity)[^\\n]*${PKG.replace(/\./g, '\\.')}/`).test(sh('dumpsys', 'activity', 'activities'));

  // a new emulator is busy setting itself up for minutes, and freezes whatever is open: wait until half its time is free
  const idle = () => { const t = /^cpu +(.*)/.exec(sh('cat', '/proc/stat'))[1].split(' ').map(Number); return [t[3] + t[4], t.reduce((a, b) => a + b)]; };
  for (let k = 0, quiet = 0, a = idle(); k < 60 && quiet < 3; k++) { await wait(5000); const b = idle(), free = (b[0] - a[0]) / (b[1] - a[1]); a = b; quiet = free > .5 ? quiet + 1 : 0;
    if (quiet === 3 || k === 59) console.log(`the emulator is ${quiet === 3 ? 'quiet' : 'still busy'} after ${5 * (k + 1)} seconds (${Math.round(100 * free)}% free)`); }

  try { adb('uninstall', PKG); } catch (e) {}
  adb('install', '-r', APK); adb('logcat', '-c');
  // a web view too old for the game (an Android 11 emulator has one from 2020) gets a message saying what to update
  sh('am', 'start', '-W', '-n', `${PKG}/.MainActivity`); await wait(1500); shot('launch');
  page = await (await device.webView({ pkg: PKG }, { timeout: 60000 })).page();
  if (await page.evaluate(() => !CSS.supports('height', '1dvh'))) {
    check('an old web view says what to update', await until(() => page.evaluate(() => !!document.getElementById('oldWebView')))); await wait(6000); shot('old-web-view');
    await device.close(); process.exit(bad.length ? 1 : 0);
  }
  await open();
  const ua = await page.evaluate(() => navigator.userAgent); console.log(`Android API ${api}, web view ${(/Chrome\/([\d.]+)/.exec(ua) || [])[1]}`);
  shot('new-player');
  await progress(501, { cm_txns: ['play-1', 'play-2'], cm_pass: true, sam_dev: '1' });

  // started from nothing five times: it must come up and answer a tap each time
  const starts = []; let froze = 0;
  for (let k = 0; k < 5; k++) { await close(); const t = Date.now(); await open(); starts.push(((Date.now() - t - 1200) / 1000).toFixed(1));
    sh('input', 'tap', '5', '1200'); await wait(1500); if (/Application Not Responding/.test(sh('dumpsys', 'window', 'windows'))) froze++; }
  check('starting it five times never freezes', !froze, `home after ${starts.join(', ')} seconds`);

  // ---- The edges, with each kind of bar ----
  for (const bar of ['gestural', 'threebutton']) {
    await close();
    sh('cmd', 'overlay', 'enable-exclusive', '--category', `com.android.internal.systemui.navbar.${bar}`); await wait(4000);
    await open(); shot(`${bar}-home`);
    // the bars' real sizes, from Android, against where the page puts things
    const insets = sh('dumpsys', 'window'), size = (/cur=(\d+)x(\d+)/.exec(sh('dumpsys', 'window', 'displays')) || []).slice(1).map(Number);
    const frame = t => { const m = new RegExp(`(?:type=|mType=)(?:ITYPE_)?${t}[^\\n]*?frame=\\[(-?\\d+),(-?\\d+)\\]\\[(\\d+),(\\d+)\\]`, 'i').exec(insets); return m && m.slice(1).map(Number); };
    const status = frame('status_?bars?'), nav = frame('navigation_?bars?');
    const top = status ? status[3] - status[1] : 0, bottom = nav ? nav[3] - nav[1] : 0;
    const look = async (what, first, last) => {
      const p = await page.evaluate(({ first, last }) => { const r = s => document.querySelector(s).getBoundingClientRect(), d = devicePixelRatio;
        const t = document.createElement('div'); t.style.cssText = 'position:fixed;top:0;box-sizing:content-box;height:env(safe-area-inset-top);padding-bottom:env(safe-area-inset-bottom)'; document.body.appendChild(t);
        const cs = getComputedStyle(t), env = [parseFloat(cs.height) * d, parseFloat(cs.paddingBottom) * d]; t.remove();
        return { top: r(first).top * d, bottom: r(last).bottom * d, high: innerHeight * d, env, scroll: document.scrollingElement.scrollHeight - innerHeight }; }, { first, last });
      // an older web view is given only the room between the bars; a newer one the whole screen and its safe areas
      const whole = Math.abs(p.high - size[1]) < 4, from = whole ? 0 : top, y0 = p.top + from, y1 = p.bottom + from;
      check(`${bar}: ${what} is clear of both bars`, top > 0 && bottom > 0 && y0 >= top - 1 && y1 <= size[1] - bottom + 1 && p.scroll <= 1,
        `screen ${size[1]}, bars ${top} and ${bottom}, from ${Math.round(y0)} to ${Math.round(y1)}, ${whole ? 'full screen, safe areas ' + p.env.map(Math.round) : 'between the bars'}`);
    };
    await look('home', '.home-hero', '.home-icons');
    await click('#homeContinue'); await wait(800); shot(`${bar}-card`); await look('a card', '.overlay.show .card', '.overlay.show .card');
    await cards(); await wait(500); shot(`${bar}-level`); await look('a level', 'header', '.controls');
    await click('#homeBtn'); await click('#homeMap'); await wait(900); await click('#pickCastle'); await wait(700);
    shot(`${bar}-map`); await look('the castle map', '#picker .card', '#picker .card');
    await back();
  }

  // ---- The back button ----
  check('Back on the map (opened from home) goes home', await up('home') && !await up('picker'));
  await click('#homeShop'); check('the shop opens over home', await up('shop'));
  await back(); check('Back closes the shop, home is showing', !await up('shop') && await up('home'));
  await close(); await open(); await click('#homeContinue'); check('the level opens with its card', await up('guide'));
  await back(); check('Back closes the card, the level is showing', await none());
  const put = await page.evaluate(async () => { const t = document.querySelector('.piece'); t.click(); document.querySelector('.placeable').click(); return document.querySelectorAll('.animal').length; });
  await back(); check('Back on a level goes home', await up('home'));
  await click('#homeContinue'); check('Continue brings the level back, the animal still placed', await none() && await page.evaluate(() => document.querySelectorAll('.animal').length) === put, put);
  await back(); await back(); await wait(800);
  check('Back on home leaves the app', !front()); check('...which stays in the background', sh('pidof', PKG) !== '');
  await open(); check('opening it again shows home', await up('home'));

  // no store or ads on Android yet: too little cheese for a hint (developer mode off, as it has pretend ones)
  await page.evaluate(() => { localStorage.removeItem('sam_dev'); localStorage.setItem('cm_cheese', '0'); localStorage.setItem('cm_pass', 'false'); }); await wait(1000); await close(); await open();
  await click('#homeContinue'); await cards(); await click('#hintBtn'); shot('need-cheese');
  check("the help buttons don't offer an ad", !/ad/.test(await page.evaluate(() => ['hintBtn', 'sweepBtn'].map(id => document.querySelector(`#${id} small`).textContent).join())));
  check('too little cheese: no ad or shop button that would go nowhere', await up('needCheese') && await page.evaluate(() => [...document.querySelectorAll('#needCheese button')].filter(b => b.offsetParent).map(b => b.id).join()) === 'ncNo');
  await back(); check('Back closes that panel, the level is showing', await none());
  await click('#cheese'); shot('shop');
  check('the shop has nothing to buy with money, and no Restore', await up('shop') && await page.evaluate(() => !document.querySelector('#shopList .buy[data-id]') && !document.getElementById('shopRestore').offsetParent));
  await back(); check('Back closes the shop, the level is showing', await none());

  // solve level 501: the chain, the win card, the replay
  const solve = () => page.evaluate(async () => { const L = (await (await fetch('levels.json')).json())[500]; document.getElementById('resetBtn').click(); const rem = [...L.inv];
    for (const s of L.solution) { const i = rem.indexOf(s.t); document.querySelector(`.piece[data-i="${i}"]`).click(); rem.splice(i, 1);
      [...document.querySelectorAll('.floor')].find(e => +e.dataset.x === s.x && +e.dataset.y === s.y && !e.classList.contains('turn')).click(); }
    document.getElementById('goBtn').click(); });
  await solve(); sh('input', 'keyevent', 'KEYCODE_BACK'); await wait(200); check('Back while the chain runs does nothing', !await up('home'));
  check('the level is solved', await until(() => up('win'))); await wait(500); shot('win');
  await click('#replayBtn'); await back(); check('Back ends the replay, the win card is showing', await until(() => up('win'), 4000) && !await up('home'));
  await click('#winLevelsBtn'); await wait(800); check('the map opens from the win card', await up('picker'));
  await back(); check('Back on that map goes to the level just solved', await none());
  await solve(); await until(() => up('win')); await wait(500); await back();
  check('Back on the win card goes home, Continue has the next level', await up('home') && /Level 502/.test(await page.textContent('#homeLevel')));

  // the plugin's own calls answer, and the stats start (with an App ID that belongs to nobody)
  check('haptics and stats answer', await page.evaluate(async () => { const P = Capacitor.Plugins.Pipsqueak; for (const kind of ['place', 'snap', 'win']) await P.haptic({ kind });
    await P.signal({ name: 'Level.solved', params: { level: 1 }, test: true }); return true; }));
  check('no store, ads or achievements here', await page.evaluate(() => !Native.store.available && !Native.ads.available && !Capacitor.Plugins.Pipsqueak.achievements));

  // ---- The backup: a pretend Google account on the phone itself (Android's own test transport) ----
  await progress(501, { cm_txns: ['play-1', 'play-2'], cm_pass: true, cm_cheese: 42, sam_dev: '1' });
  check('developer mode is on before the reinstall', await page.evaluate(() => localStorage.getItem('sam_dev')) === '1');
  const kept = sh('run-as', PKG, 'cat', 'shared_prefs/CapacitorStorage.xml');
  check("developer mode isn't in the file that is backed up", !/sam_/.test(kept) && /cm_solved/.test(kept));
  sh('input', 'keyevent', 'KEYCODE_HOME'); await wait(1500);
  sh('bmgr', 'enable', 'true'); sh('bmgr', 'transport', 'com.android.localtransport/.LocalTransport'); sh('settings', 'put', 'secure', 'backup_local_transport_parameters', 'is_encrypted=true');
  const said = sh('bmgr', 'backupnow', PKG); check('the backup runs', /result: Success/i.test(said.split('\n').filter(l => l.includes(PKG)).join('\n')), said.split('\n').filter(l => /result|finished/i.test(l)).join('; '));
  adb('uninstall', PKG); await wait(1500); adb('install', APK); await wait(3000); await open();
  const got = await page.evaluate(() => Object.fromEntries(['cm_solved', 'cm_cheese', 'cm_pass', 'cm_txns', 'sam_dev'].map(k => [k, localStorage.getItem(k)])));
  check('after a reinstall: solved levels are back', got.cm_solved && Object.keys(JSON.parse(got.cm_solved)).length === 500, got.cm_solved && Object.keys(JSON.parse(got.cm_solved)).length);
  check('after a reinstall: cheese is back', got.cm_cheese === '42', got.cm_cheese);
  check('after a reinstall: the purchase records are back', got.cm_pass === 'true' && got.cm_txns === '["play-1","play-2"]');
  check('after a reinstall: developer mode is not', got.sam_dev === null);

  const log = adb('logcat', '-d'); fs.writeFileSync(path.join(OUT, 'logcat.txt'), log);
  check('the app never crashed', !new RegExp(`FATAL EXCEPTION[\\s\\S]{0,200}${PKG}`).test(log));
  await device.close();
  if (bad.length) { console.log(`\n${bad.length} check(s) failed:\n  ${bad.join('\n  ')}`); process.exit(1); }
  console.log('\nEverything works.');
})().catch(e => { try { shot('error'); fs.writeFileSync(path.join(OUT, 'logcat.txt'), adb('logcat', '-d')); } catch (x) {} console.error(e); process.exit(1); });
