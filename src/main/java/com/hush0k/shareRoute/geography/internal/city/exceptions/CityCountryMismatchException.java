package com.hush0k.shareRoute.geography.internal.city.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class CityCountryMismatchException extends MessageKeyException {
    public CityCountryMismatchException(UUID cityId, UUID countryId) {
        super("city.countryMismatch", cityId, countryId);
    }
}
