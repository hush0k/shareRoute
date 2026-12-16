package com.hush0k.shareRoute.notification.internal.websocket;

import com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;
import com.hush0k.shareRoute.notification.internal.dto.NotificationResponseDto;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationWebSocketHandlerTest {

    final NotificationWebSocketHandler handler = new NotificationWebSocketHandler(JsonMapper.builder().build());
    final UUID userId = UUID.randomUUID();

    private WebSocketSession session(String id, UUID user) {
        WebSocketSession s = mock(WebSocketSession.class);
        Map<String, Object> attrs = new HashMap<>();
        if (user != null) attrs.put(NotificationWebSocketHandler.USER_ID_ATTR, user);
        when(s.getId()).thenReturn(id);
        when(s.getAttributes()).thenReturn(attrs);
        when(s.isOpen()).thenReturn(true);
        return s;
    }

    private NotificationResponseDto dto() {
        return new NotificationResponseDto(UUID.randomUUID(), Type.RANK_UP, null, TargetType.RANK,
                UUID.randomUUID(), null, null, null, false, Instant.now());
    }

    @Test
    void pushesNotificationToConnectedUser() throws Exception {
        WebSocketSession s = session("1", userId);
        handler.afterConnectionEstablished(s);

        handler.push(userId, dto());

        var captor = org.mockito.ArgumentCaptor.forClass(TextMessage.class);
        verify(s, times(2)).sendMessage(captor.capture());
        assertThat(captor.getAllValues().get(0).getPayload()).contains("\"connected\"");
        assertThat(captor.getAllValues().get(1).getPayload()).contains("\"notification\"").contains("RANK_UP");
    }

    @Test
    void doesNotPushToOtherUsersOrAfterClose() throws Exception {
        WebSocketSession s = session("1", userId);
        handler.afterConnectionEstablished(s);
        clearInvocations(s);

        handler.push(UUID.randomUUID(), dto());
        handler.afterConnectionClosed(s, CloseStatus.NORMAL);
        handler.push(userId, dto());

        verify(s, never()).sendMessage(any());
    }

    @Test
    void unauthenticatedSessionIsClosed() throws Exception {
        WebSocketSession s = session("1", null);

        handler.afterConnectionEstablished(s);

        verify(s).close(CloseStatus.POLICY_VIOLATION);
    }
}
