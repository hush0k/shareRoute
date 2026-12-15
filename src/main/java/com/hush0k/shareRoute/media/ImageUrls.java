package com.hush0k.shareRoute.media;

import java.util.List;

/**
 * Соглашение об именах: у каждого фото две версии с общим префиксом,
 * {@code ..._full.jpg} и {@code ..._thumb.jpg}. В БД храним full-URL,
 * миниатюру получаем заменой суффикса.
 */
public final class ImageUrls {

    public static final String FULL_SUFFIX = "_full.jpg";
    public static final String THUMB_SUFFIX = "_thumb.jpg";

    private ImageUrls() {
    }

    public static String thumbOf(String fullUrl) {
        if (fullUrl == null || !fullUrl.endsWith(FULL_SUFFIX)) {
            return fullUrl;
        }
        return fullUrl.substring(0, fullUrl.length() - FULL_SUFFIX.length()) + THUMB_SUFFIX;
    }

    public static List<String> thumbsOf(List<String> fullUrls) {
        return fullUrls == null ? List.of() : fullUrls.stream().map(ImageUrls::thumbOf).toList();
    }
}
