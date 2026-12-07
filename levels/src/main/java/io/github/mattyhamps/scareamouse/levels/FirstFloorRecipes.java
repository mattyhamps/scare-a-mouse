package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/** Levels 201-350, the First floor: Library, Study, Great hall, Ballroom and Gallery. */
final class FirstFloorRecipes {
    private FirstFloorRecipes() {
    }

    static Recipe firstFloor(int n) {
        switch (n) {
            // 201-350: the First floor, rebuilt at 10x10 (Matt, 29 November 2026). It carries on from the Cellars ramp, from
            // about 17.5 (Library) to about 18.5 (Gallery). Breathers (marked) are a step easier than the levels around them.
            // About a third have 4 animals to place; walls in about half the levels; some red herrings and decoy starts.
            // 201-230: the Library (walls are shelves)
            case 201: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 202: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 203: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 204: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 205: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 206: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 207: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 208: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(1, 0);
            case 209: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0);
            case 210: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 211: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 212: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 213: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 214: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 215: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withHerrings(0, 1);
            case 216: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withWalls(1, 3);
            case 217: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 218: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withHerrings(1, 0).withWalls(1, 3);
            case 219: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 220: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 221: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 222: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 223: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 224: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 225: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 226: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 227: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH);
            case 228: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 229: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withPatterns(Techniques.Tag.MELTING_WALL); // 4 to place; kept at 4 so the Library starts closer to the Kitchens (Matt, 2 December 2026)
            case 230: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            // 231-260: the Study (walls are shelves)
            case 231: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 232: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 233: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 234: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(0, 1);
            case 235: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // no mouse turns: 234 has the long way home
            case 236: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 237: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 238: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 239: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 240: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(1, 0);
            case 241: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 242: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place; kept at 4 so the Study doesn't dip (Matt, 2 December 2026)
            case 243: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 244: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 245: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 246: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(0, 1);
            case 247: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 248: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 249: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 250: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 251: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 252: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026); not an escort, 254 has one
            case 253: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 254: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 255: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 256: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 257: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 258: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 259: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE); // was a stand-off (always a bodyguard), then an escort (263 always has one, so 260 was squeezed out): pool of 2 December 2026
            case 260: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY); // was a catch with a waiting runner, which nearly always made an escort, and 263 always has one (pool of 2 December 2026)
            // 261-290: the Great hall (walls are tables)
            case 261: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH);
            case 262: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withHerrings(1, 0);
            case 263: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 264: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 265: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 266: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE);
            case 267: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 268: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3);
            case 269: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 270: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 271: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 272: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 273: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 274: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 275: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place
            case 276: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withHerrings(1, 0);
            case 277: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 278: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 279: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 280: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3);
            case 281: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 282: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 283: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 284: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 285: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1);
            case 286: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 287: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 288: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.MELTING_WALL); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 289: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place, made harder for the ramp
            case 290: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            // 291-320: the Ballroom (walls are pillars)
            case 291: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 292: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH);
            case 293: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 294: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1);
            case 295: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 296: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 297: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 298: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 299: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 300: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.ESCORT); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 301: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place, made harder for the ramp
            case 302: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place, made harder for the ramp
            case 303: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1);
            case 304: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 305: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place, made harder for the ramp
            case 306: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 307: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0);
            case 308: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 309: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 310: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withHerrings(1, 0);
            case 311: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place, made harder for the ramp
            case 312: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 313: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 314: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE);
            case 315: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 316: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 317: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 318: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withWalls(1, 3);
            case 319: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF);
            case 320: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            // 321-350: the Gallery (walls are statues)
            case 321: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 322: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withHerrings(1, 0);
            case 323: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3);
            case 324: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 325: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 326: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3);
            case 327: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(1, 3).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 328: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 329: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 330: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 331: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 332: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.FREEZE_RELEASE).withPlaced(Move.JAM); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 333: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 334: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withPatterns(Techniques.Tag.MELTING_WALL); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 335: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 336: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 337: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place, made harder for the ramp; no stand-off or stop within 3 levels of another: each always shows a bodyguard (pool of 2 December 2026)
            case 338: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1);
            case 339: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place, made harder for the ramp
            case 340: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 341: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 342: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 2 December 2026)
            case 343: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 344: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place, made harder for the ramp
            case 345: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3);
            case 346: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 347: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.STOP).withBreather();
            case 348: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place, made harder for the ramp
            case 349: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withHerrings(1, 0);
            case 350: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, boss
            default: return null;
        }
    }
}
