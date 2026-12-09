package com.github.somprasongd.jthaismartcard;

import com.github.somprasongd.jthaismartcard.codec.Hex;
import com.github.somprasongd.jthaismartcard.transport.ApduResponse;
import com.github.somprasongd.jthaismartcard.transport.CardSession;
import com.github.somprasongd.jthaismartcard.transport.ReaderTerminal;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * An in-memory Thai ID card that answers the same APDUs as the real one. It holds only fictional
 * data: no real person's data is used anywhere in the tests, and no test touches a real reader.
 */
final class FakeCard {

    static final String PID = "1234567890123";
    static final String THAI_NAME = "นาย#สมชาย##ใจดี";
    static final String ENG_NAME = "Mr.#Somchai##Jaidee";
    static final String BOD = "25400115";
    static final String ISSUE = "25640101";
    static final String EXPIRY = "25720114";
    static final String ADDRESS = "99/9#หมู่ที่ 4#ซอยสุขใจ#ถนนสุขุมวิท#ตำบลบางนา#อำเภอบางนา#จังหวัดสมุทรปราการ";
    static final String LASER_ID = "ME0-1234567-12";

    private enum Applet { NONE, MOI, ADM, NHSO }

    final byte[] moi = new byte[0x2000];
    final byte[] nhso = new byte[0x200];
    byte[] laserResponse = TisEncoder.encode(LASER_ID);
    final byte[] jpeg;

    boolean oldCard;
    boolean hasAdm = true;
    boolean hasNhso = true;
    /** Answer every SELECT with {@code 61 10} instead of {@code 90 00}, as T=0 cards do. */
    boolean selectAnswers61;
    /** Answer every read with {@code 61 xx} and hand the data out on GET RESPONSE. */
    boolean readsNeedGetResponse;
    /** Command prefix (hex) to status word; the matching command is answered with that status and no data. */
    final Map<String, Integer> statusOverrides = new LinkedHashMap<String, Integer>();
    /** Throw an I/O failure once this many commands have been sent; -1 for never. */
    int failAfterCommands = -1;

    final List<byte[]> commands = new ArrayList<byte[]>();
    int connects;
    int closes;

    private Applet selected = Applet.NONE;
    private byte[] pending = new byte[0];

    FakeCard() {
        jpeg = makeJpeg();
        moiPut(0x0004, 0x0D, PID);
        moiPut(0x0011, 0x64, THAI_NAME);
        moiPut(0x0075, 0x64, ENG_NAME);
        moiPut(0x00D9, 0x08, BOD);
        moiPut(0x00E1, 0x01, "1");
        moiPut(0x0167, 0x08, ISSUE);
        moiPut(0x016F, 0x08, EXPIRY);
        System.arraycopy(jpeg, 0, moi, 0x0179, jpeg.length);
        moiPut(0x1579, 0xA0, ADDRESS);

        put(nhso, 0x0004, 0x3C, "ท");
        put(nhso, 0x0040, 0x64, "");
        put(nhso, 0x00A4, 0x50, "โรงพยาบาลตัวอย่าง");
        put(nhso, 0x00F4, 0x50, "");
        put(nhso, 0x0144, 0x01, "1");
        put(nhso, 0x0145, 0x08, "25640101");
        put(nhso, 0x014D, 0x08, "25721231");
        put(nhso, 0x0155, 0x08, "25640102");
        put(nhso, 0x015D, 0x01, "2");
    }

    static FakeCard current() {
        return new FakeCard();
    }

    static FakeCard old() {
        FakeCard card = new FakeCard();
        card.oldCard = true;
        return card;
    }

    /** A reader that holds this card. */
    ReaderTerminal inReader(String readerName) {
        return new ReaderTerminal() {
            @Override
            public String getName() {
                return readerName;
            }

            @Override
            public boolean isCardPresent() {
                return true;
            }

            @Override
            public CardSession connect() {
                connects++;
                selected = Applet.NONE;
                return new CardSession() {
                    private boolean closed;

                    @Override
                    public ApduResponse transmit(byte[] command) {
                        if (closed) {
                            throw new IllegalStateException("session is closed");
                        }
                        return FakeCard.this.transmit(command);
                    }

                    @Override
                    public void close() {
                        if (!closed) {
                            closed = true;
                            closes++;
                        }
                    }
                };
            }
        };
    }

    private ApduResponse transmit(byte[] command) {
        if (failAfterCommands >= 0 && commands.size() >= failAfterCommands) {
            throw new CardReadException("simulated reader failure");
        }
        commands.add(command.clone());
        String hex = Hex.format(command);
        for (Map.Entry<String, Integer> override : statusOverrides.entrySet()) {
            if (hex.startsWith(override.getKey())) {
                return new ApduResponse(override.getValue(), null);
            }
        }
        int ins = command[1] & 0xFF;
        if (ins == 0xA4) {
            return select(command);
        }
        if (ins == 0xC0) {
            byte[] data = pending;
            pending = new byte[0];
            return new ApduResponse(0x9000, data);
        }
        if ((command[0] & 0xFF) == 0x80 && ins == 0xB0) {
            return read(command);
        }
        if ((command[0] & 0xFF) == 0x80 && ins == 0x00) {
            if (selected == Applet.ADM) {
                return new ApduResponse(0x9000, laserResponse);
            }
            return new ApduResponse(0x6D00, null);
        }
        return new ApduResponse(0x6D00, null);
    }

    private ApduResponse select(byte[] command) {
        ApduResponse ok = new ApduResponse(selectAnswers61 ? 0x6110 : 0x9000, null);
        ApduResponse notFound = new ApduResponse(0x6A82, null);
        if (Arrays.equals(command, CardLayout.SELECT_OLD_MOI)) {
            if (oldCard) {
                selected = Applet.MOI;
                return ok;
            }
            return notFound;
        }
        if (Arrays.equals(command, CardLayout.SELECT_MOI)) {
            selected = Applet.MOI;
            return ok;
        }
        if (Arrays.equals(command, CardLayout.SELECT_ADM)) {
            if (hasAdm) {
                selected = Applet.ADM;
                return ok;
            }
            return notFound;
        }
        if (Arrays.equals(command, CardLayout.SELECT_NHSO)) {
            if (hasNhso) {
                selected = Applet.NHSO;
                return ok;
            }
            return notFound;
        }
        return notFound;
    }

    private ApduResponse read(byte[] command) {
        byte[] memory = selected == Applet.MOI ? moi : selected == Applet.NHSO ? nhso : null;
        if (memory == null) {
            return new ApduResponse(0x6985, null);
        }
        int offset = (command[2] & 0xFF) << 8 | (command[3] & 0xFF);
        // The fake serves the number of bytes in the last byte; what the old card's 02 01 xx
        // prefix really means is not known, so the fake treats it like 02 00 xx.
        int length = command[6] & 0xFF;
        if (offset + length > memory.length) {
            return new ApduResponse(0x6B00, null);
        }
        byte[] data = Arrays.copyOfRange(memory, offset, offset + length);
        if (readsNeedGetResponse) {
            pending = data;
            return new ApduResponse(0x6100 | (length & 0xFF), null);
        }
        return new ApduResponse(0x9000, data);
    }

    private void moiPut(int offset, int length, String text) {
        put(moi, offset, length, text);
    }

    private static void put(byte[] memory, int offset, int length, String text) {
        byte[] encoded = TisEncoder.encode(text);
        if (encoded.length > length) {
            throw new IllegalArgumentException("text longer than its field: " + text);
        }
        System.arraycopy(encoded, 0, memory, offset, encoded.length);
    }

    private static byte[] makeJpeg() {
        BufferedImage image = new BufferedImage(32, 40, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 40; y++) {
            for (int x = 0; x < 32; x++) {
                image.setRGB(x, y, (x * 8) << 16 | (y * 6) << 8 | 0x80);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "jpeg", out);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        byte[] bytes = out.toByteArray();
        if (bytes.length > 5000) {
            throw new IllegalStateException("test photo too large for the 5120-byte photo area");
        }
        return bytes;
    }

    /** Number of commands that read photo chunks. */
    int photoReadCount() {
        int count = 0;
        for (byte[] c : commands) {
            if (c.length == 7 && (c[1] & 0xFF) == 0xB0 && ((c[2] & 0xFF) << 8 | (c[3] & 0xFF)) >= 0x0179
                    && ((c[2] & 0xFF) << 8 | (c[3] & 0xFF)) <= 0x1501) {
                count++;
            }
        }
        return count;
    }
}
