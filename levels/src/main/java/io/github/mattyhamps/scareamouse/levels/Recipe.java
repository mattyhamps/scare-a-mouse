package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;

/**
 * What kind of puzzle a built level should be. The {@link ChainBuilder} designs a chain to match.
 */
public final class Recipe {
    /** A trick the chain should include. */
    public enum Trick {
        /** Nothing special: each link is scared by the one before it as it runs past. */
        PLAIN,
        /** An animal starts frozen between two predators and bolts when the chain pulls one away. */
        FREEZE_RELEASE,
        /** An animal is already scared but blocked; it takes off when the chain moves the blocker. */
        WAITING_RUNNER,
    }

    /**
     * Already-moving levels: the board starts moving on its own when you press Go, and each of these is
     * one animal you place to steer the chain.
     */
    public enum Move {
        /** Your animal stands beside a runner's path and makes it turn the right way (it fears your animal). */
        SWERVE,
        /** A runner passes the empty spot where your animal goes; it gets scared and carries the chain on. */
        CATCH,
        /** Your animal stands in a runner's path and halts it, before it reaches an animal that would spoil things. */
        STOP,
        /**
         * Freeze on purpose: your animal sits beside a spoiler (one it scares, with its way out blocked), so when a
         * runner passes the spoiler is touched by two animals it fears and freezes instead of bolting.
         */
        PIN,
        /**
         * Standoff on purpose: your animal is scared off by a board animal and arrives at a square on a runner's way
         * on the same step as the runner, so neither moves, and the runner never reaches the spoiler.
         */
        STANDOFF,
        /**
         * Traffic jam (two of your animals): a link of the chain is yours. Scared off at once by a board animal, it meets
         * the runner before it at a square on its way on the same step, so both wait (a standoff). Your other animal,
         * also scared off at once, arrives beside it later and sends it off sideways to carry the chain on, and the
         * held-up runner carries on the way it was heading.
         */
        JAM,
        /**
         * Sandwich (two of your animals): a chain animal on the board starts frozen between two of yours (both the
         * kind it fears). The runner before it scares one of yours away, so only one fear is left and it bolts.
         */
        SANDWICH;

        /** How many of your animals this move puts in your hand. */
        int animals() {
            return this == JAM || this == SANDWICH ? 2 : 1;
        }
    }

    /** The first animal in the chain's start; you place it, unless the level is already moving. */
    public final Animal trigger;
    /**
     * Animals sitting between the mouse and the hole. Each one needs its own little chain to scare it out
     * of the way, started by one more animal in your hand.
     */
    public final int laneBlockers;
    /**
     * Animals that can be blockers. A cat is cleared by a dog (started by a bear), a dog by a bear (started by
     * a lion), a bear by a lion (started by an elephant). All three by default, so your hand gets a mix.
     */
    public final Animal[] blockers;
    /** Tricks the chain must contain, in addition to plain links. */
    public final Trick[] tricks;
    /** The chain goes all the way round: the mouse runs, scares an elephant, and the chain comes back for it. */
    public final boolean wrapAround;
    /**
     * Shown in the game as the level's tip. After level 10, tips never describe the solution or the
     * trick: leave it empty, or announce something new without saying how to use it ("New animal: ..."
     * or "New: ..."). LevelsTest enforces this.
     */
    public final String tip;
    /** Width and height of the board, in squares. */
    public final int size;
    /** One animal you place per move. */
    public final Move[] moves;
    /** The chain's starter is on the board, so it moves when you press Go (set by withMoves, not withCatches). */
    public final boolean starterOnBoard;
    /** How many walls the level must have (0 and 0 for none). Each wall has to matter to the puzzle. */
    public final int wallsMin;
    public final int wallsMax;
    /** Turn tiles the chain must use: each bends a runner onto the stretch where the next link waits. */
    public final int turnTiles;
    /**
     * How many mousetraps close off other solutions (0 and 0 for none): each sits where a wrong solution's
     * mouse would run (or where its animal would go), never on the intended mouse's way while still set.
     */
    public final int trapsMin;
    public final int trapsMax;
    /**
     * Mousetraps on the intended mouse's way. Each comes with one more animal in your hand, which has to
     * go where the chain scares it across the trap before the mouse gets there.
     */
    public final int springTraps;
    /** Trapdoor pairs the chain must use (0 or 1): a runner drops through one and comes out of the other. */
    public final int trapdoors;
    /**
     * The mouse turns this many times on its way to the hole, swerving away from cats beside its run. On a wrap-around
     * recipe (any number above 0): one cat turns the mouse back on its second run, past where it started, so its
     * first step took it further from the hole (the long way home).
     */
    public final int mouseTurns;
    /** Red herrings: board animals that look as if they matter but play no part in the solution. */
    public final int herrings;
    /** Decoy starts: board animals your first animal could set off too, starting a chain that goes nowhere. */
    public final int decoys;

    public Recipe(Animal trigger, int laneBlockers, boolean wrapAround, String tip, Trick... tricks) {
        this(7, new Move[0], false, 0, 0, trigger, laneBlockers, wrapAround, tip,
                new Animal[] {Animal.CAT, Animal.DOG, Animal.BEAR}, 0, 0, 0, 0, 0, 0, 0, 0, tricks);
    }

    private Recipe(int size, Move[] moves, boolean starterOnBoard, int wallsMin, int wallsMax, Animal trigger,
                   int laneBlockers, boolean wrapAround, String tip, Animal[] blockers, int turnTiles,
                   int trapsMin, int trapsMax, int springTraps, int trapdoors, int mouseTurns, int herrings, int decoys,
                   Trick... tricks) {
        this.size = size;
        this.mouseTurns = mouseTurns;
        this.herrings = herrings;
        this.decoys = decoys;
        this.trapdoors = trapdoors;
        this.turnTiles = turnTiles;
        this.trapsMin = trapsMin;
        this.trapsMax = trapsMax;
        this.springTraps = springTraps;
        this.moves = moves;
        this.starterOnBoard = starterOnBoard;
        this.wallsMin = wallsMin;
        this.wallsMax = wallsMax;
        this.blockers = blockers;
        this.trigger = trigger;
        this.laneBlockers = laneBlockers;
        this.wrapAround = wrapAround;
        this.tip = tip;
        this.tricks = tricks;
    }

    /**
     * Puzzle patterns the level's solution must show (see {@link Techniques.Tag#PING_PONG} and below): the level maker
     * keeps only candidates that show all of them, and the builder test checks them too.
     */
    private java.util.Set<Techniques.Tag> patterns = java.util.EnumSet.noneOf(Techniques.Tag.class);

    /** The patterns this recipe asks for (a copy). */
    public java.util.Set<Techniques.Tag> patterns() {
        return patterns.isEmpty() ? java.util.EnumSet.noneOf(Techniques.Tag.class) : java.util.EnumSet.copyOf(patterns);
    }

    /**
     * The patterns every level made from this recipe shows: the ones it asks for, the traffic jam and sandwich moves,
     * perfect timing for a standoff or a traffic jam,
     * a bodyguard for a stop (your animal only stands in the runner's way), the long way home when the mouse turns
     * twice, and for a wrap-around both the wrap-around
     * and an escort (the mouse and the elephant it scares run side by side). Every stop and wrap-around level in the
     * Cellars shows them. A strict build keeps them free for this level (LevelsCli).
     */
    public java.util.Set<Techniques.Tag> surePatterns() {
        java.util.Set<Techniques.Tag> sure = patterns();
        for (Move m : moves) {
            if (m == Move.JAM) {
                sure.add(Techniques.Tag.TRAFFIC_JAM);
                sure.add(Techniques.Tag.TIMING);   // a traffic jam starts with a standoff
            } else if (m == Move.STANDOFF) {
                sure.add(Techniques.Tag.TIMING);   // two runners arriving on the same step
            } else if (m == Move.SANDWICH) {
                sure.add(Techniques.Tag.SANDWICH);
            } else if (m == Move.STOP) {
                sure.add(Techniques.Tag.BODYGUARD);
            }
        }
        if (mouseTurns >= 2) {
            sure.add(Techniques.Tag.LONG_WAY);   // every level 101-500 with the mouse turning twice has it
        }
        if (wrapAround) {
            sure.add(Techniques.Tag.WRAP);
            sure.add(Techniques.Tag.ESCORT);
        }
        return sure;
    }

    /** The same recipe, asking for these patterns as well. */
    public Recipe withPatterns(Techniques.Tag... more) {
        Recipe r = keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip,
                blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
        r.patterns.addAll(java.util.Arrays.asList(more));
        return r;
    }

    /** Whether a level made from this recipe shows the patterns it asks for. */
    public boolean shows(io.github.mattyhamps.scareamouse.engine.Level level) {
        return patterns.isEmpty() || Techniques.of(level).tags.containsAll(patterns);
    }

    /**
     * A breather: an easier level between harder ones. It may be a plain relay with no puzzle pattern (Matt, 30 November
     * 2026: every other castle level shows at least one). Not part of {@link #key()}: it doesn't change the puzzle.
     */
    private boolean breather;

    /** Whether this level is a breather. */
    public boolean breather() {
        return breather;
    }

    /** The same recipe, as a breather. */
    public Recipe withBreather() {
        Recipe r = keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip,
                blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
        r.breather = true;
        return r;
    }

    /**
     * A lesson: one of the first easy levels of a new board piece (Matt, 4 December 2026: the turn tiles at 501-510).
     * With one or two animals and one new piece they can't vary much, so the variety rules (repeat limits, the style
     * rule and the pattern rules) leave them out: they count as showing nothing, like the Outside. Also a breather.
     */
    private boolean lesson;

    /** Whether this level is a lesson. */
    public boolean lesson() {
        return lesson;
    }

    /** The same recipe, as a lesson (and a breather). */
    public Recipe withLesson() {
        Recipe r = withBreather();
        r.lesson = true;
        return r;
    }

    /** A copy made from this recipe keeps the patterns it asks for and whether it is a breather or a lesson. */
    private Recipe keep(Recipe copy) {
        copy.patterns = patterns();
        copy.breather = breather;
        copy.lesson = lesson;
        return copy;
    }

    public int handSize() {
        int placed = 0;
        for (Move m : moves) {
            placed += m.animals();
        }
        return (starterOnBoard ? 0 : 1) + placed + laneBlockers + springTraps;
    }

    /**
     * The same recipe with walls: some stop a runner before it reaches a spoiler, the rest close off
     * squares that would give a second, easier solution.
     */
    public Recipe withWalls(int min, int max) {
        return keep(new Recipe(size, moves, starterOnBoard, min, max, trigger, laneBlockers, wrapAround, tip, blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** Everything that shapes the puzzle (not the tip), so two levels made the same way have the same key. */
    public String key() {
        return size + " " + trigger + " " + laneBlockers + " " + wrapAround + " " + java.util.Arrays.toString(tricks)
                + " " + java.util.Arrays.toString(moves) + (starterOnBoard ? " moving" : "") + " "
                + java.util.Arrays.toString(blockers)
                + " " + wallsMin + "-" + wallsMax + (turnTiles > 0 ? " turns " + turnTiles : "")
                + (trapsMax > 0 ? " traps " + trapsMin + "-" + trapsMax : "") + (springTraps > 0 ? " spring " + springTraps : "")
                + (trapdoors > 0 ? " trapdoors " + trapdoors : "") + (mouseTurns > 0 ? " mouse turns " + mouseTurns : "")
                + (herrings > 0 ? " herrings " + herrings : "") + (decoys > 0 ? " decoys " + decoys : "")
                + (patterns.isEmpty() ? "" : " shows " + patterns.toString().toLowerCase(java.util.Locale.ROOT));
    }

    /** True if the board starts moving on its own when you press Go. */
    public boolean moving() {
        return starterOnBoard;
    }

    /**
     * The same recipe with chain links missing from the board: you start the chain as usual, and also put
     * these animals back where the chain needs them. This is how cats and dogs end up in your hand.
     */
    public Recipe withCatches(int count) {
        Move[] more = java.util.Arrays.copyOf(moves, moves.length + count);
        java.util.Arrays.fill(more, moves.length, more.length, Move.CATCH);
        return keep(new Recipe(size, more, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip,
                blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** The same recipe as an already-moving level: the starter is on the board, and you make these moves. */
    public Recipe withMoves(Move... newMoves) {
        return keep(new Recipe(size, newMoves, true, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip, blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** The same recipe with another tip. */
    public Recipe withTip(String newTip) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, newTip, blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** The same recipe with turn tiles that the chain has to use. */
    public Recipe withTurnTiles(int count) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip, blockers, count, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** The same recipe with mousetraps that close off other solutions (the mouse has to be steered around them). */
    public Recipe withTraps(int min, int max) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip, blockers,
                turnTiles, min, max, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** The same recipe with mousetraps on the mouse's way, each with one more animal for you to spring it. */
    public Recipe withSpringTraps(int count) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip, blockers,
                turnTiles, trapsMin, trapsMax, count, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** The same recipe with your own animals for these moves, without starting the board moving (like withCatches). */
    public Recipe withPlaced(Move... more) {
        Move[] all = java.util.Arrays.copyOf(moves, moves.length + more.length);
        System.arraycopy(more, 0, all, moves.length, more.length);
        return keep(new Recipe(size, all, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip,
                blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /** The same recipe where the mouse turns this many times on its way to the hole. */
    public Recipe withMouseTurns(int count) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip,
                blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, count, herrings, decoys, tricks));
    }

    /** The same recipe with red herrings and decoy starts (board animals that play no part, on purpose). */
    public Recipe withHerrings(int herringCount, int decoyCount) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip,
                blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herringCount, decoyCount, tricks));
    }

    /** The same recipe with a trapdoor pair that the chain has to use. */
    public Recipe withTrapdoors(int pairs) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip, blockers,
                turnTiles, trapsMin, trapsMax, springTraps, pairs, mouseTurns, herrings, decoys, tricks));
    }

    /** Checker rules that go with this recipe. */
    public LevelRules rules() {
        if (wrapAround) {
            // The mouse moves early on purpose, so judge the chain by how many animals move instead.
            return LevelRules.forBuilt(handSize(), 0, 6).withHerrings(herrings + 2 * decoys);
        }
        int chain = trigger.ordinal() - 1; // animals between your first animal and the mouse
        return LevelRules.forBuilt(handSize(), Math.min(chain, 3), 0).withHerrings(herrings + 2 * decoys);
    }

    /** The same recipe, with only these blocker animals (for example only dogs, so you place lions not elephants). */
    public Recipe withBlockers(Animal... types) {
        return keep(new Recipe(size, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip, types, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    /**
     * The last level of each castle area (the Outside and each floor): a "boss" puzzle, marked with a
     * crown on the map. 25, 70, 170 and 260 were bosses when every room had one; they keep their
     * tougher recipes.
     */
    public static final int[] BOSSES = {100, 200, 350, 500, 650, 800, 950, 1075, 1100};
    // New board pieces: turn tiles on the Third floor (501), mousetraps on the Royal floor (801),
    // trapdoors on the towers and roof (951), and all of them together at the Tower top (1076-1100).

    /**
     * Board size for level n: the boards grow through the Outside, a room at a time: the Meadow (1-20) 7x7, the
     * Orchard 8x8, the Stables 9x9, then 10x10 from the Moat bridge (61) on: the whole castle is 10x10 (Matt,
     * 28 November 2026).
     */
    public static int sizeForLevel(int n) {
        return n <= 20 ? 7 : n <= 40 ? 8 : n <= 60 ? 9 : 10;
    }

    /** The same recipe on a bigger (or smaller) square board. */
    public Recipe withSize(int newSize) {
        return keep(new Recipe(newSize, moves, starterOnBoard, wallsMin, wallsMax, trigger, laneBlockers, wrapAround, tip, blockers, turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, herrings, decoys, tricks));
    }

    public boolean has(Trick t) {
        for (Trick x : tricks) {
            if (x == t) {
                return true;
            }
        }
        return false;
    }

    /**
     * Recipes for built levels. Puzzle types are deliberately mixed through each batch,
     * with difficulty rising slowly. Returns null for levels that aren't built this way.
     */
    public static Recipe forLevel(int n) {
        Recipe r = planned(n);
        int step = RecipeSteps.steps().getOrDefault(n, 0);
        return r == null || step == 0 ? r : r.simpler().get(step - 1);
    }

    /** The recipe as written for level n, before any fallback the pool took (see {@link #simpler}). */
    public static Recipe planned(int n) {
        Recipe r = designed(n);
        return r == null ? null : r.withSize(sizeForLevel(n));
    }

    /**
     * Simpler versions of this recipe, each one step simpler than the one before, for a slot that finds too few levels
     * in time (Matt, 5 December 2026): first without decoys and red herrings, then without turn tiles, then without
     * mousetraps, then without walls (traps and walls are kept when the tip announces them), then with one animal fewer
     * to place (from 4 or more). Steps that would change nothing are left out.
     */
    public java.util.List<Recipe> simpler() {
        java.util.List<Recipe> out = new java.util.ArrayList<>();
        Recipe r = this;
        if (r.herrings + r.decoys > 0) {
            out.add(r = r.withHerrings(0, 0));
        }
        if (r.turnTiles > 0) {
            out.add(r = r.withTurnTiles(0));
        }
        if ((r.trapsMax > 0 || r.springTraps > 0) && r.tip.isEmpty()) {
            out.add(r = r.withTraps(0, 0).withSpringTraps(0));
        }
        if (r.wallsMax > 0 && r.tip.isEmpty()) {
            out.add(r = r.withWalls(0, 0));
        }
        if (r.handSize() >= 4 && r.laneBlockers > 0) {
            out.add(r = keep(new Recipe(size, moves, starterOnBoard, r.wallsMin, r.wallsMax, trigger, laneBlockers - 1, wrapAround,
                    tip, blockers, r.turnTiles, r.trapsMin, r.trapsMax, r.springTraps, trapdoors, mouseTurns, r.herrings, r.decoys, tricks)));
        }
        return out;
    }

    /** What a step of {@link #simpler} leaves out, in a few words for the logs. */
    public String simplerStep(int step) {
        Recipe before = step == 1 ? this : simpler().get(step - 2);
        Recipe after = simpler().get(step - 1);
        return after.herrings + after.decoys < before.herrings + before.decoys ? "no decoys or herrings"
                : after.turnTiles < before.turnTiles ? "no turn tile"
                : after.trapsMax + after.springTraps < before.trapsMax + before.springTraps ? "no mousetraps"
                : after.wallsMax < before.wallsMax ? "no walls" : "one fewer to place";
    }

    private static Recipe designed(int n) {
        if (n > 500 && n <= 650) {
            return ThirdFloorRecipes.thirdFloor(n);
        }
        if (n > 650 && n <= 800) {
            return FourthFloorRecipes.fourthFloor(n);
        }
        if (n > 800 && n <= 950) {
            return RoyalFloorRecipes.royalFloor(n);
        }
        if (n > 950 && n <= 1100) {
            return TowerRecipes.towersFloor(n);
        }
        // Boss levels: the last level of each castle area is the hardest there (see BOSSES).
        if (n <= 100) {
            return OutsideRecipes.outside(n);
        }
        if (n <= 200) {
            return CellarRecipes.cellars(n);
        }
        if (n <= 350) {
            return FirstFloorRecipes.firstFloor(n);
        }
        if (n <= 500) {
            return SecondFloorRecipes.secondFloor(n);
        }
        return null;
    }
}
