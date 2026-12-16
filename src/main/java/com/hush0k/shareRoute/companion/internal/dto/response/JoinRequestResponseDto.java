package com.hush0k.shareRoute.companion.internal.dto.response;

import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import com.hush0k.shareRoute.user.UserBriefDto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record JoinRequestResponseDto(

        UUID id,
        UUID tripId,
        String tripDestination,
        LocalDate tripStartDate,
        LocalDate tripEndDate,
        /** The whole trip; only filled in the caller's own sent requests (/requests/my), null elsewhere. */
        TripResponseDto trip,
        UserBriefDto requester,
        String contact,
        String message,
        boolean seen,
        /** PENDING / ACCEPTED / REJECTED. */
        JoinRequestStatus status,
        Instant createdAt,
        Instant decidedAt

) {}
