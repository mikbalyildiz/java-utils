package io.github.mikbalyildiz.tcmbkur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class MainTest {

    private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

    private int run(String... args) {
        return Main.run(args,
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8));
    }

    private String out() {
        return outBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void parsesOptions() {
        Main.Options o = Main.parseArgs(new String[] {"--tarih", "2026-12-01", "--doviz", "usd, eur", "--json"});
        assertEquals(LocalDate.of(2026, 12, 1), o.date());
        assertEquals(2, o.codes().size());
        assertTrue(o.codes().contains("EUR"));
        assertTrue(o.json());
    }

    @Test
    void rejectsBadArguments() {
        assertThrows(IllegalArgumentException.class, () -> Main.parseArgs(new String[] {"--tarih", "01.12.2026"}));
        assertThrows(IllegalArgumentException.class, () -> Main.parseArgs(new String[] {"100", "USD"}));
        assertThrows(IllegalArgumentException.class, () -> Main.parseArgs(new String[] {"--bilinmeyen"}));
        assertThrows(IllegalArgumentException.class, () -> Main.parseArgs(new String[] {"--doviz"}));
    }

    @Test
    void parsesTurkishAmounts() {
        assertEquals(new BigDecimal("1234.5"), Main.parseAmount("1.234,5"));
        assertEquals(new BigDecimal("99.95"), Main.parseAmount("99.95"));
    }

    @Test
    void listsFilteredTableFromFile() {
        assertEquals(0, run("--dosya", "ornek/today.xml", "--doviz", "USD,EUR"));
        String text = out();
        assertTrue(text.contains("2026-12-10"));
        assertTrue(text.contains("42.6815"));
        assertTrue(text.contains("49.6612"));
        assertFalse(text.contains("GBP"));
    }

    @Test
    void convertsFromFile() {
        assertEquals(0, run("--dosya", "ornek/today.xml", "100", "usd", "try"));
        assertTrue(out().startsWith("100 USD = 4268.1500 TRY"));
    }

    @Test
    void printsJson() {
        assertEquals(0, run("--dosya", "ornek/today.xml", "--json", "--doviz", "JPY"));
        String json = out();
        assertTrue(json.contains("\"tarih\": \"2026-12-10\""));
        assertTrue(json.contains("\"kod\": \"JPY\", \"birim\": 100"));
    }

    @Test
    void reportsMissingFile() {
        assertEquals(1, run("--dosya", "ornek/yok.xml"));
        assertTrue(errBytes.toString(StandardCharsets.UTF_8).startsWith("Hata:"));
    }

    @Test
    void escapesJsonStrings() {
        assertEquals("\"a\\\"b\\\\c\\n\"", OutputFormatter.str("a\"b\\c\n"));
    }
}
