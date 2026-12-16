package com.hush0k.shareRoute.companion.internal.dto.response;

import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.user.UserBriefDto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TripResponseDto(

        UUID id,
        UserBriefDto user,
        double originLat,
        double originLng,
        String originName,
        String destination,
        LocalDate startDate,
        int durationDays,
        /** Last day of the trip: startDate + durationDays - 1. */
        LocalDate endDate,
        String description,
        TripStatus status,
        /** Whether the caller has already sent a request to join this trip. */
        boolean requestedByMe,
        /** Distance from the searched point to the start, km; only set by the "nearby" search. */
        Double distanceKm,
        Instant createdAt,
        Instant closedAt

) {
    public TripResponseDto withDistanceKm(Double distanceKm) {
        return new TripResponseDto(id, user, originLat, originLng, originName, destination, startDate, durationDays,
                endDate, description, status, requestedByMe, distanceKm, createdAt, closedAt);
    }
}
