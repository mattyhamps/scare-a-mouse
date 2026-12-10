# The phone app

The game's built site (`web/target/site`) inside a Capacitor 8 project. Only iOS for now (`ios/`); Android comes later
from the same project. The plan and the one-time setup are in `docs/APP_STORE.md`, step 2.

- **Build on GitHub:** the "iPhone app" workflow (`.github/workflows/ios.yml`) builds a test or release build and
  uploads it to TestFlight. Building for iPhone needs a Mac, so it's only done there.
- **After changing the site or a plugin:** `mvn -q package -DskipTests -pl web -am`, then here `npm ci` and
  `npx cap sync ios` (the workflow does both). The copied site (`ios/App/App/public`) isn't committed.
- **The icon and launch screen:** `node tools/app/icons.js`.
- **Store builds** strip developer mode first: `node tools/app/strip-dev.js web/target/site` (the workflow's release
  kind does it).
- **The app's own native code** (step 3) is a small local Capacitor plugin, `plugins/pipsqueak-native`: Game Center
  achievements and the level stats (TelemetryDeck). `npx cap sync ios` adds it like any other plugin. The game reaches
  it, and Capacitor's Haptics plugin, through `js/native.js`.
- **Achievement badges:** `node tools/app/achievements.js` draws them into `achievements/` with the table for App Store
  Connect. The "Game Center achievements" workflow (`tools/app/game-center.js`) puts them into App Store Connect.
- **Purchases** (step 4): StoreKit 2 in the same plugin (`products`, `purchase`, `finish`, `owned`, `restore`, `start`);
  the game reaches it through `Native.store` in `js/native.js`. The products go into App Store Connect by the
  "In-app purchases" workflow (`tools/app/products.js`, with the review screenshot in `products/`).
