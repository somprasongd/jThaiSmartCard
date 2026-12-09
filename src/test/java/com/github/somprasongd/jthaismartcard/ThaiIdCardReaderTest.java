package com.github.somprasongd.jthaismartcard;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.somprasongd.jthaismartcard.format.PhotoScaler;
import com.github.somprasongd.jthaismartcard.model.NhsoInfo;
import com.github.somprasongd.jthaismartcard.model.PersonalInfo;
import org.junit.jupiter.api.Test;

class ThaiIdCardReaderTest {

    private static ThaiIdCardReader readerFor(FakeCard card) {
        return new ThaiIdCardReader(new FakeTerminals(card.inReader("Reader 1")));
    }

    @Test
    void readsEverythingFromACurrentCard() {
        FakeCard card = FakeCard.current();

        PersonalInfo info = readerFor(card).read();

        assertEquals(FakeCard.PID, info.getPid());
        assertEquals("นายสมชาย ใจดี", info.getThaiName().toString());
        assertEquals("นาย", info.getThaiName().getTitle());
        assertEquals("", info.getThaiName().getMidName());
        assertEquals("Mr. Somchai Jaidee", info.getEngName().toString());
        assertEquals(FakeCard.BOD, info.getBod());
        assertEquals("15 มกราคม 2540", info.getFormattedBod());
        assertEquals("1", info.getSex());
        assertEquals("ชาย", info.getSexDesc());
        assertEquals(FakeCard.ISSUE, info.getDateOfIssue());
        assertEquals(FakeCard.EXPIRY, info.getDateOfExpiry());
        assertEquals("99/9", info.getAddress().getHouseNo());
        assertEquals("4", info.getAddress().getMoo());
        assertEquals("สุขใจ", info.getAddress().getSoi());
        assertEquals("สุขุมวิท", info.getAddress().getRoad());
        assertEquals("บางนา", info.getAddress().getSubdistrict());
        assertEquals("บางนา", info.getAddress().getDistrict());
        assertEquals("สมุทรปราการ", info.getAddress().getProvince());
        assertEquals(FakeCard.LASER_ID, info.getLaserId());
        assertFalse(info.isOldCard());
        assertEquals(PersonalInfo.CARD_JCOP_31, info.getCardType());

        assertArrayEquals(card.jpeg, info.getFacesImage());
        assertNotNull(PhotoScaler.decode(info.getFacesImage()), "the photo must be a decodable JPEG");

        NhsoInfo nhso = info.getNhsoInfo();
        assertNotNull(nhso);
        assertEquals("ท", nhso.getMainRights());
        assertEquals("", nhso.getSubRights());
        assertEquals("โรงพยาบาลตัวอย่าง", nhso.getMainHospitalsName());
        assertEquals("1", nhso.getPaidType());
        assertEquals("25640101", nhso.getDateOfIssue());
        assertEquals("25721231", nhso.getDateOfExpiry());
        assertEquals("25640102", nhso.getUpdateDate());
        assertEquals("2", nhso.getChangeHospitalAmount());
    }

    @Test
    void releasesTheCardAfterASuccessfulRead() {
        FakeCard card = FakeCard.current();
        readerFor(card).read();
        assertEquals(1, card.connects);
        assertEquals(1, card.closes);
    }

    @Test
    void skipsThePhotoWhenNotRequested() {
        FakeCard card = FakeCard.current();

        PersonalInfo info = readerFor(card).read(ReadOptions.defaults().withPicture(false));

        assertNull(info.getFacesImage());
        assertEquals(0, card.photoReadCount());
        assertNotNull(info.getNhsoInfo());
    }

    @Test
    void readsThePhotoInTwentySixCommands() {
        FakeCard card = FakeCard.current();
        readerFor(card).read();
        assertEquals(26, card.photoReadCount());
    }

    @Test
    void skipsNhsoAndLaserIdWhenNotRequested() {
        FakeCard card = FakeCard.current();

        PersonalInfo info = readerFor(card).read(
                ReadOptions.defaults().withNhso(false).withLaserId(false).withPicture(false));

        assertNull(info.getNhsoInfo());
        assertNull(info.getLaserId());
        // select old, select MOI and the 8 personal fields: nothing else
        assertEquals(10, card.commands.size());
    }

    @Test
    void acceptsStatus61xxToASelection() {
        FakeCard card = FakeCard.current();
        card.selectAnswers61 = true;

        PersonalInfo info = readerFor(card).read();

        assertEquals(FakeCard.PID, info.getPid());
        assertEquals(FakeCard.LASER_ID, info.getLaserId());
        assertNotNull(info.getNhsoInfo());
    }

    @Test
    void followsStatus61xxWithGetResponse() {
        FakeCard card = FakeCard.current();
        card.readsNeedGetResponse = true;

        PersonalInfo info = readerFor(card).read();

        assertEquals(FakeCard.PID, info.getPid());
        assertEquals("นายสมชาย ใจดี", info.getThaiName().toString());
        assertArrayEquals(card.jpeg, info.getFacesImage());
    }

    @Test
    void readsAnOldCardWithTheOldFieldTable() {
        FakeCard card = FakeCard.old();

        PersonalInfo info = readerFor(card).read(ReadOptions.defaults().withPicture(false));

        assertTrue(info.isOldCard());
        assertEquals(PersonalInfo.CARD_ST_DP66_B, info.getCardType());
        assertEquals(FakeCard.PID, info.getPid());
        assertEquals("นายสมชาย ใจดี", info.getThaiName().toString());
        // An old card has neither the ADM nor the NHSO applet.
        assertNull(info.getLaserId());
        assertNull(info.getNhsoInfo());
        // The old table asks for 02 01 xx (the English name excepted).
        boolean askedPidTheOldWay = false;
        for (byte[] command : card.commands) {
            if (command.length == 7 && command[3] == 0x04 && command[2] == 0x00) {
                askedPidTheOldWay = command[5] == 0x01;
            }
        }
        assertTrue(askedPidTheOldWay);
    }

    @Test
    void canReadAnOldCardWithTheCurrentTable() {
        FakeCard card = FakeCard.old();

        PersonalInfo info = readerFor(card).read(ReadOptions.defaults().withLegacyCardDetection(false));

        assertFalse(info.isOldCard());
        assertEquals(PersonalInfo.CARD_JCOP_31, info.getCardType());
        assertEquals(FakeCard.PID, info.getPid());
    }

    @Test
    void aMissingNhsoAppletGivesNullNotAnError() {
        FakeCard card = FakeCard.current();
        card.hasNhso = false;

        PersonalInfo info = readerFor(card).read();

        assertNull(info.getNhsoInfo());
        assertEquals(FakeCard.PID, info.getPid());
    }

    @Test
    void aMissingAdmAppletGivesNoLaserId() {
        FakeCard card = FakeCard.current();
        card.hasAdm = false;

        PersonalInfo info = readerFor(card).read();

        assertNull(info.getLaserId());
        assertNotNull(info.getNhsoInfo());
    }

    @Test
    void aFailedSelectionOfTheMoiAppletIsAnErrorAndReleasesTheCard() {
        FakeCard card = FakeCard.current();
        card.statusOverrides.put("00 A4 04 00 08 A0 00 00 00 54 48 00 01", 0x6A82);

        CardReadException e = assertThrows(CardReadException.class, () -> readerFor(card).read());

        assertTrue(e.getMessage().contains("6A82"), e.getMessage());
        assertEquals(1, card.closes);
    }

    @Test
    void anErrorStatusWhileReadingAFieldIsAnErrorAndReleasesTheCard() {
        FakeCard card = FakeCard.current();
        card.statusOverrides.put("80 B0 00 11", 0x6982);

        CardReadException e = assertThrows(CardReadException.class, () -> readerFor(card).read());

        assertTrue(e.getMessage().contains("6982"), e.getMessage());
        assertTrue(e.getMessage().contains("thaiName"), e.getMessage());
        assertEquals(1, card.closes);
    }

    @Test
    void anErrorStatusWhileReadingThePhotoIsAnError() {
        FakeCard card = FakeCard.current();
        card.statusOverrides.put("80 B0 05 61", 0x6A82);

        CardReadException e = assertThrows(CardReadException.class, () -> readerFor(card).read());

        assertTrue(e.getMessage().contains("facesImage"), e.getMessage());
        assertEquals(1, card.closes);
    }

    @Test
    void aReaderFailureHalfWayIsPropagatedAndReleasesTheCard() {
        FakeCard card = FakeCard.current();
        card.failAfterCommands = 5;

        assertThrows(CardReadException.class, () -> readerFor(card).read());

        assertEquals(1, card.closes);
    }

    @Test
    void anEndlessChainOfStatus61IsAnError() {
        FakeCard card = FakeCard.current();
        card.statusOverrides.put("80 B0 00 04", 0x6101);
        card.statusOverrides.put("00 C0 00 00", 0x6101);

        CardReadException e = assertThrows(CardReadException.class, () -> readerFor(card).read());

        assertTrue(e.getMessage().contains("pid"), e.getMessage());
        assertEquals(1, card.closes);
    }

    @Test
    void readsFromTheNamedReader() {
        FakeCard card = FakeCard.current();
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals(
                FakeTerminals.emptyReader("Empty"), card.inReader("With card")));

        assertEquals(FakeCard.PID, reader.read("With card", ReadOptions.defaults()).getPid());
    }

    @Test
    void readsFromAGivenTerminalObject() {
        FakeCard card = FakeCard.current();

        PersonalInfo info = new ThaiIdCardReader(new FakeTerminals())
                .readFrom(card.inReader("direct"), ReadOptions.defaults().withPicture(false));

        assertEquals(FakeCard.PID, info.getPid());
    }

    @Test
    void aNullReaderNameMeansTheFirstReaderWithACard() {
        ThaiIdCardReader reader = readerFor(FakeCard.current());

        assertEquals(FakeCard.PID, reader.read(null, ReadOptions.defaults()).getPid());
        assertEquals(FakeCard.PID, reader.read("", ReadOptions.defaults()).getPid());
    }

    @Test
    void aBinarySexCodeIsNotLostAsPadding() {
        FakeCard card = FakeCard.current();
        card.moi[0x00E1] = 2;

        PersonalInfo info = readerFor(card).read(ReadOptions.defaults().withPicture(false));

        assertEquals("2", info.getSex());
        assertEquals("\u0e2b\u0e0d\u0e34\u0e07", info.getSexDesc());
    }

    @Test
    void anUnknownReaderNameIsNoCard() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals(FakeCard.current().inReader("A")));

        assertThrows(NoCardException.class, () -> reader.read("B", ReadOptions.defaults()));
    }

    @Test
    void anEmptyReaderIsNoCard() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals(FakeTerminals.emptyReader("A")));

        assertThrows(NoCardException.class, reader::read);
        assertThrows(NoCardException.class, () -> reader.read("A", ReadOptions.defaults()));
    }

    @Test
    void noReaderAtAllIsNoCard() {
        ThaiIdCardReader reader = new ThaiIdCardReader(new FakeTerminals());

        assertThrows(NoCardException.class, reader::read);
    }

    @Test
    void aFailureToListReadersIsACardReadException() {
        ThaiIdCardReader reader = new ThaiIdCardReader(
                new FakeTerminals().failing(new CardReadException("PC/SC service is not running")));

        assertThrows(CardReadException.class, reader::read);
        assertThrows(CardReadException.class, reader::getTerminalNames);
    }

    @Test
    void neverLogsDataFromTheCard() {
        java.util.logging.Logger logger = java.util.logging.Logger.getLogger("com.github.somprasongd.jthaismartcard");
        final StringBuilder logged = new StringBuilder();
        java.util.logging.Handler handler = new java.util.logging.Handler() {
            @Override
            public void publish(java.util.logging.LogRecord record) {
                logged.append(new java.util.logging.SimpleFormatter().format(record));
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };
        java.util.logging.Level oldLevel = logger.getLevel();
        handler.setLevel(java.util.logging.Level.ALL);
        logger.setLevel(java.util.logging.Level.ALL);
        logger.addHandler(handler);
        try {
            FakeCard card = FakeCard.current();
            card.hasAdm = false;
            readerFor(card).read();
        } finally {
            logger.removeHandler(handler);
            logger.setLevel(oldLevel);
        }
        assertFalse(logged.toString().contains(FakeCard.PID), logged.toString());
        assertFalse(logged.toString().contains("สมชาย"), logged.toString());
        assertFalse(logged.toString().contains(FakeCard.LASER_ID), logged.toString());
    }
}
