// In the phone app (Capacitor), saved progress lives in the phone's own storage (the Preferences plugin, UserDefaults
// on iOS): iOS can wipe a web view's storage, and players pay for cheese. The game keeps using localStorage as it does
// on the website; this copies the saved values in before the game starts and sends every change on to Preferences.
// On the website it does nothing. js/game.js waits for window.storageReady before it reads anything.
window.storageReady = (async () => {
  const C = window.Capacitor, P = C && C.isNativePlatform && C.isNativePlatform() && C.Plugins && C.Plugins.Preferences;
  if (!P) return;
  const { keys } = await P.keys();
  if (keys.length) {
    // the phone's storage is the real copy: load it
    localStorage.clear();
    for (const key of keys) { const { value } = await P.get({ key }); if (value != null) localStorage.setItem(key, value); }
  } else {
    // the first launch of this version: keep anything the web view had saved
    for (let i = 0; i < localStorage.length; i++) { const key = localStorage.key(i); await P.set({ key, value: localStorage.getItem(key) }); }
  }
  const S = Storage.prototype, set = S.setItem, remove = S.removeItem, clear = S.clear;
  S.setItem = function (k, v) { set.call(this, k, v); if (this === localStorage) P.set({ key: String(k), value: String(v) }); };
  S.removeItem = function (k) { remove.call(this, k); if (this === localStorage) P.remove({ key: String(k) }); };
  S.clear = function () { clear.call(this); if (this === localStorage) P.clear(); };
})().catch(() => {});

// The phone's own touches (docs/APP_STORE.md, step 3). On the website every call does nothing.
//   Native.haptic(kind)   'place' a light tap, 'snap' a trap springing, 'win' Pip reaching the hole. iOS skips them
//                         when the phone's System Haptics setting is off.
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
    haptic(kind) { const h = HAPTIC[kind]; if (h) call('Haptics', h[0], h[1]); },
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
    //   listen(f)      f({ id, product }) for each transaction that arrives on its own: one approved later (Ask to
    //                  Buy), one confirmed while the game was closed, or one not finished last time
    store: {
      get available() { return !!(app && C.Plugins && C.Plugins.Pipsqueak); },
      ask(method, args) { if (!this.available) return Promise.resolve(null);
        try { return Promise.resolve(C.Plugins.Pipsqueak[method](args || {})).catch(() => null); } catch (e) { return Promise.resolve(null); } },
      products(ids) { return this.ask('products', { ids }).then(r => r ? r.products : null); },
      buy(id) { return this.ask('purchase', { id }).then(r => r || { status: 'failed' }); },
      finish(id) { return this.ask('finish', { id }); },
      owned() { return this.ask('owned').then(r => r ? r.ids : null); },
      restore() { return this.ask('restore').then(r => r ? r.ids : null); },
      recheck() { return this.ask('unfinished'); },   // sends any unfinished transaction to listen's f again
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
