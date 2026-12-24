package io.github.mikbalyildiz.commons;

import java.security.SecureRandom;

/** Kısa, rastgele kimlikler. */
public final class Ids {

    // 0/O ya da 1/l/I yok; böylece sesli okunan ya da elle kopyalanan bir kimlik bozulmaz.
    private static final char[] ALPHABET = "23456789abcdefghjkmnpqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private Ids() {
    }

    /**
     * Karışmayan bir alfabeden {@code length} karakterlik rastgele bir kimlik;
     * kısa linkler, davet kodları ya da sipariş numaraları için uygundur.
     * Sekiz karakter yaklaşık 2^46 olasılık verir.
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

    /** Varsayılan 8 uzunlukla {@link #shortId(int)}. */
    public static String shortId() {
        return shortId(8);
    }
}
