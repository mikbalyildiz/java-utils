package io.github.mikbalyildiz.commons;

import java.security.SecureRandom;

/** Random password generation. */
public final class Passwords {

    private static final String LOWER = "abcdefghijkmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String DIGITS = "23456789";
    private static final String SYMBOLS = "!@#$%&*?-_=+";
    private static final String ALL = LOWER + UPPER + DIGITS + SYMBOLS;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Passwords() {
    }

    /**
     * Generates a password of {@code length} characters (at least 8) that
     * always contains a lower case letter, an upper case letter, a digit and
     * a symbol. Uses {@link SecureRandom}.
     */
    public static String generate(int length) {
        if (length < 8) {
            throw new IllegalArgumentException("length must be at least 8, got " + length);
        }

        char[] password = new char[length];
        password[0] = pick(LOWER);
        password[1] = pick(UPPER);
        password[2] = pick(DIGITS);
        password[3] = pick(SYMBOLS);
        for (int i = 4; i < length; i++) {
            password[i] = pick(ALL);
        }

        // Shuffle so the guaranteed characters are not always at the front.
        for (int i = length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = password[i];
            password[i] = password[j];
            password[j] = tmp;
        }
        return new String(password);
    }

    private static char pick(String chars) {
        return chars.charAt(RANDOM.nextInt(chars.length()));
    }
}
