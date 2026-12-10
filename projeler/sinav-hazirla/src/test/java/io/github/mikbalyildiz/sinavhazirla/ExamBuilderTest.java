package io.github.mikbalyildiz.sinavhazirla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ExamBuilderTest {

    /** Builds a bank of distinct questions; question i is correct at option i % 4. */
    static List<Question> bank(int size) {
        List<Question> questions = new ArrayList<>();
        for (int i = 1; i <= size; i++) {
            List<String> options = List.of("q" + i + "-o0", "q" + i + "-o1", "q" + i + "-o2", "q" + i + "-o3");
            questions.add(new Question(i, "Question " + i, options, i % 4, i % 2 == 0 ? "even" : "odd", 5));
        }
        return questions;
    }

    @Test
    void sameSeedProducesIdenticalBooklets() {
        List<Booklet> first = new ExamBuilder(42).build(bank(20), null, 10, 4);
        List<Booklet> second = new ExamBuilder(42).build(bank(20), null, 10, 4);
        assertEquals(first, second);
    }

    @Test
    void differentSeedsProduceDifferentBooklets() {
        List<Booklet> first = new ExamBuilder(1).build(bank(20), null, 20, 1);
        List<Booklet> second = new ExamBuilder(2).build(bank(20), null, 20, 1);
        assertNotEquals(first, second);
    }

    @Test
    void addingBookletsDoesNotChangeExistingOnes() {
        List<Booklet> two = new ExamBuilder(7).build(bank(15), null, 10, 2);
        List<Booklet> four = new ExamBuilder(7).build(bank(15), null, 10, 4);
        assertEquals(two, four.subList(0, 2));
    }

    @Test
    void answerKeyPointsAtOriginalCorrectOptionAfterShuffle() {
        List<Question> bank = bank(20);
        for (Booklet booklet : new ExamBuilder(99).build(bank, null, 20, 5)) {
            for (Booklet.Item item : booklet.questions()) {
                Question source = item.source();
                String expected = source.options().get(source.correctIndex());
                assertEquals(expected, item.options().get(item.correctIndex()));
                assertEquals(new HashSet<>(source.options()), new HashSet<>(item.options()));
            }
        }
    }

    @Test
    void allBookletsShareTheSameQuestionSet() {
        List<Booklet> booklets = new ExamBuilder(5).build(bank(30), null, 12, 3);
        Set<Integer> reference = numbers(booklets.get(0));
        assertEquals(12, reference.size());
        for (Booklet b : booklets) {
            assertEquals(reference, numbers(b));
        }
        assertEquals('C', booklets.get(2).letter());
    }

    @Test
    void filtersByTopic() {
        List<Booklet> booklets = new ExamBuilder(3).build(bank(10), "#Even", 0, 1);
        assertEquals(5, booklets.get(0).questions().size());
        assertTrue(booklets.get(0).questions().stream().allMatch(i -> "even".equals(i.source().topic())));
    }

    @Test
    void rejectsImpossibleRequests() {
        ExamBuilder builder = new ExamBuilder(1);
        assertThrows(IllegalArgumentException.class, () -> builder.build(bank(5), null, 6, 1));
        assertThrows(IllegalArgumentException.class, () -> builder.build(bank(5), "missing", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> builder.build(bank(5), null, 0, 27));
    }

    private static Set<Integer> numbers(Booklet booklet) {
        Set<Integer> numbers = new HashSet<>();
        booklet.questions().forEach(item -> numbers.add(item.source().number()));
        return numbers;
    }
}
