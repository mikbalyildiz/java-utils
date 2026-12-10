package io.github.mikbalyildiz.notdefteri;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Map;
import org.junit.jupiter.api.Test;

class WeightsTest {

    private static Student student(Double vize, Double fin, Double odev) {
        java.util.Map<String, Double> scores = new java.util.LinkedHashMap<>();
        scores.put("vize", vize);
        scores.put("final", fin);
        scores.put("odev", odev);
        return new Student("1", "Test", "Öğrenci", scores);
    }

    @Test
    void defaultWeightsAreFortySixty() {
        assertEquals(70.0, Weights.defaults().average(student(40.0, 90.0, null)));
    }

    @Test
    void weightsAreRelativeAndNormalized() {
        Weights w = Weights.parse("vize=2, final=3");
        assertEquals(40.0, w.percent("vize"), 1e-9);
        assertEquals(70.0, w.average(student(40.0, 90.0, null)));
    }

    @Test
    void missingScoreCountsAsZero() {
        Weights w = Weights.parse("vize=30,odev=10,final=60");
        assertEquals(15.0, w.average(student(50.0, null, null)));
        assertEquals(74.5, w.average(student(55.0, 80.0, 100.0)));
    }

    @Test
    void parsesTurkishColumnNames() {
        assertEquals(Map.of("odev", 100.0), Weights.parse("Ödev=100").asMap());
    }

    @Test
    void rejectsInvalidSpecifications() {
        assertThrows(IllegalArgumentException.class, () -> Weights.parse("vize"));
        assertThrows(IllegalArgumentException.class, () -> Weights.parse("vize=x"));
        assertThrows(IllegalArgumentException.class, () -> Weights.parse("vize=0,final=0"));
        assertThrows(IllegalArgumentException.class, () -> Weights.parse("vize=-10,final=60"));
    }
}
