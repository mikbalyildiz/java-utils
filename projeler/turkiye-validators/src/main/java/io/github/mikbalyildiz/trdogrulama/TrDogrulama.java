package io.github.mikbalyildiz.trdogrulama;

import java.math.BigInteger;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Türkiye'ye özgü numaraları doğrulayan ve düzenleyen yardımcı metotlar.
 * (Helper methods that validate and normalise numbers specific to Türkiye.)
 *
 * <p>Anotasyonlar bu sınıfı kullanır; Bean Validation olmadan da doğrudan çağrılabilir.
 * (The annotations use this class; it can also be called directly without Bean Validation.)
 *
 * <p>{@code null} hiçbir metotta hata fırlatmaz, yalnızca geçersiz sayılır.
 * (No method throws on {@code null}; it is simply treated as invalid.)
 */
public final class TrDogrulama {

    private static final Pattern BOSLUK = Pattern.compile("[\\s\\-().]");

    private TrDogrulama() {
    }

    /**
     * T.C. kimlik numarasını resmî algoritmayla kontrol eder.
     * (Checks a Turkish national identity number with the official algorithm.)
     *
     * <p>11 hane olmalı, ilk hane 0 olamaz. 10. hane tek ve çift sıralı hanelerden,
     * 11. hane ilk 10 hanenin toplamından hesaplanır.
     * (It must have 11 digits and cannot start with 0. The 10th digit comes from the
     * odd and even positioned digits, the 11th from the sum of the first ten.)
     */
    public static boolean tcknGecerliMi(String deger) {
        if (deger == null || deger.length() != 11 || !sadeceRakam(deger) || deger.charAt(0) == '0') {
            return false;
        }
        int[] d = rakamlar(deger);
        int tek = d[0] + d[2] + d[4] + d[6] + d[8];
        int cift = d[1] + d[3] + d[5] + d[7];
        // Java'da % negatif sonuç verebilir; Math.floorMod her zaman 0-9 döndürür.
        // (In Java % can be negative; Math.floorMod always returns 0-9.)
        int onuncu = Math.floorMod(tek * 7 - cift, 10);
        int toplam = 0;
        for (int i = 0; i < 10; i++) {
            toplam += d[i];
        }
        return d[9] == onuncu && d[10] == toplam % 10;
    }

    /**
     * Vergi kimlik numarasını (10 hane) Gelir İdaresi'nin algoritmasıyla kontrol eder.
     * (Checks a 10 digit tax identification number with the Revenue Administration's algorithm.)
     */
    public static boolean vknGecerliMi(String deger) {
        if (deger == null || deger.length() != 10 || !sadeceRakam(deger)) {
            return false;
        }
        int[] d = rakamlar(deger);
        int toplam = 0;
        for (int i = 0; i < 9; i++) {
            int gecici = (d[i] + 9 - i) % 10;
            int v = (gecici * (1 << (9 - i))) % 9;
            // Sonuç 0 çıkarsa ve basamak 0 değilse 9 sayılır.
            // (A result of 0 counts as 9 unless the shifted digit itself is 0.)
            if (gecici != 0 && v == 0) {
                v = 9;
            }
            toplam += v;
        }
        return d[9] == (10 - toplam % 10) % 10;
    }

    /**
     * IBAN'ı uluslararası mod-97 kuralıyla kontrol eder. Boşluklar yok sayılır.
     * (Checks an IBAN with the international mod-97 rule. Spaces are ignored.)
     *
     * @param sadeceTurkiye {@code true} ise yalnızca 26 karakterlik TR IBAN'ları kabul edilir
     *                      (when {@code true}, only 26 character TR IBANs are accepted)
     */
    public static boolean ibanGecerliMi(String deger, boolean sadeceTurkiye) {
        if (deger == null) {
            return false;
        }
        String iban = BOSLUK.matcher(deger).replaceAll("").toUpperCase(java.util.Locale.ROOT);
        if (iban.length() < 15 || iban.length() > 34 || !iban.matches("[A-Z]{2}\\d{2}[A-Z0-9]+")) {
            return false;
        }
        if (sadeceTurkiye && !(iban.startsWith("TR") && iban.length() == 26 && sadeceRakam(iban.substring(2)))) {
            return false;
        }
        // İlk dört karakter sona alınır, harfler 10-35 arası sayılara çevrilir.
        // (The first four characters move to the end and letters become numbers 10-35.)
        String duzen = iban.substring(4) + iban.substring(0, 4);
        StringBuilder sayi = new StringBuilder(duzen.length() * 2);
        for (char c : duzen.toCharArray()) {
            sayi.append(Character.isDigit(c) ? String.valueOf(c) : String.valueOf(c - 'A' + 10));
        }
        return new BigInteger(sayi.toString()).mod(BigInteger.valueOf(97)).intValue() == 1;
    }

    /**
     * Türkiye telefon numarasını {@code +905321234567} biçimine getirir.
     * (Normalises a Turkish phone number to the {@code +905321234567} form.)
     *
     * <p>"0532 123 45 67", "+90 (532) 123-45-67" ve "5321234567" aynı sonucu verir.
     * Geçersizse boş döner.
     * ("0532 123 45 67", "+90 (532) 123-45-67" and "5321234567" all give the same result.
     * Returns empty when invalid.)
     */
    public static Optional<String> telefonDuzenle(String deger) {
        if (deger == null) {
            return Optional.empty();
        }
        String s = BOSLUK.matcher(deger).replaceAll("");
        if (s.startsWith("+90")) {
            s = s.substring(3);
        } else if (s.startsWith("0090")) {
            s = s.substring(4);
        } else if (s.startsWith("0")) {
            s = s.substring(1);
        }
        // Ulusal numara 10 hanedir: alan kodu 2, 3, 4 ile, cep 5 ile, 850 hatları 8 ile başlar.
        // (The national number has 10 digits: area codes start with 2, 3 or 4, mobiles with 5,
        // and 850 lines with 8.)
        if (s.length() != 10 || !sadeceRakam(s) || "23458".indexOf(s.charAt(0)) < 0) {
            return Optional.empty();
        }
        return Optional.of("+90" + s);
    }

    /**
     * Numaranın cep telefonu (5xx) olup olmadığını söyler.
     * (Tells whether the number is a mobile phone (5xx).)
     */
    public static boolean cepTelefonuMu(String deger) {
        return telefonDuzenle(deger).map(t -> t.charAt(3) == '5').orElse(false);
    }

    /**
     * Araç plakasını kontrol eder: il kodu 01-81, ardından harf ve rakam grubu.
     * (Checks a vehicle plate: a province code 01-81 followed by a letter and digit group.)
     *
     * <p>Kabul edilen düzenler (Accepted patterns):
     * 1 harf + 4-5 rakam, 2 harf + 3-4 rakam, 3 harf + 2-3 rakam.
     * Boşluklar isteğe bağlıdır, küçük harf kabul edilir.
     * (1 letter + 4-5 digits, 2 letters + 3-4 digits, 3 letters + 2-3 digits.
     * Spaces are optional and lower case is accepted.)
     */
    public static boolean plakaGecerliMi(String deger) {
        if (deger == null) {
            return false;
        }
        String p = deger.replace(" ", "").toUpperCase(java.util.Locale.ROOT);
        var m = Pattern.compile("(\\d{2})([A-Z]{1,3})(\\d{2,5})").matcher(p);
        if (!m.matches()) {
            return false;
        }
        int il = Integer.parseInt(m.group(1));
        int harf = m.group(2).length();
        int rakam = m.group(3).length();
        boolean duzen = (harf == 1 && rakam >= 4) || (harf == 2 && rakam >= 3 && rakam <= 4)
                || (harf == 3 && rakam <= 3);
        return il >= 1 && il <= 81 && duzen;
    }

    private static boolean sadeceRakam(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return !s.isEmpty();
    }

    private static int[] rakamlar(String s) {
        int[] d = new int[s.length()];
        for (int i = 0; i < d.length; i++) {
            d[i] = s.charAt(i) - '0';
        }
        return d;
    }
}
