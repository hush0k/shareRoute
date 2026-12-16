package com.hush0k.shareRoute.gamefication.internal.metrics;

import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class ActivityMetricsListener {

    private static final Set<ExpReward> TRACKED =
            Set.of(ExpReward.POST_CREATED, ExpReward.ROUTE_CREATED, ExpReward.COMMENT_CREATED, ExpReward.LIKE_RECEIVED);

    private final MeterRegistry meterRegistry;

    @PostConstruct
    void registerCounters() {
        TRACKED.forEach(this::counter);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onExpEvent(ExpEvent event) {
        if (event.delta() > 0 && TRACKED.contains(event.reward())) {
            counter(event.reward()).increment();
        }
    }

    private Counter counter(ExpReward reward) {
        return meterRegistry.counter("joltap.activity", "type", reward.name().toLowerCase());
    }
}
