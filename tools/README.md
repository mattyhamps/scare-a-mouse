# Tools

## `art/`: the room drawings

The room drawings (every room's back wall and piece of furniture) live in `web/src/main/webapp/room-art.json`, and
that file is the source now. The Python scripts that first made them, floor by floor, are archived in
`art/archive/` with a README on how they were made and how they depend on each other; nothing runs them.

New room art gets a fresh, clean script here in `art/`, not another link in the old chain. Keep the same style:
flat shapes, the light half of each object on the left and a darker half on the right, one soft shadow under
anything that stands on the floor.

## `refactor/`: proving a split only moved code

- `python tools/refactor/check_moves.py main OLD.java NEW.java...`: when a big class is split into smaller ones,
  checks that every method of the old class (as it is on `main`) is in one of the new files with the same text,
  apart from a class name in front of a moved call, an opened `private` or indentation, and that the new files
  add nothing but empty private constructors. Exits with 1 and lists what differs otherwise.
- `tools/refactor/same_output.sh [REF]`: builds the level maker here and at REF (default `main`) and compares what
  each makes (`SameOutput.java`): every level's recipe with all its fields, and for every kind of recipe the first
  5 candidate levels from a fixed seed. Identical output means nothing the level maker does changed, every random
  draw included. Exits with 1 and shows the first differences otherwise.

## `screens/`: look at the game and play it

Node scripts using Playwright (`npm install -g playwright` and `npx playwright install chromium` once).
If Node can't find Playwright, set `NODE_PATH` to the folder `npm root -g` prints.
They serve the built game from `web/target/site` (build it with `mvn -q package -DskipTests -pl web -am`).

- `node tools/app/strip-dev.js DIR`: cuts developer mode out of a copy of the built site, for the app's store
  builds, and fails if any trace is left (CI runs it on every build of the site).
- `tools/app/signing.ps1`: Matt's iPhone app signing (the certificate, the profile and GitHub's secrets), done once a
  year; see `docs/APP_STORE.md`, "Step 2: the one-time setup".
- `tools/app/android-signing.ps1`: makes Matt's Android upload key, once, and puts it into GitHub's secrets.
- `node tools/app/icons.js`: draws the app's icon and launch screen into the iOS and Android projects, from the game's own
  Pip. `--masks` also shows the Android icon under the masks phones use.
- `node tools/app/android-check.js APP.apk`: runs a debug build of the Android app in an emulator `adb` can see: the
  screen's edges with both navigation bars, the back button, and progress after a reinstall (GitHub runs it).
- `node tools/screens/play.js 501 650`: plays each level with its intended solution and says whether the
  mouse escapes; saves a screenshot.
- `node tools/screens/room.js 501`: a tall screenshot of the room map that level 501 is in.
- `node tools/screens/spots.js`: measures the level spots on every room map and lists any two closer than 48 room units.
- `node tools/screens/names.js`: puts every level's name with its crown or flame and solved tick, and a 4-digit cheese
  count into the real header at 360px and 390px wide, and the daily's titles ("Wednesday's puzzle"), and lists any
  that doesn't fit on one line (exits with 1).
- `node tools/screens/card.js 501`: the level with its how-to card, then the board.
- `node tools/screens/gif.js 26`: records level 26 being solved, one frame per step; then
  `python tools/screens/frames-to-gif.py tools/screens/out/gif-26 docs/chain-reaction.gif` makes the README's GIF.
- `node tools/screens/fit.js`: checks that the game fits a phone without scrolling, and that no text or icon is
  clipped by its box (or a map tile's boss crown covering its icon), at 390×664 (an iPhone's browser), 360×640,
  375×667, 390×844, 430×932, 360×800 and 412×915 (two common Android phones): the story and how-to-play cards, a spread of levels (with their cards), the room,
  floor and castle maps, all nine floors' maps, the daily puzzle (its home card, a piece's card, the daily screen,
  the result card, out of runs and "Keep your streak?", and the archive, on test dates in developer mode), and the tester link's
  "Coming soon" map. Saves `fit-<size>-*.png`
  and exits with 1 if anything needs scrolling or is clipped. CI runs it on pull requests that change `web/` or
  `tools/screens/`. Give level numbers to check other levels. `OUT` sets another folder for the screenshots.

Screenshots go to `tools/screens/out/` (not committed). Set `SITE` to serve another folder, and `CHROME`
to use a particular Chrome.
