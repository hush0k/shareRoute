package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class TripRouteNotFoundException extends MessageKeyException {
    public TripRouteNotFoundException(UUID routeId) {
        super("companion.trip.routeNotFound", routeId);
    }
}
