package com.hush0k.shareRoute.route.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class InvalidRouteDatesException extends MessageKeyException {
    public InvalidRouteDatesException() {
        super("route.invalidDates");
    }
}
