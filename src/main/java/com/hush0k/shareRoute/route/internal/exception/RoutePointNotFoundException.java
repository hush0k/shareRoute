package com.hush0k.shareRoute.route.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class RoutePointNotFoundException extends MessageKeyException {
    public RoutePointNotFoundException(UUID pointId, UUID routeId) {
        super("route.point.notFound", pointId, routeId);
    }
}
