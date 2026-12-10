package io.github.mikbalyildiz.commons;

import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Türkçe kurallarına uyan dizgi yardımcıları.
 *
 * <p>Java'nın varsayılan {@code toUpperCase()} metodu {@code "i"} harfini {@code "I"},
 * {@code toLowerCase()} ise {@code "I"} harfini {@code "i"} yapar. Türkçede çiftler
 * i/İ ve ı/I olduğundan "Işık" ya da "İzmir" gibi adlar yanlış çıkar. Buradaki her
 * metot {@code tr-TR} yerelini açıkça kullanır.</p>
 */
public final class TurkishStrings {

    /** Bu sınıftaki her metodun kullandığı Türkçe yerel. */
    public static final Locale TR = Locale.forLanguageTag("tr-TR");

    private TurkishStrings() {
    }

    /** Türkçe kurallarla büyük harf: {@code "istanbul"} → {@code "İSTANBUL"}. */
    public static String toUpperTr(String s) {
        return Objects.requireNonNull(s, "s").toUpperCase(TR);
    }

    /** Türkçe kurallarla küçük harf: {@code "IŞIK"} → {@code "ışık"}. */
    public static String toLowerTr(String s) {
        return Objects.requireNonNull(s, "s").toLowerCase(TR);
    }

    /** İlk harfi büyütür, kalanını küçültür: {@code "iZMİR"} → {@code "İzmir"}. */
    public static String capitalizeTr(String s) {
        Objects.requireNonNull(s, "s");
        if (s.isEmpty()) {
            return s;
        }
        int first = s.offsetByCodePoints(0, 1);
        return s.substring(0, first).toUpperCase(TR) + s.substring(first).toLowerCase(TR);
    }

    /** Boşlukla ayrılmış her kelimenin ilk harfini büyütür: {@code "ışık ılık"} → {@code "Işık Ilık"}. */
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
     * Türkçe ve diğer aksanlı harfleri ASCII temel harfleriyle değiştirir:
     * {@code "Çağrı Şişli"} → {@code "Cagri Sisli"}.
     */
    public static String asciiFold(String s) {
        Objects.requireNonNull(s, "s");
        // ı ve İ ayrıştırılamaz, bu yüzden elle eşlenir.
        String mapped = s.replace('ı', 'i').replace('İ', 'I');
        String decomposed = Normalizer.normalize(mapped, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "");
    }

    /**
     * URL slug'ı üretir: tirelerle birleştirilmiş küçük ASCII harfler ve rakamlar.
     * {@code "Bilgisayar Mühendisliği 101!"} → {@code "bilgisayar-muhendisligi-101"}.
     */
    public static String slugify(String s) {
        String folded = asciiFold(Objects.requireNonNull(s, "s")).toLowerCase(Locale.ROOT);
        return folded.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    /**
     * İki dizgiyi Türk alfabesi sırasına göre karşılaştırır
     * (a b c ç d e f g ğ h ı i j k l m n o ö p r s ş t u ü v y z).
     */
    public static int compareTr(String a, String b) {
        return collator().compare(a, b);
    }

    /** Türk alfabesi sırasına göre sıralanmış yeni bir liste döndürür. */
    public static List<String> sortTr(Collection<String> values) {
        List<String> sorted = new ArrayList<>(Objects.requireNonNull(values, "values"));
        sorted.sort(collator());
        return sorted;
    }

    /** Türkçe harf kurallarıyla büyük/küçük harf duyarsız {@code contains}: "İSTANBUL" "istan" içerir. */
    public static boolean containsIgnoreCaseTr(String haystack, String needle) {
        if (haystack == null || needle == null) {
            return false;
        }
        return haystack.toLowerCase(TR).contains(needle.toLowerCase(TR));
    }

    /** Kırpar ve art arda gelen her boşluğu (sekme ve satır sonları dahil) tek boşluğa indirir. */
    public static String normalizeWhitespace(String s) {
        return Objects.requireNonNull(s, "s").strip().replaceAll("\\s+", " ");
    }

    /**
     * {@code s} dizgisini en fazla {@code maxLength} karaktere kısaltır; kesildiyse
     * sonuna "…" koyar. Hiçbir zaman bir surrogate çiftini bölmez.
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

    /** {@code s} null, boş ya da yalnızca boşluksa true. */
    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static Collator collator() {
        // Collator nesneleri thread-safe değildir, bu yüzden her çağrı kendininkini alır.
        Collator collator = Collator.getInstance(TR);
        collator.setStrength(Collator.SECONDARY);
        return collator;
    }
}
