package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.levels.Techniques.Tag;
import io.github.mattyhamps.scareamouse.levels.Techniques.Tags;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The variety rules that keep the castle from repeating itself: how often a technique may headline a room and how
 * close together (the repeat limits), the puzzle-pattern rules for each floor, and how alike two levels look.
 */
public final class VarietyRules {
    private VarietyRules() {
    }

    // ---- Repeat limits (Matt, 27 November 2026; docs/HARDER_CASTLE_REPORT.md "Limits on repeats") ----

    /** Tricks a player notices and remembers: each in at most about 1 level in 8, never within 3 levels of itself. */
    static final Set<Tag> HEADLINE = EnumSet.of(Tag.STOP, Tag.SWERVE, Tag.WAITING, Tag.WRAP, Tag.STANDOFF, Tag.PIN,
            Tag.CLEAR_PATH, Tag.MOUSE_TURNS, Tag.SPRING);
    /** Everyday building blocks and the most of a room's levels each may use. */
    static final Map<Tag, Double> EVERYDAY = Map.of(Tag.LANE, 0.40, Tag.CATCH, 0.40, Tag.FREEZE, 0.25);
    /**
     * Rooms from here to LOOSE_TO allow lane cleared and catch in half their levels (Matt, after playtesting the rebuilt
     * Library, 28 November 2026): on 9x9 boards every level with 3 or 4 animals to place needs lane blockers, and more
     * animals made the levels harder where the new tricks on their own didn't. The Library (201-230) keeps 40%.
     */
    static final int LOOSE_FROM = 231, LOOSE_TO = 350;
    static final double LOOSE_SHARE = 0.50;

    /** The share of a room's levels an everyday building block may use, for the room starting at level roomStart. */
    static double share(Tag g, int roomStart) {
        // No cap on lane cleared in the 10x10 castle rooms (Matt, 29 November 2026): on 10x10 almost every puzzle with
        // 3 or 4 animals to place clears a lane, so a cap would keep most of the harder puzzles out.
        if (g == Tag.LANE && roomStart > 100 && Recipe.sizeForLevel(roomStart) == 10) {
            return 1.0;
        }
        if ((g == Tag.LANE || g == Tag.CATCH) && roomStart >= LOOSE_FROM && roomStart <= LOOSE_TO) {
            return LOOSE_SHARE;
        }
        return EVERYDAY.get(g);
    }
    static final double HEADLINE_SHARE = 1 / 8.0;
    static final int HEADLINE_GAP = 3;
    /** The same puzzle style never comes back within this many levels. */
    static final int STYLE_GAP = 8;
    /** Tags that make up a puzzle's style (with the number of animals you place). */
    private static final Set<Tag> STYLE_TAGS = EnumSet.of(Tag.STOP, Tag.SWERVE, Tag.CATCH, Tag.FREEZE, Tag.WAITING,
            Tag.LANE, Tag.WRAP, Tag.STANDOFF, Tag.PIN, Tag.CLEAR_PATH, Tag.MOUSE_TURNS, Tag.SPRING, Tag.STEER,
            Tag.TRAPDOOR, Tag.TURN_TILE, Tag.MOVING);

    /**
     * Rooms rebuilt for the harder castle. Add each room's name here as it's rebuilt: {@code TechniquesTest} then
     * holds it to the repeat limits. Rooms not rebuilt yet are left alone (most of them break the limits today).
     */
    static final List<String> REBUILT_ROOMS = List.of("Storeroom", "Wine cellar", "Dungeon", "Kitchens",
            "Library", "Study", "Great hall", "Ballroom", "Gallery", "Chapel", "Secret passage", "Map room", "Armory");

    /**
     * Tricks a puzzle can mix. A puzzle with two or more of them is a mix: it's a different puzzle from each trick on
     * its own, so it neither counts toward nor is held back by the per-trick limits (Matt, 29 November 2026: puzzles
     * with 3 or 4 tricks would always hit them). The style rule still applies to mixes: the same mix never comes back
     * within STYLE_GAP levels. Lane cleared isn't counted here, since it's in almost every 10x10 puzzle.
     */
    static final Set<Tag> MIX_TRICKS = EnumSet.of(Tag.STOP, Tag.SWERVE, Tag.CATCH, Tag.FREEZE, Tag.WAITING, Tag.WRAP,
            Tag.STANDOFF, Tag.PIN, Tag.CLEAR_PATH, Tag.MOUSE_TURNS, Tag.SPRING);

    /** Whether the per-trick limits apply to this puzzle: they do unless it mixes two or more tricks. */
    static boolean single(Tags t) {
        int n = 0;
        for (Tag g : t.tags) {
            n += MIX_TRICKS.contains(g) ? 1 : 0;
        }
        return n < 2;
    }

    /** A puzzle's style: how many animals you place and which techniques it uses, for example "3: catch, stop". */
    public static String style(Tags t) {
        List<String> parts = new ArrayList<>();
        for (Tag g : t.tags) {
            if (STYLE_TAGS.contains(g)) {
                parts.add(g.label);
            }
        }
        return t.hand + ": " + String.join(", ", parts);
    }

    /** Where a room breaks the repeat limits (empty if it keeps them). Levels from..to, 1-based. */
    public static List<String> limitProblems(List<Level> levels, int from, int to) {
        List<Tags> tags = new ArrayList<>();
        for (int n = from; n <= to; n++) {
            tags.add(Techniques.forRules(Techniques.of(levels.get(n - 1)), n));
        }
        List<String> out = new ArrayList<>();
        int count = tags.size();
        Map<Tag, Integer> uses = new LinkedHashMap<>();
        for (Tags t : tags) {
            for (Tag g : t.tags) {
                if (single(t) || !MIX_TRICKS.contains(g)) {
                    uses.merge(g, 1, Integer::sum);
                }
            }
        }
        for (Tag g : HEADLINE) {
            int most = (int) Math.ceil(count * HEADLINE_SHARE);
            if (uses.getOrDefault(g, 0) > most) {
                out.add(g.label + " in " + uses.get(g) + " levels (at most " + most + ")");
            }
        }
        for (Map.Entry<Tag, Double> e : EVERYDAY.entrySet()) {
            int most = (int) Math.floor(count * share(e.getKey(), from));
            if (uses.getOrDefault(e.getKey(), 0) > most) {
                out.add(e.getKey().label + " in " + uses.get(e.getKey()) + " levels (at most " + most + ")");
            }
        }
        for (int i = 0; i < count; i++) {
            for (int back = 1; back <= Math.max(HEADLINE_GAP, STYLE_GAP) && i - back >= 0; back++) {
                Tags now = tags.get(i);
                Tags then = tags.get(i - back);
                if (back <= HEADLINE_GAP && single(now) && single(then)) {
                    for (Tag g : now.tags) {
                        if (HEADLINE.contains(g) && then.tags.contains(g)) {
                            out.add((from + i) + " repeats " + g.label + " from " + (from + i - back));
                        }
                    }
                }
                if (!now.lesson && !then.lesson && style(now).equals(style(then))) {
                    out.add((from + i) + " repeats the style of " + (from + i - back) + " (" + style(now) + ")");
                }
            }
        }
        return out;
    }

    /** The most levels of a room of this size that may use a technique (no limit for the rest). */
    static int most(Tag g, int roomSize, int roomStart) {
        return HEADLINE.contains(g) ? (int) Math.ceil(roomSize * HEADLINE_SHARE)
                : EVERYDAY.containsKey(g) ? (int) Math.floor(roomSize * share(g, roomStart)) : Integer.MAX_VALUE;
    }

    /**
     * Why a candidate would break the repeat limits, given the levels of its room built before it (in order), or null
     * if it keeps them: a headline trick from the 3 levels before, a style from the 8 before, or one more use of a
     * technique than the room may have. {@code LevelsCli make --strict} only keeps candidates that keep the limits, so
     * a room built in order passes {@link #limitProblems} (as long as its recipes leave room for every technique).
     */
    static String breaks(Tags t, List<Tags> before, int roomSize, int roomStart) {
        int n = before.size();
        for (int back = 1; back <= Math.max(HEADLINE_GAP, STYLE_GAP) && back <= n; back++) {
            Tags then = before.get(n - back);
            if (back <= HEADLINE_GAP && single(t) && single(then)) {
                for (Tag g : t.tags) {
                    if (HEADLINE.contains(g) && then.tags.contains(g)) {
                        return g.label + " was " + back + " level(s) back";
                    }
                }
            }
            if (back <= STYLE_GAP && !t.lesson && !then.lesson && style(then).equals(style(t))) {
                return "style " + style(t) + " was " + back + " level(s) back";
            }
        }
        for (Tag g : t.tags) {
            if (!single(t) && MIX_TRICKS.contains(g)) {
                continue;   // a mix doesn't use up the per-trick limits
            }
            int most = most(g, roomSize, roomStart);
            int used = 0;
            for (Tags b : before) {
                used += b.tags.contains(g) && (single(b) || !MIX_TRICKS.contains(g)) ? 1 : 0;
            }
            if (used + 1 > most) {
                return g.label + " would be in " + (used + 1) + " levels of the room (at most " + most + ")";
            }
        }
        return null;
    }

    /**
     * How much a candidate level would repeat the levels just before it, for the builder to mark it down: a lot for
     * the same style within 8 levels or a headline trick within 3, a little for each everyday block the recent
     * levels already use often. 0 if it repeats nothing.
     */
    public static double repeatPenalty(Level candidate, List<Level> before) {
        Tags t = Techniques.of(candidate);
        double penalty = 0;
        int n = before.size();
        Map<Tag, Integer> recent = new LinkedHashMap<>();
        for (int back = 1; back <= n; back++) {
            Tags then = Techniques.of(before.get(n - back));
            if (back <= STYLE_GAP && !t.lesson && !then.lesson && style(then).equals(style(t))) {
                penalty += 100;
            }
            for (Tag g : t.tags) {
                if (back <= HEADLINE_GAP && HEADLINE.contains(g) && then.tags.contains(g) && single(t) && single(then)) {
                    penalty += 50;
                }
            }
            for (Tag g : then.tags) {
                recent.merge(g, 1, Integer::sum);
            }
        }
        for (Tag g : t.tags) {
            Double share = EVERYDAY.get(g);
            if (share != null && n > 0 && recent.getOrDefault(g, 0) >= share * n) {
                penalty += 20;
            }
            if (HEADLINE.contains(g) && n > 0 && recent.getOrDefault(g, 0) >= HEADLINE_SHARE * n) {
                penalty += 20;
            }
        }
        return penalty;
    }

    // ---- Levels that feel distinct (Matt, 30 November 2026) ----

    /**
     * The puzzle patterns a player notices (see {@link Tag#MELTING_WALL}), and the older ones that count as patterns too.
     * Not ping-pong and perfect timing: they turn up in about 4 levels in 10 and make a level harder, so keeping them
     * apart pushed the level maker towards easier candidates (review of #83).
     */
    public static final Set<Tag> PATTERNS = EnumSet.of(Tag.MELTING_WALL, Tag.BODYGUARD,
            Tag.LONG_WAY, Tag.CONGA, Tag.PASSING, Tag.WRONG_END, Tag.TWINS, Tag.ESCORT, Tag.TRAFFIC_JAM, Tag.SANDWICH,
            Tag.WRAP, Tag.PARKED, Tag.DOUBLE);
    /** How many levels back a candidate is compared with ("prefer boards unlike the 8 before", Matt). */
    static final int LIKENESS_GAP = 8;
    /** A pattern doesn't come back within this many levels (Matt). */
    static final int PATTERN_GAP = 3;
    /**
     * The most {@link #likeness} can take off a candidate: enough to choose between two about as interesting, never
     * enough to beat one clearly more interesting (Interest scores run about 36 to 127, around 61 on average).
     */
    static final double LIKENESS_CAP = 10;
    /** How fast likeness grows towards the cap (a raw likeness of 30, about a typical castle level, gives about 6.3). */
    static final double LIKENESS_SCALE = 30;

    /**
     * Patterns too common to hold to the rare patterns' limits: they come with harder puzzles (about 4 levels in 10).
     * They count as showing a pattern, and get a looser limit (Matt, 1 December 2026).
     */
    public static final Set<Tag> COMMON_PATTERNS = EnumSet.of(Tag.PING_PONG, Tag.TIMING);
    /**
     * A rare pattern is in at most about 1 in 6 of a floor's levels (Matt). The limits count over a whole floor, not a
     * room (Matt, 2 December 2026): a room may lean on a pattern for a while, which adds some randomness.
     */
    static final double PATTERN_SHARE = 1 / 6.0;
    /**
     * Ping-pong and perfect timing are each in at most 13 in 30 of a floor's levels (65 of 150), and may come back to
     * back. It was 1 in 3, then 2 in 5 when 50 of 150 ran out arranging the First floor (Matt, 2 December 2026); raised
     * again on 4 December 2026 when the Third floor's pools, about half of them showing perfect timing, couldn't be
     * arranged within 60 (65 was the smallest tried that could).
     */
    static final double COMMON_PATTERN_SHARE = 13 / 30.0;
    /**
     * Floors (the game script's areas) built with the pattern rules ({@link #patternProblems}), checked by a test. Floors are
     * added as the castle is rebuilt from the Cellars; the levels built before these rules don't keep them.
     */
    static final List<Integer> PATTERN_FLOORS = List.of(1, 2, 3, 4, 5, 6, 7, 8);   // the Cellars (2 December 2026, room by room), the First and Second floors (3 December), the Third floor (4 December), the Fourth floor (5 December), the Royal floor (6 December), the Towers and Tower top (7 December)

    /** Whether a level shows a puzzle pattern (a rare one, or ping-pong or perfect timing). */
    public static boolean showsPattern(Tags t) {
        for (Tag g : t.tags) {
            if (PATTERNS.contains(g) || COMMON_PATTERNS.contains(g)) {
                return true;
            }
        }
        return false;
    }

    /** The most levels of a floor of this size that may show a pattern (no limit for other tags). */
    static int mostShowing(Tag g, int roomSize) {
        return PATTERNS.contains(g) ? (int) Math.ceil(roomSize * PATTERN_SHARE)
                : COMMON_PATTERNS.contains(g) ? (int) Math.ceil(roomSize * COMMON_PATTERN_SHARE) : Integer.MAX_VALUE;
    }

    /**
     * Where levels from..to break the pattern rules (Matt, 30 November and 1 December 2026): a rare pattern in more than
     * about 1 in 6 of the levels or within {@link #PATTERN_GAP} levels of itself, ping-pong or perfect timing in more
     * than 1 in 3, or a level that isn't a breather showing no pattern. Empty if they keep them.
     */
    public static List<String> patternProblems(List<Level> levels, int from, int to, java.util.function.IntPredicate breather) {
        List<String> out = new ArrayList<>();
        List<Tags> tags = new ArrayList<>();
        for (int n = from; n <= to; n++) {
            tags.add(Techniques.forRules(Techniques.of(levels.get(n - 1)), n));
        }
        Map<Tag, Integer> uses = new LinkedHashMap<>();
        for (int i = 0; i < tags.size(); i++) {
            Tags t = tags.get(i);
            int n = from + i;
            if (!t.lesson && !breather.test(n) && !showsPattern(t)) {
                out.add(n + " shows no pattern (and isn't a breather)");
            }
            for (Tag g : t.tags) {
                uses.merge(g, 1, Integer::sum);
                for (int back = 1; back <= PATTERN_GAP && i - back >= 0 && PATTERNS.contains(g); back++) {
                    if (tags.get(i - back).tags.contains(g)) {
                        out.add(n + " repeats " + g.label + " from " + (n - back));
                    }
                }
            }
        }
        for (Map.Entry<Tag, Integer> e : uses.entrySet()) {
            int most = mostShowing(e.getKey(), tags.size());
            if (e.getValue() > most) {
                out.add(e.getKey().label + " in " + e.getValue() + " levels (at most " + most + ")");
            }
        }
        return out;
    }

    /**
     * Why a candidate would break the pattern rules, given the levels of its room built before it (in order), or null:
     * no pattern on a level that isn't a breather, a rare pattern from the 3 levels before, or one more level with a
     * pattern than the room may have.
     */
    static String breaksPatterns(Tags t, List<Tags> before, int roomSize, boolean breather) {
        if (!breather && !showsPattern(t)) {
            return "no pattern";
        }
        int n = before.size();
        for (Tag g : t.tags) {
            if (PATTERNS.contains(g)) {
                for (int back = 1; back <= PATTERN_GAP && back <= n; back++) {
                    if (before.get(n - back).tags.contains(g)) {
                        return g.label + " was " + back + " level(s) back";
                    }
                }
            }
            int most = mostShowing(g, roomSize);
            if (most != Integer.MAX_VALUE) {
                int used = 0;
                for (Tags b : before) {
                    used += b.tags.contains(g) ? 1 : 0;
                }
                if (used + 1 > most) {
                    return g.label + " would be in " + (used + 1) + " levels of the room (at most " + most + ")";
                }
            }
        }
        return null;
    }

    /** The board's look: 0 open (no walls), 1 a few walls, 2 many (4 or more). */
    public static int wallStyle(Level l) {
        return l.walls.isEmpty() ? 0 : l.walls.size() < 4 ? 1 : 2;
    }

    private static List<io.github.mattyhamps.scareamouse.engine.Animal> sortedHand(Level l) {
        List<io.github.mattyhamps.scareamouse.engine.Animal> h = new ArrayList<>(l.inventory);
        java.util.Collections.sort(h);
        return h;
    }

    /** The share of a's board animals that stand where one of b's does (any kind), mirror images left aside. */
    private static double sameSquares(Level a, Level b) {
        if (a.fixed.isEmpty()) {
            return 0;
        }
        int same = 0;
        for (io.github.mattyhamps.scareamouse.engine.Piece p : a.fixed) {
            for (io.github.mattyhamps.scareamouse.engine.Piece q : b.fixed) {
                if (p.x == q.x && p.y == q.y) {
                    same++;
                    break;
                }
            }
        }
        return same / (double) a.fixed.size();
    }

    /**
     * How much a candidate looks like the levels just before it, so the level maker can prefer the most different one:
     * for each of the {@link #LIKENESS_GAP} levels before (nearer ones count more), a point each for the same board
     * look (open, a few walls or many), the same animals in your hand and mostly the same squares; and a pattern repeated
     * within {@link #PATTERN_GAP} levels costs more; scaled to stay under {@link #LIKENESS_CAP}, so it breaks ties.
     * Added to {@link #repeatPenalty} when choosing among candidates.
     */
    public static double likeness(Level candidate, List<Level> before) {
        double penalty = 0;
        int n = before.size();
        for (int back = 1; back <= Math.min(LIKENESS_GAP, n); back++) {
            penalty += likenessTo(candidate, before.get(n - back), back);
        }
        return LIKENESS_CAP * (1 - Math.exp(-penalty / LIKENESS_SCALE));
    }

    /** {@link #likeness} before the scaling, for one level {@code back} levels before the candidate (0 past 8 back). */
    static double likenessTo(Level candidate, Level b, int back) {
        if (back > LIKENESS_GAP) {
            return 0;
        }
        double near = (LIKENESS_GAP + 1 - back) / (double) LIKENESS_GAP;
        int same = (wallStyle(b) == wallStyle(candidate) ? 1 : 0)
                + (sortedHand(b).equals(sortedHand(candidate)) ? 1 : 0) + (sameSquares(candidate, b) >= 0.5 ? 1 : 0);
        double penalty = 4 * near * same;
        if (back <= PATTERN_GAP) {
            Tags t = Techniques.of(candidate);
            for (Tag g : Techniques.of(b).tags) {
                if (PATTERNS.contains(g) && t.tags.contains(g)) {
                    penalty += 25;
                }
            }
        }
        return penalty;
    }
}
