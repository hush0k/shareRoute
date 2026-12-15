package com.hush0k.shareRoute.route.internal.dto.response;

import com.hush0k.shareRoute.route.internal.enums.Category;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TicketResponseDto(

        UUID id,
        UUID routeId,
        String name,
        String website,
        String phoneNumber,
        Category category,
        String description,
        BigDecimal price,
        String currency,
        Integer quantity,
        BigDecimal totalPrice,
        Instant createdAt,
        Instant updatedAt

) {}
