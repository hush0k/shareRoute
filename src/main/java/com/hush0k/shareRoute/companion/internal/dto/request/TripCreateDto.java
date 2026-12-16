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

        /** Main transport; optional if transportTypes is given. */
        TripTransportType transportType,

        @Size(max = 2000)
        String description,

        /** Country of the destination; validated against the geography module. Optional. */
        UUID countryId,

        /** Expected spending per person, in tenge. Optional. */
        @Min(0) @Max(100_000_000)
        Integer budgetPerPerson,

        @Size(max = 10)
        Set<TripTag> tags,

        /** All transport types, main first; at least one of transportType / transportTypes is required. */
        Set<TripTransportType> transportTypes,

        /** Who may ask to join; defaults to ALL. */
        JoinPolicy joinPolicy,

        /** One of the author's own routes to attach. Optional. */
        UUID routeId,

        /** Draft route plan. Optional. */
        @Size(max = 20) @Valid
        List<PlanStepDto> plan

) {}
