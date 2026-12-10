package io.github.mikbalyildiz.notdefteri;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Reads a class list from a CSV file.
 *
 * <p>The encoding (UTF-8 or Windows-1254) and the field separator ({@code ;} or {@code ,}) are
 * detected automatically. Required columns are {@code no}, {@code ad}, {@code soyad}; every other
 * column is treated as a numeric score column. Decimal commas ({@code 72,5}) are accepted when the
 * separator is a semicolon.
 */
public final class CsvReader {

    /** Charset used by Turkish versions of Excel when saving "CSV (semicolon delimited)". */
    public static final Charset WINDOWS_1254 = Charset.forName("windows-1254");

    private static final List<String> IDENTITY_COLUMNS = List.of("no", "ad", "soyad");

    private CsvReader() {
    }

    /** Result of parsing: the score column names in file order and the students. */
    public record Table(List<String> scoreColumns, List<Student> students) {
    }

    public static Table read(Path file) throws IOException {
        return parse(decode(Files.readAllBytes(file)));
    }

    /** Decodes bytes as UTF-8 when valid, otherwise falls back to Windows-1254. */
    public static String decode(byte[] bytes) {
        try {
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
            return text.startsWith("﻿") ? text.substring(1) : text;
        } catch (CharacterCodingException e) {
            return new String(bytes, WINDOWS_1254);
        }
    }

    /** Picks the separator that occurs more often in the header line. */
    public static char detectSeparator(String headerLine) {
        long semicolons = headerLine.chars().filter(c -> c == ';').count();
        long commas = headerLine.chars().filter(c -> c == ',').count();
        return semicolons >= commas && semicolons > 0 ? ';' : ',';
    }

    public static Table parse(String text) {
        List<String> lines = new ArrayList<>();
        for (String line : text.split("\\R")) {
            if (!line.isBlank() && !line.stripLeading().startsWith("#")) {
                lines.add(line);
            }
        }
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("CSV dosyası boş.");
        }

        char separator = detectSeparator(lines.get(0));
        List<String> header = new ArrayList<>();
        for (String cell : splitLine(lines.get(0), separator)) {
            header.add(normalizeColumn(cell));
        }
        for (String required : IDENTITY_COLUMNS) {
            if (!header.contains(required)) {
                throw new IllegalArgumentException("Zorunlu sütun bulunamadı: " + required);
            }
        }
        List<String> scoreColumns = new ArrayList<>();
        for (String column : header) {
            if (!IDENTITY_COLUMNS.contains(column) && !column.isEmpty()) {
                scoreColumns.add(column);
            }
        }

        List<Student> students = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            List<String> cells = splitLine(lines.get(i), separator);
            Map<String, String> row = new LinkedHashMap<>();
            for (int c = 0; c < header.size(); c++) {
                row.put(header.get(c), c < cells.size() ? cells.get(c).trim() : "");
            }
            Map<String, Double> scores = new LinkedHashMap<>();
            for (String column : scoreColumns) {
                scores.put(column, parseScore(row.get(column), column, lineNumber));
            }
            students.add(new Student(row.get("no"), row.get("ad"), row.get("soyad"), scores));
        }
        return new Table(List.copyOf(scoreColumns), List.copyOf(students));
    }

    /** Splits a CSV line, honouring double-quoted fields and escaped quotes. */
    static List<String> splitLine(String line, char separator) {
        List<String> cells = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (quoted) {
                if (ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (ch == '"') {
                    quoted = false;
                } else {
                    current.append(ch);
                }
            } else if (ch == '"') {
                quoted = true;
            } else if (ch == separator) {
                cells.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        cells.add(current.toString());
        return cells;
    }

    static Double parseScore(String raw, String column, int lineNumber) {
        if (raw == null || raw.isEmpty() || raw.equals("-") || raw.equalsIgnoreCase("G")) {
            return null;
        }
        try {
            double value = Double.parseDouble(raw.replace(',', '.'));
            if (value < 0 || value > 100) {
                throw new IllegalArgumentException(String.format(
                        "Satır %d, '%s' sütunu: not 0-100 aralığında olmalı (%s).", lineNumber, column, raw));
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(String.format(
                    "Satır %d, '%s' sütunu: geçersiz sayı '%s'.", lineNumber, column, raw), e);
        }
    }

    /** Lower-cases a header name and folds Turkish letters to ASCII ("Ödev" becomes "odev"). */
    public static String normalizeColumn(String name) {
        String lower = name.trim().toLowerCase(Locale.forLanguageTag("tr"));
        StringBuilder sb = new StringBuilder(lower.length());
        for (char ch : lower.toCharArray()) {
            switch (ch) {
                case 'ç' -> sb.append('c');
                case 'ğ' -> sb.append('g');
                case 'ı' -> sb.append('i');
                case 'ö' -> sb.append('o');
                case 'ş' -> sb.append('s');
                case 'ü' -> sb.append('u');
                case '﻿' -> { }
                default -> sb.append(ch);
            }
        }
        return sb.toString();
    }
}
