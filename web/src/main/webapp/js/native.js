// Progress in the player's own iCloud (Matt, 14 December 2026): iCloud key-value storage (NSUbiquitousKeyValueStore)
// through the app's own plugin, so it comes back after reinstalling or on another iPhone with the same Apple ID. We
// never see it. Not signed in to iCloud, or iCloud off for the app: the plugin's calls fail or find nothing, and
// everything stays on the phone as before, with no message. The values are the same JSON text as in localStorage.
//
// The keys copied (everything a player would miss), and how two copies are merged:
//   cm_solved       solved levels and their winning setups: the union of both
//   cm_hints3       the hints already taken on each level: both, level by level (the larger step, a check if either)
//   cm_txns         the purchase ledger (every transaction already given): the union, so none is given twice
//   cm_pass         the Daily pass: owned if either copy has it
//   cm_gift         level 101's cheese gift was given: if either (it's never given twice)
//   cm_intro        the opening cards were seen: if either
//   cm_doors2, cm_seen_rooms, cm_seen_areas   rooms cleared and rooms and floors seen on the map: the union
//   cm_streak_best, cm_solve_best   the best daily streak and the best solving streak ever: the higher
//   cm_level        the level you're on: the higher
//   cm_cheese, cm_held (kit items and streak savers), cm_daily (the daily log), cm_streak, cm_solve_streak
//                   from whichever copy was saved most recently (cm_saved_at, the time any of them last changed), so
//                   cheese can't double up across two phones
// Left out, as they belong to one phone: sound on or off, developer mode (neither is a cm_ key), cm_map_at (where the
// map's walker stands), the old cm_hints2 and cm_doors, and anything a pull request preview or the demo saves.
// A full save after level 1100 is about 210 KB at most (18 keys; web/test/check-cloud.js measures it), and a year of
// dailies adds about 55 KB: well under iCloud's 1 MB and 1,024 keys.
//
// When: at launch, before the game reads anything; and whenever another phone changes iCloud while the game runs
// (NSUbiquitousKeyValueStoreDidChangeExternallyNotification): the same merge, then the game takes the result in
// (window.progressSynced in js/game.js), or, if this phone had no progress yet, starts again with iCloud's.
// Each change the game saves is sent on to iCloud a moment later.
const Cloud = (() => {
  const UNION = ['cm_solved'], LISTS = ['cm_txns', 'cm_doors2', 'cm_seen_rooms', 'cm_seen_areas'], EITHER = ['cm_pass', 'cm_gift', 'cm_intro'],
    HIGHER = ['cm_streak_best', 'cm_solve_best', 'cm_level'], LATEST = ['cm_cheese', 'cm_held', 'cm_daily', 'cm_streak', 'cm_solve_streak'], HINTS = 'cm_hints3', STAMP = 'cm_saved_at';
  const KEYS = [...UNION, ...LISTS, ...EITHER, ...HIGHER, ...LATEST, HINTS, STAMP];
  const parse = v => { try { return v == null ? undefined : JSON.parse(v); } catch (e) { return undefined; } };
  const some = o => !!o && typeof o === 'object' && Object.keys(o).length > 0;
  // any progress a player would mind losing (a new install writes its starting cheese and map, which don't count)
  const hasProgress = v => some(parse(v.cm_solved)) || some(parse(v.cm_txns)) || parse(v.cm_pass) === true || some(parse(v.cm_daily));
  const pick = (v, keys) => { const o = {}; for (const k of keys) if (v[k] != null) o[k] = v[k]; return o; };

  // Merges two copies ({ key: JSON text }) of the keys above. A value that comes out the same as this phone's keeps
  // its exact text, so nothing is written for it.
  function merge(local, cloud) {
    if (!hasProgress(cloud)) return { ...pick(cloud, KEYS), ...pick(local, KEYS) };
    if (!hasProgress(local)) return { ...pick(local, KEYS), ...pick(cloud, KEYS) };
    const out = pick(local, KEYS);
    const both = k => { const a = parse(local[k]), b = parse(cloud[k]); if (a === undefined) { if (cloud[k] != null) out[k] = cloud[k]; return null; } return b === undefined ? null : [a, b]; };
    for (const k of UNION) { const ab = both(k); if (!ab) continue; const [a, b] = ab;
      if (!some(b) || typeof a !== 'object' || !a) continue;
      const m = { ...a }; let added = false; for (const x in b) if (!(x in m)) { m[x] = b[x]; added = true; }
      if (added) out[k] = JSON.stringify(m); }
    for (const k of LISTS) { const ab = both(k); if (!ab) continue; const [a, b] = ab;
      if (!Array.isArray(a) || !Array.isArray(b)) continue;
      const add = b.filter(x => !a.includes(x)); if (add.length) out[k] = JSON.stringify(a.concat(add)); }
    for (const k of EITHER) { const ab = both(k); if (ab && ab[0] !== true && ab[1] === true) out[k] = cloud[k]; }
    for (const k of HIGHER) { const ab = both(k); if (ab && +ab[1] > +ab[0]) out[k] = cloud[k]; }
    { const ab = both(HINTS); if (ab && some(ab[1]) && ab[0] && typeof ab[0] === 'object') { const [a, b] = ab; const m = { ...a }; let changed = false;
      for (const lvl in b) {
        const x = a[lvl], y = b[lvl];
        if (!x) { m[lvl] = y; changed = true; continue; }
        if (!y || !Array.isArray(x.h) || !Array.isArray(y.h)) continue;
        const h = x.h.map((s, j) => Math.max(s, y.h[j] || 0)), c = (x.c || []).map((s, j) => !!(s || (y.c || [])[j]));
        if (h.some((s, j) => s !== x.h[j]) || c.some((s, j) => s !== !!(x.c || [])[j])) { m[lvl] = { ...x, h, c }; changed = true; }
      }
      if (changed) out[HINTS] = JSON.stringify(m); } }
    // cheese, kit items and the daily: all from the copy saved last (a tie keeps this phone's)
    const lt = +parse(local[STAMP]) || 0, ct = +parse(cloud[STAMP]) || 0;
    if (ct > lt) { for (const k of LATEST) if (cloud[k] != null) out[k] = cloud[k]; out[STAMP] = cloud[STAMP]; }
    return out;
  }

  const plugin = () => { const C = window.Capacitor; return C && C.Plugins && C.Plugins.Pipsqueak; };
  const on = () => { const p = plugin(); return !!(p && p.cloudRead); };
  let P = null, rawSet = null, pending = new Set(), timer = null;
  const localCopy = () => { const o = {}; for (const k of KEYS) { const v = localStorage.getItem(k); if (v != null) o[k] = v; } return o; };
  const readCloud = async () => { const r = await plugin().cloudRead(); return (r && r.values) || {}; };
  // merges iCloud's copy into this phone's, and sends iCloud whatever it lacks; says what changed here
  async function sync() {
    const local = localCopy(), cloud = await readCloud(), m = merge(local, cloud);
    const here = [], there = {};
    for (const k in m) {
      if (m[k] !== local[k]) { rawSet(k, m[k]); here.push(k); await P.set({ key: k, value: m[k] }); }
      if (m[k] !== cloud[k]) there[k] = m[k];
    }
    if (Object.keys(there).length) await plugin().cloudWrite({ values: there });
    return { here, fresh: !hasProgress(local) && hasProgress(m) };
  }
  function flush() {
    timer = null; if (!on() || !pending.size) return;
    const values = {}; for (const k of pending) { const v = localStorage.getItem(k); if (v != null) values[k] = v; }
    pending.clear();
    Promise.resolve(plugin().cloudWrite({ values })).catch(() => {});
  }
  return {
    merge, KEYS,
    async start(prefs, setRaw) {
      if (!on()) return;
      P = prefs; rawSet = setRaw;
      await sync();
      // one merge at a time (the plugin keeps a change that came before this listener, and sends it now)
      let chain = Promise.resolve();
      plugin().addListener('cloudChange', () => {
        chain = chain.then(sync).then(r => {
          if (r.fresh) location.reload();   // this phone had nothing yet: start again with iCloud's progress
          else if (r.here.length && window.progressSynced) window.progressSynced();
        }).catch(() => {});
      });
    },
    // the game saved key k (its value before was `before`): send it to iCloud a moment later. A change to cheese, kit
    // items or the daily also stamps the time, which decides between two phones; a first save from nothing (a new
    // install's starting cheese) doesn't, so it never wins over a copy that was really played.
    saved(k, before) {
      if (!rawSet || !KEYS.includes(k) || k === STAMP) return;
      pending.add(k);
      if (LATEST.includes(k) && before != null && before !== localStorage.getItem(k)) {
        const t = String(Date.now()); rawSet(STAMP, t); P.set({ key: STAMP, value: t }); pending.add(STAMP);
      }
      if (!timer) timer = setTimeout(flush, 1500);
    },
  };
})();
if (typeof module === 'object' && module.exports) module.exports = { Cloud };   // web/test/check-cloud.js

// In the phone app (Capacitor), saved progress lives in the phone's own storage (the Preferences plugin, UserDefaults
// on iOS): iOS can wipe a web view's storage, and players pay for cheese. The game keeps using localStorage as it does
// on the website; this copies the saved values in before the game starts and sends every change on to Preferences.
// The progress is also kept in the player's own iCloud (Cloud, above), so it comes back after reinstalling or on a new
// iPhone with the same Apple ID. On Android, Google's Auto Backup does that job: it keeps a copy of the Preferences file
// and nothing else (res/xml/backup_rules.xml in app/android), so only progress (the cm_ keys) goes into that file there.
// What belongs to one phone (sound, and developer mode) stays in the web view and never reaches a backup. On the website
// this does nothing. js/game.js waits for window.storageReady before it reads anything.
window.storageReady = (async () => {
  // Android draws the app with its "System WebView", which Google Play keeps up to date. One from before 2022 can't lay out
  // the game (the home screen lands off the screen), so it says what to update and the game never starts.
  if (window.Capacitor && Capacitor.getPlatform && Capacitor.getPlatform() === 'android' && !CSS.supports('height', '1dvh')) {
    const say = () => { document.body.innerHTML = '<p id="oldWebView" style="margin:0;padding:90px 28px;font:500 19px/1.5 Fredoka,sans-serif;color:#f1e3c2;text-align:center">Pipsqueak needs a newer Android System WebView.<br><br>Open Google Play, search for "Android System WebView" (or "Google Chrome"), tap Update, then open Pipsqueak again. Your progress is safe.</p>'; };
    if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', say); else say();
    return new Promise(() => {});
  }
  const C = window.Capacitor, P = C && C.isNativePlatform && C.isNativePlatform() && C.Plugins && C.Plugins.Preferences;
  if (!P) return;
  const ours = k => C.getPlatform() !== 'android' || k.startsWith('cm_');   // what goes into the phone's storage
  const { keys } = await P.keys();
  if (keys.length) {
    // the phone's storage is the real copy: load it
    Object.keys(localStorage).filter(ours).forEach(k => localStorage.removeItem(k));
    for (const key of keys) { const { value } = await P.get({ key }); if (value != null) localStorage.setItem(key, value); }
  } else {
    // the first launch of this version: keep anything the web view had saved
    for (let i = 0; i < localStorage.length; i++) { const key = localStorage.key(i); if (ours(key)) await P.set({ key, value: localStorage.getItem(key) }); }
  }
  const S = Storage.prototype, set = S.setItem, remove = S.removeItem, clear = S.clear;
  // merge with iCloud before the game reads anything (it does nothing without iCloud)
  await Cloud.start(P, (k, v) => set.call(localStorage, k, v)).catch(() => {});
  S.setItem = function (k, v) {
    const before = this === localStorage ? this.getItem(k) : null;
    set.call(this, k, v);
    if (this === localStorage && ours(String(k))) { P.set({ key: String(k), value: String(v) }); Cloud.saved(String(k), before); }
  };
  S.removeItem = function (k) { remove.call(this, k); if (this === localStorage) P.remove({ key: String(k) }); };
  S.clear = function () { clear.call(this); if (this === localStorage) P.clear(); };
})().catch(() => {});

// The phone's own touches (docs/APP_STORE.md, step 3). On the website every call does nothing.
//   Native.haptic(kind)   'place' a light tap, 'snap' a trap springing, 'win' Pip reaching the hole. The phone skips
//                         them when its own setting is off (System Haptics on iPhone, Touch feedback on Android, where
//                         the app's own plugin does them).
//   Native.back(f)        Android only: f() each time the back button or gesture is used (js/game.js, goBack)
//   Native.leave()        Android only: leaves the app as Back normally does (it stays in the background)
//   Native.achievements(ids)  Game Center: the achievements earned so far (the plugin skips ones already unlocked).
//   Native.signal(name, params)  one anonymous level stat (TelemetryDeck): never anything that identifies a player.
//   Native.store          in-app purchases (below).
//   Native.ads            rewarded ads (below).
//   Native.testBuild      set by developer mode (js/game.js), so a test build's stats are kept apart. Release builds
//                         strip developer mode, so it stays false there.
window.Native = (() => {
  const C = window.Capacitor, app = !!(C && C.isNativePlatform && C.isNativePlatform());
  const call = (plugin, method, args) => { try { const p = app && C.Plugins && C.Plugins[plugin];
    if (p && p[method]) Promise.resolve(p[method](args)).catch(() => {}); } catch (e) {} };
  const HAPTIC = { place: ['impact', { style: 'LIGHT' }], snap: ['impact', { style: 'MEDIUM' }], win: ['notification', { type: 'SUCCESS' }] };
  return {
    app, testBuild: false,
    back(f) { const p = app && C.Plugins && C.Plugins.Pipsqueak; if (p && p.leave) p.addListener('back', f); },
    leave() { call('Pipsqueak', 'leave'); },
    haptic(kind) { const own = app && C.Plugins && C.Plugins.Pipsqueak, h = HAPTIC[kind];
      if (own && own.haptic) call('Pipsqueak', 'haptic', { kind }); else if (h) call('Haptics', h[0], h[1]); },
    achievements(ids) { if (ids.length) call('Pipsqueak', 'achievements', { ids }); },
    signal(name, params = {}) { call('Pipsqueak', 'signal', { name, params, test: this.testBuild }); },
    // In-app purchases (docs/APP_STORE.md, step 4), StoreKit through the app's own plugin. Every call answers a
    // promise; null when there's no store (the website) or the call failed.
    //   products(ids)  [{ id, price }]: the price as the store shows it, in the player's own currency
    //   buy(id)        { status: 'purchased' | 'pending' | 'cancelled' | 'failed', txn: { id, product } }
    //   finish(id)     tells the store a transaction has been given (only after it's saved)
    //   owned()        the one-time products owned ({ ids }): what the Daily pass and restore go by
    //   restore()      syncs with the App Store, then owned()
    //   recheck()      looks again for transactions not finished yet (each goes to listen's f)
    //   redeem()       Apple's sheet for an offer code; answers once it closes ({ available: false } before iOS
    //                  16.3). A redeemed code arrives through listen's f like any purchase
    //   listen(f)      f({ id, product }) for each transaction that arrives on its own: one approved later (Ask to
    //                  Buy), one confirmed while the game was closed, or one not finished last time
    store: {
      get available() { return !!(app && C.Plugins && C.Plugins.Pipsqueak && C.Plugins.Pipsqueak.purchase); },   // no store on Android yet
      ask(method, args) { if (!this.available) return Promise.resolve(null);
        try { return Promise.resolve(C.Plugins.Pipsqueak[method](args || {})).catch(() => null); } catch (e) { return Promise.resolve(null); } },
      products(ids) { return this.ask('products', { ids }).then(r => r ? r.products : null); },
      buy(id) { return this.ask('purchase', { id }).then(r => r || { status: 'failed' }); },
      finish(id) { return this.ask('finish', { id }); },
      owned() { return this.ask('owned').then(r => r ? r.ids : null); },
      restore() { return this.ask('restore').then(r => r ? r.ids : null); },
      recheck() { return this.ask('unfinished'); },   // sends any unfinished transaction to listen's f again
      redeem() { return this.ask('redeem'); },
      listen(f) { if (!this.available) return; try { C.Plugins.Pipsqueak.addListener('transaction', f); this.ask('start'); } catch (e) {} },
    },
    // Rewarded ads (docs/APP_STORE.md, step 5), AdMob through the app's own plugin: only ever when the player taps
    // "Watch an ad". Test builds get Google's test ad.
    //   start()   once: Google's consent screen where the law asks for it, then the first ad loads. { ready, privacy }:
    //             privacy says the player can change their ad choices (the shop has the link).
    //   show()    'rewarded' (watched: give the help), 'closed' (closed early), 'noad' (none right now) or 'off'
    //   privacy() Google's form to change those choices, then { ready, privacy }
    ads: {
      get available() { return !!(app && C.Plugins && C.Plugins.Pipsqueak && C.Plugins.Pipsqueak.adsShow); },
      started: null,
      start() { if (!this.started) this.started = Native.store.ask('adsStart', { test: Native.testBuild }); return this.started; },
      show() { return this.start().then(() => Native.store.ask('adsShow')).then(r => r ? r.result : 'noad'); },
      privacy() { return Native.store.ask('adsPrivacy'); },
    },
  };
})();
