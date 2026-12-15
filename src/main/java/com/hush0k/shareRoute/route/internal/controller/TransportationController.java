package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.route.internal.dto.request.TransportationCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.TransportationUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.TransportationResponseDto;
import com.hush0k.shareRoute.route.internal.service.TransportationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/routes/{routeId}/transportations")
@RequiredArgsConstructor
@Tag(name = "Route transportations", description = "Transportation points of a route")
public class TransportationController {

    private final TransportationService transportationService;

    @PostMapping
    @Operation(summary = "Add a transportation point to the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TransportationResponseDto> createTransportation(
            @PathVariable UUID routeId,
            @Valid @RequestBody TransportationCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(transportationService.createTransportation(routeId, dto, userId));
    }

    @GetMapping
    @Operation(summary = "Get all transportation points of the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<TransportationResponseDto>> getTransportations(@PathVariable UUID routeId) {
        return ResponseEntity.ok(transportationService.getTransportations(routeId));
    }

    @GetMapping("/{transportationId}")
    @Operation(summary = "Get a transportation point by id")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TransportationResponseDto> getTransportation(@PathVariable UUID routeId, @PathVariable UUID transportationId) {
        return ResponseEntity.ok(transportationService.getTransportation(routeId, transportationId));
    }

    @PatchMapping("/{transportationId}")
    @Operation(summary = "Update a transportation point")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TransportationResponseDto> updateTransportation(
            @PathVariable UUID routeId,
            @PathVariable UUID transportationId,
            @Valid @RequestBody TransportationUpdateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(transportationService.updateTransportation(routeId, transportationId, dto, userId));
    }

    @DeleteMapping("/{transportationId}")
    @Operation(summary = "Delete a transportation point")
    @ApiResponse(responseCode = "204", description = "Point deleted")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deleteTransportation(
            @PathVariable UUID routeId,
            @PathVariable UUID transportationId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        transportationService.deleteTransportation(routeId, transportationId, userId);
        return ResponseEntity.noContent().build();
    }
}
