package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * How hard a level is to solve (not how much happens in it: that's {@link Interest}). What makes a
 * puzzle hard for a player: more animals to place, placements that don't touch anything already on the
 * board (stopping or steering a runner, putting a missing link back), placed animals set off by other
 * placed animals, placed animals that hold a board animal still, tricks to see through, a long chain, and walls in
 * the way.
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
                + 1.5 * Math.max(0, tags.mouseTurns - 1)
                + 1.5 * chainedPlacements(level)   // on top of the 3 such an animal usually gets as a blind placement
                + (placedHold(level) ? 3.0 : 0);
    }

    /**
     * Whether one of the player's animals holds a board animal still: it goes beside an animal whose only other fear
     * on the board is already next to it, so that animal is frozen instead of running, and it runs later (Matt,
     * 4 December 2026, level 352 "Holy Water": the placed bear keeps a dog from running until a lion chases the bear
     * off). The board shows that animal as one that runs at once, so the player has to see it mustn't yet; a freeze
     * already on the board when the level opens shows itself. Worth a standoff. About 1 level in 25.
     */
    static boolean placedHold(Level level) {
        List<List<SimResult.Snapshot>> frames = Simulator.record(level, level.solution).frames;
        List<SimResult.Snapshot> start = frames.get(0);
        int fixed = level.fixed.size();   // ids from here on are the placed animals
        for (SimResult.Snapshot a : start) {
            int fears = 0;
            boolean placed = false;
            for (int[] d : DIRS) {
                for (SimResult.Snapshot o : start) {
                    if (o.x == a.x + d[0] && o.y == a.y + d[1] && o.type == a.type.predator()) {
                        fears++;
                        placed |= o.id >= fixed;
                    }
                }
            }
            if (fears >= 2 && placed) {
                for (int f = 1; f < frames.size(); f++) {
                    SimResult.Snapshot now = frames.get(f).get(a.id);
                    SimResult.Snapshot was = frames.get(f - 1).get(a.id);
                    if (!now.gone && !was.gone && (now.x != was.x || now.y != was.y)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Placed animals that start running only because of a run another placed animal set off or steered (Matt,
     * 2 December 2026, level 199: the placed elephant turns a lion down into the placed bear). The player has to
     * picture one of their own animals' effect before they know where the next one goes, with nothing on the board
     * pointing at it. Follows the solution's replay: each time an animal starts running or turns, the animal it fears
     * beside it passes on the placed animals that shaped its own run.
     */
    static int chainedPlacements(Level level) {
        List<List<SimResult.Snapshot>> frames = Simulator.record(level, level.solution).frames;
        int n = frames.get(0).size();
        int fixed = level.fixed.size();   // ids from here on are the placed animals
        List<Set<Integer>> shapedBy = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            shapedBy.add(new HashSet<>());
        }
        int[] dx = new int[n];
        int[] dy = new int[n];
        boolean[] counted = new boolean[n];
        int count = 0;
        for (int f = 1; f < frames.size(); f++) {
            List<SimResult.Snapshot> before = frames.get(f - 1);
            for (int id = 0; id < n; id++) {
                SimResult.Snapshot now = frames.get(f).get(id);
                SimResult.Snapshot was = before.get(id);
                if (now.gone || was.gone) {
                    continue;
                }
                int mx = now.x - was.x;
                int my = now.y - was.y;
                boolean moving = mx != 0 || my != 0;
                if (moving && (mx != dx[id] || my != dy[id])) {   // starts running or turns
                    for (SimResult.Snapshot s : before) {
                        if (!s.gone && s.type == was.type.predator() && Math.abs(s.x - was.x) + Math.abs(s.y - was.y) == 1) {
                            if (s.id >= fixed) {
                                shapedBy.get(id).add(s.id);
                            }
                            shapedBy.get(id).addAll(shapedBy.get(s.id));
                        }
                    }
                    boolean starts = dx[id] == 0 && dy[id] == 0;
                    if (starts && id >= fixed && !counted[id]) {
                        Set<Integer> others = new HashSet<>(shapedBy.get(id));
                        others.remove(id);
                        if (!others.isEmpty()) {
                            counted[id] = true;
                            count++;
                        }
                    }
                }
                dx[id] = mx;
                dy[id] = my;
            }
        }
        return count;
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
     * The extra-hard levels of one floor (levels from..to, 1-based): its 10 hardest, not counting bosses (they have
     * their crown) or the first 10 levels of the game.
     */
    /**
     * Matt's yardstick (28 November 2026): level 491 "Drill Yard" (3 to place, 10 on the board) should be an average
     * level of the 10x10 castle from the Cellars up. Its score is the target average for those rooms.
     */
    public static final double TARGET = 16.5;
    /** Flames: the 10 hardest levels of each floor (Matt, 28 November 2026). */
    public static final int FLAMES_PER_FLOOR = 10;
    /** The last level of each floor (the Outside, the Cellars, then each floor up to the Towers and roof with the Tower top). */
    static final int[] FLOOR_ENDS = {100, 200, 350, 500, 650, 800, 950, 1100};

    public static List<Integer> hardest(List<Level> levels, int from, int to) {
        List<double[]> scored = new ArrayList<>();
        for (int n = Math.max(from, 11); n <= to; n++) {
            final int level = n;
            if (java.util.Arrays.stream(Recipe.BOSSES).noneMatch(b -> b == level)) {
                scored.add(new double[] {n, score(levels.get(n - 1))});
            }
        }
        scored.sort((a, b) -> a[1] != b[1] ? Double.compare(b[1], a[1]) : Double.compare(a[0], b[0]));
        int want = FLAMES_PER_FLOOR;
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
            if (out.stream().noneMatch(p -> Math.abs(p - n) <= spread)) {
                out.add(n);
            }
        }
        out.sort(null);
        return out;
    }

    /**
     * The extra-hard levels of the whole game, floor by floor (see FLOOR_ENDS; bosses are left out, see
     * {@link Recipe#BOSSES}). The game marks them with a flame; data/hard-levels.json holds this list.
     */
    public static List<Integer> hardLevels(List<Level> levels) {
        List<Integer> out = new ArrayList<>();
        int from = 1;
        for (int end : FLOOR_ENDS) {
            if (from > levels.size()) {
                break;
            }
            out.addAll(hardest(levels, from, Math.min(end, levels.size())));
            from = end + 1;
        }
        return out;
    }
}
