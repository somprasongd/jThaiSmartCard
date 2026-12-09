package com.github.somprasongd.jthaismartcard;

import java.io.ByteArrayOutputStream;

/** Test helper: the inverse of {@code Tis620.decode}, so that fake cards hold real TIS-620 bytes. */
public final class TisEncoder {

    private TisEncoder() {
    }

    public static byte[] encode(String text) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c < 0x80) {
                out.write(c);
            } else if (c >= 0x0E01 && c <= 0x0E3A) {
                out.write(0xA1 + (c - 0x0E01));
            } else if (c >= 0x0E3F && c <= 0x0E5B) {
                out.write(0xDF + (c - 0x0E3F));
            } else {
                throw new IllegalArgumentException("Not TIS-620: U+" + Integer.toHexString(c));
            }
        }
        return out.toByteArray();
    }
}
