package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solution;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.search.restart.LubyCutoff;
import org.chocosolver.solver.search.restart.Restarter;
import org.chocosolver.solver.search.strategy.Search;
import org.chocosolver.solver.variables.BoolVar;
import org.chocosolver.solver.variables.IntVar;

/**
 * Arranging with a solver (Matt, 2 December 2026). Picking one level per slot so every rule holds is a puzzle like a
 * timetable, not a sort: about 6 levels for each of 150 slots. The search that tried slots in order spent hours on the
 * First floor and gave up, because a floor-wide limit (ping-pong in at most 1 level in 3, say) only bites long after
 * the picks that use it up. The Choco solver looks at the whole floor at once, and when no order exists it says so,
 * and why. (Choco, not Google's OR-Tools: OR-Tools needs a native library and has none for Windows on ARM.)
 *
 * <p>The rules come from {@link Techniques} itself, not a copy of them:
 * <ul>
 *   <li>Rules between two levels (a style within 8 levels, a headline trick within 3, a rare pattern within 3): every
 *   two levels that could stand within 8 of each other are checked with {@link Techniques#breaks} and
 *   {@link Techniques#breaksPatterns}, with no other level picked, and a pair that breaks one can't both be picked.</li>
 *   <li>Limits on how many levels of a room or floor show something: one count each, with the levels outside the range
 *   (which stay) already counted.</li>
 *   <li>No two levels the same puzzle ({@link Duplicates#key}).</li>
 *   <li>Every level that isn't a breather shows a pattern.</li>
 * </ul>
 * Of the orders that keep them, it picks the most interesting levels ({@link Interest}), less a little for boards like
 * the 8 before ({@link Techniques#likeness}, counted for each two levels). The chosen floor is then checked once more
 * with the whole-room and whole-floor checks the tests use.
 */
final class Arranger {
    private Arranger() {
    }

    /** One slot's candidate level (from its pool). */
    static final class Choice {
        final Level level;
        final Techniques.Tags tags;
        final long seed;
        final int tries;

        Choice(Level level, long seed, int tries) {
            this.level = level;
            this.tags = Techniques.of(level);
            this.seed = seed;
            this.tries = tries;
        }
    }

    /** What the solver chose (an index into each slot's choices), or why there's no order that keeps the rules. */
    static final class Result {
        final int[] picked;
        final String problem;

        Result(int[] picked, String problem) {
            this.picked = picked;
            this.problem = problem;
        }
    }

    /** The levels a rule between two levels can reach: a style 8 back is the farthest. */
    static final int REACH = Math.max(VarietyRules.STYLE_GAP, Math.max(VarietyRules.HEADLINE_GAP, VarietyRules.PATTERN_GAP));
    /** Objective points per Interest point (the solver needs whole numbers). */
    private static final int SCALE = 100;

    /**
     * Picks one choice per slot (slot i is level from + i) so the rules hold, given the levels around the range
     * ({@code levels}: the range's own entries are ignored). Gives up after {@code seconds} without any order.
     */
    static Result solve(List<Level> levels, int from, List<List<Choice>> slots, double seconds) throws IOException {
        int to = from + slots.size() - 1;
        List<Techniques.Tags> fixed = new ArrayList<>();
        for (int k = 1; k <= levels.size(); k++) {
            fixed.add(Techniques.forRules(Techniques.of(levels.get(k - 1)), k));
        }

        // Rules on one level: the levels outside the range stay, so a choice that breaks a rule with one of them (or
        // on its own, like showing no pattern) is out.
        Map<String, Integer> outsideKeys = new HashMap<>();
        for (int k = 1; k <= levels.size(); k++) {
            if (k < from || k > to) {
                outsideKeys.putIfAbsent(Duplicates.key(levels.get(k - 1)), k);
            }
        }
        List<List<Integer>> open = new ArrayList<>();   // per slot, the choices still allowed
        for (int i = 0; i < slots.size(); i++) {
            int n = from + i;
            List<Integer> ok = new ArrayList<>();
            String why = null;
            for (int c = 0; c < slots.get(i).size(); c++) {
                Choice ch = slots.get(i).get(c);
                String no = outsideKeys.containsKey(Duplicates.key(ch.level))
                        ? "the same puzzle as level " + outsideKeys.get(Duplicates.key(ch.level)) : null;
                if (no == null) {
                    no = clash(fixed, from, to, -1, null, n, ch.tags);
                }
                for (int k = Math.max(1, n - REACH); no == null && k <= Math.min(levels.size(), n + REACH); k++) {
                    if (k < from) {
                        no = clash(fixed, from, to, k, fixed.get(k - 1), n, ch.tags);
                    } else if (k > to) {
                        no = clash(fixed, from, to, n, ch.tags, k, fixed.get(k - 1));
                        no = no == null ? null : "level " + k + " after it: " + no;
                    }
                }
                if (no == null) {
                    ok.add(c);
                } else {
                    why = no;
                }
            }
            if (ok.isEmpty()) {
                return new Result(null, "level " + n + " has no level that keeps the rules: " + why);
            }
            open.add(ok);
        }

        // Rules between two levels of the range: pairs that can't both be picked. Then drop any choice that clashes
        // with every choice of some slot near it, over and over: it gives a plain answer ("level 260 can't be filled:
        // ...") for the usual reason there's no order, before the solver starts.
        Map<Long, String> clashes = new HashMap<>();
        for (int i = 0; i < slots.size(); i++) {
            for (int j = i + 1; j < slots.size() && j <= i + REACH; j++) {
                for (int a : open.get(i)) {
                    for (int b : open.get(j)) {
                        Choice ca = slots.get(i).get(a);
                        Choice cb = slots.get(j).get(b);
                        String no = Duplicates.key(ca.level).equals(Duplicates.key(cb.level))
                                ? "the same puzzle" : clash(fixed, from, to, from + i, ca.tags, from + j, cb.tags);
                        if (no != null) {
                            clashes.put(pair(i, a, j, b), no);
                        }
                    }
                }
            }
        }
        // Two levels farther apart can still be the same puzzle.
        Map<String, List<int[]>> byKey = new HashMap<>();
        for (int i = 0; i < slots.size(); i++) {
            for (int c : open.get(i)) {
                byKey.computeIfAbsent(Duplicates.key(slots.get(i).get(c).level), k -> new ArrayList<>()).add(new int[] {i, c});
            }
        }
        for (List<int[]> same : byKey.values()) {
            for (int p = 0; p < same.size(); p++) {
                for (int q = p + 1; q < same.size(); q++) {
                    if (same.get(p)[0] != same.get(q)[0]) {
                        clashes.put(pair(same.get(p)[0], same.get(p)[1], same.get(q)[0], same.get(q)[1]), "the same puzzle");
                    }
                }
            }
        }
        String squeezed = prune(slots, open, clashes, from);
        if (squeezed != null) {
            return new Result(null, squeezed);
        }

        Built m = model(fixed, from, to, slots, open, clashes, Set.of(), true, 0, slots.size() - 1);
        Solver solver = m.model.getSolver();
        solver.limitTime((long) (seconds * 1000));
        Solution best = new Solution(m.model);
        boolean found = false;
        while (solver.solve()) {   // each solution found scores better than the last
            best.record();
            found = true;
        }
        if (found) {
            int[] picked = new int[slots.size()];
            for (int i = 0; i < slots.size(); i++) {
                for (int c : open.get(i)) {
                    if (best.getIntVal(m.x[i][c]) == 1) {
                        picked[i] = c;
                    }
                }
            }
            return new Result(picked, null);
        }
        if (solver.isStopCriterionMet()) {
            return new Result(null, "the solver found no order in " + (long) seconds + " seconds: give it longer with"
                    + " --seconds");
        }
        return new Result(null, "no arrangement keeps every rule: " + explain(fixed, from, to, slots, open, clashes, m));
    }

    /**
     * Why the levels can't be arranged. The rules between two levels can rule out every order on their own, through
     * three or more slots that the check before the solver (two slots at a time) doesn't see: then it names the
     * shortest stretch of levels that can't be arranged. Otherwise it's the limits on how often something shows, and
     * it finds a smallest set of them that can't all hold together (leaving out each limit in turn, and keeping it out
     * while the levels still can't be arranged).
     */
    private static String explain(List<Techniques.Tags> fixed, int from, int to, List<List<Choice>> slots,
                                  List<List<Integer>> open, Map<Long, String> clashes, Built all) throws IOException {
        Set<String> noLimits = new java.util.HashSet<>(all.limits);
        int last = slots.size() - 1;
        if (!arrangeable(fixed, from, to, slots, open, clashes, noLimits, 0, last)) {
            int end = 0;
            while (end < last && arrangeable(fixed, from, to, slots, open, clashes, noLimits, 0, end)) {
                end++;
            }
            int start = end;
            while (start > 0 && arrangeable(fixed, from, to, slots, open, clashes, noLimits, start, end)) {
                start--;
            }
            return "levels " + (from + start) + "-" + (from + end) + " can't be arranged together, even before the"
                    + " limits on how often something shows: change a recipe there (their levels keep clashing on the"
                    + " style, headline or pattern gaps)";
        }
        Set<String> out = new java.util.HashSet<>();
        for (String limit : all.limits) {
            out.add(limit);
            if (arrangeable(fixed, from, to, slots, open, clashes, out, 0, last)) {
                out.remove(limit);   // needed for the clash
            }
        }
        List<String> needed = new ArrayList<>(all.limits);
        needed.removeAll(out);
        return "these limits can't all hold together: " + needed;
    }

    /**
     * Whether slots first..last can be filled keeping every rule but the limits left out (a solver that runs out of
     * time counts as yes).
     */
    private static boolean arrangeable(List<Techniques.Tags> fixed, int from, int to, List<List<Choice>> slots,
                                       List<List<Integer>> open, Map<Long, String> clashes, Set<String> leaveOut,
                                       int first, int last) throws IOException {
        Solver s = model(fixed, from, to, slots, open, clashes, leaveOut, false, first, last).model.getSolver();
        s.limitTime(30_000);
        return s.solve() || s.isStopCriterionMet();
    }

    /**
     * How the solver looks for an order (3 December 2026). Choco's own search tries the yes/no of one choice at a time
     * and found no First floor order in 2 minutes; trying a slot at a time, the slots whose rules failed most often
     * first ({@code domOverWDeg}), going back to the last slot that failed ({@code lastConflict}) and starting over now
     * and then (Luby restarts, keeping what it learned about which slots are hard) finds one in about 2 seconds.
     */
    private static void search(Built m, IntVar[] picks) {
        Solver solver = m.model.getSolver();
        solver.setSearch(Search.lastConflict(Search.domOverWDegSearch(picks)));
        solver.makeCompleteStrategy(true);   // the score's variables follow from the picks, but leave none unset
        solver.addRestarter(new Restarter(new LubyCutoff(200), c -> solver.getFailCount() >= c, Integer.MAX_VALUE, true));
    }

    private static final class Built {
        final Model model = new Model("arrange");
        /** x[i][c]: slot i takes choice c (null for a choice already ruled out, or a slot outside first..last). */
        BoolVar[][] x;
        /** The names of the limits that could be broken (for explain). */
        final List<String> limits = new ArrayList<>();
    }

    /**
     * The model: one level per slot, the clashing pairs, the limits (but those in {@code leaveOut}) and the score.
     * Only slots first..last must be filled (explain uses a stretch of them; the limits are left out then).
     */
    private static Built model(List<Techniques.Tags> fixed, int from, int to, List<List<Choice>> slots,
                               List<List<Integer>> open, Map<Long, String> clashes, Set<String> leaveOut, boolean score,
                               int first, int last) throws IOException {
        Built m = new Built();
        Model model = m.model;
        m.x = new BoolVar[slots.size()][];
        IntVar[] picks = new IntVar[last - first + 1];   // which choice each slot takes, for the search
        for (int i = 0; i < slots.size(); i++) {
            m.x[i] = new BoolVar[slots.get(i).size()];
            if (i < first || i > last) {
                continue;   // explain leaves these out (and the limits with them)
            }
            IntVar pick = model.intVar("pick" + (from + i), open.get(i).stream().mapToInt(Integer::intValue).toArray());
            picks[i - first] = pick;
            for (int c : open.get(i)) {
                m.x[i][c] = model.arithm(pick, "=", c).reify();
            }
        }
        search(m, picks);
        for (long key : clashes.keySet()) {
            int[] p = unpair(key);
            BoolVar a = m.x[p[0]][p[1]];
            BoolVar b = m.x[p[2]][p[3]];
            if (a != null && b != null) {
                model.addClausesBoolOrArrayEqualTrue(new BoolVar[] {a.not(), b.not()});   // not both
            }
        }

        // Limits on how many levels of a room (repeat limits) or a floor (pattern limits) show something.
        Set<String> done = new java.util.HashSet<>();
        for (int n = from; n <= to; n++) {
            Rooms.Room room = Pool.roomOf(n);
            if (done.add("room " + room.start)) {
                int size = room.end - room.start + 1;
                for (Techniques.Tag g : Techniques.Tag.values()) {
                    int most = VarietyRules.most(g, size, room.start);
                    if (most != Integer.MAX_VALUE) {
                        limit(m, fixed, from, to, slots, open, room, g, most, true, leaveOut,
                                g.label + " in at most " + most + " levels of the " + room.name);
                    }
                }
            }
            Rooms.Room scope = Pool.scopeOf(n);
            if (done.add("scope " + scope.start)) {
                int size = scope.end - scope.start + 1;
                for (Techniques.Tag g : Techniques.Tag.values()) {
                    int most = VarietyRules.mostShowing(g, size);
                    if (most != Integer.MAX_VALUE) {
                        limit(m, fixed, from, to, slots, open, scope, g, most, false, leaveOut,
                                g.label + " in at most " + most + " levels of " + scope.start + "-" + scope.end);
                    }
                }
            }
        }

        if (!score) {
            return m;   // only whether some order exists
        }
        // Most interesting first, less a little for each two nearby levels that look alike (likeness, scaled the way
        // VarietyRules.likeness scales its first points; patterns repeated within 3 levels are already ruled out).
        List<BoolVar> vars = new ArrayList<>();
        List<Integer> coeffs = new ArrayList<>();
        int lo = 0;
        int hi = 0;
        for (int i = 0; i < slots.size(); i++) {
            int best = Integer.MIN_VALUE;
            int worst = Integer.MAX_VALUE;
            for (int c : open.get(i)) {
                int v = (int) Math.round(SCALE * Interest.score(slots.get(i).get(c).level));
                vars.add(m.x[i][c]);
                coeffs.add(v);
                best = Math.max(best, v);
                worst = Math.min(worst, v);
            }
            hi += best;
            lo += worst;   // an Interest score can be below 0
        }
        double slope = VarietyRules.LIKENESS_CAP / VarietyRules.LIKENESS_SCALE;
        for (int i = 0; i < slots.size(); i++) {
            for (int j = i + 1; j < slots.size() && j - i <= VarietyRules.LIKENESS_GAP; j++) {
                for (int a : open.get(i)) {
                    for (int b : open.get(j)) {
                        int cost = (int) Math.round(SCALE * slope
                                * VarietyRules.likenessTo(slots.get(j).get(b).level, slots.get(i).get(a).level, j - i));
                        if (cost > 0 && !clashes.containsKey(pair(i, a, j, b))) {
                            BoolVar both = model.boolVar();
                            model.addClausesBoolAndArrayEqVar(new BoolVar[] {m.x[i][a], m.x[j][b]}, both);
                            vars.add(both);
                            coeffs.add(-cost);
                            lo -= cost;
                        }
                    }
                }
            }
        }
        IntVar total = model.intVar("score", lo, hi);
        model.scalar(vars.toArray(new BoolVar[0]), coeffs.stream().mapToInt(Integer::intValue).toArray(), "=", total).post();
        model.setObjective(Model.MAXIMIZE, total);
        return m;
    }

    /** At most {@code most} levels of {@code area} show g, counting the levels outside the range that stay. */
    private static void limit(Built m, List<Techniques.Tags> fixed, int from, int to, List<List<Choice>> slots,
                              List<List<Integer>> open, Rooms.Room area, Techniques.Tag g, int most, boolean room,
                              Set<String> leaveOut, String name) {
        int used = 0;
        for (int k = area.start; k <= Math.min(area.end, fixed.size()); k++) {
            if ((k < from || k > to) && counts(fixed.get(k - 1), g, room)) {
                used++;
            }
        }
        List<BoolVar> show = new ArrayList<>();
        for (int i = Math.max(0, area.start - from); i < slots.size() && from + i <= area.end; i++) {
            for (int c : open.get(i)) {
                if (m.x[i][c] != null && counts(slots.get(i).get(c).tags, g, room)) {
                    show.add(m.x[i][c]);
                }
            }
        }
        if (show.size() + used <= most) {
            return;   // can't be broken
        }
        String full = name + (used > 0 ? " (" + used + " outside the range)" : "");
        m.limits.add(full);
        if (!leaveOut.contains(full)) {
            m.model.sum(show.toArray(new BoolVar[0]), "<=", Math.max(0, most - used)).post();
        }
    }

    /** Whether a level counts toward the limit on g: a room's limits leave out the tricks of a mix. */
    private static boolean counts(Techniques.Tags t, Techniques.Tag g, boolean room) {
        return t.tags.contains(g) && (!room || VarietyRules.single(t) || !VarietyRules.MIX_TRICKS.contains(g));
    }

    /**
     * Why level q (tags tq) breaks a rule when the only other level that counts is level p (tags tp, p < q; none if p
     * is -1): Techniques' own checks, with every other level of the room and floor taken as showing nothing.
     */
    static String clash(List<Techniques.Tags> fixed, int from, int to, int p, Techniques.Tags tp, int q, Techniques.Tags tq)
            throws IOException {
        Rooms.Room room = Pool.roomOf(q);
        Rooms.Room scope = Pool.scopeOf(q);
        boolean inRange = q >= from && q <= to;
        Recipe recipe = Recipe.forLevel(q);
        // Only the range's own levels need a pattern: the levels around it were checked when they were made.
        boolean breather = !inRange || recipe == null || recipe.breather();
        String no = VarietyRules.breaks(tq, only(room.start, q, p, tp), room.end - room.start + 1, room.start);
        return no != null ? no
                : VarietyRules.breaksPatterns(tq, only(scope.start, q, p, tp), scope.end - scope.start + 1, breather);
    }

    private static List<Techniques.Tags> only(int start, int q, int p, Techniques.Tags tp) {
        List<Techniques.Tags> out = new ArrayList<>();
        for (int k = start; k < q; k++) {
            out.add(k == p ? tp : new Techniques.Tags());
        }
        return out;
    }

    /** Drops choices that clash with every choice of a slot near them; why a slot ran out, or null. */
    private static String prune(List<List<Choice>> slots, List<List<Integer>> open, Map<Long, String> clashes, int from) {
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < slots.size(); i++) {
                String last = null;
                for (java.util.Iterator<Integer> it = open.get(i).iterator(); it.hasNext(); ) {
                    int a = it.next();
                    for (int j = Math.max(0, i - REACH); j <= Math.min(slots.size() - 1, i + REACH); j++) {
                        if (j == i) {
                            continue;
                        }
                        String no = null;
                        for (int b : open.get(j)) {
                            no = clashes.get(j < i ? pair(j, b, i, a) : pair(i, a, j, b));
                            if (no == null) {
                                break;
                            }
                        }
                        if (no != null) {
                            it.remove();
                            changed = true;
                            last = "nothing at level " + (from + j) + " goes with it (" + no + ")";
                            break;
                        }
                    }
                }
                if (open.get(i).isEmpty()) {
                    return "no arrangement keeps every rule: level " + (from + i) + " can't be filled: the last of its"
                            + " levels was dropped because " + last + "; change its recipe or one near it";
                }
            }
        }
        return null;
    }

    private static long pair(int i, int a, int j, int b) {
        return ((long) i << 40) | ((long) a << 30) | ((long) j << 10) | b;
    }

    private static int[] unpair(long k) {
        return new int[] {(int) (k >>> 40), (int) ((k >>> 30) & 0x3ff), (int) ((k >>> 10) & 0xfffff), (int) (k & 0x3ff)};
    }
}
