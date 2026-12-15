package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.route.internal.dto.request.FoodCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.FoodUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.FoodResponseDto;
import com.hush0k.shareRoute.route.internal.service.FoodService;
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
@RequestMapping("/api/routes/{routeId}/foods")
@RequiredArgsConstructor
@Tag(name = "Route foods", description = "Food points of a route")
public class FoodController {

    private final FoodService foodService;

    @PostMapping
    @Operation(summary = "Add a food point to the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<FoodResponseDto> createFood(
            @PathVariable UUID routeId,
            @Valid @RequestBody FoodCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(foodService.createFood(routeId, dto, userId));
    }

    @GetMapping
    @Operation(summary = "Get all food points of the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<FoodResponseDto>> getFoods(@PathVariable UUID routeId) {
        return ResponseEntity.ok(foodService.getFoods(routeId));
    }

    @GetMapping("/{foodId}")
    @Operation(summary = "Get a food point by id")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<FoodResponseDto> getFood(@PathVariable UUID routeId, @PathVariable UUID foodId) {
        return ResponseEntity.ok(foodService.getFood(routeId, foodId));
    }

    @PatchMapping("/{foodId}")
    @Operation(summary = "Update a food point")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<FoodResponseDto> updateFood(
            @PathVariable UUID routeId,
            @PathVariable UUID foodId,
            @Valid @RequestBody FoodUpdateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(foodService.updateFood(routeId, foodId, dto, userId));
    }

    @DeleteMapping("/{foodId}")
    @Operation(summary = "Delete a food point")
    @ApiResponse(responseCode = "204", description = "Point deleted")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deleteFood(
            @PathVariable UUID routeId,
            @PathVariable UUID foodId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        foodService.deleteFood(routeId, foodId, userId);
        return ResponseEntity.noContent().build();
    }
}
