package com.hush0k.shareRoute.search.internal.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record RouteHitDto(
        UUID id,
        String name,
        UUID authorId,
        BigDecimal distanceKilometers,
        Integer durationDays,
        String coverUrl,
        String coverThumbUrl,
        double ratingAverage,
        long ratingsCount,
        long commentsCount
) {}
