package io.github.mikbalyildiz.gorevapi;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTest {

    @Test
    void parsesPrimitives() {
        assertEquals(42L, Json.parse("42"));
        assertEquals(-7L, Json.parse(" -7 "));
        assertEquals(3.5, Json.parse("3.5"));
        assertEquals(1e3, Json.parse("1e3"));
        assertEquals(true, Json.parse("true"));
        assertEquals(false, Json.parse("false"));
        assertNull(Json.parse("null"));
        assertEquals("merhaba", Json.parse("\"merhaba\""));
    }

    @Test
    void parsesNestedStructures() {
        Object value = Json.parse("{\"a\": [1, {\"b\": null}], \"c\": {}, \"d\": []}");
        Map<?, ?> map = (Map<?, ?>) value;
        List<?> a = (List<?>) map.get("a");
        assertEquals(1L, a.get(0));
        assertTrue(((Map<?, ?>) a.get(1)).containsKey("b"));
        assertTrue(((Map<?, ?>) map.get("c")).isEmpty());
        assertTrue(((List<?>) map.get("d")).isEmpty());
    }

    @Test
    void decodesEscapesAndUnicode() {
        assertEquals("a\"b\\c/d\n\t", Json.parse("\"a\\\"b\\\\c\\/d\\n\\t\""));
        assertEquals("Görev ş", Json.parse("\"G\\u00f6rev \\u015f\""));
        assertEquals("çğıöşü", Json.parse("\"çğıöşü\""));
    }

    @Test
    void rejectsInvalidInput() {
        for (String bad : List.of("", "{", "[1,]", "{\"a\" 1}", "{a:1}", "tru", "\"open", "1 2", "\"\\x\"", "-")) {
            assertThrows(Json.ParseException.class, () -> Json.parse(bad), bad);
        }
    }

    @Test
    void writesCompactJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", 1L);
        map.put("baslik", "Süt \"al\"\n");
        map.put("tamamlandi", false);
        map.put("etiketler", List.of("ev", "market"));
        map.put("not", null);
        assertEquals("{\"id\":1,\"baslik\":\"Süt \\\"al\\\"\\n\",\"tamamlandi\":false,"
                + "\"etiketler\":[\"ev\",\"market\"],\"not\":null}", Json.write(map));
    }

    @Test
    void escapesControlCharacters() {
        assertEquals("\"\\u0001\"", Json.write("\u0001"));
    }

    @Test
    void roundTripsPrettyOutput() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("liste", List.of(1L, 2L, Map.of("x", true)));
        map.put("bos", List.of());
        String pretty = Json.writePretty(map);
        assertTrue(pretty.contains("\n  \"liste\": ["));
        assertEquals(map, Json.parse(pretty));
    }
}
