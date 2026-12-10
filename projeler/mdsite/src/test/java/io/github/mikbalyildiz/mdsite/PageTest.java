package io.github.mikbalyildiz.mdsite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PageTest {

    @Test
    void readsFrontMatter() {
        Page page = Page.parse("yazi.html", "---\ntitle: \"Merhaba: Dünya\"\ndate: 2026-03-14\ntags: [java, web, java]\n---\n\nGövde\n");
        assertEquals("Merhaba: Dünya", page.title());
        assertEquals(LocalDate.of(2026, 3, 14), page.date());
        assertEquals(List.of("java", "web"), page.tags());
        assertEquals("\nGövde\n", page.body());
        assertTrue(page.isPost());
    }

    @Test
    void tagsMayBeAPlainCommaList() {
        assertEquals(List.of("bir", "iki"), Page.parse("a.html", "---\ntags: bir, iki\n---\n").tags());
    }

    @Test
    void titleFallsBackToHeadingThenFileName() {
        assertEquals("Başlık", Page.parse("a.html", "# Başlık\n\nmetin").title());
        Page plain = Page.parse("notlar/kisa-not.html", "sadece metin");
        assertEquals("Kisa not", plain.title());
        assertNull(plain.date());
        assertFalse(plain.isPost());
        assertEquals("sadece metin", plain.body());
    }

    @Test
    void invalidDateIsReported() {
        assertThrows(IllegalArgumentException.class, () -> Page.parse("a.html", "---\ndate: 14.03.2026\n---\n"));
    }
}
