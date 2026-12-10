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
  };
})();
