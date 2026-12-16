package com.hush0k.shareRoute.gamefication.internal.achievement.dto.response;

import java.time.Instant;
import java.util.UUID;

/** Payload of the "achievement unlocked" popup; pushed over SSE the moment the achievement is earned. */
public record AchievementUnlockedDto(
        UUID id,
        String name,
        String description,
        Integer level,
        Integer exp,
        String image,
        Instant achievedAt
) {}
