package com.hush0k.shareRoute.sync.internal.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Ids of the caller's own content that changed since the requested moment.
 * Fetch each changed id through the regular GET endpoints; drop each deleted id locally.
 * Use {@code serverTime} as the next {@code since}.
 */
public record SyncResponseDto(
        Instant serverTime,
        Changes posts,
        Changes routes,
        Changes comments
) {
    public record Changes(List<UUID> changed, List<UUID> deleted) {}
}
