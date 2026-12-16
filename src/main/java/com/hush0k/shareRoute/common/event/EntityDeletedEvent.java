package com.hush0k.shareRoute.common.event;

import java.util.UUID;

/**
 * Published when a user-owned entity is deleted, so offline clients can learn about the deletion
 * through the sync endpoint. {@code ownerId} is the author of the deleted entity.
 */
public record EntityDeletedEvent(UUID ownerId, Type type, UUID entityId) {

    public enum Type { POST, ROUTE, COMMENT }
}
