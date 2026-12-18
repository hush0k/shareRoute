package com.hush0k.shareRoute.route.internal.inflation;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WorldBankInflationClientTest {

    private static Map<String, Object> row(String date, Object value) {
        return new java.util.HashMap<>(Map.of("date", date)) {{ put("value", value); }};
    }

    @Test
    void usesRequestedYearWhenPublished() {
        List<Object> body = List.of(Map.of("page", 1),
                List.of(row("2026", 3.5), row("2025", 4.0)));
        assertEquals(Optional.of(3.5), WorldBankInflationClient.latestValue(body, 2026));
    }

    @Test
    void fallsBackToLatestPublishedValue() {
        List<Object> body = List.of(Map.of("page", 1),
                List.of(row("2026", null), row("2025", 4.0), row("2024", 7)));
        assertEquals(Optional.of(4.0), WorldBankInflationClient.latestValue(body, 2026));
    }

    @Test
    void emptyWhenNoData() {
        assertEquals(Optional.empty(), WorldBankInflationClient.latestValue(List.of(Map.of("message", "err")), 2026));
        assertEquals(Optional.empty(), WorldBankInflationClient.latestValue(java.util.Arrays.asList(Map.of("page", 1), null), 2026));
    }
}
