package io.github.mikbalyildiz.commons;

import java.security.SecureRandom;

/** Rastgele parola üretimi. */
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
     * Her zaman bir küçük harf, bir büyük harf, bir rakam ve bir sembol içeren
     * {@code length} karakterlik (en az 8) bir parola üretir.
     * {@link SecureRandom} kullanır.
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

        // Garanti edilen karakterler hep başta kalmasın diye karıştır.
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
