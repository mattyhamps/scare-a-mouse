package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/** Levels 351-500, the Second floor: Chapel, Secret passage, Map room and Armory. */
final class SecondFloorRecipes {
    private SecondFloorRecipes() {
    }

    static Recipe secondFloor(int n) {
        switch (n) {
            // 351-500: the Second floor, rebuilt at 10x10 (Matt, 30 November 2026): it climbs on from the First floor,
            // about 18.3 (Chapel) to about 19.6 (Armory), with a small step down at the floor's start. About half have 4 animals
            // to place, most 3-animal levels have walls, and some have a red herring or a decoy start. Breathers (marked) are a
            // step easier than the levels around them.
            // 351-390: the Chapel (walls are pews)
            case 351: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place; 2-4 walls was too slow to build (3 December 2026)
            case 352: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 353: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 354: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 355: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 356: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 357: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place
            case 358: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 359: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 360: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 361: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 362: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 363: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(3).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 364: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 365: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withPatterns(Techniques.Tag.BODYGUARD); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 366: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 367: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 368: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 369: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 370: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 371: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 372: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withPatterns(Techniques.Tag.MELTING_WALL); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 373: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // was 4 to place: moved up the castle (Matt, 3 December 2026); no escort asked for, since 370 always has one
            case 374: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 375: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 376: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 377: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 378: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 379: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 380: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 381: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 382: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 383: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place; walls too was too slow to build (3 December 2026)
            case 384: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 385: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 386: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 387: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 388: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 389: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 390: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            // 391-420: the Secret passage (walls are rock)
            case 391: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 392: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(3).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 393: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); asking for a pattern too was too slow to build
            case 394: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 395: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 396: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0); // more walls for the ramp (3 December 2026)
            case 397: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 398: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 399: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 400: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 401: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4);
            case 402: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 403: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // more walls for the ramp (3 December 2026)
            case 404: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 405: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 406: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 407: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 408: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); asking for a pattern too was too slow to build
            case 409: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // 4 to place, made harder for the ramp
            case 410: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 411: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withHerrings(0, 1);
            case 412: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 413: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 414: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 415: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather: its only level without a bodyguard had an escort, 2 after a forced one (3 December 2026)
            case 416: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 417: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 418: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 419: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // 4 to place
            case 420: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            // 421-460: the Map room (walls are map tables)
            case 421: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 422: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3);
            case 423: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 424: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 425: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3);
            case 426: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 427: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // 4 to place
            case 428: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 429: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // 4 to place, made harder for the ramp
            case 430: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 431: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 432: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 433: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 434: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 435: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 436: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 437: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 438: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(3).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 439: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather();
            case 440: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withPatterns(Techniques.Tag.BODYGUARD); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 441: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(2, 4).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 442: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 443: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 444: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 445: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(2, 4);
            case 446: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 447: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 448: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4);
            case 449: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 450: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4);
            case 451: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 452: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // a waiting runner made a bodyguard or an escort, between forced ones at 449, 454 and 455 (3 December 2026)
            case 453: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 454: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4);
            case 455: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 456: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 457: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 458: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 459: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); the cat recipe here had the same style as 454 every time (3 December 2026)
            case 460: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            // 461-500: the Armory (walls are weapon racks)
            case 461: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withHerrings(1, 0);
            case 462: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 463: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place; walls too was too slow to build (3 December 2026)
            case 464: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 465: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 466: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 467: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 468: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather();
            case 469: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1).withWalls(1, 3).withPatterns(Techniques.Tag.ESCORT); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 470: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 471: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 472: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 473: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3).withPatterns(Techniques.Tag.DOUBLE); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 474: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 475: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 476: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(1, 0).withPatterns(Techniques.Tag.PARKED); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 477: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, made harder for the ramp
            case 478: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3);
            case 479: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withHerrings(0, 1); // 4 to place, made harder for the ramp
            case 480: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // more walls for the ramp (3 December 2026)
            case 481: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4).withPatterns(Techniques.Tag.LONG_WAY); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 482: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026); asking for a pattern too was too slow to build
            case 483: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 484: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place
            case 485: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // a stop breather made a bodyguard every time (3 December 2026)
            case 486: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 487: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place
            case 488: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place
            case 489: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather();
            case 490: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // 4 to place, made harder for the ramp; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 491: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 492: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place
            case 493: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 494: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4);
            case 495: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3);
            case 496: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place; its recipe made a bodyguard every time, more than the floor allows (3 December 2026)
            case 497: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(2, 4); // was 4 to place: moved up the castle (Matt, 3 December 2026)
            case 498: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place
            case 499: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // more walls for the ramp (3 December 2026)
            case 500: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // 4 to place, boss
            default: return null;
        }
    }
}
