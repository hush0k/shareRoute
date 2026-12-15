package com.hush0k.shareRoute.search.internal.dto;

public record SearchResponseDto(
        SearchSection<PersonHitDto> people,
        SearchSection<RouteHitDto> routes,
        SearchSection<PlaceHitDto> places
) {}
