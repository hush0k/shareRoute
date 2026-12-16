package com.hush0k.shareRoute.media.internal.service;

import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.internal.config.ImageProperties;
import com.hush0k.shareRoute.media.internal.exception.InvalidImageException;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.Semaphore;

/**
 * Превращает загруженное фото в две JPEG-версии: миниатюра и Full HD.
 * Исходник декодируется один раз (сразу в размер full), миниатюра делается из уже уменьшенной картинки.
 */
@Component
public class ImageCompressor {

    public record Compressed(byte[] thumb, byte[] full) {
    }

    private static final Set<String> HEIF_BRANDS = Set.of("heic", "heix", "hevc", "hevx", "heim", "heis", "mif1", "msf1", "avif", "avis");

    private final ImageProperties props;
    /** Ограничивает число одновременно декодируемых фото, чтобы не съесть всю память. */
    private final Semaphore slots;

    public ImageCompressor(ImageProperties props) {
        this.props = props;
        this.slots = new Semaphore(Math.max(1, props.maxConcurrent()));
    }

    public Compressed compress(byte[] source, ImageFolder folder) {
        rejectNativeFormatsIfDisabled(source);
        int longSide = checkDimensions(source);
        int fullMax = pick(folder.fullMaxSize(), props.fullMaxSize());
        int thumbMax = pick(folder.thumbMaxSize(), props.thumbMaxSize());

        slots.acquireUninterruptibly();
        try {
            BufferedImage full = decodeScaled(source, longSide, fullMax);
            try {
                return new Compressed(
                        encode(full, Math.max(full.getWidth(), full.getHeight()), thumbMax, props.thumbQuality()),
                        encode(full, Math.max(full.getWidth(), full.getHeight()), fullMax, props.fullQuality())
                );
            } finally {
                full.flush();
            }
        } catch (InvalidImageException e) {
            throw e;
        } catch (OutOfMemoryError e) {
            throw new InvalidImageException("resolution is too large");
        } catch (IOException | RuntimeException e) {
            throw new InvalidImageException("cannot be decoded");
        } finally {
            slots.release();
        }
    }

    private static int pick(int override, int fallback) {
        return override > 0 ? override : fallback;
    }

    /** Декодирование с учётом EXIF-ориентации сразу в размер full (без upscale). */
    private BufferedImage decodeScaled(byte[] source, int longSide, int maxSize) throws IOException {
        var builder = Thumbnails.of(new ByteArrayInputStream(source));
        if (longSide > maxSize) {
            builder.size(maxSize, maxSize);
        } else {
            builder.scale(1.0);
        }
        return builder.useExifOrientation(true).asBufferedImage();
    }

    private byte[] encode(BufferedImage image, int longSide, int maxSize, double quality) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        var builder = Thumbnails.of(image);
        if (longSide > maxSize) {
            builder.size(maxSize, maxSize);
        } else {
            builder.scale(1.0);
        }
        builder.outputFormat("jpg").outputQuality(quality).toOutputStream(out);
        return out.toByteArray();
    }

    /** Аварийный выключатель нативных декодеров (libheif/libwebp): media.image.native-formats-enabled=false. */
    private void rejectNativeFormatsIfDisabled(byte[] s) {
        if (props.nativeFormatsEnabled() || !isNativeFormat(s)) {
            return;
        }
        throw new InvalidImageException("HEIC, AVIF and WebP are temporarily not supported, please use JPEG or PNG");
    }

    private static boolean isNativeFormat(byte[] s) {
        if (s.length < 12) {
            return false;
        }
        String head = new String(s, 0, 4, StandardCharsets.ISO_8859_1);
        String tag = new String(s, 8, 4, StandardCharsets.ISO_8859_1);
        if (head.equals("RIFF") && tag.equals("WEBP")) {
            return true;
        }
        return new String(s, 4, 4, StandardCharsets.ISO_8859_1).equals("ftyp") && HEIF_BRANDS.contains(tag);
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
}
