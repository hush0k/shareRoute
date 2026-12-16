package com.hush0k.shareRoute.companion.internal.dto.request;

import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;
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

        /** Where the trip goes. */
        @NotBlank @Size(max = 255)
        String destination,

        @NotNull @FutureOrPresent
        LocalDate startDate,

        /** Last day of the trip; must not be before startDate. */
        @NotNull
        LocalDate endDate,

        /** How many people the trip is for, the author included. */
        @NotNull @Min(1) @Max(100)
        Integer peopleCount,

        @NotNull
        TripTransportType transportType,

        @Size(max = 2000)
        String description

) {}
