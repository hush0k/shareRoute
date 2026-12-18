package com.hush0k.shareRoute.route.internal.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

/** Sum of all point prices of a route; currencies are not distinguished. */
public record RouteTotalCostDto(
        UUID routeId,
        BigDecimal apartments,
        BigDecimal food,
        BigDecimal transportation,
        BigDecimal tickets,
        BigDecimal other,
        BigDecimal total
) {}
