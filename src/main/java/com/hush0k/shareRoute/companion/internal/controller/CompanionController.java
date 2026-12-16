package com.hush0k.shareRoute.companion.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.companion.internal.dto.request.JoinRequestCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.request.TripCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.response.JoinRequestResponseDto;
import com.hush0k.shareRoute.companion.internal.dto.response.TripResponseDto;
import com.hush0k.shareRoute.companion.internal.service.CompanionNotificationService;
import com.hush0k.shareRoute.companion.internal.service.CompanionRequestService;
import com.hush0k.shareRoute.companion.internal.service.CompanionTripService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/companion")
@RequiredArgsConstructor
@Tag(name = "Companion", description = "Looking for travel companions: publish a trip, ask to join, get notified")
public class CompanionController {

    private final CompanionTripService tripService;
    private final CompanionRequestService requestService;
    private final CompanionNotificationService notificationService;

    // ---- trips ----

    @PostMapping("/trips")
    @Operation(summary = "Publish a trip: from (start point on the map) to (destination), from-to dates, number of people, transport and description")
    @ApiResponse(responseCode = "400", description = "Validation error",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TripResponseDto> createTrip(
            @Valid @RequestBody TripCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tripService.create(dto, userId));
    }

    @GetMapping("/trips")
    @Operation(summary = "Open trips that have not started yet (soonest first by default)",
            description = "Optional destination filter (case-insensitive substring). Closed trips are not listed.")
    public ResponseEntity<PageResponse<TripResponseDto>> searchTrips(
            @RequestParam(required = false) String destination,
            @PageableDefault(sort = "startDate", direction = Sort.Direction.ASC) Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(tripService.search(destination, pageable, userId));
    }

    @GetMapping("/trips/nearby")
    @Operation(summary = "Open upcoming trips that start near a point, nearest first",
            description = "lat/lng is typically the user's location or a point picked on the map. radiusKm defaults to 50, "
                    + "max 1000. distanceKm in each item is the distance from that point to the trip's start. "
                    + "Optional destination filter. The sort of the paging is ignored.")
    @ApiResponse(responseCode = "400", description = "Invalid coordinates or radius",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PageResponse<TripResponseDto>> nearbyTrips(
            @RequestParam @DecimalMin("-90") @DecimalMax("90") double lat,
            @RequestParam @DecimalMin("-180") @DecimalMax("180") double lng,
            @RequestParam(defaultValue = "50") @DecimalMin("1") @DecimalMax("1000") double radiusKm,
            @RequestParam(required = false) String destination,
            @PageableDefault Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(tripService.searchNearby(lat, lng, radiusKm, destination, pageable, userId));
    }

    @GetMapping("/trips/my")
    @Operation(summary = "Your own trips, open and closed (newest first by default)")
    public ResponseEntity<PageResponse<TripResponseDto>> myTrips(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(tripService.getMine(pageable, userId));
    }

    @GetMapping("/trips/{tripId}")
    @Operation(summary = "Trip details")
    @ApiResponse(responseCode = "404", description = "Trip not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TripResponseDto> getTrip(
            @PathVariable UUID tripId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(tripService.get(tripId, userId));
    }

    @PostMapping("/trips/{tripId}/close")
    @Operation(summary = "Close your trip: it disappears from the list and no longer accepts requests",
            description = "Idempotent")
    @ApiResponse(responseCode = "404", description = "Trip not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Trip belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TripResponseDto> closeTrip(
            @PathVariable UUID tripId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(tripService.close(tripId, userId));
    }

    // ---- join requests ----

    @PostMapping("/trips/{tripId}/requests")
    @Operation(summary = "Ask to join a trip, leaving a way to contact you",
            description = "The trip author is notified in real time (SSE) or via /requests/unseen.")
    @ApiResponse(responseCode = "404", description = "Trip not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Own trip or invalid contact",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Trip closed or request already sent",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<JoinRequestResponseDto> createRequest(
            @PathVariable UUID tripId,
            @Valid @RequestBody JoinRequestCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(requestService.create(tripId, dto, userId));
    }

    @GetMapping("/trips/{tripId}/requests")
    @Operation(summary = "Requests for your trip (oldest first by default)")
    @ApiResponse(responseCode = "403", description = "Trip belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Trip not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PageResponse<JoinRequestResponseDto>> tripRequests(
            @PathVariable UUID tripId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(requestService.getForTrip(tripId, pageable, userId));
    }

    @PostMapping("/requests/{requestId}/accept")
    @Operation(summary = "Accept a request to your trip", description = "Idempotent. The requester is notified. "
            + "A rejected request cannot be accepted (409).")
    @ApiResponse(responseCode = "403", description = "The request is not for your trip",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Request not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Request was already rejected",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<JoinRequestResponseDto> acceptRequest(
            @PathVariable UUID requestId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(requestService.accept(requestId, userId));
    }

    @PostMapping("/requests/{requestId}/reject")
    @Operation(summary = "Reject a request to your trip", description = "Idempotent. The requester sees status REJECTED "
            + "and is notified. An accepted request cannot be rejected (409).")
    @ApiResponse(responseCode = "403", description = "The request is not for your trip",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Request not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "Request was already accepted",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<JoinRequestResponseDto> rejectRequest(
            @PathVariable UUID requestId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(requestService.reject(requestId, userId));
    }

    @GetMapping("/requests/my")
    @Operation(summary = "Requests you sent to other people's trips, with their status (PENDING / ACCEPTED / REJECTED)")
    public ResponseEntity<PageResponse<JoinRequestResponseDto>> mySentRequests(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(requestService.getSent(pageable, userId));
    }

    @GetMapping("/requests/incoming")
    @Operation(summary = "Requests for all your trips (newest first by default)")
    public ResponseEntity<PageResponse<JoinRequestResponseDto>> incoming(
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(requestService.getIncoming(pageable, userId));
    }

    // ---- notifications ----

    @GetMapping(value = "/requests/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "SSE stream: a 'join-request' event is pushed the moment someone asks to join your trip",
            description = "Event name: join-request, data: JoinRequestResponseDto. Open it once after login; "
                    + "reconnect on drop and call /requests/unseen to catch up.")
    public SseEmitter stream(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return notificationService.subscribe(userId);
    }

    @GetMapping("/requests/unseen")
    @Operation(summary = "Requests not yet shown to you (missed while offline)")
    public ResponseEntity<List<JoinRequestResponseDto>> unseen(@Parameter(hidden = true) @CurrentUser UUID userId) {
        return ResponseEntity.ok(requestService.getUnseen(userId));
    }

    @PostMapping("/requests/seen")
    @Operation(summary = "Mark requests as shown; empty/absent body marks all")
    public ResponseEntity<Void> seen(@Parameter(hidden = true) @CurrentUser UUID userId,
                                     @RequestBody(required = false) List<UUID> requestIds) {
        requestService.markSeen(userId, requestIds);
        return ResponseEntity.noContent().build();
    }
}
