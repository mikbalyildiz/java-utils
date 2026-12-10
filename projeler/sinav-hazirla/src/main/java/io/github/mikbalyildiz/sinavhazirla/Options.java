package io.github.mikbalyildiz.sinavhazirla;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/** Command-line options. Flag names are Turkish to match the audience of the tool. */
final class Options {

    static final String USAGE = """
            Kullanım: sinav-hazirla <sorular.md> [seçenekler]

              --soru-sayisi N     Her kitapçıktaki soru sayısı (varsayılan: tümü)
              --konu KONU         Yalnızca bu konudaki soruları kullan (#konu etiketi)
              --kitapcik N        Kitapçık sayısı, 1-26 (varsayılan: 2)
              --tohum N           Karıştırma tohumu; aynı tohum aynı kitapçıkları üretir
              --cikti KLASOR      Çıktı klasörü (varsayılan: cikti)
              --okul AD           Başlıktaki okul adı
              --ders AD           Başlıktaki ders adı
              --tarih METIN       Başlıktaki tarih (varsayılan: bugün)
              --puanla DOSYA.csv  Öğrenci cevaplarını puanla (aynı tohum ve ayarlarla)
              --yardim            Bu yardımı göster
            """;

    Path bank;
    int questionCount;
    String topic;
    int bookletCount = 2;
    long seed = ThreadLocalRandom.current().nextLong(1, 1_000_000);
    boolean seedGiven;
    Path outputDir = Path.of("cikti");
    String school = "Okul Adı";
    String course = "Programlama";
    String date = LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    Path answersCsv;
    boolean help;

    static Options parse(String[] args) {
        Options o = new Options();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "--soru-sayisi" -> o.questionCount = positiveInt(arg, value(args, ++i, arg));
                case "--konu" -> o.topic = value(args, ++i, arg);
                case "--kitapcik" -> o.bookletCount = positiveInt(arg, value(args, ++i, arg));
                case "--tohum" -> {
                    o.seed = parseLong(arg, value(args, ++i, arg));
                    o.seedGiven = true;
                }
                case "--cikti" -> o.outputDir = Path.of(value(args, ++i, arg));
                case "--okul" -> o.school = value(args, ++i, arg);
                case "--ders" -> o.course = value(args, ++i, arg);
                case "--tarih" -> o.date = value(args, ++i, arg);
                case "--puanla" -> o.answersCsv = Path.of(value(args, ++i, arg));
                case "-h", "--help", "--yardim" -> o.help = true;
                default -> {
                    if (arg.startsWith("--")) {
                        throw new IllegalArgumentException("bilinmeyen seçenek: " + arg);
                    }
                    if (o.bank != null) {
                        throw new IllegalArgumentException("birden fazla soru dosyası verildi: " + arg);
                    }
                    o.bank = Path.of(arg);
                }
            }
        }
        if (!o.help && o.bank == null) {
            throw new IllegalArgumentException("soru dosyası belirtilmedi");
        }
        return o;
    }

    private static String value(String[] args, int index, String flag) {
        if (index >= args.length) {
            throw new IllegalArgumentException(flag + " için değer eksik");
        }
        return args[index];
    }

    private static int positiveInt(String flag, String value) {
        long n = parseLong(flag, value);
        if (n < 1 || n > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(flag + " pozitif bir sayı olmalı: " + value);
        }
        return (int) n;
    }

    private static long parseLong(String flag, String value) {
        try {
            return Long.parseLong(value.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(flag + " bir sayı olmalı: " + value);
        }
    }
}
