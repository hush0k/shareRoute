package com.hush0k.shareRoute.route.internal.inflation;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;

/** Per-run cache: one World Bank request per country however many routes and years need it. Not thread-safe. */
@Slf4j
class InflationRateCache {

    /** How many years back we look when the requested year is not published yet. */
    private static final int LOOKBACK_YEARS = 5;

    private final InflationRateProvider provider;
    private final Map<String, NavigableMap<Integer, Double>> series = new HashMap<>();

    InflationRateCache(InflationRateProvider provider) {
        this.provider = provider;
    }

    /** Inflation in percent for the year, or the latest earlier published value (up to 5 years back). */
    Optional<Double> get(String isoCode, int year) {
        NavigableMap<Integer, Double> byYear = series.computeIfAbsent(isoCode, iso -> {
            try {
                return new TreeMap<>(provider.annualInflationByYear(iso));
            } catch (RuntimeException e) {
                log.warn("Inflation request failed for {}: {}", iso, e.getMessage());
                return new TreeMap<>();
            }
        });
        var entry = byYear.floorEntry(year);
        if (entry == null || year - entry.getKey() > LOOKBACK_YEARS) {
            log.warn("No inflation data for {} up to {}", isoCode, year);
            return Optional.empty();
        }
        return Optional.of(entry.getValue());
    }
}
