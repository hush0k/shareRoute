package com.hush0k.shareRoute.comment.internal.metrics;

import com.hush0k.shareRoute.comment.internal.repository.CommentRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentTotalMetric {

    private final MeterRegistry meterRegistry;
    private final CommentRepository repository;

    @PostConstruct
    void register() {
        Gauge.builder("joltap.total", repository, CommentRepository::count)
                .tag("type", "comments")
                .register(meterRegistry);
    }
}
