package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.SimResult;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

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

    /** Lessons made by hand, with no recipe: the first trapdoor level (951, TrapdoorLevels.intro). */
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
}
