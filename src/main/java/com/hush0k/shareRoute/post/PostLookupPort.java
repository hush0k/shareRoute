package com.hush0k.shareRoute.post;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostLookupPort {
    /** Newest posts that have at least one photo; {@code page} is zero-based. */
    PostTilePage latestPostsWithPhotos(int page, int size);

    /** Author of the post, or empty when the post does not exist. */
    Optional<UUID> findAuthorId(UUID postId);

    /** Ids of the user's posts created or modified after {@code since}. */
    List<UUID> findIdsChangedSince(UUID userId, Instant since);
}
