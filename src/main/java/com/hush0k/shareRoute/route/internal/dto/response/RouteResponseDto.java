package com.hush0k.shareRoute.route.internal.dto.response;

import com.hush0k.shareRoute.route.internal.dto.CoordinateDto;
import com.hush0k.shareRoute.route.internal.enums.Difficulty;
import com.hush0k.shareRoute.user.UserBriefDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RouteResponseDto(

        UUID id,
        UUID clientId,
        String name,
        UserBriefDto user,
        Difficulty difficulty,
        UUID countryId,
        UUID cityId,
        LocalDate startedAt,
        LocalDate endedAt,
        Integer travelersCount,
        BigDecimal distanceKilometers,
        List<CoordinateDto> path,
        String description,
        double ratingAverage,
        long ratingsCount,
        Integer myRating,
        /** Comments on the route, replies included. */
        long commentsCount,
        Instant createdAt,
        Instant updatedAt

) {}
