package io.github.mikbalyildiz.klasorduzenle;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/** Produces destination paths that never overwrite an existing or already planned file. */
final class UniqueNames {

    private UniqueNames() {
    }

    /**
     * Returns {@code desired} if it is free, otherwise the first free variant of the
     * form {@code name (1).ext}, {@code name (2).ext}, and so on.
     *
     * @param reserved paths already claimed by earlier planned moves; the result is added to it
     */
    static Path resolve(Path desired, Set<Path> reserved) {
        Path candidate = desired;
        String fileName = desired.getFileName().toString();
        int dot = fileName.lastIndexOf('.');
        String base = dot > 0 ? fileName.substring(0, dot) : fileName;
        String ext = dot > 0 ? fileName.substring(dot) : "";
        int counter = 1;
        while (Files.exists(candidate) || reserved.contains(candidate)) {
            candidate = desired.resolveSibling(base + " (" + counter++ + ")" + ext);
        }
        reserved.add(candidate);
        return candidate;
    }
}
