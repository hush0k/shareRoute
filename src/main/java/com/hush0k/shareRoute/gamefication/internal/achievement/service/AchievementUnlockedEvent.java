package com.hush0k.shareRoute.gamefication.internal.achievement.service;

import java.util.UUID;

/** Internal event: the user has just completed an achievement. */
public record AchievementUnlockedEvent(UUID userId, UUID achievementId) {}
