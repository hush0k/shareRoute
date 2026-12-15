package com.hush0k.shareRoute.media.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class MediaStorageException extends MessageKeyException {
    public MediaStorageException(String detail, Throwable cause) {
        super("media.storageUnavailable");
        if (cause != null) initCause(cause);
        this.detail = detail;
    }

    private final String detail;

    @Override
    public String getMessage() {
        return detail;
    }
}
