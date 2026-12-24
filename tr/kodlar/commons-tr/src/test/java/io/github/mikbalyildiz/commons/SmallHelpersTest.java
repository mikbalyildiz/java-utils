package io.github.mikbalyildiz.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

class SmallHelpersTest {

    @Test
    void durationsFormatTr() {
        assertEquals("250 ms", Durations.formatTr(Duration.ofMillis(250)));
        assertEquals("45 sn", Durations.formatTr(Duration.ofSeconds(45)));
        assertEquals("1 dk 30 sn", Durations.formatTr(Duration.ofSeconds(90)));
        assertEquals("1 sa 2 dk", Durations.formatTr(Duration.ofSeconds(3725)));
        assertEquals("1 sa", Durations.formatTr(Duration.ofHours(1).plusSeconds(5)));
        assertEquals("2 gün 5 sa", Durations.formatTr(Duration.ofDays(2).plusHours(5).plusMinutes(10)));
        assertEquals("-3 dk", Durations.formatTr(Duration.ofMinutes(-3)));
    }

    @Test
    void fileSizes() {
        assertEquals("0 B", FileSizes.humanReadable(0));
        assertEquals("1023 B", FileSizes.humanReadable(1023));
        assertEquals("1,5 KB", FileSizes.humanReadable(1536));
        assertEquals("1 MB", FileSizes.humanReadable(1_048_576));
        assertEquals("5 GB", FileSizes.humanReadable(5_368_709_120L));
        assertThrows(IllegalArgumentException.class, () -> FileSizes.humanReadable(-1));
    }

    @Test
    void shortIds() {
        String id = Ids.shortId();
        assertEquals(8, id.length());
        assertTrue(id.chars().noneMatch(c -> "0O1lI".indexOf(c) >= 0));
        assertEquals(20, Ids.shortId(20).length());
        assertNotEquals(Ids.shortId(), Ids.shortId());
    }

    @RepeatedTest(20)
    void generatedPasswordsContainEveryCharacterClass() {
        String password = Passwords.generate(12);
        assertEquals(12, password.length());
        assertTrue(password.chars().anyMatch(Character::isLowerCase));
        assertTrue(password.chars().anyMatch(Character::isUpperCase));
        assertTrue(password.chars().anyMatch(Character::isDigit));
        assertTrue(password.chars().anyMatch(c -> !Character.isLetterOrDigit(c)));
    }

    @Test
    void passwordsRejectShortLengths() {
        assertThrows(IllegalArgumentException.class, () -> Passwords.generate(4));
    }

    @Test
    void sha256() {
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", Hashes.sha256Hex(""));
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", Hashes.sha256Hex("abc"));
    }

    @Test
    void csvEscape() {
        assertEquals("plain", Csv.escape("plain"));
        assertEquals("\"a,b\"", Csv.escape("a,b"));
        assertEquals("\"say \"\"hi\"\"\"", Csv.escape("say \"hi\""));
        assertEquals("a,b", Csv.escape("a,b", ';'));
        assertEquals("", Csv.escape(null));
        assertEquals("Ankara;\"1;2\";x", Csv.row(';', "Ankara", "1;2", "x"));
    }
}
