package com.hush0k.shareRoute.followers;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface FollowersLookupPort {
    /** Those of {@code userIds} that {@code followerId} follows. */
    Set<UUID> followedAmong(UUID followerId, Collection<UUID> userIds);
}
