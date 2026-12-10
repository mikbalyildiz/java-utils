package io.github.mikbalyildiz.tcmbkur;

import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Command-line entry point. */
public final class Main {

    private static final String USAGE = """
            Kullanım:
              tcmb-kur [seçenekler]                       Kur tablosunu listeler
              tcmb-kur [seçenekler] MİKTAR KAYNAK HEDEF   Tutar çevirir (örn. 100 USD TRY)

            Seçenekler:
              --tarih YYYY-AA-GG   Belirli bir günün bültenini kullanır (varsayılan: bugün)
              --doviz USD,EUR      Tabloyu verilen döviz kodlarıyla sınırlar
              --dosya YOL          Kurları ağ yerine yerel bir XML dosyasından okur
              --json               Çıktıyı JSON olarak verir
              -h, --yardim         Bu yardım metnini gösterir
            """;

    /** Parsed command-line options. */
    record Options(LocalDate date, Set<String> codes, Path file, boolean json, boolean help, List<String> positional) {
    }

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.exit(run(args, out, err));
    }

    /** Runs the tool and returns the process exit code. Separated from {@link #main} for testability. */
    static int run(String[] args, PrintStream out, PrintStream err) {
        Options options;
        try {
            options = parseArgs(args);
        } catch (IllegalArgumentException e) {
            err.println("Hata: " + e.getMessage());
            err.print(USAGE);
            return 2;
        }
        if (options.help()) {
            out.print(USAGE);
            return 0;
        }

        try {
            RateFetcher fetcher = new RateFetcher();
            RateTable table = options.file() != null
                    ? fetcher.load(options.file())
                    : fetcher.fetch(options.date());

            if (options.positional().isEmpty()) {
                List<Currency> selected = select(table, options.codes());
                out.print(options.json()
                        ? OutputFormatter.tableJson(table, selected)
                        : OutputFormatter.table(table, selected));
            } else {
                BigDecimal amount = parseAmount(options.positional().get(0));
                String from = options.positional().get(1).toUpperCase(Locale.ROOT);
                String to = options.positional().get(2).toUpperCase(Locale.ROOT);
                BigDecimal result = new Converter(table).convert(amount, from, to);
                out.print(options.json()
                        ? OutputFormatter.conversionJson(table, amount, from, to, result)
                        : OutputFormatter.conversion(table, amount, from, to, result));
            }
            return 0;
        } catch (IOException | RateParseException | IllegalArgumentException e) {
            err.println("Hata: " + e.getMessage());
            return 1;
        }
    }

    static Options parseArgs(String[] args) {
        LocalDate date = null;
        Set<String> codes = new LinkedHashSet<>();
        Path file = null;
        boolean json = false;
        boolean help = false;
        List<String> positional = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--tarih" -> {
                    String value = requireValue(args, ++i, arg);
                    try {
                        date = LocalDate.parse(value);
                    } catch (DateTimeParseException e) {
                        throw new IllegalArgumentException("Geçersiz tarih (YYYY-AA-GG bekleniyor): " + value);
                    }
                }
                case "--doviz" -> {
                    for (String code : requireValue(args, ++i, arg).split(",")) {
                        if (!code.isBlank()) {
                            codes.add(code.trim().toUpperCase(Locale.ROOT));
                        }
                    }
                }
                case "--dosya" -> file = Path.of(requireValue(args, ++i, arg));
                case "--json" -> json = true;
                case "-h", "--help", "--yardim" -> help = true;
                default -> {
                    // A leading '-' followed by a digit is a negative amount, not an option.
                    if (arg.startsWith("-") && !(arg.length() > 1 && Character.isDigit(arg.charAt(1)))) {
                        throw new IllegalArgumentException("Bilinmeyen seçenek: " + arg);
                    }
                    positional.add(arg);
                }
            }
        }

        if (!positional.isEmpty() && positional.size() != 3) {
            throw new IllegalArgumentException("Çevirme için MİKTAR KAYNAK HEDEF gerekli (örn. 100 USD TRY)");
        }
        if (date != null && date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Gelecek bir tarih için kur yok: " + date);
        }
        return new Options(date, codes, file, json, help, positional);
    }

    /** Accepts both "1234.5" and the Turkish style "1.234,5". */
    static BigDecimal parseAmount(String text) {
        String normalized = text.trim();
        if (normalized.contains(",")) {
            normalized = normalized.replace(".", "").replace(',', '.');
        }
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Geçersiz miktar: " + text);
        }
    }

    private static List<Currency> select(RateTable table, Set<String> codes) {
        if (codes.isEmpty()) {
            return table.currencies();
        }
        List<Currency> selected = new ArrayList<>();
        for (String code : codes) {
            selected.add(table.find(code)
                    .orElseThrow(() -> new IllegalArgumentException("Bültende bulunmayan döviz kodu: " + code)));
        }
        return selected;
    }

    private static String requireValue(String[] args, int index, String option) {
        if (index >= args.length || args[index].startsWith("--")) {
            throw new IllegalArgumentException(option + " seçeneği bir değer bekliyor");
        }
        return args[index];
    }
}
