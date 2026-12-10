package io.github.mikbalyildiz.dersprogrami;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/**
 * Command line entry point.
 *
 * <pre>
 * ders-programi &lt;config&gt; [--html out.html] [--tohum N]
 * </pre>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args);
        // Only exit explicitly on failure, so that running inside Maven's JVM
        // via exec:java does not tear the build down on success.
        if (code != 0) {
            System.exit(code);
        }
    }

    static int run(String[] args) {
        Path input = null;
        Path html = null;
        Long seed = null;
        try {
            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--html" -> html = Path.of(value(args, ++i, "--html"));
                    case "--tohum" -> seed = Long.parseLong(value(args, ++i, "--tohum"));
                    case "-h", "--help", "--yardim" -> {
                        usage();
                        return 0;
                    }
                    default -> {
                        if (input != null || args[i].startsWith("--")) {
                            throw new IllegalArgumentException("unexpected argument '" + args[i] + "'");
                        }
                        input = Path.of(args[i]);
                    }
                }
            }
            if (input == null) {
                usage();
                return 2;
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Hata: " + e.getMessage());
            usage();
            return 2;
        }

        if (seed == null) {
            seed = new Random().nextLong();
        }
        try {
            Config config = ConfigParser.parse(input);
            Timetable table = new Solver(config).solve(seed);
            System.out.print(Renderer.toText(table));
            System.out.println("Tohum: " + seed + " (ayni programi almak icin --tohum " + seed + ")");
            if (html != null) {
                Files.writeString(html, Renderer.toHtml(table), StandardCharsets.UTF_8);
                System.out.println("HTML yazildi: " + html);
            }
            return 0;
        } catch (UnsolvableException e) {
            System.err.println("Program olusturulamadi: " + e.getMessage());
            return 1;
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Hata: " + e.getMessage());
            return 2;
        }
    }

    private static String value(String[] args, int i, String flag) {
        if (i >= args.length) {
            throw new IllegalArgumentException(flag + " needs a value");
        }
        return args[i];
    }

    private static void usage() {
        System.err.println("Kullanim: ders-programi <dosya> [--html cikti.html] [--tohum N]");
    }
}
