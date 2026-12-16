package com.hush0k.shareRoute.media.internal.service;

import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.internal.config.ImageProperties;
import com.hush0k.shareRoute.media.internal.exception.InvalidImageException;
import lombok.RequiredArgsConstructor;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/** Превращает загруженное фото в две JPEG-версии: миниатюра и Full HD. */
@Component
@RequiredArgsConstructor
public class ImageCompressor {

    public record Compressed(byte[] thumb, byte[] full) {
    }

    private final ImageProperties props;

    public Compressed compress(byte[] source, ImageFolder folder) {
        int longSide = checkDimensions(source);
        try {
            return new Compressed(
                    resize(source, longSide, pick(folder.thumbMaxSize(), props.thumbMaxSize()), props.thumbQuality()),
                    resize(source, longSide, pick(folder.fullMaxSize(), props.fullMaxSize()), props.fullQuality())
            );
        } catch (IOException | RuntimeException e) {
            throw new InvalidImageException("cannot be decoded");
        }
    }

    private static int pick(int override, int fallback) {
        return override > 0 ? override : fallback;
    }

    /** Читаем только заголовок: защита от decompression bomb и от не-изображений. */
    private int checkDimensions(byte[] source) {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(source))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                throw new InvalidImageException("unsupported format (use JPEG, PNG, GIF, BMP, WebP, HEIC or AVIF)");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(in);
                int w = reader.getWidth(0);
                int h = reader.getHeight(0);
                if ((long) w * h > props.maxPixels()) {
                    throw new InvalidImageException("resolution is too large");
                }
                return Math.max(w, h);
            } finally {
                reader.dispose();
            }
        } catch (IOException e) {
            throw new InvalidImageException("cannot be read");
        }
    }

    private byte[] resize(byte[] source, int longSide, int maxSize, double quality) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        var builder = Thumbnails.of(new ByteArrayInputStream(source));
        // маленькие фото не увеличиваем (Thumbnailator по умолчанию upscale'ит)
        if (longSide > maxSize) {
            builder.size(maxSize, maxSize);
        } else {
            builder.scale(1.0);
        }
        builder.useExifOrientation(true)
                .outputFormat("jpg")
                .outputQuality(quality)
                .toOutputStream(out);
        return out.toByteArray();
    }
}
