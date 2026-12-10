package io.github.mikbalyildiz.sinavhazirla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class GraderTest {

    private final List<Booklet> booklets = new ExamBuilder(2026).build(ExamBuilderTest.bank(10), null, 10, 2);
    private final Grader grader = new Grader(booklets);

    @Test
    void fullMarksForThePerfectSheet() {
        String key = booklets.get(1).answerKey();
        Grader.Result r = grader.grade("Ayşe", 'b', key);
        assertEquals(10, r.correct());
        assertEquals(0, r.wrong());
        assertEquals(50.0, r.score());
        assertEquals(50.0, r.maxScore());
    }

    @Test
    void countsWrongAndBlankAnswers() {
        char[] answers = booklets.get(0).answerKey().toCharArray();
        answers[0] = answers[0] == 'A' ? 'B' : 'A';
        answers[1] = '-';
        Grader.Result r = grader.grade("Mehmet", 'A', new String(answers, 0, 9));
        assertEquals(7, r.correct());
        assertEquals(1, r.wrong());
        assertEquals(2, r.blank());
        assertEquals(35.0, r.score());
    }

    @Test
    void readsCsvWithHeaderAndColumnsPerAnswer() {
        String keyA = booklets.get(0).answerKey();
        String spread = String.join(";", keyA.split(""));
        List<Grader.Result> results = grader.grade(List.of(
                "ogrenci,kitapcik,cevaplar",
                "Ayşe Yılmaz,A," + keyA,
                "Zeynep Demir;A;" + spread,
                ""));
        assertEquals(2, results.size());
        assertEquals(50.0, results.get(0).score());
        assertEquals(50.0, results.get(1).score());
    }

    @Test
    void sameSheetScoresDifferentlyOnAnotherBooklet() {
        String keyA = booklets.get(0).answerKey();
        String keyB = booklets.get(1).answerKey();
        int expected = 0;
        for (int i = 0; i < keyA.length(); i++) {
            if (keyA.charAt(i) == keyB.charAt(i)) {
                expected++;
            }
        }
        assertEquals(expected, grader.grade("x", 'B', keyA).correct());
    }

    @Test
    void rejectsUnknownBooklet() {
        assertThrows(IllegalArgumentException.class, () -> grader.grade("x", 'Z', "ABC"));
    }
}
