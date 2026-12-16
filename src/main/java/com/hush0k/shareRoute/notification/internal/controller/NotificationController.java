package com.hush0k.shareRoute.notification.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.notification.internal.dto.NotificationResponseDto;
import com.hush0k.shareRoute.notification.internal.dto.UnreadCountDto;
import com.hush0k.shareRoute.notification.internal.service.NotificationService;
import com.hush0k.shareRoute.notification.internal.service.NotificationStreamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification", description = "In-app notifications: stored, with a real-time SSE push")
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationStreamService streamService;

    @GetMapping
    @Operation(summary = "Your notifications, newest first",
            description = "unreadOnly=true returns only unread ones. The sort of the paging is fixed to newest first.")
    public ResponseEntity<PageResponse<NotificationResponseDto>> list(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(notificationService.getNotifications(userId, unreadOnly, pageable));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Number of unread notifications (for the badge)")
    public ResponseEntity<UnreadCountDto> unreadCount(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return ResponseEntity.ok(new UnreadCountDto(notificationService.unreadCount(userId)));
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "SSE stream: a 'notification' event is pushed the moment something happens",
            description = "Event name: notification, data: NotificationResponseDto. Open it once after login. "
                    + "Notifications are stored, so after a reconnect call /unread-count and the list to catch up.")
    public SseEmitter stream(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return streamService.subscribe(userId);
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read", description = "Idempotent")
    @ApiResponse(responseCode = "404", description = "Notification not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> markRead(@PathVariable UUID id,
                                         @Parameter(hidden = true) @CurrentUser UUID userId) {
        notificationService.markRead(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/read-all")
    @Operation(summary = "Mark all your notifications as read")
    public ResponseEntity<Void> markAllRead(@Parameter(hidden = true) @CurrentUser UUID userId) {
        notificationService.markAllRead(userId);
        return ResponseEntity.noContent().build();
    }
}
