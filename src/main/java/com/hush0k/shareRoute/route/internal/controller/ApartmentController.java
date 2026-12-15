package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.route.internal.dto.request.ApartmentCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.ApartmentUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.ApartmentResponseDto;
import com.hush0k.shareRoute.route.internal.service.ApartmentService;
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
@RequestMapping("/api/routes/{routeId}/apartments")
@RequiredArgsConstructor
@Tag(name = "Route apartments", description = "Apartment points of a route")
public class ApartmentController {

    private final ApartmentService apartmentService;

    @PostMapping
    @Operation(summary = "Add a apartment point to the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<ApartmentResponseDto> createApartment(
            @PathVariable UUID routeId,
            @Valid @RequestBody ApartmentCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(apartmentService.createApartment(routeId, dto, userId));
    }

    @GetMapping
    @Operation(summary = "Get all apartment points of the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<ApartmentResponseDto>> getApartments(@PathVariable UUID routeId) {
        return ResponseEntity.ok(apartmentService.getApartments(routeId));
    }

    @GetMapping("/{apartmentId}")
    @Operation(summary = "Get a apartment point by id")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<ApartmentResponseDto> getApartment(@PathVariable UUID routeId, @PathVariable UUID apartmentId) {
        return ResponseEntity.ok(apartmentService.getApartment(routeId, apartmentId));
    }

    @PatchMapping("/{apartmentId}")
    @Operation(summary = "Update a apartment point")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<ApartmentResponseDto> updateApartment(
            @PathVariable UUID routeId,
            @PathVariable UUID apartmentId,
            @Valid @RequestBody ApartmentUpdateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(apartmentService.updateApartment(routeId, apartmentId, dto, userId));
    }

    @DeleteMapping("/{apartmentId}")
    @Operation(summary = "Delete a apartment point")
    @ApiResponse(responseCode = "204", description = "Point deleted")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deleteApartment(
            @PathVariable UUID routeId,
            @PathVariable UUID apartmentId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        apartmentService.deleteApartment(routeId, apartmentId, userId);
        return ResponseEntity.noContent().build();
    }
}
