package io.github.mikbalyildiz.tcmbkur;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Loads bulletins from the TCMB website or from a local file. */
public final class RateFetcher {

    static final String BASE_URL = "https://www.tcmb.gov.tr/kurlar/";

    private static final DateTimeFormatter MONTH_DIR = DateTimeFormatter.ofPattern("yyyyMM");
    private static final DateTimeFormatter DAY_FILE = DateTimeFormatter.ofPattern("ddMMyyyy");

    private final TcmbXmlParser parser = new TcmbXmlParser();
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /**
     * Builds the bulletin URL: {@code today.xml} when {@code date} is null,
     * otherwise the archive path {@code YYYYMM/DDMMYYYY.xml}.
     */
    public static URI urlFor(LocalDate date) {
        if (date == null) {
            return URI.create(BASE_URL + "today.xml");
        }
        return URI.create(BASE_URL + MONTH_DIR.format(date) + "/" + DAY_FILE.format(date) + ".xml");
    }

    public RateTable fetch(LocalDate date) throws IOException, RateParseException {
        URI uri = urlFor(date);
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(20))
                .header("Accept", "application/xml")
                .header("User-Agent", "tcmb-kur")
                .GET()
                .build();
        HttpResponse<InputStream> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Request interrupted", e);
        }
        try (InputStream body = response.body()) {
            int status = response.statusCode();
            if (status == 404) {
                throw new IOException("Bülten bulunamadı (" + uri + "). "
                        + "Hafta sonu ve resmi tatillerde kur yayımlanmaz.");
            }
            if (status != 200) {
                throw new IOException("HTTP " + status + " from " + uri);
            }
            return parser.parse(body);
        }
    }

    public RateTable load(Path file) throws IOException, RateParseException {
        try (InputStream in = Files.newInputStream(file)) {
            return parser.parse(in);
        }
    }
}
