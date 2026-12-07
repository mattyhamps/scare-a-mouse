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
 * Tricks where an animal you place starts on the board and goes into your hand: the sandwich, the traffic jam,
 * and a chain link taken off the board for you to put back.
 */
final class HandTricks {
    private HandTricks() {
    }

    /**
     * SANDWICH: a freeze-release in the chain (a chain animal frozen between the runner before it and a guard of the
     * same kind) becomes yours: both holders come off the board into your hand. With them in place the board animal
     * starts frozen; the runner before is scared away by its own predator passing, so only one fear is left and the
     * frozen animal bolts and carries the chain on.
     */
    static boolean sandwichOffBoard(Draft d, LevelGenerator.Rng rng) {
        List<int[]> options = new ArrayList<>();   // {holder that runs off, guard, frozen chain animal}
        for (int y : d.chain) {
            Piece yp = d.fixed.get(y);
            for (int s : d.chain) {
                Piece sp = d.fixed.get(s);
                if (sp.type.predator() != yp.type || Math.abs(sp.x - yp.x) + Math.abs(sp.y - yp.y) != 1) {
                    continue;
                }
                for (int g : d.guards) {
                    Piece gp = d.fixed.get(g);
                    if (gp.type == yp.type && Math.abs(sp.x - gp.x) + Math.abs(sp.y - gp.y) == 1) {
                        options.add(new int[] {y, g, s});
                    }
                }
            }
        }
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        for (int[] o : options) {
            Piece yp = d.fixed.get(o[0]);
            Piece gp = d.fixed.get(o[1]);
            List<Piece> fixed = new ArrayList<>(d.fixed);
            fixed.remove(Math.max(o[0], o[1]));
            fixed.remove(Math.min(o[0], o[1]));
            Level without = new Level("", "", d.n, d.n, d.holeX, d.holeY, d.walls, fixed,
                    Collections.<Animal>emptyList(), Collections.<Piece>emptyList(), d.turns, Collections.<int[]>emptyList(), d.doors);
            if (!d.moving && Simulator.run(without, Collections.<Piece>emptyList()).moved > 0) {
                continue;
            }
            List<Piece> placed = new ArrayList<>(d.placed);
            placed.add(yp);
            placed.add(gp);
            if (!Simulator.run(without, placed).win) {
                continue;
            }
            // both are needed: with only one of them (or neither) where it stands, the level doesn't win
            List<Piece> onlyY = new ArrayList<>(d.placed);
            onlyY.add(yp);
            List<Piece> onlyG = new ArrayList<>(d.placed);
            onlyG.add(gp);
            if (Simulator.run(without, onlyY).win || Simulator.run(without, onlyG).win || Simulator.run(without, d.placed).win) {
                continue;
            }
            // nor one of them on any side of the frozen animal, setting it off at once
            Piece sp = d.fixed.get(o[2]);
            boolean early = false;
            for (int[] e : Draft.DIRS) {
                int x = sp.x + e[0];
                int y = sp.y + e[1];
                boolean open = x >= 0 && y >= 0 && x < d.n && y < d.n && (d.free(x, y) || x == yp.x && y == yp.y || x == gp.x && y == gp.y);
                if (open) {
                    List<Piece> one = new ArrayList<>(d.placed);
                    one.add(new Piece(yp.type, x, y));
                    early |= Simulator.run(without, one).win;
                }
            }
            if (early) {
                continue;
            }
            for (int idx : new int[] {Math.max(o[0], o[1]), Math.min(o[0], o[1])}) {
                d.fixed.remove(idx);
                d.chain.remove(Integer.valueOf(idx));
                d.guards.remove(Integer.valueOf(idx));
                for (int k = 0; k < d.chain.size(); k++) {
                    if (d.chain.get(k) > idx) {
                        d.chain.set(k, d.chain.get(k) - 1);
                    }
                }
                for (int k = 0; k < d.guards.size(); k++) {
                    if (d.guards.get(k) > idx) {
                        d.guards.set(k, d.guards.get(k) - 1);
                    }
                }
            }
            d.placed.add(yp);
            d.placed.add(gp);
            return true;
        }
        return false;
    }

    /** Where the next link's search along the runner's path starts (after a traffic jam: past the turn), then 0 again. */
    static int takeFrom(Draft d) {
        int f = d.from;
        d.from = 0;
        return f;
    }

    /**
     * TRAFFIC JAM: this step's link O is your animal. Scared off at once by a board animal behind it, it runs straight
     * to a square beside the runner R's way and arrives as R heads for the same square: neither moves (rule 4). Your
     * other animal Z (the same kind as R), also scared off at once, arrives beside O later and sends it off sideways,
     * onto the way where the next link waits, and R carries on the way it was heading. Without the jam O would run
     * past before Z gets there; and O can't simply wait there, since R passing would send it back the way it came.
     */
    static boolean jamThenStep(Draft d, Step step, LevelGenerator.Rng rng) {
        int runner = d.chain.get(d.chain.size() - 1);
        Animal rt = d.fixed.get(runner).type;
        if (rt.predator() == Animal.MOUSE || step.runner.predator() != rt) {
            return false;
        }
        if (d.mine.isEmpty()) {
            d.wasMoving = d.moving;
        }
        d.moving = true;   // O and Z set off at once until they go into your hand
        SimResult r = Simulator.record(d.level(), d.placed);
        List<int[]> options = new ArrayList<>(); // {step k, ux, uy}
        for (int k = 2; k < r.frames.size(); k++) {
            SimResult.Snapshot a = r.frames.get(k).get(runner);
            SimResult.Snapshot b = r.frames.get(k - 1).get(runner);
            if (a.gone || a.x == b.x && a.y == b.y) {
                continue;
            }
            for (int[] u : Draft.DIRS) {
                if (u[0] != a.x - b.x || u[1] != a.y - b.y) {   // not from behind the runner
                    options.add(new int[] {k, u[0], u[1]});
                }
            }
        }
        java.util.Random shuffler = new java.util.Random((long) (rng.next() * Long.MAX_VALUE));
        Collections.shuffle(options, shuffler);
        int tries = 0;
        for (int[] o : options) {
            int k = o[0];
            int[] u = {o[1], o[2]};
            SimResult.Snapshot c = r.frames.get(k).get(runner);
            int jx = c.x - u[0];
            int jy = c.y - u[1];
            int qx = c.x - k * u[0];
            int qy = c.y - k * u[1];
            java.util.Set<Integer> busy = new java.util.HashSet<>();   // O's run, its starter and the jam square
            boolean clear = d.free(qx - u[0], qy - u[1]) && d.free(c.x, c.y);
            busy.add((qy - u[1]) * d.n + qx - u[0]);
            for (int m = 0; m < k && clear; m++) {
                clear = d.free(qx + m * u[0], qy + m * u[1]);
                busy.add((qy + m * u[1]) * d.n + qx + m * u[0]);
            }
            busy.add(c.y * d.n + c.x);
            if (!clear) {
                continue;
            }
            if (tries++ >= Draft.TRIES_PER_STEP) {
                break;
            }
            int before = d.fixed.size();
            d.guards.add(d.add(rt, qx - u[0], qy - u[1]));
            int oIdx = d.add(step.runner, qx, qy);
            d.chain.add(oIdx);
            d.mine.add(oIdx);
            SimResult held = Simulator.record(d.level(), d.placed);
            if (held.frames.size() <= k || held.frames.get(k - 1).get(oIdx).x != jx || held.frames.get(k - 1).get(oIdx).y != jy
                    || !held.bumps.get(k).contains(runner)) {
                d.removeLast(d.fixed.size() - before);
                continue;
            }
            // Z's ways in: it reaches a square beside the jam square on step t >= k, running straight from beside its starter
            List<int[]> zs = new ArrayList<>(); // {sx, sy, wx, wy, t}
            for (int[] e : Draft.DIRS) {
                if (e[0] * u[0] + e[1] * u[1] != 0) {
                    continue;
                }
                for (int[] w : Draft.DIRS) {
                    for (int t = k; t <= k + 4; t++) {
                        boolean ok = true;
                        for (int m = -1; m <= t && ok; m++) {
                            int x = jx + e[0] - (t - m) * w[0];
                            int y = jy + e[1] - (t - m) * w[1];
                            ok = d.free(x, y) && !busy.contains(y * d.n + x);
                        }
                        if (ok) {
                            zs.add(new int[] {jx + e[0], jy + e[1], w[0], w[1], t});
                        }
                    }
                }
            }
            Collections.shuffle(zs, shuffler);
            for (int z = 0; z < zs.size() && z < 12; z++) {
                int[] zc = zs.get(z);
                int z0x = zc[0] - zc[4] * zc[2];
                int z0y = zc[1] - zc[4] * zc[3];
                d.guards.add(d.add(rt.predator(), z0x - zc[2], z0y - zc[3]));
                d.mine.add(d.add(rt, z0x, z0y));
                SimResult w = Simulator.record(d.level(), d.placed);
                List<int[]> path = carriesOnAfterStandoff(w, runner) && Draft.guardsStill(d, w) ? Draft.path(d, oIdx) : null;
                int turn = path == null ? -1 : Draft.indexOf(path, jx, jy);
                if (turn >= 0 && turn + 2 < path.size()
                        && (path.get(turn + 1)[0] - jx) * u[0] + (path.get(turn + 1)[1] - jy) * u[1] == 0) {
                    d.from = turn + 1;   // the next link goes beside O's new way
                    d.jam = new int[] {jx, jy};
                    return true;
                }
                d.removeLast(2);
            }
            d.removeLast(d.fixed.size() - before);
        }
        return false;
    }

    /**
     * The end of a traffic jam level: your two jam animals come off the board into your hand. Each is needed (the level
     * doesn't win without it), and neither on its own wins.
     */
    static boolean jamToHand(Draft d) {
        List<Integer> mine = new ArrayList<>(d.mine);
        Collections.sort(mine, Collections.reverseOrder());
        List<Piece> pieces = new ArrayList<>();
        for (int idx : mine) {
            pieces.add(0, d.fixed.get(idx));
            d.fixed.remove(idx);
            d.chain.remove(Integer.valueOf(idx));
            d.mine.remove(Integer.valueOf(idx));
            for (List<Integer> list : java.util.Arrays.asList(d.chain, d.guards, d.mine)) {
                for (int k = 0; k < list.size(); k++) {
                    if (list.get(k) > idx) {
                        list.set(k, list.get(k) - 1);
                    }
                }
            }
        }
        d.placed.addAll(pieces);
        d.moving = d.wasMoving;
        Level level = d.level();
        if (!d.moving && !Draft.still(level) || !Simulator.run(level, d.placed).win) {
            return false;
        }
        for (Piece p : pieces) {
            List<Piece> fewer = new ArrayList<>(d.placed);
            fewer.remove(p);
            if (Simulator.run(level, fewer).win || !Draft.noShortcut(d, p.type)) {
                return false;
            }
        }
        // the usual shortcuts: O already waiting on the jam square, or Z standing beside it from the start
        if (winsMovedTo(d, level, pieces.get(0), d.jam[0], d.jam[1])) {
            return false;
        }
        for (int[] e : Draft.DIRS) {
            if (winsMovedTo(d, level, pieces.get(1), d.jam[0] + e[0], d.jam[1] + e[1])) {
                return false;
            }
        }
        return true;
    }

    /** True if the level still wins with your animal p put on (x, y) instead (false if that square is taken). */
    private static boolean winsMovedTo(Draft d, Level level, Piece p, int x, int y) {
        if (!d.free(x, y) && !(p.x == x && p.y == y)) {
            return false;
        }
        List<Piece> moved = new ArrayList<>(d.placed);
        moved.set(moved.indexOf(p), new Piece(p.type, x, y));
        return !(p.x == x && p.y == y) && Simulator.run(level, moved).win;
    }

    /** True if the animal is held up in a standoff while running, and its next move is the same way (a traffic jam). */
    private static boolean carriesOnAfterStandoff(SimResult r, int idx) {
        List<List<SimResult.Snapshot>> f = r.frames;
        for (int k = 2; k < r.bumps.size(); k++) {
            if (r.bumps.get(k).size() < 2 || !r.bumps.get(k).contains(idx)) {
                continue;
            }
            int mx = f.get(k - 1).get(idx).x - f.get(k - 2).get(idx).x;
            int my = f.get(k - 1).get(idx).y - f.get(k - 2).get(idx).y;
            if (mx == 0 && my == 0) {
                continue;
            }
            for (int j = k + 1; j < f.size(); j++) {
                SimResult.Snapshot a = f.get(j).get(idx);
                SimResult.Snapshot b = f.get(j - 1).get(idx);
                if (!a.gone && (a.x != b.x || a.y != b.y)) {
                    if (a.x - b.x == mx && a.y - b.y == my) {
                        return true;
                    }
                    break;
                }
            }
        }
        return false;
    }

    /** CATCH: takes one chain animal (not the first) off the board; you put it back where the chain needs it. */
    static boolean takeOffBoard(Draft d, LevelGenerator.Rng rng) {
        List<Integer> options = new ArrayList<>(d.chain.subList(1, d.chain.size()));
        Collections.shuffle(options, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        for (int idx : options) {
            Piece c = d.fixed.get(idx);
            if (c.type == Animal.MOUSE) {
                continue;
            }
            List<Piece> fixed = new ArrayList<>(d.fixed);
            fixed.remove(idx);
            Level without = new Level("", "", d.n, d.n, d.holeX, d.holeY, d.walls, fixed,
                    Collections.<Animal>emptyList(), Collections.<Piece>emptyList(), d.turns, Collections.<int[]>emptyList(), d.doors);
            List<Piece> placed = new ArrayList<>(d.placed);
            if (Simulator.run(without, placed).win) {
                continue; // the chain doesn't need it
            }
            if (!d.moving && Simulator.run(without, Collections.<Piece>emptyList()).moved > 0) {
                continue; // taking it away would set something off before you place anything
            }
            placed.add(c);
            if (!Simulator.run(without, placed).win) {
                continue;
            }
            d.fixed.remove(idx);
            d.chain.remove(Integer.valueOf(idx));
            for (int k = 0; k < d.chain.size(); k++) {
                if (d.chain.get(k) > idx) {
                    d.chain.set(k, d.chain.get(k) - 1);
                }
            }
            for (int k = 0; k < d.guards.size(); k++) {
                if (d.guards.get(k) > idx) {
                    d.guards.set(k, d.guards.get(k) - 1);
                }
            }
            d.placed.add(c);
            return true;
        }
        return false;
    }
}
