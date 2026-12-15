package com.hush0k.shareRoute.search.internal.controller;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.search.internal.dto.ExploreTileDto;
import com.hush0k.shareRoute.search.internal.service.ExploreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/explore")
@RequiredArgsConstructor
@Tag(name = "Explore", description = "Mosaic of routes and posts for the search screen")
public class ExploreController {

    private static final int MAX_SIZE = 60;

    private final ExploreService exploreService;

    @GetMapping
    @Operation(summary = "Get explore tiles",
            description = "Newest routes and posts with their first photo, mixed as route, post, post. Pages are zero-based.")
    public ResponseEntity<PageResponse<ExploreTileDto>> explore(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(exploreService.explore(Math.max(0, page), Math.max(1, Math.min(size, MAX_SIZE))));
    }
}
