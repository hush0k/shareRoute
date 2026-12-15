package com.hush0k.shareRoute.search.internal.dto;

import com.hush0k.shareRoute.geography.PlaceType;

import java.util.UUID;

public record PlaceHitDto(UUID id, PlaceType type, String name, String countryName, long routesCount) {}
