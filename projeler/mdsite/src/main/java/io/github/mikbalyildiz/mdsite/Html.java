package io.github.mikbalyildiz.mdsite;

import java.text.Normalizer;
import java.util.Locale;

/** Small helpers for producing safe HTML and URL-friendly names. */
public final class Html {

    private Html() {
    }

    /** Escapes text so it can be placed inside an element or a quoted attribute. */
    public static String escape(String text) {
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '&' -> out.append("&amp;");
                case '<' -> out.append("&lt;");
                case '>' -> out.append("&gt;");
                case '"' -> out.append("&quot;");
                case '\'' -> out.append("&#39;");
                default -> out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * Turns arbitrary text into a lowercase, ASCII-only slug. Turkish letters are
     * mapped by hand because the dotless i does not decompose under NFD.
     */
    public static String slugify(String text) {
        String lower = text.toLowerCase(Locale.forLanguageTag("tr"))
                .replace('ı', 'i').replace('ğ', 'g').replace('ş', 's')
                .replace('ç', 'c').replace('ö', 'o').replace('ü', 'u');
        String ascii = Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String slug = ascii.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-+|-+$)", "");
        return slug.isEmpty() ? "sayfa" : slug;
    }
}
