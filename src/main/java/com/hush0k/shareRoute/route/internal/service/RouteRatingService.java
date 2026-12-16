package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.domain.RouteRating;
import com.hush0k.shareRoute.route.internal.dto.response.RouteRatingDto;
import com.hush0k.shareRoute.route.internal.exception.RouteSelfRatingException;
import com.hush0k.shareRoute.route.internal.repository.RouteRatingRepository;
import com.hush0k.shareRoute.route.internal.repository.RouteRatingRepository.RatingStats;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class RouteRatingService {

    private final RouteRatingRepository routeRatingRepository;
    private final RouteAccessService routeAccessService;

    /** Sets or changes the caller's rating (1..5); returns the route's fresh rating. */
    public RouteRatingDto rate(UUID routeId, int rating, UUID userId) {
        Route route = routeAccessService.getRoute(routeId);
        if (route.getUserId().equals(userId)) {
            log.warn("User {} tried to rate their own route {}", userId, routeId);
            throw new RouteSelfRatingException(routeId);
        }
        routeRatingRepository.upsert(routeId, userId, rating);
        return getRating(routeId, userId);
    }

    /** Idempotent: removing a missing rating is not an error. */
    public RouteRatingDto removeRating(UUID routeId, UUID userId) {
        routeAccessService.getRoute(routeId);
        routeRatingRepository.deleteByRouteIdAndUserId(routeId, userId);
        return getRating(routeId, userId);
    }

    @Transactional(readOnly = true)
    public RouteRatingDto getRating(UUID routeId, UUID viewerId) {
        routeAccessService.getRoute(routeId);
        return ratingsFor(java.util.List.of(routeId), viewerId).get(routeId);
    }

    /** Ratings for many routes in two queries; routes nobody rated come back as 0.0 / 0 votes. */
    @Transactional(readOnly = true)
    public Map<UUID, RouteRatingDto> ratingsFor(Collection<UUID> routeIds, UUID viewerId) {
        Map<UUID, RouteRatingDto> result = new HashMap<>();
        if (routeIds.isEmpty()) {
            return result;
        }
        Map<UUID, Integer> mine = new HashMap<>();
        if (viewerId != null) {
            routeRatingRepository.findByUserIdAndRouteIdIn(viewerId, routeIds)
                    .forEach((RouteRating r) -> mine.put(r.getRouteId(), r.getRating()));
        }
        routeIds.forEach(id -> result.put(id, new RouteRatingDto(id, 0.0, 0, mine.get(id))));
        for (RatingStats s : routeRatingRepository.statsByRouteIds(routeIds)) {
            result.put(s.getRouteId(),
                    new RouteRatingDto(s.getRouteId(), round(s.getAverage()), s.getVotes(), mine.get(s.getRouteId())));
        }
        return result;
    }

    private static double round(Double average) {
        return average == null ? 0.0 : BigDecimal.valueOf(average).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }
}
