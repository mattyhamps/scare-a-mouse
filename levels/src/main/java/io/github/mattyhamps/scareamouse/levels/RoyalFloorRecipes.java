package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/** Levels 801-950, the Royal floor, where mousetraps come in. */
final class RoyalFloorRecipes {
    private RoyalFloorRecipes() {
    }

    /** The mouse-and-cats levels that open the Royal floor: {cats on the board, traps, cats in your hand}. Built by MousetrapLevels.catsOnly. */
    static final java.util.Map<Integer, int[]> TRAP_INTRO = new java.util.HashMap<>();
    static {
        TRAP_INTRO.put(801, new int[] {2, 1, 1});
        TRAP_INTRO.put(802, new int[] {1, 1, 2});
    }

    /**
     * 801-860: the Royal floor's first two rooms, the Royal chambers (801-830) and the Wardrobe (831-860), 10x10,
     * with fresh recipes. Mousetraps come in at 801 and ramp up slowly: two levels with only the mouse and cats
     * (the hole straight ahead with a trap in between), then steering around traps in longer chains (803-807), then
     * the second card at 808 with easy levels where you spring a trap first (808-811). After that a mix of easy and
     * hard levels, with traps in about 1 level in 5 and walls (footstools) in about 1 in 5 in the Royal chambers.
     * The Wardrobe has no walls (Matt's call).
     * 861-920: the Sitting room (861-890) and Tower stairs (891-920), the same mix with the new puzzle types in
     * docs/HISTORY.md worked in (two blockers and a waiting runner, moving levels with blockers, wrap-around chains
     * with traps, two traps to spring, turn tiles with traps), traps in 6 levels and walls (tea chests, stone
     * blocks) in 6 levels per room, and a few easy dog chains as breathers.
     * 921-950: the Throne room, the same mix with marble columns for walls. 950 is the floor's boss: like 800,
     * three animals to place and a couple of walls, plus a trap to spring.
     */
    static Recipe royalFloor(int n) {
        Trick plain = Trick.PLAIN;
        switch (n) {
            // 801-811: learning mousetraps (unchanged; lessons, so the variety rules leave them out): only the mouse and
            // cats (MousetrapLevels.catsOnly builds 801-802), steering around traps, then the second card and traps to spring
            case 801: return new Recipe(Animal.CAT, 0, false, "New: mousetraps!", plain).withLesson();
            case 802: return new Recipe(Animal.CAT, 0, false, "", plain).withCatches(1).withLesson();
            case 803: return new Recipe(Animal.BEAR, 0, false, "", plain).withMoves(Move.CATCH).withTraps(1, 1).withLesson();
            case 804: return new Recipe(Animal.LION, 0, false, "", plain).withMoves(Move.STOP).withTraps(1, 1).withLesson();
            case 805: return new Recipe(Animal.LION, 0, false, "", plain).withMoves(Move.CATCH).withTraps(1, 2).withLesson();
            case 806: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.CATCH).withTraps(1, 2).withLesson();
            case 807: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withMoves(Move.STOP).withTraps(1, 2).withLesson();
            case 808: return new Recipe(Animal.BEAR, 0, false, "New: sprung traps are safe!", plain).withSpringTraps(1).withLesson();
            case 809: return new Recipe(Animal.LION, 0, false, "", plain).withSpringTraps(1).withLesson();
            case 810: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withSpringTraps(1).withLesson();
            case 811: return new Recipe(Animal.BEAR, 0, false, "", plain).withMoves(Move.CATCH).withSpringTraps(1).withLesson();
            // 812-950 (Matt, 5 December 2026): the Fourth floor's recipes one floor up (the level 150 before), with about half
            // of the elephant starts changed to a bear, a dog or a cat whose chain runs through the mouse first (Matt:
            // elephant and lion starts get mundane), most with a catch mid-chain; mousetraps in
            // about 1 level in 4 (trap puzzle types swapped in, and traps on some of the Fourth floor's recipes), turn
            // tiles in about 1 in 4 (some with a trap too), no walls in the Wardrobe (Matt). 950 is the boss. After
            // Matt's sample play (6 December): one more to place in the dog breathers, the swerving bears and the cat starts.

            case 812: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // like 662
            case 813: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTurnTiles(1); // like 663, turn tile
            case 814: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 664)
            case 815: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // dog start, no catch builds after a dog or a waiting bear (was like 665)
            case 816: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withSpringTraps(2); // new: two traps to spring (was like 666)
            case 817: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE); // cat start (was like 667, turn tile)
            case 818: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // like 668
            case 819: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTraps(1, 2); // like 669
            case 820: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1); // bear start (was like 670)
            case 821: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withTraps(1, 2); // bear start, no catch builds after a dog or a waiting bear (was like 671, mousetraps)
            case 822: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 672
            case 823: return new Recipe(Animal.LION, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withSpringTraps(1); // new: turn tile and a trap to spring (was like 673)
            case 824: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN); // cat start (was like 674)
            case 825: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withTraps(1, 2); // like 675
            case 826: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // like 676 (a standoff built nothing)
            case 827: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // dog start, no catch builds after a dog or a waiting bear (was like 677, turn tile)
            case 828: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog start, no catch builds after a dog or a waiting bear dog breather (was like 678)
            case 829: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withTraps(1, 2); // like 679
            case 830: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 680)
            case 831: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // bear start, no catch builds after a dog or a waiting bear (was like 681, turn tile)
            case 832: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // new: wrap-around past traps (was like 682)
            case 833: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE); // like 683 (swerve and stop built nothing)
            case 834: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF); // like 684
            case 835: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1); // bear start (was like 685)
            case 836: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog start, no catch builds after a dog or a waiting bear dog breather (was like 686, turn tile)
            case 837: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE); // cat start (was like 687)
            case 838: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withSpringTraps(1); // like 688, a trap to spring
            case 839: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // bear start, no catch builds after a dog or a waiting bear (was like 689)
            case 840: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTurnTiles(1).withTraps(1, 2); // dog start, no catch builds after a dog or a waiting bear (was new: moving, turn tile and traps (was like 690))
            case 841: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 691)
            case 842: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // like 692
            case 843: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 693
            case 844: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTraps(1, 2); // like 694, mousetraps
            case 845: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 695
            case 846: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0); // like 696
            case 847: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // bear start (was like 697)
            case 848: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // new: walls and a trap to spring (was like 698)
            case 849: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN).withCatches(1); // cat start (was like 699, turn tile)
            case 850: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG); // like 700
            case 851: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1); // bear start (was like 701)
            case 852: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTraps(1, 2); // dog start, no catch builds after a dog or a waiting bear (was like 702)
            case 853: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(0, 1); // like 703
            case 854: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 704, turn tile
            case 855: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 705
            case 856: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTraps(1, 2); // bear start (was new: turn tile and a trap to spring, 4 to place (was like 706))
            case 857: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog start, no catch builds after a dog or a waiting bear dog breather (was like 707)
            case 858: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE); // cat start (was like 708)
            case 859: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // like 709
            case 860: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withTraps(1, 2); // like 710, turn tile
            case 861: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withWalls(1, 3); // bear start (was like 711)
            case 862: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN); // like 712
            case 863: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withSpringTraps(1); // like 713, a trap to spring
            case 864: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withTraps(1, 2); // like 714, mousetraps (two traps to spring forced a bodyguard next to 863)
            case 865: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 715, turn tile)
            case 866: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 716
            case 867: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // bear start, no catch builds after a dog or a waiting bear (was like 717)
            case 868: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withSpringTraps(1); // like 718, a trap to spring
            case 869: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withWalls(1, 3); // dog start, no catch builds after a dog or a waiting bear (was like 719, turn tile)
            case 870: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN); // cat start (was like 720)
            case 871: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 721
            case 872: return new Recipe(Animal.LION, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withSpringTraps(1); // new: turn tile and a trap to spring (was like 722)
            case 873: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 723
            case 874: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // like 724
            case 875: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withWalls(1, 3).withSpringTraps(1); // like 725, a trap to spring

            case 876: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 726, turn tile
            case 877: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 727
            case 878: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog start, no catch builds after a dog or a waiting bear dog breather (was like 728)
            case 879: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 729
            case 880: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 730)
            case 881: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // new: wrap-around past traps (was like 731)
            case 882: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withTraps(1, 2); // like 732, mousetraps
            case 883: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1); // bear start (was like 733, turn tile)
            case 884: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3); // bear start, no catch builds after a dog or a waiting bear (was like 734)
            case 885: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog start, no catch builds after a dog or a waiting bear dog breather (was like 735)
            case 886: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withTraps(1, 2); // like 736
            case 887: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 737, turn tile
            case 888: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1); // like 738 (a cat start here left 890 nothing to go with it)
            case 889: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 739)
            case 890: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTurnTiles(1).withTraps(1, 2); // dog start, no catch builds after a dog or a waiting bear (was new: moving, turn tile and traps (was like 740))
            case 891: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 741
            case 892: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // like 742
            case 893: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withTraps(1, 2); // bear start (was like 743)
            case 894: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 744, turn tile
            case 895: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER); // like 745 (a standoff built nothing)
            case 896: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 746
            case 897: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withSpringTraps(1); // cat start (was new: walls and a trap to spring (was like 747))

            case 898: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTraps(1, 2); // like 748, mousetraps
            case 899: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 749, turn tile
            case 900: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1); // bear start (was like 750)
            case 901: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // dog start, no catch builds after a dog or a waiting bear (was like 751)
            case 902: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN).withCatches(1).withWalls(2, 4); // cat start (was like 752)
            case 903: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 753
            case 904: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTraps(1, 2); // bear start, no catch builds after a dog or a waiting bear (was new: turn tile and a trap to spring, 4 to place (was like 754))
            case 905: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE); // like 755
            case 906: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withSpringTraps(1); // like 756, a trap to spring
            case 907: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // like 757

            case 908: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog start, no catch builds after a dog or a waiting bear dog breather (was like 758, turn tile)
            case 909: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 759
            case 910: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 760
            case 911: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withWalls(2, 4).withTraps(1, 2); // dog start, no catch builds after a dog or a waiting bear (was like 761, mousetraps)
            case 912: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 762, turn tile)
            case 913: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // new: wrap-around with a trap to spring (was like 763)
            case 914: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 764
            case 915: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withWalls(1, 3); // bear start (was like 765)
            case 916: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 766, turn tile
            case 917: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withWalls(1, 3).withTraps(1, 2); // bear start, no catch builds after a dog or a waiting bear (was like 767, a trap to spring)
            case 918: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog start, no catch builds after a dog or a waiting bear dog breather (was like 768)
            case 919: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTraps(1, 2); // like 769
            case 920: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withTurnTiles(1); // like 770, turn tile
            case 921: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3); // like 771
            case 922: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withSpringTraps(2); // new: two traps to spring (was like 772)
            case 923: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // dog start, no catch builds after a dog or a waiting bear (was like 773)
            case 924: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTraps(1, 2); // like 774, mousetraps
            case 925: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // bear start, no catch builds after a dog or a waiting bear (was like 775)
            case 926: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 776, turn tile
            case 927: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withTraps(1, 2); // like 777
            case 928: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // like 778

            case 929: return new Recipe(Animal.LION, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withSpringTraps(1); // new: turn tile and a trap to spring (was like 779)
            case 930: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withTraps(1, 2); // like 780, mousetraps (a trap to spring forced a bodyguard next to 929)
            case 931: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // dog start, no catch builds after a dog or a waiting bear (was like 781)
            case 932: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR); // like 782
            case 933: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 783, turn tile
            case 934: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // bear start, no catch builds after a dog or a waiting bear (was like 784)
            case 935: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 785
            case 936: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 786
            case 937: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // new: wrap-around past traps (was like 787)
            case 938: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 788
            case 939: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withBreather(); // dog breather (was like 789)
            case 940: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // dog start, no catch builds after a dog or a waiting bear (was like 790)
            case 941: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // cat start (was like 791, turn tile)
            case 942: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withTraps(1, 2); // like 792
            case 943: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1); // bear start (was like 793)
            case 944: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // bear start, no catch builds after a dog or a waiting bear (was like 794)
            case 945: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withTurnTiles(1).withTraps(1, 2); // new: moving, turn tile and traps (was like 795)
            case 946: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE); // like 796
            case 947: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE); // like 797
            case 948: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withTraps(1, 2); // like 798
            case 949: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 799
            case 950: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0).withTraps(1, 2); // the boss: like 800, mousetraps again now they go where a near miss would run (before, it only built with everything dropped, and Matt found it not hard)
            default: return null;
        }
    }
}
