# Developing Pipsqueak

The reference for working on this repo: the full rules, the code layout, how levels are made and checked, and the
level tools. The overview is in the [README](../README.md) and the design in [ARCHITECTURE.md](ARCHITECTURE.md).
The steps for making new levels are in `CLAUDE.md` ("Making levels").

## Rulebook

The physics live in one place, [`Simulator.java`](../engine/src/main/java/io/github/mattyhamps/scareamouse/engine/Simulator.java),
and every part of the project uses that code.

0. **Food chain:** mouse < cat < dog < bear < lion < elephant < mouse. Each animal fears only the
   next one up (and elephants fear mice).
1. **Steps:** every animal moves at most one square per step, all at the same time.
2. **Scared:** if exactly one animal it fears is touching it (side by side, not diagonal), it runs
   straight away from that animal.
3. **Frozen:** if two or more animals it fears are touching it, it doesn't move. It starts running
   again once only one is touching it.
4. **Blocked:** when a running animal's next square holds another animal, it waits and keeps its
   direction, and keeps going if the square clears. It only stops for good at a wall, the castle
   edge, or (for every animal but the mouse) the hole. If two animals would step into the same
   square at the same time, neither moves.
5. **Passing by:** a running animal that ends up beside an animal it fears turns and runs away from it.
6. **The hole:** a square on the board. Only the mouse can go into it, and the mouse getting in
   wins. Every other animal treats it like a wall.
7. **Turn tiles:** an animal that runs onto a turn tile heads the way its chevrons point from then on
   (unless something scares it, as usual). Animals can't be placed on turn tiles.
8. **Mousetraps:** the mouse is caught if it runs onto a set trap, and the run fails. Any other animal
   that runs onto a set trap springs it and keeps going; a sprung trap is harmless for the rest of the
   run (Go resets it). Only running onto a trap counts, not standing next to it. Animals can't be
   placed on traps.

A run ends when the mouse gets into the hole, when the mouse is caught, when nothing moves for a step, or
when the board repeats (an endless loop).

## Project layout

| Folder | What it is |
| --- | --- |
| `engine/` | The rulebook in plain Java, no dependencies. `PhysicsTest` runs every scenario in `physics-fixtures.json`. |
| `levels/` | Level checker, chain builder and random generator (command line). `LevelsTest` checks that every level passes its rules; `ChainBuilderTest` checks every recipe can still be built. |
| `web/` | The game page: `index.html`, its look in `css/game.css` and the game in `js/game.js` (rooms, cards, board, maps). TeaVM compiles the engine to `js/engine.js`; the page only draws and animates. |
| `data/levels.json` | All 1100 levels, one per line. |
| `.github/workflows/ci.yml` | On every push: build, run all tests, check the compiled JavaScript, publish to GitHub Pages. |

## Building

Java 21 and Maven:

```sh
mvn verify                                        # build, test, compile the engine to JS
mvn verify -Dbuilder.tests.excluded=none          # also check every kind of recipe can still be built (slow)
node web/test/check-engine.js web/target/site/js/engine.js   # check the compiled engine (Node 22)
cd web/target/site && python3 -m http.server      # play locally at http://localhost:8000
```

## Level rules

Every level must pass these checks (`LevelChecker`, numbers per level in `LevelRules`):

- Pressing Go with nothing placed doesn't win.
- At most 2–3 solutions (most levels have exactly one).
- **No shortcuts:** in every solution, other animals start running before the mouse does.
- **No clutter:** every animal and wall affects the puzzle. Remove any one and either the solution
  breaks or the puzzle gets easier (so blockers and pinning animals count, decorations don't).
- Every animal in your hand is needed, and you never place a mouse.
- **Board size grows as you go:** the Meadow is 7×7, the Orchard 8×8, the Stables 9×9, and from the Moat bridge (61)
  on they are 10×10 (`Recipe.sizeForLevel`). Boards bigger than
  7×7 get a thinner castle wall on screen so the squares stay easy to tap.

## How levels are made

- **Levels 4–60:** random layouts, kept only if they pass the checker (`LevelGenerator`).
- **Levels 61+:** designed by `ChainBuilder` from a `Recipe`. It builds the chain forward from your
  first animal, one link at a time, running the simulator after every placement to confirm the new
  link gets scared at the right moment and that nothing moves before you place anything. It makes
  several candidates, keeps those that pass the checker, and picks the most interesting by
  `Interest` (chain length, tricks used, turns, how far your animals are from the mouse).

  The builder is split by job. `ChainBuilder` holds the search (`find`) and the plan of each level (`build`);
  the rest is in `Draft` (the level under construction and the checks every part shares), `Step` (one planned
  link), `ChainSteps` (placing each link), `MouseAndHole` (the end of the chain), `BlockingTricks` (lane blocker,
  stop, pin, standoff), `HandTricks` (sandwich, traffic jam, take off the board), `Decoys` (decoy, red herring)
  and `ClosingOff` (walls, mousetraps and the springer that make the answer the only one). One random-number
  source (`Rng`) is passed through every call, so the same seed always gives the same levels. The builder test
  (`ChainBuilderTest`) checks each kind of recipe still builds a valid level, starting from its saved seed;
  `tools/refactor/same_output.sh` checks that a change builds the same levels as main, byte for byte. A saved seed
  that takes thousands of candidates makes its recipe slow in the test (minutes, and CI's builder jobs uneven). The
  test warns about any recipe over two minutes of CPU time, naming it, and `LevelsCli seeds N N --replace --rounds 8`
  swaps in a quicker seed (it keeps whichever takes the fewest candidates).

Tricks a recipe can ask for:

| Trick | What happens |
| --- | --- |
| Long chain | Elephant → lion → bear → dog → cat → mouse. |
| Freeze and release | An animal starts pinned between two predators; the chain pulls one away and it bolts. |
| Waiting runner | An animal is already scared but stuck behind another; it takes off when the blocker moves. |
| Clear the path | Animals sit between the mouse and the hole; each needs its own chain (one more animal in your hand). |
| Wrap-around | The mouse runs first, scares an elephant, and the chain comes all the way back for it. |

**Already-moving levels** (from level 101, about half of each batch) put the first animal of the
chain on the board, so the board starts moving by itself when you press Go. Your animals steer it
instead of starting it:

| Move | What you do |
| --- | --- |
| Swerve | Place an animal a runner fears beside its path, so it turns the right way. |
| Catch | A chain link is missing from the board; place it where a runner passes so it carries the chain on. |
| Stop | Place an animal in a runner's path to halt it before it scares a "spoiler" that would ruin the run. |

**Walls** (from the Kitchens, level 171): recipes can ask for 2–4 walls. Some stop a runner on the
right square before it reaches a spoiler; the rest close off squares that would give a second,
easier solution. Like every board piece, each wall has to matter to the puzzle.

Each castle room also tints the board (floor, stone and wall look) so it fits the room; in the
Kitchens the walls are drawn as counters, in the Library and Study as bookshelves, in the Great hall as banquet
tables, in the Ballroom as marble pillars and in the Gallery as statues, in the Chapel as pews, in the Secret passage as rock, in the Map room as map tables and in the Armory as weapon racks (from the Library on, only about 1 level
in 5 has walls). The Second floor (351–500, the first 10×10 boards) eases in with the Chapel, has rock walls in most Secret passage levels, then gets harder through the Map room and Armory to its boss at 500. The First floor gets harder room by room: the Great hall is about as hard as the Study, the
Ballroom and Gallery use more two-animal moves and more blockers, and level 350 is its boss. The Third floor (501–650: Guard room, Toy room, Hall of mirrors, Bathhouse, Trophy room) brings in turn tiles: 501–515 ramp up slowly (one animal and a short chain through one turn, then a second animal, then a trick), then each level reuses the recipe of the level 150 before it, so the floor is about as hard as the Second floor, with a turn tile in about 1 level in 6 or 7. Walls behave the same whatever they look like, so a room's new wall drawing (crates, toy blocks, potted palms, wash tubs, trophy stands) gets no tip or card. The Fourth floor (651–800: Treasury, Music room, Sewing room, Guest bedrooms, Clock tower) has nothing new to learn: each level reuses the Second floor's recipe from 300 levels before, so it's about as hard again, with a turn tile in about 1 level in 6 or 7 in other places than the Third floor's. Its walls are treasure chests, drums, thread spools, travelling trunks and gears. **No two levels may be the same puzzle**, counting mirror images and turned boards: the level maker refuses to save a repeat (`Duplicates`) and `LevelsTest` checks the whole set.

Recipes are mixed through each batch of ten rather than grouped.

**The castle map.** Levels are grouped into rooms, and rooms into areas: the Outside (Meadow,
Orchard, Stables, Moat bridge, Gate: 1–100), then in through the Cellars (Storeroom, Wine cellar,
Dungeon, Kitchens: 101–200), then up the castle's floors (First floor: Library, Study, Great hall,
Ballroom, Gallery: 201–350; and so on up to the Tower top, levels 1076–1100). The level picker opens at your room; from there you can go back to
the floor plan or to the whole castle. The last level of each area is its boss (`Recipe.BOSSES`).
Rooms and areas are listed in `ROOMS` and `AREAS` in `js/game.js`. Each room's map is one flat
drawing: the back wall with the door out at the top, then the floor, with the road winding up from the
bottom. The drawings (each room's back wall and every piece of furniture) are in `room-art.json`; each
room's floor, road shape, road material and furniture list are in `ROOM_SCENES`, and furniture is
placed wherever it fits clear of the road. Levels sit an even step apart along the road; when a tight bend
would bring two closer than a spot's width, `roomLayout` re-spaces that room's levels (or lengthens the
room), and `node tools/screens/spots.js` checks every room. **Every room's drawing ships with its levels:** when you add
levels to a new room, add its back wall to `room-art.json`, its layout to `ROOM_SCENES` and its board
look to `BOARDS` in the same change. `LevelsTest` fails if a room has levels but is missing any of them.
When you clear a room, its door opens and the mouse travels to the next room: along the corridor on
the floor plan, or, when the next room is on a new floor, first up the castle map and then in from the
stairs. Then the new room opens with the mouse walking in to its first level. A tap skips ahead.
On a room's map, tapping a level picks it (a gold ring) and shows a "Level N" button next to Close;
that button opens the level.

**Turn tiles** (planned for the Third floor, then used sparingly): a recipe can ask for turn tiles with
`withTurnTiles(n)`. The builder puts the tile on a runner's path and builds the next link beside the new
stretch, so the tile is always needed (`LevelChecker` also treats an unneeded tile as clutter). On the
board they are drawn as a blue painted space with chevrons, which flashes when it turns an animal.
Levels only carry a `turns` list (`[x, y, dir]`, dir 0 up, 1 right, 2 down, 3 left) when they have
tiles, so older levels are unchanged. Adding `?lab` to the game's address swaps in the test levels
in `web/src/main/webapp/turn-lab.json` over the levels with the same numbers (each is named "Test <number>"); the
prototype that made them is gone now that turn tiles are in the real levels.

**Mousetraps** (Royal floor, from 801): levels carry a `traps` list (`[x, y]`) only when they have
traps. The engine reports which traps were sprung on each step (`snaps`) and whether the mouse was
caught (`caught`). A recipe asks for them two ways. `withTraps(min, max)`: traps close off the other
solutions, preferring squares where those solutions' mice would run, so the mouse has to be steered
around them (this needs a recipe that has a few other solutions to close off, like a moving level with
one CATCH or STOP, or a lane blocker). `withSpringTraps(n)`: a trap goes on the intended mouse's way and
you get one more animal, which has to go where the chain scares it across the trap first. On the board a
trap is a snap trap with a big wedge of cheese; when it springs it snaps with stars, and a sprung one is
faded with no cheese. A caught mouse gets the bar on its tail and "The mouse got caught!". `MousetrapLevels`
builds twelve test levels (801–812: two with only the mouse and cats, then steer-around, then spring) into `web/src/main/webapp/trap-lab.json`; add `?lab=trap-lab` to the
address to play them.

**Trapdoors** (Towers and roof, from 951): levels carry a `trapdoors` list (`[x, y]`, none or one pair) only
when they have them. Rule 9 in the engine: an animal (the mouse too) that runs onto a trapdoor drops through
and comes out of the other one in the same step, still heading the same way; if anything is standing on
either trapdoor it waits, as behind any animal. The engine reports who dropped through on each step
(`drops`), and the game shows it: the animal shrinks into the first trapdoor, both trapdoors flash, and it
grows back out of the other. On the board a trapdoor is an open wooden hatch with stone steps going down.
A recipe asks for one with `withTrapdoors(1)`: the first trapdoor goes on a runner's path and its partner
somewhere with room to run on, and the next link (or the mouse) waits along the stretch after it; the level
maker throws away any level that wins without the trapdoors. Level 951 is made by hand like level 1
(`TrapdoorLevels.intro`, through `LevelsCli make 951`): one cat, and the trapdoors take the mouse under a
mousetrap. The checker skips its clutter rule for it (`LevelRules.teaching`), since the trap is there to show
the idea. `TrapdoorLevels` builds eleven test levels (951–961) into `web/src/main/webapp/trapdoor-lab.json`; add
`?lab=trapdoor-lab` to the address to play them.

**Techniques for the harder castle** (`docs/HARDER_CASTLE.md`). Recipes can also ask for:
- `withPlaced(PIN)`, **freeze on purpose:** a spoiler beside a runner's path, its way out blocked; you place an
  animal it fears beside it, so when the runner passes it's touched by two and freezes instead of bolting.
- `withPlaced(STANDOFF)`, **a standoff on purpose:** you place an animal next to one it fears on the board, so it
  runs off and reaches a square on a runner's way on the same step as the runner; neither moves (rule 4). The
  "Standoff!" card (`STANDOFF_CARD`) shows on the first level that needs one (`STANDOFF_AT`).
  `withMoves(PIN)` / `withMoves(STANDOFF)` do the same in an already-moving level.
- `withMouseTurns(n)`: the mouse turns n times on its way to the hole, swerving away from cats beside its run.
- `Recipe(..., FREEZE_RELEASE, WAITING_RUNNER)`: both tricks in one chain; in a short chain they share a link
  (the animal the freeze releases is the blocker the waiting runner is stuck behind).
- `withHerrings(h, d)`: **red herrings** (board animals that look as if they matter but play no part) and **decoy
  starts** (an animal your first animal could set off, starting a chain that goes nowhere). The checker allows
  exactly that many board animals to play no part (`LevelRules.withHerrings`); the solution must still be unique.

Closing off other solutions with walls or mousetraps now also closes off **shortcuts** (a win with fewer
animals, which would make one of yours unneeded), smallest first. That's what usually spoiled levels with many
animals or with missing links put back. **Repeat limits:** `LevelsCli make` marks down candidates that repeat
the puzzle style of the 8 levels before or a headline trick of the 3 before (`VarietyRules.repeatPenalty`), and
`techniques --limits` lists where each room breaks the limits. Rooms in `VarietyRules.REBUILT_ROOMS` are held to
them by `TechniquesTest`. `Techniques` tags each level; `VarietyRules` holds the repeat limits, the pattern rules
and how alike two levels look; `Rooms` reads the rooms and floors from the game script; `TechniquesReport` is the
`techniques` report.

The command line, `LevelsCli`, reads the options and runs `audit`, `check` and `hard` itself; the other commands are
in `MakeCommand` (`make`, `probe`, `pool`, `arrange`), `PlanCommand` (`plan`), `ReportCommands` (`techniques`,
`trial`) and `BuilderSeeds` (`seeds`, next to the seeds file it writes).

**The plan for the rest of the castle** (all 10×10, each floor about as hard as the one before, with a mix
of easier and harder levels, flames on the toughest and a boss at the end):

| Floor | Levels | Rooms | New board piece |
|---|---|---|---|
| Third floor | 501–650 | Guard room, Toy room, Hall of mirrors, Bathhouse, Trophy room | Turn tiles (501), then about 1 level in 6 or 7 |
| Fourth floor | 651–800 | Treasury, Music room, Sewing room, Guest bedrooms, Clock tower | None; turn tiles in about 1 level in 6 or 7 |
| Royal floor | 801–950 | Royal chambers, Wardrobe, Sitting room, Tower stairs, Throne room | Mousetraps (801): the mouse is caught if it runs onto one; any other animal springs it safely |
| Towers and roof | 951–1075 | Battlements, Aviary, Watchtower, Belfry, Crown vault (25 levels each, so every room ends on a 5 or a 0) | Trapdoors (951): run into one, come out of its partner |
| Tower top | 1076–1100 | Tower top (the open roof at night) | None; everything together, walls back in about 1 level in 5. The finale: a card after 1100 says you reached the top, and its door leads beyond the castle |

Past 1100 the story goes on beyond the castle (the rooms are called East wing 1, 2 and so on for now, in `js/game.js`): a mix of everything, moving the story along. Each new piece
comes in at the start of a room, with a card and a few easy levels, then shows up more rarely.

**No emoji.** Everything in the game is drawn: animals (`ART`), icons (`ICONS`) and rooms
(`room-art.json`). `LevelsTest` fails if an emoji appears in the page, its stylesheet or script, `room-art.json` or the levels.

**Extra-hard levels.** The 10 hardest levels of each floor are marked with a flame (on the map, by the level
number and in its tip). It pays 1 cheese like any other level. `Difficulty` scores how hard a level is to solve: more animals
to place, placements that touch nothing on the board, tricks, a long chain, walls, turn tiles and traps. The
hardest of each floor, not counting the boss, get the flame; from 801 on, no two flames sit within 4 levels of
each other (the next hardest is taken instead). `LevelsCli hard --write` saves the list to
`data/hard-levels.json`, and `LevelsTest` fails if the list is out of date, so run it after changing levels.

**Hints and cheese.** Tap one of your animals (in the tray or on the board), then press Hint. Its first
hint costs 3 cheese and shades the 3×3 patch it goes in; its second costs 3 more and lights up its exact
square. If the animal is already on its right square, the hint confirms that instead, for the same
price, and that animal needs no more hints. Tapping a placed animal picks it; tapping it again sends
it back to the tray. Cheese is scarce: you earn 1 the first time you solve a level with no hints (3 on a
boss level, nothing if you used a hint) and 2 for clearing a room. New players start with 0. Hints
you've bought stay bought for that level.

Level tools:

```sh
./scripts/levels.sh audit             # check all levels
./scripts/levels.sh check 30          # explain one level
./scripts/levels.sh make 30 --write   # make a new level 30 (designed if it has a recipe) and save it
./scripts/levels.sh make 71 --name "Some Name" --write   # add a new level at the end
./scripts/levels.sh techniques --from 201  # which techniques each room's solutions use (stop, swerve, catch, ...)
./scripts/levels.sh techniques 1011        # the techniques of one level
./scripts/levels.sh trial --timeout 90     # dry run: try to build new kinds of puzzle (4 and 5 animals, new techniques)
```

**Four and five animals.** Checking a level means finding every winning placement, and trying every square
for every animal stops being possible past 3 animals (about 48 million placements for 4 different animals, 4
billion for 5). For hands of 4 or more, `FrontierSearch` only tries squares the run actually reaches, adding
your animals in the order they are first touched; it finds the same placements (`FrontierSearchTest` compares
it with the full search). Smaller hands still use the full search.

If you change the rules in `Simulator` or the builder, run `mvn verify -Dbuilder.tests.excluded=none`
(the build does this automatically when those files change): the physics tests show what changed and
`LevelsTest` lists any level that no longer passes. Regenerate those with `make N --write`.

**Daily puzzles.** One full 10x10 puzzle a day, the same for everyone, easiest on Monday and hardest on Sunday
(`DailyRecipes`). They are kept apart from the castle, in `data/dailies.json` in weekday order (daily 1 is a Monday), so
the game can start Daily #1 on any date. Each daily reuses the recipe of a castle level that scored about as hard as its
weekday should be (`Difficulty`): Monday like the Cellars (16), Tuesday the First floor (17.5), Wednesday the Second
floor (19.5), Thursday the Third and Fourth floors (21), Friday the Royal floor and Tower stairs (22), Saturday the Towers
(23.5) and Sunday the flame levels (25). Recipes with a tip, lessons and breathers are never used, so a daily can use any
piece but never brings one in. They are made four weeks (28) at a time (Matt, 9 December 2026):

1. `LevelsCli daily-plan FROM TO` picks each daily's castle recipe and saves it to `data/daily-recipes.txt`.
2. Push the branch and build them with the Build levels workflow's `dailies` option
   (`gh workflow run build-levels.yml --ref BRANCH -f dailies=true -f from=29 -f to=56`): each machine builds several
   levels for its dailies (`daily-pool`, falling back to simpler recipes when slow, like the castle), then
   `daily-arrange` picks one per daily, the closest to its weekday's score and unlike the days before. Several
   batches can go in one run (29-84 was one run of 56), which also keeps them from repeating each other.
3. Download the `dailies` artifact (`gh run download RUN -n dailies -D data`) and commit `dailies.json` and
   `daily-recipes.txt`.

`DailiesTest` checks every daily passes its recipe's rules, none repeats a castle level or another daily (mirrors and
turns included), they come 28 at a time, each is within 2 of its weekday's score, and on average each weekday is harder
than the day before. The castle's files are never touched.

In the game (`js/game.js`, "The daily puzzle"), Daily #N is the puzzle of the day `DAILY_ONE` + N - 1, local time, so
`DAILY_ONE` must be a Monday (launch day, 28 December 2026). Its progress is saved by the puzzle's layout (`cm_daily`)
and the streak in `cm_streak` (`{ n, last, one }`: n days played in a row, the last one daily number `last`, counted from
the Daily #1 in `one`; saved progress counted from another Daily #1 starts the log again, `anchorDaily`). A day counts
for the streak once one run of its puzzle ends, solved or not; solving gives 1 cheese, or 2 from the third day of a
streak (`dailyCheese`). A second count, the solving streak (`cm_solve_streak`, the same shape), counts days solved in a
row: a day played but not solved or a missed day ends it, a streak saver keeps it, and archive puzzles don't count. The
player never sees it; its best ever (`cm_solve_best`) drives the streak achievements, so they stay about solving. Old
saves start it from the streak and its best from `cm_streak_best`. The app's last daily sets when the next batch must
ship: see `docs/STATUS.md`, "Next".
In developer mode `?day=YYYY-MM-DD` plays as if it were that day (`tools/screens/common.js`, `openHomeOn`).

## Look and feel

The game is drawn in a flat medieval style: flat two-tone colours, no outlines and no gradients,
with each thing's darker tone below or to its right as if lit from the top-left. The palette and the
two fonts are CSS variables at the top of the "Flat medieval style" block in `css/game.css`:
`--font-title` (Almendra, for titles) and `--font-body` (Fredoka, for everything else). Change a
font or a colour there and the whole game follows.

## Contributing

Work on a branch and open a pull request into `main`. On every pull request CI builds, runs every
test, checks the compiled engine and publishes a **preview** at
`https://mattyhamps.github.io/scare-a-mouse/pr-preview/pr-<number>/` (a bot comments the link).
Play the preview before merging; its progress is stored separately from the live game. Merging to
`main` publishes the live site, and closing a pull request removes its preview.

Both the live site and the previews are folders on the `gh-pages` branch
(Settings → Pages → Deploy from a branch: `gh-pages`, `/ (root)`).
