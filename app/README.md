# The phone app

The game's built site (`web/target/site`) inside a Capacitor 8 project, for iPhone (`ios/`) and Android (`android/`).
The plan and the one-time setup are in `docs/APP_STORE.md`: step 2 for the iPhone, and "Android".

- **Build on GitHub:** the "iPhone app" workflow (`.github/workflows/ios.yml`) builds a test or release build and
  uploads it to TestFlight. Building for iPhone needs a Mac, so it's only done there.
- **Android builds** come from the "Android app" workflow (`.github/workflows/android.yml`): an APK to install and an AAB for
  Google Play. A pull request that changes the app builds it and checks it in emulators (`tools/app/android-check.js`).
- **After changing the site or a plugin:** `mvn -q package -DskipTests -pl web -am`, then here `npm ci` and
  `npx cap sync` (the workflows do both). The copied site (`ios/App/App/public`, `android/app/src/main/assets/public`)
  isn't committed.
- **The icon and launch screen:** `node tools/app/icons.js`.
- **Store builds** strip developer mode first: `node tools/app/strip-dev.js web/target/site` (the workflow's release
  kind does it).
- **The app's own native code** (step 3) is a small local Capacitor plugin, `plugins/pipsqueak-native`: Game Center
  achievements and the level stats (TelemetryDeck). `npx cap sync ios` adds it like any other plugin. The game reaches
  it, and Capacitor's Haptics plugin, through `js/native.js`. Its Android half (`android/`) has haptics, the level stats
  and the back button; the store, ads and achievements come later.
- **Achievement badges:** `node tools/app/achievements.js` draws them into `achievements/` with the table for App Store
  Connect. The "Game Center achievements" workflow (`tools/app/game-center.js`) puts them into App Store Connect.
- **Purchases** (step 4): StoreKit 2 in the same plugin (`products`, `purchase`, `finish`, `owned`, `restore`, `start`);
  the game reaches it through `Native.store` in `js/native.js`. The products go into App Store Connect by the
  "In-app purchases" workflow (`tools/app/products.js`, with the review screenshot in `products/`).
