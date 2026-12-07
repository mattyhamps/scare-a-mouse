package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The end of the chain: puts the mouse beside the last runner's path with its hole straight ahead, closes
 * wrap-arounds (the last runner scares the elephant that the mouse then scares), and the mouse that turns.
 */
final class MouseAndHole {
    private MouseAndHole() {
    }

    /** Ends a normal chain: the mouse goes beside the last runner's path, the hole straight ahead of it. */
    static boolean placeMouseAndHole(Draft d, LevelGenerator.Rng rng, int from) {
        int runner = d.chain.get(d.chain.size() - 1);
        List<int[]> path = Draft.path(d, runner);
        if (path == null) {
            return false;
        }
        path = path.subList(Math.min(from, path.size()), path.size());   // from the second trapdoor on, after a drop
        if (d.mouseTurns > 0) {
            return placeTurningMouse(d, rng, path);
        }
        List<int[]> options = new ArrayList<>();
        for (int[] p : path) {
            for (int[] s : Draft.DIRS) {
                int mx = p[0] + s[0];
                int my = p[1] + s[1];
                if (!d.free(mx, my)) {
                    continue;
                }
                for (int[] hole : laneToHole(d, mx, my, s)) {
                    options.add(new int[] {mx, my, hole[0], hole[1]});
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            if (tries++ >= Draft.TRIES_PER_STEP) {
                break;
            }
            d.fixed.add(0, new Piece(Animal.MOUSE, o[0], o[1]));
            shift(d, 1);
            d.holeX = o[2];
            d.holeY = o[3];
            if ((d.moving || Draft.still(d.level())) && Simulator.run(d.level(), d.placed).win && Draft.allChainMoved(d)) {
                return true;
            }
            d.fixed.remove(0);
            shift(d, -1);
            d.holeX = -1;
            d.holeY = -1;
        }
        return false;
    }

    /** Wrap-around: keep only cat squares whose run passes right beside where the mouse rests. */
    static List<int[]> aimedAtMouse(Draft d, List<int[]> options) {
        List<SimResult.Snapshot> end = Simulator.record(d.level(), d.placed).lastFrame();
        int mx = end.get(0).x;
        int my = end.get(0).y;
        List<int[]> out = new ArrayList<>();
        for (int[] o : options) {
            int cx = o[0];
            int cy = o[1];
            while (cx >= 0 && cy >= 0 && cx < d.n && cy < d.n) {
                if (Math.abs(cx - mx) + Math.abs(cy - my) == 1) {
                    out.add(o);
                    break;
                }
                cx += o[2];
                cy += o[3];
                if (!d.free(cx, cy)) {
                    break;
                }
            }
        }
        return out;
    }

    /**
     * Ends a wrap-around chain: after the last cat runs, the mouse must get into a hole we can add. The
     * hole goes on the mouse's second run, so the mouse falls in on the way instead of stopping.
     */
    static boolean closeWrapAround(Draft d) {
        SimResult r = Simulator.record(d.level(), d.placed);
        int[] start = mouseRestBeforeLastRun(r.frames);
        List<SimResult.Snapshot> end = r.lastFrame();
        int ex = end.get(0).x;
        int ey = end.get(0).y;
        int sx = Integer.signum(ex - start[0]);
        int sy = Integer.signum(ey - start[1]);
        if (sx != 0 && sy != 0 || sx == 0 && sy == 0) {
            return false;
        }
        // Farthest first: where the mouse used to stop, then back along its run (at least two squares in).
        for (int x = ex, y = ey; Math.abs(x - start[0]) + Math.abs(y - start[1]) >= 2; x -= sx, y -= sy) {
            if (!d.free(x, y)) {
                continue;
            }
            d.holeX = x;
            d.holeY = y;
            SimResult w = Simulator.record(d.level(), d.placed);
            if (w.win && Draft.allChainMoved(d) && mouseRanTwice(w.frames)) {
                return true;
            }
        }
        d.holeX = -1;
        d.holeY = -1;
        return false;
    }

    /**
     * A wrap-around chain whose mouse turns: a board animal (one the mouse neither scares nor fears) stands on the
     * mouse's first run, so it stops short of the edge and the cat that turns it back later has room beside it.
     */
    static boolean stopMouseShort(Draft d, LevelGenerator.Rng rng) {
        int mouse = d.chain.get(0);
        List<int[]> path = Draft.path(d, mouse);
        if (path == null || path.size() < 4) {
            return false;
        }
        Animal[] kinds = {Animal.DOG, Animal.BEAR, Animal.LION};
        for (int tries = 0; tries < Draft.TRIES_PER_STEP / 4; tries++) {
            int[] at = path.get(3 + (int) (rng.next() * (path.size() - 3)));
            int stop = d.add(kinds[(int) (rng.next() * kinds.length)], at[0], at[1]);
            d.guards.add(stop);
            if (Draft.valid(d)) {
                return true;
            }
            d.removeLast(1);
        }
        return false;
    }

    /**
     * Ends a wrap-around chain whose mouse turns: on its second run the mouse comes up beside a cat on the board and
     * turns away from it, and the hole is on that last stretch. A cat on the side the mouse first ran to sends it back
     * past where it started, so its first step took it further from the hole (the long way home).
     */
    static boolean closeWrapTurning(Draft d) {
        SimResult r = Simulator.record(d.level(), d.placed);
        int[] start = mouseRestBeforeLastRun(r.frames);
        SimResult.Snapshot end = r.lastFrame().get(0);
        int sx = Integer.signum(end.x - start[0]);
        int sy = Integer.signum(end.y - start[1]);
        if (sx != 0 && sy != 0 || sx == 0 && sy == 0) {
            return false;
        }
        int[] first = null;   // the mouse's first step
        for (int f = 1; f < r.frames.size() && first == null; f++) {
            SimResult.Snapshot a = r.frames.get(f).get(0);
            SimResult.Snapshot b = r.frames.get(f - 1).get(0);
            if (a.x != b.x || a.y != b.y) {
                first = new int[] {a.x - b.x, a.y - b.y};
            }
        }
        int run = Math.abs(end.x - start[0]) + Math.abs(end.y - start[1]);
        for (int len = 1; len < run; len++) {
            int tx = start[0] + len * sx;
            int ty = start[1] + len * sy;
            for (int[] side : Draft.DIRS) {
                if (side[0] * sx + side[1] * sy != 0) {
                    continue;
                }
                int cx = tx + side[0];
                int cy = ty + side[1];
                if (!d.free(cx, cy) || first == null || side[0] != first[0] || side[1] != first[1]) {
                    continue;   // only the cat that turns the mouse back the way it came
                }
                List<int[]> holes = laneToHole(d, tx, ty, new int[] {-side[0], -side[1]});
                int cat = d.add(Animal.CAT, cx, cy);
                d.guards.add(cat);
                for (int[] h : holes) {
                    d.holeX = h[0];
                    d.holeY = h[1];
                    SimResult w = Simulator.record(d.level(), d.placed);
                    if (w.win && Draft.allChainMoved(d) && mouseRanTwice(w.frames) && Draft.guardsStill(d, w)) {
                        return true;
                    }
                }
                d.holeX = -1;
                d.holeY = -1;
                d.removeLast(1);
            }
        }
        return false;
    }

    /**
     * From (x, y) heading in dir: the squares where the hole could go, each with a clear run to it.
     * The hole is never right next to the mouse, so the mouse always runs at least two squares.
     * Farthest squares come first.
     */
    private static List<int[]> laneToHole(Draft d, int x, int y, int[] dir) {
        List<int[]> out = new ArrayList<>();
        int cx = x + dir[0];
        int cy = y + dir[1];
        int steps = 1;
        while (d.free(cx, cy)) {
            if (steps >= 2) {
                out.add(0, new int[] {cx, cy});
            }
            cx += dir[0];
            cy += dir[1];
            steps++;
        }
        return out;
    }

    private static boolean mouseRanTwice(List<List<SimResult.Snapshot>> frames) {
        int runs = 0;
        boolean moving = false;
        for (int f = 1; f < frames.size(); f++) {
            SimResult.Snapshot a = frames.get(f).get(0);
            SimResult.Snapshot b = frames.get(f - 1).get(0);
            boolean moved = a.x != b.x || a.y != b.y;
            if (moved && !moving) {
                runs++;
            }
            moving = moved;
        }
        return runs >= 2;
    }

    private static void shift(Draft d, int by) {
        for (int k = 0; k < d.chain.size(); k++) {
            d.chain.set(k, d.chain.get(k) + by);
        }
        for (int k = 0; k < d.guards.size(); k++) {
            d.guards.set(k, d.guards.get(k) + by);
        }
        for (int k = 0; k < d.mine.size(); k++) {
            d.mine.set(k, d.mine.get(k) + by);
        }
    }

    /** Where the mouse is standing when it starts its last run. */
    static int[] mouseRestBeforeLastRun(List<List<SimResult.Snapshot>> frames) {
        int[] rest = {frames.get(0).get(0).x, frames.get(0).get(0).y};
        for (int f = 1; f < frames.size(); f++) {
            SimResult.Snapshot a = frames.get(f).get(0);
            SimResult.Snapshot b = frames.get(f - 1).get(0);
            if (a.x == b.x && a.y == b.y) {
                rest = new int[] {a.x, a.y};
            }
        }
        return rest;
    }

    /**
     * THE MOUSE TURNS: the mouse goes beside the last runner's path as usual, but its run passes cats on the
     * board; each time it comes up beside one it turns away from it (rule 5). The hole is on the last stretch.
     */
    private static boolean placeTurningMouse(Draft d, LevelGenerator.Rng rng, List<int[]> path) {
        for (int tries = 0; tries < Draft.TRIES_PER_STEP * 2; tries++) {
            int[] p = path.get((int) (rng.next() * path.size()));
            int[] s = Draft.DIRS[(int) (rng.next() * 4)];
            int mx = p[0] + s[0];
            int my = p[1] + s[1];
            if (!d.free(mx, my)) {
                continue;
            }
            // plan the route: run, turn beside a cat, run, turn, ... then the hole
            List<int[]> cats = new ArrayList<>();
            java.util.Set<String> route = new java.util.HashSet<>();
            route.add(mx + "," + my);
            int cx = mx;
            int cy = my;
            int[] dir = s;
            boolean ok = true;
            for (int t = 0; t < d.mouseTurns && ok; t++) {
                int len = 1 + (int) (rng.next() * 3);
                for (int k = 0; k < len && ok; k++) {
                    cx += dir[0];
                    cy += dir[1];
                    ok = d.free(cx, cy) && route.add(cx + "," + cy);
                }
                if (!ok) {
                    break;
                }
                int[] side = rng.next() < 0.5 ? new int[] {dir[1], -dir[0]} : new int[] {-dir[1], dir[0]};
                int catX = cx + side[0];
                int catY = cy + side[1];
                ok = d.free(catX, catY) && !route.contains(catX + "," + catY);
                cats.add(new int[] {catX, catY});
                dir = new int[] {-side[0], -side[1]};
            }
            if (!ok) {
                continue;
            }
            List<int[]> holes = laneToHole(d, cx, cy, dir);
            if (holes.isEmpty()) {
                continue;
            }
            int[] hole = holes.get((int) (rng.next() * holes.size()));
            d.fixed.add(0, new Piece(Animal.MOUSE, mx, my));
            shift(d, 1);
            int before = d.fixed.size();
            for (int[] c : cats) {
                d.guards.add(d.add(Animal.CAT, c[0], c[1]));
            }
            d.holeX = hole[0];
            d.holeY = hole[1];
            SimResult w = Simulator.record(d.level(), d.placed);
            if ((d.moving || Draft.still(d.level())) && w.win && Draft.allChainMoved(d) && Draft.guardsStill(d, w)
                    && mouseTurnCount(w.frames) >= d.mouseTurns) {
                return true;
            }
            d.removeLast(d.fixed.size() - before);
            d.fixed.remove(0);
            shift(d, -1);
            d.holeX = -1;
            d.holeY = -1;
        }
        return false;
    }

    private static int mouseTurnCount(List<List<SimResult.Snapshot>> f) {
        int turns = 0;
        int pdx = 0;
        int pdy = 0;
        for (int k = 1; k < f.size(); k++) {
            SimResult.Snapshot a = f.get(k).get(0);
            SimResult.Snapshot b = f.get(k - 1).get(0);
            int dx = a.x - b.x;
            int dy = a.y - b.y;
            if (a.gone || dx == 0 && dy == 0) {
                continue;
            }
            if ((pdx != 0 || pdy != 0) && (dx != pdx || dy != pdy)) {
                turns++;
            }
            pdx = dx;
            pdy = dy;
        }
        return turns;
    }
}
