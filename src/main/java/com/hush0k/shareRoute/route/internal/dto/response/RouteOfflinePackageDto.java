package com.hush0k.shareRoute.route.internal.dto.response;

import java.time.Instant;
import java.util.List;

/** Everything about a route in one response, for saving on the device and reading without a network. */
public record RouteOfflinePackageDto(
        RouteResponseDto route,
        List<ApartmentResponseDto> apartments,
        List<FoodResponseDto> foods,
        List<TicketResponseDto> tickets,
        List<TransportationResponseDto> transportations,
        List<OtherResponseDto> others,
        List<RouteMediaResponseDto> media,
        Instant generatedAt
) {}
