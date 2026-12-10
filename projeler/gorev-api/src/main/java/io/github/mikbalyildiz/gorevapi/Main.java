package io.github.mikbalyildiz.gorevapi;

import java.io.IOException;
import java.nio.file.Path;

/** Application entry point. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) throws IOException {
        int port = portOku(System.getenv("PORT"));
        String dosyaYolu = System.getenv().getOrDefault("GOREV_DOSYASI", "gorevler.json");

        GorevDeposu depo = new GorevDeposu(Path.of(dosyaYolu));
        GorevSunucusu sunucu = new GorevSunucusu(depo, port);
        sunucu.baslat();
        Runtime.getRuntime().addShutdownHook(new Thread(sunucu::durdur));

        System.out.printf("gorev-api listening on http://localhost:%d (data: %s)%n",
                sunucu.port(), Path.of(dosyaYolu).toAbsolutePath());
    }

    static int portOku(String deger) {
        if (deger == null || deger.isBlank()) {
            return 8080;
        }
        try {
            int port = Integer.parseInt(deger.trim());
            if (port < 0 || port > 65535) {
                throw new NumberFormatException();
            }
            return port;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid PORT value: " + deger);
        }
    }
}
