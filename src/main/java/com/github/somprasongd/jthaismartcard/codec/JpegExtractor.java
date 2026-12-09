package com.github.somprasongd.jthaismartcard.codec;

import java.util.Arrays;

/**
 * Cuts the JPEG out of the fixed-size photo area of the card.
 *
 * <p>The photo area is padded after the image. The JPEG starts at the first start-of-image marker
 * ({@code FF D8}) and ends at the last end-of-image marker ({@code FF D9}); embedded thumbnails
 * contain their own markers, which is why the first start and the last end are used.</p>
 */
public final class JpegExtractor {

    private static final byte[] NO_IMAGE = new byte[0];

    private JpegExtractor() {
    }

    /**
     * Extracts the JPEG.
     *
     * @param data the raw photo area, may be {@code null}
     * @return the JPEG bytes, or an empty array if the area holds no complete JPEG
     */
    public static byte[] extract(byte[] data) {
        if (data == null || data.length < 4) {
            return NO_IMAGE;
        }
        int start = -1;
        for (int i = 0; i < data.length - 1; i++) {
            if ((data[i] & 0xFF) == 0xFF && (data[i + 1] & 0xFF) == 0xD8) {
                start = i;
                break;
            }
        }
        if (start < 0) {
            return NO_IMAGE;
        }
        int end = -1;
        for (int i = data.length - 2; i > start + 1; i--) {
            if ((data[i] & 0xFF) == 0xFF && (data[i + 1] & 0xFF) == 0xD9) {
                end = i + 2;
                break;
            }
        }
        if (end < 0) {
            return NO_IMAGE;
        }
        return Arrays.copyOfRange(data, start, end);
    }
}
