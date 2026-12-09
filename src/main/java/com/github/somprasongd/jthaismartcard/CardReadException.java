package com.github.somprasongd.jthaismartcard;

/**
 * A card could not be read: the reader failed, the card answered with an error status, or the
 * card is of an unexpected kind. The message never contains data read from the card.
 */
public class CardReadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public CardReadException(String message) {
        super(message);
    }

    public CardReadException(String message, Throwable cause) {
        super(message, cause);
    }
}
