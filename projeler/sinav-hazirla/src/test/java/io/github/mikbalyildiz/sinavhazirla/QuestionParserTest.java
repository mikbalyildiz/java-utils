package io.github.mikbalyildiz.sinavhazirla;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuestionParserTest {

    private final QuestionParser parser = new QuestionParser();

    @Test
    void parsesTopicPointsAndCorrectOption() {
        List<Question> questions = parser.parse("""
                # Title is ignored

                ## Which keyword declares a constant? #Degiskenler
                puan: 7,5
                - const
                * final
                - static
                - let

                ## Second question without tag
                * a
                - b
                - c
                - d
                - e
                """);

        assertEquals(2, questions.size());
        Question first = questions.get(0);
        assertEquals("Which keyword declares a constant?", first.text());
        assertEquals("degiskenler", first.topic());
        assertEquals(7.5, first.points());
        assertEquals(1, first.correctIndex());
        assertEquals(List.of("const", "final", "static", "let"), first.options());

        Question second = questions.get(1);
        assertEquals(2, second.number());
        assertNull(second.topic());
        assertEquals(QuestionParser.DEFAULT_POINTS, second.points());
        assertEquals(5, second.options().size());
    }

    @Test
    void keepsMultiLineStems() {
        Question q = parser.parse("""
                ## What does this print?
                    System.out.println(1 + 2);
                - 12
                * 3
                - 1 + 2
                - error
                """).get(0);
        assertTrue(q.text().contains("System.out.println(1 + 2);"));
    }

    @Test
    void rejectsMissingCorrectAnswer() {
        QuestionFormatException e = assertThrows(QuestionFormatException.class, () -> parser.parse("""
                ## No answer
                - a
                - b
                - c
                - d
                """));
        assertEquals(1, e.line());
    }

    @Test
    void rejectsTwoCorrectAnswers() {
        assertThrows(QuestionFormatException.class, () -> parser.parse("""
                ## Two answers
                * a
                * b
                - c
                - d
                """));
    }

    @Test
    void rejectsWrongOptionCount() {
        assertThrows(QuestionFormatException.class, () -> parser.parse("""
                ## Three options
                * a
                - b
                - c
                """));
    }

    @Test
    void parsesBundledSampleBank() throws Exception {
        List<Question> bank = parser.parse(Path.of("ornek", "sorular.md"));
        assertEquals(20, bank.size());
        assertTrue(bank.stream().allMatch(q -> q.topic() != null));
    }
}
