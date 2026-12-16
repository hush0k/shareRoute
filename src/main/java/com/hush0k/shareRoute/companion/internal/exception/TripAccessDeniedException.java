package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class TripAccessDeniedException extends MessageKeyException {
    public TripAccessDeniedException(UUID tripId) {
        super("companion.trip.accessDenied", tripId);
    }
}
