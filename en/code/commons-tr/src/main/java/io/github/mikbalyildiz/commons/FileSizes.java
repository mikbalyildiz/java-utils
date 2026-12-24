package io.github.mikbalyildiz.commons;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Human readable byte counts. */
public final class FileSizes {

    private static final String[] UNITS = {"B", "KB", "MB", "GB", "TB", "PB", "EB"};

    private FileSizes() {
    }

    /**
     * Formats a byte count with 1024-based units and a Turkish decimal comma:
     * {@code 1536} → {@code "1,5 KB"}, {@code 5_368_709_120L} → {@code "5 GB"}.
     */
    public static String humanReadable(long bytes) {
        if (bytes < 0) {
            throw new IllegalArgumentException("bytes must not be negative: " + bytes);
        }
        if (bytes < 1024) {
            return bytes + " B";
        }

        // Each unit is 10 bits; the highest set bit tells us which unit fits.
        int unit = (63 - Long.numberOfLeadingZeros(bytes)) / 10;
        double value = bytes / Math.pow(1024, unit);
        DecimalFormat format = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(TurkishStrings.TR));
        return format.format(value) + " " + UNITS[unit];
    }
}
