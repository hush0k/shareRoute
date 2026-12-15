package com.hush0k.shareRoute.media.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class InvalidImageException extends MessageKeyException {
    public InvalidImageException(String reason) {
        super("media.invalidImage", reason);
    }
}
