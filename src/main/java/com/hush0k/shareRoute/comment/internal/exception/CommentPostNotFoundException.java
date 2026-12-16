package com.hush0k.shareRoute.comment.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class CommentPostNotFoundException extends MessageKeyException {
    public CommentPostNotFoundException(UUID postId) {
        super("comment.postNotFound", postId);
    }
}
