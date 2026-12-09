package com.github.somprasongd.jthaismartcard.transport;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.somprasongd.jthaismartcard.CardReadException;
import com.github.somprasongd.jthaismartcard.NoCardException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.smartcardio.ATR;
import javax.smartcardio.Card;
import javax.smartcardio.CardChannel;
import javax.smartcardio.CardException;
import javax.smartcardio.CardNotPresentException;
import javax.smartcardio.CardTerminal;
import javax.smartcardio.CommandAPDU;
import javax.smartcardio.ResponseAPDU;
import org.junit.jupiter.api.Test;

/** Drives the PC/SC adapter with scripted {@code javax.smartcardio} objects; no reader is used. */
class PcscTerminalSourceTest {

    /** Records every call made on the card, in order. */
    private static final class ScriptedCard extends Card {

        final List<String> events = new ArrayList<String>();
        boolean exclusiveFails;
        boolean endExclusiveFails;
        boolean transmitFails;
        boolean disconnectFails;

        @Override
        public ATR getATR() {
            return null;
        }

        @Override
        public String getProtocol() {
            return "T=1";
        }

        @Override
        public CardChannel getBasicChannel() {
            return new CardChannel() {
                @Override
                public Card getCard() {
                    return ScriptedCard.this;
                }

                @Override
                public int getChannelNumber() {
                    return 0;
                }

                @Override
                public ResponseAPDU transmit(CommandAPDU command) throws CardException {
                    events.add("transmit");
                    if (transmitFails) {
                        throw new CardException("reader removed");
                    }
                    return new ResponseAPDU(new byte[]{1, 2, 3, (byte) 0x90, 0x00});
                }

                @Override
                public int transmit(ByteBuffer command, ByteBuffer response) {
                    throw new UnsupportedOperationException();
                }

                @Override
                public void close() {
                }
            };
        }

        @Override
        public CardChannel openLogicalChannel() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void beginExclusive() throws CardException {
            events.add("beginExclusive");
            if (exclusiveFails) {
                throw new CardException("locked by another application");
            }
        }

        @Override
        public void endExclusive() throws CardException {
            events.add("endExclusive");
            if (endExclusiveFails) {
                throw new CardException("transaction lost");
            }
        }

        @Override
        public byte[] transmitControlCommand(int controlCode, byte[] command) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void disconnect(boolean reset) throws CardException {
            events.add("disconnect:" + reset);
            if (disconnectFails) {
                throw new CardException("already gone");
            }
        }
    }

    private static final class ScriptedTerminal extends CardTerminal {

        final ScriptedCard card;
        final boolean cardPresent;
        String requestedProtocol;

        ScriptedTerminal(ScriptedCard card, boolean cardPresent) {
            this.card = card;
            this.cardPresent = cardPresent;
        }

        @Override
        public String getName() {
            return "Scripted reader";
        }

        @Override
        public Card connect(String protocol) throws CardException {
            requestedProtocol = protocol;
            if (!cardPresent) {
                throw new CardNotPresentException("no card");
            }
            return card;
        }

        @Override
        public boolean isCardPresent() {
            return cardPresent;
        }

        @Override
        public boolean waitForCardPresent(long timeout) {
            return cardPresent;
        }

        @Override
        public boolean waitForCardAbsent(long timeout) {
            return !cardPresent;
        }
    }

    @Test
    void takesTheCardExclusivelyAndReleasesItInOrder() {
        ScriptedCard card = new ScriptedCard();
        ScriptedTerminal terminal = new ScriptedTerminal(card, true);

        try (CardSession session = PcscTerminalSource.wrap(terminal).connect()) {
            ApduResponse response = session.transmit(new byte[]{0, (byte) 0xA4, 4, 0, 0});
            assertEquals(0x9000, response.getSw());
            assertTrue(response.isSuccess());
            assertArrayEquals(new byte[]{1, 2, 3}, response.getData());
        }

        assertEquals("*", terminal.requestedProtocol);
        assertEquals(Arrays.asList("beginExclusive", "transmit", "endExclusive", "disconnect:true"), card.events);
    }

    @Test
    void closingTwiceReleasesOnce() {
        ScriptedCard card = new ScriptedCard();
        CardSession session = PcscTerminalSource.wrap(new ScriptedTerminal(card, true)).connect();

        session.close();
        session.close();

        assertEquals(Arrays.asList("beginExclusive", "endExclusive", "disconnect:true"), card.events);
    }

    @Test
    void readsWithoutTheLockWhenTheReaderRefusesIt() {
        ScriptedCard card = new ScriptedCard();
        card.exclusiveFails = true;

        try (CardSession session = PcscTerminalSource.wrap(new ScriptedTerminal(card, true)).connect()) {
            assertTrue(session.transmit(new byte[]{0, (byte) 0xA4, 4, 0, 0}).isSuccess());
        }

        // endExclusive must not be called for a lock that was never taken
        assertEquals(Arrays.asList("beginExclusive", "transmit", "disconnect:true"), card.events);
    }

    @Test
    void stillDisconnectsWhenReleasingTheLockFails() {
        ScriptedCard card = new ScriptedCard();
        card.endExclusiveFails = true;

        PcscTerminalSource.wrap(new ScriptedTerminal(card, true)).connect().close();

        assertEquals(Arrays.asList("beginExclusive", "endExclusive", "disconnect:true"), card.events);
    }

    @Test
    void closeNeverThrowsEvenIfDisconnectFails() {
        ScriptedCard card = new ScriptedCard();
        card.disconnectFails = true;

        PcscTerminalSource.wrap(new ScriptedTerminal(card, true)).connect().close();
    }

    @Test
    void aTransmitFailureIsACardReadExceptionAndTheCardCanStillBeReleased() {
        ScriptedCard card = new ScriptedCard();
        card.transmitFails = true;
        CardSession session = PcscTerminalSource.wrap(new ScriptedTerminal(card, true)).connect();

        CardReadException e = assertThrows(CardReadException.class, () -> session.transmit(new byte[]{0, 0, 0, 0}));
        session.close();

        assertTrue(e.getCause() instanceof CardException);
        assertTrue(card.events.contains("disconnect:true"));
    }

    @Test
    void aMalformedCommandIsACardReadException() {
        CardSession session = PcscTerminalSource.wrap(new ScriptedTerminal(new ScriptedCard(), true)).connect();

        assertThrows(CardReadException.class, () -> session.transmit(new byte[]{1, 2}));
        session.close();
    }

    @Test
    void transmittingAfterCloseIsRefused() {
        CardSession session = PcscTerminalSource.wrap(new ScriptedTerminal(new ScriptedCard(), true)).connect();
        session.close();

        assertThrows(IllegalStateException.class, () -> session.transmit(new byte[]{0, (byte) 0xA4, 4, 0, 0}));
    }

    @Test
    void anEmptyReaderIsNoCard() {
        ReaderTerminal terminal = PcscTerminalSource.wrap(new ScriptedTerminal(new ScriptedCard(), false));

        assertFalse(terminal.isCardPresent());
        assertThrows(NoCardException.class, terminal::connect);
    }

    @Test
    void exposesTheNameOfTheReader() {
        assertEquals("Scripted reader", PcscTerminalSource.wrap(new ScriptedTerminal(new ScriptedCard(), true)).getName());
    }

    @Test
    void recognisesTheNoReadersErrorAnywhereInTheCauseChain() {
        CardException noReaders = new CardException("list() failed",
                new RuntimeException("sun.security.smartcardio.PCSCException: SCARD_E_NO_READERS_AVAILABLE"));
        CardException noService = new CardException("list() failed",
                new RuntimeException("sun.security.smartcardio.PCSCException: SCARD_E_NO_SERVICE"));

        assertTrue(PcscTerminalSource.isNoReaders(noReaders));
        assertFalse(PcscTerminalSource.isNoReaders(noService));
        assertFalse(PcscTerminalSource.isNoReaders(new CardException("list() failed")));
    }

    @Test
    void pointsJavaAtTheMacOsFrameworkOnlyOnMacWhenNothingIsConfigured() {
        String framework = "/System/Library/Frameworks/PCSC.framework/Versions/Current/PCSC";
        assertEquals(framework, PcscTerminalSource.macOsLibraryToSet("Mac OS X", null));
        assertEquals(framework, PcscTerminalSource.macOsLibraryToSet("macOS", " "));
        assertEquals(null, PcscTerminalSource.macOsLibraryToSet("Mac OS X", "/custom/libpcsc"));
        assertEquals(null, PcscTerminalSource.macOsLibraryToSet("Windows 11", null));
        assertEquals(null, PcscTerminalSource.macOsLibraryToSet("Linux", null));
        assertEquals(null, PcscTerminalSource.macOsLibraryToSet(null, null));
    }

    @Test
    void theJdkFactoryWithoutReadersIsReportedAsUnavailable() {
        assertTrue(PcscTerminalSource.isUnavailable("None"));
        assertFalse(PcscTerminalSource.isUnavailable("PC/SC"));
        assertFalse(PcscTerminalSource.isUnavailable(null));
    }
}
