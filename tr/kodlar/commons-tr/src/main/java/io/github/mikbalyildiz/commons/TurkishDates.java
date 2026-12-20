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
 * Türkçe biçimler ve Türkiye çalışma takvimi için tarih yardımcıları.
 *
 * <p>Haftalar pazartesi başlar. {@link #isPublicHoliday} yalnızca tarihi sabit
 * ulusal bayramları bilir; dini bayramlar ay takvimine göre her yıl
 * kaydığı için dahil değildir.</p>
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

    /** Türkçe ay adı, 1 → "Ocak" … 12 → "Aralık". */
    public static String monthNameTr(int month) {
        return java.time.Month.of(month).getDisplayName(TextStyle.FULL, TurkishStrings.TR);
    }

    /** Türkçe gün adı: MONDAY → "Pazartesi". */
    public static String dayNameTr(DayOfWeek day) {
        return Objects.requireNonNull(day, "day").getDisplayName(TextStyle.FULL, TurkishStrings.TR);
    }

    /**
     * {@code "01.12.2026"} ya da {@code "1.12.2026"} ayrıştırır. 30.02.2026 gibi
     * olanaksız tarihler sessizce düzeltilmek yerine boş sonuç verir.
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

    /** Tarihi sabit bir ulusal bayram için true (sınıf notlarına bakın). */
    public static boolean isPublicHoliday(LocalDate date) {
        return FIXED_HOLIDAYS.contains(MonthDay.from(Objects.requireNonNull(date, "date")));
    }

    /**
     * {@code start} (dahil) ile {@code end} (hariç) arasındaki iş günleri;
     * hafta sonları ve tarihi sabit resmî tatiller atlanır.
     */
    public static long businessDaysBetween(LocalDate start, LocalDate end) {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (end.isBefore(start)) {
            return -businessDaysBetween(end, start);
        }
        return start.datesUntil(end).filter(TurkishDates::isWorkingDay).count();
    }

    /** İş günü olarak ileri (negatif sayıyla geri) gider. */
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

    /** {@code onDate} tarihindeki tamamlanmış yıl olarak yaş. */
    public static int ageAt(LocalDate birthDate, LocalDate onDate) {
        return Period.between(Objects.requireNonNull(birthDate, "birthDate"),
            Objects.requireNonNull(onDate, "onDate")).getYears();
    }

    /** {@code now} anına göre "az önce", "5 dakika önce", "2 gün sonra", … */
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

    /** Takvim çeyreği, 1'den 4'e. */
    public static int quarterOf(LocalDate date) {
        return Objects.requireNonNull(date, "date").get(IsoFields.QUARTER_OF_YEAR);
    }

    /** {@code date} günü ya da ondan önceki pazartesi. */
    public static LocalDate startOfWeekTr(LocalDate date) {
        return Objects.requireNonNull(date, "date").with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    /** ISO-8601 hafta numarası (haftalar pazartesi başlar, 1. hafta ilk perşembeyi içerir). */
    public static int weekOfYear(LocalDate date) {
        return Objects.requireNonNull(date, "date").get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }

    private static boolean isWorkingDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !isPublicHoliday(date);
    }
}
