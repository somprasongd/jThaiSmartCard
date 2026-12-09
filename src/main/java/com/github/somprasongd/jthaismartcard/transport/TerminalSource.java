package com.github.somprasongd.jthaismartcard.transport;

import com.github.somprasongd.jthaismartcard.CardReadException;
import java.util.List;

/**
 * Lists the card readers that are connected.
 */
public interface TerminalSource {

    /**
     * @return all readers in a stable order; empty if there is none
     * @throws CardReadException if the PC/SC service cannot be used
     */
    List<ReaderTerminal> list();
}
