package com.github.somprasongd.jthaismartcard.codec;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class HexTest {

    @Test
    void parsesWithAndWithoutSpacesInAnyCase() {
        assertArrayEquals(new byte[]{0x00, (byte) 0xA4, 0x04, (byte) 0xFF}, Hex.parse("00 a4 04 FF"));
        assertArrayEquals(new byte[]{0x00, (byte) 0xA4, 0x04, (byte) 0xFF}, Hex.parse("00A404ff"));
        assertArrayEquals(new byte[0], Hex.parse(""));
    }

    @Test
    void rejectsInvalidInput() {
        assertThrows(IllegalArgumentException.class, () -> Hex.parse("0"));
        assertThrows(IllegalArgumentException.class, () -> Hex.parse("0G"));
        assertThrows(IllegalArgumentException.class, () -> Hex.parse("+1"));
        assertThrows(IllegalArgumentException.class, () -> Hex.parse(null));
    }

    @Test
    void formatsUpperCaseWithSpaces() {
        assertEquals("00 A4 04 FF", Hex.format(new byte[]{0x00, (byte) 0xA4, 0x04, (byte) 0xFF}));
        assertEquals("", Hex.format(new byte[0]));
        assertEquals("", Hex.format(null));
    }
}
