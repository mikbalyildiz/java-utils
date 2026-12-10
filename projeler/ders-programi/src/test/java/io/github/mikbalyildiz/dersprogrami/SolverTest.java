package io.github.mikbalyildiz.dersprogrami;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SolverTest {

    private static final String SAMPLE = """
            gunler: Pzt, Sal, Car
            saat: 4
            ardisik: 2
            ogretmen: Ayse | Pzt-1, Pzt-2, Sal-1
            ogretmen: Mehmet | Car-4
            ogretmen: Zeynep
            sinif: A | Mat=Ayse:4, Fiz=Mehmet:3, Tr=Zeynep:3
            sinif: B | Mat=Ayse:4, Fiz=Mehmet:3, Tr=Zeynep:4
            """;

    @ParameterizedTest
    @ValueSource(longs = {0, 1, 42, 2026, -7})
    void satisfiesEveryConstraint(long seed) throws Exception {
        Config cfg = ConfigParser.parse(SAMPLE);
        assertValid(new Solver(cfg).solve(seed));
    }

    @Test
    void solvesBundledExample() throws Exception {
        Config cfg = ConfigParser.parse(Path.of("ornek/okul.txt"));
        assertValid(new Solver(cfg).solve(7));
    }

    @Test
    void sameSeedGivesSameTimetable() throws Exception {
        Config cfg = ConfigParser.parse(SAMPLE);
        assertEquals(Renderer.toText(new Solver(cfg).solve(5)), Renderer.toText(new Solver(cfg).solve(5)));
    }

    @Test
    void respectsUnavailableSlots() throws Exception {
        Config cfg = ConfigParser.parse(SAMPLE);
        Timetable table = new Solver(cfg).solve(3);
        for (int s : cfg.unavailable().get("Ayse")) {
            assertNull(table.teacherCell("Ayse", s), "Ayse teaches in " + cfg.describe(s));
        }
    }

    @Test
    void detectsTooManyHoursForClass() {
        Config cfg = ConfigParser.parse("""
                gunler: Pzt
                saat: 2
                ogretmen: Ayse
                sinif: A | Mat=Ayse:3
                """);
        assertThrows(UnsolvableException.class, () -> new Solver(cfg).solve(0));
    }

    @Test
    void detectsUnsolvableByExhaustiveSearch() {
        // With one consecutive hour allowed, A must take Ayse in periods 1
        // and 3 and B must take Ali in periods 1 and 3. That leaves both
        // teachers free only in period 2, where class C cannot have two
        // lessons at once. Capacity checks pass, so only the search can tell.
        Config cfg = ConfigParser.parse("""
                gunler: Pzt
                saat: 3
                ardisik: 1
                ogretmen: Ayse
                ogretmen: Ali
                sinif: A | Mat=Ayse:2
                sinif: B | Tr=Ali:2
                sinif: C | Geo=Ayse:1, Bio=Ali:1
                """);
        UnsolvableException e = assertThrows(UnsolvableException.class, () -> new Solver(cfg).solve(0));
        assertTrue(e.getMessage().contains("no timetable"));
    }

    @Test
    void rejectsUnknownTeacher() {
        assertThrows(IllegalArgumentException.class, () -> ConfigParser.parse("""
                gunler: Pzt
                saat: 2
                sinif: A | Mat=Nobody:1
                """));
    }

    private static void assertValid(Timetable table) {
        Config cfg = table.config();
        for (int c = 0; c < cfg.classes().size(); c++) {
            // Every lesson gets exactly its weekly hours.
            for (Config.Lesson lesson : cfg.classes().get(c).lessons()) {
                assertEquals(lesson.hours(), table.hoursOf(c, lesson), lesson.toString());
            }
            // No lesson exceeds the consecutive limit on any day.
            for (int d = 0; d < cfg.days().size(); d++) {
                int run = 0;
                Config.Lesson previous = null;
                for (int p = 0; p < cfg.periodsPerDay(); p++) {
                    Config.Lesson current = table.lessonAt(c, cfg.slot(d, p));
                    run = current != null && current.equals(previous) ? run + 1 : 1;
                    previous = current;
                    if (current != null) {
                        assertTrue(run <= cfg.maxConsecutive(), "too many consecutive " + current.name());
                    }
                }
            }
        }
        for (String teacher : cfg.teachers()) {
            for (int s = 0; s < cfg.slotCount(); s++) {
                int classes = table.classesOf(teacher, s).size();
                assertTrue(classes <= 1, teacher + " has a clash at " + cfg.describe(s));
                if (cfg.unavailable().get(teacher).contains(s)) {
                    assertEquals(0, classes, teacher + " scheduled while unavailable at " + cfg.describe(s));
                }
            }
        }
    }
}
