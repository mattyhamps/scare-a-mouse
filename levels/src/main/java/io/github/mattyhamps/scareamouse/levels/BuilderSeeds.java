package io.github.mattyhamps.scareamouse.levels;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Seeds for the builder test (data/builder-seeds.txt): for each kind of recipe ({@link Recipe#key()}), a seed and how
 * many candidates it takes from that seed until one passes the checker. The level maker writes them as it builds
 * (LevelsCli make --write), so ChainBuilderTest can replay a seed known to work instead of searching, which is slow
 * on CI's machines. If the mechanics change and a seed stops working, the test searches as before.
 *
 * <p>One line per recipe: {@code seed tries key}, sorted by key, so two branches adding seeds merge cleanly.
 */
public final class BuilderSeeds {
    public static final String FILE = "data/builder-seeds.txt";

    /** A seed and the number of candidates until one passes the checker. */
    public static final class Seed {
        public final long seed;
        public final int tries;

        public Seed(long seed, int tries) {
            this.seed = seed;
            this.tries = tries;
        }
    }

    private BuilderSeeds() {
    }

    /** The seeds in a file (empty if there is no file). */
    public static Map<String, Seed> load(Path file) throws IOException {
        Map<String, Seed> seeds = new TreeMap<>();
        if (!Files.exists(file)) {
            return seeds;
        }
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            String[] p = line.split(" ", 3);
            seeds.put(p[2], new Seed(Long.parseLong(p[0]), Integer.parseInt(p[1])));
        }
        return seeds;
    }

    /**
     * Records a seed for a recipe, if the file has none for it yet or this one needs fewer tries. Returns true if
     * the file changed.
     */
    public static boolean record(Path file, Recipe recipe, long seed, int tries) throws IOException {
        if (tries <= 0) {
            return false;
        }
        Map<String, Seed> seeds = load(file);
        Seed old = seeds.get(recipe.key());
        if (old != null && old.tries <= tries) {
            return false;
        }
        seeds.put(recipe.key(), new Seed(seed, tries));
        List<String> lines = new ArrayList<>();
        lines.add("# Seeds for the builder test: seed, candidates until one passes the checker, recipe. Written by LevelsCli make --write.");
        for (Map.Entry<String, Seed> e : seeds.entrySet()) {
            lines.add(e.getValue().seed + " " + e.getValue().tries + " " + e.getKey());
        }
        Files.write(file, (String.join("\n", lines) + "\n").getBytes(StandardCharsets.UTF_8));
        return true;
    }

    /** The builder test's seeds file, next to the levels file. */
    static Path seedsFile(Path levelsFile) {
        return levelsFile.toAbsolutePath().resolveSibling(Paths.get(FILE).getFileName());
    }

    static void recordSeed(Path seeds, Recipe recipe, ChainBuilder.Built built) throws IOException {
        if (record(seeds, recipe, built.replaySeed, built.replayTries)) {
            System.out.println("Builder test seed " + built.replaySeed + " (" + built.replayTries + " tries) saved to " + seeds);
        }
    }

    /**
     * seeds FROM TO: finds a builder-test seed for each kind of recipe in FROM..TO that has none yet (for levels made
     * before the level maker saved them). Uses every core and stops at the first level that passes the checker.
     * With --replace it also searches again for recipes that have a seed, and with --rounds R it searches R times from
     * different starting seeds; a new seed is saved only if it takes fewer candidates than the one saved (see
     * {@link #record}). That is how a seed that takes thousands of candidates, and so minutes in the builder test, is
     * swapped for a quick one: {@code seeds 423 423 --replace --rounds 8}.
     */
    static void seeds(Path levelsFile, String[] args) throws IOException, InterruptedException {
        int from = Integer.parseInt(args[1]);
        int to = Integer.parseInt(args[2]);
        long timeout = Long.parseLong(LevelsCli.option(args, "--timeout", "600"));
        int threads = Integer.parseInt(LevelsCli.option(args, "--threads", String.valueOf(Runtime.getRuntime().availableProcessors())));
        boolean replace = LevelsCli.contains(args, "--replace");
        int rounds = Integer.parseInt(LevelsCli.option(args, "--rounds", "1"));
        Path file = seedsFile(levelsFile);
        java.util.Set<String> seen = new java.util.HashSet<>();
        int missing = 0;
        for (int n = 61; n <= to; n++) {   // the builder test's recipes start at 61
            Recipe recipe = Recipe.forLevel(n);
            if (RoyalFloorRecipes.TRAP_INTRO.containsKey(n)) {   // made by MousetrapLevels, not the builder
                continue;
            }
            Seed old = load(file).get(recipe.key());
            if (!seen.add(recipe.key()) || n < from || (old != null && !replace)) {
                continue;
            }
            boolean any = false;
            for (int round = 0; round < rounds; round++) {
                long start = System.currentTimeMillis();
                // round 0 starts where it always has; later rounds start far from it and from each other
                ChainBuilder.Built built = ChainBuilder.find(recipe, "test", n * 1000L + round * 1_000_000_007L, threads, 1, timeout);
                if (built == null) {
                    System.out.println(n + ": no level in " + timeout + "s");
                    continue;
                }
                any = true;
                boolean saved = record(file, recipe, built.replaySeed, built.replayTries);
                System.out.printf("%d: seed %d, %d tries (%.1fs)%s%n", n, built.replaySeed, built.replayTries,
                        (System.currentTimeMillis() - start) / 1000.0, saved ? "" : ", kept the saved seed ("
                        + load(file).get(recipe.key()).tries + " tries)");
            }
            if (!any && old == null) {
                missing++;
            }
        }
        System.exit(missing == 0 ? 0 : 1);
    }
}
