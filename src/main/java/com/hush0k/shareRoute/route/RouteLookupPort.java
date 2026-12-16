package com.hush0k.shareRoute.route;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public interface RouteLookupPort {
    /** Routes whose name contains {@code query} (case-insensitive), names starting with it first. */
    RouteSummaryPage searchRoutes(String query, int limit);

    /** Newest routes first; {@code page} is zero-based. */
    RouteSummaryPage latestRoutes(int page, int size);

    /** Number of routes per country id; countries without routes are absent. */
    Map<UUID, Long> countByCountryIds(Collection<UUID> countryIds);

    /** Number of routes per city id; cities without routes are absent. */
    Map<UUID, Long> countByCityIds(Collection<UUID> cityIds);

    /** Author of the route, or empty when the route does not exist. */
    Optional<UUID> findAuthorId(UUID routeId);

    /** Ids of the user's routes created or modified after {@code since}. */
    List<UUID> findIdsChangedSince(UUID userId, Instant since);
}
