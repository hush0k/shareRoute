package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.route.internal.dto.request.OtherCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.OtherUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.OtherResponseDto;
import com.hush0k.shareRoute.route.internal.service.OtherService;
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
@RequestMapping("/api/routes/{routeId}/others")
@RequiredArgsConstructor
@Tag(name = "Route other expenses", description = "Other points of a route")
public class OtherController {

    private final OtherService otherService;

    @PostMapping
    @Operation(summary = "Add a other point to the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<OtherResponseDto> createOther(
            @PathVariable UUID routeId,
            @Valid @RequestBody OtherCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(otherService.createOther(routeId, dto, userId));
    }

    @GetMapping
    @Operation(summary = "Get all other points of the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<OtherResponseDto>> getOthers(@PathVariable UUID routeId) {
        return ResponseEntity.ok(otherService.getOthers(routeId));
    }

    @GetMapping("/{otherId}")
    @Operation(summary = "Get a other point by id")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<OtherResponseDto> getOther(@PathVariable UUID routeId, @PathVariable UUID otherId) {
        return ResponseEntity.ok(otherService.getOther(routeId, otherId));
    }

    @PatchMapping("/{otherId}")
    @Operation(summary = "Update a other point")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<OtherResponseDto> updateOther(
            @PathVariable UUID routeId,
            @PathVariable UUID otherId,
            @Valid @RequestBody OtherUpdateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(otherService.updateOther(routeId, otherId, dto, userId));
    }

    @DeleteMapping("/{otherId}")
    @Operation(summary = "Delete a other point")
    @ApiResponse(responseCode = "204", description = "Point deleted")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deleteOther(
            @PathVariable UUID routeId,
            @PathVariable UUID otherId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        otherService.deleteOther(routeId, otherId, userId);
        return ResponseEntity.noContent().build();
    }
}
