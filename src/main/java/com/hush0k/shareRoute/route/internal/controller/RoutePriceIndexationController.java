package com.hush0k.shareRoute.route.internal.controller;

import com.hush0k.shareRoute.route.internal.inflation.ReindexResult;
import com.hush0k.shareRoute.route.internal.inflation.RoutePriceIndexationService;
import com.hush0k.shareRoute.route.internal.inflation.RunStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Year;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/routes/price-indexation")
@RequiredArgsConstructor
@Tag(name = "Route price indexation", description = "Inflation adjustment of route prices (admin)")
public class RoutePriceIndexationController {

    private final RoutePriceIndexationService service;

    @PostMapping
    @Operation(summary = "Run the inflation recalculation right now instead of waiting for 10 March 02:00",
            description = "Starts in the background (batches of routes). Without `year` it applies the inflation of the previous year.")
    public ResponseEntity<?> run(
            @RequestParam(required = false) Integer year
    ) {
        int target = year != null ? year : service.defaultTargetYear();
        if (target < 1960 || target > Year.now().getValue()) {
            return ResponseEntity.badRequest().body("year must be between 1960 and " + Year.now().getValue());
        }
        return service.startAsync(target)
                .<ResponseEntity<?>>map(status -> ResponseEntity.accepted().body(status))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).body("Price indexation is already running"));
    }

    @PostMapping("/{routeId}")
    @Operation(summary = "Test: recalculate the prices of ONE route to the level of the given year",
            description = "Synchronous. Year earlier than the route's indexed year divides prices by the inflation of the years in between "
                    + "(e.g. a route made in 2026 with total 3000 and year=2018 gives what it would cost in 2018); a later year multiplies. "
                    + "The route's prices and indexed year are overwritten.")
    public ResponseEntity<?> reindexRoute(@PathVariable UUID routeId, @RequestParam int year) {
        if (year < 1960 || year > Year.now().getValue()) {
            return ResponseEntity.badRequest().body("year must be between 1960 and " + Year.now().getValue());
        }
        try {
            ReindexResult result = service.reindexRoute(routeId, year);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(e.getMessage());
        }
    }

    @GetMapping
    @Operation(summary = "Progress of the last recalculation")
    public ResponseEntity<RunStatus> status() {
        return service.lastRun().map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }
}
