package io.github.mikbalyildiz.jsonarac;

/**
 * Raised when the input is not valid JSON. Carries a 1-based line and column
 * together with the offending source line, so the error can be shown with a caret.
 */
public class JsonParseException extends RuntimeException {

    private final int line;
    private final int column;
    private final String sourceLine;

    public JsonParseException(String message, int line, int column, String sourceLine) {
        super(message);
        this.line = line;
        this.column = column;
        this.sourceLine = sourceLine;
    }

    public int line() {
        return line;
    }

    public int column() {
        return column;
    }

    /**
     * Formats the error for humans, e.g.
     * <pre>
     * 3:14: beklenen ',' veya '}', bulunan '"'
     *   "ad": "Ali" "yas": 3
     *               ^
     * </pre>
     */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append(line).append(':').append(column).append(": ").append(getMessage()).append('\n');
        sb.append("  ").append(sourceLine).append('\n');
        sb.append("  ");
        // Mirror tabs so the caret lines up with the source on any terminal.
        for (int i = 0; i < column - 1 && i < sourceLine.length(); i++) {
            sb.append(sourceLine.charAt(i) == '\t' ? '\t' : ' ');
        }
        sb.append('^');
        return sb.toString();
    }
}
