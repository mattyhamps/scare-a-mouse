package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/** Levels 501-650, the Third floor, where turn tiles come in. */
final class ThirdFloorRecipes {
    private ThirdFloorRecipes() {
    }

    /**
     * 501-650: the Third floor (Guard room, Toy room, Hall of mirrors, Bathhouse, Trophy room), 10x10.
     * Turn tiles come in at 501 and ramp up slowly: one animal and a short chain (501-506), a second
     * animal (507-509), then a trick (510-515). From 516 on the floor follows the Second floor's mix
     * (each level uses the recipe of the level 150 before it, so it's about as hard), with a turn tile
     * in about 1 level in 6 or 7. 650 is the boss.
     */
    static Recipe thirdFloor(int n) {
        String newTiles = "New: turn tiles! An animal that runs onto one goes the way it points.";
        switch (n) {
            case 501: return new Recipe(Animal.BEAR, 0, false, newTiles, Trick.PLAIN).withTurnTiles(1).withLesson();
            case 502: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 503: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 504: return new Recipe(Animal.BEAR, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 505: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 506: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 507: return new Recipe(Animal.LION, 0, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1).withLesson();
            case 508: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withTurnTiles(1).withLesson();
            case 509: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withLesson();
            case 510: return new Recipe(Animal.ELEPHANT, 0, false, "", Trick.WAITING_RUNNER).withCatches(1).withTurnTiles(1).withLesson();
            // 511-650 (4 December 2026): the rebuilt Second floor's mix one floor up (the recipe of the level 150 before).
            // Its 4-animal slots that became 3-animal ones get their 4-animal recipe back, the First floor's 14 moved
            // 4-animal recipes go to the later rooms, and a turn tile is in about 1 level in 3, only on recipes without
            // moves, a standoff, blockers, mouse turns or a waiting runner (a turn tile on an already hard recipe can
            // take forever to build).
            case 511: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 361
            case 512: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 362
            case 513: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // 4 to place again (it moved up from 363), turn tile
            case 514: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 364
            case 515: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // 4 to place again (it moved up from 365)
            case 516: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 366), turn tile
            case 517: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 367)
            case 518: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 368
            case 519: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 369), turn tile
            case 520: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 370)
            case 521: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 371
            case 522: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 372), turn tile
            case 523: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 373)
            case 524: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // 4 to place again (it moved up from 374)
            case 525: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 375
            case 526: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 376
            case 527: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 377's standoff made a bodyguard every time, beside 526's
            case 528: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 378, turn tile
            case 529: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 379; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 530: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 380
            case 531: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 381), turn tile
            case 532: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 382)
            case 533: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 383
            case 534: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 384
            case 535: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // 4 to place again (it moved up from 385), turn tile
            case 536: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 386
            case 537: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 204 on the First floor)
            case 538: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 388
            case 539: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // like 389, turn tile
            case 540: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // like 390
            case 541: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 391
            case 542: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 392), turn tile
            case 543: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 393)
            case 544: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 394
            case 545: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 395
            case 546: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0); // like 396
            case 547: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 397
            case 548: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 398), turn tile
            case 549: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 399)
            case 550: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 400)
            case 551: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 223 on the First floor), turn tile
            case 552: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 402)
            case 553: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // like 403
            case 554: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 404
            case 555: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 405, turn tile
            case 556: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 406
            case 557: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 407
            case 558: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 408), turn tile
            case 559: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 409; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 560: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 410
            case 561: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withHerrings(0, 1); // like 411
            case 562: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place (it moved up from 252 on the First floor), turn tile
            case 563: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3); // like 413
            case 564: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 414); a freeze-release, since plain 4 to place is easy
            case 565: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 415, turn tile
            case 566: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 416
            case 567: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 417; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 568: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 418; a turn tile was too slow here
            case 569: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // like 419
            case 570: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 420
            case 571: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 421
            case 572: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 265 on the First floor), turn tile; a freeze-release, since plain 4 to place is easy
            case 573: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 423)
            case 574: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // like 424
            case 575: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3).withTurnTiles(1); // like 425, turn tile
            case 576: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 426; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 577: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3); // like 427
            case 578: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 428, turn tile
            case 579: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 429; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 580: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 430
            case 581: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 431
            case 582: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 432
            case 583: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 274 on the First floor), turn tile; a freeze-release, since plain 4 to place is easy
            case 584: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 434
            case 585: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 435
            case 586: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 436; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 587: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 437); a freeze-release, since plain 4 to place is easy
            case 588: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 438)
            case 589: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 439, turn tile
            case 590: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 440)
            case 591: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 441; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 592: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 442
            case 593: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 443, turn tile
            case 594: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 444)
            case 595: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 445; walls were too slow with a standoff
            case 596: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 446), turn tile
            case 597: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 286 on the First floor)
            case 598: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withMouseTurns(2).withWalls(2, 4); // like 448
            case 599: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 288 on the First floor), turn tile
            case 600: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4); // like 450
            case 601: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 451; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 602: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 452
            case 603: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 453
            case 604: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place (it moved up from 297 on the First floor)
            case 605: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 455), turn tile
            case 606: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 456
            case 607: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 457
            case 608: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 458, turn tile
            case 609: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 459); a freeze-release, since plain 4 to place is easy
            case 610: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 300 on the First floor); a freeze-release, since plain 4 to place is easy
            case 611: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withHerrings(1, 0); // like 461
            case 612: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 462; no turn tile, so it isn't the same style as 608
            case 613: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place (it moved up from 309 on the First floor)
            case 614: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 464
            case 615: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 465; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 616: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 466
            case 617: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 467
            case 618: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 468
            case 619: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 469), turn tile
            case 620: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 470); a freeze-release, since plain 4 to place is easy
            case 621: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 471
            case 622: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 327 on the First floor), turn tile
            case 623: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 473)
            case 624: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 474; walls were too slow with a standoff
            case 625: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 475
            case 626: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place again (it moved up from 476), turn tile
            case 627: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 477; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 628: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place (it moved up from 332 on the First floor)
            case 629: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 479; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 630: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(2, 4); // like 480
            case 631: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // 4 to place again (it moved up from 481), turn tile
            case 632: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 482)
            case 633: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 483)
            case 634: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 484; walls, herrings, decoys and turn tiles were too slow with 4 to place
            case 635: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 485, turn tile
            case 636: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // 4 to place again (it moved up from 486)
            case 637: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 487
            case 638: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // 4 to place (it moved up from 334 on the First floor)
            case 639: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 489
            case 640: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0).withTurnTiles(1); // like 490, turn tile
            case 641: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 491
            case 642: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 492
            case 643: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 493
            case 644: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 494
            case 645: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // 4 to place (it moved up from 342 on the First floor), turn tile
            case 646: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 496
            case 647: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // 4 to place again (it moved up from 497)
            case 648: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 498
            case 649: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 499
            case 650: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 500; walls, herrings, decoys and turn tiles were too slow with 4 to place
            default: return null;
        }
    }
}
