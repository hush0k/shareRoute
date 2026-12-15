package com.hush0k.shareRoute.route.internal.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record TicketCreateDto(

        @NotBlank @Size(max = 255)
        String name,

        @Size(max = 2048)
        String website,

        @Size(max = 50)
        String phoneNumber,

        @Size(max = 2000)
        String description,

        @PositiveOrZero
        BigDecimal price,

        @Pattern(regexp = "[A-Z]{3}")
        String currency,

        @Min(1)
        Integer quantity

) {
    public TicketCreateDto {
        quantity = quantity == null ? 1 : quantity;
    }
}
