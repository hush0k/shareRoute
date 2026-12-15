package com.hush0k.shareRoute.gamefication.internal.achievement.dto.request;

import java.util.UUID;

import com.hush0k.shareRoute.gamefication.internal.achievement.enums.ConditionType;

import java.util.Map;

public record AchievementConditionUpdateDto(
        UUID id,
        ConditionType conditionType,
        Long numberOfAction,
        Map<String, Object> metadata
) {}
