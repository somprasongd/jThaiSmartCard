package com.github.somprasongd.jthaismartcard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.somprasongd.jthaismartcard.model.PersonalInfo;
import com.github.somprasongd.jthaismartcard.transport.ApduResponse;
import com.github.somprasongd.jthaismartcard.transport.CardSession;
import com.github.somprasongd.jthaismartcard.transport.ReaderTerminal;
import java.nio.ByteBuffer;
import java.util.Arrays;
import javax.smartcardio.ATR;
import javax.smartcardio.Card;
import javax.smartcardio.CardChannel;
import javax.smartcardio.CardException;
import javax.smartcardio.CardTerminal;
import javax.smartcardio.CommandAPDU;
import javax.smartcardio.ResponseAPDU;
import org.junit.jupiter.api.Test;

/** The deprecated 1.x entry point must keep working, and keep returning {@code null} on failure. */
@SuppressWarnings("deprecation")
class JThaiSmartcardLegacyTest {

    private static jThaiSmartcard legacyFor(ReaderTerminal... terminals) {
        return new jThaiSmartcard(new ThaiIdCardReader(new FakeTerminals(terminals)));
    }

    /** Presents a {@link ReaderTerminal} as a {@code javax.smartcardio} terminal. */
    private static CardTerminal asJavax(final ReaderTerminal terminal) {
        return new CardTerminal() {
            @Override
            public String getName() {
                return terminal.getName();
            }

            @Override
            public Card connect(String protocol) throws CardException {
                final CardSession session;
                try {
                    session = terminal.connect();
                } catch (CardReadException e) {
                    throw new CardException(e.getMessage(), e);
                }
                return new Card() {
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
                        final Card self = this;
                        return new CardChannel() {
                            @Override
                            public Card getCard() {
                                return self;
                            }

                            @Override
                            public int getChannelNumber() {
                                return 0;
                            }

                            @Override
                            public ResponseAPDU transmit(CommandAPDU command) {
                                ApduResponse r = session.transmit(command.getBytes());
                                byte[] data = r.getData();
                                byte[] full = Arrays.copyOf(data, data.length + 2);
                                full[data.length] = (byte) r.getSw1();
                                full[data.length + 1] = (byte) r.getSw2();
                                return new ResponseAPDU(full);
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
                    public void beginExclusive() {
                    }

                    @Override
                    public void endExclusive() {
                    }

                    @Override
                    public byte[] transmitControlCommand(int controlCode, byte[] command) {
                        throw new UnsupportedOperationException();
                    }

                    @Override
                    public void disconnect(boolean reset) {
                        session.close();
                    }
                };
            }

            @Override
            public boolean isCardPresent() {
                return terminal.isCardPresent();
            }

            @Override
            public boolean waitForCardPresent(long timeout) {
                return terminal.isCardPresent();
            }

            @Override
            public boolean waitForCardAbsent(long timeout) {
                return !terminal.isCardPresent();
            }
        };
    }

    @Test
    void readsLikeVersion1() {
        FakeCard card = FakeCard.current();

        PersonalInfo info = legacyFor(card.inReader("R")).read();

        assertNotNull(info);
        assertEquals(FakeCard.PID, info.getPid());
        assertEquals(1, card.closes);
    }

    @Test
    void noCardGivesNullInsteadOfAnException() {
        assertNull(legacyFor(FakeTerminals.emptyReader("R")).read());
        assertNull(legacyFor().read());
    }

    @Test
    void aFailedReadGivesNullAndReleasesTheCard() {
        FakeCard card = FakeCard.current();
        card.statusOverrides.put("80 B0 00 04", 0x6982);

        assertNull(legacyFor(card.inReader("R")).read());

        assertEquals(1, card.closes);
    }

    @Test
    void readsFromAJavaxTerminal() {
        FakeCard card = FakeCard.current();

        PersonalInfo info = legacyFor().read(asJavax(card.inReader("R")), false, false);

        assertNotNull(info);
        assertEquals(FakeCard.PID, info.getPid());
        assertNull(info.getFacesImage());
        assertNull(info.getNhsoInfo());
        assertEquals(1, card.closes);
    }

    @Test
    void aNullTerminalGivesNull() {
        assertNull(legacyFor().read((CardTerminal) null, true, true));
    }

    @Test
    void readsFromANamedReader() {
        FakeCard card = FakeCard.current();

        assertNotNull(legacyFor(FakeTerminals.emptyReader("A"), card.inReader("B")).read("B", true, true));
        assertNull(legacyFor(card.inReader("B")).read("missing", true, true));
    }

    @Test
    void listsReadersAndSurvivesFailure() {
        jThaiSmartcard working = legacyFor(FakeTerminals.emptyReader("A"), FakeCard.current().inReader("B"));
        assertEquals(Arrays.asList("B", "A"), working.getTerminalNames());
        assertEquals("B", working.getPresentTerminalName());

        jThaiSmartcard failing = new jThaiSmartcard(new ThaiIdCardReader(
                new FakeTerminals().failing(new CardReadException("no PC/SC service"))));
        assertTrue(failing.getTerminalNames().isEmpty());
        assertNull(failing.getPresentTerminalName());
    }

    @Test
    void presentTerminalIsNullWhenNoCardIsPresent() {
        assertNull(legacyFor(FakeTerminals.emptyReader("A")).getPresentTerminalName());
    }
}
