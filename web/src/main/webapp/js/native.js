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
