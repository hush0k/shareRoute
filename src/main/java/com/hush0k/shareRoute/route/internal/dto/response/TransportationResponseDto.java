package com.hush0k.shareRoute.route.internal.dto.response;

import com.hush0k.shareRoute.route.internal.enums.Category;
import com.hush0k.shareRoute.route.internal.enums.TransportType;
import com.hush0k.shareRoute.route.internal.enums.FuelType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransportationResponseDto(

        UUID id,
        UUID routeId,
        String name,
        String website,
        String phoneNumber,
        Category category,
        String description,
        BigDecimal price,
        String currency,
        TransportType transportType,
        FuelType fuelType,
        UUID cityFromId,
        UUID cityToId,
        boolean roundTrip,
        Integer distanceKm,
        Instant createdAt,
        Instant updatedAt

) {}
