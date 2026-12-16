package com.hush0k.shareRoute.gamefication;

/** Experience points granted for actions; single source of truth for the reward table. */
public enum ExpReward {
    LIKE_RECEIVED(2),
    COMMENT_CREATED(10),
    POST_CREATED(25),
    ROUTE_CREATED(50),
    /** Bonus for an unlocked achievement; the actual amount comes from the achievement. */
    ACHIEVEMENT(0);

    private final int points;

    ExpReward(int points) {
        this.points = points;
    }

    public int points() {
        return points;
    }
}
