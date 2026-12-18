package com.hush0k.shareRoute.route.internal.inflation;

import java.time.Instant;

public record RunStatus(
        int targetYear,
        State state,
        Instant startedAt,
        Instant finishedAt,
        long routesLeft,
        long processed,
        long updated,
        long skipped,
        long failed
) {
    public enum State {RUNNING, FINISHED, FAILED}

    RunStatus withBatch(BatchResult batch) {
        return new RunStatus(targetYear, state, startedAt, finishedAt, routesLeft,
                processed + batch.processed(), updated + batch.updated(),
                skipped + batch.skipped(), failed + batch.failed());
    }

    RunStatus finished(State newState, long left) {
        return new RunStatus(targetYear, newState, startedAt, Instant.now(), left, processed, updated, skipped, failed);
    }
}
