package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class TripClosedException extends MessageKeyException {
    public TripClosedException(UUID tripId) {
        super("companion.trip.closed", tripId);
    }
}
