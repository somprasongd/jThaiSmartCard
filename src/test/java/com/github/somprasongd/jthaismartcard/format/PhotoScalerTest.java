package com.github.somprasongd.jthaismartcard.format;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class PhotoScalerTest {

    private static byte[] jpeg(int width, int height) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, 0x336699);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "jpeg", out);
        return out.toByteArray();
    }

    @Test
    void decodesAJpeg() throws IOException {
        BufferedImage image = PhotoScaler.decode(jpeg(30, 40));
        assertNotNull(image);
        assertEquals(30, image.getWidth());
        assertEquals(40, image.getHeight());
    }

    @Test
    void scalesDownKeepingTheAspectRatio() throws IOException {
        BufferedImage tall = PhotoScaler.scale(jpeg(60, 80), 30, 30);
        assertEquals(22, tall.getWidth());
        assertEquals(30, tall.getHeight());

        BufferedImage wide = PhotoScaler.scale(jpeg(80, 60), 40, 40);
        assertEquals(40, wide.getWidth());
        assertEquals(30, wide.getHeight());
    }

    @Test
    void neverProducesAnEmptyImage() throws IOException {
        BufferedImage thin = PhotoScaler.scale(jpeg(100, 10), 5, 5);
        assertTrue(thin.getWidth() >= 1 && thin.getHeight() >= 1);
    }

    @Test
    void noImageAndGarbageGiveNullInsteadOfAnException() {
        assertNull(PhotoScaler.decode(null));
        assertNull(PhotoScaler.decode(new byte[0]));
        assertNull(PhotoScaler.decode(new byte[]{1, 2, 3, 4, 5}));
        assertNull(PhotoScaler.scale(null, 10, 10));
        assertNull(PhotoScaler.scale(new byte[0], 10, 10));
        assertNull(PhotoScaler.scale(new byte[]{(byte) 0xFF, (byte) 0xD8, 1, 2, (byte) 0xFF, (byte) 0xD9}, 10, 10));
    }

    @Test
    void anEmptyBoxIsRejected() throws IOException {
        byte[] image = jpeg(10, 10);
        assertThrows(IllegalArgumentException.class, () -> PhotoScaler.scale(image, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> PhotoScaler.scale(image, 10, -1));
    }
}
