package com.github.somprasongd.jthaismartcard;

import com.github.somprasongd.jthaismartcard.codec.Tis620;
import com.github.somprasongd.jthaismartcard.model.NhsoInfo;
import com.github.somprasongd.jthaismartcard.model.PersonalInfo;
import com.github.somprasongd.jthaismartcard.transport.ApduResponse;
import com.github.somprasongd.jthaismartcard.transport.CardSession;
import com.github.somprasongd.jthaismartcard.transport.PcscTerminalSource;
import com.github.somprasongd.jthaismartcard.transport.ReaderTerminal;
import com.github.somprasongd.jthaismartcard.transport.TerminalSource;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Reads a Thai national ID card.
 *
 * <pre>{@code
 * ThaiIdCardReader reader = new ThaiIdCardReader();
 * PersonalInfo info = reader.read();
 * }</pre>
 *
 * <p>Every method that talks to a reader or card throws {@link CardReadException} when it fails
 * and {@link NoCardException} when there is no card to read; a failed read never returns a
 * half-filled object. The card is always released, also on failure. The class holds no state, so
 * one instance can be shared, but a card can be read by one thread at a time.</p>
 *
 * <p>The library never logs data read from the card.</p>
 */
public final class ThaiIdCardReader {

    private static final Logger LOG = Logger.getLogger(ThaiIdCardReader.class.getName());

    /** A response is at most 256 bytes, so a longer {@code 61 xx} chain means a faulty card. */
    private static final int MAX_GET_RESPONSE = 16;

    private final TerminalSource source;

    /**
     * Reads through the PC/SC readers of this computer.
     */
    public ThaiIdCardReader() {
        this(new PcscTerminalSource());
    }

    /**
     * @param source where the readers come from; use a fake in tests
     */
    public ThaiIdCardReader(TerminalSource source) {
        this.source = Objects.requireNonNull(source, "source");
    }

    /**
     * @return the names of all readers, readers that hold a card first; each group keeps the
     *         order in which the system lists them
     * @throws CardReadException if the readers cannot be listed
     */
    public List<String> getTerminalNames() {
        List<String> withCard = new ArrayList<String>();
        List<String> empty = new ArrayList<String>();
        for (ReaderTerminal terminal : source.list()) {
            if (hasCard(terminal)) {
                withCard.add(terminal.getName());
            } else {
                empty.add(terminal.getName());
            }
        }
        withCard.addAll(empty);
        return withCard;
    }

    /**
     * @return the name of the first reader that holds a card, or {@code null} if none does
     * @throws CardReadException if the readers cannot be listed
     */
    public String getFirstTerminalNameWithCard() {
        ReaderTerminal terminal = findFirstWithCard();
        return terminal == null ? null : terminal.getName();
    }

    /**
     * Reads everything, from the first reader that holds a card.
     *
     * @return the data of the card, never {@code null}
     * @throws NoCardException   if no reader holds a card
     * @throws CardReadException if the read fails
     */
    public PersonalInfo read() {
        return read((String) null, ReadOptions.defaults());
    }

    /**
     * Reads from the first reader that holds a card.
     *
     * @param options what to read
     * @return the data of the card, never {@code null}
     * @throws NoCardException   if no reader holds a card
     * @throws CardReadException if the read fails
     */
    public PersonalInfo read(ReadOptions options) {
        return read((String) null, options);
    }

    /**
     * Reads from a named reader.
     *
     * @param terminalName the name of the reader; {@code null} or empty for the first reader that holds a card
     * @param options      what to read
     * @return the data of the card, never {@code null}
     * @throws NoCardException   if there is no such reader or it holds no card
     * @throws CardReadException if the read fails
     */
    public PersonalInfo read(String terminalName, ReadOptions options) {
        ReaderTerminal terminal;
        if (terminalName == null || terminalName.isEmpty()) {
            terminal = findFirstWithCard();
            if (terminal == null) {
                throw new NoCardException("No card reader holds a card");
            }
        } else {
            terminal = findByName(terminalName);
            if (terminal == null) {
                throw new NoCardException("No card reader named '" + terminalName + "'");
            }
        }
        return readFrom(terminal, options);
    }

    /**
     * Reads from a given reader.
     *
     * @param terminal the reader
     * @param options  what to read
     * @return the data of the card, never {@code null}
     * @throws NoCardException   if the reader holds no card
     * @throws CardReadException if the read fails
     */
    public PersonalInfo readFrom(ReaderTerminal terminal, ReadOptions options) {
        Objects.requireNonNull(terminal, "terminal");
        Objects.requireNonNull(options, "options");
        try (CardSession session = terminal.connect()) {
            return readCard(session, options);
        }
    }

    private PersonalInfo readCard(CardSession session, ReadOptions options) {
        PersonalInfo info = new PersonalInfo();

        boolean old = options.isLegacyCardDetection() && isSelected(session.transmit(CardLayout.SELECT_OLD_MOI));
        info.setOldCard(old);
        info.setCardType(old ? PersonalInfo.CARD_ST_DP66_B : PersonalInfo.CARD_JCOP_31);

        select(session, CardLayout.SELECT_MOI, "the MOI applet");
        fill(session, old ? CardLayout.OLD_PERSONAL : CardLayout.PERSONAL, info, options.isPicture());

        // Old cards have neither the ADM nor the NHSO applet.
        if (!old) {
            if (options.isLaserId()) {
                info.setLaserId(readLaserId(session));
            }
            if (options.isNhso()) {
                info.setNhsoInfo(readNhso(session));
            }
        }
        LOG.fine("Card read completed");
        return info;
    }

    /** The laser ID is optional: a card without it yields {@code null}. */
    private String readLaserId(CardSession session) {
        if (!isSelected(session.transmit(CardLayout.SELECT_ADM))) {
            LOG.fine("The card has no ADM applet; no laser ID");
            return null;
        }
        ApduResponse response = session.transmit(CardLayout.READ_LASER_ID);
        if (!response.isSuccess()) {
            LOG.log(Level.FINE, "The card did not give a laser ID, status {0}", Integer.toHexString(response.getSw()));
            return null;
        }
        return Tis620.decodeTrimmed(response.getData());
    }

    /** The NHSO applet is optional: a card without it yields {@code null}. */
    private NhsoInfo readNhso(CardSession session) {
        if (!isSelected(session.transmit(CardLayout.SELECT_NHSO))) {
            LOG.fine("The card has no NHSO applet");
            return null;
        }
        NhsoInfo nhso = new NhsoInfo();
        fill(session, CardLayout.NHSO, nhso, true);
        return nhso;
    }

    private static <B> void fill(CardSession session, List<CardLayout.Field<B>> fields, B bean, boolean withPicture) {
        for (CardLayout.Field<B> field : fields) {
            if (field.photo && !withPicture) {
                continue;
            }
            ByteArrayOutputStream data = new ByteArrayOutputStream();
            for (byte[] command : field.commands) {
                byte[] part = transmitData(session, command, field.name);
                data.write(part, 0, part.length);
            }
            field.setter.set(bean, data.toByteArray());
        }
    }

    /**
     * Sends a read command and returns its data. A {@code 61 xx} answer ("xx more bytes
     * available") is followed by GET RESPONSE; anything but {@code 90 00} in the end is an error.
     */
    private static byte[] transmitData(CardSession session, byte[] command, String what) {
        ApduResponse response = session.transmit(command);
        ByteArrayOutputStream data = new ByteArrayOutputStream();
        byte[] part = response.getData();
        data.write(part, 0, part.length);
        int rounds = 0;
        while (response.getSw1() == 0x61) {
            if (++rounds > MAX_GET_RESPONSE) {
                throw new CardReadException("The card kept announcing more data while reading " + what);
            }
            response = session.transmit(new byte[]{
                CardLayout.GET_RESPONSE_CLA, CardLayout.GET_RESPONSE_INS, 0x00, 0x00, (byte) response.getSw2()});
            part = response.getData();
            data.write(part, 0, part.length);
        }
        if (!response.isSuccess()) {
            throw new CardReadException(
                    String.format("The card answered status %04X while reading %s", response.getSw(), what));
        }
        return data.toByteArray();
    }

    private static void select(CardSession session, byte[] command, String what) {
        ApduResponse response = session.transmit(command);
        if (!isSelected(response)) {
            throw new CardReadException(
                    String.format("The card answered status %04X when selecting %s; is this a Thai ID card?",
                            response.getSw(), what));
        }
    }

    /** A selection succeeds with {@code 90 00}, or with {@code 61 xx} (response data available). */
    private static boolean isSelected(ApduResponse response) {
        return response.isSuccess() || response.getSw1() == 0x61;
    }

    private ReaderTerminal findFirstWithCard() {
        for (ReaderTerminal terminal : source.list()) {
            if (hasCard(terminal)) {
                return terminal;
            }
        }
        return null;
    }

    private ReaderTerminal findByName(String name) {
        for (ReaderTerminal terminal : source.list()) {
            if (name.equals(terminal.getName())) {
                return terminal;
            }
        }
        return null;
    }

    /** One misbehaving reader must not hide the others. */
    private static boolean hasCard(ReaderTerminal terminal) {
        try {
            return terminal.isCardPresent();
        } catch (CardReadException e) {
            LOG.log(Level.FINE, "Cannot query a card reader; treating it as empty", e);
            return false;
        }
    }
}
