package io.github.mikbalyildiz.mdsite;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A single Markdown source file, split into its front matter and body.
 *
 * @param path  output path relative to the site root, using forward slashes (e.g. {@code notlar/giris.html})
 * @param title page title
 * @param date  publication date; pages without a date are treated as static pages, not posts
 * @param tags  tags declared in the front matter
 * @param body  Markdown body without the front matter
 */
public record Page(String path, String title, LocalDate date, List<String> tags, String body) {

    /** Returns true when the page has a date and should appear in the post index. */
    public boolean isPost() {
        return date != null;
    }

    /**
     * Parses a Markdown document. Front matter is optional and must sit between two
     * {@code ---} lines at the very top of the file, one {@code key: value} pair per line.
     */
    public static Page parse(String path, String source) {
        String text = source.replace("\r\n", "\n");
        if (text.startsWith("﻿")) {
            text = text.substring(1);
        }
        Map<String, String> meta = new LinkedHashMap<>();
        if (text.startsWith("---\n")) {
            int end = text.indexOf("\n---", 3);
            if (end >= 0) {
                for (String line : text.substring(4, end).split("\n")) {
                    int colon = line.indexOf(':');
                    if (colon > 0) {
                        meta.put(line.substring(0, colon).strip().toLowerCase(), unquote(line.substring(colon + 1).strip()));
                    }
                }
                int bodyStart = text.indexOf('\n', end + 4);
                text = bodyStart < 0 ? "" : text.substring(bodyStart + 1);
            }
        }

        String title = meta.get("title");
        if (title == null || title.isEmpty()) {
            title = firstHeading(text);
        }
        if (title == null) {
            String name = path.substring(path.lastIndexOf('/') + 1).replaceFirst("\\.[^.]+$", "");
            title = name.isEmpty() ? "Sayfa" : Character.toUpperCase(name.charAt(0)) + name.substring(1).replace('-', ' ');
        }
        return new Page(path, title, parseDate(meta.get("date")), parseTags(meta.get("tags")), text);
    }

    private static String firstHeading(String body) {
        for (String line : body.split("\n")) {
            if (line.startsWith("# ")) {
                return line.substring(2).strip();
            }
        }
        return null;
    }

    private static LocalDate parseDate(String value) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value.length() > 10 ? value.substring(0, 10) : value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Geçersiz tarih (YYYY-AA-GG bekleniyor): " + value, e);
        }
    }

    private static List<String> parseTags(String value) {
        List<String> tags = new ArrayList<>();
        if (value == null) {
            return tags;
        }
        String list = value.strip();
        if (list.startsWith("[") && list.endsWith("]")) {
            list = list.substring(1, list.length() - 1);
        }
        for (String tag : list.split(",")) {
            String t = unquote(tag.strip());
            if (!t.isEmpty() && !tags.contains(t)) {
                tags.add(t);
            }
        }
        return List.copyOf(tags);
    }

    private static String unquote(String value) {
        if (value.length() >= 2 && (value.startsWith("\"") && value.endsWith("\"")
                || value.startsWith("'") && value.endsWith("'"))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
