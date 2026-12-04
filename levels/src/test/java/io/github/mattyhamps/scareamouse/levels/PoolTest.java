package io.github.mattyhamps.scareamouse.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PoolTest {
    private static List<Level> levels() throws Exception {
        return Level.listFromJson(new String(Files.readAllBytes(Paths.get("../data/levels.json")), StandardCharsets.UTF_8));
    }

    private static void pool(Path dir, int n, Level... choices) throws Exception {
        Files.write(dir.resolve(n + ".json"), Level.listToJson(List.of(choices)).getBytes(StandardCharsets.UTF_8));
    }

    /** Arranging picks, for each slot, a level that keeps the rules: here the real one over a repeat of the next level. */
    @Test
    void arrangeSkipsLevelsThatBreakTheRules(@TempDir Path dir) throws Exception {
        List<Level> levels = levels();
        for (int n = 165; n <= 170; n++) {
            if (n < 170) {
                pool(dir, n, levels.get(n), levels.get(n - 1));   // the next level's board first: it would repeat it
            } else {
                pool(dir, n, levels.get(n - 1));
            }
        }
        Pool.Arranged a = Pool.arrange(levels, 165, 170, dir, 60, dir.resolve("seeds.txt"), false);
        assertNull(a.problem);
        for (int n = 165; n <= 170; n++) {
            assertEquals(Duplicates.key(levels.get(n - 1)), Duplicates.key(a.levels.get(n - 165)));
            assertEquals(levels.get(n - 1).name, a.levels.get(n - 165).name);   // each slot keeps its name
        }
    }

    /** When no choice fits, it says which level was hardest to fill. */
    @Test
    void arrangeSaysWhereItGotStuck(@TempDir Path dir) throws Exception {
        List<Level> levels = levels();
        pool(dir, 169, levels.get(167));   // only a repeat of level 168
        pool(dir, 170, levels.get(169));
        Pool.Arranged a = Pool.arrange(levels, 169, 170, dir, 60, dir.resolve("seeds.txt"), false);
        assertNotNull(a.problem);
        assertTrue(a.problem.contains("level 169"), a.problem);
    }

    /**
     * Three slots that can each be only one of the same two puzzles: any two of them can be filled, so only the solver
     * sees there's no order, and it names the stretch.
     */
    @Test
    void arrangeNamesAStretchThatCantBeArranged(@TempDir Path dir) throws Exception {
        List<Level> levels = levels();
        for (int n = 165; n <= 167; n++) {
            pool(dir, n, levels.get(164), levels.get(165));   // levels 165 and 166
        }
        Pool.Arranged a = Pool.arrange(levels, 165, 167, dir, 60, dir.resolve("seeds.txt"), false);
        assertNotNull(a.problem);
        assertTrue(a.problem.contains("levels 165-167 can't be arranged together"), a.problem);
    }

    /** Two nearby slots whose every level shows the same rare pattern are named before the solver runs. */
    @Test
    void arrangeNamesARarePatternForcedTooClose(@TempDir Path dir) throws Exception {
        List<Level> levels = levels();
        int n = 201;
        while (Techniques.of(levels.get(n - 1)).tags.stream().noneMatch(Techniques.PATTERNS::contains)) {
            n++;
        }
        pool(dir, 240, levels.get(n - 1));
        pool(dir, 241, levels.get(n - 1));
        Pool.Arranged a = Pool.arrange(levels, 240, 241, dir, 60, dir.resolve("seeds.txt"), false);
        assertNotNull(a.problem);
        assertTrue(a.problem.contains("is in every pooled level of both 240 and 241"), a.problem);
    }
}
