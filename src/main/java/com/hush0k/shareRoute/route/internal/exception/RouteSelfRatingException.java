package com.hush0k.shareRoute.route.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class RouteSelfRatingException extends MessageKeyException {
    public RouteSelfRatingException(UUID routeId) {
        super("route.selfRating", routeId);
    }
}
