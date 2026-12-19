package io.github.mikbalyildiz.commons;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.ParsePosition;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Türk lirası için para yardımcıları.
 *
 * <p>Tutarlar {@link BigDecimal} tipindedir; {@code double} 0.10 değerini tam
 * olarak gösteremez ve asla para tutmamalıdır.</p>
 */
public final class Money {

    private static final DecimalFormatSymbols TR_SYMBOLS = DecimalFormatSymbols.getInstance(TurkishStrings.TR);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Money() {
    }

    /** Türkçe ayırıcılar ve lira simgesiyle biçimlendirir: {@code 1234.5} → {@code "1.234,50 ₺"}. */
    public static String formatTl(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        return decimalFormat().format(roundKurus(amount)) + " ₺";
    }

    /**
     * {@code "1.234,50 ₺"}, {@code "1234,5"} ya da {@code "₺1.234"} gibi metinleri ayrıştırır.
     *
     * @throws ParseException metin Türkçe biçimli bir tutar değilse
     */
    public static BigDecimal parseTl(String text) throws ParseException {
        Objects.requireNonNull(text, "text");
        String cleaned = text.replace("₺", "").replace("TL", "").replace(" ", " ").strip();

        DecimalFormat format = decimalFormat();
        format.setParseBigDecimal(true);
        ParsePosition position = new ParsePosition(0);
        BigDecimal value = (BigDecimal) format.parse(cleaned, position);
        if (value == null || position.getIndex() != cleaned.length()) {
            throw new ParseException("Not a lira amount: " + text, position.getErrorIndex());
        }
        return roundKurus(value);
    }

    /**
     * Paneller için kısa biçim: {@code 950} → {@code "950"}, {@code 12_500} → {@code "12,5 B"},
     * {@code 3_400_000} → {@code "3,4 Mn"}, {@code 2_000_000_000} → {@code "2 Mr"}.
     */
    public static String formatCompact(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        BigDecimal abs = amount.abs();
        String[] suffixes = {"", " B", " Mn", " Mr", " Tn"};

        int index = 0;
        BigDecimal scaled = abs;
        while (scaled.compareTo(BigDecimal.valueOf(1000)) >= 0 && index < suffixes.length - 1) {
            scaled = scaled.divide(BigDecimal.valueOf(1000));
            index++;
        }

        DecimalFormat format = new DecimalFormat("0.#", TR_SYMBOLS);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return (amount.signum() < 0 ? "-" : "") + format.format(scaled) + suffixes[index];
    }

    /** Türk vergi kurallarının beklediği gibi iki ondalık basamağa, yarımları yukarı yuvarlar. */
    public static BigDecimal roundKurus(BigDecimal amount) {
        return Objects.requireNonNull(amount, "amount").setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Bir tutarı, aralarında en fazla bir kuruş fark olan ve toplamı tam olarak
     * aslına eşit {@code parts} paya böler. 100 ₺ / 3, yuvarlamada bir kuruş
     * kaybetmek yerine 33,34 + 33,33 + 33,33 verir.
     */
    public static List<BigDecimal> splitEvenly(BigDecimal amount, int parts) {
        Objects.requireNonNull(amount, "amount");
        if (parts < 1) {
            throw new IllegalArgumentException("parts must be at least 1, got " + parts);
        }

        long totalKurus = roundKurus(amount).multiply(HUNDRED).longValueExact();
        long base = totalKurus / parts;
        long remainder = totalKurus % parts;

        List<BigDecimal> shares = new ArrayList<>(parts);
        for (int i = 0; i < parts; i++) {
            long kurus = base + (i < Math.abs(remainder) ? Long.signum(remainder) : 0);
            shares.add(BigDecimal.valueOf(kurus, 2));
        }
        return shares;
    }

    /** {@code amount} tutarının %{@code percent} kadarı, kuruşa yuvarlanmış: 250'nin %18'i → 45,00. */
    public static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(percent, "percent");
        return roundKurus(amount.multiply(percent).divide(HUNDRED));
    }

    private static DecimalFormat decimalFormat() {
        // DecimalFormat thread-safe değildir; her çağrıda yenisi oluşturulur.
        DecimalFormat format = new DecimalFormat("#,##0.00", TR_SYMBOLS);
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format;
    }
}
