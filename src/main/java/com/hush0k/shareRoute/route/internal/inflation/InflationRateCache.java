package com.hush0k.shareRoute.route.internal.inflation;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Per-run cache: one World Bank request per (country, year) however many routes need it. Not thread-safe. */
@Slf4j
class InflationRateCache {

    private final InflationRateProvider provider;
    private final Map<String, Optional<Double>> cache = new HashMap<>();

    InflationRateCache(InflationRateProvider provider) {
        this.provider = provider;
    }

    Optional<Double> get(String isoCode, int year) {
        return cache.computeIfAbsent(isoCode + ":" + year, key -> {
            try {
                Optional<Double> rate = provider.annualInflationPercent(isoCode, year);
                if (rate.isEmpty()) {
                    log.warn("No inflation data for {} up to {}", isoCode, year);
                }
                return rate;
            } catch (RuntimeException e) {
                log.warn("Inflation request failed for {} {}: {}", isoCode, year, e.getMessage());
                return Optional.empty();
            }
        });
    }
}
