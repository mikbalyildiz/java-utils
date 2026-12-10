package io.github.mikbalyildiz.commons;

import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * String helpers that follow Turkish rules.
 *
 * <p>Java's default {@code toUpperCase()} turns {@code "i"} into {@code "I"} and
 * {@code toLowerCase()} turns {@code "I"} into {@code "i"}. In Turkish the pairs
 * are i/İ and ı/I, so names such as "Işık" or "İzmir" come out wrong. Every
 * method here uses the {@code tr-TR} locale explicitly.</p>
 */
public final class TurkishStrings {

    /** The Turkish locale used by every method in this class. */
    public static final Locale TR = Locale.forLanguageTag("tr-TR");

    private TurkishStrings() {
    }

    /** Upper case with Turkish rules: {@code "istanbul"} → {@code "İSTANBUL"}. */
    public static String toUpperTr(String s) {
        return Objects.requireNonNull(s, "s").toUpperCase(TR);
    }

    /** Lower case with Turkish rules: {@code "IŞIK"} → {@code "ışık"}. */
    public static String toLowerTr(String s) {
        return Objects.requireNonNull(s, "s").toLowerCase(TR);
    }

    /** Upper-cases the first letter and lower-cases the rest: {@code "iZMİR"} → {@code "İzmir"}. */
    public static String capitalizeTr(String s) {
        Objects.requireNonNull(s, "s");
        if (s.isEmpty()) {
            return s;
        }
        int first = s.offsetByCodePoints(0, 1);
        return s.substring(0, first).toUpperCase(TR) + s.substring(first).toLowerCase(TR);
    }

    /** Capitalises every word separated by whitespace: {@code "ışık ılık"} → {@code "Işık Ilık"}. */
    public static String toTitleCaseTr(String s) {
        Objects.requireNonNull(s, "s");
        StringBuilder out = new StringBuilder(s.length());
        boolean startOfWord = true;
        for (int i = 0; i < s.length(); ) {
            int cp = s.codePointAt(i);
            String ch = new String(Character.toChars(cp));
            if (Character.isWhitespace(cp)) {
                out.append(ch);
                startOfWord = true;
            } else {
                out.append(startOfWord ? ch.toUpperCase(TR) : ch.toLowerCase(TR));
                startOfWord = false;
            }
            i += Character.charCount(cp);
        }
        return out.toString();
    }

    /**
     * Replaces Turkish and other accented letters with their ASCII base letter:
     * {@code "Çağrı Şişli"} → {@code "Cagri Sisli"}.
     */
    public static String asciiFold(String s) {
        Objects.requireNonNull(s, "s");
        // ı and İ have no decomposition, so they are mapped by hand.
        String mapped = s.replace('ı', 'i').replace('İ', 'I');
        String decomposed = Normalizer.normalize(mapped, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "");
    }

    /**
     * Builds a URL slug: lower case ASCII letters and digits joined by hyphens.
     * {@code "Bilgisayar Mühendisliği 101!"} → {@code "bilgisayar-muhendisligi-101"}.
     */
    public static String slugify(String s) {
        String folded = asciiFold(Objects.requireNonNull(s, "s")).toLowerCase(Locale.ROOT);
        return folded.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    /**
     * Compares two strings in Turkish alphabetical order
     * (a b c ç d e f g ğ h ı i j k l m n o ö p r s ş t u ü v y z).
     */
    public static int compareTr(String a, String b) {
        return collator().compare(a, b);
    }

    /** Returns a new list sorted in Turkish alphabetical order. */
    public static List<String> sortTr(Collection<String> values) {
        List<String> sorted = new ArrayList<>(Objects.requireNonNull(values, "values"));
        sorted.sort(collator());
        return sorted;
    }

    /** Case-insensitive {@code contains} using Turkish casing: "İSTANBUL" contains "istan". */
    public static boolean containsIgnoreCaseTr(String haystack, String needle) {
        if (haystack == null || needle == null) {
            return false;
        }
        return haystack.toLowerCase(TR).contains(needle.toLowerCase(TR));
    }

    /** Trims and collapses every run of whitespace (including tabs and newlines) into one space. */
    public static String normalizeWhitespace(String s) {
        return Objects.requireNonNull(s, "s").strip().replaceAll("\\s+", " ");
    }

    /**
     * Shortens {@code s} to at most {@code maxLength} characters, ending with "…"
     * when it was cut. Never splits a surrogate pair.
     */
    public static String truncate(String s, int maxLength) {
        Objects.requireNonNull(s, "s");
        if (maxLength < 0) {
            throw new IllegalArgumentException("maxLength must not be negative: " + maxLength);
        }
        if (s.length() <= maxLength) {
            return s;
        }
        if (maxLength == 0) {
            return "";
        }
        int end = maxLength - 1;
        if (end > 0 && Character.isHighSurrogate(s.charAt(end - 1))) {
            end--;
        }
        return s.substring(0, end).stripTrailing() + "…";
    }

    /** True when {@code s} is null, empty or only whitespace. */
    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static Collator collator() {
        // Collator instances are not thread-safe, so each call gets its own.
        Collator collator = Collator.getInstance(TR);
        collator.setStrength(Collator.SECONDARY);
        return collator;
    }
}
