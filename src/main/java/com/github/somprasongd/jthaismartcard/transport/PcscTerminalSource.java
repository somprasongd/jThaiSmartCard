package com.github.somprasongd.jthaismartcard.transport;

import com.github.somprasongd.jthaismartcard.CardReadException;
import com.github.somprasongd.jthaismartcard.NoCardException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.smartcardio.Card;
import javax.smartcardio.CardChannel;
import javax.smartcardio.CardException;
import javax.smartcardio.CardNotPresentException;
import javax.smartcardio.CardTerminal;
import javax.smartcardio.CommandAPDU;
import javax.smartcardio.ResponseAPDU;
import javax.smartcardio.TerminalFactory;

/**
 * The real card readers, through {@code javax.smartcardio} (PC/SC).
 */
public final class PcscTerminalSource implements TerminalSource {

    private static final Logger LOG = Logger.getLogger(PcscTerminalSource.class.getName());

    private final TerminalFactory factory;

    /**
     * Uses the default {@link TerminalFactory}, looked up at every call.
     */
    public PcscTerminalSource() {
        this(null);
    }

    /**
     * @param factory the factory to use, or {@code null} for the default factory
     */
    public PcscTerminalSource(TerminalFactory factory) {
        this.factory = factory;
    }

    /**
     * Adapts a {@code javax.smartcardio} terminal.
     *
     * @param terminal the terminal
     * @return the same terminal as a {@link ReaderTerminal}
     */
    public static ReaderTerminal wrap(CardTerminal terminal) {
        return new PcscTerminal(terminal);
    }

    @Override
    public List<ReaderTerminal> list() {
        try {
            TerminalFactory f = factory != null ? factory : TerminalFactory.getDefault();
            List<CardTerminal> terminals = f.terminals().list();
            List<ReaderTerminal> result = new ArrayList<ReaderTerminal>(terminals.size());
            for (CardTerminal terminal : terminals) {
                result.add(new PcscTerminal(terminal));
            }
            return result;
        } catch (CardException e) {
            if (isNoReaders(e)) {
                return Collections.emptyList();
            }
            throw new CardReadException("Cannot list the card readers", e);
        }
    }

    /** {@code javax.smartcardio} reports "no reader plugged in" as an exception. */
    static boolean isNoReaders(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            String message = t.getMessage();
            if (message != null && message.contains("SCARD_E_NO_READERS_AVAILABLE")) {
                return true;
            }
        }
        return false;
    }

    private static final class PcscTerminal implements ReaderTerminal {

        private final CardTerminal terminal;

        PcscTerminal(CardTerminal terminal) {
            this.terminal = terminal;
        }

        @Override
        public String getName() {
            return terminal.getName();
        }

        @Override
        public boolean isCardPresent() {
            try {
                return terminal.isCardPresent();
            } catch (CardException e) {
                throw new CardReadException("Cannot query the card reader " + terminal.getName(), e);
            }
        }

        @Override
        public CardSession connect() {
            Card card;
            try {
                card = terminal.connect("*");
            } catch (CardNotPresentException e) {
                throw new NoCardException("No card in the reader " + terminal.getName(), e);
            } catch (CardException e) {
                throw new CardReadException("Cannot connect to the card in the reader " + terminal.getName(), e);
            }
            return PcscSession.open(card);
        }
    }

    /** One card connection; package-private so that tests can drive it with a fake card. */
    static final class PcscSession implements CardSession {

        private final Card card;
        private final boolean exclusive;
        private boolean closed;

        private PcscSession(Card card, boolean exclusive) {
            this.card = card;
            this.exclusive = exclusive;
        }

        /**
         * Takes the card exclusively, so that no other application interleaves commands with the
         * read. If the reader refuses, the session still works without the lock.
         */
        static PcscSession open(Card card) {
            boolean exclusive = false;
            try {
                card.beginExclusive();
                exclusive = true;
            } catch (CardException | RuntimeException e) {
                LOG.log(Level.FINE, "Exclusive access to the card is not available; reading without it", e);
            }
            return new PcscSession(card, exclusive);
        }

        @Override
        public ApduResponse transmit(byte[] command) {
            if (closed) {
                throw new IllegalStateException("The card session is closed");
            }
            try {
                CardChannel channel = card.getBasicChannel();
                ResponseAPDU response = channel.transmit(new CommandAPDU(command));
                return new ApduResponse(response.getSW(), response.getData());
            } catch (CardException | IllegalArgumentException e) {
                throw new CardReadException("Communication with the card failed", e);
            }
        }

        @Override
        public void close() {
            if (closed) {
                return;
            }
            closed = true;
            if (exclusive) {
                try {
                    card.endExclusive();
                } catch (CardException | RuntimeException e) {
                    LOG.log(Level.FINE, "Could not release exclusive access to the card", e);
                }
            }
            try {
                // Reset the card, as the library always did after a read.
                card.disconnect(true);
            } catch (CardException | RuntimeException e) {
                LOG.log(Level.FINE, "Could not disconnect from the card", e);
            }
        }
    }
}
