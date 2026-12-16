package com.hush0k.shareRoute.auth.internal.service;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class ActiveUsersService {

    private static final String KEY_PREFIX = "auth:active:";
    private static final ZoneId ZONE = ZoneId.of("Asia/Almaty");
    private static final int MAU_DAYS = 30;

    private final StringRedisTemplate redisTemplate;
    private final MeterRegistry meterRegistry;

    private final Set<UUID> seenToday = ConcurrentHashMap.newKeySet();
    private volatile LocalDate currentDay;

    @PostConstruct
    void registerGauges() {
        Gauge.builder("joltap.active.users", this, service -> service.count(1))
                .tag("period", "dau")
                .register(meterRegistry);
        Gauge.builder("joltap.active.users", this, service -> service.count(MAU_DAYS))
                .tag("period", "mau")
                .register(meterRegistry);
    }

    public void touch(UUID userId) {
        LocalDate today = LocalDate.now(ZONE);
        if (!today.equals(currentDay)) {
            seenToday.clear();
            currentDay = today;
        }
        if (!seenToday.add(userId)) {
            return;
        }
        try {
            String key = KEY_PREFIX + today;
            redisTemplate.opsForHyperLogLog().add(key, userId.toString());
            redisTemplate.expire(key, Duration.ofDays(MAU_DAYS + 5));
        } catch (RuntimeException e) {
            seenToday.remove(userId);
        }
    }

    private double count(int days) {
        try {
            LocalDate today = LocalDate.now(ZONE);
            String[] keys = IntStream.range(0, days)
                    .mapToObj(offset -> KEY_PREFIX + today.minusDays(offset))
                    .toArray(String[]::new);
            Long size = redisTemplate.opsForHyperLogLog().size(keys);
            return size == null ? 0 : size;
        } catch (RuntimeException e) {
            return Double.NaN;
        }
    }
}
