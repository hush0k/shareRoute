package com.hush0k.shareRoute.geography.internal.countryTranslation.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class CountryTranslationNotFoundException extends MessageKeyException {
    public CountryTranslationNotFoundException(UUID countryId, String languageCode) {
        super("country.translation.notFoundByCountryAndLanguage", countryId, languageCode);
    }
}
