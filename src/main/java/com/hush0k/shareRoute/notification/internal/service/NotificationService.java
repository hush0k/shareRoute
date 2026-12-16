package com.hush0k.shareRoute.notification.internal.service;

import com.hush0k.shareRoute.common.event.UserNotificationEvent;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.notification.internal.domain.Notification;
import com.hush0k.shareRoute.notification.internal.dto.NotificationResponseDto;
import com.hush0k.shareRoute.notification.internal.exception.NotificationNotFoundException;
import com.hush0k.shareRoute.notification.internal.websocket.NotificationWebSocketHandler;
import com.hush0k.shareRoute.notification.internal.repository.NotificationRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserLookupPort userLookupPort;
    private final NotificationWebSocketHandler streamService;

    /**
     * Runs after the originating transaction committed, in its own transaction: a notification problem can never
     * fail (or roll back) the action that caused it, and nobody is notified about an action that was rolled back.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onEvent(UserNotificationEvent event) {
        try {
            create(event);
        } catch (RuntimeException e) {
            log.error("Could not create notification {} for user {}", event.type(), event.recipientId(), e);
        }
    }

    Notification create(UserNotificationEvent e) {
        if (e.actorId() != null && e.actorId().equals(e.recipientId())) {
            return null; // never notify about your own actions
        }
        if (isRepeatedLike(e)) {
            return null; // like -> unlike -> like must not spam
        }
        Notification saved = notificationRepository.save(Notification.builder()
                .recipientId(e.recipientId()).actorId(e.actorId())
                .type(e.type()).targetType(e.targetType()).targetId(e.targetId())
                .refId(e.refId()).preview(e.preview())
                .build());
        streamService.push(e.recipientId(), toResponses(List.of(saved)).get(0));
        return saved;
    }

    private boolean isRepeatedLike(UserNotificationEvent e) {
        if (e.type() != Type.POST_LIKE && e.type() != Type.COMMENT_LIKE) return false;
        return e.refId() == null
                ? notificationRepository.existsLikeWithoutRef(e.recipientId(), e.actorId(), e.type(), e.targetId())
                : notificationRepository.existsLike(e.recipientId(), e.actorId(), e.type(), e.targetId(), e.refId());
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponseDto> getNotifications(UUID userId, boolean unreadOnly, Pageable pageable) {
        Page<Notification> page = unreadOnly
                ? notificationRepository.findAllByRecipientIdAndReadFalse(userId, pageable)
                : notificationRepository.findAllByRecipientId(userId, pageable);
        return PageResponse.of(new PageImpl<>(toResponses(page.getContent()), pageable, page.getTotalElements()));
    }

    @Transactional(readOnly = true)
    public long unreadCount(UUID userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    /** Idempotent for already read notifications; 404 if it does not exist or is not the user's. */
    @Transactional
    public void markRead(UUID id, UUID userId) {
        Notification n = notificationRepository.findByIdAndRecipientId(id, userId)
                .orElseThrow(() -> new NotificationNotFoundException(id));
        n.setRead(true);
        notificationRepository.save(n);
    }

    @Transactional
    public void markAllRead(UUID userId) {
        notificationRepository.markAllRead(userId);
    }

    private List<NotificationResponseDto> toResponses(List<Notification> items) {
        if (items.isEmpty()) return List.of();
        List<UUID> actorIds = items.stream().map(Notification::getActorId).filter(java.util.Objects::nonNull)
                .distinct().toList();
        Map<UUID, UserBriefDto> actors = actorIds.isEmpty() ? Map.of() : userLookupPort.findBriefByUserId(actorIds)
                .stream().collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        return items.stream().map(n -> new NotificationResponseDto(n.getId(), n.getType(),
                n.getActorId() == null ? null : actors.get(n.getActorId()),
                n.getTargetType(), n.getTargetId(), n.getRefId(), n.getPreview(), n.isRead(), n.getCreatedAt())).toList();
    }
}
