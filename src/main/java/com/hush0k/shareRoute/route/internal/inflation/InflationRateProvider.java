package com.hush0k.shareRoute.route.internal.inflation;

import java.util.Optional;

public interface InflationRateProvider {

    /**
     * Annual consumer price inflation of the country, in percent.
     * If the value for {@code year} is not published yet, the latest earlier value is used.
     *
     * @param isoCode ISO 3166-1 alpha-2 country code
     * @return empty if the country has no data at all
     * @throws RuntimeException if the data source is unreachable
     */
    Optional<Double> annualInflationPercent(String isoCode, int year);
}
