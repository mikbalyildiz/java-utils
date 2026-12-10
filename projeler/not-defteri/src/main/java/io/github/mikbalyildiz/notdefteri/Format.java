package io.github.mikbalyildiz.notdefteri;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Number formatting helpers using the Turkish decimal comma. */
final class Format {

    private static final DecimalFormatSymbols SYMBOLS = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("tr"));

    private Format() {
    }

    /** Formats with up to two decimals, e.g. {@code 72,5} or {@code 80}. */
    static String number(double value) {
        return new DecimalFormat("0.##", SYMBOLS).format(value);
    }

    /** Formats with exactly two decimals, e.g. {@code 72,50}. */
    static String fixed(double value) {
        return new DecimalFormat("0.00", SYMBOLS).format(value);
    }

    static String score(Double value) {
        return value == null ? "-" : number(value);
    }
}
