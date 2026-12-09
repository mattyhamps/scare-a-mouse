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

/**
 * Building the daily puzzles ({@link DailyRecipes}), four weeks at a time (Matt, 9 December 2026), like a castle floor:
 * <ol>
 *   <li>{@code daily-plan FROM TO}: picks each daily's castle recipe for its weekday and saves it to
 *   {@code data/daily-recipes.txt}.</li>
 *   <li>{@code daily-pool FROM TO}: several finished levels for each daily, each built on its own (so the Build dailies
 *   workflow can spread them over many machines), falling back to simpler versions of the recipe when it is slow.</li>
 *   <li>{@code daily-arrange FROM TO --write}: one level per daily, the closest to its weekday's difficulty and unlike
 *   the days before, never the same puzzle as a castle level or another daily; saved to {@code data/dailies.json}.
 *   Arranging a few dailies again (after pooling them again) replaces just those.</li>
 * </ol>
 */
final class DailyCommand {
    private DailyCommand() {
    }

    static void plan(List<Level> castle, String[] args) throws IOException {
        int from = Integer.parseInt(args[1]), to = Integer.parseInt(args[2]);
        Map<Integer, DailyRecipes.Entry> before = DailyRecipes.load();
        before.keySet().removeIf(d -> d >= from);
        if (before.size() != from - 1) {
            throw new IllegalArgumentException("Plan dailies 1 to " + (from - 1) + " first.");
        }
        Map<Integer, DailyRecipes.Entry> out = DailyRecipes.plan(castle, from, to, before);
        for (int d = from; d <= to; d++) {
            int src = out.get(d).source;
            System.out.printf("Daily %d (%s): level %d's recipe, which scored %.1f (aim %.1f)%n", d,
                    DailyRecipes.DAY[DailyRecipes.weekday(d)], src, Difficulty.score(castle.get(src - 1)),
                    DailyRecipes.TARGET[DailyRecipes.weekday(d)]);
        }
        DailyRecipes.save(out);
        System.out.println("Saved to " + DailyRecipes.FILE);
    }

    static String name(int d) {
        return "Daily " + d;
    }

    static void pool(List<Level> castle, String[] args) throws IOException, InterruptedException {
        int from = Integer.parseInt(args[1]), to = Integer.parseInt(args[2]);
        int per = Integer.parseInt(LevelsCli.option(args, "--per", "6"));
        long timeout = Long.parseLong(LevelsCli.option(args, "--timeout", "900"));
        Path dir = Paths.get(LevelsCli.option(args, "--dir", "pool"));
        Files.createDirectories(dir);
        int threads = Runtime.getRuntime().availableProcessors();
        Map<Integer, DailyRecipes.Entry> entries = DailyRecipes.load();
        for (int d = from; d <= to; d++) {
            DailyRecipes.Entry e = entries.get(d);
            if (e == null) {
                System.out.println("Daily " + d + ": no recipe (run daily-plan first), skipped");
                continue;
            }
            Recipe recipe = Recipe.planned(e.source);
            long start = System.currentTimeMillis();
            long deadline = start + timeout * 1000;
            List<Recipe> tries = new ArrayList<>();
            tries.add(recipe);
            tries.addAll(recipe.simpler());
            List<Level> out = new ArrayList<>();
            StringBuilder steps = new StringBuilder();
            int round = 0;
            for (int step = 0; step < tries.size() && out.size() < per; step++) {
                long left = (deadline - System.currentTimeMillis()) / 1000;
                if (left <= 0) {
                    break;
                }
                boolean last = step == tries.size() - 1;
                long budget = last || out.size() >= Pool.ENOUGH ? left : Math.max(1, left / 2);
                Recipe r = tries.get(step);
                final int source = e.source;
                List<ChainBuilder.Built> found = ChainBuilder.findAll(r, name(d), 900_000_000L + d * 1000L + 7919 + 101L * round++,
                        threads, per - out.size(), budget, l -> Pool.fits(l, r, source)
                                && Duplicates.twin(castle, l, 0) <= 0
                                && (l.traps.isEmpty() || MousetrapLevels.trapsDoTheirJob(l, r.springTraps)));
                for (ChainBuilder.Built b : found) {
                    out.add(b.level);
                    steps.append(step).append('\n');
                }
                if (out.size() >= Pool.ENOUGH && out.size() < per) {
                    step--;   // enough to choose from: the rest of the time goes to this same step
                }
            }
            Files.write(dir.resolve("daily-" + d + ".json"), Level.listToJson(out).getBytes(StandardCharsets.UTF_8));
            Files.write(dir.resolve("daily-" + d + ".steps"), steps.toString().getBytes(StandardCharsets.UTF_8));
            System.out.printf("[daily %d] %d level(s) in %.0fs%n", d, out.size(), (System.currentTimeMillis() - start) / 1000.0);
        }
    }

    static List<Level> dailies() throws IOException {
        Path p = Paths.get(DailyRecipes.DAILIES);
        return Files.exists(p) ? Level.listFromJson(new String(Files.readAllBytes(p), StandardCharsets.UTF_8)) : new ArrayList<>();
    }

    static void arrange(List<Level> castle, String[] args) throws IOException {
        int from = Integer.parseInt(args[1]), to = Integer.parseInt(args[2]);
        Path dir = Paths.get(LevelsCli.option(args, "--dir", "pool"));
        List<Level> dailies = dailies();
        if (dailies.size() < from - 1) {
            throw new IllegalArgumentException("Arrange dailies 1 to " + (from - 1) + " first.");
        }
        dailies = new ArrayList<>(dailies);   // dailies FROM..TO are replaced (or added); the others stay
        Map<Integer, DailyRecipes.Entry> entries = DailyRecipes.load();
        List<String> problems = new ArrayList<>();
        for (int d = from; d <= to; d++) {
            Path file = dir.resolve("daily-" + d + ".json");
            List<Level> pool = Files.exists(file) ? Level.listFromJson(new String(Files.readAllBytes(file), StandardCharsets.UTF_8))
                    : new ArrayList<>();
            List<String> stepLines = Files.exists(dir.resolve("daily-" + d + ".steps"))
                    ? Files.readAllLines(dir.resolve("daily-" + d + ".steps")) : new ArrayList<>();
            double aim = DailyRecipes.TARGET[DailyRecipes.weekday(d)];
            int best = -1;
            double bestCost = Double.MAX_VALUE;
            List<Level> recent = dailies.subList(Math.max(0, d - 1 - 8), d - 1);
            List<Level> taken = new ArrayList<>(castle);
            for (int k = 0; k < dailies.size(); k++) {
                if (k != d - 1) {
                    taken.add(dailies.get(k));
                }
            }
            for (int k = 0; k < pool.size(); k++) {
                Level l = pool.get(k);
                if (Duplicates.twin(taken, l, 0) > 0) {
                    continue;
                }
                double cost = Math.abs(Difficulty.score(l) - aim) + VarietyRules.likeness(l, recent);
                if (cost < bestCost) {
                    bestCost = cost;
                    best = k;
                }
            }
            if (best < 0) {
                problems.add("daily " + d + (pool.isEmpty() ? " has no levels: pool it again" : " only repeats other puzzles: pool it again"));
                break;
            }
            Level l = pool.get(best).withNameAndTip(name(d), "");
            int step = best < stepLines.size() ? Integer.parseInt(stepLines.get(best).trim()) : 0;
            entries.put(d, new DailyRecipes.Entry(entries.get(d).source, step));
            if (d - 1 < dailies.size()) {
                dailies.set(d - 1, l);
            } else {
                dailies.add(l);
            }
            System.out.printf("Daily %d (%s): scores %.1f (aim %.1f)%s%n", d, DailyRecipes.DAY[DailyRecipes.weekday(d)],
                    Difficulty.score(l), aim, step == 0 ? "" : ", from a simpler recipe: " + Recipe.planned(entries.get(d).source).simplerStep(step));
        }
        if (!problems.isEmpty()) {
            System.out.println("Can't arrange: " + problems);
            System.exit(1);
        }
        if (LevelsCli.contains(args, "--write")) {
            Files.write(Paths.get(DailyRecipes.DAILIES), Level.listToJson(dailies).getBytes(StandardCharsets.UTF_8));
            DailyRecipes.save(entries);
            System.out.println("Saved to " + DailyRecipes.DAILIES + " and " + DailyRecipes.FILE);
        }
    }
}
