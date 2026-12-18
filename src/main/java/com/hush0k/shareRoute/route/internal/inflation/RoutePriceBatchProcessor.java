package com.hush0k.shareRoute.route.internal.inflation;

import com.hush0k.shareRoute.geography.GeographyLookupPort;
import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Indexes one batch of routes in a single transaction. */
@Service
@RequiredArgsConstructor
class RoutePriceBatchProcessor {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final RouteRepository routeRepository;
    private final RoutePriceRepository priceRepository;
    private final GeographyLookupPort geographyLookupPort;

    @Transactional
    BatchResult process(int targetYear, UUID afterId, int size, InflationRateCache rates) {
        List<Route> routes = routeRepository.findNotIndexedUpTo(targetYear, afterId, PageRequest.of(0, size));
        if (routes.isEmpty()) {
            return new BatchResult(null, 0, 0, 0, 0);
        }

        // Region of every route: its country, or the country of its city.
        Set<UUID> cityIds = new HashSet<>();
        routes.stream().filter(r -> r.getCountryId() == null && r.getCityId() != null)
                .forEach(r -> cityIds.add(r.getCityId()));
        Map<UUID, UUID> countryByCity = geographyLookupPort.countryIdsByCityIds(cityIds);

        Set<UUID> countryIds = new HashSet<>();
        for (Route r : routes) {
            UUID countryId = countryOf(r, countryByCity);
            if (countryId != null) {
                countryIds.add(countryId);
            }
        }
        Map<UUID, String> isoByCountry = geographyLookupPort.isoCodesByCountryIds(countryIds);

        int updated = 0, skipped = 0, failed = 0;
        for (Route route : routes) {
            UUID countryId = countryOf(route, countryByCity);
            String iso = countryId == null ? null : isoByCountry.get(countryId);
            if (iso == null) {
                // No region: nothing to base inflation on, so the prices stay as entered.
                priceRepository.markIndexed(route.getId(), targetYear);
                skipped++;
                continue;
            }

            Optional<BigDecimal> factor = factor(iso, route.getPricesIndexedYear(), targetYear, rates);
            if (factor.isEmpty()) {
                failed++;
                continue;
            }
            BigDecimal f = factor.get();
            UUID id = route.getId();
            priceRepository.scaleApartments(id, f);
            priceRepository.scaleFood(id, f);
            priceRepository.scaleTransportation(id, f);
            priceRepository.scaleOther(id, f);
            priceRepository.scaleTickets(id, f);
            priceRepository.markIndexed(id, targetYear);
            updated++;
        }
        return new BatchResult(routes.getLast().getId(), routes.size(), updated, skipped, failed);
    }

    /** Compounded factor over every year after {@code indexedYear} up to {@code targetYear}; empty if any year has no data. */
    private Optional<BigDecimal> factor(String iso, int indexedYear, int targetYear, InflationRateCache rates) {
        BigDecimal factor = BigDecimal.ONE;
        for (int year = indexedYear + 1; year <= targetYear; year++) {
            Optional<Double> rate = rates.get(iso, year);
            if (rate.isEmpty()) {
                return Optional.empty();
            }
            BigDecimal step = BigDecimal.ONE.add(BigDecimal.valueOf(rate.get()).divide(HUNDRED, MathContext.DECIMAL64));
            if (step.signum() <= 0) {
                return Optional.empty(); // nonsensical rate (<= -100%), never zero out prices
            }
            factor = factor.multiply(step, MathContext.DECIMAL64);
        }
        return Optional.of(factor);
    }

    private static UUID countryOf(Route route, Map<UUID, UUID> countryByCity) {
        return route.getCountryId() != null ? route.getCountryId() : countryByCity.get(route.getCityId());
    }
}
