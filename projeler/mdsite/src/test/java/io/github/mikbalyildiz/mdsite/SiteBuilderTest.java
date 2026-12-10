package io.github.mikbalyildiz.mdsite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SiteBuilderTest {

    @TempDir
    Path tmp;

    private Path writeSource() throws IOException {
        Path src = tmp.resolve("kaynak");
        Files.createDirectories(src.resolve("notlar"));
        Files.writeString(src.resolve(SiteBuilder.CONFIG_FILE), "title=Deneme <Site>\n");
        Files.writeString(src.resolve("eski.md"), "---\ntitle: Eski Yazı\ndate: 2025-01-01\ntags: [Günlük]\n---\nEski.");
        Files.writeString(src.resolve("yeni.md"), "---\ntitle: Yeni Yazı\ndate: 2026-06-01\ntags: [Günlük, java]\n---\nYeni.");
        Files.writeString(src.resolve("hakkinda.md"), "# Hakkında\n\nBiz kimiz?");
        Files.writeString(src.resolve("notlar/ic.md"), "---\ndate: 2026-01-01\n---\n[geri](../hakkinda.md)");
        Files.write(src.resolve("resim.png"), new byte[] {1, 2, 3});
        return src;
    }

    @Test
    void buildsPagesIndexTagsAndAssets() throws IOException {
        Path out = tmp.resolve("cikti");
        SiteBuilder.Result result = new SiteBuilder(writeSource(), out).build();

        assertEquals(new SiteBuilder.Result(4, 3, 2, 1), result);
        for (String file : new String[] {"index.html", "style.css", "eski.html", "yeni.html", "hakkinda.html",
                "notlar/ic.html", "tags/index.html", "tags/gunluk.html", "tags/java.html", "resim.png"}) {
            assertTrue(Files.exists(out.resolve(file)), file);
        }

        String index = Files.readString(out.resolve("index.html"));
        assertTrue(index.contains("<title>Deneme &lt;Site&gt;</title>"));
        assertTrue(index.indexOf("Yeni Yazı") < index.indexOf("Ic") && index.indexOf("Ic") < index.indexOf("Eski Yazı"),
                "posts must be sorted newest first");
        assertTrue(index.contains("<a href=\"hakkinda.html\">Hakkında</a>"), "static pages belong in the menu");

        String nested = Files.readString(out.resolve("notlar/ic.html"));
        assertTrue(nested.contains("href=\"../style.css\""));
        assertTrue(nested.contains("<a href=\"../hakkinda.html\">geri</a>"));

        String tag = Files.readString(out.resolve("tags/gunluk.html"));
        assertTrue(tag.contains("Etiket: Günlük") && tag.contains("../yeni.html") && tag.contains("../eski.html"));

        String post = Files.readString(out.resolve("yeni.html"));
        assertTrue(post.contains("<time datetime=\"2026-06-01\">1 Haziran 2026</time>"), post);
        assertTrue(post.contains("href=\"tags/java.html\""));

        String about = Files.readString(out.resolve("hakkinda.html"));
        assertEquals(1, about.split("<h1", -1).length - 1, "the body heading must not be duplicated");
    }

    @Test
    void refusesTargetInsideSource() throws IOException {
        Path src = writeSource();
        assertThrows(IOException.class, () -> new SiteBuilder(src, src.resolve("cikti")).build());
    }

    @Test
    void scaffoldedSiteBuildsThroughTheCommandLine() throws IOException {
        Path site = tmp.resolve("yeni-site");
        ByteArrayOutputStream stdout = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(stdout, true, StandardCharsets.UTF_8);
        assertEquals(0, Main.run(new String[] {"new", site.toString()}, out, out));
        assertEquals(0, Main.run(new String[] {"build", site.toString(), tmp.resolve("web").toString()}, out, out));
        assertTrue(Files.readString(tmp.resolve("web/index.html")).contains("Markdown Rehberi"));
        assertTrue(Files.exists(tmp.resolve("web/kapak.svg")));
        assertEquals(1, Main.run(new String[] {"new", site.toString()}, out, out), "non-empty folder is refused");
        assertEquals(2, Main.run(new String[] {"yok"}, out, out));
    }

    @Test
    void serverDeliversFilesAndBlocksTraversal() throws Exception {
        Path out = tmp.resolve("cikti");
        new SiteBuilder(writeSource(), out).build();
        StaticServer server = new StaticServer(out, 0);
        server.start();
        try {
            HttpClient client = HttpClient.newBuilder().proxy(HttpClient.Builder.NO_PROXY).build();
            String base = "http://127.0.0.1:" + server.port();
            HttpResponse<String> home = client.send(HttpRequest.newBuilder(URI.create(base + "/")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(200, home.statusCode());
            assertTrue(home.headers().firstValue("Content-Type").orElse("").startsWith("text/html"));
            HttpResponse<String> missing = client.send(HttpRequest.newBuilder(URI.create(base + "/yok.html")).build(),
                    HttpResponse.BodyHandlers.ofString());
            assertEquals(404, missing.statusCode());
            assertEquals(null, server.resolve("/../kaynak/eski.md"));
            assertEquals(null, server.resolve("/%2e%2e/kaynak/eski.md"));
        } finally {
            server.stop();
        }
    }
}
