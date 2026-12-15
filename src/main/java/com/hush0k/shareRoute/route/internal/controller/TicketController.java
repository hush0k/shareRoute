package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.route.internal.dto.request.TicketCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.TicketUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.TicketResponseDto;
import com.hush0k.shareRoute.route.internal.service.TicketService;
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
@RequestMapping("/api/routes/{routeId}/tickets")
@RequiredArgsConstructor
@Tag(name = "Route tickets", description = "Ticket points of a route")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    @Operation(summary = "Add a ticket point to the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TicketResponseDto> createTicket(
            @PathVariable UUID routeId,
            @Valid @RequestBody TicketCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(ticketService.createTicket(routeId, dto, userId));
    }

    @GetMapping
    @Operation(summary = "Get all ticket points of the route")
    @ApiResponse(responseCode = "404", description = "Route not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<List<TicketResponseDto>> getTickets(@PathVariable UUID routeId) {
        return ResponseEntity.ok(ticketService.getTickets(routeId));
    }

    @GetMapping("/{ticketId}")
    @Operation(summary = "Get a ticket point by id")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TicketResponseDto> getTicket(@PathVariable UUID routeId, @PathVariable UUID ticketId) {
        return ResponseEntity.ok(ticketService.getTicket(routeId, ticketId));
    }

    @PatchMapping("/{ticketId}")
    @Operation(summary = "Update a ticket point")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<TicketResponseDto> updateTicket(
            @PathVariable UUID routeId,
            @PathVariable UUID ticketId,
            @Valid @RequestBody TicketUpdateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(ticketService.updateTicket(routeId, ticketId, dto, userId));
    }

    @DeleteMapping("/{ticketId}")
    @Operation(summary = "Delete a ticket point")
    @ApiResponse(responseCode = "204", description = "Point deleted")
    @ApiResponse(responseCode = "404", description = "Route or point not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Route belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deleteTicket(
            @PathVariable UUID routeId,
            @PathVariable UUID ticketId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        ticketService.deleteTicket(routeId, ticketId, userId);
        return ResponseEntity.noContent().build();
    }
}
