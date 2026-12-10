package io.github.mikbalyildiz.mdsite;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

/** Command-line entry point. */
public final class Main {

    private static final String USAGE = """
            mdsite - Markdown dosyalarından statik site üretir

            Kullanım:
              mdsite build <kaynak> <hedef>        Siteyi derler
              mdsite serve <hedef> [--port 8000]   Derlenmiş siteyi yerelde sunar
              mdsite new <klasor>                  Örnek bir site oluşturur
              mdsite help                          Bu yardımı gösterir
            """;

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out, System.err);
        if (code != 0) {
            System.exit(code);
        }
    }

    /** Runs a command and returns the process exit code; kept separate for testing. */
    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 0 || args[0].equals("help") || args[0].equals("--help") || args[0].equals("-h")) {
            out.print(USAGE);
            return args.length == 0 ? 1 : 0;
        }
        try {
            switch (args[0]) {
                case "build" -> {
                    if (args.length != 3) {
                        return usageError(err, "build için <kaynak> ve <hedef> gerekli.");
                    }
                    long started = System.nanoTime();
                    SiteBuilder.Result r = new SiteBuilder(Path.of(args[1]), Path.of(args[2])).build();
                    out.printf("%d sayfa, %d yazı, %d etiket derlendi; %d dosya kopyalandı (%d ms) -> %s%n",
                            r.pages(), r.posts(), r.tags(), r.copiedFiles(),
                            (System.nanoTime() - started) / 1_000_000, args[2]);
                    return 0;
                }
                case "serve" -> {
                    return serve(args, out, err);
                }
                case "new" -> {
                    if (args.length != 2) {
                        return usageError(err, "new için <klasor> gerekli.");
                    }
                    Scaffold.create(Path.of(args[1]));
                    out.println("Örnek site oluşturuldu: " + args[1]);
                    out.println("Derlemek için: mdsite build " + args[1] + " cikti");
                    return 0;
                }
                default -> {
                    return usageError(err, "Bilinmeyen komut: " + args[0]);
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            err.println("Hata: " + e.getMessage());
            return 1;
        }
    }

    private static int serve(String[] args, PrintStream out, PrintStream err) throws IOException {
        String dir = null;
        int port = 8000;
        for (int i = 1; i < args.length; i++) {
            if (args[i].equals("--port") && i + 1 < args.length) {
                try {
                    port = Integer.parseInt(args[++i]);
                } catch (NumberFormatException e) {
                    return usageError(err, "Geçersiz port: " + args[i]);
                }
            } else if (dir == null) {
                dir = args[i];
            } else {
                return usageError(err, "Fazla argüman: " + args[i]);
            }
        }
        if (dir == null) {
            return usageError(err, "serve için <hedef> gerekli.");
        }
        if (!Path.of(dir).toFile().isDirectory()) {
            err.println("Hata: klasör bulunamadı: " + dir);
            return 1;
        }
        StaticServer server = new StaticServer(Path.of(dir), port);
        server.start();
        out.println("Site yayında: http://localhost:" + server.port() + "/  (durdurmak için Ctrl+C)");
        try {
            new CountDownLatch(1).await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            server.stop();
        }
        return 0;
    }

    private static int usageError(PrintStream err, String message) {
        err.println("Hata: " + message);
        err.print(USAGE);
        return 2;
    }
}
