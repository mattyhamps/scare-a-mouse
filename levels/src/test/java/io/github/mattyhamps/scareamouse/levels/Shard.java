package io.github.mattyhamps.scareamouse.levels;

/**
 * Lets CI split a slow test across several jobs: -Dtest.shard=2/4 runs the second quarter of its levels or
 * recipes. Without it (the default) everything runs. Checks across the whole game run in the first shard only.
 */
final class Shard {
    static final int INDEX, COUNT;

    static {
        String s = System.getProperty("test.shard", "");
        if (s.matches("\\d+/\\d+")) {
            INDEX = Integer.parseInt(s.substring(0, s.indexOf('/')));
            COUNT = Integer.parseInt(s.substring(s.indexOf('/') + 1));
            if (INDEX < 1 || INDEX > COUNT) {
                throw new IllegalArgumentException("test.shard should be i/n with 1 <= i <= n: " + s);
            }
        } else if (s.isEmpty()) {
            INDEX = 1;
            COUNT = 1;
        } else {
            throw new IllegalArgumentException("test.shard should look like 2/4: " + s);
        }
    }

    private Shard() {
    }

    /** Whether item k (0, 1, 2, ...) belongs to this shard: items are dealt out in turn, so the shards stay even. */
    static boolean mine(int k) {
        return k % COUNT == INDEX - 1;
    }

    static boolean first() {
        return INDEX == 1;
    }
}
