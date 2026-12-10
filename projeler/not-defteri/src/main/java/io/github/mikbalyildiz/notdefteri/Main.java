package io.github.mikbalyildiz.notdefteri;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Command-line entry point. */
public final class Main {

    static final String USAGE = """
            Kullanım: not-defteri <dosya.csv> [seçenekler]

            Seçenekler:
              --agirlik vize=40,final=60   Not ağırlıkları (varsayılan: vize=40,final=60)
              --gecme 50                   Geçme için gereken en düşük ortalama (varsayılan: 50)
              --final-min 50               Finalden alınması gereken en düşük not (varsayılan: 50)
              --harf AA=90,BA=85,...,FF=0  Harf notu tablosu (alt sınırlar)
              --baslik "Metin"             Rapor başlığı
              --cikti rapor.csv            Sonuçları CSV olarak kaydet
              --html rapor.html            Yazdırılabilir HTML rapor oluştur
              -h, --yardim                 Bu yardımı göster
            """;

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.exit(run(args, out, err));
    }

    /** Runs the tool and returns a process exit code. */
    static int run(String[] args, PrintStream out, PrintStream err) {
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            err.println("Hata: " + e.getMessage());
            err.println();
            err.print(USAGE);
            return 2;
        }
        if (options.help()) {
            out.print(USAGE);
            return 0;
        }

        try {
            CsvReader.Table table = CsvReader.read(options.input());
            for (String column : options.weights().asMap().keySet()) {
                if (!table.scoreColumns().contains(column)) {
                    throw new IllegalArgumentException("Ağırlık verilen sütun dosyada yok: " + column);
                }
            }
            Evaluator evaluator = new Evaluator(options.weights(), options.scale(),
                    options.passThreshold(), options.finalMinimum());
            String title = options.title() != null ? options.title()
                    : "Not Defteri - " + options.input().getFileName();
            Report report = Report.build(title, table, evaluator);

            out.print(ConsoleReport.render(report));
            if (options.csvOutput() != null) {
                CsvReport.write(report, options.csvOutput());
                out.println("\nCSV rapor yazıldı: " + options.csvOutput());
            }
            if (options.htmlOutput() != null) {
                HtmlReport.write(report, options.htmlOutput());
                out.println((options.csvOutput() == null ? "\n" : "") + "HTML rapor yazıldı: " + options.htmlOutput());
            }
            return 0;
        } catch (IOException e) {
            err.println("Hata: dosya okunamadı/yazılamadı: " + e.getMessage());
            return 1;
        } catch (IllegalArgumentException e) {
            err.println("Hata: " + e.getMessage());
            return 1;
        }
    }

    /** Parsed command-line options. */
    record Options(Path input, Weights weights, GradeScale scale, double passThreshold, double finalMinimum,
                   String title, Path csvOutput, Path htmlOutput, boolean help) {

        static Options parse(String[] args) {
            Path input = null;
            Weights weights = Weights.defaults();
            GradeScale scale = GradeScale.defaults();
            double pass = 50;
            double finalMin = 50;
            String title = null;
            Path csv = null;
            Path html = null;

            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                switch (arg) {
                    case "-h", "--help", "--yardim" -> {
                        return new Options(null, weights, scale, pass, finalMin, null, null, null, true);
                    }
                    case "--agirlik" -> weights = Weights.parse(value(args, ++i, arg));
                    case "--harf" -> scale = GradeScale.parse(value(args, ++i, arg));
                    case "--gecme" -> pass = number(value(args, ++i, arg), arg);
                    case "--final-min" -> finalMin = number(value(args, ++i, arg), arg);
                    case "--baslik" -> title = value(args, ++i, arg);
                    case "--cikti" -> csv = Path.of(value(args, ++i, arg));
                    case "--html" -> html = Path.of(value(args, ++i, arg));
                    default -> {
                        if (arg.startsWith("-")) {
                            throw new IllegalArgumentException("Bilinmeyen seçenek: " + arg);
                        }
                        if (input != null) {
                            throw new IllegalArgumentException("Yalnızca bir girdi dosyası verilebilir.");
                        }
                        input = Path.of(arg);
                    }
                }
            }
            if (input == null) {
                throw new IllegalArgumentException("Girdi CSV dosyası belirtilmedi.");
            }
            if (!Files.isRegularFile(input)) {
                throw new IllegalArgumentException("Dosya bulunamadı: " + input);
            }
            return new Options(input, weights, scale, pass, finalMin, title, csv, html, false);
        }

        private static String value(String[] args, int index, String option) {
            if (index >= args.length) {
                throw new IllegalArgumentException(option + " seçeneği bir değer bekliyor.");
            }
            return args[index];
        }

        private static double number(String raw, String option) {
            try {
                return Double.parseDouble(raw.replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(option + " için geçersiz sayı: " + raw, e);
            }
        }
    }
}
