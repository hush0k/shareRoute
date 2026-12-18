package com.hush0k.shareRoute.route.internal.inflation;

import com.hush0k.shareRoute.route.internal.domain.Route;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

/** Bulk price updates of all points of a route. */
interface RoutePriceRepository extends Repository<Route, UUID> {

    @Modifying
    @Query(value = "update route.apartment set price = round(price * :factor, 2), updated_at = now() where route_id = :routeId and price is not null", nativeQuery = true)
    int scaleApartments(@Param("routeId") UUID routeId, @Param("factor") BigDecimal factor);

    @Modifying
    @Query(value = "update route.food set price = round(price * :factor, 2), updated_at = now() where route_id = :routeId and price is not null", nativeQuery = true)
    int scaleFood(@Param("routeId") UUID routeId, @Param("factor") BigDecimal factor);

    @Modifying
    @Query(value = "update route.transportation set price = round(price * :factor, 2), updated_at = now() where route_id = :routeId and price is not null", nativeQuery = true)
    int scaleTransportation(@Param("routeId") UUID routeId, @Param("factor") BigDecimal factor);

    @Modifying
    @Query(value = "update route.other set price = round(price * :factor, 2), updated_at = now() where route_id = :routeId and price is not null", nativeQuery = true)
    int scaleOther(@Param("routeId") UUID routeId, @Param("factor") BigDecimal factor);

    @Modifying
    @Query(value = "update route.ticket set price = round(price * :factor, 2), total_price = round(total_price * :factor, 2), updated_at = now() where route_id = :routeId and (price is not null or total_price is not null)", nativeQuery = true)
    int scaleTickets(@Param("routeId") UUID routeId, @Param("factor") BigDecimal factor);

    /** Marks the route as indexed; updated_at is bumped so offline clients pick the new prices up on sync. */
    @Modifying
    @Query(value = "update route.route set prices_indexed_year = :year, updated_at = now() where id = :routeId", nativeQuery = true)
    int markIndexed(@Param("routeId") UUID routeId, @Param("year") int year);
}
