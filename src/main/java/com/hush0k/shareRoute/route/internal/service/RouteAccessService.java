package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.auth.AuthenticatedUser;
import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.exception.RouteAccessDeniedException;
import com.hush0k.shareRoute.route.internal.exception.RouteNotFoundException;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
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

    /** Route visible to the current caller: a draft is "not found" for everyone but its author. */
    public Route getRoute(UUID routeId) {
        Route route = findRoute(routeId);
        if (route.getStatus() != PublicationStatus.PUBLISHED && !route.getUserId().equals(currentUserId())) {
            throw new RouteNotFoundException(routeId);
        }
        return route;
    }

    private Route findRoute(UUID routeId) {
        return routeRepository.findById(routeId).orElseThrow(() -> {
            log.warn("Route with id {} not found", routeId);
            return new RouteNotFoundException(routeId);
        });
    }

    private static UUID currentUserId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof AuthenticatedUser u ? u.userId() : null;
    }

    public Route getOwnedRoute(UUID routeId, UUID userId) {
        Route route = findRoute(routeId);
        if (!route.getUserId().equals(userId)) {
            log.warn("User {} tried to modify route {} owned by user {}", userId, routeId, route.getUserId());
            throw new RouteAccessDeniedException(routeId);
        }
        return route;
    }
}
