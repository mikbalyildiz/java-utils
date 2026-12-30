package io.github.mikbalyildiz.validator;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ChecksTest {

    @ParameterizedTest
    @CsvSource({"10000000146, true", "10000000147, false", "01234567890, false", "1000000014, false"})
    void tcKimlik(String value, boolean expected) {
        assertEquals(expected, Checks.tcKimlik(value));
    }

    @ParameterizedTest
    @CsvSource({"1234567890, true", "9876543217, true", "1234567891, false", "12345, false"})
    void vkn(String value, boolean expected) {
        assertEquals(expected, Checks.vkn(value));
    }

    @ParameterizedTest
    @CsvSource({
        "TR33 0006 1005 1978 6457 8413 26, true, true",
        "GB82 WEST 1234 5698 7654 32, true, false",
        "TR33 0006 1005 1978 6457 8413 27, false, false",
    })
    void iban(String value, boolean anyCountry, boolean turkish) {
        assertEquals(anyCountry, Checks.iban(value));
        assertEquals(turkish, Checks.ibanTr(value));
    }

    @ParameterizedTest
    @CsvSource({"ad.soyad@ornek.com.tr, true", "a@b, false", "x..y@z.com, false"})
    void email(String value, boolean expected) {
        assertEquals(expected, Checks.email(value));
    }

    @ParameterizedTest
    @CsvSource({"4111 1111 1111 1111, true", "4111111111111112, false", "79927398713, true"})
    void luhn(String value, boolean expected) {
        assertEquals(expected, Checks.luhn(value));
    }

    @ParameterizedTest
    @CsvSource({
        "0532 123 45 67, true",
        "'+90 (312) 555-1234', true",
        "5321234567, true",
        "0850 222 33 44, true",
        "0132 123 45 67, false",
        "12345, false",
    })
    void phoneTr(String value, boolean expected) {
        assertEquals(expected, Checks.phoneTr(value));
    }
}
