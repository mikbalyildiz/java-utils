package io.github.mikbalyildiz.notdefteri;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/** Renders a standalone, printer-friendly HTML report with inline CSS and no external assets. */
public final class HtmlReport {

    private static final String CSS = """
            :root { --ink:#1f2933; --muted:#616e7c; --line:#d9e2ec; --accent:#2f5d8a;
                    --pass:#1e7b4f; --fail:#b42318; --bg:#f5f7fa; }
            * { box-sizing:border-box; }
            body { margin:0; padding:32px; font:14px/1.45 "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
                   color:var(--ink); background:var(--bg); }
            main { max-width:1000px; margin:0 auto; background:#fff; padding:32px 40px;
                   border:1px solid var(--line); border-radius:8px; }
            h1 { margin:0 0 4px; font-size:22px; color:var(--accent); }
            h2 { margin:28px 0 10px; font-size:16px; border-bottom:2px solid var(--accent); padding-bottom:4px; }
            .meta { color:var(--muted); margin:0; }
            table { width:100%; border-collapse:collapse; font-variant-numeric:tabular-nums; }
            th, td { padding:6px 8px; border-bottom:1px solid var(--line); text-align:right; }
            th { background:#eef2f7; font-weight:600; }
            th.text, td.text { text-align:left; }
            tbody tr:nth-child(even) { background:#fafbfc; }
            .pass { color:var(--pass); font-weight:600; }
            .fail { color:var(--fail); font-weight:600; }
            .note { color:var(--muted); font-weight:400; font-size:12px; }
            .cards { display:grid; grid-template-columns:repeat(4, 1fr); gap:12px; }
            .card { border:1px solid var(--line); border-radius:6px; padding:10px 12px; }
            .card b { display:block; font-size:20px; }
            .card span { color:var(--muted); font-size:12px; }
            .bar { height:14px; background:var(--accent); border-radius:2px; }
            .hist td { border:none; padding:3px 8px; }
            .hist td.track { width:70%; }
            footer { margin-top:28px; color:var(--muted); font-size:12px; text-align:center; }
            @media print {
              body { background:#fff; padding:0; }
              main { border:none; padding:0; max-width:none; }
              tr { page-break-inside:avoid; }
              .bar { -webkit-print-color-adjust:exact; print-color-adjust:exact; }
            }
            """;

    private HtmlReport() {
    }

    public static String render(Report report) {
        Evaluator ev = report.evaluator();
        Statistics s = report.statistics();
        StringBuilder h = new StringBuilder(16_384);
        h.append("<!DOCTYPE html>\n<html lang=\"tr\">\n<head>\n<meta charset=\"UTF-8\">\n")
                .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n")
                .append("<title>").append(esc(report.title())).append("</title>\n")
                .append("<style>\n").append(CSS).append("</style>\n</head>\n<body>\n<main>\n");

        h.append("<h1>").append(esc(report.title())).append("</h1>\n");
        h.append("<p class=\"meta\">Ağırlıklar: ").append(esc(ev.weights().toString()))
                .append(" &middot; Geçme notu: ").append(Format.number(ev.passThreshold()))
                .append(" &middot; Final barajı: ").append(Format.number(ev.finalMinimum()))
                .append(" &middot; Tarih: ")
                .append(LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
                .append("</p>\n");

        h.append("<h2>Özet</h2>\n<div class=\"cards\">\n");
        card(h, Integer.toString(s.count()), "Öğrenci");
        card(h, Format.fixed(s.mean()), "Ortalama");
        card(h, Format.fixed(s.median()), "Medyan");
        card(h, Format.fixed(s.standardDeviation()), "Standart sapma");
        card(h, Format.fixed(s.highest()), "En yüksek");
        card(h, Format.fixed(s.lowest()), "En düşük");
        card(h, s.passedCount() + " / " + s.count(), "Geçen öğrenci");
        card(h, "%" + Format.number(Math.round(s.passRate() * 10) / 10.0), "Başarı oranı");
        h.append("</div>\n");

        h.append("<h2>Harf dağılımı</h2>\n<table class=\"hist\">\n<tbody>\n");
        int max = s.letterCounts().values().stream().mapToInt(Integer::intValue).max().orElse(0);
        for (Map.Entry<String, Integer> e : s.letterCounts().entrySet()) {
            double width = max == 0 ? 0 : e.getValue() * 100.0 / max;
            h.append("<tr><td class=\"text\"><b>").append(esc(e.getKey())).append("</b></td><td>")
                    .append(e.getValue()).append("</td><td class=\"track text\"><div class=\"bar\" style=\"width:")
                    .append(String.format(java.util.Locale.ROOT, "%.1f", width)).append("%\"></div></td></tr>\n");
        }
        h.append("</tbody>\n</table>\n");

        h.append("<h2>Öğrenci listesi</h2>\n<table>\n<thead><tr><th class=\"text\">No</th>")
                .append("<th class=\"text\">Ad Soyad</th>");
        for (String column : report.scoreColumns()) {
            h.append("<th>").append(esc(Report.label(column))).append("</th>");
        }
        h.append("<th>Ortalama</th><th>Harf</th><th class=\"text\">Durum</th></tr></thead>\n<tbody>\n");
        for (Evaluator.Result r : report.results()) {
            h.append("<tr><td class=\"text\">").append(esc(r.student().number())).append("</td>")
                    .append("<td class=\"text\">").append(esc(r.student().fullName())).append("</td>");
            for (String column : report.scoreColumns()) {
                h.append("<td>").append(Format.score(r.student().score(column))).append("</td>");
            }
            h.append("<td>").append(Format.fixed(r.average())).append("</td>")
                    .append("<td>").append(esc(r.letter())).append("</td>");
            if (r.passed()) {
                h.append("<td class=\"text pass\">Geçti</td>");
            } else {
                h.append("<td class=\"text fail\">Kaldı <span class=\"note\">")
                        .append(esc(r.note())).append("</span></td>");
            }
            h.append("</tr>\n");
        }
        h.append("</tbody>\n</table>\n");
        h.append("<footer>not-defteri ile oluşturuldu</footer>\n</main>\n</body>\n</html>\n");
        return h.toString();
    }

    public static void write(Report report, Path target) throws IOException {
        Files.writeString(target, render(report), StandardCharsets.UTF_8);
    }

    private static void card(StringBuilder h, String value, String label) {
        h.append("<div class=\"card\"><b>").append(esc(value)).append("</b><span>")
                .append(esc(label)).append("</span></div>\n");
    }

    static String esc(String text) {
        StringBuilder sb = new StringBuilder(text.length());
        for (char ch : text.toCharArray()) {
            switch (ch) {
                case '<' -> sb.append("&lt;");
                case '>' -> sb.append("&gt;");
                case '&' -> sb.append("&amp;");
                case '"' -> sb.append("&quot;");
                case '\'' -> sb.append("&#39;");
                default -> sb.append(ch);
            }
        }
        return sb.toString();
    }
}
