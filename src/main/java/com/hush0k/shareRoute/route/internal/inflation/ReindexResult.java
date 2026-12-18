package com.hush0k.shareRoute.route.internal.inflation;

import java.math.BigDecimal;
import java.util.UUID;

/** Outcome of moving one route's prices from {@code fromYear} to {@code toYear}. */
public record ReindexResult(
        UUID routeId,
        String country,
        int fromYear,
        int toYear,
        /** Prices were multiplied by this. Below 1 when moving back in time. */
        BigDecimal factor,
        BigDecimal totalBefore,
        BigDecimal totalAfter
) {
}
