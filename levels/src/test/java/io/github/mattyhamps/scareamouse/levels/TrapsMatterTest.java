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
 * Every mousetrap changes the puzzle: the intended run needs it, or it stops a wrong try that would win without it
 * (Matt, 6 December 2026: in two Royal floor levels the trap didn't matter). The lessons 801-811 only show the trap.
 */
class TrapsMatterTest {
    static final int FROM = 812, TO = 950;   // the floors built with this rule

    @Test
    void everyTrapChangesThePuzzle() throws Exception {
        List<Level> levels = Level.listFromJson(new String(Files.readAllBytes(Paths.get("../data/levels.json")), StandardCharsets.UTF_8));
        List<Integer> idle = new ArrayList<>();
        for (int n = FROM; n <= TO; n++) {
            Level l = levels.get(n - 1);
            if (!l.traps.isEmpty() && !TrapLab.trapsDoTheirJob(l, Recipe.forLevel(n).springTraps)) {
                idle.add(n);
            }
        }
        assertEquals(List.of(), idle, "levels with a mousetrap that doesn't change the puzzle");
    }
}
