package io.github.mikbalyildiz.commons;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** İnsanın okuyabileceği bayt sayıları. */
public final class FileSizes {

    private static final String[] UNITS = {"B", "KB", "MB", "GB", "TB", "PB", "EB"};

    private FileSizes() {
    }

    /**
     * Bayt sayısını 1024 tabanlı birimlerle ve Türkçe ondalık virgülle biçimlendirir:
     * {@code 1536} → {@code "1,5 KB"}, {@code 5_368_709_120L} → {@code "5 GB"}.
     */
    public static String humanReadable(long bytes) {
        if (bytes < 0) {
            throw new IllegalArgumentException("bytes must not be negative: " + bytes);
        }
        if (bytes < 1024) {
            return bytes + " B";
        }

        // Her birim 10 bittir; en yüksek dolu bit hangi birimin uyduğunu söyler.
        int unit = (63 - Long.numberOfLeadingZeros(bytes)) / 10;
        double value = bytes / Math.pow(1024, unit);
        DecimalFormat format = new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(TurkishStrings.TR));
        return format.format(value) + " " + UNITS[unit];
    }
}
