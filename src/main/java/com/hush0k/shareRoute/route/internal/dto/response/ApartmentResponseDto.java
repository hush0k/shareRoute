package com.hush0k.shareRoute.route.internal.dto.response;

import com.hush0k.shareRoute.route.internal.enums.Category;
import com.hush0k.shareRoute.route.internal.enums.MealPlan;
import com.hush0k.shareRoute.route.internal.enums.AccommodationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ApartmentResponseDto(

        UUID id,
        UUID routeId,
        String name,
        String website,
        String phoneNumber,
        Category category,
        String description,
        BigDecimal price,
        String currency,
        Integer numberOfNights,
        Integer numberOfGuests,
        MealPlan mealPlan,
        AccommodationType accommodationType,
        Instant createdAt,
        Instant updatedAt

) {}
