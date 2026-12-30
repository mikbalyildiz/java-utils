package io.github.mikbalyildiz.validator;

/**
 * Anotasyonların arkasındaki, tek başına da kullanılabilen sade kontroller:
 *
 * <pre>{@code
 * if (!Checks.tcKimlik(form.tcNo())) { ... }
 * }</pre>
 *
 * <p>Her metot {@code null} için {@code false} döndürür.</p>
 */
public final class Checks {

    private static final java.util.regex.Pattern EMAIL = java.util.regex.Pattern.compile(
        "^[A-Za-z0-9._%+\\-]+@(?:[A-Za-z0-9](?:[A-Za-z0-9\\-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");

    private Checks() {
    }

    /**
     * T.C. Kimlik No: 11 hane, ilki sıfır değil; 10. hane
     * ((tek sıralı hanelerin toplamı) × 7 − (çift sıralı hanelerin toplamı)) mod 10,
     * 11. hane ise ilk on hanenin toplamının mod 10'udur.
     */
    public static boolean tcKimlik(String value) {
        if (value == null || value.length() != 11 || value.charAt(0) == '0' || !allDigits(value)) {
            return false;
        }
        int[] d = value.chars().map(c -> c - '0').toArray();
        int odd = d[0] + d[2] + d[4] + d[6] + d[8];
        int even = d[1] + d[3] + d[5] + d[7];
        int tenth = Math.floorMod(odd * 7 - even, 10);
        int eleventh = (odd + even + d[9]) % 10;
        return d[9] == tenth && d[10] == eleventh;
    }

    /** Şirketler için Vergi Kimlik No (VKN): GİB kontrol haneli 10 hane. */
    public static boolean vkn(String value) {
        if (value == null || value.length() != 10 || !allDigits(value)) {
            return false;
        }
        int sum = 0;
        for (int i = 0; i < 9; i++) {
            int shifted = (value.charAt(i) - '0' + 9 - i) % 10;
            int weighted = (shifted * (1 << (9 - i))) % 9;
            if (shifted != 0 && weighted == 0) {
                weighted = 9;
            }
            sum += weighted;
        }
        return (10 - sum % 10) % 10 == value.charAt(9) - '0';
    }

    /** ISO 13616 mod-97 kontrolünden geçen herhangi bir IBAN. Boşluklar yok sayılır. */
    public static boolean iban(String value) {
        if (value == null) {
            return false;
        }
        String iban = value.replace(" ", "").toUpperCase(java.util.Locale.ROOT);
        if (iban.length() < 15 || iban.length() > 34 || !iban.matches("[A-Z]{2}\\d{2}[A-Z0-9]+")) {
            return false;
        }

        String rearranged = iban.substring(4) + iban.substring(0, 4);
        int remainder = 0;
        for (int i = 0; i < rearranged.length(); i++) {
            int v = Character.digit(rearranged.charAt(i), 36);
            remainder = v < 10 ? (remainder * 10 + v) % 97 : (remainder * 100 + v) % 97;
        }
        return remainder == 1;
    }

    /** Türk IBAN'ı: TR ve ardından 24 hane, mod-97 kontrolünden geçer. */
    public static boolean ibanTr(String value) {
        if (value == null) {
            return false;
        }
        String iban = value.replace(" ", "").toUpperCase(java.util.Locale.ROOT);
        return iban.length() == 26 && iban.startsWith("TR") && allDigits(iban.substring(2)) && iban(iban);
    }

    /** Pratik e-posta kontrolü: yerel kısım, '@', noktalı alan adı, iki ya da daha fazla harfli üst alan adı. */
    public static boolean email(String value) {
        return value != null && value.length() <= 254 && !value.contains("..") && EMAIL.matcher(value).matches();
    }

    /** Kart numaralarında kullanılan Luhn (mod 10) sağlaması. Boşluk ve tireler yok sayılır. */
    public static boolean luhn(String value) {
        if (value == null) {
            return false;
        }
        String digits = value.replace(" ", "").replace("-", "");
        if (digits.length() < 2 || !allDigits(digits)) {
            return false;
        }
        int sum = 0;
        boolean doubleIt = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d = d * 2 > 9 ? d * 2 - 9 : d * 2;
            }
            sum += d;
            doubleIt = !doubleIt;
        }
        return sum % 10 == 0;
    }

    /**
     * Yaygın yazılışlardan herhangi biriyle Türkiye telefon numarası ("0532 123 45 67",
     * "+90 (312) 555-1234", "5321234567"). Ulusal numara 2, 3, 4, 5 ya da 850 ile
     * başlayan on hane olmalıdır.
     */
    public static boolean phoneTr(String value) {
        if (value == null) {
            return false;
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.startsWith("90") && digits.length() == 12) {
            digits = digits.substring(2);
        } else if (digits.startsWith("0") && digits.length() == 11) {
            digits = digits.substring(1);
        }
        if (digits.length() != 10) {
            return false;
        }
        char first = digits.charAt(0);
        return first == '2' || first == '3' || first == '4' || first == '5' || digits.startsWith("850");
    }

    private static boolean allDigits(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
