package io.github.mattyhamps.scareamouse.levels;

import java.util.List;

/**
 * The level maker's one source of random numbers: the same simple generator the original JavaScript tools used (a
 * 32-bit linear congruential RNG). Every method that draws is passed the same Rng, so a seed always gives the same
 * levels.
 */
final class Rng {
    private long state;

    Rng(long seed) {
        state = seed & 0xFFFFFFFFL;
    }

    double next() {
        state = (state * 1664525L + 1013904223L) & 0xFFFFFFFFL;
        return state / 4294967296.0;
    }

    int between(int lo, int hi) {
        return lo + (int) Math.floor(next() * (hi - lo + 1));
    }

    <T> T pick(List<T> list) {
        return list.get((int) Math.floor(next() * list.size()));
    }
}
