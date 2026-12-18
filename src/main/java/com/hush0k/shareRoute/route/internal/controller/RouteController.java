package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.route.internal.dto.request.RouteCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.RouteUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteResponseDto;
import com.hush0k.shareRoute.auth.AuthenticatedUser;
import com.hush0k.shareRoute.route.internal.dto.request.RouteRatingRequestDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteRatingDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteTotalCostDto;
import com.hush0k.shareRoute.route.internal.service.RouteCostService;
import com.hush0k.shareRoute.route.internal.service.RouteOfflineService;
import com.hush0k.shareRoute.route.internal.service.RouteRatingService;
import com.hush0k.shareRoute.route.internal.dto.response.RouteOfflinePackageDto;
import com.hush0k.shareRoute.route.internal.service.RouteService;
import org.springframework.security.core.context.SecurityContextHolder;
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
    private final RouteRatingService routeRatingService;
    private final RouteOfflineService routeOfflineService;
    private final RouteCostService routeCostService;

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
        return ResponseEntity.ok(routeService.getRoute(routeId, viewerId()));
    }

    @GetMapping("/{routeId}/total-cost")
    @Operation(summary = "Total cost of a route",
            description = "Sum of the prices of all points (apartments, food, transportation, tickets, other), per kind and in total. Currencies are not distinguished.")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteTotalCostDto> getTotalCost(@PathVariable UUID routeId) {
        return ResponseEntity.ok(routeCostService.getTotalCost(routeId));
    }

    @GetMapping("/{routeId}/offline")
    @Operation(summary = "Download a route as one package for offline use",
            description = "Route with path, points of the route (apartments, food, tickets, transportation, other expenses) and media")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteOfflinePackageDto> getOfflinePackage(@PathVariable UUID routeId) {
        return ResponseEntity.ok(routeOfflineService.getPackage(routeId, viewerId()));
    }

    @GetMapping
    @Operation(summary = "Get all routes")
    public ResponseEntity<PageResponse<RouteResponseDto>> getRoutes(Pageable pageable) {
        return ResponseEntity.ok(routeService.getRoutes(pageable, viewerId()));
    }

    @GetMapping("/my")
    @Operation(summary = "Get routes of the current user")
    public ResponseEntity<PageResponse<RouteResponseDto>> getMyRoutes(
            Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeService.getRoutesByUser(userId, pageable, userId));
    }

    @GetMapping("/drafts")
    @Operation(summary = "Get your own drafts (routes with status DRAFTED)")
    public ResponseEntity<PageResponse<RouteResponseDto>> getMyDrafts(
            Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeService.getMyDrafts(pageable, userId));
    }

    @PutMapping("/{routeId}/publish")
    @Operation(summary = "Publish a draft", description = "Idempotent: publishing an already published route changes nothing")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteResponseDto> publishRoute(
            @PathVariable UUID routeId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeService.publishRoute(routeId, userId));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get routes of a user")
    @ApiResponse(responseCode = "404", description = "User not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PageResponse<RouteResponseDto>> getUserRoutes(
            @PathVariable UUID userId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(routeService.getRoutesByUser(userId, pageable, viewerId()));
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

    @PutMapping("/{routeId}/rating")
    @Operation(summary = "Rate a route 1-5", description = "Sets or changes your rating; one rating per user")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "You cannot rate your own route",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteRatingDto> rateRoute(
            @PathVariable UUID routeId,
            @Valid @RequestBody RouteRatingRequestDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeRatingService.rate(routeId, dto.rating(), userId));
    }

    @DeleteMapping("/{routeId}/rating")
    @Operation(summary = "Remove your rating of a route", description = "Idempotent: succeeds even if you had not rated it")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteRatingDto> removeRating(
            @PathVariable UUID routeId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(routeRatingService.removeRating(routeId, userId));
    }

    @GetMapping("/{routeId}/rating")
    @Operation(summary = "Get the rating of a route", description = "Average, number of votes and (if signed in) your own rating")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<RouteRatingDto> getRating(@PathVariable UUID routeId) {
        return ResponseEntity.ok(routeRatingService.getRating(routeId, viewerId()));
    }

    /** Viewer id for public endpoints: null when the caller is anonymous. */
    private static UUID viewerId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof AuthenticatedUser u ? u.userId() : null;
    }
}
