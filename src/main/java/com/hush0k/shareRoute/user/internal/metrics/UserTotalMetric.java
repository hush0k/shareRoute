package com.hush0k.shareRoute.user.internal.metrics;

import com.hush0k.shareRoute.user.internal.repository.UserRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserTotalMetric {

    private final MeterRegistry meterRegistry;
    private final UserRepository repository;

    @PostConstruct
    void register() {
        Gauge.builder("joltap.total", repository, UserRepository::count)
                .tag("type", "users")
                .register(meterRegistry);
    }
}
