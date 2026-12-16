package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class DuplicateJoinRequestException extends MessageKeyException {
    public DuplicateJoinRequestException(UUID tripId) {
        super("companion.request.duplicate", tripId);
    }
}
