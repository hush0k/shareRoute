package com.hush0k.shareRoute.notification.internal.service;

import com.hush0k.shareRoute.common.event.UserNotificationEvent;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;
import com.hush0k.shareRoute.notification.internal.domain.Notification;
import com.hush0k.shareRoute.notification.internal.dto.NotificationResponseDto;
import com.hush0k.shareRoute.notification.internal.exception.NotificationNotFoundException;
import com.hush0k.shareRoute.notification.internal.repository.NotificationRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock NotificationRepository notificationRepository;
    @Mock UserLookupPort userLookupPort;
    @Mock com.hush0k.shareRoute.notification.internal.websocket.NotificationWebSocketHandler streamService;
    @Mock com.hush0k.shareRoute.companion.CompanionLookupPort companionLookupPort;
    @InjectMocks NotificationService service;

    final UUID recipient = UUID.randomUUID();
    final UUID actor = UUID.randomUUID();
    final UUID target = UUID.randomUUID();

    private UserNotificationEvent event(Type type, UUID actorId, UUID refId) {
        return new UserNotificationEvent(recipient, actorId, type, TargetType.POST, target, refId, "hi");
    }

    private void saveEchoes() {
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> {
            Notification n = i.getArgument(0);
            n.setId(UUID.randomUUID());
            return n;
        });
        when(userLookupPort.findBriefByUserId(any())).thenReturn(List.of(UserBriefDto.builder().id(actor).build()));
    }

    @Test
    void storesAndPushesToRecipient() {
        saveEchoes();

        service.create(event(Type.COMMENT, actor, UUID.randomUUID()));

        ArgumentCaptor<NotificationResponseDto> dto = ArgumentCaptor.forClass(NotificationResponseDto.class);
        verify(streamService).push(eq(recipient), dto.capture());
        assertThat(dto.getValue().type()).isEqualTo(Type.COMMENT);
        assertThat(dto.getValue().actor().id()).isEqualTo(actor);
        assertThat(dto.getValue().read()).isFalse();
    }

    @Test
    void neverNotifiesAboutOwnActions() {
        service.create(event(Type.COMMENT, recipient, null));
        verifyNoInteractions(notificationRepository, streamService);
    }

    @Test
    void repeatedLikeIsNotNotifiedTwice() {
        when(notificationRepository.existsLikeWithoutRef(recipient, actor, Type.POST_LIKE, target)).thenReturn(true);

        assertThat(service.create(event(Type.POST_LIKE, actor, null))).isNull();

        verify(notificationRepository, never()).save(any());
        verifyNoInteractions(streamService);
    }

    @Test
    void systemNotificationHasNoActor() {
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> {
            Notification n = i.getArgument(0);
            n.setId(UUID.randomUUID());
            return n;
        });
        service.create(new UserNotificationEvent(recipient, null, Type.ACHIEVEMENT, TargetType.ACHIEVEMENT, target, null, null));

        ArgumentCaptor<NotificationResponseDto> dto = ArgumentCaptor.forClass(NotificationResponseDto.class);
        verify(streamService).push(eq(recipient), dto.capture());
        assertThat(dto.getValue().actor()).isNull();
    }

    @Test
    void failureWhileCreatingNeverPropagates() {
        when(notificationRepository.save(any(Notification.class))).thenThrow(new IllegalStateException("db down"));
        service.onEvent(event(Type.COMMENT, actor, null)); // must not throw
    }

    @Test
    void markReadOnlyForOwner() {
        UUID id = UUID.randomUUID();
        when(notificationRepository.findByIdAndRecipientId(id, actor)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.markRead(id, actor)).isInstanceOf(NotificationNotFoundException.class);

        Notification n = Notification.builder().id(id).recipientId(recipient).build();
        when(notificationRepository.findByIdAndRecipientId(id, recipient)).thenReturn(Optional.of(n));
        service.markRead(id, recipient);
        assertThat(n.isRead()).isTrue();
    }

    @Test
    void countsAreGroupedAndAllGroupsPresent() {
        when(notificationRepository.countsByType(recipient)).thenReturn(List.<Object[]>of(
                new Object[]{Type.POST_LIKE, 3L, 2L}, new Object[]{Type.COMMENT_LIKE, 1L, 0L},
                new Object[]{Type.JOIN_REQUEST, 2L, 1L}));

        var counts = service.counts(recipient);

        assertThat(counts.total()).isEqualTo(6);
        assertThat(counts.unread()).isEqualTo(3);
        assertThat(counts.groups()).hasSize(com.hush0k.shareRoute.notification.internal.enums.NotificationGroup.values().length);
        assertThat(counts.groups().get(com.hush0k.shareRoute.notification.internal.enums.NotificationGroup.LIKES))
                .isEqualTo(new com.hush0k.shareRoute.notification.internal.dto.NotificationCountsDto.GroupCount(4, 2));
        assertThat(counts.groups().get(com.hush0k.shareRoute.notification.internal.enums.NotificationGroup.FOLLOWS).total()).isZero();
    }

    @Test
    void joinNotificationsCarryRequestStatus() {
        UUID live = UUID.randomUUID();
        UUID gone = UUID.randomUUID();
        Notification a = Notification.builder().id(UUID.randomUUID()).recipientId(recipient).type(Type.JOIN_REQUEST)
                .targetType(TargetType.TRIP).targetId(target).refId(live).build();
        Notification b = Notification.builder().id(UUID.randomUUID()).recipientId(recipient).type(Type.JOIN_REQUEST)
                .targetType(TargetType.TRIP).targetId(target).refId(gone).build();
        Notification c = Notification.builder().id(UUID.randomUUID()).recipientId(recipient).type(Type.POST_LIKE)
                .targetType(TargetType.POST).targetId(target).build();
        when(companionLookupPort.requestStatuses(any())).thenReturn(java.util.Map.of(live, "ACCEPTED"));
        when(notificationRepository.findAllByRecipientIdAndTypeIn(eq(recipient), any(), any()))
                .thenReturn(new org.springframework.data.domain.PageImpl<>(List.of(a, b, c)));

        var page = service.getNotifications(recipient, false,
                com.hush0k.shareRoute.notification.internal.enums.NotificationGroup.COMPANIONS.types(),
                org.springframework.data.domain.PageRequest.of(0, 10));

        assertThat(page.content()).extracting(NotificationResponseDto::requestStatus)
                .containsExactly("ACCEPTED", "WITHDRAWN", null);
    }
}
