package com.hush0k.shareRoute.post.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class PostImagesLimitException extends MessageKeyException {
    public PostImagesLimitException(int max) {
        super("post.imagesLimit", max);
    }
}
