package io.github.mattyhamps.scareamouse.levels;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Every level in data/levels.json must pass its rules. This is what keeps rule changes honest.
 *
 * Checking a level's rules is slow, so a level that already passed is only checked again if it, its rules or
 * the checker's code changed (see {@link Fingerprints}; -Dlevels.full=true checks them all). CI can split the
 * levels across jobs with -Dtest.shard (see {@link Shard}); the checks across the whole game run in the first.
 */
class LevelsTest {
    static List<Level> levels;
    static final java.util.concurrent.atomic.AtomicInteger checked = new java.util.concurrent.atomic.AtomicInteger();
    static final java.util.concurrent.atomic.AtomicInteger remembered = new java.util.concurrent.atomic.AtomicInteger();

    @BeforeAll
    static void load() throws IOException {
        levels = read();
    }

    @AfterAll
    static void saveFingerprints() {
        if (checked.get() + remembered.get() > 0) {
            Fingerprints.save(levels);
            System.out.println("LevelsTest: checked the rules of " + checked.get() + " levels; " + remembered.get()
                    + " were unchanged since they last passed" + (Fingerprints.FULL ? "" : " (-Dlevels.full=true checks them all)"));
        }
    }

    /** The checks across the whole game (no repeats, names, flames, cards, room drawings...) run in the first shard. */
    @BeforeEach
    void wholeGameChecksInTheFirstShard(TestInfo info) {
        boolean perLevel = info.getTestMethod().map(m -> m.isAnnotationPresent(ParameterizedTest.class)).orElse(false);
        assumeTrue(perLevel || Shard.first(), "checked in the first shard");
    }

    static List<Level> read() throws IOException {
        Path file = Paths.get(System.getProperty("levels.file", "../data/levels.json"));
        return Level.listFromJson(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
    }

    /** Levels are added in batches of ten, or a whole room at a time (the Towers and roof's rooms have 25 levels). */
    @Test
    void levelsComeInBatchesOfTen() {
        int n = levels.size();
        boolean endsTowerRoom = n > 950 && n <= 1100 && (n - 950) % 25 == 0;
        assertTrue(n % 10 == 0 || endsTowerRoom, "level count " + n);
    }

    @ParameterizedTest(name = "tutorial level {0}")
    @MethodSource("tutorials")
    void tutorial(int n) {
        assertTrue(LevelsCli.tutorialOk(levels.get(n - 1)), "level " + n);
    }

    @ParameterizedTest(name = "level {0}")
    @MethodSource("generated")
    void passesRules(int n) {
        Level l = levels.get(n - 1);
        LevelRules rules = LevelRules.forLevel(n);
        String fingerprint = Fingerprints.of(l, rules);
        if (Fingerprints.alreadyPassed(fingerprint)) {
            remembered.incrementAndGet();
            Fingerprints.passed(fingerprint);
            return;
        }
        LevelChecker.Verdict v = LevelChecker.check(l, rules);
        assertNotNull(v, "level " + n + " \"" + l.name + "\" fails its rules");
        checked.incrementAndGet();
        Fingerprints.passed(fingerprint);
    }

    /**
     * Every room with levels is drawn: it has a layout in the game's ROOM_SCENES (its floor, road and
     * furniture), its back wall in room-art.json, and a board look in BOARDS. New rooms get their drawing
     * with their levels.
     */
    @Test
    void everyRoomWithLevelsIsDrawn() throws IOException {
        String page = read("../web/src/main/webapp/js/game.js");
        String art = read("../web/src/main/webapp/room-art.json");
        String rooms = block(page, "const ROOMS = [", "];");
        String scenes = block(page, "const ROOM_SCENES = {", "};");
        String boards = block(page, "const BOARDS = {", "};");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{end:\\s*(\\d+),\\s*area:\\d+,\\s*name:'([^']+)'").matcher(rooms);
        int start = 0, checked = 0;
        while (m.find()) {
            int end = Integer.parseInt(m.group(1));
            String name = m.group(2);
            if (start < levels.size()) {
                assertTrue(scenes.contains("'" + name + "':"), "the " + name + " has levels but no layout in ROOM_SCENES (js/game.js)");
                assertTrue(art.contains("\"" + name + "\":\"<"), "the " + name + " has levels but no back wall drawn in room-art.json");
                assertTrue(boards.contains("'" + name + "':"), "the " + name + " has levels but no board look in BOARDS (js/game.js)");
                checked++;
            }
            start = end;
        }
        assertTrue(checked > 0, "found no rooms in js/game.js");
    }

    /** No two levels are the same puzzle, counting mirror images and turned boards. */
    @Test
    void noTwoLevelsAreTheSamePuzzle() {
        StringBuilder msg = new StringBuilder();
        for (int[] p : Duplicates.pairs(levels)) {
            msg.append(" level ").append(p[0]).append(" repeats level ").append(p[1]).append(';');
        }
        assertTrue(msg.length() == 0, "Repeated puzzles:" + msg);
    }

    /**
     * A level's name must fit on one line in the header above the board on a small phone (360px wide), next to
     * the cheese count, with a crown or flame before it and the solved tick after it: 20 characters at most.
     * tools/screens/names.js measures the real header; this keeps CI from letting a longer name in.
     */
    @Test
    void levelNamesAreShortEnoughForAPhone() {
        for (int n = 1; n <= levels.size(); n++) {
            String name = levels.get(n - 1).name;
            assertTrue(name.length() <= 20, "level " + n + "'s name is too long for a phone's header (20 characters at most): " + name);
        }
    }

    /** From the Royal floor on, no two flames sit within a few levels of each other. */
    @Test
    void flamesAreSpreadOutFromTheRoyalFloor() {
        List<Integer> hard = Difficulty.hardLevels(levels);
        for (int i = 1; i < hard.size(); i++) {
            if (hard.get(i - 1) >= Difficulty.SPREAD_FROM) {
                assertTrue(hard.get(i) - hard.get(i - 1) > Difficulty.SPREAD,
                        "flames " + hard.get(i - 1) + " and " + hard.get(i) + " are too close");
            }
        }
    }

    /** Each floor has a flame on its 10 hardest levels (Matt), never on a boss. */
    @Test
    void eachFloorHasTenFlames() {
        List<Integer> hard = Difficulty.hardLevels(levels);
        int from = 1;
        for (int end : Difficulty.FLOOR_ENDS) {
            if (end > levels.size()) {
                break;
            }
            final int lo = from;
            assertEquals(Difficulty.FLAMES_PER_FLOOR, hard.stream().filter(n -> n >= lo && n <= end).count(), "flames on levels " + lo + "-" + end);
            from = end + 1;
        }
        for (int boss : Recipe.BOSSES) {
            assertFalse(hard.contains(boss), "a flame on boss " + boss);
        }
    }

    /** The "Standoff!" card shows on the first level whose recipe needs a standoff on purpose (STANDOFF_AT in js/game.js). */
    @Test
    void standoffCardIsOnTheFirstStandoffLevel() throws IOException {
        String html = new String(Files.readAllBytes(Paths.get("../web/src/main/webapp/js/game.js")), StandardCharsets.UTF_8);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("const STANDOFF_AT = (\\w+);").matcher(html);
        assertTrue(m.find(), "js/game.js has no STANDOFF_AT");
        String first = "null";
        for (int n = 1; n <= levels.size() && first.equals("null"); n++) {
            Recipe r = Recipe.forLevel(n);
            if (r != null && java.util.Arrays.asList(r.moves).contains(Recipe.Move.STANDOFF)) {
                first = String.valueOf(n - 1);   // the game counts levels from 0
            }
        }
        assertEquals(first, m.group(1), "STANDOFF_AT should be the first standoff level's index (level number - 1)");
    }

    /** A level whose recipe asks for puzzle patterns (Recipe.withPatterns) shows them in its solution. */
    @Test
    void levelsShowThePatternsTheirRecipesAskFor() {
        for (int n = 1; n <= levels.size(); n++) {
            Recipe r = Recipe.forLevel(n);
            if (r != null && !r.patterns().isEmpty()) {
                assertTrue(r.shows(levels.get(n - 1)), "level " + n + " doesn't show " + r.patterns() + ": "
                        + Techniques.of(levels.get(n - 1)));
            }
        }
    }

    /** The flame marks in the game come from data/hard-levels.json; it must match the levels (LevelsCli hard --write). */
    @Test
    void hardLevelsListIsUpToDate() throws IOException {
        String file = new String(Files.readAllBytes(Paths.get("../data/hard-levels.json")), StandardCharsets.UTF_8).trim();
        assertEquals(Difficulty.hardLevels(levels).toString().replace(" ", ""), file,
                "data/hard-levels.json is out of date: run LevelsCli hard --write");
    }

    /** The game is drawn: no emoji anywhere in the page, its stylesheet and script, the room drawings or the levels. */
    @Test
    void theGameHasNoEmoji() throws IOException {
        java.util.regex.Pattern emoji = java.util.regex.Pattern.compile("[\\p{IsExtended_Pictographic}\\x{FE0F}]");
        for (String file : new String[] {"../web/src/main/webapp/index.html", "../web/src/main/webapp/css/game.css", "../web/src/main/webapp/js/game.js",
                "../web/src/main/webapp/room-art.json", "../data/levels.json"}) {
            String[] lines = read(file).split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                java.util.regex.Matcher m = emoji.matcher(lines[i]);
                if (m.find()) assertTrue(false, file + " line " + (i + 1) + " has an emoji (" + lines[i].substring(m.start(), Math.min(lines[i].length(), m.start() + 2)) + "); draw it instead");
            }
        }
    }

    /**
     * The site loads nothing from another website: no http(s) address, and no address starting with "//", in the page,
     * its stylesheet, its script or its data files. The only one allowed is the SVG namespace (a name, never fetched).
     * The fonts are bundled (fonts/); their license texts and the font files themselves aren't read. So the app works
     * offline and no player's IP address reaches anyone else.
     */
    @Test
    void theSiteLoadsNothingFromOtherWebsites() throws IOException {
        java.util.regex.Pattern web = java.util.regex.Pattern.compile("(?i)https?://[^\\s\"'()<>%]+|(?<=[\"'(=])//[a-z0-9-]+\\.[a-z][^\\s\"'()<>%]*");
        List<Path> files;
        try (java.util.stream.Stream<Path> walk = Files.walk(Paths.get("../web/src/main/webapp"))) {
            files = walk.filter(Files::isRegularFile).filter(p -> p.toString().matches(".*\\.(html|css|js|json)$")).sorted().toList();
        }
        assertTrue(files.size() >= 3, "expected the page, its stylesheet and its script, found " + files);
        List<String> found = new java.util.ArrayList<>();
        for (Path f : files) {
            String[] lines = read(f.toString()).split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                java.util.regex.Matcher m = web.matcher(lines[i]);
                while (m.find()) {
                    if (!m.group().equalsIgnoreCase("http://www.w3.org/2000/svg")) found.add(f + " line " + (i + 1) + ": " + m.group());
                }
            }
        }
        assertTrue(found.isEmpty(), "the site would load from another website (bundle it instead): " + found);
    }

    private static String read(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }

    private static String block(String page, String from, String to) {
        int i = page.indexOf(from);
        assertTrue(i >= 0, "js/game.js has no " + from);
        return page.substring(i, page.indexOf(to, i));
    }

    /** Boards grow as you go: 7x7, then 8x8, 9x9 and 10x10 (see Recipe.sizeForLevel). */
    @ParameterizedTest(name = "level {0} board size")
    @MethodSource("all")
    void boardSizeFollowsTheLevelNumber(int n) {
        Level l = levels.get(n - 1);
        int want = Recipe.sizeForLevel(n);
        assertTrue(l.w == want && l.h == want,
                "level " + n + " is " + l.w + "x" + l.h + ", should be " + want + "x" + want);
    }

    /**
     * After the first ten levels, tips never describe the solution; they can only announce something new
     * (a new animal, or a new kind of board piece such as the Kitchens' counters).
     */
    @ParameterizedTest(name = "level {0} tip")
    @MethodSource("afterTenth")
    void tipDoesNotGiveAwayTheSolution(int n) {
        String tip = levels.get(n - 1).tip;
        assertTrue(tip == null || tip.isEmpty() || tip.startsWith("New animal:") || tip.startsWith("New:"),
                "level " + n + " tip describes the solution: \"" + tip + "\"");
    }

    static IntStream afterTenth() throws IOException {
        return IntStream.rangeClosed(11, read().size());
    }

    static IntStream all() throws IOException {
        return IntStream.rangeClosed(1, read().size());
    }

    static IntStream tutorials() {
        return IntStream.rangeClosed(1, 3);
    }

    static IntStream generated() throws IOException {
        return IntStream.rangeClosed(4, read().size()).filter(n -> Shard.mine(n));
    }
}
