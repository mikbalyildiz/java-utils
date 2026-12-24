package io.github.mikbalyildiz.commons;

import java.security.SecureRandom;

/** Short random identifiers. */
public final class Ids {

    // No 0/O or 1/l/I, so an id read aloud or copied by hand survives.
    private static final char[] ALPHABET = "23456789abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private Ids() {
    }

    /**
     * A random id of {@code length} characters from an unambiguous alphabet,
     * suitable for short links, invite codes or order references.
     * Eight characters give about 2^46 possibilities.
     */
    public static String shortId(int length) {
        if (length < 1) {
            throw new IllegalArgumentException("length must be at least 1, got " + length);
        }
        char[] id = new char[length];
        for (int i = 0; i < length; i++) {
            id[i] = ALPHABET[RANDOM.nextInt(ALPHABET.length)];
        }
        return new String(id);
    }

    /** {@link #shortId(int)} with the default length of 8. */
    public static String shortId() {
        return shortId(8);
    }
}
