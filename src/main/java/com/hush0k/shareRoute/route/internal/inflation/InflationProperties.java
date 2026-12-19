package com.hush0k.shareRoute.route.internal.inflation;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "route.inflation")
public record InflationProperties(
        @DefaultValue("true") boolean enabled,
        @DefaultValue("0 0 2 10 3 *") String cron,
        @DefaultValue("Asia/Almaty") String zone,
        @DefaultValue("20") int batchSize,
        @DefaultValue("1000") long batchPauseMs,
        @DefaultValue("https://api.worldbank.org/v2") String baseUrl,
        @DefaultValue("2015") int historyFromYear
) {
}
