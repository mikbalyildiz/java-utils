package io.github.mikbalyildiz.notdefteri;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Renders results as a plain-text table followed by class statistics. */
public final class ConsoleReport {

    private static final int HISTOGRAM_WIDTH = 30;

    private ConsoleReport() {
    }

    public static String render(Report report) {
        List<String> headers = new ArrayList<>(List.of("No", "Ad Soyad"));
        for (String column : report.scoreColumns()) {
            headers.add(Report.label(column));
        }
        headers.addAll(List.of("Ortalama", "Harf", "Durum"));

        List<List<String>> rows = new ArrayList<>();
        for (Evaluator.Result r : report.results()) {
            List<String> row = new ArrayList<>();
            row.add(r.student().number());
            row.add(r.student().fullName());
            for (String column : report.scoreColumns()) {
                row.add(Format.score(r.student().score(column)));
            }
            row.add(Format.fixed(r.average()));
            row.add(r.letter());
            row.add(Report.status(r));
            rows.add(row);
        }

        int[] widths = new int[headers.size()];
        for (int i = 0; i < headers.size(); i++) {
            widths[i] = headers.get(i).length();
            for (List<String> row : rows) {
                widths[i] = Math.max(widths[i], row.get(i).length());
            }
        }
        // Text columns are left-aligned, numeric ones right-aligned.
        boolean[] leftAligned = new boolean[headers.size()];
        leftAligned[1] = true;
        leftAligned[headers.size() - 1] = true;

        StringBuilder out = new StringBuilder();
        out.append(report.title()).append('\n');
        out.append("Ağırlıklar: ").append(report.evaluator().weights())
                .append(" | Geçme: ").append(Format.number(report.evaluator().passThreshold()))
                .append(" | Final barajı: ").append(Format.number(report.evaluator().finalMinimum()))
                .append("\n\n");

        String separator = separatorLine(widths);
        out.append(separator);
        out.append(line(headers, widths, leftAligned));
        out.append(separator);
        for (List<String> row : rows) {
            out.append(line(row, widths, leftAligned));
        }
        out.append(separator).append('\n');

        Statistics s = report.statistics();
        out.append("Sınıf istatistikleri\n");
        out.append(String.format("  Öğrenci sayısı : %d%n", s.count()));
        out.append(String.format("  Ortalama       : %s%n", Format.fixed(s.mean())));
        out.append(String.format("  Medyan         : %s%n", Format.fixed(s.median())));
        out.append(String.format("  Standart sapma : %s%n", Format.fixed(s.standardDeviation())));
        out.append(String.format("  En yüksek      : %s%n", Format.fixed(s.highest())));
        out.append(String.format("  En düşük       : %s%n", Format.fixed(s.lowest())));
        out.append(String.format("  Geçen          : %d / %d (%%%s)%n",
                s.passedCount(), s.count(), Format.number(Math.round(s.passRate() * 10) / 10.0)));
        out.append('\n');

        out.append("Harf dağılımı\n");
        int max = s.letterCounts().values().stream().mapToInt(Integer::intValue).max().orElse(0);
        for (Map.Entry<String, Integer> e : s.letterCounts().entrySet()) {
            int bar = max == 0 ? 0 : (int) Math.round(e.getValue() * (double) HISTOGRAM_WIDTH / max);
            out.append(String.format("  %-3s %3d  %s%n", e.getKey(), e.getValue(), "█".repeat(bar)));
        }
        return out.toString();
    }

    private static String separatorLine(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) {
            sb.append("-".repeat(w + 2)).append('+');
        }
        return sb.append('\n').toString();
    }

    private static String line(List<String> cells, int[] widths, boolean[] leftAligned) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < cells.size(); i++) {
            String cell = cells.get(i);
            String padding = " ".repeat(widths[i] - cell.length());
            sb.append(' ').append(leftAligned[i] ? cell + padding : padding + cell).append(" |");
        }
        return sb.append('\n').toString();
    }
}
