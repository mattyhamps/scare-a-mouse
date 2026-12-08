package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Building levels: {@code make} (one level), {@code probe} (a dry run of each recipe), and {@code pool} then
 * {@code arrange} (several levels per slot, then one per slot so every rule holds).
 */
final class MakeCommand {
    private MakeCommand() {
    }

    static void pool(List<Level> levels, String[] args) throws Exception {
        // --making A-B: all the levels being made, when this is a share of them (default FROM-TO)
        String[] making = LevelsCli.option(args, "--making", args[1] + "-" + args[2]).split("-");
        Pool.build(levels, Integer.parseInt(args[1]), Integer.parseInt(args[2]),
                Integer.parseInt(making[0]), Integer.parseInt(making[1]),
                Integer.parseInt(LevelsCli.option(args, "--per", "6")), Long.parseLong(LevelsCli.option(args, "--timeout", "900")),
                Paths.get(LevelsCli.option(args, "--dir", "pool")));
        System.exit(0);
    }

    static void arrange(List<Level> levels, Path file, String[] args) throws Exception {
        int from = Integer.parseInt(args[1]);
        int to = Integer.parseInt(args[2]);
        Pool.Arranged a = Pool.arrange(levels, from, to, Paths.get(LevelsCli.option(args, "--dir", "pool")),
                Double.parseDouble(LevelsCli.option(args, "--seconds", "600")), BuilderSeeds.seedsFile(file), LevelsCli.contains(args, "--write"));
        if (a.problem != null) {
            System.out.println("Not arranged: " + a.problem);
            System.exit(2);
        }
        for (int n = from; n <= to; n++) {
            Level l = a.levels.get(n - from);
            System.out.println(n + " " + l.name + ": " + Techniques.of(l));
            if (n <= levels.size()) {
                levels.set(n - 1, l);
            } else {
                levels.add(l);
            }
        }
        if (!a.simpler.isEmpty()) {
            System.out.println(a.simpler.size() + " level(s) from a simpler recipe than planned (" + RecipeSteps.STEPS_FILE
                    + "): " + String.join(", ", a.simpler));
        }
        if (LevelsCli.contains(args, "--write")) {
            Files.write(file, Level.listToJson(levels).getBytes(StandardCharsets.UTF_8));
            System.out.println("Saved to " + file);
        }
    }

    static void make(List<Level> levels, Path file, String[] args) throws IOException, InterruptedException {
        int n = Integer.parseInt(args[1]);
        long seed = Long.parseLong(LevelsCli.option(args, "--seed", String.valueOf(n * 1000L)));
        int threads = Integer.parseInt(LevelsCli.option(args, "--threads", String.valueOf(Runtime.getRuntime().availableProcessors())));
        long timeout = Long.parseLong(LevelsCli.option(args, "--timeout", "900"));
        if (n > levels.size() + 1) {
            System.out.println("Make level " + (levels.size() + 1) + " first.");
            System.exit(2);
        }
        boolean adding = n == levels.size() + 1;
        Level old = adding ? null : levels.get(n - 1);
        String name = LevelsCli.option(args, "--name", adding ? "Level " + n : old.name);
        String tip = LevelsCli.option(args, "--tip", adding ? "" : old.tip);
        long start = System.currentTimeMillis();
        if (n == TowerRecipes.TRAPDOOR_INTRO) {   // made by hand, like level 1: the trapdoors take the mouse under a mousetrap
            save(levels, file, args, n, TrapdoorLevels.intro(name, LevelsCli.option(args, "--tip", adding ? "New: trapdoors!" : old.tip)), start);
            return;
        }
        Recipe recipe = Recipe.forLevel(n);
        if (RoyalFloorRecipes.TRAP_INTRO.containsKey(n)) {   // the mouse-and-cats levels that bring in mousetraps
            String introTip = LevelsCli.option(args, "--tip", adding ? recipe.tip : old.tip);
            Level level = MousetrapLevels.catsOnly(new java.util.Random(seed), RoyalFloorRecipes.TRAP_INTRO.get(n)[0], RoyalFloorRecipes.TRAP_INTRO.get(n)[1],
                    RoyalFloorRecipes.TRAP_INTRO.get(n)[2], (int) Math.min(timeout, 60), name, introTip);
            if (level == null) {
                System.out.println("No level built. Try another --seed.");
                System.exit(2);
            }
            save(levels, file, args, n, level, start);
            return;
        }
        if (recipe != null) {
            buildDesigned(levels, file, args, n, recipe, name, LevelsCli.option(args, "--tip", null), seed, threads, timeout, start);
            return;
        }
        LevelGenerator.Found found = LevelGenerator.searchParallel(LevelRules.forLevel(n), seed, threads, timeout, name, tip);
        if (found == null) {
            System.out.println("No level found in " + timeout + "s. Try another --seed or a longer --timeout.");
            System.exit(2);
        }
        System.out.printf("Found level %d in %.1fs (seed %d, %d tries on the winning thread): %d solution(s), depth %d%n",
                n, (System.currentTimeMillis() - start) / 1000.0, found.seed, found.tries,
                found.verdict.solutions, found.verdict.depth);
        if (args.length > 2 && LevelsCli.contains(args, "--write")) {
            if (adding) {
                levels.add(found.level);
            } else {
                levels.set(n - 1, found.level);
            }
            Files.write(file, Level.listToJson(levels).getBytes(StandardCharsets.UTF_8));
            System.out.println("Saved to " + file);
        } else {
            System.out.println(io.github.mattyhamps.scareamouse.engine.Json.write(found.level.toJson()));
        }
    }

    /**
     * A quick dry run before building a batch: tries to build one level from each recipe in FROM..TO with a
     * short time limit, saves nothing, and lists the recipes that are slow or can't be built, so they can be
     * changed before a long build gets stuck on them. Exit code 1 if any are slow.
     */
    static void probe(int from, int to, long timeout) throws InterruptedException {
        int threads = Runtime.getRuntime().availableProcessors();
        List<String> slow = new ArrayList<>();
        for (int n = from; n <= to; n++) {
            Recipe recipe = Recipe.forLevel(n);
            if (recipe == null || RoyalFloorRecipes.TRAP_INTRO.containsKey(n)) {   // the mouse-and-cats levels are quick to make
                continue;
            }
            long start = System.currentTimeMillis();
            ChainBuilder.Built built = ChainBuilder.find(recipe, "probe", n * 1000L, threads, 1, timeout);
            double secs = (System.currentTimeMillis() - start) / 1000.0;
            System.out.printf("%d %s in %.1fs  (%s)%s%n", n, built == null ? "SLOW, nothing" : "ok", secs, recipe.key(),
                    built == null ? "" : "  -> " + Techniques.of(built.level));
            if (built == null) {
                slow.add(n + " (" + recipe.key() + ")");
            }
        }
        System.out.println(slow.isEmpty() ? "Every recipe in " + from + "-" + to + " builds within " + timeout + "s."
                : slow.size() + " slow recipe(s), change them before building: " + slow);
        System.exit(slow.isEmpty() ? 0 : 1);
    }

    /** Designed levels: the chain builder makes several candidates and keeps the most interesting. */
    private static void buildDesigned(List<Level> levels, Path file, String[] args, int n, Recipe recipe, String name,
                                      String tipOverride, long seed, int threads, long timeout, long start)
            throws IOException, InterruptedException {
        int want = Integer.parseInt(LevelsCli.option(args, "--candidates", "6"));
        // --balance K: keep the animals you place varied, compared with the K levels before this one.
        int window = Integer.parseInt(LevelsCli.option(args, "--balance", "0"));
        java.util.Map<io.github.mattyhamps.scareamouse.engine.Animal, Integer> recent = new java.util.HashMap<>();
        for (int k = Math.max(0, n - 1 - window); k < Math.min(n - 1, levels.size()); k++) {
            for (io.github.mattyhamps.scareamouse.engine.Animal a : levels.get(k).inventory) {
                recent.merge(a, 1, Integer::sum);
            }
        }
        // keep puzzle styles from repeating: candidates that repeat the 8 levels before lose points (Matt's limits), and
        // candidates that look like them (the same board look, hand or squares, or a pattern again) lose a little too
        List<Level> before = new ArrayList<>(levels.subList(Math.max(0, n - 1 - VarietyRules.STYLE_GAP), Math.min(n - 1, levels.size())));
        java.util.function.Predicate<Level> keep = l -> true;
        if (LevelsCli.contains(args, "--strict")) {   // only candidates that keep the room's repeat limits (and use the recipe's new technique)
            keep = strictFilter(levels, n, recipe);
        }
        ChainBuilder.Built built = ChainBuilder.find(recipe, name, seed, threads, want, timeout, recent, keep,
                l -> VarietyRules.repeatPenalty(l, before) + VarietyRules.likeness(l, before));   // and prefer the least alike
        // a trap level where a trap doesn't matter to the puzzle: try a few more seeds before giving up
        for (int k = 1; k <= 6 && built != null && !built.level.traps.isEmpty()
                && !MousetrapLevels.trapsDoTheirJob(built.level, recipe.springTraps); k++) {
            built = ChainBuilder.find(recipe, name, seed + k * 104729L, threads, want, timeout, recent);
        }
        if (built == null) {
            System.out.println("No level built in " + timeout + "s. Try another --seed or a longer --timeout.");
            System.exit(2);
        }
        Level level = tipOverride == null ? built.level : built.level.withNameAndTip(name, tipOverride);
        if (!level.traps.isEmpty() && !MousetrapLevels.trapsDoTheirJob(level, recipe.springTraps)) {   // every trap has to matter
            System.out.println("Built level " + n + " but a trap doesn't matter to the puzzle. Try another --seed.");
            System.exit(3);
        }
        int twin = Duplicates.twin(levels, level, n);
        if (twin > 0) {   // the same puzzle (or its mirror image) as another level: try another seed
            System.out.println("Built level " + n + " but it is the same puzzle as level " + twin + ". Try another --seed.");
            System.exit(3);
        }
        System.out.printf("Built level %d in %.1fs (seed %d): %s%n", n, (System.currentTimeMillis() - start) / 1000.0,
                built.seed, Interest.breakdown(level));
        if (LevelsCli.contains(args, "--write")) {
            if (n == levels.size() + 1) {
                levels.add(level);
            } else {
                levels.set(n - 1, level);
            }
            Files.write(file, Level.listToJson(levels).getBytes(StandardCharsets.UTF_8));
            System.out.println("Saved to " + file);
            BuilderSeeds.recordSeed(BuilderSeeds.seedsFile(file), recipe, built);
        } else {
            System.out.println(io.github.mattyhamps.scareamouse.engine.Json.write(level.toJson()));
        }
    }

    /**
     * The --strict filter for level n: the candidate keeps the repeat limits of its room, counting the room's levels
     * before n (a room is built in order, so those are the new ones) and the tricks the room's later recipes ask for,
     * so a level never spends an allowance a later level needs. It must use the technique its recipe asks for (a
     * freeze on purpose, a standoff, the mouse turning). A trick it uses by chance is fine (it makes the level harder)
     * as long as the rest of the room still fits: not in the 3 levels after it if they ask for it, and within the room's
     * allowance counting every later recipe that asks for it.
     */
    private static java.util.Set<Techniques.Tag> tags(Level l) {
        return Techniques.of(l).tags;
    }

    private static java.util.function.Predicate<Level> strictFilter(List<Level> levels, int n, Recipe recipe) throws IOException {
        Rooms.Room room = null;
        for (Rooms.Room r : Rooms.rooms(Rooms.GAME_SCRIPT, Integer.MAX_VALUE)) {
            if (r.start <= n && n <= r.end) {
                room = r;
            }
        }
        java.util.Set<Techniques.Tag> wanted = OutsideRecipes.wants(n);
        if (n <= OutsideRecipes.TEACHING_END) {
            // The Outside teaches: a level may only use tricks taught before it (or the ones its recipe asks for),
            // so each trick turns up first where it is meant to. No room limits here: a new trick gets a few levels.
            java.util.Set<Techniques.Tag> taught = java.util.EnumSet.copyOf(asked(recipe));
            taught.addAll(wanted);
            if (recipe.laneBlockers > 0 || recipe.wrapAround) {
                taught.add(Techniques.Tag.TWO_STARTS);   // a lane blocker always starts a second chain
            }
            for (int k = 1; k < n && k <= levels.size(); k++) {
                taught.addAll(Techniques.of(levels.get(k - 1)).tags);
            }
            java.util.Set<Techniques.Tag> need = java.util.EnumSet.copyOf(wanted);
            for (Recipe.Move m : recipe.moves) {
                if (m == Recipe.Move.PIN) {
                    need.add(Techniques.Tag.PIN);
                } else if (m == Recipe.Move.STANDOFF) {
                    need.add(Techniques.Tag.STANDOFF);
                } else if (m == Recipe.Move.JAM) {
                    need.add(Techniques.Tag.TRAFFIC_JAM);
                } else if (m == Recipe.Move.SANDWICH) {
                    need.add(Techniques.Tag.SANDWICH);
                }
            }
            if (recipe.mouseTurns >= 2) {
                need.add(Techniques.Tag.MOUSE_TURNS);
            }
            return l -> {
                Techniques.Tags t = Techniques.of(l);
                if (!t.tags.containsAll(need)) {
                    return false;
                }
                for (Techniques.Tag g : t.tags) {
                    if (OutsideRecipes.TAUGHT.contains(g) && !taught.contains(g)) {
                        return false;
                    }
                }
                return true;
            };
        }
        if (room == null) {
            return l -> tags(l).containsAll(wanted);
        }
        List<Techniques.Tags> before = new ArrayList<>();
        for (int k = room.start; k < n && k <= levels.size(); k++) {
            before.add(Techniques.forRules(Techniques.of(levels.get(k - 1)), k));
        }
        int size = room.end - room.start + 1;
        // the pattern limits count over the whole floor (Matt, 2 December 2026; the Cellars keep their rooms), the other
        // limits over the room
        Rooms.Room floor = Rooms.patternScope(Rooms.GAME_SCRIPT, n);
        List<Techniques.Tags> floorBefore = new ArrayList<>();
        for (int k = floor.start; k < n && k <= levels.size(); k++) {
            floorBefore.add(Techniques.forRules(Techniques.of(levels.get(k - 1)), k));
        }
        final int floorSize = floor.end - floor.start + 1;
        java.util.Set<Techniques.Tag> must = java.util.EnumSet.noneOf(Techniques.Tag.class);
        for (Recipe.Move m : recipe.moves) {
            if (m == Recipe.Move.PIN) {
                must.add(Techniques.Tag.PIN);
            } else if (m == Recipe.Move.STANDOFF) {
                must.add(Techniques.Tag.STANDOFF);
            } else if (m == Recipe.Move.JAM) {
                must.add(Techniques.Tag.TRAFFIC_JAM);
            } else if (m == Recipe.Move.SANDWICH) {
                must.add(Techniques.Tag.SANDWICH);
            }
        }
        if (recipe.mouseTurns >= 2) {
            must.add(Techniques.Tag.MOUSE_TURNS);
        }
        java.util.Map<Techniques.Tag, Integer> later = new java.util.EnumMap<>(Techniques.Tag.class);
        java.util.Set<Techniques.Tag> next3 = java.util.EnumSet.noneOf(Techniques.Tag.class);
        // the patterns the floor's later recipes ask for keep their allowance, and a rare one isn't used by chance just
        // before a level that asks for it (or always shows it, like the escort in a wrap-around)
        java.util.Map<Techniques.Tag, Integer> laterPatterns = new java.util.EnumMap<>(Techniques.Tag.class);
        java.util.Set<Techniques.Tag> nextPatterns = java.util.EnumSet.noneOf(Techniques.Tag.class);
        for (int k = n + 1; k <= floor.end; k++) {
            Recipe r = Recipe.forLevel(k);
            if (r == null) {
                continue;
            }
            for (Techniques.Tag g : r.surePatterns()) {
                laterPatterns.merge(g, 1, Integer::sum);
                if (k - n <= VarietyRules.PATTERN_GAP) {
                    nextPatterns.add(g);
                }
            }
        }
        for (int k = n + 1; k <= room.end; k++) {
            Recipe r = Recipe.forLevel(k);
            if (r == null) {
                continue;
            }
            java.util.Set<Techniques.Tag> theirs = asked(r);
            theirs.retainAll(VarietyRules.MIX_TRICKS);
            if (theirs.size() >= 2) {
                continue;   // a mix of tricks doesn't use up the per-trick limits (VarietyRules.single)
            }
            for (Techniques.Tag g : asked(r)) {
                later.merge(g, 1, Integer::sum);
                if (k - n <= VarietyRules.HEADLINE_GAP) {
                    next3.add(g);
                }
            }
        }
        java.util.Set<Techniques.Tag> mine = asked(recipe);
        final int roomSize = size;
        final int roomStart = room.start;
        return l -> {
            Techniques.Tags raw = Techniques.of(l);
            if (!raw.tags.containsAll(must) || !raw.tags.containsAll(wanted)) {
                return false;
            }
            Techniques.Tags t = Techniques.forRules(raw, n);
            if (VarietyRules.breaks(t, before, roomSize, roomStart) != null) {
                return false;
            }
            if (VarietyRules.breaksPatterns(t, floorBefore, floorSize, recipe.breather()) != null) {
                return false;   // the pattern rules: a pattern on every level but breathers, none too often
            }
            for (Techniques.Tag g : t.tags) {
                int most = VarietyRules.mostShowing(g, floorSize);
                if (most == Integer.MAX_VALUE) {
                    continue;
                }
                int used = 0;
                for (Techniques.Tags b : floorBefore) {
                    used += b.tags.contains(g) ? 1 : 0;
                }
                if (used + 1 + laterPatterns.getOrDefault(g, 0) > most && !recipe.surePatterns().contains(g)) {
                    return false;   // the floor's later levels ask for this pattern and need its allowance
                }
                if (VarietyRules.PATTERNS.contains(g) && nextPatterns.contains(g) && !recipe.surePatterns().contains(g)) {
                    return false;   // a rare pattern by chance that one of the next 3 levels asks for
                }
            }
            boolean single = VarietyRules.single(t);
            for (Techniques.Tag g : t.tags) {
                int most = VarietyRules.most(g, roomSize, roomStart);
                if (most == Integer.MAX_VALUE || (!single && VarietyRules.MIX_TRICKS.contains(g))) {
                    continue;   // no limit, or a mix (it doesn't count toward the per-trick limits)
                }
                int used = 0;
                for (Techniques.Tags b : before) {
                    used += b.tags.contains(g) && (VarietyRules.single(b) || !VarietyRules.MIX_TRICKS.contains(g)) ? 1 : 0;
                }
                if (used + 1 + later.getOrDefault(g, 0) > most) {
                    return false;   // the room's later levels need this allowance
                }
                if (!mine.contains(g) && VarietyRules.HEADLINE.contains(g) && next3.contains(g)) {
                    return false;   // a trick by chance that one of the next 3 levels asks for
                }
            }
            return true;
        };
    }

    /** The techniques a recipe asks for (what the level is built to use). */
    static java.util.Set<Techniques.Tag> asked(Recipe recipe) {
        java.util.Set<Techniques.Tag> asked = java.util.EnumSet.noneOf(Techniques.Tag.class);
        for (Recipe.Move m : recipe.moves) {
            asked.add(m == Recipe.Move.STOP ? Techniques.Tag.STOP : m == Recipe.Move.SWERVE ? Techniques.Tag.SWERVE
                    : m == Recipe.Move.CATCH ? Techniques.Tag.CATCH : m == Recipe.Move.PIN ? Techniques.Tag.PIN : Techniques.Tag.STANDOFF);
        }
        if (recipe.has(Recipe.Trick.FREEZE_RELEASE)) {
            asked.add(Techniques.Tag.FREEZE);
        }
        if (recipe.has(Recipe.Trick.WAITING_RUNNER)) {
            asked.add(Techniques.Tag.WAITING);
        }
        if (recipe.laneBlockers > 0 || recipe.wrapAround) {
            asked.add(Techniques.Tag.LANE);
        }
        if (recipe.wrapAround) {
            asked.add(Techniques.Tag.WRAP);
        }
        if (recipe.mouseTurns >= 2) {
            asked.add(Techniques.Tag.MOUSE_TURNS);
        }
        if (recipe.springTraps > 0) {
            asked.add(Techniques.Tag.SPRING);
        }
        return asked;
    }

    /** Saves a level built some other way (the mouse-and-cats trap levels), after the repeat check. */
    private static void save(List<Level> levels, Path file, String[] args, int n, Level level, long start) throws IOException {
        int twin = Duplicates.twin(levels, level, n);
        if (twin > 0) {
            System.out.println("Built level " + n + " but it is the same puzzle as level " + twin + ". Try another --seed.");
            System.exit(3);
        }
        System.out.printf("Built level %d in %.1fs: %s%n", n, (System.currentTimeMillis() - start) / 1000.0, Interest.breakdown(level));
        if (LevelsCli.contains(args, "--write")) {
            if (n == levels.size() + 1) {
                levels.add(level);
            } else {
                levels.set(n - 1, level);
            }
            Files.write(file, Level.listToJson(levels).getBytes(StandardCharsets.UTF_8));
            System.out.println("Saved to " + file);
        } else {
            System.out.println(io.github.mattyhamps.scareamouse.engine.Json.write(level.toJson()));
        }
    }
}
