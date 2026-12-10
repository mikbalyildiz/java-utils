package io.github.mikbalyildiz.mdsite;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A deliberately small Markdown renderer. It covers the constructs most people
 * use in blog posts and documentation pages, and always escapes raw HTML so
 * that the output is safe to publish.
 */
public final class Markdown {

    private static final Pattern HEADING = Pattern.compile("^(#{1,6})\\s+(.*?)\\s*#*\\s*$");
    private static final Pattern RULE = Pattern.compile("^ {0,3}([-*_])(\\s*\\1){2,}\\s*$");
    private static final Pattern FENCE = Pattern.compile("^ {0,3}(`{3,}|~{3,})\\s*([\\w+#.-]*).*$");
    private static final Pattern BULLET = Pattern.compile("^ {0,3}[-*+]\\s+(.*)$");
    private static final Pattern ORDERED = Pattern.compile("^ {0,3}(\\d{1,9})[.)]\\s+(.*)$");
    private static final Pattern TABLE_SEPARATOR =
            Pattern.compile("^\\s*\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)*\\|?\\s*$");

    private Markdown() {
    }

    /** Renders a complete Markdown document to an HTML fragment. */
    public static String render(String markdown) {
        List<String> lines = List.of(markdown.replace("\r\n", "\n").replace('\r', '\n')
                .replace("\t", "    ").split("\n", -1));
        StringBuilder out = new StringBuilder();
        renderBlocks(lines, out);
        return out.toString();
    }

    private static void renderBlocks(List<String> lines, StringBuilder out) {
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i);
            if (line.isBlank()) {
                i++;
                continue;
            }
            Matcher m;
            if ((m = FENCE.matcher(line)).matches()) {
                i = renderFence(lines, i, m.group(1), m.group(2), out);
            } else if ((m = HEADING.matcher(line)).matches()) {
                int level = m.group(1).length();
                out.append("<h").append(level).append(" id=\"").append(Html.slugify(m.group(2))).append("\">")
                        .append(inline(m.group(2))).append("</h").append(level).append(">\n");
                i++;
            } else if (RULE.matcher(line).matches()) {
                out.append("<hr>\n");
                i++;
            } else if (line.stripLeading().startsWith(">")) {
                i = renderQuote(lines, i, out);
            } else if (BULLET.matcher(line).matches() || ORDERED.matcher(line).matches()) {
                i = renderList(lines, i, out);
            } else if (isTableStart(lines, i)) {
                i = renderTable(lines, i, out);
            } else {
                i = renderParagraph(lines, i, out);
            }
        }
    }

    private static int renderFence(List<String> lines, int start, String marker, String lang, StringBuilder out) {
        StringBuilder code = new StringBuilder();
        int i = start + 1;
        while (i < lines.size() && !lines.get(i).strip().startsWith(marker)) {
            code.append(lines.get(i)).append('\n');
            i++;
        }
        out.append("<pre><code");
        if (!lang.isEmpty()) {
            out.append(" class=\"language-").append(Html.escape(lang)).append('"');
        }
        out.append('>').append(Html.escape(code.toString())).append("</code></pre>\n");
        return Math.min(i + 1, lines.size());
    }

    private static int renderQuote(List<String> lines, int start, StringBuilder out) {
        List<String> inner = new ArrayList<>();
        int i = start;
        while (i < lines.size() && !lines.get(i).isBlank()) {
            String stripped = lines.get(i).stripLeading();
            if (stripped.startsWith(">")) {
                stripped = stripped.substring(1);
                inner.add(stripped.startsWith(" ") ? stripped.substring(1) : stripped);
            } else {
                inner.add(stripped); // lazy continuation line
            }
            i++;
        }
        out.append("<blockquote>\n");
        renderBlocks(inner, out);
        out.append("</blockquote>\n");
        return i;
    }

    private static int renderList(List<String> lines, int start, StringBuilder out) {
        boolean ordered = ORDERED.matcher(lines.get(start)).matches();
        Matcher first = (ordered ? ORDERED : BULLET).matcher(lines.get(start));
        first.matches();
        if (ordered && !first.group(1).equals("1")) {
            out.append("<ol start=\"").append(Integer.parseInt(first.group(1))).append("\">\n");
        } else {
            out.append(ordered ? "<ol>\n" : "<ul>\n");
        }

        int i = start;
        while (i < lines.size()) {
            Matcher item = (ordered ? ORDERED : BULLET).matcher(lines.get(i));
            if (!item.matches()) {
                break;
            }
            List<String> content = new ArrayList<>();
            content.add(item.group(ordered ? 2 : 1));
            i++;
            // Gather continuation lines: indented text, or lazy text right after the item.
            while (i < lines.size()) {
                String next = lines.get(i);
                if (next.isBlank()) {
                    if (i + 1 < lines.size() && indentOf(lines.get(i + 1)) >= 2) {
                        content.add("");
                        i++;
                        continue;
                    }
                    break;
                }
                if (indentOf(next) >= 2) {
                    content.add(next.substring(Math.min(indentOf(next), 4)));
                } else if (!isBlockStart(next)) {
                    content.add(next.strip());
                } else {
                    break;
                }
                i++;
            }
            StringBuilder body = new StringBuilder();
            renderBlocks(content, body);
            out.append("<li>").append(unwrapSingleParagraph(body.toString())).append("</li>\n");
            // A blank line between items keeps the list going.
            if (i + 1 < lines.size() && lines.get(i).isBlank()
                    && (ordered ? ORDERED : BULLET).matcher(lines.get(i + 1)).matches()) {
                i++;
            }
        }
        out.append(ordered ? "</ol>\n" : "</ul>\n");
        return i;
    }

    private static String unwrapSingleParagraph(String html) {
        String trimmed = html.strip();
        if (trimmed.startsWith("<p>") && trimmed.indexOf("<p>", 3) < 0 && trimmed.endsWith("</p>")) {
            return trimmed.substring(3, trimmed.length() - 4);
        }
        if (trimmed.startsWith("<p>")) {
            int end = trimmed.indexOf("</p>");
            String rest = trimmed.substring(end + 4).strip();
            if (rest.startsWith("<ul>") || rest.startsWith("<ol")) {
                return trimmed.substring(3, end) + "\n" + rest;
            }
        }
        return trimmed;
    }

    private static boolean isTableStart(List<String> lines, int i) {
        return lines.get(i).contains("|") && i + 1 < lines.size()
                && lines.get(i + 1).contains("-") && TABLE_SEPARATOR.matcher(lines.get(i + 1)).matches();
    }

    private static int renderTable(List<String> lines, int start, StringBuilder out) {
        List<String> header = splitRow(lines.get(start));
        List<String> separators = splitRow(lines.get(start + 1));
        String[] align = new String[header.size()];
        for (int c = 0; c < align.length && c < separators.size(); c++) {
            String s = separators.get(c);
            boolean left = s.startsWith(":");
            boolean right = s.endsWith(":");
            align[c] = left && right ? "center" : right ? "right" : left ? "left" : null;
        }
        out.append("<table>\n<thead>\n<tr>");
        for (int c = 0; c < header.size(); c++) {
            out.append(cell("th", align[c], header.get(c)));
        }
        out.append("</tr>\n</thead>\n<tbody>\n");
        int i = start + 2;
        while (i < lines.size() && !lines.get(i).isBlank() && lines.get(i).contains("|")) {
            List<String> row = splitRow(lines.get(i));
            out.append("<tr>");
            for (int c = 0; c < header.size(); c++) {
                out.append(cell("td", align[c], c < row.size() ? row.get(c) : ""));
            }
            out.append("</tr>\n");
            i++;
        }
        out.append("</tbody>\n</table>\n");
        return i;
    }

    private static String cell(String tag, String align, String text) {
        String style = align == null ? "" : " style=\"text-align:" + align + "\"";
        return "<" + tag + style + ">" + inline(text) + "</" + tag + ">";
    }

    private static List<String> splitRow(String row) {
        String s = row.strip();
        if (s.startsWith("|")) {
            s = s.substring(1);
        }
        if (s.endsWith("|") && !s.endsWith("\\|")) {
            s = s.substring(0, s.length() - 1);
        }
        List<String> cells = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length() && s.charAt(i + 1) == '|') {
                current.append('|');
                i++;
            } else if (c == '|') {
                cells.add(current.toString().strip());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        cells.add(current.toString().strip());
        return cells;
    }

    private static int renderParagraph(List<String> lines, int start, StringBuilder out) {
        StringBuilder text = new StringBuilder();
        int i = start;
        while (i < lines.size() && !lines.get(i).isBlank() && (i == start || !isBlockStart(lines.get(i)))) {
            if (text.length() > 0) {
                text.append('\n');
            }
            text.append(lines.get(i).strip());
            i++;
        }
        out.append("<p>").append(inline(text.toString())).append("</p>\n");
        return i;
    }

    private static boolean isBlockStart(String line) {
        return HEADING.matcher(line).matches() || RULE.matcher(line).matches() || FENCE.matcher(line).matches()
                || line.stripLeading().startsWith(">") || BULLET.matcher(line).matches()
                || ORDERED.matcher(line).matches();
    }

    private static int indentOf(String line) {
        int n = 0;
        while (n < line.length() && line.charAt(n) == ' ') {
            n++;
        }
        return n;
    }

    /** Renders inline Markdown: code spans, links, images, emphasis and escapes. */
    public static String inline(String text) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        int n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < n && isPunctuation(text.charAt(i + 1))) {
                out.append(Html.escape(String.valueOf(text.charAt(i + 1))));
                i += 2;
            } else if (c == '`') {
                int run = runLength(text, i, '`');
                String fence = "`".repeat(run);
                int close = text.indexOf(fence, i + run);
                if (close < 0) {
                    out.append(fence);
                    i += run;
                } else {
                    String code = text.substring(i + run, close).replace('\n', ' ');
                    if (code.length() > 2 && code.startsWith(" ") && code.endsWith(" ")) {
                        code = code.substring(1, code.length() - 1);
                    }
                    out.append("<code>").append(Html.escape(code)).append("</code>");
                    i = close + run;
                }
            } else if ((c == '!' && i + 1 < n && text.charAt(i + 1) == '[') || c == '[') {
                int consumed = renderLink(text, i, out);
                if (consumed > 0) {
                    i += consumed;
                } else {
                    out.append(c);
                    i++;
                }
            } else if (c == '*' || c == '_') {
                int consumed = renderEmphasis(text, i, out);
                if (consumed > 0) {
                    i += consumed;
                } else {
                    int run = runLength(text, i, c);
                    out.append(String.valueOf(c).repeat(run));
                    i += run;
                }
            } else if (c == '\n') {
                boolean hardBreak = out.length() >= 2 && text.charAt(i - 1) == ' ' && i >= 2 && text.charAt(i - 2) == ' ';
                out.append(hardBreak ? "<br>\n" : "\n");
                i++;
            } else {
                out.append(Html.escape(String.valueOf(c)));
                i++;
            }
        }
        return out.toString();
    }

    /** Returns the number of characters consumed, or 0 if no link starts here. */
    private static int renderLink(String text, int start, StringBuilder out) {
        boolean image = text.charAt(start) == '!';
        int open = image ? start + 1 : start;
        int depth = 0;
        int close = -1;
        for (int j = open; j < text.length(); j++) {
            char c = text.charAt(j);
            if (c == '\\') {
                j++;
            } else if (c == '[') {
                depth++;
            } else if (c == ']' && --depth == 0) {
                close = j;
                break;
            }
        }
        if (close < 0 || close + 1 >= text.length() || text.charAt(close + 1) != '(') {
            return 0;
        }
        int end = text.indexOf(')', close + 2);
        if (end < 0) {
            return 0;
        }
        String label = text.substring(open + 1, close);
        String target = text.substring(close + 2, end).strip();
        String title = null;
        Matcher titled = Pattern.compile("^(\\S+)\\s+\"(.*)\"$").matcher(target);
        if (titled.matches()) {
            target = titled.group(1);
            title = titled.group(2);
        }
        String url = Html.escape(safeUrl(target));
        String titleAttr = title == null ? "" : " title=\"" + Html.escape(title) + "\"";
        if (image) {
            out.append("<img src=\"").append(url).append("\" alt=\"").append(Html.escape(label))
                    .append('"').append(titleAttr).append(" loading=\"lazy\">");
        } else {
            out.append("<a href=\"").append(url).append('"').append(titleAttr).append('>')
                    .append(inline(label)).append("</a>");
        }
        return end + 1 - start;
    }

    /** Neutralises script URLs and points relative Markdown links at the generated HTML. */
    static String safeUrl(String url) {
        String lower = url.toLowerCase(Locale.ROOT).replaceAll("\\s", "");
        if (lower.startsWith("javascript:") || lower.startsWith("vbscript:") || lower.startsWith("data:text")) {
            return "#";
        }
        if (!lower.contains("://") && !lower.startsWith("mailto:")) {
            return url.replaceFirst("\\.md(#.*)?$", ".html$1");
        }
        return url;
    }

    private static int renderEmphasis(String text, int start, StringBuilder out) {
        char marker = text.charAt(start);
        int run = Math.min(runLength(text, start, marker), 3);
        if (marker == '_' && start > 0 && Character.isLetterOrDigit(text.charAt(start - 1))) {
            return 0; // intra-word underscores such as snake_case stay literal
        }
        if (start + run >= text.length() || Character.isWhitespace(text.charAt(start + run))) {
            return 0;
        }
        String delimiter = String.valueOf(marker).repeat(run);
        int close = findCloser(text, start + run, delimiter);
        if (close < 0) {
            return 0;
        }
        String inner = inline(text.substring(start + run, close));
        switch (run) {
            case 1 -> out.append("<em>").append(inner).append("</em>");
            case 2 -> out.append("<strong>").append(inner).append("</strong>");
            default -> out.append("<strong><em>").append(inner).append("</em></strong>");
        }
        return close + run - start;
    }

    private static int findCloser(String text, int from, String delimiter) {
        char marker = delimiter.charAt(0);
        int j = from;
        while (j < text.length()) {
            char c = text.charAt(j);
            if (c == '\\') {
                j += 2;
                continue;
            }
            if (c == '`') {
                int run = runLength(text, j, '`');
                int close = text.indexOf("`".repeat(run), j + run);
                j = close < 0 ? j + run : close + run;
                continue;
            }
            if (c == marker) {
                int run = runLength(text, j, marker);
                boolean leftOk = !Character.isWhitespace(text.charAt(j - 1));
                boolean rightOk = marker != '_' || j + run >= text.length()
                        || !Character.isLetterOrDigit(text.charAt(j + run));
                if (run == delimiter.length() && leftOk && rightOk) {
                    return j;
                }
                if (delimiter.length() == 1 && run == 3 && leftOk) {
                    return j + 2; // "*a **b***": close the outer emphasis after the inner strong
                }
                j += run;
                continue;
            }
            j++;
        }
        return -1;
    }

    private static int runLength(String text, int start, char c) {
        int j = start;
        while (j < text.length() && text.charAt(j) == c) {
            j++;
        }
        return j - start;
    }

    private static boolean isPunctuation(char c) {
        return "\\`*_{}[]()#+-.!|<>\"'~".indexOf(c) >= 0;
    }
}
