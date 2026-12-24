package io.github.mikbalyildiz.commons;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** İnsanın okuyabileceği süreler. */
public final class Durations {

    private Durations() {
    }

    /**
     * Bir sürenin kısa Türkçe biçimi, yalnızca en büyük iki birim:
     * 3 725 sn → {@code "1 sa 2 dk"}, 90 sn → {@code "1 dk 30 sn"}, 2 gün 5 sa → {@code "2 gün 5 sa"}.
     * Bir saniyenin altındaki süreler milisaniye olarak gösterilir.
     */
    public static String formatTr(Duration duration) {
        Objects.requireNonNull(duration, "duration");
        Duration d = duration.abs();
        if (d.toSeconds() == 0) {
            return d.toMillis() + " ms";
        }

        long[] values = {d.toDaysPart(), d.toHoursPart(), d.toMinutesPart(), d.toSecondsPart()};
        String[] units = {"gün", "sa", "dk", "sn"};

        List<String> parts = new ArrayList<>(2);
        for (int i = 0; i < values.length && parts.size() < 2; i++) {
            if (values[i] > 0) {
                parts.add(values[i] + " " + units[i]);
            } else if (!parts.isEmpty()) {
                break; // "1 sa 0 dk", "1 sa" kadar iyi okunmuyor
            }
        }
        return (duration.isNegative() ? "-" : "") + String.join(" ", parts);
    }
}
