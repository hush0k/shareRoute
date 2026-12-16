package com.hush0k.shareRoute.route.internal.metrics;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RouteTotalMetric {

    private final MeterRegistry meterRegistry;
    private final RouteRepository repository;

    @PostConstruct
    void register() {
        Gauge.builder("joltap.total", repository, r -> r.countByStatus(PublicationStatus.PUBLISHED))
                .tag("type", "routes")
                .register(meterRegistry);
    }
}
