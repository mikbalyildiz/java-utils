package io.github.mikbalyildiz.commons;

import java.util.Objects;

/** Minimal CSV helpers. */
public final class Csv {

    private Csv() {
    }

    /**
     * Escapes one field for RFC 4180 CSV: fields containing the separator, a
     * quote, or a line break are wrapped in quotes and inner quotes doubled.
     * Use {@code ';'} as the separator for files opened in Turkish Excel.
     */
    public static String escape(String field, char separator) {
        if (field == null) {
            return "";
        }
        boolean needsQuotes = field.indexOf(separator) >= 0
            || field.indexOf('"') >= 0
            || field.indexOf('\n') >= 0
            || field.indexOf('\r') >= 0;
        return needsQuotes ? '"' + field.replace("\"", "\"\"") + '"' : field;
    }

    /** {@link #escape(String, char)} with a comma separator. */
    public static String escape(String field) {
        return escape(field, ',');
    }

    /** Escapes and joins a whole row. */
    public static String row(char separator, String... fields) {
        Objects.requireNonNull(fields, "fields");
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                line.append(separator);
            }
            line.append(escape(fields[i], separator));
        }
        return line.toString();
    }
}
