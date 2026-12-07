# History

The full record of what was built, in the order it happened, and the notes behind it. Moved here from
`docs/STATUS.md` on 7 December 2026, which now keeps only where things stand, what is next and the open
decisions. Read this only when you need the background to something; add new history here only if it is worth
keeping.

## Done

- Levels 1–800: the Outside (1–100), Cellars (101–200), First floor (201–350), Second floor (351–500),
  Third floor (501–650: Guard room, Toy room, Hall of mirrors, Bathhouse, Trophy room) and Fourth floor
  (651–800: Treasury, Music room, Sewing room, Guest bedrooms, Clock tower), all with drawn rooms, a
  castle map, bosses, flames on the hardest levels (2 cheese), hints bought per animal with cheese, and
  the mouse travelling between rooms when you clear one.
- Levels 801–950, the whole Royal floor (five rooms and its boss), with mousetraps (see below).
- Levels 951–1100, the whole Towers and roof (six rooms, the floor's boss at 1075 and the castle's last boss
  at 1100), with trapdoors (see below). The castle is finished: a finale card after 1100.
- Turn tiles (blue painted space with chevrons that flashes when it turns an animal) come in at 501 with a
  card and a slow ramp, then appear in about 1 level in 6 or 7. Adding `?lab` to the address loads test
  puzzles from turn-lab.json.
- No repeated puzzles: the level maker refuses a repeat (mirror images and turned boards count) and a test
  checks the whole game. 13 older repeats were rebuilt.
- The Fourth floor: five rooms drawn (`tools/art/gen24.py`, `export_fourth.py`), each with its own floor,
  path and path shape: Treasury (green vault, cream runner, key pattern), Music room (plum, piano keys, a
  bobbing tune), Sewing room (gingham, tape measure, zigzag stitching), Guest bedrooms (blue carpet,
  striped runner, bays to each side), Clock tower (planks, iron catwalk, pendulum swings). Board walls
  are chests, drums, thread spools, trunks and gears. The levels reuse the Second floor's recipes, with
  turn tiles in about 1 in 6 or 7 and walls in 6 levels per room (`Recipe.FOURTH_FLOOR_WALLS`).
- Level spots on the room maps never overlap: `roomLayout` re-spaces a room's spots when two would sit
  closer than 48 room units (a spot is about 42 wide), and leaves other rooms' layouts as they were.
  `node tools/screens/spots.js` measures every room.
- Building levels: `LevelsCli probe` is a quick dry run of a batch's recipes, and `tools/levels/build.sh`
  runs it first, then builds in order and stops after two failed tries on a level.
- A quicker simulator (30 November 2026): profiling the level maker showed almost all its time is the checker playing
  out boards, and about half of that was building a text key every step to spot endless loops. The key is now a
  compact exact one, and two animals heading for one square are found without a map. Same results (the same level
  turns up on the same try), about 1.7-2x faster level checks.
- The Build levels workflow gives each machine whole rooms (1 December 2026, `LevelsCli shards`): a machine
  starting in the middle of a room couldn't see the room's new levels before it, so the room rules (the repeat limits
  and the new pattern rules) could break where one machine's share met the next. Now at most one machine per room (a
  floor of 5 rooms uses 5 machines, each building 20-40 levels in order), so a floor takes longer, roughly an hour,
  but every room keeps its rules. Still left: the first levels of a room are compared with the old levels of the room
  before ("prefer different" and the style rule look 8 levels back), which only nudges the choice.
- The First floor (201-350) rebuilt with the pattern rules (2-3 December 2026), built then arranged: mostly 6
  levels pooled per slot, then the solver picked one per slot in seconds (the old search gave up after 3 hours).
  14 four-animal slots became pattern recipes (their 4-animal recipes move up the castle, to the Third floor on), and
  259 and 260 changed (259 a double scare, 260 the long way home: 263 always shows an escort, which squeezed both out).
  Every level but the breathers shows a pattern; ping-pong and perfect timing each sit at the 60 allowed, wrong end
  first at 25, the other rare patterns 4-20. Rooms average 17.4, 17.2, 17.9, 18.0, 18.6 (Kitchens 18.1, Chapel 19.2):
  the Study dips 0.2 below the Library, since the arranger keeps each slot's recipe but not its exact score (fine, Matt). 10 flames
  (219, 229, 236, 273, 279, 302, 321, 325, 329, 333). Levels keep their slot's name and tip. Pool size: the arranger
  took a pool's 1st level 77 times and its 5th-7th 17 times; cut to 4 per slot the floor can't be arranged (266 has
  nothing that fits), cut to 5 the solver finds nothing in 2 minutes, so 6 per slot stays.
- Gentle patterns in the Outside (7 December 2026, Matt): the plan was about 8 Outside levels remade as gentle versions
  of the new patterns, but the Outside already showed 9 of the 13 by itself (ping-pong in 7 levels, wrong end first in
  14 before 61, twins, conga line, the long way home, perfect timing, the bodyguard, escort, parked by a wall). So only
  the 4 it never showed were made, each keeping its slot and name: 63 Lily Pads (a melting wall, 2 to place, 12.0),
  75 Mossy Pilings (passing by, 2 to place, 7.0), 80 Over the Moat (a traffic jam, 3 to place, 17.0; the end of the
  Moat bridge, not the warm-up at 81, which a jam would have taken from 7.0 to 17.0) and 92 Crossed Spears (a
  sandwich, 3 to place, 17.5). The flames are unchanged (80 and 92 stay among the Outside's hardest).
- Interface fixes from the Towers playtest (7 December 2026, Matt): placing an animal no longer picks the next one in
  your tray (you pick each one yourself; tapping the board with nothing picked says "Pick an animal from your tray
  first", and a square a hint has shown still takes its animal); the "Instant replay" label covers the tip box exactly,
  its bottom ledge too (the tip box's light ledge peeked out under it); messages on the board wrap instead of running
  off a phone's screen, stay up longer the more they say (2.5 seconds plus a little per letter, at most 8) and close
  on a tap anywhere (the tap still does what it would have; a level's pop-up card still shows every time); and the
  Tower top on the castle map opens once it's reached (always in developer mode): its
  window lights up, the padlock goes, and it gets a label like the floors (before, it was drawn locked whatever
  happened).
- The "Instant replay" label sits over the tip box during a replay, not over the board (6 December 2026; Matt: on a
  phone it hid the board's top row).
- The Fourth floor (651-800) rebuilt with the pattern rules (5 December 2026), built on GitHub then arranged. Matt: no
  aiming at a particular score, since that cuts variety and the score misses things that make a puzzle hard (decoys,
  the placed hold before 352); the numbers only catch a room that's clearly too easy. The Third floor's recipes one
  floor up, with about 50 swapped for newer kinds (lions already moving or with blockers, elephants with blockers, cat
  wrap-arounds with a catch). 92 levels with 4 to place, 58 with 3 or fewer; turn tiles in 31, walls in 31. Rooms
  average 20.6 (Treasury), 20.6 (Music room), 19.5 (Sewing room), 20.5 (Guest bedrooms), 20.4 (Clock tower): about
  the Third floor's middle rooms, below its Trophy room (22.0). Ping-pong and perfect timing at the 65 allowed, wrong
  end first 18, escort 12, double scare 11, wrap-around 10, the others 2-9. 10 flames (653, 662, 698, 704, 706, 727,
  737, 747, 763, 791). Levels keep their slot's name and tip.
  - Matt played a sample of 8: the flames are hard in a good way, the easiest ones (720, 778) are not too easy, and
    714 felt only slightly easier than 653 although it scores 8 lower. The boss was the easiest of the 8, so 800 and
    790 swapped puzzles and recipes (each keeps its name): the boss is now the very hard elephant level with walls
    and a red herring.
  - 10 levels came from a simpler recipe than planned: 672, 757, 778, 788, 797 with one fewer to place, 719 without
    its turn tile, 737, 743, 770, 795 without turn tile and walls (`data/recipe-steps.txt`).
  - The first arrange found three pairs of slots that always make the same pattern close together (722 and 725
    wrap-around, 767 and 768 bodyguard, 778 and 780 escort): 722, 767 and 780 changed and were pooled again locally.
  - Slow recipes fall back on their own (Matt): a slot with fewer than 3 levels after half its time tries a simpler
    version of its recipe (`Recipe.simpler`: no decoys or herrings, then no turn tile, then no walls, then one fewer
    to place), so a slow recipe fills its slot instead of leaving it empty, and no probe is needed first. `arrange`
    lists the levels it picked from a simpler recipe and `--write` saves their steps in `data/recipe-steps.txt`, which
    `Recipe.forLevel` applies (`Recipe.planned` is the recipe as written). The probe was also too strict: 656 and 657,
    "slow" in it, pooled 7 and 6 levels in 83 and 124 seconds.
- The Royal floor (812-950) rebuilt with the pattern rules (6 December 2026), built on GitHub then arranged locally.
  The mousetrap lessons 801-811 are unchanged and marked as lessons (no variety rules on them). The rest are the
  Fourth floor's recipes one floor up with mousetraps in about 1 in 4 and turn tiles in about 1 in 9, some with both (33 levels
  with a trap, 15 with a turn tile, 5 with both, after the fallbacks; 48 recipes ask for a trap). Chain starts (Matt: starting with an elephant or a lion gets
  mundane; any animal can start a chain): 72 elephant or lion, 26 dog (15 of them breathers), 21 bear and 20 cat
  wrap-arounds where the mouse runs first, many with an animal caught mid-chain. Rooms average 14.9 (Royal chambers,
  with the lessons), 18.3 (Wardrobe), 18.8 (Sitting room), 19.3 (Tower stairs), 19.0 (Throne room), a little below
  the Fourth floor (about 20.5); the score barely counts mousetraps. 10 flames (816, 821, 832, 842, 849, 856, 886,
  899, 917, 922). The boss 950 is the Fourth floor boss's recipe (4 to place, walls, a red herring) with mousetraps
  (score 27.0).
  - Matt played a sample of 8 from the first build (his verdicts are in `docs/PLAYTESTS.md`): the floor felt a step
    easier than the Fourth, the dog breathers (2 to place) were very easy, two of three trap levels didn't need
    their trap, and the boss wasn't a boss. So: every mousetrap must change the puzzle, now also when pooling (the
    intended run needs it, or it stops a wrong try that wins without it; before, a trap anything ran into counted,
    and only `make` checked; `TrapsMatterTest`), one more to place in the dog breathers, the swerving bears and the
    cat starts (89 of 139 planned with 4 to place, the Fourth floor has 97 of 150), and the boss without mousetraps
    (with them it only built with everything dropped; it has them again now, see below). 29 levels came from a simpler recipe
    (`data/recipe-steps.txt`), mostly one fewer to place or no mousetraps.
  - Matt's second and third samples: 849 was hard; 890's trap still didn't matter, even when it stopped a near miss
    (the solution with one animal moved: there, only the dog moved to the far side of the board); 879 ("perfect
    difficulty") and the boss with a mousetrap ("not super difficult, but very fun") had traps that, taken away, let
    12 or more other answers win. So a mousetrap now counts if the intended run needs it (875's, to spring) or if it
    stops at least 10 other answers (`TrapLab.ANSWERS_STOPPED`, `trapsDoTheirJob`); the rule matches all of Matt's
    verdicts. The level maker drops a candidate whose traps don't all count (`ChainBuilder.candidate`). Traps were
    added to 18 more slots (829, 852, 860, 879, 893, 936, 948, the boss, then 819, 825, 843, 866, 873, 886, 910, 919,
    927, 942); two GitHub builds gave 35 slots a trap level that counts, and 33 kept one after arranging (840 and 852
    lost theirs to wrap-around and escort clashes). Earlier floors' trap levels weren't checked against the rule
    (TrapsMatterTest covers 812-950).
  - What doesn't build: a dog start with a catch or a waiting runner, and a bear start with a waiting runner (nothing
    in 900 seconds). A dog start is short (dog, cat, mouse), so there's no room for a catch.
  - A trap to spring often forces a bodyguard: 863/864 and 929/930 had one in every level, so 864 and 930 have plain
    mousetraps. 888 is an elephant level (a cat start there left 890 nothing to go with it).
  - The level maker falls back with a new step, no mousetraps (after no turn tile, before no walls).
- The Towers and Tower top (957-1100) rebuilt with the pattern rules (7 December 2026), built on GitHub then arranged
  locally. The trapdoor lessons 951-956 are unchanged and marked as lessons (951 is made by hand,
  `Techniques.HAND_MADE_LESSONS`). The rest are the Royal floor's recipes one floor up (Matt's choices): trapdoors in
  about 1 in 4 (42 slots, never on breathers or cat starts), mousetraps in about 1 in 5, turn tiles in about 1 in 4 (40
  recipes; Matt wanted them closer to the floor below than 1 in 9), no walls until the Tower top (5 wall recipes there),
  chain starts a little over half elephant or lion (41 elephant, 37 lion, 20 bear, 26 dog, 20 cat). Both bosses have 4
  to place and a trapdoor; 1100 also has walls and a trap to spring. Rooms average 16.5 (Battlements, with the
  lessons), 19.4 (Aviary), 19.6 (Watchtower), 21.5 (Belfry), 20.6 (Crown vault), 20.6 (Tower top), a little above the
  Royal floor (the Belfry, with 21 of 25 levels at 4 to place, sits highest). 10 flames (957, 979, 1018, 1023, 1038,
  1052, 1059, 1070, 1078, 1088). The 15 dog breathers have 4 to place (Matt: 1015 with 3 was very easy, too easy
  this late); they now score 14.0-21.5 instead of about 10. The pattern rules and
  TrapsMatterTest now cover these floors too. Matt played 1031 (a trap to steer around): "amazing".
  - After arranging: 42 levels with a trapdoor, 35 with a turn tile, 28 with a mousetrap (about 1 in 5, as Matt
    wanted), walls in 3 Tower top levels (1080, 1099, 1100; 5 planned). 23 levels came from a simpler recipe
    (`data/recipe-steps.txt`).
  - Why mousetraps to steer around rarely build: every trap that counts stops far more than 10 answers (55 to 200+;
    1031's stops 200+), so lowering the bar would only let in weak ones like 890's. The trouble is the board: the level
    maker makes it almost unique before the trap goes in (on 958, 91% of boards had fewer than 10 other answers, so no
    trap could stop 10). A longer build (25 slots, 45 minutes each) found 2 more; taking a board animal away for the trap
    to replace found none; letting busier boards through (more than 25 other answers) found none in 5 minutes. A trap to
    spring always counts, since the run needs it: 12 slots that found nothing switched to one, with 2 to place
    instead of 3 (958, 975, 979, 993, 1010, 1036, 1040, 1060, 1086, 1100) or a lion start instead of a cat or bear (1047,
    1067), and all 12 built as planned. 1075 keeps no mousetrap: a trap to spring there sits 3 levels from 1072's, and
    each forces a bodyguard, which must be 4 apart.
  - 962 is a dog start (815's recipe): as a cat start it made a wrap-around next to 961's, in every level. A dog start
    with a freeze didn't build either.
- GitHub's machines no longer download Maven libraries each (5 December 2026). Maven Central kept refusing them (Too
  Many Requests): two build machines of the Second and Third floors and two CI jobs of #91 failed that way. setup-java's
  cache didn't help, since the site job, first to finish, saved it without the level tools' libraries (Choco, the
  dependency plugin), so every level, builder and build job downloaded those again. Now one `deps` job per workflow
  fills a cache of everything (only when a pom.xml changed, up to 4 tries) and the other jobs restore it and run Maven
  offline (`.github/actions/maven`).
- The Third floor (501-650) rebuilt with the pattern rules (4 December 2026), built then arranged like the floors below.
  501-510 teach the turn tiles (6 with one animal, then 4 easy ones); after that its recipes are the Second floor's
  one floor up, with the 41 slots that went to 3 animals there back at 4, and the First floor's 14 moved 4-animal
  recipes in the Toy room, Hall of mirrors, Bathhouse and Trophy room. 103 levels with 4 to place, 35 with 3, 12 with
  1-2; turn tiles in 42 levels, every 3 or more. Rooms average 15.4 (Guard room, its lessons are easy), 20.6 (Toy
  room), 20.5 (Hall of mirrors), 20.7 (Bathhouse), 22.0 (Trophy room), against `plan`'s 16.7, 20.4, 20.5, 20.6, 21.5.
  Ping-pong and perfect timing at the 65 allowed, wrong end first 19, bodyguard and conga line 12, escort 10, the
  others 1-9. 10 flames (525, 535, 558, 567, 572, 586, 615, 617, 640, 646). Levels keep their slot's name and tip.
  - Lessons of a new board piece (`Recipe.withLesson`, here 501-510) are left out of the variety rules (Matt): a
    one-animal turn-tile level can't help showing wrong end first or the same style as its neighbours.
  - Ping-pong and perfect timing may now each be in 13 in 30 of a floor's levels (65 of 150, was 60): about half the
    Third floor's pooled levels show perfect timing, and no order existed within 60 (none in 30 minutes; 65, 68 and
    75 each arranged within 7). A looser rare-pattern limit didn't help. The floors below are within 60 and keep it.
  - `LevelsCli plan` estimates a turn-tile recipe nobody has built yet from the same recipe without tiles, plus
    about 1.1 a turn tile (measured on 31 built levels).
  - The probe found 13 recipes with walls, herrings or decoys too slow to build at 4 animals; those were stripped,
    7 plain 3-elephant recipes became freeze-release ones, and 527 and 612 changed so they don't clash with 526 and 608.
  - Maven Central refused downloads (Too Many Requests) on some of the 20 build machines: 543 failed every try and was
    pooled locally (fixed since: see the Maven entry above).
- The Second floor (351-500) rebuilt with the pattern rules (3 December 2026), built then arranged like the First floor.
  41 of its 102 four-animal slots became 3-animal ones made harder other ways (Matt: walls, standoffs, catches,
  freeze-release, mouse turns, or a pattern asked for); their 4-animal recipes move up the castle like the First
  floor's. 63 four-animal levels remain (85 with 3, 2 with 2). Every level but the breathers shows a pattern: ping-pong
  and perfect timing each at the 60 allowed, wrong end first at 25, bodyguard 21, escort 19, the others 1-12. Rooms
  average 19.2 (Chapel), 19.3 (Secret passage), 19.2 (Map room), 20.0 (Armory), against 19.2, 19.7, 19.8, 20.3 before:
  fewer 4-animal levels made the middle rooms about 0.4 easier, and the Map room dips 0.1 below the Secret passage (fine, Matt).
  10 flames (351, 352, 357, 362, 379, 409, 465, 479, 490, 492, after the placed hold below). Levels keep their slot's name and tip.
  - The first pool came back with 14 thin or empty slots (4-animal recipes with walls, 30 minutes) and one machine
    that never started (Maven Central said Too Many Requests). Those were pooled again alone with up to an hour; 351,
    383 and 463 were still thin, so their walls were eased.
  - Then no order existed: 29 slots made a bodyguard in every pooled level (25 allowed), several within 3 of each other.
    Two kinds of recipe always make one: an elephant with a stop (the breathers) and a waiting runner with a standoff.
    18 recipes changed (the 8 stop breathers became catch breathers; 400, 421, 436, 443, 490 and 496 another kind; 373
    no longer asks for an escort, since the cat recipe at 370 always has one), then 3 more (415, 452, 459) that were
    squeezed between forced neighbours or repeated 454's style. 15 slots now force a bodyguard.
  - `arrange` now says so first when a pattern is in every pooled level of more slots than the floor allows, or of two
    slots within 3 levels (`Pool.forcedProblem`); before, the solver only named the first slot it couldn't fill, which
    sent the search for a fix the wrong way.
  - The Build levels workflow can re-pool a few slots of a bigger rebuild (`making`: the range being rebuilt, so the
    old levels there don't count against the pattern limits; `arrange: false` skips arranging), and retries Maven once.
- The Cellars (101-200) rebuilt with the pattern rules (1-2 December 2026). 23 recipes ask for a pattern the level
  maker can build on purpose (long way home, parked by a wall, wrong end first, melting wall, conga line, escort,
  bodyguard, double scare) and 3 are traffic jams; the rest show whatever pattern fits (a strict build refuses a level
  with none). A dry run showed asking for one particular pattern was often too slow (60 of 83 recipes found nothing in
  45 s; passing by, twins and sandwich never), so those ask for "any pattern" instead. Sandwich isn't in the Cellars.
  - Building in order kept getting stuck (6 stops), always on a level that needed something the levels before it had
    used up. Four were patterns that always come with a recipe: an escort with every wrap-around, a bodyguard with
    every stop, the long way home whenever the mouse turns twice, and perfect timing with every standoff or traffic
    jam. `Recipe.surePatterns()` lists them and a strict build now keeps them free for the levels that need them. Two
    stand-off levels moved a few places (139 and 142, 151 and 153), 169 lost its standoff (the Dungeon's perfect timing
    was used up), and 195 and 199 changed so they don't repeat the board style just before.
  - The Cellars keep per-room pattern limits (they were built that way); floor-wide limits start with the First floor.
- Build then arrange (2 December 2026, Matt's idea): instead of building a room one level at a time against the
  levels before it, `LevelsCli pool FROM TO --per 6` builds several finished levels for each slot, each on its own,
  and `LevelsCli arrange FROM TO` picks one per slot so every rule holds (room repeat limits, the style rule, the
  pattern rules, no repeats), preferring the most interesting and least alike. The recipes keep their planned order,
  so the ramp and breathers stay put. If no arrangement works it says why (see the solver, below). The Build levels
  workflow does this by default (`method: pool`, slots split evenly over up to 20 machines, `tools/levels/split.py`);
  the old way is `method: rooms`. A machine now stops building in time to save its levels, and only the levels it
  built are merged.
  - First used on the whole Kitchens (171-200). Re-pooling only its tail (189-200) failed: the room's 10 ping-pongs
    (1 in 3) were all in 171-186, and 4-animal levels nearly always show one. So re-pool a whole room (or floor), not
    its end. The boss (200) also lost its catch (Matt): 4 to place plus a freeze, a catch and walls found nothing in
    four tries; 4 to place with a freeze and walls found 6 in an hour. Pool logs say why a slot came back thin
    ("already use up [pattern]" means a rule blocks it, so re-pooling that slot alone won't help).
  - Learned for the First floor: 4-animal slots fill slowly (2-3 levels in 30 minutes, easy slots 6 in minutes), so
    give them more time and spread them over the machines.
- Arrange uses a solver (3 December 2026, Matt): picking one level per slot is a puzzle like a timetable, and the
  search that tried slots in order spent hours on the First floor and gave up (a floor-wide limit only bites long after
  the picks that use it up). `Arranger` hands the whole range to Choco, a pure-Java constraint solver (Google's
  OR-Tools was the first pick, but it has no build for Windows on ARM). The rules come from `Techniques` itself. It
  arranges the First floor's 150 pools in about 2 seconds, then spends the rest of `--seconds` (default 600) on the
  most interesting levels and least alike boards. When there's no order it says why: a level that can't be filled, a
  stretch of levels that can't be arranged together, or the limits that can't all hold. Choco's own search found no
  First floor order in 2 minutes; picking a slot at a time, the slots that failed most first, with restarts, did.
  The command line needs `levels/target/lib/*` on the classpath (Maven copies the solver there).
- The difficulty score counts a placed hold (4 December 2026, Matt found 352 "Holy Water" tough but it had no flame):
  one of your animals goes beside a board animal whose only other fear is already next to it, so it stays frozen
  instead of running, and runs later. The board shows that animal as one that runs at once, so the player has to see
  it mustn't yet; a freeze already on the board shows itself. +3, like a standoff (`Difficulty.placedHold`); about 1
  level in 25 has one. 352 went from 21.5 (36th of 150) to 24.5 and takes 410's flame; 195, 580 and 673 take 131's,
  615's and 774's. "Wrong end first" (25 per floor) stays unscored: it would have moved about 190 levels.
  - Seen while looking: every Second floor flame is a 4-animal level (4 to place is worth 12, 3 is 8), so 3-animal
    levels made harder with tricks rarely reach the flames. Worth watching on the floors above.
- The difficulty score counts chained placements (2 December 2026): a placed animal that only runs because another
  placed animal set off or steered the run that reaches it (Matt needed a hint on 199 "Kitchen Clock", which scored
  like a mid-room level: the placed elephant turns a lion down into the placed bear). 1.5 each, on top of the 3 such an
  animal usually already gets as a blind placement, so about one more animal to place. About a quarter of the castle's
  levels have one. The flames moved on 1-4 levels per floor (`Difficulty.chainedPlacements`).
- Pattern limits count per floor (2 December 2026, Matt), not per room, from the First floor on: a rare pattern in at
  most about 1 in 6 of a floor's levels, ping-pong and perfect timing 1 in 3, the 3-level gap as before. A room may
  lean on a pattern for a while ("a middle ground" of randomness). `Techniques.patternScope` says where they count.
  Later that day Matt raised ping-pong and perfect timing to 2 in 5 (60 of 150): 122 of the First floor's 150 slots can
  show ping-pong and 131 perfect timing, and 50 ran out arranging it (`Techniques.COMMON_PATTERN_SHARE`).
- Pattern rules (1 December 2026, Matt): every castle level but the breathers shows a puzzle pattern; a rare pattern
  is in at most about 1 in 6 of a room's levels and never within 3 levels of itself; ping-pong and perfect timing
  count as patterns but are too common for that, so each is in at most 1 in 3 of a room's levels and may come back to
  back. `make --strict` keeps only candidates that keep them (and keeps the allowance for patterns the room's later
  recipes ask for); `Techniques.patternProblems` lists problems, and a test checks the rooms in
  `Techniques.PATTERN_ROOMS` (none yet: rooms are added as the castle is rebuilt). Breathers are now marked on their
  recipes (`Recipe.withBreather()`) instead of in a comment. No level changes.
  - Today's rooms (101-500, built before the rules): 280 of 355 levels that aren't breathers already show a pattern,
    but ping-pong and perfect timing are in up to 17 of a room's 30 levels (the limit is 10), and wrong end first and
    bodyguard often go over 1 in 6, so a strict build will throw away more candidates than before. `make 103
    --strict` still built in 60 s.
- The level maker prefers boards unlike the ones just before (1 December 2026). When `make` (and the Build levels
  workflow) picks among a level's candidates, `Techniques.likeness` now counts against a candidate for each of the 8
  levels before it (the nearer, the more) that has the same board look (open, a few walls or many), the same animals
  in the hand, or animals on mostly the same squares, and more against a puzzle pattern used within the 3 levels
  before. It is scaled to stay under 10 points (`LIKENESS_CAP`; about 4 on a typical castle level, against Interest
  scores around 61), so it breaks ties between candidates but never beats a clearly more interesting one. Ping-pong
  and perfect timing don't count as patterns here: they're in about 4 levels in 10 and make a level harder, so
  keeping them apart pushed the maker towards easier candidates (review of #83). It only changes which candidate is
  chosen, so no level changes until levels are rebuilt.
  - Known gap: in the Build levels workflow, the first levels of each machine's share are compared with the old
    levels before them, not the newly built ones (like splitting shares at room boundaries, already on the list).
  - Matt's calls: no corridor boards and no scenery walls (walls only where the puzzle needs them, so they can't make
    puzzles easier or get out of hand); open boards come from recipes with no walls. The hole's spot isn't part of it:
    it doesn't make a puzzle feel different (Matt), and asking for the hole in the middle made 4-animal puzzles much
    harder to build (nothing in 7 minutes).
- Recipes can ask for puzzle patterns (30 November 2026): `Recipe.withPatterns(Tag...)` (for example
  `.withPatterns(Tag.PING_PONG)`). The level maker keeps only candidates whose solution shows them, the builder test
  and its saved seeds check them too, the patterns are part of the recipe's kind (`key()`), and LevelsTest checks that
  every level shows the patterns its recipe asks for. No recipe asks for any yet, so no level changes. The dry run
  (`LevelsCli trial`) now asks through the recipe the same way.
- Puzzle patterns tagged (30 November 2026), the first step towards levels that feel distinct (see Next). `Techniques`
  now finds 12 more patterns in a level's solution: ping-pong, perfect timing, melting wall, bodyguard, long way home,
  conga line, passing by (a drive-by: one runner sends two or more off), wrong end first, twins, escort, traffic jam and
  sandwich (unfreeze, the mouse helps, parked by a wall and double scare were already tagged). They don't count toward
  the repeat limits or the difficulty score yet, so no level changes. `TechniquesTest` checks each on an example board
  (`levels/src/test/resources/pattern-examples.json`). `LevelsCli trial --only pattern:` (and `combo:`, `fit:`) is the
  dry run for each.
  - Today, across the 1,100 levels: passing by 8, traffic jam 6, melting wall 10, conga line 31, long way home 39,
    twins 46, escort 132, bodyguard 216, perfect timing 232, wrong end first 232, ping-pong 319, sandwich 0.
  - Dry run (up to 2.5 minutes each): the builder made ping-pong, perfect timing, melting wall, conga line, wrong end
    first, escort, double scare and passing by within seconds to 2 minutes with 3 animals (most with 4 too); bodyguard,
    twins, long way home and parked by a wall with recipes that suit them (a stop, mouse turns or a turn tile, walls).
    Traffic jam and sandwich found nothing: the builder has to be taught them (its standoffs and pins are for good).
- The level maker builds traffic jams, sandwiches and the long way home with the mouse helping on purpose (30 November
  2026; no levels change). Two new recipe moves, each putting two animals in your hand:
  - `Move.JAM`: one link of the chain is yours. Scared off at once, it meets the runner before it at a square on its way
    on the same step, so both wait. Your other animal (scared off at once too) arrives beside it later and sends it off
    sideways to carry the chain on, and the held-up runner carries on its way. Putting your link straight on the meeting
    square doesn't work (the runner passing would send it back), and the builder rules out the other quick ways round.
  - `Move.SANDWICH`: a chain animal starts frozen between two of yours; the runner before it scares one of them away,
    so it bolts. Only on moving boards (the chain starts by itself): on a still board one animal beside the frozen one
    sets it off at once and the rest of the chain can be skipped, so those levels always had extra solutions.
  - Long way home + the mouse helps: a wrap-around recipe can now have `withMouseTurns`. A board animal stops the
    mouse's first run short of the edge, and on its second run a cat turns it back past where it started, with the hole
    on that stretch.
  - Dry run (`LevelsCli trial --only "teach:"`, 2 minutes each, 12 threads): traffic jam with 3 to place in 1-3 s, with
    4 in 15-60 s, moving with 2 or 3 in under 3 s; sandwich (moving) with 2 in 0.2 s, 3 in 1.2 s, 4 in 19 s, and with a
    lane blocker on a still board with 4 in 5 s; long way home + mouse helps with 2 in 0.1 s, with 3 (and a swerve) in
    2.4 s. A sandwich on a still board with 3 to place, and with a waiting runner, found nothing.
- Faster level building (30 November 2026, after a night spent building one floor on the PC and the builder test
  timing out on CI):
  - `LevelsCli plan FROM TO` estimates each room's difficulty from its recipes before anything is built, from
    levels already built with the same kind of recipe (within about 0.3 on four rooms checked).
  - The "Build levels" workflow (`.github/workflows/build-levels.yml`, run by hand) builds a range on up to 20
    of GitHub's machines at once (whole rooms each, see above), merges them, builds again any level that repeats another, and hands back
    levels.json, the flames and the builder-test seeds as an artifact to commit. It changes nothing by itself.
  - `make --write` saves a seed for the builder test (`data/builder-seeds.txt`); ChainBuilderTest replays it,
    which is quick and always the same, and only searches when the mechanics changed. `LevelsCli seeds FROM TO`
    finds seeds for levels built before. This replaces hunting for seeds by hand (`KNOWN_SEEDS`).
- Claude Code is set up on Matt's Windows PC (JDK 21, Maven, Node 22, Playwright, Python 3.13 for the
  art scripts, and the GitHub CLI signed in as mattyhamps).
- Tester link: https://mattyhamps.github.io/scare-a-mouse/?demo plays only the Meadow (levels 1–20) with
  its own saved progress, no developer mode and no feedback button. The rest of the castle says "Coming
  soon", and clearing level 20 opens the door and then shows a thank-you screen with "Play again".
- A level with a pop-up card (a new animal or board piece) shows it every time you open that level, not
  just the first time, so a player who skipped it or comes back later can read it again. (Not when the
  map is about to open over the level, after "All levels" or "Open the door" on the win card.)
- Mousetraps, the piece (no real levels yet): engine rule 8, the drawing (classic snap trap with a big
  wedge of cheese; sprung = faded, no cheese), the snap with stars and a "Snap!" sound, a caught mouse with
  the bar on its tail and "The mouse got caught!", and two cards (801: mousetraps catch the mouse but
  other animals run over them safely; 808: a trap another animal sprung is safe for the mouse).
  The level maker can make trap levels: `Recipe.withTraps(min, max)` (steer around) and
  `withSpringTraps(n)` (a trap on the mouse's way plus one more animal to send over it first). Steer-around
  traps need a recipe with a few other solutions to close off: moving levels with one CATCH or STOP, or a
  lane blocker, work; plain one-animal levels don't (they only ever have one solution). Twelve test levels:
  `?lab=trap-lab` (801–812, made by `TrapLab`). 801–802 have only the mouse and cats: the hole is straight
  ahead of the mouse with a trap in between, so cats have to turn it the long way round (sending it
  straight gets it caught, so you can try that and see). Matt wants one or two of these, not more.
- The castle's upper floors were reordered (Matt): the Royal floor now comes before the Towers and roof,
  as in a real castle where the royal rooms sit under the roof. Royal floor 801–950: Royal chambers,
  Wardrobe, Sitting room (new, in place of the Crown vault), Tower stairs, Throne room; mousetraps at 801,
  boss at 950. Towers and roof 951–1075: Battlements, Aviary, Watchtower, Belfry and the Crown vault (moved
  up, last before the Tower top); trapdoors at 951.
- **Rooms of 25 on the Towers and roof** (Matt, #64): every room ends on a 5 or a 0. Battlements 951–975,
  Aviary 976–1000, Watchtower 1001–1025, Belfry 1026–1050, Crown vault 1051–1075 (the floor's boss moved
  from 1070 to 1075), Tower top 1076–1100 (the finale boss stays at 1100). They were 24 each before.
- The Royal chambers (801–830) and Wardrobe (831–860), drawn in `tools/art/gen25.py` (`export_royal.py`):
  Royal chambers is the king and queen's bedroom (rose wallpaper, curtained windows, coat of arms; a canopy
  bed, fireplace, cradle, crowned armchair, writing desk, orange trees, a royal pet bed), dusty-rose floor
  with a red velvet path that crosses the room in drooping swags. Board walls are velvet footstools.
  The Wardrobe is the royal dressing room (striped lilac wall with shelves of folded clothes, hats and
  capes; robes on a rail, a gown on a stand, an open wardrobe, a swinging mirror, a shoe shelf, a
  shoemaker's bench), basket-weave wood floor with a lilac carpet shaped like coat hangers on a rail. No
  walls on the Wardrobe's boards (Matt's call).
- Their levels have fresh recipes (`Recipe.royalFloor`): 801–802 only the mouse and cats (made by
  `TrapLab.catsOnly`, through `LevelsCli make`), 803–807 steer around traps in longer chains, the second
  card at 808 with easy spring levels (808–811), then a mix of easy and hard with traps in about 1 level
  in 5 and footstools in about 1 in 5 in the Royal chambers. `LevelsCli make` now refuses a trap level
  where a trap doesn't matter (`TrapLab.trapsDoTheirJob`).
- Wardrobe fix (Matt's review of #59): the two little red slippers on the floor and the parasol pot are
  gone; a stack of hat boxes and a domed travel trunk took their place, and the folded-clothes stool shows
  up less often. Levels 836 and 848 were renamed to match ("Steamer Trunk", "Hat Box Tower").
- The Sitting room (861–890) and Tower stairs (891–920), drawn in `gen25.py`:
  The Sitting room is the royal family's tea-and-games room (sage wallpaper, a window seat, a landscape
  painting, a shelf of plates and a tea set; a sofa, a tea table with a cake stand, a chess table with
  plain pieces, a card table, a rocking chair with a knitting basket, a fish tank, a curio cabinet, a fern and a lamp
  table), sage and cream checked tiles with a cream runner whose path climbs in L-shaped knight's moves.
  Board walls are tea chests.
  The Tower stairs is a stone stairwell (arrow slits, banners, a round window; a rope hoist with a basket,
  portraits of a mouse queen, a lion king and an elephant on easels, a banner stand, a high-backed bench,
  a knight statue in a niche, a lantern post, climbing ivy), grey stone floor with a red stair carpet with
  brass rods, running up the walls with a stone landing at each turn (`shape.landings`). Board walls are
  stone blocks. (Matt turned down a chess rook and an iron lantern for the board walls, and animal-headed
  chess pieces.)
- Their levels (`Recipe.royalFloor`, 861–920) mix the new puzzle types below in with the familiar ones,
  with traps in 6 levels and walls in 6 levels per room, and a few easy dog chains as breathers. They
  score about as hard as 801–860. 882 and 890 were changed after the dry run (a walled STOP+CATCH moving
  level and a frozen SWERVE+CATCH one were slow).
- Flames from 801 on are spread out (Matt's review of #60): `Difficulty.hardest` skips a level within 4 of a
  flame already picked and takes the next hardest, so a room doesn't get several in a row. Earlier floors
  keep their flames. The Royal floor's flames are now 816, 830, 840, 850, 872, 886, 909 and 920 (832, 870
  and 871 lost theirs); they are counted across 801–950 and will shift again when the Throne room is
  built. A test checks the spacing.
- The Sitting room's second chess table became a card table with two chairs (`games_table`; the Guard
  room already has a `card_table`). Matt kept the Wardrobe's two folded-clothes stools.
- The Throne room (921–950), drawn in `gen25.py`: a court day (deep red damask wall with two stained-glass
  windows, a red canopy with a crown over the door, the king's and queen's thrones on a dais; a lion statue on
  a plinth, a gold candelabra, the heralds' trumpets, a court bench, the sceptre and orb in a glass case, a
  palm in a gold tub, a chest of gifts), cream and gold diamond marble floor, and a red carpet with a double
  gold border that sweeps between two rows of marble pillars, then runs straight up to the thrones
  (`processional`). Board walls are marble columns. Each piece of furniture appears once (Matt: no repeats,
  `maxProps` keeps the list from starting over).
- Its levels (`Recipe.royalFloor`, 921–950): the same mix, traps in 6 levels and walls in 6 (counting the
  boss). 942 was changed after the dry run (a waiting runner with SWERVE+CATCH was slow). The boss, 950
  "Crowning Glory", has 3 animals to place, 4 walls and a trap to spring (scores 19, against 14.5 for 800).
  The Royal floor's flames: 816, 830, 840, 850, 872, 886, 909, 920, 937, 948.
- Long level names no longer get cut off on phones. Before, the name shared its row with the label ("Boss ·
  Level N · solved ✓") and the cheese count: 6 names were cut off at 390px and 24 at 360px, and 115 / 370 more
  once a level was solved. Now the header is one line: the crown (boss) or flame sits just before the name,
  the solved tick just after it, and the cheese count on the right. The "Level N" label is gone from there
  (the Level button at the top already shows it). Matt first picked a two-line header, then this one-line
  version to save height. Names are kept to 20 characters (the most that fit at 360px with a crown and a
  tick); six were renamed: 514 "Guard Change", 650 "Floor Champion", 830 "Goodnight, Majesty", 898 "The Mouse
  Queen", 926 "Coloured Windows", 944 "Kneel to the Crown" (only names changed, so progress is kept).
  `tools/screens/names.js` checks every name in the real header at 360px and 390px, and `LevelsTest` fails on
  a name over 20 characters.
- The top bar's title is a little smaller on screens 380px wide and narrower, so the Level button ("Level 950")
  no longer pokes into the page's right margin on small phones (it did from level 20 on). The old 420px rule
  for it never took effect (a later rule overrode it).
- The art scripts need Python 3.12 or newer (`python` on Matt's PC is 3.10; use the Python 3.13 install).
- Trapdoors, the piece (no real levels yet), with Matt's choices: one linked pair per board; every animal,
  the mouse too, drops in one and comes out of the other still heading the same way; if either trapdoor is
  covered the animal waits (engine rule 9; the engine reports `drops`). The look: an open wooden hatch with
  stone steps going down, flat on the floor (Matt picked it over a purple swirl, a plain or round wooden
  hatch, a stone slab, and open hatches with a ladder or a lid). In the game the animal shrinks into the
  first trapdoor, both flash with a soft "whoop", and it grows out of the other. Card at 951: "New:
  trapdoors!". The level maker can make trapdoor levels (`Recipe.withTrapdoors(1)`) and throws away any
  where the trapdoors don't matter. 951 is made by hand like level 1 (Matt): one cat, and the trapdoors take
  the mouse under a mousetrap (`TrapdoorLab.intro`, `LevelsCli make 951`); the checker skips its clutter
  rule there only, since the trap is there to show the idea (Matt). Eleven test levels at
  `?lab=trapdoor-lab` (951–961, `TrapdoorLab`): 951, then chains through a trapdoor started by a dog, bear,
  lion and elephant, a second animal to place, then trapdoors with tricks and with a mousetrap.
- Dragging an animal onto the board no longer drops it on a turn tile, mousetrap or trapdoor (tapping
  already didn't).
- The Battlements (951–975) and Aviary (976–1000), drawn in `tools/art/gen26.py` (`export_towers.py`):
  the Battlements is the defenders' wall, outdoors (sky, hills far below, far-off towers, a parapet to the
  door's tower; a cannon, a pyramid of cannonballs, a catapult, a striped sentry box, a signal fire, a rack
  of bows and arrows, a brass telescope), a grey stone wall-walk with merlons down both sides and a plank
  path that swings round round turret platforms at the corners (`turrets`). The Aviary is a garden bird
  house (glass and iron arches with ivy; tall cages, a cage on a shepherd's hook, a parrot perch, a bird
  bath, nest boxes, a seed table, a little tree with birds, two birds flying in open grass, clear of the
  path and the level spots: `flyClear` in `ROOM_SCENES`), clover grass with a pale gravel
  path gliding side to side (`flight`). Matt turned down a loop-the-loop path (too twirly, levels
  overlapped) and asked for bird colours that stand out (deep blue, purple, orange, red).
- **No walls on the Towers and roof** (Matt): the boards have no wall drawing (the cannon and birdcage board
  walls he picked earlier were dropped).
- Their levels (`Recipe.towersFloor`): 951 is made by hand ("Under the Trap": one cat, the trapdoors take
  the mouse under a mousetrap), 952–956 learn trapdoors (chains through one started by a dog, bear and
  lion, a second animal to place, an elephant chain), then trapdoors about 1 level in 7 (Matt: sparse after
  onboarding), mousetraps about as often, turn tiles twice. 974, 998 and 999 were changed after the dry run.
  975 ("Turret Trapdoor", once "Bird House") moved into the Battlements with its puzzle kept; 999 and 1000
  are new. Flames so far: 965, 981, 986 (counted across 951–1075, so they'll shift as the floor fills up).
  `LevelsTest` now also accepts a level count that ends a 25-level Towers and roof room.
- The Watchtower (1001–1025), Belfry (1026–1050) and Crown vault (1051–1075), also in `gen26.py` (Matt picked
  each idea, then asked for more contrast):
  - Watchtower: the lookout room, a round sandstone room with windows over the fields and a map of the lands
    over the door; a map table, a stand of spyglasses, a signal horn, a beacon lamp, a desk with a logbook and
    hourglass, a cockerel weathervane, a bench with a blanket. Dark flagstones; a pale rope-edged path that winds
    round sandstone pillars down the middle (`slalom`, the pillars come from the shape: `pillar` in `ROOM_SCENES`).
  - Belfry: the bell loft, oak beams, three bronze bells (the big one on a wheel), louvred windows, sleepy bats;
    a cracked old bell, a bell on a frame, a ladder, a coil of rope, a bat post, handbells, a crate with a spare
    clapper. Dark planks; a cream bell-rope path that swings across in big arches (`bellswing`).
  - Crown vault: the crown jewels behind a round steel vault door (its way out), crowns in lit alcoves; a crown
    on a plinth, an orb and sceptre, a jewelled sword in a case, a tiara cabinet, a ring tray, an ermine robe, a
    crowned bust (none of them repeat the Treasury's). Near-black floor; a red velvet queue with brass posts down
    both edges (`queue`, `posts` in `ROOM_SCENES`).
  - Boards: sandy, oak and gold, no walls. Map icons: a tower, a bell, a crown.
- Their levels (`Recipe.towersFloor`): the same mix as 951–1000, no walls, trapdoors in 12 of the 75 (about
  1 in 6 or 7), mousetraps in 13, turn tiles in 3. 1005 was changed after the dry run. 1075 is the floor's boss:
  three to place, a trap to spring and a trapdoor.
- Made harder after Matt's review of #65 (the castle was getting easier as it climbed): 18 of the easiest
  recipes swapped for harder ones (the three one-dog levels are gone, most trapdoor levels now have two to
  place, more three-animal levels: 1001, 1003, 1004, 1009, 1013, 1017, 1020, 1026, 1031, 1036, 1037, 1044, 1046, 1052,
  1056, 1057, 1063, 1066). Average `Difficulty.score` now about 12 in each room (Watchtower 12.1, Belfry
  12.1, Crown vault 12.2; before 10.0, 10.6, 10.7), above the Royal floor (11.1), below the Fourth (12.5).
  Flames across the floor: 965, 981, 986, 1029, 1034, 1040, 1054, 1066.
- The Tower top (1076–1100), the finale, also in `gen26.py` (Matt picked the starry roof, then swapped
  most of the first pieces and the board walls):
  - The open roof at night: moon, stars and fireworks, the castle's other towers far below, and far-off
    hills with a road and a village's lights (the world beyond the castle, in place of a first idea of a
    new wing being built). The climb ends at a little stair turret with the castle's flag on its roof.
  - Pieces: a brass telescope, a star chart on an easel, a globe of the night sky, a desk with a book of
    stars, a rug with cushions for stargazing, a rain barrel with the moon in it. Lanterns on posts at
    every third turn of the path (`pillar` in `ROOM_SCENES`, placed by the shape).
  - Dark blue-grey roof stones; a pale moonlit path with gold dots that runs straight from point to point
    like a constellation (`constellation`). The board: pale night-blue checks, the plain walls (Matt).
  - Its door says "Beyond the castle" (Matt), not the next room's name; the rooms after 1100 are still
    called East wing 1, 2 and so on in `index.html` until they are designed.
  - The finale card (`FINALE_CARD`): after clearing the Tower top it pops up over the win screen, says you
    reached the top of the castle, and that the door leads beyond the castle with more on the way. Like the
    other cards it can be read again: it shows whenever level 1100 is opened after the room is cleared
    (Matt's review of #66).
- Its levels (`Recipe.towersFloor`): the hardest room so far, average `Difficulty.score` 12.6. Walls are back
  in 6 of the 25 (about 1 in 5, Matt; a room's wall drawing never gets a card), mousetraps in 6, trapdoors
  in 4, one turn tile. 1084 was changed after the dry run. 1100 is the castle's last boss (score 19, the
  hardest in the room): walls, two traps to spring and a trapdoor; its first build scored only 15.5, so the
  recipe was made harder. Flames: 1083 and 1099.
- **App Store step 1: feels like a phone app** (`docs/APP_STORE.md`):
  - Players see the name **Mouse in Hole** everywhere (top bar, page title, home-screen name, the tester
    link's thank-you, the README). The repo, code and saved-progress keys keep Scare-a-Mouse.
  - The level screen fits a phone with no scrolling: the board takes whatever height the other rows leave
    (`buildBoard`), short screens get tighter spacing, and the Hint button no longer wraps onto two lines.
    At 360×640 the board is 296px wide (was 328) and at 390×664 318px (was 340); the text keeps its size
    (Matt OK'd the size and kept the food-chain row as it is).
  - The floor map's stairs buttons ("Fourth floor", "Upstairs") are no longer cut off: the floor plan fills
    the pop-up's space with the buttons under it. The "coming soon" room on the tester link's map showed only
    "coming"; now both words show.
  - App feel: no pinch or double-tap zoom, no long-press pop-ups, pop-ups clear of the notch and home bar.
    "Reset progress (testing)" was already shown only in developer mode.
  - Hints cost 3 and 3 more (`HINT_PRICE`), new players start with 0 cheese (`START_CHEESE`; saved balances
    are kept), and flame levels pay 1 cheese like any other (their tip no longer says "for 2 cheese").
  - A 5th how-to-play card, "Stuck?" (Matt picked it as its own card, with the prices): spend cheese on a
    hint, earn it by solving levels without hints.
  - `cantAfford` in the hint code is the one place "Watch an ad for this hint" will go (step 6); for now it
    shows the "not enough cheese" message.
  - `node tools/screens/fit.js` takes screenshots at 390×664 and 360×640 (how-to cards, levels and their
    cards, the room, floor and castle maps, the tester link) and fails if anything needs scrolling.
  - `docs/APP_STORE.md` now plans **Android** too: the same Capacitor project, iPhone first, then Google Play
    ($25 account, a 12-tester / 14-day closed test for new personal accounts, Play Billing through
    RevenueCat, AdMob, the back button, screen sizes).
- **The harder castle, steps 1 and 2** (`docs/HARDER_CASTLE.md`; the results are in
  `docs/HARDER_CASTLE_REPORT.md`). Nothing in `data/` changed.
  - `LevelsCli techniques` tags every level's solution by what happens when it's played (stop, swerve, catch,
    freeze-release, lane cleared, standoff, and so on) and reports them per room (`--csv` for one line per level).
    From 201 on the score is flat at about 10-14, no level has more than 3 animals, stop is in about 1 level in
    3-4, and lane cleared (75%), freeze-release and catch (over half each) repeat even more.
  - `FrontierSearch`: a quicker way to find every winning placement for hands of 4 or more (it only tries squares
    the run reaches). Same answers as trying everything (`FrontierSearchTest`); 3-animal levels still use the old
    search. One 4-animal search went from about 50 s to about 1 s, and 5 from about an hour to 3-80 s.
  - `LevelsCli trial` is the dry run. 4 animals build in 14-42 s (scores 17.5-22.5). 5 animals built nothing in
    15-20 minutes: the candidates nearly always have a second solution. Freeze on purpose, standoffs and the
    mouse turning twice need the builder to design them.
- **The level maker learned the new techniques** (`docs/HARDER_CASTLE_REPORT.md`, "Teaching the level maker"):
  freeze on purpose (`Move.PIN`), standoffs (`Move.STANDOFF`, with a "Standoff!" card for the first level that
  needs one), the mouse turning (`withMouseTurns`), freeze-release with a waiting runner in one chain (they share a
  link), red herrings and decoy starts (`withHerrings`, with a checker allowance), and closing off shortcuts (a
  win with fewer animals) with walls or mousetraps, smallest first. Repeat limits: `LevelsCli make` marks down
  candidates that repeat recent styles and headline tricks; `techniques --limits` lists each room's problems;
  rooms in `Techniques.REBUILT_ROOMS` are held to the limits by a test. No levels changed.
- **The harder castle: the First floor rebuilt (201-350)** (PR #71). Every room keeps the repeat limits
  (`TechniquesTest`). The table, before and after, is in the pull request.
  - `Difficulty.score` counts the new techniques: freeze on purpose +3, standoff +3, clear path +2.5, and +1.5
    for each turn of the mouse after the first. Flames moved from 201 up (the First floor's are now 238, 248, 257,
    271, 280, 295, 308, 325, 331, 336; the Library has none) and on the floors above; 1-200 kept theirs.
  - `LevelsCli make --strict` (what `tools/levels/build.sh` runs; `TIMEOUT=420` for slow rooms) only keeps
    candidates that keep the room's limits, counting the tricks the room's later recipes still need, so a trick a
    level picks up by chance can't use up a later level's allowance.
  - The "Standoff!" card is on 203 (`STANDOFF_AT`, checked by a test).
  - Matt playtested the Library (201-230, about 43 s a level): the 4-animal levels and the freeze on purpose were the
    slowest; the 2-animal levels with only a new trick were quick. So from 231 to 350 lane cleared and catch may be in
    half a room's levels (`Techniques.LOOSE_FROM/LOOSE_TO`; the Library keeps 40%), and those rooms have 7-9
    four-animal levels each. On 9x9 boards every level with 3+ animals needs lane blockers: nothing else built in
    5 minutes (a freeze on purpose or standoff plus a catch, two catches, three moves, and freeze on purpose +
    freeze-release + standoff together).
  - Freeze-on-purpose and standoff levels without blockers, and the wrap-around with a catch, have very few layouts on
    9x9: after the first two of each they get a red herring or a decoy start, so they don't repeat another level.
  - Walls only go on kinds of puzzle that build quickly with them (not on freeze on purpose, red herrings, swerve +
    stop or stop + catch). 350, the boss, is 4 animals (three blockers) with a statue; it took 30 minutes to build.

- **The Outside teaches every trick (levels 21-100)**, stage 1 of the restructure (Matt, 28 November 2026). The Meadow
  (1-20) is unchanged (it's the `?demo`). Boards grow: Orchard 8x8, Stables 9x9, Moat bridge and Gate 10x10
  (`Recipe.sizeForLevel`). Each room brings in its tricks, a couple of easy levels each, then mixes them:
  - Orchard: stop, two to place, the elephant (its card moved from 33 to 26), wrap-around;
  - Stables: catch, lane cleared, waiting runner, two starters, the mouse waiting behind an animal, a double scare;
  - Moat bridge: freeze-release, freeze on purpose, standoff (the "Standoff!" card moved to 66), the mouse turning, an
    animal scared twice, a runner frozen as it arrives, the first 4 to place;
  - Gate: clear path, two tricks together, runners that meet in time, a runner parked by a wall, 4-animal levels, and
    the boss (100).
  - No tips or cards for tricks (Matt): players work them out. Only a rule gets a pop-up (like the standoff collision);
    any other rule is run by Matt first.
  - `make --strict` in the Outside only keeps a level whose tricks were already taught (or that its recipe asks for), so
    each trick first turns up where it's planned (`Recipe.TEACHING_END`, `Recipe.TAUGHT`, `Recipe.WANTS`).
  - New puzzle types, found by playing and tagged by `Techniques` (Matt: include unexplored ones): double scare, scared
    twice, frozen mid-run, mouse waits, runners meet, parked by a wall, full circle. Across the old 1,100 levels they were
    rare (parked 2, mouse waits about 8, frozen mid-run about 25, double scare about 30, runners meet and scared twice
    about 85-90; full circle is common, about 280). Levels with a lane blocker make them often enough to ask for them.
  - All 80 levels have new names that fit their rooms. Average scores: Orchard 6.3, Stables 8.4, Moat bridge 10.4, Gate
    13.5 (before 5.7, 7.6, 9.1, 9.2). Level 719 became "Dress Form" (its flame made "Dressmaker's Dummy" too wide at 360px).
  - **Difficulty target (Matt):** level 491 "Drill Yard" (score 16.5) should be an average level of the 10x10 castle,
    from the Cellars up (`Difficulty.TARGET`). Breathers stay well below it.
  - **Flames: the 10 hardest levels of each floor** (Matt), never a boss (`Difficulty.FLAMES_PER_FLOOR`, `FLOOR_ENDS`;
    the Towers and roof and the Tower top count as one floor). The Outside's flames are now 60, 71, 73, 76, 85, 88, 92,
    93, 97 and 99; the Cellars' 105-190; the floors above already had 10 each and keep theirs. A test checks it.
  - Saved progress isn't migrated (no real players yet; Matt resets his own).

- **The Second floor (351-500) rebuilt at 10x10** (Matt, 29-30 November 2026), after the Cellars and First floor
  (#75). It climbs on from the First floor: Chapel about 18.8, Secret passage 19.1, Map room 19.5, Armory 19.85
  (Matt asked for 18.5 up to 19.5; it came out about 0.3 harder, kept since challenge comes first). About 70% have
  4 animals to place, walls in about a third, a red herring or decoy start in some, breathers about 1 in 7. The boss
  (500) is 4 to place with walls.
  - Built, measured, then 21 of the weakest 3-animal levels rebuilt with 4, then the floor put in ramped order
    (names and the room boundaries stay with the slots). Two recipes that wouldn't build in time (399, 448: a freeze
    with a catch, walls and a decoy or herring) became a 4-animal freeze with walls and the same decoy or herring.
  - The old Second floor recipes were kept as `Recipe.oldSecondFloor` for the Third and Fourth floors until those
    were rebuilt too (removed 5 December 2026).
  - Level 491 "Drill Yard", the difficulty yardstick (16.5), is now a different puzzle; the yardstick stays 16.5
    (`Difficulty.TARGET`).
  - No pop-up cards for its walls (pews, rock walls, map tables, weapon racks): walls work the same whatever they look
    like (Matt, 30 November 2026).
  - Builder-test seeds for its recipes, and for the Outside's (61-100), are in `data/builder-seeds.txt`
    (`LevelsCli seeds`), so every recipe kind has one except 180 and 189 (see the builder test decision below).

- **Cheese starts at the castle (level 101)**, stage 2 of the restructure (Matt, 28 November 2026). Before 101 there's
  no cheese counter, no Hint button and no cheese earned (the Reset and Go buttons share the row), so the Outside is
  played on your own. Level 101 shows a "Cheese!" card with a gift of 6 cheese (one full hint, given once:
  `CHEESE_FROM`, `CHEESE_GIFT`, saved as `cm_gift`), and the "Stuck?" how-to-play card's text moved into it. From
  101: 1 cheese a win with no hints, 3 a boss, 2 for clearing a room; hints still cost 3 and 3 more. Old balances
  aren't worked out again (no real players yet).
- **Quicker CI, checking just as much** (Matt, 29 November 2026). The preview publishes as soon as the site builds
  and the physics tests and the compiled-engine check pass; the slow tests run alongside in their own jobs and the
  pull request still shows red if any fail. LevelsTest only re-checks levels whose JSON or rules changed, unless
  the checker's code changed (`Fingerprints`, kept with actions/cache; `-Dlevels.full=true` and every push to main
  check all of them), and it's split over 4 jobs. FrontierSearchTest is one test per sampled level (it was one long
  single-threaded test, the slowest part of every run) and runs only when it, `LevelChecker` or the engine change,
  over 3 jobs; the builder test also runs over 3. The live site publishes only after every test passed. Before:
  about 40 minutes for any pull request, preview included.
- **The Cellars (101-200) and the First floor (201-350) rebuilt at 10x10**, stages 3 and 4 of the restructure, in
  one pull request (Matt, 29 November 2026). Every board from 61 on is now 10x10. About a third of the levels have 4
  animals to place, walls come more often (every Kitchens level has counters), and some levels have a red herring
  or a decoy start. Breathers are a step easier than their neighbours, not easy. Room averages (an average castle
  level, 491 "Drill Yard", is 16.5): Storeroom 16.3, Wine cellar 17.3, Dungeon 17.7, Kitchens 17.8; Library 16.4,
  Study 16.9, Great hall 17.8, Ballroom 18.1, Gallery 18.4 (the Cellars 17.4, the First floor 17.5). The First floor
  first came out flat (about 17.1 in every room), so its levels were put in a climbing order (each slot keeps its
  name and tip, the recipes moved with the levels, and the order keeps every repeat limit) and 13 of the easier
  non-breathers in the Great hall, Ballroom and Gallery were rebuilt with 4 animals to place. The Library starts a
  step below the Kitchens, a breath at the start of the new floor. The Cellars levels have new
  names; the First floor keeps its names. Rule changes in the level maker: no lane-cleared cap in 10x10 castle
  rooms, and a puzzle that mixes two or more tricks neither counts toward nor is blocked by the per-trick limits
  (the 8-level style rule still applies). All nine rooms are held to the repeat limits (`Techniques.REBUILT_ROOMS`).
## Next

**Distinct levels (Matt, 30 November - 2 December 2026):** new kinds of puzzle with today's rules, the pattern rules,
and the level maker preferring boards unlike the 8 before are done, and the Cellars and First floor are rebuilt with
them, and so are the Second, Third, Fourth, Royal floors and the Towers and Tower top, and the Outside has gentle
versions of the patterns it lacked (see Done). The plan is finished.
Keep 6 per slot, longer timeouts for 4-animal slots, and
boss recipes to 4 to place with one trick. Before pooling a floor, avoid recipes that make the same pattern every time
(an elephant with a stop, a waiting runner with a standoff, a cat with wrap-around and a catch) close together or too
often.

**The restructure of the start of the game (Matt, 28 November 2026)**, one pull request per stage, each from `main`:
the Outside (#72), cheese from 101 (#73), quicker CI (#74), faster level building (#76) and the Cellars and First
floor (#75) and the Second floor (#77) are merged, and the Third floor is rebuilt with turn tiles (see Done).
Then the rest of the harder castle (`docs/HARDER_CASTLE.md`), and the App Store steps (`docs/APP_STORE.md`, next is
step 2, Capacitor).

1. **The App Store:** ship the finished castle as a phone app called **Mouse in Hole**, as soon as
   possible, on iPhone first and then Android from the same Capacitor project. The plan, Matt's decisions (name, audience, cheese and hints, ads, cheese packs) and the steps
   are in `docs/APP_STORE.md`. Work through its steps in order, one pull request each. Step 1 (feel like a
   phone app) includes Matt's height check: the level screen, the floor map and the cards must fit a phone
   without scrolling.
2. **A harder, less repetitive castle before launch:** the plan and Matt's picks are in
   `docs/HARDER_CASTLE.md` (Matt's playtest found 801–1100 too easy, and the "stop a runner" trick too
   common). It runs alongside the App Store steps, in its own pull requests.
3. **Beyond the castle (past 1100):** on hold while the app ships (Matt). What comes next is still open
   (Matt: leave the door open for more levels and a bigger world). Ideas so far:
   - the Tower top's telescope shows the lands beyond, and the next area is "the Kingdom", a map of named
     places (for example Village green, Bakery, Windmill, Harbour, Lighthouse, Misty forest, Snowy peaks;
     not Orchard, which is already a room);
   - or a sky bridge to a second tower, "the Far tower", with named rooms.
   Rooms of 25–30 levels, not 50, and named, not numbered. Name and design it first, then
   drawings (show Matt). Levels there should get gradually harder (see the decisions below).
   `trap-lab.json` is still kept (Matt, #60).

## New puzzle types for 861 on

Matt wants the rest of the castle to switch it up instead of reusing the same 15 or so recipe types
(levels 351–860 mostly used those). A dry run (one build each, 30 s) found these new types build quickly:

- `Recipe(ELEPHANT, 2, WAITING_RUNNER)`: two blockers and a waiting runner (hard, 3 to place)
- `Recipe(LION, 2, PLAIN).withMoves(CATCH)`: already moving with two blockers and one catch (hard)
- `Recipe(ELEPHANT, 1, FREEZE_RELEASE).withMoves(SWERVE)`: already moving with a blocker
- `Recipe(ELEPHANT, 0, FREEZE_RELEASE).withMoves(SWERVE, STOP)`
- `Recipe(ELEPHANT, 1, WAITING_RUNNER).withMoves(STOP).withTraps(1, 2)`
- `Recipe(CAT, 1, wrap, PLAIN).withTraps(1, 2)` and `Recipe(CAT, 0, wrap, PLAIN).withSpringTraps(1)`: wrap-around chains with traps
- `Recipe(LION, 0, PLAIN).withSpringTraps(2)`: two traps to spring (3 to place)
- `Recipe(ELEPHANT, 0, FREEZE_RELEASE).withWalls(1, 3).withSpringTraps(1)`: walls and a trap
- `Recipe(LION, 0, PLAIN).withTurnTiles(1).withSpringTraps(1)` and
  `Recipe(ELEPHANT, 0, PLAIN).withMoves(CATCH).withTurnTiles(1).withTraps(1, 2)`: turn tiles and traps together
- `Recipe(DOG, 1, PLAIN)` (fairly easy) and `Recipe(DOG, 0, PLAIN)` (very easy, a breather)

These found nothing in 30 s, so don't rely on them: a frozen animal and a waiting runner in one chain; three
moves, or two catches, in a moving level; a lion chain with two missing links; bear-started chains with a
frozen animal; a wrap-around chain that's already moving; walls plus steering round traps. Lane-blocker
levels with steer-around traps (`Recipe(BEAR, 1).withTraps`) kept leaving a trap that didn't matter.

## Before release

Notes from Matt's legal and App Store checklist (a separate document):
- Keep "CastleMouse" and "Castle Mouse" out of the game's name, store listing, keywords and icon.
- Nothing important may be drawn with emoji (already true, and a test enforces it).
- The repo is public with no license. Plan to make it private before launch.
- The rest of the release checklist (listing, privacy policy, privacy labels, the EU contact details) is
  step 5 of `docs/APP_STORE.md`.

## Decisions to remember

- The game's name is **Mouse in Hole** (store, app and everything players see). It ships on iPhone first,
  then Android (Google Play), from one Capacitor project. It's for puzzle fans aged
  about 15–45, with plain, friendly text. Matt publishes as an individual. (November 2026)
- Cheese and hints start at the castle (101, with a gift of 6). Hints cost 3 cheese for the shaded area and 3 more for the exact square, and new players start with 0
  cheese. Flame levels only show that they're harder; they pay the same 1 cheese as any level (bosses
  still pay 3). A hint by ad is always available, rewarded ads only. Cheese packs are how players skip ads. There's
  no "remove ads" purchase and no unlimited hints, so cheese keeps its value. Details in `docs/APP_STORE.md`.
- The harder castle's curve (Matt, 27 November 2026): the steeper option, from about 12 at level 201 to about
  17.5 at the Tower top (ordinary levels there about 18.8). 4-animal levels go anywhere they fit, not only on
  flame levels and bosses: Matt wants more difficulty across the board. Breathers and warm-ups stay easy.
- More animals is the stronger lever for difficulty (Matt's playtest of the rebuilt Library, 28 November 2026):
  use more 4-animal levels, keep the new tricks for variety (best with 3-4 animals), keep the breathers as they are.
  Lane cleared and catch may be in 50% of a room's levels from 231 to 350.
- Repeats (Matt, 27 November 2026): he doesn't want to notice puzzle styles repeating, and wants techniques
  less common wherever possible. The same puzzle style (main trick plus set-up) never within about 8 levels;
  headline tricks at most about 1 in 8-10 and never within 3 levels; lane cleared and catch down to about 40%
  and freeze-release to about 25%; the builder marks down repeats and a test checks each room. Details in
  `docs/HARDER_CASTLE_REPORT.md`.
- The builder learns the new techniques before the rebuild (Matt), so the castle is rebuilt once.
- Difficulty: after Matt's playtest the castle gets harder and more varied before launch
  (`docs/HARDER_CASTLE.md`): a rising curve from about level 200, harder flame levels and bosses, new
  techniques, and no technique repeated too often. It shouldn't be all difficult: an occasional easy level
  (about 1 in 8–10) is kept as a breather, but overall the game keeps getting more challenging. Levels after 1100 keep climbing. After launch, use player
  stats (where people stop or use hints) to fix any level that's too hard.

- No tips or cards for walls (Matt, 30 November 2026): walls work the same whatever they look like and show up
  from level 2, so the "New: kitchen counters!" style tips (171, 205, 263, 293, 323) and pop-up cards (counters,
  bookshelves, banquet tables, marble pillars, statues) are gone. The Second floor's wall cards (pews, rock walls,
  map tables, weapon racks) went with the Second floor's rebuild.
- Recipes the builder test skips (Matt, 29 November 2026): a recipe no seed builds within the test's time may be
  skipped and logged in `ChainBuilderTest.SKIPPED` (with why), since LevelsTest still checks the level itself. A
  skip only holds while the game's mechanics and the recipe stay the same: if the engine, the checker or the level
  maker change, the test tries the recipe again, and it must be checked again (Matt: revisit skipped levels after
  any change to the game's mechanics). None are skipped now: the Kitchens boss (200) got a known seed.
  The Cellars and First floor recipes now have saved seeds (`data/builder-seeds.txt`, found with `LevelsCli seeds
  101 350`), since 102 and 120 timed out on CI. Two (180, 189) are left to the normal search: their seeds take
  25 to 30 minutes to replay, and the normal search already passed on CI.
- A level's pop-up card shows every time the level is opened (Matt: so it can be read again).
- Boards: the Meadow 7x7, Orchard 8x8, Stables 9x9, then 10x10 from the Moat bridge (61) on, the whole castle included
  (Matt, 28 November 2026).
- Each floor is about as hard as the one before, with a mix of easier and harder levels; the toughest
  get a flame. Rooms of about 30 levels.
- Walls: about 1 level in 5 has walls in each room (about 6 of 30), spread through the room. From the Cellars on
  they come more often (Matt, 29 November 2026: they help the difficulty).
- A new piece starts at the beginning of a room with a pop-up card and easy levels, and is used
  sparingly afterwards.
- New pieces ramp up slowly. The first turn-tile test levels jumped from very easy to very hard ("0 to
  100"). The real ramp goes: one animal and a short chain through the new piece, then longer chains, then
  a second animal to place, then the piece combined with tricks, and only then sparingly mixed in.
  Mousetraps (801) and trapdoors (951) follow the same pattern.
- Pieces you step on stay flat on the floor. The turn tile is a flat blue painted space with a plain
  outline and three chevrons. Raised or blocky versions (tokens, slabs, a bevelled edge) looked like walls
  that would block the animal instead of something it runs onto. Keep this in mind for how mousetraps
  and trapdoors look, and show Matt a few options before choosing. (Trapdoors: an open hatch with stone steps,
  flat in the floor, so it reads as a hole to go down rather than a block.)
- Never show the total number of levels (no "Level 47 of 500" or "out of 500"). Show just the level
  number.
- Ideas considered but not chosen: sticky squares (an animal stops on it), hiding spots (an animal on it
  can't scare or be scared), and corner bumpers (a turn tile that bounces like a mirror, depending on
  which side the animal comes from). Turn tiles use fixed arrows instead. Don't propose these as new;
  they're on record if Matt wants more twists later.
- Room details that worked: playful touches tied to the game, like toy blocks spelling animal names,
  went over well. Display rooms, like the Trophy room, should look organized, not scattered with small
  items.
- Room drawings: varied furniture (no repeating the same small item over and over), nothing that looks
  like it floats, nothing so small you can't tell what it is. Nothing lying on the floor that wouldn't
  be there (loose gems, sheet music); use the space for bigger, striking pieces. Keep a room's path calm
  and make it stand out from the floor (Matt turned down a busy coin path and gold-on-brown).
- Picking a level on the map shows a "Level N" button; the next room's first level is picked after the
  mouse travels there.
- New wall drawings normally get no tip, but round ones that could be mistaken for animals get a
  "New: ..." tip the first time they appear (drums at 683, gears at 771). No card for them.
- From level 861 on, mix the new puzzle types above in with the familiar ones (Matt).
- From the Royal floor on, work a couple of rooms at a time (drawings, then levels, one pull
  request), not a whole floor at once.
- Big jobs like building hundreds of levels are much faster in Claude Code on Matt's own computer than in
  a cloud session.
