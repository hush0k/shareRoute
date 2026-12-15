package com.hush0k.shareRoute.route.internal.dto.response;

import java.util.UUID;

public record RouteMediaResponseDto(
        UUID id,
        UUID routeId,
        String fullUrl,
        String thumbUrl,
        Integer position
) {}
