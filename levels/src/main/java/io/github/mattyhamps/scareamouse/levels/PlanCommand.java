package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.util.List;

/** {@code plan}: estimates each room's difficulty from its recipes, before building. */
final class PlanCommand {
    private PlanCommand() {
    }

    /**
     * Estimates the difficulty ({@link Difficulty#score}) of each level in FROM..TO from its recipe, before it is built:
     * the average of the 10x10 levels outside FROM..TO built with the same kind of recipe, or for a recipe with a turn
     * tile, the same kind without it plus what a tile adds on average, or failing that the same hand size and walls or not. Prints each room's average (and each level's estimate with --each).
     */
    static void plan(List<Level> levels, int from, int to, boolean each) throws IOException {
        java.util.Map<String, double[]> byKey = new java.util.HashMap<>();
        java.util.Map<String, double[]> byShape = new java.util.HashMap<>();
        for (int n = OutsideRecipes.TEACHING_END + 1; n <= levels.size(); n++) {
            if ((n >= from && n <= to) || Recipe.sizeForLevel(n) != 10) {
                continue;
            }
            Recipe r = Recipe.forLevel(n);
            if (r == null) {   // made another way (the mouse-and-cats trap levels)
                continue;
            }
            double s = Difficulty.score(levels.get(n - 1));
            byKey.computeIfAbsent(r.key(), k -> new double[2]);
            byKey.get(r.key())[0] += s;
            byKey.get(r.key())[1]++;
            byShape.computeIfAbsent(shape(r), k -> new double[2]);
            byShape.get(shape(r))[0] += s;
            byShape.get(shape(r))[1]++;
        }
        // A turn tile's recipe kind may not be built yet: estimate it from the same recipe without the tile, plus what a
        // tile adds on average where both kinds are built.
        double lift = 0;
        int lifts = 0;
        for (int n = OutsideRecipes.TEACHING_END + 1; n <= levels.size(); n++) {
            Recipe r = (n >= from && n <= to) || Recipe.sizeForLevel(n) != 10 ? null : Recipe.forLevel(n);
            double[] without = r == null || r.turnTiles == 0 ? null : byKey.get(r.withTurnTiles(0).key());
            if (without != null) {
                lift += Difficulty.score(levels.get(n - 1)) - without[0] / without[1];
                lifts++;
            }
        }
        double turnLift = lifts > 0 ? lift / lifts : 0;
        if (each) {
            System.out.printf("A turn tile adds about %.1f (%d built levels)%n", turnLift, lifts);
        }
        List<Rooms.Room> rooms = Rooms.rooms(Rooms.GAME_SCRIPT, levels.size());
        double floorSum = 0;
        int floorCount = 0;
        for (Rooms.Room room : rooms) {
            double sum = 0;
            int count = 0;
            for (int n = Math.max(from, room.start); n <= Math.min(to, room.end); n++) {
                Recipe r = Recipe.forLevel(n);
                if (r == null) {
                    continue;
                }
                double[] k = byKey.get(r.key());
                double[] without = k == null && r.turnTiles > 0 ? byKey.get(r.withTurnTiles(0).key()) : null;
                double[] sh = byShape.get(shape(r));
                double est = k != null ? k[0] / k[1] : without != null ? without[0] / without[1] + turnLift
                        : sh != null ? sh[0] / sh[1] : Double.NaN;
                if (each) {
                    System.out.printf("  %d  %5.1f  %s%s%n", n, est, k != null ? "" : without != null ? "(same without the tile, plus a tile) "
                            : sh != null ? "(by hand size) " : "(no estimate) ", r.key());
                }
                if (!Double.isNaN(est)) {
                    sum += est;
                    count++;
                }
            }
            if (count > 0) {
                System.out.printf("%-16s %d-%d  about %.1f%n", room.name, Math.max(from, room.start), Math.min(to, room.end), sum / count);
                floorSum += sum;
                floorCount += count;
            }
        }
        if (floorCount > 0) {
            System.out.printf("All of %d-%d   about %.1f%n", from, to, floorSum / floorCount);
        }
    }

    private static String shape(Recipe r) {
        return r.handSize() + (r.wallsMax > 0 ? " walls" : "") + (r.turnTiles > 0 ? " turns" : "");
    }
}
