package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.dto.response.RouteOfflinePackageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RouteOfflineService {

    private final RouteService routeService;
    private final ApartmentService apartmentService;
    private final FoodService foodService;
    private final TicketService ticketService;
    private final TransportationService transportationService;
    private final OtherService otherService;
    private final RouteMediaService routeMediaService;

    /** Throws RouteNotFoundException when the route does not exist. */
    public RouteOfflinePackageDto getPackage(UUID routeId, UUID viewerId) {
        return new RouteOfflinePackageDto(
                routeService.getRoute(routeId, viewerId),
                apartmentService.getApartments(routeId),
                foodService.getFoods(routeId),
                ticketService.getTickets(routeId),
                transportationService.getTransportations(routeId),
                otherService.getOthers(routeId),
                routeMediaService.getMedia(routeId),
                Instant.now());
    }
}
