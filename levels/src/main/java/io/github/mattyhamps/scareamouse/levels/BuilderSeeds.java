package io.github.mattyhamps.scareamouse.levels;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
}
