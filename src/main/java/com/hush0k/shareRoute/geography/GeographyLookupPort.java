package com.hush0k.shareRoute.geography;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface GeographyLookupPort {
    /**
     * Validates that the country and city exist and that the city belongs to the country.
     * If only cityId is given, the country is taken from the city.
     *
     * @return the resolved country id, or null if both arguments are null
     */
    UUID resolveCountryId(UUID countryId, UUID cityId);

    /**
     * Countries and cities whose name in {@code language} contains {@code query} (case-insensitive).
     * Countries come first, then cities; at most {@code limit} items are returned, {@code total} counts all matches.
     */
    PlaceSearchResult searchPlaces(String query, String language, int limit);

    /** ISO 3166-1 alpha-2 codes of the given countries; unknown ids are absent from the result. */
    Map<UUID, String> isoCodesByCountryIds(Collection<UUID> countryIds);

    /** Country id of each given city; unknown ids are absent from the result. */
    Map<UUID, UUID> countryIdsByCityIds(Collection<UUID> cityIds);
}
