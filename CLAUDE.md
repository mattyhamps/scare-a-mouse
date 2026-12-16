# Scare-a-Mouse: notes for Claude

A chain-reaction puzzle game: each animal scares the next one up the food chain (mouse, cat, dog, bear,
lion, elephant, and elephants fear mice), and you place animals so the chain ends with the mouse running
into its hole. The levels climb a castle, floor by floor. Owner: Matt (GitHub `mattyhamps`).

- Live: https://mattyhamps.github.io/scare-a-mouse/
- Each pull request gets a preview: https://mattyhamps.github.io/scare-a-mouse/pr-preview/pr-<number>/
- The README is the short public overview; `docs/ARCHITECTURE.md` explains the design. Both are written to move to
  a public showcase repo unchanged, so keep paths inside this repo out of them. The full rules, the code layout and
  how levels are made are in `docs/DEVELOPING.md`.
- **Read `docs/STATUS.md` first**: where the project is right now and what's next. Update it in every PR.
- The game ships to the App Store as **Pipsqueak: Puzzle Game** (short form "Pipsqueak"; the mouse is Pip): the plan and Matt's decisions are in `docs/APP_STORE.md`.
- Before launch the castle is being made harder and less repetitive: the plan is in `docs/HARDER_CASTLE.md`.

## How we work

- Every change goes on a new branch made from `main`, then a pull request. Matt tests the preview and
  merges (squash). Never merge, never push to `main`, and don't build one branch on top of another
  unmerged one. Before pushing more commits to a PR's branch, check the PR hasn't been merged; if it
  has, start a new branch from `main`.
- Commit as Matt: `git -c user.name=mattyhamps -c user.email=32683412+mattyhamps@users.noreply.github.com commit ...`.
  No `Co-Authored-By` or session lines in commits, and no "Generated with Claude" lines in PR descriptions.
- Who does what: Claude Code writes all the code. The Claude app reviews pull requests and leaves its
  feedback as PR comments; it doesn't open PRs or push without asking Matt first.
- Reviews before merging: when a PR is ready, Matt asks for a review. Act on the review comments in the
  same PR (push to the same branch, after checking it isn't merged), then update the PR description.
- Ask before building when there are real choices to make. Show anything visual (room drawings, new
  board pieces, cards, map changes) as screenshots and get Matt's OK before building big changes on it.
- Plain, friendly game text for all ages. The mouse is Pip, and Pip is "they". After level 10, a level's tip only announces something new
  ("New: ..."), never how to solve it.
- No emoji anywhere in the game: everything is drawn (`ART`, `ICONS`, room-art.json). A test enforces it.
- Walls work the same whatever they look like, so a room's new wall drawing gets no tip and no card.
  A new board piece or rule (turn tiles, mousetraps, trapdoors) comes in at the start of a room, with a
  pop-up card (`NEW_CARDS` in `js/game.js`) and a few easy levels, then shows up more rarely.
- No two levels may be the same puzzle, counting mirror images and turned boards. The level maker refuses
  to save a repeat and a test checks the whole game.
- Developer mode (every level open) needs a passphrase in the address (`#dev=...`). It is not in the
  repo; Matt has it. Never write it in a commit, PR, issue or file here.
  Anything new that belongs to developer mode goes between dev markers (`/*<dev>*/ ... /*</dev>*/`, in the page
  `<!--<dev>--> ... <!--</dev>-->`): the app's store builds cut those out (`tools/app/strip-dev.js`, checked in CI).
- The phone app is in `app/` (Capacitor, iPhone and Android): see `app/README.md` and `docs/APP_STORE.md`, step 2.

## Build and test

Java 21 and Maven, Node 22 for the JavaScript check.

```
mvn -B verify                                      # everything except the two slow suites below
mvn -B verify -Dbuilder.tests.excluded=none        # also checks every recipe can still be built (slow)
mvn -B verify -Dfrontier.tests.excluded=none       # also proves the quicker 4/5-animal search (slow)
mvn -B verify -Dlevels.full=true                   # re-check every level, not just the ones that changed
node web/test/check-engine.js web/target/site/js/engine.js   # the compiled JavaScript engine
```

`mvn verify` puts the playable site in `web/target/site` (serve it over http, for example
`python -m http.server -d web/target/site`, since the page loads its levels with fetch).

LevelsTest only re-checks a level's rules when the level, its rules or the checker's code changed: the
fingerprints of levels that passed are in `.cache/` (gitignored). If the checker starts using another class,
add it to `Fingerprints.CODE`.

CI (`.github/workflows/ci.yml`) publishes a pull request's preview as soon as the site builds and the physics
tests and `check-engine.js` pass. The slow tests run alongside in their own jobs, and the pull request shows red
if any fail: the levels split over 4 jobs (a push to main checks every level), the builder test only when the
physics or the level builder change, FrontierSearchTest only when it, `LevelChecker` or the engine change, and
`tools/screens/fit.js` (nothing scrolls or is clipped on a phone) when a pull request changes `web/` or `tools/screens/`.
The live site publishes from main only after every test passed. Running Actions by hand can force the slow
tests on or off. Leave the full runs to CI.

## Making levels

1. Write the recipes in the floor's file in `levels/.../`: `OutsideRecipes`, `CellarRecipes`, `FirstFloorRecipes`,
   `SecondFloorRecipes`, `ThirdFloorRecipes`, `FourthFloorRecipes`, `RoyalFloorRecipes` or `TowerRecipes` (one `case` per
   level; a new floor gets a new file, and `Recipe.designed(n)` sends its levels there).
   Before building, `LevelsCli plan FROM TO` estimates each room's difficulty from its recipes (from levels
   already built with the same kind of recipe, usually within about 0.3), so the ramp can be set on paper and
   the levels built once.
2. A whole floor: push the branch with the new recipes, then build on GitHub's machines in parallel with the
   "Build levels" workflow (`gh workflow run build-levels.yml --ref BRANCH -f from=501 -f to=650`), download its
   `levels` artifact (`gh run download RUN -n levels -D data`) and commit it. By default it builds then arranges
   (`LevelsCli pool`: several levels per slot, each on its own; `LevelsCli arrange`: one per slot so every rule
   holds, picked by a solver). A slot whose recipe is slow falls back to simpler versions of it (`Recipe.simpler`:
   no decoys, no turn tile, no walls, one fewer to place) and arrange lists the levels it took from a simpler recipe
   (`data/recipe-steps.txt`, which `Recipe.forLevel` applies, so commit it with the levels). If arrange says a level
   can't be filled or a stretch can't be arranged, change a recipe there or pool those slots again (locally: `pool N N --dir DIR`, then `arrange FROM TO --dir DIR --write`). A few levels at a time, build the levels with `tools/levels/build.sh FROM TO` (from the repo root, in Git Bash on Windows)
   after `mvn -q -pl levels -am package -DskipTests`. It first does a quick dry run (`LevelsCli probe`)
   and stops if any recipe is slow, so change that recipe first (a turn tile on a recipe that is already
   hard, like a moving board with a waiting runner, can take forever). Then it builds each level in
   order and stops after two failed tries on one level instead of grinding on. By hand, one level is:
   `java -cp "engine/target/classes:levels/target/classes:levels/target/lib/*" io.github.mattyhamps.scareamouse.levels.LevelsCli make 651 --candidates 3 --balance 10 --write`
   (on Windows use `;` between the classpath parts; `levels/target/lib` holds the solver library, Choco, that `arrange` uses). If it finds nothing, try `--seed` with another
   number. `make` refuses a level that repeats another one. `make --write` also saves a seed for the builder
   test (`data/builder-seeds.txt`, see `BuilderSeeds`), so ChainBuilderTest starts from it instead of searching (the test checks each recipe still builds a valid level, not
   the same one: `tools/refactor/same_output.sh` is the check that a change builds the same levels);
   commit that file with the levels. For levels built before that, `LevelsCli seeds FROM TO` finds them;
   `seeds N N --replace --rounds 8` swaps a slow seed for a quicker one (the builder test warns about any recipe over two minutes).
3. Give each new level a name that fits its room (every name in the game is different, 20 characters at most so it
   fits on a phone; `node tools/screens/names.js` checks the real header at 360px and 390px).
4. `LevelsCli hard --write` updates `data/hard-levels.json` (the flame marks), then run the tests.
5. A new room also needs its drawings (room-art.json, see `tools/README.md`), a layout in `ROOM_SCENES`
   and a board look in `BOARDS` (`web/src/main/webapp/js/game.js`). The tests check all three.
6. The daily puzzles are made the same way, four weeks at a time, apart from the castle (`data/dailies.json`):
   `LevelsCli daily-plan FROM TO`, then the Build levels workflow with `-f dailies=true`. See `docs/DEVELOPING.md`, "Daily puzzles".

## Looking at the game

`tools/screens/` has scripts that play levels and take screenshots (see `tools/README.md`). Use them to
check work and to show Matt pictures before asking for approval.
