package com.github.somprasongd.jthaismartcard.transport;

import com.github.somprasongd.jthaismartcard.CardReadException;

/**
 * An open connection to one card. Always close it, preferably with try-with-resources; closing
 * releases the card and never throws.
 */
public interface CardSession extends AutoCloseable {

    /**
     * Sends one command to the card.
     *
     * @param command the complete APDU
     * @return the response
     * @throws CardReadException if the card or the reader cannot be reached
     */
    ApduResponse transmit(byte[] command);

    /**
     * Releases the card. Does not throw.
     */
    @Override
    void close();
}
