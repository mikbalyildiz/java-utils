package io.github.mikbalyildiz.commons;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.MonthDay;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Date helpers for Turkish formats and the Turkish working calendar.
 *
 * <p>Weeks start on Monday. {@link #isPublicHoliday} knows the fixed-date
 * national holidays only; religious holidays move every year with the
 * lunar calendar and are not included.</p>
 */
public final class TurkishDates {

    private static final DateTimeFormatter LONG =
        DateTimeFormatter.ofPattern("d MMMM uuuu EEEE", TurkishStrings.TR);
    private static final DateTimeFormatter NUMERIC =
        DateTimeFormatter.ofPattern("d.M.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final Set<MonthDay> FIXED_HOLIDAYS = Set.of(
        MonthDay.of(1, 1),   // Yılbaşı
        MonthDay.of(4, 23),  // Ulusal Egemenlik ve Çocuk Bayramı
        MonthDay.of(5, 1),   // Emek ve Dayanışma Günü
        MonthDay.of(5, 19),  // Atatürk'ü Anma, Gençlik ve Spor Bayramı
        MonthDay.of(7, 15),  // Demokrasi ve Milli Birlik Günü
        MonthDay.of(8, 30),  // Zafer Bayramı
        MonthDay.of(10, 29)  // Cumhuriyet Bayramı
    );

    private TurkishDates() {
    }

    /** {@code 2026-12-01} → {@code "1 Aralık 2026 Salı"}. */
    public static String formatLong(LocalDate date) {
        return LONG.format(Objects.requireNonNull(date, "date"));
    }

    /** Turkish month name, 1 → "Ocak" … 12 → "Aralık". */
    public static String monthNameTr(int month) {
        return java.time.Month.of(month).getDisplayName(TextStyle.FULL, TurkishStrings.TR);
    }

    /** Turkish day name: MONDAY → "Pazartesi". */
    public static String dayNameTr(DayOfWeek day) {
        return Objects.requireNonNull(day, "day").getDisplayName(TextStyle.FULL, TurkishStrings.TR);
    }

    /**
     * Parses {@code "01.12.2026"} or {@code "1.12.2026"}. Impossible dates such
     * as 30.02.2026 give an empty result instead of being silently adjusted.
     */
    public static Optional<LocalDate> parseTr(String text) {
        if (text == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.parse(text.strip(), NUMERIC));
        } catch (DateTimeParseException e) {
            return Optional.empty();
        }
    }

    /** True for a fixed-date national holiday (see the class notes). */
    public static boolean isPublicHoliday(LocalDate date) {
        return FIXED_HOLIDAYS.contains(MonthDay.from(Objects.requireNonNull(date, "date")));
    }

    /**
     * Working days from {@code start} (inclusive) to {@code end} (exclusive),
     * skipping weekends and fixed public holidays.
     */
    public static long businessDaysBetween(LocalDate start, LocalDate end) {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (end.isBefore(start)) {
            return -businessDaysBetween(end, start);
        }
        return start.datesUntil(end).filter(TurkishDates::isWorkingDay).count();
    }

    /** Moves forward (or backward for a negative count) by working days. */
    public static LocalDate addBusinessDays(LocalDate date, int days) {
        Objects.requireNonNull(date, "date");
        int step = Integer.signum(days);
        int remaining = Math.abs(days);
        LocalDate result = date;
        while (remaining > 0) {
            result = result.plusDays(step);
            if (isWorkingDay(result)) {
                remaining--;
            }
        }
        return result;
    }

    /** Age in completed years on {@code onDate}. */
    public static int ageAt(LocalDate birthDate, LocalDate onDate) {
        return Period.between(Objects.requireNonNull(birthDate, "birthDate"),
            Objects.requireNonNull(onDate, "onDate")).getYears();
    }

    /** "az önce", "5 dakika önce", "2 gün sonra", … relative to {@code now}. */
    public static String relativeTr(LocalDateTime time, LocalDateTime now) {
        Duration distance = Duration.between(Objects.requireNonNull(time, "time"),
            Objects.requireNonNull(now, "now"));
        boolean past = !distance.isNegative();
        String suffix = past ? "önce" : "sonra";
        long seconds = Math.abs(distance.getSeconds());

        if (seconds < 60) {
            return past ? "az önce" : "birazdan";
        }
        if (seconds < 3600) {
            return seconds / 60 + " dakika " + suffix;
        }
        if (seconds < 86_400) {
            return seconds / 3600 + " saat " + suffix;
        }
        long days = seconds / 86_400;
        if (days < 30) {
            return days + " gün " + suffix;
        }
        if (days < 365) {
            return days / 30 + " ay " + suffix;
        }
        return days / 365 + " yıl " + suffix;
    }

    /** Calendar quarter, 1 to 4. */
    public static int quarterOf(LocalDate date) {
        return Objects.requireNonNull(date, "date").get(IsoFields.QUARTER_OF_YEAR);
    }

    /** The Monday on or before {@code date}. */
    public static LocalDate startOfWeekTr(LocalDate date) {
        return Objects.requireNonNull(date, "date").with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** ISO-8601 week number (weeks start on Monday, week 1 contains the first Thursday). */
    public static int weekOfYear(LocalDate date) {
        return Objects.requireNonNull(date, "date").get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }

    private static boolean isWorkingDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !isPublicHoliday(date);
    }
}
