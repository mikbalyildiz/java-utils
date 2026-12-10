package io.github.mikbalyildiz.notdefteri;

import java.util.ArrayList;
import java.util.List;

/**
 * Applies the weighting, pass rules and letter table to a list of students.
 *
 * <p>A student passes when the weighted average is at least {@code passThreshold} and the final
 * exam score is at least {@code finalMinimum}. A student who fails the final-exam minimum receives
 * the lowest letter regardless of the average.
 */
public final class Evaluator {

    /** Column name of the final exam. */
    public static final String FINAL_COLUMN = "final";

    private final Weights weights;
    private final GradeScale scale;
    private final double passThreshold;
    private final double finalMinimum;

    public Evaluator(Weights weights, GradeScale scale, double passThreshold, double finalMinimum) {
        this.weights = weights;
        this.scale = scale;
        this.passThreshold = passThreshold;
        this.finalMinimum = finalMinimum;
    }

    /** Outcome for a single student. */
    public record Result(Student student, double average, String letter, boolean passed, String note) {
    }

    public Result evaluate(Student student) {
        double average = weights.average(student);
        Double finalScore = student.score(FINAL_COLUMN);
        if (finalScore == null && weights.asMap().containsKey(FINAL_COLUMN)) {
            return new Result(student, average, scale.lowestLetter(), false, "Finale girmedi");
        }
        if (finalScore != null && finalScore < finalMinimum) {
            return new Result(student, average, scale.lowestLetter(), false, "Final barajı altında");
        }
        if (average < passThreshold) {
            return new Result(student, average, scale.letterFor(average), false, "Ortalama yetersiz");
        }
        return new Result(student, average, scale.letterFor(average), true, "");
    }

    public List<Result> evaluateAll(List<Student> students) {
        List<Result> results = new ArrayList<>(students.size());
        for (Student s : students) {
            results.add(evaluate(s));
        }
        return results;
    }

    public Weights weights() {
        return weights;
    }

    public GradeScale scale() {
        return scale;
    }

    public double passThreshold() {
        return passThreshold;
    }

    public double finalMinimum() {
        return finalMinimum;
    }
}
