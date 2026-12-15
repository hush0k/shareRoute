package com.hush0k.shareRoute.route.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class RouteMediaNotFoundException extends MessageKeyException {
    public RouteMediaNotFoundException(UUID mediaId, UUID routeId) {
        super("route.media.notFound", mediaId, routeId);
    }
}
