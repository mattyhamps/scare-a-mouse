package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tags a level's intended solution with the techniques it uses (docs/HARDER_CASTLE.md, step 1). The tags come
 * from playing the solution in the engine and watching what happens, not from the recipe, so they also work for
 * levels made by hand or by older recipes.
 */
public final class Techniques {
    /** The techniques, with the short name used in reports. */
    public enum Tag {
        STOP("stop"),               // your animal stands in a runner's way and halts it for good
        SWERVE("swerve"),           // a runner passes your animal (which it fears) and turns
        CATCH("catch"),             // your animal is scared by a runner passing its square and carries the chain on
        CLEAR_PATH("clear path"),   // your animal holds a runner up for a while, then moves out of its way
        FREEZE("freeze-release"),   // an animal starts frozen between two it fears and bolts later
        WAITING("waiting runner"),  // an animal starts scared but blocked and takes off later
        LANE("lane cleared"),       // an animal standing on the mouse's way is scared off it first
        WRAP("wrap-around"),        // the mouse runs, scares an elephant, and the chain comes back for it
        STANDOFF("standoff"),       // two animals head for the same square, so neither moves
        PIN("freeze on purpose"),   // your animal pins a board animal between two it fears, and it never moves
        TWO_STARTS("two starters"), // two of your animals each start a chain at the first step (every lane-blocker level does)
        BLIND("blind placement"),   // one of your animals goes on a square touching nothing on the board
        MOUSE_TURNS("mouse turns 2+"),   // the mouse changes direction at least twice
        SPRING("trap sprung"),      // another animal springs a mousetrap before the mouse gets there
        STEER("steer round trap"),  // a mousetrap the mouse must be kept away from
        TRAPDOOR("trapdoor"),
        TURN_TILE("turn tile"),
        WALLS("walls"),
        MOVING("moving start"),     // the board starts moving on its own when you press Go
        // Puzzle types found by playing, not yet designed on purpose (Matt, 28 November 2026: find unexplored ones).
        DOUBLE("double scare"),     // one animal sends two others running on the same step
        RESCARE("scared twice"),    // an animal (not the mouse) runs, stops, and later runs off another way
        FREEZE_RUN("frozen mid-run"), // a runner halts because it arrives between two animals it fears
        MOUSE_WAITS("mouse waits"), // the mouse is held up behind an animal, then carries on
        MEET("runners meet"),       // a runner turns away from another animal that is itself running (timing)
        PARKED("parked by a wall"), // a runner stops for good at a wall, and from there scares the next one
        FULL_CIRCLE("full circle"), // all six kinds of animal run in one solution
        // More puzzle patterns with today's rules, to make levels feel distinct (Matt, 30 November 2026). The level maker
        // doesn't aim for them yet: these tags only find them. Freeze-release (unfreeze), wrap-around (the mouse helps),
        // runners meet (perfect timing), parked by a wall and double scare are above.
        PING_PONG("ping-pong"),       // an animal runs one way, then later straight back the other way
        TIMING("perfect timing"),     // two runners arrive on the same step: frozen mid-run, runners meet, or a standoff
        MELTING_WALL("melting wall"), // a frozen animal holds a runner up, then bolts, and the runner carries on
        BODYGUARD("bodyguard"),       // one of your animals never scares anything: it only stands in the way
        LONG_WAY("long way home"),    // the mouse's first step takes it further from the hole
        CONGA("conga line"),          // two animals held up in a line set off one after the other the same way
        PASSING("passing by"),        // a drive-by: one runner sends two or more animals off just by running past
        WRONG_END("wrong end first"), // the chain starts with the moving animal furthest from the hole
        TWINS("twins"),               // two of the same animal in your hand: one scares something, the other never does
        ESCORT("escort"),             // the mouse runs side by side with another animal for three steps or more
        TRAFFIC_JAM("traffic jam"),   // two runners block each other (a standoff), then one carries on its way
        SANDWICH("sandwich");         // a board animal frozen between two of yours, which later runs

        public final String label;

        Tag(String label) {
            this.label = label;
        }
    }

    /** What one level uses. */
    public static final class Tags {
        public final Set<Tag> tags = EnumSet.noneOf(Tag.class);
        public int hand;
        public int depth;
        public int blind;
        public int mouseTurns;
        public double score;
        /** A lesson's tags ({@link Recipe#lesson()}): the variety rules leave it out, so its tags are empty. */
        public boolean lesson;

        @Override
        public String toString() {
            StringBuilder s = new StringBuilder();
            for (Tag t : tags) {
                s.append(s.length() == 0 ? "" : ", ").append(t.label);
            }
            return String.format("hand %d, chain %d, score %.1f: %s", hand, depth, score, s.length() == 0 ? "plain" : s);
        }
    }

    private Techniques() {
    }

    public static Tags of(Level level) {
        Tags t = detect(level);
        t.score = Difficulty.score(level, t);
        return t;
    }

    /** Lessons made by hand, with no recipe: the first trapdoor level (951, TrapdoorLab.intro). */
    static final java.util.Set<Integer> HAND_MADE_LESSONS = java.util.Set.of(951);

    /** Level n's tags as the variety rules see them: a lesson's show nothing ({@link Recipe#lesson()}). Changes t. */
    public static Tags forRules(Tags t, int n) {
        Recipe r = Recipe.forLevel(n);
        if (r != null && r.lesson() || HAND_MADE_LESSONS.contains(n)) {
            t.tags.clear();
            t.lesson = true;
        }
        return t;
    }

    /** The tags without the score (the score counts some of them, see {@link Difficulty#score}). */
    static Tags detect(Level level) {
        Tags t = new Tags();
        t.hand = level.inventory.size();
        t.depth = LevelChecker.depth(level, level.solution);
        Interest.Breakdown b = Interest.breakdown(level);
        if (b.freezeRelease > 0) {
            t.tags.add(Tag.FREEZE);
        }
        if (b.waitingRunner > 0) {
            t.tags.add(Tag.WAITING);
        }
        if (b.wrapAround) {
            t.tags.add(Tag.WRAP);
        }
        if (b.moving) {
            t.tags.add(Tag.MOVING);
        }
        t.blind = Difficulty.blindPlacements(level);
        if (t.blind > 0) {
            t.tags.add(Tag.BLIND);
        }
        if (!level.walls.isEmpty()) {
            t.tags.add(Tag.WALLS);
        }
        if (!level.turns.isEmpty()) {
            t.tags.add(Tag.TURN_TILE);
        }

        SimResult r = Simulator.record(level, level.solution);
        List<List<SimResult.Snapshot>> f = r.frames;
        int fixed = level.fixed.size();
        int n = f.get(0).size();
        int mouse = -1;
        for (int i = 0; i < fixed; i++) {
            if (level.fixed.get(i).type == Animal.MOUSE) {
                mouse = i;
                break;
            }
        }
        for (List<Integer> bump : r.bumps) {
            if (!bump.isEmpty()) {
                t.tags.add(Tag.STANDOFF);
            }
        }
        for (List<Integer> s : r.snaps) {
            if (!s.isEmpty()) {
                t.tags.add(Tag.SPRING);
            }
        }
        for (List<Integer> d : r.drops) {
            if (!d.isEmpty()) {
                t.tags.add(Tag.TRAPDOOR);
            }
        }
        // a trap nothing ever springs is there to keep the mouse (in a wrong solution) away
        int sprung = 0;
        for (List<Integer> s : r.snaps) {
            sprung += s.size();
        }
        if (level.traps.size() > sprung) {
            t.tags.add(Tag.STEER);
        }

        // Each animal's step direction (0,0 when it didn't move) for each step k (from frame k-1 to k).
        int steps = f.size() - 1;
        int[][] dx = new int[n][steps + 1];
        int[][] dy = new int[n][steps + 1];
        for (int k = 1; k <= steps; k++) {
            for (int i = 0; i < n; i++) {
                SimResult.Snapshot a = f.get(k).get(i);
                SimResult.Snapshot p = f.get(k - 1).get(i);
                if (!a.gone && !p.gone && Math.abs(a.x - p.x) + Math.abs(a.y - p.y) == 1) {
                    dx[i][k] = a.x - p.x;
                    dy[i][k] = a.y - p.y;
                }
            }
        }
        // The mouse's turns, and the board animals standing on squares the mouse later runs over.
        if (mouse >= 0) {
            int pdx = 0;
            int pdy = 0;
            for (int k = 1; k <= steps; k++) {
                if (dx[mouse][k] == 0 && dy[mouse][k] == 0) {
                    continue;
                }
                if ((pdx != 0 || pdy != 0) && (dx[mouse][k] != pdx || dy[mouse][k] != pdy)) {
                    t.mouseTurns++;
                }
                pdx = dx[mouse][k];
                pdy = dy[mouse][k];
                SimResult.Snapshot m = f.get(k).get(mouse);
                for (int i = 0; i < fixed; i++) {
                    SimResult.Snapshot o = f.get(0).get(i);
                    if (i != mouse && o.x == m.x && o.y == m.y) {
                        t.tags.add(Tag.LANE);
                    }
                }
            }
            if (t.mouseTurns >= 2) {
                t.tags.add(Tag.MOUSE_TURNS);
            }
        }

        // Freezing on purpose, and two chains started at once.
        int starters = 0;
        for (int p = fixed; p < n; p++) {
            SimResult.Snapshot at = f.get(0).get(p);
            boolean starts = false;
            for (int i = 0; i < fixed; i++) {
                SimResult.Snapshot o = f.get(0).get(i);
                if (o.type.predator() != at.type || Math.abs(o.x - at.x) + Math.abs(o.y - at.y) != 1) {
                    continue;
                }
                boolean ever = false;
                for (int k = 1; k <= steps; k++) {
                    ever |= dx[i][k] != 0 || dy[i][k] != 0;
                }
                starts |= steps >= 1 && (dx[i][1] != 0 || dy[i][1] != 0);
                // frozen at some moment (touched by two or more it fears, one of them yours) and never moves
                int fears = 0;
                for (List<SimResult.Snapshot> frame : f) {
                    int here = 0;
                    for (SimResult.Snapshot q : frame) {
                        here += !q.gone && q.type == o.type.predator() && Math.abs(q.x - o.x) + Math.abs(q.y - o.y) == 1 ? 1 : 0;
                    }
                    fears = Math.max(fears, here);
                }
                if (fears >= 2 && !ever) {
                    t.tags.add(Tag.PIN);
                }
            }
            starters += starts ? 1 : 0;
        }
        if (starters >= 2) {
            t.tags.add(Tag.TWO_STARTS);
        }
        // What each of your animals does.
        for (int p = fixed; p < n; p++) {
            Animal mine = f.get(0).get(p).type;
            int firstMove = -1;
            for (int k = 1; k <= steps && firstMove < 0; k++) {
                if (dx[p][k] != 0 || dy[p][k] != 0) {
                    firstMove = k;
                }
            }
            // CATCH: your animal is a link in the chain (a missing link put back): it runs, but only later, once
            // the chain reaches it (it may start frozen or blocked, too).
            if (firstMove > 1) {
                t.tags.add(Tag.CATCH);
            }
            for (int i = 0; i < n; i++) {
                if (i == p) {
                    continue;
                }
                Animal other = f.get(0).get(i).type;
                for (int k = 2; k <= steps; k++) {
                    boolean wasRunning = dx[i][k - 1] != 0 || dy[i][k - 1] != 0;
                    if (!wasRunning) {
                        continue;
                    }
                    SimResult.Snapshot me = f.get(k - 1).get(p);
                    SimResult.Snapshot it = f.get(k - 1).get(i);
                    boolean moved = dx[i][k] != 0 || dy[i][k] != 0;
                    boolean turned = moved && (dx[i][k] != dx[i][k - 1] || dy[i][k] != dy[i][k - 1]);
                    // SWERVE: a runner that fears my animal turns while beside it
                    if (turned && other.predator() == mine && Math.abs(me.x - it.x) + Math.abs(me.y - it.y) == 1
                            && !(me.x - it.x == dx[i][k - 1] && me.y - it.y == dy[i][k - 1])) {
                        t.tags.add(Tag.SWERVE);
                    }
                    // A runner halts with my animal on the next square of its way: a stop if it never moves on,
                    // otherwise my animal cleared the path later (timing).
                    if (!moved && me.x == it.x + dx[i][k - 1] && me.y == it.y + dy[i][k - 1] && other.predator() != mine) {
                        // its next move, if any: carrying on the same way means my animal got out of its way
                        boolean carriesOn = false;
                        for (int j = k + 1; j <= steps; j++) {
                            if (dx[i][j] != 0 || dy[i][j] != 0) {
                                carriesOn = dx[i][j] == dx[i][k - 1] && dy[i][j] == dy[i][k - 1];
                                break;
                            }
                        }
                        t.tags.add(carriesOn ? Tag.CLEAR_PATH : Tag.STOP);
                    }
                }
            }
        }
        newTypes(t, level, f, dx, dy, steps, mouse);
        patterns(t, level, r, dx, dy, steps, mouse, fixed);
        return t;
    }

    private static boolean touching(SimResult.Snapshot a, SimResult.Snapshot b) {
        return !a.gone && !b.gone && Math.abs(a.x - b.x) + Math.abs(a.y - b.y) == 1;
    }

    /** The puzzle types the level maker doesn't design yet (see {@link Tag#DOUBLE} and below). */
    private static void newTypes(Tags t, Level level, List<List<SimResult.Snapshot>> f, int[][] dx, int[][] dy, int steps, int mouse) {
        int n = f.get(0).size();
        java.util.EnumSet<Animal> ran = java.util.EnumSet.noneOf(Animal.class);
        for (int i = 0; i < n; i++) {
            for (int k = 1; k <= steps; k++) {
                if (dx[i][k] != 0 || dy[i][k] != 0) {
                    ran.add(f.get(0).get(i).type);
                }
            }
        }
        if (ran.size() == Animal.values().length) {
            t.tags.add(Tag.FULL_CIRCLE);
        }
        for (int k = 1; k <= steps; k++) {
            List<SimResult.Snapshot> before = f.get(k - 1);
            for (int i = 0; i < n; i++) {
                boolean moves = dx[i][k] != 0 || dy[i][k] != 0;
                boolean wasMoving = k >= 2 && (dx[i][k - 1] != 0 || dy[i][k - 1] != 0);
                SimResult.Snapshot me = before.get(i);
                if (me.gone) {
                    continue;
                }
                int fears = 0;
                for (int j = 0; j < n; j++) {
                    if (j != i && before.get(j).type == me.type.predator() && touching(before.get(j), me)) {
                        fears++;
                        // MEET: turned or started away from an animal that was itself running into place
                        boolean jRan = k >= 2 && (dx[j][k - 1] != 0 || dy[j][k - 1] != 0);
                        boolean away = moves && me.x - before.get(j).x == dx[i][k] && me.y - before.get(j).y == dy[i][k];
                        boolean changed = wasMoving && (dx[i][k] != dx[i][k - 1] || dy[i][k] != dy[i][k - 1]);
                        if (jRan && away && changed && i != mouse) {
                            t.tags.add(Tag.MEET);
                        }
                        // DOUBLE: j starts two animals on this step
                        if (moves && !wasMoving && away) {
                            for (int o = i + 1; o < n; o++) {
                                SimResult.Snapshot ot = before.get(o);
                                boolean oMoves = dx[o][k] != 0 || dy[o][k] != 0;
                                boolean oWas = k >= 2 && (dx[o][k - 1] != 0 || dy[o][k - 1] != 0);
                                if (ot.type == me.type && touching(ot, before.get(j)) && oMoves && !oWas
                                        && ot.x - before.get(j).x == dx[o][k] && ot.y - before.get(j).y == dy[o][k]) {
                                    t.tags.add(Tag.DOUBLE);
                                }
                            }
                        }
                    }
                }
                if (wasMoving && !moves && fears >= 2) {
                    t.tags.add(Tag.FREEZE_RUN);
                }
            }
        }
        for (int i = 0; i < n; i++) {
            // runs, then a rest, then runs again: another way (scared twice) or, for the mouse, the same way (waited)
            int lx = 0;
            int ly = 0;
            boolean rested = false;
            int stoppedAt = -1;
            for (int k = 1; k <= steps; k++) {
                boolean moves = dx[i][k] != 0 || dy[i][k] != 0;
                if (!moves) {
                    if (lx != 0 || ly != 0) {
                        rested = true;
                        if (stoppedAt < 0) {
                            stoppedAt = k - 1;
                        }
                    }
                    continue;
                }
                if (rested) {
                    boolean same = dx[i][k] == lx && dy[i][k] == ly;
                    if (i == mouse && same) {
                        t.tags.add(Tag.MOUSE_WAITS);
                    } else if (i != mouse && !same) {
                        t.tags.add(Tag.RESCARE);
                    }
                }
                rested = false;
                stoppedAt = -1;
                lx = dx[i][k];
                ly = dy[i][k];
            }
            // PARKED: it ran, stopped for good, and later something it touches runs off away from it
            SimResult.Snapshot at = stoppedAt > 0 ? f.get(stoppedAt).get(i) : null;
            boolean wallAhead = false;
            if (at != null) {
                for (int[] w : level.walls) {
                    wallAhead |= w[0] == at.x + lx && w[1] == at.y + ly;
                }
            }
            if (i != mouse && wallAhead) {
                for (int k = stoppedAt + 1; k <= steps; k++) {
                    for (int o = 0; o < n; o++) {
                        SimResult.Snapshot ot = f.get(k - 1).get(o);
                        boolean oMoves = dx[o][k] != 0 || dy[o][k] != 0;
                        boolean oWas = k >= 2 && (dx[o][k - 1] != 0 || dy[o][k - 1] != 0);
                        if (ot.type.predator() == at.type && touching(ot, at) && oMoves && !oWas
                                && ot.x - at.x == dx[o][k] && ot.y - at.y == dy[o][k]) {
                            t.tags.add(Tag.PARKED);
                        }
                    }
                }
            }
        }
    }

    private static boolean moving(int[][] dx, int[][] dy, int i, int k) {
        return k >= 1 && k < dx[i].length && (dx[i][k] != 0 || dy[i][k] != 0);
    }

    private static int distance(int x, int y, Level level) {
        return Math.abs(x - level.holeX) + Math.abs(y - level.holeY);
    }

    /** How many animals that animal i fears are beside it in this frame. */
    private static int fears(List<SimResult.Snapshot> frame, int i) {
        int c = 0;
        for (SimResult.Snapshot q : frame) {
            c += q.type == frame.get(i).type.predator() && touching(q, frame.get(i)) ? 1 : 0;
        }
        return c;
    }

    /** The patterns of 30 November 2026 (see {@link Tag#PING_PONG} and below). */
    private static void patterns(Tags t, Level level, SimResult r, int[][] dx, int[][] dy, int steps, int mouse, int fixed) {
        List<List<SimResult.Snapshot>> f = r.frames;
        int n = f.get(0).size();
        // PING_PONG: straight back the way it came, at once or after a rest
        for (int i = 0; i < n; i++) {
            int lx = 0;
            int ly = 0;
            for (int k = 1; k <= steps; k++) {
                if (!moving(dx, dy, i, k)) {
                    continue;
                }
                if ((lx != 0 || ly != 0) && dx[i][k] == -lx && dy[i][k] == -ly && i != mouse) {
                    t.tags.add(Tag.PING_PONG);
                }
                lx = dx[i][k];
                ly = dy[i][k];
            }
        }
        // TIMING: frozen mid-run, runners meeting, or a standoff between two runners
        if (t.tags.contains(Tag.FREEZE_RUN) || t.tags.contains(Tag.MEET)) {
            t.tags.add(Tag.TIMING);
        }
        for (int k = 1; k < r.bumps.size(); k++) {
            int running = 0;
            for (int i : r.bumps.get(k)) {
                running += moving(dx, dy, i, k - 1) ? 1 : 0;
            }
            if (running >= 2) {
                t.tags.add(Tag.TIMING);
            }
            // TRAFFIC_JAM: a standoff, after which one of the two carries on the way it was heading
            if (r.bumps.get(k).size() >= 2) {
                for (int i : r.bumps.get(k)) {
                    for (int j = k + 1; j <= steps; j++) {
                        if (moving(dx, dy, i, j)) {
                            if (moving(dx, dy, i, k - 1) && dx[i][j] == dx[i][k - 1] && dy[i][j] == dy[i][k - 1]) {
                                t.tags.add(Tag.TRAFFIC_JAM);
                            }
                            break;
                        }
                    }
                }
            }
        }
        // MELTING_WALL: runner i stops with animal w just ahead; w is frozen there; w bolts, then i carries on
        for (int i = 0; i < n; i++) {
            for (int k = 2; k <= steps; k++) {
                if (!moving(dx, dy, i, k - 1) || moving(dx, dy, i, k)) {
                    continue;
                }
                int ax = f.get(k - 1).get(i).x + dx[i][k - 1];
                int ay = f.get(k - 1).get(i).y + dy[i][k - 1];
                for (int w = 0; w < n; w++) {
                    SimResult.Snapshot ws = f.get(k - 1).get(w);
                    if (w == i || ws.gone || ws.x != ax || ws.y != ay || fears(f.get(k - 1), w) < 2) {
                        continue;
                    }
                    int bolt = -1;
                    for (int j = k + 1; j <= steps && bolt < 0; j++) {
                        bolt = moving(dx, dy, w, j) ? j : -1;
                    }
                    for (int j = Math.max(bolt, k + 1); bolt > 0 && j <= steps; j++) {
                        if (moving(dx, dy, i, j)) {
                            if (dx[i][j] == dx[i][k - 1] && dy[i][j] == dy[i][k - 1]) {
                                t.tags.add(Tag.MELTING_WALL);
                            }
                            break;
                        }
                    }
                }
            }
        }
        // BODYGUARD and TWINS: whether each of your animals ever has an animal it scares beside it
        boolean[] scares = new boolean[n];
        for (int p = fixed; p < n; p++) {
            for (int k = 0; k <= steps && !scares[p]; k++) {
                for (int j = 0; j < n; j++) {
                    SimResult.Snapshot q = f.get(k).get(j);
                    scares[p] |= j != p && q.type.predator() == f.get(k).get(p).type && touching(q, f.get(k).get(p));
                }
            }
            if (!scares[p]) {
                t.tags.add(Tag.BODYGUARD);
            }
        }
        for (int p = fixed; p < n; p++) {
            for (int q = p + 1; q < n; q++) {
                if (f.get(0).get(p).type == f.get(0).get(q).type && scares[p] != scares[q]) {
                    t.tags.add(Tag.TWINS);
                }
            }
        }
        if (mouse >= 0) {
            // LONG_WAY: the mouse's first step takes it further from the hole
            for (int k = 1; k <= steps; k++) {
                if (moving(dx, dy, mouse, k)) {
                    SimResult.Snapshot m = f.get(k - 1).get(mouse);
                    if (distance(m.x + dx[mouse][k], m.y + dy[mouse][k], level) > distance(m.x, m.y, level)) {
                        t.tags.add(Tag.LONG_WAY);
                    }
                    break;
                }
            }
            // ESCORT: the mouse and another animal side by side, running the same way, three steps in a row
            for (int o = 0; o < n; o++) {
                int run = 0;
                for (int k = 1; k <= steps && o != mouse; k++) {
                    boolean together = moving(dx, dy, mouse, k) && dx[o][k] == dx[mouse][k] && dy[o][k] == dy[mouse][k]
                            && touching(f.get(k).get(o), f.get(k).get(mouse));
                    run = together ? run + 1 : 0;
                    if (run >= 3) {
                        t.tags.add(Tag.ESCORT);
                    }
                }
            }
        }
        // CONGA: a still animal and the one behind it in line set off the same way, the back one on the same or next step
        for (int k = 2; k <= steps; k++) {
            for (int a = 0; a < n; a++) {
                if (!moving(dx, dy, a, k) || moving(dx, dy, a, k - 1)) {
                    continue;
                }
                SimResult.Snapshot as = f.get(k - 1).get(a);
                for (int b = 0; b < n; b++) {
                    SimResult.Snapshot bs = f.get(k - 1).get(b);
                    if (b == a || bs.gone || bs.x + dx[a][k] != as.x || bs.y + dy[a][k] != as.y || moving(dx, dy, b, k - 1)) {
                        continue;
                    }
                    for (int j = k; j <= Math.min(k + 1, steps); j++) {
                        if (moving(dx, dy, b, j) && dx[b][j] == dx[a][k] && dy[b][j] == dy[a][k]) {
                            t.tags.add(Tag.CONGA);
                        }
                    }
                }
            }
        }
        // PASSING (a drive-by): one runner, in one straight run, sends two or more board animals off just by running past
        // them (beside them, not at them, and keeping going). Sending one off that way is how most levels work.
        for (int i = 0; i < n; i++) {
            int sent = 0;
            for (int k = 1; k < steps; k++) {
                boolean sameRun = k >= 2 && moving(dx, dy, i, k - 1) && dx[i][k - 1] == dx[i][k] && dy[i][k - 1] == dy[i][k];
                if (!moving(dx, dy, i, k) || !sameRun) {
                    sent = 0;
                }
                if (!moving(dx, dy, i, k) || !moving(dx, dy, i, k + 1) || dx[i][k + 1] != dx[i][k] || dy[i][k + 1] != dy[i][k]) {
                    continue;
                }
                SimResult.Snapshot a = f.get(k).get(i);
                for (int j = 0; j < fixed; j++) {
                    SimResult.Snapshot b = f.get(k).get(j);
                    if (j != i && a.type == b.type.predator() && touching(a, b) && !moving(dx, dy, j, k) && moving(dx, dy, j, k + 1)
                            && dx[i][k] * (b.x - a.x) + dy[i][k] * (b.y - a.y) == 0) {
                        sent++;
                    }
                }
                if (sent >= 2) {
                    t.tags.add(Tag.PASSING);
                }
            }
        }
        // WRONG_END: the first animal to move is the furthest from the hole of all that move, and at least twice as far
        // as the mouse starts
        int first = -1;
        for (int k = 1; k <= steps && first < 0; k++) {
            for (int i = 0; i < n && first < 0; i++) {
                first = moving(dx, dy, i, k) ? i : -1;
            }
        }
        if (first >= 0 && first != mouse && mouse >= 0) {
            int far = distance(f.get(0).get(first).x, f.get(0).get(first).y, level);
            boolean furthest = true;
            for (int i = 0; i < n; i++) {
                boolean moves = false;
                for (int k = 1; k <= steps; k++) {
                    moves |= moving(dx, dy, i, k);
                }
                furthest &= !moves || distance(f.get(0).get(i).x, f.get(0).get(i).y, level) <= far;
            }
            if (furthest && far >= 2 * distance(f.get(0).get(mouse).x, f.get(0).get(mouse).y, level)) {
                t.tags.add(Tag.WRONG_END);
            }
        }
        // SANDWICH: a board animal frozen between two or more of yours, which later runs
        for (int j = 0; j < fixed; j++) {
            for (int k = 0; k < steps; k++) {
                int mine = 0;
                for (int p = fixed; p < n; p++) {
                    mine += f.get(k).get(p).type == f.get(k).get(j).type.predator() && touching(f.get(k).get(p), f.get(k).get(j)) ? 1 : 0;
                }
                boolean later = false;
                for (int m = k + 1; m <= steps; m++) {
                    later |= moving(dx, dy, j, m);
                }
                if (mine >= 2 && !moving(dx, dy, j, k + 1) && later) {
                    t.tags.add(Tag.SANDWICH);
                }
            }
        }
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

    /**
     * The report: for each room, how many levels use each technique, the average score and hand, and the
     * repeats (the same technique within 3 levels of itself). Markdown, so it can go in a pull request.
     */
    public static String report(List<Level> levels, List<Room> rooms, int fromLevel) {
        List<Tags> all = new ArrayList<>();
        for (Level l : levels) {
            all.add(of(l));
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
        for (Room room : rooms) {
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
    public static String stopsAndCatches(List<Level> levels, List<Room> rooms, int fromLevel) {
        StringBuilder s = new StringBuilder("| Room | STOP asked | STOP in play | CATCH asked | CATCH in play | Levels asking for a stop |\n|---|---|---|---|---|---|\n");
        for (Room room : rooms) {
            if (room.end < fromLevel) {
                continue;
            }
            int stopAsked = 0;
            int stopSeen = 0;
            int catchAsked = 0;
            int catchSeen = 0;
            List<String> where = new ArrayList<>();
            for (int n = room.start; n <= room.end; n++) {
                Tags t = of(levels.get(n - 1));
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
    public static String perLevel(List<Level> levels, List<Room> rooms) {
        StringBuilder s = new StringBuilder("level,room,name,hand,chain,score,blind,mouse turns,tags\n");
        for (Room room : rooms) {
            for (int n = room.start; n <= room.end; n++) {
                Level l = levels.get(n - 1);
                Tags t = of(l);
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
            tags.add(forRules(of(levels.get(n - 1)), n));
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
        Tags t = of(candidate);
        double penalty = 0;
        int n = before.size();
        Map<Tag, Integer> recent = new LinkedHashMap<>();
        for (int back = 1; back <= n; back++) {
            Tags then = of(before.get(n - back));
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
            tags.add(forRules(of(levels.get(n - 1)), n));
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
            Tags t = of(candidate);
            for (Tag g : of(b).tags) {
                if (PATTERNS.contains(g) && t.tags.contains(g)) {
                    penalty += 25;
                }
            }
        }
        return penalty;
    }
}
