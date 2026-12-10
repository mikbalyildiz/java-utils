package io.github.mikbalyildiz.jsonarac;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A deliberately small path language, a subset of what jq accepts:
 *
 * <ul>
 *   <li>{@code .} – the whole document</li>
 *   <li>{@code .ad} – object member</li>
 *   <li>{@code ["tam ad"]} – object member whose name is not a plain identifier</li>
 *   <li>{@code [2]}, {@code [-1]} – array element, negative indices count from the end</li>
 *   <li>{@code [*]} – every element of an array (or every value of an object)</li>
 * </ul>
 *
 * Steps chain freely, e.g. {@code .ogrenciler[*].notlar[0]}. Paths that lead
 * nowhere simply produce no results rather than failing.
 */
public final class JsonQuery {

    /** Thrown for a syntactically invalid path expression. */
    public static class QueryException extends RuntimeException {
        public QueryException(String message) {
            super(message);
        }
    }

    private sealed interface Step permits Member, Index, Wildcard {
    }

    private record Member(String name) implements Step {
    }

    private record Index(int index) implements Step {
    }

    private record Wildcard() implements Step {
    }

    private JsonQuery() {
    }

    /** Evaluates {@code path} against {@code root} and returns every match in document order. */
    public static List<Object> evaluate(Object root, String path) {
        List<Object> current = new ArrayList<>();
        current.add(root);
        for (Step step : compile(path)) {
            List<Object> next = new ArrayList<>();
            for (Object value : current) {
                apply(step, value, next);
            }
            current = next;
        }
        return current;
    }

    private static void apply(Step step, Object value, List<Object> out) {
        if (step instanceof Member m) {
            if (value instanceof Map<?, ?> map && map.containsKey(m.name())) {
                out.add(map.get(m.name()));
            }
        } else if (step instanceof Index ix) {
            if (value instanceof List<?> list) {
                int i = ix.index() < 0 ? list.size() + ix.index() : ix.index();
                if (i >= 0 && i < list.size()) {
                    out.add(list.get(i));
                }
            }
        } else if (value instanceof List<?> list) {
            out.addAll(list);
        } else if (value instanceof Map<?, ?> map) {
            out.addAll(map.values());
        }
    }

    private static List<Step> compile(String path) {
        String p = path.trim();
        if (p.isEmpty()) {
            throw new QueryException("boş yol ifadesi");
        }
        if (p.charAt(0) != '.' && p.charAt(0) != '[') {
            throw new QueryException("yol '.' veya '[' ile başlamalı: " + path);
        }
        List<Step> steps = new ArrayList<>();
        int i = 0;
        while (i < p.length()) {
            char c = p.charAt(i);
            if (c == '.') {
                int start = ++i;
                while (i < p.length() && p.charAt(i) != '.' && p.charAt(i) != '[') {
                    i++;
                }
                String name = p.substring(start, i);
                if (!name.isEmpty()) {
                    steps.add(new Member(name));
                } else if (i < p.length() && p.charAt(i) == '.') {
                    throw new QueryException("art arda iki nokta: " + path);
                }
            } else if (c == '[') {
                int close = p.indexOf(']', i);
                if (close < 0) {
                    throw new QueryException("kapanmamış '[': " + path);
                }
                String inner = p.substring(i + 1, close).trim();
                if (inner.length() >= 2 && inner.startsWith("\"") && inner.endsWith("\"")) {
                    steps.add(new Member(inner.substring(1, inner.length() - 1)));
                } else if (inner.equals("*")) {
                    steps.add(new Wildcard());
                } else {
                    try {
                        steps.add(new Index(Integer.parseInt(inner)));
                    } catch (NumberFormatException e) {
                        throw new QueryException("geçersiz dizin '" + inner + "': " + path);
                    }
                }
                i = close + 1;
            } else {
                throw new QueryException("beklenmeyen karakter '" + c + "': " + path);
            }
        }
        return steps;
    }
}
