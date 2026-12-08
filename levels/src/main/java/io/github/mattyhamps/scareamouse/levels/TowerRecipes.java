package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Animal;
import io.github.mattyhamps.scareamouse.levels.Recipe.Move;
import io.github.mattyhamps.scareamouse.levels.Recipe.Trick;

/** Levels 951-1100, the Towers and roof and the Tower top, where trapdoors come in. */
public final class TowerRecipes {
    private TowerRecipes() {
    }


    /** The first trapdoor level, made by hand like level 1 (Matt): TrapdoorLevels.intro, through LevelsCli make. */
    public static final int TRAPDOOR_INTRO = 951;

    /**
     * 951-1100: the Towers and roof, 10x10: the Battlements (951-975), Aviary (976-1000), Watchtower (1001-1025),
     * Belfry (1026-1050) and Crown vault (1051-1075, the floor's boss at 1075), then the Tower top (1076-1100), the
     * finale, the hardest room, with walls again (about 1 level in 5, Matt) and the castle's last boss at 1100.
     * The floor's rooms have 25 levels each so every room ends on a 5 or a 0 (Matt).
     * Trapdoors come in at 951 (made by hand, TrapdoorLevels.intro: no recipe here), then five easy levels to learn
     * them (952-956, lessons). No walls on this floor (Matt) until the Tower top.
     * Rebuilt for variety (Matt, 6 December 2026): 957-1100 are the Royal floor's recipes one floor up (962-1100 take
     * 812-950; 957-961 take 817, 819, 820, 822 and 824), without their walls before the Tower top, with trapdoors in
     * about 1 level in 4 (42 recipes, spread evenly, never on a breather or a cat start), mousetraps in about 1 in 5
     * (a trapdoor takes the place of a placed mousetrap) and turn tiles in about 1 in 4, like the Royal floor.
     */
    static Recipe towersFloor(int n) {
        Trick plain = Trick.PLAIN, free = Trick.FREEZE_RELEASE, wait = Trick.WAITING_RUNNER;
        switch (n) {
            // learning trapdoors: a chain through a trapdoor, slowly longer, then a second animal to place
            case 952: return new Recipe(Animal.DOG, 0, false, "", plain).withTrapdoors(1).withLesson();
            case 953: return new Recipe(Animal.BEAR, 0, false, "", plain).withTrapdoors(1).withLesson();
            case 954: return new Recipe(Animal.LION, 0, false, "", plain).withTrapdoors(1).withLesson();
            case 955: return new Recipe(Animal.BEAR, 0, false, "", plain).withCatches(1).withTrapdoors(1).withLesson();
            case 956: return new Recipe(Animal.ELEPHANT, 0, false, "", plain).withTrapdoors(1).withLesson();
            // the rest of the Battlements
            case 957: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 817
            case 958: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withSpringTraps(1); // like 819, with a trap to spring instead (one to steer around never counted here)
            case 959: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTrapdoors(1); // like 820
            case 960: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 822
            case 961: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN).withTurnTiles(1); // like 824
            case 962: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // like 815: a dog start, so it isn't a second wrap-around next to 961 (812's cat start was)
            case 963: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTurnTiles(1).withTrapdoors(1); // like 813
            case 964: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 814 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 965: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTurnTiles(1); // like 815
            case 966: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withSpringTraps(2).withTrapdoors(1); // like 816
            case 967: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE); // like 817
            case 968: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTurnTiles(1); // like 818
            case 969: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTraps(1, 2); // like 819
            case 970: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTrapdoors(1); // like 820
            case 971: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTraps(1, 2); // like 821
            case 972: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 822
            case 973: return new Recipe(Animal.LION, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withSpringTraps(1).withTrapdoors(1); // like 823
            case 974: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN).withTurnTiles(1); // like 824
            case 975: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withSpringTraps(1); // like 825, with a trap to spring instead (one to steer around never counted here)
            // the Aviary
            case 976: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER); // like 826
            case 977: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTrapdoors(1); // like 827
            case 978: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 828 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 979: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withSpringTraps(1); // like 829, with a trap to spring instead (one to steer around never counted here)
            case 980: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 830 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 981: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTrapdoors(1); // like 831
            case 982: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 832
            case 983: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 833
            case 984: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withPlaced(Move.STANDOFF).withTrapdoors(1); // like 834
            case 985: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1); // like 835
            case 986: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 836 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 987: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 837
            case 988: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withSpringTraps(1).withTrapdoors(1); // like 838
            case 989: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // like 839
            case 990: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTurnTiles(1).withTrapdoors(1); // like 840
            case 991: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 841 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 992: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTurnTiles(1); // like 842
            case 993: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // like 843, with a trap to spring instead (one to steer around never counted here)
            case 994: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTraps(1, 2); // like 844
            case 995: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTrapdoors(1); // like 845
            case 996: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(1, 0); // like 846
            case 997: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTurnTiles(1); // like 847
            case 998: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withSpringTraps(1).withTrapdoors(1); // like 848
            case 999: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN).withCatches(1); // like 849
            case 1000: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withTurnTiles(1); // like 850
            // the Watchtower
            case 1001: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1); // like 851
            case 1002: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTrapdoors(1); // like 852
            case 1003: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withHerrings(0, 1).withTurnTiles(1); // like 853
            case 1004: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 854
            case 1005: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 855
            case 1006: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTrapdoors(1); // like 856
            case 1007: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 857 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1008: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE); // like 858
            case 1009: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTrapdoors(1); // like 859
            case 1010: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withSpringTraps(1); // like 860, with a trap to spring instead (one to steer around never counted here)
            case 1011: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1); // like 861
            case 1012: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.PLAIN).withTrapdoors(1); // like 862
            case 1013: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // like 863
            case 1014: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withTraps(1, 2); // like 864
            case 1015: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 865 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1016: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTrapdoors(1); // like 866
            case 1017: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH); // like 867
            case 1018: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withSpringTraps(1); // like 868
            case 1019: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTrapdoors(1); // like 869
            case 1020: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN).withTurnTiles(1); // like 870
            case 1021: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER); // like 871
            case 1022: return new Recipe(Animal.LION, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withSpringTraps(1); // like 872
            case 1023: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTrapdoors(1); // like 873
            case 1024: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTurnTiles(1); // like 874
            case 1025: return new Recipe(Animal.CAT, 1, true, "", Trick.FREEZE_RELEASE).withCatches(1).withSpringTraps(1); // like 875
            // the Belfry
            case 1026: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 876
            case 1027: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTrapdoors(1); // like 877
            case 1028: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 878 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1029: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTrapdoors(1); // like 879
            case 1030: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 880 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1031: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 881
            case 1032: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withTraps(1, 2); // like 882
            case 1033: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1); // like 883
            case 1034: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTrapdoors(1); // like 884
            case 1035: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 885 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1036: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withSpringTraps(1); // like 886, with a trap to spring instead (one to steer around never counted here)
            case 1037: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withTrapdoors(1); // like 887
            case 1038: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withHerrings(0, 1); // like 888
            case 1039: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 889 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1040: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.PLAIN).withTurnTiles(1).withSpringTraps(1); // like 890 but an elephant start, with a trap to spring instead (one to steer around never counted here)
            case 1041: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTrapdoors(1); // like 891
            case 1042: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTurnTiles(1); // like 892
            case 1043: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTraps(1, 2); // like 893
            case 1044: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 894
            case 1045: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withTrapdoors(1); // like 895
            case 1046: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH); // like 896
            case 1047: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // like 897 but a lion start (a cat start with a trap to spring didn't build)
            case 1048: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTrapdoors(1); // like 898
            case 1049: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 899
            case 1050: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1); // like 900
            // the Crown vault, then the floor's boss at 1075
            case 1051: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTrapdoors(1); // like 901
            case 1052: return new Recipe(Animal.CAT, 2, true, "", Trick.PLAIN).withCatches(1); // like 902
            case 1053: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withTurnTiles(1); // like 903
            case 1054: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTraps(1, 2); // like 904
            case 1055: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTrapdoors(1); // like 905
            case 1056: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withSpringTraps(1); // like 906
            case 1057: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1); // like 907
            case 1058: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 908 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1059: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTrapdoors(1); // like 909
            case 1060: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // like 910, with a trap to spring instead (one to steer around never counted here)
            case 1061: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTrapdoors(1); // like 911
            case 1062: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 912 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1063: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // like 913
            case 1064: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.WAITING_RUNNER).withCatches(1).withBreather(); // like 914
            case 1065: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1); // like 915
            case 1066: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withTrapdoors(1); // like 916
            case 1067: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // like 917 but a lion start, with a trap to spring instead (one to steer around never counted here)
            case 1068: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 918 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1069: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTraps(1, 2); // like 919
            case 1070: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withTrapdoors(1); // like 920
            case 1071: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER); // like 921
            case 1072: return new Recipe(Animal.LION, 1, false, "", Trick.PLAIN).withSpringTraps(2); // like 922
            case 1073: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTrapdoors(1); // like 923
            case 1074: return new Recipe(Animal.LION, 2, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTraps(1, 2); // like 924
            case 1075: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withHerrings(1, 0).withTraps(1, 2).withTrapdoors(1); // the floor's boss: 4 to place, a red herring, mousetraps and a trapdoor (no walls before the Tower top)
            // the Tower top: the finale, walls again in about 1 level in 5, and the castle's last boss at 1100
            case 1076: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 926
            case 1077: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withTrapdoors(1); // like 927
            case 1078: return new Recipe(Animal.CAT, 2, true, "", Trick.FREEZE_RELEASE).withCatches(1).withTurnTiles(1); // like 928
            case 1079: return new Recipe(Animal.LION, 1, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1).withSpringTraps(1); // like 929
            case 1080: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.WAITING_RUNNER).withWalls(1, 3).withTrapdoors(1); // like 930
            case 1081: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN); // like 931
            case 1082: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.DOG, Animal.BEAR).withTurnTiles(1); // like 932
            case 1083: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 933
            case 1084: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withTrapdoors(1); // like 934
            case 1085: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withCatches(1).withBreather(); // like 935
            case 1086: return new Recipe(Animal.LION, 2, false, "", Trick.FREEZE_RELEASE).withSpringTraps(1); // like 936, with a trap to spring instead (one to steer around never counted here)
            case 1087: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withTraps(1, 2); // like 937
            case 1088: return new Recipe(Animal.LION, 3, false, "", Trick.PLAIN).withMoves(Move.CATCH).withTrapdoors(1); // like 938
            case 1089: return new Recipe(Animal.DOG, 3, false, "", Trick.PLAIN).withBreather(); // like 939 with one more to place (Matt: 1015 with 3 was too easy this late)
            case 1090: return new Recipe(Animal.DOG, 2, false, "", Trick.PLAIN).withTrapdoors(1); // like 940
            case 1091: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE).withWalls(1, 3); // like 941
            case 1092: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.FREEZE_RELEASE).withBlockers(Animal.CAT, Animal.DOG).withTraps(1, 2); // like 942
            case 1093: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withCatches(1).withTurnTiles(1); // like 943
            case 1094: return new Recipe(Animal.BEAR, 2, false, "", Trick.PLAIN).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 944
            case 1095: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.CATCH).withTurnTiles(1).withTrapdoors(1); // like 945
            case 1096: return new Recipe(Animal.LION, 3, false, "", Trick.FREEZE_RELEASE).withTurnTiles(1); // like 946
            case 1097: return new Recipe(Animal.CAT, 3, true, "", Trick.FREEZE_RELEASE); // like 947
            case 1098: return new Recipe(Animal.ELEPHANT, 3, false, "", Trick.WAITING_RUNNER).withTrapdoors(1); // like 948
            case 1099: return new Recipe(Animal.ELEPHANT, 1, false, "", Trick.FREEZE_RELEASE).withMoves(Move.SWERVE, Move.CATCH).withWalls(2, 4); // like 949
            case 1100: return new Recipe(Animal.ELEPHANT, 2, false, "", Trick.FREEZE_RELEASE).withWalls(1, 3).withHerrings(1, 0).withSpringTraps(1).withTrapdoors(1); // the castle's last boss: the Royal floor boss's recipe (4 to place, walls, a red herring, mousetraps) with a trapdoor, and a trap to spring (one to steer around never counted here)
            default: return null;
        }
    }
}
