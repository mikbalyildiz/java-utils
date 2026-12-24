package io.github.mikbalyildiz.commons;

import java.util.Objects;

/** En temel CSV yardımcıları. */
public final class Csv {

    private Csv() {
    }

    /**
     * Tek bir alanı RFC 4180 CSV için kaçışlar: ayırıcı, tırnak ya da satır sonu
     * içeren alanlar tırnak içine alınır ve içteki tırnaklar ikilenir.
     * Türkçe Excel'de açılacak dosyalar için ayırıcı olarak {@code ';'} kullanın.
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

    /** Virgül ayırıcıyla {@link #escape(String, char)}. */
    public static String escape(String field) {
        return escape(field, ',');
    }

    /** Bütün bir satırı kaçışlayıp birleştirir. */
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
