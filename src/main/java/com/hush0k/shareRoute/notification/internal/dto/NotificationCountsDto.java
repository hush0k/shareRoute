package com.hush0k.shareRoute.notification.internal.dto;

import com.hush0k.shareRoute.notification.internal.enums.NotificationGroup;

import java.util.Map;

/** Notification counts per group (every group is present, 0 if empty) and overall. */
public record NotificationCountsDto(long total, long unread, Map<NotificationGroup, GroupCount> groups) {

    public record GroupCount(long total, long unread) {}
}
