# Pipsqueak: Puzzle Game

A chain-reaction puzzle game about Pip, a little mouse with a big dream. Every animal is scared of the next one up the food chain: the mouse of the cat, the
cat of the dog, then the bear, the lion and the elephant, and the elephant is scared of the mouse. Place a few
animals, press Go, and watch them scare each other across the board until the mouse runs into its hole.

1100 levels climb a castle, room by room and floor by floor, from the meadow outside to the top of the tallest
tower.

**Play it:** https://mattyhamps.github.io/scare-a-mouse/ (in any browser, on a phone or a computer)

<p align="center"><img src="docs/chain-reaction.gif" alt="Placing an elephant sets off a lion, a bear, a dog and a cat, and the mouse runs into its hole" width="320"></p>

## The rules

- Animals move one square per step, all at the same time.
- An animal touching exactly one animal it fears runs straight away from it. Touching two, it freezes.
- A runner waits behind another animal and stops for good at a wall or the edge of the board.
- Only the mouse can go into the hole. Later floors add turn tiles, mousetraps and trapdoors.

## How it works

- **One engine, two languages.** The rules are a small simulator in plain Java with no dependencies. The level
  tools run it in Java, and TeaVM compiles the same code to JavaScript for the game page, so the puzzles players
  solve run on exactly the code that checked them. The page only draws and animates.
- **Levels are made, not drawn.** Each level slot has a recipe: which animal starts the chain, how many you place,
  and which tricks it should need (freeze an animal, catch a runner, steer one round a trap). A chain builder
  grows a board from the recipe one link at a time, running the simulator after every step. Several levels are
  built for each slot, then a constraint solver picks one per slot so that every room keeps its rules: no puzzle
  style repeated too close together, a rising difficulty, the right number of easy breathers.
- **Every level is proved.** A level passes only if it has exactly one solution (or a known few), every animal
  in your hand is needed, every wall and trap on the board matters, and nothing wins before you place anything.
  No two levels are the same puzzle, even mirrored or turned. The tests check all 1100 levels.
- **CI on GitHub Actions** builds the game, runs the physics tests and checks the compiled JavaScript against them,
  then publishes a playable preview of every pull request. The slow checks (every level, every recipe still
  buildable) run alongside, split over several machines. Building a whole floor of 150 levels also runs there,
  on 20 machines at once.

More in [the architecture page](docs/ARCHITECTURE.md), and the full reference in [docs/DEVELOPING.md](docs/DEVELOPING.md).

## Build and run

You need Java 21, Maven and Node 22.

```sh
mvn verify                                                      # build, test, compile the engine to JavaScript
node web/test/check-engine.js web/target/site/js/engine.js      # check the compiled engine
python -m http.server -d web/target/site                        # play at http://localhost:8000
```

## How it was made

Designed and directed by Matt (GitHub `mattyhamps`), who playtests the levels and reviews every change. The code
was written with Claude Code.

## License

All rights reserved. The code and art are shared to read and play, not to reuse.
