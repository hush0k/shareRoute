package com.hush0k.shareRoute.notification.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.common.event.UserNotificationEvent.Type;
import com.hush0k.shareRoute.notification.internal.dto.NotificationCountsDto;
import com.hush0k.shareRoute.notification.internal.dto.NotificationResponseDto;
import com.hush0k.shareRoute.notification.internal.enums.NotificationGroup;
import com.hush0k.shareRoute.notification.internal.dto.UnreadCountDto;
import com.hush0k.shareRoute.notification.internal.service.NotificationService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notification", description = "In-app notifications: stored, with a real-time WebSocket push (ws://host/ws/notifications)")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Your notifications, newest first",
            description = "unreadOnly=true returns only unread ones. types and group (both repeatable) narrow the list "
                    + "to those notification types / groups (FOLLOWS, LIKES, COMMENTS, COMPANIONS, ACHIEVEMENTS); "
                    + "without them every type is returned. The sort of the paging is fixed to newest first.")
    public ResponseEntity<PageResponse<NotificationResponseDto>> list(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(required = false) List<Type> types,
            @RequestParam(required = false) List<NotificationGroup> group,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        Set<Type> wanted = new HashSet<>();
        if (types != null) wanted.addAll(types);
        if (group != null) group.forEach(g -> wanted.addAll(g.types()));
        return ResponseEntity.ok(notificationService.getNotifications(userId, unreadOnly, wanted, pageable));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Number of unread notifications (for the badge)",
            description = "Always an object: {\"count\": 3}.")
    public ResponseEntity<UnreadCountDto> unreadCount(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return ResponseEntity.ok(new UnreadCountDto(notificationService.unreadCount(userId)));
    }

    @GetMapping("/counts")
    @Operation(summary = "Total and unread notifications per group, for the filter tabs",
            description = "Groups: FOLLOWS, LIKES, COMMENTS, COMPANIONS, ACHIEVEMENTS (all always present).")
    public ResponseEntity<NotificationCountsDto> counts(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return ResponseEntity.ok(notificationService.counts(userId));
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

    @PostMapping("/read")
    @Operation(summary = "Mark several notifications as read",
            description = "Body: {\"ids\": [...]}. Call it with the ids that were shown on screen. Unknown ids are ignored.")
    public ResponseEntity<Void> markManyRead(@RequestBody MarkReadRequest body,
                                             @Parameter(hidden = true) @CurrentUser UUID userId) {
        notificationService.markRead(body.ids(), userId);
        return ResponseEntity.noContent().build();
    }

    public record MarkReadRequest(List<UUID> ids) {}

    @PostMapping("/read-all")
    @Operation(summary = "Mark all your notifications as read")
    public ResponseEntity<Void> markAllRead(@Parameter(hidden = true) @CurrentUser UUID userId) {
        notificationService.markAllRead(userId);
        return ResponseEntity.noContent().build();
    }
}
