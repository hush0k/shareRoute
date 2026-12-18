package com.hush0k.shareRoute.route.internal.inflation;

import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Adjusts route prices for inflation of the route's country, a few routes at a time.
 * Routes already indexed up to the target year are not touched, so a run can be repeated safely.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoutePriceIndexationService {

    private static final String LOCK_KEY = "route:inflation:lock";
    private static final Duration LOCK_TTL = Duration.ofHours(6);
    private static final UUID MIN_UUID = new UUID(0L, 0L);

    private final RoutePriceBatchProcessor batchProcessor;
    private final RouteRepository routeRepository;
    private final InflationRateProvider rateProvider;
    private final InflationProperties properties;
    private final StringRedisTemplate redisTemplate;

    private final AtomicReference<RunStatus> lastRun = new AtomicReference<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "route-price-indexation");
        t.setDaemon(true);
        return t;
    });

    /** The year whose inflation is applied by the yearly job: on 2027-03-10 that is 2026. */
    public int defaultTargetYear() {
        return LocalDate.now(ZoneId.of(properties.zone())).getYear() - 1;
    }

    /** Starts a run in the background right away. Empty if another run (here or on another instance) is in progress. */
    public Optional<RunStatus> startAsync(int targetYear) {
        String token = tryLock();
        if (token == null) {
            return Optional.empty();
        }
        RunStatus started = new RunStatus(targetYear, RunStatus.State.RUNNING, Instant.now(), null,
                routeRepository.countNotIndexedUpTo(targetYear), 0, 0, 0, 0);
        lastRun.set(started);
        executor.submit(() -> runLocked(targetYear, token, started));
        return Optional.of(started);
    }

    /** Runs in the caller's thread; used by the scheduler. Does nothing if another run is in progress. */
    public void runNow(int targetYear) {
        String token = tryLock();
        if (token == null) {
            log.warn("Price indexation for {} skipped: another run is in progress", targetYear);
            return;
        }
        RunStatus started = new RunStatus(targetYear, RunStatus.State.RUNNING, Instant.now(), null,
                routeRepository.countNotIndexedUpTo(targetYear), 0, 0, 0, 0);
        lastRun.set(started);
        runLocked(targetYear, token, started);
    }

    /**
     * Test helper: moves the prices of one route to the level of {@code year} right away, in the caller's thread.
     * Going back in time divides by the inflation of the years in between.
     */
    public ReindexResult reindexRoute(UUID routeId, int year) {
        return batchProcessor.reindex(routeId, year, new InflationRateCache(rateProvider));
    }

    public Optional<RunStatus> lastRun() {
        return Optional.ofNullable(lastRun.get());
    }

    private void runLocked(int targetYear, String token, RunStatus started) {
        log.info("Price indexation for {} started: {} routes to process", targetYear, started.routesLeft());
        RunStatus status = started;
        try {
            InflationRateCache rates = new InflationRateCache(rateProvider);
            UUID cursor = MIN_UUID;
            while (true) {
                BatchResult batch = batchProcessor.process(targetYear, cursor, Math.max(1, properties.batchSize()), rates);
                if (batch.lastId() == null) {
                    break;
                }
                cursor = batch.lastId();
                status = status.withBatch(batch);
                lastRun.set(status);
                log.info("Price indexation {}: batch done (updated {}, skipped {}, failed {})",
                        targetYear, batch.updated(), batch.skipped(), batch.failed());
                pause();
            }
            status = status.finished(RunStatus.State.FINISHED, routeRepository.countNotIndexedUpTo(targetYear));
            log.info("Price indexation for {} finished: {}", targetYear, status);
        } catch (Exception e) {
            log.error("Price indexation for {} failed", targetYear, e);
            status = status.finished(RunStatus.State.FAILED, routeRepository.countNotIndexedUpTo(targetYear));
        } finally {
            lastRun.set(status);
            unlock(token);
        }
    }

    private void pause() throws InterruptedException {
        if (properties.batchPauseMs() > 0) {
            Thread.sleep(properties.batchPauseMs());
        }
    }

    /** Cross-instance lock so a manual run and the yearly job (or two instances) never overlap. */
    private String tryLock() {
        String token = UUID.randomUUID().toString();
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(LOCK_KEY, token, LOCK_TTL);
        return Boolean.TRUE.equals(acquired) ? token : null;
    }

    private void unlock(String token) {
        try {
            if (token.equals(redisTemplate.opsForValue().get(LOCK_KEY))) {
                redisTemplate.delete(LOCK_KEY);
            }
        } catch (RuntimeException e) {
            log.warn("Could not release price indexation lock: {}", e.getMessage());
        }
    }
}
