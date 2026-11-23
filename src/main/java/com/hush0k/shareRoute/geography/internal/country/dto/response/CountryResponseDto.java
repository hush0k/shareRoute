package com.hush0k.shareRoute.geography.internal.country.dto.response;

import java.util.UUID;

public record CountryResponseDto(
        UUID id,
        String isoCode,
        String phoneCode,
        String currency
) {}
