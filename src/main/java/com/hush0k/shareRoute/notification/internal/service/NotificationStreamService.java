package com.hush0k.shareRoute.notification.internal.service;

import com.hush0k.shareRoute.notification.internal.dto.NotificationResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Open SSE connections per user. Delivery is best effort: notifications are always stored first, so a client
 * that was offline (or whose stream dropped) catches up through the list / unread-count endpoints.
 * Connections live in this instance's memory; with several instances a shared broker (e.g. Redis pub/sub) is needed.
 */
@Service
@Slf4j
public class NotificationStreamService {

    private static final long STREAM_TIMEOUT_MS = 30 * 60 * 1000L;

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

    public void push(UUID userId, NotificationResponseDto dto) {
        List<SseEmitter> list = subscribers.get(userId);
        if (list == null) return;
        for (SseEmitter emitter : list) {
            try {
                emitter.send(SseEmitter.event().name("notification").id(dto.id().toString()).data(dto));
            } catch (Exception e) {
                remove(userId, emitter);
            }
        }
    }

    private void remove(UUID userId, SseEmitter emitter) {
        List<SseEmitter> list = subscribers.get(userId);
        if (list != null) list.remove(emitter);
    }
}
