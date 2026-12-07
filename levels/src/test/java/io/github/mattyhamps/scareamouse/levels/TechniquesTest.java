package io.github.mattyhamps.scareamouse.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.levels.Techniques.Tag;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The technique tags (docs/HARDER_CASTLE.md step 1) match what some levels' recipes ask for. */
class TechniquesTest {
    private static List<Level> levels() throws Exception {
        return Level.listFromJson(new String(Files.readAllBytes(Paths.get("../data/levels.json")), StandardCharsets.UTF_8));
    }

    @Test
    void tagsMatchTheRecipes() throws Exception {
        List<Level> levels = levels();
        // 1017: an already-moving level where you swerve one runner and stop another
        Techniques.Tags t = Techniques.of(levels.get(1016));
        assertTrue(t.tags.containsAll(List.of(Tag.STOP, Tag.SWERVE, Tag.MOVING)), t.toString());
        // 1001: a stop and a missing link put back
        t = Techniques.of(levels.get(1000));
        assertTrue(t.tags.containsAll(List.of(Tag.STOP, Tag.CATCH)), t.toString());
        // 26: one elephant next to the lion, nothing else going on (the elephant card)
        assertEquals("[]", Techniques.of(levels.get(25)).tags.toString());
    }

    /**
     * 199 "Kitchen Clock" (Matt needed a hint, 2 December 2026): the placed elephant turns a lion down into the placed
     * bear, so the bear only runs because of another placed animal. 190 has the same recipe without that.
     */
    @Test
    void chainedPlacementsCountPlacedAnimalsSetOffByOthers() throws Exception {
        List<Level> levels = levels();
        assertEquals(1, Difficulty.chainedPlacements(levels.get(198)));
        assertEquals(0, Difficulty.chainedPlacements(levels.get(189)));
        assertEquals(0, Difficulty.chainedPlacements(levels.get(25)));   // one elephant, nothing else
    }

    /**
     * The turn tile lessons (501-510, Matt, 4 December 2026) are left out of the variety rules: their tags show nothing
     * and the same style twice in a row is fine, while the level after them keeps the rules.
     */
    @Test
    void lessonsAreLeftOutOfTheVarietyRules() throws Exception {
        List<Level> levels = levels();
        assertTrue(Recipe.forLevel(501).lesson() && Recipe.forLevel(510).lesson() && Recipe.forLevel(501).breather());
        assertFalse(Recipe.forLevel(511).lesson());
        Techniques.Tags a = Techniques.forRules(Techniques.of(levels.get(500)), 501);
        Techniques.Tags b = Techniques.forRules(Techniques.of(levels.get(500)), 502);   // the same level again
        assertTrue(a.lesson && a.tags.isEmpty());
        assertEquals(null, Techniques.breaks(b, List.of(a), 30, 501));
        assertEquals(null, Techniques.breaksPatterns(b, List.of(a), 150, true));
        Techniques.Tags c = Techniques.forRules(Techniques.of(levels.get(500)), 511);
        assertFalse(c.lesson);
    }

    /**
     * 352 "Holy Water" (Matt found it tough, 4 December 2026): the placed bear holds a dog still beside a board bear
     * until a lion chases it off. 351's freeze is already on the board when the level opens.
     */
    @Test
    void placedHoldCountsAPlacedAnimalKeepingABoardAnimalStill() throws Exception {
        List<Level> levels = levels();
        assertTrue(Difficulty.placedHold(levels.get(351)));
        assertFalse(Difficulty.placedHold(levels.get(350)));
        assertFalse(Difficulty.placedHold(levels.get(25)));
    }

    /**
     * The puzzle patterns of 30 November 2026, each on a board that shows it (copied from the levels as they were then into
     * pattern-examples.json, so rebuilding levels doesn't change these). In the order of {@code PATTERNS}.
     */
    private static final List<Tag> PATTERNS = List.of(Tag.PING_PONG, Tag.TIMING, Tag.MELTING_WALL, Tag.BODYGUARD,
            Tag.LONG_WAY, Tag.CONGA, Tag.PASSING, Tag.WRONG_END, Tag.TWINS, Tag.ESCORT, Tag.TRAFFIC_JAM);

    @Test
    void patternsAreFound() throws Exception {
        List<Level> examples = Level.listFromJson(new String(Files.readAllBytes(
                Paths.get("src/test/resources/pattern-examples.json")), StandardCharsets.UTF_8));
        assertEquals(PATTERNS.size(), examples.size());
        for (int i = 0; i < PATTERNS.size(); i++) {
            Techniques.Tags t = Techniques.of(examples.get(i));
            assertTrue(t.tags.contains(PATTERNS.get(i)), PATTERNS.get(i) + " not found: " + t);
        }
        // a plain chain shows none of them (26: one elephant next to the lion)
        Techniques.Tags plain = Techniques.of(levels().get(25));
        for (Tag p : PATTERNS) {
            assertTrue(!plain.tags.contains(p), p + " found in level 26: " + plain);
        }
    }

    /** A recipe keeps the patterns it asks for through every other change, and they make it a different kind of recipe. */
    @Test
    void recipesKeepThePatternsTheyAskFor() throws Exception {
        Recipe plain = new Recipe(io.github.mattyhamps.scareamouse.engine.Animal.ELEPHANT, 2, false, "", Recipe.Trick.FREEZE_RELEASE);
        Recipe asks = plain.withPatterns(Tag.PING_PONG).withWalls(1, 3).withHerrings(0, 1).withTip("x").withSize(10);
        assertEquals(java.util.EnumSet.of(Tag.PING_PONG), asks.patterns());
        assertTrue(!asks.key().equals(plain.withWalls(1, 3).withHerrings(0, 1).withSize(10).key()), asks.key());
        assertTrue(plain.patterns().isEmpty());
        // a level shows them or not
        List<Level> examples = Level.listFromJson(new String(Files.readAllBytes(
                Paths.get("src/test/resources/pattern-examples.json")), StandardCharsets.UTF_8));
        assertTrue(plain.withPatterns(Tag.PING_PONG).shows(examples.get(0)));
        assertTrue(!plain.withPatterns(Tag.PING_PONG).shows(levels().get(25)));
    }

    /**
     * The level maker is steered away from a board like the ones just before it, and from a pattern within 3 levels, but
     * only enough to break ties: never more than the cap, on any castle level.
     */
    @Test
    void likenessPrefersDifferentBoardsButOnlyBreaksTies() throws Exception {
        List<Level> levels = levels();
        Level level = levels.get(500);
        assertEquals(0.0, Techniques.likeness(level, List.of()));
        Level other = levels.get(25);
        double sameFurtherBack = Techniques.likeness(level, List.of(level, other));
        double sameRightBefore = Techniques.likeness(level, List.of(other, level));
        assertTrue(sameRightBefore > 0, "an identical board just before should count against it");
        assertTrue(sameRightBefore > sameFurtherBack, sameRightBefore + " vs " + sameFurtherBack);
        // the same board just before costs more when it shows a pattern (melting wall, from the examples) than when it
        // shows none (level 26)
        List<Level> examples = Level.listFromJson(new String(Files.readAllBytes(
                Paths.get("src/test/resources/pattern-examples.json")), StandardCharsets.UTF_8));
        Level melting = examples.get(2);
        assertTrue(Techniques.of(melting).tags.contains(Tag.MELTING_WALL));
        assertTrue(Techniques.of(other).tags.stream().noneMatch(Techniques.PATTERNS::contains));
        assertTrue(Techniques.likeness(melting, List.of(melting)) > Techniques.likeness(other, List.of(other)));
        // ping-pong and perfect timing are too common to count as patterns here
        assertTrue(!Techniques.PATTERNS.contains(Tag.PING_PONG) && !Techniques.PATTERNS.contains(Tag.TIMING));
        // every castle level, against the 8 before it, stays under the cap, and most count for something
        int counted = 0;
        for (int n = 101; n <= levels.size(); n++) {
            double like = Techniques.likeness(levels.get(n - 1), levels.subList(n - 1 - Techniques.LIKENESS_GAP, n - 1));
            assertTrue(like < Techniques.LIKENESS_CAP, "level " + n + ": " + like);
            counted += like > 0 ? 1 : 0;
        }
        assertTrue(counted > (levels.size() - 100) / 2, counted + " levels");
    }

    /** The pattern rules (Matt, 30 November and 1 December 2026) on small made-up rooms of example boards. */
    @Test
    void patternRulesSpotProblems() throws Exception {
        List<Level> examples = Level.listFromJson(new String(Files.readAllBytes(
                Paths.get("src/test/resources/pattern-examples.json")), StandardCharsets.UTF_8));
        Level pingPong = examples.get(0), melting = examples.get(2), plain = levels().get(25);
        // a rare pattern 2 levels after itself, and a plain level that isn't a breather
        List<Level> room = List.of(melting, pingPong, melting, plain, pingPong, pingPong);
        List<String> p = Techniques.patternProblems(room, 1, 6, n -> false);
        assertTrue(p.contains("3 repeats melting wall from 1"), p.toString());
        assertTrue(p.contains("4 shows no pattern (and isn't a breather)"), p.toString());
        // a room of 6: a rare pattern at most once; ping-pong in at most 13 in 30 (3 of these 6, and 3 of 5 below)
        assertTrue(p.contains("melting wall in 2 levels (at most 1)"), p.toString());
        assertTrue(p.stream().noneMatch(s -> s.startsWith("ping-pong in ")), p.toString());
        p = Techniques.patternProblems(List.of(pingPong, pingPong, pingPong, pingPong, pingPong), 1, 5, n -> false);
        assertTrue(p.contains("ping-pong in 5 levels (at most 3)"), p.toString());
        // a breather may be plain, and ping-pong may come back to back
        p = Techniques.patternProblems(List.of(pingPong, pingPong, plain), 1, 3, n -> n == 3);
        assertEquals(List.of(), p.stream().filter(s -> !s.contains(" levels (at most")).toList());
        // the same rules, one candidate at a time, as make --strict uses them
        Techniques.Tags m = Techniques.of(melting);
        assertEquals(null, Techniques.breaksPatterns(m, List.of(), 6, false));
        assertTrue(Techniques.breaksPatterns(m, List.of(m, Techniques.of(plain)), 30, false).contains("level(s) back"));
        assertEquals("no pattern", Techniques.breaksPatterns(Techniques.of(plain), List.of(), 6, false));
        assertEquals(null, Techniques.breaksPatterns(Techniques.of(plain), List.of(), 6, true));
    }

    /** Recipes say which levels are breathers, and keep it through other changes. */
    @Test
    void recipesMarkBreathers() {
        assertTrue(Recipe.forLevel(101).breather());
        assertTrue(!Recipe.forLevel(102).breather());
        assertTrue(Recipe.forLevel(101).withSize(10).withWalls(0, 2).breather());
    }

    /** A strict build keeps free the patterns a later level is sure to show, not only the ones it asks for. */
    @Test
    void surePatternsIncludeMovesStopsAndWrapArounds() {
        assertEquals(java.util.EnumSet.of(Tag.WRAP, Tag.ESCORT), Recipe.forLevel(104).surePatterns());
        assertEquals(java.util.EnumSet.of(Tag.TRAFFIC_JAM, Tag.TIMING), Recipe.forLevel(106).surePatterns());
        assertEquals(java.util.EnumSet.of(Tag.PARKED), Recipe.forLevel(103).surePatterns());
        assertEquals(java.util.EnumSet.of(Tag.BODYGUARD), Recipe.forLevel(101).surePatterns());
        assertTrue(Recipe.forLevel(111).surePatterns().isEmpty());
        assertEquals(java.util.EnumSet.of(Tag.LONG_WAY), Recipe.forLevel(135).surePatterns());
        assertEquals(java.util.EnumSet.of(Tag.TIMING), Recipe.forLevel(142).surePatterns());
    }

    /** Floors built with the pattern rules keep them (the limits count over a whole floor, Matt). */
    @Test
    void patternFloorsKeepThePatternRules() throws Exception {
        List<Level> levels = levels();
        StringBuilder problems = new StringBuilder();
        java.nio.file.Path html = Paths.get("../web/src/main/webapp/index.html");
        for (Techniques.Room room : Techniques.rooms(html, levels.size())) {
            Techniques.Room scope = Techniques.patternScope(html, room.start);   // the floor, or the room in the Cellars
            if (Techniques.PATTERN_FLOORS.contains(room.area) && scope.start == room.start) {
                List<String> p = Techniques.patternProblems(levels, scope.start, scope.end, n -> Recipe.forLevel(n).breather());
                if (!p.isEmpty()) {
                    problems.append(scope.name).append(": ").append(p).append("; ");
                }
            }
        }
        assertEquals("", problems.toString(), "floors that break the pattern rules");
    }

    /** Floors are runs of rooms on the same area of the map. */
    @Test
    void floorsGroupRooms() throws Exception {
        List<Techniques.Room> floors = Techniques.floors(Paths.get("../web/src/main/webapp/index.html"), Integer.MAX_VALUE);
        assertEquals(1, floors.get(0).start);
        assertEquals(100, floors.get(0).end);
        assertEquals(101, floors.get(1).start);
        assertEquals(200, floors.get(1).end);
        assertEquals("Storeroom", floors.get(1).name);
        assertEquals(201, Techniques.floorOf(Paths.get("../web/src/main/webapp/index.html"), 230).start);
        // the pattern limits count per floor from the First floor; the Cellars keep their rooms (built just before)
        assertEquals(201, Techniques.patternScope(Paths.get("../web/src/main/webapp/index.html"), 230).start);
        assertEquals(350, Techniques.patternScope(Paths.get("../web/src/main/webapp/index.html"), 230).end);
        assertEquals(171, Techniques.patternScope(Paths.get("../web/src/main/webapp/index.html"), 180).start);
    }

    /** The Build levels workflow gives each machine whole rooms, in order, covering the range once. */
    @Test
    void buildShardsKeepRoomsWhole() throws Exception {
        List<Techniques.Room> rooms = Techniques.rooms(Paths.get("../web/src/main/webapp/index.html"), Integer.MAX_VALUE);
        for (int[] ask : new int[][] {{501, 650, 20}, {501, 650, 3}, {101, 500, 20}, {120, 140, 5}, {1, 1100, 20}, {101, 200, 1}}) {
            List<int[]> shards = LevelsCli.shards(rooms, ask[0], ask[1], ask[2]);
            assertTrue(shards.size() <= ask[2], java.util.Arrays.toString(ask));
            int next = ask[0];
            for (int[] sh : shards) {
                assertEquals(next, sh[0], "shards cover the range in order");
                next = sh[1] + 1;
                for (Techniques.Room r : rooms) {
                    boolean splits = (r.start < sh[0] && sh[0] <= r.end && r.start >= ask[0])
                            || (r.start <= sh[1] && sh[1] < r.end && r.end <= ask[1]);
                    assertTrue(!splits, "shard " + sh[0] + "-" + sh[1] + " splits " + r.name);
                }
            }
            assertEquals(ask[1] + 1, next);
        }
        // a floor of 5 rooms on 20 machines: one room each
        assertEquals(5, LevelsCli.shards(rooms, 501, 650, 20).size());
    }

    @Test
    void reportCoversEveryRoom() throws Exception {
        List<Level> levels = levels();
        List<Techniques.Room> rooms = Techniques.rooms(Paths.get("../web/src/main/webapp/index.html"), levels.size());
        assertEquals(1, rooms.get(0).start);
        assertEquals(levels.size(), rooms.get(rooms.size() - 1).end);
        String report = Techniques.report(levels, rooms, 1);
        assertEquals(rooms.size() + 2, report.split("\n").length);   // a header, a divider and a row per room
    }

    @Test
    void rebuiltRoomsKeepTheRepeatLimits() throws Exception {
        List<Level> levels = levels();
        List<Techniques.Room> rooms = Techniques.rooms(Paths.get("../web/src/main/webapp/index.html"), levels.size());
        StringBuilder problems = new StringBuilder();
        for (Techniques.Room room : rooms) {
            if (Techniques.REBUILT_ROOMS.contains(room.name)) {
                List<String> p = Techniques.limitProblems(levels, room.start, room.end);
                if (!p.isEmpty()) {
                    problems.append(room.name).append(": ").append(p).append('\n');
                }
            }
        }
        assertEquals("", problems.toString(), "rooms that break the repeat limits (docs/HARDER_CASTLE_REPORT.md)");
    }

    @Test
    void limitsSpotRepeatsInTodaysLevels() throws Exception {
        // The Watchtower (1001-1025) as arranged keeps every limit, so put a copy of 1018 (a stop mixed with a catch and a
        // freeze) in 1025's place: the per-trick limits leave a mix alone (it's its own puzzle), but the style rule must
        // notice the same mix again within a few levels
        List<Level> levels = new java.util.ArrayList<>(levels());
        assertTrue(Techniques.limitProblems(levels, 1001, 1025).isEmpty(), Techniques.limitProblems(levels, 1001, 1025).toString());
        levels.set(1024, levels.get(1017));
        List<String> p = Techniques.limitProblems(levels, 1001, 1025);
        assertTrue(p.stream().anyMatch(s -> s.contains("1025 repeats the style of 1018")), p.toString());
        assertTrue(p.stream().noneMatch(s -> s.contains("repeats stop")), p.toString());
        assertEquals("4: stop, swerve, catch, lane cleared, moving start",Techniques.style(Techniques.of(levels.get(1016))));
    }
}
