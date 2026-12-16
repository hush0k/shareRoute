package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class JoinNotAllowedException extends MessageKeyException {
    public JoinNotAllowedException(UUID tripId) {
        super("companion.request.notAllowed", tripId);
    }
}
