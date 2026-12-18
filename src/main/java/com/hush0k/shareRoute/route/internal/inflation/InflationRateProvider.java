package com.hush0k.shareRoute.route.internal.inflation;

import java.util.Map;

public interface InflationRateProvider {

    /**
     * Published annual consumer price inflation of the country, in percent, by year (years without a value are absent).
     *
     * @param isoCode ISO 3166-1 alpha-2 country code
     * @throws RuntimeException if the data source is unreachable
     */
    Map<Integer, Double> annualInflationByYear(String isoCode);
}
