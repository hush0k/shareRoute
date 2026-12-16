package com.hush0k.shareRoute.companion.internal.dto.request;

import com.hush0k.shareRoute.companion.internal.enums.TripTag;
import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Filters of the trip list; every field is optional (null / empty = no restriction). */
public record TripFilter(
        /** Case-insensitive substring of destination or originName. */
        String destination,
        List<UUID> countryIds,
        /** Trips that overlap [dateFrom, dateTo]. */
        LocalDate dateFrom,
        LocalDate dateTo,
        Integer budgetMin,
        Integer budgetMax,
        /** At least this many free seats (peopleCount - author - accepted); hasFreeSeats means 1. */
        Integer minFreeSeats,
        List<TripTransportType> transportTypes,
        /** A trip matches if it has any of these tags. */
        List<TripTag> tags,
        /** When set, lists this user's own trips (open and closed, past and upcoming) instead of the public list. */
        UUID ownerId
) {

    public TripFilter withoutCountries() {
        return new TripFilter(destination, null, dateFrom, dateTo, budgetMin, budgetMax, minFreeSeats,
                transportTypes, tags, ownerId);
    }
}
