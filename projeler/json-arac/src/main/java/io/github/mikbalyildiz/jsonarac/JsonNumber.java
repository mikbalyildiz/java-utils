package io.github.mikbalyildiz.jsonarac;

import java.math.BigDecimal;

/**
 * A JSON number kept in its original textual form.
 *
 * <p>Holding on to the source lexeme means that formatting a document never
 * changes {@code 1.50} into {@code 1.5} or {@code 1e3} into {@code 1000.0}.
 */
public record JsonNumber(String text) {

    /** Returns the exact numeric value. */
    public BigDecimal toBigDecimal() {
        return new BigDecimal(text);
    }

    @Override
    public String toString() {
        return text;
    }
}
