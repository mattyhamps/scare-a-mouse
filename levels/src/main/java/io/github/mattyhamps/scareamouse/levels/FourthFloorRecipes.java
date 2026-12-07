package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/** Levels 651-800, the Fourth floor. */
final class FourthFloorRecipes {
    private FourthFloorRecipes() {
    }

    /**
     * 651-800: the Fourth floor (Treasury, Music room, Sewing room, Guest bedrooms, Clock tower), 10x10, climbing from
     * about 22 to 23.5 (Matt, 5 December 2026). Nothing new to learn. The Third floor's recipes one floor up (the level
     * 150 before; 651-660 take the Trophy room's first ten), with about a third swapped for newer kinds of puzzle (Matt:
     * less of the same), walls on more of the 4-animal freeze-releases as the floor climbs, and a turn tile in about 1
     * level in 4. The first drums and gears are announced, since round walls could be mistaken for animals. 800 is the boss.
     */
    static Recipe fourthFloor(int n) {
        switch (n) {
            case 651: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 621)
            case 652: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 622, turn tile
            case 653: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 623)
            case 654: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 624)
            case 655: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 625
            case 656: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 626, turn tile
            case 657: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 627)
            case 658: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 628
            case 659: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 629
            case 660: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH); // new type (was like 630)
            case 661: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 511
            case 662: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // new type, 4 to place (was like 512), turn tile
            case 663: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 513)
            case 664: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 514
            case 665: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withHerrings(0, 1); // like 515, a decoy
            case 666: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 516, turn tile
            case 667: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 517
            case 668: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 518)
            case 669: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 519, turn tile
            case 670: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 520
            case 671: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 521
            case 672: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 522)
            case 673: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 523, turn tile
            case 674: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 524
            case 675: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 525
            case 676: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 526
            case 677: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 527)
            case 678: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 528, turn tile
            case 679: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 529
            case 680: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 530
            case 681: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 531, turn tile
            case 682: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 532)
            case 683: return new Recipe(Animal.ELEPHANT, 1, false, "New: drums! Animals can't run through them.", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.STOP).withWalls(1, 3); // new type (was like 533), walls
            case 684: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withWalls(1, 3); // like 534
            case 685: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withHerrings(0, 1); // like 535, a decoy
            case 686: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 536, turn tile
            case 687: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 537
            case 688: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 538)
            case 689: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // like 539, turn tile
            case 690: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(0, 1); // like 540
            case 691: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 541
            case 692: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 542)
            case 693: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 543, turn tile
            case 694: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 544)
            case 695: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 545)
            case 696: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(1, 0); // like 546
            case 697: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH); // new type (was like 547)
            case 698: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 548, turn tile
            case 699: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // like 549
            case 700: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 550)
            case 701: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 551, turn tile
            case 702: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // like 552
            case 703: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(2, 4).withHerrings(0, 1); // like 553, a decoy
            case 704: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // new type, 4 to place (was like 554), turn tile
            case 705: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 555
            case 706: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withCatches(1); // like 556
            case 707: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 557, turn tile
            case 708: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 558
            case 709: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 559)
            case 710: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 560, walls, turn tile
            case 711: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withHerrings(0, 1); // like 561
            case 712: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // like 562
            case 713: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3).withTurnTiles(1); // like 563, turn tile
            case 714: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 564)
            case 715: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 565
            case 716: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 566, turn tile
            case 717: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 567)
            case 718: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 568)
            case 719: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withWalls(1, 3).withTurnTiles(1); // like 569, turn tile
            case 720: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.STOP); // new type (was like 570)
            case 721: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 571
            case 722: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 572); not a cat wrap-around, which 725 already is
            case 723: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 573
            case 724: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 574)
            case 725: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3).withTurnTiles(1); // like 575, turn tile
            case 726: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 576
            case 727: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 577)
            case 728: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 578, turn tile
            case 729: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 579
            case 730: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 580
            case 731: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 581
            case 732: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // like 582
            case 733: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 583, turn tile
            case 734: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 584)
            case 735: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 585
            case 736: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 586)
            case 737: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 587, walls, turn tile
            case 738: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 588)
            case 739: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 589
            case 740: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 590, turn tile
            case 741: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 591
            case 742: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 592)
            case 743: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 593, walls, turn tile
            case 744: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 594
            case 745: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 595
            case 746: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 596)
            case 747: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 597, walls, turn tile
            case 748: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 598)
            case 749: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 599, walls
            case 750: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withMoves(Move.SWERVE, Move.CATCH); // new type (was like 600)
            case 751: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 601)
            case 752: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 602
            case 753: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 603
            case 754: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 604
            case 755: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 605, turn tile
            case 756: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 606)
            case 757: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 607)
            case 758: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 608, turn tile
            case 759: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 609, walls
            case 760: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 610
            case 761: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4).withHerrings(1, 0); // like 611
            case 762: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 612, turn tile
            case 763: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 613)
            case 764: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 614
            case 765: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 615, walls, turn tile
            case 766: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 616
            case 767: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withWalls(1, 3); // was a new type with a stop, which made a bodyguard every time, beside 768's
            case 768: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.STOP).withBreather(); // like 618
            case 769: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 619)
            case 770: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 620, walls, turn tile
            case 771: return new Recipe(Animal.ELEPHANT, 2, false, "New: gears! Animals can't run through them.", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 621)
            case 772: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 622
            case 773: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 623)
            case 774: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type (was like 624)
            case 775: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 625
            case 776: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 626, turn tile
            case 777: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 627
            case 778: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 628)
            case 779: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 629
            case 780: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // new type (was like 630); a swerve and catch made an escort every time, like 778's
            case 781: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTurnTiles(1); // like 631, turn tile
            case 782: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type, 4 to place (was like 632)
            case 783: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 633
            case 784: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 634
            case 785: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1).withBreather(); // like 635, turn tile
            case 786: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 636
            case 787: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // new type (was like 637)
            case 788: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // new type, 4 to place (was like 638)
            case 789: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 639
            case 790: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // was 800's, swapped with the boss (Matt: the boss should be the harder one)
            case 791: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 641, walls, turn tile
            case 792: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // new type, 4 to place (was like 642)
            case 793: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 643
            case 794: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 644
            case 795: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 645, walls, turn tile
            case 796: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 646
            case 797: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // new type, 4 to place (was like 647)
            case 798: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 648
            case 799: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 649
            case 800: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0); // the boss: was 790's, the harder of the two (Matt)
            default: return null;
        }
    }
}
