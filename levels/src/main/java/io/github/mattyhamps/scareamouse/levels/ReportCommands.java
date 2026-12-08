package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/** Reports that save nothing: {@code techniques} (which techniques each room uses) and {@code trial}. */
final class ReportCommands {
    private ReportCommands() {
    }

    static void techniques(List<Level> levels, String[] args) throws IOException {
        List<Rooms.Room> rooms = Rooms.rooms(Rooms.GAME_SCRIPT, levels.size());
        if (args.length > 1 && args[1].matches("[0-9]+")) {   // one level
            System.out.println(args[1] + ": " + Techniques.of(levels.get(Integer.parseInt(args[1]) - 1)));
            return;
        }
        int from = Integer.parseInt(LevelsCli.option(args, "--from", "1"));
        System.out.print(TechniquesReport.report(levels, rooms, from));
        System.out.println();
        System.out.print(TechniquesReport.stopsAndCatches(levels, rooms, from));
        if (LevelsCli.contains(args, "--limits")) {   // where each room breaks the repeat limits
            for (Rooms.Room room : rooms) {
                if (room.end >= from) {
                    List<String> problems = VarietyRules.limitProblems(levels, room.start, room.end);
                    System.out.println(room.name + ": " + (problems.isEmpty() ? "keeps the limits" : problems.size() + " problems: " + problems));
                }
            }
        }
        String csv = LevelsCli.option(args, "--csv", null);
        if (csv != null) {
            Files.write(Paths.get(csv), TechniquesReport.perLevel(levels, rooms).getBytes(StandardCharsets.UTF_8));
            System.out.println("Saved every level's tags to " + csv);
        }
    }

    static void trial(String[] args) throws Exception {
        TrialCommand.run(Long.parseLong(LevelsCli.option(args, "--timeout", "60")), LevelsCli.option(args, "--only", null));
        System.exit(0);   // don't wait for checks still running past the time limit
    }
}
