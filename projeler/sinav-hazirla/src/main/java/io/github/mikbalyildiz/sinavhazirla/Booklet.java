package io.github.mikbalyildiz.sinavhazirla;

import java.util.List;

/**
 * One printed variant of the exam (A, B, C, ...).
 *
 * @param letter    booklet letter printed on the cover
 * @param questions questions in the order they appear in this booklet
 */
public record Booklet(char letter, List<Item> questions) {

    public Booklet {
        questions = List.copyOf(questions);
    }

    /** The answer letters of this booklet, e.g. "CABDA...". */
    public String answerKey() {
        StringBuilder sb = new StringBuilder(questions.size());
        for (Item item : questions) {
            sb.append(item.correctLetter());
        }
        return sb.toString();
    }

    public double totalPoints() {
        return questions.stream().mapToDouble(item -> item.source().points()).sum();
    }

    /**
     * A question as it appears inside a booklet, with its options already shuffled.
     *
     * @param source       the original question
     * @param options      options in booklet order
     * @param correctIndex index of the correct option in booklet order
     */
    public record Item(Question source, List<String> options, int correctIndex) {

        public Item {
            options = List.copyOf(options);
        }

        public char correctLetter() {
            return (char) ('A' + correctIndex);
        }
    }
}
