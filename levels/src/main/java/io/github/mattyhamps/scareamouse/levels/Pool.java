package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Build then arrange (Matt, 2 December 2026). Building a room one level at a time against the levels before it kept
 * getting stuck: a level could need a pattern that the levels just before had used by chance. So instead:
 * <ol>
 *   <li>{@link #build}: for each slot, several finished levels from its recipe, each built on its own (nothing waits
 *   on another slot, so the slots can spread over many machines). Each shows the recipe's moves and a puzzle pattern
 *   (unless the slot is a breather).</li>
 *   <li>{@link #arrange}: one level per slot, chosen so the room's repeat limits, the style rule, the pattern rules and
 *   the no-repeat rule all hold, preferring the most interesting levels and boards unlike the ones just before. The
 *   recipes stay in their planned order, so the difficulty ramp and the breathers stay where they were designed.</li>
 * </ol>
 * A pool is a folder with {@code N.json} (the slot's levels) and {@code N.seeds} (the builder-test seed and tries).
 */
final class Pool {
    private Pool() {
    }

    /** index.html, from the repo root (the command line) or from levels/ (the tests). */
    static final Path HTML = Files.exists(Paths.get("web/src/main/webapp/index.html"))
            ? Paths.get("web/src/main/webapp/index.html") : Paths.get("../web/src/main/webapp/index.html");
    private static final java.util.Map<Integer, Techniques.Room> ROOM = new java.util.HashMap<>();
    private static final java.util.Map<Integer, Techniques.Room> SCOPE = new java.util.HashMap<>();

    /** What every level in a slot's pool must show: the recipe's moves, its patterns, and a pattern unless a breather. */
    static boolean fits(Level l, Recipe recipe, int n) {
        Techniques.Tags t = Techniques.of(l);
        Set<Techniques.Tag> must = EnumSet.copyOf(Recipe.wants(n));
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.PIN) {
                must.add(Techniques.Tag.PIN);
            } else if (m == Recipe.Move.STANDOFF) {
                must.add(Techniques.Tag.STANDOFF);
            } else if (m == Recipe.Move.JAM) {
                must.add(Techniques.Tag.TRAFFIC_JAM);
            } else if (m == Recipe.Move.SANDWICH) {
                must.add(Techniques.Tag.SANDWICH);
            }
        }
        if (recipe.mouseTurns >= 2) {
            must.add(Techniques.Tag.MOUSE_TURNS);
        }
        return t.tags.containsAll(must) && (recipe.breather() || Techniques.showsPattern(t));
    }

    /**
     * pool FROM TO: builds up to {@code per} levels for each slot (whatever it finds in {@code timeout} seconds).
     * {@code newFrom..newTo} are all the levels being made (a machine pools only its share of them): the levels outside
     * that stay, so their patterns count against the limits.
     */
    static void build(List<Level> levels, int from, int to, int newFrom, int newTo, int per, long timeout, Path dir)
            throws IOException, InterruptedException {
        Files.createDirectories(dir);
        int threads = Runtime.getRuntime().availableProcessors();
        for (int n = from; n <= to; n++) {
            Recipe recipe = Recipe.forLevel(n);
            if (recipe == null) {
                System.out.println(n + ": no recipe, skipped");
                continue;
            }
            final int slot = n;
            String name = n <= levels.size() ? levels.get(n - 1).name : "Level " + n;
            Set<Techniques.Tag> usedUp = usedUp(levels, n, newFrom, newTo);
            if (!usedUp.isEmpty()) {
                System.out.println(n + ": the levels around this range already use up " + usedUp);
            }
            long start = System.currentTimeMillis();
            List<ChainBuilder.Built> found = ChainBuilder.findAll(recipe, name, slot * 1000L + 7919, threads, per, timeout,
                    l -> fits(l, recipe, slot) && java.util.Collections.disjoint(Techniques.of(l).tags, usedUp)
                            && Duplicates.twin(levels, l, slot) <= 0);
            List<Level> out = new ArrayList<>();
            StringBuilder seeds = new StringBuilder();
            for (ChainBuilder.Built b : found) {
                out.add(b.level);
                seeds.append(b.replaySeed).append(' ').append(b.replayTries).append('\n');
            }
            Files.write(dir.resolve(n + ".json"), Level.listToJson(out).getBytes(StandardCharsets.UTF_8));
            Files.write(dir.resolve(n + ".seeds"), seeds.toString().getBytes(StandardCharsets.UTF_8));
            System.out.printf("[%d] %d level(s) in %.0fs%n", n, out.size(), (System.currentTimeMillis() - start) / 1000.0);
        }
    }

    /**
     * The patterns that level n can't show because the levels of its pattern scope outside FROM..TO (when only part of
     * a floor or room is being made) already use up their allowance, so the arranger could never pick such a level.
     */
    static Set<Techniques.Tag> usedUp(List<Level> levels, int n, int from, int to) throws IOException {
        Techniques.Room scope = scopeOf(n);
        java.util.Map<Techniques.Tag, Integer> uses = new java.util.EnumMap<>(Techniques.Tag.class);
        for (int k = scope.start; k <= Math.min(scope.end, levels.size()); k++) {
            if (k < from || k > to) {
                for (Techniques.Tag g : Techniques.of(levels.get(k - 1)).tags) {
                    uses.merge(g, 1, Integer::sum);
                }
            }
        }
        Set<Techniques.Tag> out = EnumSet.noneOf(Techniques.Tag.class);
        uses.forEach((g, c) -> {
            if (c >= Techniques.mostShowing(g, scope.end - scope.start + 1)) {
                out.add(g);
            }
        });
        return out;
    }

    /** One slot's choices, best first for the board before it. */
    private static final class Choice {
        final Level level;
        final Techniques.Tags tags;
        final long seed;
        final int tries;

        Choice(Level level, long seed, int tries) {
            this.level = level;
            this.tags = Techniques.of(level);
            this.seed = seed;
            this.tries = tries;
        }
    }

    /** The result of {@link #arrange}: the levels chosen, or why none fit. */
    static final class Arranged {
        final List<Level> levels;
        final String problem;

        Arranged(List<Level> levels, String problem) {
            this.levels = levels;
            this.problem = problem;
        }
    }

    /**
     * arrange FROM TO: picks one level per slot from the pool so every rule holds. A depth-first search in level order:
     * each slot tries its levels best first (Interest, less the likeness and repeat penalties against the 8 before),
     * skips any that break a rule with the levels before it, and backs up when a slot has none left. When every slot is
     * filled, the whole room (and pattern scope) is checked once more, which also covers the levels after the range.
     */
    static Arranged arrange(List<Level> levels, int from, int to, Path dir, long maxSteps, Path seedsFile, boolean write)
            throws IOException {
        List<List<Choice>> slots = new ArrayList<>();
        for (int n = from; n <= to; n++) {
            Path f = dir.resolve(n + ".json");
            if (!Files.exists(f)) {
                return new Arranged(null, "no pool for level " + n);
            }
            List<Level> pool = Level.listFromJson(new String(Files.readAllBytes(f), StandardCharsets.UTF_8));
            List<String> seedLines = Files.exists(dir.resolve(n + ".seeds")) ? Files.readAllLines(dir.resolve(n + ".seeds")) : List.of();
            List<Choice> choices = new ArrayList<>();
            for (int i = 0; i < pool.size(); i++) {
                String[] s = i < seedLines.size() ? seedLines.get(i).trim().split(" ") : new String[] {"0", "0"};
                choices.add(new Choice(pool.get(i), Long.parseLong(s[0]), Integer.parseInt(s[1])));
            }
            if (choices.isEmpty()) {
                return new Arranged(null, "the pool for level " + n + " is empty: build it again with a longer timeout");
            }
            slots.add(choices);
        }
        LAST_LEAF.clear();
        WHY.clear();
        List<Level> cur = new ArrayList<>(levels);
        List<Techniques.Tags> tags = new ArrayList<>();
        for (Level l : cur) {
            tags.add(Techniques.of(l));
        }
        int[] failsAt = new int[slots.size()];
        int[] picked = new int[slots.size()];
        long[] steps = {0};
        int[] deepest = {0};
        boolean done = search(cur, tags, from, 0, slots, picked, failsAt, steps, maxSteps, deepest);
        if (!done && deepest[0] == slots.size() - 1 && !LAST_LEAF.isEmpty()) {
            return new Arranged(null, "every slot could be filled, but the room or floor as a whole still breaks a rule"
                    + " (perhaps with levels outside " + from + "-" + to + "), for example: " + LAST_LEAF);
        }
        if (!done) {
            int worst = 0;
            for (int i = 1; i < failsAt.length; i++) {
                worst = failsAt[i] > failsAt[worst] ? i : worst;
            }
            return new Arranged(null, (steps[0] >= maxSteps ? "gave up after " + maxSteps + " tries" : "no arrangement keeps every rule")
                    + "; got as far as level " + (from + deepest[0]) + "; level " + (from + worst)
                    + " was the hardest to fill: build more levels for it (or for the levels just before it). Its levels"
                    + " were turned down for: " + WHY.getOrDefault(worst, java.util.Map.of()));
        }
        List<Level> chosen = new ArrayList<>(cur.subList(from - 1, to));
        if (write) {
            for (int i = 0; i < slots.size(); i++) {
                Choice c = slots.get(i).get(picked[i]);
                if (c.tries > 0) {
                    BuilderSeeds.record(seedsFile, Recipe.forLevel(from + i), c.seed, c.tries);
                }
            }
        }
        return new Arranged(chosen, null);
    }

    private static boolean search(List<Level> cur, List<Techniques.Tags> tags, int from, int i, List<List<Choice>> slots,
                                  int[] picked, int[] failsAt, long[] steps, long maxSteps, int[] deepest) throws IOException {
        if (i == slots.size()) {
            List<String> problems = wholeRangeProblems(cur, from, from + slots.size() - 1);
            if (!problems.isEmpty()) {
                LAST_LEAF.clear();
                LAST_LEAF.addAll(problems);
            }
            return problems.isEmpty();
        }
        deepest[0] = Math.max(deepest[0], i);
        int n = from + i;
        Recipe recipe = Recipe.forLevel(n);
        Techniques.Room room = roomOf(n);
        Techniques.Room scope = scopeOf(n);
        List<Techniques.Tags> roomBefore = new ArrayList<>(tags.subList(room.start - 1, n - 1));
        List<Techniques.Tags> scopeBefore = new ArrayList<>(tags.subList(scope.start - 1, n - 1));
        List<Level> recent = new ArrayList<>(cur.subList(Math.max(0, n - 1 - Techniques.LIKENESS_GAP), n - 1));
        Level old = cur.get(n - 1);
        Techniques.Tags oldTags = tags.get(n - 1);
        List<Choice> order = new ArrayList<>(slots.get(i));
        order.sort(Comparator.comparingDouble((Choice c) ->
                -(Interest.score(c.level) - Techniques.repeatPenalty(c.level, recent) - Techniques.likeness(c.level, recent))));
        for (Choice c : order) {
            if (++steps[0] > maxSteps) {
                return false;
            }
            String no = Techniques.breaks(c.tags, roomBefore, room.end - room.start + 1, room.start);
            if (no == null) {
                no = Techniques.breaksPatterns(c.tags, scopeBefore, scope.end - scope.start + 1, recipe.breather());
            }
            if (no != null) {
                why(i, no);
                continue;
            }
            Level named = old == null ? c.level : c.level.withNameAndTip(old.name, old.tip);
            cur.set(n - 1, named);
            tags.set(n - 1, c.tags);
            picked[i] = slots.get(i).indexOf(c);
            int twin = Duplicates.twin(cur, named, n);
            if (twin > 0) {
                why(i, "the same puzzle as level " + twin);
            }
            if (twin <= 0
                    && search(cur, tags, from, i + 1, slots, picked, failsAt, steps, maxSteps, deepest)) {
                return true;
            }
        }
        cur.set(n - 1, old);
        tags.set(n - 1, oldTags);
        failsAt[i]++;
        return false;
    }

    /** For each slot (index from FROM), why its levels were turned down, and how often. */
    private static final java.util.Map<Integer, java.util.Map<String, Integer>> WHY = new java.util.HashMap<>();

    private static void why(int i, String reason) {
        WHY.computeIfAbsent(i, k -> new java.util.HashMap<>()).merge(reason.replaceAll("[0-9]+ level", "N level"), 1, Integer::sum);
    }

    /** Why the last full arrangement tried was turned down (the whole-room and whole-floor checks). */
    private static final List<String> LAST_LEAF = new ArrayList<>();

    /** Once every slot is filled: where a room breaks its repeat limits or a pattern scope its pattern rules. */
    static List<String> wholeRangeProblems(List<Level> cur, int from, int to) throws IOException {
        List<String> out = new ArrayList<>();
        for (Techniques.Room r : Techniques.rooms(HTML, cur.size())) {
            if (r.end >= from && r.start <= to) {
                out.addAll(Techniques.limitProblems(cur, r.start, r.end));
            }
        }
        for (int n = from; n <= to; n++) {
            Techniques.Room s = scopeOf(n);
            if ((n == from || s.start == n) && s.end <= cur.size()) {
                out.addAll(Techniques.patternProblems(cur, s.start, s.end, k -> Recipe.forLevel(k).breather()));
            }
        }
        return out;
    }

    private static Techniques.Room roomOf(int n) throws IOException {
        if (!ROOM.containsKey(n)) {
            for (Techniques.Room r : Techniques.rooms(HTML, Integer.MAX_VALUE)) {
                if (r.start <= n && n <= r.end) {
                    ROOM.put(n, r);
                }
            }
        }
        if (ROOM.get(n) == null) {
            throw new IllegalArgumentException("no room for level " + n);
        }
        return ROOM.get(n);
    }

    private static Techniques.Room scopeOf(int n) throws IOException {
        if (!SCOPE.containsKey(n)) {
            SCOPE.put(n, Techniques.patternScope(HTML, n));
        }
        return SCOPE.get(n);
    }
}
