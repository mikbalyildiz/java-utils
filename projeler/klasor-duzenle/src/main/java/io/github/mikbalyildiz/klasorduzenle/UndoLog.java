package io.github.mikbalyildiz.klasorduzenle;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Records executed moves so they can be reverted later.
 *
 * <p>Each line holds the original and the new path relative to the organized folder,
 * separated by a tab. Entries are appended, so several runs can be undone at once.
 */
public final class UndoLog {

    /** File name of the log inside the organized folder. */
    public static final String FILE_NAME = "geri-al.log";

    private final Path root;
    private final Path logFile;

    public UndoLog(Path root) {
        this.root = root;
        this.logFile = root.resolve(FILE_NAME);
    }

    public Path file() {
        return logFile;
    }

    /** Appends one executed move to the log. */
    public void append(Move move) throws IOException {
        String line = root.relativize(move.source()) + "\t" + root.relativize(move.target()) + System.lineSeparator();
        Files.writeString(logFile, line, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** Result of an undo run. */
    public record UndoResult(int restored, List<String> skipped) {
    }

    /**
     * Moves every logged file back to where it came from, newest entry first.
     * Entries whose file is missing or whose original location is occupied are skipped.
     * The log is deleted when every entry was restored.
     */
    public UndoResult revert() throws IOException {
        if (!Files.exists(logFile)) {
            throw new IOException("Geri alma kaydi bulunamadi: " + logFile);
        }
        List<String> lines = new ArrayList<>(Files.readAllLines(logFile, StandardCharsets.UTF_8));
        Collections.reverse(lines);
        int restored = 0;
        List<String> skipped = new ArrayList<>();
        List<String> remaining = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split("\t", 2);
            if (parts.length != 2) {
                skipped.add(line + " (gecersiz satir)");
                continue;
            }
            Path original = root.resolve(parts[0]).normalize();
            Path moved = root.resolve(parts[1]).normalize();
            if (!original.startsWith(root) || !moved.startsWith(root)) {
                skipped.add(line + " (klasor disi yol)");
                continue;
            }
            if (!Files.exists(moved)) {
                skipped.add(parts[1] + " (dosya yok)");
                remaining.add(line);
            } else if (Files.exists(original)) {
                skipped.add(parts[0] + " (hedef dolu)");
                remaining.add(line);
            } else {
                Files.createDirectories(original.getParent());
                Files.move(moved, original);
                deleteEmptyParents(moved.getParent());
                restored++;
            }
        }
        if (remaining.isEmpty()) {
            Files.delete(logFile);
        } else {
            Collections.reverse(remaining);
            Files.write(logFile, remaining, StandardCharsets.UTF_8);
        }
        return new UndoResult(restored, skipped);
    }

    /** Removes directories left empty by the undo, stopping at the root folder. */
    private void deleteEmptyParents(Path dir) {
        Path current = dir;
        while (current != null && current.startsWith(root) && !current.equals(root)) {
            try (var entries = Files.list(current)) {
                if (entries.findAny().isPresent()) {
                    return;
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            try {
                Files.delete(current);
            } catch (IOException e) {
                return;
            }
            current = current.getParent();
        }
    }
}
