package com.hush0k.shareRoute.comment.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class CommentNotFoundException extends MessageKeyException {
    public CommentNotFoundException(UUID commentId) {
        super("comment.notFound", commentId);
    }
}
