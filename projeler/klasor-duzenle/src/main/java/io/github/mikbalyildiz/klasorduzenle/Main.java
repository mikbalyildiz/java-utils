package io.github.mikbalyildiz.klasorduzenle;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Command line entry point. */
public final class Main {

    private static final String USAGE = """
            Kullanim: klasor-duzenle <klasor> [secenekler]

            Secenekler:
              --uygula            Degisiklikleri gercekten uygula (varsayilan: sadece onizleme)
              --tarihe-gore       Kategoriye gore degil, tarihe gore (YYYY/AA) duzenle
              --kopyalar          Ayni icerikli dosyalari (SHA-256) raporla
              --kopyalari-tasi    Fazla kopyalari Kopyalar/ klasorune tasi
              --kurallar <dosya>  Kategori kurallarini properties dosyasindan oku
              --geri-al           geri-al.log kaydina gore son islemleri geri al
              -h, --help          Bu yardimi goster
            """;

    private Main() {
    }

    public static void main(String[] args) {
        int code = run(args, System.out, System.err);
        if (code != 0) {
            System.exit(code);
        }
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
        if (!Files.isDirectory(options.folder())) {
            err.println("Hata: klasor bulunamadi: " + options.folder());
            return 1;
        }
        try {
            return execute(options, out);
        } catch (IOException e) {
            err.println("Hata: " + e.getMessage());
            return 1;
        }
    }

    private static int execute(Options options, PrintStream out) throws IOException {
        CategoryRules rules = options.rulesFile() == null
                ? CategoryRules.defaults()
                : CategoryRules.withOverrides(options.rulesFile());
        Organizer organizer = new Organizer(options.folder(), rules);
        Path root = organizer.root();
        UndoLog log = new UndoLog(root);

        if (options.undo()) {
            UndoLog.UndoResult result = log.revert();
            out.println(result.restored() + " dosya eski yerine tasindi.");
            result.skipped().forEach(s -> out.println("  atlandi: " + s));
            return 0;
        }

        List<Path> files = organizer.listFiles();
        List<Move> moves;
        if (options.duplicates()) {
            List<List<Path>> groups = DuplicateFinder.find(files);
            printDuplicates(groups, root, out);
            if (!options.moveDuplicates()) {
                return 0;
            }
            moves = organizer.planDuplicateMoves(groups);
        } else if (options.byDate()) {
            moves = organizer.planByDate(files);
        } else {
            moves = organizer.planByCategory(files);
        }

        if (moves.isEmpty()) {
            out.println("Tasinacak dosya yok.");
            return 0;
        }
        for (Move move : moves) {
            out.println("  " + root.relativize(move.source()) + "  ->  " + root.relativize(move.target()));
        }
        if (!options.apply()) {
            out.println();
            out.println("Onizleme: " + moves.size() + " dosya tasinacak. Uygulamak icin --uygula ekleyin.");
            return 0;
        }
        int done = organizer.execute(moves, log);
        out.println();
        out.println(done + " dosya tasindi. Geri almak icin: --geri-al (" + UndoLog.FILE_NAME + ")");
        return 0;
    }

    private static void printDuplicates(List<List<Path>> groups, Path root, PrintStream out) {
        if (groups.isEmpty()) {
            out.println("Kopya dosya bulunamadi.");
            return;
        }
        out.println(groups.size() + " kopya grubu bulundu:");
        for (List<Path> group : groups) {
            out.println("  [korunur] " + root.relativize(group.get(0)));
            for (Path extra : group.subList(1, group.size())) {
                out.println("  [kopya]   " + root.relativize(extra));
            }
        }
        out.println();
    }

    /** Parsed command line options. */
    record Options(Path folder, boolean apply, boolean byDate, boolean duplicates,
                   boolean moveDuplicates, boolean undo, Path rulesFile, boolean help) {

        static Options parse(String[] args) {
            Path folder = null;
            Path rulesFile = null;
            boolean apply = false;
            boolean byDate = false;
            boolean duplicates = false;
            boolean moveDuplicates = false;
            boolean undo = false;
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                switch (arg) {
                    case "--uygula" -> apply = true;
                    case "--tarihe-gore" -> byDate = true;
                    case "--kopyalar" -> duplicates = true;
                    case "--kopyalari-tasi" -> {
                        duplicates = true;
                        moveDuplicates = true;
                    }
                    case "--geri-al" -> undo = true;
                    case "--kurallar" -> {
                        if (i + 1 >= args.length) {
                            throw new IllegalArgumentException("--kurallar bir dosya yolu bekler");
                        }
                        rulesFile = expandHome(args[++i]);
                    }
                    case "-h", "--help" -> {
                        return new Options(null, false, false, false, false, false, null, true);
                    }
                    default -> {
                        if (arg.startsWith("-")) {
                            throw new IllegalArgumentException("bilinmeyen secenek: " + arg);
                        }
                        if (folder != null) {
                            throw new IllegalArgumentException("yalnizca bir klasor verilebilir");
                        }
                        folder = expandHome(arg);
                    }
                }
            }
            if (folder == null) {
                throw new IllegalArgumentException("klasor belirtilmedi");
            }
            if (byDate && duplicates) {
                throw new IllegalArgumentException("--tarihe-gore ve --kopyalar birlikte kullanilamaz");
            }
            return new Options(folder, apply, byDate, duplicates, moveDuplicates, undo, rulesFile, false);
        }

        /** Expands a leading {@code ~}, which is not expanded inside quoted Maven arguments. */
        private static Path expandHome(String raw) {
            if (raw.equals("~") || raw.startsWith("~/")) {
                return Path.of(System.getProperty("user.home") + raw.substring(1));
            }
            return Path.of(raw);
        }
    }
}
