package com.hush0k.shareRoute.search.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.search.internal.dto.SearchResponseDto;
import com.hush0k.shareRoute.search.internal.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Search for people, routes and places")
public class SearchController {

    private static final Set<String> LANGUAGES = Set.of("ru", "kk", "en");
    private static final int MAX_LIMIT = 20;

    private final SearchService searchService;

    @GetMapping
    @Operation(summary = "Search people, routes and places",
            description = "Returns the first `limit` matches of each kind and the total number of matches per kind. "
                    + "Place names are matched in `lang` (defaults to the request language).")
    public ResponseEntity<SearchResponseDto> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "3") int limit,
            @RequestParam(required = false) String lang,
            @Parameter(hidden = true) @CurrentUser UUID currentUserId) {
        String language = lang != null ? lang : LocaleContextHolder.getLocale().getLanguage();
        if (!LANGUAGES.contains(language)) {
            language = "en";
        }
        return ResponseEntity.ok(searchService.search(currentUserId, q, language, Math.max(1, Math.min(limit, MAX_LIMIT))));
    }
}
