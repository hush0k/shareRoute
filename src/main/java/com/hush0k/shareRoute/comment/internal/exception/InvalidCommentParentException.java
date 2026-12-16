package com.hush0k.shareRoute.comment.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class InvalidCommentParentException extends MessageKeyException {
    public InvalidCommentParentException(UUID parentId, UUID postId) {
        super("comment.invalidParent", parentId, postId);
    }
}
