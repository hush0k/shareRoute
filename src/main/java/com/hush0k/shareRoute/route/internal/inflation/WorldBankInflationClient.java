package com.hush0k.shareRoute.route.internal.inflation;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** World Bank indicator FP.CPI.TOTL.ZG: inflation, consumer prices (annual %). */
@Component
class WorldBankInflationClient implements InflationRateProvider {

    private static final String INDICATOR = "FP.CPI.TOTL.ZG";
    /** How many years back we look when the requested year is not published yet. */
    private static final int LOOKBACK_YEARS = 5;

    private final RestClient restClient;

    WorldBankInflationClient(InflationProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(15));
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(factory)
                .build();
    }

    @Override
    public Optional<Double> annualInflationPercent(String isoCode, int year) {
        List<Object> body = restClient.get()
                .uri("/country/{iso}/indicator/{indicator}?format=json&date={from}:{to}&per_page=20",
                        isoCode, INDICATOR, year - LOOKBACK_YEARS, year)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
        return latestValue(body, year);
    }

    /** Response shape: [ {paging meta}, [ {"date": "2024", "value": 4.2}, ... ] ]; the data is null when nothing matched. */
    static Optional<Double> latestValue(List<Object> body, int maxYear) {
        if (body == null || body.size() < 2 || !(body.get(1) instanceof List<?> rows)) {
            return Optional.empty();
        }
        int bestYear = Integer.MIN_VALUE;
        Double best = null;
        for (Object row : rows) {
            if (!(row instanceof Map<?, ?> entry)
                    || !(entry.get("value") instanceof Number value)
                    || !(entry.get("date") instanceof String date)) {
                continue;
            }
            int rowYear;
            try {
                rowYear = Integer.parseInt(date);
            } catch (NumberFormatException e) {
                continue;
            }
            if (rowYear <= maxYear && rowYear > bestYear) {
                bestYear = rowYear;
                best = value.doubleValue();
            }
        }
        return Optional.ofNullable(best);
    }
}
