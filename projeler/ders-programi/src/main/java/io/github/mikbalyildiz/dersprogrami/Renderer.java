package io.github.mikbalyildiz.dersprogrami;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/** Turns a {@link Timetable} into console tables or a printable HTML page. */
public final class Renderer {

    private static final String EMPTY = "-";

    private Renderer() {
    }

    /** All class grids followed by all teacher grids, as plain text. */
    public static String toText(Timetable table) {
        Config cfg = table.config();
        StringBuilder out = new StringBuilder();
        for (int c = 0; c < cfg.classes().size(); c++) {
            int ci = c;
            out.append("Sinif: ").append(cfg.classes().get(c).name()).append('\n');
            out.append(grid(cfg, s -> {
                Config.Lesson lesson = table.lessonAt(ci, s);
                return lesson == null ? null : lesson.name() + " (" + lesson.teacher() + ")";
            })).append('\n');
        }
        for (String teacher : cfg.teachers()) {
            out.append("Ogretmen: ").append(teacher).append('\n');
            out.append(grid(cfg, s -> cfg.unavailable().get(teacher).contains(s)
                    ? "x" : table.teacherCell(teacher, s))).append('\n');
        }
        return out.toString();
    }

    private static String grid(Config cfg, IntFunction<String> cell) {
        int days = cfg.days().size();
        int periods = cfg.periodsPerDay();
        String[][] rows = new String[periods + 1][days + 1];
        rows[0][0] = "Saat";
        for (int d = 0; d < days; d++) {
            rows[0][d + 1] = cfg.days().get(d);
        }
        for (int p = 0; p < periods; p++) {
            rows[p + 1][0] = String.valueOf(p + 1);
            for (int d = 0; d < days; d++) {
                String text = cell.apply(cfg.slot(d, p));
                rows[p + 1][d + 1] = text == null ? EMPTY : text;
            }
        }

        int[] widths = new int[days + 1];
        for (String[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                widths[i] = Math.max(widths[i], row[i].length());
            }
        }
        StringBuilder sb = new StringBuilder();
        String rule = rule(widths);
        sb.append(rule);
        for (int r = 0; r < rows.length; r++) {
            sb.append('|');
            for (int i = 0; i < widths.length; i++) {
                sb.append(' ').append(pad(rows[r][i], widths[i])).append(" |");
            }
            sb.append('\n');
            if (r == 0) {
                sb.append(rule);
            }
        }
        return sb.append(rule).toString();
    }

    private static String rule(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append('+');
        }
        return sb.append('\n').toString();
    }

    private static String pad(String s, int width) {
        return s + " ".repeat(width - s.length());
    }

    /** A standalone HTML page with one table per class and per teacher. */
    public static String toHtml(Timetable table) {
        Config cfg = table.config();
        List<String> sections = new ArrayList<>();
        for (int c = 0; c < cfg.classes().size(); c++) {
            int ci = c;
            sections.add(htmlTable("Sınıf " + cfg.classes().get(c).name(), cfg, s -> {
                Config.Lesson lesson = table.lessonAt(ci, s);
                return lesson == null ? null
                        : "<b>" + esc(lesson.name()) + "</b><br><small>" + esc(lesson.teacher()) + "</small>";
            }));
        }
        for (String teacher : cfg.teachers()) {
            sections.add(htmlTable("Öğretmen " + teacher, cfg, s -> {
                if (cfg.unavailable().get(teacher).contains(s)) {
                    return "<span class=\"off\">müsait değil</span>";
                }
                String text = table.teacherCell(teacher, s);
                return text == null ? null : esc(text);
            }));
        }

        return """
                <!DOCTYPE html>
                <html lang="tr">
                <head>
                <meta charset="UTF-8">
                <title>Haftalık Ders Programı</title>
                <style>
                  body { font-family: system-ui, sans-serif; margin: 2rem; color: #222; }
                  h1 { font-size: 1.5rem; }
                  section { page-break-after: always; margin-bottom: 2rem; }
                  h2 { font-size: 1.15rem; margin-bottom: .5rem; }
                  table { border-collapse: collapse; width: 100%%; table-layout: fixed; }
                  th, td { border: 1px solid #888; padding: .4rem; text-align: center; height: 2.6rem; }
                  th { background: #eee; }
                  th.p { width: 3rem; }
                  td small { color: #555; }
                  .off { color: #a33; font-size: .8rem; }
                  @media print { body { margin: 0; } section { margin: 0; } }
                </style>
                </head>
                <body>
                <h1>Haftalık Ders Programı</h1>
                %s
                </body>
                </html>
                """.formatted(String.join("\n", sections));
    }

    private static String htmlTable(String title, Config cfg, IntFunction<String> cell) {
        StringBuilder sb = new StringBuilder();
        sb.append("<section>\n<h2>").append(esc(title)).append("</h2>\n<table>\n<tr><th class=\"p\">Saat</th>");
        for (String day : cfg.days()) {
            sb.append("<th>").append(esc(day)).append("</th>");
        }
        sb.append("</tr>\n");
        for (int p = 0; p < cfg.periodsPerDay(); p++) {
            sb.append("<tr><th class=\"p\">").append(p + 1).append("</th>");
            for (int d = 0; d < cfg.days().size(); d++) {
                String html = cell.apply(cfg.slot(d, p));
                sb.append("<td>").append(html == null ? "" : html).append("</td>");
            }
            sb.append("</tr>\n");
        }
        return sb.append("</table>\n</section>").toString();
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
