package io.github.mikbalyildiz.tcmbkur;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A single currency entry from a TCMB exchange rate bulletin.
 *
 * <p>All rates are expressed in Turkish lira for {@code unit} units of the currency
 * (for example, JPY is quoted per 100 yen). Any rate may be {@code null} when the
 * bulletin leaves the corresponding field empty.
 */
public record Currency(
        String code,
        int unit,
        String nameTr,
        String nameEn,
        BigDecimal forexBuying,
        BigDecimal forexSelling,
        BigDecimal banknoteBuying,
        BigDecimal banknoteSelling) {

    public Currency {
        Objects.requireNonNull(code, "code");
        if (unit <= 0) {
            throw new IllegalArgumentException("unit must be positive: " + unit);
        }
    }

    /**
     * Returns the rate used for conversions: the forex buying rate, falling back to
     * forex selling when the buying rate is not published.
     */
    public BigDecimal referenceRate() {
        return forexBuying != null ? forexBuying : forexSelling;
    }
}
