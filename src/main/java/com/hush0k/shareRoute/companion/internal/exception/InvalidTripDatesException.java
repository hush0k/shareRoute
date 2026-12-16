package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class InvalidTripDatesException extends MessageKeyException {
    public InvalidTripDatesException() {
        super("companion.trip.invalidDates");
    }
}
