package io.github.mikbalyildiz.jsonarac;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

/** Serialises parsed values back to JSON text, either indented or compact. */
public final class JsonWriter {

    private JsonWriter() {
    }

    /** Pretty prints with the given number of spaces per level. */
    public static String pretty(Object value, int indent) {
        StringBuilder sb = new StringBuilder();
        write(sb, value, indent, 0);
        return sb.toString();
    }

    /** Produces the shortest form: no whitespace between tokens. */
    public static String compact(Object value) {
        StringBuilder sb = new StringBuilder();
        write(sb, value, -1, 0);
        return sb.toString();
    }

    /** {@code indent < 0} selects compact output. */
    private static void write(StringBuilder sb, Object value, int indent, int depth) {
        if (value instanceof Map<?, ?> map) {
            if (map.isEmpty()) {
                sb.append("{}");
                return;
            }
            sb.append('{');
            Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<?, ?> entry = it.next();
                newline(sb, indent, depth + 1);
                writeString(sb, (String) entry.getKey());
                sb.append(indent < 0 ? ":" : ": ");
                write(sb, entry.getValue(), indent, depth + 1);
                if (it.hasNext()) {
                    sb.append(',');
                }
            }
            newline(sb, indent, depth);
            sb.append('}');
        } else if (value instanceof List<?> list) {
            if (list.isEmpty()) {
                sb.append("[]");
                return;
            }
            sb.append('[');
            for (int i = 0; i < list.size(); i++) {
                newline(sb, indent, depth + 1);
                write(sb, list.get(i), indent, depth + 1);
                if (i < list.size() - 1) {
                    sb.append(',');
                }
            }
            newline(sb, indent, depth);
            sb.append(']');
        } else if (value instanceof String s) {
            writeString(sb, s);
        } else {
            // JsonNumber, Boolean and null all print as their plain text form.
            sb.append(value);
        }
    }

    private static void newline(StringBuilder sb, int indent, int depth) {
        if (indent >= 0) {
            sb.append('\n').append(" ".repeat(indent * depth));
        }
    }

    /** Writes a quoted string, escaping only what JSON requires. Non-ASCII text is kept as is. */
    static void writeString(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}
