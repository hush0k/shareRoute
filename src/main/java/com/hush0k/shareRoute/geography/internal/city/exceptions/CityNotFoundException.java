package com.hush0k.shareRoute.geography.internal.city.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class CityNotFoundException extends MessageKeyException {
    public CityNotFoundException(UUID cityId) {
        super("city.notFound", cityId);
    }
}
