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
 * Fixes CSV files whose Turkish letters come out broken ("Ä±", "Ã¼", "?")
 * when they move between Excel and other programs.
 *
 * <p>Run it straight from the source file, no build needed (Java 17+):</p>
 *
 * <pre>
 * java CsvFix.java students.csv              # makes students-excel.csv for Excel
 * java CsvFix.java --standard export.csv     # makes export-utf8.csv for other tools
 * java CsvFix.java --info export.csv         # only reports what it detected
 * </pre>
 *
 * <p>The input encoding (UTF-8, with or without BOM, or Windows-1254, which
 * Turkish Excel uses when it saves "CSV") and the separator (comma,
 * semicolon or tab) are detected automatically.</p>
 */
public final class CsvFix {

    private static final Charset WINDOWS_1254 = Charset.forName("windows-1254");
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    /** What the output should look like. */
    enum Target {
        /** UTF-8 with BOM, semicolons, CRLF: opens correctly in Turkish Excel by double-click. */
        EXCEL("-excel.csv", ';', "\r\n", true),
        /** UTF-8 without BOM, commas, LF: what databases, Python and most tools expect. */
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

    /** The decoded text and what was detected about it. */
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
                        fail("-o needs a file name (or - for standard output)");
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
            fail("-o can only be used with a single input file");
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

        String summary = String.format("%s: %s, separator %s, %d rows, %d columns",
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
     * Decodes the file. A BOM settles it; otherwise strict UTF-8 is tried
     * first, because valid UTF-8 almost never happens by accident in
     * Windows-1254 text that contains Turkish letters.
     */
    static Decoded decode(byte[] bytes) {
        if (startsWith(bytes, UTF8_BOM)) {
            return new Decoded(new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8), "UTF-8 with BOM");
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

    /** Picks the separator that occurs most often outside quotes in the first line. */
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

    /** RFC 4180 parser: quoted fields may contain separators, quotes ("") and line breaks. */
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
            throw new IllegalArgumentException("a quoted field is never closed");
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
            case '\t' -> "tab";
            default -> "','";
        };
    }

    private static void fail(String message) {
        System.err.println("csvfix: " + message);
        System.exit(2);
    }

    private static void usage() {
        System.out.println("""
                usage: java CsvFix.java [options] FILE...

                Converts CSV files so Turkish letters survive the trip between Excel and other programs.
                The input encoding (UTF-8 or Windows-1254) and separator (, ; or tab) are detected.

                  --excel       UTF-8 with BOM and ';' for Turkish Excel (default), writes NAME-excel.csv
                  --standard    UTF-8 and ',' for databases and other tools, writes NAME-utf8.csv
                  --info        only report the detected encoding, separator and size
                  --trim        remove spaces around every value
                  -o FILE       output file name (- for standard output), single input only
                """);
    }
}
