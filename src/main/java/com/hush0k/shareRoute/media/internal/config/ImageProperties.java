package com.hush0k.shareRoute.media.internal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "media.image")
public record ImageProperties(
        int thumbMaxSize,
        double thumbQuality,
        int fullMaxSize,
        double fullQuality,
        long maxPixels,
        boolean nativeFormatsEnabled,
        int maxConcurrent
) {
}
