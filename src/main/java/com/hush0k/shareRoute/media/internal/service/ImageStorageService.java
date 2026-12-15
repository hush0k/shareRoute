package com.hush0k.shareRoute.media.internal.service;

import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.ImageStorage;
import com.hush0k.shareRoute.media.ImageUrls;
import com.hush0k.shareRoute.media.StoredImage;
import com.hush0k.shareRoute.media.internal.config.R2Properties;
import com.hush0k.shareRoute.media.internal.exception.InvalidImageException;
import com.hush0k.shareRoute.media.internal.exception.MediaStorageException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectsRequest;
import software.amazon.awssdk.services.s3.model.ObjectIdentifier;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
class ImageStorageService implements ImageStorage {

    private static final String THUMB_SUFFIX = ImageUrls.THUMB_SUFFIX;
    private static final String FULL_SUFFIX = ImageUrls.FULL_SUFFIX;
    private static final String CACHE_CONTROL = "public, max-age=31536000, immutable";

    private final S3Client s3;
    private final R2Properties r2;
    private final ImageCompressor compressor;

    ImageStorageService(S3Client s3, R2Properties r2, ImageCompressor compressor) {
        this.s3 = s3;
        this.r2 = r2;
        this.compressor = compressor;
    }

    @Override
    public StoredImage upload(MultipartFile file, ImageFolder folder, UUID ownerId) {
        if (file == null || file.isEmpty()) {
            throw new InvalidImageException("file is empty");
        }
        if (!r2.isConfigured()) {
            throw new MediaStorageException("Cloudflare R2 is not configured (set R2_* env variables)", null);
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new InvalidImageException("cannot be read");
        }

        ImageCompressor.Compressed compressed = compressor.compress(bytes, folder);

        String base = folder.path() + "/" + ownerId + "/" + UUID.randomUUID();
        String thumbKey = base + THUMB_SUFFIX;
        String fullKey = base + FULL_SUFFIX;

        try {
            put(fullKey, compressed.full());
            put(thumbKey, compressed.thumb());
        } catch (RuntimeException e) {
            log.error("R2 upload failed for key {}", base, e);
            deleteQuietly(List.of(fullKey, thumbKey));
            throw new MediaStorageException("R2 upload failed", e);
        }

        registerRollbackCleanup(List.of(fullKey, thumbKey));

        log.debug("Stored image {}: original={}B thumb={}B full={}B",
                base, bytes.length, compressed.thumb().length, compressed.full().length);
        return new StoredImage(urlFor(thumbKey), urlFor(fullKey));
    }

    @Override
    public List<StoredImage> uploadAll(List<MultipartFile> files, ImageFolder folder, UUID ownerId) {
        if (files == null || files.isEmpty()) {
            throw new InvalidImageException("no files provided");
        }
        if (files.size() > MAX_FILES_PER_REQUEST) {
            throw new InvalidImageException("at most " + MAX_FILES_PER_REQUEST + " files per request");
        }
        List<StoredImage> result = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                result.add(upload(file, folder, ownerId));
            }
        } catch (RuntimeException e) {
            // всё или ничего: убираем уже загруженные
            result.forEach(img -> {
                String key = keyFromUrl(img.fullUrl());
                if (key != null) deleteQuietly(keysOf(key));
            });
            throw e;
        }
        return result;
    }

    @Override
    public void deleteAfterCommit(Collection<String> imageUrls) {
        List<String> keys = imageUrls.stream()
                .map(this::keyFromUrl)
                .filter(Objects::nonNull)
                .flatMap(k -> keysOf(k).stream())
                .distinct()
                .toList();
        if (keys.isEmpty()) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    deleteQuietly(keys);
                }
            });
        } else {
            deleteQuietly(keys);
        }
    }

    @Override
    public void requireOwnedUrls(Collection<String> imageUrls, UUID ownerId) {
        for (String url : imageUrls) {
            String key = keyFromUrl(url);
            // ключ: {folder}/{ownerId}/{uuid}_full.jpg
            String[] parts = key == null ? new String[0] : key.split("/");
            boolean ok = parts.length == 3
                    && parts[1].equals(ownerId.toString())
                    && parts[2].endsWith(FULL_SUFFIX);
            if (!ok) {
                throw new InvalidImageException("url is not an image uploaded by you: " + url);
            }
        }
    }

    @Override
    public void delete(String imageUrl) {
        String key = keyFromUrl(imageUrl);
        if (key == null || !r2.isConfigured()) {
            return;
        }
        try {
            deleteKeys(keysOf(key));
        } catch (RuntimeException e) {
            throw new MediaStorageException("R2 delete failed", e);
        }
    }

    /** По любому из двух ключей возвращает оба. */
    private static List<String> keysOf(String keyOrUrl) {
        String base = keyOrUrl.replaceAll("(_thumb|_full)\\.jpg$", "");
        return List.of(base + FULL_SUFFIX, base + THUMB_SUFFIX);
    }

    private void registerRollbackCleanup(List<String> keys) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != STATUS_COMMITTED) {
                    deleteQuietly(keys);
                }
            }
        });
    }

    private void put(String key, byte[] data) {
        s3.putObject(PutObjectRequest.builder()
                        .bucket(r2.bucket())
                        .key(key)
                        .contentType("image/jpeg")
                        .cacheControl(CACHE_CONTROL)
                        .build(),
                RequestBody.fromBytes(data));
    }

    private void deleteKeys(List<String> keys) {
        s3.deleteObjects(DeleteObjectsRequest.builder()
                .bucket(r2.bucket())
                .delete(d -> d.objects(keys.stream()
                        .map(k -> ObjectIdentifier.builder().key(k).build())
                        .toList()))
                .build());
    }

    private void deleteQuietly(List<String> keys) {
        try {
            deleteKeys(keys);
        } catch (RuntimeException e) {
            log.warn("Cleanup after failed upload also failed: {}", keys, e);
        }
    }

    private String urlFor(String key) {
        return r2.normalizedPublicUrl() + "/" + key;
    }

    private String keyFromUrl(String url) {
        if (url == null) return null;
        String prefix = r2.normalizedPublicUrl() + "/";
        if (!url.startsWith(prefix) || !r2.isConfigured()) return null;
        String key = url.substring(prefix.length());
        return key.isBlank() || key.contains("..") ? null : key;
    }
}
