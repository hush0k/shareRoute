package com.hush0k.shareRoute.gamefication.internal.achievement.exceptions;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class AchievementConditionNotFoundException extends MessageKeyException {
    public AchievementConditionNotFoundException(UUID conditionId) {
        super("achievement.condition.notFound", conditionId);
    }
}
