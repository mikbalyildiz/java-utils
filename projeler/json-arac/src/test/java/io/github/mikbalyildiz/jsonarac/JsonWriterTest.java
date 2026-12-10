package io.github.mikbalyildiz.jsonarac;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class JsonWriterTest {

    @Test
    void prettyPrintsWithRequestedIndent() {
        Object value = JsonParser.parse("{\"a\":[1,{\"b\":null}],\"c\":{},\"d\":[]}");
        String expected = """
                {
                    "a": [
                        1,
                        {
                            "b": null
                        }
                    ],
                    "c": {},
                    "d": []
                }""";
        assertEquals(expected, JsonWriter.pretty(value, 4));
    }

    @Test
    void compactsWithoutWhitespace() {
        Object value = JsonParser.parse("{ \"a\" : [ 1 , 2.50 , \"x y\" ] , \"b\" : true }");
        assertEquals("{\"a\":[1,2.50,\"x y\"],\"b\":true}", JsonWriter.compact(value));
    }

    @Test
    void escapesControlCharactersButKeepsUnicode() {
        Object value = JsonParser.parse("\"Şü\\n\\u0001\\\"\"");
        assertEquals("\"Şü\\n\\u0001\\\"\"", JsonWriter.compact(value));
    }

    @Test
    void roundTripsSampleFile() throws IOException {
        String text = Files.readString(Path.of("ornek/veri.json"));
        Object original = JsonParser.parse(text);
        String pretty = JsonWriter.pretty(original, 2);
        String compact = JsonWriter.compact(original);
        assertEquals(original, JsonParser.parse(pretty));
        assertEquals(original, JsonParser.parse(compact));
        // Formatting is idempotent.
        assertEquals(pretty, JsonWriter.pretty(JsonParser.parse(pretty), 2));
        assertEquals(compact, JsonWriter.compact(JsonParser.parse(pretty)));
    }
}
