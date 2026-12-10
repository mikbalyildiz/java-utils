package io.github.mikbalyildiz.jsonarac;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Command-line entry point for {@code json-arac}. */
public final class Main {

    static final int OK = 0;
    static final int FAILURE = 1;
    static final int USAGE = 2;

    private static final String USAGE_TEXT = """
            Kullanım: json-arac <komut> [seçenekler] [dosya]

            Komutlar:
              bicimle [--girinti N]   JSON'u girintili yazdırır (varsayılan girinti: 2)
              sikistir                JSON'u boşluksuz tek satıra indirir
              dogrula                 JSON'u doğrular, hata varsa satır:sütun gösterir
              sorgu <yol>             Yol ifadesiyle değer seçer, ör. '.ogrenciler[0].ad'
              csv                     Nesne dizisini CSV'ye çevirir
              anahtarlar              Kök nesnenin (ya da nesne dizisinin) anahtarlarını listeler

            Dosya verilmezse ya da '-' verilirse standart girdi okunur.
            """;

    private Main() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.exit(run(args, out, err));
    }

    /** Runs a command and returns the process exit code; kept separate from {@link #main} for testing. */
    static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length == 0 || args[0].equals("-h") || args[0].equals("--yardim")) {
            (args.length == 0 ? err : out).print(USAGE_TEXT);
            return args.length == 0 ? USAGE : OK;
        }
        String command = args[0];
        List<String> rest = new ArrayList<>(List.of(args).subList(1, args.length));

        int indent = 2;
        String path = null;
        try {
            if (command.equals("bicimle")) {
                int at = rest.indexOf("--girinti");
                if (at >= 0) {
                    if (at + 1 >= rest.size()) {
                        return usage(err, "--girinti bir sayı bekliyor");
                    }
                    indent = Integer.parseInt(rest.get(at + 1));
                    if (indent < 0 || indent > 16) {
                        return usage(err, "--girinti 0 ile 16 arasında olmalı");
                    }
                    rest.subList(at, at + 2).clear();
                }
            } else if (command.equals("sorgu")) {
                if (rest.isEmpty()) {
                    return usage(err, "sorgu bir yol ifadesi bekliyor");
                }
                path = rest.remove(0);
            }
        } catch (NumberFormatException e) {
            return usage(err, "--girinti bir tam sayı olmalı");
        }
        if (rest.size() > 1) {
            return usage(err, "en fazla bir dosya verilebilir");
        }
        String file = rest.isEmpty() ? "-" : rest.get(0);

        String text;
        try {
            text = file.equals("-")
                    ? new String(System.in.readAllBytes(), StandardCharsets.UTF_8)
                    : Files.readString(Path.of(file), StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            err.println("hata: dosya bulunamadı: " + file);
            return FAILURE;
        } catch (IOException e) {
            err.println("hata: okunamadı: " + file + " (" + e.getMessage() + ")");
            return FAILURE;
        }

        Object root;
        try {
            root = JsonParser.parse(text);
        } catch (JsonParseException e) {
            String name = file.equals("-") ? "<stdin>" : file;
            err.println(name + ":" + e.describe());
            return FAILURE;
        }

        try {
            switch (command) {
                case "bicimle" -> out.println(JsonWriter.pretty(root, indent));
                case "sikistir" -> out.println(JsonWriter.compact(root));
                case "dogrula" -> out.println("geçerli JSON");
                case "sorgu" -> {
                    List<Object> results = JsonQuery.evaluate(root, path);
                    if (results.isEmpty()) {
                        err.println("sonuç bulunamadı: " + path);
                        return FAILURE;
                    }
                    for (Object result : results) {
                        out.println(JsonWriter.pretty(result, indent));
                    }
                }
                case "csv" -> out.print(CsvConverter.toCsv(root));
                case "anahtarlar" -> keys(root).forEach(out::println);
                default -> {
                    return usage(err, "bilinmeyen komut: " + command);
                }
            }
        } catch (JsonQuery.QueryException | IllegalArgumentException e) {
            err.println("hata: " + e.getMessage());
            return FAILURE;
        }
        return OK;
    }

    /** Keys of the root object, or the union of keys across an array of objects. */
    static Set<String> keys(Object root) {
        Set<String> keys = new LinkedHashSet<>();
        if (root instanceof Map<?, ?> map) {
            map.keySet().forEach(k -> keys.add((String) k));
        } else if (root instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    map.keySet().forEach(k -> keys.add((String) k));
                }
            }
        }
        if (keys.isEmpty() && !(root instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("kök değer bir nesne ya da nesne dizisi değil");
        }
        return keys;
    }

    private static int usage(PrintStream err, String message) {
        err.println("hata: " + message);
        err.println();
        err.print(USAGE_TEXT);
        return USAGE;
    }
}
