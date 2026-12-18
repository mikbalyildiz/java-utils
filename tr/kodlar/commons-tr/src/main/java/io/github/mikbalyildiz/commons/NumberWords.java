package io.github.mikbalyildiz.commons;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Objects;

/**
 * Sayıları Türkçe olarak yazıyla yazar ve Roma rakamlarını dönüştürür.
 *
 * <p>Türk faturaları ve çekleri tutarı yazıyla da basar ("yalnız
 * bin iki yüz elli Türk lirası"); {@link #toWordsTrCurrency} bunun
 * içindir.</p>
 */
public final class NumberWords {

    private static final String[] ONES = {
        "", "bir", "iki", "üç", "dört", "beş", "altı", "yedi", "sekiz", "dokuz"
    };
    private static final String[] TENS = {
        "", "on", "yirmi", "otuz", "kırk", "elli", "altmış", "yetmiş", "seksen", "doksan"
    };
    private static final String[] SCALES = {
        "", "bin", "milyon", "milyar", "trilyon", "katrilyon", "kentilyon"
    };

    private static final int[] ROMAN_VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ROMAN_SYMBOLS = {
        "M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"
    };
    private static final Map<Character, Integer> ROMAN_DIGITS = Map.of(
        'I', 1, 'V', 5, 'X', 10, 'L', 50, 'C', 100, 'D', 500, 'M', 1000);

    private NumberWords() {
    }

    /**
     * Bir tam sayıyı Türkçe yazıyla yazar: {@code 1250} → {@code "bin iki yüz elli"},
     * {@code -7} → {@code "eksi yedi"}.
     *
     * <p>Uyulan Türkçe kurallara dikkat: 100 "yüz", 1000 "bin" olarak yazılır,
     * asla "bir yüz" ya da "bir bin" değil.</p>
     */
    public static String toWordsTr(long number) {
        if (number == 0) {
            return "sıfır";
        }
        if (number == Long.MIN_VALUE) {
            // Mutlak değeri bir long'a sığmaz.
            throw new IllegalArgumentException("Long.MIN_VALUE is not supported");
        }
        if (number < 0) {
            return "eksi " + toWordsTr(-number);
        }

        StringBuilder words = new StringBuilder();
        int scale = 0;
        while (number > 0) {
            int group = (int) (number % 1000);
            if (group != 0) {
                String groupWords = (scale == 1 && group == 1) ? "" : threeDigits(group);
                String scaleWord = SCALES[scale];
                String part = join(groupWords, scaleWord);
                words.insert(0, words.length() == 0 ? part : part + " ");
            }
            number /= 1000;
            scale++;
        }
        return words.toString();
    }

    /**
     * Bir para tutarını Türk faturalarındaki gibi yazar:
     * {@code 1250.50} → {@code "bin iki yüz elli Türk lirası elli kuruş"}.
     * Tutar tam kuruşa, yarımlar yukarı olacak şekilde yuvarlanır.
     */
    public static String toWordsTrCurrency(BigDecimal amount) {
        Objects.requireNonNull(amount, "amount");
        BigDecimal rounded = amount.abs().setScale(2, RoundingMode.HALF_UP);
        long lira = rounded.longValue();
        int kurus = rounded.remainder(BigDecimal.ONE).movePointRight(2).intValue();

        StringBuilder words = new StringBuilder();
        if (amount.signum() < 0) {
            words.append("eksi ");
        }
        words.append(toWordsTr(lira)).append(" Türk lirası");
        if (kurus > 0) {
            words.append(' ').append(toWordsTr(kurus)).append(" kuruş");
        }
        return words.toString();
    }

    /** 1–3999 arasını Roma rakamına çevirir: {@code 2026} → {@code "MMXXVI"}. */
    public static String toRoman(int number) {
        if (number < 1 || number > 3999) {
            throw new IllegalArgumentException("Roman numerals cover 1 to 3999, got " + number);
        }
        StringBuilder roman = new StringBuilder();
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (number >= ROMAN_VALUES[i]) {
                roman.append(ROMAN_SYMBOLS[i]);
                number -= ROMAN_VALUES[i];
            }
        }
        return roman.toString();
    }

    /**
     * Bir Roma rakamını büyük/küçük harf ayırmadan ayrıştırır. "IIII" ya da "VX"
     * gibi standart olmayan biçimleri, sonucu geri çevirip karşılaştırarak reddeder.
     */
    public static int fromRoman(String roman) {
        Objects.requireNonNull(roman, "roman");
        String upper = roman.strip().toUpperCase(java.util.Locale.ROOT);
        if (upper.isEmpty()) {
            throw new IllegalArgumentException("Empty Roman numeral");
        }

        int total = 0;
        for (int i = 0; i < upper.length(); i++) {
            Integer value = ROMAN_DIGITS.get(upper.charAt(i));
            if (value == null) {
                throw new IllegalArgumentException("Not a Roman numeral: " + roman);
            }
            Integer next = i + 1 < upper.length() ? ROMAN_DIGITS.get(upper.charAt(i + 1)) : null;
            total += (next != null && next > value) ? -value : value;
        }

        if (total < 1 || total > 3999 || !toRoman(total).equals(upper)) {
            throw new IllegalArgumentException("Not a canonical Roman numeral: " + roman);
        }
        return total;
    }

    private static String threeDigits(int n) {
        int hundreds = n / 100;
        int tens = n / 10 % 10;
        int ones = n % 10;

        String hundredWord = switch (hundreds) {
            case 0 -> "";
            case 1 -> "yüz";
            default -> ONES[hundreds] + " yüz";
        };
        return join(join(hundredWord, TENS[tens]), ONES[ones]);
    }

    private static String join(String a, String b) {
        if (a.isEmpty()) {
            return b;
        }
        return b.isEmpty() ? a : a + " " + b;
    }
}
