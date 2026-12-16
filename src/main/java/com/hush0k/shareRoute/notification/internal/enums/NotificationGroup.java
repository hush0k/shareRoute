package com.hush0k.shareRoute.notification.internal.enums;

import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;

import java.util.Set;

/** Tabs / filters of the notification list. */
public enum NotificationGroup {
    FOLLOWS(Type.FOLLOW),
    LIKES(Type.POST_LIKE, Type.COMMENT_LIKE),
    COMMENTS(Type.COMMENT, Type.REPLY),
    COMPANIONS(Type.JOIN_REQUEST, Type.JOIN_ACCEPTED, Type.JOIN_REJECTED),
    ACHIEVEMENTS(Type.ACHIEVEMENT, Type.RANK_UP);

    private final Set<Type> types;

    NotificationGroup(Type... types) {
        this.types = Set.of(types);
    }

    public Set<Type> types() {
        return types;
    }

    public static NotificationGroup of(Type type) {
        for (NotificationGroup g : values()) {
            if (g.types.contains(type)) return g;
        }
        throw new IllegalArgumentException("No group for " + type);
    }
}
