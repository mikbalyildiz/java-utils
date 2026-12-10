package io.github.mikbalyildiz.jsonarac;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CsvConverterTest {

    @Test
    void convertsRaggedRecordsWithUnionHeader() {
        Object rows = JsonParser.parse("""
                [{"ad": "Ali", "yas": 30},
                 {"ad": "Veli", "sehir": "Bursa"},
                 {"yas": null, "ad": "Can"}]""");
        String expected = "ad,yas,sehir\r\n"
                + "Ali,30,\r\n"
                + "Veli,,Bursa\r\n"
                + "Can,,\r\n";
        assertEquals(expected, CsvConverter.toCsv(rows));
    }

    @Test
    void quotesSpecialCharactersAndEmbedsNestedJson() {
        Object rows = JsonParser.parse("""
                [{"a": "x, y", "b": "dedi \\"merhaba\\"", "c": "iki\\nsatır", "d": [1, {"e": true}]}]""");
        String expected = "a,b,c,d\r\n"
                + "\"x, y\",\"dedi \"\"merhaba\"\"\",\"iki\nsatır\",\"[1,{\"\"e\"\":true}]\"\r\n";
        assertEquals(expected, CsvConverter.toCsv(rows));
    }

    @Test
    void rejectsNonTabularInput() {
        assertThrows(IllegalArgumentException.class, () -> CsvConverter.toCsv(JsonParser.parse("{}")));
        assertThrows(IllegalArgumentException.class, () -> CsvConverter.toCsv(JsonParser.parse("[1, 2]")));
    }
}
