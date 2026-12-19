package io.github.mikbalyildiz.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.text.ParseException;
import java.util.List;
import org.junit.jupiter.api.Test;

class MoneyTest {

    private static BigDecimal tl(String value) {
        return new BigDecimal(value);
    }

    @Test
    void formatTl() {
        assertEquals("1.234,50 ₺", Money.formatTl(tl("1234.5")));
        assertEquals("0,01 ₺", Money.formatTl(tl("0.005")));
        assertEquals("1.000.000,00 ₺", Money.formatTl(tl("1000000")));
    }

    @Test
    void parseTl() throws ParseException {
        assertEquals(tl("1234.50"), Money.parseTl("1.234,50 ₺"));
        assertEquals(tl("1234.50"), Money.parseTl("1234,5"));
        assertEquals(tl("99.00"), Money.parseTl("99 TL"));
        assertThrows(ParseException.class, () -> Money.parseTl("on lira"));
    }

    @Test
    void formatCompact() {
        assertEquals("950", Money.formatCompact(tl("950")));
        assertEquals("12,5 B", Money.formatCompact(tl("12500")));
        assertEquals("3,4 Mn", Money.formatCompact(tl("3400000")));
        assertEquals("2 Mr", Money.formatCompact(tl("2000000000")));
        assertEquals("-1,2 B", Money.formatCompact(tl("-1200")));
    }

    @Test
    void roundKurusRoundsHalfUp() {
        assertEquals(tl("2.35"), Money.roundKurus(tl("2.345")));
        assertEquals(tl("2.34"), Money.roundKurus(tl("2.344")));
    }

    @Test
    void splitEvenlyNeverLosesAKurus() {
        assertEquals(List.of(tl("33.34"), tl("33.33"), tl("33.33")), Money.splitEvenly(tl("100"), 3));
        List<BigDecimal> shares = Money.splitEvenly(tl("1000.01"), 7);
        assertEquals(tl("1000.01"), shares.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        assertThrows(IllegalArgumentException.class, () -> Money.splitEvenly(tl("1"), 0));
    }

    @Test
    void percentOf() {
        assertEquals(tl("45.00"), Money.percentOf(tl("250"), tl("18")));
        assertEquals(tl("0.33"), Money.percentOf(tl("3.33"), tl("10")));
    }
}
