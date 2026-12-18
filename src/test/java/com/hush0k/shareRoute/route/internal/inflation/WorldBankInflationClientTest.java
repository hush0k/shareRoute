package com.hush0k.shareRoute.route.internal.inflation;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorldBankInflationClientTest {

    private static Map<String, Object> row(String date, Object value) {
        Map<String, Object> m = new java.util.HashMap<>();
        m.put("date", date);
        m.put("value", value);
        return m;
    }

    @Test
    void parsesSeriesSkippingYearsWithoutValue() {
        List<Object> body = List.of(Map.of("page", 1),
                List.of(row("2026", null), row("2025", 4.0), row("2024", 7)));
        assertEquals(Map.of(2025, 4.0, 2024, 7.0), WorldBankInflationClient.parseSeries(body));
    }

    @Test
    void emptySeriesWhenNoData() {
        assertEquals(Map.of(), WorldBankInflationClient.parseSeries(List.of(Map.of("message", "err"))));
        assertEquals(Map.of(), WorldBankInflationClient.parseSeries(Arrays.asList(Map.of("page", 1), null)));
    }

    @Test
    void cacheFallsBackToLatestPublishedYearAndFetchesOncePerCountry() {
        int[] calls = {0};
        InflationRateCache cache = new InflationRateCache(iso -> {
            calls[0]++;
            return Map.of(2024, 8.0, 2025, 11.0);
        });
        assertEquals(Optional.of(11.0), cache.get("KZ", 2026));
        assertEquals(Optional.of(8.0), cache.get("KZ", 2024));
        assertEquals(Optional.empty(), cache.get("KZ", 2010)); // before the series: no data
        assertEquals(1, calls[0]);
    }
}
