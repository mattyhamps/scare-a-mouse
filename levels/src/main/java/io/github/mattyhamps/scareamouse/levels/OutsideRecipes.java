package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/**
 * Levels 1-100, the Outside: the recipes that teach every trick, room by room, and the puzzle types some of its
 * levels must show.
 */
public final class OutsideRecipes {
    private OutsideRecipes() {
    }

    /**
     * The Outside (levels 1-100) teaches every trick (Matt, 28 November 2026). While building it, a level may only
     * use the tricks in TAUGHT that an earlier level already used or that its own recipe asks for.
     */
    public static final int TEACHING_END = 100;
    static final java.util.Set<Techniques.Tag> TAUGHT = java.util.EnumSet.of(Techniques.Tag.STOP, Techniques.Tag.SWERVE,
            Techniques.Tag.CATCH, Techniques.Tag.CLEAR_PATH, Techniques.Tag.FREEZE, Techniques.Tag.WAITING, Techniques.Tag.LANE,
            Techniques.Tag.WRAP, Techniques.Tag.STANDOFF, Techniques.Tag.PIN, Techniques.Tag.MOUSE_TURNS, Techniques.Tag.TWO_STARTS,
            Techniques.Tag.DOUBLE, Techniques.Tag.RESCARE, Techniques.Tag.FREEZE_RUN, Techniques.Tag.MOUSE_WAITS,
            Techniques.Tag.MEET, Techniques.Tag.PARKED);
    /** Levels whose solution must show one of the puzzle types the builder doesn't design (it keeps only those candidates). */
    static final java.util.Map<Integer, java.util.Set<Techniques.Tag>> WANTS = new java.util.HashMap<>();

    static {
        // The Outside brings in the new puzzle types (Matt: include the unexplored ones), each in a room that fits it.
        WANTS.put(51, java.util.EnumSet.of(Techniques.Tag.MOUSE_WAITS));   // Stables: the mouse waits behind an animal
        WANTS.put(55, java.util.EnumSet.of(Techniques.Tag.DOUBLE));        // one animal sends two running
        WANTS.put(65, java.util.EnumSet.of(Techniques.Tag.RESCARE));       // Moat bridge: an animal scared twice
        WANTS.put(67, java.util.EnumSet.of(Techniques.Tag.FREEZE_RUN));    // a runner frozen as it arrives
        WANTS.put(86, java.util.EnumSet.of(Techniques.Tag.CLEAR_PATH));    // Gate: your animal holds a runner up, then gets out of its way
        WANTS.put(83, java.util.EnumSet.of(Techniques.Tag.MEET));          // two runners meet in time
        WANTS.put(90, java.util.EnumSet.of(Techniques.Tag.PARKED));        // a runner parked by a wall
    }

    static java.util.Set<Techniques.Tag> wants(int n) {
        return WANTS.containsKey(n) ? WANTS.get(n) : java.util.EnumSet.noneOf(Techniques.Tag.class);
    }

    static Recipe outside(int n) {
        switch (n) {
            // The Outside teaches every trick (Matt, 28 November 2026): Orchard 8x8, Stables 9x9, Moat bridge and Gate 10x10.
            case 21: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN); // warm-up on the bigger board
            case 22: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.STOP); // first stop
            case 23: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN);
            case 24: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.STOP);
            case 25: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE);
            case 26: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withTip("New animal: the elephant! Elephants scare lions, and they're scared of mice."); // the elephant (card)
            case 27: return new Recipe(Animal.CAT, 0, true, "", Trick.PLAIN); // first wrap-around: elephants fear mice
            case 28: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP);
            case 29: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.SWERVE); // two to place
            case 30: return new Recipe(Animal.DOG, 0, false, "", Trick.PLAIN).withBreather();
            case 31: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.SWERVE);
            case 32: return new Recipe(Animal.CAT, 0, true, "", Trick.PLAIN);
            case 33: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE).withWalls(1, 3);
            case 34: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.SWERVE);
            case 35: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.SWERVE).withWalls(1, 2);
            case 36: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.STOP);
            case 37: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 38: return new Recipe(Animal.CAT, 0, true, "", Trick.PLAIN);
            case 39: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.STOP).withWalls(1, 3);
            case 40: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.SWERVE); // end of the Orchard
            case 41: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN); // warm-up on the bigger board
            case 42: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withCatches(1); // first catch
            case 43: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP);
            case 44: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH);
            case 45: return new Recipe(Animal.BEAR, 1, false, "", Trick.PLAIN); // first lane cleared (two starters)
            case 46: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER); // first waiting runner
            case 47: return new Recipe(Animal.DOG, 0, false, "", Trick.PLAIN).withBreather();
            case 48: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN);
            case 49: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER);
            case 50: return new Recipe(Animal.CAT, 1, true, "", Trick.PLAIN);
            case 51: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN);
            case 52: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH);
            case 53: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withWalls(1, 3);
            case 54: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 55: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER);
            case 56: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 57: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withCatches(1);
            case 58: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN);
            case 59: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 60: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER); // end of the Stables
            case 61: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN); // warm-up on the big board
            case 62: return new Recipe(Animal.LION, 0, false, "", Trick.FREEZE_RELEASE); // first freeze-release
            case 63: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withPatterns(Techniques.Tag.MELTING_WALL); // a gentle melting wall (Matt, 7 December 2026: the Outside shows the patterns it was missing)
            case 64: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.PIN); // first freeze on purpose
            case 65: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER); // scared twice
            case 66: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // first standoff (card)
            case 67: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE);
            case 68: return new Recipe(Animal.DOG, 1, false, "", Trick.PLAIN).withBreather();
            case 69: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2); // the mouse turning
            case 70: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.PIN).withHerrings(1, 0);
            case 71: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER);
            case 72: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE);
            case 73: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 74: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 75: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withPatterns(Techniques.Tag.PASSING); // a gentle passing by (Matt, 7 December 2026)
            case 76: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // first 4 to place
            case 77: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(1, 0);
            case 78: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 79: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP);
            case 80: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // end of the Moat bridge: a gentle traffic jam (Matt, 7 December 2026)
            case 81: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN); // warm-up
            case 82: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH); // clear path
            case 83: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN); // runners meet
            case 84: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.STOP);
            case 85: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 86: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN);
            case 87: return new Recipe(Animal.DOG, 1, false, "", Trick.PLAIN).withBreather();
            case 88: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER);
            case 89: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.PIN).withHerrings(0, 1);
            case 90: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withWalls(2, 4); // parked by a wall
            case 91: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE);
            case 92: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withMoves(Move.SANDWICH); // a gentle sandwich (Matt, 7 December 2026)
            case 93: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE);
            case 94: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withBreather();
            case 95: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 96: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2);
            case 97: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.PLAIN).withMoves(Move.STOP, Move.CATCH);
            case 98: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withMouseTurns(2);
            case 99: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE);
            case 100: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // boss
            default: return null;
        }
    }
}
