package com.hush0k.shareRoute.gamefication.internal.rank.dto.response;

import java.util.UUID;

public record RankResponseDto(
        UUID id,
        Integer exp,
        String image
) {}
