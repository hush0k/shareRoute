package com.hush0k.shareRoute.notification.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class NotificationNotFoundException extends MessageKeyException {
    public NotificationNotFoundException(UUID id) {
        super("notification.notFound", id);
    }
}
