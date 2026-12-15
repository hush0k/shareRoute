package com.hush0k.shareRoute.route;

import java.util.Collection;
import java.util.Map;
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
}
