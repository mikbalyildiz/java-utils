package io.github.mikbalyildiz.notdefteri;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvReaderTest {

    @Test
    void parsesSemicolonSeparatedFileWithDecimalComma() {
        CsvReader.Table table = CsvReader.parse("no;ad;soyad;vize;final\n1;Ayşe;Yılmaz;70,5;80\n");
        assertEquals(List.of("vize", "final"), table.scoreColumns());
        Student s = table.students().get(0);
        assertEquals("Ayşe Yılmaz", s.fullName());
        assertEquals(70.5, s.score("vize"));
        assertEquals(80.0, s.score("final"));
    }

    @Test
    void parsesCommaSeparatedFileWithQuotesAndOptionalColumns() {
        String csv = "No,Ad,Soyad,Vize,Final,Ödev,Proje\r\n7,\"Ali, Can\",Kaya,50,60,,90\r\n";
        CsvReader.Table table = CsvReader.parse(csv);
        assertEquals(List.of("vize", "final", "odev", "proje"), table.scoreColumns());
        Student s = table.students().get(0);
        assertEquals("Ali, Can", s.firstName());
        assertNull(s.score("odev"));
        assertEquals(90.0, s.score("proje"));
    }

    @Test
    void detectsSeparator() {
        assertEquals(';', CsvReader.detectSeparator("no;ad;soyad;vize;final"));
        assertEquals(',', CsvReader.detectSeparator("no,ad,soyad,vize,final"));
    }

    @Test
    void decodesUtf8WithBomAndWindows1254() {
        String text = "no;ad;soyad\n1;Şule;Çağlar\n";
        byte[] utf8 = ("﻿" + text).getBytes(StandardCharsets.UTF_8);
        byte[] legacy = text.getBytes(CsvReader.WINDOWS_1254);
        assertEquals(text, CsvReader.decode(utf8));
        assertEquals(text, CsvReader.decode(legacy));
    }

    @Test
    void rejectsMissingRequiredColumnAndInvalidScores() {
        assertThrows(IllegalArgumentException.class, () -> CsvReader.parse("no;ad;vize\n1;A;50\n"));
        assertThrows(IllegalArgumentException.class, () -> CsvReader.parse("no;ad;soyad;vize\n1;A;B;abc\n"));
        assertThrows(IllegalArgumentException.class, () -> CsvReader.parse("no;ad;soyad;vize\n1;A;B;120\n"));
    }
}
