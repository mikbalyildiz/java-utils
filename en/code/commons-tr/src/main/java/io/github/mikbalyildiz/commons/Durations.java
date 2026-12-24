package io.github.mikbalyildiz.commons;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Human readable durations. */
public final class Durations {

    private Durations() {
    }

    /**
     * Short Turkish form of a duration, largest two units only:
     * 3 725 s → {@code "1 sa 2 dk"}, 90 s → {@code "1 dk 30 sn"}, 2 days 5 h → {@code "2 gün 5 sa"}.
     * Durations under a second are shown in milliseconds.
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
                break; // "1 sa 0 dk" reads worse than "1 sa"
            }
        }
        return (duration.isNegative() ? "-" : "") + String.join(" ", parts);
    }
}
