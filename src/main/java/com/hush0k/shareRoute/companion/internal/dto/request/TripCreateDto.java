package com.hush0k.shareRoute.companion.internal.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record TripCreateDto(

        /** Starting point picked on the map. */
        @NotNull @DecimalMin("-90") @DecimalMax("90")
        Double originLat,

        @NotNull @DecimalMin("-180") @DecimalMax("180")
        Double originLng,

        @Size(max = 255)
        String originName,

        @NotBlank @Size(max = 255)
        String destination,

        @NotNull @FutureOrPresent
        LocalDate startDate,

        @NotNull @Min(1) @Max(365)
        Integer durationDays,

        @Size(max = 2000)
        String description

) {}
