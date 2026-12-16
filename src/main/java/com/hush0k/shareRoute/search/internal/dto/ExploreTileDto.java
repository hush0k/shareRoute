package com.hush0k.shareRoute.search.internal.dto;

import java.util.UUID;

/** One tile of the explore mosaic: a route or a post with its first photo. */
public record ExploreTileDto(
        ExploreTileType type,
        UUID id,
        UUID authorId,
        // Route name; null for posts
        String title,
        // Route length in days; null for posts and routes without dates
        Integer durationDays,
        String coverUrl,
        String coverThumbUrl,
        int photosCount,
        // Route rating (0.0 / 0 when unrated); null for posts
        Double ratingAverage,
        Long ratingsCount,
        // Comments on the route / post, replies included
        long commentsCount
) {
    public enum ExploreTileType { ROUTE, POST }
}
