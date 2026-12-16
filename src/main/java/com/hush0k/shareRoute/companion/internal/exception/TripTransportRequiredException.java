package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class TripTransportRequiredException extends MessageKeyException {
    public TripTransportRequiredException() {
        super("companion.trip.transportRequired");
    }
}
