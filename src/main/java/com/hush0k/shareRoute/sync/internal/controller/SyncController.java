package com.hush0k.shareRoute.sync.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.sync.internal.dto.SyncResponseDto;
import com.hush0k.shareRoute.sync.internal.service.SyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
@Tag(name = "Sync", description = "Offline mode: what changed on the server")
public class SyncController {

    private final SyncService syncService;

    @GetMapping
    @Operation(summary = "Ids of your posts, routes and comments changed or deleted since a moment",
            description = "Omit since for the first sync. Store serverTime from the response and pass it as since next time. "
                    + "Deletions of a post or route also remove its comments/points on the server without separate entries.")
    public ResponseEntity<SyncResponseDto> sync(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(syncService.changesSince(userId, since));
    }
}
