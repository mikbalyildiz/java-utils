package io.github.mikbalyildiz.notdefteri;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Maps a numeric score to a letter grade using lower bounds.
 *
 * <p>The default table follows the common Turkish university scale:
 * AA 90, BA 85, BB 80, CB 75, CC 70, DC 65, DD 60, FD 50, FF 0.
 */
public final class GradeScale {

    /** A letter and the minimum score (inclusive) required for it. */
    public record Band(String letter, double minimum) {
    }

    private final List<Band> bands;

    public GradeScale(List<Band> bands) {
        if (bands.isEmpty()) {
            throw new IllegalArgumentException("Harf tablosu boş olamaz.");
        }
        List<Band> sorted = new ArrayList<>(bands);
        sorted.sort(Comparator.comparingDouble(Band::minimum).reversed());
        this.bands = List.copyOf(sorted);
    }

    public static GradeScale defaults() {
        return parse("AA=90,BA=85,BB=80,CB=75,CC=70,DC=65,DD=60,FD=50,FF=0");
    }

    /** Parses a table such as {@code AA=90,BA=85,...,FF=0}. */
    public static GradeScale parse(String spec) {
        List<Band> bands = new ArrayList<>();
        for (String part : spec.split(",")) {
            if (part.isBlank()) {
                continue;
            }
            String[] kv = part.split("=", 2);
            if (kv.length != 2) {
                throw new IllegalArgumentException("Geçersiz harf tanımı: '" + part + "' (örnek: AA=90)");
            }
            try {
                bands.add(new Band(kv[0].trim().toUpperCase(Locale.ROOT), Double.parseDouble(kv[1].trim())));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Geçersiz harf sınırı: '" + part + "'", e);
            }
        }
        return new GradeScale(bands);
    }

    /** Returns bands ordered from the highest to the lowest minimum. */
    public List<Band> bands() {
        return bands;
    }

    /** The letter assigned to the lowest band, used for failing grades. */
    public String lowestLetter() {
        return bands.get(bands.size() - 1).letter();
    }

    public String letterFor(double score) {
        for (Band band : bands) {
            if (score >= band.minimum()) {
                return band.letter();
            }
        }
        return lowestLetter();
    }
}
