package com.github.somprasongd.jthaismartcard;

/**
 * There is no reader with a card to read: no reader is connected, the named reader does not
 * exist, or the reader is empty.
 */
public class NoCardException extends CardReadException {

    private static final long serialVersionUID = 1L;

    public NoCardException(String message) {
        super(message);
    }

    public NoCardException(String message, Throwable cause) {
        super(message, cause);
    }
}
