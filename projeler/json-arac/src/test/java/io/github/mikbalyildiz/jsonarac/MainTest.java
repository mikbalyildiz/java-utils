package io.github.mikbalyildiz.jsonarac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class MainTest {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private final ByteArrayOutputStream err = new ByteArrayOutputStream();

    private int run(String... args) {
        return Main.run(args,
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
    }

    private String stdout() {
        return out.toString(StandardCharsets.UTF_8);
    }

    @Test
    void queriesSampleFile() {
        assertEquals(Main.OK, run("sorgu", ".ogrenciler[*].ad", "ornek/veri.json"));
        assertEquals(String.join(System.lineSeparator(), "\"Ayşe\"", "\"Mehmet\"", "\"Zeynep\"", ""), stdout());
    }

    @Test
    void listsKeys() {
        assertEquals(Main.OK, run("anahtarlar", "ornek/veri.json"));
        assertTrue(stdout().startsWith("okul" + System.lineSeparator() + "sehir"));
    }

    @Test
    void missingFileFails() {
        assertEquals(Main.FAILURE, run("dogrula", "olmayan.json"));
    }

    @Test
    void unknownCommandIsUsageError() {
        assertEquals(Main.USAGE, run("uc", "ornek/veri.json"));
    }
}
