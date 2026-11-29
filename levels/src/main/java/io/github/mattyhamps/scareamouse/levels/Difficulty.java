package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.Piece;
import java.util.ArrayList;
import java.util.List;

/**
 * How hard a level is to solve (not how much happens in it: that's {@link Interest}). What makes a
 * puzzle hard for a player: more animals to place, placements that don't touch anything already on the
 * board (stopping or steering a runner, putting a missing link back), tricks to see through, a long
 * chain, and walls in the way.
 */
public final class Difficulty {
    private static final int[][] DIRS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    /** Flames from this level on are kept at least SPREAD + 1 levels apart (see {@link #hardest}). */
    static final int SPREAD_FROM = 801, SPREAD = 4;

    private Difficulty() {
    }

    public static double score(Level level) {
        return score(level, Techniques.detect(level));
    }

    /**
     * The score, given the level's technique tags. The newer techniques (docs/HARDER_CASTLE.md point 4) count
     * too: a freeze on purpose, a standoff and an animal that clears a path at the right moment each take some
     * seeing, and every turn of the mouse's run past the first is one more thing to plan.
     */
    static double score(Level level, Techniques.Tags tags) {
        return base(level)
                + (tags.tags.contains(Techniques.Tag.PIN) ? 3.0 : 0)
                + (tags.tags.contains(Techniques.Tag.STANDOFF) ? 3.0 : 0)
                + (tags.tags.contains(Techniques.Tag.CLEAR_PATH) ? 2.5 : 0)
                + 1.5 * Math.max(0, tags.mouseTurns - 1);
    }

    private static double base(Level level) {
        Interest.Breakdown b = Interest.breakdown(level);
        return 4.0 * (level.inventory.size() - 1)
                + 3.0 * blindPlacements(level)
                + 2.0 * (b.freezeRelease + b.waitingRunner)
                + (b.wrapAround ? 3.0 : 0)
                + 0.5 * b.depth
                + 1.0 * level.walls.size()
                + 1.0 * level.turns.size()
                + 1.0 * level.traps.size()
                + 1.5 * (level.trapdoors.size() / 2);
    }

    /** Animals in the solution that start next to nothing on the board, so nothing points at their square. */
    static int blindPlacements(Level level) {
        int count = 0;
        for (Piece p : level.solution) {
            boolean touches = false;
            for (int[] d : DIRS) {
                for (Piece f : level.fixed) {
                    touches |= f.x == p.x + d[0] && f.y == p.y + d[1];
                }
            }
            if (!touches) {
                count++;
            }
        }
        return count;
    }

    /**
     * The extra-hard levels of one area (levels from..to, 1-based): the hardest few, at most about 1 in 15, not
     * counting the boss (it has its crown) or the first 10 levels of the game. Up to level 350 a flame also needs a
     * score of at least TARGET + FLAME_MARGIN.
     */
    /**
     * Matt's yardstick (28 November 2026): level 491 "Drill Yard" (3 to place, 10 on the board) should be an average
     * level of the 10x10 castle from the Cellars up. Its score is the target average for those rooms.
     */
    public static final double TARGET = 16.5;
    /** Flames only go on levels clearly harder than that (Matt): at least this much above {@link #TARGET}. */
    public static final double FLAME_MARGIN = 3.0;
    /** The levels already rebuilt to the new curve, where the flame bar applies; the floors above keep theirs until rebuilt. */
    public static final int FLAME_BAR_TO = 350;

    public static List<Integer> hardest(List<Level> levels, int from, int to, int boss) {
        List<double[]> scored = new ArrayList<>();
        for (int n = Math.max(from, 11); n <= to; n++) {
            if (n != boss) {
                scored.add(new double[] {n, score(levels.get(n - 1))});
            }
        }
        scored.sort((a, b) -> a[1] != b[1] ? Double.compare(b[1], a[1]) : Double.compare(a[0], b[0]));
        int want = Math.round((to - from + 1) / 15f);
        // From the Royal floor on, flames are spread out: a level within SPREAD of one already picked is
        // skipped for the next hardest, so a room doesn't get three flames in a row. Earlier floors keep
        // their flames (and the cheese already earned on them).
        int spread = from >= SPREAD_FROM ? SPREAD : 0;
        List<Integer> out = new ArrayList<>();
        for (double[] c : scored) {
            if (out.size() >= want) {
                break;
            }
            int n = (int) c[0];
            if (n <= FLAME_BAR_TO && c[1] < TARGET + FLAME_MARGIN) {
                continue;   // not clearly harder than an average castle level
            }
            if (out.stream().noneMatch(p -> Math.abs(p - n) <= spread)) {
                out.add(n);
            }
        }
        out.sort(null);
        return out;
    }

    /**
     * The extra-hard levels of the whole game, area by area (each area ends with its boss, see
     * {@link Recipe#BOSSES}). The game marks them with a flame; data/hard-levels.json holds this list.
     */
    public static List<Integer> hardLevels(List<Level> levels) {
        List<Integer> out = new ArrayList<>();
        int from = 1;
        for (int boss : Recipe.BOSSES) {
            if (from > levels.size()) {
                break;
            }
            out.addAll(hardest(levels, from, Math.min(boss, levels.size()), boss));
            from = boss + 1;
        }
        return out;
    }
}
