package io.github.mattyhamps.scareamouse.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Every mousetrap does real work: the intended run needs it, or taking it away lets at least 10 other answers win
 * ({@link MousetrapLevels#trapsDoTheirJob}; Matt, 6 December 2026). The lessons 801-811 only show the trap. The floors built
 * with this rule: the Royal floor (812-950), the Towers and Tower top (957-1100).
 */
class TrapsMatterTest {
    static final int[][] RANGES = {{812, 950}, {957, 1100}};   // the floors built with this rule

    @Test
    void everyTrapChangesThePuzzle() throws Exception {
        List<Level> levels = Level.listFromJson(new String(Files.readAllBytes(Paths.get("../data/levels.json")), StandardCharsets.UTF_8));
        List<Integer> idle = new ArrayList<>();
        for (int[] range : RANGES) {
            for (int n = range[0]; n <= range[1]; n++) {
                Level l = levels.get(n - 1);
                if (!l.traps.isEmpty() && !MousetrapLevels.trapsDoTheirJob(l, Recipe.forLevel(n).springTraps)) {
                    idle.add(n);
                }
            }
        }
        assertEquals(List.of(), idle, "levels with a mousetrap that doesn't change the puzzle");
    }
}
