package io.github.mikbalyildiz.gorevapi;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Integration test: starts the real server on a random port and talks HTTP to it. */
class GorevSunucusuTest {

    @TempDir
    Path dizin;

    private GorevSunucusu sunucu;
    private HttpClient istemci;
    private String taban;

    @BeforeEach
    void baslat() throws Exception {
        sunucu = new GorevSunucusu(new GorevDeposu(dizin.resolve("gorevler.json")), 0);
        sunucu.baslat();
        istemci = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
        taban = "http://127.0.0.1:" + sunucu.port();
    }

    @AfterEach
    void durdur() {
        sunucu.durdur();
    }

    private HttpResponse<String> gonder(String metot, String yol, String govde) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(taban + yol))
                .header("Content-Type", "application/json");
        b.method(metot, govde == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(govde));
        return istemci.send(b.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static Map<?, ?> nesne(HttpResponse<String> yanit) {
        return (Map<?, ?>) Json.parse(yanit.body());
    }

    @Test
    void fullCrudLifecycle() throws Exception {
        HttpResponse<String> bos = gonder("GET", "/api/gorevler", null);
        assertEquals(200, bos.statusCode());
        assertEquals("[]", bos.body());
        assertEquals("*", bos.headers().firstValue("Access-Control-Allow-Origin").orElse(""));

        HttpResponse<String> olustur = gonder("POST", "/api/gorevler",
                "{\"baslik\":\"Ekmek al\",\"aciklama\":\"Tam buğday\"}");
        assertEquals(201, olustur.statusCode());
        assertEquals("/api/gorevler/1", olustur.headers().firstValue("Location").orElse(""));
        Map<?, ?> gorev = nesne(olustur);
        assertEquals(1L, gorev.get("id"));
        assertEquals("Ekmek al", gorev.get("baslik"));
        assertEquals(false, gorev.get("tamamlandi"));

        HttpResponse<String> getir = gonder("GET", "/api/gorevler/1", null);
        assertEquals(200, getir.statusCode());
        assertEquals("Tam buğday", nesne(getir).get("aciklama"));

        HttpResponse<String> guncelle = gonder("PUT", "/api/gorevler/1", "{\"tamamlandi\":true}");
        assertEquals(200, guncelle.statusCode());
        assertEquals(true, nesne(guncelle).get("tamamlandi"));
        assertEquals("Ekmek al", nesne(guncelle).get("baslik"));

        HttpResponse<String> sil = gonder("DELETE", "/api/gorevler/1", null);
        assertEquals(204, sil.statusCode());
        assertEquals(404, gonder("GET", "/api/gorevler/1", null).statusCode());
        assertEquals(404, gonder("DELETE", "/api/gorevler/1", null).statusCode());
    }

    @Test
    void filtersByDurum() throws Exception {
        gonder("POST", "/api/gorevler", "{\"baslik\":\"A\"}");
        gonder("POST", "/api/gorevler", "{\"baslik\":\"B\",\"tamamlandi\":true}");

        List<?> tamam = (List<?>) Json.parse(gonder("GET", "/api/gorevler?durum=tamam", null).body());
        List<?> bekliyor = (List<?>) Json.parse(gonder("GET", "/api/gorevler?durum=bekliyor", null).body());
        assertEquals(1, tamam.size());
        assertEquals("B", ((Map<?, ?>) tamam.get(0)).get("baslik"));
        assertEquals(1, bekliyor.size());
        assertEquals(2, ((List<?>) Json.parse(gonder("GET", "/api/gorevler", null).body())).size());

        assertEquals(400, gonder("GET", "/api/gorevler?durum=hepsi", null).statusCode());
    }

    @Test
    void reportsValidationErrorsAsJson() throws Exception {
        HttpResponse<String> yanit = gonder("POST", "/api/gorevler", "{\"baslik\":\"  \",\"tamamlandi\":\"evet\"}");
        assertEquals(422, yanit.statusCode());
        assertTrue(yanit.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
        Map<?, ?> govde = nesne(yanit);
        assertEquals("Doğrulama hatası", govde.get("hata"));
        assertEquals(2, ((List<?>) govde.get("detaylar")).size());

        assertEquals(422, gonder("POST", "/api/gorevler", "{}").statusCode());
        assertEquals(400, gonder("POST", "/api/gorevler", "{bozuk").statusCode());
        assertEquals(400, gonder("POST", "/api/gorevler", "[1,2]").statusCode());
        assertEquals(400, gonder("POST", "/api/gorevler", "").statusCode());
    }

    @Test
    void handlesBadRoutesAndMethods() throws Exception {
        assertEquals(400, gonder("GET", "/api/gorevler/abc", null).statusCode());
        assertEquals(404, gonder("PUT", "/api/gorevler/42", "{\"baslik\":\"x\"}").statusCode());
        assertEquals(404, gonder("GET", "/yok", null).statusCode());

        HttpResponse<String> metot = gonder("PATCH", "/api/gorevler/1", "{}");
        assertEquals(405, metot.statusCode());
        assertTrue(metot.headers().firstValue("Allow").isPresent());

        HttpResponse<String> onUcus = gonder("OPTIONS", "/api/gorevler", null);
        assertEquals(204, onUcus.statusCode());
        assertTrue(onUcus.headers().firstValue("Access-Control-Allow-Methods").orElse("").contains("DELETE"));
    }

    @Test
    void servesHtmlUi() throws Exception {
        HttpResponse<String> yanit = gonder("GET", "/", null);
        assertEquals(200, yanit.statusCode());
        assertTrue(yanit.headers().firstValue("Content-Type").orElse("").startsWith("text/html"));
        assertTrue(yanit.body().contains("fetch("));
    }
}
