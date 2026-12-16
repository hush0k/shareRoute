package com.hush0k.shareRoute.route.internal.dto.request;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.route.internal.dto.CoordinateDto;
import com.hush0k.shareRoute.route.internal.enums.Difficulty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record RouteCreateDto(

        @NotBlank @Size(max = 255)
        String name,

        Difficulty difficulty,

        UUID countryId,

        UUID cityId,

        LocalDate startedAt,

        LocalDate endedAt,

        @Positive
        Integer travelersCount,

        @PositiveOrZero
        BigDecimal distanceKilometers,

        @Size(min = 2, max = 10000)
        List<@NotNull @Valid CoordinateDto> path,

        @Size(max = 5000)
        String description,

        /** Client-generated id for offline use: resending the same clientId returns the already created route. */
        UUID clientId,

        /** PUBLISHED (default) or DRAFTED: a draft is visible only to its author until published. */
        PublicationStatus status

) {
    public RouteCreateDto {
        status = status == null ? PublicationStatus.PUBLISHED : status;
    }
}
