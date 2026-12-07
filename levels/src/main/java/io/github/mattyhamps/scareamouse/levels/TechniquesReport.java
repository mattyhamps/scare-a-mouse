package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.levels.Techniques.Tag;
import io.github.mattyhamps.scareamouse.levels.Techniques.Tags;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The {@code LevelsCli techniques} report: which techniques each room uses, how often, and where they repeat.
 */
public final class TechniquesReport {
    private TechniquesReport() {
    }

    /**
     * The report: for each room, how many levels use each technique, the average score and hand, and the
     * repeats (the same technique within 3 levels of itself). Markdown, so it can go in a pull request.
     */
    public static String report(List<Level> levels, List<Rooms.Room> rooms, int fromLevel) {
        List<Tags> all = new ArrayList<>();
        for (Level l : levels) {
            all.add(Techniques.of(l));
        }
        Tag[] shown = Tag.values();
        StringBuilder s = new StringBuilder();
        s.append("| Room | Levels | Avg score | Avg hand | Max hand |");
        for (Tag t : shown) {
            s.append(' ').append(t.label).append(" |");
        }
        s.append(" Repeats within 3 |\n|---|---|---|---|---|");
        for (int k = 0; k < shown.length; k++) {
            s.append("---|");
        }
        s.append("---|\n");
        for (Rooms.Room room : rooms) {
            if (room.end < fromLevel) {
                continue;
            }
            int count = room.end - room.start + 1;
            double score = 0;
            int hand = 0;
            int maxHand = 0;
            Map<Tag, Integer> c = new LinkedHashMap<>();
            for (int n = room.start; n <= room.end; n++) {
                Tags t = all.get(n - 1);
                score += t.score;
                hand += t.hand;
                maxHand = Math.max(maxHand, t.hand);
                for (Tag g : t.tags) {
                    c.merge(g, 1, Integer::sum);
                }
            }
            s.append(String.format("| %s (%d-%d) | %d | %.1f | %.1f | %d |", room.name, room.start, room.end, count,
                    score / count, (double) hand / count, maxHand));
            for (Tag g : shown) {
                int v = c.getOrDefault(g, 0);
                s.append(' ').append(v == 0 ? "" : v).append(" |");
            }
            s.append(' ').append(repeats(all, room.start, room.end)).append(" |\n");
        }
        return s.toString();
    }

    /**
     * STOP and CATCH called out per room: how many levels' recipes ask for one (the trick a player learns), and
     * how many solutions use one at all (sometimes along the way, without the recipe asking), with the levels
     * where the recipe asks for a stop.
     */
    public static String stopsAndCatches(List<Level> levels, List<Rooms.Room> rooms, int fromLevel) {
        StringBuilder s = new StringBuilder("| Room | STOP asked | STOP in play | CATCH asked | CATCH in play | Levels asking for a stop |\n|---|---|---|---|---|---|\n");
        for (Rooms.Room room : rooms) {
            if (room.end < fromLevel) {
                continue;
            }
            int stopAsked = 0;
            int stopSeen = 0;
            int catchAsked = 0;
            int catchSeen = 0;
            List<String> where = new ArrayList<>();
            for (int n = room.start; n <= room.end; n++) {
                Tags t = Techniques.of(levels.get(n - 1));
                stopSeen += t.tags.contains(Tag.STOP) ? 1 : 0;
                catchSeen += t.tags.contains(Tag.CATCH) ? 1 : 0;
                Recipe r = Recipe.forLevel(n);
                boolean stop = false;
                boolean caught = false;
                if (r != null) {
                    for (Recipe.Move m : r.moves) {
                        stop |= m == Recipe.Move.STOP;
                        caught |= m == Recipe.Move.CATCH;
                    }
                }
                if (stop) {
                    stopAsked++;
                    where.add(String.valueOf(n));
                }
                catchAsked += caught ? 1 : 0;
            }
            s.append(String.format("| %s | %d | %d | %d | %d | %s |%n", room.name, stopAsked, stopSeen, catchAsked, catchSeen,
                    String.join(", ", where)));
        }
        return s.toString();
    }

    /** The techniques that come back within 3 levels of themselves in a room (not counting walls and moving starts). */
    static String repeats(List<Tags> all, int from, int to) {
        Map<Tag, Integer> c = new LinkedHashMap<>();
        for (int n = from; n <= to; n++) {
            for (Tag g : all.get(n - 1).tags) {
                if (g == Tag.WALLS || g == Tag.MOVING || g == Tag.BLIND) {
                    continue;
                }
                for (int back = 1; back <= 3 && n - back >= from; back++) {
                    if (all.get(n - 1 - back).tags.contains(g)) {
                        c.merge(g, 1, Integer::sum);
                        break;
                    }
                }
            }
        }
        List<String> out = new ArrayList<>();
        for (Map.Entry<Tag, Integer> e : c.entrySet()) {
            out.add(e.getKey().label + " " + e.getValue());
        }
        return out.isEmpty() ? "" : String.join(", ", out);
    }

    /** One line per level (for a CSV file): level, room, hand, chain, score, then the tags. */
    public static String perLevel(List<Level> levels, List<Rooms.Room> rooms) {
        StringBuilder s = new StringBuilder("level,room,name,hand,chain,score,blind,mouse turns,tags\n");
        for (Rooms.Room room : rooms) {
            for (int n = room.start; n <= room.end; n++) {
                Level l = levels.get(n - 1);
                Tags t = Techniques.of(l);
                List<String> names = new ArrayList<>();
                for (Tag g : t.tags) {
                    names.add(g.label);
                }
                s.append(String.format("%d,%s,\"%s\",%d,%d,%.1f,%d,%d,\"%s\"%n", n, room.name, l.name.replace("\"", "'"),
                        t.hand, t.depth, t.score, t.blind, t.mouseTurns, String.join("; ", names)));
            }
        }
        return s.toString();
    }
}
