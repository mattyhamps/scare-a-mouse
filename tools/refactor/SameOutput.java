package io.github.mattyhamps.scareamouse.levels;

import io.github.mattyhamps.scareamouse.engine.Json;
import io.github.mattyhamps.scareamouse.engine.Level;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Prints what the level maker would make, so two versions of the code can be compared (same_output.sh): every
 * level's recipe with all its fields, its simpler fallbacks and its rules, then, for every kind of recipe, the
 * first few candidate levels the builder makes from a fixed seed. If a change only moved code, both versions
 * print the same thing byte for byte, which also shows every random draw happened in the same order.
 *
 * <p>Usage: java ... SameOutput OUT_FILE [CANDIDATES_PER_RECIPE]
 */
public final class SameOutput {
    private SameOutput() {
    }

    public static void main(String[] args) throws Exception {
        int per = args.length > 1 ? Integer.parseInt(args[1]) : 5;
        try (PrintWriter out = new PrintWriter(args[0], "UTF-8")) {
            for (int n = 1; n <= 1100; n++) {
                Recipe r = Recipe.forLevel(n);
                out.println(n + " recipe " + describe(r));
                if (r != null) {
                    out.println(n + " planned " + describe(Recipe.planned(n)));
                    out.println(n + " key " + r.key() + " hand " + r.handSize() + " rules " + describe(r.rules()));
                    int k = 0;
                    for (Recipe s : r.simpler()) {
                        out.println(n + " simpler " + (++k) + " " + r.simplerStep(k) + " " + describe(s));
                    }
                }
            }
            Set<String> seen = new HashSet<>();
            for (int n = 61; n <= 1100; n++) {
                Recipe recipe = Recipe.forLevel(n);
                if (recipe == null || !seen.add(recipe.key())) {
                    continue;
                }
                Object rng = newRng(n * 1_000_003L);
                for (int k = 0; k < per; k++) {
                    String line;
                    try {
                        Level c = candidate(recipe, rng);
                        line = c == null ? "null" : Json.write(c.toJson());
                    } catch (RuntimeException e) {
                        line = "threw " + e;
                    }
                    out.println(n + " candidate " + k + " " + line);
                }
            }
        }
    }

    /** The builder's random source, found by name so this file compiles against versions where Rng lives elsewhere. */
    private static Class<?> rngClass() throws ClassNotFoundException {
        try {
            return Class.forName("io.github.mattyhamps.scareamouse.levels.Rng");
        } catch (ClassNotFoundException e) {
            return Class.forName("io.github.mattyhamps.scareamouse.levels.LevelGenerator$Rng");   // before it had its own file
        }
    }

    private static Object newRng(long seed) throws ReflectiveOperationException {
        java.lang.reflect.Constructor<?> c = rngClass().getDeclaredConstructor(long.class);
        c.setAccessible(true);
        return c.newInstance(seed);
    }

    /** ChainBuilder.candidate(recipe, rng, name); a RuntimeException it throws is passed on as it is. */
    private static Level candidate(Recipe recipe, Object rng) throws ReflectiveOperationException {
        java.lang.reflect.Method m = ChainBuilder.class.getDeclaredMethod("candidate", Recipe.class, rngClass(), String.class);
        m.setAccessible(true);
        try {
            return (Level) m.invoke(null, recipe, rng, "same-output");
        } catch (java.lang.reflect.InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException) {
                throw (RuntimeException) e.getCause();
            }
            throw e;
        }
    }

    /** Every field of an object (static ones left out), arrays spelled out. */
    private static String describe(Object o) throws IllegalAccessException {
        if (o == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder(o.getClass().getSimpleName()).append('{');
        for (Class<?> c = o.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            Field[] fields = c.getDeclaredFields();
            Arrays.sort(fields, (a, b) -> a.getName().compareTo(b.getName()));
            for (Field f : fields) {
                if (Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                Object v = f.get(o);
                String s = v instanceof Object[] ? Arrays.deepToString((Object[]) v)
                        : v instanceof int[] ? Arrays.toString((int[]) v) : String.valueOf(v);
                sb.append(f.getName()).append('=').append(s).append(' ');
            }
        }
        return sb.append('}').toString();
    }
}
