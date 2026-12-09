package com.github.somprasongd.jthaismartcard.transport;

/**
 * The answer of a card to one command: the data and the two status bytes.
 */
public final class ApduResponse {

    /** Status word of a successful command. */
    public static final int SW_OK = 0x9000;

    private final int sw;
    private final byte[] data;

    /**
     * @param sw   the status word, SW1 in the high byte and SW2 in the low byte
     * @param data the response data, may be {@code null} for none
     */
    public ApduResponse(int sw, byte[] data) {
        this.sw = sw & 0xFFFF;
        this.data = data == null ? new byte[0] : data.clone();
    }

    public int getSw() {
        return sw;
    }

    public int getSw1() {
        return sw >> 8;
    }

    public int getSw2() {
        return sw & 0xFF;
    }

    /**
     * @return a copy of the response data
     */
    public byte[] getData() {
        return data.clone();
    }

    /**
     * @return {@code true} if the status word is {@code 90 00}
     */
    public boolean isSuccess() {
        return sw == SW_OK;
    }

    @Override
    public String toString() {
        return String.format("ApduResponse[sw=%04X, %d bytes]", sw, data.length);
    }
}
