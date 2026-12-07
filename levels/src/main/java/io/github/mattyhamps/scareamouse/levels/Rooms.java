package io.github.mattyhamps.scareamouse.levels;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The castle's rooms and floors, read from the game script's ROOMS list ({@link #GAME_SCRIPT}), so the level
 * tools always match the game.
 */
public final class Rooms {
    private Rooms() {
    }

    /** The game script (ROOMS, AREAS and the rest), from the repo root (the command line) or from levels/ (the tests). */
    public static final Path GAME_SCRIPT = Files.exists(Paths.get("web/src/main/webapp/js/game.js"))
            ? Paths.get("web/src/main/webapp/js/game.js") : Paths.get("../web/src/main/webapp/js/game.js");

    /** A room of the castle: its name and its last level (from ROOMS in the game script). */
    public static final class Room {
        public final String name;
        public final int start;
        public final int end;
        /** The floor (the game script's area: 0 the Outside, 1 the Cellars, ...). */
        public final int area;

        Room(String name, int start, int end) {
            this(name, start, end, -1);
        }

        Room(String name, int start, int end, int area) {
            this.name = name;
            this.start = start;
            this.end = end;
            this.area = area;
        }
    }

    /** The rooms, read from the game script's ROOMS list, so the report always matches the game. */
    public static List<Room> rooms(Path gameScript, int levels) throws IOException {
        String html = new String(Files.readAllBytes(gameScript), StandardCharsets.UTF_8);
        Matcher m = Pattern.compile("\\{end:(\\d+),\\s*area:(\\d+),\\s*name:'([^']+)'").matcher(html);
        List<Room> out = new ArrayList<>();
        int start = 1;
        while (m.find()) {
            int end = Integer.parseInt(m.group(1));
            if (start > levels) {
                break;
            }
            out.add(new Room(m.group(3), start, Math.min(end, levels), Integer.parseInt(m.group(2))));
            start = end + 1;
        }
        return out;
    }

    /** The floors (each a run of rooms with the same area), named after their first room. */
    public static List<Room> floors(Path gameScript, int levels) throws IOException {
        List<Room> out = new ArrayList<>();
        for (Room r : rooms(gameScript, levels)) {
            Room last = out.isEmpty() ? null : out.get(out.size() - 1);
            if (last != null && last.area == r.area) {
                out.set(out.size() - 1, new Room(last.name, last.start, r.end, r.area));
            } else {
                out.add(new Room(r.name, r.start, r.end, r.area));
            }
        }
        return out;
    }

    /**
     * Where the pattern limits of level n count: its floor (Matt, 2 December 2026), but its room in the Cellars, which
     * were built under per-room limits just before (rebuilding them to the new rule would change no player's game).
     */
    public static Room patternScope(Path gameScript, int n) throws IOException {
        Room floor = floorOf(gameScript, n);
        if (floor != null && floor.area > 1) {
            return floor;
        }
        for (Room r : rooms(gameScript, Integer.MAX_VALUE)) {
            if (r.start <= n && n <= r.end) {
                return r;
            }
        }
        return null;
    }

    /** The floor that holds level n, or null. */
    public static Room floorOf(Path gameScript, int n) throws IOException {
        for (Room f : floors(gameScript, Integer.MAX_VALUE)) {
            if (f.start <= n && n <= f.end) {
                return f;
            }
        }
        return null;
    }
}
