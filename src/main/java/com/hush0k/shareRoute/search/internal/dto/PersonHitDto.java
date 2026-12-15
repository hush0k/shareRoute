package com.hush0k.shareRoute.search.internal.dto;

import java.util.UUID;

public record PersonHitDto(
        UUID id,
        String firstName,
        String lastName,
        String nickname,
        String avatar,
        UUID rankId,
        boolean followedByMe
) {}
