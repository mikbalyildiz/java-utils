package io.github.mikbalyildiz.notdefteri;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Writes results as a semicolon-separated UTF-8 CSV with a byte order mark, so that Excel opens
 * Turkish characters and decimal commas correctly.
 */
public final class CsvReport {

    private CsvReport() {
    }

    public static String render(Report report) {
        StringBuilder out = new StringBuilder();
        List<String> header = new ArrayList<>(List.of("no", "ad", "soyad"));
        header.addAll(report.scoreColumns());
        header.addAll(List.of("ortalama", "harf", "durum", "aciklama"));
        out.append(String.join(";", header)).append("\r\n");

        for (Evaluator.Result r : report.results()) {
            List<String> row = new ArrayList<>();
            row.add(escape(r.student().number()));
            row.add(escape(r.student().firstName()));
            row.add(escape(r.student().lastName()));
            for (String column : report.scoreColumns()) {
                Double score = r.student().score(column);
                row.add(score == null ? "" : Format.number(score));
            }
            row.add(Format.fixed(r.average()));
            row.add(r.letter());
            row.add(r.passed() ? "Geçti" : "Kaldı");
            row.add(escape(r.note()));
            out.append(String.join(";", row)).append("\r\n");
        }
        return out.toString();
    }

    public static void write(Report report, Path target) throws IOException {
        Files.writeString(target, "﻿" + render(report), StandardCharsets.UTF_8);
    }

    static String escape(String value) {
        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }
}
