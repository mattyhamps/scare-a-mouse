package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Animals that change nothing in the answer but make it harder to find: a decoy and a red herring.
 */
final class Decoys {
    private Decoys() {
    }

    /**
     * DECOY START: an animal your first animal could set off too, with another beside its run so it looks like the
     * start of a chain. It plays no part in the solution, and starting it doesn't win.
     */
    static boolean addDecoy(Draft d, LevelGenerator.Rng rng) {
        Animal first = d.placed.isEmpty() ? null : d.placed.get(0).type;
        if (first == null || first == Animal.MOUSE) {
            return false;
        }
        Animal decoy = Draft.prey(first);
        if (decoy == Animal.MOUSE || Draft.prey(decoy) == Animal.MOUSE) {
            return false;   // only one mouse, and it can't be the decoy chain's second animal
        }
        for (int tries = 0; tries < 3 * Draft.TRIES_PER_STEP; tries++) {
            int x = (int) (rng.next() * d.n);
            int y = (int) (rng.next() * d.n);
            int[] dir = Draft.DIRS[(int) (rng.next() * 4)];
            int len = 2 + (int) (rng.next() * 3);
            int[] side = rng.next() < 0.5 ? new int[] {dir[1], -dir[0]} : new int[] {-dir[1], dir[0]};
            int ex = x + dir[0] * len + side[0];
            int ey = y + dir[1] * len + side[1];
            if (!d.free(x, y) || !d.free(x - dir[0], y - dir[1]) || !d.free(ex, ey)) {
                continue;
            }
            int a = d.add(decoy, x, y);
            int b = d.add(Draft.prey(decoy), ex, ey);
            SimResult real = Simulator.record(d.level(), d.placed);
            List<Piece> wrong = new ArrayList<>();
            wrong.add(new Piece(first, x - dir[0], y - dir[1]));
            SimResult tried = Simulator.record(d.level(), wrong);
            if ((d.moving || Draft.still(d.level())) && real.win && Draft.firstMove(real.frames, a) < 0 && Draft.firstMove(real.frames, b) < 0
                    && Draft.allChainMoved(d) && Draft.guardsStill(d, real)
                    && !tried.win && Draft.firstMove(tried.frames, a) >= 0 && Draft.firstMove(tried.frames, b) >= 0) {
                d.guards.add(a);
                d.guards.add(b);
                return true;
            }
            d.removeLast(2);
        }
        return false;
    }

    /**
     * RED HERRING: a board animal one of your animals could scare, near the action, so it looks as if it matters.
     * It plays no part in the solution (the checker allows it only on recipes that ask for it).
     */
    static boolean addHerring(Draft d, LevelGenerator.Rng rng) {
        List<Animal> kinds = new ArrayList<>();
        for (Piece p : d.placed) {
            if (Draft.prey(p.type) != Animal.MOUSE) {
                kinds.add(Draft.prey(p.type));
            }
        }
        if (kinds.isEmpty()) {
            return false;
        }
        java.util.Set<String> near = new java.util.LinkedHashSet<>();   // two steps or less from a chain animal
        for (int idx : d.chain) {
            Piece c = d.fixed.get(idx);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    if (Math.abs(dx) + Math.abs(dy) <= 2) {
                        near.add((c.x + dx) + "," + (c.y + dy));
                    }
                }
            }
        }
        List<String> squares = new ArrayList<>(near);
        Collections.shuffle(squares, new java.util.Random((long) (rng.next() * Long.MAX_VALUE)));
        int tries = 0;
        for (String sq : squares) {
            String[] xy = sq.split(",");
            int x = Integer.parseInt(xy[0]);
            int y = Integer.parseInt(xy[1]);
            if (!d.free(x, y)) {
                continue;
            }
            if (tries++ >= 3 * Draft.TRIES_PER_STEP) {
                break;
            }
            int h = d.add(rng.pick(kinds), x, y);
            SimResult real = Simulator.record(d.level(), d.placed);
            if ((d.moving || Draft.still(d.level())) && real.win && Draft.firstMove(real.frames, h) < 0 && Draft.allChainMoved(d)
                    && Draft.guardsStill(d, real)) {
                d.guards.add(h);
                return true;
            }
            d.removeLast(1);
        }
        return false;
    }
}
