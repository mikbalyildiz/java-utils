package io.github.mikbalyildiz.sinavhazirla;

import java.util.List;

/**
 * A single multiple-choice question as written in the question bank.
 *
 * @param number       1-based position in the source file, used to trace a question back
 * @param text         question stem; may span several lines
 * @param options      answer options in their original order (4 or 5 entries)
 * @param correctIndex index of the correct option inside {@code options}
 * @param topic        optional topic tag without the leading '#', or {@code null}
 * @param points       how many points the question is worth
 */
public record Question(int number, String text, List<String> options, int correctIndex,
                       String topic, double points) {

    public Question {
        options = List.copyOf(options);
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("correct option index out of range: " + correctIndex);
        }
    }
}
