package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.ArrayList;
import java.util.List;

/**
 * Makes the intended answer the only one: walls and mousetraps that close off other answers, a springer,
 * and the search for placements that would also win.
 */
final class ClosingOff {
    private ClosingOff() {
    }

    /**
     * While the level has other solutions besides the intended one, puts a wall on the square that rules
     * out the most of them (never one the intended run needs). Each such wall matters: take it away and
     * an easier solution comes back.
     */
    static Level closeOffOtherSolutions(Level level, int maxWalls) {
        for (int guard = 0; guard < 8; guard++) {
            List<List<Piece>> others = new ArrayList<>();
            if (!badPlacements(level, 12, others)) {
                return null; // too many to close off
            }
            if (others.isEmpty()) {
                return level;
            }
            if (level.walls.size() >= maxWalls) {
                return null;
            }
            java.util.Set<String> used = usedSquares(level);
            java.util.Map<String, Integer> votes = new java.util.HashMap<>();
            for (List<Piece> s : others) {
                for (Piece p : s) {
                    votes.merge(p.x + "," + p.y, 1, Integer::sum);
                }
            }
            // squares the intended run doesn't use come first; one it passes over only as a last resort (the
            // intended run must still win with the wall there, so a shortcut can be closed off even there)
            List<String> squares = new ArrayList<>(votes.keySet());
            squares.sort((a, b) -> used.contains(a) != used.contains(b) ? (used.contains(a) ? 1 : -1) : votes.get(b) - votes.get(a));
            Level next = null;
            for (String sq : squares) {
                String[] xy = sq.split(",");
                List<int[]> walls = new ArrayList<>(level.walls);
                walls.add(new int[] {Integer.parseInt(xy[0]), Integer.parseInt(xy[1])});
                Level tryLevel = new Level(level.name, level.tip, level.w, level.h, level.holeX, level.holeY, walls,
                        level.fixed, level.inventory, level.solution, level.turns, level.traps, level.trapdoors);
                if (Simulator.run(tryLevel, tryLevel.solution).win) {
                    next = tryLevel;
                    break;
                }
            }
            if (next == null) {
                return null;
            }
            level = next;
        }
        return null;
    }

    /**
     * SPRING TRAPS: puts a trap on the mouse's way and gives you one more animal, which has to go where the
     * chain scares it across the trap before the mouse gets there (any other animal springs a trap safely).
     */
    static Level addSpringer(Level level, LevelGenerator.Rng rng) {
        List<List<SimResult.Snapshot>> f = Simulator.record(level, level.solution).frames;
        List<int[]> path = new ArrayList<>();   // squares the mouse runs onto in the intended run
        for (int k = 1; k < f.size(); k++) {
            SimResult.Snapshot m = f.get(k).get(0);
            SimResult.Snapshot was = f.get(k - 1).get(0);
            if (!m.gone && (m.x != was.x || m.y != was.y) && level.isOpen(m.x, m.y) && !occupiedBySolution(level, m.x, m.y)) {
                path.add(new int[] {m.x, m.y});
            }
        }
        Draft.shuffle(path, rng);
        Animal[] kinds = {Animal.CAT, Animal.DOG, Animal.BEAR, Animal.LION, Animal.ELEPHANT};
        for (int[] sq : path.subList(0, Math.min(path.size(), 4))) {
            List<int[]> traps = new ArrayList<>(level.traps);
            traps.add(sq);
            Level trapped = level.withTraps(traps);
            int k = traps.size() - 1;
            List<int[]> spots = trapped.openSquares();
            spots.removeIf(p -> occupiedBySolution(trapped, p[0], p[1]));
            Draft.shuffle(spots, rng);
            int tries = 0;
            for (int[] q : spots) {
                if (tries++ > 40) {
                    break;
                }
                for (int t = 0; t < kinds.length; t++) {
                    Animal kind = kinds[(t + (int) (rng.next() * kinds.length)) % kinds.length];
                    List<Piece> sol = new ArrayList<>(trapped.solution);
                    Piece springer = new Piece(kind, q[0], q[1]);
                    sol.add(springer);
                    SimResult r = Simulator.record(trapped, sol);
                    if (!r.win || !springerSprung(r, k, sq, level.fixed.size() + sol.size() - 1)) {
                        continue;
                    }
                    List<Animal> hand = new ArrayList<>(trapped.inventory);
                    hand.add(kind);
                    hand.sort((x, y) -> x.id().compareTo(y.id()));
                    return new Level(level.name, level.tip, level.w, level.h, level.holeX, level.holeY, level.walls,
                            level.fixed, hand, sol, level.turns, traps, level.trapdoors);
                }
            }
        }
        return null;
    }

    /** True if trap k was sprung in the run, by the animal with this id. */
    private static boolean springerSprung(SimResult r, int k, int[] sq, int id) {
        for (int f = 1; f < r.snaps.size(); f++) {
            if (r.snaps.get(f).contains(k)) {
                SimResult.Snapshot a = r.frames.get(f).get(id);
                return a.x == sq[0] && a.y == sq[1];
            }
        }
        return false;
    }

    /**
     * STEER-AROUND TRAPS: while the level has other solutions besides the intended one, puts a trap on the
     * square that rules out the most of them, preferring squares their mice would run over (a trap there
     * catches the mouse) to squares where their animals would go (nothing can be placed on a trap). The
     * intended run must still win. {@link ChainBuilder#candidate} then keeps the level only if every trap does real work
     * ({@link TrapLab#trapsDoTheirJob}).
     */
    static Level closeOffWithTraps(Level level, int maxTraps) {
        int added = 0;
        for (int guard = 0; guard < 8; guard++) {
            List<List<Piece>> others = new ArrayList<>();
            if (!badPlacements(level, 25, others)) {
                return null;
            }
            if (others.isEmpty()) {
                return level;
            }
            if (added >= maxTraps) {
                return null;
            }
            java.util.Map<String, Integer> votes = new java.util.HashMap<>();
            for (List<Piece> s : others) {
                java.util.Set<String> path = new java.util.HashSet<>();
                List<List<SimResult.Snapshot>> f = Simulator.record(level, s).frames;
                for (int k = 1; k < f.size(); k++) {
                    SimResult.Snapshot m = f.get(k).get(0);
                    if (!m.gone) {
                        path.add(m.x + "," + m.y);
                    }
                }
                for (String sq : path) {
                    votes.merge(sq, 3, Integer::sum);
                }
                for (Piece p : s) {
                    votes.merge(p.x + "," + p.y, 1, Integer::sum);
                }
            }
            List<String> squares = new ArrayList<>(votes.keySet());
            squares.sort((a, b) -> votes.get(b) - votes.get(a));
            Level next = null;
            for (String sq : squares) {
                String[] xy = sq.split(",");
                int x = Integer.parseInt(xy[0]);
                int y = Integer.parseInt(xy[1]);
                if (!level.isOpen(x, y) || occupiedBySolution(level, x, y)) {
                    continue;
                }
                List<int[]> traps = new ArrayList<>(level.traps);
                traps.add(new int[] {x, y});
                Level tryLevel = level.withTraps(traps);
                if (Simulator.run(tryLevel, tryLevel.solution).win) {
                    next = tryLevel;
                    break;
                }
            }
            if (next == null) {
                return null;
            }
            level = next;
            added++;
        }
        return null;
    }

    /**
     * The placements the checker would object to: other solutions with your whole hand, and shortcuts (wins
     * with one animal fewer, which would make that animal unneeded). Shortcuts are what usually spoil a level
     * with many animals or with missing links put back, so closing them off is how those get built. Fills
     * {@code out}; returns false if there are too many to close off ({@code cap} other solutions, or a shortcut
     * that works on {@code cap} or more squares).
     */
    static boolean badPlacements(Level level, int cap, List<List<Piece>> out) {
        // Shortcuts first, smallest hands first: while one works, your spare animals can go anywhere, so counting
        // whole-hand solutions would only count those. Close the shortcuts off, then look at whole-hand solutions.
        List<List<Animal>> winning = new ArrayList<>();
        for (List<Animal> sub : smallerHands(level.inventory)) {
            boolean covered = false;
            for (List<Animal> w : winning) {
                covered |= contains(sub, w);
            }
            if (covered) {
                continue;
            }
            List<List<Piece>> shortcuts = LevelChecker.solutions(level, sub, cap);
            if (shortcuts.size() >= cap) {
                return false;
            }
            if (!shortcuts.isEmpty()) {
                winning.add(sub);
                out.addAll(shortcuts);
            }
        }
        if (!out.isEmpty()) {
            return true;
        }
        List<List<Piece>> all = LevelChecker.solutions(level, level.inventory, cap);
        for (List<Piece> s : all) {
            if (!sameSet(s, level.solution)) {
                out.add(s);
            }
        }
        return all.size() < cap;
    }

    /** Every smaller hand made from this one (each mix of animals once), smallest first. */
    static List<List<Animal>> smallerHands(List<Animal> hand) {
        java.util.Set<List<Animal>> seen = new java.util.LinkedHashSet<>();
        int n = hand.size();
        for (int mask = 1; mask < (1 << n) - 1; mask++) {
            List<Animal> sub = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                if ((mask & (1 << i)) != 0) {
                    sub.add(hand.get(i));
                }
            }
            sub.sort(null);
            seen.add(sub);
        }
        List<List<Animal>> out = new ArrayList<>(seen);
        out.sort((a, b) -> a.size() - b.size());
        return out;
    }

    /** True if hand {@code big} holds every animal of {@code small} (counting repeats). */
    private static boolean contains(List<Animal> big, List<Animal> small) {
        List<Animal> left = new ArrayList<>(big);
        for (Animal a : small) {
            if (!left.remove(a)) {
                return false;
            }
        }
        return true;
    }

    private static boolean occupiedBySolution(Level level, int x, int y) {
        for (Piece p : level.solution) {
            if (p.x == x && p.y == y) {
                return true;
            }
        }
        return false;
    }

    /** Squares the intended run uses: where your animals go and every square an animal passes through. */
    private static java.util.Set<String> usedSquares(Level level) {
        java.util.Set<String> used = new java.util.HashSet<>();
        for (List<SimResult.Snapshot> frame : Simulator.record(level, level.solution).frames) {
            for (SimResult.Snapshot s : frame) {
                used.add(s.x + "," + s.y);
            }
        }
        return used;
    }

    static boolean sameSet(List<Piece> a, List<Piece> b) {
        if (a.size() != b.size()) {
            return false;
        }
        java.util.Set<String> s = new java.util.HashSet<>();
        for (Piece p : a) {
            s.add(p.type + "," + p.x + "," + p.y);
        }
        for (Piece p : b) {
            if (!s.contains(p.type + "," + p.x + "," + p.y)) {
                return false;
            }
        }
        return true;
    }
}
