package com.github.somprasongd.jthaismartcard.format;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Decodes and scales the JPEG photo of a card. This is the only class of the library that uses
 * {@code java.awt}; the model and the reader do not need it.
 */
public final class PhotoScaler {

    private PhotoScaler() {
    }

    /**
     * Decodes a JPEG.
     *
     * @param jpeg the image bytes, may be {@code null} or empty
     * @return the image, or {@code null} if there is no image or it cannot be decoded
     */
    public static BufferedImage decode(byte[] jpeg) {
        if (jpeg == null || jpeg.length == 0) {
            return null;
        }
        try {
            return ImageIO.read(new ByteArrayInputStream(jpeg));
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Scales a JPEG to fit inside a box while keeping the aspect ratio.
     *
     * @param jpeg      the image bytes, may be {@code null} or empty
     * @param maxWidth  the width of the box in pixels, greater than 0
     * @param maxHeight the height of the box in pixels, greater than 0
     * @return the scaled image, or {@code null} if there is no image or it cannot be decoded
     * @throws IllegalArgumentException if the box is empty
     */
    public static BufferedImage scale(byte[] jpeg, int maxWidth, int maxHeight) {
        if (maxWidth <= 0 || maxHeight <= 0) {
            throw new IllegalArgumentException("size must be positive: " + maxWidth + "x" + maxHeight);
        }
        BufferedImage source = decode(jpeg);
        if (source == null || source.getWidth() <= 0 || source.getHeight() <= 0) {
            return null;
        }
        double boxRatio = (double) maxWidth / maxHeight;
        double imageRatio = (double) source.getWidth() / source.getHeight();
        int width = maxWidth;
        int height = maxHeight;
        if (boxRatio < imageRatio) {
            height = Math.max(1, (int) (maxWidth / imageRatio));
        } else {
            width = Math.max(1, (int) (maxHeight * imageRatio));
        }
        BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = scaled.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, 0, 0, width, height, null);
        } finally {
            g.dispose();
        }
        return scaled;
    }
}
