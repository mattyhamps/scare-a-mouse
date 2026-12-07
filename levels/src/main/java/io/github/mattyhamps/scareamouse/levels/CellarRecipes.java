package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/** Levels 101-200, the Cellars: Storeroom, Wine cellar, Dungeon and Kitchens. */
final class CellarRecipes {
    private CellarRecipes() {
    }

    static Recipe cellars(int n) {
        switch (n) {
            // 101-200: the Cellars, rebuilt at 10x10 for the harder castle (Matt, 29 November 2026). The rooms ramp up from
            // about 15.5 (Storeroom) to about 17.5 (Kitchens), so the floor averages about 16.5 (level 491's score). Breathers
            // (marked) are a step easier than the levels around them, not easy: at the start of a room and after a hard stretch.
            // About a third have 4 animals to place. The Kitchens keep counters (walls) in every level.
            // 101-120: the Storeroom
            case 101: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 102: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 103: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED);
            case 104: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 105: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 106: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM);
            case 107: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY);
            case 108: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 109: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 110: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 111: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 112: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 113: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 114: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withHerrings(0, 1);
            case 115: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 116: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 117: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0);
            case 118: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withPatterns(Techniques.Tag.WRONG_END);
            case 119: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 120: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            // 121-145: the Wine cellar
            case 121: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 122: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 123: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3).withPatterns(Techniques.Tag.LONG_WAY);
            case 124: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 125: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM);
            case 126: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 127: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 128: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0);
            case 129: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 130: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 131: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 132: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 133: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 134: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 135: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 136: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE);
            case 137: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 138: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 139: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED);
            case 140: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 141: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.ESCORT);
            case 142: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 143: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withPatterns(Techniques.Tag.MELTING_WALL); // 4 to place
            case 144: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 145: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            // 146-170: the Dungeon
            case 146: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 147: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 148: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // 4 to place
            case 149: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withPatterns(Techniques.Tag.LONG_WAY);
            case 150: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED);
            case 151: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 152: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 153: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withPatterns(Techniques.Tag.CONGA); // 4 to place
            case 154: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withPatterns(Techniques.Tag.WRONG_END); // 4 to place
            case 155: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 156: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 157: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 158: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 159: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 160: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 161: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 162: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY);
            case 163: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withBreather();
            case 164: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 165: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED);
            case 166: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withPatterns(Techniques.Tag.WRONG_END); // 4 to place
            case 167: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.MELTING_WALL); // a gentle melting wall (Matt, 7 December 2026: the Outside shows the patterns it was missing)
            case 168: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 169: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // no standoff: the room's perfect timing is used up
            case 170: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            // 171-200: the Kitchens (walls are kitchen counters)
            case 171: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(2, 4).withBreather();
            case 172: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4);
            case 173: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4);
            case 174: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 175: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4);
            case 176: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 177: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4);
            case 178: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4);
            case 179: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withPatterns(Techniques.Tag.BODYGUARD);
            case 180: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // 4 to place
            case 181: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4).withBreather();
            case 182: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(2, 4);
            case 183: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4);
            case 184: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4);
            case 185: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 186: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 187: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4);
            case 188: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0);
            case 189: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(2, 4); // 4 to place
            case 190: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 191: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withWalls(2, 4).withBreather();
            case 192: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withHerrings(0, 1);
            case 193: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY);
            case 194: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withPatterns(Techniques.Tag.WRONG_END);
            case 195: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // a freeze and a catch alone would repeat 194's style
            case 196: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(2, 4);
            case 197: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 198: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // 4 to place
            case 199: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // not 195's style
            case 200: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4); // 4 to place, boss; with a catch as well it was too rare to build (Matt, 2 December 2026)
            default: return null;
        }
    }
}
