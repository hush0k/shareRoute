package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class TripNotFoundException extends MessageKeyException {
    public TripNotFoundException(UUID tripId) {
        super("companion.trip.notFound", tripId);
    }
}
