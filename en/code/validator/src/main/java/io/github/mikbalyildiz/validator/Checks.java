package io.github.mikbalyildiz.validator;

/**
 * The plain checks behind the annotations, usable on their own:
 *
 * <pre>{@code
 * if (!Checks.tcKimlik(form.tcNo())) { ... }
 * }</pre>
 *
 * <p>Every method returns {@code false} for {@code null}.</p>
 */
public final class Checks {

    private static final java.util.regex.Pattern EMAIL = java.util.regex.Pattern.compile(
        "^[A-Za-z0-9._%+\\-]+@(?:[A-Za-z0-9](?:[A-Za-z0-9\\-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");

    private Checks() {
    }

    /**
     * Turkish national ID number: 11 digits, first not zero, digit 10 is
     * ((sum of odd positions) × 7 − (sum of even positions)) mod 10 and digit 11
     * is the sum of the first ten mod 10.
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

    /** Turkish company tax number (VKN): 10 digits with the GİB check digit. */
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

    /** Any IBAN that passes the ISO 13616 mod-97 check. Spaces are ignored. */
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

    /** A Turkish IBAN: TR followed by 24 digits, passing mod-97. */
    public static boolean ibanTr(String value) {
        if (value == null) {
            return false;
        }
        String iban = value.replace(" ", "").toUpperCase(java.util.Locale.ROOT);
        return iban.length() == 26 && iban.startsWith("TR") && allDigits(iban.substring(2)) && iban(iban);
    }

    /** Pragmatic e-mail check: local part, '@', dotted domain, TLD of two or more letters. */
    public static boolean email(String value) {
        return value != null && value.length() <= 254 && !value.contains("..") && EMAIL.matcher(value).matches();
    }

    /** The Luhn (mod 10) checksum used by card numbers. Spaces and dashes are ignored. */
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
     * Turkish phone number in any common notation ("0532 123 45 67",
     * "+90 (312) 555-1234", "5321234567"). The national number must be ten
     * digits starting with 2, 3, 4, 5 or 850.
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
