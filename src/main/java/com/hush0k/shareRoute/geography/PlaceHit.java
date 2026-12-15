package com.hush0k.shareRoute.geography;

import java.util.UUID;

/** A country or a city found by name; {@code countryName} is set for cities only. */
public record PlaceHit(UUID id, PlaceType type, String name, String countryName) {}
