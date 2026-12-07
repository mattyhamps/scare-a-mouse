package io.github.mattyhamps.scareamouse.levels;


/**
 * Where the pool fell back to a simpler recipe ({@code data/recipe-steps.txt}): for each such level, which of
 * {@link Recipe#simpler} it was built from. {@link Recipe#forLevel} applies them.
 */
public final class RecipeSteps {
    private RecipeSteps() {
    }

    /**
     * Where the pool fell back to a simpler recipe (Matt, 5 December 2026): for each such level, which of
     * {@link Recipe#simpler} its level was built from (1 is the first). Written by LevelsCli arrange --write.
     */
    public static final String STEPS_FILE = "data/recipe-steps.txt";
    static java.util.Map<Integer, Integer> steps;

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
}
