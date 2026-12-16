package com.hush0k.shareRoute.companion.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class InvalidPeopleCountException extends MessageKeyException {
    public InvalidPeopleCountException(int minimum) {
        super("companion.trip.invalidPeopleCount", minimum);
    }
}
