package io.github.mikbalyildiz.jsonarac;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Turns an array of objects into RFC 4180 CSV.
 *
 * <p>The header is the union of all keys, in the order they are first seen,
 * so ragged records still line up. Missing members and {@code null} become
 * empty cells; nested objects and arrays are embedded as compact JSON.
 */
public final class CsvConverter {

    private CsvConverter() {
    }

    public static String toCsv(Object value) {
        if (!(value instanceof List<?> rows)) {
            throw new IllegalArgumentException("CSV için kök değer bir dizi olmalı");
        }
        Set<String> columns = new LinkedHashSet<>();
        for (Object row : rows) {
            if (!(row instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException("CSV için dizinin her öğesi bir nesne olmalı");
            }
            for (Object key : map.keySet()) {
                columns.add((String) key);
            }
        }

        StringBuilder sb = new StringBuilder();
        appendRow(sb, List.copyOf(columns));
        for (Object row : rows) {
            Map<?, ?> map = (Map<?, ?>) row;
            List<String> cells = columns.stream().map(c -> cell(map.get(c))).toList();
            appendRow(sb, cells);
        }
        return sb.toString();
    }

    private static String cell(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Map<?, ?> || value instanceof List<?>) {
            return JsonWriter.compact(value);
        }
        return value.toString();
    }

    private static void appendRow(StringBuilder sb, List<String> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(quote(cells.get(i)));
        }
        sb.append("\r\n");
    }

    /** Quotes a field only when it contains a separator, quote or line break. */
    static String quote(String field) {
        if (field.indexOf(',') < 0 && field.indexOf('"') < 0
                && field.indexOf('\n') < 0 && field.indexOf('\r') < 0) {
            return field;
        }
        return '"' + field.replace("\"", "\"\"") + '"';
    }
}
