package com.hush0k.shareRoute.post.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class PostImageNotFoundException extends MessageKeyException {
    public PostImageNotFoundException(UUID postId) {
        super("post.imageNotFound", postId);
    }
}

