package com.hush0k.shareRoute.notification.internal.dto;

import com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;
import com.hush0k.shareRoute.user.UserBriefDto;

import java.time.Instant;
import java.util.UUID;

/** The client builds the localized text from {@code type} (+ actor / preview) and opens {@code targetType/targetId}. */
public record NotificationResponseDto(

        UUID id,
        Type type,
        /** Who did it; null for system notifications (achievements). */
        UserBriefDto actor,
        TargetType targetType,
        UUID targetId,
        /** The comment or join request this is about; null if none. */
        UUID refId,
        /** Beginning of the comment text, if any. */
        String preview,
        boolean read,
        Instant createdAt

) {}
