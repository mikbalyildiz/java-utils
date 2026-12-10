package io.github.mikbalyildiz.notdefteri;

import java.util.List;

/** Everything a renderer needs: configuration, per-student results and class statistics. */
public record Report(
        String title,
        List<String> scoreColumns,
        Evaluator evaluator,
        List<Evaluator.Result> results,
        Statistics statistics) {

    public static Report build(String title, CsvReader.Table table, Evaluator evaluator) {
        List<Evaluator.Result> results = evaluator.evaluateAll(table.students());
        return new Report(title, table.scoreColumns(), evaluator, results,
                Statistics.of(results, evaluator.scale()));
    }

    /** Human-readable Turkish label for a normalized column name. */
    static String label(String column) {
        return switch (column) {
            case "vize" -> "Vize";
            case "final" -> "Final";
            case "odev" -> "Ödev";
            case "proje" -> "Proje";
            default -> column.isEmpty() ? column : Character.toUpperCase(column.charAt(0)) + column.substring(1);
        };
    }

    static String status(Evaluator.Result result) {
        return result.passed() ? "Geçti" : "Kaldı (" + result.note() + ")";
    }
}
