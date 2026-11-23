package com.hush0k.shareRoute.geography.internal.cityTranslation.dto.response;

import java.util.UUID;

public record CityTranslationResponseDto(
        UUID id,
        UUID cityId,
        UUID countryId,
        String name,
        String originalName,
        Double latitude,
        Double longitude,
        String timezone,
        String languageCode
) {}
