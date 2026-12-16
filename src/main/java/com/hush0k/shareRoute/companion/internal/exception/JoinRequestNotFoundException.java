package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class JoinRequestNotFoundException extends MessageKeyException {
    public JoinRequestNotFoundException(UUID requestId) {
        super("companion.request.notFound", requestId);
    }
}
