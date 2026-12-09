package com.github.somprasongd.jthaismartcard.codec;

/**
 * Hexadecimal helpers for APDUs.
 */
public final class Hex {

    private static final char[] DIGITS = "0123456789ABCDEF".toCharArray();

    private Hex() {
    }

    /**
     * Parses hexadecimal text. Whitespace between bytes is ignored; the case of the digits
     * does not matter.
     *
     * @param text for example {@code "00 A4 04 00"} or {@code "00a40400"}
     * @return the bytes
     * @throws IllegalArgumentException if the text is {@code null}, has an odd number of digits or
     *                                  contains a character that is not a hexadecimal digit
     */
    public static byte[] parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("hex text is null");
        }
        StringBuilder digits = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!Character.isWhitespace(c)) {
                digits.append(c);
            }
        }
        if (digits.length() % 2 != 0) {
            throw new IllegalArgumentException("odd number of hex digits: " + text);
        }
        byte[] out = new byte[digits.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int hi = Character.digit(digits.charAt(2 * i), 16);
            int lo = Character.digit(digits.charAt(2 * i + 1), 16);
            if (hi < 0 || lo < 0) {
                throw new IllegalArgumentException("invalid hex digit in: " + text);
            }
            out[i] = (byte) (hi << 4 | lo);
        }
        return out;
    }

    /**
     * Formats bytes as upper-case hexadecimal separated by single spaces.
     *
     * @param data the bytes, may be {@code null}
     * @return for example {@code "00 A4 04 00"}; empty for {@code null} or no bytes
     */
    public static String format(byte[] data) {
        if (data == null || data.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(data.length * 3);
        for (int i = 0; i < data.length; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(DIGITS[(data[i] >> 4) & 0xF]).append(DIGITS[data[i] & 0xF]);
        }
        return sb.toString();
    }
}
