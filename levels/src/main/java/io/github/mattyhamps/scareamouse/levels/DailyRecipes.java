package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The daily puzzles' recipes (docs/APP_STORE.md, "Daily puzzle"): one full 10x10 puzzle a day, the same for everyone,
 * easiest on Monday and hardest on Sunday. Daily 1 is a Monday, and the dailies are stored in weekday order
 * ({@code data/dailies.json}), so the game can start Daily #1 on any date without rebuilding anything.
 *
 * <p>Each daily reuses the recipe of a castle level about as hard as its weekday should be (Matt, 9 December 2026):
 * Monday like the Cellars, Tuesday the First floor, Wednesday the Second floor, Thursday the Third and Fourth floors,
 * Friday the Royal floor and the Tower stairs, Saturday the Towers, and Sunday the flame levels. {@link #TARGET} is
 * each weekday's {@link Difficulty} score. A recipe with a tip (a level that brings in something new), a lesson or a
 * breather is never used. Which castle recipe each daily took, and the step of {@link Recipe#simpler} it was built
 * from, are in {@link #FILE}, written by {@code LevelsCli daily-plan} and {@code daily-arrange}.
 */
public final class DailyRecipes {
    private DailyRecipes() {
    }

    public static final String FILE = "data/daily-recipes.txt";
    public static final String DAILIES = "data/dailies.json";
    /** The weekdays, Monday first (daily 1 is a Monday). */
    public static final String[] DAY = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
    /** How hard each weekday's daily should be ({@link Difficulty#score}), Monday first (Matt, 9 December 2026). */
    public static final double[] TARGET = {16, 17.5, 19.5, 21, 22, 23.5, 25};
    /** The castle levels each weekday takes its recipes from, Monday first; Sunday takes the flame levels (101 up). */
    static final int[][] FROM = {{101, 200}, {201, 350}, {351, 500}, {501, 800}, {801, 1075}, {951, 1100}, {101, 1100}};

    /** Monday is 0, Sunday 6. */
    public static int weekday(int d) {
        return (d - 1) % 7;
    }

    /** Which castle level's recipe a daily uses, and the step of {@link Recipe#simpler} it was built from (0: as planned). */
    public static final class Entry {
        public final int source;
        public final int step;

        Entry(int source, int step) {
            this.source = source;
            this.step = step;
        }
    }

    private static Path file(String name) {
        Path p = Paths.get(name);
        return Files.exists(p) || !Files.exists(Paths.get("..", name)) ? p : Paths.get("..", name);   // from the repo or a module
    }

    public static Map<Integer, Entry> load() {
        Map<Integer, Entry> out = new TreeMap<>();
        Path p = file(FILE);
        if (!Files.exists(p)) {
            return out;
        }
        try {
            for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
                String s = line.replaceAll("#.*", "").trim();
                if (s.isEmpty()) {
                    continue;
                }
                String[] f = s.split("\\s+");
                out.put(Integer.parseInt(f[0]), new Entry(Integer.parseInt(f[1]), f.length > 2 ? Integer.parseInt(f[2]) : 0));
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        return out;
    }

    static void save(Map<Integer, Entry> entries) throws IOException {
        StringBuilder b = new StringBuilder("# The daily puzzles' recipes (DailyRecipes): daily, the castle level whose recipe it uses,\n"
                + "# and the step of Recipe.simpler it was built from (0: as planned). Daily 1 is a Monday.\n");
        entries.forEach((d, e) -> b.append(d).append(' ').append(e.source).append(' ').append(e.step).append('\n'));
        Files.write(file(FILE), b.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Daily d's recipe as planned (before any simpler step), or null if it has none yet. */
    public static Recipe planned(int d) {
        Entry e = load().get(d);
        return e == null ? null : Recipe.planned(e.source);
    }

    /** Daily d's recipe as built (with the simpler step it was built from), or null if it has none yet. */
    public static Recipe recipe(int d) {
        Entry e = load().get(d);
        if (e == null) {
            return null;
        }
        Recipe r = Recipe.planned(e.source);
        return e.step == 0 ? r : r.simpler().get(e.step - 1);
    }

    /** A castle level whose recipe a daily can use: built from a recipe, with no tip, and not a lesson or a breather. */
    static boolean usable(int n) {
        Recipe r = Recipe.planned(n);
        return r != null && r.tip.isEmpty() && !r.lesson() && !r.breather();
    }

    /**
     * Picks the castle recipe for dailies FROM..TO: among the weekday's castle levels, those whose built level scores
     * closest to the weekday's {@link #TARGET}, used least often by the dailies so far, and not starting with the same
     * animal as the day before when there's a choice. Ties are broken from a different starting point each
     * day; the pick is the same every time it runs.
     */
    static Map<Integer, Entry> plan(List<Level> castle, int from, int to, Map<Integer, Entry> before) throws IOException {
        java.util.Set<Integer> flames = new TreeSet<>();
        Path hard = file("data/hard-levels.json");
        for (String s : new String(Files.readAllBytes(hard), StandardCharsets.UTF_8).replaceAll("[^0-9,]", "").split(",")) {
            if (!s.isEmpty()) {
                flames.add(Integer.parseInt(s));
            }
        }
        Map<Integer, Entry> out = new TreeMap<>(before);
        Map<Integer, Integer> uses = new TreeMap<>();
        before.forEach((d, e) -> uses.merge(e.source, 1, Integer::sum));
        for (int d = from; d <= to; d++) {
            int w = weekday(d);
            List<Integer> pool = new ArrayList<>();
            for (int n = FROM[w][0]; n <= Math.min(FROM[w][1], castle.size()); n++) {
                if ((w != 6 || flames.contains(n)) && usable(n)) {
                    pool.add(n);
                }
            }
            Entry prev = out.get(d - 1);
            Recipe prevRecipe = prev == null ? null : Recipe.planned(prev.source);
            int best = -1;
            double bestCost = Double.MAX_VALUE;
            for (int k = 0; k < pool.size(); k++) {
                int n = pool.get((k + d * 37) % pool.size());   // a different starting point each day, so ties go round the pool
                double cost = Math.abs(Difficulty.score(castle.get(n - 1)) - TARGET[w])
                        + 2.0 * uses.getOrDefault(n, 0)
                        + (prevRecipe != null && prevRecipe.trigger == Recipe.planned(n).trigger ? 0.75 : 0);
                if (cost < bestCost) {
                    bestCost = cost;
                    best = n;
                }
            }
            out.put(d, new Entry(best, 0));
            uses.merge(best, 1, Integer::sum);
        }
        return out;
    }
}
