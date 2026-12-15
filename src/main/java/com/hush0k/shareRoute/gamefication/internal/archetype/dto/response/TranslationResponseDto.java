package com.hush0k.shareRoute.gamefication.internal.archetype.dto.response;

import java.util.UUID;

import com.hush0k.shareRoute.gamefication.internal.archetype.domain.Archetype;

public record TranslationResponseDto(
       UUID id,
       Archetype archetype,
       String name,
       String description,
       String languageCode
) {}
