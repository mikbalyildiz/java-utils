package io.github.mikbalyildiz.notdefteri;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GradeScaleTest {

    @ParameterizedTest
    @CsvSource({"100,AA", "90,AA", "89.99,BA", "85,BA", "80,BB", "75,CB", "70,CC",
                "65,DC", "60,DD", "50,FD", "49.99,FF", "0,FF"})
    void defaultScaleBoundaries(double score, String expected) {
        assertEquals(expected, GradeScale.defaults().letterFor(score));
    }

    @Test
    void customScaleIsSortedRegardlessOfInputOrder() {
        GradeScale scale = GradeScale.parse("F=0, A=85, B=70, c=55");
        assertEquals("A", scale.letterFor(86));
        assertEquals("C", scale.letterFor(60));
        assertEquals("F", scale.lowestLetter());
    }

    @Test
    void evaluatorAppliesPassRulesAndFinalMinimum() {
        Evaluator ev = new Evaluator(Weights.defaults(), GradeScale.defaults(), 50, 50);

        Evaluator.Result ok = ev.evaluate(student(60.0, 70.0));
        assertTrue(ok.passed());
        assertEquals(66.0, ok.average());
        assertEquals("DC", ok.letter());

        Evaluator.Result lowFinal = ev.evaluate(student(100.0, 45.0));
        assertFalse(lowFinal.passed());
        assertEquals("FF", lowFinal.letter());

        Evaluator.Result absent = ev.evaluate(student(80.0, null));
        assertFalse(absent.passed());
        assertEquals("FF", absent.letter());

        Evaluator.Result lowAverage = ev.evaluate(student(20.0, 55.0));
        assertFalse(lowAverage.passed());
        assertEquals("FF", lowAverage.letter());
    }

    private static Student student(Double vize, Double fin) {
        Map<String, Double> scores = new java.util.LinkedHashMap<>();
        scores.put("vize", vize);
        scores.put("final", fin);
        return new Student("1", "Test", "Öğrenci", scores);
    }
}
