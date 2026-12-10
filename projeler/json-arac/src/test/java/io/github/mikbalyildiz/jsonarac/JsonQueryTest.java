package io.github.mikbalyildiz.jsonarac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class JsonQueryTest {

    private final Object doc = JsonParser.parse("""
            {"okul": "Lise", "tam ad": "X",
             "ogrenciler": [
               {"ad": "Ayşe", "notlar": [90, 85]},
               {"ad": "Can",  "notlar": [70]},
               {"soyad": "Kaya"}
             ]}""");

    @Test
    void rootReturnsDocument() {
        assertEquals(List.of(doc), JsonQuery.evaluate(doc, "."));
    }

    @Test
    void selectsMembersAndIndices() {
        assertEquals(List.of("Lise"), JsonQuery.evaluate(doc, ".okul"));
        assertEquals(List.of("Ayşe"), JsonQuery.evaluate(doc, ".ogrenciler[0].ad"));
        assertEquals(List.of(new JsonNumber("85")), JsonQuery.evaluate(doc, ".ogrenciler[0].notlar[1]"));
        assertEquals(List.of("X"), JsonQuery.evaluate(doc, "[\"tam ad\"]"));
    }

    @Test
    void negativeIndexCountsFromEnd() {
        assertEquals(List.of("Kaya"), JsonQuery.evaluate(doc, ".ogrenciler[-1].soyad"));
    }

    @Test
    void wildcardFansOutAndSkipsMissingMembers() {
        assertEquals(List.of("Ayşe", "Can"), JsonQuery.evaluate(doc, ".ogrenciler[*].ad"));
        assertEquals(3, JsonQuery.evaluate(doc, ".ogrenciler[*].notlar[*]").size());
    }

    @Test
    void missingPathsYieldNothing() {
        assertTrue(JsonQuery.evaluate(doc, ".yok").isEmpty());
        assertTrue(JsonQuery.evaluate(doc, ".ogrenciler[10]").isEmpty());
        assertTrue(JsonQuery.evaluate(doc, ".okul[0]").isEmpty());
    }

    @Test
    void rejectsMalformedPaths() {
        assertThrows(JsonQuery.QueryException.class, () -> JsonQuery.evaluate(doc, "okul"));
        assertThrows(JsonQuery.QueryException.class, () -> JsonQuery.evaluate(doc, ".a[1"));
        assertThrows(JsonQuery.QueryException.class, () -> JsonQuery.evaluate(doc, ".a[x]"));
        assertThrows(JsonQuery.QueryException.class, () -> JsonQuery.evaluate(doc, ".a..b"));
    }
}
