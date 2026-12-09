package com.github.somprasongd.jthaismartcard.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.Charset;
import org.junit.jupiter.api.Test;

class Tis620Test {

    @Test
    void decodesThaiLettersVowelsToneMarksAndDigits() {
        // ก ข ฃ ... ฮ  ะ  baht sign  ๙  ๛
        byte[] data = {(byte) 0xA1, (byte) 0xA2, (byte) 0xA3, (byte) 0xCE, (byte) 0xD0, (byte) 0xDF, (byte) 0xF9, (byte) 0xFB};
        assertEquals("กขฃฮะ฿๙๛", Tis620.decode(data));
    }

    @Test
    void decodesAscii() {
        assertEquals("Mr.#Somchai 123", Tis620.decode("Mr.#Somchai 123".getBytes(Charset.forName("US-ASCII"))));
    }

    @Test
    void undefinedBytesBecomeTheReplacementCharacter() {
        assertEquals("���", Tis620.decode(new byte[]{(byte) 0xDB, (byte) 0xDE, (byte) 0xFF}));
    }

    @Test
    void trimsCardPadding() {
        byte[] padded = {'1', '2', 0, 0, 0x20, 0x20, 0};
        assertEquals("12", Tis620.decodeTrimmed(padded));
        assertEquals("", Tis620.decodeTrimmed(new byte[]{0, 0, 0x20}));
        assertEquals("", Tis620.decodeTrimmed(new byte[0]));
    }

    @Test
    void nullIsEmpty() {
        assertEquals("", Tis620.decode(null));
        assertEquals("", Tis620.decodeTrimmed(null));
        assertEquals("", Tis620.strip(null));
    }

    @Test
    void doesNotStripThaiText() {
        assertEquals("นาย สมชาย", Tis620.strip("  นาย สมชาย  "));
    }

    /** The decoder must agree with the JDK's TIS-620 charset wherever the JDK defines a character. */
    @Test
    void agreesWithTheJdkCharset() {
        Charset jdk = Charset.forName("TIS-620");
        for (int b = 0; b < 256; b++) {
            String expected = new String(new byte[]{(byte) b}, jdk);
            if (expected.equals("�") || b == 0xA0) {
                continue;
            }
            assertEquals(expected, Tis620.decode(new byte[]{(byte) b}), "byte 0x" + Integer.toHexString(b));
        }
    }

    @Test
    void theTestEncoderIsTheInverseOfTheDecoder() {
        String text = "สวัสดีครับ ๑๒๓ Test 456";
        assertEquals(text, Tis620.decode(com.github.somprasongd.jthaismartcard.TisEncoder.encode(text)));
    }
}
