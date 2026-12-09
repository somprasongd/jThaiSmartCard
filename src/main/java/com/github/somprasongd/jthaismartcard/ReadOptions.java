package com.github.somprasongd.jthaismartcard;

/**
 * What to read from the card. Instances are immutable; the {@code with...} methods return a copy.
 * Reading less is faster: the photo alone is 26 card commands.
 */
public final class ReadOptions {

    private static final ReadOptions DEFAULTS = new ReadOptions(true, true, true, true);

    private final boolean picture;
    private final boolean nhso;
    private final boolean laserId;
    private final boolean legacyCardDetection;

    private ReadOptions(boolean picture, boolean nhso, boolean laserId, boolean legacyCardDetection) {
        this.picture = picture;
        this.nhso = nhso;
        this.laserId = laserId;
        this.legacyCardDetection = legacyCardDetection;
    }

    /**
     * @return the photo, the NHSO data and the laser ID are read, and old cards are detected
     */
    public static ReadOptions defaults() {
        return DEFAULTS;
    }

    /**
     * @param picture {@code true} to read the photo
     * @return the changed options
     */
    public ReadOptions withPicture(boolean picture) {
        return new ReadOptions(picture, nhso, laserId, legacyCardDetection);
    }

    /**
     * @param nhso {@code true} to read the NHSO (health insurance) data; not available on old cards
     * @return the changed options
     */
    public ReadOptions withNhso(boolean nhso) {
        return new ReadOptions(picture, nhso, laserId, legacyCardDetection);
    }

    /**
     * @param laserId {@code true} to read the laser ID; not available on old cards
     * @return the changed options
     */
    public ReadOptions withLaserId(boolean laserId) {
        return new ReadOptions(picture, nhso, laserId, legacyCardDetection);
    }

    /**
     * Old (ST DP66-B) cards are detected by selecting their applet, and are then read with their
     * own field table. Turn this off to read every card with the current field table.
     *
     * @param legacyCardDetection {@code true} to detect old cards
     * @return the changed options
     */
    public ReadOptions withLegacyCardDetection(boolean legacyCardDetection) {
        return new ReadOptions(picture, nhso, laserId, legacyCardDetection);
    }

    public boolean isPicture() {
        return picture;
    }

    public boolean isNhso() {
        return nhso;
    }

    public boolean isLaserId() {
        return laserId;
    }

    public boolean isLegacyCardDetection() {
        return legacyCardDetection;
    }
}
