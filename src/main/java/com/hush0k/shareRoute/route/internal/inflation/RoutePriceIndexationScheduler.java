package com.hush0k.shareRoute.route.internal.inflation;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "route.inflation", name = "enabled", havingValue = "true", matchIfMissing = true)
class RoutePriceIndexationScheduler {

    private final RoutePriceIndexationService service;

    /** Every 10 March at 02:00 (route.inflation.cron / route.inflation.zone). */
    @Scheduled(cron = "${route.inflation.cron:0 0 2 10 3 *}", zone = "${route.inflation.zone:Asia/Almaty}")
    void indexPrices() {
        service.runNow(service.defaultTargetYear());
    }
}
