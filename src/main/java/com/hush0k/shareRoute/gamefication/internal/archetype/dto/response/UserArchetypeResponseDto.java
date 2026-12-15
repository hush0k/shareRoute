package com.hush0k.shareRoute.gamefication.internal.archetype.dto.response;

import java.util.UUID;

import com.hush0k.shareRoute.gamefication.internal.archetype.domain.Archetype;

import java.time.Instant;

public record UserArchetypeResponseDto(
        UUID id,
        ArchetypeSummaryDto archetype,
        boolean isOwned,
        String modelVersion,
        Double confidenceScore,
        Instant discoveredAt,
        Instant unlockedAt
) {}
