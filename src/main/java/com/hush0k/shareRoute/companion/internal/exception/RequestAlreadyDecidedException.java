package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class RequestAlreadyDecidedException extends MessageKeyException {
    public RequestAlreadyDecidedException(UUID requestId) {
        super("companion.request.alreadyDecided", requestId);
    }
}
