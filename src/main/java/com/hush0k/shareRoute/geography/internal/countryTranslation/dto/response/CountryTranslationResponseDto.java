package com.hush0k.shareRoute.geography.internal.countryTranslation.dto.response;

import java.util.UUID;

public record CountryTranslationResponseDto(
        UUID id,
        UUID countryId,
        String name,
        String isoCode,
        String phoneCode,
        String currency,
        String languageCode
) {}
