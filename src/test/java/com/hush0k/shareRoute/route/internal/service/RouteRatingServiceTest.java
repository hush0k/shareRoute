package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.domain.RouteRating;
import com.hush0k.shareRoute.route.internal.dto.response.RouteRatingDto;
import com.hush0k.shareRoute.route.internal.exception.RouteSelfRatingException;
import com.hush0k.shareRoute.route.internal.repository.RouteRatingRepository;
import com.hush0k.shareRoute.route.internal.repository.RouteRatingRepository.RatingStats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouteRatingServiceTest {

    @Mock RouteRatingRepository ratingRepository;
    @Mock RouteAccessService routeAccessService;

    @InjectMocks RouteRatingService service;

    private final UUID routeId = UUID.randomUUID();
    private final UUID authorId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    private Route route() {
        Route route = new Route();
        route.setId(routeId);
        route.setUserId(authorId);
        return route;
    }

    private static RatingStats stats(UUID id, Double avg, long votes) {
        return new RatingStats() {
            public UUID getRouteId() { return id; }
            public Double getAverage() { return avg; }
            public long getVotes() { return votes; }
        };
    }

    @Test
    void rateUpsertsAndReturnsRoundedAverageWithMyRating() {
        when(routeAccessService.getRoute(routeId)).thenReturn(route());
        RouteRating mine = new RouteRating();
        mine.setRouteId(routeId);
        mine.setRating(4);
        when(ratingRepository.findByUserIdAndRouteIdIn(userId, List.of(routeId))).thenReturn(List.of(mine));
        when(ratingRepository.statsByRouteIds(List.of(routeId))).thenReturn(List.of(stats(routeId, 4.3333, 3)));

        RouteRatingDto dto = service.rate(routeId, 4, userId);

        verify(ratingRepository).upsert(routeId, userId, 4);
        assertThat(dto).isEqualTo(new RouteRatingDto(routeId, 4.3, 3, 4));
    }

    @Test
    void ownRouteCannotBeRated() {
        when(routeAccessService.getRoute(routeId)).thenReturn(route());

        assertThatThrownBy(() -> service.rate(routeId, 5, authorId)).isInstanceOf(RouteSelfRatingException.class);
        verify(ratingRepository, never()).upsert(routeId, authorId, 5);
    }

    @Test
    void unratedRouteHasZeroAverageAndNoMyRating() {
        when(ratingRepository.statsByRouteIds(anyCollection())).thenReturn(List.of());

        Map<UUID, RouteRatingDto> result = service.ratingsFor(List.of(routeId), null);

        assertThat(result.get(routeId)).isEqualTo(new RouteRatingDto(routeId, 0.0, 0, null));
        verify(ratingRepository, never()).upsert(routeId, userId, 1);
    }
}
