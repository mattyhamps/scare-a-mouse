package io.github.mattyhamps.scareamouse.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.mattyhamps.scareamouse.engine.Animal;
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
        while (Techniques.of(levels.get(n - 1)).tags.stream().noneMatch(VarietyRules.PATTERNS::contains)) {
            n++;
        }
        pool(dir, 240, levels.get(n - 1));
        pool(dir, 241, levels.get(n - 1));
        Pool.Arranged a = Pool.arrange(levels, 240, 241, dir, 60, dir.resolve("seeds.txt"), false);
        assertNotNull(a.problem);
        assertTrue(a.problem.contains("is in every pooled level of both 240 and 241"), a.problem);
    }
    /**
     * A slow recipe falls back one step at a time: decoys and herrings go first, then turn tiles, then walls, then one
     * animal to place. Steps that change nothing are skipped, and walls a tip announces stay.
     */
    @Test
    void simplerRecipesDropOneThingAtATime() {
        Recipe r = new Recipe(Animal.ELEPHANT, 3, false, "", Recipe.Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1)
                .withHerrings(0, 1).withBreather();
        List<Recipe> s = r.simpler();
        assertEquals(4, s.size());
        assertEquals(0, s.get(0).decoys);
        assertEquals(1, s.get(0).turnTiles);
        assertEquals(0, s.get(1).turnTiles);
        assertEquals(3, s.get(1).wallsMax);
        assertEquals(0, s.get(2).wallsMax);
        assertEquals(4, s.get(2).handSize());
        assertEquals(3, s.get(3).handSize());
        assertTrue(s.get(3).breather(), "a breather stays a breather");
        assertEquals("no decoys or herrings", r.simplerStep(1));
        assertEquals("no turn tile", r.simplerStep(2));
        assertEquals("no walls", r.simplerStep(3));
        assertEquals("one fewer to place", r.simplerStep(4));
        // mousetraps go after turn tiles; a trap to spring takes its animal with it
        Recipe traps = new Recipe(Animal.LION, 1, false, "", Recipe.Trick.PLAIN).withTurnTiles(1).withSpringTraps(1).withTraps(1, 2);
        assertEquals(List.of("no turn tile", "no mousetraps"), List.of(traps.simplerStep(1), traps.simplerStep(2)));
        assertEquals(0, traps.simpler().get(1).trapsMax);
        assertEquals(2, traps.simpler().get(1).handSize());
        // nothing to drop on a plain 3-animal recipe; walls announced by the tip stay
        assertTrue(new Recipe(Animal.ELEPHANT, 2, false, "", Recipe.Trick.FREEZE_RELEASE).simpler().isEmpty());
        assertTrue(new Recipe(Animal.ELEPHANT, 2, false, "New: drums! Animals can't run through them.", Recipe.Trick.PLAIN)
                .withWalls(1, 3).simpler().isEmpty());
    }

    /** A level built from a simpler recipe is reported, and arrange --write saves its step so Recipe.forLevel matches it. */
    @Test
    void arrangeRecordsLevelsFromASimplerRecipe(@TempDir Path dir) throws Exception {
        List<Level> levels = levels();
        int n = 201;
        while (Recipe.planned(n).simpler().isEmpty()) {
            n++;
        }
        pool(dir, n, levels.get(n - 1));
        Files.write(dir.resolve(n + ".seeds"), "0 0 1\n".getBytes(StandardCharsets.UTF_8));   // built at step 1
        Path seeds = dir.resolve("builder-seeds.txt");
        Pool.Arranged a = Pool.arrange(levels, n, n, dir, 60, seeds, true);
        assertNull(a.problem);
        assertEquals(List.of(n + " (" + Recipe.planned(n).simplerStep(1) + ")"), a.simpler);
        assertEquals(java.util.Map.of(n, 1), RecipeSteps.loadSteps(dir.resolve("recipe-steps.txt")));
        // as planned: nothing recorded, and an earlier step for that level is cleared
        Files.write(dir.resolve(n + ".seeds"), "0 0 0\n".getBytes(StandardCharsets.UTF_8));
        a = Pool.arrange(levels, n, n, dir, 60, seeds, true);
        assertTrue(a.simpler.isEmpty());
        assertFalse(RecipeSteps.loadSteps(dir.resolve("recipe-steps.txt")).containsKey(n));
    }
}
