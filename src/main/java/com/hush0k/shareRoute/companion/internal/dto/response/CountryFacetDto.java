package com.hush0k.shareRoute.companion.internal.dto.response;

import java.util.UUID;

/** Number of listed trips going to a country. */
public record CountryFacetDto(UUID countryId, long count) {}
