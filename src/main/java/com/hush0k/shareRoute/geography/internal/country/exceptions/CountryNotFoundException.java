package com.hush0k.shareRoute.geography.internal.country.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class CountryNotFoundException extends MessageKeyException {
    public CountryNotFoundException(UUID countryId) {
        super("country.notFound", countryId);
    }
}
