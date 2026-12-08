package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Designs a level on purpose instead of hoping a random board is good.
 *
 * <p>It builds the chain forward from the first animal you place, one link at a time. After every
 * placement it runs the simulator to confirm the new link really gets scared, at the right moment,
 * and that nothing on the board moves before you place anything. Tricks from the {@link Recipe}
 * are built in as special links. The chain ends with the mouse beside the last runner's path and
 * the hole straight ahead of it. Recipes can also put animals in the mouse's path to the hole, each
 * cleared by its own short chain that you start ("clear the path"), which is how you get more
 * animals in hand.
 *
 * <p>Already-moving levels ({@link Recipe#moves}) put the starter on the board, so the chain runs on its
 * own when you press Go, and your animals steer it instead: a SWERVE animal turns a runner the right
 * way, a CATCH animal is a chain link taken off the board for you to put back, and a STOP animal
 * halts a runner before it scares a "spoiler" that would ruin the run. {@link LevelChecker} still has
 * the final say on every level.
 */
public final class ChainBuilder {

    private ChainBuilder() {
    }

    /** Builds one candidate level for the recipe, or returns null if this attempt got stuck. */
    static Level build(Recipe recipe, LevelGenerator.Rng rng, String name) {
        List<Step> plan = plan(recipe, rng);
        if (plan == null || plan.isEmpty()) {
            return null;   // empty: a recipe with no chain animals (the mouse-and-cats levels 801-802, which MousetrapLevels makes)
        }
        Draft d = new Draft(recipe.size);
        boolean wrap = recipe.wrapAround;
        d.moving = recipe.moving();
        d.mouseTurns = recipe.mouseTurns;
        if (d.moving && wrap) {
            return null;
        }
        // Which links get a SWERVE: your animal turns the runner before that link's animal is placed.
        boolean[] swerveAt = new boolean[plan.size()];
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.SWERVE) {
                List<Integer> free = new ArrayList<>();
                for (int k = 1; k < plan.size(); k++) {
                    if (!swerveAt[k] && !plan.get(k).attached) {
                        free.add(k);
                    }
                }
                if (free.isEmpty()) {
                    return null;
                }
                swerveAt[rng.pick(free)] = true;
            }
        }
        // Which links get a turn tile: the runner before that link turns on the tile, onto the stretch
        // where the link's animal goes.
        boolean[] turnAt = new boolean[plan.size()];
        for (int t = 0; t < recipe.turnTiles; t++) {
            List<Integer> free = new ArrayList<>();
            for (int k = 1; k < plan.size(); k++) {
                if (!swerveAt[k] && !turnAt[k] && !plan.get(k).attached) {
                    free.add(k);
                }
            }
            if (free.isEmpty()) {
                return null;
            }
            turnAt[rng.pick(free)] = true;
        }
        // Where the trapdoor pair goes: the runner before that link (or before the mouse, at plan.size())
        // drops through, and the link's animal (or the mouse) waits along the stretch after the second trapdoor.
        int doorAt = -1;
        if (recipe.trapdoors > 0) {
            List<Integer> free = new ArrayList<>();
            for (int k = 1; k < plan.size(); k++) {
                if (!swerveAt[k] && !turnAt[k] && !plan.get(k).attached) {
                    free.add(k);
                }
            }
            if (!wrap) {
                free.add(plan.size());
            }
            if (free.isEmpty()) {
                return null;
            }
            doorAt = rng.pick(free);
        }
        // Which link is a traffic jam: your animal is that link, held up beside the runner before it and then turned
        // onto its way by your other animal; the link after it (or the mouse) goes beside its new way.
        int jamAt = -1;
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.JAM) {
                List<Integer> free = new ArrayList<>();
                for (int k = 1; k < plan.size() && !wrap; k++) {
                    boolean nextFree = k + 1 == plan.size() ? doorAt != plan.size()
                            : !swerveAt[k + 1] && !turnAt[k + 1] && doorAt != k + 1 && !plan.get(k + 1).attached;
                    if (!swerveAt[k] && !turnAt[k] && doorAt != k && plan.get(k).trick == Recipe.Trick.PLAIN
                            && !plan.get(k).attached && nextFree) {
                        free.add(k);
                    }
                }
                if (free.isEmpty() || jamAt >= 0) {
                    return null;   // one jam per level
                }
                jamAt = rng.pick(free);
            }
        }

        // First link: your first animal right behind the first chain animal.
        boolean placedFirst = false;
        for (int t = 0; t < Draft.TRIES_PER_STEP && !placedFirst; t++) {
            int x = 1 + (int) (rng.next() * (d.n - 2));
            int y = 1 + (int) (rng.next() * (d.n - 2));
            int[] dir = Draft.DIRS[(int) (rng.next() * 4)];
            int tx = x - dir[0];
            int ty = y - dir[1];
            if (!d.free(x, y) || !d.free(tx, ty) || !d.free(x + dir[0], y + dir[1])) {
                continue;
            }
            if (d.moving) {
                d.add(recipe.trigger, tx, ty); // on the board: the chain starts by itself
            } else {
                d.placed.add(new Piece(recipe.trigger, tx, ty));
            }
            d.tx = tx;
            d.ty = ty;
            d.chain.add(d.add(plan.get(0).runner, x, y));
            placedFirst = true;
        }
        if (!placedFirst) {
            return null;
        }
        if (!ChainSteps.applyTrickAtFirst(d, plan.get(0), rng)) {
            return null;
        }
        if (wrap && d.mouseTurns > 0 && !MouseAndHole.stopMouseShort(d, rng)) {
            return null;
        }

        for (int s = 1; s < plan.size(); s++) {
            if (plan.get(s).attached) {
                if (!ChainSteps.attachWaiting(d, plan.get(s), rng)) {
                    return null;
                }
                continue;
            }
            boolean ok = s == doorAt ? ChainSteps.dropThenStep(d, plan.get(s), rng, wrap && s == plan.size() - 1, false)
                    : s == jamAt ? HandTricks.jamThenStep(d, plan.get(s), rng)
                    : turnAt[s] ? ChainSteps.turnThenStep(d, plan.get(s), rng, wrap && s == plan.size() - 1)
                    : ChainSteps.applyStep(d, plan.get(s), rng, wrap && s == plan.size() - 1, swerveAt[s]);
            if (!ok) {
                return null;
            }
        }
        if (!wrap && (doorAt == plan.size() ? !ChainSteps.dropThenStep(d, null, rng, false, true) : !MouseAndHole.placeMouseAndHole(d, rng, HandTricks.takeFrom(d)))) {
            return null;
        }
        if (jamAt >= 0 && !HandTricks.jamToHand(d)) {
            return null;
        }
        if (wrap && d.holeX == -1) {
            return null;
        }
        if (!Simulator.run(d.level(), d.placed).win) {
            return null;
        }
        for (int k = 0; k < recipe.laneBlockers; k++) {
            if (!BlockingTricks.addLaneBlocker(d, rng, wrap, recipe.blockers)) {
                return null;
            }
        }
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.STOP && !BlockingTricks.addStop(d, rng, false)) {
                return null;
            }
        }
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.PIN && !BlockingTricks.addPin(d, rng)) {
                return null;
            }
            if (m == Recipe.Move.STANDOFF && !BlockingTricks.addStandoff(d, rng)) {
                return null;
            }
        }
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.SANDWICH && !HandTricks.sandwichOffBoard(d, rng)) {
                return null;
            }
        }
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.CATCH && !HandTricks.takeOffBoard(d, rng)) {
                return null;
            }
        }
        for (int k = 0; k < recipe.decoys; k++) {
            if (!Decoys.addDecoy(d, rng)) {
                return null;
            }
        }
        for (int k = 0; k < recipe.herrings; k++) {
            if (!Decoys.addHerring(d, rng)) {
                return null;
            }
        }
        // Walls that stop a runner before a spoiler: up to half the walls, the rest come from closing off
        // other solutions (see candidate()).
        int stopWalls = recipe.wallsMax == 0 ? 0 : (int) (rng.next() * (recipe.wallsMax / 2 + 1));
        for (int k = 0; k < stopWalls; k++) {
            BlockingTricks.addStop(d, rng, true);
        }
        Level built = assemble(d, recipe, name);
        // the trapdoors have to matter: without them, the intended solution must fail
        if (built != null && !built.trapdoors.isEmpty()
                && Simulator.run(built.withTrapdoors(Collections.<int[]>emptyList()), built.solution).win) {
            return null;
        }
        return built;
    }

    /** Turns the recipe into steps: which chain animals appear and where the tricks go. */
    private static List<Step> plan(Recipe recipe, LevelGenerator.Rng rng) {
        List<Animal> types = new ArrayList<>();
        Animal t = Draft.prey(recipe.trigger);
        if (recipe.wrapAround) {
            if (recipe.trigger != Animal.CAT) {
                return null;
            }
            // mouse, elephant, lion, bear, dog, cat ... and the cat brings the chain back to the mouse
            for (int k = 0; k < 6; k++) {
                types.add(t);
                t = Draft.prey(t);
            }
        } else {
            while (t != Animal.MOUSE) {
                types.add(t);
                t = Draft.prey(t);
            }
        }
        // Choose where each trick goes; a trick uses two (freeze) or three (waiting) chain types.
        int[] at = new int[types.size()];
        java.util.Arrays.fill(at, -1);
        // Never on the first link (your animal could send it any way, which gives extra solutions),
        // and never on the wrap-around mouse.
        int firstUsable = 1;
        Recipe.Trick[] tricks = withSandwiches(recipe);
        for (int k = 0; k < tricks.length; k++) {
            Recipe.Trick trick = tricks[k];
            if (trick == Recipe.Trick.PLAIN) {
                continue;
            }
            int width = trick == Recipe.Trick.FREEZE_RELEASE ? 2 : 3;
            List<Integer> options = new ArrayList<>();
            for (int i = firstUsable; i + width <= types.size(); i++) {
                boolean clear = true;
                for (int j = i; j < i + width; j++) {
                    clear &= at[j] == -1;
                }
                if (clear) {
                    options.add(i);
                }
            }
            if (options.isEmpty()) {
                return attachedPlan(recipe, types, rng);
            }
            int i = rng.pick(options);
            for (int j = i; j < i + width; j++) {
                at[j] = k;
            }
            at[i] = 100 + k; // marks where the trick starts
        }
        List<Step> plan = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            if (at[i] >= 100) {
                Recipe.Trick trick = tricks[at[i] - 100];
                if (trick == Recipe.Trick.FREEZE_RELEASE) {
                    plan.add(new Step(trick, types.get(i), types.get(i + 1), types.get(i)));
                    i += 1;
                } else {
                    plan.add(new Step(trick, types.get(i), types.get(i + 2), types.get(i + 1)));
                    i += 2;
                }
            } else {
                plan.add(new Step(Recipe.Trick.PLAIN, types.get(i), null, null));
            }
        }
        return plan;
    }

    /**
     * Freeze-release and a waiting runner in a chain too short to hold them one after the other (an elephant
     * chain has 4 links; the two need 5): the animal the freeze releases is also the blocker the waiting runner
     * is stuck behind, so they share a link. Only for recipes with exactly these two tricks.
     */
    private static List<Step> attachedPlan(Recipe recipe, List<Animal> types, LevelGenerator.Rng rng) {
        boolean free = recipe.has(Recipe.Trick.FREEZE_RELEASE);
        boolean wait = recipe.has(Recipe.Trick.WAITING_RUNNER);
        int tricks = 0;
        for (Recipe.Trick t : recipe.tricks) {
            tricks += t == Recipe.Trick.PLAIN ? 0 : 1;
        }
        if (!free || !wait || tricks != 2 || recipe.wrapAround) {
            return null;
        }
        List<Integer> options = new ArrayList<>();   // where the freeze starts: it takes i, i+1; the wait i+2, i+3
        for (int i = 0; i + 4 <= types.size(); i++) {
            options.add(i);
        }
        if (options.isEmpty()) {
            return null;
        }
        int at = rng.pick(options);
        List<Step> plan = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            if (i == at) {
                plan.add(new Step(Recipe.Trick.FREEZE_RELEASE, types.get(i), types.get(i + 1), types.get(i)));
                plan.add(new Step(Recipe.Trick.WAITING_RUNNER, null, types.get(i + 3), types.get(i + 2), true));
                i += 3;
            } else {
                plan.add(new Step(Recipe.Trick.PLAIN, types.get(i), null, null));
            }
        }
        return plan;
    }

    /** The recipe's tricks, plus a freeze-release for each SANDWICH (its two holders become yours at the end). */
    private static Recipe.Trick[] withSandwiches(Recipe recipe) {
        List<Recipe.Trick> out = new ArrayList<>(java.util.Arrays.asList(recipe.tricks));
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.SANDWICH) {
                out.add(Recipe.Trick.FREEZE_RELEASE);
            }
        }
        return out.toArray(new Recipe.Trick[0]);
    }

    /** The finished level. Your animals are listed in chain order, which is the order hints reveal them. */
    private static Level assemble(Draft d, Recipe recipe, String name) {
        List<Animal> hand = new ArrayList<>();
        for (Piece p : d.placed) {
            if (p.type == Animal.MOUSE) {
                return null; // there is only ever one mouse
            }
            hand.add(p.type);
        }
        hand.sort((a, b) -> a.id().compareTo(b.id()));
        return new Level(name, recipe.tip, d.n, d.n, d.holeX, d.holeY, d.walls, d.fixed, hand,
                new ArrayList<>(d.placed), d.turns, Collections.<int[]>emptyList(), d.doors);
    }

    /** A finished, checked level and how interesting it scored. */
    public static final class Built {
        public final Level level;
        public final LevelChecker.Verdict verdict;
        public final double score;
        public final long seed;
        /**
         * For the builder test: a seed whose own thread found a level passing the checker after {@link #replayTries}
         * candidates, the fewest of all the threads (see {@link BuilderSeeds}). 0 tries if not known.
         */
        public long replaySeed;
        public int replayTries;

        Built(Level level, LevelChecker.Verdict verdict, double score, long seed) {
            this.level = level;
            this.verdict = verdict;
            this.score = score;
            this.seed = seed;
        }
    }

    /**
     * Builds candidates on several threads, keeps those that pass {@link LevelChecker}, and returns the
     * most interesting once {@code want} have passed (or when time runs out with at least one).
     */
    public static Built find(Recipe recipe, String name, long baseSeed, int threads, int want, long timeoutSeconds)
            throws InterruptedException {
        return find(recipe, name, baseSeed, threads, want, timeoutSeconds, java.util.Collections.emptyMap());
    }

    /**
     * Like {@link #find(Recipe, String, long, int, int, long)}, but keeps the animals you place in a level
     * varied: {@code recent} counts the animals placed in the levels just before this one, and candidates
     * whose hand repeats the most common of those lose points, so rarer animals win.
     */
    public static Built find(Recipe recipe, String name, long baseSeed, int threads, int want, long timeoutSeconds,
                             java.util.Map<Animal, Integer> recent) throws InterruptedException {
        return find(recipe, name, baseSeed, threads, want, timeoutSeconds, recent, l -> true);
    }

    /** Like the others, with a filter and an extra penalty when choosing among candidates (see {@link Techniques#repeatPenalty}). */
    public static Built find(Recipe recipe, String name, long baseSeed, int threads, int want, long timeoutSeconds,
                             java.util.Map<Animal, Integer> recent, java.util.function.Predicate<Level> keep)
            throws InterruptedException {
        return find(recipe, name, baseSeed, threads, want, timeoutSeconds, recent, keep, l -> 0);
    }

    /**
     * Like the others, but only keeps levels that {@code keep} accepts as well (for example only those whose
     * solution uses a certain technique, see {@link Techniques}). Used by the dry runs of new techniques.
     */
    public static Built find(Recipe recipe, String name, long baseSeed, int threads, int want, long timeoutSeconds,
                             java.util.Map<Animal, Integer> recent, java.util.function.Predicate<Level> keep,
                             java.util.function.ToDoubleFunction<Level> penalty) throws InterruptedException {
        List<Built> found = findAll(recipe, name, baseSeed, threads, want, timeoutSeconds, keep);
        Built best = null;
        double bestValue = 0;
        for (Built b : found) {
            double value = b.score - handPenalty(b.level.inventory, recent) - penalty.applyAsDouble(b.level);
            if (best == null || value > bestValue) {
                best = b;
                bestValue = value;
            }
        }
        return best;
    }

    /**
     * Every level found (up to {@code want}, or all found by the timeout) that passes the checker, shows the recipe's
     * patterns and {@code keep} accepts. Each carries the seed the builder test would replay (the same for all). Used by
     * the pool step (LevelsCli pool), which builds several levels per slot and picks among them afterwards.
     */
    public static List<Built> findAll(Recipe recipe, String name, long baseSeed, int threads, int want, long timeoutSeconds,
                                      java.util.function.Predicate<Level> keep) throws InterruptedException {
        LevelRules rules = recipe.rules();
        List<Built> found = Collections.synchronizedList(new ArrayList<>());
        long[] replay = {0, 0};   // seed, tries: the thread that first passed the checker in the fewest candidates
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(threads);
        for (int t = 0; t < threads; t++) {
            final long seed = baseSeed + t;
            pool.submit(() -> {
                LevelGenerator.Rng rng = new LevelGenerator.Rng(seed);
                int tries = 0;
                boolean passed = false;
                while (found.size() < want && !Thread.currentThread().isInterrupted()) {
                    Level candidate = candidate(recipe, rng, name);
                    tries++;
                    if (candidate == null) {
                        continue;
                    }
                    LevelChecker.Verdict v = LevelChecker.check(candidate, rules);
                    if (v != null && !recipe.shows(candidate)) {
                        v = null;   // it doesn't show the patterns the recipe asks for
                    }
                    if (v != null && !passed) {   // what the builder test would find replaying this seed
                        passed = true;
                        synchronized (replay) {
                            if (replay[1] == 0 || tries < replay[1]) {
                                replay[0] = seed;
                                replay[1] = tries;
                            }
                        }
                    }
                    if (v != null && keep.test(candidate)) {
                        // keep the builder's chain-ordered solution (hints reveal it in this order)
                        found.add(new Built(candidate, v, Interest.score(candidate), seed));
                    }
                }
            });
        }
        pool.shutdown();
        long deadline = System.currentTimeMillis() + timeoutSeconds * 1000;
        while (found.size() < want && System.currentTimeMillis() < deadline && !pool.isTerminated()) {
            pool.awaitTermination(200, java.util.concurrent.TimeUnit.MILLISECONDS);
        }
        pool.shutdownNow();
        pool.awaitTermination(10, java.util.concurrent.TimeUnit.SECONDS);
        List<Built> out;
        synchronized (found) {
            out = new ArrayList<>(found);
        }
        synchronized (replay) {
            for (Built b : out) {
                b.replaySeed = replay[0];
                b.replayTries = (int) replay[1];
            }
        }
        return out;
    }

    /**
     * One candidate level: built by {@link #build}; then, for recipes with mousetraps, a trap goes on the
     * mouse's way with one more animal for you to spring it, and traps go where other solutions' mice
     * would run; then, for
     * recipes with walls, other solutions are closed off with walls on the squares they use. Returns null
     * if the trap or wall count is out of range. The caller still runs {@link LevelChecker}.
     */
    static Level candidate(Recipe recipe, LevelGenerator.Rng rng, String name) {
        Level level = build(recipe, rng, name);
        for (int t = 0; t < recipe.springTraps && level != null; t++) {
            level = ClosingOff.addSpringer(level, rng);
        }
        if (level != null && recipe.trapsMax > 0) {
            level = ClosingOff.closeOffWithTraps(level, recipe.trapsMax);
            int closing = level == null ? 0 : level.traps.size() - recipe.springTraps;
            if (level == null || closing < recipe.trapsMin || closing > recipe.trapsMax) {
                return null;
            }
        }
        if (level != null && recipe.wallsMax > 0) {
            level = ClosingOff.closeOffOtherSolutions(level, recipe.wallsMax);
            if (level == null || level.walls.size() < recipe.wallsMin || level.walls.size() > recipe.wallsMax) {
                return null;
            }
        }
        // a wall can take over a trap's job, so the traps are checked once the walls are in
        if (level != null && !level.traps.isEmpty() && !TrapLab.trapsDoTheirJob(level, recipe.springTraps)) {
            return null;
        }
        return level;
    }

    /** Points off for placing animals that were already common in the levels just before (0 when no history). */
    static double handPenalty(List<Animal> hand, java.util.Map<Animal, Integer> recent) {
        int total = 0;
        for (int c : recent.values()) {
            total += c;
        }
        if (total == 0) {
            return 0;
        }
        double penalty = 0;
        for (Animal a : hand) {
            penalty += 100.0 * recent.getOrDefault(a, 0) / total;
        }
        return penalty;
    }
}
