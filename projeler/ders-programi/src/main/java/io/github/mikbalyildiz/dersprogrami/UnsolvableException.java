package io.github.mikbalyildiz.dersprogrami;

/** Thrown when no timetable satisfies every constraint of a configuration. */
public class UnsolvableException extends Exception {

    public UnsolvableException(String message) {
        super(message);
    }
}
