package com.hush0k.shareRoute.media.internal.service;

import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.internal.config.ImageProperties;
import com.hush0k.shareRoute.media.internal.exception.InvalidImageException;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ImageCompressorTest {

    private final ImageCompressor compressor =
            new ImageCompressor(new ImageProperties(400, 0.75, 1920, 0.82, 25_000_000L, true, 2));

    private byte[] png(int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Random r = new Random(1);
        for (int x = 0; x < w; x++) for (int y = 0; y < h; y++) img.setRGB(x, y, r.nextInt());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(img, "png", out);
        return out.toByteArray();
    }

    @Test
    void producesThumbAndFullWithinLimits() throws Exception {
        byte[] src = png(4000, 3000);
        var res = compressor.compress(src, ImageFolder.POSTS);

        BufferedImage full = ImageIO.read(new ByteArrayInputStream(res.full()));
        BufferedImage thumb = ImageIO.read(new ByteArrayInputStream(res.thumb()));
        assertEquals(1920, full.getWidth());
        assertEquals(1440, full.getHeight());
        assertEquals(400, thumb.getWidth());
        assertTrue(res.full().length < src.length);
        assertTrue(res.thumb().length < res.full().length);
    }

    @Test
    void doesNotUpscaleSmallImages() throws Exception {
        var res = compressor.compress(png(300, 200), ImageFolder.POSTS);
        assertEquals(300, ImageIO.read(new ByteArrayInputStream(res.full())).getWidth());
    }

    @Test
    void avatarsUseSmallerSizes() throws Exception {
        var res = compressor.compress(png(2000, 1000), ImageFolder.AVATARS);
        assertEquals(512, ImageIO.read(new ByteArrayInputStream(res.full())).getWidth());
        assertEquals(128, ImageIO.read(new ByteArrayInputStream(res.thumb())).getWidth());
    }

    @Test
    void rejectsNonImage() {
        assertThrows(InvalidImageException.class, () -> compressor.compress("hello".getBytes(), ImageFolder.POSTS));
    }

    @Test
    void rejectsTooManyPixels() throws Exception {
        var small = new ImageCompressor(new ImageProperties(400, 0.75, 1920, 0.82, 10_000L, true, 2));
        assertThrows(InvalidImageException.class, () -> small.compress(png(200, 200), ImageFolder.POSTS));
    }

    @Test
    void nativeFormatsCanBeDisabled() {
        var off = new ImageCompressor(new ImageProperties(400, 0.75, 1920, 0.82, 25_000_000L, false, 2));
        byte[] heic = {0, 0, 0, 24, 'f', 't', 'y', 'p', 'h', 'e', 'i', 'c', 0, 0, 0, 0};
        var ex = assertThrows(InvalidImageException.class, () -> off.compress(heic, ImageFolder.POSTS));
        assertTrue(String.valueOf(ex.getArgs()[0]).contains("temporarily"));
    }
}
