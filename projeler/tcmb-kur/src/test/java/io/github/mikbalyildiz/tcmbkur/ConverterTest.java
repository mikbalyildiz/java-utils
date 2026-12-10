package io.github.mikbalyildiz.tcmbkur;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConverterTest {

    private static Currency currency(String code, int unit, String buying, String selling) {
        return new Currency(code, unit, code, code,
                buying == null ? null : new BigDecimal(buying),
                selling == null ? null : new BigDecimal(selling),
                null, null);
    }

    private final Converter converter = new Converter(new RateTable(LocalDate.of(2026, 12, 10), "2026/234", List.of(
            currency("USD", 1, "42.6815", "42.7584"),
            currency("EUR", 1, "49.6612", "49.7507"),
            currency("JPY", 100, "27.4512", "27.6331"),
            currency("XDR", 1, null, "58.0000"),
            currency("ZZZ", 1, null, null))));

    @Test
    void convertsForeignToLira() {
        assertEquals(new BigDecimal("4268.1500"), converter.convert(new BigDecimal("100"), "USD", "TRY"));
    }

    @Test
    void convertsLiraToForeign() {
        assertEquals(new BigDecimal("2.3429"), converter.convert(new BigDecimal("100"), "TRY", "USD"));
    }

    @Test
    void convertsCrossRate() {
        // 250 * 49.6612 / 42.6815 = 290.8825...
        assertEquals(new BigDecimal("290.8825"), converter.convert(new BigDecimal("250"), "EUR", "USD"));
    }

    @Test
    void respectsQuotedUnit() {
        // JPY is quoted per 100 yen.
        assertEquals(new BigDecimal("274.5120"), converter.convert(new BigDecimal("1000"), "JPY", "TRY"));
    }

    @Test
    void isCaseInsensitiveAndHandlesSameCurrency() {
        assertEquals(new BigDecimal("12.5000"), converter.convert(new BigDecimal("12.5"), "eur", "Eur"));
    }

    @Test
    void fallsBackToSellingRate() {
        assertEquals(new BigDecimal("58.0000"), converter.convert(BigDecimal.ONE, "XDR", "TRY"));
    }

    @Test
    void rejectsUnknownOrUnpricedCurrency() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(BigDecimal.ONE, "ABC", "TRY"));
        assertThrows(IllegalArgumentException.class, () -> converter.convert(BigDecimal.ONE, "ZZZ", "TRY"));
    }
}
