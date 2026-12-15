package com.hush0k.shareRoute.gamefication.internal.archetype.dto.response;

import java.util.UUID;

import com.hush0k.shareRoute.gamefication.internal.archetype.enums.ArchetypeState;

public record ArchetypeResponse(
        UUID id,
        String image,
        ArchetypeState archetypeState
) {}
