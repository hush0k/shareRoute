package com.hush0k.shareRoute.route.internal.dto.response;

import com.hush0k.shareRoute.route.internal.enums.Category;
import com.hush0k.shareRoute.route.internal.enums.OtherExpenseType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OtherResponseDto(

        UUID id,
        UUID routeId,
        String name,
        String website,
        String phoneNumber,
        Category category,
        String description,
        BigDecimal price,
        String currency,
        OtherExpenseType otherExpenseType,
        Instant createdAt,
        Instant updatedAt

) {}
