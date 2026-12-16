package com.hush0k.shareRoute.comment.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class CommentRouteNotFoundException extends MessageKeyException {
    public CommentRouteNotFoundException(UUID routeId) {
        super("comment.routeNotFound", routeId);
    }
}
