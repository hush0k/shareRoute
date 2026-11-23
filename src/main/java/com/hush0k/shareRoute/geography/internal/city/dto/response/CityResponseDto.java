package com.hush0k.shareRoute.geography.internal.city.dto.response;

import java.util.UUID;

import com.hush0k.shareRoute.geography.internal.city.enums.CityType;

public record CityResponseDto(
        UUID id,
        UUID countryId,
        String originalName,
        CityType cityType,
        Double latitude,
        Double longitude,
        String timezone
) {}
