package io.github.mikbalyildiz.trdogrulama;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigInteger;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrDogrulamaTest {

    @Test
    void bilinenTcknGecerli() {
        assertTrue(TrDogrulama.tcknGecerliMi("10000000146"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"10000000147", "00000000146", "1000000014", "100000001466", "1000000014a", " 10000000146"})
    void hataliTcknReddedilir(String deger) {
        assertFalse(TrDogrulama.tcknGecerliMi(deger));
    }

    @Test
    void uretilenTcknlerGecerliTekHaneDegisinceGecersiz() {
        Random r = new Random(42);
        for (int n = 0; n < 1000; n++) {
            String t = tcknUret(r);
            assertTrue(TrDogrulama.tcknGecerliMi(t), t);
            // Son haneyi bozmak her zaman yakalanmalı.
            // (Corrupting the last digit must always be caught.)
            char son = (char) ('0' + (t.charAt(10) - '0' + 1 + r.nextInt(9)) % 10);
            assertFalse(TrDogrulama.tcknGecerliMi(t.substring(0, 10) + son), t);
        }
    }

    @Test
    void vknKontrolHanesiTekDogruDeger() {
        Random r = new Random(7);
        for (int n = 0; n < 500; n++) {
            StringBuilder ilk = new StringBuilder();
            for (int i = 0; i < 9; i++) {
                ilk.append(r.nextInt(10));
            }
            int dogru = 0;
            for (int k = 0; k < 10; k++) {
                if (TrDogrulama.vknGecerliMi(ilk.toString() + k)) {
                    dogru++;
                }
            }
            assertEquals(1, dogru, "her 9 haneye tam bir kontrol hanesi düşmeli: " + ilk);
        }
    }

    @Test
    void bilinenVkn() {
        // Elle hesaplanmış örnek: 123456789 için kontrol hanesi 0'dır.
        // (Worked example: the check digit for 123456789 is 0.)
        assertTrue(TrDogrulama.vknGecerliMi("1234567890"));
        assertFalse(TrDogrulama.vknGecerliMi("1234567891"));
        assertFalse(TrDogrulama.vknGecerliMi("123456789"));
    }

    @Test
    void ibanOrnekleri() {
        assertTrue(TrDogrulama.ibanGecerliMi("TR33 0006 1005 1978 6457 8413 26", true));
        assertTrue(TrDogrulama.ibanGecerliMi("tr330006100519786457841326", true));
        assertFalse(TrDogrulama.ibanGecerliMi("TR330006100519786457841327", true));
        assertFalse(TrDogrulama.ibanGecerliMi("TR3300061005197864578413", true));
        assertTrue(TrDogrulama.ibanGecerliMi("DE89 3704 0044 0532 0130 00", false));
        assertFalse(TrDogrulama.ibanGecerliMi("DE89 3704 0044 0532 0130 00", true));
        assertFalse(TrDogrulama.ibanGecerliMi(null, false));
    }

    @Test
    void uretilenTrIbanlarGecerli() {
        Random r = new Random(3);
        for (int n = 0; n < 200; n++) {
            StringBuilder bban = new StringBuilder();
            for (int i = 0; i < 22; i++) {
                bban.append(r.nextInt(10));
            }
            // TR = 29 27; kontrol haneleri 98 - (BBAN + "292700") mod 97 olur.
            // (TR = 29 27; the check digits are 98 - (BBAN + "292700") mod 97.)
            int kontrol = 98 - new BigInteger(bban + "292700").mod(BigInteger.valueOf(97)).intValue();
            String iban = "TR" + String.format("%02d", kontrol) + bban;
            assertTrue(TrDogrulama.ibanGecerliMi(iban, true), iban);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"0532 123 45 67", "+90 (532) 123-45-67", "5321234567", "00905321234567", "0 532 123 45 67"})
    void cepTelefonuBicimleri(String deger) {
        assertEquals(Optional.of("+905321234567"), TrDogrulama.telefonDuzenle(deger));
        assertTrue(TrDogrulama.cepTelefonuMu(deger));
    }

    @Test
    void sabitHatVe850() {
        assertEquals(Optional.of("+902122345678"), TrDogrulama.telefonDuzenle("(0212) 234 56 78"));
        assertFalse(TrDogrulama.cepTelefonuMu("0212 234 56 78"));
        assertTrue(TrDogrulama.telefonDuzenle("0850 123 45 67").isPresent());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"0632 123 45 67", "532 123 45", "0532 123 45 678", "0532-ABC-45-67", "+1 532 123 4567"})
    void hataliTelefon(String deger) {
        assertTrue(TrDogrulama.telefonDuzenle(deger).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"34 A 1234", "34 A 12345", "06 AB 123", "06AB1234", "35 abc 12", "81 XYZ 999", "01 B 0001"})
    void gecerliPlakalar(String deger) {
        assertTrue(TrDogrulama.plakaGecerliMi(deger));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"00 A 1234", "82 A 1234", "34 A 123", "34 AB 12345", "34 ABC 1234", "34 ABCD 12", "3 A 1234", "34 Ş 1234"})
    void gecersizPlakalar(String deger) {
        assertFalse(TrDogrulama.plakaGecerliMi(deger));
    }

    private static String tcknUret(Random r) {
        int[] d = new int[11];
        d[0] = 1 + r.nextInt(9);
        for (int i = 1; i < 9; i++) {
            d[i] = r.nextInt(10);
        }
        d[9] = Math.floorMod((d[0] + d[2] + d[4] + d[6] + d[8]) * 7 - (d[1] + d[3] + d[5] + d[7]), 10);
        int toplam = 0;
        for (int i = 0; i < 10; i++) {
            toplam += d[i];
        }
        d[10] = toplam % 10;
        StringBuilder sb = new StringBuilder();
        for (int x : d) {
            sb.append(x);
        }
        return sb.toString();
    }
}
