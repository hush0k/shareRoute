package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.dto.response.RouteTotalCostDto;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RouteCostService {

    private final RouteAccessService routeAccessService;
    private final RouteRepository routeRepository;

    public RouteTotalCostDto getTotalCost(UUID routeId) {
        Route route = routeAccessService.getRoute(routeId);
        Object[] row = routeRepository.sumPricesByKind(route.getId()).getFirst();
        BigDecimal apartments = (BigDecimal) row[0];
        BigDecimal food = (BigDecimal) row[1];
        BigDecimal transportation = (BigDecimal) row[2];
        BigDecimal tickets = (BigDecimal) row[3];
        BigDecimal other = (BigDecimal) row[4];
        BigDecimal total = apartments.add(food).add(transportation).add(tickets).add(other);
        return new RouteTotalCostDto(route.getId(), apartments, food, transportation, tickets, other, total);
    }
}
