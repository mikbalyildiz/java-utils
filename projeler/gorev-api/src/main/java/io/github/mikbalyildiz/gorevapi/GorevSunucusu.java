package io.github.mikbalyildiz.gorevapi;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * HTTP layer: routes requests to the repository and renders JSON responses.
 *
 * <pre>
 * GET    /                    single-page HTML UI
 * GET    /api/gorevler        list tasks (optional ?durum=tamam|bekliyor)
 * GET    /api/gorevler/{id}   fetch one task
 * POST   /api/gorevler        create a task
 * PUT    /api/gorevler/{id}   update a task (omitted fields keep their value)
 * DELETE /api/gorevler/{id}   delete a task
 * </pre>
 */
public class GorevSunucusu {

    static final int MAX_BASLIK = 200;
    static final int MAX_ACIKLAMA = 2000;
    private static final int MAX_GOVDE = 64 * 1024;
    private static final String API_YOLU = "/api/gorevler";

    private final GorevDeposu depo;
    private final HttpServer server;
    private final ExecutorService executor;

    public GorevSunucusu(GorevDeposu depo, int port) throws IOException {
        this.depo = depo;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.executor = Executors.newFixedThreadPool(8);
        server.setExecutor(executor);
        server.createContext("/", this::isle);
    }

    public void baslat() {
        server.start();
    }

    public void durdur() {
        server.stop(0);
        executor.shutdownNow();
    }

    /** Returns the bound port, useful when the server was started on port 0. */
    public int port() {
        return server.getAddress().getPort();
    }

    // ------------------------------------------------------------------ routing

    private void isle(HttpExchange ex) throws IOException {
        try {
            corsEkle(ex.getResponseHeaders());
            String yol = ex.getRequestURI().getPath();
            String metot = ex.getRequestMethod().toUpperCase();

            if ("OPTIONS".equals(metot)) {
                bosGonder(ex, 204);
            } else if ("/".equals(yol) || "/index.html".equals(yol)) {
                if ("GET".equals(metot) || "HEAD".equals(metot)) {
                    arayuzGonder(ex);
                } else {
                    metotYok(ex, "GET");
                }
            } else if (API_YOLU.equals(yol) || (API_YOLU + "/").equals(yol)) {
                koleksiyon(ex, metot);
            } else if (yol.startsWith(API_YOLU + "/")) {
                tekil(ex, metot, yol.substring(API_YOLU.length() + 1));
            } else {
                hata(ex, 404, "Kaynak bulunamadı: " + yol, List.of());
            }
        } catch (IstekHatasi e) {
            hata(ex, e.durum, e.getMessage(), e.detaylar);
        } catch (RuntimeException e) {
            hata(ex, 500, "Sunucu hatası", List.of());
        } finally {
            ex.close();
        }
    }

    private void koleksiyon(HttpExchange ex, String metot) throws IOException {
        switch (metot) {
            case "GET": {
                String durum = sorguParametresi(ex.getRequestURI().getRawQuery(), "durum");
                List<Gorev> liste;
                if (durum == null || durum.isEmpty()) {
                    liste = depo.tumu();
                } else if ("tamam".equals(durum)) {
                    liste = depo.durumaGore(true);
                } else if ("bekliyor".equals(durum)) {
                    liste = depo.durumaGore(false);
                } else {
                    throw new IstekHatasi(400, "Geçersiz durum filtresi",
                            List.of("durum yalnızca 'tamam' veya 'bekliyor' olabilir"));
                }
                List<Map<String, Object>> govde = new ArrayList<>();
                for (Gorev g : liste) {
                    govde.add(g.toMap());
                }
                jsonGonder(ex, 200, govde);
                break;
            }
            case "POST": {
                Map<String, Object> govde = govdeOku(ex);
                Girdi girdi = dogrula(govde, null);
                Gorev yeni = depo.ekle(girdi.baslik, girdi.aciklama, girdi.tamamlandi);
                ex.getResponseHeaders().set("Location", API_YOLU + "/" + yeni.id());
                jsonGonder(ex, 201, yeni.toMap());
                break;
            }
            default:
                metotYok(ex, "GET, POST, OPTIONS");
        }
    }

    private void tekil(HttpExchange ex, String metot, String idMetni) throws IOException {
        long id = idCozumle(idMetni);
        switch (metot) {
            case "GET":
                jsonGonder(ex, 200, bulVeyaHata(id).toMap());
                break;
            case "PUT": {
                Gorev mevcut = bulVeyaHata(id);
                Girdi girdi = dogrula(govdeOku(ex), mevcut);
                Gorev guncel = depo.guncelle(id, girdi.baslik, girdi.aciklama, girdi.tamamlandi)
                        .orElseThrow(() -> bulunamadi(id));
                jsonGonder(ex, 200, guncel.toMap());
                break;
            }
            case "DELETE":
                if (!depo.sil(id)) {
                    throw bulunamadi(id);
                }
                bosGonder(ex, 204);
                break;
            default:
                metotYok(ex, "GET, PUT, DELETE, OPTIONS");
        }
    }

    // --------------------------------------------------------------- validation

    private static final class Girdi {
        String baslik;
        String aciklama;
        boolean tamamlandi;
    }

    /**
     * Validates a request body. When {@code mevcut} is non-null (PUT), omitted
     * fields fall back to the existing values; otherwise {@code baslik} is required.
     */
    static Girdi dogrula(Map<String, Object> govde, Gorev mevcut) {
        List<String> hatalar = new ArrayList<>();
        Girdi girdi = new Girdi();

        Object baslik = govde.get("baslik");
        if (baslik == null && mevcut != null && !govde.containsKey("baslik")) {
            girdi.baslik = mevcut.baslik();
        } else if (!(baslik instanceof String)) {
            hatalar.add("baslik zorunludur ve metin olmalıdır");
        } else if (((String) baslik).isBlank()) {
            hatalar.add("baslik boş olamaz");
        } else if (((String) baslik).length() > MAX_BASLIK) {
            hatalar.add("baslik en fazla " + MAX_BASLIK + " karakter olabilir");
        } else {
            girdi.baslik = ((String) baslik).trim();
        }

        Object aciklama = govde.get("aciklama");
        if (!govde.containsKey("aciklama")) {
            girdi.aciklama = mevcut != null ? mevcut.aciklama() : "";
        } else if (aciklama == null) {
            girdi.aciklama = "";
        } else if (!(aciklama instanceof String)) {
            hatalar.add("aciklama metin olmalıdır");
        } else if (((String) aciklama).length() > MAX_ACIKLAMA) {
            hatalar.add("aciklama en fazla " + MAX_ACIKLAMA + " karakter olabilir");
        } else {
            girdi.aciklama = ((String) aciklama).trim();
        }

        Object tamamlandi = govde.get("tamamlandi");
        if (!govde.containsKey("tamamlandi")) {
            girdi.tamamlandi = mevcut != null && mevcut.tamamlandi();
        } else if (!(tamamlandi instanceof Boolean)) {
            hatalar.add("tamamlandi true veya false olmalıdır");
        } else {
            girdi.tamamlandi = (Boolean) tamamlandi;
        }

        if (!hatalar.isEmpty()) {
            throw new IstekHatasi(422, "Doğrulama hatası", hatalar);
        }
        return girdi;
    }

    // ------------------------------------------------------------------ helpers

    private Gorev bulVeyaHata(long id) {
        return depo.bul(id).orElseThrow(() -> bulunamadi(id));
    }

    private static IstekHatasi bulunamadi(long id) {
        return new IstekHatasi(404, "Görev bulunamadı: " + id, List.of());
    }

    private static long idCozumle(String metin) {
        try {
            long id = Long.parseLong(metin);
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // fall through to the error below
        }
        throw new IstekHatasi(400, "Geçersiz id: " + metin, List.of("id pozitif bir tam sayı olmalıdır"));
    }

    private static Map<String, Object> govdeOku(HttpExchange ex) throws IOException {
        byte[] bytes;
        try (InputStream in = ex.getRequestBody()) {
            bytes = in.readNBytes(MAX_GOVDE + 1);
        }
        if (bytes.length > MAX_GOVDE) {
            throw new IstekHatasi(413, "İstek gövdesi çok büyük", List.of());
        }
        String metin = new String(bytes, StandardCharsets.UTF_8);
        if (metin.isBlank()) {
            throw new IstekHatasi(400, "İstek gövdesi boş", List.of("JSON nesnesi bekleniyor"));
        }
        Object deger;
        try {
            deger = Json.parse(metin);
        } catch (Json.ParseException e) {
            throw new IstekHatasi(400, "Geçersiz JSON", List.of(e.getMessage()));
        }
        if (!(deger instanceof Map)) {
            throw new IstekHatasi(400, "Geçersiz JSON", List.of("JSON nesnesi bekleniyor"));
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) deger;
        return map;
    }

    static String sorguParametresi(String hamSorgu, String ad) {
        if (hamSorgu == null) {
            return null;
        }
        for (String parca : hamSorgu.split("&")) {
            int esit = parca.indexOf('=');
            String anahtar = esit < 0 ? parca : parca.substring(0, esit);
            if (ad.equals(java.net.URLDecoder.decode(anahtar, StandardCharsets.UTF_8))) {
                String deger = esit < 0 ? "" : parca.substring(esit + 1);
                return java.net.URLDecoder.decode(deger, StandardCharsets.UTF_8);
            }
        }
        return null;
    }

    private static void corsEkle(Headers h) {
        h.set("Access-Control-Allow-Origin", "*");
        h.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        h.set("Access-Control-Allow-Headers", "Content-Type");
        h.set("Access-Control-Max-Age", "86400");
    }

    private void arayuzGonder(HttpExchange ex) throws IOException {
        byte[] html;
        try (InputStream in = GorevSunucusu.class.getResourceAsStream("/static/index.html")) {
            if (in == null) {
                throw new IstekHatasi(404, "Arayüz bulunamadı", List.of());
            }
            html = in.readAllBytes();
        }
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        if ("HEAD".equals(ex.getRequestMethod().toUpperCase())) {
            ex.sendResponseHeaders(200, -1);
            return;
        }
        ex.sendResponseHeaders(200, html.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(html);
        }
    }

    private static void metotYok(HttpExchange ex, String izinli) throws IOException {
        ex.getResponseHeaders().set("Allow", izinli);
        hata(ex, 405, "Desteklenmeyen metot: " + ex.getRequestMethod(), List.of());
    }

    private static void hata(HttpExchange ex, int durum, String mesaj, List<String> detaylar) throws IOException {
        Map<String, Object> govde = new LinkedHashMap<>();
        govde.put("hata", mesaj);
        govde.put("durum", durum);
        if (!detaylar.isEmpty()) {
            govde.put("detaylar", detaylar);
        }
        jsonGonder(ex, durum, govde);
    }

    private static void jsonGonder(HttpExchange ex, int durum, Object govde) throws IOException {
        byte[] bytes = Json.write(govde).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(durum, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static void bosGonder(HttpExchange ex, int durum) throws IOException {
        ex.sendResponseHeaders(durum, -1);
    }

    /** A client error that maps directly to an HTTP status code. */
    static final class IstekHatasi extends RuntimeException {
        final int durum;
        final List<String> detaylar;

        IstekHatasi(int durum, String mesaj, List<String> detaylar) {
            super(mesaj);
            this.durum = durum;
            this.detaylar = detaylar;
        }
    }
}
