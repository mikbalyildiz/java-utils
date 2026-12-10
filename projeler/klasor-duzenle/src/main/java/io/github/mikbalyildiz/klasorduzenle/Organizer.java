package io.github.mikbalyildiz.klasorduzenle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Plans and executes file moves inside a single folder. */
public final class Organizer {

    /** Folder that receives extra copies when duplicates are moved. */
    public static final String DUPLICATES_FOLDER = "Kopyalar";

    private final Path root;
    private final CategoryRules rules;
    private final ZoneId zone;

    public Organizer(Path root, CategoryRules rules) {
        this(root, rules, ZoneId.systemDefault());
    }

    public Organizer(Path root, CategoryRules rules, ZoneId zone) {
        this.root = root.toAbsolutePath().normalize();
        this.rules = rules;
        this.zone = zone;
    }

    public Path root() {
        return root;
    }

    /**
     * Lists the regular files directly inside the root folder, sorted by name.
     * Hidden files, sub folders and the undo log are ignored.
     */
    public List<Path> listFiles() throws IOException {
        try (Stream<Path> stream = Files.list(root)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> !p.getFileName().toString().startsWith("."))
                    .filter(p -> !p.getFileName().toString().equals(UndoLog.FILE_NAME))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();
        }
    }

    /** Plans moves into category folders based on file extension. */
    public List<Move> planByCategory(List<Path> files) {
        Set<Path> reserved = new HashSet<>();
        List<Move> moves = new ArrayList<>();
        for (Path file : files) {
            String category = rules.categoryOf(file.getFileName().toString());
            Path desired = root.resolve(category).resolve(file.getFileName());
            moves.add(new Move(file, UniqueNames.resolve(desired, reserved)));
        }
        return moves;
    }

    /** Plans moves into {@code yyyy/MM} folders based on the last modified time. */
    public List<Move> planByDate(List<Path> files) throws IOException {
        Set<Path> reserved = new HashSet<>();
        List<Move> moves = new ArrayList<>();
        for (Path file : files) {
            ZonedDateTime modified = Files.getLastModifiedTime(file).toInstant().atZone(zone);
            Path folder = root.resolve(String.valueOf(modified.getYear()))
                    .resolve(String.format("%02d", modified.getMonthValue()));
            moves.add(new Move(file, UniqueNames.resolve(folder.resolve(file.getFileName()), reserved)));
        }
        return moves;
    }

    /** Plans moving every copy except the first of each group into the duplicates folder. */
    public List<Move> planDuplicateMoves(List<List<Path>> groups) {
        Set<Path> reserved = new HashSet<>();
        List<Move> moves = new ArrayList<>();
        Path folder = root.resolve(DUPLICATES_FOLDER);
        for (List<Path> group : groups) {
            for (Path extra : group.subList(1, group.size())) {
                moves.add(new Move(extra, UniqueNames.resolve(folder.resolve(extra.getFileName()), reserved)));
            }
        }
        return moves;
    }

    /**
     * Executes the planned moves and records each one in the undo log.
     * A move is never allowed to replace an existing file.
     */
    public int execute(List<Move> moves, UndoLog log) throws IOException {
        int done = 0;
        for (Move move : moves) {
            if (move.source().equals(move.target())) {
                continue;
            }
            Files.createDirectories(move.target().getParent());
            // Files.move without REPLACE_EXISTING fails rather than overwriting.
            Files.move(move.source(), move.target());
            log.append(move);
            done++;
        }
        return done;
    }
}
