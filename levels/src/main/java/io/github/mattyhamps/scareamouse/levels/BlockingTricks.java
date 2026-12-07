package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tricks that put something in a runner's way: a lane blocker, a STOP (a runner halted before it scares a
 * spoiler), a pin and a standoff.
 */
final class BlockingTricks {
    private BlockingTricks() {
    }

    /**
     * Clear the path: puts an animal between the mouse and the hole, plus a board animal that will run
     * right past it, and adds the animal you place to start that runner. The blocker is moved by a board
     * runner (not by your animal directly), so there's only one right square for your new animal.
     */
    static boolean addLaneBlocker(Draft d, LevelGenerator.Rng rng, boolean wrap, Animal[] blockerTypes) {
        // Where the mouse starts its run to the hole, and which way the hole is.
        int px;
        int py;
        if (wrap) {
            SimResult first = Simulator.record(d.level(), Collections.singletonList(d.placed.get(0)));
            px = MouseAndHole.mouseRestBeforeLastRun(first.frames)[0];
            py = MouseAndHole.mouseRestBeforeLastRun(first.frames)[1];
        } else {
            px = d.fixed.get(0).x;
            py = d.fixed.get(0).y;
        }
        int hx = Integer.signum(d.holeX - px);
        int hy = Integer.signum(d.holeY - py);
        if (hx != 0 && hy != 0 || hx == 0 && hy == 0) {
            return false;
        }
        List<int[]> lane = new ArrayList<>();
        for (int x = px + hx, y = py + hy; x != d.holeX || y != d.holeY; x += hx, y += hy) {
            lane.add(new int[] {x, y});
        }
        // Never lions: a lion is moved by an elephant, and an elephant is started by a mouse, which you never place.
        List<int[]> options = new ArrayList<>(); // {bx, by, type, sx, sy, runDir sign, distance}
        for (int[] b : lane) {
            for (int t = 0; t < blockerTypes.length; t++) {
                for (int[] s : Draft.DIRS) {
                    if (s[0] * hx + s[1] * hy != 0) {
                        continue; // the runner passes to the side of the blocker
                    }
                    for (int sign = -1; sign <= 1; sign += 2) {
                        for (int m = 1; m <= 4; m++) {
                            options.add(new int[] {b[0], b[1], t, s[0], s[1], sign, m});
                        }
                    }
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            int bx = o[0];
            int by = o[1];
            Animal blocker = blockerTypes[o[2]];
            Animal runner = blocker.predator();
            Animal starter = runner.predator();
            int ux = o[5] * hx; // the runner moves along the lane's direction (either way), offset to the side
            int uy = o[5] * hy;
            int rx = bx + o[3] - ux * o[6];
            int ry = by + o[4] - uy * o[6];
            int tx = rx - ux;
            int ty = ry - uy;
            if (!d.free(bx, by) || !d.free(rx, ry) || !d.free(tx, ty) || !d.free(bx - o[3], by - o[4])) {
                continue;
            }
            if (tries++ >= 3 * Draft.TRIES_PER_STEP) {
                break;
            }
            int bIdx = d.add(blocker, bx, by);
            int rIdx = d.add(runner, rx, ry);
            d.placed.add(new Piece(starter, tx, ty));
            if ((d.moving || Draft.still(d.level())) && Simulator.run(d.level(), d.placed).win && Draft.allChainMoved(d)
                    && movesIn(d, rIdx) && movesIn(d, bIdx)) {
                return true;
            }
            d.placed.remove(d.placed.size() - 1);
            d.removeLast(2);
        }
        return false;
    }

    private static boolean movesIn(Draft d, int idx) {
        return Draft.firstMove(Simulator.record(d.level(), d.placed).frames, idx) >= 0;
    }

    /**
     * STOP: a chain runner gets a "spoiler" beside the rest of its path (an animal it scares, which would
     * run off and ruin the level), and you place an animal in the runner's path to halt it before that.
     */
    static boolean addStop(Draft d, LevelGenerator.Rng rng, boolean wall) {
        List<int[]> options = new ArrayList<>(); // {chain idx, k, side x, side y, j}
        java.util.Map<Integer, List<int[]>> paths = new java.util.HashMap<>();
        for (int idx : d.chain) {
            Animal type = d.fixed.get(idx).type;
            if (Draft.prey(type) == Animal.MOUSE) {
                continue; // the mouse can't be a spoiler: there is only one
            }
            List<int[]> path = Draft.path(d, idx);
            paths.put(idx, path);
            if (path == null) {
                continue;
            }
            for (int k = 0; k + 2 < path.size(); k++) {
                for (int j = k + 2; j < path.size(); j++) {
                    int mx = path.get(j)[0] - path.get(j - 1)[0];
                    int my = path.get(j)[1] - path.get(j - 1)[1];
                    for (int[] side : Draft.DIRS) {
                        if (side[0] * mx + side[1] * my == 0) {
                            options.add(new int[] {idx, k, side[0], side[1], j});
                        }
                    }
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            Animal type = d.fixed.get(o[0]).type;
            List<int[]> path = paths.get(o[0]);
            int[] stopAt = path.get(o[1] + 1);
            int[] p = path.get(o[4]);
            int sx = p[0] + o[2];
            int sy = p[1] + o[3];
            if (!d.free(stopAt[0], stopAt[1]) || !d.free(sx, sy) || !d.free(sx + o[2], sy + o[3])) {
                continue;
            }
            if (tries++ >= 3 * Draft.TRIES_PER_STEP) {
                break;
            }
            // Your stopping animal: one the runner neither scares nor fears (never a mouse).
            List<Animal> neutral = new ArrayList<>();
            for (Animal a : Animal.values()) {
                if (a != Animal.MOUSE && a != Draft.prey(type) && a != type.predator()) {
                    neutral.add(a);
                }
            }
            Animal stopper = rng.pick(neutral);
            int spoiler = d.add(Draft.prey(type), sx, sy);
            boolean spoils = !Simulator.run(d.level(), d.placed).win;
            if (wall) {
                d.walls.add(new int[] {stopAt[0], stopAt[1]});
            } else {
                d.placed.add(new Piece(stopper, stopAt[0], stopAt[1]));
            }
            SimResult with = Simulator.record(d.level(), d.placed);
            int stopperId = d.fixed.size() + d.placed.size() - 1;
            if (spoils && with.win && Draft.firstMove(with.frames, spoiler) < 0
                    && (wall || Draft.firstMove(with.frames, stopperId) < 0) && Draft.allChainMoved(d)) {
                d.guards.add(spoiler);
                return true;
            }
            if (wall) {
                d.walls.remove(d.walls.size() - 1);
            } else {
                d.placed.remove(d.placed.size() - 1);
            }
            d.removeLast(1);
        }
        return false;
    }

    /**
     * FREEZE ON PURPOSE: a spoiler (an animal a chain runner scares) goes beside the runner's path, where it would
     * bolt and ruin the run. You place an animal it fears on another side of it, with its way out blocked, so it
     * waits; when the runner passes it's touched by two animals it fears, freezes, and never moves.
     */
    static boolean addPin(Draft d, LevelGenerator.Rng rng) {
        List<int[]> options = new ArrayList<>(); // {chain idx, j, side x, side y, pin dir x, pin dir y}
        java.util.Map<Integer, List<int[]>> paths = new java.util.HashMap<>();
        for (int idx : d.chain) {
            Animal type = d.fixed.get(idx).type;
            if (Draft.prey(type) == Animal.MOUSE) {
                continue;
            }
            List<int[]> path = Draft.path(d, idx);
            if (path == null) {
                continue;
            }
            paths.put(idx, path);
            for (int j = 1; j < path.size(); j++) {
                int mx = path.get(j)[0] - path.get(j - 1)[0];
                int my = path.get(j)[1] - path.get(j - 1)[1];
                for (int[] side : Draft.DIRS) {
                    if (side[0] * mx + side[1] * my != 0) {
                        continue;
                    }
                    for (int[] t : Draft.DIRS) {
                        if (t[0] * side[0] + t[1] * side[1] == 0) {   // the pin sits to a side of the spoiler
                            options.add(new int[] {idx, j, side[0], side[1], t[0], t[1]});
                        }
                    }
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            Animal type = d.fixed.get(o[0]).type;
            int[] p = paths.get(o[0]).get(o[1]);
            int sx = p[0] + o[2];
            int sy = p[1] + o[3];
            int px = sx + o[4];
            int py = sy + o[5];
            // the spoiler's way out from the pin (the opposite side) is blocked by the edge, a wall or an animal
            if (!d.free(sx, sy) || !d.free(px, py) || d.free(sx - o[4], sy - o[5])) {
                continue;
            }
            if (tries++ >= 3 * Draft.TRIES_PER_STEP) {
                break;
            }
            int spoiler = d.add(Draft.prey(type), sx, sy);
            boolean spoils = (d.moving || Draft.still(d.level())) && !Simulator.run(d.level(), d.placed).win;
            d.placed.add(new Piece(type, px, py));
            SimResult with = Simulator.record(d.level(), d.placed);
            int pinId = d.fixed.size() + d.placed.size() - 1;
            if (spoils && with.win && Draft.firstMove(with.frames, spoiler) < 0 && Draft.firstMove(with.frames, pinId) < 0
                    && Draft.allChainMoved(d) && Draft.guardsStill(d, with) && Draft.noShortcut(d, type)) {
                d.guards.add(spoiler);
                return true;
            }
            d.placed.remove(d.placed.size() - 1);
            d.removeLast(1);
        }
        return false;
    }

    /**
     * STANDOFF ON PURPOSE: a spoiler goes beside a chain runner's path. You place an animal next to one it fears on
     * the board, so it runs off at once and reaches a square on the runner's way on the same step as the runner:
     * neither can move into it (rule 4), so the runner stops before the spoiler.
     */
    static boolean addStandoff(Draft d, LevelGenerator.Rng rng) {
        SimResult r = Simulator.record(d.level(), d.placed);
        List<int[]> options = new ArrayList<>(); // {chain idx, step k, ux, uy, j, side x, side y}
        java.util.Map<Integer, List<int[]>> paths = new java.util.HashMap<>();
        for (int idx : d.chain) {
            Animal type = d.fixed.get(idx).type;
            if (Draft.prey(type) == Animal.MOUSE) {
                continue;
            }
            List<int[]> path = Draft.path(d, idx);
            if (path == null) {
                continue;
            }
            paths.put(idx, path);
            for (int k = 2; k < r.frames.size(); k++) {
                SimResult.Snapshot a = r.frames.get(k).get(idx);
                SimResult.Snapshot b = r.frames.get(k - 1).get(idx);
                if (a.gone || a.x == b.x && a.y == b.y) {
                    continue;
                }
                int at = Draft.indexOf(path, a.x, a.y);
                int mx = a.x - b.x;
                int my = a.y - b.y;
                for (int[] u : Draft.DIRS) {
                    if (u[0] * mx + u[1] * my != 0) {
                        continue;
                    }
                    for (int j = at + 1; j < path.size(); j++) {
                        int jx = path.get(j)[0] - path.get(j - 1)[0];
                        int jy = path.get(j)[1] - path.get(j - 1)[1];
                        for (int[] side : Draft.DIRS) {
                            if (side[0] * jx + side[1] * jy == 0) {
                                options.add(new int[] {idx, k, u[0], u[1], j, side[0], side[1]});
                            }
                        }
                    }
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            Animal type = d.fixed.get(o[0]).type;
            SimResult.Snapshot c = r.frames.get(o[1]).get(o[0]);   // the square both head for, at step k
            int k = o[1];
            int qx = c.x - k * o[2];
            int qy = c.y - k * o[3];
            int gx = qx - o[2];
            int gy = qy - o[3];
            boolean clear = d.free(gx, gy);
            for (int m = 0; m < k && clear; m++) {
                clear = d.free(qx + m * o[2], qy + m * o[3]);
            }
            int[] sp = paths.get(o[0]).get(o[4]);
            int sx = sp[0] + o[5];
            int sy = sp[1] + o[6];
            if (!clear || !d.free(sx, sy)) {
                continue;
            }
            // your animal is scared off by something that isn't a mouse; one the runner scares or fears can't simply stop it instead
            List<Animal> kinds = new ArrayList<>();
            for (Animal a : Animal.values()) {
                if (a != Animal.MOUSE && a.predator() != Animal.MOUSE) {   // at the standoff the two sit diagonally, so any kind works
                    kinds.add(a);
                }
            }
            if (kinds.isEmpty()) {
                continue;
            }
            if (tries++ >= 3 * Draft.TRIES_PER_STEP) {
                break;
            }
            Animal mine = rng.pick(kinds);
            int spoiler = d.add(Draft.prey(type), sx, sy);
            boolean spoils = (d.moving || Draft.still(d.level())) && !Simulator.run(d.level(), d.placed).win;
            int g = d.add(mine.predator(), gx, gy);
            d.placed.add(new Piece(mine, qx, qy));
            SimResult with = Simulator.record(d.level(), d.placed);
            boolean bumped = false;
            for (List<Integer> b : with.bumps) {
                bumped |= b.contains(o[0]);
            }
            if (spoils && (d.moving || Draft.still(d.level())) && with.win && bumped && Draft.firstMove(with.frames, spoiler) < 0
                    && Draft.firstMove(with.frames, g) < 0 && Draft.allChainMoved(d) && Draft.guardsStill(d, with) && Draft.noShortcut(d, mine)) {
                d.guards.add(spoiler);
                d.guards.add(g);
                return true;
            }
            d.placed.remove(d.placed.size() - 1);
            d.removeLast(2);
        }
        return false;
    }
}
