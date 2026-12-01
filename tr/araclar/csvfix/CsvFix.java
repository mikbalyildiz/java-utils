import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Excel ile başka programlar arasında taşınırken Türkçe harfleri bozulan
 * ("Ä±", "Ã¼", "?") CSV dosyalarını düzeltir.
 *
 * <p>Derlemeye gerek yok, doğrudan kaynak dosyadan çalışır (Java 17+):</p>
 *
 * <pre>
 * java CsvFix.java ogrenciler.csv            # Excel için ogrenciler-excel.csv oluşturur
 * java CsvFix.java --standard disa.csv       # diğer araçlar için disa-utf8.csv oluşturur
 * java CsvFix.java --info disa.csv           # yalnızca neyi algıladığını raporlar
 * </pre>
 *
 * <p>Girdinin kodlaması (BOM'lu ya da BOM'suz UTF-8 veya Türkçe Excel'in "CSV"
 * kaydederken kullandığı Windows-1254) ve ayırıcı (virgül, noktalı virgül
 * ya da sekme) otomatik algılanır.</p>
 */
public final class CsvFix {

    private static final Charset WINDOWS_1254 = Charset.forName("windows-1254");
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    /** Çıktının nasıl olacağı. */
    enum Target {
        /** BOM'lu UTF-8, noktalı virgül, CRLF: Türkçe Excel'de çift tıklayınca düzgün açılır. */
        EXCEL("-excel.csv", ';', "\r\n", true),
        /** BOM'suz UTF-8, virgül, LF: veritabanlarının, Python'un ve çoğu aracın beklediği biçim. */
        STANDARD("-utf8.csv", ',', "\n", false);

        final String suffix;
        final char separator;
        final String newline;
        final boolean bom;

        Target(String suffix, char separator, String newline, boolean bom) {
            this.suffix = suffix;
            this.separator = separator;
            this.newline = newline;
            this.bom = bom;
        }
    }

    /** Çözülmüş metin ve onun hakkında algılananlar. */
    record Decoded(String text, String encoding) {
    }

    private CsvFix() {
    }

    public static void main(String[] args) {
        Target target = Target.EXCEL;
        boolean infoOnly = false;
        boolean trim = false;
        String output = null;
        List<String> inputs = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-h", "--help" -> {
                    usage();
                    return;
                }
                case "--excel" -> target = Target.EXCEL;
                case "--standard" -> target = Target.STANDARD;
                case "--info" -> infoOnly = true;
                case "--trim" -> trim = true;
                case "-o", "--output" -> {
                    if (++i >= args.length) {
                        fail("-o için bir dosya adı verin (standart çıktı için -)");
                    }
                    output = args[i];
                }
                default -> inputs.add(args[i]);
            }
        }
        if (inputs.isEmpty()) {
            usage();
            System.exit(2);
        }
        if (output != null && inputs.size() > 1) {
            fail("-o yalnızca tek bir girdi dosyasıyla kullanılabilir");
        }

        int status = 0;
        for (String input : inputs) {
            try {
                convert(Path.of(input), output, target, infoOnly, trim);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("csvfix: " + input + ": " + e.getMessage());
                status = 1;
            }
        }
        System.exit(status);
    }

    private static void convert(Path input, String output, Target target, boolean infoOnly, boolean trim)
            throws IOException {
        Decoded decoded = decode(Files.readAllBytes(input));
        char separator = detectSeparator(decoded.text());
        List<List<String>> rows = parse(decoded.text(), separator);
        int columns = rows.stream().mapToInt(List::size).max().orElse(0);

        String summary = String.format("%s: %s, ayırıcı %s, %d satır, %d sütun",
                input, decoded.encoding(), describe(separator), rows.size(), columns);
        if (infoOnly) {
            System.out.println(summary);
            return;
        }

        byte[] bytes = write(rows, target, trim);
        if ("-".equals(output)) {
            OutputStream out = System.out;
            out.write(bytes);
            out.flush();
            return;
        }
        Path out = output != null ? Path.of(output) : siblingWithSuffix(input, target.suffix);
        Files.write(out, bytes);
        System.err.println(summary + " -> " + out);
    }

    /**
     * Dosyayı çözer. BOM varsa mesele kapanır; yoksa önce katı UTF-8 denenir,
     * çünkü Türkçe harf içeren Windows-1254 bir metin neredeyse hiçbir zaman
     * tesadüfen geçerli UTF-8 olmaz.
     */
    static Decoded decode(byte[] bytes) {
        if (startsWith(bytes, UTF8_BOM)) {
            return new Decoded(new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8), "BOM'lu UTF-8");
        }
        try {
            String text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
            return new Decoded(text, "UTF-8");
        } catch (CharacterCodingException e) {
            return new Decoded(new String(bytes, WINDOWS_1254), "Windows-1254");
        }
    }

    /** İlk satırda tırnak dışında en sık geçen ayırıcıyı seçer. */
    static char detectSeparator(String text) {
        int comma = 0;
        int semicolon = 0;
        int tab = 0;
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            } else if (!quoted) {
                if (c == '\n' || c == '\r') {
                    break;
                }
                if (c == ',') {
                    comma++;
                } else if (c == ';') {
                    semicolon++;
                } else if (c == '\t') {
                    tab++;
                }
            }
        }
        if (semicolon >= comma && semicolon >= tab && semicolon > 0) {
            return ';';
        }
        return tab > comma ? '\t' : ',';
    }

    /** RFC 4180 ayrıştırıcısı: tırnaklı alanlar ayırıcı, tırnak ("") ve satır sonu içerebilir. */
    static List<List<String>> parse(String text, char separator) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean rowHasData = false;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else if (c == '"') {
                    quoted = false;
                } else {
                    field.append(c);
                }
            } else if (c == '"') {
                quoted = true;
                rowHasData = true;
            } else if (c == separator) {
                row.add(field.toString());
                field.setLength(0);
                rowHasData = true;
            } else if (c == '\r' || c == '\n') {
                if (c == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
                    i++;
                }
                if (rowHasData || field.length() > 0) {
                    row.add(field.toString());
                    rows.add(row);
                }
                row = new ArrayList<>();
                field.setLength(0);
                rowHasData = false;
            } else {
                field.append(c);
                rowHasData = true;
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("tırnakla açılan bir alan hiç kapanmıyor");
        }
        if (rowHasData || field.length() > 0) {
            row.add(field.toString());
            rows.add(row);
        }
        return rows;
    }

    static byte[] write(List<List<String>> rows, Target target, boolean trim) {
        StringBuilder sb = new StringBuilder();
        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                if (i > 0) {
                    sb.append(target.separator);
                }
                String value = trim ? row.get(i).strip() : row.get(i);
                sb.append(escape(value, target.separator));
            }
            sb.append(target.newline);
        }
        byte[] body = sb.toString().getBytes(StandardCharsets.UTF_8);
        if (!target.bom) {
            return body;
        }
        byte[] withBom = new byte[UTF8_BOM.length + body.length];
        System.arraycopy(UTF8_BOM, 0, withBom, 0, UTF8_BOM.length);
        System.arraycopy(body, 0, withBom, UTF8_BOM.length, body.length);
        return withBom;
    }

    static String escape(String value, char separator) {
        boolean needsQuotes = value.indexOf(separator) >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0;
        return needsQuotes ? '"' + value.replace("\"", "\"\"") + '"' : value;
    }

    private static Path siblingWithSuffix(Path input, String suffix) {
        String name = input.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = dot > 0 ? name.substring(0, dot) : name;
        return input.resolveSibling(base + suffix);
    }

    private static boolean startsWith(byte[] bytes, byte[] prefix) {
        if (bytes.length < prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if (bytes[i] != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    private static String describe(char separator) {
        return switch (separator) {
            case ';' -> "';'";
            case '\t' -> "sekme";
            default -> "','";
        };
    }

    private static void fail(String message) {
        System.err.println("csvfix: " + message);
        System.exit(2);
    }

    private static void usage() {
        System.out.println("""
                kullanım: java CsvFix.java [seçenekler] DOSYA...

                CSV dosyalarını Excel ile diğer programlar arasında Türkçe harfler bozulmadan taşınacak şekilde çevirir.
                Girdinin kodlaması (UTF-8 ya da Windows-1254) ve ayırıcısı (, ; ya da sekme) algılanır.

                  --excel       Türkçe Excel için BOM'lu UTF-8 ve ';' (varsayılan), AD-excel.csv yazar
                  --standard    veritabanları ve diğer araçlar için UTF-8 ve ',', AD-utf8.csv yazar
                  --info        yalnızca algılanan kodlamayı, ayırıcıyı ve boyutu raporlar
                  --trim        her değerin etrafındaki boşlukları siler
                  -o DOSYA      çıktı dosyasının adı (standart çıktı için -), yalnızca tek girdiyle
                """);
    }
}
