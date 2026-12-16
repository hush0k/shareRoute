package com.hush0k.shareRoute.comment.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class CommentAccessDeniedException extends MessageKeyException {
    public CommentAccessDeniedException(UUID commentId) {
        super("comment.accessDenied", commentId);
    }
}
