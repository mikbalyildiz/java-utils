package io.github.mikbalyildiz.jsonarac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JsonParserTest {

    @Test
    void parsesScalars() {
        assertEquals(Boolean.TRUE, JsonParser.parse("true"));
        assertEquals(Boolean.FALSE, JsonParser.parse(" false "));
        assertNull(JsonParser.parse("null"));
        assertEquals("merhaba", JsonParser.parse("\"merhaba\""));
    }

    @Test
    void decodesEscapesAndUnicode() {
        assertEquals("a\"b\\c/d\b\f\n\r\t", JsonParser.parse("\"a\\\"b\\\\c\\/d\\b\\f\\n\\r\\t\""));
        assertEquals("İğüşöç", JsonParser.parse("\"\\u0130\\u011f\\u00fc\\u015f\\u00f6\\u00e7\""));
        assertEquals("ç", JsonParser.parse("\"ç\""));
        // U+1F600 written as a UTF-16 surrogate pair.
        assertEquals("\uD83D\uDE00", JsonParser.parse("\"\\uD83D\\uDE00\""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0", "42", "-17", "3.14", "1e10", "1E+2", "2.5e-3", "-0.0"})
    void keepsValidNumbersVerbatim(String number) {
        assertEquals(new JsonNumber(number), JsonParser.parse(number));
    }

    @ParameterizedTest
    @ValueSource(strings = {"01", "-", "1.", ".5", "1e", "+1", "0x10", "NaN", "Infinity"})
    void rejectsInvalidNumbers(String number) {
        assertThrows(JsonParseException.class, () -> JsonParser.parse(number));
    }

    @Test
    void parsesNestedStructuresPreservingKeyOrder() {
        Object value = JsonParser.parse("{\"z\":1,\"a\":[true,{\"b\":[[]]},null],\"m\":{}}");
        Map<?, ?> map = (Map<?, ?>) value;
        assertEquals(List.of("z", "a", "m"), List.copyOf(map.keySet()));
        List<?> a = (List<?>) map.get("a");
        assertEquals(3, a.size());
        assertEquals(List.of(List.of()), ((Map<?, ?>) a.get(1)).get("b"));
    }

    @Test
    void handlesDeepNesting() {
        String deep = "[".repeat(500) + "]".repeat(500);
        assertTrue(JsonParser.parse(deep) instanceof List<?>);
    }

    @Test
    void reportsLineAndColumnOfMissingComma() {
        String text = "{\n  \"ad\": \"Ali\"\n  \"yas\": 3\n}";
        JsonParseException e = assertThrows(JsonParseException.class, () -> JsonParser.parse(text));
        assertEquals(3, e.line());
        assertEquals(3, e.column());
        assertTrue(e.getMessage().contains("','"), e.getMessage());
        assertEquals("3:3: " + e.getMessage() + "\n    \"yas\": 3\n    ^", e.describe());
    }

    @Test
    void reportsTrailingComma() {
        JsonParseException e = assertThrows(JsonParseException.class, () -> JsonParser.parse("[1, 2, ]"));
        assertEquals(1, e.line());
        assertEquals(8, e.column());
    }

    @Test
    void reportsUnterminatedStringAtEndOfInput() {
        JsonParseException e = assertThrows(JsonParseException.class, () -> JsonParser.parse("{\"a\": \"abc"));
        assertEquals(11, e.column());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "{", "[1 2]", "{'a':1}", "{\"a\" 1}", "{a:1}", "tru", "\"\\x\"",
        "\"\\u12G4\"", "\"tab\there\"", "[1] 2", "{\"a\":1,}"})
    void rejectsMalformedDocuments(String text) {
        assertThrows(JsonParseException.class, () -> JsonParser.parse(text));
    }
}
