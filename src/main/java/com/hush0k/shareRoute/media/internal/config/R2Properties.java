package com.hush0k.shareRoute.media.internal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudflare.r2")
public record R2Properties(
        String accountId,
        String accessKeyId,
        String secretAccessKey,
        String bucket,
        String publicUrl
) {
    public boolean isConfigured() {
        return notBlank(accountId) && notBlank(accessKeyId) && notBlank(secretAccessKey)
                && notBlank(bucket) && notBlank(publicUrl);
    }

    /** publicUrl без завершающего слэша. */
    public String normalizedPublicUrl() {
        return publicUrl.endsWith("/") ? publicUrl.substring(0, publicUrl.length() - 1) : publicUrl;
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank() && !s.equals("CHANGE_ME");
    }
}
