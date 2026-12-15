package com.hush0k.shareRoute.media.internal.dto;

import com.hush0k.shareRoute.media.StoredImage;

public record StoredImageResponse(String thumbUrl, String fullUrl) {
    public static StoredImageResponse from(StoredImage image) {
        return new StoredImageResponse(image.thumbUrl(), image.fullUrl());
    }
}
