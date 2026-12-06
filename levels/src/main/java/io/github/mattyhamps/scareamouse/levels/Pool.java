package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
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
     * pool FROM TO: builds up to {@code per} levels for each slot (whatever it finds in {@code timeout} seconds), falling
     * back to simpler recipes when the planned one is slow (see {@link #ENOUGH}). Each level's step is in the .seeds file.
     * {@code newFrom..newTo} are all the levels being made (a machine pools only its share of them): the levels outside
     * that stay, so their patterns count against the limits.
     */
    /**
     * A slot with at least this many levels has enough to choose from: it stops falling back to simpler recipes.
     * Below it, after half of what's left of its time, it tries the next simpler recipe ({@link Recipe#simpler}), so a
     * slow recipe fills its slot with a slightly simpler puzzle instead of leaving it empty (Matt, 5 December 2026).
     */
    static final int ENOUGH = 3;

    static void build(List<Level> levels, int from, int to, int newFrom, int newTo, int per, long timeout, Path dir)
            throws IOException, InterruptedException {
        Files.createDirectories(dir);
        int threads = Runtime.getRuntime().availableProcessors();
        for (int n = from; n <= to; n++) {
            Recipe recipe = Recipe.planned(n);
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
            long deadline = start + timeout * 1000;
            List<Recipe> tries = new ArrayList<>();
            tries.add(recipe);
            tries.addAll(recipe.simpler());
            List<Level> out = new ArrayList<>();
            StringBuilder seeds = new StringBuilder();
            StringBuilder took = new StringBuilder();
            int round = 0;   // each search starts from new seeds, so a step tried again doesn't find the same levels
            for (int step = 0; step < tries.size() && out.size() < per; step++) {
                long left = (deadline - System.currentTimeMillis()) / 1000;
                if (left <= 0) {
                    break;
                }
                boolean last = step == tries.size() - 1;
                // Half of what's left for this step, unless it's the last one or this slot already has enough to choose from.
                long budget = last || out.size() >= ENOUGH ? left : Math.max(1, left / 2);
                Recipe r = tries.get(step);
                List<ChainBuilder.Built> found = ChainBuilder.findAll(r, name, slot * 1000L + 7919 + 101L * round++, threads,
                        per - out.size(), budget, l -> fits(l, r, slot)
                                && java.util.Collections.disjoint(Techniques.forRules(Techniques.of(l), slot).tags, usedUp)
                                && Duplicates.twin(levels, l, slot) <= 0
                                && (l.traps.isEmpty() || TrapLab.trapsDoTheirJob(l, r.springTraps)));   // every trap matters
                for (ChainBuilder.Built b : found) {
                    out.add(b.level);
                    seeds.append(b.replaySeed).append(' ').append(b.replayTries).append(' ').append(step).append('\n');
                }
                if (step > 0 && !found.isEmpty()) {
                    took.append(", ").append(found.size()).append(" with ").append(recipe.simplerStep(1));
                    for (int k = 2; k <= step; k++) {
                        took.append(" + ").append(recipe.simplerStep(k));
                    }
                }
                if (out.size() >= ENOUGH && out.size() < per) {
                    step--;   // enough to choose from: the rest of the time goes to this same step
                    if ((deadline - System.currentTimeMillis()) / 1000 <= 0) {
                        break;
                    }
                }
            }
            Files.write(dir.resolve(n + ".json"), Level.listToJson(out).getBytes(StandardCharsets.UTF_8));
            Files.write(dir.resolve(n + ".seeds"), seeds.toString().getBytes(StandardCharsets.UTF_8));
            System.out.printf("[%d] %d level(s) in %.0fs%s%n", n, out.size(), (System.currentTimeMillis() - start) / 1000.0, took);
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
                for (Techniques.Tag g : Techniques.forRules(Techniques.of(levels.get(k - 1)), k).tags) {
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

    /** The result of {@link #arrange}: the levels chosen, or why none fit. */
    static final class Arranged {
        final List<Level> levels;
        final String problem;
        /** The levels picked from a simpler recipe than planned, with what each left out ("657 (no turn tile)"). */
        List<String> simpler = List.of();

        Arranged(List<Level> levels, String problem) {
            this.levels = levels;
            this.problem = problem;
        }
    }

    /**
     * arrange FROM TO: picks one level per slot from the pool so every rule holds, with the solver ({@link Arranger}),
     * preferring the most interesting levels and boards unlike the ones just before. The chosen levels keep each slot's
     * name and tip, and are checked once more with the whole-room and whole-floor checks the tests use.
     */
    static Arranged arrange(List<Level> levels, int from, int to, Path dir, double seconds, Path seedsFile, boolean write)
            throws IOException {
        List<List<Arranger.Choice>> slots = new ArrayList<>();
        List<List<Integer>> steps = new ArrayList<>();   // which of Recipe.simpler() each choice was built from (0: as planned)
        for (int n = from; n <= to; n++) {
            Path f = dir.resolve(n + ".json");
            if (!Files.exists(f)) {
                return new Arranged(null, "no pool for level " + n);
            }
            List<Level> pool = Level.listFromJson(new String(Files.readAllBytes(f), StandardCharsets.UTF_8));
            List<String> seedLines = Files.exists(dir.resolve(n + ".seeds")) ? Files.readAllLines(dir.resolve(n + ".seeds")) : List.of();
            List<Arranger.Choice> choices = new ArrayList<>();
            List<Integer> slotSteps = new ArrayList<>();
            for (int i = 0; i < pool.size(); i++) {
                String[] s = i < seedLines.size() ? seedLines.get(i).trim().split(" ") : new String[] {"0", "0"};
                Arranger.Choice c = new Arranger.Choice(pool.get(i), Long.parseLong(s[0]), Integer.parseInt(s[1]));
                Techniques.forRules(c.tags, n);
                choices.add(c);
                slotSteps.add(s.length > 2 ? Integer.parseInt(s[2]) : 0);
            }
            steps.add(slotSteps);
            if (choices.isEmpty()) {
                return new Arranged(null, "the pool for level " + n + " is empty: build it again with a longer timeout");
            }
            slots.add(choices);
        }
        String forced = forcedProblem(levels, from, slots);
        if (forced != null) {
            return new Arranged(null, forced);
        }
        Arranger.Result r = Arranger.solve(levels, from, slots, seconds);
        if (r.problem != null) {
            return new Arranged(null, r.problem);
        }
        List<Level> cur = new ArrayList<>(levels);
        for (int i = 0; i < slots.size(); i++) {
            int n = from + i;
            Level old = n <= cur.size() ? cur.get(n - 1) : null;
            Level l = slots.get(i).get(r.picked[i]).level;
            Level named = old == null ? l : l.withNameAndTip(old.name, old.tip);
            if (n <= cur.size()) {
                cur.set(n - 1, named);
            } else {
                cur.add(named);
            }
        }
        List<String> problems = wholeRangeProblems(cur, from, to);
        if (!problems.isEmpty()) {
            // The solver keeps the same rules, so this means it and Techniques disagree: a bug to fix, not a pool to rebuild.
            return new Arranged(null, "the solver's order still breaks a rule (a bug in Arranger): " + problems);
        }
        int[] picked = new int[slots.size()];
        List<String> simpler = new ArrayList<>();
        for (int i = 0; i < slots.size(); i++) {
            picked[i] = steps.get(i).get(r.picked[i]);
            if (picked[i] > 0) {
                Recipe planned = Recipe.planned(from + i);
                StringBuilder why = new StringBuilder();
                for (int k = 1; k <= picked[i]; k++) {
                    why.append(k > 1 ? ", " : "").append(planned.simplerStep(k));
                }
                simpler.add((from + i) + " (" + why + ")");
            }
        }
        if (write) {
            Recipe.writeSteps(seedsFile.resolveSibling(Paths.get(Recipe.STEPS_FILE).getFileName()), from, to, picked);
            for (int i = 0; i < slots.size(); i++) {
                Arranger.Choice c = slots.get(i).get(r.picked[i]);
                Recipe planned = Recipe.planned(from + i);
                if (c.tries > 0) {
                    BuilderSeeds.record(seedsFile, picked[i] == 0 ? planned : planned.simpler().get(picked[i] - 1), c.seed, c.tries);
                }
            }
        }
        Arranged done = new Arranged(new ArrayList<>(cur.subList(from - 1, to)), null);
        done.simpler = simpler;
        return done;
    }

    /**
     * A plain reason the slots can't be arranged, found before the solver runs, or null: a pattern that every pooled
     * level of too many slots shows (more than its pattern scope allows, counting the scope's levels outside the
     * range), or a rare pattern that every pooled level of two slots within {@link Techniques#PATTERN_GAP} shows. A
     * recipe that makes the same pattern every time causes this (the Second floor, 3 December 2026: 29 slots always
     * made a bodyguard, 25 allowed), and the solver's own message only names the first slot it couldn't fill.
     */
    static String forcedProblem(List<Level> levels, int from, List<List<Arranger.Choice>> slots) throws IOException {
        java.util.Map<Integer, Set<Techniques.Tag>> always = new java.util.TreeMap<>();
        for (int i = 0; i < slots.size(); i++) {
            Set<Techniques.Tag> all = null;
            for (Arranger.Choice c : slots.get(i)) {
                Set<Techniques.Tag> t = EnumSet.noneOf(Techniques.Tag.class);
                for (Techniques.Tag g : c.tags.tags) {
                    if (Techniques.PATTERNS.contains(g) || Techniques.COMMON_PATTERNS.contains(g)) {
                        t.add(g);
                    }
                }
                if (all == null) {
                    all = t;
                } else {
                    all.retainAll(t);
                }
            }
            always.put(from + i, all);
        }
        int to = from + slots.size() - 1;
        for (int n = from; n <= to; n++) {
            Techniques.Room scope = scopeOf(n);
            if (n != from && scope.start != n) {
                continue;
            }
            Set<Techniques.Tag> patterns = EnumSet.copyOf(Techniques.PATTERNS);
            patterns.addAll(Techniques.COMMON_PATTERNS);
            for (Techniques.Tag g : patterns) {
                List<Integer> where = new ArrayList<>();
                int outside = 0;
                for (int k = scope.start; k <= scope.end; k++) {
                    if (k >= from && k <= to) {
                        if (always.get(k).contains(g)) {
                            where.add(k);
                        }
                    } else if (k <= levels.size() && Techniques.forRules(Techniques.of(levels.get(k - 1)), k).tags.contains(g)) {
                        outside++;
                    }
                }
                int most = Techniques.mostShowing(g, scope.end - scope.start + 1);
                if (where.size() + outside > most) {
                    return g.label + " is in every pooled level of " + where.size() + " slots " + where
                            + (outside > 0 ? " (and " + outside + " levels outside the range)" : "") + ", but levels "
                            + scope.start + "-" + scope.end + " may show it at most " + most + " times: change some of those recipes";
                }
                for (int j = 1; j < where.size() && Techniques.PATTERNS.contains(g); j++) {
                    if (where.get(j) - where.get(j - 1) <= Techniques.PATTERN_GAP) {
                        return g.label + " is in every pooled level of both " + where.get(j - 1) + " and " + where.get(j)
                                + ", closer than " + (Techniques.PATTERN_GAP + 1) + " levels apart: change one of those recipes";
                    }
                }
            }
        }
        return null;
    }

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

    static Techniques.Room roomOf(int n) throws IOException {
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

    static Techniques.Room scopeOf(int n) throws IOException {
        if (!SCOPE.containsKey(n)) {
            SCOPE.put(n, Techniques.patternScope(HTML, n));
        }
        return SCOPE.get(n);
    }
}
