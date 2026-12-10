package io.github.mikbalyildiz.tcmbkur;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * Converts amounts between currencies using a bulletin's reference rates.
 *
 * <p>Every conversion goes through Turkish lira: the amount is first valued in TRY
 * using the source currency's rate, then divided by the target currency's rate.
 */
public final class Converter {

    public static final String TRY = "TRY";

    /** Number of decimal places in conversion results. */
    public static final int SCALE = 4;

    private final RateTable table;

    public Converter(RateTable table) {
        this.table = table;
    }

    public BigDecimal convert(BigDecimal amount, String from, String to) {
        BigDecimal inTry = amount.multiply(tryPerUnit(from));
        return inTry.divide(tryPerUnit(to), MathContext.DECIMAL128).setScale(SCALE, RoundingMode.HALF_EVEN);
    }

    /** Returns how many lira one unit (not the quoted unit block) of the currency is worth. */
    public BigDecimal tryPerUnit(String code) {
        String normalized = code.toUpperCase(Locale.ROOT);
        if (TRY.equals(normalized)) {
            return BigDecimal.ONE;
        }
        Currency c = table.find(normalized)
                .orElseThrow(() -> new IllegalArgumentException("Bilinmeyen döviz kodu: " + code));
        BigDecimal rate = c.referenceRate();
        if (rate == null) {
            throw new IllegalArgumentException("Bültende " + normalized + " için kur yok");
        }
        return rate.divide(BigDecimal.valueOf(c.unit()), MathContext.DECIMAL128);
    }
}
