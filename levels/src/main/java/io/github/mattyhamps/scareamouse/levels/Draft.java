package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A level under construction, plus the small checks every part of {@link ChainBuilder} shares: where an animal
 * runs ({@link #path}), when it first moves, and whether the draft is still valid.
 */
final class Draft {
    static final int[][] DIRS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    static final int TRIES_PER_STEP = 40;

    final int n;                                     // board size
    final List<Piece> fixed = new ArrayList<>();
    final List<Piece> placed = new ArrayList<>();
    final List<Integer> chain = new ArrayList<>();   // fixed indices, in chain order
    final List<Integer> guards = new ArrayList<>();  // fixed indices
    int holeX = -1;                                  // (-1,-1) is a corner, so no hole yet
    int holeY = -1;
    final List<int[]> walls = new ArrayList<>();
    final List<int[]> turns = new ArrayList<>();      // turn tiles {x, y, dir}
    final List<int[]> doors = new ArrayList<>();      // trapdoors {x, y}: none or one pair
    boolean moving;                                  // the starter is on the board: no "still" check
    int mouseTurns;                                  // the mouse turns this many times on its way to the hole
    int tx;                                          // where the starter is
    int ty;
    // TRAFFIC JAM: your two animals, on the board while the chain is built (they set off at once, so the
    // draft counts as moving until they go into your hand at the end), and where the next link's search starts
    final List<Integer> mine = new ArrayList<>();
    int from;
    boolean wasMoving;
    int[] jam;                                       // the square where your jam animal waits

    Draft(int n) {
        this.n = n;
    }

    Level level() {
        return new Level("", "", n, n, holeX, holeY, walls, fixed,
                Collections.<Animal>emptyList(), Collections.<Piece>emptyList(), turns, Collections.<int[]>emptyList(), doors);
    }

    boolean free(int x, int y) {
        if (x < 0 || y < 0 || x >= n || y >= n || (x == holeX && y == holeY)) {
            return false;
        }
        for (int[] w : walls) {
            if (w[0] == x && w[1] == y) {
                return false;
            }
        }
        for (int[] t : turns) {
            if (t[0] == x && t[1] == y) {
                return false;
            }
        }
        for (int[] t : doors) {
            if (t[0] == x && t[1] == y) {
                return false;
            }
        }
        for (Piece p : fixed) {
            if (p.x == x && p.y == y) {
                return false;
            }
        }
        for (Piece p : placed) {
            if (p.x == x && p.y == y) {
                return false;
            }
        }
        return true;
    }

    int add(Animal type, int x, int y) {
        fixed.add(new Piece(type, x, y));
        return fixed.size() - 1;
    }

    void removeLast(int count) {
        for (int k = 0; k < count; k++) {
            int idx = fixed.size() - 1;
            fixed.remove(idx);
            chain.remove(Integer.valueOf(idx));
            guards.remove(Integer.valueOf(idx));
            mine.remove(Integer.valueOf(idx));
        }
    }

    static int indexOf(List<int[]> path, int x, int y) {
        for (int i = 0; i < path.size(); i++) {
            if (path.get(i)[0] == x && path.get(i)[1] == y) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Checks the draft so far: nothing moves before you place anything, every chain animal runs,
     * each one starts after the one before it, and guards never move.
     */
    static boolean valid(Draft d) {
        Level level = d.level();
        if (!d.moving && !still(level)) {
            return false;
        }
        SimResult r = Simulator.record(level, d.placed);
        int last = 0;
        for (int idx : d.chain) {
            int f = firstMove(r.frames, idx);
            if (f >= 0 && d.mine.contains(idx)) {
                continue;   // a traffic jam's animal sets off at once and joins the chain later
            }
            if (f < 0 || f < last) { // a released animal can start on the same step its blocker leaves
                return false;
            }
            last = f;
        }
        for (int g : d.guards) {
            if (firstMove(r.frames, g) >= 0) {
                return false;
            }
        }
        return true;
    }

    /** True if nothing on the board moves when you press Go with nothing placed. */
    static boolean still(Level level) {
        return Simulator.run(level, Collections.<Piece>emptyList()).moved == 0;
    }

    static boolean allChainMoved(Draft d) {
        SimResult r = Simulator.record(d.level(), d.placed);
        for (int idx : d.chain) {
            if (firstMove(r.frames, idx) < 0) {
                return false;
            }
        }
        return true;
    }

    /** Squares the animal occupies from its first move to the end (where the next link can be placed beside). */
    static List<int[]> path(Draft d, int idx) {
        SimResult r = Simulator.record(d.level(), d.placed);
        int f = firstMove(r.frames, idx);
        if (f < 0) {
            return null;
        }
        List<int[]> out = new ArrayList<>();
        for (int k = f; k < r.frames.size(); k++) {
            SimResult.Snapshot s = r.frames.get(k).get(idx);
            if (!s.gone) {
                int[] p = {s.x, s.y};
                if (out.isEmpty() || out.get(out.size() - 1)[0] != p[0] || out.get(out.size() - 1)[1] != p[1]) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    static int firstMove(List<List<SimResult.Snapshot>> frames, int idx) {
        for (int f = 1; f < frames.size(); f++) {
            SimResult.Snapshot a = frames.get(f).get(idx);
            SimResult.Snapshot b = frames.get(f - 1).get(idx);
            if (a.x != b.x || a.y != b.y) {
                return f;
            }
        }
        return -1;
    }

    /**
     * True if this animal, placed on its own with the rest of your hand left out, can't win: otherwise it could
     * start the chain partway along and skip the trick it was meant for (the usual shortcut for pins and standoffs).
     */
    static boolean noShortcut(Draft d, Animal type) {
        List<Animal> one = Collections.singletonList(type);
        return LevelChecker.solutions(d.level(), one, 1).isEmpty();
    }

    static boolean guardsStill(Draft d, SimResult r) {
        for (int g : d.guards) {
            if (firstMove(r.frames, g) >= 0) {
                return false;
            }
        }
        return true;
    }

    static <T> void shuffle(List<T> list, LevelGenerator.Rng rng) {
        for (int i = list.size() - 1; i > 0; i--) {
            int j = (int) (rng.next() * (i + 1));
            T t = list.get(i);
            list.set(i, list.get(j));
            list.set(j, t);
        }
    }

    static Animal prey(Animal a) {
        Animal[] all = Animal.values();
        return all[(a.ordinal() + all.length - 1) % all.length];
    }
}
