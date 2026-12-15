package com.hush0k.shareRoute.route.internal.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CoordinateDto(

        @NotNull @DecimalMin("-90") @DecimalMax("90")
        Double lat,

        @NotNull @DecimalMin("-180") @DecimalMax("180")
        Double lng

) {}
