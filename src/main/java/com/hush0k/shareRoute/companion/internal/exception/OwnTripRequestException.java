package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

import java.util.UUID;

public class OwnTripRequestException extends MessageKeyException {
    public OwnTripRequestException(UUID tripId) {
        super("companion.request.ownTrip", tripId);
    }
}
