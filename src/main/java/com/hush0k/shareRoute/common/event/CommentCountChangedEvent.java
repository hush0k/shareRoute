package com.hush0k.shareRoute.common.event;

import java.util.UUID;

/**
 * Published by the comment module when comments are added to / removed from a post or a route
 * ({@code delta} is negative on removal, replies included), so the owning module can keep its
 * denormalized {@code comments_count} up to date without depending on the comment module.
 */
public record CommentCountChangedEvent(Target target, UUID targetId, int delta) {

    public enum Target { POST, ROUTE }
}
