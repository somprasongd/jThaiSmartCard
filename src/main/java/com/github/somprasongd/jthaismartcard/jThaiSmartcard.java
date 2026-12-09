package com.github.somprasongd.jthaismartcard;

import com.github.somprasongd.jthaismartcard.model.PersonalInfo;
import com.github.somprasongd.jthaismartcard.transport.PcscTerminalSource;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.smartcardio.CardTerminal;

/**
 * The 1.x entry point, kept so that existing code keeps compiling. Unlike
 * {@link ThaiIdCardReader} it hides failures: every {@code read} method logs the problem and
 * returns {@code null}.
 *
 * @deprecated use {@link ThaiIdCardReader}, which reports failures with exceptions. Will be
 *             removed in 3.0.0.
 */
@Deprecated
public class jThaiSmartcard {

    private static final Logger LOG = Logger.getLogger(jThaiSmartcard.class.getName());

    private final ThaiIdCardReader reader;

    public jThaiSmartcard() {
        this(new ThaiIdCardReader());
    }

    jThaiSmartcard(ThaiIdCardReader reader) {
        this.reader = reader;
    }

    /**
     * @return the names of all readers, readers that hold a card first; empty if none or on failure
     */
    public List<String> getTerminalNames() {
        try {
            return reader.getTerminalNames();
        } catch (CardReadException e) {
            LOG.log(Level.SEVERE, "Cannot list the card readers", e);
            return new ArrayList<String>();
        }
    }

    /**
     * @return the name of the first reader that holds a card; {@code null} if none does or on failure
     */
    public String getPresentTerminalName() {
        try {
            return reader.getFirstTerminalNameWithCard();
        } catch (CardReadException e) {
            LOG.log(Level.SEVERE, "Cannot list the card readers", e);
            return null;
        }
    }

    /**
     * @return the card data, or {@code null} if there is no card or the read failed
     */
    public PersonalInfo read() {
        return read(true, true);
    }

    /**
     * @param withPicture read the photo
     * @param withNhso    read the NHSO data
     * @return the card data, or {@code null} if there is no card or the read failed
     */
    public PersonalInfo read(boolean withPicture, boolean withNhso) {
        return read((String) null, withPicture, withNhso);
    }

    /**
     * @param cardName    the name of the reader; {@code null} or empty for the first reader that holds a card
     * @param withPicture read the photo
     * @param withNhso    read the NHSO data
     * @return the card data, or {@code null} if there is no card or the read failed
     */
    public PersonalInfo read(String cardName, boolean withPicture, boolean withNhso) {
        try {
            return reader.read(cardName, options(withPicture, withNhso));
        } catch (NoCardException e) {
            LOG.info(e.getMessage());
            return null;
        } catch (CardReadException e) {
            LOG.log(Level.SEVERE, "Cannot read the card", e);
            return null;
        }
    }

    /**
     * @param cardTerminal the reader; {@code null} means there is no reader
     * @param withPicture  read the photo
     * @param withNhso     read the NHSO data
     * @return the card data, or {@code null} if there is no card or the read failed
     */
    public PersonalInfo read(CardTerminal cardTerminal, boolean withPicture, boolean withNhso) {
        if (cardTerminal == null) {
            LOG.info("No card terminal");
            return null;
        }
        try {
            return reader.readFrom(PcscTerminalSource.wrap(cardTerminal), options(withPicture, withNhso));
        } catch (NoCardException e) {
            LOG.info(e.getMessage());
            return null;
        } catch (CardReadException e) {
            LOG.log(Level.SEVERE, "Cannot read the card", e);
            return null;
        }
    }

    private static ReadOptions options(boolean withPicture, boolean withNhso) {
        return ReadOptions.defaults().withPicture(withPicture).withNhso(withNhso);
    }
}
