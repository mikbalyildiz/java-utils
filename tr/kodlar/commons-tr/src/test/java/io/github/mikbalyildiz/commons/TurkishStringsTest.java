package io.github.mikbalyildiz.commons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TurkishStringsTest {

    @Test
    void upperAndLowerFollowTurkishRules() {
        assertEquals("İSTANBUL", TurkishStrings.toUpperTr("istanbul"));
        assertEquals("ışık", TurkishStrings.toLowerTr("IŞIK"));
    }

    @ParameterizedTest
    @CsvSource({"iZMİR, İzmir", "ırmak, Irmak", "a, A", "'', ''"})
    void capitalizeTr(String input, String expected) {
        assertEquals(expected, TurkishStrings.capitalizeTr(input));
    }

    @Test
    void toTitleCaseTr() {
        assertEquals("Işık Ilık İnce", TurkishStrings.toTitleCaseTr("ışık ILIK ince"));
        assertEquals("Bilgisayar  Mühendisliği", TurkishStrings.toTitleCaseTr("BİLGİSAYAR  mühendisliği"));
    }

    @Test
    void asciiFold() {
        assertEquals("Cagri Sisli Oguz Uzum Irmak Istanbul",
            TurkishStrings.asciiFold("Çağrı Şişli Oğuz Üzüm Irmak İstanbul"));
    }

    @ParameterizedTest
    @CsvSource({
        "'Bilgisayar Mühendisliği 101!', bilgisayar-muhendisligi-101",
        "'  --Çok   güzel--  ', cok-guzel",
        "'Java & Spring', java-spring",
    })
    void slugify(String input, String expected) {
        assertEquals(expected, TurkishStrings.slugify(input));
    }

    @Test
    void sortTrUsesTurkishAlphabet() {
        List<String> sorted = TurkishStrings.sortTr(List.of("şeker", "su", "çay", "ceviz", "ılık", "iyi", "üzüm", "uzun"));
        assertEquals(List.of("ceviz", "çay", "ılık", "iyi", "su", "şeker", "uzun", "üzüm"), sorted);
        assertTrue(TurkishStrings.compareTr("çay", "dere") < 0);
    }

    @Test
    void containsIgnoreCaseTr() {
        assertTrue(TurkishStrings.containsIgnoreCaseTr("İSTANBUL", "istan"));
        assertTrue(TurkishStrings.containsIgnoreCaseTr("Işık", "IŞ"));
        assertFalse(TurkishStrings.containsIgnoreCaseTr(null, "a"));
    }

    @Test
    void normalizeWhitespace() {
        assertEquals("a b c", TurkishStrings.normalizeWhitespace("  a \t b\n\n c  "));
    }

    @Test
    void truncate() {
        assertEquals("Merhaba…", TurkishStrings.truncate("Merhaba dünya", 8));
        assertEquals("kısa", TurkishStrings.truncate("kısa", 10));
        assertEquals("", TurkishStrings.truncate("abc", 0));
    }

    @Test
    void isBlank() {
        assertTrue(TurkishStrings.isBlank(null));
        assertTrue(TurkishStrings.isBlank(" \t"));
        assertFalse(TurkishStrings.isBlank(" a"));
    }
}
