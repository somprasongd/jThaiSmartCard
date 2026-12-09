package com.github.somprasongd.jthaismartcard.codec;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class JpegExtractorTest {

    private static byte[] bytes(int... values) {
        byte[] b = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            b[i] = (byte) values[i];
        }
        return b;
    }

    @Test
    void cutsTheImageOutOfThePadding() {
        byte[] area = bytes(0, 0, 0xFF, 0xD8, 1, 2, 3, 0xFF, 0xD9, 0, 0, 0);
        assertArrayEquals(bytes(0xFF, 0xD8, 1, 2, 3, 0xFF, 0xD9), JpegExtractor.extract(area));
    }

    @Test
    void keepsAnEmbeddedThumbnailInsideTheImage() {
        // first start marker .. last end marker: the thumbnail's own markers are inside
        byte[] area = bytes(0xFF, 0xD8, 9, 0xFF, 0xD8, 8, 0xFF, 0xD9, 7, 0xFF, 0xD9, 0, 0);
        assertArrayEquals(bytes(0xFF, 0xD8, 9, 0xFF, 0xD8, 8, 0xFF, 0xD9, 7, 0xFF, 0xD9), JpegExtractor.extract(area));
    }

    @Test
    void aLoneFFAtTheEndOfTheAreaDoesNotBreakAnything() {
        byte[] area = bytes(0xFF, 0xD8, 1, 0xFF, 0xD9, 0, 0xFF);
        assertArrayEquals(bytes(0xFF, 0xD8, 1, 0xFF, 0xD9), JpegExtractor.extract(area));
    }

    @Test
    void anImageThatFillsTheWholeAreaIsKept() {
        byte[] area = bytes(0xFF, 0xD8, 1, 2, 0xFF, 0xD9);
        assertArrayEquals(area, JpegExtractor.extract(area));
    }

    @Test
    void aBlankPhotoAreaGivesAnEmptyArray() {
        assertEquals(0, JpegExtractor.extract(new byte[5120]).length);
    }

    @Test
    void anImageWithoutAnEndMarkerGivesAnEmptyArray() {
        assertEquals(0, JpegExtractor.extract(bytes(0, 0xFF, 0xD8, 1, 2, 3, 0, 0)).length);
    }

    @Test
    void anEndMarkerBeforeTheStartMarkerIsNotAnImage() {
        assertEquals(0, JpegExtractor.extract(bytes(0xFF, 0xD9, 0, 0xFF, 0xD8, 1, 2, 3)).length);
    }

    @Test
    void nullAndTinyInputGiveAnEmptyArray() {
        assertEquals(0, JpegExtractor.extract(null).length);
        assertEquals(0, JpegExtractor.extract(new byte[0]).length);
        assertEquals(0, JpegExtractor.extract(bytes(0xFF, 0xD8)).length);
    }
}
