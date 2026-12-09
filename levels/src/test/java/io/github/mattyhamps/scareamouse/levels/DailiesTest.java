package io.github.mattyhamps.scareamouse.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The daily puzzles (data/dailies.json, see {@link DailyRecipes}): each passes its recipe's rules, none repeats a castle
 * level or another daily, they come four weeks at a time, and each weekday is about as hard as planned. The per-daily
 * check is remembered like the castle's ({@link Fingerprints}).
 */
class DailiesTest {
    static List<Level> dailies;
    static List<Level> castle;

    @BeforeAll
    static void load() throws IOException {
        dailies = read();
        castle = LevelsTest.read();
    }

    static List<Level> read() throws IOException {
        Path file = Paths.get("..", DailyRecipes.DAILIES);
        return Files.exists(file) ? Level.listFromJson(new String(Files.readAllBytes(file), StandardCharsets.UTF_8)) : new ArrayList<>();
    }

    @AfterAll
    static void saveFingerprints() {
        Fingerprints.save(castle);
    }

    static IntStream days() throws IOException {
        return IntStream.rangeClosed(1, read().size()).filter(d -> Shard.mine(d));
    }

    @ParameterizedTest(name = "daily {0}")
    @MethodSource("days")
    void passesRules(int d) {
        Level l = dailies.get(d - 1);
        Recipe recipe = DailyRecipes.recipe(d);
        assertNotNull(recipe, "daily " + d + " has no recipe in " + DailyRecipes.FILE);
        assertEquals(10, l.w, "daily " + d + " is a full 10x10 board");
        assertEquals(10, l.h, "daily " + d + " is a full 10x10 board");
        assertEquals("Daily " + d, l.name);
        assertEquals("", l.tip, "a daily has no tip");
        LevelRules rules = recipe.rules();
        String fingerprint = Fingerprints.of(l, rules);
        if (!Fingerprints.alreadyPassed(fingerprint)) {
            assertNotNull(LevelChecker.check(l, rules), "daily " + d + " fails its rules");
        }
        Fingerprints.passed(fingerprint);
    }

    @Test
    void dailiesComeFourWeeksAtATime() {
        assumeTrue(Shard.first());
        assertEquals(0, dailies.size() % 28, "dailies: " + dailies.size());
        Map<Integer, DailyRecipes.Entry> entries = DailyRecipes.load();
        assertEquals(dailies.size(), entries.size(), "every daily, and only those, has a recipe in " + DailyRecipes.FILE);
    }

    @Test
    void noDailyRepeatsAnotherPuzzle() {
        assumeTrue(Shard.first());
        List<Level> all = new ArrayList<>(castle);
        all.addAll(dailies);
        StringBuilder msg = new StringBuilder();
        for (int[] p : Duplicates.pairs(all)) {
            if (p[0] > castle.size()) {
                msg.append(" daily ").append(p[0] - castle.size()).append(" repeats ")
                        .append(p[1] > castle.size() ? "daily " + (p[1] - castle.size()) : "level " + p[1]).append(';');
            }
        }
        assertTrue(msg.length() == 0, "Repeated puzzles:" + msg);
    }

    /** Each daily is within 2 of its weekday's aim, and over the weeks each weekday is harder than the day before. */
    @Test
    void easiestOnMondayHardestOnSunday() {
        assumeTrue(Shard.first());
        double[] sum = new double[7];
        int[] count = new int[7];
        StringBuilder off = new StringBuilder();
        for (int d = 1; d <= dailies.size(); d++) {
            int w = DailyRecipes.weekday(d);
            double s = Difficulty.score(dailies.get(d - 1));
            sum[w] += s;
            count[w]++;
            if (Math.abs(s - DailyRecipes.TARGET[w]) > 2) {
                off.append(" daily ").append(d).append(" scores ").append(s).append(" (aim ").append(DailyRecipes.TARGET[w]).append(");");
            }
        }
        assertTrue(off.length() == 0, "Too far from the weekday's aim:" + off);
        for (int w = 1; w < 7 && count[w] > 0; w++) {
            assertTrue(sum[w] / count[w] > sum[w - 1] / count[w - 1],
                    DailyRecipes.DAY[w] + " is on average no harder than " + DailyRecipes.DAY[w - 1]);
        }
    }
}
