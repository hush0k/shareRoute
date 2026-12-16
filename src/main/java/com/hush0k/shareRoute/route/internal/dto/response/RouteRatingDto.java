package com.hush0k.shareRoute.route.internal.dto.response;

import java.util.UUID;

/**
 * Rating of a route: {@code average} is 0.0 when nobody has rated it yet, {@code myRating} is null
 * when the viewer is anonymous or has not rated the route.
 */
public record RouteRatingDto(UUID routeId, double average, long ratingsCount, Integer myRating) {}
