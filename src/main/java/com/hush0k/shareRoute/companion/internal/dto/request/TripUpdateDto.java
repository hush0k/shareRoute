package com.hush0k.shareRoute.companion.internal.dto.request;

import com.hush0k.shareRoute.companion.internal.enums.JoinPolicy;
import com.hush0k.shareRoute.companion.internal.enums.TripTag;
import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Partial update of a trip: a null field is left unchanged; a collection that is sent replaces the old one. */
public record TripUpdateDto(

        @DecimalMin("-90") @DecimalMax("90")
        Double originLat,

        @DecimalMin("-180") @DecimalMax("180")
        Double originLng,

        @Size(max = 255)
        String originName,

        @Size(min = 1, max = 255)
        String destination,

        @FutureOrPresent
        LocalDate startDate,

        LocalDate endDate,

        /** Must not be lower than the author plus the companions already accepted. */
        @Min(1) @Max(100)
        Integer peopleCount,

        @Size(min = 1)
        Set<TripTransportType> transportTypes,

        @Size(max = 2000)
        String description,

        UUID countryId,

        @Min(0) @Max(100_000_000)
        Integer budgetPerPerson,

        @Size(max = 10)
        Set<TripTag> tags,

        JoinPolicy joinPolicy,

        /** One of the author's own routes to attach. */
        UUID routeId,

        @Size(max = 20) @Valid
        List<PlanStepDto> plan

) {}
