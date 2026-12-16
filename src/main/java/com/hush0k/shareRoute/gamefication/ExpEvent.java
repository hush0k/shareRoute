package com.hush0k.shareRoute.gamefication;

import java.util.UUID;

/**
 * Published by other modules when a user earns (or loses, if the action is undone) experience.
 * {@code delta} is negative for a revoked reward; the total never drops below zero.
 */
public record ExpEvent(UUID userId, ExpReward reward, int delta) {

    public static ExpEvent award(UUID userId, ExpReward reward) {
        return new ExpEvent(userId, reward, reward.points());
    }

    public static ExpEvent revoke(UUID userId, ExpReward reward) {
        return new ExpEvent(userId, reward, -reward.points());
    }
}
