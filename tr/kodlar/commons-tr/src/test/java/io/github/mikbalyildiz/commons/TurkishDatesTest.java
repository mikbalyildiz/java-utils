package io.github.mikbalyildiz.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class TurkishDatesTest {

    private static final LocalDate TUESDAY = LocalDate.of(2026, 12, 1);

    @Test
    void namesAndLongFormat() {
        assertEquals("1 Aralık 2026 Salı", TurkishDates.formatLong(TUESDAY));
        assertEquals("Ocak", TurkishDates.monthNameTr(1));
        assertEquals("Ağustos", TurkishDates.monthNameTr(8));
        assertEquals("Pazartesi", TurkishDates.dayNameTr(DayOfWeek.MONDAY));
    }

    @Test
    void parseTr() {
        assertEquals(Optional.of(TUESDAY), TurkishDates.parseTr("01.12.2026"));
        assertEquals(Optional.of(TUESDAY), TurkishDates.parseTr("1.12.2026"));
        assertEquals(Optional.empty(), TurkishDates.parseTr("30.02.2026"));
        assertEquals(Optional.empty(), TurkishDates.parseTr("2026-12-01"));
        assertEquals(Optional.empty(), TurkishDates.parseTr(null));
    }

    @Test
    void publicHolidays() {
        assertTrue(TurkishDates.isPublicHoliday(LocalDate.of(2026, 10, 29)));
        assertTrue(TurkishDates.isPublicHoliday(LocalDate.of(2027, 4, 23)));
        assertFalse(TurkishDates.isPublicHoliday(TUESDAY));
    }

    @Test
    void businessDays() {
        // 26 Eki 2026 (Pzt) ile 2 Kas 2026 (Pzt) arası: beş hafta içi günü var, 29 Ekim tatil.
        assertEquals(4, TurkishDates.businessDaysBetween(LocalDate.of(2026, 10, 26), LocalDate.of(2026, 11, 2)));
        assertEquals(-4, TurkishDates.businessDaysBetween(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 10, 26)));

        LocalDate friday = LocalDate.of(2026, 12, 4);
        assertEquals(LocalDate.of(2026, 12, 7), TurkishDates.addBusinessDays(friday, 1));
        assertEquals(LocalDate.of(2026, 12, 3), TurkishDates.addBusinessDays(friday, -1));
        assertEquals(LocalDate.of(2026, 10, 30), TurkishDates.addBusinessDays(LocalDate.of(2026, 10, 28), 1));
    }

    @Test
    void ageAt() {
        assertEquals(27, TurkishDates.ageAt(LocalDate.of(1998, 12, 2), TUESDAY));
        assertEquals(28, TurkishDates.ageAt(LocalDate.of(1998, 12, 1), TUESDAY));
    }

    @Test
    void relativeTr() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 1, 12, 0);
        assertEquals("az önce", TurkishDates.relativeTr(now.minusSeconds(10), now));
        assertEquals("5 dakika önce", TurkishDates.relativeTr(now.minusMinutes(5), now));
        assertEquals("3 saat önce", TurkishDates.relativeTr(now.minusHours(3), now));
        assertEquals("2 gün sonra", TurkishDates.relativeTr(now.plusDays(2), now));
        assertEquals("2 ay önce", TurkishDates.relativeTr(now.minusDays(61), now));
        assertEquals("1 yıl önce", TurkishDates.relativeTr(now.minusDays(400), now));
    }

    @Test
    void quartersAndWeeks() {
        assertEquals(4, TurkishDates.quarterOf(TUESDAY));
        assertEquals(1, TurkishDates.quarterOf(LocalDate.of(2026, 3, 31)));
        assertEquals(LocalDate.of(2026, 11, 30), TurkishDates.startOfWeekTr(TUESDAY));
        assertEquals(49, TurkishDates.weekOfYear(TUESDAY));
        assertEquals(53, TurkishDates.weekOfYear(LocalDate.of(2027, 1, 1)));
    }
}
