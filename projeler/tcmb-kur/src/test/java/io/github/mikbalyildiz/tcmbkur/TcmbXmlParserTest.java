package io.github.mikbalyildiz.tcmbkur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TcmbXmlParserTest {

    private final TcmbXmlParser parser = new TcmbXmlParser();

    private static InputStream xml(String s) {
        return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void parsesSampleBulletin() throws Exception {
        RateTable table;
        try (InputStream in = Files.newInputStream(Path.of("ornek", "today.xml"))) {
            table = parser.parse(in);
        }

        assertEquals(LocalDate.of(2026, 12, 10), table.date());
        assertEquals("2026/234", table.bulletinNo());
        assertEquals(16, table.currencies().size());
        assertEquals("USD", table.currencies().get(0).code());

        Currency usd = table.find("usd").orElseThrow();
        assertEquals(1, usd.unit());
        assertEquals("ABD DOLARI", usd.nameTr());
        assertEquals("US DOLLAR", usd.nameEn());
        assertEquals(new BigDecimal("42.6815"), usd.forexBuying());
        assertEquals(new BigDecimal("42.8225"), usd.banknoteSelling());
    }

    @Test
    void readsUnitAndEmptyFields() throws Exception {
        RateTable table;
        try (InputStream in = Files.newInputStream(Path.of("ornek", "today.xml"))) {
            table = parser.parse(in);
        }
        assertEquals(100, table.find("JPY").orElseThrow().unit());

        Currency xdr = table.find("XDR").orElseThrow();
        assertEquals(new BigDecimal("58.2147"), xdr.forexBuying());
        assertNull(xdr.forexSelling());
        assertNull(xdr.banknoteBuying());
        assertTrue(table.find("XYZ").isEmpty());
    }

    @Test
    void fallsBackToKodAttribute() throws Exception {
        RateTable table = parser.parse(xml("""
                <Tarih_Date Tarih="01.12.2026" Bulten_No="2026/228">
                  <Currency Kod="EUR"><Unit>1</Unit><ForexBuying>49.10</ForexBuying></Currency>
                </Tarih_Date>
                """));
        assertEquals(LocalDate.of(2026, 12, 1), table.date());
        assertEquals(new BigDecimal("49.10"), table.find("EUR").orElseThrow().forexBuying());
    }

    @Test
    void rejectsUnexpectedRoot() {
        assertThrows(RateParseException.class, () -> parser.parse(xml("<rates/>")));
    }

    @Test
    void rejectsMalformedXml() {
        assertThrows(RateParseException.class, () -> parser.parse(xml("<Tarih_Date><Currency>")));
    }

    @Test
    void rejectsInvalidNumber() {
        assertThrows(RateParseException.class, () -> parser.parse(xml("""
                <Tarih_Date Tarih="01.12.2026">
                  <Currency CurrencyCode="USD"><Unit>1</Unit><ForexBuying>abc</ForexBuying></Currency>
                </Tarih_Date>
                """)));
    }

    @Test
    void rejectsDoctype() {
        String xxe = """
                <?xml version="1.0"?>
                <!DOCTYPE x [<!ENTITY e SYSTEM "file:///etc/passwd">]>
                <Tarih_Date Tarih="01.12.2026"><Currency CurrencyCode="USD"><Isim>&e;</Isim></Currency></Tarih_Date>
                """;
        assertThrows(RateParseException.class, () -> parser.parse(xml(xxe)));
    }

    @Test
    void buildsTodayAndArchiveUrls() {
        assertEquals("https://www.tcmb.gov.tr/kurlar/today.xml", RateFetcher.urlFor(null).toString());
        assertEquals("https://www.tcmb.gov.tr/kurlar/202612/01122026.xml",
                RateFetcher.urlFor(LocalDate.of(2026, 12, 1)).toString());
    }
}
