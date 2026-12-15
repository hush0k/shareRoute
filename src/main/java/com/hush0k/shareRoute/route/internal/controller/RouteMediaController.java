package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.route.internal.dto.response.RouteMediaResponseDto;
import com.hush0k.shareRoute.route.internal.service.RouteMediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routes/{routeId}/media")
@RequiredArgsConstructor
@Tag(name = "Route media", description = "Media attached to a route")
public class RouteMediaController {

    private final RouteMediaService routeMediaService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload photos to the route (auto-compressed to thumb + Full HD, appended to the end)")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<RouteMediaResponseDto>> addMedia(
            @PathVariable UUID routeId,
            @RequestParam("files") List<MultipartFile> files,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeMediaService.addMedia(routeId, files, userId));
    }

    @GetMapping
    @Operation(summary = "Get media of the route ordered by position")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<RouteMediaResponseDto>> getMedia(@PathVariable UUID routeId) {
        return ResponseEntity.ok(routeMediaService.getMedia(routeId));
    }

    @DeleteMapping("/{routeMediaId}")
    @Operation(summary = "Remove a photo from the route (also deletes it from storage)")
    @ApiResponse(responseCode = "204", description = "Media detached")
    @ApiResponse(responseCode = "404", description = "Route or media not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deleteMedia(
            @PathVariable UUID routeId,
            @PathVariable UUID routeMediaId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        routeMediaService.deleteMedia(routeId, routeMediaId, userId);
        return ResponseEntity.noContent().build();
    }
}
