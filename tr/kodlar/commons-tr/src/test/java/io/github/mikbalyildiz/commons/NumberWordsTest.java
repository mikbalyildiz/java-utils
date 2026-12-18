package io.github.mikbalyildiz.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NumberWordsTest {

    @ParameterizedTest
    @CsvSource({
        "0, sıfır",
        "7, yedi",
        "10, on",
        "19, on dokuz",
        "100, yüz",
        "101, yüz bir",
        "123, yüz yirmi üç",
        "1000, bin",
        "1001, bin bir",
        "1250, bin iki yüz elli",
        "2026, iki bin yirmi altı",
        "100000, yüz bin",
        "1000000, bir milyon",
        "1234567, bir milyon iki yüz otuz dört bin beş yüz altmış yedi",
        "-45, eksi kırk beş",
    })
    void toWordsTr(long number, String expected) {
        assertEquals(expected, NumberWords.toWordsTr(number));
    }

    @Test
    void toWordsTrCurrency() {
        assertEquals("bin iki yüz elli Türk lirası elli kuruş",
            NumberWords.toWordsTrCurrency(new BigDecimal("1250.50")));
        assertEquals("yüz Türk lirası", NumberWords.toWordsTrCurrency(new BigDecimal("100")));
        assertEquals("sıfır Türk lirası bir kuruş", NumberWords.toWordsTrCurrency(new BigDecimal("0.005")));
    }

    @ParameterizedTest
    @CsvSource({"1, I", "4, IV", "9, IX", "14, XIV", "40, XL", "1999, MCMXCIX", "2026, MMXXVI", "3999, MMMCMXCIX"})
    void romanRoundTrip(int number, String roman) {
        assertEquals(roman, NumberWords.toRoman(number));
        assertEquals(number, NumberWords.fromRoman(roman));
    }

    @Test
    void romanRejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> NumberWords.toRoman(0));
        assertThrows(IllegalArgumentException.class, () -> NumberWords.fromRoman("IIII"));
        assertThrows(IllegalArgumentException.class, () -> NumberWords.fromRoman("ABC"));
        assertEquals(12, NumberWords.fromRoman("xii"));
    }
}
