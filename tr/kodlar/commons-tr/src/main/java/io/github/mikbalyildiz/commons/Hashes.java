package io.github.mikbalyildiz.commons;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/** Hex dizgi olarak özet (hash) değerleri. */
public final class Hashes {

    private Hashes() {
    }

    /**
     * {@code text} metninin UTF-8 baytlarının SHA-256 özeti, 64 küçük harfli hex hane olarak.
     * Sağlama ve önbellek anahtarları için uygundur. Parolalar için çıplak hash
     * kullanmayın; onun için bcrypt, scrypt ya da Argon2 kullanın.
     */
    public static String sha256Hex(String text) {
        Objects.requireNonNull(text, "text");
        return sha256Hex(text.getBytes(StandardCharsets.UTF_8));
    }

    /** Ham baytların SHA-256 özeti, 64 küçük harfli hex hane olarak. */
    public static String sha256Hex(byte[] data) {
        Objects.requireNonNull(data, "data");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // Her Java platformu SHA-256 sağlamak zorundadır.
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
