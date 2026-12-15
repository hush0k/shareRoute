package com.hush0k.shareRoute.route.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class RouteNotFoundException extends MessageKeyException {
    public RouteNotFoundException(UUID routeId) {
        super("route.notFound", routeId);
    }
}
