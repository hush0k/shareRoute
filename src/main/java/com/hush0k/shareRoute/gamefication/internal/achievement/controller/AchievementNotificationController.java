package com.hush0k.shareRoute.gamefication.internal.achievement.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.gamefication.internal.achievement.dto.response.AchievementUnlockedDto;
import com.hush0k.shareRoute.gamefication.internal.achievement.service.AchievementNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user-achievements")
@RequiredArgsConstructor
@Tag(name = "Achievement notifications", description = "Real-time 'achievement unlocked' popups")
public class AchievementNotificationController {

    private final AchievementNotificationService notificationService;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "SSE stream: an 'achievement' event is pushed the moment the user unlocks one",
            description = "Event name: achievement, data: AchievementUnlockedDto (localized by Accept-Language). "
                    + "Open it once after login; reconnect on drop and call /unseen to catch up.")
    public SseEmitter stream(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return notificationService.subscribe(userId, LocaleContextHolder.getLocale().getLanguage());
    }

    @GetMapping("/unseen")
    @Operation(summary = "Achievements unlocked but not yet shown to the user (missed while offline)")
    public ResponseEntity<List<AchievementUnlockedDto>> unseen(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return ResponseEntity.ok(notificationService.getUnseen(userId, LocaleContextHolder.getLocale().getLanguage()));
    }

    @PostMapping("/seen")
    @Operation(summary = "Mark achievements as shown; empty/absent body marks all")
    public ResponseEntity<Void> seen(@Parameter(hidden = true) @CurrentUser UUID userId,
                                     @RequestBody(required = false) List<UUID> achievementIds) {
        notificationService.markSeen(userId, achievementIds);
        return ResponseEntity.noContent().build();
    }
}
