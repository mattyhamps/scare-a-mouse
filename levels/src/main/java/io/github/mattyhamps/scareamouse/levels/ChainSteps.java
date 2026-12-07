package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Piece;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Places the chain one link at a time: each step puts the next runner where the one before it will scare it,
 * sometimes after a swerve, a turn tile or a trapdoor, and adds the animals a trick needs.
 */
final class ChainSteps {
    private ChainSteps() {
    }

    /** An attached waiting runner: beside the released animal's run, held up until it leaves. */
    static boolean attachWaiting(Draft d, Step step, LevelGenerator.Rng rng) {
        int last = d.chain.get(d.chain.size() - 1);
        List<int[]> path = Draft.path(d, last);
        if (path == null || path.size() < 2) {
            return false;
        }
        int[] q = {path.get(1)[0] - path.get(0)[0], path.get(1)[1] - path.get(0)[1]};
        return addTrickAnimals(d, step, d.fixed.get(last), q, rng);
    }

    static boolean applyTrickAtFirst(Draft d, Step step, LevelGenerator.Rng rng) {
        if (step.trick == Recipe.Trick.PLAIN) {
            return Draft.valid(d);
        }
        int y = d.chain.get(d.chain.size() - 1);
        Piece yp = d.fixed.get(y);
        int[] q = {yp.x - d.tx, yp.y - d.ty};
        return addTrickAnimals(d, step, yp, q, rng);
    }

    /** Places one step's animals beside the newest runner's path, retrying until the simulator agrees. */
    static boolean applyStep(Draft d, Step step, LevelGenerator.Rng rng, boolean wrapFinal, boolean swerve) {
        if (swerve) {
            return swerveThenStep(d, step, rng, wrapFinal);
        }
        return placeStep(d, step, rng, wrapFinal, HandTricks.takeFrom(d));
    }

    /**
     * SWERVE: you place an animal the runner fears beside its path, so it turns when it gets there. The
     * next link then goes beside the new stretch of path, which the runner only takes because of you.
     */
    private static boolean swerveThenStep(Draft d, Step step, LevelGenerator.Rng rng, boolean wrapFinal) {
        int runner = d.chain.get(d.chain.size() - 1);
        Animal type = d.fixed.get(runner).type;
        List<int[]> path = Draft.path(d, runner);
        if (path == null || type.predator() == Animal.MOUSE) {
            return false;
        }
        List<int[]> options = new ArrayList<>(); // {k, sx, sy}: turn at path[k], your animal on side s
        for (int k = 1; k < path.size(); k++) {
            int mx = path.get(k)[0] - path.get(k - 1)[0];
            int my = path.get(k)[1] - path.get(k - 1)[1];
            for (int[] side : Draft.DIRS) {
                if (side[0] * mx + side[1] * my != 0) {
                    continue;
                }
                int[] p = path.get(k);
                if (d.free(p[0] + side[0], p[1] + side[1]) && d.free(p[0] - side[0], p[1] - side[1])) {
                    options.add(new int[] {k, side[0], side[1]});
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            if (tries++ >= Draft.TRIES_PER_STEP / 2) {
                break;
            }
            int[] p = path.get(o[0]);
            d.placed.add(new Piece(type.predator(), p[0] + o[1], p[1] + o[2]));
            List<int[]> turned = Draft.path(d, runner);
            int from = turned == null ? -1 : Draft.indexOf(turned, p[0] - o[1], p[1] - o[2]);
            if (from > 0 && placeStep(d, step, rng, wrapFinal, from)) {
                return true;
            }
            d.placed.remove(d.placed.size() - 1);
        }
        return false;
    }

    /**
     * TURN TILE: a tile on the runner's path (or on the square where it stops) turns it 90 degrees. The
     * next link then goes beside the new stretch of path, which the runner only takes because of the tile.
     */
    static boolean turnThenStep(Draft d, Step step, LevelGenerator.Rng rng, boolean wrapFinal) {
        int runner = d.chain.get(d.chain.size() - 1);
        List<int[]> path = Draft.path(d, runner);
        if (path == null || path.size() < 2) {
            return false;
        }
        List<int[]> options = new ArrayList<>(); // {k, dir}: tile on path[k], arrow pointing dir
        for (int k = 1; k < path.size(); k++) {
            int mx = path.get(k)[0] - path.get(k - 1)[0];
            int my = path.get(k)[1] - path.get(k - 1)[1];
            int[] p = path.get(k);
            if (!d.free(p[0], p[1])) {
                continue;
            }
            for (int dir = 0; dir < 4; dir++) {
                if (Draft.DIRS[dir][0] * mx + Draft.DIRS[dir][1] * my == 0 && d.free(p[0] + Draft.DIRS[dir][0], p[1] + Draft.DIRS[dir][1])) {
                    options.add(new int[] {k, dir});
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            if (tries++ >= Draft.TRIES_PER_STEP / 2) {
                break;
            }
            int[] p = path.get(o[0]);
            d.turns.add(new int[] {p[0], p[1], o[1]});
            if (Draft.valid(d)) {
                List<int[]> turned = Draft.path(d, runner);
                int from = turned == null ? -1 : Draft.indexOf(turned, p[0], p[1]);
                if (from > 0 && from + 1 < turned.size() && placeStep(d, step, rng, wrapFinal, from + 1)) {
                    return true;
                }
            }
            d.turns.remove(d.turns.size() - 1);
        }
        return false;
    }

    /**
     * Puts a trapdoor on the runner's path and its partner somewhere with room to run on, then places the
     * step's animal (or, with mouseNext, the mouse and the hole) along the stretch after the partner.
     */
    static boolean dropThenStep(Draft d, Step step, LevelGenerator.Rng rng, boolean wrapFinal, boolean mouseNext) {
        int runner = d.chain.get(d.chain.size() - 1);
        List<int[]> path = Draft.path(d, runner);
        if (path == null || path.size() < 2 || !d.doors.isEmpty()) {
            return false;
        }
        List<int[]> options = new ArrayList<>(); // {ax, ay, bx, by}
        for (int k = 1; k < path.size(); k++) {
            int[] a = path.get(k);
            int mx = a[0] - path.get(k - 1)[0];
            int my = a[1] - path.get(k - 1)[1];
            if (!d.free(a[0], a[1])) {
                continue;
            }
            for (int by = 0; by < d.n; by++) {
                for (int bx = 0; bx < d.n; bx++) {
                    if (Math.abs(bx - a[0]) + Math.abs(by - a[1]) > 2 && d.free(bx, by)
                            && d.free(bx + mx, by + my) && d.free(bx + 2 * mx, by + 2 * my)) {
                        options.add(new int[] {a[0], a[1], bx, by});
                    }
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            if (tries++ >= Draft.TRIES_PER_STEP / 2) {
                break;
            }
            d.doors.add(new int[] {o[0], o[1]});
            d.doors.add(new int[] {o[2], o[3]});
            if (Draft.valid(d)) {
                List<int[]> dropped = Draft.path(d, runner);
                int from = dropped == null ? -1 : Draft.indexOf(dropped, o[2], o[3]);
                if (from > 0 && (mouseNext ? MouseAndHole.placeMouseAndHole(d, rng, from) : placeStep(d, step, rng, wrapFinal, from))) {
                    return true;
                }
            }
            d.doors.clear();
        }
        return false;
    }

    /** Places the step's animal beside the runner's path, from path index {@code from} on. */
    private static boolean placeStep(Draft d, Step step, LevelGenerator.Rng rng, boolean wrapFinal, int from) {
        int runner = d.chain.get(d.chain.size() - 1);
        List<int[]> path = Draft.path(d, runner);
        if (path == null) {
            return false;
        }
        path = path.subList(Math.min(from, path.size()), path.size());
        List<int[]> options = new ArrayList<>(); // {x, y, dx, dy}: new animal square and the way it will run
        for (int[] p : path) {
            for (int[] s : Draft.DIRS) {
                int cx = p[0] + s[0];
                int cy = p[1] + s[1];
                if (d.free(cx, cy) && d.free(cx + s[0], cy + s[1])) {
                    options.add(new int[] {cx, cy, s[0], s[1]});
                }
            }
        }
        if (wrapFinal) {
            options = MouseAndHole.aimedAtMouse(d, options);
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (int[] o : options) {
            if (tries++ >= Draft.TRIES_PER_STEP) {
                break;
            }
            int before = d.fixed.size();
            d.chain.add(d.add(step.runner, o[0], o[1]));
            boolean ok = Draft.valid(d);
            if (ok && step.trick != Recipe.Trick.PLAIN) {
                ok = addTrickAnimals(d, step, d.fixed.get(d.fixed.size() - 1), new int[] {o[2], o[3]}, rng);
            }
            if (ok && wrapFinal) {
                ok = d.mouseTurns > 0 ? MouseAndHole.closeWrapTurning(d) : MouseAndHole.closeWrapAround(d);
            }
            if (ok) {
                return true;
            }
            d.removeLast(d.fixed.size() - before);
            d.holeX = -1;
            d.holeY = -1;
        }
        return false;
    }

    /**
     * Adds the extra animals of a trick around chain animal {@code y}, which runs in direction q.
     * FREEZE_RELEASE: "next" sits beside y and a guard pins it from another side; when y runs off, next bolts.
     * WAITING_RUNNER: "next" is already scared by a guard behind it but y blocks its way; when y moves, next goes.
     */
    private static boolean addTrickAnimals(Draft d, Step step, Piece y, int[] q, LevelGenerator.Rng rng) {
        List<int[][]> options = new ArrayList<>(); // {{zx, zy}, {gx, gy}}
        for (int[] r : Draft.DIRS) {
            if (r[0] * q[0] + r[1] * q[1] != 0) {
                continue; // must be to the side of y's run
            }
            if (step.trick == Recipe.Trick.FREEZE_RELEASE) {
                int zx = y.x + r[0];
                int zy = y.y + r[1];
                for (int[] r2 : Draft.DIRS) {
                    if (r2[0] == -r[0] && r2[1] == -r[1]) {
                        continue; // that side is y itself
                    }
                    int gx = zx + r2[0];
                    int gy = zy + r2[1];
                    // when released, next runs away from the guard: that square must be open (or be y's, which empties)
                    int ex = zx - r2[0];
                    int ey = zy - r2[1];
                    boolean exitOpen = (ex == y.x && ey == y.y) || d.free(ex, ey);
                    if (d.free(zx, zy) && d.free(gx, gy) && exitOpen) {
                        options.add(new int[][] {{zx, zy}, {gx, gy}});
                    }
                }
            } else {
                int zx = y.x - r[0];
                int zy = y.y - r[1];
                int gx = zx - r[0];
                int gy = zy - r[1];
                if (d.free(zx, zy) && d.free(gx, gy)) {
                    options.add(new int[][] {{zx, zy}, {gx, gy}});
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        for (int[][] o : options) {
            int z = d.add(step.next, o[0][0], o[0][1]);
            int g = d.add(step.guard, o[1][0], o[1][1]);
            d.chain.add(z);
            d.guards.add(g);
            if (Draft.valid(d)) {
                return true;
            }
            d.removeLast(2);
        }
        return false;
    }
}
