package com.hush0k.shareRoute.notification.internal.websocket;

import com.hush0k.shareRoute.notification.internal.dto.NotificationResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Open WebSocket connections per user. Frames are JSON: {@code {"event":"connected"}} right after the handshake and
 * {@code {"event":"notification","data":NotificationResponseDto}} for every new notification.
 * <p>
 * Delivery is best effort: notifications are always stored first, so a client that was offline (or whose socket
 * dropped) catches up through the list / unread-count endpoints. Connections live in this instance's memory; with
 * several instances a shared broker (e.g. Redis pub/sub) is needed.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    static final String USER_ID_ATTR = "userId";
    private static final int SEND_TIME_LIMIT_MS = 5_000;
    private static final int BUFFER_SIZE_LIMIT = 64 * 1024;

    private final JsonMapper jsonMapper;

    private final Map<UUID, List<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        UUID userId = userId(session);
        if (userId == null) {
            session.close(CloseStatus.POLICY_VIOLATION);
            return;
        }
        WebSocketSession safe = new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT);
        sessions.computeIfAbsent(userId, id -> new CopyOnWriteArrayList<>()).add(safe);
        send(safe, Map.of("event", "connected"));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        UUID userId = userId(session);
        if (userId != null) remove(userId, session);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.debug("WebSocket transport error for session {}: {}", session.getId(), exception.getMessage());
        session.close(CloseStatus.SERVER_ERROR);
    }

    /** Incoming frames carry nothing the server needs; they are ignored (clients may use them as keep-alive). */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
    }

    public void push(UUID userId, NotificationResponseDto dto) {
        List<WebSocketSession> list = sessions.get(userId);
        if (list == null) return;
        for (WebSocketSession s : list) {
            try {
                send(s, Map.of("event", "notification", "data", dto));
            } catch (Exception e) {
                log.debug("Dropping WebSocket session {} of user {}: {}", s.getId(), userId, e.getMessage());
                remove(userId, s);
                try {
                    s.close(CloseStatus.SERVER_ERROR);
                } catch (Exception ignored) {
                    // already gone
                }
            }
        }
    }

    private void send(WebSocketSession session, Object payload) throws Exception {
        session.sendMessage(new TextMessage(jsonMapper.writeValueAsString(payload)));
    }

    private void remove(UUID userId, WebSocketSession session) {
        List<WebSocketSession> list = sessions.get(userId);
        if (list == null) return;
        // the stored element is a decorator; match on the underlying session id
        list.removeIf(s -> s.getId().equals(session.getId()));
        if (list.isEmpty()) sessions.remove(userId, list);
    }

    private UUID userId(WebSocketSession session) {
        return (UUID) session.getAttributes().get(USER_ID_ATTR);
    }
}
