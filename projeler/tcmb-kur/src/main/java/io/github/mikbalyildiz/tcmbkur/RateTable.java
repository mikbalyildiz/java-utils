package io.github.mikbalyildiz.tcmbkur;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * An immutable exchange rate bulletin: its date, bulletin number and currencies
 * in the order published by TCMB.
 */
public final class RateTable {

    private final LocalDate date;
    private final String bulletinNo;
    private final Map<String, Currency> currencies;

    public RateTable(LocalDate date, String bulletinNo, List<Currency> currencies) {
        this.date = date;
        this.bulletinNo = bulletinNo;
        Map<String, Currency> byCode = new LinkedHashMap<>();
        for (Currency c : currencies) {
            byCode.put(c.code(), c);
        }
        this.currencies = Collections.unmodifiableMap(byCode);
    }

    public LocalDate date() {
        return date;
    }

    public String bulletinNo() {
        return bulletinNo;
    }

    /** Returns all currencies in bulletin order. */
    public List<Currency> currencies() {
        return List.copyOf(currencies.values());
    }

    /** Looks up a currency by its ISO code, case-insensitively. */
    public Optional<Currency> find(String code) {
        return Optional.ofNullable(currencies.get(code.toUpperCase(Locale.ROOT)));
    }
}
