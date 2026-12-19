package com.hush0k.shareRoute.route.internal.inflation;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Duration;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** World Bank indicator FP.CPI.TOTL.ZG: inflation, consumer prices (annual %). */
@Slf4j
@Component
class WorldBankInflationClient implements InflationRateProvider {

    private static final String INDICATOR = "FP.CPI.TOTL.ZG";
    private static final int ATTEMPTS = 3;

    private final RestClient restClient;
    private final int historyFromYear;

    WorldBankInflationClient(InflationProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(30)); // the World Bank API is sometimes slow
        this.historyFromYear = properties.historyFromYear();
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(factory)
                .build();
    }

    /** One request returns the whole series of the country; failed requests are retried. */
    @Override
    public Map<Integer, Double> annualInflationByYear(String isoCode) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            try {
                List<Object> body = restClient.get()
                        .uri("/country/{iso}/indicator/{indicator}?format=json&per_page=50&date={from}:{to}",
                                isoCode, INDICATOR, historyFromYear, Year.now().getValue())
                        .retrieve()
                        .body(new ParameterizedTypeReference<>() {});
                return parseSeries(body);
            } catch (RuntimeException e) {
                // an error page of the World Bank is a whole HTML document: keep only the status in logs
                String reason = e instanceof RestClientResponseException r ? "HTTP " + r.getStatusCode().value() : e.getMessage();
                last = new IllegalStateException("World Bank request failed: " + reason, e);
                log.warn("World Bank request for {} failed (attempt {}/{}): {}", isoCode, attempt, ATTEMPTS, reason);
                if (attempt < ATTEMPTS) {
                    try {
                        Thread.sleep(2000L * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw last;
                    }
                }
            }
        }
        throw last;
    }

    /** Response shape: [ {paging meta}, [ {"date": "2024", "value": 4.2}, ... ] ]; the data is null when nothing matched. */
    static Map<Integer, Double> parseSeries(List<Object> body) {
        Map<Integer, Double> series = new TreeMap<>();
        if (body == null || body.size() < 2 || !(body.get(1) instanceof List<?> rows)) {
            return series;
        }
        for (Object row : rows) {
            if (!(row instanceof Map<?, ?> entry)
                    || !(entry.get("value") instanceof Number value)
                    || !(entry.get("date") instanceof String date)) {
                continue;
            }
            try {
                series.put(Integer.parseInt(date), value.doubleValue());
            } catch (NumberFormatException ignored) {
                // not a year
            }
        }
        return series;
    }
}
