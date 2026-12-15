package com.hush0k.shareRoute.route.internal.dto.response;

import com.hush0k.shareRoute.route.internal.enums.Category;
import com.hush0k.shareRoute.route.internal.enums.FoodPlaceType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record FoodResponseDto(

        UUID id,
        UUID routeId,
        String name,
        String website,
        String phoneNumber,
        Category category,
        String description,
        BigDecimal price,
        String currency,
        FoodPlaceType foodPlaceType,
        String food,
        Integer rating,
        Instant createdAt,
        Instant updatedAt

) {}
