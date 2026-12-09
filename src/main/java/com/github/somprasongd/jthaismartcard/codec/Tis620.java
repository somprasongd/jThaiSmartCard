package com.github.somprasongd.jthaismartcard.codec;

/**
 * Self-contained TIS-620 (Thai) decoder.
 *
 * <p>The card stores text as TIS-620. The decoder is implemented here instead of using
 * {@code Charset.forName("TIS-620")} because that charset lives in the optional
 * {@code jdk.charsets} module, which is missing from some trimmed runtime images.
 * It also never depends on the platform default charset.</p>
 */
public final class Tis620 {

    private static final char REPLACEMENT = '�';
    private static final char NO_BREAK_SPACE = ' ';

    private Tis620() {
    }

    /**
     * Decodes TIS-620 bytes. Undefined bytes become U+FFFD.
     *
     * @param data the raw bytes, may be {@code null}
     * @return the decoded text, never {@code null}
     */
    public static String decode(byte[] data) {
        if (data == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(data.length);
        for (byte b : data) {
            sb.append(toChar(b & 0xFF));
        }
        return sb.toString();
    }

    /**
     * Decodes TIS-620 bytes and strips the padding (NUL, spaces, control characters and
     * no-break spaces) from both ends, as the card pads every field to its full length.
     *
     * @param data the raw bytes, may be {@code null}
     * @return the decoded and stripped text, never {@code null}
     */
    public static String decodeTrimmed(byte[] data) {
        return strip(decode(data));
    }

    /**
     * Strips characters up to U+0020 and no-break spaces from both ends of the text.
     *
     * @param text the text, may be {@code null}
     * @return the stripped text, never {@code null}
     */
    public static String strip(String text) {
        if (text == null) {
            return "";
        }
        int start = 0;
        int end = text.length();
        while (start < end && isPadding(text.charAt(start))) {
            start++;
        }
        while (end > start && isPadding(text.charAt(end - 1))) {
            end--;
        }
        return text.substring(start, end);
    }

    private static boolean isPadding(char c) {
        return c <= ' ' || c == NO_BREAK_SPACE;
    }

    private static char toChar(int b) {
        if (b < 0x80) {
            return (char) b;
        }
        if (b == 0xA0) {
            return NO_BREAK_SPACE;
        }
        if (b >= 0xA1 && b <= 0xDA) {
            return (char) (0x0E01 + (b - 0xA1));
        }
        if (b >= 0xDF && b <= 0xFB) {
            return (char) (0x0E3F + (b - 0xDF));
        }
        return REPLACEMENT;
    }
}
