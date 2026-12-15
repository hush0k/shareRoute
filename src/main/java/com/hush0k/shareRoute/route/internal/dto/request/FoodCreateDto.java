package com.hush0k.shareRoute.route.internal.dto.request;

import com.hush0k.shareRoute.route.internal.enums.FoodPlaceType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record FoodCreateDto(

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

        FoodPlaceType foodPlaceType,

        @Size(max = 255)
        String food,

        @Min(1) @Max(5)
        Integer rating

) {}
