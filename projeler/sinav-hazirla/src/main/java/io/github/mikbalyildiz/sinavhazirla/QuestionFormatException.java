package io.github.mikbalyildiz.sinavhazirla;

/** Raised when the question bank does not follow the expected format. */
public class QuestionFormatException extends RuntimeException {

    private final int line;

    public QuestionFormatException(int line, String message) {
        super("line " + line + ": " + message);
        this.line = line;
    }

    public int line() {
        return line;
    }
}
