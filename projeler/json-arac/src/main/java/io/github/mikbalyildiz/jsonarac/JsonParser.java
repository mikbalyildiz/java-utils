package io.github.mikbalyildiz.jsonarac;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A strict RFC 8259 JSON parser.
 *
 * <p>Values map onto plain Java types: objects become {@link LinkedHashMap}
 * (key order is preserved), arrays become {@link ArrayList}, strings become
 * {@link String}, numbers become {@link JsonNumber}, booleans become
 * {@link Boolean} and {@code null} stays {@code null}.
 */
public final class JsonParser {

    private final String src;
    private int pos;

    private JsonParser(String src) {
        this.src = src;
    }

    /** Parses a complete JSON text. Trailing non-whitespace content is an error. */
    public static Object parse(String text) {
        JsonParser p = new JsonParser(text);
        // Tolerate a UTF-8 byte order mark, which some editors still emit.
        if (text.startsWith("﻿")) {
            p.pos = 1;
        }
        p.skipWhitespace();
        Object value = p.readValue();
        p.skipWhitespace();
        if (p.pos < p.src.length()) {
            throw p.error("belge bittikten sonra beklenmeyen karakter " + p.describeCurrent());
        }
        return value;
    }

    private Object readValue() {
        if (pos >= src.length()) {
            throw error("beklenmeyen dosya sonu, bir değer bekleniyordu");
        }
        char c = src.charAt(pos);
        switch (c) {
            case '{':
                return readObject();
            case '[':
                return readArray();
            case '"':
                return readString();
            case 't':
                return readLiteral("true", Boolean.TRUE);
            case 'f':
                return readLiteral("false", Boolean.FALSE);
            case 'n':
                return readLiteral("null", null);
            default:
                if (c == '-' || (c >= '0' && c <= '9')) {
                    return readNumber();
                }
                throw error("beklenmeyen karakter " + describeCurrent() + ", bir değer bekleniyordu");
        }
    }

    private Map<String, Object> readObject() {
        Map<String, Object> object = new LinkedHashMap<>();
        pos++; // '{'
        skipWhitespace();
        if (peek() == '}') {
            pos++;
            return object;
        }
        while (true) {
            skipWhitespace();
            if (peek() != '"') {
                throw error("anahtar için '\"' bekleniyordu, bulunan " + describeCurrent());
            }
            String key = readString();
            skipWhitespace();
            expect(':');
            skipWhitespace();
            object.put(key, readValue());
            skipWhitespace();
            char c = peek();
            if (c == ',') {
                pos++;
            } else if (c == '}') {
                pos++;
                return object;
            } else {
                throw error("',' veya '}' bekleniyordu, bulunan " + describeCurrent());
            }
        }
    }

    private List<Object> readArray() {
        List<Object> array = new ArrayList<>();
        pos++; // '['
        skipWhitespace();
        if (peek() == ']') {
            pos++;
            return array;
        }
        while (true) {
            skipWhitespace();
            array.add(readValue());
            skipWhitespace();
            char c = peek();
            if (c == ',') {
                pos++;
            } else if (c == ']') {
                pos++;
                return array;
            } else {
                throw error("',' veya ']' bekleniyordu, bulunan " + describeCurrent());
            }
        }
    }

    private String readString() {
        pos++; // opening quote
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (pos >= src.length()) {
                throw error("kapanmamış metin (string)");
            }
            char c = src.charAt(pos);
            if (c == '"') {
                pos++;
                return sb.toString();
            }
            if (c < 0x20) {
                throw error("metin içinde kaçışsız kontrol karakteri (U+" + String.format("%04X", (int) c) + ")");
            }
            if (c != '\\') {
                sb.append(c);
                pos++;
                continue;
            }
            pos++;
            if (pos >= src.length()) {
                throw error("kapanmamış metin (string)");
            }
            char e = src.charAt(pos);
            switch (e) {
                case '"' -> sb.append('"');
                case '\\' -> sb.append('\\');
                case '/' -> sb.append('/');
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case 'n' -> sb.append('\n');
                case 'r' -> sb.append('\r');
                case 't' -> sb.append('\t');
                case 'u' -> {
                    sb.append(readHex4());
                    continue; // readHex4 already advanced past the digits
                }
                default -> throw error("geçersiz kaçış dizisi '\\" + e + "'");
            }
            pos++;
        }
    }

    /** Reads the four hex digits after {@code \\u}; {@code pos} points at the 'u'. */
    private char readHex4() {
        int start = pos + 1;
        if (start + 4 > src.length()) {
            throw error("eksik \\u kaçışı, dört onaltılık rakam bekleniyordu");
        }
        int value = 0;
        for (int i = start; i < start + 4; i++) {
            int digit = Character.digit(src.charAt(i), 16);
            if (digit < 0) {
                pos = i;
                throw error("\\u kaçışında geçersiz onaltılık rakam " + describeCurrent());
            }
            value = value * 16 + digit;
        }
        pos = start + 4;
        // Surrogate pairs arrive as two consecutive escapes and simply concatenate
        // into the right UTF-16 sequence, so no special handling is required.
        return (char) value;
    }

    private JsonNumber readNumber() {
        int start = pos;
        if (peek() == '-') {
            pos++;
        }
        if (peek() == '0') {
            pos++;
            if (isDigit(peek())) {
                throw error("sayılarda baştaki sıfıra izin verilmez");
            }
        } else if (isDigit(peek())) {
            while (isDigit(peek())) {
                pos++;
            }
        } else {
            throw error("'-' işaretinden sonra rakam bekleniyordu");
        }
        if (peek() == '.') {
            pos++;
            if (!isDigit(peek())) {
                throw error("ondalık noktadan sonra rakam bekleniyordu");
            }
            while (isDigit(peek())) {
                pos++;
            }
        }
        if (peek() == 'e' || peek() == 'E') {
            pos++;
            if (peek() == '+' || peek() == '-') {
                pos++;
            }
            if (!isDigit(peek())) {
                throw error("üs kısmında rakam bekleniyordu");
            }
            while (isDigit(peek())) {
                pos++;
            }
        }
        return new JsonNumber(src.substring(start, pos));
    }

    private Object readLiteral(String word, Object value) {
        if (!src.startsWith(word, pos)) {
            throw error("geçersiz sözcük, '" + word + "' bekleniyordu");
        }
        pos += word.length();
        return value;
    }

    private void expect(char c) {
        if (peek() != c) {
            throw error("'" + c + "' bekleniyordu, bulunan " + describeCurrent());
        }
        pos++;
    }

    private void skipWhitespace() {
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos++;
            } else {
                break;
            }
        }
    }

    /** Returns the current character, or NUL at end of input. */
    private char peek() {
        return pos < src.length() ? src.charAt(pos) : '\0';
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private String describeCurrent() {
        return pos >= src.length() ? "dosya sonu" : "'" + src.charAt(pos) + "'";
    }

    /** Builds an exception pointing at the current position. */
    private JsonParseException error(String message) {
        int line = 1;
        int lineStart = 0;
        int limit = Math.min(pos, src.length());
        for (int i = 0; i < limit; i++) {
            if (src.charAt(i) == '\n') {
                line++;
                lineStart = i + 1;
            }
        }
        int lineEnd = src.indexOf('\n', lineStart);
        if (lineEnd < 0) {
            lineEnd = src.length();
        }
        String sourceLine = src.substring(lineStart, lineEnd).replace("\r", "");
        return new JsonParseException(message, line, limit - lineStart + 1, sourceLine);
    }
}
