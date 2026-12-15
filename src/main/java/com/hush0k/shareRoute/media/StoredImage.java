package com.hush0k.shareRoute.media;

/**
 * Результат загрузки фото: две версии одного изображения.
 * Оригинал не хранится — экономим место.
 *
 * @param thumbUrl миниатюра (для лент, списков, превью)
 * @param fullUrl  Full HD версия (для просмотра фото)
 */
public record StoredImage(String thumbUrl, String fullUrl) {
}
