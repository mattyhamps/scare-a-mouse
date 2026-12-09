package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import io.github.mattyhamps.scareamouse.engine.Piece;
import io.github.mattyhamps.scareamouse.engine.Simulator;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Command-line level tools.
 * <pre>
 *   audit                          check every level; exit code 1 if any fail
 *   check N                        explain level N
 *   hard [--write]   (lists the extra-hard levels; --write saves data/hard-levels.json)
 *   trial [--timeout SEC] [--only TEXT]   dry run of new kinds of puzzle (4 and 5 animals, new techniques)
 *   techniques [N] [--from N] [--csv PATH]   which techniques each room's levels use (or one level's)
 *   make N [--seed S] [--threads T] [--timeout SEC] [--name NAME] [--tip TIP] [--balance K] [--write]
 *                                  generate a replacement for level N (or a new level at the end);
 *                                  --write saves it into levels.json
 *   probe FROM TO [--timeout SEC]  dry run: try each recipe in FROM..TO once (default 30s each), save
 *                                  nothing, and list the ones that are slow; run it before a big build
 *   plan FROM TO [--each]          estimate each room's difficulty in FROM..TO from its recipes, before
 *                                  building: from the levels already built with the same kind of recipe
 *   seeds FROM TO [--timeout SEC] [--replace] [--rounds R]
 *                                  find builder-test seeds (data/builder-seeds.txt) for recipes that have none;
 *                                  make --write saves one for each level it builds. --replace also looks again
 *                                  where a seed is saved, R times, and keeps whichever takes the fewest candidates
 *   --file PATH                    levels file (default data/levels.json)
 * </pre>
 * This class reads the options and runs audit, check and hard; the other commands are in {@link MakeCommand}
 * (make, probe, pool, arrange), {@link PlanCommand}, {@link ReportCommands} (techniques, trial) and
 * {@link BuilderSeeds} (seeds).
 */
public final class LevelsCli {
    private LevelsCli() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            usage();
            return;
        }
        Path file = Paths.get(option(args, "--file", "data/levels.json"));
        List<Level> levels = Level.listFromJson(new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
        switch (args[0]) {
            case "audit":
                System.exit(audit(levels) ? 0 : 1);
                break;
            case "check":
                explain(levels, Integer.parseInt(args[1]));
                break;
            case "make":
                MakeCommand.make(levels, file, args);
                break;
            case "techniques":   // docs/HARDER_CASTLE.md step 1: which techniques each room uses
                ReportCommands.techniques(levels, args);
                break;
            case "trial":   // docs/HARDER_CASTLE.md step 2: try new kinds of puzzle, save nothing
                ReportCommands.trial(args);
                break;
            case "plan":   // estimate how hard each room will be from its recipes, before building
                PlanCommand.plan(levels, Integer.parseInt(args[1]), Integer.parseInt(args[2]), contains(args, "--each"));
                break;
            case "pool":   // build then arrange, step 1: several levels for each slot FROM..TO, each built on its own
                MakeCommand.pool(levels, args);
                break;
            case "arrange":   // build then arrange, step 2: one level per slot so every rule holds
                MakeCommand.arrange(levels, file, args);
                break;
            case "seeds":   // builder-test seeds for recipes that have none (see BuilderSeeds)
                BuilderSeeds.seeds(file, args);
                break;
            case "probe":
                MakeCommand.probe(Integer.parseInt(args[1]), Integer.parseInt(args[2]),
                        Long.parseLong(option(args, "--timeout", "30")));
                break;
            case "daily-plan":   // the daily puzzles (DailyCommand): pick each daily's castle recipe for its weekday
                DailyCommand.plan(levels, args);
                break;
            case "daily-pool":   // several levels for each daily, each built on its own
                DailyCommand.pool(levels, args);
                break;
            case "daily-arrange":   // one level per daily, saved to data/dailies.json with --write
                DailyCommand.arrange(levels, args);
                break;
            case "hard": {   // the extra-hard levels (marked with a flame in the game); --write saves them
                List<Integer> hard = Difficulty.hardLevels(levels);
                System.out.println(hard.size() + " extra-hard levels: " + hard);
                if (java.util.Arrays.asList(args).contains("--write")) {
                    Path out = Paths.get(option(args, "--hard-file", "data/hard-levels.json"));
                    Files.write(out, (hard + "\n").replace(" ", "").getBytes(StandardCharsets.UTF_8));
                    System.out.println("Saved to " + out);
                }
                break;
            }
            default:
                usage();
        }
    }

    static boolean audit(List<Level> levels) {
        List<Integer> failed = new ArrayList<>();
        for (int n = 1; n <= levels.size(); n++) {
            boolean ok = n <= 3 ? tutorialOk(levels.get(n - 1)) : LevelChecker.check(levels.get(n - 1), LevelRules.forLevel(n)) != null;
            if (!ok) {
                failed.add(n);
            }
        }
        if (failed.isEmpty()) {
            System.out.println("All " + levels.size() + " levels pass.");
            return true;
        }
        System.out.println("Failing levels: " + failed);
        return false;
    }

    /** Tutorials 1-3: the intended solution wins, nothing placed doesn't, and there's exactly one solution. */
    public static boolean tutorialOk(Level l) {
        return Simulator.run(l, l.solution).win
                && !Simulator.run(l, Collections.<Piece>emptyList()).win
                && LevelChecker.solutions(l, l.inventory, 2).size() == 1;
    }

    private static void explain(List<Level> levels, int n) {
        Level l = levels.get(n - 1);
        System.out.println("Level " + n + " \"" + l.name + "\": hand " + l.inventory + ", " + l.fixed.size()
                + " board animals, " + l.walls.size() + " walls");
        if (n <= 3) {
            System.out.println(tutorialOk(l) ? "Tutorial OK" : "Tutorial FAILS");
            return;
        }
        LevelChecker.Verdict v = LevelChecker.check(l, LevelRules.forLevel(n));
        System.out.println(v == null ? "FAILS the rules"
                : "PASSES: " + v.solutions + " solution(s), chain depth " + v.depth + ", solution " + v.solution);
    }

    static String option(String[] args, String name, String fallback) {
        for (int i = 0; i + 1 < args.length; i++) {
            if (args[i].equals(name)) {
                return args[i + 1];
            }
        }
        return fallback;
    }

    static boolean contains(String[] args, String flag) {
        for (String a : args) {
            if (a.equals(flag)) {
                return true;
            }
        }
        return false;
    }

    private static void usage() {
        System.out.println("Usage: audit | check N | hard [--write] | techniques [N] [--from N] [--csv PATH] | probe FROM TO [--timeout SEC] | seeds FROM TO [--timeout SEC] [--replace] [--rounds R] | daily-plan FROM TO | daily-pool FROM TO [--per N] [--timeout SEC] [--dir DIR] | daily-arrange FROM TO [--dir DIR] [--write] | make N [--seed S] [--threads T] [--timeout SEC] [--name NAME] [--tip TIP] [--write]  [--file PATH]");
    }
}
