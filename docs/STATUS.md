# Where things stand

The full history (what was built, room by room, and why) is in `docs/HISTORY.md`; you don't need it to start work.

Update this file in every pull request: what changed, what's next, and any decision Matt made. Keep it short:
history goes in `docs/HISTORY.md`.

_Last updated: 16 December 2026 (the Android app, step 1)._

## Now

- The castle is finished: levels 1–1100, from the Outside (1–100) up to the Tower top (1100), with drawn rooms,
  a castle map, bosses, flames on the 10 hardest levels of each floor, free hints in the Outside, cheese from 101, turn tiles
  (from 501), mousetraps (801) and trapdoors (951), and a finale card after 1100.
- The harder, less repetitive castle (`docs/HARDER_CASTLE.md`) is done: every floor from 101 up is rebuilt at 10x10
  with the pattern rules, and the Outside has gentle versions of the patterns (#98).
- Playtest verdicts on single levels are in `docs/PLAYTESTS.md`.
- The cleanup that changes nothing in the game is done: the short STATUS page (#99), then the old "rooms" build
  method (`LevelsCli shards` and `repeats`, `merge-shards.js`), two unused methods and 5 unused art scripts are
  gone.
- The old art scripts are archived in `tools/art/archive/` (Matt, 7 December 2026): `room-art.json` is the source of
  the room drawings now, and new room art gets a fresh, clean script.
- Readability (Matt is applying for jobs): the README is now a short overview with a GIF of level 26, saying the
  code was written with Claude Code (Matt's call); `docs/ARCHITECTURE.md` explains the design and the interesting
  problems; the old README's detail is in `docs/DEVELOPING.md`.
- The game page is split in three (nothing in the game changed): `index.html` is just the page, its look is in
  `css/game.css` and the game in `js/game.js`. The level tools and tests read ROOMS, ROOM_SCENES, BOARDS and
  STANDOFF_AT from `js/game.js` (`Techniques.GAME_SCRIPT`). The 36 phone screenshots at 360px and 390px, with
  animations frozen, are identical to before.
- ChainBuilder (2,362 lines) is split by job into `ChainBuilder` (the search and each level's plan), `Draft`,
  `Step`, `ChainSteps`, `MouseAndHole`, `BlockingTricks`, `HandTricks`, `Decoys` and `ClosingOff`. Only moves:
  every method's text is unchanged apart from class names in front of calls. CI's builder-test skip list now uses name patterns (`*Recipes.java`, `RecipeSteps.java`,
  `*Command(s).java`), so the coming recipe and command files are covered.
- Techniques (1,246 lines) is split into `Techniques` (the tags and how they're detected), `Rooms` (rooms and
  floors from the game script), `VarietyRules` (repeat limits, pattern rules, likeness) and `TechniquesReport`.
  Only moves; the `techniques` report and the per-level tags are identical before and after.
- Recipe (1,747 lines) is split: `Recipe` keeps the type and `forLevel`, `RecipeSteps` the simpler-recipe file, and each
  floor's recipes are in their own file (`OutsideRecipes` ... `TowerRecipes`; Matt: one file per floor). Only moves:
  `tools/refactor/same_output.sh` shows every level's recipe and the builder's candidates for every kind of recipe
  are identical to main. The same check, run after #105 merged, showed ChainBuilder's split changed nothing either
  (the builder test only checks a valid level is still built, not the same one).
- LevelsCli (692 lines) is split: `LevelsCli` reads the options and runs `audit`, `check` and `hard`; `MakeCommand`
  has `make`, `probe`, `pool` and `arrange`, `PlanCommand` has `plan`, `ReportCommands` has `techniques` and `trial`,
  and the `seeds` command moved into `BuilderSeeds`. First the long cases in `main` became methods (the one change
  that isn't a move: same code, one indent less, `break` became `return`), then only moves. The read-only commands
  (`hard`, `plan`, `techniques`, `check`, `seeds`, `audit` and the usage) print the same as on main, and
  `same_output.sh` shows the same levels and candidates.
- Clearer names (Matt's list, 7 December 2026): `TrapLab` and `TrapdoorLab` are `MousetrapLevels` and `TrapdoorLevels`
  (they make real levels, 801-802 and 951), `DryRun` is `TrialCommand`, the random source `LevelGenerator.Rng` is its
  own class `Rng`, and `MakeCommand.t` is `tags`. `TurnLab`, the turn-tile prototype, is gone (`turn-lab.json` and
  `?lab` stay). The builder now gives up cleanly on a recipe with no chain animals (the mouse-and-cats levels 801-802,
  which `MousetrapLevels` makes) instead of failing on an empty list, and `seeds` skips them. The docs no longer say
  the builder test rebuilds identical levels: it checks each recipe still builds a valid level, and `same_output.sh`
  is the check that a change builds the same ones.
- The builder test's slowest CI job is fixed: four saved seeds (levels 423, 372, 200, 440) took thousands of candidates,
  and three of them landed on the same machine, so it ran 11m40s against about 2m40s for the other two. New seeds take
  16, 60, 1 and 4 candidates (`LevelsCli seeds N N --replace --rounds 8`, new), and the test now warns about any recipe
  over two minutes of CPU time so the next slow seed shows up on the run page.
- **The home screen is built** (Matt chose it as the first slice, 9 December 2026): Pip looking up at the castle
  under "Pipsqueak", Continue with the level's number and name ("Play" for a new player; the next level once the
  current one is solved), the daily puzzle's card greyed
  with a lock ("Opens at the castle gate" before level 101, then "Coming soon"), Castle map, and the sound and shop
  buttons (the shop is greyed before 101, "opens at the castle gate", then says "Coming soon" until the
  store). Closing a map opened from home goes back home. The game always opens on it, even the first time; the demo
  never shows it. A Home button at the top right of a level's header (where the Level button was; the map is on home) or
  tapping "Pipsqueak" comes back to it, as does a small house on every view of the map, and the level's number is on the title row ("102 · Pantry Ledger"). The
  demo, with no home screen, keeps the Level button. `fit.js` checks it at all five sizes, and the screenshot
  tools tap Continue when the game opens on it.
- **The daily puzzles: the first four weeks are made** (Matt, 9 December 2026), the first of three PRs (then
  playing them, then the archive). 28 full 10x10 dailies in `data/dailies.json`, apart from the castle (levels.json
  unchanged), each reusing the recipe of a castle level as hard as its weekday: Monday like the Cellars up to Sunday
  like the flame levels. `LevelsCli daily-plan`, `daily-pool` and `daily-arrange`, and the Build levels workflow's
  `dailies` option, make the next four weeks; `DailiesTest` checks them (rules, no repeats with the castle or each
  other, the weekday ramp). Daily #1 is planned for launch day and can move. A castle level's score is one
  sample of its recipe: level 333's recipe scored 25 but mostly builds 18-21, so Daily 28 uses level 979's instead
  (it builds 23-26), and Daily 16 was pooled again for more choice. All 28 are within 1 of their weekday's aim
  except Wednesday's Daily 10 (21.5 for 19.5).
- **Playing the daily puzzle is built** (#125, the second of the three PRs). From level 101 the home card shows "Daily #N"
  with a calendar page, the weekday, the streak (Pip's paw prints, red on cream), "Next puzzle in 6h 12m", and a red
  Play, "Solved" with a tick, or "Out of runs"; before 101 it stays greyed with a lock. The daily screen: the weekday
  as the title ("Wednesday's puzzle"), no room bar, "Daily #N · 2 of 3 runs left" in the tip, Reset and Go only, and
  the board dressed like the part of the castle its weekday matches (Monday the Storeroom ... Sunday the Throne room).
  Each Go uses a run (saved at once, so reloading doesn't give one back). Solving shows the result card ("Solved in 2
  runs!", the streak, +2 cheese, Share, which copies "Pipsqueak Daily #45: solved in 2 runs, streak 12", "Next
  puzzle in ...", Home); reopening a solved daily shows it again. Out of runs: "Watch an ad for another run" greyed as
  coming soon, and "Not now"; then "Keep your streak?" (streak savers greyed as coming soon, "Let it end"), which also
  shows after a missed day. A piece the player hasn't met in the castle yet (turn tiles, mousetraps, trapdoors) gets
  its card first. A new puzzle at midnight, local time. Daily #1 is launch day, below. Developer mode can play any day with
  `?day=2026-12-16`. `fit.js` checks the daily's screens and `names.js` its titles. No phone notifications.
- **The dailies are ready for launch** (Matt, 14 December 2026). **Daily #1 is Monday 28 December 2026**
  (`DAILY_ONE`). Before then the home card says "Daily puzzle · Starts on Monday 28 December", greyed, with no number,
  streak, archive or streak saver; progress saved against the old placeholder date (7 December) starts the daily log
  again and keeps the streak's length (`anchorDaily`). **84 dailies** (29-84 built in this PR), which last until
  **Sunday 21 March 2027**; after the last one the card says "New puzzles are on the way" and nothing breaks a
  streak. **The streak counts days played, not days won:** today counts once one run ends, solved or not; only a day
  with no run breaks it (or uses a saver). The saver, card, result card and shared result follow it. **The streak
  achievements stay about solving** (Matt, 14 December 2026): a separate solving streak, never shown, counts days
  solved in a row (a day played but not solved or a missed day ends it; a saver keeps it; archive puzzles don't count),
  and its best ever (`cm_solve_best`, started from the best streak on old saves) gives streak.7 to streak.365 and the
  first daily. Both go to iCloud. **Cheese:** 1 for
  solving today's daily, 2 once the streak (today included) is 3 or more ("+2 cheese, streak bonus"); a played but
  unsolved day gives none; the archive none. After a failed run: "Your streak is safe for today." and, out of runs,
  "Your streak is safe. Come back tomorrow!" `fit.js` checks the card before launch and after the last daily.
- **The daily archive is built** (#126, the last of the three PRs). The daily card has an "Archive" row under a dashed line:
  the last 3 days as chips (a tick on solved ones) and a locked "More". It opens the cream "Daily archive" panel: the
  note, the month with < and > (no < on the launch month, no > on the latest), and that month's dailies newest first
  ("#43  Monday 7 Dec") with "Solved" and a tick, a red Play, or a lock (greyed: older than 3 days, no Daily pass).
  Without the pass, "Daily pass: every past puzzle $1.99" (a coming-soon card for now) and Close. An archive puzzle gets
  3 runs of its own, even on a day that was lost (Matt, 9 December 2026), and earns no streak or cheese; its result card
  has no Share, and offers the archive and Home. Days solved as the daily stay "Solved". `fit.js` checks the row, the
  panel, a long month and an archive result card.
- **The iPhone app (App Store step 2) is on TestFlight** (#127 and #128, Matt, 9 December 2026; build 3 is out). `app/` is a
  Capacitor 8 project with the iOS app (iPhone only, portrait, iOS 16+, bundle ID `com.pipsqueak.puzzle`, display
  name "Pipsqueak"). Progress is kept in the phone's own storage (`js/native.js`; nothing changes on the website).
  Release builds strip developer mode (`tools/app/strip-dev.js`, also checked in CI); the privacy manifest is in. Icon
  "Peek" (Pip peeking out of the hole, the castle faded behind) and a launch screen of Pip on the brown page, drawn by
  `tools/app/icons.js`. The "iPhone app" workflow builds a test or release build and uploads it to TestFlight.
  The first run showed automatic signing needs a registered iPhone or an Admin API key, so signing is now manual
  (Matt, 9 December 2026): Matt's own App Store certificate and profile (`tools/app/signing.ps1`, renewed yearly), an
  App Manager key only for uploading, and the secrets in an "app-store" environment that only main may use and that
  waits for Matt's approval. The first build reached TestFlight on 9 December 2026; the signing expires on 9 December
  2027 (renew it by late November). Matt is checking it on his iPhone (airplane mode, progress after closing the app
  and restarting the phone, how easy the squares are to tap).
- **Native touches (App Store step 3) are built** (Matt's choices, 9 December 2026; his one-time setup in
  `docs/APP_STORE.md`, "Step 3: the one-time setup", comes before the next build): **19 Game Center achievements**
  (each floor, the first boss, every boss, a boss with no hints, the first and tenth flame levels, the first daily,
  streaks of 7, 30, 100 and 365 days; no leaderboard), worked out from saved progress so later ones reach players who
  already earned them, with the **best streak** now saved too; the sign-in waits for the castle gate. Badges and the
  App Store Connect table in `app/achievements/` (`tools/app/achievements.js`). **Haptics** on placing, a trap
  springing and a win, following the phone's setting. **Level stats** with TelemetryDeck (level solved, hints, daily
  solved; nothing that identifies a player; test builds in test mode). Only achievements go to Game Center (progress
  goes to iCloud since 14 December 2026, below). The app's own native code is a small local Capacitor plugin
  (`app/plugins/pipsqueak-native`). Nothing changes on the website.
- **The castle map fits the phone app's screen** (Matt, build 5, 9 December 2026): the map card was sized to the
  whole screen less 24px each end, but in the app the overlay leaves more room for the notch and the home bar, so the
  card's bottom (the Close button) ran off the screen. It now uses the room actually left (`--overlay-h`), and so do
  the archive card, the floor plan and home's title scene. Safari was never affected (it has no safe areas there).
- **New app icon "Peek"** (Matt's pick, 9 December 2026, replacing "D Board"): Pip peeking out of the hole on plain
  cream, with the game's castle faded on a hill behind (`tools/app/icons.js`). The launch screen is unchanged.
- **The store (App Store step 4) is built** (Matt, 10 December 2026; one PR, StoreKit directly): Check (1 cheese) and
  Sweep (3, once per level, a soft grey wash) beside Hint and Go, with Reset moved into the tray (layout B); held items
  from kits, used before cheese; the "Need more cheese" panel; the cheese shop (packs, kits with or without the pass,
  the Daily pass, streak savers for 10 cheese, Restore); the Daily pass's unlimited daily runs and archive; purchases
  through StoreKit 2, each given once and saved before it's finished. The ad buttons stay greyed as "Coming soon"
  until step 5. Products go into App Store Connect by the "In-app purchases" workflow. Matt's setup is in
  `docs/APP_STORE.md`, "Step 4: Matt's setup" (the paid-apps agreement first). Matt stays an individual seller and
  1.0 leaves out the EU (its trader rules would put his address on the store page).
- **The shop opens over the home screen** (Matt, build 7, 10 December 2026): from home's shop button it opened behind
  the home screen, so it only showed once he left home. The shop and its notices now sit above home.
- **A purchase finished away from the game still arrives** (Matt, build 7, 10 December 2026): going to a password
  manager to sign in made the purchase sheet report a failure, though Apple can still finish it. Now the game says
  "Still checking" (not "nothing was charged"), looks again at once and whenever it comes back to the screen, and
  gives anything it finds once, as always. A cancelled purchase still says nothing was charged.
- **iPhone builds can use Intel Macs** (Matt, 10 December 2026): GitHub's Apple-chip Macs were all busy for hours,
  so each build waited 15 minutes and was cancelled. "iPhone app" now asks which Macs to use: apple (the usual) or
  intel (`macos-26-intel`, slower but free when the others aren't).
- **The purchase sheet is tied to the game's window** (Matt, build 11, 10 December 2026): choosing a password manager
  to sign in still ended in "cancelled". StoreKit now shows its sheet on the game's own window scene
  (`purchase(confirmIn:)`, Apple's way on iOS 17 and later), and the game also looks once more for the purchase after
  a cancel.
- **Check waits for a change, and a calmer sweep** (Matt, build 11, 10 December 2026): after a check, Check shows
  "checked" and can't be used again until an animal moves (the same board checked again would tell nothing new). After
  a sweep the swept squares fade out and the squares still in play glow gold (Matt picked "L" from several looks; the
  grey boxes were too busy), and both stay while an animal is dragged (they used to vanish until it was placed).
- **Rewarded ads (App Store step 5)** (10 December 2026): "Watch an ad" now works in the app (AdMob, Matt's account):
  for a hint step, a check or a sweep on the "Need more cheese" panel, and for another daily run (no limit, Matt).
  Ads are non-personalized and only ones rated for general audiences (Matt). They start once level 100 is solved,
  with Google's consent screen first where the law asks for it; the shop then has "Ad privacy choices". Test builds
  show Google's test ad. Details in `docs/APP_STORE.md`, step 5. Matt's to-dos: the consent message in AdMob's
  "Privacy & messaging", and a site for `app-ads.txt`. The old RevenueCat mentions are gone (the store uses StoreKit).
  **iPad:** the app stays iPhone-only for now; Matt can decide before the listing (step 6). An app that has
  supported iPad can't drop it later, so starting iPhone-only keeps both ways open.
- **The shop opens from level 1** (Matt, 14 December 2026): after reinstalling, a player had no way to "Restore
  purchases" before level 101. The market stall shows on every level's title row (alone before 101: the cheese count
  still starts at 101), home's shop button is no longer greyed and opens the shop, and before 101 the shop starts with
  "Help is free in the first 100 levels. Cheese pays for help in the castle, from level 101." "Nothing to restore" now
  says cheese and kits come back with your progress through iCloud. Checked at 360x640 and 390x844 (nothing in the
  header overlaps) and with `fit.js`.
- **Progress in iCloud** (Matt, 14 December 2026; not yet run on a phone, the Swift only compiles on a Mac): the app
  keeps progress in the player's own iCloud too (iCloud key-value storage, through the app's own plugin), so it comes
  back after reinstalling or on a new iPhone with the same Apple ID. A phone with no progress takes iCloud's; two
  copies are merged (solved levels and the purchase ledger the union, the pass if either, the higher best streak,
  cheese, held items and the daily from whichever was saved last, so cheese can't double), at launch and when another
  phone changes it. A full save after level 1100 is 213 KB of iCloud's 1 MB. Without iCloud everything stays on the
  phone, with no message. `web/test/check-cloud.js` (in CI) checks the merge. Matt's iCloud setup is done (iCloud on
  the bundle ID, the profile remade, `SIGNING_PROFILE` updated). The website is unchanged. Details in
  `docs/APP_STORE.md`, "Progress in iCloud". Next: check it on a test build (below).
- **Offer codes** (Matt, 14 December 2026; not yet run on a phone, the Swift only compiles on a Mac): Matt gives the
  Daily pass away free with Apple's offer codes (our own codes aren't allowed). The shop has "Redeem a code" beside
  "Restore purchases", in the app only: Apple's redeem sheet (iOS 16.3 or later), and the code arrives as an ordinary
  transaction, given once and kept like a bought pass (it comes back with Restore purchases). A "Daily pass" card says
  when it came. With "Ad privacy choices" too, the third link wraps under the other two. The website's developer mode
  has a pretend redeem. How to make the codes, their limits and a launch-day check: `docs/APP_STORE.md`, step 4,
  "Offer codes". Next: on a test build, the link opens Apple's sheet, and a sandbox code gives the pass once and
  survives Restore purchases.
- **The App Store screenshots for 1.0** (14 December 2026, waiting for Matt's review): six at Apple's 6.9-inch size
  (1320x2868, PNG with no transparency) in `app/store-screenshots/`, made from the real game by
  `tools/app/store-screenshots.js`: the iPhone's own size (440x956 points at 3x) with the home bar's safe area, under a
  caption in the game's title font and colours, the game a little bigger and centred below it. Matt's order and
  captions; after round 4 no shot gives away any part of a solution, so nothing is placed on any board: 1070 with
  its full tray ("1,100 puzzles"), a sweep and a hint on 104, an early castle level ("Stuck? Get a hint"), Daily #28
  ("A puzzle every day"), 1038 with its full tray ("Every animal scares the next one"), the Third floor's map ("Climb
  room by room") and the win card on 646 over a blurred board ("Get Pip home"). Check is grey wherever nothing is
  placed, and Sweep reads "done" on the help shot. 37 cheese in every shot and no word alone on a caption line (the
  script checks both).
  Remake them after a change to the game's look.
- **The web game stays free** (Matt, 13 December 2026): no ads and no purchases on the website (GitHub Pages doesn't
  allow commercial sites, and web purchases would need accounts). On launch day it points to the App Store wherever
  the app would offer an ad or the shop, mattyhamps.github.io gets the App Store badge, and the web game Safari's
  Smart App Banner (`docs/APP_STORE.md`, step 6, "Launch day").
- **Still planned for home** (not built): ads (App Store step 5). Details in `docs/APP_STORE.md`, "Home screen and the
  daily puzzle".
- **The cheese flow is agreed** (Matt approved the mockups, 9 December 2026; built with the store in step 4, the ads
  come in step 5): a small "Need more cheese" panel with "Watch an ad: free", "Get cheese" and "Not
  now"; the help happens straight after the ad or purchase; the cheese shop (what you have, the packs, the kits
  with "Best value" on the Explorer Kit, the Daily pass, Restore); the daily's out-of-runs panel; plain panels for
  pending and failed purchases; and the shop never opens on its own. Then (Matt, 9 December 2026): no help in the
  daily (no Hint, Check or Sweep; extra runs only); a market-stall icon left of the cheese count opens the shop
  (every name still fits, checked with names.js; on every level since 14 December 2026); "Hint · ad" when you can't afford a hint; and nothing
  is free when an ad doesn't play (offline: "You're offline" with one OK; no ad to show: "Just a moment" with Try
  again, Get cheese and Not now). Details in
  `docs/APP_STORE.md`, "The cheese flow".
- **Free hints in the Outside** (Matt, 8 December 2026): levels 1-100 (and the demo) have the Hint button, the same
  hints as the castle's (per animal: its 3x3 patch, then its square) at no cost, from the start of each level; a
  small "free" tag on the button says so. Matt dropped the planned wait (one failed run or 30 seconds). No
  one-time card explaining them for now: with no wait there's no moment they unlock, and the tag says they're free;
  add one if testers miss it. Still no cheese counter, no cheese earned and no ads before 101, and a level
  solved with hints counts as usual. Level 101's "Cheese!" card now says hints cost cheese from here on (same gift
  of 6, same prices).
- **Hint with every animal placed** (all levels): with every animal placed and none picked, Hint used to do
  nothing. Now it hints the first animal of the solution that isn't on its square yet (and still has a hint to
  give), and the tip names it.
- **The game is called Pipsqueak** (Matt, 8 December 2026): "Pipsqueak: Puzzle Game" in the page title and the
  store, "Pipsqueak" in the header, the app name and the demo's thank-you card. The mouse is Pip. The name is in one
  place, the head of `index.html`, and `js/game.js` fills the header and cards from it. The repo and the saved-progress
  keys keep the old name, so nobody loses progress.
- `tools/screens/names.js` works again: it used level 937 for the flame icon, which lost its flame when the castle
  was rebuilt. It now takes the first flame level from `hard-levels.json`, so it can't go stale.
- **Privacy checklist** (Matt, 8 December 2026): `docs/APP_STORE.md` has a "Privacy checklist" for the launch
  steps: developer mode left out of the store builds (kept in test builds by a build flag, which are never
  promoted to release), Apple's privacy manifest, the privacy labels and Google's Data
  safety form, 13+ in both stores with non-personalized ads (and a listing that looks like a puzzle game for teens and adults, in
  case Google decides the cartoon look appeals to children), Google's consent screen for the EU and UK, the privacy
  policy and support pages (Matt sees the policy text first), and a history check for secrets before the repo goes
  private. Docs only; nothing is built yet.
- **Fonts bundled** (8 December 2026): Fredoka (500-700, one variable file) and Almendra 700 are woff2 files in the
  site's `fonts/` folder, loaded with `@font-face` instead of Google Fonts: the game works offline (the Capacitor app),
  looks the same everywhere and sends nothing to Google. Both are under the SIL Open Font License 1.1, which allows
  bundling; the license files are next to them. Without them the fallback font made the food-chain caption too wide
  at 360px.
- **Nothing from other websites:** a test (`LevelsTest.theSiteLoadsNothingFromOtherWebsites`) fails if any
  html, css, js or json file of the site has an http(s) or `//` address, apart from the SVG namespace (a name, never
  fetched), so no outside request can slip in later. The fonts' license texts aren't checked.
- **fit.js runs in CI** (the `screens` job) on pull requests that change `web/` or `tools/screens/`, so a clipped tile
  or word fails the build; the screenshots are kept when it fails.
- **The app needs iOS 16 or later** (the map tiles use CSS container queries), noted in `docs/APP_STORE.md` step 2.
- **Map tiles, Skip and the board** (8 December 2026):
  - On small phones the shortest room tiles on the floor maps cut off their count and their icon (the Gate, Moat
    bridge, Gallery, Secret passage, Trophy room and Guest bedrooms). A tile now measures itself: a bit short, its
    icon gets smaller; very short, the icon goes beside the name (and leaves room for a boss crown). The Secret
    passage and Trophy room tiles are a little bigger on their maps.
  - `tools/screens/fit.js` now fails when any text or icon is clipped by its box, or a boss crown covers a tile's
    icon or name, on every level screen, card and map, including all nine floors' maps. It checks the iPhone sizes
    375x667, 390x844 and 430x932 too, besides 360x640 and 390x664. Run on main before this fix, it flagged 12 screens.
  - Skip is a real button beside Next on the card decks, so a returning player can close level 1's seven cards at once.
  - The board is as big as before the room bar on every screen size: on short screens the bar sits in the spacing
    around it, the food-chain row is 6px slimmer and the top padding 4px less (the board's size now counts margins).
- **The story and the room bar** (Matt approved the art and wording, 8 December 2026):
  - **Opening cards:** three cards about Pip's dream ("This is Pip. Pip is small, but Pip has a big dream." and two
    more, `STORY` in `js/game.js`) come before the how-to-play cards at level 1, every time level 1 opens (one deck of
    7; Skip closes it). The castle on them is drawn like the castle map.
  - **A line per floor** (`FLOOR_LINES`) on its first level (101, 201, 351, 501, 651, 801, 951, 1076), with Pip and
    the floor's first-room drawing; where the level also has a card (cheese, turn tiles, mousetraps, trapdoors) the
    floor line comes first.
  - **Pip everywhere:** every card, the win text, the toasts, the default tip and the tips of levels 1-3 say Pip, not
    "the mouse". Pip is "they" (Matt). The finale is a festive night on the tower top: fireworks, bunting, and Pip
    crowned above the kingdom.
  - **The room bar:** a slim row under the header, one notch per level in the room, filled up to your place in it (not
    levels solved), with a crown at the end of the 9 boss rooms and a door on the others. "Boss next!" on the level
    before a boss; clearing a room fills it with a shine. The board gave up about 12px for it; everything still fits
    at 360px and 390px.
- **Security check (16 December 2026):** nothing serious, no keys in the repo or its history, no library with a known problem.
  The build setup is tighter: the one build tool that isn't GitHub's own (`setup-xcode`) is locked to an exact commit, the
  iPhone's ad and stats libraries to the versions in build 20, Dependabot also covers the phone app (npm and Swift; add
  `gradle` for `/app/android` once the Android app is merged), and `.gitignore` blocks key files. CI doesn't build the iPhone
  app, so after merging a library update make a test build first.
- **Bug fixed (#103, 7 December 2026):** the quicker 4/5-animal search (`FrontierSearch`) can miss answers where two of
  your animals sit side by side without scaring each other (FrontierSearchTest, level 649 with its dog at 1,5
  taken out: 8 answers found of 10). Now a still neighbour that can't scare or be scared doesn't count as a
  touch; every level still passes, so no level changed.

- **The Android app, step 1** (Matt, 16 December 2026): `app/android`, from the same Capacitor project. Portrait, API 36,
  the "Peek" icon in two layers, the iPhone's launch screen, safe areas for both kinds of navigation bar, haptics,
  level stats, Auto Backup of progress, and the back button as agreed with Matt (the map closes in one press; Back never
  ends a day or a streak). No store, ads or achievements yet: their buttons are left out. The "Android app" workflow
  builds a signed APK and AAB, and each pull request that changes the app runs it in Android 14, 16 and 17 emulators
  (`tools/app/android-check.js`). On the iPhone and the website nothing changes. Details in `docs/APP_STORE.md`, "Android".

## Next

1. **Readability first** (Matt is applying for jobs, 7 December 2026), one pull request each, nothing in the game
   changing: the README and `docs/ARCHITECTURE.md` (done, #101); the art scripts archived (done); `index.html` split into the page, a stylesheet and the game script
   (done); then the long
   level-maker files split into smaller classes, one file per pull request, in Matt's order (7 December 2026):
   ChainBuilder, Techniques, Recipe and LevelsCli (all done). Only moves, every random draw in the same order, and
   each pull request shows the byte-for-byte method check (`tools/refactor/check_moves.py`) and the same-output check
   (`tools/refactor/same_output.sh`). Then the renames pull request (done).
2. **The App Store:** ship the castle as **Pipsqueak: Puzzle Game**, iPhone first, then Android from the same Capacitor
   project. The plan, Matt's decisions and the steps are in `docs/APP_STORE.md`, one pull request per step. Steps 2
   (the Capacitor app, on TestFlight), 3 (native touches), 4 (the store) and 5 (rewarded ads) are built. Next: check
   the store and the ads on a test build, and on the next one the shop and Restore purchases on level 1, progress
   surviving a delete and reinstall, and a second iPhone with the same Apple ID getting the same progress; then step 6 (launch: the listing, privacy labels and policy, review).
   **Android:** Matt's next steps are to run `tools/app/android-signing.ps1` once (and copy the key somewhere safe), try a
   test build on a borrowed phone, line up 15 to 20 testers (12 must stay opted in for 14 days in a row), and, once Google has
   verified his Play account, the Play Console steps in `docs/APP_STORE.md`. Then prompt 2 (Google Play Billing and
   AdMob) and prompt 3 (Play Games achievements).
   Matt's own to-dos: the consent message in AdMob, a site for `app-ads.txt`, and the privacy policy.
   **The next dailies (85-112) must be out in an app update before Sunday 21 March 2027**, when the 84 in 1.0 run out.
   Each batch needs a new app build and App Review, so allow about two weeks: build them (`LevelsCli daily-plan 85
   112`, then the Build levels workflow with `dailies=true`) by late February 2027.
3. **Rework the scores** later (deferred by Matt).
4. **Beyond the castle (past 1100):** on hold while the app ships. Ideas: the Kingdom (a map of named places) or a
   sky bridge to the Far tower; rooms of 25–30 named levels that keep getting harder. `trap-lab.json` stays (#60).

## Open decisions and to-dos

- **More help, a daily puzzle and the store** (Matt, 8 December 2026; not built yet, after the Capacitor step).
  The details are in `docs/APP_STORE.md` ("How the game earns"); every number is a starting point to tune once
  testers have played.
  - **Help in the castle:** hints as now (per animal, 3 cheese for its 3x3 patch, 3 more for its square). New:
    **Check** (how many placed animals are on the right square, not which; 1 cheese or an ad) and **Sweep** (greys
    out about half the empty squares no animal goes on; 3 cheese, once per level). A watched ad pays one step. No
    skipping levels.
  - **Daily puzzle** from level 101: the same full 10x10 puzzle for everyone, easiest Monday and hardest Sunday,
    made in advance by the level maker and never a castle repeat. 3 runs (the score is runs used), extra runs by
    ad, cheese for solving, a streak and a streak saver to buy, and a short text result to share.
  - **Ads ship in 1.0** with the store (AdMob, the consent screen, the privacy labels), so help by ad is there from
    the first version. In `docs/APP_STORE.md` the ads step is now step 5 and the launch step 6.
  - **The store:** cheese (15 for $0.99, 40 for $1.99), three kits with held hints (one step each), checks and sweeps plus the
    Daily pass, and the pass alone ($1.99, unlimited daily runs; it doesn't remove ads). It replaces the old
    cheese packs and the starter offer.
- **The public face is a small showcase repo, made at launch** (Matt, 7 December 2026). Until then this repo stays
  public. At launch: check that no secret was ever committed, make this repo private, create a public showcase repo
  (README, GIFs, the write-ups, a few chosen code files such as the simulator and a test), and publish the built
  site on the showcase repo's GitHub Pages so the play link stays free. The README says "All rights reserved".
- **The name is Pipsqueak** (Matt, 8 December 2026). It's in one place in the code (the head of `index.html`), and
  the app's bundle ID is `com.pipsqueak.puzzle` (Matt, 9 December 2026, replacing the planned neutral ID).
- **Room boundaries:** the first levels of a room are compared with the old levels of the room before ("prefer
  different" and the style rule look 8 levels back). It only nudges the choice; left as is.
- **Before release** (from Matt's legal and App Store checklist): keep "CastleMouse" and "Castle Mouse" out of the
  name, listing, keywords and icon; nothing important drawn with emoji (a test enforces it); the rest (listing, privacy policy, privacy labels, EU contact
  details) is step 6 of `docs/APP_STORE.md`.

## How to build a new floor

The steps are in CLAUDE.md ("Making levels"). What we learned building 101–1100:

- **Plan first.** Write the recipes, run `LevelsCli plan FROM TO` to set the ramp on paper, and `LevelsCli probe`
  to catch slow recipes before building. Spread out recipes that make the same pattern every time (an elephant with
  a stop, a waiting runner with a standoff, a cat with wrap-around and a catch). A cat start forces wrap-around; a
  dog start can't take a catch.
- **Pool, then arrange.** Pool about 6 levels per slot (longer timeouts for 4-animal slots), then let `arrange` pick
  one per slot so every room rule holds. Pattern caps per floor can be raised a little if they block arranging.
- **Fall back to simpler recipes** when a slot is slow (`Recipe.simpler`: no decoys, no turn tile, no walls, one
  fewer to place). Arrange records it in `data/recipe-steps.txt`; commit that with the levels.
- **Every trap does real work.** A mousetrap must stop at least 10 other answers (`MousetrapLevels.ANSWERS_STOPPED`,
  `TrapsMatterTest`). Most 10x10 boards have only a few answers, so use spring traps (they always count) when a
  slot keeps failing.
- **Bosses keep to one trick**, with 4 to place. Breathers stay easy (about 1 in 8–10), but late breathers can have
  4 to place.
- **Rebuild whole rooms or floors** and arrange them, not single slots: one new level can break the room's repeat
  and pattern rules for its neighbours.
- **Then:** names that fit the room (20 characters at most), `LevelsCli hard --write`, and a playtest of a few
  levels by Matt.

## Decisions to remember

**The app and its economy**
- The name is **Pipsqueak: Puzzle Game** ("Pipsqueak" where space is tight), and the mouse is Pip. iPhone first, then Android, from one Capacitor project.
  For puzzle fans aged about 15–45, with plain, friendly text. Matt publishes as an individual.
- Hints are free in the Outside (1-100), from the start of each level. Cheese starts at 101, with a gift of 6 (new
  players start with 0). From there a hint costs 3 cheese for the
  shaded area and 3 more for the exact square. Every level pays 1 cheese, flames too; bosses pay 3.
- Help by ad is always available (one hint step or check per ad), rewarded ads only, always the player's choice.
  The store (cheese, kits and the Daily pass) is how players skip ads. No "remove ads" purchase, no unlimited
  hints and no skipping levels, so cheese keeps its value. Details in `docs/APP_STORE.md`.
- Never show the total number of levels: just "Level N".

**Difficulty**
- **The yardstick:** level 491 "Drill Yard", score 16.5, is an average level of the 10x10 castle from the Cellars
  up (`Difficulty.TARGET`). Breathers stay well below it. Scores only catch rooms that are too easy or dip;
  variety comes first.
- The castle keeps getting harder, with an easy breather about 1 in 8–10. More animals to place is the strongest
  lever; tricks are for variety. After launch, use player stats (where people stop or use hints) to fix levels.
- Flames: the 10 hardest levels of each floor, never a boss (the Towers and Tower top count as one floor).
- Repeats: the same puzzle style never within about 8 levels; headline tricks about 1 in 8–10 and never within 3
  levels. No two levels may be the same puzzle (mirrors and turns count). Details in `docs/HARDER_CASTLE_REPORT.md`.
- From the Royal floor on, about half the chains start with something other than an elephant or a lion.

**Pieces and walls**
- A new piece starts at the beginning of a room with a pop-up card and easy levels, ramps up slowly (one animal
  through it, then longer chains, then a second animal, then with tricks), then shows up sparingly.
- Pieces you step on stay flat on the floor (the turn tile, the open-hatch trapdoor). Show Matt options first.
- No tips or cards for walls: they work the same whatever they look like. Round walls that could be mistaken for
  animals get a "New: ..." tip the first time (drums at 683, gears at 771).
- Ideas turned down (don't propose them as new): sticky squares, hiding spots, corner bumpers.
- A level's pop-up card shows every time the level is opened.

**Boards and rooms**
- Boards: Meadow 7x7, Orchard 8x8, Stables 9x9, then 10x10 from the Moat bridge (61) on. Rooms of about 30 levels.
  Walls in about 1 level in 5, more often from the Cellars on.
- Room drawings: varied furniture, nothing floating or too small to recognise, nothing lying on the floor that
  wouldn't be there, a calm path that stands out from the floor. Playful touches tied to the game go over well;
  display rooms look organised.
- Picking a level on the map shows a "Level N" button; after the mouse travels, the next room's first level is
  picked.

**Working**
- Work a couple of rooms at a time (drawings, then levels, one pull request).
- Big builds are much faster on Matt's computer or GitHub's machines than in a cloud session.
- A recipe no seed builds in the builder test's time may be skipped in `ChainBuilderTest.SKIPPED` (with why), but
  only while the mechanics and the recipe stay the same. None are skipped now.
- Saved progress isn't migrated (no real players yet).
