package io.github.mikbalyildiz.klasorduzenle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OrganizerTest {

    @TempDir
    Path root;

    private Path file(String name, String content) throws Exception {
        return Files.writeString(root.resolve(name), content);
    }

    private int run(String... args) {
        PrintStream sink = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        return Main.run(args, sink, sink);
    }

    @Test
    void categorizesFilesByExtension() throws Exception {
        file("foto.png", "a");
        file("rapor.pdf", "b");
        file("notlar", "c");
        Files.createDirectory(root.resolve("altklasor"));

        assertEquals(0, run(root.toString(), "--uygula"));

        assertTrue(Files.exists(root.resolve("Resimler/foto.png")));
        assertTrue(Files.exists(root.resolve("Belgeler/rapor.pdf")));
        assertTrue(Files.exists(root.resolve("Diger/notlar")));
        assertTrue(Files.isDirectory(root.resolve("altklasor")), "sub folders are left alone");
        assertTrue(Files.exists(root.resolve(UndoLog.FILE_NAME)));
    }

    @Test
    void dryRunIsTheDefaultAndChangesNothing() throws Exception {
        file("foto.png", "a");

        assertEquals(0, run(root.toString()));

        assertTrue(Files.exists(root.resolve("foto.png")));
        assertFalse(Files.exists(root.resolve("Resimler")));
        assertFalse(Files.exists(root.resolve(UndoLog.FILE_NAME)));
    }

    @Test
    void neverOverwritesAndAddsNumberSuffix() throws Exception {
        Files.createDirectories(root.resolve("Resimler"));
        Files.writeString(root.resolve("Resimler/foto.png"), "existing");
        Files.writeString(root.resolve("Resimler/foto (1).png"), "existing too");
        file("foto.png", "new");

        assertEquals(0, run(root.toString(), "--uygula"));

        assertEquals("existing", Files.readString(root.resolve("Resimler/foto.png")));
        assertEquals("existing too", Files.readString(root.resolve("Resimler/foto (1).png")));
        assertEquals("new", Files.readString(root.resolve("Resimler/foto (2).png")));
    }

    @Test
    void plannedMovesDoNotCollideWithEachOther() throws Exception {
        Path a = file("a.txt", "1");
        Organizer organizer = new Organizer(root, CategoryRules.defaults());
        Path target = root.resolve("Belgeler/a.txt");

        List<Move> moves = organizer.planByCategory(List.of(a, a));

        assertEquals(target, moves.get(0).target());
        assertEquals(root.resolve("Belgeler/a (1).txt"), moves.get(1).target());
    }

    @Test
    void organizesByModificationDate() throws Exception {
        Path f = file("eski.txt", "x");
        ZonedDateTime when = ZonedDateTime.of(2026, 12, 3, 10, 0, 0, 0, ZoneOffset.UTC);
        Files.setLastModifiedTime(f, FileTime.from(when.toInstant()));
        Organizer organizer = new Organizer(root, CategoryRules.defaults(), ZoneOffset.UTC);

        List<Move> moves = organizer.planByDate(organizer.listFiles());

        assertEquals(root.resolve("2026/12/eski.txt"), moves.get(0).target());
    }

    @Test
    void findsDuplicatesBySha256() throws Exception {
        file("a.txt", "same content");
        file("b.txt", "same content");
        file("c.txt", "same length!");
        file("d.txt", "unique");
        Organizer organizer = new Organizer(root, CategoryRules.defaults());

        List<List<Path>> groups = DuplicateFinder.find(organizer.listFiles());

        assertEquals(1, groups.size());
        assertEquals(List.of(root.resolve("a.txt"), root.resolve("b.txt")), groups.get(0));
    }

    @Test
    void duplicateReportOnlyMovesNothing() throws Exception {
        file("a.txt", "same");
        file("b.txt", "same");

        assertEquals(0, run(root.toString(), "--kopyalar", "--uygula"));

        assertTrue(Files.exists(root.resolve("a.txt")));
        assertTrue(Files.exists(root.resolve("b.txt")));
    }

    @Test
    void movesExtraDuplicatesAndKeepsFirst() throws Exception {
        file("a.txt", "same");
        file("b.txt", "same");

        assertEquals(0, run(root.toString(), "--kopyalari-tasi", "--uygula"));

        assertTrue(Files.exists(root.resolve("a.txt")));
        assertFalse(Files.exists(root.resolve("b.txt")));
        assertTrue(Files.exists(root.resolve("Kopyalar/b.txt")));
    }

    @Test
    void undoRestoresOriginalLayout() throws Exception {
        file("foto.png", "a");
        file("rapor.pdf", "b");

        assertEquals(0, run(root.toString(), "--uygula"));
        assertFalse(Files.exists(root.resolve("foto.png")));

        assertEquals(0, run(root.toString(), "--geri-al"));

        assertEquals("a", Files.readString(root.resolve("foto.png")));
        assertEquals("b", Files.readString(root.resolve("rapor.pdf")));
        assertFalse(Files.exists(root.resolve("Resimler")), "empty category folders are removed");
        assertFalse(Files.exists(root.resolve(UndoLog.FILE_NAME)));
    }

    @Test
    void undoSkipsWhenOriginalLocationIsTaken() throws Exception {
        file("foto.png", "a");
        assertEquals(0, run(root.toString(), "--uygula"));
        file("foto.png", "newer");

        UndoLog.UndoResult result = new UndoLog(root).revert();

        assertEquals(0, result.restored());
        assertEquals("newer", Files.readString(root.resolve("foto.png")));
        assertTrue(Files.exists(root.resolve("Resimler/foto.png")));
        assertTrue(Files.exists(root.resolve(UndoLog.FILE_NAME)), "log kept for the skipped entry");
    }

    @Test
    void rejectsUnknownOptionsAndMissingFolder() {
        assertEquals(2, run("--bilinmeyen"));
        assertEquals(2, run());
        assertEquals(1, run(root.resolve("yok").toString()));
    }
}
