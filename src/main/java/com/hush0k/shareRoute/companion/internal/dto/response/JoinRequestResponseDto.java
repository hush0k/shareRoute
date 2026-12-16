package com.hush0k.shareRoute.companion.internal.dto.response;

import com.hush0k.shareRoute.user.UserBriefDto;

import java.time.Instant;
import java.util.UUID;

public record JoinRequestResponseDto(

        UUID id,
        UUID tripId,
        String tripDestination,
        UserBriefDto requester,
        String contact,
        String message,
        boolean seen,
        Instant createdAt

) {}
