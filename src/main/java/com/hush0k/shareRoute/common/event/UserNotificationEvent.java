package com.hush0k.shareRoute.common.event;

import java.util.UUID;

/**
 * Published by any module when something happened that a user should be told about; the notification module
 * stores it and pushes it in real time. Lives in common so producers don't depend on the notification module.
 *
 * @param recipientId who is notified
 * @param actorId     who caused it (null for system events such as achievements)
 * @param targetType  what the client should open
 * @param targetId    id of that post / route / trip / user / achievement
 * @param refId       secondary id: the comment or the join request (null if none)
 * @param preview     short text snippet, e.g. the beginning of a comment (null if none)
 */
public record UserNotificationEvent(UUID recipientId, UUID actorId, Type type, TargetType targetType,
                                    UUID targetId, UUID refId, String preview) {

    public enum Type { FOLLOW, POST_LIKE, COMMENT_LIKE, COMMENT, REPLY, JOIN_REQUEST, JOIN_ACCEPTED, JOIN_REJECTED, ACHIEVEMENT, RANK_UP }

    public enum TargetType { USER, POST, ROUTE, TRIP, ACHIEVEMENT, RANK }

    public static String snippet(String text) {
        if (text == null) return null;
        String s = text.strip();
        return s.length() <= 100 ? s : s.substring(0, 100) + "…";
    }
}
