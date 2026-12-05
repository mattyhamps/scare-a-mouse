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
    /**
     * The Outside (levels 1-100) teaches every trick (Matt, 28 November 2026). While building it, a level may only
     * use the tricks in TAUGHT that an earlier level already used or that its own recipe asks for.
     */
    public static final int TEACHING_END = 100;
    static final java.util.Set<Techniques.Tag> TAUGHT = java.util.EnumSet.of(Techniques.Tag.STOP, Techniques.Tag.SWERVE,
            Techniques.Tag.CATCH, Techniques.Tag.CLEAR_PATH, Techniques.Tag.FREEZE, Techniques.Tag.WAITING, Techniques.Tag.LANE,
            Techniques.Tag.WRAP, Techniques.Tag.STANDOFF, Techniques.Tag.PIN, Techniques.Tag.MOUSE_TURNS, Techniques.Tag.TWO_STARTS,
            Techniques.Tag.DOUBLE, Techniques.Tag.RESCARE, Techniques.Tag.FREEZE_RUN, Techniques.Tag.MOUSE_WAITS,
            Techniques.Tag.MEET, Techniques.Tag.PARKED);
    /** Levels whose solution must show one of the puzzle types the builder doesn't design (it keeps only those candidates). */
    static final java.util.Map<Integer, java.util.Set<Techniques.Tag>> WANTS = new java.util.HashMap<>();

    static {
        // The Outside brings in the new puzzle types (Matt: include the unexplored ones), each in a room that fits it.
        WANTS.put(51, java.util.EnumSet.of(Techniques.Tag.MOUSE_WAITS));   // Stables: the mouse waits behind an animal
        WANTS.put(55, java.util.EnumSet.of(Techniques.Tag.DOUBLE));        // one animal sends two running
        WANTS.put(65, java.util.EnumSet.of(Techniques.Tag.RESCARE));       // Moat bridge: an animal scared twice
        WANTS.put(67, java.util.EnumSet.of(Techniques.Tag.FREEZE_RUN));    // a runner frozen as it arrives
        WANTS.put(86, java.util.EnumSet.of(Techniques.Tag.CLEAR_PATH));    // Gate: your animal holds a runner up, then gets out of its way
        WANTS.put(83, java.util.EnumSet.of(Techniques.Tag.MEET));          // two runners meet in time
        WANTS.put(90, java.util.EnumSet.of(Techniques.Tag.PARKED));        // a runner parked by a wall
    }

    static java.util.Set<Techniques.Tag> wants(int n) {
        return WANTS.containsKey(n) ? WANTS.get(n) : java.util.EnumSet.noneOf(Techniques.Tag.class);
    }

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
        int step = steps().getOrDefault(n, 0);
        return r == null || step == 0 ? r : r.simpler().get(step - 1);
    }

    /** The recipe as written for level n, before any fallback the pool took (see {@link #simpler}). */
    public static Recipe planned(int n) {
        Recipe r = designed(n);
        return r == null ? null : r.withSize(sizeForLevel(n));
    }

    /**
     * Where the pool fell back to a simpler recipe (Matt, 5 December 2026): for each such level, which of
     * {@link #simpler} its level was built from (1 is the first). Written by LevelsCli arrange --write.
     */
    public static final String STEPS_FILE = "data/recipe-steps.txt";
    private static java.util.Map<Integer, Integer> steps;

    static synchronized java.util.Map<Integer, Integer> steps() {
        if (steps == null) {
            steps = loadSteps(java.nio.file.Files.exists(java.nio.file.Paths.get(STEPS_FILE))
                    ? java.nio.file.Paths.get(STEPS_FILE) : java.nio.file.Paths.get("..", STEPS_FILE));
        }
        return steps;
    }

    /** Reads a steps file ({@code level step} lines; # starts a comment). Empty if there is none. */
    static java.util.Map<Integer, Integer> loadSteps(java.nio.file.Path file) {
        java.util.Map<Integer, Integer> out = new java.util.TreeMap<>();
        try {
            if (java.nio.file.Files.exists(file)) {
                for (String line : java.nio.file.Files.readAllLines(file)) {
                    if (!line.isBlank() && !line.startsWith("#")) {
                        String[] p = line.trim().split(" ");
                        out.put(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
                    }
                }
            }
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        return out;
    }

    /** Writes the steps of levels from..to into a steps file, keeping the other levels' steps, and reloads them. */
    static synchronized void writeSteps(java.nio.file.Path file, int from, int to, int[] picked) throws java.io.IOException {
        java.util.Map<Integer, Integer> all = loadSteps(file);
        for (int n = from; n <= to; n++) {
            all.remove(n);
            if (picked[n - from] > 0) {
                all.put(n, picked[n - from]);
            }
        }
        StringBuilder out = new StringBuilder("# Levels built from a simpler recipe than planned: level, step of Recipe.simpler(). Written by LevelsCli arrange --write.\n");
        all.forEach((n, k) -> out.append(n).append(' ').append(k).append('\n'));
        java.nio.file.Files.write(file, out.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        steps = null;
    }

    /**
     * Simpler versions of this recipe, each one step simpler than the one before, for a slot that finds too few levels
     * in time (Matt, 5 December 2026): first without decoys and red herrings, then without turn tiles, then without
     * walls (kept when the tip announces them), then with one animal fewer to place (from 4 or more). Steps that would
     * change nothing are left out.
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
        if (r.wallsMax > 0 && r.tip.isEmpty()) {
            out.add(r = r.withWalls(0, 0));
        }
        if (r.handSize() >= 4 && r.laneBlockers > 0) {
            out.add(r = keep(new Recipe(size, moves, starterOnBoard, r.wallsMin, r.wallsMax, trigger, laneBlockers - 1, wrapAround,
                    tip, blockers, r.turnTiles, trapsMin, trapsMax, springTraps, trapdoors, mouseTurns, r.herrings, r.decoys, tricks)));
        }
        return out;
    }

    /** What a step of {@link #simpler} leaves out, in a few words for the logs. */
    public String simplerStep(int step) {
        Recipe before = step == 1 ? this : simpler().get(step - 2);
        Recipe after = simpler().get(step - 1);
        return after.herrings + after.decoys < before.herrings + before.decoys ? "no decoys or herrings"
                : after.turnTiles < before.turnTiles ? "no turn tile"
                : after.wallsMax < before.wallsMax ? "no walls" : "one fewer to place";
    }

    private static Recipe designed(int n) {
        if (n > 500 && n <= 650) {
            return thirdFloor(n);
        }
        if (n > 650 && n <= 800) {
            return fourthFloor(n);
        }
        if (n > 800 && n <= 950) {
            return royalFloor(n);
        }
        if (n > 950 && n <= 1100) {
            return towersFloor(n);
        }
        switch (n) {
            // Boss levels: the last level of each castle area is the hardest there (see BOSSES).
            // The Outside teaches every trick (Matt, 28 November 2026): Orchard 8x8, Stables 9x9, Moat bridge and Gate 10x10.
            case 21: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN); // warm-up on the bigger board
            case 22: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.STOP); // first stop
            case 23: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN);
            case 24: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.STOP);
            case 25: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE);
            case 26: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withTip("New animal: the elephant! Elephants scare lions, and they're scared of mice."); // the elephant (card)
            case 27: return new Recipe(Animal.CAT, 0, true, "", Trick.PLAIN); // first wrap-around: elephants fear mice
            case 28: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP);
            case 29: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.SWERVE); // two to place
            case 30: return new Recipe(Animal.DOG, 0, false, "", Trick.PLAIN).withBreather();
            case 31: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.SWERVE);
            case 32: return new Recipe(Animal.CAT, 0, true, "", Trick.PLAIN);
            case 33: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE).withWalls(1, 3);
            case 34: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.SWERVE);
            case 35: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.SWERVE).withWalls(1, 2);
            case 36: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.STOP);
            case 37: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 38: return new Recipe(Animal.CAT, 0, true, "", Trick.PLAIN);
            case 39: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.STOP).withWalls(1, 3);
            case 40: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.SWERVE); // end of the Orchard
            case 41: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN); // warm-up on the bigger board
            case 42: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withCatches(1); // first catch
            case 43: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP);
            case 44: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH);
            case 45: return new Recipe(Animal.BEAR, 1, false, "", Trick.PLAIN); // first lane cleared (two starters)
            case 46: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER); // first waiting runner
            case 47: return new Recipe(Animal.DOG, 0, false, "", Trick.PLAIN).withBreather();
            case 48: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN);
            case 49: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER);
            case 50: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN);
            case 51: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN);
            case 52: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH);
            case 53: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 54: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 55: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER);
            case 56: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 57: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withCatches(1);
            case 58: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN);
            case 59: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 60: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER); // end of the Stables
            case 61: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN); // warm-up on the big board
            case 62: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE); // first freeze-release
            case 63: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE);
            case 64: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.PIN); // first freeze on purpose
            case 65: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER); // scared twice
            case 66: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // first standoff (card)
            case 67: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE);
            case 68: return new Recipe(Animal.DOG, 1, false, "", Trick.PLAIN).withBreather();
            case 69: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2); // the mouse turning
            case 70: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.PIN).withHerrings(1, 0);
            case 71: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER);
            case 72: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE);
            case 73: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 74: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 75: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE);
            case 76: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // first 4 to place
            case 77: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(1, 0);
            case 78: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 79: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP);
            case 80: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE); // end of the Moat bridge
            case 81: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN); // warm-up
            case 82: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH); // clear path
            case 83: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN); // runners meet
            case 84: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.STOP);
            case 85: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 86: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN);
            case 87: return new Recipe(Animal.DOG, 1, false, "", Trick.PLAIN).withBreather();
            case 88: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER);
            case 89: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.PIN).withHerrings(0, 1);
            case 90: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withWalls(2, 4); // parked by a wall
            case 91: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE);
            case 92: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN);
            case 93: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE);
            case 94: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 95: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 96: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2);
            case 97: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 98: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withMouseTurns(2);
            case 99: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE);
            case 100: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // boss
            // 101-200: the Cellars, rebuilt at 10x10 for the harder castle (Matt, 29 November 2026). The rooms ramp up from
            // about 15.5 (Storeroom) to about 17.5 (Kitchens), so the floor averages about 16.5 (level 491's score). Breathers
            // (marked) are a step easier than the levels around them, not easy: at the start of a room and after a hard stretch.
            // About a third have 4 animals to place. The Kitchens keep counters (walls) in every level.
            // 101-120: the Storeroom
            case 101: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 102: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 103: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED);
            case 104: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 105: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 106: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM);
            case 107: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY);
            case 108: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 109: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 110: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 111: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 112: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 113: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 114: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withHerrings(0, 1);
            case 115: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 116: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 117: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0);
            case 118: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withPatterns(Techniques.Tag.WRONG_END);
            case 119: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 120: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            // 121-145: the Wine cellar
            case 121: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 122: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 123: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3).withPatterns(Techniques.Tag.LONG_WAY);
            case 124: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 125: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM);
            case 126: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 127: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 128: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0);
            case 129: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 130: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 131: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 132: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 133: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 134: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 135: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 136: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE);
            case 137: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 138: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 139: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED);
            case 140: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 141: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.ESCORT);
            case 142: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 143: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withPatterns(Techniques.Tag.MELTING_WALL); // 4 to place
            case 144: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 145: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            // 146-170: the Dungeon
            case 146: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 147: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 148: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // 4 to place
            case 149: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withPatterns(Techniques.Tag.LONG_WAY);
            case 150: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED);
            case 151: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 152: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 153: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withPatterns(Techniques.Tag.CONGA); // 4 to place
            case 154: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withPatterns(Techniques.Tag.WRONG_END); // 4 to place
            case 155: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 156: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 157: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 158: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 159: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 160: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 161: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 162: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY);
            case 163: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withBreather();
            case 164: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 165: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED);
            case 166: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withPatterns(Techniques.Tag.WRONG_END); // 4 to place
            case 167: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.MELTING_WALL);
            case 168: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 169: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // no standoff: the room's perfect timing is used up
            case 170: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            // 171-200: the Kitchens (walls are kitchen counters)
            case 171: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(2, 4).withBreather();
            case 172: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4);
            case 173: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4);
            case 174: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 175: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4);
            case 176: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 177: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4);
            case 178: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4);
            case 179: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withPatterns(Techniques.Tag.BODYGUARD);
            case 180: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // 4 to place
            case 181: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4).withBreather();
            case 182: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(2, 4);
            case 183: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4);
            case 184: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4);
            case 185: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 186: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 187: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4);
            case 188: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0);
            case 189: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(2, 4); // 4 to place
            case 190: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 191: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(2, 4).withBreather();
            case 192: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withHerrings(0, 1);
            case 193: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY);
            case 194: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withPatterns(Techniques.Tag.WRONG_END);
            case 195: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // a freeze and a catch alone would repeat 194's style
            case 196: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(2, 4);
            case 197: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 198: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // 4 to place
            case 199: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // not 195's style
            case 200: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4); // 4 to place, boss; with a catch as well it was too rare to build (Matt, 2 December 2026)
            // 201-350: the First floor, rebuilt at 10x10 (Matt, 29 November 2026). It carries on from the Cellars ramp, from
            // about 17.5 (Library) to about 18.5 (Gallery). Breathers (marked) are a step easier than the levels around them.
            // About a third have 4 animals to place; walls in about half the levels; some red herrings and decoy starts.
            // 201-230: the Library (walls are shelves)
            case 201: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 202: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 203: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 204: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 205: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 206: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 207: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 208: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(1, 0);
            case 209: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0);
            case 210: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 211: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 212: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 213: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 214: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 215: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withHerrings(0, 1);
            case 216: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withWalls(1, 3);
            case 217: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 218: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withHerrings(1, 0).withWalls(1, 3);
            case 219: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 220: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 221: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 222: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 223: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 224: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 225: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 226: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 227: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 228: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 229: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withPatterns(Techniques.Tag.MELTING_WALL); // 4 to place; kept at 4 so the Library starts closer to the Kitchens (Matt, 2 December 2026)
            case 230: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            // 231-260: the Study (walls are shelves)
            case 231: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 232: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 233: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 234: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(0, 1);
            case 235: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // no mouse turns: 234 has the long way home
            case 236: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 237: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 238: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 239: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 240: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(1, 0);
            case 241: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 242: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place; kept at 4 so the Study doesn't dip (Matt, 2 December 2026)
            case 243: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 244: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 245: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 246: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(0, 1);
            case 247: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 248: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 249: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 250: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 251: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 252: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026); not an escort, 254 has one
            case 253: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 254: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 255: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 256: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 257: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 258: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 259: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE); // was a stand-off (always a bodyguard), then an escort (263 always has one, so 260 was squeezed out): pool of 2 December 2026
            case 260: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY); // was a catch with a waiting runner, which nearly always made an escort, and 263 always has one (pool of 2 December 2026)
            // 261-290: the Great hall (walls are tables)
            case 261: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 262: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withHerrings(1, 0);
            case 263: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 264: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 265: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 266: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE);
            case 267: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 268: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 269: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 270: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 271: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 272: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 273: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 274: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 275: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 276: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withHerrings(1, 0);
            case 277: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 278: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 279: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 280: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3);
            case 281: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 282: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 283: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 284: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 285: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1);
            case 286: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 287: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 288: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.MELTING_WALL); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 289: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place, made harder for the ramp
            case 290: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            // 291-320: the Ballroom (walls are pillars)
            case 291: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 292: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 293: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 294: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 295: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 296: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 297: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 298: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 299: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 300: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.ESCORT); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 301: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place, made harder for the ramp
            case 302: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place, made harder for the ramp
            case 303: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1);
            case 304: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 305: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place, made harder for the ramp
            case 306: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 307: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0);
            case 308: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 309: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 310: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withHerrings(1, 0);
            case 311: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place, made harder for the ramp
            case 312: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 313: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 314: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE);
            case 315: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 316: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 317: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 318: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 319: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 320: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            // 321-350: the Gallery (walls are statues)
            case 321: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 322: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withHerrings(1, 0);
            case 323: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3);
            case 324: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 325: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 326: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 327: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 328: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 329: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 330: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 331: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 332: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 333: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 334: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.MELTING_WALL); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 335: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 336: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 337: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place, made harder for the ramp; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 338: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1);
            case 339: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place, made harder for the ramp
            case 340: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 341: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 342: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 343: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 344: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place, made harder for the ramp
            case 345: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3);
            case 346: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 347: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 348: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 349: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0);
            case 350: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, boss
            // 351-500: the Second floor, rebuilt at 10x10 (Matt, 30 November 2026): it climbs on from the First floor,
            // about 18.3 (Chapel) to about 19.6 (Armory), with a small step down at the floor's start. About half have 4 animals
            // to place, most 3-animal levels have walls, and some have a red herring or a decoy start. Breathers (marked) are a
            // step easier than the levels around them.
            // 351-390: the Chapel (walls are pews)
            case 351: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place; 2-4 walls was too slow to build (3 December 2026)
            case 352: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 353: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 354: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 355: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 356: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 357: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place
            case 358: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 359: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 360: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 361: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 362: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 363: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(3).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 364: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 365: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withPatterns(Techniques.Tag.BODYGUARD); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 366: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 367: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 368: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 369: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 370: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 371: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 372: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withPatterns(Techniques.Tag.MELTING_WALL); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 373: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // was 4 to place: moved up the castle (Matt, 3 December 2026); no escort asked for, since 370 always has one
            case 374: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 375: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 376: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 377: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 378: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 379: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 380: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 381: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 382: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 383: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place; walls too was too slow to build (3 December 2026)
            case 384: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 385: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 386: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 387: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 388: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 389: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 390: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            // 391-420: the Secret passage (walls are rock)
            case 391: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 392: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(3).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 393: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); asking for a pattern too was too slow to build
            case 394: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 395: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 396: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0); // more walls for the ramp (3 December 2026)
            case 397: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 398: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 399: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 400: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 401: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 402: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 403: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // more walls for the ramp (3 December 2026)
            case 404: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 405: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 406: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 407: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 408: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); asking for a pattern too was too slow to build
            case 409: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // 4 to place, made harder for the ramp
            case 410: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 411: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withHerrings(0, 1);
            case 412: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 413: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 414: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 415: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather: its only level without a bodyguard had an escort, 2 after a forced one (3 December 2026)
            case 416: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 417: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 418: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 419: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // 4 to place
            case 420: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            // 421-460: the Map room (walls are map tables)
            case 421: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 422: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 423: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 424: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 425: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 426: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 427: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // 4 to place
            case 428: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 429: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // 4 to place, made harder for the ramp
            case 430: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 431: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 432: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 433: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 434: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 435: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 436: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 437: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 438: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(3).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 439: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 440: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withPatterns(Techniques.Tag.BODYGUARD); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 441: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 442: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 443: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 444: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 445: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(2, 4);
            case 446: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 447: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 448: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4);
            case 449: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 450: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4);
            case 451: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 452: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // a waiting runner made a bodyguard or an escort, between forced ones at 449, 454 and 455 (3 December 2026)
            case 453: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 454: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4);
            case 455: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 456: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 457: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 458: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 459: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); the cat recipe here had the same style as 454 every time (3 December 2026)
            case 460: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            // 461-500: the Armory (walls are weapon racks)
            case 461: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withHerrings(1, 0);
            case 462: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 463: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place; walls too was too slow to build (3 December 2026)
            case 464: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 465: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 466: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 467: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 468: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 469: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withWalls(1, 3).withPatterns(Techniques.Tag.ESCORT); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 470: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 471: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 472: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 473: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 474: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 475: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 476: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 477: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 478: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 479: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 480: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // more walls for the ramp (3 December 2026)
            case 481: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 482: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); asking for a pattern too was too slow to build
            case 483: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 484: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place
            case 485: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 486: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 487: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 488: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 489: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 490: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // 4 to place, made harder for the ramp; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 491: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 492: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 493: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 494: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 495: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 496: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 497: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 498: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 499: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // more walls for the ramp (3 December 2026)
            case 500: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, boss
            default: return null;
        }
    }

    /**
     * 501-650: the Third floor (Guard room, Toy room, Hall of mirrors, Bathhouse, Trophy room), 10x10.
     * Turn tiles come in at 501 and ramp up slowly: one animal and a short chain (501-506), a second
     * animal (507-509), then a trick (510-515). From 516 on the floor follows the Second floor's mix
     * (each level uses the recipe of the level 150 before it, so it's about as hard), with a turn tile
     * in about 1 level in 6 or 7. 650 is the boss.
     */
    private static Recipe thirdFloor(int n) {
        String newTiles = "New: turn tiles! An animal that runs onto one goes the way it points.";
        switch (n) {
            case 501: return new Recipe(Animal.BEAR, 0, false, newTiles, Trick.PLAIN).withTurnTiles(1).withLesson();
            case 502: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 503: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 504: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 505: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 506: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 507: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1).withLesson();
            case 508: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 509: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withLesson();
            case 510: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER).withCatches(1).withTurnTiles(1).withLesson();
            // 511-650 (4 December 2026): the rebuilt Second floor's mix one floor up (the recipe of the level 150 before).
            // Its 4-animal slots that became 3-animal ones get their 4-animal recipe back, the First floor's 14 moved
            // 4-animal recipes go to the later rooms, and a turn tile is in about 1 level in 3, only on recipes without
            // moves, a standoff, blockers, mouse turns or a waiting runner (a turn tile on an already hard recipe can
            // take forever to build).
            case 511: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 361
            case 512: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 362
            case 513: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // 4 to place again (it moved up from 363), turn tile
            case 514: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 364
            case 515: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place again (it moved up from 365)
            case 516: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 366), turn tile
            case 517: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 367)
            case 518: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 368
            case 519: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 369), turn tile
            case 520: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 370)
            case 521: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 371
            case 522: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 372), turn tile
            case 523: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 373)
            case 524: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place again (it moved up from 374)
            case 525: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 375
            case 526: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 376
            case 527: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 377's standoff made a bodyguard every time, beside 526's
            case 528: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 378, turn tile
            case 529: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 379; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 530: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 380
            case 531: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 381), turn tile
            case 532: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 382)
            case 533: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 383
            case 534: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 384
            case 535: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // 4 to place again (it moved up from 385), turn tile
            case 536: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 386
            case 537: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 204 on the First floor)
            case 538: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 388
            case 539: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // like 389, turn tile
            case 540: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // like 390
            case 541: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 391
            case 542: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 392), turn tile
            case 543: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 393)
            case 544: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 394
            case 545: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 395
            case 546: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0); // like 396
            case 547: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 397
            case 548: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 398), turn tile
            case 549: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 399)
            case 550: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 400)
            case 551: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 223 on the First floor), turn tile
            case 552: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 402)
            case 553: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // like 403
            case 554: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 404
            case 555: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 405, turn tile
            case 556: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 406
            case 557: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 407
            case 558: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 408), turn tile
            case 559: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 409; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 560: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 410
            case 561: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withHerrings(0, 1); // like 411
            case 562: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place (it moved up from 252 on the First floor), turn tile
            case 563: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3); // like 413
            case 564: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 414); a freeze-release, since plain 4 to place is easy
            case 565: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 415, turn tile
            case 566: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 416
            case 567: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 417; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 568: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 418; a turn tile was too slow here
            case 569: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // like 419
            case 570: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 420
            case 571: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 421
            case 572: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 265 on the First floor), turn tile; a freeze-release, since plain 4 to place is easy
            case 573: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 423)
            case 574: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // like 424
            case 575: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3).withTurnTiles(1); // like 425, turn tile
            case 576: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 426; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 577: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // like 427
            case 578: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 428, turn tile
            case 579: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 429; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 580: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 430
            case 581: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 431
            case 582: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 432
            case 583: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 274 on the First floor), turn tile; a freeze-release, since plain 4 to place is easy
            case 584: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 434
            case 585: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 435
            case 586: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 436; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 587: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 437); a freeze-release, since plain 4 to place is easy
            case 588: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 438)
            case 589: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 439, turn tile
            case 590: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 440)
            case 591: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 441; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 592: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 442
            case 593: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 443, turn tile
            case 594: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 444)
            case 595: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 445; walls were too slow with a standoff
            case 596: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 446), turn tile
            case 597: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 286 on the First floor)
            case 598: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4); // like 448
            case 599: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 288 on the First floor), turn tile
            case 600: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // like 450
            case 601: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 451; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 602: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 452
            case 603: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 453
            case 604: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place (it moved up from 297 on the First floor)
            case 605: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 455), turn tile
            case 606: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 456
            case 607: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 457
            case 608: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 458, turn tile
            case 609: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 459); a freeze-release, since plain 4 to place is easy
            case 610: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 300 on the First floor); a freeze-release, since plain 4 to place is easy
            case 611: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withHerrings(1, 0); // like 461
            case 612: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 462; no turn tile, so it isn't the same style as 608
            case 613: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 309 on the First floor)
            case 614: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 464
            case 615: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 465; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 616: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 466
            case 617: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 467
            case 618: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 468
            case 619: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 469), turn tile
            case 620: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 470); a freeze-release, since plain 4 to place is easy
            case 621: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 471
            case 622: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 327 on the First floor), turn tile
            case 623: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 473)
            case 624: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 474; walls were too slow with a standoff
            case 625: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 475
            case 626: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 476), turn tile
            case 627: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 477; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 628: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place (it moved up from 332 on the First floor)
            case 629: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 479; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 630: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // like 480
            case 631: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 481), turn tile
            case 632: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 482)
            case 633: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 483)
            case 634: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 484; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 635: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 485, turn tile
            case 636: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 486)
            case 637: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 487
            case 638: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place (it moved up from 334 on the First floor)
            case 639: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 489
            case 640: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0).withTurnTiles(1); // like 490, turn tile
            case 641: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 491
            case 642: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 492
            case 643: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 493
            case 644: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 494
            case 645: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 342 on the First floor), turn tile
            case 646: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 496
            case 647: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 497)
            case 648: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 498
            case 649: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 499
            case 650: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 500; walls, herrings, decoys and turn tiles were too slow with 4 to place
            default: return null;
        }
    }

    /**
     * 651-800: the Fourth floor (Treasury, Music room, Sewing room, Guest bedrooms, Clock tower), 10x10, climbing from
     * about 22 to 23.5 (Matt, 5 December 2026). Nothing new to learn. The Third floor's recipes one floor up (the level
     * 150 before; 651-660 take the Trophy room's first ten), with about a third swapped for newer kinds of puzzle (Matt:
     * less of the same), walls on more of the 4-animal freeze-releases as the floor climbs, and a turn tile in about 1
     * level in 4. The first drums and gears are announced, since round walls could be mistaken for animals. 800 is the boss.
     */
    private static Recipe fourthFloor(int n) {
        switch (n) {
            case 651: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 621)
            case 652: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 622, turn tile
            case 653: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 623)
            case 654: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 624)
            case 655: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 625
            case 656: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 626, turn tile
            case 657: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 627)
            case 658: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 628
            case 659: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 629
            case 660: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH); // new type (was like 630)
            case 661: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 511
            case 662: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // new type, 4 to place (was like 512), turn tile
            case 663: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 513)
            case 664: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 514
            case 665: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(0, 1); // like 515, a decoy
            case 666: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 516, turn tile
            case 667: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 517
            case 668: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 518)
            case 669: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 519, turn tile
            case 670: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 520
            case 671: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 521
            case 672: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 522)
            case 673: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 523, turn tile
            case 674: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 524
            case 675: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 525
            case 676: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 526
            case 677: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 527)
            case 678: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 528, turn tile
            case 679: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 529
            case 680: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 530
            case 681: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 531, turn tile
            case 682: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 532)
            case 683: return new Recipe(Animal.ELEPHANT, 1, false, "New: drums! Animals can't run through them.", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.STOP).withWalls(1, 3); // new type (was like 533), walls
            case 684: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 534
            case 685: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withHerrings(0, 1); // like 535, a decoy
            case 686: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 536, turn tile
            case 687: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 537
            case 688: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 538)
            case 689: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // like 539, turn tile
            case 690: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // like 540
            case 691: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 541
            case 692: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 542)
            case 693: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 543, turn tile
            case 694: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 544)
            case 695: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 545)
            case 696: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0); // like 546
            case 697: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH); // new type (was like 547)
            case 698: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 548, turn tile
            case 699: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // like 549
            case 700: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 550)
            case 701: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 551, turn tile
            case 702: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // like 552
            case 703: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(0, 1); // like 553, a decoy
            case 704: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // new type, 4 to place (was like 554), turn tile
            case 705: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 555
            case 706: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 556
            case 707: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 557, turn tile
            case 708: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 558
            case 709: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 559)
            case 710: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 560, walls, turn tile
            case 711: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withHerrings(0, 1); // like 561
            case 712: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // like 562
            case 713: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3).withTurnTiles(1); // like 563, turn tile
            case 714: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 564)
            case 715: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 565
            case 716: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 566, turn tile
            case 717: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 567)
            case 718: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 568)
            case 719: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3).withTurnTiles(1); // like 569, turn tile
            case 720: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.STOP); // new type (was like 570)
            case 721: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 571
            case 722: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // new type, 4 to place (was like 572), turn tile
            case 723: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 573
            case 724: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 574)
            case 725: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3).withTurnTiles(1); // like 575, turn tile
            case 726: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 576
            case 727: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 577)
            case 728: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 578, turn tile
            case 729: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 579
            case 730: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 580
            case 731: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 581
            case 732: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 582
            case 733: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 583, turn tile
            case 734: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 584)
            case 735: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 585
            case 736: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 586)
            case 737: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 587, walls, turn tile
            case 738: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 588)
            case 739: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 589
            case 740: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 590, turn tile
            case 741: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 591
            case 742: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 592)
            case 743: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 593, walls, turn tile
            case 744: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 594
            case 745: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 595
            case 746: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 596)
            case 747: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 597, walls, turn tile
            case 748: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 598)
            case 749: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 599, walls
            case 750: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH); // new type (was like 600)
            case 751: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 601)
            case 752: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 602
            case 753: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 603
            case 754: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 604
            case 755: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 605, turn tile
            case 756: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 606)
            case 757: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 607)
            case 758: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 608, turn tile
            case 759: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 609, walls
            case 760: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 610
            case 761: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withHerrings(1, 0); // like 611
            case 762: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 612, turn tile
            case 763: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 613)
            case 764: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 614
            case 765: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 615, walls, turn tile
            case 766: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 616
            case 767: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.STOP); // new type (was like 617)
            case 768: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 618
            case 769: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 619)
            case 770: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 620, walls, turn tile
            case 771: return new Recipe(Animal.ELEPHANT, 2, false, "New: gears! Animals can't run through them.", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 621)
            case 772: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 622
            case 773: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 623)
            case 774: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 624)
            case 775: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 625
            case 776: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 626, turn tile
            case 777: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 627
            case 778: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 628)
            case 779: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 629
            case 780: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH); // new type (was like 630)
            case 781: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 631, turn tile
            case 782: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 632)
            case 783: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 633
            case 784: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 634
            case 785: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 635, turn tile
            case 786: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 636
            case 787: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 637)
            case 788: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 638)
            case 789: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 639
            case 790: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // like 640
            case 791: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 641, walls, turn tile
            case 792: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 642)
            case 793: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 643
            case 794: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 644
            case 795: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 645, walls, turn tile
            case 796: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 646
            case 797: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 647)
            case 798: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 648
            case 799: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 649
            case 800: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 650
            default: return null;
        }
    }

    /**
     * The Second floor's recipes before it was rebuilt at 10x10 (30 November 2026). The Third and Fourth floors
     * reuse them (the level 150 and 300 before), so they stay until those floors are rebuilt.
     */
    private static Recipe oldSecondFloor(int n) {
        switch (n) {
            // 351-390: the Chapel, the first 10x10 boards. Eases in (about like the Great hall), about half already
            // moving, about 1 in 5 with walls (pews). Starts mix elephants, lions and cats (wrap-around chains).
            case 351: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 352: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 353: return new Recipe(Animal.ELEPHANT, 0, false, "New: chapel pews! Animals can't run through them.", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 354: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 355: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 356: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 357: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withWalls(1, 3);
            case 358: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 359: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 360: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 361: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 362: return new Recipe(Animal.CAT, 0, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 363: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 364: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH);
            case 365: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 366: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 367: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 368: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 369: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 370: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 371: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 372: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 373: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 374: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(1, 3);
            case 375: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 376: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 377: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 378: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 379: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 380: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 381: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 382: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 383: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 384: return new Recipe(Animal.CAT, 0, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 385: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 386: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN).withWalls(1, 3);
            case 387: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 388: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 389: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 390: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            // 391-420: the Secret passage, a twisty tunnel: most levels have walls (rock). About as hard as the Chapel.
            case 391: return new Recipe(Animal.CAT, 0, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 392: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(1, 3);
            case 393: return new Recipe(Animal.LION, 2, false, "New: rock walls! Animals can't run through them.", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 394: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 395: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 396: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 397: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withWalls(1, 3);
            case 398: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 399: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 400: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 401: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 402: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN).withWalls(1, 3);
            case 403: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(1, 3);
            case 404: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 405: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withWalls(1, 3);
            case 406: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN).withWalls(1, 3);
            case 407: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 408: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 409: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withMoves(Move.SWERVE).withWalls(2, 4);
            case 410: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 411: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withMoves(Move.SWERVE).withWalls(2, 4);
            case 412: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 413: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 414: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 415: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 416: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withWalls(1, 3);
            case 417: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 418: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(1, 3);
            case 419: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 420: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN).withWalls(1, 3);
            // 421-460: the Map room. A bit harder: more two-animal moves and blockers. About 1 in 5 with walls (map tables).
            case 421: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 422: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 423: return new Recipe(Animal.ELEPHANT, 1, false, "New: map tables! Animals can't run through them.", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withWalls(1, 3);
            case 424: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 425: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 426: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 427: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 428: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 429: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(1, 3);
            case 430: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 431: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 432: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 433: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 434: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 435: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 436: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 437: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 438: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 439: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 440: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 441: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 442: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 443: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 444: return new Recipe(Animal.CAT, 0, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 445: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 446: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 447: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 448: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 449: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 450: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 451: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 452: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 453: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 454: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN).withWalls(1, 3);
            case 455: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 456: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 457: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 458: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 459: return new Recipe(Animal.CAT, 0, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 460: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            // 461-500: the Armory. Harder again, then the Second floor's boss at 500. About 1 in 5 with walls (weapon racks).
            case 461: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 462: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 463: return new Recipe(Animal.LION, 2, false, "New: weapon racks! Animals can't run through them.", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 464: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 465: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 466: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 467: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 468: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 469: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 470: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN);
            case 471: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 472: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 473: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 474: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 475: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP);
            case 476: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 477: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 478: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 479: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN).withWalls(1, 3);
            case 480: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE);
            case 481: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 482: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 483: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN);
            case 484: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 485: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 486: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 487: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 488: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 489: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 490: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 491: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 492: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 493: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 494: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 495: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 496: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 497: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withWalls(1, 3);
            case 498: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG);
            case 499: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 500: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(2, 4); // boss
            default: return null;
        }
    }

    /** The first trapdoor level, made by hand like level 1 (Matt): TrapdoorLab.intro, through LevelsCli make. */
    public static final int TRAPDOOR_INTRO = 951;

    /** The mouse-and-cats levels that open the Royal floor: {cats on the board, traps, cats in your hand}. Built by TrapLab.catsOnly. */
    static final java.util.Map<Integer, int[]> TRAP_INTRO = new java.util.HashMap<>();
    static {
        TRAP_INTRO.put(801, new int[] {2, 1, 1});
        TRAP_INTRO.put(802, new int[] {1, 1, 2});
    }

    /**
     * 801-860: the Royal floor's first two rooms, the Royal chambers (801-830) and the Wardrobe (831-860), 10x10,
     * with fresh recipes. Mousetraps come in at 801 and ramp up slowly: two levels with only the mouse and cats
     * (the hole straight ahead with a trap in between), then steering around traps in longer chains (803-807), then
     * the second card at 808 with easy levels where you spring a trap first (808-811). After that a mix of easy and
     * hard levels, with traps in about 1 level in 5 and walls (footstools) in about 1 in 5 in the Royal chambers.
     * The Wardrobe has no walls (Matt's call).
     * 861-920: the Sitting room (861-890) and Tower stairs (891-920), the same mix with the new puzzle types in
     * docs/STATUS.md worked in (two blockers and a waiting runner, moving levels with blockers, wrap-around chains
     * with traps, two traps to spring, turn tiles with traps), traps in 6 levels and walls (tea chests, stone
     * blocks) in 6 levels per room, and a few easy dog chains as breathers.
     * 921-950: the Throne room, the same mix with marble columns for walls. 950 is the floor's boss: like 800,
     * three animals to place and a couple of walls, plus a trap to spring.
     */
    private static Recipe royalFloor(int n) {
        Trick plain = Trick.PLAIN, free = Trick.FREEZE_RELEASE, wait = Trick.WAITING_RUNNER;
        switch (n) {
            // only the mouse and cats (TrapLab.catsOnly builds these; the recipe gives the checker's rules)
            case 801: return new Recipe(Animal.CAT, 0, false, "New: mousetraps!", plain);
            case 802: return new Recipe(Animal.CAT, 0, false, "", plain).withCatches(1);
            // steer around traps: moving levels with one CATCH or STOP, slowly harder (lane-blocker trap levels kept
            // leaving a trap that didn't matter)
            case 803: return new Recipe(Animal.BEAR, 0, false, "", plain).withMoves(Move.CATCH).withTraps(1, 1);
            case 804: return new Recipe(Animal.LION, 0, false, "", plain).withMoves(Move.STOP).withTraps(1, 1);
            case 805: return new Recipe(Animal.LION, 0, false, "", plain).withMoves(Move.CATCH).withTraps(1, 2);
            case 806: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTraps(1, 2);
            case 807: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP).withTraps(1, 2);
            // the second card (sprung traps are safe), with easy levels: send another animal over the trap first
            case 808: return new Recipe(Animal.BEAR, 0, false, "New: sprung traps are safe!", plain).withSpringTraps(1);
            case 809: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1);
            case 810: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withSpringTraps(1);
            case 811: return new Recipe(Animal.BEAR, 0, false, "", plain).withMoves(Move.CATCH).withSpringTraps(1);
            // the rest of the Royal chambers: a mix, traps in about 1 in 5, walls (footstools) in about 1 in 5
            case 812: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.CATCH);
            case 813: return new Recipe(Animal.LION, 1, false, "", plain).withWalls(1, 3);
            case 814: return new Recipe(Animal.CAT, 1, true, "", free);
            case 815: return new Recipe(Animal.LION, 0, false, "", plain).withMoves(Move.STOP).withTraps(1, 2);
            case 816: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 817: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP).withWalls(1, 3);
            case 818: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            case 819: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 820: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withSpringTraps(1);
            case 821: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            case 822: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE).withWalls(2, 4);
            case 823: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 824: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 825: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.CATCH).withTraps(1, 2);
            case 826: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 827: return new Recipe(Animal.ELEPHANT, 2, false, "", plain).withWalls(1, 3);
            case 828: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 829: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH).withWalls(1, 3);
            case 830: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE, Move.CATCH);
            // the Wardrobe: no walls; traps in about 1 in 5, easy and hard mixed
            case 831: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            case 832: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            case 833: return new Recipe(Animal.BEAR, 0, false, "", plain).withMoves(Move.CATCH).withSpringTraps(1);
            case 834: return new Recipe(Animal.CAT, 1, true, "", plain);
            case 835: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 836: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 837: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP);
            case 838: return new Recipe(Animal.ELEPHANT, 1, false, "", plain).withMoves(Move.CATCH).withTraps(1, 2);
            case 839: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 840: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 841: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 842: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.CATCH);
            case 843: return new Recipe(Animal.LION, 0, false, "", free).withSpringTraps(1);
            case 844: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 845: return new Recipe(Animal.CAT, 2, true, "", plain);
            case 846: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            case 847: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 848: return new Recipe(Animal.LION, 0, false, "", free).withMoves(Move.STOP).withTraps(1, 2);
            case 849: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 850: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE, Move.CATCH);
            case 851: return new Recipe(Animal.CAT, 1, true, "", free);
            case 852: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            case 853: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withSpringTraps(1).withTraps(0, 1);
            case 854: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 855: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 856: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE);
            case 857: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP);
            case 858: return new Recipe(Animal.LION, 0, false, "", plain).withMoves(Move.CATCH).withTraps(1, 2);
            case 859: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 860: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            // the Sitting room: new puzzle types mixed in; traps in 6 levels, walls (tea chests) in 6
            case 861: return new Recipe(Animal.DOG, 1, false, "", plain);
            case 862: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 863: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            case 864: return new Recipe(Animal.LION, 1, false, "", plain).withWalls(1, 3);
            case 865: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 866: return new Recipe(Animal.CAT, 1, true, "", plain).withTraps(1, 2);
            case 867: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 868: return new Recipe(Animal.DOG, 0, false, "", plain);
            case 869: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withWalls(1, 3).withSpringTraps(1);
            case 870: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 871: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 872: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(2);
            case 873: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP).withWalls(1, 3);
            case 874: return new Recipe(Animal.CAT, 1, true, "", free);
            case 875: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP).withTraps(1, 2);
            case 876: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 877: return new Recipe(Animal.DOG, 1, false, "", plain).withWalls(1, 3);
            case 878: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 879: return new Recipe(Animal.LION, 0, false, "", plain).withTurnTiles(1).withSpringTraps(1);
            case 880: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 881: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 882: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH).withWalls(1, 3);
            case 883: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 884: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 885: return new Recipe(Animal.DOG, 0, false, "", plain);
            case 886: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 887: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            case 888: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE).withWalls(2, 4);
            case 889: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTurnTiles(1).withTraps(1, 2);
            case 890: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            // the Tower stairs: the same mix; traps in 6 levels, walls (stone blocks) in 6
            case 891: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 892: return new Recipe(Animal.DOG, 1, false, "", plain).withWalls(1, 3);
            case 893: return new Recipe(Animal.LION, 0, false, "", plain).withMoves(Move.STOP);
            case 894: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 895: return new Recipe(Animal.CAT, 1, true, "", plain);
            case 896: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 897: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withWalls(1, 3).withSpringTraps(1);
            case 898: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 899: return new Recipe(Animal.DOG, 0, false, "", plain);
            case 900: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 901: return new Recipe(Animal.LION, 1, false, "", plain).withWalls(1, 3);
            case 902: return new Recipe(Animal.CAT, 1, true, "", plain).withTraps(1, 2);
            case 903: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 904: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 905: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP).withWalls(1, 3);
            case 906: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(2);
            case 907: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 908: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 909: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            case 910: return new Recipe(Animal.DOG, 1, false, "", plain);
            case 911: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP).withTraps(1, 2);
            case 912: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 913: return new Recipe(Animal.ELEPHANT, 2, false, "", plain).withWalls(1, 3);
            case 914: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 915: return new Recipe(Animal.LION, 0, false, "", plain).withTurnTiles(1).withSpringTraps(1);
            case 916: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 917: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 918: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE).withWalls(2, 4);
            case 919: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTurnTiles(1).withTraps(1, 2);
            case 920: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE, Move.CATCH);
            // the Throne room: traps in 6 levels and walls (marble columns) in 6, counting the boss
            case 921: return new Recipe(Animal.DOG, 1, false, "", plain);
            case 922: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 923: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1);
            case 924: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 925: return new Recipe(Animal.LION, 1, false, "", plain).withWalls(1, 3);
            case 926: return new Recipe(Animal.CAT, 1, true, "", free);
            case 927: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 928: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP).withTraps(1, 2);
            case 929: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 930: return new Recipe(Animal.DOG, 0, false, "", plain);
            case 931: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP).withWalls(1, 3);
            case 932: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 933: return new Recipe(Animal.CAT, 1, true, "", plain).withTraps(1, 2);
            case 934: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 935: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 936: return new Recipe(Animal.ELEPHANT, 2, false, "", plain).withWalls(1, 3);
            case 937: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(2);
            case 938: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 939: return new Recipe(Animal.DOG, 1, false, "", plain);
            case 940: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 941: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE).withWalls(2, 4);
            case 942: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 943: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 944: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP);
            case 945: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 946: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 947: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withWalls(1, 3).withSpringTraps(1);
            case 948: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 949: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            // the boss: three to place, walls, and a trap to spring first
            case 950: return new Recipe(Animal.LION, 1, false, "", plain).withWalls(2, 4).withSpringTraps(1);
            default: return null;
        }
    }

    /**
     * 951-1100: the Towers and roof, 10x10: the Battlements (951-975), Aviary (976-1000), Watchtower (1001-1025),
     * Belfry (1026-1050) and Crown vault (1051-1075, the floor's boss at 1075), then the Tower top (1076-1100), the
     * finale, the hardest room, with walls again (about 1 level in 5, Matt) and the castle's last boss at 1100.
     * The floor's rooms have 25 levels each so every room ends on a 5 or a 0 (Matt).
     * Trapdoors come in at 951 (made by hand, TrapdoorLab.intro: no recipe here), then five easy levels to learn
     * them (952-956), then trapdoors only now and then, about 1 level in 7 (Matt). Mousetraps carry on at about
     * 1 level in 7 and a turn tile turns up now and then. No walls on this floor (Matt) until the Tower top.
     */
    private static Recipe towersFloor(int n) {
        Trick plain = Trick.PLAIN, free = Trick.FREEZE_RELEASE, wait = Trick.WAITING_RUNNER;
        switch (n) {
            // learning trapdoors: a chain through a trapdoor, slowly longer, then a second animal to place
            case 952: return new Recipe(Animal.DOG, 0, false, "", plain).withTrapdoors(1);
            case 953: return new Recipe(Animal.BEAR, 0, false, "", plain).withTrapdoors(1);
            case 954: return new Recipe(Animal.LION, 0, false, "", plain).withTrapdoors(1);
            case 955: return new Recipe(Animal.BEAR, 0, false, "", plain).withCatches(1).withTrapdoors(1);
            case 956: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withTrapdoors(1);
            // the rest of the Battlements: a mix, trapdoors now and then
            case 957: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            case 958: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 959: return new Recipe(Animal.CAT, 1, true, "", plain);
            case 960: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 961: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1);
            case 962: return new Recipe(Animal.LION, 0, false, "", free).withTrapdoors(1);
            case 963: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 964: return new Recipe(Animal.DOG, 1, false, "", plain);
            case 965: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 966: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 967: return new Recipe(Animal.CAT, 1, true, "", plain).withTraps(1, 2);
            case 968: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 969: return new Recipe(Animal.ELEPHANT, 0, false, "", wait).withTrapdoors(1);
            case 970: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 971: return new Recipe(Animal.LION, 0, false, "", plain).withTurnTiles(1).withSpringTraps(1);
            case 972: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 973: return new Recipe(Animal.DOG, 0, false, "", plain);
            case 974: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP);
            case 975: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTrapdoors(1);
            // the Aviary: the same mix
            case 976: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 977: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 978: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 979: return new Recipe(Animal.DOG, 1, false, "", plain);
            case 980: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP).withTraps(1, 2);
            case 981: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 982: return new Recipe(Animal.LION, 1, false, "", plain).withTrapdoors(1);
            case 983: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 984: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 985: return new Recipe(Animal.CAT, 1, true, "", free);
            case 986: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(2);
            case 987: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 988: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            case 989: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1).withTrapdoors(1);
            case 990: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 991: return new Recipe(Animal.DOG, 0, false, "", plain);
            case 992: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 993: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 994: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTurnTiles(1).withTraps(1, 2);
            case 995: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 996: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withTrapdoors(1);
            case 997: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE);
            case 998: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP);
            case 999: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.STOP);
            case 1000: return new Recipe(Animal.LION, 1, false, "", plain).withSpringTraps(1);
            // the Watchtower: the same mix, trapdoors about 1 level in 7, mousetraps about as often, one turn tile; harder than 951-1000
            // (Matt's review of #65: fewer one-animal levels, more three-animal ones, an average score of about 12)
            case 1001: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE);
            case 1002: return new Recipe(Animal.LION, 0, false, "", free).withCatches(1);
            case 1003: return new Recipe(Animal.LION, 1, false, "", free).withTrapdoors(1);
            case 1004: return new Recipe(Animal.CAT, 1, true, "", free).withCatches(1);
            case 1005: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 1006: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1);
            case 1007: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 1008: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 1009: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 1010: return new Recipe(Animal.LION, 1, false, "", plain).withTrapdoors(1);
            case 1011: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 1012: return new Recipe(Animal.CAT, 1, true, "", plain).withTraps(1, 2);
            case 1013: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 1014: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 1015: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 1016: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 1017: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withTrapdoors(1);
            case 1018: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.STOP);
            case 1019: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 1020: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            case 1021: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 1022: return new Recipe(Animal.LION, 0, false, "", plain).withTurnTiles(1).withSpringTraps(1);
            case 1023: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP);
            case 1024: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1).withTrapdoors(1);
            case 1025: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP);
            // the Belfry: the same mix
            case 1026: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP);
            case 1027: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.STOP);
            case 1028: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 1029: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(2);
            case 1030: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTrapdoors(1);
            case 1031: return new Recipe(Animal.CAT, 1, true, "", free);
            case 1032: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 1033: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 1034: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 1035: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP).withTraps(1, 2);
            case 1036: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 1037: return new Recipe(Animal.LION, 1, false, "", free).withTrapdoors(1);
            case 1038: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 1039: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 1040: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 1041: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1);
            case 1042: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 1043: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 1044: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withTrapdoors(1);
            case 1045: return new Recipe(Animal.CAT, 1, true, "", free);
            case 1046: return new Recipe(Animal.ELEPHANT, 1, false, "", plain).withMoves(Move.CATCH).withTurnTiles(1).withTraps(1, 2);
            case 1047: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 1048: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE);
            case 1049: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP);
            case 1050: return new Recipe(Animal.LION, 1, false, "", plain).withTrapdoors(1);
            // the Crown vault: the same mix, then the floor's boss
            case 1051: return new Recipe(Animal.DOG, 1, false, "", plain);
            case 1052: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 1053: return new Recipe(Animal.CAT, 1, true, "", plain).withTraps(1, 2);
            case 1054: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 1055: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 1056: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withTrapdoors(1);
            case 1057: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 1058: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 1059: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 1060: return new Recipe(Animal.LION, 1, false, "", plain).withSpringTraps(1);
            case 1061: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 1062: return new Recipe(Animal.CAT, 0, true, "", free).withCatches(1);
            case 1063: return new Recipe(Animal.LION, 1, false, "", free).withTrapdoors(1);
            case 1064: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTurnTiles(1).withTraps(1, 2);
            case 1065: return new Recipe(Animal.CAT, 1, true, "", free);
            case 1066: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.SWERVE, Move.CATCH);
            case 1067: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP, Move.CATCH);
            case 1068: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH);
            case 1069: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1).withTrapdoors(1);
            case 1070: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 1071: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 1072: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP);
            case 1073: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.STOP);
            case 1074: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE);
            case 1075: return new Recipe(Animal.LION, 1, false, "", plain).withSpringTraps(1).withTrapdoors(1); // boss: three to place, a trap to spring and a trapdoor
            // the Tower top: the finale, the hardest room: everything together, walls again in about 1 level in 5
            case 1076: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.STOP);
            case 1077: return new Recipe(Animal.ELEPHANT, 2, false, "", wait);
            case 1078: return new Recipe(Animal.LION, 1, false, "", plain).withWalls(1, 3);
            case 1079: return new Recipe(Animal.CAT, 1, true, "", free).withCatches(1);
            case 1080: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withTrapdoors(1);
            case 1081: return new Recipe(Animal.LION, 2, false, "", plain).withMoves(Move.CATCH);
            case 1082: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.STOP).withWalls(1, 3);
            case 1083: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(2);
            case 1084: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withMoves(Move.SWERVE);
            case 1085: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.CAT, Animal.DOG);
            case 1086: return new Recipe(Animal.CAT, 1, true, "", plain).withTraps(1, 2);
            case 1087: return new Recipe(Animal.ELEPHANT, 2, false, "", plain).withWalls(1, 3);
            case 1088: return new Recipe(Animal.LION, 1, false, "", free).withTrapdoors(1);
            case 1089: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withCatches(1);
            case 1090: return new Recipe(Animal.ELEPHANT, 0, false, "", free).withMoves(Move.SWERVE, Move.STOP);
            case 1091: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTurnTiles(1).withTraps(1, 2);
            case 1092: return new Recipe(Animal.LION, 1, false, "", free).withMoves(Move.CATCH).withWalls(1, 3);
            case 1093: return new Recipe(Animal.LION, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 1094: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP).withTraps(1, 2);
            case 1095: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1).withTrapdoors(1);
            case 1096: return new Recipe(Animal.ELEPHANT, 1, false, "", free).withCatches(1);
            case 1097: return new Recipe(Animal.LION, 1, false, "", plain).withMoves(Move.SWERVE).withWalls(2, 4);
            case 1098: return new Recipe(Animal.ELEPHANT, 1, false, "", wait).withMoves(Move.STOP);
            case 1099: return new Recipe(Animal.ELEPHANT, 2, false, "", free).withBlockers(Animal.DOG, Animal.BEAR);
            case 1100: return new Recipe(Animal.LION, 0, false, "", plain).withWalls(1, 3).withSpringTraps(2).withTrapdoors(1); // the castle's last boss: walls, two traps to spring and a trapdoor
            default: return null;
        }
    }
}
