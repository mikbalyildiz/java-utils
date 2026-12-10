package io.github.mikbalyildiz.tcmbkur;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Renders rate tables and conversion results as plain-text tables or JSON. */
public final class OutputFormatter {

    private static final String[] HEADERS = {
        "Kod", "Birim", "Döviz", "Döviz Alış", "Döviz Satış", "Efektif Alış", "Efektif Satış"
    };

    private OutputFormatter() {
    }

    public static String table(RateTable table, List<Currency> currencies) {
        List<String[]> rows = new ArrayList<>();
        for (Currency c : currencies) {
            rows.add(new String[] {
                c.code(),
                Integer.toString(c.unit()),
                c.nameTr() == null ? "" : c.nameTr(),
                num(c.forexBuying()),
                num(c.forexSelling()),
                num(c.banknoteBuying()),
                num(c.banknoteSelling())
            });
        }

        int[] widths = new int[HEADERS.length];
        for (int i = 0; i < HEADERS.length; i++) {
            widths[i] = HEADERS[i].length();
            for (String[] row : rows) {
                widths[i] = Math.max(widths[i], row[i].length());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(title(table)).append('\n');
        appendRow(sb, HEADERS, widths);
        for (int i = 0; i < widths.length; i++) {
            sb.append(i == 0 ? "" : "-+-").append("-".repeat(widths[i]));
        }
        sb.append('\n');
        for (String[] row : rows) {
            appendRow(sb, row, widths);
        }
        return sb.toString();
    }

    public static String conversion(RateTable table, BigDecimal amount, String from, String to, BigDecimal result) {
        return String.format("%s %s = %s %s  (%s)%n",
                amount.stripTrailingZeros().toPlainString(), from, result.toPlainString(), to, title(table));
    }

    public static String tableJson(RateTable table, List<Currency> currencies) {
        StringBuilder sb = new StringBuilder("{\n");
        appendHeaderJson(sb, table);
        sb.append("  \"kurlar\": [");
        for (int i = 0; i < currencies.size(); i++) {
            Currency c = currencies.get(i);
            sb.append(i == 0 ? "\n" : ",\n")
                    .append("    {\"kod\": ").append(str(c.code()))
                    .append(", \"birim\": ").append(c.unit())
                    .append(", \"isim\": ").append(str(c.nameTr()))
                    .append(", \"ad\": ").append(str(c.nameEn()))
                    .append(", \"dovizAlis\": ").append(jsonNum(c.forexBuying()))
                    .append(", \"dovizSatis\": ").append(jsonNum(c.forexSelling()))
                    .append(", \"efektifAlis\": ").append(jsonNum(c.banknoteBuying()))
                    .append(", \"efektifSatis\": ").append(jsonNum(c.banknoteSelling()))
                    .append('}');
        }
        sb.append(currencies.isEmpty() ? "]\n}\n" : "\n  ]\n}\n");
        return sb.toString();
    }

    public static String conversionJson(RateTable table, BigDecimal amount, String from, String to, BigDecimal result) {
        StringBuilder sb = new StringBuilder("{\n");
        appendHeaderJson(sb, table);
        sb.append("  \"miktar\": ").append(amount.toPlainString()).append(",\n")
                .append("  \"kaynak\": ").append(str(from)).append(",\n")
                .append("  \"hedef\": ").append(str(to)).append(",\n")
                .append("  \"sonuc\": ").append(result.toPlainString()).append('\n')
                .append("}\n");
        return sb.toString();
    }

    private static void appendHeaderJson(StringBuilder sb, RateTable table) {
        sb.append("  \"tarih\": ").append(table.date() == null ? "null" : str(table.date().toString())).append(",\n")
                .append("  \"bultenNo\": ").append(str(table.bulletinNo())).append(",\n");
    }

    private static String title(RateTable table) {
        String date = table.date() == null ? "?" : table.date().toString();
        return table.bulletinNo() == null
                ? "TCMB kurları - " + date
                : "TCMB kurları - " + date + " (bülten " + table.bulletinNo() + ")";
    }

    private static void appendRow(StringBuilder sb, String[] cells, int[] widths) {
        for (int i = 0; i < cells.length; i++) {
            if (i > 0) {
                sb.append(" | ");
            }
            // Text columns are left-aligned, numeric columns right-aligned.
            boolean left = i == 0 || i == 2;
            String pad = " ".repeat(widths[i] - cells[i].length());
            sb.append(left ? cells[i] + pad : pad + cells[i]);
        }
        // Avoid trailing whitespace at the end of each line.
        int end = sb.length();
        while (end > 0 && sb.charAt(end - 1) == ' ') {
            end--;
        }
        sb.setLength(end);
        sb.append('\n');
    }

    private static String num(BigDecimal value) {
        return value == null ? "-" : value.setScale(4, RoundingMode.HALF_EVEN).toPlainString();
    }

    private static String jsonNum(BigDecimal value) {
        return value == null ? "null" : value.toPlainString();
    }

    static String str(String value) {
        if (value == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (ch < 0x20) {
                        sb.append(String.format("\\u%04x", (int) ch));
                    } else {
                        sb.append(ch);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
