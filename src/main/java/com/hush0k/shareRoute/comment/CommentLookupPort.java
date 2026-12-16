package com.hush0k.shareRoute.comment;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface CommentLookupPort {

    /** Ids of the user's comments created or edited after {@code since}. */
    List<UUID> findIdsChangedSince(UUID userId, Instant since);
}
