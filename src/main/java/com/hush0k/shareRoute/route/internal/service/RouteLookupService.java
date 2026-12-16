package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.route.RouteLookupPort;
import com.hush0k.shareRoute.route.RouteSummary;
import com.hush0k.shareRoute.route.RouteSummaryPage;
import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.domain.RouteMedia;
import com.hush0k.shareRoute.route.internal.dto.response.RouteRatingDto;
import com.hush0k.shareRoute.route.internal.repository.RouteMediaRepository;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.function.Function;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RouteLookupService implements RouteLookupPort {

    private final RouteRepository routeRepository;
    private final RouteMediaRepository routeMediaRepository;
    private final RouteRatingService routeRatingService;

    @Override
    public RouteSummaryPage searchRoutes(String query, int limit) {
        return toSummaries(routeRepository.search(query.trim(), PageRequest.of(0, limit)));
    }

    @Override
    public RouteSummaryPage latestRoutes(int page, int size) {
        return toSummaries(routeRepository.findByStatusOrderByCreatedAtDesc(PublicationStatus.PUBLISHED, PageRequest.of(page, size)));
    }

    @Override
    public Map<UUID, Long> countByCountryIds(Collection<UUID> countryIds) {
        return countByIds(countryIds, routeRepository::countByCountryIds);
    }

    @Override
    public Map<UUID, Long> countByCityIds(Collection<UUID> cityIds) {
        return countByIds(cityIds, routeRepository::countByCityIds);
    }

    @Override
    public java.util.Optional<UUID> findAuthorId(UUID routeId) {
        return routeRepository.findById(routeId)
                .filter(route -> route.getStatus() == PublicationStatus.PUBLISHED)
                .map(Route::getUserId);
    }

    @Override
    public List<UUID> findIdsChangedSince(UUID userId, java.time.Instant since) {
        return routeRepository.findIdsChangedSince(userId, since);
    }

    private static Map<UUID, Long> countByIds(Collection<UUID> ids, Function<Collection<UUID>, List<Object[]>> query) {
        Map<UUID, Long> counts = new HashMap<>();
        if (ids.isEmpty()) {
            return counts;
        }
        for (Object[] row : query.apply(ids)) {
            counts.put((UUID) row[0], (Long) row[1]);
        }
        return counts;
    }

    private RouteSummaryPage toSummaries(Page<Route> page) {
        List<UUID> ids = page.getContent().stream().map(Route::getId).toList();
        Map<UUID, RouteMedia> covers = ids.isEmpty() ? Map.of() : routeMediaRepository.findCovers(ids).stream()
                .collect(Collectors.toMap(RouteMedia::getRouteId, Function.identity(), (a, b) -> a));
        Map<UUID, RouteRatingDto> ratings = routeRatingService.ratingsFor(ids, null);
        List<RouteSummary> items = page.getContent().stream().map(route -> {
            RouteMedia cover = covers.get(route.getId());
            return new RouteSummary(route.getId(), route.getName(), route.getUserId(), route.getDistanceKilometers(),
                    daysOf(route), cover == null ? null : cover.getFullUrl(), cover == null ? null : cover.getThumbUrl(),
                    ratings.get(route.getId()).average(), ratings.get(route.getId()).ratingsCount(),
                    route.getCommentsCount());
        }).toList();
        return new RouteSummaryPage(items, page.getTotalElements(), page.getTotalPages());
    }

    // Inclusive number of days, null when the dates are unknown
    private static Integer daysOf(Route route) {
        if (route.getStartedAt() == null || route.getEndedAt() == null) {
            return null;
        }
        return (int) ChronoUnit.DAYS.between(route.getStartedAt(), route.getEndedAt()) + 1;
    }
}
