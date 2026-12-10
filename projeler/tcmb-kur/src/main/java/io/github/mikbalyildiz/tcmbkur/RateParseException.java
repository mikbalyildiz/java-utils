package io.github.mikbalyildiz.tcmbkur;

/** Thrown when a bulletin document cannot be read or does not match the TCMB format. */
public class RateParseException extends Exception {

    public RateParseException(String message) {
        super(message);
    }

    public RateParseException(String message, Throwable cause) {
        super(message, cause);
    }
}
