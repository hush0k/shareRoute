package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.exception.RouteAccessDeniedException;
import com.hush0k.shareRoute.route.internal.exception.RouteNotFoundException;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Shared lookup / ownership checks used by the route, point and media services. */
@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
@Slf4j
public class RouteAccessService {

    private final RouteRepository routeRepository;

    public Route getRoute(UUID routeId) {
        return routeRepository.findById(routeId).orElseThrow(() -> {
            log.warn("Route with id {} not found", routeId);
            return new RouteNotFoundException(routeId);
        });
    }

    public Route getOwnedRoute(UUID routeId, UUID userId) {
        Route route = getRoute(routeId);
        if (!route.getUserId().equals(userId)) {
            log.warn("User {} tried to modify route {} owned by user {}", userId, routeId, route.getUserId());
            throw new RouteAccessDeniedException(routeId);
        }
        return route;
    }
}
