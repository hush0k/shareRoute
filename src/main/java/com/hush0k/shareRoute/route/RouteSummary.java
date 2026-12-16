package com.hush0k.shareRoute.route;

import java.math.BigDecimal;
import java.util.UUID;

/** Short route description for lists: search results and the explore mosaic. */
public record RouteSummary(
        UUID id,
        String name,
        UUID userId,
        BigDecimal distanceKilometers,
        Integer durationDays,
        String coverUrl,
        String coverThumbUrl,
        double ratingAverage,
        long ratingsCount,
        long commentsCount
) {}
