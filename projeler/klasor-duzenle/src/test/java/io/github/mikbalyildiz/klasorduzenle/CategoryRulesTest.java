package io.github.mikbalyildiz.klasorduzenle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CategoryRulesTest {

    @Test
    void mapsKnownExtensionsCaseInsensitively() {
        CategoryRules rules = CategoryRules.defaults();
        assertEquals("Resimler", rules.categoryOf("tatil.JPG"));
        assertEquals("Belgeler", rules.categoryOf("fatura.pdf"));
        assertEquals("Videolar", rules.categoryOf("klip.mp4"));
        assertEquals("Muzik", rules.categoryOf("sarki.mp3"));
        assertEquals("Arsivler", rules.categoryOf("yedek.tar.gz"));
        assertEquals("Kodlar", rules.categoryOf("Main.java"));
    }

    @Test
    void unknownOrMissingExtensionFallsBackToOther() {
        CategoryRules rules = CategoryRules.defaults();
        assertEquals("Diger", rules.categoryOf("README"));
        assertEquals("Diger", rules.categoryOf("veri.xyz"));
        assertEquals("Diger", rules.categoryOf(".bashrc"));
    }

    @Test
    void propertiesFileOverridesDefaults(@TempDir Path dir) throws Exception {
        Path props = dir.resolve("kurallar.properties");
        Files.writeString(props, "Tasarim=psd, .fig\nBelgeler=json\n");
        CategoryRules rules = CategoryRules.withOverrides(props);
        assertEquals("Tasarim", rules.categoryOf("logo.psd"));
        assertEquals("Tasarim", rules.categoryOf("ekran.fig"));
        assertEquals("Belgeler", rules.categoryOf("ayar.json"));
        assertEquals("Resimler", rules.categoryOf("foto.png"));
    }
}
