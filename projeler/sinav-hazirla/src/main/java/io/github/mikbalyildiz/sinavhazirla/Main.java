package io.github.mikbalyildiz.sinavhazirla;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/** Command-line entry point. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        try {
            System.exit(run(args));
        } catch (IllegalArgumentException | QuestionFormatException e) {
            System.err.println("Hata: " + e.getMessage());
            System.err.println();
            System.err.print(Options.USAGE);
            System.exit(2);
        } catch (IOException e) {
            System.err.println("Dosya hatası: " + e.getMessage());
            System.exit(1);
        }
    }

    static int run(String[] args) throws IOException {
        Options options = Options.parse(args);
        if (options.help) {
            System.out.print(Options.USAGE);
            return 0;
        }

        List<Question> bank = new QuestionParser().parse(options.bank);
        List<Booklet> booklets = new ExamBuilder(options.seed)
                .build(bank, options.topic, options.questionCount, options.bookletCount);

        if (options.answersCsv != null) {
            if (!options.seedGiven) {
                throw new IllegalArgumentException(
                        "puanlama için kitapçıkları üreten --tohum değeri gerekli");
            }
            return grade(options, booklets);
        }
        return generate(options, booklets);
    }

    private static int generate(Options options, List<Booklet> booklets) throws IOException {
        Path out = options.outputDir;
        Files.createDirectories(out);
        HtmlRenderer renderer = new HtmlRenderer(new ExamInfo(options.school, options.course, options.date));

        for (Booklet booklet : booklets) {
            Path file = out.resolve("kitapcik-" + booklet.letter() + ".html");
            Files.writeString(file, renderer.renderBooklet(booklet), StandardCharsets.UTF_8);
            System.out.println("Yazıldı: " + file);
        }
        Path keyHtml = out.resolve("cevap-anahtari.html");
        Files.writeString(keyHtml, renderer.renderAnswerKey(booklets, options.seed), StandardCharsets.UTF_8);
        System.out.println("Yazıldı: " + keyHtml);

        Path keyCsv = out.resolve("cevap-anahtari.csv");
        Files.writeString(keyCsv, answerKeyCsv(booklets), StandardCharsets.UTF_8);
        System.out.println("Yazıldı: " + keyCsv);

        System.out.println();
        System.out.printf("%d kitapçık, kitapçık başına %d soru. Tohum: %d%n",
                booklets.size(), booklets.get(0).questions().size(), options.seed);
        System.out.println("Puanlarken aynı tohumu ve ayarları kullanın: --tohum " + options.seed);
        return 0;
    }

    private static int grade(Options options, List<Booklet> booklets) throws IOException {
        List<Grader.Result> results = new Grader(booklets).grade(options.answersCsv);

        StringBuilder csv = new StringBuilder("ogrenci,kitapcik,dogru,yanlis,bos,puan,toplam\n");
        System.out.printf("%-24s %-3s %5s %6s %4s %8s%n", "Öğrenci", "K.", "Doğru", "Yanlış", "Boş", "Puan");
        for (Grader.Result r : results) {
            System.out.printf(Locale.ROOT, "%-24s %-3s %5d %6d %4d %8.2f%n",
                    r.student(), r.booklet(), r.correct(), r.wrong(), r.blank(), r.score());
            csv.append(csvCell(r.student())).append(',').append(r.booklet()).append(',')
               .append(r.correct()).append(',').append(r.wrong()).append(',').append(r.blank()).append(',')
               .append(HtmlRenderer.formatPoints(r.score()).replace(',', '.')).append(',')
               .append(HtmlRenderer.formatPoints(r.maxScore()).replace(',', '.')).append('\n');
        }
        if (!results.isEmpty()) {
            double average = results.stream().mapToDouble(Grader.Result::score).average().orElse(0);
            System.out.printf(Locale.ROOT, "%nOrtalama: %.2f / %s (%d öğrenci)%n",
                    average, HtmlRenderer.formatPoints(results.get(0).maxScore()), results.size());
        }

        Files.createDirectories(options.outputDir);
        Path file = options.outputDir.resolve("sonuclar.csv");
        Files.writeString(file, csv, StandardCharsets.UTF_8);
        System.out.println("Yazıldı: " + file);
        return 0;
    }

    static String answerKeyCsv(List<Booklet> booklets) {
        StringBuilder csv = new StringBuilder("kitapcik,soru,cevap,puan,banka_no,konu\n");
        for (Booklet booklet : booklets) {
            List<Booklet.Item> items = booklet.questions();
            for (int i = 0; i < items.size(); i++) {
                Booklet.Item item = items.get(i);
                String topic = item.source().topic();
                csv.append(booklet.letter()).append(',').append(i + 1).append(',')
                   .append(item.correctLetter()).append(',')
                   .append(HtmlRenderer.formatPoints(item.source().points()).replace(',', '.')).append(',')
                   .append(item.source().number()).append(',')
                   .append(topic == null ? "" : topic).append('\n');
            }
        }
        return csv.toString();
    }

    private static String csvCell(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return '"' + value.replace("\"", "\"\"") + '"';
        }
        return value;
    }
}
