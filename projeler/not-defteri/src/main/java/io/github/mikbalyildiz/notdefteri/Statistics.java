package io.github.mikbalyildiz.notdefteri;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Descriptive statistics for a class. */
public record Statistics(
        int count,
        double mean,
        double median,
        double standardDeviation,
        double highest,
        double lowest,
        int passedCount,
        Map<String, Integer> letterCounts) {

    public double passRate() {
        return count == 0 ? 0 : passedCount * 100.0 / count;
    }

    public static Statistics of(List<Evaluator.Result> results, GradeScale scale) {
        Map<String, Integer> letters = new LinkedHashMap<>();
        for (GradeScale.Band band : scale.bands()) {
            letters.put(band.letter(), 0);
        }
        if (results.isEmpty()) {
            return new Statistics(0, 0, 0, 0, 0, 0, 0, letters);
        }

        List<Double> values = new ArrayList<>(results.size());
        int passed = 0;
        for (Evaluator.Result r : results) {
            values.add(r.average());
            letters.merge(r.letter(), 1, Integer::sum);
            if (r.passed()) {
                passed++;
            }
        }
        return new Statistics(values.size(), mean(values), median(values), standardDeviation(values),
                Collections.max(values), Collections.min(values), passed, letters);
    }

    static double mean(List<Double> values) {
        double sum = 0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.size();
    }

    static double median(List<Double> values) {
        List<Double> sorted = new ArrayList<>(values);
        Collections.sort(sorted);
        int n = sorted.size();
        return n % 2 == 1 ? sorted.get(n / 2) : (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
    }

    /** Population standard deviation, since the whole class is the population. */
    static double standardDeviation(List<Double> values) {
        double mean = mean(values);
        double squares = 0;
        for (double v : values) {
            squares += (v - mean) * (v - mean);
        }
        return Math.sqrt(squares / values.size());
    }
}
