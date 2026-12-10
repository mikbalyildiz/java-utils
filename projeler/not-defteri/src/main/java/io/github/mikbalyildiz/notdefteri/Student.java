package io.github.mikbalyildiz.notdefteri;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * A single student row read from the input file.
 *
 * <p>Scores are keyed by their normalized column name (for example {@code vize}, {@code final}).
 * A {@code null} value means the cell was left empty, which usually indicates the student did
 * not attend that exam.
 */
public final class Student {

    private final String number;
    private final String firstName;
    private final String lastName;
    private final Map<String, Double> scores;

    public Student(String number, String firstName, String lastName, Map<String, Double> scores) {
        this.number = Objects.requireNonNull(number, "number");
        this.firstName = Objects.requireNonNull(firstName, "firstName");
        this.lastName = Objects.requireNonNull(lastName, "lastName");
        this.scores = Collections.unmodifiableMap(new LinkedHashMap<>(scores));
    }

    public String number() {
        return number;
    }

    public String firstName() {
        return firstName;
    }

    public String lastName() {
        return lastName;
    }

    public String fullName() {
        return firstName + " " + lastName;
    }

    /** Returns all scores in column order; values may be {@code null}. */
    public Map<String, Double> scores() {
        return scores;
    }

    /** Returns the score for the given column, or {@code null} if missing or empty. */
    public Double score(String column) {
        return scores.get(column);
    }
}
