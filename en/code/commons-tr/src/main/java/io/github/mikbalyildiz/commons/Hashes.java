package io.github.mikbalyildiz.commons;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

/** Message digests as hex strings. */
public final class Hashes {

    private Hashes() {
    }

    /**
     * SHA-256 of the UTF-8 bytes of {@code text}, as 64 lower case hex digits.
     * Good for checksums and cache keys. Do not use a bare hash for passwords;
     * use bcrypt, scrypt or Argon2 for that.
     */
    public static String sha256Hex(String text) {
        Objects.requireNonNull(text, "text");
        return sha256Hex(text.getBytes(StandardCharsets.UTF_8));
    }

    /** SHA-256 of raw bytes, as 64 lower case hex digits. */
    public static String sha256Hex(byte[] data) {
        Objects.requireNonNull(data, "data");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // Every Java platform is required to provide SHA-256.
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
