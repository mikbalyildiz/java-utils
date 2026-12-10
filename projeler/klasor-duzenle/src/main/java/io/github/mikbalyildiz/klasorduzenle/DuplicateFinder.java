package io.github.mikbalyildiz.klasorduzenle;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Finds files with identical content using size pre-filtering and SHA-256. */
public final class DuplicateFinder {

    private static final Comparator<Path> KEEP_ORDER = Comparator
            .comparingInt((Path p) -> p.getFileName().toString().length())
            .thenComparing(p -> p.getFileName().toString());

    private DuplicateFinder() {
    }

    /**
     * Groups files by content. Only groups with two or more members are returned;
     * each group is sorted by name length, then name, so the first entry (usually the
     * original rather than a "copy" or "(1)" variant) is the one to keep.
     */
    public static List<List<Path>> find(List<Path> files) throws IOException {
        Map<Long, List<Path>> bySize = new TreeMap<>();
        for (Path file : files) {
            bySize.computeIfAbsent(Files.size(file), k -> new ArrayList<>()).add(file);
        }
        List<List<Path>> groups = new ArrayList<>();
        for (List<Path> sameSize : bySize.values()) {
            if (sameSize.size() < 2) {
                continue;
            }
            Map<String, List<Path>> byHash = new LinkedHashMap<>();
            for (Path file : sameSize) {
                byHash.computeIfAbsent(sha256(file), k -> new ArrayList<>()).add(file);
            }
            for (List<Path> group : byHash.values()) {
                if (group.size() > 1) {
                    group.sort(KEEP_ORDER);
                    groups.add(group);
                }
            }
        }
        return groups;
    }

    /** Returns the lower-case hexadecimal SHA-256 digest of a file. */
    public static String sha256(Path file) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by every Java platform", e);
        }
        byte[] buffer = new byte[64 * 1024];
        try (InputStream in = Files.newInputStream(file)) {
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
        }
        return HexFormat.of().formatHex(digest.digest());
    }
}
