package io.github.mikbalyildiz.sinavhazirla;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Selects questions from the bank and builds shuffled booklets.
 *
 * <p>Everything is driven by a single seed: the same bank, settings and seed always
 * produce the same booklets. This is what makes grading possible later without storing
 * any state, because the answer keys can simply be rebuilt.
 */
public final class ExamBuilder {

    /** Upper bound for booklets; letters beyond Z would not make sense on paper. */
    public static final int MAX_BOOKLETS = 26;

    private final long seed;

    public ExamBuilder(long seed) {
        this.seed = seed;
    }

    /**
     * Builds the booklets.
     *
     * @param bank          all questions from the bank
     * @param topic         only use questions with this topic, or {@code null} for all
     * @param questionCount how many questions each booklet should contain; 0 means all
     * @param bookletCount  number of booklets to build (1..26)
     */
    public List<Booklet> build(List<Question> bank, String topic, int questionCount, int bookletCount) {
        if (bookletCount < 1 || bookletCount > MAX_BOOKLETS) {
            throw new IllegalArgumentException("booklet count must be between 1 and " + MAX_BOOKLETS);
        }
        List<Question> pool = filterByTopic(bank, topic);
        if (pool.isEmpty()) {
            throw new IllegalArgumentException(topic == null
                    ? "the question bank is empty"
                    : "no questions found for topic '" + topic + "'");
        }
        int count = questionCount <= 0 ? pool.size() : questionCount;
        if (count > pool.size()) {
            throw new IllegalArgumentException("requested " + count + " questions but only "
                    + pool.size() + " are available");
        }

        // Pick the question set once so every booklet asks exactly the same questions.
        Random selectionRandom = new Random(seed);
        List<Question> selected = new ArrayList<>(pool);
        Collections.shuffle(selected, selectionRandom);
        selected = selected.subList(0, count);

        List<Booklet> booklets = new ArrayList<>(bookletCount);
        for (int b = 0; b < bookletCount; b++) {
            // Each booklet gets its own stream derived from the seed, so adding a booklet
            // never changes the ones that were already printed.
            Random random = new Random(seed * 31 + b + 1);
            List<Question> order = new ArrayList<>(selected);
            Collections.shuffle(order, random);

            List<Booklet.Item> items = new ArrayList<>(count);
            for (Question q : order) {
                items.add(shuffleOptions(q, random));
            }
            booklets.add(new Booklet((char) ('A' + b), items));
        }
        return booklets;
    }

    private static Booklet.Item shuffleOptions(Question q, Random random) {
        List<Integer> permutation = new ArrayList<>();
        for (int i = 0; i < q.options().size(); i++) {
            permutation.add(i);
        }
        Collections.shuffle(permutation, random);

        List<String> options = new ArrayList<>(permutation.size());
        int correct = -1;
        for (int i = 0; i < permutation.size(); i++) {
            int original = permutation.get(i);
            options.add(q.options().get(original));
            if (original == q.correctIndex()) {
                correct = i;
            }
        }
        return new Booklet.Item(q, options, correct);
    }

    private static List<Question> filterByTopic(List<Question> bank, String topic) {
        if (topic == null || topic.isBlank()) {
            return bank;
        }
        String wanted = topic.strip().replaceFirst("^#", "").toLowerCase(Locale.ROOT);
        return bank.stream().filter(q -> wanted.equals(q.topic())).toList();
    }
}
