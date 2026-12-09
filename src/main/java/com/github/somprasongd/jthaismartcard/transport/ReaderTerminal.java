package com.github.somprasongd.jthaismartcard.transport;

import com.github.somprasongd.jthaismartcard.CardReadException;

/**
 * A card reader. This is the seam between the library and {@code javax.smartcardio}: tests and
 * other backends implement it.
 */
public interface ReaderTerminal {

    /**
     * @return the name of the reader
     */
    String getName();

    /**
     * @return {@code true} if a card is in the reader
     * @throws CardReadException if the reader cannot be queried
     */
    boolean isCardPresent();

    /**
     * Connects to the card in the reader.
     *
     * @return the open session; the caller must close it
     * @throws com.github.somprasongd.jthaismartcard.NoCardException if there is no card in the reader
     * @throws CardReadException                                     if the connection fails
     */
    CardSession connect();
}
