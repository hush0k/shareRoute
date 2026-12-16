package com.hush0k.shareRoute.route.internal.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record RouteRatingRequestDto(

        @NotNull
        @Min(1)
        @Max(5)
        Integer rating

) {}
