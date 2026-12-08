package io.github.mattyhamps.scareamouse.levels;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.stream.IntStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Every recipe must still be buildable. If a rule change makes a recipe impossible, this fails
 * instead of the generator silently searching forever.
 */
@org.junit.jupiter.api.Tag("builder")
class ChainBuilderTest {
    private static final long TIME_PER_RECIPE_MS = 180_000;
    /**
     * A recipe that takes more CPU time than this gets a warning in the log (and on GitHub's run page): its saved seed
     * wants replacing. CPU time, not the clock, because the recipes run side by side and wait for each other; even so
     * a recipe takes about twice as long with every core busy, so the slowest healthy ones reach about 70s here. The
     * seeds this was made for took 400s on their own.
     */
    private static final long SLOW_RECIPE_MS = 120_000;
    private static final java.lang.management.ThreadMXBean CPU = java.lang.management.ManagementFactory.getThreadMXBean();
    private static final int ATTEMPTS_PER_SEED = 2_000;
    /**
     * Rare recipes and a seed that is known to build them (found by searching offline), tried first so the
     * test stays quick. If a change to the rules or the builder stops it working, the normal search runs.
     */
    private static final java.util.Map<Integer, Long> KNOWN_SEEDS = java.util.Map.ofEntries(
            java.util.Map.entry(64, 1_031L),
            java.util.Map.entry(69, 1_095L),
            java.util.Map.entry(73, 1_002L),
            java.util.Map.entry(78, 1_029L),
            java.util.Map.entry(79, 1_013L),
            java.util.Map.entry(82, 1_020L),
            java.util.Map.entry(86, 1_006L),
            java.util.Map.entry(89, 1_031L),
            java.util.Map.entry(98, 1_017L),
            java.util.Map.entry(101, 1_006L),
            java.util.Map.entry(104, 1_036L),
            java.util.Map.entry(106, 1_008L),
            java.util.Map.entry(107, 1_010L),
            java.util.Map.entry(131, 1_053L),
            java.util.Map.entry(171, 1_010L),
            java.util.Map.entry(173, 1_035L),
            java.util.Map.entry(177, 1_024L),
            java.util.Map.entry(232, 1_024L),
            java.util.Map.entry(234, 1_000L),
            java.util.Map.entry(200, 100_008L));

    /**
     * Recipes the test leaves out, because no seed builds them within its time (Matt, 29 November 2026). The level
     * itself is still checked by LevelsTest on every change; only building a new one from the recipe isn't tested.
     * Each is left out only while the recipe and the game's mechanics (the engine, the checker and the level
     * maker, {@link #MECHANICS}) are the same as when it was skipped: the value is their fingerprint then. If
     * either changes, the recipe is tried again, and if it can't be built in time the failure says so and prints
     * the new fingerprint. Then check the recipe still builds (LevelsCli make) before skipping it again.
     *
     * None are skipped now (the Kitchens boss, 200, got a known seed after a longer search instead).
     */
    private static final java.util.Map<Integer, String> SKIPPED = java.util.Map.of();

    /** What decides whether a recipe can be built, relative to the levels module. */
    static final String[] MECHANICS = {
        "../engine/src/main",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/ChainBuilder.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/LevelGenerator.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/LevelChecker.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/LevelRules.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/FrontierSearch.java",
    };

    /** A fingerprint of the mechanics and this recipe (line endings don't matter). */
    static String fingerprint(Recipe recipe) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            for (String root : MECHANICS) {
                java.util.List<java.nio.file.Path> files;
                try (java.util.stream.Stream<java.nio.file.Path> walk = java.nio.file.Files.walk(java.nio.file.Paths.get(root))) {
                    files = walk.filter(java.nio.file.Files::isRegularFile)
                            .sorted(java.util.Comparator.comparing((java.nio.file.Path x) -> x.toString().replace('\\', '/')))
                            .collect(java.util.stream.Collectors.toList());   // the same order on Windows and Linux
                }
                for (java.nio.file.Path f : files) {
                    String text = new String(java.nio.file.Files.readAllBytes(f), java.nio.charset.StandardCharsets.UTF_8).replace("\r", "");
                    md.update(f.toString().replace('\\', '/').getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    md.update((byte) 0);
                    md.update(text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    md.update((byte) 0);
                }
            }
            md.update(recipe.key().getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : md.digest()) {
                hex.append(String.format("%02x", b));
            }
            return hex.substring(0, 16);
        } catch (java.io.IOException | java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * The first level made with each distinct recipe. Many levels share a recipe (with different layouts),
     * and building each kind once is enough to show it can still be built.
     */
    static IntStream recipes() {
        java.util.Set<String> seen = new java.util.HashSet<>();
        int[] kinds = IntStream.rangeClosed(61, 500).filter(n -> seen.add(Recipe.forLevel(n).key())).toArray();
        // CI can split them across jobs (-Dtest.shard, see Shard)
        return IntStream.range(0, kinds.length).filter(Shard::mine).map(k -> kinds[k]);
    }

    /** The level maker's saved seeds (see {@link BuilderSeeds}). */
    private static final java.util.Map<String, BuilderSeeds.Seed> SAVED = loadSaved();

    private static java.util.Map<String, BuilderSeeds.Seed> loadSaved() {
        try {
            return BuilderSeeds.load(java.nio.file.Paths.get("..", BuilderSeeds.FILE));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @ParameterizedTest(name = "recipe for level {0}")
    @MethodSource("recipes")
    void recipeProducesAValidLevel(int n) {
        Recipe recipe = Recipe.forLevel(n);
        String print = SKIPPED.containsKey(n) ? fingerprint(recipe) : null;
        org.junit.jupiter.api.Assumptions.assumeFalse(print != null && print.equals(SKIPPED.get(n)),
                "recipe " + n + " is skipped (see SKIPPED): the mechanics haven't changed since");
        long started = CPU.getCurrentThreadCpuTime();
        Level found = null;
        // The level maker saves a seed for each kind of recipe it builds (data/builder-seeds.txt) and how many
        // candidates that seed takes. Building is the same every time from the same seed, so replaying it finds
        // the level quickly. If it doesn't, the mechanics changed since: then search as below.
        BuilderSeeds.Seed saved = SAVED.get(recipe.key());
        if (saved != null) {
            Rng rng = new Rng(saved.seed);
            for (int attempt = 0; attempt < saved.tries && found == null; attempt++) {
                Level candidate = ChainBuilder.candidate(recipe, rng, "test");
                if (candidate != null && LevelChecker.check(candidate, recipe.rules()) != null && recipe.shows(candidate)) {
                    found = candidate;
                }
            }
        }
        // Like the level maker, search from several seeds: a fresh seed every few thousand attempts, until a
        // level turns up or the time runs out. (One fixed seed and a fixed number of attempts was too strict
        // for the rarer recipes, such as an already-moving chain with a swerve and a stop.)
        long deadline = System.currentTimeMillis() + TIME_PER_RECIPE_MS;
        for (int k = KNOWN_SEEDS.containsKey(n) ? -1 : 0; found == null && System.currentTimeMillis() < deadline; k++) {
            Rng rng = new Rng(k < 0 ? KNOWN_SEEDS.get(n) : n * 31L + k * 7919L);
            for (int attempt = 0; attempt < ATTEMPTS_PER_SEED && found == null; attempt++) {
                Level candidate = ChainBuilder.candidate(recipe, rng, "test");
                if (candidate != null && LevelChecker.check(candidate, recipe.rules()) != null && recipe.shows(candidate)) {
                    found = candidate;
                }
            }
        }
        long took = (CPU.getCurrentThreadCpuTime() - started) / 1_000_000;
        if (found != null && took > SLOW_RECIPE_MS) {
            // "::warning" lines show on GitHub's run page; locally it's just a line in the output
            System.out.println("::warning title=Slow builder test seed::The recipe for level " + n + " took " + took / 1000
                    + "s of CPU time. A quicker seed fixes it: LevelsCli seeds " + n + " " + n + " --replace --rounds 8, then commit "
                    + BuilderSeeds.FILE);
        }
        assertNotNull(found, "no valid level built for recipe " + n + (print == null ? ""
                : ". It was skipped, but the mechanics or the recipe changed since (fingerprint now " + print
                + "): check it still builds with LevelsCli make, then update SKIPPED"));
        assertTrue(Simulator.run(found, found.solution).win, "intended solution wins");
        assertFalse(found.inventory.contains(Animal.MOUSE), "never a mouse in your hand");
        assertTrue(found.inventory.size() == recipe.handSize(), "hand size matches the recipe");
    }
}
