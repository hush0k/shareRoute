package com.hush0k.shareRoute.followers;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public interface FollowersLookupPort {
    /** Those of {@code userIds} that {@code followerId} follows. */
    Set<UUID> followedAmong(UUID followerId, Collection<UUID> userIds);

    /**
     * For each of {@code userIds}: how many of the people {@code viewerId} follows also follow that user.
     * Users with no such people are absent from the map.
     */
    Map<UUID, Long> mutualFollowCounts(UUID viewerId, Collection<UUID> userIds);
}
