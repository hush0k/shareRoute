package com.hush0k.shareRoute.gamefication.internal.rank.dto.response;

import java.util.UUID;

import com.hush0k.shareRoute.gamefication.internal.rank.domain.Rank;

public record RankTranslationResponseDto(
        UUID id,
        Rank rank,
        String name,
        String description
) {}
