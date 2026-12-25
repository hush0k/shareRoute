package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.companion.internal.dto.response.JoinRequestResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Real-time notification for trip authors: the client keeps one SSE stream open and gets a {@code join-request}
 * event per incoming request. Requests missed while offline stay unseen and are returned by
 * {@code /requests/unseen} until acknowledged.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CompanionNotificationService {

    private static final long STREAM_TIMEOUT_MS = 30 * 60 * 1000L;

    private final CompanionRequestService requestService;

    private final Map<UUID, List<SseEmitter>> subscribers = new ConcurrentHashMap<>();

    public SseEmitter subscribe(UUID userId) {
        SseEmitter emitter = new SseEmitter(STREAM_TIMEOUT_MS);
        subscribers.computeIfAbsent(userId, id -> new CopyOnWriteArrayList<>()).add(emitter);
        Runnable cleanup = () -> remove(userId, emitter);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());
        try {
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            cleanup.run();
        }
        return emitter;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onJoinRequest(JoinRequestCreatedEvent event) {
        List<SseEmitter> list = subscribers.get(event.tripOwnerId());
        if (list == null || list.isEmpty()) return; // stays unseen, fetched later via /unseen

        JoinRequestResponseDto dto = requestService.getOne(event.requestId());
        if (dto == null) return;

        boolean delivered = false;
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event().name("join-request").id(dto.id().toString()).data(dto));
                delivered = true;
            } catch (Exception e) {
                remove(event.tripOwnerId(), emitter);
            }
        }
        if (delivered) {
            requestService.markSeen(event.requestId());
        }
    }

    private void remove(UUID userId, SseEmitter emitter) {
        List<SseEmitter> list = subscribers.get(userId);
        if (list != null) list.remove(emitter);
    }
}
