package io.github.mikbalyildiz.gorevapi;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GorevDeposuTest {

    @TempDir
    Path dizin;

    @Test
    void startsEmptyWhenFileIsMissing() {
        GorevDeposu depo = new GorevDeposu(dizin.resolve("yok.json"));
        assertTrue(depo.tumu().isEmpty());
    }

    @Test
    void assignsIncreasingIds() {
        GorevDeposu depo = new GorevDeposu(dizin.resolve("g.json"));
        Gorev a = depo.ekle("Birinci", "", false);
        Gorev b = depo.ekle("İkinci", "açıklama", true);
        assertEquals(1, a.id());
        assertEquals(2, b.id());
        assertEquals(List.of(a, b), depo.tumu());
    }

    @Test
    void filtersByStatus() {
        GorevDeposu depo = new GorevDeposu(dizin.resolve("g.json"));
        depo.ekle("A", "", false);
        depo.ekle("B", "", true);
        depo.ekle("C", "", false);
        assertEquals(1, depo.durumaGore(true).size());
        assertEquals(2, depo.durumaGore(false).size());
    }

    @Test
    void updatesAndDeletes() {
        GorevDeposu depo = new GorevDeposu(dizin.resolve("g.json"));
        Gorev g = depo.ekle("Eski", "", false);
        Gorev guncel = depo.guncelle(g.id(), "Yeni", "not", true).orElseThrow();
        assertEquals("Yeni", guncel.baslik());
        assertTrue(guncel.tamamlandi());
        assertEquals(g.olusturulma(), guncel.olusturulma());

        assertTrue(depo.guncelle(99, "x", "", false).isEmpty());
        assertTrue(depo.sil(g.id()));
        assertFalse(depo.sil(g.id()));
        assertTrue(depo.bul(g.id()).isEmpty());
    }

    @Test
    void persistsAcrossInstances() throws Exception {
        Path dosya = dizin.resolve("kalici.json");
        GorevDeposu ilk = new GorevDeposu(dosya);
        ilk.ekle("Kalıcı görev", "Türkçe karakterler: ğüşiöç", true);
        ilk.ekle("Silinecek", "", false);
        ilk.sil(2);

        assertTrue(Files.readString(dosya).contains("Kalıcı görev"));

        GorevDeposu ikinci = new GorevDeposu(dosya);
        assertEquals(1, ikinci.tumu().size());
        Gorev g = ikinci.bul(1).orElseThrow();
        assertEquals("Türkçe karakterler: ğüşiöç", g.aciklama());
        assertTrue(g.tamamlandi());

        // Ids must keep increasing after a reload.
        assertEquals(2, ikinci.ekle("Sonraki", "", false).id());
    }
}
