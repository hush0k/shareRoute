package com.hush0k.shareRoute.user;

import java.util.OptionalInt;
import java.util.UUID;

public interface UserExpPort {

    /** Atomically adds {@code delta} (may be negative, total is clamped at 0); empty if the user does not exist. */
    OptionalInt addExp(UUID userId, int delta);

    void setRank(UUID userId, UUID rankId);
}
