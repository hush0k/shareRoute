package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.route.internal.dto.request.RouteCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.RouteUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteResponseDto;
import com.hush0k.shareRoute.route.internal.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
@Tag(name = "Route", description = "Route management")
public class RouteController {

    private final RouteService routeService;

    @PostMapping
    @Operation(summary = "Create a route")
    public ResponseEntity<RouteResponseDto> createRoute(
            @Valid @RequestBody RouteCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeService.createRoute(dto, userId));
    }

    @GetMapping("/{routeId}")
    @Operation(summary = "Get a route by id")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteResponseDto> getRoute(@PathVariable UUID routeId) {
        return ResponseEntity.ok(routeService.getRoute(routeId));
    }

    @GetMapping
    @Operation(summary = "Get all routes")
    public ResponseEntity<PageResponse<RouteResponseDto>> getRoutes(Pageable pageable) {
        return ResponseEntity.ok(routeService.getRoutes(pageable));
    }

    @GetMapping("/my")
    @Operation(summary = "Get routes of the current user")
    public ResponseEntity<PageResponse<RouteResponseDto>> getMyRoutes(
            Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeService.getRoutesByUser(userId, pageable));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get routes of a user")
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PageResponse<RouteResponseDto>> getUserRoutes(
            @PathVariable UUID userId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(routeService.getRoutesByUser(userId, pageable));
    }

    @PatchMapping("/{routeId}")
    @Operation(summary = "Update a route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteResponseDto> updateRoute(
            @PathVariable UUID routeId,
            @Valid @RequestBody RouteUpdateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeService.updateRoute(routeId, dto, userId));
    }

    @DeleteMapping("/{routeId}")
    @Operation(summary = "Delete a route with all its points and media")
    @ApiResponse(responseCode = "204", description = "Route deleted")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deleteRoute(
            @PathVariable UUID routeId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        routeService.deleteRoute(routeId, userId);
        return ResponseEntity.noContent().build();
    }
}
