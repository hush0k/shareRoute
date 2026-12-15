package com.hush0k.shareRoute.media;

import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Публичный API модуля media: сжать фото и сохранить в Cloudflare R2.
 * Другие модули (post, user, route) зависят только от этого интерфейса.
 */
public interface ImageStorage {

    /** Максимум файлов за один вызов {@link #uploadAll}. */
    int MAX_FILES_PER_REQUEST = 10;

    /**
     * Сжимает изображение в thumb + full и загружает обе версии в R2.
     * Если вызван внутри транзакции и она откатилась — загруженные файлы удаляются автоматически.
     */
    StoredImage upload(MultipartFile file, ImageFolder folder, UUID ownerId);

    /** То же для нескольких файлов (не больше {@link #MAX_FILES_PER_REQUEST}). Всё или ничего. */
    List<StoredImage> uploadAll(List<MultipartFile> files, ImageFolder folder, UUID ownerId);

    /** Удаляет обе версии по URL любой из них. Чужие/неизвестные URL игнорируются. */
    void delete(String imageUrl);

    /**
     * Удаляет файлы после успешного коммита текущей транзакции (или сразу, если транзакции нет).
     * Ошибки R2 только логируются: бизнес-операция из-за них не падает.
     */
    void deleteAfterCommit(Collection<String> imageUrls);

    /** Бросает исключение, если какой-то URL не из нашего хранилища или принадлежит другому пользователю. */
    void requireOwnedUrls(Collection<String> imageUrls, UUID ownerId);
}
