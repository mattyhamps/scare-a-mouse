package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Json;
import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Remembers which levels passed their rules, so a test run only re-checks the levels that changed.
 *
 * A level's fingerprint is a hash of the level itself (its JSON), its rules, and the source of everything the
 * per-level check runs: the engine and the checker ({@link #CODE}). Change any of that code and every
 * fingerprint changes, so all the levels are checked again. A level passes without being checked only if the
 * very same level, with the very same rules, already passed with the very same code.
 *
 * The fingerprints are kept in .cache/level-fingerprints.txt (gitignored; CI keeps it with actions/cache).
 * -Dlevels.full=true ignores it and checks every level (CI does that on every push to main).
 */
final class Fingerprints {
    static final boolean FULL = Boolean.getBoolean("levels.full");
    static final Path FILE = Paths.get(System.getProperty("levels.fingerprints", "../.cache/level-fingerprints.txt"));

    /**
     * What the per-level check (LevelChecker.check with LevelRules.forLevel) depends on, relative to the levels
     * module. Recipe.java isn't here: a level's rules come from its recipe, and the rules go into each level's
     * fingerprint instead, so adding or changing recipes only re-checks the levels they make. Anything new the
     * checker starts to use must be added here.
     */
    static final String[] CODE = {
        "../engine/src/main",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/LevelChecker.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/LevelRules.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/FrontierSearch.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/Duplicates.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/Difficulty.java",
        "src/main/java/io/github/mattyhamps/scareamouse/levels/Techniques.java",
        "src/test/java/io/github/mattyhamps/scareamouse/levels/Fingerprints.java",
        "../pom.xml",
        "../engine/pom.xml",
        "pom.xml",
    };

    static final String CODE_HASH = codeHash();
    private static final Set<String> known = load();
    private static final Set<String> passed = ConcurrentHashMap.newKeySet();

    private Fingerprints() {
    }

    static String of(Level level, LevelRules rules) {
        return sha256(CODE_HASH + "\n" + Json.write(level.toJson()) + "\n" + describe(rules));
    }

    /** Whether this exact level already passed with this code (always false with -Dlevels.full=true). */
    static boolean alreadyPassed(String fingerprint) {
        return !FULL && known.contains(fingerprint);
    }

    static void passed(String fingerprint) {
        passed.add(fingerprint);
    }

    /** Saves what passed, keeping only fingerprints of levels that are in the game now (so the file doesn't grow). */
    static synchronized void save(List<Level> levels) {
        Set<String> now = new HashSet<>();
        for (int n = 4; n <= levels.size(); n++) {
            now.add(of(levels.get(n - 1), LevelRules.forLevel(n)));
        }
        try {   // and the daily puzzles (DailiesTest)
            List<Level> dailies = DailiesTest.read();
            for (int d = 1; d <= dailies.size(); d++) {
                Recipe r = DailyRecipes.recipe(d);
                if (r != null) {
                    now.add(of(dailies.get(d - 1), r.rules()));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Set<String> keep = new TreeSet<>();
        for (String f : known) {
            if (now.contains(f)) {
                keep.add(f);
            }
        }
        for (String f : passed) {
            if (now.contains(f)) {
                keep.add(f);
            }
        }
        try {
            if (FILE.getParent() != null) {
                Files.createDirectories(FILE.getParent());
            }
            List<String> lines = new ArrayList<>();
            lines.add("code " + CODE_HASH);
            lines.addAll(keep);
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Set<String> load() {
        Set<String> out = new HashSet<>();
        try {
            if (!Files.exists(FILE)) {
                return out;
            }
            List<String> lines = Files.readAllLines(FILE, StandardCharsets.UTF_8);
            if (lines.isEmpty() || !lines.get(0).equals("code " + CODE_HASH)) {
                return out;   // the code changed: nothing in the file counts
            }
            out.addAll(lines.subList(1, lines.size()));
        } catch (IOException e) {
            return new HashSet<>();   // an unreadable file just means checking everything
        }
        return out;
    }

    /** Every field of the rules, by name, so any change to a level's rules changes its fingerprint. */
    static String describe(LevelRules rules) {
        StringBuilder s = new StringBuilder();
        Field[] fields = LevelRules.class.getDeclaredFields();
        Arrays.sort(fields, Comparator.comparing(Field::getName));
        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            try {
                f.setAccessible(true);
                s.append(f.getName()).append('=').append(f.get(rules)).append(';');
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
        return s.toString();
    }

    private static String codeHash() {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            for (String root : CODE) {
                Path p = Paths.get(root);
                if (!Files.exists(p)) {
                    throw new IllegalStateException("Fingerprints.CODE lists " + root + ", which doesn't exist");
                }
                List<Path> files;
                try (Stream<Path> walk = Files.walk(p)) {
                    files = walk.filter(Files::isRegularFile).sorted().collect(Collectors.toList());
                }
                for (Path f : files) {
                    // line endings don't matter (a Windows checkout has CRLF)
                    String text = new String(Files.readAllBytes(f), StandardCharsets.UTF_8).replace("\r", "");
                    md.update(f.toString().replace('\\', '/').getBytes(StandardCharsets.UTF_8));
                    md.update((byte) 0);
                    md.update(text.getBytes(StandardCharsets.UTF_8));
                    md.update((byte) 0);
                }
            }
            return hex(md.digest());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String sha256(String s) {
        try {
            return hex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String hex(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b) {
            s.append(String.format("%02x", x));
        }
        return s.toString();
    }
}
