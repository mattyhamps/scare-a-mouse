# Architecture

Mouse in Hole is a puzzle game with 1100 hand-picked but machine-made levels. This page explains how it fits
together and the problems that were interesting to solve.

## The pieces

```mermaid
flowchart LR
    subgraph Java
        E[Engine<br/>the rules as a simulator]
        M[Level maker<br/>recipes, chain builder,<br/>checker, solver]
    end
    D[(Level data<br/>levels, flames,<br/>builder seeds)]
    W[Game page<br/>draws and animates]
    J[engine.js]

    E --> M
    M -->|writes| D
    E -->|TeaVM| J
    J --> W
    D --> W
```

- **The engine** is the rulebook: a step-by-step simulator of animals scaring each other on a grid. It is plain
  Java with no dependencies, and everything else uses it. Its physics tests are a list of small scenarios with the
  expected result of each step.
- **The level maker** is a command-line tool around the engine. It builds levels from recipes, checks them, scores
  how hard they are and arranges them into rooms. It writes the level data and never runs in the game.
- **The level data** is plain JSON: every level's board, the animals you place and its solution, the list of the
  hardest levels (marked with a flame), and for each kind of recipe a seed known to build a valid level quickly.
- **The game page** is a single web page. TeaVM compiles the engine to JavaScript, so the page runs the very code
  that proved the levels. The page draws the board, the castle map and the rooms (all drawn, no emoji), animates
  the run step by step, and keeps the player's progress, hints and cheese.

A level's life: a recipe goes into the level maker, which builds candidate boards with the engine, keeps those
that pass the checker, and writes the chosen one into the data. The tests replay every level through the engine,
and the page loads the data and plays it with the same engine, compiled.

## Interesting problems

### Exactly one solution

A puzzle is only fair if the answer is the answer. The checker tries every way to place your animals, runs each
one through the simulator, and collects the placements that win. A level passes only if there is exactly one (or
a small, known number), nothing wins with fewer animals, every animal and wall on the board changes the outcome,
and the mouse doesn't just run home before the chain has done anything.

Trying every square for every animal is fine for three animals, but four different animals on a 10x10 board is
about 48 million placements, and five is about 4 billion. For bigger hands a **frontier search** only tries squares
the run actually reaches: it places your animals in the order the run first touches them, so it never tries an
animal where nothing will ever come near it. A test proves it finds the same solutions as the full search.

The simulator itself had to get faster for this. Profiling showed half its time went on building a text key every
step to spot endless loops. A compact exact key, and finding two animals heading for one square without a map,
made level checks about twice as fast with identical results.

### Levels from recipes

Random boards rarely make good puzzles, so most levels are **designed**: a recipe says which animal starts the
chain, how many animals you place, and which tricks the puzzle needs (an animal frozen between two it fears, a
runner you have to catch with a missing link, a spoiler you have to stop, a mouse steered round a trap). The chain
builder grows the board forward from your first animal, one link at a time, and runs the simulator after every
placement to confirm the new link gets scared at the right moment. Walls and traps go where they close off other,
easier solutions.

Building is random but repeatable: one seeded random-number source is passed through every step, so the same
**seed** always gives the same level. The builder test checks that every kind of recipe still builds a valid level,
starting from a saved seed known to work so it doesn't have to search. That the level is the *same* one is proven
separately: a same-output check builds every level's recipe and the first few candidates of every kind of recipe from
fixed seeds, before and after a change, and compares them byte for byte. That is how the refactors that split the
level maker into smaller classes showed they changed nothing.

### A difficulty score that matches a player

Each level gets a score from what makes a puzzle hard to see: how many animals you place, placements that don't
touch anything on the board, animals set off by your other animals, tricks, the chain's length, walls and pieces.
The score was checked against Matt's playtests: when a level felt harder or easier than its score, the reason
became a new part of the score. One level the playtests found typical became the **yardstick**, and each floor is
built to a planned ramp around it. Before building, the planner estimates each room's score from its recipes,
usually within about 0.3, so the ramp is set on paper and the levels are built once.

### No repeats, and no patterns you notice

A playtest found the same kind of puzzle coming back too often. So the level maker knows the techniques each
solution uses, and the rules are:

- no two levels are the same puzzle, counting mirror images and turned boards (each level has a canonical key: the
  smallest of its eight turned and flipped versions);
- the same puzzle style never within 8 levels, and the same headline trick never within 3;
- each technique stays under a share of its room or floor, and every level that isn't a breather shows a pattern.

### Arranging a floor with a solver

Building levels one after another, each checked against the ones before, kept getting stuck: a floor-wide limit
only bites long after the choices that used it up, and the search spent hours and gave up. The fix was to **build,
then arrange**. About six finished levels are built for each slot, each on its own, and then a constraint solver
(Choco) picks one per slot for the whole floor at once, so that every rule above holds, while preferring the most
interesting levels and boards unlike the ones just before. A floor of 150 slots now arranges in seconds, and when
no arrangement exists, the solver says which slot is the problem. A slow recipe falls back to simpler versions of
itself (no decoys, then no turn tile, then no walls, then one fewer animal), and the fallback is recorded.

### Building on GitHub Actions

Building 150 levels takes hours on one machine. Because every slot is now built on its own, the work spreads over
20 GitHub Actions machines with no coordination, and one more machine arranges the results. The output is an
artifact to download and commit, so a build never changes the repository by itself.

The same idea keeps CI quick: a pull request's playable preview publishes as soon as the game builds and the
physics checks pass, while the slow checks run alongside on their own machines. Each level's check is fingerprinted
with the code it depends on, so only levels whose rules or checker changed are checked again.
