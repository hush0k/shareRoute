package com.hush0k.shareRoute.gamefication.internal.archetype.dto.response;

import java.util.UUID;

import com.hush0k.shareRoute.gamefication.internal.archetype.enums.ArchetypeState;
import lombok.Builder;

@Builder
public record ArchetypeSummaryDto(
        UUID id,
        String image,
        ArchetypeState archetypeState,
        String name,
        String description
) {}
