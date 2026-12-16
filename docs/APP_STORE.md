# Getting Pipsqueak into the App Store

The castle is finished (levels 1–1100), and it's being made harder before launch (`docs/HARDER_CASTLE.md`,
in its own pull requests). This file is the plan for shipping it as a phone app on **iPhone and Android**,
as soon as possible. Both come from the same Capacitor project; the iPhone launches first and Android follows
(see "Android" below). Work through the steps in order, one pull request each (step 1 may need two). Each step says what
to build and how to check it. Ask Matt before any choice that changes how the game looks or plays, and
show screenshots of visual changes first, as usual.

## Decisions (Matt, November 2026)

- **Name (Matt, 8 December 2026):** the game is **Pipsqueak: Puzzle Game** where there's room (the store
  listing, the page title) and **Pipsqueak** where space is tight (the app name under the phone icon, the
  header, cards). The mouse is called Pip. The name lives in one place, the head of `index.html` (its title and
  app title); `js/game.js` fills the header and the cards from it. The repo, the code and the saved-progress keys
  keep the old name Scare-a-Mouse, so nobody loses progress. Keep "CastleMouse" and "Castle Mouse" out of everything.
- **Who it's for:** puzzle fans aged about 15–45. Game text stays plain and friendly. It isn't made for
  young children, so it doesn't go in Apple's Kids category.
- **Publisher:** Matt publishes as an individual, so his legal name shows as the seller. If the game takes
  off, he can form an LLC later and convert the account; nothing here should depend on the seller name.
  (Matt, 10 December 2026, after weighing a Pennsylvania LLC: stay individual for now.)
- **Not in the EU at first** (Matt, 10 December 2026): with purchases and ads the game counts as a "trader" under the
  EU's Digital Services Act, and Apple then shows the seller's address, phone number and email on the EU App Store
  page. So 1.0 leaves out the EU's 27 countries, in the app's availability and every product's (`tools/app/products.js`),
  until there's an address to show that isn't Matt's home (a PO box, or an LLC's). Everywhere else is unaffected.
- **Platforms:** iPhone and Android, from one Capacitor project around the same web game. The iPhone
  launches first; Android follows once Google's closed test is done (it takes at least two weeks, so start
  it early).
- **Builds:** Matt has only occasional time on a Mac. iOS builds run on a cloud Mac (GitHub Actions macOS
  runners or Codemagic) and upload to TestFlight. Matt tests on his iPhone.
- **The web game stays free** (Matt, 13 December 2026): no ads and no purchases on the website. GitHub Pages doesn't
  allow commercial sites, and purchases on the web would need accounts. From launch day it points to the App Store
  wherever the app would offer an ad or the shop (step 6, "Launch day").
- **How the game earns** (help, daily puzzle and store: Matt, 8 December 2026). **All numbers here are starting
  points,** to be tuned once testers have played. Nothing new below is built yet: it comes after the Capacitor step.
  - **Hints cost cheese, per animal:** 3 shades its 3x3 patch, 3 more shows its exact square (one animal fully
    shown = 6). A watched ad pays for one step.
  - **Check (new):** tells how many of your placed animals are on the right square, not which ones. 1 cheese or
    an ad.
  - **Sweep (new):** greys out about half of the empty squares that no animal goes on. 3 cheese, once per level.
  - **No skipping levels.**
  - **Free hints in the Outside** (built, Matt, 8 December 2026): in levels 1-100 the Hint button works like the
    castle's (per animal: its 3x3 patch, then its square) but costs nothing, from the start of each level, with a
    small "free" tag. No cheese counter, no cheese earned and no ads before 101; the demo has them too.
  - **Cheese starts at the castle (level 101):** no cheese in the Outside (1-100), then a gift of 6 on level 101's
    "Cheese!" card, which says hints cost cheese from there on (Matt, 28 November 2026).
  - **Earning (from 101):** 1 per first solve with no hints, 3 on a boss, and 2 for clearing a room. Flame levels
    still show that they're extra hard (the flame on the map, by the level number and in the tip) but pay
    the same 1 cheese as any other level (Matt). Using any hint on a level means that level earns nothing.
  - **Help by ad is always there.** When a player can't afford a hint step, a check or a sweep, the button offers
    "Watch an ad" for it. The ad gives that one hint step, check or sweep, never cheese. **Nothing is free when an
    ad doesn't play** (Matt, 9 December 2026), so going offline can't be used for free help: offline, the player is
    told ads and the shop need the internet; with no ad to show, they can try again or buy cheese (see "The cheese flow" in step 4).
  - **Rewarded ads only:** never a forced ad between levels. Ads are only ever chosen by the player.
  - **The store** (it replaces the old Wedge, Wheel and Cheese cellar packs and the starter offer). Keep it small:
    - Cheese: 15 for $0.99, 40 for $1.99.
    - **Puzzle Kit** $2.99: 8 hints, 8 checks, 3 sweeps, 15 cheese, plus the Daily pass ($1.99 if you already
      own the pass).
    - **Explorer Kit** $3.99: 15 hints, 15 checks, 5 sweeps, 30 cheese, plus the Daily pass ($2.99 without).
    - **Big Bundle** $5.99: 20 hints, 20 checks, 8 sweeps, 60 cheese, plus the Daily pass ($4.99 without).
    - **Daily pass** alone $1.99: unlimited daily runs and every past daily in the archive, forever. It doesn't remove ads: ads are only ever the
      player's choice, and "no ads" would mean free hints.
    - **Held items:** bundled hints, checks and sweeps are kept until used. A held hint is one hint step (worth
      3 cheese), the same as one ad pays for, so "Hint x5" means five steps. The buttons show the count ("Hint
      x3"), and a held item is used before cheese. Sweep stays once per level.
  - **No "remove ads" purchase and no unlimited hints:** either would make cheese worthless.
  - **Maybe later, not at launch:** "Big appetite", a one-time purchase (about $2.99) where clean solves
    pay 2 cheese instead of 1. Also cosmetics bought with cheese (hats for the mouse, a golden hole), to
    give strong players' cheese piles a use.
  - **Version 1.0 ships with the store and rewarded ads** (Matt, 8 December 2026), so help by ad is there
    from the first version. AdMob, the consent screen and the ads in the privacy labels are part of the launch.
- **Daily puzzle** (Matt, 8 December 2026; not built yet, after the Capacitor step):
  - One puzzle a day, the same for everyone. It opens after the Outside (from level 101).
  - Full 10x10 levels that can use any trick or piece. The first time a daily uses a piece the player hasn't met
    yet, that piece's pop-up card shows (the same card the castle uses).
  - Easiest on Monday, hardest on Sunday.
  - 3 runs; the score is the runs used. Extra runs only by watching an ad (or unlimited with the Daily pass).
  - **No help in the daily** (Matt, 9 December 2026): no Hint button, and Check and Sweep are off too. The only
    help is an extra run, by ad or the Daily pass. The shared result counts runs only.
  - Cheese for solving (1, or 2 from the third day of a streak), a streak counter, and a streak saver to buy.
  - **The streak counts days played, not days won** (Matt, 14 December 2026): today counts as soon as one run ends,
    solved or not, so only a day with no run at all breaks it (or uses a streak saver). The streak achievements stay
    about solving: they follow a separate solving streak that the player never sees (step 4, "Streaks").
  - Sharing: a short text result to paste, for example "Pipsqueak Daily #45: solved in 1 run, streak 12" (no
    emoji).
  - Made in advance by the level maker, never repeating a castle level (the same repeat check as the castle).
  - **The archive** (Matt, 9 December 2026): the Daily pass also opens every past daily since launch, playable any
    time; free players can play the last 3 days. Archive puzzles don't count toward the streak or the shared
    result, and earn no cheese. Details in "Home screen and the daily puzzle" (step 4).
- **Ads:** non-personalized at launch, so there's no tracking pop-up. Google's consent screen is shown to
  EU and UK players.
- **Difficulty:** the castle is made harder and more varied before launch (`docs/HARDER_CASTLE.md`). After
  launch, use player stats to find and fix any level that's too hard.

### Why these numbers

A simulation of three kinds of player through all 1,100 levels (the hint rates were guesses):
- **Old prices (hints 1 + 2, start with 5):** puzzle fans and average players finished with hundreds of
  cheese and never needed help. Only casual players ran short.
- **New prices (3 + 3, start with 0):** puzzle fans still never run short. Average players start feeling
  it around the Second floor, about 85 times over the castle. Casual players run short often, from about
  level 25–50.
- **Ad hints and the store** are the way through, so nobody is ever truly stuck. These simulations used the old
  hint-only help; check, sweep and held items change the picture, which is one reason to tune with testers.

Rewarded video pays very roughly 0.5–1.5 cents per ad watched. Matt doesn't expect real money from this,
so the aim is a fair, friendly economy, not squeezing players. Check the balance with TestFlight players
and the level stats.

## Matt's to-dos (outside the code)

1. **Enroll in the Apple Developer Program as an individual** ($99/year): legal name, two-factor sign-in
   on the Apple Account, and a real street address (P.O. boxes aren't accepted at enrollment).
2. **Reserve the name** "Pipsqueak: Puzzle Game" in App Store Connect once approved (create the app record).
3. **Decide about the EU** before step 6 (the launch). Selling there (purchases or ads) means Apple shows a contact
   address, phone and email on the EU store. A PO box is fine for the address. Otherwise, leave the EU
   out at launch.
4. **At step 4:** the Paid Apps agreement, tax (W-9) and bank details in App Store Connect (done). The store uses
   StoreKit directly, so no RevenueCat account is needed (the one Matt made can be deleted).
5. **At step 5:** a Google AdMob account (one account covers both phones): done, with the iOS app and its rewarded
   ad unit (10 December 2026). Still to do in AdMob before launch, in "Privacy & messaging": create and publish the
   consent message for the EEA, the UK and Switzerland (the European regulations message), so the consent screen has
   something to show. Then `app-ads.txt` (step 5, item 3).
6. **An LLC isn't needed now.** If the game takes off, Matt can form one (Pennsylvania: $125, then $7 a
   year) and convert the Apple account to an organization, keeping the app.
7. **For Android:** a Google Play developer account ($25 once) and 12 testers for the closed test (see
   "Android" below). Start both well before the Android launch.

## Step 1: feel like a phone app (no Capacitor yet)

1. **Rename the game** (done, now Pipsqueak). Do it in every place players see: the top bar, the page
   title, the how-to-play cards, the win and finale text, the README's description, the tester link's thank-you
   screen.
2. **The level screen fits a phone without scrolling.** That's the header, tip, board, animal tray and the
   Hint, Reset and Go buttons. Check at 390×664 (Matt's iPhone browser) and 360×640. Shrink the board
   rather than the text, as with the page limits elsewhere.
3. **The floor-map pop-up shows its bottom buttons** ("Royal floor", "Upstairs") without clipping, and the
   "coming soon" label shows both words.
4. **App feel:**
   - no pinch or double-tap zoom;
   - no page bounce or text selection while playing;
   - the notch and home bar respected (safe areas);
   - "Reset progress (testing)" shown only in developer mode.
5. **Hints and cheese** (from the decisions above):
   - `HINT_PRICE` becomes 3 and 3, and new players start with 0 cheese.
   - Flame levels pay 1 cheese like any other level: drop the extra cheese, and the "Solve it without hints
     for 2 cheese" part of the flame tip. The flame still marks the level as extra hard.
   - Add a line to the how-to-play cards: "Stuck? Spend cheese on a hint. You earn cheese by solving
     levels without hints."
   - Keep any price wording in cards and tips correct.
   - In the hint code, leave one clear place where "Watch an ad for this hint" will go when the player
     can't afford a hint. For now it shows the "not enough cheese" message.
6. **A screenshot check** in `tools/screens` that fails if the level screen needs scrolling at 360×640.

Check: before and after screenshots at both sizes (level screen, floor map, a card); `mvn -B verify`;
`node tools/screens/names.js`.

## Step 2: wrap it with Capacitor

1. **An iOS app with Capacitor** around the built site (`web/target/site`). All levels, art and sounds are
   bundled inside the app, and nothing is loaded from the website, so it works offline. Apple rejects
   apps that feel like a repackaged website (guideline 4.2). **The bundle ID is `com.pipsqueak.puzzle`** (Matt,
   9 December 2026: Pipsqueak is staying, and no personal name in it). It replaces the earlier plan of a neutral ID;
   it can never change, so a later rename would keep it.
   - **Minimum iOS version: 16 or later.** The floor-map tiles use CSS container queries (Safari 16+) to fit their
     icon, name and count; on older iOS the short tiles would cut off again.
   - The fonts (Fredoka and Almendra) are bundled in the site's `fonts/` folder, so nothing loads from Google.
   - A build flag keeps developer mode in test builds and strips it from release builds, and the iOS project has
     its privacy manifest ("Privacy checklist" below, items 1 and 2).
2. **Saved progress moves to native storage** (Capacitor Preferences): solved levels, hints and cheese.
   Browser storage can be wiped by iOS, and players will pay for cheese. On first launch, copy anything
   already in browser storage across.
3. **App icon and launch screen:** show Matt a few icon ideas first.
4. **Cloud builds:**
   - A GitHub Actions workflow on a macOS runner (or Codemagic) builds and signs the app, then uploads it
     to TestFlight.
   - Signing uses an App Store Connect API key kept in GitHub secrets. Never put keys in the repo.
   - Write down the one-time setup Matt has to do (Apple Developer account, App Store Connect app record,
     API key) in `docs/APP_STORE.md`, step by step.
5. **The website version keeps working as it is.**
6. **Check the board's squares on a real phone.** In a phone's browser at 360×640 a 10×10 board's squares are
   about 28px, under Apple's 44pt guide for tap targets. In the app there's no browser bar, so the board gets
   more height (about 700-800px on most phones). If placing animals still feels fiddly, give each square a
   slightly larger tap area (from the review of step 1).

Check: the app runs offline on Matt's iPhone through TestFlight, progress survives closing the app and
restarting the phone, and the web version is unchanged.

**Built** (Matt, 9 December 2026):
- `app/`: a Capacitor 8 project (Capacitor 9's tools need Node 24; the build uses Node 22) with the iOS app in
  `app/ios`, using Swift Package Manager (no CocoaPods). It takes the built site from `web/target/site`. **iPhone only**
  for 1.0, portrait only, iOS 16 or later. Display name "Pipsqueak".
- Saved progress: `js/native.js` loads the phone's storage (Capacitor Preferences) into the game's storage before the
  game starts, and sends every change back. The game's code is unchanged. On the first launch it keeps anything the
  web view had saved. On the website it does nothing.
- Developer mode: everything that belongs to it is between dev markers in `js/game.js`, `css/game.css` and
  `index.html`. `tools/app/strip-dev.js` cuts it out of a copy of the built site for release builds, and fails if any
  trace is left; CI runs it on every build of the site, so a change that breaks it shows at once.
- `PrivacyInfo.xcprivacy`: no tracking, nothing collected, UserDefaults with reason CA92.1.
- The icon is "Peek" (Matt, 9 December 2026, replacing "D Board"): Pip peeking out of the hole on plain cream, with the
  game's castle faded on a hill behind in soft colours (no checkered board, no outline).
  The launch screen is Pip on the game's brown page. Both are drawn by `tools/app/icons.js` from the game's own Pip.
- `.github/workflows/ios.yml` ("iPhone app", run by hand) builds a **test** or **release** build, signs it with Matt's
  own certificate (manual signing, below) and uploads it to TestFlight. The build number is the run number; the run's summary says which kind it is.

### Step 2: the one-time setup (Matt)

Do these once, in order. Never paste a key into a chat, an issue or the repository: it only goes into GitHub's
secrets, by the script in step 8.
1. **Register the bundle ID:** developer.apple.com → Account → Certificates, Identifiers & Profiles → Identifiers →
   the + button → App IDs → App. Description "Pipsqueak", Bundle ID "Explicit": `com.pipsqueak.puzzle`. Leave the
   capabilities as they are (Game Center is added in step 3). Continue, then Register.
2. **Create the app:** App Store Connect → Apps → the + button → New App. Platform iOS, name "Pipsqueak: Puzzle
   Game", primary language English (U.S.), the bundle ID from step 1, SKU `pipsqueak1` (any label of your own), user
   access Full Access.
3. **Your Team ID:** developer.apple.com → Account → Membership details: the 10-character Team ID.
4. **An API key, only for uploading:** App Store Connect → Users and Access → Integrations → App Store Connect API →
   Team Keys → the + button. Name it "GitHub builds", access **App Manager**. Note the **Key ID** and the **Issuer ID**
   shown above the list, then **Download API Key** (a `.p8` file; Apple lets you download it only once). Move it into
   `%USERPROFILE%\pipsqueak-signing` (a folder outside OneDrive).

**Signing is manual** (Matt, 9 December 2026). Automatic "cloud" signing needs an Admin API key, which could do almost
anything in App Store Connect (people, roles, the app) if it ever leaked. Instead Matt makes the App Store signing
certificate and profile himself, and the API key stays App Manager. If those leaked, someone could sign or upload a
build, which shows in App Store Connect, and both can be revoked; the account itself is safe. The secrets are kept in
a GitHub environment that only main may use and that waits for Matt's approval before each build. The cost: the
certificate and profile expire after a year and must be made again (steps 5-8, about 15 minutes).

5. **The signing request**, in PowerShell in the repository's folder:
   `powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 request`. It makes a private key and
   `pipsqueak.csr` in `%USERPROFILE%\pipsqueak-signing`.
6. **The certificate:** developer.apple.com → Certificates, Identifiers & Profiles → Certificates → the + button →
   **Apple Distribution** → Continue → choose `pipsqueak.csr` → Continue → **Download** (`distribution.cer`), into the
   same folder.
7. **The profile:** Profiles → the + button → Distribution: **App Store Connect** → Continue → App ID
   `com.pipsqueak.puzzle` → the certificate from step 6 → name it exactly **`Pipsqueak App Store`** (the Xcode project
   uses that name) → Generate → Download, into the same folder.
8. **GitHub:** `powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 environment` makes the "app-store"
   environment (only main may use it; each run waits for your approval). Then
   `powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 secrets CER PROFILE P8` with the three files' paths
   puts seven secrets into it: it turns the certificate into a password-protected `.p12` with a random password nobody
   sees, asks for the Team ID, the Key ID and the Issuer ID, and removes any old repository-wide secrets. Keep the
   folder somewhere safe (a USB stick or a password manager), never in OneDrive or the repository.
9. **The first build:** the Actions tab → "iPhone app" → Run workflow, on main, kind "test", then **Review
   deployments → Approve** when it asks. After it's green and Apple has processed it (10-30 minutes), it's in App Store
   Connect → the app → TestFlight. Add yourself as an internal tester there and install the TestFlight app on your
   iPhone.

**Every year** (the run's log says when the profile expires): steps 5-8 again, after moving the old folder away.
**The current certificate and profile expire on 9 December 2027.** Renew them by late November 2027.

Then check the list above on the phone: it works in airplane mode, progress survives closing the app and restarting
the phone, and the board's squares are easy enough to tap (item 6).

## Step 3: native touches

1. **Game Center achievements:** for example clearing each floor, the first flame level, the first boss,
   and reaching the top. Show Matt the list first. A leaderboard is optional.
2. **Haptics:** a light tap when placing an animal, a snap when a trap springs, a happy buzz when the mouse
   escapes. Respect the phone's settings.
3. **Simple, privacy-friendly level stats** (for example TelemetryDeck): which level players stop on and
   where they use hints, with no personal data. This is how too-hard levels get found after launch.

**Decided** (Matt, 9 December 2026):
- **19 achievements** (the list and badges in `app/achievements/README.md`): each floor cleared (9), the first boss,
  every boss, a boss with no hints, the first flame level, ten flame levels, the first daily, and daily streaks of 7,
  30, 100 and 365 days. **460 of Apple's 1000 points** (Matt halved them, so later achievements, such as for new
  levels, have room: a live achievement's points can never change, and archiving one doesn't free them). **No
  leaderboard.**
- **Achievements only, nothing else goes to Game Center:** progress, cheese and streaks don't go there. (At first there
  was no iCloud sync for 1.0 either; Matt changed that on 14 December 2026: see "Progress in iCloud" below.)
- Each achievement is **worked out from saved progress**, never counted as it happens, so one added in a later update
  also goes to players who already earned it. For that the game now also saves the **best streak ever**
  (`cm_streak_best`), not just the current one, and the **best solving streak ever** (`cm_solve_best`), which the streak
  achievements use (step 4, "Streaks").
- **Game Center's sign-in waits for the castle gate** (level 100 solved): nothing is sent before, so it never interrupts
  the Outside. Anything earned there (an Outside flame level) arrives at the gate.
- **Haptics follow the phone's own setting** (System Haptics), with no switch in the game.
- **Level stats: TelemetryDeck** (free up to 100,000 signals a month).

**Built:**
- `js/native.js` has `Native.haptic`, `Native.achievements` and `Native.signal`; on the website they do nothing.
- **Haptics** (Capacitor's Haptics plugin): a light tap when an animal is placed, a firmer one when a mousetrap springs
  (not during a replay), and a success buzz when Pip reaches the hole (castle levels and the daily).
- **Achievements:** `ACHIEVEMENTS` in `js/game.js`. After each win and at launch, the game sends the whole list earned
  so far; the app's own plugin (`app/plugins/pipsqueak-native`) signs in to Game Center the first time and unlocks only
  the ones Game Center doesn't have yet (one that fails to send, offline say, is tried again next time). The badges and
  the App Store Connect table are made by `tools/app/achievements.js` (it checks the IDs match the game's). The app has
  the Game Center entitlement (`App.entitlements`).
- **Level stats** (the same plugin, with TelemetryDeck's Swift SDK): three signals, each with no player details:
  `Level.solved` (level, Go presses since it was opened, hint steps used; first solves only), `Level.hint` (level, and
  whether it was the patch, the square or a confirm) and `Daily.solved` (daily number, runs). Where players stop is the
  last level each one solved. TelemetryDeck also sends its own session signal and an anonymous, hashed install ID (so
  players can be counted, never identified). Test builds send in TelemetryDeck's **test mode**, kept apart from real
  players (developer mode sets it, and release builds strip developer mode). The app ID comes from the variable
  `STATS_APP_ID` at build time; without it no stats are sent. The privacy manifest declares the stats (product
  interaction, analytics, not linked, no tracking).
- About the budget: roughly 1-2 signals per level played, so the free 100,000 a month covers a few hundred active
  players. Past it TelemetryDeck stops showing new data until the next month (nothing is charged).

### Step 3: the one-time setup (Matt)

1. **Game Center on the bundle ID:** developer.apple.com → Certificates, Identifiers & Profiles → Identifiers →
   `com.pipsqueak.puzzle` → tick **Game Center** if it isn't already → Save.
2. **The profile again** (it must include Game Center, or the build fails at signing): Profiles → **Pipsqueak App Store**
   → Edit → Save (keep the name) → Download, into `%USERPROFILE%\pipsqueak-signing`. Then
   `powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 profile PATH-TO.mobileprovision` replaces just that
   secret. The certificate and its expiry (9 December 2027) don't change.
3. **The achievements in App Store Connect**, by the **"Game Center achievements"** workflow (after this is merged:
   it runs only on main). Actions → Game Center achievements → Run workflow, mode **check** first: it changes nothing
   and lists what it would do. Then again with **create**: it sets up Game Center for the app and makes all 19, each
   with its English (U.S.) text and badge, from `app/achievements/` (`tools/app/game-center.js`, with the App Manager
   key). Safe to run again: it skips what's there and never changes or deletes an achievement. Then, on the app's
   version page (1.0), turn on **Game Center** and add the achievements. If Apple refuses the key, the run stops with
   Apple's message, and the achievements go in by hand instead: the app → Game Center → Achievements → +, once per row
   of `app/achievements/README.md` (the **Achievement ID exactly as written**, it can never change; Hidden No;
   Achievable more than once No; English (U.S.) with the two descriptions and the badge).
   New achievements can be tried in TestFlight before they're live (Game Center's sandbox).
4. **TelemetryDeck:** sign up at telemetrydeck.com (free), create an app called "Pipsqueak" and copy its **App ID** (a
   long code like `A1B2C3D4-...`). In GitHub: the repository → Settings → Environments → **app-store** → Environment
   variables → Add variable: name `STATS_APP_ID`, value the App ID. (It isn't a secret: it ships inside the app.)
5. **A test build** ("iPhone app", kind test) and check on the phone: a light tap when placing an animal, a buzz on a
   win, the Game Center sign-in once you've solved level 100 (developer mode can jump there), the achievements earned so
   far in the Game Center page (Settings → Game Center, or the banner), and test signals in TelemetryDeck (switch the
   dashboard to Test Mode).

### Progress in iCloud (Matt, 14 December 2026)

Progress comes back after deleting and reinstalling the app, or on a new iPhone with the same Apple ID: it's kept in
the player's own iCloud too (iCloud key-value storage, `NSUbiquitousKeyValueStore`), which we never see.

**Built:**
- The app's own plugin reads and writes the saved values as text (`cloudRead`, `cloudWrite`) and sends a `cloudChange`
  event when another phone changes them. `js/native.js` (`Cloud`) decides what to keep; its comment lists the keys.
- **What goes to iCloud:** solved levels, the hints taken on each level, cheese, held items (`cm_held`), the purchase
  ledger (`cm_txns`), the Daily pass (`cm_pass`), the daily log, the streak and best streak, the solving streak and its best, the level you're on, level
  101's gift, the opening cards seen, and the rooms cleared and seen on the map. Not the one-phone settings (sound,
  developer mode, where the map's walker stands).
- **At launch:** a phone with no progress takes iCloud's. If both have progress they're merged: solved levels, the
  ledger and the rooms are the union; hints taken on either phone stay taken; the pass, the gift and the opening cards
  if either has them; the higher best streak, best solving streak and level; and cheese, held items, the daily log and both streaks from
  whichever copy was saved last (`cm_saved_at`, the time any of them last changed), so cheese can't double up across
  two phones. A new install's starting cheese doesn't count as a save, so it never wins over a copy that was played.
- **While the game runs:** the same merge when another phone changes iCloud
  (`NSUbiquitousKeyValueStoreDidChangeExternallyNotification`), and the game takes the result in at once (the level
  on screen stays). A new phone that hears from iCloud only after it opened (the first download can take a moment)
  starts again with the player's progress.
- **Size:** a full save after level 1100, with a hint taken on every level and a year of dailies, is 16 keys and
  213 KB (`web/test/check-cloud.js` measures it, and checks the merge). A year of dailies adds about 55 KB. iCloud's
  limits are 1 MB and 1,024 keys.
- **Without iCloud** (not signed in, or iCloud turned off for the app): everything works as before, on the phone only,
  with no message.
- **Two phones at once:** if both change cheese before either hears from the other, the later save wins. Purchases
  are never given twice (the ledger is merged), but cheese spent or bought on the earlier phone in that moment can be
  lost. Rare, and accepted.
- The website is unchanged (it has no iCloud). The app needs the iCloud entitlement (`App.entitlements`,
  `com.apple.developer.ubiquity-kvstore-identifier`).

**Matt's setup** (done on 14 December 2026; the steps for next time, after a new bundle ID or a lost profile):
1. developer.apple.com → Certificates, Identifiers & Profiles → Identifiers → `com.pipsqueak.puzzle` → tick
   **iCloud** (key-value storage needs no container, so no CloudKit) → Save. Apple warns that profiles using it become
   invalid: that's expected.
2. Profiles → **Pipsqueak App Store** → Edit → Save (keep the name) → Download, into `%USERPROFILE%\pipsqueak-signing`.
3. `powershell -ExecutionPolicy Bypass -File tools\app\signing.ps1 profile PATH-TO.mobileprovision` replaces the
   `SIGNING_PROFILE` secret. The certificate and its expiry (9 December 2027) don't change.

Check on a test build: progress survives deleting and reinstalling the app, and a second iPhone with the same Apple
ID gets the same progress (and a level solved on one shows on the other within a minute or so).

## Step 4: the store (in-app purchases)

The products are in "How the game earns" above. Check and sweep, held items and the Daily pass need the game
changes first (their own pull requests, after the Capacitor step).

1. **StoreKit directly** (see "Decided" below) for the two cheese packs, the three kits and the Daily pass.
   - The cheese packs are consumables. The Daily pass is a non-consumable, so "Restore purchases" brings it back
     on a new phone.
   - A store can't change a product's price for one player, so each kit is two products: with the pass and
     without (the cheaper one). The shop shows the one that fits.
   - A pass that comes in a kit must restore like the pass alone (Apple requires it). So a kit with the pass is
     a non-consumable; restoring gives back the pass,
     never the kit's items again.
2. **A small shop:** opened from the cheese count and from the "not enough cheese" panel, as in "The cheese
   flow" below (Matt approved the mockups).
3. **Bought cheese and held items go straight into native storage,** and a purchase is never lost if the app
   closes mid-way.
4. **Store details:** the products in App Store Connect, with names and descriptions.

Check: buy each product in the sandbox (TestFlight), with the cheese and items added once and only once, and
restore the pass on a second device. Also: a cancelled purchase, an Ask to Buy purchase left pending, and a
purchase confirmed while the app was closed.

**Decided** (Matt, 10 December 2026):
- **StoreKit directly**, in the app's own plugin (like Game Center): no RevenueCat, no account, no third party in
  the privacy policy.
- **One pull request** for all of step 4 (Check, Sweep and held items included).
- **Layout B** for the help: Hint, Check and Sweep beside Go, each with a small drawing, its name and, under it, the
  price, "free", a held count ("x3") or "ad"; Reset is a small round-arrow button at the tray's right. On short screens
  the drawings drop. After a sweep the swept squares fade out and the squares still in play glow gold ("L").

**Built:**
- **Check** (1 cheese or a held check): "Check: 2 of the 3 animals you placed are on the right square." It needs an
  animal placed, and after a check it waits ("checked") until an animal moves. **Sweep** (3 cheese or a held sweep, once per level): about half of the empty squares no animal goes
  on fade out and the rest glow gold ("L", Matt, 10 December 2026) (never a wall, trap, turn tile, trapdoor or a square of the solution; the same half every time),
  animals can't go there, and any already there go back to the tray. Both count as help, so the level earns no
  cheese, and both are kept with the level's hints (`hintBook`: k, the checks used, and s, swept). In the Outside
  (1-100) only Hint (free) and Go show; Check and Sweep arrive with the cheese at the castle gate. The daily shows only
  Go (Reset is in the tray).
- **Held items** (`cm_held`): hints, checks, sweeps and streak savers. A held item is always used before cheese.
- **"Need more cheese"** when the player can't pay (never in the Outside): the strip ("1 of 3 for a sweep"), "Need 3
  cheese. You have 1.", "Watch an ad: free" (greyed, "Coming soon", until step 5), "Get cheese" and "Not now". After a
  purchase that covers it, the shop closes and the help they tapped is given.
- **The shop** ("Cheese shop"): opened by the market stall left of the cheese count (on every level, from level 1:
  Matt, 14 December 2026, so a player who reinstalled can reach "Restore purchases"), the cheese count itself (from
  101), home's shop button and "Get cheese". Before 101 it starts with a note: "Help is free in the first 100 levels.
  Cheese pays for help in the castle, from level 101." "You have", the two cheese packs, the three kits (with the pass, or the
  cheaper ones once the pass is owned; "Best value" on the Explorer Kit), the Daily pass, a streak saver for 10 cheese,
  "Restore purchases" and "Close". Prices come from the store. On the website it says purchases work in the app.
- **The Daily pass:** unlimited daily runs ("unlimited runs (Daily pass)" in the tip; the out-of-runs panel offers it
  with its price, and buying it there carries on the run) and every past puzzle in the archive.
- **Streak savers:** "Keep your streak?" uses one if held ("Use a streak saver · You have 1"), or opens the shop.
- **Purchases** (`js/native.js`, `Native.store`; StoreKit 2 in `app/plugins/pipsqueak-native`): a purchase is given
  only once the store confirms it, saved (cheese, held items, the pass and the transaction's ID in `cm_txns`, so no
  transaction is ever given twice), and only then finished. Ones that arrive on their own (Ask to Buy approved later,
  one confirmed while the game was closed, one not finished last time) are given the same way at the next launch. At
  launch the Daily pass comes back if it's owned. "Restore purchases" syncs with the App Store and brings back the pass
  (a kit with the pass gives back only the pass, never its items again). Pending, failed and cancelled purchases and
  being offline get the plain panels below. A failed one says "Still checking": Apple can finish a purchase after the
  sheet gives up (the player went to a password manager), so the game looks again then and whenever it comes back.
- **Developer mode** on the website has a pretend store, so the shop can be tried on a preview (release builds strip
  it).
- **The products in App Store Connect**: the "In-app purchases" workflow (`tools/app/products.js`) creates the nine
  products with their names, descriptions, US prices, availability (not the EU) and a review screenshot of the shop
  (`app/products/review-shop.png`).

### Step 4: Matt's setup

1. **The Paid Applications agreement, bank and tax** (App Store Connect → Business), as yourself. Purchases, even
   TestFlight's sandbox ones, only work once the agreement is active.
2. **The products:** Actions → **In-app purchases** → Run workflow, **check** first, then **create** (each run waits
   for your approval, like the builds).
3. **The app's availability:** App Store Connect → the app → Pricing and Availability: every country but the EU's 27.
4. **A test build** ("iPhone app", kind test). On TestFlight purchases are free sandbox ones: buy each product, close the
   app half way through one, cancel one, and restore the pass after deleting and reinstalling the app.

### Offer codes: the Daily pass for free (Matt, 14 December 2026)

Matt gives the Daily pass away free with **Apple's offer codes**. Apple's rules don't allow a code system of our own
for unlocking things, so the codes are made in App Store Connect and redeemed through Apple.

**Built:**
- The shop has a **"Redeem a code"** link beside "Restore purchases" (and "Ad privacy choices" when it shows), in the
  app only. It opens Apple's redeem sheet (`AppStore.presentOfferCodeRedeemSheet(in:)`, on the game's own window,
  iOS 16.3 or later; on an older iOS the game says to redeem it in the App Store instead).
- A redeemed code arrives as an ordinary transaction (`Transaction.updates`, which the plugin already sends to the
  game), so `grant()` gives the pass exactly once: the transaction's ID goes into the purchase ledger (`cm_txns`)
  before it's finished. After the sheet closes the game looks for it (`recheck`) and gives it a few seconds; if the
  pass came, a "Daily pass" card says so. As a non-consumable it's in the App Store's own list of what the player
  owns, so it comes back at launch and with "Restore purchases" like a bought pass. A code redeemed in the App Store
  app arrives the same way, at the next launch or while the game is open.
- With three links the shop shows two on one row and the third under them, centred (checked at 360x640 and 390x844).
- Developer mode on the website: the pretend store's "Redeem a code" gives the pass after a moment, so the flow can be
  tried on a preview.

**Making a free offer** (App Store Connect):
1. Apps → Pipsqueak → **In-App Purchases** → **Daily pass** (`pipsqueak.dailypass`) → **Offer Codes** → **Create
   Offer**.
2. A reference name of your own (say "Daily pass free, testers"), the countries (every one the app sells in), and the
   price **free**.
3. Then the codes, either:
   - **one-time codes:** a number of unique codes (each works once), downloaded as a file to hand out one per person,
     with an expiry date; or
   - **a custom code:** one code of your own (say `PIPPASS`) that many people can use, with a **redemption limit**
     and an expiry date.
4. A code can be shared as the code itself, to type into "Redeem a code" (or the App Store: your picture at the top
   right, then **Redeem Gift Card or Code**), or as Apple's redemption link for it.

**Limits:**
- Real codes work only once the app is **Ready for Sale** on the App Store. Before that, test with codes in the
  sandbox (a TestFlight build, signed in with a sandbox account); check App Store Connect's current wording when
  making them.
- Apple counts the redemptions in App Store Connect. A redeemed free pass earns nothing and costs nothing.
- **Launch-day check:** redeem one real code before giving any out. Some developers report "This promotional offer is
  not available" for codes on non-consumables; if that happens, it needs Apple's developer support, not a change here.

### The cheese flow (Matt approved the mockups and decided the details, 9 December 2026)

How a player meets the shop and the ads. Small panels over the level, in the game's paper-card style; the level
stays where it was. Every wording below is from the mockups and can be tuned with testers.

1. **Running out.** When a player can't afford help and holds no kit item of that kind (a held item is always used
   first), the button says so before it's tapped: Hint shows **"Hint · ad"** with a small play icon instead of "Hint ·
   3", and stays tappable; the same for Check and Sweep. With a held item it shows the count ("Hint x3") as planned.
   Tapping it opens a small panel, not a full screen: the title "Need more cheese", a navy strip with the
   cheese icon and "1 of 3 for a hint", the line "Need 3 cheese. You have 1.", then three buttons:
   - **"Watch an ad: free"** (gold, the main button);
   - **"Get cheese"** (opens the shop);
   - **"Not now"** (plain text, closes the panel).

   It never shows in the Outside (1-100), where hints are free.
2. **The help happens straight away.** After the ad, or after a purchase that covers it, the panel (or the shop)
   closes and the hint, check or sweep the player tapped is given on the same level: no extra tap. A short line
   says so ("Thanks for watching! Here is your hint."). The ad never gives cheese, so the count stays the same.
   **Nothing is ever free when an ad doesn't play**, so going offline can't be used for free help:
   - Offline: a panel titled "You're offline", "Ads and the shop need an internet connection.", with one "OK".
     No "Get cheese": buying needs the internet too, so it would only fail.
   - Online but no ad available: a panel titled "Just a moment", "There's no ad to show right now. Try again in a
     moment.", with "Try again", "Get cheese" and "Not now".
3. **The shop ("Cheese shop").** Opened by tapping the market icon or the cheese count in the header, or "Get
   cheese", and nothing else.
   - **The market icon:** a small drawn market stall (a red and white striped awning over a counter with a wedge of
     cheese) in a paper pill, just left of the cheese count on the level's title row. Since 14 December 2026 (Matt) it
     shows on every level, alone at the right of the title row before 101, where there's no cheese count yet. `tools/screens/names.js` with the icon in the header: every level name still fits at 360px and
     390px, with a 4-digit cheese count and the crown or flame.
   - At the top, "You have": cheese, hints, checks, sweeps, and "Daily pass" once owned.
   - **Cheese:** 15 cheese "About 5 hints' worth", 40 cheese "About 13 hints' worth" (a hint step is 3 cheese).
   - **Kits** ("kept until you use them"): Puzzle, Explorer and Big Bundle, each listing what's in it in game
     terms (for example "15 hints, 15 checks, 5 sweeps, 30 cheese + the Daily pass"). The shop shows each kit's
     with-pass product, or once the player owns the pass, its cheaper without-pass product with no pass line.
   - **"Best value"** (a small red tag and outline) on the Explorer Kit: the most per dollar, about 35 cheese'
     worth per dollar against 33 for the Big Bundle and 28 for the Puzzle Kit (counting a hint or sweep as 3
     cheese and a check as 1, the pass left out). Recheck if prices change.
   - **Daily puzzle:** the Daily pass alone, "Unlimited daily runs and every past puzzle, forever". The row goes once
     the pass is owned.
   - **"Restore purchases" and "Close"** stay at the bottom. On short screens (360x640) the list scrolls inside the
     panel, and the title, "You have" and the buttons stay put.
   - Prices come from the store, in the player's own currency, never written into the game.
4. **The daily puzzle, out of runs** (the daily has no Hint, Check or Sweep, so this is its only help): the same kind of panel, "Out of runs", with "3 of 3 runs used today", then
   **"Watch an ad for another run"** (main), **"Daily pass: unlimited runs, forever"** with its price, and "Not now".
   The ad gives one run.
5. **The shop never opens on its own:** never on the win screen, never at launch, no reminders, no badges asking
   for attention. It only opens when the player taps the market icon, the cheese count or "Get cheese".
6. **Failed and pending purchases** get a plain panel with one "OK":
   - Pending (for example a parent approving with Ask to Buy): "Waiting for approval. Someone needs to OK this
     purchase. Your cheese arrives as soon as they do, even if you close the game."
   - Failed or cancelled: "That didn't go through. The purchase didn't finish, so nothing was charged. You can
     try again any time."
   - **Nothing is ever charged without being given:** a purchase is added only once the store confirms it, it is
     saved before the panel closes, and one confirmed while the game was closed is added the next time it opens.

### Home screen and the daily puzzle (planned, Matt, 9 December 2026)

Mockups at 360x640 and 390x844 were shown to Matt. The game gets a home screen, and the daily puzzle is played from it.

**Built so far** (the first slice, Matt, 9 December 2026): the home screen with Pip and the title, Continue, the
daily card greyed with a lock ("Opens at the castle gate" before level 101, "Coming soon" after, until the daily is
built), Castle map, the sound button with a shop button beside it (for now a "coming soon" card), and all of
"Getting around" below. Then the dailies' first four weeks (`data/dailies.json`), and playing them (the card, the
daily screen, the result card, streaks; the ad for another run and streak savers show greyed as coming soon until the
store and ads). **Daily #1 is Monday 28 December 2026**, launch day (`DAILY_ONE` in `js/game.js`; Matt, 14 December
2026; it was a placeholder, 7 December, before). Before that date the card says "Daily puzzle · Starts on Monday 28
December" with that day's calendar page, greyed: no number, streak, archive or streak saver. Progress saved against the
placeholder date starts the daily log again, and the streak keeps its length, carrying on into launch day (`anchorDaily`).
After the last daily the app has, the card says "New puzzles are on the way" (greyed, with a lock), nothing is offered
to play, and the streak waits: it isn't at risk until there's a puzzle the player missed. Then the archive
(the card's "Archive" row and the panel; an archive puzzle gets 3 runs of its own, Matt, 9 December 2026). Not built
yet: the shop and the Daily pass.

**The home screen,** top to bottom (a simple stack of cards and buttons, so more can slot in later):
1. **Pip and the title:** "Pipsqueak" over the night castle from the story cards, with a new full-body drawing of
   Pip standing beside it, looking up at the castle (Matt OK'd the mockup's drawing, 9 December 2026; on a
   360x640 screen it may need to be a little bigger). This card grows to fill spare height on tall phones, and the
   whole stack sits in the middle of the screen, with no empty band at the bottom.
2. **Continue,** the biggest button (green): "Continue" and, under it, "Level 102, Pantry Ledger". Once the level
   you're on is solved (say you go home from the win card), it offers the next level instead, as "Next level"
   does (Matt, 9 December 2026).
3. **The daily card:** "Daily #45" with a small streak chip (Pip's paw prints and 12), "Next puzzle in 6h 12m", and a red
   "Play", or "Solved" with a tick once done. Under a dashed line, an **"Archive"** row: the last 3 days as chips
   (#44, #43, #42, a tick on solved ones) and a locked "More" (with the Daily pass: "All"). Tapping it opens the
   archive. Before level 101 the card is greyed with a lock: "Daily puzzle · Opens at the castle gate", not playable.
4. **Castle map** (gold): opens the existing floor and room map.
5. **The shop:** a bigger button with the market stall, "Cheese shop · 12 cheese", once the store is built. For now
   it's the stall button beside sound (below).
6. **A row of small icons** at the bottom: sound and the shop (the market stall; Matt, 9 December 2026), with room
   for settings, achievements and more later. The shop button opens the shop from level 1 (Matt, 14 December 2026;
   it used to be greyed before 101, "The cheese shop opens at the castle gate").

**Getting around:**
- The map opened from home goes back to home when it's closed without picking a level (Close or a tap outside);
  picking a level plays it.
- **A Home button** (a house and "Home") at the top right of a level's header goes home, and so does tapping
  "Pipsqueak" (Matt, 9 December 2026). It replaced the Level button: players rarely need the map mid-level, and home
  has Castle map. The level's number moved to the title row, before the name ("102 · Pantry Ledger"), since players
  and testers go by the number. The win card's buttons ("Next level", "All levels") are unchanged, and the tester
  link (`?demo`), which has no home screen, keeps the Level button for the map.
- **The map has a Home button too** (Matt, 9 December 2026): a small house at the left of the map's top row, on
  every view (a room, a floor and the whole castle), next to Castle and Back. Not on the tester link.
- The game always opens on home, even the very first time (Matt, 9 December 2026). A new player's Continue reads
  "Play" ("Level 1, Shoo!") and starts level 1 with the story cards.
- The demo (`?demo`) skips home and opens on the Meadow as now.

**Playing the daily:**
- Played from the home screen's card. The header's Home button goes home, as on any level, and the title row shows
  the daily's title (the weekday) instead of a level number.
- The tip box shows runs left: "Daily #45 · 2 of 3 runs left". No Hint button: just Reset and Go.
- A new puzzle at midnight, local time. A missed day can't be played for the streak; it stays playable in the archive
  (below).
- **After solving, a result card:** "Solved in 2 runs!", the streak ("12 days in a row"), the cheese earned, a
  **Share** button (copies "Pipsqueak Daily #45: solved in 2 runs, streak 12"), "Next puzzle in 6h 12m", and
  "Home". Reopening a solved daily shows this card.
- **Streaks** (Matt, 14 December 2026): the streak counts days played. Today counts as soon as one run of today's
  puzzle ends, solved or not; only a day with no run at all breaks it, unless a streak saver is used. For example:
  solved on days 1-5, one failed run on day 6, solved on day 7 is a 7-day streak. The first failed run of the day says
  "Your streak is safe for today."; out of runs, the panel says "Pip didn't make it out this time. Your streak is safe.
  Come back tomorrow!" (then the ad for another run). The card's streak chip, the result card, the shared result,
  the cheese bonus and the streak saver all follow this count. Before this, a failed day broke the streak too; a
  saved streak keeps its length.
- **The solving streak** (Matt, 14 December 2026): a second count, of days solved in a row, that the player never sees.
  Only the streak achievements (7, 30, 100, 365 days, "Solve the daily puzzle N days in a row") use it, through its best
  ever (`cm_solve_best`). A day played but not solved ends it, and so does a missed day; a streak saver keeps it, since
  it covers a missed day; archive puzzles don't count. Old saves start it from the streak, and its best from the best
  streak, since every streak day was a solved day before this change. "Daily Puzzler" (the first daily) is a best
  solving streak of 1 or more. After a missed day, opening the game shows "Keep your streak?":
  "Your 12-day streak is about to end. Use a streak saver?", with "Use a streak saver (you have 1)" or, with none,
  "Get a streak saver" (opens the shop), and "Let it end".
- **The streak's icon** is three of Pip's paw prints climbing, on the daily card, the result card and the
  streak-saver panel. Not the flame: the flame means an extra-hard level. The paws are red on cream and gold on
  navy (the saver panel's streak bar), so they stand out on both.
- **No phone notifications** for now: they need a permission prompt and more privacy work.

**The archive** (Matt, 9 December 2026):
- Every past daily since launch, playable any time **with the Daily pass**. Free players can play the **last 3 days**.
- Archive puzzles don't count toward the streak or the shared result, and earn no cheese.
- **The archive panel** (Matt, 9 December 2026; kept simple): the cream "Daily archive" panel, like the shop,
  opened from the daily card's "Archive" row. It's a list, one month at a time. Top to bottom:
  - the title and a short note: "The last 3 days are free. The Daily pass opens every past puzzle. Archive puzzles
    don't count for your streak or earn cheese." (with the pass: "Your Daily pass opens every past puzzle. ...");
  - the month ("December 2026") with < and > to change month; no > on the current month, and no < on the launch
    month;
  - that month's dailies as a scrolling list, newest first (from yesterday back): the number, then the weekday with
    the date beside it ("#43  Monday 7 Dec"), and on the right "Solved" with a green tick, a red "Play", or a lock
    (greyed row: no Daily pass and older than 3 days). Days solved as that day's daily keep "Solved" without the
    pass;
  - without the pass, "Daily pass: every past puzzle $1.99" (it opens the shop), then "Close".
  It fits a 360x640 screen; only the list scrolls.

**The puzzles** (Matt, 9 December 2026): made by the level maker, four weeks (28) at a time, kept apart from the
castle (`data/dailies.json`) so the castle's levels never change. Each weekday is about as hard as part of the castle:
Monday the Cellars, Tuesday the First floor, Wednesday the Second floor, Thursday the Third and Fourth floors, Friday the
Royal floor and Tower stairs, Saturday the Towers and Sunday the flame levels. They can use any piece but never bring
one in. They're stored in weekday order from a Monday, so **Daily #1 is launch day, Monday 28 December 2026**.
Dailies ship inside the app, so new batches come with app updates; build them well ahead (no downloads from a server
for 1.0). **The 84 dailies in 1.0 last until Sunday 21 March 2027**: the next batch (85-112) must be built and out in an
app update before then. Allow about two weeks for it (each batch needs a new app build and App Review), so start by
late February 2027. If an update comes late, nobody's streak breaks on the days with no puzzle, but it's a bad look. How they're made: `docs/DEVELOPING.md`, "Daily puzzles".

**Decided** (Matt, 9 December 2026, taking the suggestions):
1. **Cheese for a daily:** 1 for solving it, however many runs it took, or 2 once the streak (today included) is 3
   days or more (Matt, 14 December 2026; it was 2 every time). The result card says "+1 cheese", or "+2 cheese,
   streak bonus". A day played but not solved gives no cheese but keeps the streak; archive puzzles give none.
2. **Streak savers:** bought in the shop for about 10 cheese (no new store product, and it gives a cheese pile a use).
3. **The daily's title row:** the weekday ("Wednesday's puzzle"), since difficulty follows the day.
4. **Pip on the home screen:** a new full-body drawing of Pip looking up at the castle. Matt OK'd the mockup's
   drawing, so it's the one to build.

## Step 5: rewarded ads (part of 1.0)

Ads ship in 1.0 with the store, not in a later update (Matt, 8 December 2026), so "help by ad is always there"
holds from the first version.

1. **AdMob rewarded ads,** non-personalized, wired into the place left in step 1. **Non-personalized from day one**
   (Matt, 10 December 2026): the game's cartoon animals put it near the line of the US children's privacy law (COPPA),
   so no ad tracking at all, with the ad network's child-directed or mixed-audience setting that only allows ads
   chosen by the game, not by the player. Check the level stats against it too. The ad buttons already in place
   ("Watch an ad: free", "Watch an ad for another run") are greyed as "Coming soon" until this step: "Watch an ad for this
   hint" (and for a check, and the daily's extra runs). The ad gives that one hint step, check or run. Nothing is
   free when no ad plays: offline or with no ad to show, the panels in "The cheese flow" (step 4) say so.
2. **Google's consent screen** for EU and UK players (AdMob's UMP SDK).
3. **An `app-ads.txt` file** on Matt's website.
4. **Update the privacy policy and Apple's privacy labels** for the ads (see "Privacy checklist" below).

**Built** (10 December 2026), decided with Matt:
- **Only ads rated for general audiences** (G), not marked child-directed (the game is 13+), always non-personalized
  (`npa=1`), so there's no tracking pop-up.
- **No limit on extra daily runs by ad:** each ad watched to the end gives one more run (Matt).
- **The ad gives one held item** of the kind that was tapped (a hint step, a check or a sweep), and the help is used
  at once. If it can't be used right then, it's kept, so a watched ad is never wasted.
- **Ads start once the castle opens** (level 100 solved), never in the Outside: Google's consent screen first, where
  the law asks for it (Google decides where), then the first ad loads ahead so it shows at once. If the consent
  screen was shown, the shop has an "Ad privacy choices" link to change the answer.
- **Test builds show Google's test ad**, never real ones (tapping your own real ads breaks AdMob's rules). The real
  ad unit is in `app/capacitor.config.json` and the AdMob app ID in `Info.plist`; neither is a secret.
- The code is in the app's own plugin (Google Mobile Ads and Google's consent SDK by Swift Package Manager), like the
  store, and `Native.ads` in `js/native.js`. On the website the ad buttons say ads work in the app; developer mode
  there gets a pretend ad.
- **`app-ads.txt`:** AdMob checks it at the root of the developer website given in the App Store listing, so it needs
  a site at a domain's root: a repository named `mattyhamps.github.io` (served at `https://mattyhamps.github.io/`)
  works, or a domain of Matt's. Its one line: `google.com, pub-5226045080469323, DIRECT, f08c47fec0942fa0`.

Check on a test build: "Watch an ad" for a hint, a check, a sweep and a daily run (Google's test ad, watched to the
end and closed early), offline, and the consent screen (Google's test settings can make the phone count as in the
UK).

## Step 6: launch 1.0

1. **App Store listing:**
   - screenshots: the six in `app/store-screenshots/` (6.9-inch, 1320x2868), remade by `tools/app/store-screenshots.js`;
   - a short description, keywords and an age rating;
   - a support URL and a privacy policy page (GitHub Pages is fine). The policy says what's collected:
     purchases, level stats and ads (see "Privacy checklist" below).
2. **App privacy labels** in App Store Connect to match, ads included. Go through the whole "Privacy checklist"
   below before submitting.
3. **The EU:** decide with Matt whether to sell there at launch. If so, Apple shows a contact address
   (a PO box is fine), phone and email on the EU store.
4. **Submit for review.**
5. **Before launch, from the checklist:** check that no secret was ever committed, make this repo private, and
   create the public showcase repo (README, GIFs, the write-ups, a few chosen code files such as the simulator and
   a test), with the built site published on its GitHub Pages so the play link stays free (Matt, 7 December 2026).
   The README says "All rights reserved".
6. **Launch day** (Matt, 13 December 2026: the web game stays free, with no ads and no purchases):
   - The "Download on the App Store" badge on mattyhamps.github.io (Apple's own badge artwork, from its marketing
     resources, linking to the app's store page).
   - Safari's Smart App Banner on the web game: `<meta name="apple-itunes-app" content="app-id=6845237964">` in the
     head of `index.html`.
   - The web game points to the App Store wherever the app would offer an ad or the shop (the shop, "Watch an ad",
     "Get cheese"), instead of saying "Purchases work in the Pipsqueak app."
   - Redeem one real Daily pass offer code on the live app before giving any out (step 4, "Offer codes").

## Privacy checklist (for the launch steps)

What the app collects, and what the stores and the policy say about it, have to match. Work through this list
in steps 2, 5 and 6, and again before submitting each store build. The labels and forms are filled in by hand in App
Store Connect and Play Console, so check them against the app each time an SDK is added or updated.

**What the app collects, and nothing else:**

| What | Data | Why |
| --- | --- | --- |
| AdMob (Google) | device information, IP address, ad interactions; non-personalized ads only | rewarded ads |
| The App Store (StoreKit) | purchases, handled by Apple | the store, restoring the Daily pass |
| Level stats (TelemetryDeck, step 3) | anonymous: which level, hints used, Go presses, where players stop, and a hashed install ID to count players; never anything that identifies a player | finding too-hard levels |
| Game Center (step 3) | handled by Apple, under Apple's policy | achievements |
| Auto Backup (Android) | the player's progress, cheese and held items, in their own Google account; we never see it | progress that comes back after a reinstall |
| iCloud (Apple) | the player's progress, cheese and held items, in their own iCloud account; we never see it | progress that comes back on a new iPhone |

Progress, cheese and held items are kept on the phone (Capacitor Preferences) and in the player's own iCloud, if they
use iCloud (Matt, 14 December 2026), which we never see. There are no accounts, no sign-in and no
email address asked for.

1. **The store builds leave developer mode out entirely,** not just the passphrase: the `#dev=` handler, the
   passphrase fingerprint, the "Test" buttons on the floor maps and "Reset progress (testing)". Developer mode opens
   every level and gives hints without cheese, so in a store build it would undo the store. The website keeps it.
   - **A build flag** chooses: test builds (TestFlight, Google's internal and closed tests) keep developer mode, still
     behind the passphrase, so Matt can jump to any level on his phone. Release builds (the App Store and Google Play)
     strip it when the app's copy of the site is built.
   - **A test build must never be promoted to release.** Both stores let a build that was tested go straight out:
     a TestFlight build is the one submitted to the App Store, and a Play test track's build can be promoted to
     production. So each release is its own build with the flag off, with its own build number, and it goes through
     TestFlight and Play's internal test once more before it's submitted or promoted. The cloud build workflows
     make the release build only from a release job, and that job fails if the built `game.js` has any trace of
     developer mode (a test, like the no-outside-websites one).
   - The 12 testers in Google's closed test get a test build too; without the passphrase it plays like the release.
2. **Apple privacy manifest (`PrivacyInfo.xcprivacy`)** in the iOS project:
   - Declare the required-reason APIs the app itself uses. Capacitor Preferences stores progress in `UserDefaults`:
     declare `NSPrivacyAccessedAPICategoryUserDefaults` with reason `CA92.1` (only this app reads it). Check
     Capacitor's current docs for any other API its core or plugins expect the app to declare (file timestamps,
     disk space, system boot time).
   - `NSPrivacyTracking` is false and `NSPrivacyTrackingDomains` is empty (non-personalized ads, no tracking).
   - Check that AdMob (Google Mobile Ads and UMP) and the stats SDK each ship their own manifest in the
     versions used. Xcode's "Generate Privacy Report" on the archive shows the combined result; keep it with the
     release notes.
3. **Apple's privacy labels and Google's Data safety form,** kept in step with the table above:
   - **AdMob:** fill in from Google's current "AdMob data disclosure" guides for each store (they list the data types:
     device or other IDs, coarse location from the IP address, advertising data, product interaction, diagnostics).
     Used for third-party advertising; not used for tracking (Apple) and not sold.
   - **Purchases:** made through Apple (StoreKit), with nothing sent anywhere else: check whether Apple's labels still
     ask for purchase history when the app itself keeps only what was bought on the phone.
   - **Level stats:** product interaction, for analytics, not linked to the player and not used for tracking.
   - **Game Center:** Apple's, nothing to declare for it.
   - Data is encrypted in transit (Google asks), and nothing else is collected. Progress stays on the device and in
     the player's own iCloud (Apple's, under the player's own account: not data we collect, so no label for it).
4. **Age: 13 or older in both stores** (the game is for 15-45), and no marketing to children (no Kids category, no
   "for kids" wording or art in the listing). Then the stricter children's rules (COPPA, Google's Families policy)
   don't apply.
   - Google: the target audience is the 13-15, 16-17 and 18+ groups only, and "Does your app appeal to children?" is No.
   - **Google can still decide the game appeals to children,** because of its cartoon look, whatever the target
     audience says. So the listing looks like a puzzle game for teens and adults: puzzle-focused wording (chain
     reactions, logic, 1,100 levels that get hard) and screenshots of harder levels (10x10 boards, turn tiles,
     traps), not the first easy ones or the story cards alone. If Google disagrees anyway, the Families policy
     applies: ad requests marked child-directed (`tagForChildDirectedTreatment`, and a G-rated ad content limit),
     only Families-certified ad providers (AdMob is one, with its certified settings), and the Families rules for
     the listing and the data safety form. Plan for that answer rather than arguing with it; the game works the
     same either way.
   - Apple has no target-age setting outside the Kids category: answer the age rating questions honestly (the
     rating may come out low, which is fine) and stay out of the Kids category.
   - Ads stay non-personalized (`npa=1` on every request), so there's no App Tracking Transparency prompt.
5. **Google's consent screen (UMP) for EU and UK players,** shown and answered before any ad is requested. Set the
   message up in AdMob's "Privacy & messaging". If AdMob also asks for a US state privacy message, add it there.
6. **A privacy policy page and a support page** on GitHub Pages:
   - The policy lists exactly the table above, says progress stays on the phone and in the player's own iCloud,
     names Google, the stats
     service and Apple with links to their policies, gives a contact address, and says the website's host (GitHub)
     sees visitors' IP addresses. The website itself has no ads, store or stats.
   - The support page: how to play, restoring purchases, and a contact address.
   - Both go on the public showcase repo's Pages (a private repo can't serve free Pages), at stable addresses, since
     both stores link to them.
   - **Show Matt the policy text before it's published.**
7. **Before making this repo private, check its history for secrets and personal data:** run a secret scanner (for
   example `gitleaks detect` over the whole history), and search for the developer passphrase, email addresses,
   real names and street addresses. This repo is public now, so anything found is already out: change the secret
   (a new passphrase, a revoked key) rather than relying on rewriting history. The showcase repo starts with fresh
   history, so nothing old moves with it.

## Android (after the iPhone)

The same game ships on Google Play from the same Capacitor project (`npx cap add android` next to `ios`).
Almost everything in steps 1–6 carries over; this section is what's different. Check Google's current rules
in Play Console when each part starts, since they change from time to time.

**Where it stands** (16 December 2026): step 1 is built, the Android app itself ("Android step 1" below). Still to come, one pull
request each: **prompt 2**, Google Play Billing and AdMob; **prompt 3**, Play Games achievements. Until then the app
has no store, ads or achievements and leaves their buttons out.

### Matt's to-dos for Android

1. **A Google Play developer account as an individual: $25, paid once** (Apple's is $99 a year). Google
   checks his ID and a phone number, and he needs an Android phone for the account's device check. His legal
   name shows as the developer. If the game sells cheese, Google may also show a contact address on the
   listing; as with the EU on Apple, check what Play Console asks for before launch.
2. **The closed test (new personal accounts):** before Google lets a new personal account publish to
   everyone, the app has to run a **closed test with at least 12 testers who stay opted in for at least 14
   days in a row**. Then Matt applies for production access in Play Console (it asks a few questions about
   the test), and Google takes a few days to answer. So:
   - Line up 12+ testers early (friends and family with Android phones, a Google Group or an email list).
   - Start the closed test as soon as the first Android build runs, ideally while the iPhone version is in
     TestFlight, so the 14 days are over by the time the iPhone launches.
   - Ask testers to actually play and leave feedback; Google looks at whether the test was real.
3. **An Android phone to test on** (borrowed is fine), or the Android emulator for a first look. Matt tests
   on his iPhone; a few real Android checks before launch are still worth it.
4. **Payments profile** in Play Console (tax and bank details) before anything can be sold.

### Android step 1: the app (built, 16 December 2026)

- **The project** is `app/android`, beside `app/ios`, from the same game. Application ID `com.pipsqueak.puzzle`, name
  "Pipsqueak", version 1.0, portrait only. It targets **API 36 (Android 16)**, which Google Play has asked of new apps
  since 31 August 2026, and runs on Android 7 and later. Tablets get the phone layout, upright (Android 17's own rules
  will end that once the app targets API 37, so look at it again then). The phone's font size setting doesn't change the
  game's text, as on the iPhone, because its screens are made to fit without scrolling.
- **The icon** is "Peek" in two layers: Pip in the hole in front, the cream and the faded castle behind. The castle is a
  little further in than on the iPhone so a round icon doesn't cut it. `node tools/app/icons.js --masks` also draws it
  under the round, squircle and square masks. The launch screen is Pip on the brown page, like the iPhone's.
- **Screen edges:** Capacitor tells the page the size of the bars and the camera cut-out, so `css/game.css` works
  unchanged. A phone with an old web view (before version 140) gives the game only the room between the bars instead. One from before 2022 can't lay out the game, so it says to update
  "Android System WebView" in Google Play (phones normally do that by themselves).
- **The app's own plugin** has haptics (the phone's own touch feedback, so its setting is followed), the level stats
  (TelemetryDeck's Android SDK 6.3, the same signals and App ID; version 7 needs newer build tools than Capacitor 8 has)
  and the back button. `js/native.js` looks for the store's, the ads' and the achievements' methods, which aren't there.
- **No store yet:** the shop shows what you have and the streak saver, and says cheese packs and the Daily pass are
  coming soon. "Watch an ad", "Get cheese", the Daily pass and Restore purchases are left out. A test build with
  developer mode on has the pretend store and ads, as the website does.
- **The back button** (Matt, 16 December 2026). It never gives anything up, and only home leaves the app:

  | What's showing | What Back shows next |
  | --- | --- |
  | A card, "Need more cheese", the shop, a message | What was behind it |
  | The daily archive | Home |
  | The castle map, from any view of it (one press: Matt) | Home, or the level just solved if it was opened from the win card |
  | Instant replay | The win card |
  | The win card, the daily's result card | Home |
  | Out of runs | Home; the day isn't ended, as "Not now" would |
  | Keep your streak? | Home; the streak isn't ended, and it asks again next time |
  | A chain running | Nothing, for those few seconds |
  | A level or the daily | Home |
  | Home | The phone's own home screen; the app stays in the background |

- **Progress backup:** Android's Auto Backup keeps a copy of one file, the progress, cheese and purchase records
  (`res/xml/backup_rules.xml`, and `backup_rules_old.xml` before Android 12), in the player's Google account, and puts it
  back when the app is installed again. Developer mode and the stats' random ID are never in that file. A phone makes
  its copy by itself about once a day, when it's charging on Wi-Fi and not in use, so the last day's progress can be missing.
- **Building:** the "Android app" workflow (`.github/workflows/android.yml`, on Linux), run by hand on main: `test` or
  `release`. The run has an APK (for a phone) and an AAB (for Google Play), both signed with Matt's upload key. The
  build number is the run number. Uploading to Play Console from the workflow comes once the account is verified.
- **Checked on every pull request that changes the app:** `tools/app/android-check.js` runs it in Android 14, 16 and 17
  emulators on GitHub, with the gesture bar and the 3-button bar: the screen edges, the back button, what's left out,
  and progress coming back after a reinstall. The run keeps the screenshots.

### Android: the upload key (Matt, once)

In PowerShell, in the repository's folder:

`powershell -ExecutionPolicy Bypass -File tools\app\android-signing.ps1`

It makes the key in `%USERPROFILE%\pipsqueak-signing` (`pipsqueak-upload.p12` and `pipsqueak-upload-password.txt`) and
puts both into GitHub's app-store environment. Then **copy those two files onto a USB stick or into a password manager**.

**Why it must never be lost:** the key is like your signature. Google Play only takes an update that carries it, which
is how it knows the update comes from you. Lose it and you can't send updates until Google swaps it for a new one: you
ask in Play Console, prove it's you, and it takes days. Players keep their game meanwhile, because what's on their
phones is signed with a second key that Google keeps safe (Play App Signing). Keep it private too: someone who has it
is one step closer to putting out an app in your name. The script never replaces a key that's already there.

### Android: trying the app yourself

**Use an Android phone, borrowed is fine.** Matt's PC has an ARM (Snapdragon) processor. Android Studio's emulator only runs on
Intel and AMD PCs, and Google's preview emulator for ARM crashed within a minute or two in every setup tried there (16 December 2026, versions 37.1.10 and 37.1.11).

1. GitHub, Actions, "Android app", Run workflow: branch main, kind `test`. Approve it when it waits for you.
2. When it's done, download the `...-apk` file under Artifacts and unzip it: inside is the `.apk`.
3. Get the `.apk` onto the phone (a USB cable, or Google Drive) and tap it there. Android asks once to allow
   installing from that app: allow it, install, and turn that setting off again afterwards.
4. To update, install the next one over it. If Android says it conflicts, it was signed with another key (a pull
   request's, or Google Play's): uninstall the old one first.

On a PC with an Intel or AMD processor, Android Studio's emulator does the job:

1. Install Android Studio from developer.android.com/studio, with the standard setup.
2. On its welcome screen: More Actions, Virtual Device Manager, the + button, Create Virtual Device. Pick a Pixel (say
   the Pixel 8), then an Android 16 (API 36) image with Google Play, download it, and Finish.
3. Press the play button beside the phone and wait for its home screen.
4. Drag the `.apk` from the folder onto the phone. It installs and shows up among the apps (swipe up).
5. For the other navigation bar: the phone's Settings, System, Navigation mode.

### Android: Play Console, once the account is verified (Matt)

1. Play Console, Create app: "Pipsqueak: Puzzle Game", English (United States), Game, Free.
2. Run the "Android app" workflow (kind `test`) and download the AAB.
3. Testing, Internal testing, Create new release: accept Play App Signing (Google makes and keeps the players' key) and
   upload the AAB. Add your own email as a tester and install the game from the link, to see that it works.
4. Fill in what "Set up your app" asks for: the privacy policy, ads, content rating, target audience (13 and up) and
   Data safety ("Privacy checklist" below). Level stats are in this build, so Data safety needs them from the start.
5. Testing, Closed testing: the same AAB, with the testers' list. **At least 12 testers must opt in and stay in for 14
   days in a row**, so invite 15 to 20. The 14 days can run while prompts 2 and 3 are built: new builds go to the
   same test.
6. After the 14 days: Dashboard, Apply for production. The public release must be a `release` build, never a test one.

### What changes in each step

- **Step 1 (iPhone's step 1):** nothing extra. The fit check already covers a small Android phone (360×640).
- **Step 2 (Capacitor):**
  - The same bundled site, Capacitor Preferences for saved progress (it uses Android's own storage), and the
    same first-launch copy from browser storage.
  - **The back button** (Matt, 9 December 2026): Android phones have a back gesture or button, and Google
    expects it to work. With Capacitor's App plugin (`backButton`): first close whatever is open (the map, a
    card, the win card or any panel), as its Close button would (so a map opened from home goes back home);
    with nothing open, Back on a level goes to the home screen; and Back on the home screen leaves the app
    (progress is always saved). Show Matt how it behaves before building more on it.
  - **Screen sizes:** Android phones come in many shapes, from small (360×640) to tall (about 360×800 and
    412×915) and foldables and tablets. Add the tall sizes to `tools/screens/fit.js`. On tablets the game
    keeps its 520px-wide column in the middle (it already does in a browser).
  - **Edge to edge:** new Android versions draw the app under the status bar and the gesture bar, like the
    iPhone notch. Check that `env(safe-area-inset-*)` works in Android's WebView on a real phone; if it
    comes back as 0, use a safe-area plugin so the header and the Go button stay clear.
  - **Icon:** Android needs an adaptive icon (a foreground drawing on a plain background) on top of the
    iPhone icon; make both from the icon Matt picks.
  - **Cloud builds:** Android doesn't need a Mac. A GitHub Actions workflow on a Linux runner builds a signed
    App Bundle (`.aab`) and uploads it to the closed-test track with a Play service account. The upload key
    and the service account key live in GitHub secrets, never in the repo. Play App Signing keeps the real
    signing key at Google, so a lost upload key can be replaced.
  - **Target API level:** Google requires new apps to target a recent Android version (it moves up every
    August). Use the level Play Console asks for.
- **Step 3 (native touches):** Google Play Games achievements are optional; skip them at first unless Matt
  wants them. Capacitor's Haptics plugin works on Android too. The same privacy-friendly level stats.
  **Progress backup:** Android's Auto Backup does the job iCloud does on the iPhone: it backs up the app's own storage
  (Capacitor Preferences) to the player's Google account and puts it back on a reinstall or a new phone. It's on by
  default (`allowBackup`); check that it includes the Preferences file and that progress comes back after a reinstall.
  It doesn't merge two phones played at the same time; `Cloud` in `js/native.js` does nothing on Android. (Built, above.)
- **Step 4 (the store):** **Google Play Billing** in the app's own plugin, as StoreKit is on the iPhone: the same
  products in Play Console (consumable cheese packs, the Daily pass and the kits), with the same names and prices,
  behind the same `Native.store` calls, so the cheese shop code is the same. Test with Play's license testers (purchases that aren't charged). Google takes 15% of the first $1M
  a year (Apple's Small Business Program is also 15%, but Matt has to sign up for it).
- **Step 5 (ads, part of 1.0):** **AdMob** rewarded ads on Android too, from the same AdMob account (a separate Android
  app and ad unit in AdMob), wired into the same "Watch an ad" places. The same UMP consent
  screen for the EU and UK, non-personalized ads, and the same `app-ads.txt`. Android has no tracking
  pop-up like Apple's, but the Data safety form must say the app uses ads.
- **Step 6 (launch):** the Play listing (short and long description, feature graphic, phone screenshots from
  `tools/screens`), the **content rating questionnaire** (IARC), the **target audience** (pick the 13+ age
  groups, so the game isn't in Google's Families programme, the same as staying out of Apple's Kids
  category), the **Data safety form** (Google's privacy label, matching the privacy policy), and the same
  privacy policy page. Then the closed test, production access, and release.
